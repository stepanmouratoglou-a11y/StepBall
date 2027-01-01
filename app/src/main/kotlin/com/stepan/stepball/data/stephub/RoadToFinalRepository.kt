package com.stepan.stepball.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

/**
 * A permanent Season Cup Trophy unlocked by conquering Stage 5 (Final) in Road to the Final,
 * showcased inside the user's Profile Trophy Cabinet.
 */
data class CupTrophy(
    val id: String,
    val seasonNumber: Int,
    val cupName: String,
    val finalVenue: String,
    val earnedAtMs: Long
)

data class RoadToFinalState(
    val seasonNumber: Int = 1,
    val cupName: String = "CHAMPIONS CUP",
    val seasonStartedAtMs: Long = 0L,
    val stageThemeIds: List<String> = emptyList(), // 5 theme IDs ordered Stage 1 (Group) .. Stage 5 (Final)
    val stageBestTrophies: Map<Int, Int> = emptyMap(), // stageIndex (0..4) -> best trophies earned (0..60)
    val attemptedStages: Set<Int> = emptySet(), // stage indices played at least once in this tournament
    val retriesUsed: Int = 0, // max 2 retries per tournament (Stage 1 replays are free!)
    val freeRefreshAvailable: Boolean = true, // 1 free manual bracket refresh
    val winRefreshAvailable: Boolean = false, // 1 extra refresh recharged each time you win the tournament
    val cupGrandPrizeClaimed: Boolean = false,
    val unlockedCupTrophies: List<CupTrophy> = emptyList()
) {
    val refreshesAvailable: Int
        get() = (if (freeRefreshAvailable) 1 else 0) + (if (winRefreshAvailable) 1 else 0)

    val canManualRefresh: Boolean
        get() = refreshesAvailable > 0

    val retriesRemaining: Int
        get() = (RoadToFinalRepository.MAX_RETRIES_PER_TOURNAMENT - retriesUsed).coerceAtLeast(0)

    val canRetry: Boolean
        get() = retriesRemaining > 0

    /**
     * Stage 1 (Group Stage) is forgiving: replaying it never consumes a knockout retry so new
     * players build momentum without frustration. Knockout stages (R16..Final) share the 2-retry cap.
     */
    fun isRetryForStage(stageIndex: Int): Boolean =
        stageIndex > 0 && stageIndex in attemptedStages

    fun canPlayStage(stageIndex: Int): Boolean {
        if (!isStageUnlocked(stageIndex)) return false
        return if (isRetryForStage(stageIndex)) canRetry else true
    }

    val isEliminated: Boolean
        get() = !isTournamentWon && isRetryForStage(currentStageIndex) && !canRetry

    val completedStageCount: Int
        get() = RoadStageTier.entries.indices.count { idx ->
            isStageCompleted(idx)
        }

    fun trophiesForStage(stageIndex: Int): Int = stageBestTrophies[stageIndex] ?: 0

    fun isStageCompleted(stageIndex: Int): Boolean {
        val tier = RoadStageTier.entries.getOrNull(stageIndex) ?: return false
        return trophiesForStage(stageIndex) >= tier.requiredTrophies
    }

    fun isStageUnlocked(stageIndex: Int): Boolean {
        if (stageIndex == 0) return true
        return isStageCompleted(stageIndex - 1)
    }

    val currentStageIndex: Int
        get() {
            for (i in 0..4) {
                if (!isStageCompleted(i)) return i
            }
            return 4
        }

    val isTournamentWon: Boolean
        get() = completedStageCount == 5

    val progressFraction: Float
        get() = (completedStageCount / 5f).coerceIn(0f, 1f)

    val progressPercent: Int
        get() = (progressFraction * 100).toInt()

    val currentStageDisplayName: String
        get() = if (isTournamentWon) {
            "Champion!"
        } else {
            when (currentStageIndex) {
                0 -> "Group Stage"
                1 -> "Round of 16"
                2 -> "Quarter-Final"
                3 -> "Semi-Final"
                else -> "Final"
            }
        }

    val stageSummaryText: String
        get() = if (isTournamentWon) {
            "Stage 5 / 5 • $cupName Won!"
        } else {
            "Stage ${currentStageIndex + 1} / 5 • $currentStageDisplayName"
        }

    fun nextRefreshMillis(nowMs: Long = System.currentTimeMillis()): Long {
        if (seasonStartedAtMs <= 0L) return RoadToFinalRepository.WEEKLY_REFRESH_MS
        val elapsed = (nowMs - seasonStartedAtMs).coerceAtLeast(0L)
        return (RoadToFinalRepository.WEEKLY_REFRESH_MS - elapsed).coerceAtLeast(0L)
    }

    fun isWeeklyRefreshDue(nowMs: Long = System.currentTimeMillis()): Boolean =
        seasonStartedAtMs > 0L && (nowMs - seasonStartedAtMs) >= RoadToFinalRepository.WEEKLY_REFRESH_MS

    fun refreshCountdownLabel(nowMs: Long = System.currentTimeMillis()): String {
        val rem = nextRefreshMillis(nowMs)
        val totalMinutes = (rem / 60_000L).coerceAtLeast(0L)
        val days = totalMinutes / (60L * 24L)
        val hours = (totalMinutes % (60L * 24L)) / 60L
        val mins = totalMinutes % 60L
        return when {
            days > 0L -> "${days}d ${hours}h"
            hours > 0L -> "${hours}h ${mins}m"
            else -> "${mins.coerceAtLeast(1)}m"
        }
    }

    fun themeForStage(stageIndex: Int): RoadThemePack {
        val id = stageThemeIds.getOrNull(stageIndex)
        return id?.let { findRoadThemePack(it) }
            ?: roadToFinalThemePacks[stageIndex % roadToFinalThemePacks.size]
    }
}

data class StageCompletionOutcome(
    val awardedWalletTrophies: Int,
    val stageXpAwarded: Int,
    val qualifiedStage: Boolean,
    val newlyWonCup: Boolean,
    val unlockedCupTrophy: CupTrophy?
)

/**
 * Persists the player's weekly 7-day Road to the Final tournament bracket, retry budget,
 * and permanent unlocked Season Cup Trophies both locally and in real-time Firestore (`users/{uid}.roadToFinal`).
 */
class RoadToFinalRepository(
    context: Context,
    private val firestoreProvider: () -> FirebaseFirestore? = {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(loadOrInitialize())
    val state: StateFlow<RoadToFinalState> = _state.asStateFlow()

    private var boundUid: String? = null
    private var remoteListener: ListenerRegistration? = null

    /**
     * Attaches a real-time Firestore listener to `users/{uid}` so Road to the Final progress
     * and Cup Trophies stay synced across devices and visible in Firebase Console.
     */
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
                    Log.w(TAG, "RoadToFinal listener error for uid=$cleanUid", error)
                    return@addSnapshotListener
                }
                val nowMs = System.currentTimeMillis()
                @Suppress("UNCHECKED_CAST")
                val remoteMap = snapshot?.get(FIELD_ROAD_TO_FINAL) as? Map<String, Any>
                if (remoteMap != null) {
                    val parsed = fromFirestoreMap(remoteMap, nowMs = nowMs)
                    if (parsed.isWeeklyRefreshDue(nowMs)) {
                        val refreshed = createAndSaveFreshSeason(
                            seasonNumber = parsed.seasonNumber + 1,
                            nowMs = nowMs,
                            existingCupTrophies = parsed.unlockedCupTrophies,
                            ownerUid = cleanUid
                        )
                        _state.value = refreshed
                        syncStateToFirestore(cleanUid, refreshed)
                    } else {
                        persistLocal(parsed, ownerUid = cleanUid)
                        _state.value = parsed
                    }
                } else {
                    // Firestore does not have roadToFinal yet: migrate local guest progress if same owner,
                    // otherwise initialize a fresh Season 1 bracket for this newly switched account.
                    val lastOwner = prefs.getString(KEY_OWNER_UID, null)
                    val seedState = if (lastOwner.isNullOrBlank() || lastOwner == cleanUid) {
                        _state.value
                    } else {
                        createAndSaveFreshSeason(
                            seasonNumber = 1,
                            nowMs = nowMs,
                            existingCupTrophies = emptyList(),
                            ownerUid = cleanUid
                        )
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

    private fun syncStateToFirestore(uid: String?, targetState: RoadToFinalState) {
        if (uid.isNullOrBlank()) return
        val firestore = firestoreProvider() ?: return
        val payload = hashMapOf<String, Any>(
            FIELD_ROAD_TO_FINAL to toFirestoreMap(targetState),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .set(payload, SetOptions.merge())
            .addOnFailureListener { err ->
                Log.w(TAG, "Failed to sync RoadToFinal to Firestore for uid=$uid", err)
            }
    }

    private fun persistLocal(target: RoadToFinalState, ownerUid: String? = boundUid) {
        val editor = prefs.edit()
            .putInt(KEY_SEASON, target.seasonNumber)
            .putString(KEY_CUP_NAME, target.cupName)
            .putLong(KEY_SEASON_START_MS, target.seasonStartedAtMs)
            .putString(KEY_THEME_IDS, target.stageThemeIds.joinToString(","))
            .putInt(KEY_RETRIES_USED, target.retriesUsed)
            .putBoolean(KEY_FREE_REFRESH, target.freeRefreshAvailable)
            .putBoolean(KEY_WIN_REFRESH, target.winRefreshAvailable)
            .putString(KEY_ATTEMPTED_STAGES, target.attemptedStages.sorted().joinToString(","))
            .putBoolean(KEY_PRIZE_CLAIMED, target.cupGrandPrizeClaimed)
            .putString(KEY_UNLOCKED_CUPS, serializeCupTrophies(target.unlockedCupTrophies))
        if (!ownerUid.isNullOrBlank()) {
            editor.putString(KEY_OWNER_UID, ownerUid)
        }
        for (i in 0..4) {
            editor.putInt("$KEY_STAGE_TROPHIES_PREFIX$i", target.stageBestTrophies[i] ?: 0)
        }
        editor.apply()
    }

    private fun loadOrInitialize(nowMs: Long = System.currentTimeMillis()): RoadToFinalState {
        val savedSeason = prefs.getInt(KEY_SEASON, 1).coerceAtLeast(1)
        val savedStartMs = prefs.getLong(KEY_SEASON_START_MS, 0L)
        val savedTrophiesList = loadCupTrophies()

        // Auto-refresh every 7 days into the next Weekly Cup!
        if (savedStartMs > 0L && (nowMs - savedStartMs) >= WEEKLY_REFRESH_MS) {
            return createAndSaveFreshSeason(
                seasonNumber = savedSeason + 1,
                nowMs = nowMs,
                existingCupTrophies = savedTrophiesList
            )
        }

        val rawIds = prefs.getString(KEY_THEME_IDS, null)
            ?.split(",")
            ?.map { it.trim() }
            ?.filter { it.isNotBlank() && findRoadThemePack(it) != null }
            .orEmpty()

        val themeIds = if (rawIds.size == 5) {
            rawIds
        } else {
            val fresh = generateRoadBracketThemeIds(Random(System.nanoTime()))
            prefs.edit().putString(KEY_THEME_IDS, fresh.joinToString(",")).apply()
            fresh
        }

        val effectiveStartMs = if (savedStartMs > 0L) {
            savedStartMs
        } else {
            prefs.edit().putLong(KEY_SEASON_START_MS, nowMs).apply()
            nowMs
        }

        val cupName = prefs.getString(KEY_CUP_NAME, null)
            ?.takeIf { it.isNotBlank() }
            ?: cupNameForSeason(savedSeason)
        val claimed = prefs.getBoolean(KEY_PRIZE_CLAIMED, false)
        val retriesUsed = prefs.getInt(KEY_RETRIES_USED, 0).coerceIn(0, MAX_RETRIES_PER_TOURNAMENT)
        val freeRefresh = prefs.getBoolean(KEY_FREE_REFRESH, true)
        val winRefresh = prefs.getBoolean(KEY_WIN_REFRESH, false)
        val attemptedStages = prefs.getString(KEY_ATTEMPTED_STAGES, null)
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.toSet()
            .orEmpty()
        val stageTrophies = (0..4).associateWith { idx ->
            prefs.getInt("$KEY_STAGE_TROPHIES_PREFIX$idx", 0)
        }

        return RoadToFinalState(
            seasonNumber = savedSeason,
            cupName = cupName,
            seasonStartedAtMs = effectiveStartMs,
            stageThemeIds = themeIds,
            stageBestTrophies = stageTrophies,
            attemptedStages = attemptedStages,
            retriesUsed = retriesUsed,
            freeRefreshAvailable = freeRefresh,
            winRefreshAvailable = winRefresh,
            cupGrandPrizeClaimed = claimed,
            unlockedCupTrophies = savedTrophiesList
        )
    }

    /**
     * Checks if 7 days have elapsed since the active season started; if so, refreshes automatically.
     */
    fun refreshIfWeeklyCycleElapsed(nowMs: Long = System.currentTimeMillis()) {
        if (_state.value.isWeeklyRefreshDue(nowMs)) {
            val refreshed = createAndSaveFreshSeason(
                seasonNumber = _state.value.seasonNumber + 1,
                nowMs = nowMs,
                existingCupTrophies = _state.value.unlockedCupTrophies,
                ownerUid = boundUid
            )
            _state.value = refreshed
            syncStateToFirestore(boundUid, refreshed)
        }
    }

    /**
     * Attempts to enter [stageIndex].
     * Stage 1 (Group Stage) replays are always free; knockout stages (R16..Final) share
     * the strict [MAX_RETRIES_PER_TOURNAMENT] = 2 retry cap.
     */
    fun beginStageAttempt(stageIndex: Int): Boolean {
        val current = _state.value
        if (!current.canPlayStage(stageIndex)) return false

        val isKnockoutRetry = current.isRetryForStage(stageIndex)
        val nextRetriesUsed = if (isKnockoutRetry) {
            (current.retriesUsed + 1).coerceAtMost(MAX_RETRIES_PER_TOURNAMENT)
        } else {
            current.retriesUsed
        }
        val nextAttempted = current.attemptedStages + stageIndex

        val updated = current.copy(
            attemptedStages = nextAttempted,
            retriesUsed = nextRetriesUsed
        )
        persistLocal(updated)
        _state.value = updated
        syncStateToFirestore(boundUid, updated)
        return true
    }

    /**
     * Records a completed stage attempt, credits new trophies & Cup Trophy unlock if Final was won.
     */
    fun recordStageResult(
        stageIndex: Int,
        correctAnswers: Int,
        earnedTrophies: Int,
        nowMs: Long = System.currentTimeMillis()
    ): StageCompletionOutcome {
        val current = _state.value
        val tier = RoadStageTier.entries.getOrElse(stageIndex) { RoadStageTier.GROUP_STAGE }
        val previousBest = current.trophiesForStage(stageIndex)
        val improvedBest = maxOf(previousBest, earnedTrophies)
        val deltaWalletTrophies = (improvedBest - previousBest).coerceAtLeast(0)
        val qualifiedStage = earnedTrophies >= tier.requiredTrophies

        val updatedMap = current.stageBestTrophies.toMutableMap().apply {
            this[stageIndex] = improvedBest
        }

        val provisional = current.copy(stageBestTrophies = updatedMap)
        val newlyWonCup = provisional.isTournamentWon && !current.cupGrandPrizeClaimed

        var newlyUnlockedCup: CupTrophy? = null
        val updatedCupList = if (newlyWonCup) {
            val trophy = CupTrophy(
                id = "cup_s${current.seasonNumber}_$nowMs",
                seasonNumber = current.seasonNumber,
                cupName = current.cupName,
                finalVenue = current.themeForStage(4).venueTag,
                earnedAtMs = nowMs
            )
            newlyUnlockedCup = trophy
            (listOf(trophy) + current.unlockedCupTrophies).take(24)
        } else {
            current.unlockedCupTrophies
        }

        val finalState = provisional.copy(
            cupGrandPrizeClaimed = current.cupGrandPrizeClaimed || newlyWonCup,
            winRefreshAvailable = current.winRefreshAvailable || newlyWonCup,
            unlockedCupTrophies = updatedCupList
        )

        persistLocal(finalState)
        _state.value = finalState
        syncStateToFirestore(boundUid, finalState)

        val bonusTrophies = if (newlyWonCup) GRAND_PRIZE_BONUS_TROPHIES else 0
        val stageXp = if (qualifiedStage) {
            tier.stageBonusXp
        } else {
            (correctAnswers * 10).coerceAtLeast(10)
        }

        return StageCompletionOutcome(
            awardedWalletTrophies = deltaWalletTrophies + bonusTrophies,
            stageXpAwarded = stageXp,
            qualifiedStage = qualifiedStage,
            newlyWonCup = newlyWonCup,
            unlockedCupTrophy = newlyUnlockedCup
        )
    }

    /**
     * Unlocks a special milestone trophy (e.g. from upgrading to the 90,000-seat Iconic Arena
     * in Build Your Own Club) inside the player's permanent Profile Trophy Cabinet.
     */
    fun unlockMilestoneTrophy(trophy: CupTrophy): Boolean {
        val current = _state.value
        if (current.unlockedCupTrophies.any { it.id == trophy.id }) return false
        val updatedList = (listOf(trophy) + current.unlockedCupTrophies).take(24)
        val updated = current.copy(unlockedCupTrophies = updatedList)
        persistLocal(updated)
        _state.value = updated
        syncStateToFirestore(boundUid, updated)
        return true
    }

    /**
     * Uses 1 manual bracket refresh charge (Free Refresh first, then Tournament-Win Refresh)
     * to draw 5 fresh random Road to the Final quizzes & reset the current tournament run.
     */
    fun useManualRefresh(nowMs: Long = System.currentTimeMillis()): Boolean {
        val current = _state.value
        if (!current.canManualRefresh) return false
        val nextFree = if (current.freeRefreshAvailable) false else current.freeRefreshAvailable
        val nextWin = if (current.freeRefreshAvailable) current.winRefreshAvailable else false
        val freshThemes = generateRoadBracketThemeIds(Random(System.nanoTime()))
        val updated = current.copy(
            stageThemeIds = freshThemes,
            stageBestTrophies = (0..4).associateWith { 0 },
            attemptedStages = emptySet(),
            retriesUsed = 0,
            cupGrandPrizeClaimed = false,
            freeRefreshAvailable = nextFree,
            winRefreshAvailable = nextWin
        )
        persistLocal(updated)
        _state.value = updated
        syncStateToFirestore(boundUid, updated)
        return true
    }

    /**
     * Immediately starts the next Cup Draw (rotating Cup name + 5 fresh random themes + fresh 7-day cycle).
     */
    fun startNewSeasonDraw(nowMs: Long = System.currentTimeMillis()) {
        val current = _state.value
        val fresh = createAndSaveFreshSeason(
            seasonNumber = current.seasonNumber + 1,
            nowMs = nowMs,
            existingCupTrophies = current.unlockedCupTrophies,
            ownerUid = boundUid,
            freeRefreshAvailable = current.freeRefreshAvailable,
            winRefreshAvailable = current.winRefreshAvailable
        )
        _state.value = fresh
        syncStateToFirestore(boundUid, fresh)
    }

    private fun createAndSaveFreshSeason(
        seasonNumber: Int,
        nowMs: Long,
        existingCupTrophies: List<CupTrophy>,
        ownerUid: String? = boundUid,
        freeRefreshAvailable: Boolean = true,
        winRefreshAvailable: Boolean = false
    ): RoadToFinalState {
        val freshThemes = generateRoadBracketThemeIds(Random(System.nanoTime()))
        val nextCupName = cupNameForSeason(seasonNumber)

        val freshState = RoadToFinalState(
            seasonNumber = seasonNumber,
            cupName = nextCupName,
            seasonStartedAtMs = nowMs,
            stageThemeIds = freshThemes,
            stageBestTrophies = (0..4).associateWith { 0 },
            attemptedStages = emptySet(),
            retriesUsed = 0,
            freeRefreshAvailable = freeRefreshAvailable,
            winRefreshAvailable = winRefreshAvailable,
            cupGrandPrizeClaimed = false,
            unlockedCupTrophies = existingCupTrophies
        )
        persistLocal(freshState, ownerUid = ownerUid)
        return freshState
    }

    private fun loadCupTrophies(): List<CupTrophy> {
        val raw = prefs.getString(KEY_UNLOCKED_CUPS, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return raw.split(";;").mapNotNull { entry ->
            val parts = entry.split("|")
            if (parts.size < 5) return@mapNotNull null
            val season = parts[1].toIntOrNull() ?: return@mapNotNull null
            val earnedAt = parts[4].toLongOrNull() ?: 0L
            CupTrophy(
                id = parts[0],
                seasonNumber = season,
                cupName = parts[2],
                finalVenue = parts[3],
                earnedAtMs = earnedAt
            )
        }
    }

    private fun serializeCupTrophies(list: List<CupTrophy>): String =
        list.joinToString(";;") { cup ->
            val safeCup = cup.cupName.replace("|", " ").replace(";;", " ")
            val safeVenue = cup.finalVenue.replace("|", " ").replace(";;", " ")
            "${cup.id}|${cup.seasonNumber}|$safeCup|$safeVenue|${cup.earnedAtMs}"
        }

    companion object {
        private const val TAG = "RoadToFinalRepository"
        private const val COLLECTION_USERS = "users"
        const val FIELD_ROAD_TO_FINAL = "roadToFinal"

        private const val PREFS_NAME = "stepball_road_to_final"
        private const val KEY_OWNER_UID = "owner_uid"
        private const val KEY_SEASON = "season_number"
        private const val KEY_CUP_NAME = "cup_name"
        private const val KEY_SEASON_START_MS = "season_start_ms"
        private const val KEY_THEME_IDS = "stage_theme_ids"
        private const val KEY_PRIZE_CLAIMED = "grand_prize_claimed"
        private const val KEY_RETRIES_USED = "retries_used"
        private const val KEY_FREE_REFRESH = "free_refresh_available"
        private const val KEY_WIN_REFRESH = "win_refresh_available"
        private const val KEY_ATTEMPTED_STAGES = "attempted_stages"
        private const val KEY_UNLOCKED_CUPS = "unlocked_cup_trophies"
        private const val KEY_STAGE_TROPHIES_PREFIX = "stage_best_trophies_"

        const val WEEKLY_REFRESH_MS = 7L * 24L * 60L * 60L * 1000L
        const val MAX_RETRIES_PER_TOURNAMENT = 2
        const val TROPHIES_PER_CORRECT_ANSWER = 10
        const val GRAND_PRIZE_XP = 500
        const val GRAND_PRIZE_BONUS_TROPHIES = 150

        private val WEEKLY_CUP_ROTATION = listOf(
            "CHAMPIONS CUP",
            "EUROPA CUP",
            "WORLD CUP CLASSICS",
            "SUPER CUP ELITE",
            "CONTINENTAL LEGENDS"
        )

        fun cupNameForSeason(seasonNumber: Int): String =
            WEEKLY_CUP_ROTATION[(seasonNumber - 1).coerceAtLeast(0) % WEEKLY_CUP_ROTATION.size]

        fun toFirestoreMap(state: RoadToFinalState, nowMs: Long = System.currentTimeMillis()): Map<String, Any> {
            val stageBestMap = (0..4).associate { idx ->
                idx.toString() to (state.stageBestTrophies[idx] ?: 0)
            }
            val trophyMaps = state.unlockedCupTrophies.map { cup ->
                hashMapOf<String, Any>(
                    "id" to cup.id,
                    "seasonNumber" to cup.seasonNumber,
                    "cupName" to cup.cupName,
                    "finalVenue" to cup.finalVenue,
                    "earnedAtMs" to cup.earnedAtMs
                )
            }
            return hashMapOf(
                "seasonNumber" to state.seasonNumber,
                "cupName" to state.cupName,
                "seasonStartedAtMs" to state.seasonStartedAtMs,
                "stageThemeIds" to state.stageThemeIds,
                "stageBestTrophies" to stageBestMap,
                "attemptedStages" to state.attemptedStages.sorted(),
                "retriesUsed" to state.retriesUsed,
                "freeRefreshAvailable" to state.freeRefreshAvailable,
                "winRefreshAvailable" to state.winRefreshAvailable,
                "completedStageCount" to state.completedStageCount,
                "progressPercent" to state.progressPercent,
                "cupGrandPrizeClaimed" to state.cupGrandPrizeClaimed,
                "unlockedCupCount" to state.unlockedCupTrophies.size,
                "unlockedCupTrophies" to trophyMaps,
                "updatedAtMs" to nowMs
            )
        }

        fun fromFirestoreMap(
            raw: Map<String, Any>,
            nowMs: Long = System.currentTimeMillis()
        ): RoadToFinalState {
            val seasonNumber = (raw["seasonNumber"] as? Number)?.toInt()?.coerceAtLeast(1) ?: 1
            val cupName = (raw["cupName"] as? String)?.takeIf { it.isNotBlank() }
                ?: cupNameForSeason(seasonNumber)
            val seasonStartedAtMs = (raw["seasonStartedAtMs"] as? Number)?.toLong()
                ?.takeIf { it > 0L } ?: nowMs

            val parsedThemeIds = (raw["stageThemeIds"] as? List<*>)
                ?.filterIsInstance<String>()
                ?.filter { findRoadThemePack(it) != null }
                .orEmpty()
            val themeIds = if (parsedThemeIds.size == 5) {
                parsedThemeIds
            } else {
                generateRoadBracketThemeIds(Random(seasonStartedAtMs))
            }

            val rawStageBest = raw["stageBestTrophies"] as? Map<*, *>
            val stageBest = (0..4).associateWith { idx ->
                val value = rawStageBest?.get(idx.toString()) ?: rawStageBest?.get(idx)
                (value as? Number)?.toInt()?.coerceAtLeast(0) ?: 0
            }

            val attemptedStages = (raw["attemptedStages"] as? List<*>)
                ?.mapNotNull { (it as? Number)?.toInt() }
                ?.filter { it in 0..4 }
                ?.toSet()
                .orEmpty()

            val retriesUsed = (raw["retriesUsed"] as? Number)?.toInt()
                ?.coerceIn(0, MAX_RETRIES_PER_TOURNAMENT) ?: 0
            val freeRefresh = raw["freeRefreshAvailable"] as? Boolean ?: true
            val winRefresh = raw["winRefreshAvailable"] as? Boolean ?: false
            val grandPrizeClaimed = raw["cupGrandPrizeClaimed"] as? Boolean ?: false

            val cupTrophies = (raw["unlockedCupTrophies"] as? List<*>)
                ?.mapNotNull { entry ->
                    val map = entry as? Map<*, *> ?: return@mapNotNull null
                    val id = map["id"] as? String ?: return@mapNotNull null
                    val cupSeason = (map["seasonNumber"] as? Number)?.toInt() ?: 1
                    val name = map["cupName"] as? String ?: return@mapNotNull null
                    val venue = map["finalVenue"] as? String ?: ""
                    val earnedAt = (map["earnedAtMs"] as? Number)?.toLong() ?: 0L
                    CupTrophy(
                        id = id,
                        seasonNumber = cupSeason,
                        cupName = name,
                        finalVenue = venue,
                        earnedAtMs = earnedAt
                    )
                }
                ?.take(24)
                .orEmpty()

            return RoadToFinalState(
                seasonNumber = seasonNumber,
                cupName = cupName,
                seasonStartedAtMs = seasonStartedAtMs,
                stageThemeIds = themeIds,
                stageBestTrophies = stageBest,
                attemptedStages = attemptedStages,
                retriesUsed = retriesUsed,
                freeRefreshAvailable = freeRefresh,
                winRefreshAvailable = winRefresh,
                cupGrandPrizeClaimed = grandPrizeClaimed,
                unlockedCupTrophies = cupTrophies
            )
        }
    }
}
