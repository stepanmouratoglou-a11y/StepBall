package com.stepan.stepball.model

import java.time.LocalDate

/**
 * Snapshot of a crowned (or live January 1st) Annual Step d'Or winner for a specific calendar year.
 * Persisted under the winner's own `users/{uid}.stepDorWins.{year}` and also reconstructed from
 * `trophyCabinet.earned.ballon_dor.yearsWon` + live `users` documents on January 1st.
 */
data class StepDorWinnerRecord(
    val year: Int,
    val uid: String,
    val displayName: String,
    val username: String = "",
    val initials: String = "PL",
    val profilePhotoData: String? = null,
    val yearlyCrowns: Int = 0,
    val totalTrophiesWon: Int = 1,
    val level: Int = 1,
    val accuracyPercent: Int = 0,
    val gamesPlayed: Int = 0,
    val bestStreak: Int = 0,
    val divisionTitle: String = StepCrownDivision.LEGENDARY.title,
    val clubName: String = "",
    val stadiumName: String = "",
    val stepDorTitlesCount: Int = 1,
    val awardedAtMs: Long = 0L,
    val isCurrentUser: Boolean = false
)

/**
 * A player's applause / congratulation sent to a Step d'Or winner for a given [year].
 * Stored on the sender's own `users/{fromUid}.stepDorCongrats.{year}` document so every
 * authenticated player can congratulate the champion without cross-user write permission issues.
 */
data class StepDorCongratulation(
    val fromUid: String,
    val winnerUid: String,
    val year: Int,
    val fromName: String,
    val fromInitials: String,
    val fromPhotoData: String? = null,
    val emoji: String = "👏",
    val message: String = "Standing ovation!",
    val sentAtMs: Long = 0L
)

/**
 * Raw per-user data parsed from a single `users/{uid}` Firestore document for Step d'Or Gala
 * resolution and Hall of Fame assembly.
 */
data class StepDorUserFeedRow(
    val uid: String,
    val displayName: String,
    val username: String,
    val initials: String,
    val profilePhotoData: String? = null,
    val crowns: Int = 0,
    val allTimeCrowns: Int = 0,
    val annualCrowns: Int = 0,
    val annualCrownsYear: Int = 0,
    val previousYearCrowns: Int = 0,
    val previousYear: Int = 0,
    val level: Int = 1,
    val accuracyPercent: Int = 0,
    val gamesPlayed: Int = 0,
    val bestStreak: Int = 0,
    val totalTrophiesWon: Int = 0,
    val divisionTitle: String = "",
    val clubName: String = "",
    val stadiumName: String = "",
    val officialStepDorWins: Map<Int, StepDorWinnerRecord> = emptyMap(),
    val cabinetBallonDorYears: List<Int> = emptyList(),
    val sentCongratsByYear: Map<Int, StepDorCongratulation> = emptyMap()
) {
    fun yearlyCrownsFor(targetYear: Int): Int = when {
        annualCrownsYear == targetYear -> maxOf(annualCrowns, crowns)
        previousYear == targetYear && previousYearCrowns > 0 -> previousYearCrowns
        previousYear == 0 && annualCrownsYear > targetYear -> allTimeCrowns
        else -> 0
    }
}

data class StepDorGalaSnapshot(
    /** Non-null ONLY on January 1st when a winner exists for `now.year - 1`. */
    val activeJan1Winner: StepDorWinnerRecord? = null,
    /** Historical Step d'Or champions sorted by most recent year first (e.g., 2026, 2025, 2024). */
    val previousWinners: List<StepDorWinnerRecord> = emptyList(),
    /** Live congratulations grouped by Step d'Or award year (newest congratulations first). */
    val congratulationsByYear: Map<Int, List<StepDorCongratulation>> = emptyMap(),
    /** True once the initial users collection snapshot has been loaded. */
    val isLoaded: Boolean = false
)

object StepDorGalaRules {
    val QUICK_APPLAUSE_PRESETS: List<Pair<String, String>> = listOf(
        "👏" to "Standing ovation!",
        "🏆" to "Well deserved, Champion!",
        "🐐" to "Absolute G.O.A.T.!",
        "🔥" to "Unstoppable year!"
    )

    /** True strictly on January 1st — when every user entering the app sees the Step d'Or Gala popup. */
    fun isJan1GalaDay(now: LocalDate = LocalDate.now()): Boolean =
        now.monthValue == 1 && now.dayOfMonth == 1

    /**
     * Deterministically resolves:
     * 1. All previous Step d'Or winners (from official `stepDorWins` snapshots and legacy
     *    `trophyCabinet.earned.ballon_dor.yearsWon` records), enriched with live user info.
     * 2. On server-verified January 1st (`verifiedServerDate != null && isJan1GalaDay(verifiedServerDate)`),
     *    guarantees the `verifiedServerDate.year - 1` champion is resolved for ALL users
     *    immediately (even before the winner themselves logs in on January 1st).
     *    Device clock is NEVER trusted — if `verifiedServerDate` is null, `activeJan1Winner` is null.
     * 3. Groups all player congratulations per award year, matching that year's champion.
     */
    fun resolveGalaSnapshot(
        verifiedServerDate: LocalDate?,
        users: List<StepDorUserFeedRow>,
        currentUid: String?
    ): StepDorGalaSnapshot {
        val usersById = users.associateBy { it.uid }
        val winnersByYear = mutableMapOf<Int, StepDorWinnerRecord>()

        // Count total Step d'Or titles per user across official wins + trophy cabinet years
        val titleYearsByUser = mutableMapOf<String, MutableSet<Int>>()
        users.forEach { row ->
            val set = titleYearsByUser.getOrPut(row.uid) { mutableSetOf() }
            set.addAll(row.officialStepDorWins.keys)
            set.addAll(row.cabinetBallonDorYears)
        }

        // 1. Collect officially persisted Step d'Or winner snapshots
        users.forEach { row ->
            row.officialStepDorWins.forEach { (year, stored) ->
                val titles = (titleYearsByUser[row.uid]?.size ?: 1).coerceAtLeast(1)
                val enriched = stored.copy(
                    year = year,
                    uid = row.uid,
                    displayName = row.displayName.ifBlank { stored.displayName },
                    username = row.username.ifBlank { stored.username },
                    initials = row.initials.ifBlank { stored.initials },
                    profilePhotoData = row.profilePhotoData ?: stored.profilePhotoData,
                    yearlyCrowns = maxOf(stored.yearlyCrowns, row.yearlyCrownsFor(year)),
                    totalTrophiesWon = maxOf(stored.totalTrophiesWon, row.totalTrophiesWon, titles),
                    level = maxOf(stored.level, row.level),
                    accuracyPercent = if (stored.accuracyPercent > 0) stored.accuracyPercent else row.accuracyPercent,
                    gamesPlayed = maxOf(stored.gamesPlayed, row.gamesPlayed),
                    bestStreak = maxOf(stored.bestStreak, row.bestStreak),
                    divisionTitle = stored.divisionTitle.ifBlank {
                        row.divisionTitle.ifBlank { StepCrownDivision.forCrowns(row.crowns).title }
                    },
                    clubName = row.clubName.ifBlank { stored.clubName },
                    stadiumName = row.stadiumName.ifBlank { stored.stadiumName },
                    stepDorTitlesCount = titles,
                    isCurrentUser = currentUid != null && row.uid == currentUid
                )
                val existing = winnersByYear[year]
                if (existing == null || enriched.yearlyCrowns > existing.yearlyCrowns) {
                    winnersByYear[year] = enriched
                }
            }
        }

        // 2. Backfill from trophyCabinet.earned.ballon_dor.yearsWon for winners crowned before stepDorWins existed
        users.forEach { row ->
            row.cabinetBallonDorYears.forEach { year ->
                if (year !in winnersByYear) {
                    val titles = (titleYearsByUser[row.uid]?.size ?: 1).coerceAtLeast(1)
                    winnersByYear[year] = buildWinnerFromUserRow(
                        year = year,
                        row = row,
                        yearlyCrowns = maxOf(row.yearlyCrownsFor(year), row.allTimeCrowns, row.crowns),
                        titlesCount = titles,
                        currentUid = currentUid
                    )
                }
            }
        }

        // 3. Strictly on server-verified January 1st, ensure `verifiedServerDate.year - 1` has a live winner for ALL players
        val jan1Winner: StepDorWinnerRecord? = if (verifiedServerDate != null && isJan1GalaDay(verifiedServerDate)) {
            val awardYear = verifiedServerDate.year - 1
            val existingForYear = winnersByYear[awardYear]
            if (existingForYear != null) {
                existingForYear
            } else {
                val topUser = users
                    .filter { it.yearlyCrownsFor(awardYear) > 0 }
                    .maxWithOrNull(
                        compareBy<StepDorUserFeedRow> { it.yearlyCrownsFor(awardYear) }
                            .thenBy { it.allTimeCrowns }
                            .thenBy { it.crowns }
                            .thenBy { it.totalTrophiesWon }
                    )
                if (topUser != null) {
                    val titles = ((titleYearsByUser[topUser.uid]?.toSet().orEmpty()) + awardYear).size
                    val resolved = buildWinnerFromUserRow(
                        year = awardYear,
                        row = topUser,
                        yearlyCrowns = topUser.yearlyCrownsFor(awardYear),
                        titlesCount = titles,
                        currentUid = currentUid
                    )
                    winnersByYear[awardYear] = resolved
                    resolved
                } else {
                    null
                }
            }
        } else {
            null
        }

        val sortedWinners = winnersByYear.values
            .sortedByDescending { it.year }

        // 4. Aggregate all congratulations per year (filtered to the crowned winner of that year)
        val congratsByYear = mutableMapOf<Int, MutableList<StepDorCongratulation>>()
        users.forEach { senderRow ->
            senderRow.sentCongratsByYear.forEach { (year, rawCongrats) ->
                val expectedWinner = winnersByYear[year]
                if (expectedWinner != null && rawCongrats.winnerUid == expectedWinner.uid) {
                    val liveSender = usersById[rawCongrats.fromUid]
                    val enrichedCongrats = rawCongrats.copy(
                        fromName = liveSender?.displayName?.ifBlank { rawCongrats.fromName } ?: rawCongrats.fromName,
                        fromInitials = liveSender?.initials?.ifBlank { rawCongrats.fromInitials } ?: rawCongrats.fromInitials,
                        fromPhotoData = liveSender?.profilePhotoData ?: rawCongrats.fromPhotoData
                    )
                    congratsByYear.getOrPut(year) { mutableListOf() }.add(enrichedCongrats)
                }
            }
        }
        val finalCongrats = congratsByYear.mapValues { (_, list) ->
            list.distinctBy { it.fromUid }.sortedByDescending { it.sentAtMs }
        }

        return StepDorGalaSnapshot(
            activeJan1Winner = jan1Winner,
            previousWinners = sortedWinners,
            congratulationsByYear = finalCongrats,
            isLoaded = true
        )
    }

    private fun buildWinnerFromUserRow(
        year: Int,
        row: StepDorUserFeedRow,
        yearlyCrowns: Int,
        titlesCount: Int,
        currentUid: String?
    ): StepDorWinnerRecord = StepDorWinnerRecord(
        year = year,
        uid = row.uid,
        displayName = row.displayName.ifBlank { "Champion" },
        username = row.username,
        initials = row.initials.ifBlank { row.displayName.take(2).uppercase().ifBlank { "CH" } },
        profilePhotoData = row.profilePhotoData,
        yearlyCrowns = yearlyCrowns.coerceAtLeast(0),
        totalTrophiesWon = maxOf(row.totalTrophiesWon, titlesCount),
        level = row.level.coerceAtLeast(1),
        accuracyPercent = row.accuracyPercent.coerceIn(0, 100),
        gamesPlayed = row.gamesPlayed.coerceAtLeast(0),
        bestStreak = row.bestStreak.coerceAtLeast(0),
        divisionTitle = row.divisionTitle.ifBlank { StepCrownDivision.forCrowns(row.crowns).title },
        clubName = row.clubName,
        stadiumName = row.stadiumName,
        stepDorTitlesCount = titlesCount.coerceAtLeast(1),
        awardedAtMs = 0L,
        isCurrentUser = currentUid != null && row.uid == currentUid
    )
}
