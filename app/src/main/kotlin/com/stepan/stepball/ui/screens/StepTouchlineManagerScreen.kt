package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.model.MyClubState
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.TrophyMetalTier
import com.stepan.stepball.ui.components.StepHubTrophyArtwork
import com.stepan.stepball.ui.components.TouchlineManagerBackground
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import kotlinx.coroutines.delay
import kotlin.math.sin
import kotlin.random.Random

// ─────────────────────────────────────────────────────────────────────────────
// Pure Domain Models & Live 90-Minute Tactical Engine (JVM unit-testable)
// ─────────────────────────────────────────────────────────────────────────────

enum class TouchlineMentality(
    val label: String,
    val shortLabel: String,
    val lineShift: Float,
    val staminaPerMin: Float
) {
    LOW_BLOCK("Low Block", "Low Block", -0.10f, +1.55f),
    BALANCED("Balanced", "Balanced", 0.0f, -0.25f),
    GEGENPRESS("Gegenpress", "Press", +0.12f, -2.10f)
}

enum class TouchlineDifficulty(
    val label: String,
    val subtitle: String,
    val rivalStrength: Float,
    val rewardMultiplier: Float
) {
    DERBY("Derby Rival", "Medium • Balanced rival AI", 0.86f, 1.0f),
    CONTENDER("Title Contender", "Hard • Sharp tactical switches", 1.00f, 1.25f),
    GIANTS("European Giants", "Elite • Ruthless finishing & press", 1.14f, 1.50f)
}

enum class TouchlineAction(
    val label: String,
    val hint: String,
    val cooldownMinutes: Int
) {
    COUNTER_ATTACK("Counter-Attack", "Lethal vs high press", 14),
    SET_PIECE("Set-Piece Play", "Corner / free-kick routine", 18),
    SUPER_SUB("Super-Sub", "+35% stamina & pace burst", 15),
    HIGH_PRESS("High Press", "Force instant turnover", 12)
}

enum class TouchlineEventTone {
    NEUTRAL,
    USER_GOAL,
    RIVAL_GOAL,
    USER_CHANCE,
    TACTIC_ALERT
}

data class RivalClubSpec(
    val name: String,
    val tag: String,
    val primaryHex: Long,
    val accentHex: Long,
    val styleLabel: String
) {
    val primaryColor: Color get() = Color(primaryHex)
    val accentColor: Color get() = Color(accentHex)
}

data class TouchlineCommentaryItem(
    val minute: Int,
    val text: String,
    val tone: TouchlineEventTone
)

data class TouchlineMatchSnapshot(
    val minute: Int = 0,
    val userGoals: Int = 0,
    val rivalGoals: Int = 0,
    val userShots: Int = 0,
    val rivalShots: Int = 0,
    val momentum: Float = 0f, // -1f..+1f
    val stamina: Float = 100f, // 0f..100f
    val mentality: TouchlineMentality = TouchlineMentality.BALANCED,
    val rivalMentality: TouchlineMentality = TouchlineMentality.BALANCED,
    val ballX: Float = 0.50f,
    val ballY: Float = 0.50f,
    val subsRemaining: Int = 2,
    val superSubBoostMins: Int = 0,
    val cooldowns: Map<TouchlineAction, Int> = emptyMap(),
    val feed: List<TouchlineCommentaryItem> = emptyList(),
    val goalBannerText: String? = null,
    val goalBannerIsUser: Boolean = true,
    val goalBannerTicksLeft: Int = 0
)

object TouchlineManagerEngine {

    const val MATCH_MINUTES = 90
    const val TICK_MS = 665L // 90 * 665ms ≈ 60 seconds total match

    val rivalClubs: List<RivalClubSpec> = listOf(
        RivalClubSpec("Real Madrid", "RMA", 0xFF1E3A8A, 0xFFF4CA64, "Counter Masters"),
        RivalClubSpec("Bayern Munich", "BAY", 0xFFB91C1C, 0xFFFFFFFF, "Relentless Press"),
        RivalClubSpec("Man City", "MCI", 0xFF0284C7, 0xFFBAE6FD, "Possession Web"),
        RivalClubSpec("Inter Milan", "INT", 0xFF1D4ED8, 0xFF0F172A, "Compact Block"),
        RivalClubSpec("FC Barcelona", "BAR", 0xFF991B1B, 0xFF1D4ED8, "High Line Press"),
        RivalClubSpec("Liverpool", "LIV", 0xFFC8102E, 0xFFFDE68A, "Heavy Metal Press"),
        RivalClubSpec("Arsenal", "ARS", 0xFFDC2626, 0xFFFFFFFF, "Set-Piece Specialists"),
        RivalClubSpec("Paris SG", "PSG", 0xFF172554, 0xFFE11D48, "Wing Transitions")
    )

    fun pickRandomRival(excludeTag: String? = null, random: Random = Random.Default): RivalClubSpec {
        val pool = rivalClubs.filter { it.tag != excludeTag }.ifEmpty { rivalClubs }
        return pool[random.nextInt(pool.size)]
    }

    fun initialSnapshot(userClubName: String, rival: RivalClubSpec): TouchlineMatchSnapshot =
        TouchlineMatchSnapshot(
            minute = 0,
            stamina = 100f,
            momentum = 0f,
            feed = listOf(
                TouchlineCommentaryItem(
                    minute = 1,
                    text = "Kick-off! $userClubName vs ${rival.name} is underway.",
                    tone = TouchlineEventTone.NEUTRAL
                )
            )
        )

    fun stepMinute(
        state: TouchlineMatchSnapshot,
        difficulty: TouchlineDifficulty,
        userClubName: String,
        rival: RivalClubSpec,
        random: Random = Random.Default
    ): TouchlineMatchSnapshot {
        if (state.minute >= MATCH_MINUTES) return state

        val nextMinute = state.minute + 1
        val nextCooldowns = state.cooldowns
            .mapValues { (_, rem) -> (rem - 1).coerceAtLeast(0) }
            .filterValues { it > 0 }
        val nextSubBoost = (state.superSubBoostMins - 1).coerceAtLeast(0)

        var newStamina = (state.stamina + state.mentality.staminaPerMin).coerceIn(12f, 100f)
        if (nextSubBoost > 0) {
            newStamina = (newStamina + 0.45f).coerceAtMost(100f)
        }

        val feedAdditions = mutableListOf<TouchlineCommentaryItem>()

        // Adaptive Rival AI Coach shifts mentality dynamically at tactical milestones
        var nextRivalMentality = state.rivalMentality
        if (nextMinute in listOf(22, 46, 65, 78)) {
            val desired = when {
                state.rivalGoals < state.userGoals && nextMinute >= 60 -> TouchlineMentality.GEGENPRESS
                state.rivalGoals > state.userGoals && nextMinute >= 70 -> TouchlineMentality.LOW_BLOCK
                random.nextFloat() < 0.35f -> TouchlineMentality.GEGENPRESS
                random.nextFloat() < 0.65f -> TouchlineMentality.BALANCED
                else -> TouchlineMentality.LOW_BLOCK
            }
            if (desired != nextRivalMentality) {
                nextRivalMentality = desired
                val alert = when (desired) {
                    TouchlineMentality.GEGENPRESS -> "${rival.name} push high! Space open for Counter-Attack."
                    TouchlineMentality.LOW_BLOCK -> "${rival.name} drop deep! Try Set-Piece or High Press."
                    TouchlineMentality.BALANCED -> "${rival.name} settle into a balanced mid-block."
                }
                feedAdditions.add(TouchlineCommentaryItem(nextMinute, alert, TouchlineEventTone.TACTIC_ALERT))
            }
        }

        // Tactical rock-paper-scissors & fatigue dynamics
        val fatiguePenalty = if (newStamina < 30f) -0.14f else if (newStamina < 48f) -0.05f else 0f
        val subBoost = if (nextSubBoost > 0) 0.14f else 0f
        val matchupDelta = when (state.mentality to nextRivalMentality) {
            TouchlineMentality.LOW_BLOCK to TouchlineMentality.GEGENPRESS -> +0.10f // Soaks press cleanly
            TouchlineMentality.GEGENPRESS to TouchlineMentality.LOW_BLOCK -> +0.08f // Pins rival back
            TouchlineMentality.GEGENPRESS to TouchlineMentality.BALANCED -> +0.06f
            TouchlineMentality.LOW_BLOCK to TouchlineMentality.LOW_BLOCK -> 0.0f
            TouchlineMentality.BALANCED to TouchlineMentality.GEGENPRESS -> -0.06f
            else -> 0.02f
        }

        val drift = (matchupDelta + fatiguePenalty + subBoost + (random.nextFloat() - 0.5f) * 0.24f) -
            (difficulty.rivalStrength - 0.92f) * 0.16f
        var nextMomentum = (state.momentum * 0.84f + drift).coerceIn(-1f, 1f)

        var userGoals = state.userGoals
        var rivalGoals = state.rivalGoals
        var userShots = state.userShots
        var rivalShots = state.rivalShots
        var bannerText = if (state.goalBannerTicksLeft > 1) state.goalBannerText else null
        var bannerIsUser = state.goalBannerIsUser
        var bannerTicks = (state.goalBannerTicksLeft - 1).coerceAtLeast(0)

        // Attack & defensive probability per match minute (~2.6-3.8 total goals per exciting 90m game)
        val userAttackProb = (
            0.024f +
                (nextMomentum.coerceAtLeast(0f) * 0.030f) +
                (if (state.mentality == TouchlineMentality.GEGENPRESS) 0.012f else 0f) +
                (if (nextSubBoost > 0) 0.014f else 0f) +
                (if (newStamina < 28f) -0.012f else 0f)
            ).coerceIn(0.008f, 0.095f)

        val rivalAttackProb = (
            0.022f * difficulty.rivalStrength +
                ((-nextMomentum).coerceAtLeast(0f) * 0.028f) +
                (if (state.mentality == TouchlineMentality.LOW_BLOCK) -0.010f else 0f) +
                (if (state.mentality == TouchlineMentality.GEGENPRESS && newStamina < 38f) 0.016f else 0f)
            ).coerceIn(0.008f, 0.090f)

        val roll = random.nextFloat()
        var nextBallX = (0.50f + nextMomentum * 0.34f + (random.nextFloat() - 0.5f) * 0.16f).coerceIn(0.10f, 0.90f)
        var nextBallY = (0.50f + (random.nextFloat() - 0.5f) * 0.56f).coerceIn(0.15f, 0.85f)

        when {
            roll < userAttackProb -> {
                userShots += 1
                nextBallX = 0.91f
                nextBallY = 0.50f + (random.nextFloat() - 0.5f) * 0.16f
                val conversion = (0.37f + (if (nextSubBoost > 0) 0.12f else 0f) - (if (newStamina < 25f) 0.12f else 0f))
                    .coerceIn(0.22f, 0.58f)
                if (random.nextFloat() < conversion) {
                    userGoals += 1
                    nextMomentum = (nextMomentum + 0.25f).coerceAtMost(1f)
                    bannerText = "GOAL $userClubName! ($nextMinute')"
                    bannerIsUser = true
                    bannerTicks = 3
                    feedAdditions.add(
                        TouchlineCommentaryItem(
                            nextMinute,
                            "GOAL! Clinical finish by $userClubName into the far corner!",
                            TouchlineEventTone.USER_GOAL
                        )
                    )
                } else {
                    feedAdditions.add(
                        TouchlineCommentaryItem(
                            nextMinute,
                            "Close! $userClubName force a diving fingertip save.",
                            TouchlineEventTone.USER_CHANCE
                        )
                    )
                }
            }

            roll < userAttackProb + rivalAttackProb -> {
                rivalShots += 1
                nextBallX = 0.09f
                nextBallY = 0.50f + (random.nextFloat() - 0.5f) * 0.16f
                val rivalConv = (0.34f * difficulty.rivalStrength - (if (state.mentality == TouchlineMentality.LOW_BLOCK) 0.07f else 0f))
                    .coerceIn(0.18f, 0.52f)
                if (random.nextFloat() < rivalConv) {
                    rivalGoals += 1
                    nextMomentum = (nextMomentum - 0.25f).coerceAtLeast(-1f)
                    bannerText = "GOAL ${rival.tag}! ($nextMinute')"
                    bannerIsUser = false
                    bannerTicks = 3
                    feedAdditions.add(
                        TouchlineCommentaryItem(
                            nextMinute,
                            "GOAL! ${rival.name} punish a gap at the back!",
                            TouchlineEventTone.RIVAL_GOAL
                        )
                    )
                } else {
                    feedAdditions.add(
                        TouchlineCommentaryItem(
                            nextMinute,
                            "Big stop! Your goalkeeper blocks ${rival.name}'s strike.",
                            TouchlineEventTone.NEUTRAL
                        )
                    )
                }
            }

            nextMinute == 45 -> {
                feedAdditions.add(
                    TouchlineCommentaryItem(45, "Half-time whistle! Re-check stamina & mentality.", TouchlineEventTone.TACTIC_ALERT)
                )
            }
        }

        val combinedFeed = (feedAdditions + state.feed).take(10)

        return state.copy(
            minute = nextMinute,
            userGoals = userGoals,
            rivalGoals = rivalGoals,
            userShots = userShots,
            rivalShots = rivalShots,
            momentum = nextMomentum,
            stamina = newStamina,
            rivalMentality = nextRivalMentality,
            ballX = nextBallX,
            ballY = nextBallY,
            superSubBoostMins = nextSubBoost,
            cooldowns = nextCooldowns,
            feed = combinedFeed,
            goalBannerText = bannerText,
            goalBannerIsUser = bannerIsUser,
            goalBannerTicksLeft = bannerTicks
        )
    }

    fun triggerAction(
        state: TouchlineMatchSnapshot,
        action: TouchlineAction,
        difficulty: TouchlineDifficulty,
        userClubName: String,
        rival: RivalClubSpec,
        random: Random = Random.Default
    ): TouchlineMatchSnapshot {
        if (state.minute >= MATCH_MINUTES) return state
        if ((state.cooldowns[action] ?: 0) > 0) return state
        if (action == TouchlineAction.SUPER_SUB && state.subsRemaining <= 0) return state

        val updatedCooldowns = state.cooldowns + (action to action.cooldownMinutes)
        var userGoals = state.userGoals
        var userShots = state.userShots
        var stamina = state.stamina
        var momentum = state.momentum
        var subsRemaining = state.subsRemaining
        var superSubBoost = state.superSubBoostMins
        var ballX = state.ballX
        var ballY = state.ballY
        var bannerText = state.goalBannerText
        var bannerIsUser = state.goalBannerIsUser
        var bannerTicks = state.goalBannerTicksLeft

        val eventItem: TouchlineCommentaryItem = when (action) {
            TouchlineAction.COUNTER_ATTACK -> {
                stamina = (stamina - 6f).coerceAtLeast(10f)
                val bonus = if (state.rivalMentality == TouchlineMentality.GEGENPRESS || state.mentality == TouchlineMentality.LOW_BLOCK) 0.18f else 0.0f
                val goalChance = (0.34f + bonus - (difficulty.rivalStrength - 0.9f) * 0.14f).coerceIn(0.20f, 0.62f)
                userShots += 1
                ballX = 0.90f
                ballY = 0.44f
                if (random.nextFloat() < goalChance) {
                    userGoals += 1
                    momentum = (momentum + 0.35f).coerceAtMost(1f)
                    bannerText = "COUNTER GOAL! (${state.minute}')"
                    bannerIsUser = true
                    bannerTicks = 3
                    TouchlineCommentaryItem(
                        state.minute,
                        "BLISTERING COUNTER! $userClubName slice ${rival.name} wide open and SCORE!",
                        TouchlineEventTone.USER_GOAL
                    )
                } else {
                    momentum = (momentum + 0.18f).coerceAtMost(1f)
                    TouchlineCommentaryItem(
                        state.minute,
                        "Lightning counter-attack! Shot flashes just past the post.",
                        TouchlineEventTone.USER_CHANCE
                    )
                }
            }

            TouchlineAction.SET_PIECE -> {
                val bonus = if (state.rivalMentality == TouchlineMentality.LOW_BLOCK) 0.14f else 0.04f
                val goalChance = (0.36f + bonus - (difficulty.rivalStrength - 0.9f) * 0.12f).coerceIn(0.22f, 0.58f)
                userShots += 1
                ballX = 0.92f
                ballY = 0.52f
                if (random.nextFloat() < goalChance) {
                    userGoals += 1
                    momentum = (momentum + 0.32f).coerceAtMost(1f)
                    bannerText = "SET-PIECE GOAL! (${state.minute}')"
                    bannerIsUser = true
                    bannerTicks = 3
                    TouchlineCommentaryItem(
                        state.minute,
                        "TRAINING-GROUND ROUTINE! Towering header from the corner — GOAL!",
                        TouchlineEventTone.USER_GOAL
                    )
                } else {
                    momentum = (momentum + 0.16f).coerceAtMost(1f)
                    TouchlineCommentaryItem(
                        state.minute,
                        "Whipped set-piece hits the crossbar! So close!",
                        TouchlineEventTone.USER_CHANCE
                    )
                }
            }

            TouchlineAction.SUPER_SUB -> {
                subsRemaining = (subsRemaining - 1).coerceAtLeast(0)
                stamina = (stamina + 35f).coerceAtMost(100f)
                superSubBoost = 12
                momentum = (momentum + 0.22f).coerceAtMost(1f)
                TouchlineCommentaryItem(
                    state.minute,
                    "SUPER-SUB! Fresh legs surge onto the pitch (+35% stamina & attack boost).",
                    TouchlineEventTone.TACTIC_ALERT
                )
            }

            TouchlineAction.HIGH_PRESS -> {
                stamina = (stamina - 9f).coerceAtLeast(10f)
                momentum = (momentum + 0.38f).coerceAtMost(1f)
                ballX = 0.78f
                ballY = 0.50f
                TouchlineCommentaryItem(
                    state.minute,
                    "HIGH PRESS TRAP! Possession won high in ${rival.name}'s third!",
                    TouchlineEventTone.USER_CHANCE
                )
            }
        }

        return state.copy(
            userGoals = userGoals,
            userShots = userShots,
            stamina = stamina,
            momentum = momentum,
            subsRemaining = subsRemaining,
            superSubBoostMins = superSubBoost,
            ballX = ballX,
            ballY = ballY,
            cooldowns = updatedCooldowns,
            feed = (listOf(eventItem) + state.feed).take(10),
            goalBannerText = bannerText,
            goalBannerIsUser = bannerIsUser,
            goalBannerTicksLeft = bannerTicks
        )
    }

    fun calculateRewards(
        userGoals: Int,
        rivalGoals: Int,
        difficulty: TouchlineDifficulty
    ): Triple<Int, Int, Int> {
        val won = userGoals > rivalGoals
        val draw = userGoals == rivalGoals
        val baseXp = when {
            won -> 160 + (userGoals - rivalGoals).coerceAtMost(4) * 20
            draw -> 95
            else -> 50
        }
        val baseCoins = when {
            won -> 70 + (userGoals - rivalGoals).coerceAtMost(3) * 10
            draw -> 35
            else -> 15
        }
        val crownsBase = when {
            won && difficulty == TouchlineDifficulty.GIANTS -> 75
            won && difficulty == TouchlineDifficulty.CONTENDER -> 68
            won -> 58
            draw -> 40
            else -> 25
        }
        return Triple(
            (baseXp * difficulty.rewardMultiplier).toInt(),
            (baseCoins * difficulty.rewardMultiplier).toInt(),
            crownsBase
        )
    }
}

private enum class TouchlinePhase {
    PRE_MATCH,
    LIVE,
    FULL_TIME
}

// ─────────────────────────────────────────────────────────────────────────────
// Touchline Manager Screen UI
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun StepTouchlineManagerScreen(
    clubState: MyClubState = MyClubState(),
    managerTrophyCount: Int = 0,
    onMatchFinished: (
        won: Boolean,
        draw: Boolean,
        goalsFor: Int,
        goalsAgainst: Int,
        xpEarned: Int,
        coinsEarned: Int,
        crownsBase: Int
    ) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val userClubName = remember(clubState.clubName) {
        clubState.clubName.ifBlank { "StepBall FC" }
    }
    val userClubTag = remember(clubState.clubTag) {
        clubState.clubTag.ifBlank { "SBF" }.take(3).uppercase()
    }
    val userPrimary = clubState.palette.primaryColor
    val userAccent = clubState.palette.accentColor

    var difficulty by remember { mutableStateOf(TouchlineDifficulty.CONTENDER) }
    var rival by remember { mutableStateOf(TouchlineManagerEngine.pickRandomRival()) }
    var phase by remember { mutableStateOf(TouchlinePhase.PRE_MATCH) }
    var matchSeed by remember { mutableIntStateOf(1) }
    var isFastForward by remember { mutableStateOf(false) }
    var snapshot by remember(matchSeed) {
        mutableStateOf(TouchlineManagerEngine.initialSnapshot(userClubName, rival))
    }
    var rewardDispatched by remember(matchSeed) { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }

    fun startNewMatch(pickNewRival: Boolean = false) {
        val nextRival = if (pickNewRival) TouchlineManagerEngine.pickRandomRival(rival.tag) else rival
        rival = nextRival
        isFastForward = false
        matchSeed += 1
        snapshot = TouchlineManagerEngine.initialSnapshot(userClubName, nextRival)
        rewardDispatched = false
        phase = TouchlinePhase.LIVE
    }

    // Drive real-time 90-minute match loop (60s normal, ~30s at 2x speed)
    LaunchedEffect(phase, matchSeed, isFastForward) {
        if (phase != TouchlinePhase.LIVE) return@LaunchedEffect
        while (snapshot.minute < TouchlineManagerEngine.MATCH_MINUTES) {
            delay(if (isFastForward) TouchlineManagerEngine.TICK_MS / 2L else TouchlineManagerEngine.TICK_MS)
            snapshot = TouchlineManagerEngine.stepMinute(
                state = snapshot,
                difficulty = difficulty,
                userClubName = userClubName,
                rival = rival
            )
        }
        phase = TouchlinePhase.FULL_TIME
        if (!rewardDispatched) {
            rewardDispatched = true
            val won = snapshot.userGoals > snapshot.rivalGoals
            val draw = snapshot.userGoals == snapshot.rivalGoals
            val (xp, coins, crownsBase) = TouchlineManagerEngine.calculateRewards(
                snapshot.userGoals,
                snapshot.rivalGoals,
                difficulty
            )
            onMatchFinished(won, draw, snapshot.userGoals, snapshot.rivalGoals, xp, coins, crownsBase)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        TouchlineManagerBackground(modifier = Modifier.fillMaxSize())

        Scaffold(containerColor = Color.Transparent) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onBackClick,
                            shape = CircleShape,
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariant),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "Back",
                                    tint = OnSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Touchline Manager",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface
                            )
                            Text(
                                text = "Live 90' Tactical Sim • Win for Manager Trophy",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = FullRoundedShape,
                            color = Color(0xFFFFF8E6),
                            border = BorderStroke(1.dp, Color(0xFFE6C27A))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFB57614),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "$managerTrophyCount",
                                    style = MonoSmall,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                        Surface(
                            onClick = { showGuideDialog = true },
                            shape = CircleShape,
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariant),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.HelpOutline,
                                    contentDescription = "Tactics guide",
                                    tint = OnSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                when (phase) {
                    TouchlinePhase.PRE_MATCH -> {
                        TouchlinePreMatchCard(
                            userClubName = userClubName,
                            userClubTag = userClubTag,
                            userPrimary = userPrimary,
                            stadiumName = clubState.stadiumName,
                            rival = rival,
                            selectedDifficulty = difficulty,
                            onSelectDifficulty = { difficulty = it },
                            onShuffleRival = { rival = TouchlineManagerEngine.pickRandomRival(rival.tag) },
                            onKickOff = { startNewMatch(pickNewRival = false) }
                        )
                    }

                    TouchlinePhase.LIVE -> {
                        // Broadcast Scoreboard + Momentum Strip
                        TouchlineScoreboardCard(
                            userClubName = userClubName,
                            userClubTag = userClubTag,
                            userPrimary = userPrimary,
                            rival = rival,
                            snapshot = snapshot,
                            isFastForward = isFastForward,
                            onToggleSpeed = { isFastForward = !isFastForward }
                        )

                        // Live 2D Animated Tactical Pitch
                        TouchlineLivePitchCard(
                            userPrimary = userPrimary,
                            userAccent = userAccent,
                            rival = rival,
                            snapshot = snapshot
                        )

                        // Team Stamina & Rival Coach Readout
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, Color(0xFFD6E4DC)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "SQUAD STAMINA",
                                            style = MonoSmall,
                                            color = OnSurfaceVariant
                                        )
                                        Text(
                                            text = "${snapshot.stamina.toInt()}%",
                                            style = MonoSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = when {
                                                snapshot.stamina >= 60f -> Color(0xFF047857)
                                                snapshot.stamina >= 32f -> Color(0xFFD97706)
                                                else -> Color(0xFFDC2626)
                                            }
                                        )
                                        if (snapshot.superSubBoostMins > 0) {
                                            Surface(
                                                shape = FullRoundedShape,
                                                color = Color(0xFFFEF3C7)
                                            ) {
                                                Text(
                                                    text = "FRESH LEGS ${snapshot.superSubBoostMins}'",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF92400E),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                    }

                                    Surface(
                                        shape = FullRoundedShape,
                                        color = Color(0xFFF1F5F9),
                                        border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                                    ) {
                                        Text(
                                            text = "${rival.tag}: ${snapshot.rivalMentality.shortLabel}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = OnSurface,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(FullRoundedShape)
                                        .background(Color(0xFFE2E8F0))
                                ) {
                                    val staminaColor = when {
                                        snapshot.stamina >= 60f -> Color(0xFF059669)
                                        snapshot.stamina >= 32f -> Color(0xFFF59E0B)
                                        else -> Color(0xFFDC2626)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth((snapshot.stamina / 100f).coerceIn(0.04f, 1f))
                                            .fillMaxHeight()
                                            .clip(FullRoundedShape)
                                            .background(staminaColor)
                                    )
                                }

                                // 3-Way Mentality Selector
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    TouchlineMentality.entries.forEach { mode ->
                                        val selected = snapshot.mentality == mode
                                        val modeAccent = when (mode) {
                                            TouchlineMentality.LOW_BLOCK -> Color(0xFF1D4ED8)
                                            TouchlineMentality.BALANCED -> Color(0xFF047857)
                                            TouchlineMentality.GEGENPRESS -> Color(0xFFB91C1C)
                                        }
                                        Surface(
                                            onClick = {
                                                snapshot = snapshot.copy(mentality = mode)
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (selected) modeAccent else Color(0xFFF8FAFC),
                                            border = BorderStroke(
                                                width = if (selected) 0.dp else 1.dp,
                                                color = Color(0xFFCBD5E1)
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = mode.label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (selected) Color.White else OnSurface,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // 2x2 Live Touchline Tactical Calls
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TouchlineCallButton(
                                    action = TouchlineAction.COUNTER_ATTACK,
                                    icon = Icons.Rounded.Bolt,
                                    accentColor = Color(0xFF047857),
                                    cooldown = snapshot.cooldowns[TouchlineAction.COUNTER_ATTACK] ?: 0,
                                    badge = if (snapshot.rivalMentality == TouchlineMentality.GEGENPRESS) "HOT" else null,
                                    enabled = (snapshot.cooldowns[TouchlineAction.COUNTER_ATTACK] ?: 0) == 0,
                                    onClick = {
                                        snapshot = TouchlineManagerEngine.triggerAction(
                                            snapshot, TouchlineAction.COUNTER_ATTACK, difficulty, userClubName, rival
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                TouchlineCallButton(
                                    action = TouchlineAction.SET_PIECE,
                                    icon = Icons.Rounded.Flag,
                                    accentColor = Color(0xFFB45309),
                                    cooldown = snapshot.cooldowns[TouchlineAction.SET_PIECE] ?: 0,
                                    badge = if (snapshot.rivalMentality == TouchlineMentality.LOW_BLOCK) "HOT" else null,
                                    enabled = (snapshot.cooldowns[TouchlineAction.SET_PIECE] ?: 0) == 0,
                                    onClick = {
                                        snapshot = TouchlineManagerEngine.triggerAction(
                                            snapshot, TouchlineAction.SET_PIECE, difficulty, userClubName, rival
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TouchlineCallButton(
                                    action = TouchlineAction.SUPER_SUB,
                                    icon = Icons.Rounded.SwapHoriz,
                                    accentColor = Color(0xFF1D4ED8),
                                    cooldown = snapshot.cooldowns[TouchlineAction.SUPER_SUB] ?: 0,
                                    badge = "${snapshot.subsRemaining} LEFT",
                                    enabled = snapshot.subsRemaining > 0 && (snapshot.cooldowns[TouchlineAction.SUPER_SUB] ?: 0) == 0,
                                    onClick = {
                                        snapshot = TouchlineManagerEngine.triggerAction(
                                            snapshot, TouchlineAction.SUPER_SUB, difficulty, userClubName, rival
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                TouchlineCallButton(
                                    action = TouchlineAction.HIGH_PRESS,
                                    icon = Icons.Rounded.Shield,
                                    accentColor = Color(0xFF9F1239),
                                    cooldown = snapshot.cooldowns[TouchlineAction.HIGH_PRESS] ?: 0,
                                    badge = null,
                                    enabled = (snapshot.cooldowns[TouchlineAction.HIGH_PRESS] ?: 0) == 0,
                                    onClick = {
                                        snapshot = TouchlineManagerEngine.triggerAction(
                                            snapshot, TouchlineAction.HIGH_PRESS, difficulty, userClubName, rival
                                        )
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Compact Live Commentary Ticker
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "LIVE TOUCHLINE FEED",
                                    style = MonoSmall,
                                    color = OnSurfaceVariant
                                )
                                snapshot.feed.take(3).forEach { item ->
                                    val dotColor = when (item.tone) {
                                        TouchlineEventTone.USER_GOAL -> Color(0xFF059669)
                                        TouchlineEventTone.RIVAL_GOAL -> Color(0xFFDC2626)
                                        TouchlineEventTone.TACTIC_ALERT -> Color(0xFFD97706)
                                        TouchlineEventTone.USER_CHANCE -> Color(0xFF1D4ED8)
                                        TouchlineEventTone.NEUTRAL -> Color(0xFF94A3B8)
                                    }
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = "${item.minute}'",
                                            style = MonoSmall,
                                            color = dotColor,
                                            modifier = Modifier.width(28.dp)
                                        )
                                        Text(
                                            text = item.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (item.tone == TouchlineEventTone.USER_GOAL || item.tone == TouchlineEventTone.RIVAL_GOAL) {
                                                FontWeight.Bold
                                            } else {
                                                FontWeight.Normal
                                            },
                                            color = OnSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    TouchlinePhase.FULL_TIME -> {
                        val (xp, coins, crownsBase) = TouchlineManagerEngine.calculateRewards(
                            snapshot.userGoals,
                            snapshot.rivalGoals,
                            difficulty
                        )
                        TouchlineFullTimeCard(
                            userClubName = userClubName,
                            rival = rival,
                            snapshot = snapshot,
                            difficulty = difficulty,
                            xpEarned = xp,
                            coinsEarned = coins,
                            crownsBase = crownsBase,
                            onRematch = { startNewMatch(pickNewRival = false) },
                            onNewOpponent = {
                                rival = TouchlineManagerEngine.pickRandomRival(rival.tag)
                                phase = TouchlinePhase.PRE_MATCH
                            },
                            onBackToHub = onBackClick
                        )
                    }
                }
            }
        }
    }

    if (showGuideDialog) {
        AlertDialog(
            onDismissRequest = { showGuideDialog = false },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "Touchline Tactics Guide",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "• Switch between Low Block (recovers stamina & absorbs pressure), Balanced, and Gegenpress (pushes high for goals but drains stamina).",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface
                    )
                    Text(
                        text = "• Watch the Rival Coach badge! When they push into Press, trigger Counter-Attack. When they drop into Low Block, use Set-Piece Play.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface
                    )
                    Text(
                        text = "• You have 2 Super-Subs per match to restore +35% stamina and supercharge finishing for 12 match minutes.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface
                    )
                    Text(
                        text = "• Win the 90-minute match to earn the Manager of the Year trophy for your Profile Cabinet!",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF047857)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showGuideDialog = false }) {
                    Text("Ready")
                }
            }
        )
    }
}

@Composable
private fun TouchlinePreMatchCard(
    userClubName: String,
    userClubTag: String,
    userPrimary: Color,
    stadiumName: String,
    rival: RivalClubSpec,
    selectedDifficulty: TouchlineDifficulty,
    onSelectDifficulty: (TouchlineDifficulty) -> Unit,
    onShuffleRival: () -> Unit,
    onKickOff: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(1.5.dp, Color(0xFFD2E5DA)),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Fixture Banner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0xFF0B291E),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stadiumName.uppercase(),
                        style = MonoSmall,
                        color = Color(0xFFA7F3D0),
                        letterSpacing = 1.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(userPrimary)
                                    .border(2.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = userClubTag,
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = userClubName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "YOUR CLUB",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF6EE7B7)
                            )
                        }

                        Text(
                            text = "VS",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFF4CA64)
                        )

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(rival.primaryColor)
                                    .border(2.dp, rival.accentColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = rival.tag,
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = rival.name,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = rival.styleLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFDE68A)
                            )
                        }
                    }

                    TextButton(onClick = onShuffleRival) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = Color(0xFFA7F3D0),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Change Opponent",
                            color = Color(0xFFA7F3D0),
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Difficulty Picker
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "MATCH DIFFICULTY",
                    style = MonoSmall,
                    color = OnSurfaceVariant
                )
                TouchlineDifficulty.entries.forEach { diff ->
                    val selected = diff == selectedDifficulty
                    Surface(
                        onClick = { onSelectDifficulty(diff) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 1.dp,
                            color = if (selected) Color(0xFF059669) else Color(0xFFE2E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = diff.label,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                                Text(
                                    text = diff.subtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariant
                                )
                            }
                            Surface(
                                shape = FullRoundedShape,
                                color = if (selected) Color(0xFF047857) else Color(0xFFE2E8F0)
                            ) {
                                Text(
                                    text = "${diff.rewardMultiplier}x REWARDS",
                                    style = MonoSmall,
                                    color = if (selected) Color.White else OnSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onKickOff,
                shape = FullRoundedShape,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = null,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Kick Off (60s Match)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun TouchlineScoreboardCard(
    userClubName: String,
    userClubTag: String,
    userPrimary: Color,
    rival: RivalClubSpec,
    snapshot: TouchlineMatchSnapshot,
    isFastForward: Boolean,
    onToggleSpeed: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0F172A),
        border = BorderStroke(1.5.dp, Color(0xFF1E293B)),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // User Club
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(userPrimary)
                            .border(1.5.dp, Color.White, CircleShape)
                    )
                    Text(
                        text = userClubTag,
                        style = MonoSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Text(
                        text = userClubName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Score & Minute
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1E293B)
                    ) {
                        Text(
                            text = "${snapshot.userGoals}  -  ${snapshot.rivalGoals}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        onClick = onToggleSpeed,
                        shape = FullRoundedShape,
                        color = if (isFastForward) Color(0xFFD97706) else Color(0xFF047857)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "${snapshot.minute}'",
                                style = MonoSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Icon(
                                imageVector = Icons.Rounded.FastForward,
                                contentDescription = "Toggle 2x speed",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                // Rival Club
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.End,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = rival.tag,
                        style = MonoSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(rival.primaryColor)
                            .border(1.5.dp, rival.accentColor, CircleShape)
                    )
                }
            }

            // Live Momentum Tug-of-War Bar
            val userShare = ((snapshot.momentum + 1f) * 0.5f).coerceIn(0.12f, 0.88f)
            val animShare by animateFloatAsState(
                targetValue = userShare,
                animationSpec = tween(420, easing = FastOutSlowInEasing),
                label = "momentum_share"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(FullRoundedShape)
                    .background(rival.primaryColor)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animShare)
                        .fillMaxHeight()
                        .background(Color(0xFF10B981))
                )
            }
        }
    }
}

@Composable
private fun TouchlineLivePitchCard(
    userPrimary: Color,
    userAccent: Color,
    rival: RivalClubSpec,
    snapshot: TouchlineMatchSnapshot
) {
    val animBallX by animateFloatAsState(
        targetValue = snapshot.ballX,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "ball_x"
    )
    val animBallY by animateFloatAsState(
        targetValue = snapshot.ballY,
        animationSpec = tween(520, easing = FastOutSlowInEasing),
        label = "ball_y"
    )
    val animUserShift by animateFloatAsState(
        targetValue = snapshot.mentality.lineShift,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "user_line_shift"
    )
    val animRivalShift by animateFloatAsState(
        targetValue = -snapshot.rivalMentality.lineShift,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "rival_line_shift"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = Color(0xFF0E5A31),
        border = BorderStroke(2.dp, Color(0xFF14532D)),
        shadowElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .height(206.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val padX = 12.dp.toPx()
                val padY = 10.dp.toPx()
                val fieldW = w - padX * 2f
                val fieldH = h - padY * 2f

                // Mowed vertical pitch stripes
                val stripes = 10
                val sw = w / stripes
                for (i in 0 until stripes) {
                    drawRect(
                        color = if (i % 2 == 0) Color(0xFF146C3A) else Color(0xFF1A7C44),
                        topLeft = Offset(i * sw, 0f),
                        size = Size(sw + 1f, h)
                    )
                }

                // Pitch markings
                val chalk = Color.White.copy(alpha = 0.78f)
                val stroke = Stroke(width = 1.6.dp.toPx())
                drawRect(chalk, Offset(padX, padY), Size(fieldW, fieldH), style = stroke)
                drawLine(chalk, Offset(w * 0.5f, padY), Offset(w * 0.5f, h - padY), strokeWidth = 1.6.dp.toPx())
                drawCircle(chalk, radius = fieldH * 0.19f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                drawCircle(chalk, radius = 2.5.dp.toPx(), center = Offset(w * 0.5f, h * 0.5f))

                // Left & Right 18-yard boxes
                val boxW = fieldW * 0.15f
                val boxH = fieldH * 0.54f
                drawRect(chalk, Offset(padX, (h - boxH) * 0.5f), Size(boxW, boxH), style = stroke)
                drawRect(chalk, Offset(w - padX - boxW, (h - boxH) * 0.5f), Size(boxW, boxH), style = stroke)

                // Formation base coordinates (User attacks LEFT -> RIGHT; Rival attacks RIGHT -> LEFT)
                val userBase = listOf(
                    0.07f to 0.50f, // GK
                    0.24f to 0.22f, 0.22f to 0.50f, 0.24f to 0.78f, // DEF
                    0.41f to 0.32f, 0.41f to 0.68f, // MID
                    0.57f to 0.36f, 0.57f to 0.64f  // FWD
                )
                val rivalBase = listOf(
                    0.93f to 0.50f, // GK
                    0.76f to 0.22f, 0.78f to 0.50f, 0.76f to 0.78f, // DEF
                    0.59f to 0.32f, 0.59f to 0.68f, // MID
                    0.43f to 0.36f, 0.43f to 0.64f  // FWD
                )

                val dotR = 7.dp.toPx()
                val ballPullX = (animBallX - 0.5f) * 0.18f
                val ballPullY = (animBallY - 0.5f) * 0.12f
                val wave = sin(snapshot.minute * 0.75f) * 0.015f

                // Draw User Squad
                userBase.forEachIndexed { idx, (bx, by) ->
                    val isGk = idx == 0
                    val px = if (isGk) bx else (bx + animUserShift + ballPullX + wave * (idx % 2)).coerceIn(0.11f, 0.89f)
                    val py = if (isGk) by + ballPullY * 0.4f else (by + ballPullY).coerceIn(0.12f, 0.88f)
                    val pos = Offset(padX + px * fieldW, padY + py * fieldH)
                    drawCircle(Color.Black.copy(alpha = 0.28f), dotR, pos + Offset(1.5f, 2f))
                    drawCircle(if (isGk) Color(0xFFF59E0B) else userPrimary, dotR, pos)
                    drawCircle(if (isGk) Color.White else userAccent, dotR, pos, style = Stroke(1.8.dp.toPx()))
                }

                // Draw Rival Squad
                rivalBase.forEachIndexed { idx, (bx, by) ->
                    val isGk = idx == 0
                    val px = if (isGk) bx else (bx + animRivalShift + ballPullX - wave * (idx % 2)).coerceIn(0.11f, 0.89f)
                    val py = if (isGk) by + ballPullY * 0.4f else (by + ballPullY).coerceIn(0.12f, 0.88f)
                    val pos = Offset(padX + px * fieldW, padY + py * fieldH)
                    drawCircle(Color.Black.copy(alpha = 0.28f), dotR, pos + Offset(1.5f, 2f))
                    drawCircle(if (isGk) Color(0xFF38BDF8) else rival.primaryColor, dotR, pos)
                    drawCircle(rival.accentColor, dotR, pos, style = Stroke(1.8.dp.toPx()))
                }

                // Animated Football
                val ballCenter = Offset(padX + animBallX * fieldW, padY + animBallY * fieldH)
                val ballR = 5.5.dp.toPx()
                drawCircle(Color.Black.copy(alpha = 0.38f), ballR, ballCenter + Offset(1.5f, 2.5f))
                drawCircle(Color.White, ballR, ballCenter)
                drawCircle(Color(0xFF0F172A), ballR * 0.42f, ballCenter)
                drawCircle(Color(0xFF0F172A), ballR, ballCenter, style = Stroke(1.1.dp.toPx()))
            }

            // Animated Goal Celebration Overlay
            androidx.compose.animation.AnimatedVisibility(
                visible = snapshot.goalBannerText != null,
                enter = fadeIn(tween(180)) + scaleIn(initialScale = 0.86f, animationSpec = tween(220)),
                exit = fadeOut(tween(240)),
                modifier = Modifier.align(Alignment.Center)
            ) {
                Surface(
                    shape = FullRoundedShape,
                    color = if (snapshot.goalBannerIsUser) Color(0xEB047857) else Color(0xEB991B1B),
                    border = BorderStroke(2.dp, Color(0xFFF4CA64)),
                    shadowElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SportsSoccer,
                            contentDescription = null,
                            tint = Color(0xFFF4CA64),
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = snapshot.goalBannerText.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Black,
                            color = Color.White,
                            letterSpacing = 0.6.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TouchlineCallButton(
    action: TouchlineAction,
    icon: ImageVector,
    accentColor: Color,
    cooldown: Int,
    badge: String?,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = { if (enabled) onClick() },
        shape = RoundedCornerShape(16.dp),
        color = if (enabled) SurfaceContainerLowest else Color(0xFFF1F5F9),
        border = BorderStroke(
            width = if (enabled) 1.5.dp else 1.dp,
            color = if (enabled) accentColor.copy(alpha = 0.55f) else Color(0xFFCBD5E1)
        ),
        modifier = modifier.height(68.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (enabled) accentColor else Color(0xFF94A3B8)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = action.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (enabled) OnSurface else OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = when {
                        cooldown > 0 -> "Ready in ${cooldown}'"
                        badge != null -> "$badge • ${action.hint}"
                        else -> action.hint
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (badge == "HOT" && enabled) accentColor else OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun TouchlineFullTimeCard(
    userClubName: String,
    rival: RivalClubSpec,
    snapshot: TouchlineMatchSnapshot,
    difficulty: TouchlineDifficulty,
    xpEarned: Int,
    coinsEarned: Int,
    crownsBase: Int,
    onRematch: () -> Unit,
    onNewOpponent: () -> Unit,
    onBackToHub: () -> Unit
) {
    val won = snapshot.userGoals > snapshot.rivalGoals
    val draw = snapshot.userGoals == snapshot.rivalGoals

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(
            width = 1.5.dp,
            color = if (won) Color(0xFFE6C27A) else OutlineVariant
        ),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (won) {
                StepHubTrophyArtwork(
                    type = StepHubTrophyType.MANAGER_OF_THE_YEAR,
                    metalTier = TrophyMetalTier.GOLD,
                    modifier = Modifier.size(84.dp)
                )
            } else {
                Surface(
                    shape = CircleShape,
                    color = if (draw) Color(0xFFFEF3C7) else Color(0xFFFEF2F2),
                    modifier = Modifier.size(64.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.SportsSoccer,
                            contentDescription = null,
                            tint = if (draw) Color(0xFFB45309) else Color(0xFFDC2626),
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = when {
                        won -> "TOUCHLINE MASTERCLASS!"
                        draw -> "HONORS EVEN AT FULL TIME"
                        else -> "TOUGH DEFEAT AT FULL TIME"
                    },
                    style = MonoSmall,
                    fontWeight = FontWeight.Bold,
                    color = when {
                        won -> Color(0xFF047857)
                        draw -> Color(0xFFB45309)
                        else -> Color(0xFFDC2626)
                    }
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$userClubName ${snapshot.userGoals} – ${snapshot.rivalGoals} ${rival.name}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = OnSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (won) {
                        "Manager of the Year trophy added to your Profile Cabinet!"
                    } else {
                        "Out-coach ${rival.name} to win the Manager of the Year trophy."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }

            // Match Stats Row
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("${snapshot.userShots} – ${snapshot.rivalShots}", style = MonoSmall, color = OnSurface)
                        Text("Shots", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(difficulty.label, style = MonoSmall, color = Color(0xFF047857))
                        Text("Tier", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("+$xpEarned XP", style = MonoSmall, color = Color(0xFF1D4ED8))
                        Text("+$coinsEarned Coins", style = MaterialTheme.typography.labelSmall, color = Color(0xFFB57614))
                    }
                }
            }

            Text(
                text = "Base StepCrowns: +$crownsBase (minus 10 per goal conceded)",
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onNewOpponent,
                    shape = FullRoundedShape,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Change Rival")
                }
                Button(
                    onClick = onRematch,
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                    modifier = Modifier.weight(1.2f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Rematch")
                }
            }

            TextButton(onClick = onBackToHub) {
                Text("Back to StepHub")
            }
        }
    }
}
