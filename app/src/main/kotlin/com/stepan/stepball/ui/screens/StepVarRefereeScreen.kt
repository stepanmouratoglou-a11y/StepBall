package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sports
import androidx.compose.material.icons.rounded.Timer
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
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.data.VarPitchLane
import com.stepan.stepball.data.VarRefereeScenarioBank
import com.stepan.stepball.data.VarScenarioBlueprint
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.TrophyMetalTier
import com.stepan.stepball.ui.components.StepHubTrophyArtwork
import com.stepan.stepball.ui.components.VarRefereeBackground
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import kotlinx.coroutines.delay
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

// ─────────────────────────────────────────────────────────────────────────────
// Pure Domain Models & Procedural Scenario Engine (JVM unit-testable)
// ─────────────────────────────────────────────────────────────────────────────

enum class VarCallType {
    OFFSIDE_CHECK,
    PENALTY_CHECK
}

enum class PenaltySubCase {
    FOUL_INSIDE_BOX,
    CLEAN_BALL_TACKLE,
    FOUL_OUTSIDE_BOX
}

data class VarPoint(val x: Float, val y: Float)

data class VarScenario(
    val index: Int,
    val matchMinute: Int,
    val callType: VarCallType,
    /** true = OFFSIDE (for offside check) or PENALTY (for penalty check). */
    val isInfraction: Boolean,
    val penaltySubCase: PenaltySubCase? = null,
    val marginCm: Int,
    val headline: String,
    val verdictNote: String,
    // Normalized 0..1 pitch coordinates (attacking upward toward y = 0.08 goal line)
    val passerStart: VarPoint,
    val passerFreeze: VarPoint,
    val attackerStart: VarPoint,
    val attackerFreeze: VarPoint,
    val defenderStart: VarPoint,
    val defenderFreeze: VarPoint,
    val extraDefenders: List<Pair<VarPoint, VarPoint>>,
    val ballStart: VarPoint,
    val ballFreeze: VarPoint,
    val ballPostReveal: VarPoint
)

object StepVarRefereeEngine {

    const val SHIFT_CALL_COUNT = 10
    const val TROPHY_MIN_ACCURATE = 8
    const val DECISION_WINDOW_MS = 3_600L

    val totalScenarioBlueprints: Int get() = VarRefereeScenarioBank.totalCount

    fun generateShift(
        count: Int = SHIFT_CALL_COUNT,
        random: Random = Random.Default
    ): List<VarScenario> {
        val offsidePool = VarRefereeScenarioBank.allBlueprints
            .filter { it.callType == VarCallType.OFFSIDE_CHECK }
            .shuffled(random)
        val penaltyPool = VarRefereeScenarioBank.allBlueprints
            .filter { it.callType == VarCallType.PENALTY_CHECK }
            .shuffled(random)

        val offsideCount = ((count * 65) / 100).coerceIn(1, count - 1)
        val penaltyCount = (count - offsideCount).coerceAtLeast(1)

        val chosenBlueprints = (
            offsidePool.take(offsideCount) + penaltyPool.take(penaltyCount)
            ).shuffled(random)

        val baseMinutes = listOf(9, 17, 26, 35, 44, 53, 62, 74, 83, 91)

        return chosenBlueprints.mapIndexed { idx, blueprint ->
            val minute = (baseMinutes.getOrElse(idx) { 10 + idx * 8 } + random.nextInt(-3, 4)).coerceIn(4, 94)
            val difficultyTier = when {
                idx < 3 -> 0 // Clear calls
                idx < 7 -> 1 // Match tempo
                else -> 2    // Millimeter VAR calls
            }
            if (blueprint.callType == VarCallType.OFFSIDE_CHECK) {
                buildOffsideScenario(idx, minute, difficultyTier, blueprint, random)
            } else {
                buildPenaltyScenario(idx, minute, difficultyTier, blueprint, random)
            }
        }
    }

    private fun buildOffsideScenario(
        idx: Int,
        minute: Int,
        difficultyTier: Int,
        blueprint: VarScenarioBlueprint,
        random: Random
    ): VarScenario {
        val isOffside = random.nextBoolean()
        // Pitch delta in normalized Y (attacking upward, so smaller Y = closer to goal = offside!)
        val deltaY = when (difficultyTier) {
            0 -> random.nextFloat() * 0.032f + 0.056f  // 0.056 .. 0.088 (~75..135 cm)
            1 -> random.nextFloat() * 0.022f + 0.029f  // 0.029 .. 0.051 (~32..65 cm)
            else -> random.nextFloat() * 0.011f + 0.014f // 0.014 .. 0.025 (~11..28 cm)
        }
        val marginCm = (deltaY * 1450f).roundToInt().coerceIn(9, 155)

        val defLineY = when (blueprint.lane) {
            VarPitchLane.DEEP_TRAP -> random.nextFloat() * 0.09f + 0.43f
            else -> random.nextFloat() * 0.14f + 0.33f
        }
        val attackerY = if (isOffside) defLineY - deltaY else defLineY + deltaY

        val attackRightSide = when (blueprint.lane) {
            VarPitchLane.RIGHT_WING -> true
            VarPitchLane.LEFT_WING -> false
            else -> random.nextBoolean()
        }
        val attackerX = when (blueprint.lane) {
            VarPitchLane.RIGHT_WING -> random.nextFloat() * 0.18f + 0.64f
            VarPitchLane.LEFT_WING -> random.nextFloat() * 0.18f + 0.18f
            VarPitchLane.CENTRAL_SPLIT -> random.nextFloat() * 0.24f + 0.38f
            else -> if (attackRightSide) random.nextFloat() * 0.22f + 0.56f else random.nextFloat() * 0.22f + 0.22f
        }
        val lastDefX = if (attackerX >= 0.5f) {
            (attackerX - 0.14f - random.nextFloat() * 0.14f).coerceIn(0.24f, 0.72f)
        } else {
            (attackerX + 0.14f + random.nextFloat() * 0.14f).coerceIn(0.28f, 0.76f)
        }

        val passerX = when (blueprint.lane) {
            VarPitchLane.DIAGONAL_SWITCH -> if (attackerX >= 0.5f) 0.18f + random.nextFloat() * 0.10f else 0.72f + random.nextFloat() * 0.10f
            else -> (0.5f + (if (attackRightSide) -0.18f else 0.18f) + random.nextFloat() * 0.12f - 0.06f).coerceIn(0.20f, 0.80f)
        }
        val passerY = (defLineY + 0.26f + random.nextFloat() * 0.10f).coerceIn(0.64f, 0.85f)

        // Two additional defenders stepping up slightly higher (further from goal => larger Y than defLineY)
        // so the player must identify the true last outfield defender!
        val extra1X = if (lastDefX > 0.5f) (lastDefX - 0.24f).coerceIn(0.16f, 0.44f) else (lastDefX + 0.24f).coerceIn(0.56f, 0.84f)
        val extra1FreezeY = defLineY + 0.045f + random.nextFloat() * 0.055f
        val extra2X = if (attackRightSide) 0.18f + random.nextFloat() * 0.12f else 0.70f + random.nextFloat() * 0.12f
        val extra2FreezeY = defLineY + 0.075f + random.nextFloat() * 0.07f

        val attackerStart = VarPoint(attackerX + (if (attackRightSide) 0.03f else -0.03f), (attackerY + 0.17f).coerceAtMost(0.82f))
        val attackerFreeze = VarPoint(attackerX, attackerY)
        val defStart = VarPoint(lastDefX, (defLineY + 0.05f).coerceAtMost(0.75f))
        val defFreeze = VarPoint(lastDefX, defLineY)
        val passerStart = VarPoint(passerX, (passerY + 0.08f).coerceAtMost(0.92f))
        val passerFreeze = VarPoint(passerX, passerY)

        val ballStart = VarPoint(passerStart.x + 0.015f, passerStart.y - 0.025f)
        val ballFreeze = VarPoint(passerFreeze.x + (attackerFreeze.x - passerFreeze.x) * 0.10f, passerFreeze.y - 0.03f)
        val ballPost = VarPoint(attackerFreeze.x, (attackerFreeze.y - 0.10f).coerceAtLeast(0.14f))

        val verdictNote = if (isOffside) {
            "OFFSIDE by $marginCm cm — attacker leaned ahead of the last defender."
        } else {
            "ONSIDE by $marginCm cm — last defender's heel kept the runner level."
        }

        return VarScenario(
            index = idx,
            matchMinute = minute,
            callType = VarCallType.OFFSIDE_CHECK,
            isInfraction = isOffside,
            penaltySubCase = null,
            marginCm = marginCm,
            headline = blueprint.headline,
            verdictNote = verdictNote,
            passerStart = passerStart,
            passerFreeze = passerFreeze,
            attackerStart = attackerStart,
            attackerFreeze = attackerFreeze,
            defenderStart = defStart,
            defenderFreeze = defFreeze,
            extraDefenders = listOf(
                VarPoint(extra1X, extra1FreezeY + 0.04f) to VarPoint(extra1X, extra1FreezeY),
                VarPoint(extra2X, extra2FreezeY + 0.05f) to VarPoint(extra2X, extra2FreezeY)
            ),
            ballStart = ballStart,
            ballFreeze = ballFreeze,
            ballPostReveal = ballPost
        )
    }

    private fun buildPenaltyScenario(
        idx: Int,
        minute: Int,
        difficultyTier: Int,
        blueprint: VarScenarioBlueprint,
        random: Random
    ): VarScenario {
        val subCase = blueprint.preferredPenaltyCase ?: run {
            val roll = random.nextFloat()
            when {
                roll < 0.50f -> PenaltySubCase.FOUL_INSIDE_BOX
                roll < 0.78f -> PenaltySubCase.CLEAN_BALL_TACKLE
                else -> PenaltySubCase.FOUL_OUTSIDE_BOX
            }
        }
        val isPenalty = subCase == PenaltySubCase.FOUL_INSIDE_BOX

        // In penalty view, the white 18-yard penalty box line sits at y = 0.54 (box spans x = 0.14..0.86, y = 0.08..0.54)
        val boxLineY = 0.54f
        val fromLeft = random.nextBoolean()
        val contactX = if (fromLeft) {
            0.30f + random.nextFloat() * 0.18f
        } else {
            0.52f + random.nextFloat() * 0.18f
        }

        val contactY = when (subCase) {
            PenaltySubCase.FOUL_INSIDE_BOX -> when (difficultyTier) {
                0 -> 0.34f + random.nextFloat() * 0.10f
                1 -> 0.41f + random.nextFloat() * 0.07f
                else -> 0.47f + random.nextFloat() * 0.04f // Right inside the 18-yard line!
            }
            PenaltySubCase.CLEAN_BALL_TACKLE -> 0.34f + random.nextFloat() * 0.12f
            PenaltySubCase.FOUL_OUTSIDE_BOX -> when (difficultyTier) {
                0 -> boxLineY + 0.075f + random.nextFloat() * 0.04f
                1 -> boxLineY + 0.045f + random.nextFloat() * 0.03f
                else -> boxLineY + 0.025f + random.nextFloat() * 0.022f // Just outside the line!
            }
        }

        val attackerStart = VarPoint(contactX + (if (fromLeft) -0.10f else 0.10f), (contactY + 0.22f).coerceAtMost(0.88f))
        val attackerFreeze = VarPoint(contactX, contactY)

        // Defender slides in from opposite flank
        val defSideOffset = if (fromLeft) 0.16f else -0.16f
        val defenderStart = VarPoint((contactX + defSideOffset).coerceIn(0.16f, 0.84f), (contactY + 0.07f).coerceAtMost(0.86f))
        val defenderFreeze = when (subCase) {
            PenaltySubCase.CLEAN_BALL_TACKLE -> VarPoint(
                contactX + (if (fromLeft) 0.042f else -0.042f),
                contactY - 0.032f // Reaches out cleanly ahead to sweep the ball!
            )
            PenaltySubCase.FOUL_INSIDE_BOX, PenaltySubCase.FOUL_OUTSIDE_BOX -> VarPoint(
                contactX + (if (fromLeft) 0.026f else -0.026f),
                contactY + 0.020f // Catches attacker's trailing leg!
            )
        }

        val ballStart = VarPoint(attackerStart.x + (if (fromLeft) 0.02f else -0.02f), attackerStart.y - 0.03f)
        val ballFreeze = when (subCase) {
            PenaltySubCase.CLEAN_BALL_TACKLE -> VarPoint(
                contactX + (if (fromLeft) 0.048f else -0.048f),
                contactY - 0.040f // Right on defender's boot!
            )
            PenaltySubCase.FOUL_INSIDE_BOX, PenaltySubCase.FOUL_OUTSIDE_BOX -> VarPoint(
                contactX + (if (fromLeft) -0.05f else 0.05f),
                contactY - 0.085f // Attacker already tapped ball away cleanly; defender only hits legs!
            )
        }
        val ballPost = when (subCase) {
            PenaltySubCase.CLEAN_BALL_TACKLE -> VarPoint(
                (contactX + (if (fromLeft) 0.22f else -0.22f)).coerceIn(0.10f, 0.90f),
                contactY - 0.14f
            )
            else -> VarPoint(ballFreeze.x, (ballFreeze.y - 0.09f).coerceAtLeast(0.12f))
        }

        val marginCm = when (subCase) {
            PenaltySubCase.FOUL_INSIDE_BOX -> ((boxLineY - contactY) * 900f).roundToInt().coerceIn(14, 190)
            PenaltySubCase.CLEAN_BALL_TACKLE -> (16 + random.nextInt(26))
            PenaltySubCase.FOUL_OUTSIDE_BOX -> ((contactY - boxLineY) * 900f).roundToInt().coerceIn(12, 130)
        }

        val verdictNote = when (subCase) {
            PenaltySubCase.FOUL_INSIDE_BOX ->
                "PENALTY! Clipped the attacker's legs $marginCm cm inside the box — zero ball contact."
            PenaltySubCase.CLEAN_BALL_TACKLE ->
                "PLAY ON! Clean sliding tackle — defender swept the ball first by $marginCm cm."
            PenaltySubCase.FOUL_OUTSIDE_BOX ->
                "PLAY ON (Free Kick)! Contact occurred $marginCm cm OUTSIDE the 18-yard line."
        }

        val supportingDefX = if (fromLeft) 0.72f else 0.28f
        return VarScenario(
            index = idx,
            matchMinute = minute,
            callType = VarCallType.PENALTY_CHECK,
            isInfraction = isPenalty,
            penaltySubCase = subCase,
            marginCm = marginCm,
            headline = blueprint.headline,
            verdictNote = verdictNote,
            passerStart = VarPoint(0.5f, 0.90f),
            passerFreeze = VarPoint(0.5f, 0.85f),
            attackerStart = attackerStart,
            attackerFreeze = attackerFreeze,
            defenderStart = defenderStart,
            defenderFreeze = defenderFreeze,
            extraDefenders = listOf(
                VarPoint(supportingDefX, 0.36f) to VarPoint(supportingDefX, 0.30f)
            ),
            ballStart = ballStart,
            ballFreeze = ballFreeze,
            ballPostReveal = ballPost
        )
    }

    fun calculateRewards(correctCalls: Int, avgReactionMs: Long): Triple<Int, Int, Int> {
        val wonTrophy = correctCalls >= TROPHY_MIN_ACCURATE
        val speedBonus = if (avgReactionMs in 1L..1_500L) 15 else 0
        val xp = (40 + correctCalls * 18 + if (wonTrophy) 80 else 0)
        val coins = (15 + correctCalls * 6 + speedBonus + if (wonTrophy) 45 else 0)
        val crownsBase = when {
            correctCalls == SHIFT_CALL_COUNT -> 75
            correctCalls >= 8 -> 62
            correctCalls >= 6 -> 45
            else -> 25
        }
        return Triple(xp, coins, crownsBase)
    }
}

private enum class VarCallPhase {
    REPLAY,
    DECISION,
    REVEAL,
    SUMMARY
}

// ─────────────────────────────────────────────────────────────────────────────
// VAR Referee Screen UI
// ─────────────────────────────────────────────────────────────────────────────

@Composable
fun StepVarRefereeScreen(
    goldenWhistleCount: Int = 0,
    onShiftFinished: (
        wonTrophy: Boolean,
        correctCalls: Int,
        missedCalls: Int,
        avgReactionMs: Long,
        xpEarned: Int,
        coinsEarned: Int,
        crownsBase: Int
    ) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var shiftSeed by remember { mutableIntStateOf(1) }
    val scenarios = remember(shiftSeed) {
        StepVarRefereeEngine.generateShift(StepVarRefereeEngine.SHIFT_CALL_COUNT)
    }

    var callIndex by remember(shiftSeed) { mutableIntStateOf(0) }
    var phase by remember(shiftSeed) { mutableStateOf(VarCallPhase.REPLAY) }
    val callResults = remember(shiftSeed) { mutableStateListOf<Boolean>() }
    var currentStreak by remember(shiftSeed) { mutableIntStateOf(0) }
    var bestStreak by remember(shiftSeed) { mutableIntStateOf(0) }
    var totalReactionMs by remember(shiftSeed) { mutableLongStateOf(0L) }
    var answeredCount by remember(shiftSeed) { mutableIntStateOf(0) }
    var freezeStartedAtMs by remember(shiftSeed) { mutableLongStateOf(0L) }
    var lastCallCorrect by remember(shiftSeed) { mutableStateOf<Boolean?>(null) }
    var lastCallTimedOut by remember(shiftSeed) { mutableStateOf(false) }
    var lastReactionMs by remember(shiftSeed) { mutableLongStateOf(0L) }
    var rewardDispatched by remember(shiftSeed) { mutableStateOf(false) }
    var showRulesDialog by remember { mutableStateOf(false) }

    val scenario = scenarios.getOrElse(callIndex) { scenarios.last() }

    val replayAnim = remember { Animatable(0f) }
    val decisionTimerAnim = remember { Animatable(1f) }
    val varLinesAnim = remember { Animatable(0f) }

    fun submitDecision(userCalledInfraction: Boolean?, timedOut: Boolean = false) {
        if (phase != VarCallPhase.DECISION) return
        val elapsed = (System.currentTimeMillis() - freezeStartedAtMs).coerceIn(120L, StepVarRefereeEngine.DECISION_WINDOW_MS)
        val isCorrect = !timedOut && userCalledInfraction == scenario.isInfraction
        lastCallCorrect = isCorrect
        lastCallTimedOut = timedOut
        lastReactionMs = elapsed
        callResults.add(isCorrect)
        if (!timedOut) {
            totalReactionMs += elapsed
            answeredCount += 1
        }
        if (isCorrect) {
            currentStreak += 1
            if (currentStreak > bestStreak) bestStreak = currentStreak
        } else {
            currentStreak = 0
        }
        phase = VarCallPhase.REVEAL
    }

    fun advanceToNextOrSummary() {
        if (callIndex + 1 < scenarios.size) {
            callIndex += 1
            lastCallCorrect = null
            lastCallTimedOut = false
            phase = VarCallPhase.REPLAY
        } else {
            phase = VarCallPhase.SUMMARY
            if (!rewardDispatched) {
                rewardDispatched = true
                val correct = callResults.count { it }
                val missed = (scenarios.size - correct).coerceAtLeast(0)
                val avgMs = if (answeredCount > 0) totalReactionMs / answeredCount else 0L
                val (xp, coins, crownsBase) = StepVarRefereeEngine.calculateRewards(correct, avgMs)
                onShiftFinished(
                    correct >= StepVarRefereeEngine.TROPHY_MIN_ACCURATE,
                    correct,
                    missed,
                    avgMs,
                    xp,
                    coins,
                    crownsBase
                )
            }
        }
    }

    // Drive phase timelines cleanly
    LaunchedEffect(shiftSeed, callIndex, phase) {
        when (phase) {
            VarCallPhase.REPLAY -> {
                varLinesAnim.snapTo(0f)
                decisionTimerAnim.snapTo(1f)
                replayAnim.snapTo(0f)
                replayAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 1_150, easing = FastOutSlowInEasing)
                )
                freezeStartedAtMs = System.currentTimeMillis()
                phase = VarCallPhase.DECISION
            }
            VarCallPhase.DECISION -> {
                decisionTimerAnim.snapTo(1f)
                decisionTimerAnim.animateTo(
                    targetValue = 0f,
                    animationSpec = tween(
                        durationMillis = StepVarRefereeEngine.DECISION_WINDOW_MS.toInt(),
                        easing = LinearEasing
                    )
                )
                // Time expired!
                submitDecision(userCalledInfraction = null, timedOut = true)
            }
            VarCallPhase.REVEAL -> {
                varLinesAnim.snapTo(0f)
                varLinesAnim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
                )
                delay(1_850L)
                advanceToNextOrSummary()
            }
            VarCallPhase.SUMMARY -> Unit
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        VarRefereeBackground(modifier = Modifier.fillMaxSize())

        Scaffold(containerColor = Color.Transparent) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Top Header Bar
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
                                text = "VAR Referee",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface
                            )
                            Text(
                                text = "Call It Live • 8/10 for Golden Whistle",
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
                                    imageVector = Icons.Rounded.Sports,
                                    contentDescription = null,
                                    tint = Color(0xFFB57614),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "$goldenWhistleCount",
                                    style = MonoSmall,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                        Surface(
                            onClick = { showRulesDialog = true },
                            shape = CircleShape,
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariant),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.HelpOutline,
                                    contentDescription = "How to play",
                                    tint = OnSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (phase == VarCallPhase.SUMMARY) {
                    val correctCount = callResults.count { it }
                    val avgMs = if (answeredCount > 0) totalReactionMs / answeredCount else 0L
                    val (xp, coins, crownsBase) = StepVarRefereeEngine.calculateRewards(correctCount, avgMs)
                    VarShiftSummaryCard(
                        correctCalls = correctCount,
                        totalCalls = scenarios.size,
                        bestStreak = bestStreak,
                        avgReactionMs = avgMs,
                        xpEarned = xp,
                        coinsEarned = coins,
                        crownsBase = crownsBase,
                        onPlayAgain = { shiftSeed += 1 },
                        onBackToHub = onBackClick
                    )
                } else {
                    // Compact Shift Progress & Accuracy Strip
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, Color(0xFFD8E1EC)),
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
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "CALL ${callIndex + 1} / ${scenarios.size}",
                                        style = MonoSmall,
                                        color = Color(0xFF1D4ED8),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = FullRoundedShape,
                                        color = if (scenario.callType == VarCallType.OFFSIDE_CHECK) {
                                            Color(0xFFEFF6FF)
                                        } else {
                                            Color(0xFFFEF3C7)
                                        }
                                    ) {
                                        Text(
                                            text = if (scenario.callType == VarCallType.OFFSIDE_CHECK) {
                                                "OFFSIDE CHECK"
                                            } else {
                                                "PENALTY BOX CHECK"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (scenario.callType == VarCallType.OFFSIDE_CHECK) {
                                                Color(0xFF1E40AF)
                                            } else {
                                                Color(0xFF92400E)
                                            },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (currentStreak >= 2) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.LocalFireDepartment,
                                                contentDescription = null,
                                                tint = Color(0xFFEA580C),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Text(
                                                text = "$currentStreak",
                                                style = MonoSmall,
                                                color = Color(0xFFEA580C)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${callResults.count { it }}/${callResults.size} OK",
                                        style = MonoSmall,
                                        color = Color(0xFF047857)
                                    )
                                }
                            }

                            // 10-call pip tracker
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                repeat(scenarios.size) { idx ->
                                    val pipColor = when {
                                        idx < callResults.size -> if (callResults[idx]) Color(0xFF059669) else Color(0xFFDC2626)
                                        idx == callIndex -> Color(0xFF1D4ED8)
                                        else -> Color(0xFFE2E8F0)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(6.dp)
                                            .clip(FullRoundedShape)
                                            .background(pipColor)
                                    )
                                }
                            }
                        }
                    }

                    // Broadcast VAR Monitor Card
                    VarBroadcastMonitorCard(
                        scenario = scenario,
                        phase = phase,
                        replayProgress = replayAnim.value,
                        timerRemaining = decisionTimerAnim.value,
                        varLinesProgress = varLinesAnim.value,
                        lastCallCorrect = lastCallCorrect,
                        lastCallTimedOut = lastCallTimedOut,
                        lastReactionMs = lastReactionMs
                    )

                    // Legend Strip (Clear team kit colors so the player never guesses which dot is attacker!)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFE11D48))
                                    .border(1.5.dp, Color.White, CircleShape)
                            )
                            Text(
                                text = "Red = Attackers (↑ Goal)",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1D4ED8))
                                    .border(1.5.dp, Color.White, CircleShape)
                            )
                            Text(
                                text = "Blue = Defenders",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }

                    // Decision Action Bar
                    when (phase) {
                        VarCallPhase.REPLAY -> {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF0F172A),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(64.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = Color(0xFFF4CA64),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "WATCHING LIVE PLAY — GET READY...",
                                        style = MonoSmall,
                                        color = Color.White,
                                        letterSpacing = 0.6.sp
                                    )
                                }
                            }
                        }

                        VarCallPhase.DECISION -> {
                            val leftLabel = if (scenario.callType == VarCallType.OFFSIDE_CHECK) "ONSIDE" else "PLAY ON"
                            val leftSub = if (scenario.callType == VarCallType.OFFSIDE_CHECK) "Keep Flag Down" else "No Penalty"
                            val rightLabel = if (scenario.callType == VarCallType.OFFSIDE_CHECK) "OFFSIDE" else "PENALTY"
                            val rightSub = if (scenario.callType == VarCallType.OFFSIDE_CHECK) "Raise Flag" else "Point to Spot"

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                VarDecisionButton(
                                    label = leftLabel,
                                    subtitle = leftSub,
                                    accentColor = Color(0xFF047857),
                                    icon = Icons.Rounded.Check,
                                    onClick = { submitDecision(userCalledInfraction = false) },
                                    modifier = Modifier.weight(1f)
                                )
                                VarDecisionButton(
                                    label = rightLabel,
                                    subtitle = rightSub,
                                    accentColor = Color(0xFFB91C1C),
                                    icon = if (scenario.callType == VarCallType.OFFSIDE_CHECK) {
                                        Icons.Rounded.Flag
                                    } else {
                                        Icons.Rounded.Gavel
                                    },
                                    onClick = { submitDecision(userCalledInfraction = true) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        VarCallPhase.REVEAL -> {
                            val correct = lastCallCorrect == true
                            Surface(
                                onClick = { advanceToNextOrSummary() },
                                shape = RoundedCornerShape(16.dp),
                                color = if (correct) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
                                border = BorderStroke(
                                    1.5.dp,
                                    if (correct) Color(0xFF059669) else Color(0xFFDC2626)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = when {
                                                    lastCallTimedOut -> "TOO SLOW — MISSED CALL"
                                                    correct -> "SPOT-ON CALL!"
                                                    else -> "VAR OVERTURNED"
                                                },
                                                style = MonoSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (correct) Color(0xFF065F46) else Color(0xFF991B1B)
                                            )
                                            if (!lastCallTimedOut) {
                                                Text(
                                                    text = "• ${String.format("%.2fs", lastReactionMs / 1000f)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OnSurfaceVariant
                                                )
                                            }
                                        }
                                        Text(
                                            text = scenario.verdictNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurface
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = CircleShape,
                                        color = if (correct) Color(0xFF059669) else Color(0xFFDC2626),
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = "Next call",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        VarCallPhase.SUMMARY -> Unit
                    }
                }
            }
        }
    }

    if (showRulesDialog) {
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(
                    text = "VAR Booth Rules",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "• Red attackers play UP toward the top goal; Blue are defenders.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface
                    )
                    Text(
                        text = "• OFFSIDE CHECK: Freeze triggers the instant the pass is kicked. If the red runner is closer to the goal than the deepest blue outfield defender, call OFFSIDE.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface
                    )
                    Text(
                        text = "• PENALTY CHECK: Look closely at whether the defender wins the ball cleanly first, or clips the attacker inside vs outside the white 18-yard line.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface
                    )
                    Text(
                        text = "• Score 8/10 or higher to lift the Golden Whistle trophy for your Profile Cabinet!",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFB57614)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text("Got it")
                }
            }
        )
    }
}

@Composable
private fun VarBroadcastMonitorCard(
    scenario: VarScenario,
    phase: VarCallPhase,
    replayProgress: Float,
    timerRemaining: Float,
    varLinesProgress: Float,
    lastCallCorrect: Boolean?,
    lastCallTimedOut: Boolean,
    lastReactionMs: Long
) {
    val infinite = rememberInfiniteTransition(label = "var_rec_dot")
    val recAlpha by infinite.animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rec_alpha"
    )

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF0B1324),
        border = BorderStroke(
            width = 2.dp,
            color = when {
                phase == VarCallPhase.REVEAL && lastCallCorrect == true -> Color(0xFF10B981)
                phase == VarCallPhase.REVEAL && lastCallCorrect == false -> Color(0xFFEF4444)
                phase == VarCallPhase.DECISION -> Color(0xFFF4CA64)
                else -> Color(0xFF24344D)
            }
        ),
        shadowElevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            // Broadcast Top Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF111C33))
                    .padding(horizontal = 14.dp, vertical = 9.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when (phase) {
                                    VarCallPhase.REPLAY -> Color(0xFFEF4444).copy(alpha = recAlpha)
                                    VarCallPhase.DECISION -> Color(0xFFF4CA64)
                                    else -> Color(0xFF10B981)
                                }
                            )
                    )
                    Text(
                        text = when (phase) {
                            VarCallPhase.REPLAY -> "LIVE CAM • ${scenario.matchMinute}'"
                            VarCallPhase.DECISION -> "VAR FREEZE • MAKE THE CALL"
                            VarCallPhase.REVEAL -> {
                                val officialVerdict = when {
                                    scenario.callType == VarCallType.OFFSIDE_CHECK && scenario.isInfraction -> "OFFSIDE (${scenario.marginCm} cm)"
                                    scenario.callType == VarCallType.OFFSIDE_CHECK -> "ONSIDE (${scenario.marginCm} cm)"
                                    scenario.isInfraction -> "PENALTY AWARDED"
                                    scenario.penaltySubCase == PenaltySubCase.FOUL_OUTSIDE_BOX -> "OUTSIDE BOX • NO PENALTY"
                                    else -> "CLEAN TACKLE • PLAY ON"
                                }
                                "VAR VERDICT: $officialVerdict"
                            }
                            VarCallPhase.SUMMARY -> "FULL TIME"
                        },
                        style = MonoSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (phase == VarCallPhase.DECISION) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (timerRemaining < 0.32f) Color(0xFFF87171) else Color(0xFFF4CA64),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = String.format("%.1fs", (timerRemaining * StepVarRefereeEngine.DECISION_WINDOW_MS) / 1000f),
                            style = MonoSmall,
                            color = if (timerRemaining < 0.32f) Color(0xFFF87171) else Color(0xFFF4CA64)
                        )
                    }
                }
            }

            // Decision countdown bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .background(Color(0xFF1E293B))
            ) {
                val barFraction = when (phase) {
                    VarCallPhase.REPLAY -> replayProgress
                    VarCallPhase.DECISION -> timerRemaining
                    VarCallPhase.REVEAL -> 1f
                    VarCallPhase.SUMMARY -> 0f
                }
                val barColor = when (phase) {
                    VarCallPhase.REPLAY -> Color(0xFF38BDF8)
                    VarCallPhase.DECISION -> if (timerRemaining < 0.32f) Color(0xFFEF4444) else Color(0xFFF4CA64)
                    VarCallPhase.REVEAL -> if (lastCallCorrect == true) Color(0xFF10B981) else Color(0xFFEF4444)
                    VarCallPhase.SUMMARY -> Color.Transparent
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth(barFraction.coerceIn(0f, 1f))
                        .height(4.dp)
                        .background(barColor)
                )
            }

            // 2D Animated Stadium Pitch Canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
            ) {
                VarPitchCanvas(
                    scenario = scenario,
                    phase = phase,
                    t = replayProgress,
                    varLinesProgress = varLinesProgress,
                    modifier = Modifier.fillMaxSize()
                )

                // Subtle bottom-left context pill on pitch
                Surface(
                    shape = FullRoundedShape,
                    color = Color(0xCC0B1324),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                ) {
                    Text(
                        text = scenario.headline,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }

                // Reaction badge on reveal
                if (phase == VarCallPhase.REVEAL && !lastCallTimedOut) {
                    Surface(
                        shape = FullRoundedShape,
                        color = if (lastCallCorrect == true) Color(0xE6059669) else Color(0xE6DC2626),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = if (lastCallCorrect == true) {
                                "✓ ${String.format("%.2fs", lastReactionMs / 1000f)}"
                            } else {
                                "✗ MISSED"
                            },
                            style = MonoSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VarPitchCanvas(
    scenario: VarScenario,
    phase: VarCallPhase,
    t: Float,
    varLinesProgress: Float,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        fun pt(p: VarPoint): Offset = Offset(p.x * w, p.y * h)
        fun lerpPt(a: VarPoint, b: VarPoint, frac: Float): Offset = Offset(
            (a.x + (b.x - a.x) * frac) * w,
            (a.y + (b.y - a.y) * frac) * h
        )

        // 1. Mowed emerald stadium pitch stripes
        val stripeCount = 10
        val stripeH = h / stripeCount
        for (i in 0 until stripeCount) {
            drawRect(
                color = if (i % 2 == 0) Color(0xFF176B3A) else Color(0xFF1C7A43),
                topLeft = Offset(0f, i * stripeH),
                size = Size(w, stripeH + 1f)
            )
        }

        val chalk = Color.White.copy(alpha = 0.82f)
        val chalkStroke = Stroke(width = 2.dp.toPx())
        val goalLineY = h * 0.08f

        // 2. Pitch markings (varies by zoom: Offside attacking half vs Penalty box zoom)
        if (scenario.callType == VarCallType.OFFSIDE_CHECK) {
            // Touchlines & goal line
            drawLine(chalk, Offset(w * 0.04f, goalLineY), Offset(w * 0.96f, goalLineY), strokeWidth = 2.dp.toPx())
            drawLine(chalk, Offset(w * 0.04f, goalLineY), Offset(w * 0.04f, h), strokeWidth = 2.dp.toPx())
            drawLine(chalk, Offset(w * 0.96f, goalLineY), Offset(w * 0.96f, h), strokeWidth = 2.dp.toPx())

            // Goal frame & net at top
            val goalLeft = w * 0.38f
            val goalW = w * 0.24f
            drawRect(
                color = Color.White.copy(alpha = 0.20f),
                topLeft = Offset(goalLeft, h * 0.02f),
                size = Size(goalW, h * 0.06f)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(goalLeft, h * 0.02f),
                size = Size(goalW, h * 0.06f),
                style = Stroke(width = 2.2.dp.toPx())
            )

            // 18-yard penalty area & 6-yard box
            drawRect(chalk, Offset(w * 0.20f, goalLineY), Size(w * 0.60f, h * 0.24f), style = chalkStroke)
            drawRect(chalk, Offset(w * 0.35f, goalLineY), Size(w * 0.30f, h * 0.09f), style = chalkStroke)
            drawCircle(chalk, radius = 3.dp.toPx(), center = Offset(w * 0.50f, goalLineY + h * 0.16f))
            // Midfield line near bottom
            drawLine(chalk.copy(alpha = 0.55f), Offset(w * 0.04f, h * 0.92f), Offset(w * 0.96f, h * 0.92f), strokeWidth = 1.6.dp.toPx())
        } else {
            // Zoomed-in 18-yard penalty box view (crisp white line at y = 0.54)
            val boxLineY = h * 0.54f
            drawLine(chalk, Offset(0f, goalLineY), Offset(w, goalLineY), strokeWidth = 2.4.dp.toPx())
            // Goal
            drawRect(
                color = Color.White.copy(alpha = 0.22f),
                topLeft = Offset(w * 0.33f, h * 0.015f),
                size = Size(w * 0.34f, h * 0.065f)
            )
            drawRect(
                color = Color.White,
                topLeft = Offset(w * 0.33f, h * 0.015f),
                size = Size(w * 0.34f, h * 0.065f),
                style = Stroke(width = 2.5.dp.toPx())
            )
            // Crisp 18-yard penalty box (highlight line clearly!)
            drawRect(
                color = Color.White.copy(alpha = 0.05f),
                topLeft = Offset(w * 0.12f, goalLineY),
                size = Size(w * 0.76f, boxLineY - goalLineY)
            )
            drawRect(
                color = Color.White.copy(alpha = 0.95f),
                topLeft = Offset(w * 0.12f, goalLineY),
                size = Size(w * 0.76f, boxLineY - goalLineY),
                style = Stroke(width = 3.dp.toPx())
            )
            // 6-yard box & penalty spot
            drawRect(chalk, Offset(w * 0.30f, goalLineY), Size(w * 0.40f, h * 0.15f), style = chalkStroke)
            drawCircle(chalk, radius = 3.5.dp.toPx(), center = Offset(w * 0.50f, goalLineY + h * 0.28f))
            // D-arc outside penalty box
            drawArc(
                color = chalk,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(w * 0.34f, boxLineY - h * 0.09f),
                size = Size(w * 0.32f, h * 0.18f),
                style = chalkStroke
            )
        }

        val moveFrac = if (phase == VarCallPhase.REPLAY) t else 1f
        val playerRadius = 11.dp.toPx()

        // Goalkeeper (Amber/Yellow kit)
        val gkCenter = Offset(w * 0.50f, goalLineY + h * 0.045f)
        drawCircle(Color.Black.copy(alpha = 0.32f), playerRadius, gkCenter + Offset(2f, 3f))
        drawCircle(Color(0xFFF59E0B), playerRadius * 0.92f, gkCenter)
        drawCircle(Color.White, playerRadius * 0.92f, gkCenter, style = Stroke(2.dp.toPx()))

        // Extra supporting defenders (Blue kit)
        scenario.extraDefenders.forEach { (start, end) ->
            val pos = lerpPt(start, end, moveFrac)
            drawCircle(Color.Black.copy(alpha = 0.28f), playerRadius, pos + Offset(2f, 3f))
            drawCircle(Color(0xFF1D4ED8), playerRadius, pos)
            drawCircle(Color.White, playerRadius, pos, style = Stroke(2.dp.toPx()))
        }

        // Key Defender (Blue kit) + subtle movement trail
        val defPos = lerpPt(scenario.defenderStart, scenario.defenderFreeze, moveFrac)
        val defStartPx = pt(scenario.defenderStart)
        drawLine(
            color = Color(0xFF60A5FA).copy(alpha = 0.45f),
            start = defStartPx,
            end = defPos,
            strokeWidth = 3.dp.toPx()
        )
        drawCircle(Color.Black.copy(alpha = 0.35f), playerRadius, defPos + Offset(2f, 3f))
        drawCircle(Color(0xFF1D4ED8), playerRadius, defPos)
        drawCircle(Color.White, playerRadius, defPos, style = Stroke(2.2.dp.toPx()))

        // Passer (only in Offside Check)
        if (scenario.callType == VarCallType.OFFSIDE_CHECK) {
            val passerPos = lerpPt(scenario.passerStart, scenario.passerFreeze, moveFrac)
            drawCircle(Color.Black.copy(alpha = 0.32f), playerRadius, passerPos + Offset(2f, 3f))
            drawCircle(Color(0xFFE11D48), playerRadius, passerPos)
            drawCircle(Color.White, playerRadius, passerPos, style = Stroke(2.dp.toPx()))

            // Dashed projected pass direction at freeze/reveal
            val attFreezePx = pt(scenario.attackerFreeze)
            drawLine(
                color = Color(0xFFF4CA64).copy(alpha = if (phase == VarCallPhase.REPLAY) 0.35f else 0.72f),
                start = passerPos,
                end = attFreezePx,
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
            )
        }

        // Key Attacker (Crimson Red kit) + movement trail
        val attPos = lerpPt(scenario.attackerStart, scenario.attackerFreeze, moveFrac)
        val attStartPx = pt(scenario.attackerStart)
        drawLine(
            color = Color(0xFFFDA4AF).copy(alpha = 0.50f),
            start = attStartPx,
            end = attPos,
            strokeWidth = 3.dp.toPx()
        )
        drawCircle(Color.Black.copy(alpha = 0.35f), playerRadius, attPos + Offset(2f, 3f))
        drawCircle(Color(0xFFE11D48), playerRadius, attPos)
        drawCircle(Color.White, playerRadius, attPos, style = Stroke(2.4.dp.toPx()))

        // Football
        val ballPos = when (phase) {
            VarCallPhase.REPLAY -> lerpPt(scenario.ballStart, scenario.ballFreeze, moveFrac)
            VarCallPhase.DECISION -> pt(scenario.ballFreeze)
            VarCallPhase.REVEAL, VarCallPhase.SUMMARY -> lerpPt(scenario.ballFreeze, scenario.ballPostReveal, varLinesProgress)
        }
        val ballR = 6.dp.toPx()
        drawCircle(Color.Black.copy(alpha = 0.35f), ballR, ballPos + Offset(1.5f, 2.5f))
        drawCircle(Color.White, ballR, ballPos)
        drawCircle(Color(0xFF0F172A), ballR * 0.45f, ballPos)
        drawCircle(Color(0xFF0F172A), ballR, ballPos, style = Stroke(1.2.dp.toPx()))

        // VAR Freeze Ring in Decision Phase (Penalty contact cue)
        if (phase == VarCallPhase.DECISION && scenario.callType == VarCallType.PENALTY_CHECK) {
            drawCircle(
                color = Color(0xFFF4CA64).copy(alpha = 0.65f),
                radius = 22.dp.toPx(),
                center = attPos,
                style = Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                )
            )
        }

        // Animated VAR Reveal Overlay!
        if (phase == VarCallPhase.REVEAL && varLinesProgress > 0.01f) {
            if (scenario.callType == VarCallType.OFFSIDE_CHECK) {
                // Blue horizontal VAR line on last defender + Red/Green horizontal VAR line on attacker
                val defLineY = defPos.y
                val attLineY = attPos.y
                val lineHalfSpan = w * 0.48f * varLinesProgress

                // Shaded gap between lines
                val topY = minOf(defLineY, attLineY)
                val gapH = abs(defLineY - attLineY).coerceAtLeast(2f)
                drawRect(
                    color = (if (scenario.isInfraction) Color(0xFFEF4444) else Color(0xFF10B981)).copy(alpha = 0.22f * varLinesProgress),
                    topLeft = Offset(w * 0.04f, topY),
                    size = Size(w * 0.92f, gapH)
                )

                // Defender Blue Laser Line
                drawLine(
                    color = Color(0xFF38BDF8),
                    start = Offset(w * 0.5f - lineHalfSpan, defLineY),
                    end = Offset(w * 0.5f + lineHalfSpan, defLineY),
                    strokeWidth = 3.dp.toPx()
                )
                // Attacker Red (Offside) or Emerald (Onside) Laser Line
                drawLine(
                    color = if (scenario.isInfraction) Color(0xFFFF2E63) else Color(0xFF34D399),
                    start = Offset(w * 0.5f - lineHalfSpan, attLineY),
                    end = Offset(w * 0.5f + lineHalfSpan, attLineY),
                    strokeWidth = 3.dp.toPx()
                )

                // Drop-down markers on key players
                drawCircle(Color(0xFF38BDF8), 16.dp.toPx() * varLinesProgress, defPos, style = Stroke(2.2.dp.toPx()))
                drawCircle(
                    if (scenario.isInfraction) Color(0xFFFF2E63) else Color(0xFF34D399),
                    16.dp.toPx() * varLinesProgress,
                    attPos,
                    style = Stroke(2.2.dp.toPx())
                )
            } else {
                // Penalty VAR Magnification Ring on exact contact point
                val ringColor = if (scenario.isInfraction) Color(0xFFFF2E63) else Color(0xFF34D399)
                val focusCenter = if (scenario.penaltySubCase == PenaltySubCase.CLEAN_BALL_TACKLE) {
                    pt(scenario.ballFreeze)
                } else {
                    attPos
                }
                drawCircle(
                    color = ringColor.copy(alpha = 0.22f * varLinesProgress),
                    radius = 30.dp.toPx() * varLinesProgress,
                    center = focusCenter
                )
                drawCircle(
                    color = ringColor,
                    radius = 30.dp.toPx() * varLinesProgress,
                    center = focusCenter,
                    style = Stroke(3.dp.toPx())
                )
                // Highlight the 18-yard line in gold if it's an outside-the-box call!
                if (scenario.penaltySubCase == PenaltySubCase.FOUL_OUTSIDE_BOX) {
                    val boxLineY = h * 0.54f
                    drawLine(
                        color = Color(0xFFF4CA64),
                        start = Offset(w * 0.10f, boxLineY),
                        end = Offset(w * 0.90f, boxLineY),
                        strokeWidth = 4.dp.toPx()
                    )
                }
            }
        }
    }
}

@Composable
private fun VarDecisionButton(
    label: String,
    subtitle: String,
    accentColor: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = accentColor,
        shadowElevation = 4.dp,
        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.22f)),
        modifier = modifier.height(74.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.6.sp
                )
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun VarShiftSummaryCard(
    correctCalls: Int,
    totalCalls: Int,
    bestStreak: Int,
    avgReactionMs: Long,
    xpEarned: Int,
    coinsEarned: Int,
    crownsBase: Int,
    onPlayAgain: () -> Unit,
    onBackToHub: () -> Unit
) {
    val wonTrophy = correctCalls >= StepVarRefereeEngine.TROPHY_MIN_ACCURATE
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(tween(260)) + scaleIn(initialScale = 0.94f, animationSpec = tween(260))
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = SurfaceContainerLowest,
            border = BorderStroke(
                1.5.dp,
                if (wonTrophy) Color(0xFFE6C27A) else OutlineVariant
            ),
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                if (wonTrophy) {
                    StepHubTrophyArtwork(
                        type = StepHubTrophyType.GOLDEN_WHISTLE,
                        metalTier = TrophyMetalTier.GOLD,
                        modifier = Modifier.size(84.dp)
                    )
                } else {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFEFF6FF),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Sports,
                                contentDescription = null,
                                tint = Color(0xFF1D4ED8),
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = if (wonTrophy) "GOLDEN WHISTLE SHIFT!" else "FULL-TIME VAR REPORT",
                        style = MonoSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (wonTrophy) Color(0xFFB57614) else Color(0xFF1D4ED8)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "$correctCalls / $totalCalls Accurate Calls",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = OnSurface
                    )
                    Text(
                        text = if (wonTrophy) {
                            "World-class officiating! Golden Whistle added to your Trophy Cabinet."
                        } else {
                            "Reach ${StepVarRefereeEngine.TROPHY_MIN_ACCURATE}/$totalCalls accurate calls to win the Golden Whistle."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    VarStatTile(
                        label = "Avg Speed",
                        value = if (avgReactionMs > 0) String.format("%.2fs", avgReactionMs / 1000f) else "—",
                        modifier = Modifier.weight(1f)
                    )
                    VarStatTile(
                        label = "Best Streak",
                        value = "$bestStreak",
                        modifier = Modifier.weight(1f)
                    )
                    VarStatTile(
                        label = "Rewards",
                        value = "+$coinsEarned C",
                        modifier = Modifier.weight(1f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF8FAFC),
                    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Text("+$xpEarned XP", style = MonoSmall, color = Color(0xFF1D4ED8))
                        Text("+$coinsEarned Coins", style = MonoSmall, color = Color(0xFFB57614))
                        Text("+$crownsBase Base Crowns", style = MonoSmall, color = Color(0xFF047857))
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onBackToHub,
                        shape = FullRoundedShape,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("StepHub")
                    }
                    Button(
                        onClick = onPlayAgain,
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                        modifier = Modifier.weight(1.3f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("New Shift")
                    }
                }
            }
        }
    }
}

@Composable
private fun VarStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = OnSurface
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceVariant
            )
        }
    }
}
