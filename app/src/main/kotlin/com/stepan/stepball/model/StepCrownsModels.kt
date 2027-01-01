package com.stepan.stepball.model

import androidx.compose.ui.graphics.Color
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * 12 Ranked StepHub Divisions from Bronze I to Legendary.
 * Once a player reaches [LEGENDARY] (>= 7,500 StepCrowns) within a 1-month season,
 * they cannot be relegated below Legendary until the season resets at the start of next month.
 */
enum class StepCrownDivision(
    val rankIndex: Int,
    val title: String,
    val shortLabel: String,
    val minCrowns: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val badgeBg: Color,
    val badgeFg: Color,
    val isRelegationProtected: Boolean = false
) {
    BRONZE_I(
        rankIndex = 0, title = "Bronze I", shortLabel = "BRZ I", minCrowns = 0,
        primaryColor = Color(0xFF7C4A2D), secondaryColor = Color(0xFFA86F4B),
        badgeBg = Color(0xFFF3E4DA), badgeFg = Color(0xFF4A2814)
    ),
    BRONZE_II(
        rankIndex = 1, title = "Bronze II", shortLabel = "BRZ II", minCrowns = 250,
        primaryColor = Color(0xFF8C5332), secondaryColor = Color(0xFFBC7D56),
        badgeBg = Color(0xFFF5E6DC), badgeFg = Color(0xFF4E2A14)
    ),
    BRONZE_III(
        rankIndex = 2, title = "Bronze III", shortLabel = "BRZ III", minCrowns = 550,
        primaryColor = Color(0xFF9C5D38), secondaryColor = Color(0xFFD08C60),
        badgeBg = Color(0xFFF7EAE0), badgeFg = Color(0xFF522D15)
    ),
    SILVER_I(
        rankIndex = 3, title = "Silver I", shortLabel = "SLV I", minCrowns = 900,
        primaryColor = Color(0xFF52606D), secondaryColor = Color(0xFF9AA5B1),
        badgeBg = Color(0xFFE8EEF2), badgeFg = Color(0xFF243442)
    ),
    SILVER_II(
        rankIndex = 4, title = "Silver II", shortLabel = "SLV II", minCrowns = 1_350,
        primaryColor = Color(0xFF475569), secondaryColor = Color(0xFFCBD5E1),
        badgeBg = Color(0xFFEAF0F5), badgeFg = Color(0xFF1E293B)
    ),
    SILVER_III(
        rankIndex = 5, title = "Silver III", shortLabel = "SLV III", minCrowns = 1_850,
        primaryColor = Color(0xFF334155), secondaryColor = Color(0xFFE2E8F0),
        badgeBg = Color(0xFFEEF2F7), badgeFg = Color(0xFF0F172A)
    ),
    GOLD_I(
        rankIndex = 6, title = "Gold I", shortLabel = "GLD I", minCrowns = 2_450,
        primaryColor = Color(0xFFB57614), secondaryColor = Color(0xFFF4CA64),
        badgeBg = Color(0xFFFFF4D8), badgeFg = Color(0xFF523100)
    ),
    GOLD_II(
        rankIndex = 7, title = "Gold II", shortLabel = "GLD II", minCrowns = 3_150,
        primaryColor = Color(0xFFC68A1E), secondaryColor = Color(0xFFFCE39D),
        badgeBg = Color(0xFFFFF6DE), badgeFg = Color(0xFF4A2B00)
    ),
    GOLD_III(
        rankIndex = 8, title = "Gold III", shortLabel = "GLD III", minCrowns = 3_950,
        primaryColor = Color(0xFFD99B1E), secondaryColor = Color(0xFFFFF0B8),
        badgeBg = Color(0xFFFFF8E4), badgeFg = Color(0xFF422500)
    ),
    PLATINUM(
        rankIndex = 9, title = "Platinum", shortLabel = "PLAT", minCrowns = 4_900,
        primaryColor = Color(0xFF0F766E), secondaryColor = Color(0xFF5EEAD4),
        badgeBg = Color(0xFFCCFBF1), badgeFg = Color(0xFF042F2E)
    ),
    DIAMOND(
        rankIndex = 10, title = "Diamond", shortLabel = "DIAM", minCrowns = 6_100,
        primaryColor = Color(0xFF1D4ED8), secondaryColor = Color(0xFF93C5FD),
        badgeBg = Color(0xFFDBEAFE), badgeFg = Color(0xFF0A1C47)
    ),
    LEGENDARY(
        rankIndex = 11, title = "Legendary", shortLabel = "LEGEND", minCrowns = 7_500,
        primaryColor = Color(0xFF7E0B20), secondaryColor = Color(0xFFF4CA64),
        badgeBg = Color(0xFFFFEAB6), badgeFg = Color(0xFF3E040C),
        isRelegationProtected = true
    );

    val nextDivision: StepCrownDivision?
        get() = entries.getOrNull(rankIndex + 1)

    companion object {
        fun forCrowns(crowns: Int, legendaryLocked: Boolean = false): StepCrownDivision {
            if (legendaryLocked) return LEGENDARY
            val safe = crowns.coerceAtLeast(0)
            return entries.lastOrNull { safe >= it.minCrowns } ?: BRONZE_I
        }

        /**
         * Soft-reset starting crowns when a new 1-month season starts so previous climbers get a
         * fair head start without making the new monthly race trivial.
         */
        fun softResetCrownsForPreviousPeak(previousPeakCrowns: Int): Int {
            val prevDiv = forCrowns(previousPeakCrowns)
            return when {
                prevDiv.rankIndex >= LEGENDARY.rankIndex -> SILVER_I.minCrowns // 900
                prevDiv.rankIndex >= PLATINUM.rankIndex -> BRONZE_III.minCrowns // 550
                prevDiv.rankIndex >= GOLD_I.rankIndex -> BRONZE_II.minCrowns // 250
                else -> 0
            }
        }
    }
}

data class StepCrownsState(
    val crowns: Int = 0,
    val allTimeCrowns: Int = crowns,
    val annualCrowns: Int = crowns,
    val annualCrownsYear: Int = LocalDate.now().year,
    val previousYearCrowns: Int = 0,
    val previousYear: Int = 0,
    val seasonId: String = StepCrownSeasonClock.currentSeasonId(),
    val seasonPeakCrowns: Int = 0,
    val legendaryLocked: Boolean = false,
    val winStreak: Int = 0,
    val dailyFirstWinDate: String = "",
    val dailyShieldDate: String = "",
    val gamesPlayed: Int = 0,
    val previousSeasonBestTitle: String = ""
) {
    val currentYearCrowns: Int
        get() = maxOf(annualCrowns, crowns)
    val division: StepCrownDivision
        get() = StepCrownDivision.forCrowns(crowns, legendaryLocked)

    val nextDivision: StepCrownDivision?
        get() = division.nextDivision

    val crownsToNextDivision: Int
        get() {
            val next = nextDivision ?: return 0
            return (next.minCrowns - crowns).coerceAtLeast(0)
        }

    val divisionProgressFraction: Float
        get() {
            val next = nextDivision ?: return 1f
            val span = (next.minCrowns - division.minCrowns).coerceAtLeast(1)
            return ((crowns - division.minCrowns).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }

    fun isDailyFirstWinAvailable(todayDate: String = LocalDate.now().toString()): Boolean =
        dailyFirstWinDate != todayDate

    fun isDailyShieldAvailable(todayDate: String = LocalDate.now().toString()): Boolean =
        dailyShieldDate != todayDate
}

data class StepCrownLeaderboardEntry(
    val uid: String,
    val displayName: String,
    val username: String,
    val initials: String,
    val crowns: Int,
    val allTimeCrowns: Int = crowns,
    val annualCrowns: Int = allTimeCrowns,
    val annualCrownsYear: Int = LocalDate.now().year,
    val previousYearCrowns: Int = 0,
    val previousYear: Int = 0,
    val legendaryLocked: Boolean,
    val winStreak: Int = 0,
    val gamesPlayed: Int = 0,
    val profilePhotoData: String? = null,
    val isCurrentUser: Boolean = false
) {
    val division: StepCrownDivision
        get() = StepCrownDivision.forCrowns(crowns, legendaryLocked)

    /**
     * Trophies (StepCrowns) gathered across the 12 months of [targetYear].
     * Used for both the live 12-month Step d'Or table and the Jan 1 Step d'Or ceremony!
     */
    fun yearlyCrownsFor(targetYear: Int): Int = when {
        annualCrownsYear == targetYear -> maxOf(annualCrowns, crowns)
        previousYear == targetYear && previousYearCrowns > 0 -> previousYearCrowns
        // Legacy fallback before annualCrownsYear rolled over
        previousYear == 0 && annualCrownsYear > targetYear -> allTimeCrowns
        else -> 0
    }
}

data class StepCrownMatchDelta(
    val baseEarned: Int,
    val wrongPenalty: Int,
    val dailySurgeBonus: Int,
    val streakBonus: Int,
    val shieldSaved: Int,
    val netDelta: Int,
    val oldCrowns: Int,
    val newCrowns: Int,
    val oldDivision: StepCrownDivision,
    val newDivision: StepCrownDivision,
    val promoted: Boolean,
    val relegated: Boolean,
    val protectedByLegendaryFloor: Boolean
)

object StepCrownSeasonClock {
    fun currentSeasonId(now: LocalDate = LocalDate.now()): String =
        YearMonth.from(now).toString() // e.g. "2026-12"

    fun currentSeasonDisplayName(now: LocalDate = LocalDate.now()): String {
        val monthName = now.month.getDisplayName(TextStyle.FULL, Locale.ENGLISH)
        return "$monthName ${now.year} Season"
    }

    fun countdownLabel(now: ZonedDateTime = ZonedDateTime.now(ZoneId.systemDefault())): String {
        val nextMonthStart = now.toLocalDate()
            .withDayOfMonth(1)
            .plusMonths(1)
            .atStartOfDay(now.zone)
        val totalHours = ChronoUnit.HOURS.between(now, nextMonthStart).coerceAtLeast(1L)
        val days = totalHours / 24L
        val hours = totalHours % 24L
        return if (days > 0L) "${days}d ${hours}h left" else "${hours}h left"
    }
}
