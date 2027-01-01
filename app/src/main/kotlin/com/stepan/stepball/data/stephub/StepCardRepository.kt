package com.stepan.stepball.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.model.PackOpenResult
import com.stepan.stepball.model.PulledStepCard
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCardRarity
import com.stepan.stepball.model.StepCardSeasonTotals
import com.stepan.stepball.model.StepCardStats
import com.stepan.stepball.model.StepCardUtility
import com.stepan.stepball.model.StepPackTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import kotlin.random.Random

/**
 * Loads the generated StepCard catalog from `assets/stepcards.json` (cached once in memory)
 * and persists the player's StepCard collection & StepHub mini-game records both locally
 * and in real-time Firestore under `users/{uid}.stepCards`.
 */
class StepCardRepository(
    private val context: Context,
    private val firestoreProvider: () -> FirebaseFirestore? = {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(loadLocal())
    val state: StateFlow<StepCardCollectionState> = _state.asStateFlow()

    @Volatile
    private var cachedCatalog: List<StepCard>? = null

    private var boundUid: String? = null
    private var remoteListener: ListenerRegistration? = null

    fun getCatalog(): List<StepCard> {
        cachedCatalog?.let { return it }
        val loaded = runCatching {
            val raw = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use { it.readText() }
            parseCatalogJson(raw)
        }.onFailure { err ->
            Log.w(TAG, "Failed to load $ASSET_FILE", err)
        }.getOrDefault(emptyList())
        val effective = loaded.ifEmpty { fallbackStarterCards }
        cachedCatalog = effective
        return effective
    }

    fun bindUser(uid: String?) {
        val cleanUid = uid?.takeIf { it.isNotBlank() }
        if (cleanUid == boundUid && (cleanUid == null || remoteListener != null)) return
        unbindUser()
        boundUid = cleanUid ?: return

        val firestore = firestoreProvider() ?: return
        remoteListener = firestore.collection(COLLECTION_USERS)
            .document(cleanUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "StepCards listener error for uid=$cleanUid", error)
                    return@addSnapshotListener
                }
                @Suppress("UNCHECKED_CAST")
                val remoteMap = snapshot?.get(FIELD_STEP_CARDS) as? Map<String, Any>
                if (remoteMap != null) {
                    val parsed = fromFirestoreMap(remoteMap)
                    persistLocal(parsed, ownerUid = cleanUid)
                    _state.value = parsed
                } else {
                    val lastOwner = prefs.getString(KEY_OWNER_UID, null)
                    val seedState = if (lastOwner.isNullOrBlank() || lastOwner == cleanUid) {
                        _state.value
                    } else {
                        StepCardCollectionState()
                    }
                    persistLocal(seedState, ownerUid = cleanUid)
                    _state.value = seedState
                    syncStateToFirestore(cleanUid, seedState)
                }
            }
    }

    fun unbindUser() {
        remoteListener?.remove()
        remoteListener = null
        boundUid = null
    }

    /**
     * Rolls a StepPack from the live catalog and adds the pulled cards to the player's binder.
     * Caller verifies & deducts StepCoins first.
     */
    fun applyPackOpen(
        tier: StepPackTier,
        random: Random = Random(System.nanoTime())
    ): PackOpenResult {
        val catalog = getCatalog()
        val rolled = rollPack(tier = tier, catalog = catalog, random = random)
        val current = _state.value
        val updatedCounts = current.ownedCardCounts.toMutableMap()

        val pulls = rolled.map { card ->
            val prev = updatedCounts[card.id] ?: 0
            val next = prev + 1
            updatedCounts[card.id] = next
            PulledStepCard(
                card = card,
                isNew = prev == 0,
                newCopyCount = next
            )
        }

        val updated = current.copy(
            ownedCardCounts = updatedCounts,
            packsOpened = current.packsOpened + 1
        )
        save(updated)
        return PackOpenResult(
            tier = tier,
            pulledCards = pulls,
            totalDuplicateRefundCoins = 0
        )
    }

    /**
     * Grants a specific StepCard directly to the player's binder (used by Daily Rotating Vault).
     */
    fun grantSpecificCard(card: StepCard): PulledStepCard {
        val current = _state.value
        val updatedCounts = current.ownedCardCounts.toMutableMap()
        val prev = updatedCounts[card.id] ?: 0
        val next = prev + 1
        updatedCounts[card.id] = next
        save(current.copy(ownedCardCounts = updatedCounts))
        return PulledStepCard(card = card, isNew = prev == 0, newCopyCount = next)
    }

    /**
     * Daily Card Swap (Mini SBC): consumes [requiredDupes] extra duplicate copies (always keeping
     * at least 1 copy of every unique card, consuming lowest-rarity extras first) and immediately
     * opens a guaranteed [rewardTier] pack. Returns `null` if the player lacks enough duplicates.
     */
    fun consumeDuplicatesAndOpenPack(
        requiredDupes: Int,
        rewardTier: StepPackTier,
        random: Random = Random(System.nanoTime())
    ): PackOpenResult? {
        val catalog = getCatalog()
        val current = _state.value
        val trimmed = consumeDuplicatesFromMap(current.ownedCardCounts, catalog, requiredDupes) ?: return null
        val rolled = rollPack(tier = rewardTier, catalog = catalog, random = random)
        val updatedCounts = trimmed.toMutableMap()
        val pulls = rolled.map { card ->
            val prev = updatedCounts[card.id] ?: 0
            val next = prev + 1
            updatedCounts[card.id] = next
            PulledStepCard(
                card = card,
                isNew = prev == 0,
                newCopyCount = next
            )
        }
        save(
            current.copy(
                ownedCardCounts = updatedCounts,
                packsOpened = current.packsOpened + 1
            )
        )
        return PackOpenResult(
            tier = rewardTier,
            pulledCards = pulls,
            totalDuplicateRefundCoins = 0
        )
    }

    /**
     * Quick-sells all extra duplicate copies (keeping 1 copy of each unique card) and returns
     * the total StepCoins earned.
     */
    fun quickSellAllDuplicates(): Int {
        val catalogById = getCatalog().associateBy { it.id }
        val current = _state.value
        var coinsEarned = 0
        val trimmed = mutableMapOf<Int, Int>()
        current.ownedCardCounts.forEach { (id, count) ->
            if (count > 0) {
                trimmed[id] = 1
                if (count > 1) {
                    val rarity = catalogById[id]?.rarity ?: StepCardRarity.ACADEMY
                    coinsEarned += (count - 1) * rarity.quickSellCoins
                }
            }
        }
        if (coinsEarned > 0) {
            save(current.copy(ownedCardCounts = trimmed))
        }
        return coinsEarned
    }

    /**
     * Quick-sells a single duplicate copy of [cardId], returning StepCoins earned (0 if count <= 1).
     */
    fun quickSellSingleDuplicate(cardId: Int): Int {
        val current = _state.value
        val count = current.ownedCardCounts[cardId] ?: 0
        if (count <= 1) return 0
        val rarity = getCatalog().find { it.id == cardId }?.rarity ?: StepCardRarity.ACADEMY
        val updatedCounts = current.ownedCardCounts.toMutableMap()
        updatedCounts[cardId] = count - 1
        save(current.copy(ownedCardCounts = updatedCounts))
        return rarity.quickSellCoins
    }

    fun recordClashResult(won: Boolean) {
        val current = _state.value
        save(
            current.copy(
                clashPlayed = current.clashPlayed + 1,
                clashWins = current.clashWins + if (won) 1 else 0
            )
        )
    }

    fun recordHigherLowerStreak(streak: Int) {
        val current = _state.value
        if (streak > current.higherLowerBestStreak) {
            save(current.copy(higherLowerBestStreak = streak))
        }
    }

    fun recordDraftResult(score: Int, wonMatch: Boolean) {
        val current = _state.value
        save(
            current.copy(
                draftBestScore = maxOf(current.draftBestScore, score),
                draftWins = current.draftWins + if (wonMatch) 1 else 0
            )
        )
    }

    fun recordMysteryScore(score: Int) {
        val current = _state.value
        if (score > current.mysteryBestScore) {
            save(current.copy(mysteryBestScore = score))
        }
    }

    fun recordShootoutResult(won: Boolean, topBinsCount: Int) {
        val current = _state.value
        save(
            current.copy(
                shootoutWins = current.shootoutWins + if (won) 1 else 0,
                shootoutTopBins = current.shootoutTopBins + topBinsCount.coerceAtLeast(0)
            )
        )
    }

    fun recordRadarResult(
        isDaily: Boolean,
        dateStr: String,
        won: Boolean,
        guessCount: Int
    ) {
        val current = _state.value
        val nextWins = current.radarWins + if (won) 1 else 0
        val updated = if (isDaily) {
            val nextStreak = if (won) {
                if (current.radarLastDailyDate == dateStr) current.radarDailyStreak
                else current.radarDailyStreak + 1
            } else {
                0
            }
            current.copy(
                radarWins = nextWins,
                radarDailyStreak = nextStreak,
                radarLastDailyDate = dateStr,
                radarLastDailyWon = won,
                radarLastDailyGuesses = guessCount.coerceAtLeast(1)
            )
        } else {
            current.copy(radarWins = nextWins)
        }
        save(updated)
    }

    fun setCaptainCard(cardId: Int?) {
        val current = _state.value
        val validId = cardId?.takeIf { (current.ownedCardCounts[it] ?: 0) > 0 }
        if (validId == current.captainCardId) return
        save(current.copy(captainCardId = validId))
    }

    fun togglePinnedCard(cardId: Int) {
        val current = _state.value
        if ((current.ownedCardCounts[cardId] ?: 0) <= 0) return
        val existing = current.pinnedCardIds.filter { (current.ownedCardCounts[it] ?: 0) > 0 }
        val updated = if (cardId in existing) {
            existing.filterNot { it == cardId }
        } else {
            (existing + cardId).takeLast(StepCardUtility.MAX_PINNED_CARDS)
        }
        save(current.copy(pinnedCardIds = updated))
    }

    fun setPinnedCards(cardIds: List<Int>) {
        val current = _state.value
        val valid = cardIds
            .distinct()
            .filter { (current.ownedCardCounts[it] ?: 0) > 0 }
            .take(StepCardUtility.MAX_PINNED_CARDS)
        save(current.copy(pinnedCardIds = valid))
    }

    private fun save(newState: StepCardCollectionState) {
        persistLocal(newState)
        _state.value = newState
        syncStateToFirestore(boundUid, newState)
    }

    private fun syncStateToFirestore(uid: String?, target: StepCardCollectionState) {
        if (uid.isNullOrBlank()) return
        val firestore = firestoreProvider() ?: return
        // Keep Firestore tiny: store ONLY unlocked card IDs, captainCardId, pinnedCardIds, and compact stats
        val payload = hashMapOf<String, Any>(
            FIELD_UNLOCKED_CARDS to target.unlockedCardIds,
            FIELD_PINNED_CARDS to target.pinnedCardIds,
            FIELD_STEP_CARDS to toFirestoreMap(target),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        target.captainCardId?.let { payload[FIELD_CAPTAIN_CARD_ID] = it }
            ?: run { payload[FIELD_CAPTAIN_CARD_ID] = FieldValue.delete() }

        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .set(payload, SetOptions.merge())
            .addOnFailureListener { err ->
                Log.w(TAG, "Failed to sync StepCards to Firestore for uid=$uid", err)
            }
    }

    private fun loadLocal(): StepCardCollectionState {
        val rawOwned = prefs.getString(KEY_OWNED_COUNTS, null).orEmpty()
        val map = mutableMapOf<Int, Int>()
        rawOwned.split(",").forEach { token ->
            val parts = token.split(":")
            if (parts.size == 2) {
                val id = parts[0].trim().toIntOrNull()
                val cnt = parts[1].trim().toIntOrNull()
                if (id != null && cnt != null && cnt > 0) {
                    map[id] = cnt
                }
            }
        }
        val rawCaptain = prefs.getInt(KEY_CAPTAIN_ID, -1).takeIf { it > 0 && (map[it] ?: 0) > 0 }
        val rawPinned = prefs.getString(KEY_PINNED_IDS, null).orEmpty()
            .split(",")
            .mapNotNull { it.trim().toIntOrNull() }
            .filter { (map[it] ?: 0) > 0 }
            .distinct()
            .take(StepCardUtility.MAX_PINNED_CARDS)
        return StepCardCollectionState(
            ownedCardCounts = map,
            packsOpened = prefs.getInt(KEY_PACKS_OPENED, 0).coerceAtLeast(0),
            clashWins = prefs.getInt(KEY_CLASH_WINS, 0).coerceAtLeast(0),
            clashPlayed = prefs.getInt(KEY_CLASH_PLAYED, 0).coerceAtLeast(0),
            higherLowerBestStreak = prefs.getInt(KEY_HL_BEST, 0).coerceAtLeast(0),
            draftBestScore = prefs.getInt(KEY_DRAFT_BEST, 0).coerceAtLeast(0),
            draftWins = prefs.getInt(KEY_DRAFT_WINS, 0).coerceAtLeast(0),
            mysteryBestScore = prefs.getInt(KEY_MYSTERY_BEST, 0).coerceAtLeast(0),
            shootoutWins = prefs.getInt(KEY_SHOOTOUT_WINS, 0).coerceAtLeast(0),
            shootoutTopBins = prefs.getInt(KEY_SHOOTOUT_TOP_BINS, 0).coerceAtLeast(0),
            radarWins = prefs.getInt(KEY_RADAR_WINS, 0).coerceAtLeast(0),
            radarDailyStreak = prefs.getInt(KEY_RADAR_DAILY_STREAK, 0).coerceAtLeast(0),
            radarLastDailyDate = prefs.getString(KEY_RADAR_LAST_DAILY_DATE, "").orEmpty(),
            radarLastDailyWon = prefs.getBoolean(KEY_RADAR_LAST_DAILY_WON, false),
            radarLastDailyGuesses = prefs.getInt(KEY_RADAR_LAST_DAILY_GUESSES, 0).coerceAtLeast(0),
            captainCardId = rawCaptain,
            pinnedCardIds = rawPinned
        )
    }

    private fun persistLocal(state: StepCardCollectionState, ownerUid: String? = boundUid) {
        val serialized = state.ownedCardCounts.entries
            .filter { it.value > 0 }
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}:${it.value}" }
        val editor = prefs.edit()
            .putString(KEY_OWNED_COUNTS, serialized)
            .putInt(KEY_PACKS_OPENED, state.packsOpened)
            .putInt(KEY_CLASH_WINS, state.clashWins)
            .putInt(KEY_CLASH_PLAYED, state.clashPlayed)
            .putInt(KEY_HL_BEST, state.higherLowerBestStreak)
            .putInt(KEY_DRAFT_BEST, state.draftBestScore)
            .putInt(KEY_DRAFT_WINS, state.draftWins)
            .putInt(KEY_MYSTERY_BEST, state.mysteryBestScore)
            .putInt(KEY_SHOOTOUT_WINS, state.shootoutWins)
            .putInt(KEY_SHOOTOUT_TOP_BINS, state.shootoutTopBins)
            .putInt(KEY_RADAR_WINS, state.radarWins)
            .putInt(KEY_RADAR_DAILY_STREAK, state.radarDailyStreak)
            .putString(KEY_RADAR_LAST_DAILY_DATE, state.radarLastDailyDate)
            .putBoolean(KEY_RADAR_LAST_DAILY_WON, state.radarLastDailyWon)
            .putInt(KEY_RADAR_LAST_DAILY_GUESSES, state.radarLastDailyGuesses)
            .putInt(KEY_CAPTAIN_ID, state.captainCardId ?: -1)
            .putString(KEY_PINNED_IDS, state.pinnedCardIds.joinToString(","))
        if (!ownerUid.isNullOrBlank()) {
            editor.putString(KEY_OWNER_UID, ownerUid)
        }
        editor.apply()
    }

    companion object {
        private const val TAG = "StepCardRepository"
        private const val COLLECTION_USERS = "users"
        const val FIELD_STEP_CARDS = "stepCards"
        const val FIELD_UNLOCKED_CARDS = "unlockedCards"
        const val FIELD_CAPTAIN_CARD_ID = "captainCardId"
        const val FIELD_PINNED_CARDS = "pinnedCardIds"
        private const val ASSET_FILE = "stepcards.json"

        private const val PREFS_NAME = "stepball_step_cards"
        private const val KEY_OWNER_UID = "owner_uid"
        private const val KEY_OWNED_COUNTS = "owned_counts"
        private const val KEY_PACKS_OPENED = "packs_opened"
        private const val KEY_CLASH_WINS = "clash_wins"
        private const val KEY_CLASH_PLAYED = "clash_played"
        private const val KEY_HL_BEST = "hl_best_streak"
        private const val KEY_DRAFT_BEST = "draft_best_score"
        private const val KEY_DRAFT_WINS = "draft_wins"
        private const val KEY_MYSTERY_BEST = "mystery_best_score"
        private const val KEY_SHOOTOUT_WINS = "shootout_wins"
        private const val KEY_SHOOTOUT_TOP_BINS = "shootout_top_bins"
        private const val KEY_RADAR_WINS = "radar_wins"
        private const val KEY_RADAR_DAILY_STREAK = "radar_daily_streak"
        private const val KEY_RADAR_LAST_DAILY_DATE = "radar_last_daily_date"
        private const val KEY_RADAR_LAST_DAILY_WON = "radar_last_daily_won"
        private const val KEY_RADAR_LAST_DAILY_GUESSES = "radar_last_daily_guesses"
        private const val KEY_CAPTAIN_ID = "captain_card_id"
        private const val KEY_PINNED_IDS = "pinned_card_ids"

        fun parseCatalogJson(rawJson: String): List<StepCard> {
            val root = JSONObject(rawJson)
            val arr = root.optJSONArray("cards") ?: return emptyList()
            val list = ArrayList<StepCard>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val statsObj = obj.optJSONObject("stats") ?: continue
                val totalsObj = obj.optJSONObject("seasonTotals")
                val id = obj.optInt("id", -1)
                val name = obj.optString("name", "").trim()
                if (id < 0 || name.isBlank()) continue

                val shirtRaw = if (obj.isNull("shirtNumber")) null else obj.optInt("shirtNumber", -1).takeIf { it in 1..99 }

                list.add(
                    StepCard(
                        id = id,
                        name = name,
                        shortName = obj.optString("shortName", name).ifBlank { name },
                        nationality = obj.optString("nationality", "Unknown"),
                        age = obj.optInt("age", 24),
                        club = obj.optString("club", "Club"),
                        league = obj.optString("league", "League"),
                        position = obj.optString("position", "MID").uppercase(),
                        shirtNumber = shirtRaw,
                        ovr = obj.optInt("ovr", 70),
                        rarity = StepCardRarity.fromId(obj.optString("rarity")),
                        stats = StepCardStats(
                            atk = statsObj.optInt("atk", 60),
                            cre = statsObj.optInt("cre", 60),
                            tec = statsObj.optInt("tec", 60),
                            def = statsObj.optInt("def", 60),
                            phy = statsObj.optInt("phy", 60),
                            imp = statsObj.optInt("imp", 60)
                        ),
                        seasonTotals = StepCardSeasonTotals(
                            apps = totalsObj?.optInt("apps", 0) ?: 0,
                            minutes = totalsObj?.optInt("minutes", 0) ?: 0,
                            goals = totalsObj?.optInt("goals", 0) ?: 0,
                            assists = totalsObj?.optInt("assists", 0) ?: 0
                        )
                    )
                )
            }
            return list
        }

        /**
         * Rolls [tier.cardCount] distinct StepCards respecting the pack's rarity guarantee.
         */
        fun rollPack(
            tier: StepPackTier,
            catalog: List<StepCard>,
            random: Random = Random(System.nanoTime())
        ): List<StepCard> {
            if (catalog.isEmpty()) return emptyList()
            val byRarity = catalog.groupBy { it.rarity }

            fun pickFrom(allowed: List<StepCardRarity>, excludeIds: Set<Int>): StepCard {
                val pool = allowed.flatMap { byRarity[it].orEmpty() }.filter { it.id !in excludeIds }
                if (pool.isNotEmpty()) return pool[random.nextInt(pool.size)]
                val fallback = catalog.filter { it.id !in excludeIds }.ifEmpty { catalog }
                return fallback[random.nextInt(fallback.size)]
            }

            fun rollWeightedRarity(isGuaranteedSlot: Boolean): List<StepCardRarity> {
                val r = random.nextDouble()
                return when (tier) {
                    StepPackTier.ACADEMY -> if (isGuaranteedSlot) {
                        when {
                            r < 0.04 -> listOf(StepCardRarity.STEP_LEGEND, StepCardRarity.ALL_STAR)
                            r < 0.16 -> listOf(StepCardRarity.ALL_STAR, StepCardRarity.CAPTAIN)
                            r < 0.42 -> listOf(StepCardRarity.CAPTAIN, StepCardRarity.FIRST_TEAM)
                            else -> listOf(StepCardRarity.FIRST_TEAM)
                        }
                    } else {
                        when {
                            r < 0.02 -> listOf(StepCardRarity.STEP_LEGEND, StepCardRarity.ALL_STAR)
                            r < 0.08 -> listOf(StepCardRarity.ALL_STAR, StepCardRarity.CAPTAIN)
                            r < 0.25 -> listOf(StepCardRarity.CAPTAIN, StepCardRarity.FIRST_TEAM)
                            r < 0.68 -> listOf(StepCardRarity.FIRST_TEAM, StepCardRarity.ACADEMY)
                            else -> listOf(StepCardRarity.ACADEMY)
                        }
                    }
                    StepPackTier.ELITE -> if (isGuaranteedSlot) {
                        when {
                            r < 0.18 -> listOf(StepCardRarity.STEP_LEGEND, StepCardRarity.ALL_STAR)
                            r < 0.55 -> listOf(StepCardRarity.ALL_STAR, StepCardRarity.CAPTAIN)
                            else -> listOf(StepCardRarity.CAPTAIN)
                        }
                    } else {
                        when {
                            r < 0.08 -> listOf(StepCardRarity.STEP_LEGEND, StepCardRarity.ALL_STAR)
                            r < 0.28 -> listOf(StepCardRarity.ALL_STAR, StepCardRarity.CAPTAIN)
                            r < 0.68 -> listOf(StepCardRarity.CAPTAIN, StepCardRarity.FIRST_TEAM)
                            else -> listOf(StepCardRarity.FIRST_TEAM, StepCardRarity.ACADEMY)
                        }
                    }
                    StepPackTier.LEGEND -> if (isGuaranteedSlot) {
                        when {
                            r < 0.42 -> listOf(StepCardRarity.STEP_LEGEND, StepCardRarity.ALL_STAR)
                            else -> listOf(StepCardRarity.ALL_STAR, StepCardRarity.STEP_LEGEND)
                        }
                    } else {
                        when {
                            r < 0.20 -> listOf(StepCardRarity.STEP_LEGEND, StepCardRarity.ALL_STAR)
                            r < 0.55 -> listOf(StepCardRarity.ALL_STAR, StepCardRarity.CAPTAIN)
                            else -> listOf(StepCardRarity.CAPTAIN, StepCardRarity.FIRST_TEAM)
                        }
                    }
                }
            }

            val chosen = mutableListOf<StepCard>()
            val usedIds = mutableSetOf<Int>()
            for (slot in 0 until tier.cardCount) {
                val card = pickFrom(rollWeightedRarity(isGuaranteedSlot = slot == 0), usedIds)
                chosen.add(card)
                usedIds.add(card.id)
            }
            // Put the highest OVR card last for dramatic reveal!
            return chosen.sortedBy { it.ovr }
        }

        /**
         * Pure duplicate-consumption helper for the Daily Card Swap (Mini SBC).
         * Consumes [requiredDupes] extra copies starting from the lowest-rarity duplicates first,
         * never deleting a player's only remaining copy of any card. Returns `null` if insufficient dupes.
         */
        fun consumeDuplicatesFromMap(
            ownedCounts: Map<Int, Int>,
            catalog: List<StepCard>,
            requiredDupes: Int
        ): Map<Int, Int>? {
            if (requiredDupes <= 0) return ownedCounts
            val totalAvailable = ownedCounts.values.sumOf { (it - 1).coerceAtLeast(0) }
            if (totalAvailable < requiredDupes) return null
            val rarityOrder = mapOf(
                StepCardRarity.ACADEMY to 0,
                StepCardRarity.FIRST_TEAM to 1,
                StepCardRarity.CAPTAIN to 2,
                StepCardRarity.ALL_STAR to 3,
                StepCardRarity.STEP_LEGEND to 4
            )
            val catalogById = catalog.associateBy { it.id }
            val result = ownedCounts.toMutableMap()
            var remaining = requiredDupes

            val dupeIdsSorted = result.entries
                .filter { it.value > 1 }
                .sortedWith(
                    compareBy<Map.Entry<Int, Int>> {
                        rarityOrder[catalogById[it.key]?.rarity ?: StepCardRarity.ACADEMY] ?: 0
                    }.thenBy { catalogById[it.key]?.ovr ?: 0 }
                        .thenBy { it.key }
                )

            for (entry in dupeIdsSorted) {
                if (remaining <= 0) break
                val id = entry.key
                val extras = (result[id] ?: 1) - 1
                if (extras <= 0) continue
                val take = minOf(extras, remaining)
                result[id] = (result[id] ?: 1) - take
                remaining -= take
            }
            return if (remaining == 0) result else null
        }

        /**
         * Computes Draft XI Chemistry (0..100) from shared clubs (+8), nationalities (+5), and leagues (+3)
         * across the drafted squad.
         */
        fun computeDraftChemistry(squad: List<StepCard>): Int {
            if (squad.size < 2) return if (squad.isEmpty()) 0 else 10
            var points = 12
            val byClub = squad.groupingBy { it.club.lowercase() }.eachCount()
            val byNation = squad.groupingBy { it.nationality.lowercase() }.eachCount()
            val byLeague = squad.groupingBy { it.league.lowercase() }.eachCount()

            byClub.values.forEach { count -> if (count >= 2) points += (count - 1) * 14 }
            byNation.values.forEach { count -> if (count >= 2) points += (count - 1) * 9 }
            byLeague.values.forEach { count -> if (count >= 2) points += (count - 1) * 5 }

            return points.coerceIn(0, 100)
        }

        /**
         * Keeps Firestore tiny: stores ONLY an integer array `unlockedCards` (e.g. [104, 882, 3190]),
         * sparse `duplicateCounts` (only for cards with 2+ copies), `captainCardId`, `pinnedCardIds`,
         * and numeric counters. Full card metadata is always rendered locally from assets.
         */
        fun toFirestoreMap(
            state: StepCardCollectionState,
            nowMs: Long = System.currentTimeMillis()
        ): Map<String, Any> {
            val unlockedIds = state.unlockedCardIds
            val extraCopiesOnly = state.ownedCardCounts
                .filterValues { it > 1 }
                .entries
                .associate { (k, v) -> k.toString() to v }
            val map = hashMapOf<String, Any>(
                FIELD_UNLOCKED_CARDS to unlockedIds,
                "duplicateCounts" to extraCopiesOnly,
                FIELD_PINNED_CARDS to state.pinnedCardIds.take(StepCardUtility.MAX_PINNED_CARDS),
                "uniqueOwnedCount" to unlockedIds.size,
                "packsOpened" to state.packsOpened,
                "clashWins" to state.clashWins,
                "clashPlayed" to state.clashPlayed,
                "higherLowerBestStreak" to state.higherLowerBestStreak,
                "draftBestScore" to state.draftBestScore,
                "draftWins" to state.draftWins,
                "mysteryBestScore" to state.mysteryBestScore,
                "shootoutWins" to state.shootoutWins,
                "shootoutTopBins" to state.shootoutTopBins,
                "radarWins" to state.radarWins,
                "radarDailyStreak" to state.radarDailyStreak,
                "radarLastDailyDate" to state.radarLastDailyDate,
                "radarLastDailyWon" to state.radarLastDailyWon,
                "radarLastDailyGuesses" to state.radarLastDailyGuesses,
                "updatedAtMs" to nowMs
            )
            state.captainCardId?.let { map[FIELD_CAPTAIN_CARD_ID] = it }
            return map
        }

        fun fromFirestoreMap(raw: Map<String, Any>): StepCardCollectionState {
            val parsedOwned = mutableMapOf<Int, Int>()

            // New tiny schema: unlockedCards: [104, 882, 3190] + sparse duplicateCounts
            (raw[FIELD_UNLOCKED_CARDS] as? List<*>)?.forEach { entry ->
                val id = (entry as? Number)?.toInt()
                if (id != null && id > 0) {
                    parsedOwned[id] = 1
                }
            }
            (raw["duplicateCounts"] as? Map<*, *>)?.forEach { (k, v) ->
                val id = k?.toString()?.toIntOrNull()
                val cnt = (v as? Number)?.toInt()
                if (id != null && cnt != null && cnt > 1) {
                    parsedOwned[id] = cnt
                }
            }

            // Backward compatibility with legacy ownedCardCounts map
            (raw["ownedCardCounts"] as? Map<*, *>)?.forEach { (k, v) ->
                val id = k?.toString()?.toIntOrNull()
                val cnt = (v as? Number)?.toInt()
                if (id != null && cnt != null && cnt > 0) {
                    parsedOwned[id] = maxOf(parsedOwned[id] ?: 0, cnt)
                }
            }

            val rawCaptain = (raw[FIELD_CAPTAIN_CARD_ID] as? Number)?.toInt()
                ?.takeIf { (parsedOwned[it] ?: 0) > 0 }
            val rawPinned = (raw[FIELD_PINNED_CARDS] as? List<*>)
                ?.mapNotNull { (it as? Number)?.toInt() }
                ?.filter { (parsedOwned[it] ?: 0) > 0 }
                ?.distinct()
                ?.take(StepCardUtility.MAX_PINNED_CARDS)
                .orEmpty()

            return StepCardCollectionState(
                ownedCardCounts = parsedOwned,
                packsOpened = (raw["packsOpened"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                clashWins = (raw["clashWins"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                clashPlayed = (raw["clashPlayed"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                higherLowerBestStreak = (raw["higherLowerBestStreak"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                draftBestScore = (raw["draftBestScore"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                draftWins = (raw["draftWins"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                mysteryBestScore = (raw["mysteryBestScore"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                shootoutWins = (raw["shootoutWins"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                shootoutTopBins = (raw["shootoutTopBins"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                radarWins = (raw["radarWins"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                radarDailyStreak = (raw["radarDailyStreak"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                radarLastDailyDate = (raw["radarLastDailyDate"] as? String).orEmpty(),
                radarLastDailyWon = (raw["radarLastDailyWon"] as? Boolean) ?: false,
                radarLastDailyGuesses = (raw["radarLastDailyGuesses"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0,
                captainCardId = rawCaptain,
                pinnedCardIds = rawPinned
            )
        }

        // Minimal safety fallback if stepcards.json is ever missing
        private val fallbackStarterCards: List<StepCard> = listOf(
            StepCard(
                id = 90001, name = "Bruno Fernandes", shortName = "B. Fernandes",
                nationality = "Portugal", age = 30, club = "Manchester United", league = "Premier League",
                position = "MID", shirtNumber = 8, ovr = 88, rarity = StepCardRarity.STEP_LEGEND,
                stats = StepCardStats(84, 92, 87, 68, 82, 89),
                seasonTotals = StepCardSeasonTotals(36, 3050, 10, 11)
            ),
            StepCard(
                id = 90002, name = "K. Trippier", shortName = "K. Trippier",
                nationality = "England", age = 34, club = "Newcastle", league = "Premier League",
                position = "DEF", shirtNumber = 2, ovr = 83, rarity = StepCardRarity.ALL_STAR,
                stats = StepCardStats(55, 84, 72, 84, 78, 76),
                seasonTotals = StepCardSeasonTotals(25, 1310, 0, 3)
            ),
            StepCard(
                id = 90003, name = "M. Akanji", shortName = "M. Akanji",
                nationality = "Switzerland", age = 29, club = "Manchester City", league = "Premier League",
                position = "DEF", shirtNumber = 25, ovr = 80, rarity = StepCardRarity.CAPTAIN,
                stats = StepCardStats(50, 74, 71, 83, 82, 76),
                seasonTotals = StepCardSeasonTotals(28, 2020, 0, 0)
            )
        )
    }
}
