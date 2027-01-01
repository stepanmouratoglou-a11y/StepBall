package com.stepan.stepball.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.model.StepCrownDivision
import com.stepan.stepball.model.StepCrownLeaderboardEntry
import com.stepan.stepball.model.StepCrownMatchDelta
import com.stepan.stepball.model.StepCrownSeasonClock
import com.stepan.stepball.model.StepCrownsState
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow
import java.time.LocalDate

/**
 * Manages StepHub Ranked StepCrowns, 1-month seasonal resets, Legendary floor protection,
 * Daily First-Win 2x Surge, Daily Crown Shield, and the live StepHub Ranked Leaderboard in Firestore.
 *
 * Stored directly on `users/{uid}` (`stepCrowns`, `stepCrownsSeasonId`, `stepCrownsLegendaryLocked`, etc.)
 * so it works immediately with existing Firestore Security Rules.
 */
class StepCrownsRepository(
    context: Context,
    private val firestoreProvider: () -> FirebaseFirestore? = {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(reconcileSeason(loadLocal()))
    val state: StateFlow<StepCrownsState> = _state.asStateFlow()

    private var boundUid: String? = null
    private var userListener: ListenerRegistration? = null

    fun bindUser(uid: String?) {
        val cleanUid = uid?.takeIf { it.isNotBlank() }
        if (cleanUid == boundUid && (cleanUid == null || userListener != null)) return
        unbindUser()
        boundUid = cleanUid ?: return

        val firestore = firestoreProvider() ?: return
        userListener = firestore.collection(COLLECTION_USERS)
            .document(cleanUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "StepCrowns listener error for uid=$cleanUid", error)
                    return@addSnapshotListener
                }
                val hasRemote = snapshot != null && snapshot.exists() &&
                    (CROWN_FIELD_KEYS.any { snapshot.contains(it) } || snapshot.contains(FIELD_TROPHIES))
                if (hasRemote) {
                    val parsed = fromFirestoreFields(snapshot!!)
                    val reconciled = reconcileSeason(parsed)
                    persistLocal(reconciled, ownerUid = cleanUid)
                    _state.value = reconciled
                    val remoteTrophies = parseNumeric(snapshot.get(FIELD_TROPHIES)) ?: -1
                    val remoteCrowns = parseNumeric(snapshot.get(FIELD_CROWNS)) ?: -1
                    val needsSync = reconciled.seasonId != parsed.seasonId ||
                        snapshot.getString(FIELD_SEASON_ID).isNullOrBlank() ||
                        snapshot.getString(FIELD_DIVISION) != reconciled.division.title ||
                        remoteCrowns != reconciled.crowns ||
                        remoteTrophies != reconciled.crowns
                    if (needsSync) {
                        syncToFirestore(cleanUid, reconciled)
                    }
                } else {
                    val lastOwner = prefs.getString(KEY_OWNER_UID, null)
                    val seed = if (lastOwner.isNullOrBlank() || lastOwner == cleanUid) {
                        reconcileSeason(_state.value)
                    } else {
                        StepCrownsState()
                    }
                    persistLocal(seed, ownerUid = cleanUid)
                    _state.value = seed
                    syncToFirestore(cleanUid, seed)
                }
            }
    }

    fun unbindUser() {
        userListener?.remove()
        userListener = null
        boundUid = null
    }

    /**
     * Real-time StepHub Ranked Leaderboard observing all players active in the current 1-month season.
     */
    fun observeStepHubLeaderboard(currentUid: String?): Flow<List<StepCrownLeaderboardEntry>> = callbackFlow {
        val firestore = firestoreProvider()
        if (firestore == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val activeSeason = StepCrownSeasonClock.currentSeasonId()
        val registration = firestore.collection(COLLECTION_USERS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "StepHub leaderboard listener error", error)
                    return@addSnapshotListener
                }
                val entries = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    val show = doc.getBoolean("showOnLeaderboard") ?: true
                    val isMe = currentUid != null && doc.id == currentUid
                    if (!show && !isMe) return@mapNotNull null

                    val rawSeason = doc.getString(FIELD_SEASON_ID)?.takeIf { it.isNotBlank() }
                    val docSeason = rawSeason ?: activeSeason
                    val docGames = readIntField(doc, FIELD_GAMES_PLAYED)
                    val rawCrowns = readCrownsField(doc)
                    val rawAllTime = maxOf(readIntField(doc, FIELD_ALL_TIME_CROWNS), rawCrowns)
                    val currentYear = LocalDate.now().year
                    val seasonYearFromId = rawSeason?.substringBefore("-")?.toIntOrNull()?.takeIf { it >= 2024 }
                    val rawAnnualYear = readIntField(doc, FIELD_ANNUAL_YEAR).let {
                        if (it >= 2024) it else seasonYearFromId ?: currentYear
                    }
                    val rawAnnual = readIntField(doc, FIELD_ANNUAL_CROWNS).let {
                        if (it > 0) it else maxOf(rawAllTime, rawCrowns)
                    }
                    val rawPrevYear = readIntField(doc, FIELD_PREV_YEAR)
                    val rawPrevYearCrowns = readIntField(doc, FIELD_PREV_YEAR_CROWNS)
                    val inCurrentSeason = docSeason == activeSeason && (docGames > 0 || rawCrowns > 0)
                    if (!inCurrentSeason && rawAllTime <= 0 && rawAnnual <= 0 && !isMe) return@mapNotNull null

                    val effectiveCrowns = if (docSeason == activeSeason) rawCrowns.coerceAtLeast(0) else 0
                    val effectiveLocked = if (docSeason == activeSeason) {
                        (doc.getBoolean(FIELD_LEGENDARY_LOCKED) ?: false) ||
                            effectiveCrowns >= StepCrownDivision.LEGENDARY.minCrowns
                    } else {
                        false
                    }
                    val displayName = doc.getString("displayName")?.takeIf { it.isNotBlank() } ?: "Player"
                    val username = doc.getString("username")?.trim()?.removePrefix("@").orEmpty()
                    val initials = doc.getString("initials")?.takeIf { it.isNotBlank() }
                        ?: displayName.take(2).uppercase()
                    val photo = doc.getString("profilePhotoData")?.takeIf { it.isNotBlank() }
                    if (photo != null) UserPhotoCache.put(doc.id, photo)

                    StepCrownLeaderboardEntry(
                        uid = doc.id,
                        displayName = displayName,
                        username = username,
                        initials = initials,
                        crowns = effectiveCrowns,
                        allTimeCrowns = rawAllTime,
                        annualCrowns = if (rawAnnualYear == currentYear) maxOf(rawAnnual, effectiveCrowns) else rawAnnual,
                        annualCrownsYear = rawAnnualYear,
                        previousYearCrowns = rawPrevYearCrowns,
                        previousYear = rawPrevYear,
                        legendaryLocked = effectiveLocked,
                        winStreak = if (docSeason == activeSeason) readIntField(doc, FIELD_WIN_STREAK) else 0,
                        gamesPlayed = if (docSeason == activeSeason) docGames else 0,
                        profilePhotoData = photo,
                        isCurrentUser = isMe
                    )
                }.sortedWith(
                    compareByDescending<StepCrownLeaderboardEntry> { it.crowns }
                        .thenByDescending { it.legendaryLocked }
                        .thenByDescending { it.winStreak }
                        .thenBy { it.displayName }
                )
                trySend(entries)
            }
        awaitClose { registration.remove() }
    }

    /**
     * Records a completed StepHub match and applies the StepCrowns reward (25..75 base)
     * minus 10 StepCrowns per wrong answer/mistake, respecting Daily First-Win 2x Surge,
     * Hot Streak bonus, Daily Crown Shield, and Legendary Relegation Immunity!
     */
    fun recordStepHubMatch(
        baseRewardCrowns: Int,
        wrongAnswersCount: Int,
        wonMatch: Boolean,
        todayDate: String = LocalDate.now().toString(),
        currentSeason: String = StepCrownSeasonClock.currentSeasonId()
    ): StepCrownMatchDelta {
        val current = reconcileSeason(_state.value, currentSeason = currentSeason)
        val (updatedState, delta) = applyMatchResult(
            state = current,
            baseRewardCrowns = baseRewardCrowns,
            wrongAnswersCount = wrongAnswersCount,
            wonMatch = wonMatch,
            todayDate = todayDate,
            currentSeason = currentSeason
        )
        persistLocal(updatedState)
        _state.value = updatedState
        syncToFirestore(boundUid, updatedState)
        return delta
    }

    private fun syncToFirestore(uid: String?, state: StepCrownsState) {
        if (uid.isNullOrBlank()) return
        val firestore = firestoreProvider() ?: return
        val updates = toFirestoreFields(state).toMutableMap()
        updates["updatedAt"] = FieldValue.serverTimestamp()
        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .set(updates, SetOptions.merge())
            .addOnFailureListener { err ->
                Log.w(TAG, "Failed to sync StepCrowns to Firestore for uid=$uid", err)
            }
    }

    private fun loadLocal(): StepCrownsState {
        val seasonCrowns = prefs.getInt(KEY_CROWNS, 0).coerceAtLeast(0)
        val storedAllTime = prefs.getInt(KEY_ALL_TIME_CROWNS, seasonCrowns).coerceAtLeast(seasonCrowns)
        val currentYear = LocalDate.now().year
        val annualYear = prefs.getInt(KEY_ANNUAL_YEAR, currentYear).let { if (it >= 2024) it else currentYear }
        val storedAnnual = prefs.getInt(KEY_ANNUAL_CROWNS, storedAllTime).coerceAtLeast(seasonCrowns)
        return StepCrownsState(
            crowns = seasonCrowns,
            allTimeCrowns = storedAllTime,
            annualCrowns = storedAnnual,
            annualCrownsYear = annualYear,
            previousYearCrowns = prefs.getInt(KEY_PREV_YEAR_CROWNS, 0).coerceAtLeast(0),
            previousYear = prefs.getInt(KEY_PREV_YEAR, 0).coerceAtLeast(0),
            seasonId = prefs.getString(KEY_SEASON_ID, null)?.takeIf { it.isNotBlank() }
                ?: StepCrownSeasonClock.currentSeasonId(),
            seasonPeakCrowns = prefs.getInt(KEY_PEAK_CROWNS, 0).coerceAtLeast(0),
            legendaryLocked = prefs.getBoolean(KEY_LEGENDARY_LOCKED, false),
            winStreak = prefs.getInt(KEY_WIN_STREAK, 0).coerceAtLeast(0),
            dailyFirstWinDate = prefs.getString(KEY_DAILY_SURGE_DATE, null).orEmpty(),
            dailyShieldDate = prefs.getString(KEY_DAILY_SHIELD_DATE, null).orEmpty(),
            gamesPlayed = prefs.getInt(KEY_GAMES_PLAYED, 0).coerceAtLeast(0),
            previousSeasonBestTitle = prefs.getString(KEY_PREV_BEST_TITLE, null).orEmpty()
        )
    }

    private fun persistLocal(state: StepCrownsState, ownerUid: String? = boundUid) {
        val editor = prefs.edit()
            .putInt(KEY_CROWNS, state.crowns)
            .putInt(KEY_ALL_TIME_CROWNS, maxOf(state.allTimeCrowns, state.crowns))
            .putInt(KEY_ANNUAL_CROWNS, state.annualCrowns)
            .putInt(KEY_ANNUAL_YEAR, state.annualCrownsYear)
            .putInt(KEY_PREV_YEAR_CROWNS, state.previousYearCrowns)
            .putInt(KEY_PREV_YEAR, state.previousYear)
            .putString(KEY_SEASON_ID, state.seasonId)
            .putInt(KEY_PEAK_CROWNS, state.seasonPeakCrowns)
            .putBoolean(KEY_LEGENDARY_LOCKED, state.legendaryLocked)
            .putInt(KEY_WIN_STREAK, state.winStreak)
            .putString(KEY_DAILY_SURGE_DATE, state.dailyFirstWinDate)
            .putString(KEY_DAILY_SHIELD_DATE, state.dailyShieldDate)
            .putInt(KEY_GAMES_PLAYED, state.gamesPlayed)
            .putString(KEY_PREV_BEST_TITLE, state.previousSeasonBestTitle)
        if (!ownerUid.isNullOrBlank()) {
            editor.putString(KEY_OWNER_UID, ownerUid)
        }
        editor.apply()
    }

    companion object {
        private const val TAG = "StepCrownsRepository"
        private const val COLLECTION_USERS = "users"

        const val MIN_MATCH_CROWNS = 25
        const val MAX_MATCH_CROWNS = 75
        const val WRONG_ANSWER_PENALTY = 10
        const val HOT_STREAK_BONUS = 10
        const val DAILY_SHIELD_MAX_SAVE = 20

        const val FIELD_CROWNS = "stepCrowns"
        const val FIELD_ALL_TIME_CROWNS = "allTimeStepCrowns"
        const val FIELD_ANNUAL_CROWNS = "annualStepCrowns"
        const val FIELD_ANNUAL_YEAR = "annualStepCrownsYear"
        const val FIELD_PREV_YEAR_CROWNS = "previousYearStepCrowns"
        const val FIELD_PREV_YEAR = "previousStepCrownsYear"
        const val FIELD_TROPHIES = "trophies"
        private val CROWN_FIELD_KEYS = listOf("stepCrowns", "StepCrowns", "step_crowns", "crowns", "Crowns")
        const val FIELD_SEASON_ID = "stepCrownsSeasonId"
        const val FIELD_PEAK_CROWNS = "stepCrownsPeak"
        const val FIELD_LEGENDARY_LOCKED = "stepCrownsLegendaryLocked"
        const val FIELD_DIVISION = "stepCrownsDivision"
        const val FIELD_WIN_STREAK = "stepCrownsWinStreak"
        const val FIELD_DAILY_SURGE_DATE = "stepCrownsDailySurgeDate"
        const val FIELD_DAILY_SHIELD_DATE = "stepCrownsDailyShieldDate"
        const val FIELD_GAMES_PLAYED = "stepCrownsGamesPlayed"
        const val FIELD_PREV_BEST_TITLE = "stepCrownsPrevSeasonBest"

        private const val PREFS_NAME = "stepball_step_crowns"
        private const val KEY_OWNER_UID = "owner_uid"
        private const val KEY_CROWNS = "crowns"
        private const val KEY_ALL_TIME_CROWNS = "all_time_crowns"
        private const val KEY_ANNUAL_CROWNS = "annual_crowns"
        private const val KEY_ANNUAL_YEAR = "annual_crowns_year"
        private const val KEY_PREV_YEAR_CROWNS = "prev_year_crowns"
        private const val KEY_PREV_YEAR = "prev_year"
        private const val KEY_SEASON_ID = "season_id"
        private const val KEY_PEAK_CROWNS = "peak_crowns"
        private const val KEY_LEGENDARY_LOCKED = "legendary_locked"
        private const val KEY_WIN_STREAK = "win_streak"
        private const val KEY_DAILY_SURGE_DATE = "daily_surge_date"
        private const val KEY_DAILY_SHIELD_DATE = "daily_shield_date"
        private const val KEY_GAMES_PLAYED = "games_played"
        private const val KEY_PREV_BEST_TITLE = "prev_best_title"

        /**
         * Resets the ranked ladder cleanly when a new 1-month season begins (releasing Legendary lock
         * and awarding a soft-reset head start based on last season's peak division).
         */
        fun reconcileSeason(
            state: StepCrownsState,
            currentSeason: String = StepCrownSeasonClock.currentSeasonId()
        ): StepCrownsState {
            if (state.seasonId == currentSeason) return state
            val prevPeak = maxOf(state.crowns, state.seasonPeakCrowns)
            val prevTitle = if (prevPeak > 0) StepCrownDivision.forCrowns(prevPeak, state.legendaryLocked).title else state.previousSeasonBestTitle
            val startCrowns = StepCrownDivision.softResetCrownsForPreviousPeak(prevPeak)
            val seasonYear = currentSeason.substringBefore("-").toIntOrNull() ?: LocalDate.now().year
            val crossedNewYear = seasonYear > state.annualCrownsYear
            val nextPrevYear = if (crossedNewYear) state.annualCrownsYear else state.previousYear
            val nextPrevYearCrowns = if (crossedNewYear) maxOf(state.annualCrowns, prevPeak) else state.previousYearCrowns
            val nextAnnualCrowns = if (crossedNewYear) startCrowns else maxOf(state.annualCrowns, prevPeak)
            return StepCrownsState(
                crowns = startCrowns,
                allTimeCrowns = maxOf(state.allTimeCrowns, prevPeak),
                annualCrowns = nextAnnualCrowns,
                annualCrownsYear = seasonYear,
                previousYearCrowns = nextPrevYearCrowns,
                previousYear = nextPrevYear,
                seasonId = currentSeason,
                seasonPeakCrowns = startCrowns,
                legendaryLocked = false,
                winStreak = 0,
                dailyFirstWinDate = "",
                dailyShieldDate = "",
                gamesPlayed = 0,
                previousSeasonBestTitle = prevTitle
            )
        }

        /**
         * Pure StepCrowns match calculation:
         * - Base match reward clamped strictly to 25..75 StepCrowns.
         * - Wrong answer penalty = 10 StepCrowns per wrong answer.
         * - Motivation boosts: Daily First-Win Surge (+25 bonus on first win/day),
         *   Hot Streak (+10 bonus at 3+ consecutive wins), Daily Crown Shield (softens up to 20
         *   lost crowns on the first net-negative match each day).
         * - Legendary Floor Protection: Once Legendary (7,500+) is reached in the current 1-month season,
         *   the player can NEVER drop below 7,500 until the season ends!
         */
        fun applyMatchResult(
            state: StepCrownsState,
            baseRewardCrowns: Int,
            wrongAnswersCount: Int,
            wonMatch: Boolean,
            todayDate: String,
            currentSeason: String = StepCrownSeasonClock.currentSeasonId()
        ): Pair<StepCrownsState, StepCrownMatchDelta> {
            val active = reconcileSeason(state, currentSeason)
            val oldCrowns = active.crowns
            val oldDivision = active.division

            val clampedBase = baseRewardCrowns.coerceIn(MIN_MATCH_CROWNS, MAX_MATCH_CROWNS)
            val rawPenalty = wrongAnswersCount.coerceAtLeast(0) * WRONG_ANSWER_PENALTY

            val nextWinStreak = if (wonMatch) active.winStreak + 1 else 0
            val dailySurgeBonus = if (wonMatch && active.isDailyFirstWinAvailable(todayDate)) 25 else 0
            val streakBonus = if (wonMatch && nextWinStreak >= 3) HOT_STREAK_BONUS else 0

            val rawNet = clampedBase + dailySurgeBonus + streakBonus - rawPenalty

            // Daily Crown Shield softens up to 20 lost crowns on your first rough match each day
            val shieldSaved = if (rawNet < 0 && active.isDailyShieldAvailable(todayDate)) {
                minOf(-rawNet, DAILY_SHIELD_MAX_SAVE)
            } else {
                0
            }
            val adjustedNet = rawNet + shieldSaved

            val unclampedNew = (oldCrowns + adjustedNet).coerceAtLeast(0)
            val legendaryFloor = StepCrownDivision.LEGENDARY.minCrowns
            val protectedByFloor = active.legendaryLocked && unclampedNew < legendaryFloor
            val finalCrowns = if (active.legendaryLocked) {
                unclampedNew.coerceAtLeast(legendaryFloor)
            } else {
                unclampedNew
            }

            val nextLegendaryLocked = active.legendaryLocked || finalCrowns >= legendaryFloor
            val newDivision = StepCrownDivision.forCrowns(finalCrowns, nextLegendaryLocked)

            val netDelta = finalCrowns - oldCrowns
            val gained = netDelta.coerceAtLeast(0)
            val nextAllTime = (maxOf(active.allTimeCrowns, oldCrowns) + gained)
                .coerceAtLeast(finalCrowns)
            val currentYear = currentSeason.substringBefore("-").toIntOrNull() ?: LocalDate.now().year
            val nextAnnual = if (active.annualCrownsYear == currentYear) {
                (maxOf(active.annualCrowns, oldCrowns) + gained).coerceAtLeast(finalCrowns)
            } else {
                finalCrowns
            }

            val updated = active.copy(
                crowns = finalCrowns,
                allTimeCrowns = nextAllTime,
                annualCrowns = nextAnnual,
                annualCrownsYear = currentYear,
                seasonPeakCrowns = maxOf(active.seasonPeakCrowns, finalCrowns),
                legendaryLocked = nextLegendaryLocked,
                winStreak = nextWinStreak,
                dailyFirstWinDate = if (dailySurgeBonus > 0) todayDate else active.dailyFirstWinDate,
                dailyShieldDate = if (shieldSaved > 0) todayDate else active.dailyShieldDate,
                gamesPlayed = active.gamesPlayed + 1
            )

            val delta = StepCrownMatchDelta(
                baseEarned = clampedBase,
                wrongPenalty = rawPenalty,
                dailySurgeBonus = dailySurgeBonus,
                streakBonus = streakBonus,
                shieldSaved = shieldSaved,
                netDelta = finalCrowns - oldCrowns,
                oldCrowns = oldCrowns,
                newCrowns = finalCrowns,
                oldDivision = oldDivision,
                newDivision = newDivision,
                promoted = newDivision.rankIndex > oldDivision.rankIndex,
                relegated = newDivision.rankIndex < oldDivision.rankIndex,
                protectedByLegendaryFloor = protectedByFloor
            )
            return updated to delta
        }

        fun toFirestoreFields(state: StepCrownsState): Map<String, Any> = hashMapOf(
            FIELD_CROWNS to state.crowns,
            FIELD_ALL_TIME_CROWNS to maxOf(state.allTimeCrowns, state.crowns),
            FIELD_ANNUAL_CROWNS to maxOf(state.annualCrowns, state.crowns),
            FIELD_ANNUAL_YEAR to state.annualCrownsYear,
            FIELD_PREV_YEAR_CROWNS to state.previousYearCrowns,
            FIELD_PREV_YEAR to state.previousYear,
            FIELD_TROPHIES to state.crowns,
            FIELD_SEASON_ID to state.seasonId,
            FIELD_PEAK_CROWNS to state.seasonPeakCrowns,
            FIELD_LEGENDARY_LOCKED to state.legendaryLocked,
            FIELD_DIVISION to state.division.title,
            FIELD_WIN_STREAK to state.winStreak,
            FIELD_DAILY_SURGE_DATE to state.dailyFirstWinDate,
            FIELD_DAILY_SHIELD_DATE to state.dailyShieldDate,
            FIELD_GAMES_PLAYED to state.gamesPlayed,
            FIELD_PREV_BEST_TITLE to state.previousSeasonBestTitle
        )

        private fun parseNumeric(raw: Any?): Int? = when (raw) {
            is Number -> raw.toInt()
            is String -> raw.trim().toDoubleOrNull()?.toInt()
            else -> null
        }

        private fun readCrownsField(doc: com.google.firebase.firestore.DocumentSnapshot): Int {
            var bestCrown = 0
            var hasExplicitNonZeroCrown = false
            for (key in CROWN_FIELD_KEYS) {
                val v = parseNumeric(doc.get(key))
                if (v != null && v > bestCrown) {
                    bestCrown = v
                    hasExplicitNonZeroCrown = true
                }
            }
            val trophiesVal = parseNumeric(doc.get(FIELD_TROPHIES)) ?: 0
            // Unify Trophies == StepCrowns: if stepCrowns hasn't been earned/set yet (0) while
            // trophies already holds a balance (e.g. 230), inherit it seamlessly!
            return if (hasExplicitNonZeroCrown) {
                maxOf(bestCrown, trophiesVal).coerceAtLeast(0)
            } else {
                trophiesVal.coerceAtLeast(0)
            }
        }

        private fun readIntField(
            doc: com.google.firebase.firestore.DocumentSnapshot,
            primaryKey: String,
            fallbackKey: String? = null
        ): Int {
            val primary = parseNumeric(doc.get(primaryKey))
            if (primary != null) return primary.coerceAtLeast(0)
            if (fallbackKey != null) {
                val fallback = parseNumeric(doc.get(fallbackKey))
                if (fallback != null) return fallback.coerceAtLeast(0)
            }
            return 0
        }

        fun fromFirestoreFields(doc: com.google.firebase.firestore.DocumentSnapshot): StepCrownsState {
            val crownsVal = readCrownsField(doc)
            val allTimeVal = maxOf(readIntField(doc, FIELD_ALL_TIME_CROWNS), crownsVal)
            val currentYear = LocalDate.now().year
            val annualYear = readIntField(doc, FIELD_ANNUAL_YEAR).let { if (it >= 2024) it else currentYear }
            val annualVal = readIntField(doc, FIELD_ANNUAL_CROWNS).let {
                if (it > 0) maxOf(it, crownsVal) else allTimeVal
            }
            val peakVal = maxOf(readIntField(doc, FIELD_PEAK_CROWNS), crownsVal)
            val locked = (doc.getBoolean(FIELD_LEGENDARY_LOCKED) ?: false) ||
                crownsVal >= StepCrownDivision.LEGENDARY.minCrowns
            return StepCrownsState(
                crowns = crownsVal,
                allTimeCrowns = allTimeVal,
                annualCrowns = annualVal,
                annualCrownsYear = annualYear,
                previousYearCrowns = readIntField(doc, FIELD_PREV_YEAR_CROWNS),
                previousYear = readIntField(doc, FIELD_PREV_YEAR),
                seasonId = doc.getString(FIELD_SEASON_ID)?.takeIf { it.isNotBlank() }
                    ?: StepCrownSeasonClock.currentSeasonId(),
                seasonPeakCrowns = peakVal,
                legendaryLocked = locked,
                winStreak = readIntField(doc, FIELD_WIN_STREAK),
                dailyFirstWinDate = doc.getString(FIELD_DAILY_SURGE_DATE).orEmpty(),
                dailyShieldDate = doc.getString(FIELD_DAILY_SHIELD_DATE).orEmpty(),
                gamesPlayed = readIntField(doc, FIELD_GAMES_PLAYED),
                previousSeasonBestTitle = doc.getString(FIELD_PREV_BEST_TITLE).orEmpty()
            )
        }
    }
}
