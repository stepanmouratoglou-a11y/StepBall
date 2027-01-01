package com.stepan.stepball.model

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

enum class ShootoutDifficulty(
    val label: String,
    val shortBadge: String,
    val timeLimitMs: Long,
    val goalCoins: Int,
    val topBinsBonusCoins: Int,
    val ringColor: Color,
    val glowColor: Color
) {
    EASY(
        label = "Corner Shot • Easy",
        shortBadge = "EASY",
        timeLimitMs = 5_500L,
        goalCoins = 8,
        topBinsBonusCoins = 6,
        ringColor = Color(0xFF34D399),
        glowColor = Color(0xFF10B981)
    ),
    MEDIUM(
        label = "Mid Target • Medium",
        shortBadge = "MED",
        timeLimitMs = 5_000L,
        goalCoins = 12,
        topBinsBonusCoins = 10,
        ringColor = Color(0xFF38BDF8),
        glowColor = Color(0xFF0EA5E9)
    ),
    HARD(
        label = "Center Keeper • Hard",
        shortBadge = "HARD",
        timeLimitMs = 4_500L,
        goalCoins = 18,
        topBinsBonusCoins = 15,
        ringColor = Color(0xFFFFD166),
        glowColor = Color(0xFFFF2E63)
    )
}

/**
 * One of 12 clickable target points inside the penalty goal mouth (4 columns × 3 rows).
 * Each spot has normalized coordinates inside the goal frame (0f..1f) and a difficulty tier.
 */
data class ShootoutGoalZone(
    val id: Int,
    val label: String,
    val row: Int, // 0 = top, 1 = mid, 2 = bottom
    val col: Int, // 0 = far-left, 1 = center-left, 2 = center-right, 3 = far-right
    val normX: Float,
    val normY: Float,
    val difficulty: ShootoutDifficulty,
    val isUpperCorner: Boolean = false
)

val shootoutGoalZones: List<ShootoutGoalZone> = listOf(
    // Row 0: Top Corners = EASY, Upper Center = MEDIUM
    ShootoutGoalZone(0, "Top-Left Corner", row = 0, col = 0, normX = 0.13f, normY = 0.18f, difficulty = ShootoutDifficulty.EASY, isUpperCorner = true),
    ShootoutGoalZone(1, "Upper-Left", row = 0, col = 1, normX = 0.37f, normY = 0.20f, difficulty = ShootoutDifficulty.MEDIUM),
    ShootoutGoalZone(2, "Upper-Right", row = 0, col = 2, normX = 0.63f, normY = 0.20f, difficulty = ShootoutDifficulty.MEDIUM),
    ShootoutGoalZone(3, "Top-Right Corner", row = 0, col = 3, normX = 0.87f, normY = 0.18f, difficulty = ShootoutDifficulty.EASY, isUpperCorner = true),

    // Row 1: Side Posts = MEDIUM, Central Keeper Zone = HARD
    ShootoutGoalZone(4, "Mid-Left Post", row = 1, col = 0, normX = 0.13f, normY = 0.50f, difficulty = ShootoutDifficulty.MEDIUM),
    ShootoutGoalZone(5, "Center-Left", row = 1, col = 1, normX = 0.37f, normY = 0.50f, difficulty = ShootoutDifficulty.HARD),
    ShootoutGoalZone(6, "Center-Right", row = 1, col = 2, normX = 0.63f, normY = 0.50f, difficulty = ShootoutDifficulty.HARD),
    ShootoutGoalZone(7, "Mid-Right Post", row = 1, col = 3, normX = 0.87f, normY = 0.50f, difficulty = ShootoutDifficulty.MEDIUM),

    // Row 2: Bottom Corners = EASY, Low Center Keeper Zone = HARD
    ShootoutGoalZone(8, "Bottom-Left Corner", row = 2, col = 0, normX = 0.14f, normY = 0.82f, difficulty = ShootoutDifficulty.EASY),
    ShootoutGoalZone(9, "Low-Left Center", row = 2, col = 1, normX = 0.38f, normY = 0.82f, difficulty = ShootoutDifficulty.HARD),
    ShootoutGoalZone(10, "Low-Right Center", row = 2, col = 2, normX = 0.62f, normY = 0.82f, difficulty = ShootoutDifficulty.HARD),
    ShootoutGoalZone(11, "Bottom-Right Corner", row = 2, col = 3, normX = 0.86f, normY = 0.82f, difficulty = ShootoutDifficulty.EASY)
)

data class ShootoutQuestion(
    val id: String,
    val categoryTag: String,
    val prompt: String,
    val optionA: String,
    val optionB: String,
    val correctIndex: Int, // 0 = optionA, 1 = optionB
    val difficulty: ShootoutDifficulty,
    val factLine: String
) {
    val correctText: String get() = if (correctIndex == 0) optionA else optionB
}

enum class ShootoutKickMark {
    GOAL,
    TOP_BINS_GOAL,
    MISSED
}

enum class ShootoutMatchResult {
    PLAYER_WIN,
    AI_WIN
}

/**
 * Pure penalty shootout rules engine:
 * - Standard 5 rounds (with early mathematical clinch detection, just like real FIFA shootouts)
 * - Automatic Sudden Death (1 kick each until someone leads after equal kicks)
 * - Fast-answer Top Bins bonus (< 2.0 seconds)
 */
object StepShootoutRules {
    const val REGULATION_ROUNDS = 5
    const val TOP_BINS_THRESHOLD_MS = 2_000L

    fun evaluateMatchResult(
        playerMarks: List<ShootoutKickMark>,
        aiMarks: List<ShootoutKickMark>
    ): ShootoutMatchResult? {
        val pKicks = playerMarks.size
        val aKicks = aiMarks.size
        val pGoals = playerMarks.count { it != ShootoutKickMark.MISSED }
        val aGoals = aiMarks.count { it != ShootoutKickMark.MISSED }

        if (pKicks < REGULATION_ROUNDS || aKicks < REGULATION_ROUNDS) {
            val pRemaining = (REGULATION_ROUNDS - pKicks).coerceAtLeast(0)
            val aRemaining = (REGULATION_ROUNDS - aKicks).coerceAtLeast(0)
            if (pGoals > aGoals + aRemaining) return ShootoutMatchResult.PLAYER_WIN
            if (aGoals > pGoals + pRemaining) return ShootoutMatchResult.AI_WIN
            return null
        }

        // At 5+ kicks each: decided only after both sides have taken the same number of kicks
        if (pKicks == aKicks) {
            if (pGoals > aGoals) return ShootoutMatchResult.PLAYER_WIN
            if (aGoals > pGoals) return ShootoutMatchResult.AI_WIN
        }
        return null
    }

    fun isSuddenDeath(playerKicks: Int, aiKicks: Int): Boolean =
        playerKicks >= REGULATION_ROUNDS && aiKicks >= REGULATION_ROUNDS

    fun rollAiKickScored(
        kickNumber: Int,
        isSuddenDeath: Boolean,
        random: Random = Random(System.nanoTime())
    ): Boolean {
        val scoreProbability = when {
            isSuddenDeath -> 0.74
            kickNumber >= 4 -> 0.76
            else -> 0.72
        }
        return random.nextDouble() < scoreProbability
    }

    fun calculateRewards(
        won: Boolean,
        playerMarks: List<ShootoutKickMark>,
        hardGoals: Int,
        topBinsCount: Int
    ): Pair<Int, Int> {
        val goals = playerMarks.count { it != ShootoutKickMark.MISSED }
        val xp = (if (won) 95 else 40) + goals * 14 + topBinsCount * 12 + hardGoals * 8
        val coins = (if (won) 55 else 20) + goals * 8 + topBinsCount * 12 + hardGoals * 6
        return xp to coins
    }
}
