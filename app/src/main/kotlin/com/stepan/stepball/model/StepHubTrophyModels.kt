package com.stepan.stepball.model

import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

enum class TrophyMetalTier(
    val label: String,
    val primaryColor: Color,
    val highlightColor: Color,
    val shadowColor: Color,
    val badgeBg: Color,
    val badgeFg: Color
) {
    BRONZE(
        label = "Bronze",
        primaryColor = Color(0xFFB46B3C),
        highlightColor = Color(0xFFE6A57E),
        shadowColor = Color(0xFF5C2D12),
        badgeBg = Color(0xFFF6E7DC),
        badgeFg = Color(0xFF5C2D12)
    ),
    SILVER(
        label = "Silver",
        primaryColor = Color(0xFF94A3B8),
        highlightColor = Color(0xFFE2E8F0),
        shadowColor = Color(0xFF334155),
        badgeBg = Color(0xFFEDF2F7),
        badgeFg = Color(0xFF1E293B)
    ),
    GOLD(
        label = "Gold",
        primaryColor = Color(0xFFD99B1E),
        highlightColor = Color(0xFFFFF0B8),
        shadowColor = Color(0xFF784500),
        badgeBg = Color(0xFFFFF5D6),
        badgeFg = Color(0xFF573000)
    ),
    DIAMOND(
        label = "Diamond",
        primaryColor = Color(0xFF0EA5E9),
        highlightColor = Color(0xFFBAE6FD),
        shadowColor = Color(0xFF0C4A6E),
        badgeBg = Color(0xFFE0F2FE),
        badgeFg = Color(0xFF082F49)
    ),
    PRESTIGE_GOLD(
        label = "World #1",
        primaryColor = Color(0xFFF4CA64),
        highlightColor = Color(0xFFFFF8DC),
        shadowColor = Color(0xFF8A5404),
        badgeBg = Color(0xFFFFF2C2),
        badgeFg = Color(0xFF3E2200)
    )
}

enum class StepHubTrophyType(
    val id: String,
    val title: String,
    val shortTitle: String,
    val sourceLabel: String,
    val description: String,
    val accentGradient: List<Color>,
    val isAnnualPrestige: Boolean = false
) {
    BALLON_DOR(
        id = "ballon_dor",
        title = "Step d'Or",
        shortTitle = "Step d'Or",
        sourceLabel = "Jan 1 Yearly #1",
        description = "Awarded every January 1st to the #1 player who gathered the most trophies (StepCrowns) across all 12 months of the calendar year.",
        accentGradient = listOf(Color(0xFF1A1205), Color(0xFF7A4B06), Color(0xFFD99B1E), Color(0xFFFCE39D)),
        isAnnualPrestige = true
    ),
    CONTINENTAL_TREBLE(
        id = "treble_continental",
        title = "Continental Treble",
        shortTitle = "Treble",
        sourceLabel = "The Treble Challenge",
        description = "Conquered League, Domestic Cup, and Champions Final in one 3-life survival marathon.",
        accentGradient = listOf(Color(0xFF042F2E), Color(0xFF047857), Color(0xFFB45309), Color(0xFFF4CA64))
    ),
    DOMESTIC_DOUBLE(
        id = "treble_double_medal",
        title = "Domestic Double",
        shortTitle = "Double",
        sourceLabel = "The Treble Challenge",
        description = "Cleared both the League Campaign and Domestic Cup in The Treble Challenge.",
        accentGradient = listOf(Color(0xFF1E293B), Color(0xFF0F766E), Color(0xFF10B981))
    ),
    LEAGUE_SHIELD(
        id = "treble_league_shield",
        title = "League Shield",
        shortTitle = "League Shield",
        sourceLabel = "The Treble Challenge",
        description = "Completed Leg 1 (League Campaign) of The Treble Challenge.",
        accentGradient = listOf(Color(0xFF1E3A5F), Color(0xFF2563EB), Color(0xFF38BDF8))
    ),
    LEGENDS_GAUNTLET(
        id = "gauntlet_legends_crown",
        title = "Legends Gauntlet Crown",
        shortTitle = "Gauntlet",
        sourceLabel = "Step d'Or Gauntlet",
        description = "Defeated all 10 escalating eras & Boss Rounds in the Step d'Or Gauntlet.",
        accentGradient = listOf(Color(0xFF2E0710), Color(0xFF881337), Color(0xFFD97706), Color(0xFFFDE68A))
    ),
    DIRECTOR_OF_FOOTBALL(
        id = "auction_director",
        title = "Director of Football",
        shortTitle = "Director",
        sourceLabel = "Career Auction",
        description = "Outbid rival clubs under a €150M budget and beat the Target Squad Rating.",
        accentGradient = listOf(Color(0xFF2D0A1B), Color(0xFF701A3C), Color(0xFF9A3412), Color(0xFFD99B1E))
    ),
    GOLDEN_WHISTLE(
        id = "var_golden_whistle",
        title = "Golden Whistle",
        shortTitle = "VAR Whistle",
        sourceLabel = "VAR Referee",
        description = "Called 8+ out of 10 live offside & penalty decisions accurately under the VAR clock.",
        accentGradient = listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF0284C7), Color(0xFFD97706))
    ),
    MANAGER_OF_THE_YEAR(
        id = "touchline_manager_award",
        title = "Manager of the Year",
        shortTitle = "Manager",
        sourceLabel = "Touchline Manager",
        description = "Outsmarted the rival coach in real time across a 90-minute live tactical match.",
        accentGradient = listOf(Color(0xFF052E16), Color(0xFF065F46), Color(0xFF0F766E), Color(0xFFB45309))
    ),
    CHAMPIONS_CUP(
        id = "road_champions_cup",
        title = "Champions Cup",
        shortTitle = "Champions Cup",
        sourceLabel = "Road to the Final",
        description = "Conquered all 5 knockout stages from Group Stage to the Final in Road to the Final.",
        accentGradient = listOf(Color(0xFF6E071B), Color(0xFF950A1A), Color(0xFF005C28), Color(0xFFD99B1E))
    ),
    ARCHITECTS_CROWN(
        id = "club_architects_crown",
        title = "Architect's Crown",
        shortTitle = "Architect",
        sourceLabel = "Build Your Club",
        description = "Upgraded your club stadium all the way to the 90,000-Seat Iconic Arena.",
        accentGradient = listOf(Color(0xFF1F1B1A), Color(0xFF78350F), Color(0xFFC68A1E), Color(0xFFFCE39D))
    );

    companion object {
        fun fromId(raw: String?): StepHubTrophyType? =
            entries.find { it.id.equals(raw?.trim(), ignoreCase = true) }
    }
}

data class EarnedTrophyRecord(
    val typeId: String,
    val count: Int = 1,
    val lastWonAtMs: Long = 0L,
    val yearsWon: List<Int> = emptyList()
) {
    val type: StepHubTrophyType? get() = StepHubTrophyType.fromId(typeId)

    val metalTier: TrophyMetalTier
        get() = StepHubTrophyRules.tierFor(type, count)
}

data class TrophyNotificationPayload(
    val eventId: String,
    val trophyId: String,
    val trophyTitle: String,
    val tierLabel: String,
    val year: Int? = null,
    val winnerName: String,
    val awardedAtMs: Long
) {
    val type: StepHubTrophyType? get() = StepHubTrophyType.fromId(trophyId)
}

data class StepHubTrophyState(
    val earned: Map<String, EarnedTrophyRecord> = emptyMap(),
    val pinnedTrophyIds: List<String> = emptyList(),
    val lastClaimedBallonDorYear: Int = 0,
    val latestAward: TrophyNotificationPayload? = null
) {
    val totalTrophiesWon: Int get() = earned.values.sumOf { it.count }
    val uniqueTrophiesCount: Int get() = earned.count { it.value.count > 0 }

    val orderedEarned: List<EarnedTrophyRecord>
        get() {
            val order = StepHubTrophyType.entries.mapIndexed { idx, t -> t.id to idx }.toMap()
            return earned.values
                .filter { it.count > 0 && it.type != null }
                .sortedWith(
                    compareByDescending<EarnedTrophyRecord> { it.typeId in pinnedTrophyIds }
                        .thenBy { order[it.typeId] ?: 99 }
                )
        }
}

object StepHubTrophyRules {
    const val MAX_PINNED_TROPHIES = 3
    const val FRIEND_NOTIFICATION_MAX_AGE_MS = 24L * 60L * 60L * 1000L

    fun tierFor(type: StepHubTrophyType?, count: Int): TrophyMetalTier {
        if (type == StepHubTrophyType.BALLON_DOR) return TrophyMetalTier.PRESTIGE_GOLD
        return when {
            count >= 10 -> TrophyMetalTier.DIAMOND
            count >= 5 -> TrophyMetalTier.GOLD
            count >= 2 -> TrophyMetalTier.SILVER
            else -> TrophyMetalTier.BRONZE
        }
    }

    fun nextTierRequirementText(type: StepHubTrophyType?, count: Int): String {
        if (type == StepHubTrophyType.BALLON_DOR) return "Annual Prestige • Global #1 on Jan 1"
        return when {
            count >= 10 -> "Max Metal Tier Reached (Diamond)"
            count >= 5 -> "Win ${10 - count} more for Diamond tier"
            count >= 2 -> "Win ${5 - count} more for Gold tier"
            else -> "Win 1 more for Silver tier"
        }
    }

    /**
     * Merges legacy Road to the Final / Club Builder [CupTrophy] records into [StepHubTrophyState]
     * so old trophies appear with the exact same artwork, tier badges, pinning, and click inspection.
     */
    fun mergeLegacyCupTrophies(
        base: StepHubTrophyState,
        legacyCupIdsAndSeasons: List<Triple<String, String, Long>>
    ): StepHubTrophyState {
        if (legacyCupIdsAndSeasons.isEmpty()) return base
        var architectCount = 0
        var architectLastMs = 0L
        var cupCount = 0
        var cupLastMs = 0L

        legacyCupIdsAndSeasons.forEach { (id, cupName, earnedAtMs) ->
            val isArchitect = id.equals("club_arena_90k", ignoreCase = true) ||
                cupName.contains("ARCHITECT", ignoreCase = true)
            if (isArchitect) {
                architectCount += 1
                if (earnedAtMs > architectLastMs) architectLastMs = earnedAtMs
            } else {
                cupCount += 1
                if (earnedAtMs > cupLastMs) cupLastMs = earnedAtMs
            }
        }

        val updatedEarned = base.earned.toMutableMap()
        var changed = false

        if (cupCount > 0) {
            val id = StepHubTrophyType.CHAMPIONS_CUP.id
            val existing = updatedEarned[id]
            if (existing == null || existing.count < cupCount) {
                updatedEarned[id] = EarnedTrophyRecord(
                    typeId = id,
                    count = maxOf(existing?.count ?: 0, cupCount),
                    lastWonAtMs = maxOf(existing?.lastWonAtMs ?: 0L, cupLastMs),
                    yearsWon = existing?.yearsWon.orEmpty()
                )
                changed = true
            }
        }
        if (architectCount > 0) {
            val id = StepHubTrophyType.ARCHITECTS_CROWN.id
            val existing = updatedEarned[id]
            if (existing == null || existing.count < architectCount) {
                updatedEarned[id] = EarnedTrophyRecord(
                    typeId = id,
                    count = maxOf(existing?.count ?: 0, architectCount),
                    lastWonAtMs = maxOf(existing?.lastWonAtMs ?: 0L, architectLastMs),
                    yearsWon = existing?.yearsWon.orEmpty()
                )
                changed = true
            }
        }
        return if (changed) base.copy(earned = updatedEarned) else base
    }

    /**
     * Annual Step d'Or Ceremony eligibility:
     * Awarded on/after January 1st of a new year (for the completed 12-month year `now.year - 1`)
     * to the #1 ranked player who gathered the most trophies (StepCrowns) across the 12 months of that year.
     */
    fun eligibleBallonDorYear(
        now: LocalDate,
        lastClaimedYear: Int,
        allTimeLeaderboard: List<StepCrownLeaderboardEntry>,
        currentUid: String?
    ): Int? {
        if (currentUid.isNullOrBlank()) return null
        // Ceremony window: January 1st through January 14th (so players opening the app in early Jan still get their ceremony!)
        if (now.monthValue != 1 || now.dayOfMonth > 14) return null
        val awardYear = now.year - 1
        if (awardYear <= lastClaimedYear) return null
        val leader = allTimeLeaderboard
            .filter { it.yearlyCrownsFor(awardYear) > 0 }
            .maxWithOrNull(
                compareBy<StepCrownLeaderboardEntry> { it.yearlyCrownsFor(awardYear) }
                    .thenBy { it.allTimeCrowns }
                    .thenBy { it.crowns }
            ) ?: return null
        return if (leader.uid == currentUid) awardYear else null
    }

    fun nextBallonDorCeremonyLabel(now: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault())): String {
        val localDate = now.toLocalDate()
        if (localDate.monthValue == 1 && localDate.dayOfMonth == 1) {
            return "Ceremony LIVE Today!"
        }
        val nextJan1 = LocalDate.of(localDate.year + 1, 1, 1).atStartOfDay(now.zone)
        val days = ChronoUnit.DAYS.between(now, nextJan1).coerceAtLeast(0L)
        return when {
            days == 0L -> "Tomorrow • Jan 1"
            days == 1L -> "1 day to Jan 1 Gala"
            else -> "$days days to Jan 1 Gala"
        }
    }
}
