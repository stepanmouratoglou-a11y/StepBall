package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.data.StepShootoutQuestionBank
import com.stepan.stepball.model.ShootoutDifficulty
import com.stepan.stepball.model.ShootoutGoalZone
import com.stepan.stepball.model.ShootoutKickMark
import com.stepan.stepball.model.ShootoutMatchResult
import com.stepan.stepball.model.ShootoutQuestion
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepShootoutRules
import com.stepan.stepball.model.shootoutGoalZones
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.StepShootoutFloodlightBackground
import com.stepan.stepball.ui.components.rememberWrongAnswerShakeOffset
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.Tertiary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import kotlin.random.Random

private enum class ShootoutPhase {
    PICK_ZONE,
    ANSWER_PROMPT,
    PLAYER_SHOT_ANIM,
    AI_KICK_TURN,
    MATCH_OVER
}

/**
 * StepShootout — Fast 5-round (+ Sudden Death) floodlit arcade penalty shootout.
 * Features 12 difficulty-coded clickable target points inside the goal, rapid 2-choice
 * 5-second football prompts, animated ball flight & diving AI goalkeeper, Top Bins (<2s)
 * speed bonuses, and automatic Sudden Death tiebreakers.
 */
@Composable
fun StepShootoutScreen(
    catalog: List<StepCard>,
    totalShootoutWins: Int,
    onMatchFinished: (
        won: Boolean,
        playerGoals: Int,
        aiGoals: Int,
        missedKicks: Int,
        topBinsCount: Int,
        xpEarned: Int,
        coinsEarned: Int
    ) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var sessionKey by remember { mutableIntStateOf(0) }
    var phase by remember(sessionKey) { mutableStateOf(ShootoutPhase.PICK_ZONE) }
    var playerMarks by remember(sessionKey) { mutableStateOf<List<ShootoutKickMark>>(emptyList()) }
    var aiMarks by remember(sessionKey) { mutableStateOf<List<ShootoutKickMark>>(emptyList()) }
    var usedQuestionIds by remember(sessionKey) { mutableStateOf<Set<String>>(emptySet()) }

    var selectedZone by remember(sessionKey) { mutableStateOf<ShootoutGoalZone?>(null) }
    var activeQuestion by remember(sessionKey) { mutableStateOf<ShootoutQuestion?>(null) }
    var promptStartedAtMs by remember(sessionKey) { mutableLongStateOf(0L) }
    var remainingMs by remember(sessionKey) { mutableLongStateOf(5_000L) }
    var lastShotScored by remember(sessionKey) { mutableStateOf<Boolean?>(null) }
    var lastShotTopBins by remember(sessionKey) { mutableStateOf(false) }
    var lastShotBanner by remember(sessionKey) { mutableStateOf("") }
    var lastShotFact by remember(sessionKey) { mutableStateOf("") }
    var aiStatusText by remember(sessionKey) { mutableStateOf("") }
    var aiLastScored by remember(sessionKey) { mutableStateOf<Boolean?>(null) }
    var hardGoalsCount by remember(sessionKey) { mutableIntStateOf(0) }
    var topBinsCount by remember(sessionKey) { mutableIntStateOf(0) }
    var matchResult by remember(sessionKey) { mutableStateOf<ShootoutMatchResult?>(null) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var missShakeKey by remember { mutableIntStateOf(0) }

    // Shot & Goalkeeper Animation Drivers
    val ballProgress = remember { Animatable(0f) }
    val keeperDiveProgress = remember { Animatable(0f) }
    var keeperTargetX by remember(sessionKey) { mutableStateOf(0.5f) }
    var keeperTargetY by remember(sessionKey) { mutableStateOf(0.62f) }

    val shakeOffset = rememberWrongAnswerShakeOffset(missShakeKey)
    val isSuddenDeath = StepShootoutRules.isSuddenDeath(playerMarks.size, aiMarks.size)
    val playerGoals = playerMarks.count { it != ShootoutKickMark.MISSED }
    val aiGoals = aiMarks.count { it != ShootoutKickMark.MISSED }
    val currentRoundDisplay = playerMarks.size + 1

    fun finalizeMatch(result: ShootoutMatchResult, pMarks: List<ShootoutKickMark>, aMarks: List<ShootoutKickMark>) {
        matchResult = result
        phase = ShootoutPhase.MATCH_OVER
        val won = result == ShootoutMatchResult.PLAYER_WIN
        if (won) confettiTrigger += 1
        val (xp, coins) = StepShootoutRules.calculateRewards(
            won = won,
            playerMarks = pMarks,
            hardGoals = hardGoalsCount,
            topBinsCount = topBinsCount
        )
        val misses = pMarks.count { it == ShootoutKickMark.MISSED }
        onMatchFinished(
            won,
            pMarks.count { it != ShootoutKickMark.MISSED },
            aMarks.count { it != ShootoutKickMark.MISSED },
            misses,
            topBinsCount,
            xp,
            coins
        )
    }

    fun resolvePlayerShot(answeredIndex: Int?) {
        if (phase != ShootoutPhase.ANSWER_PROMPT) return
        val zone = selectedZone ?: return
        val question = activeQuestion ?: return
        val elapsed = (System.currentTimeMillis() - promptStartedAtMs).coerceAtLeast(0L)
        val isCorrect = answeredIndex != null && answeredIndex == question.correctIndex
        val isTopBins = isCorrect && elapsed <= StepShootoutRules.TOP_BINS_THRESHOLD_MS

        phase = ShootoutPhase.PLAYER_SHOT_ANIM
        lastShotScored = isCorrect
        lastShotTopBins = isTopBins
        lastShotFact = question.factLine
        lastShotBanner = when {
            isTopBins -> "TOP BINS! +${zone.difficulty.topBinsBonusCoins} BONUS COINS!"
            isCorrect -> "GOAL! UNSTOPPABLE STRIKE!"
            answeredIndex == null -> "TIME'S UP — SAVED!"
            else -> "SAVED BY THE KEEPER!"
        }

        // Goalkeeper dives WRONG way on GOAL, dives RIGHT to your target on SAVE!
        if (isCorrect) {
            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
            keeperTargetX = if (zone.normX < 0.5f) 0.84f else 0.16f
            keeperTargetY = 0.65f
            if (zone.difficulty == ShootoutDifficulty.HARD) hardGoalsCount += 1
            if (isTopBins) {
                topBinsCount += 1
                confettiTrigger += 1
            }
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            missShakeKey += 1
            keeperTargetX = zone.normX
            keeperTargetY = zone.normY
        }

        val newMark = when {
            isTopBins -> ShootoutKickMark.TOP_BINS_GOAL
            isCorrect -> ShootoutKickMark.GOAL
            else -> ShootoutKickMark.MISSED
        }
        val nextPlayerMarks = playerMarks + newMark
        playerMarks = nextPlayerMarks

        scope.launch {
            ballProgress.snapTo(0f)
            keeperDiveProgress.snapTo(0f)
            val diveJob = launch {
                keeperDiveProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow)
                )
            }
            ballProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 460, easing = FastOutSlowInEasing)
            )
            diveJob.join()
            delay(850L)

            // Check if match is already mathematically decided before AI kicks
            val earlyResult = StepShootoutRules.evaluateMatchResult(nextPlayerMarks, aiMarks)
            if (earlyResult != null) {
                finalizeMatch(earlyResult, nextPlayerMarks, aiMarks)
                return@launch
            }

            // AI Opponent takes its kick immediately!
            phase = ShootoutPhase.AI_KICK_TURN
            aiLastScored = null
            aiStatusText = "AI Rival steps up to the spot..."
            ballProgress.snapTo(0f)
            keeperDiveProgress.snapTo(0f)
            delay(520L)

            val aiScored = StepShootoutRules.rollAiKickScored(
                kickNumber = aiMarks.size + 1,
                isSuddenDeath = StepShootoutRules.isSuddenDeath(nextPlayerMarks.size, aiMarks.size)
            )
            aiLastScored = aiScored
            aiStatusText = if (aiScored) "AI RIVAL SCORES!" else "SAVED! AI MISSES!"
            val nextAiMarks = aiMarks + if (aiScored) ShootoutKickMark.GOAL else ShootoutKickMark.MISSED
            aiMarks = nextAiMarks
            delay(760L)

            val postAiResult = StepShootoutRules.evaluateMatchResult(nextPlayerMarks, nextAiMarks)
            if (postAiResult != null) {
                finalizeMatch(postAiResult, nextPlayerMarks, nextAiMarks)
            } else {
                selectedZone = null
                activeQuestion = null
                lastShotScored = null
                lastShotTopBins = false
                phase = ShootoutPhase.PICK_ZONE
            }
        }
    }

    // Live 50ms countdown ticker during ANSWER_PROMPT
    LaunchedEffect(phase, activeQuestion) {
        if (phase != ShootoutPhase.ANSWER_PROMPT) return@LaunchedEffect
        val limit = selectedZone?.difficulty?.timeLimitMs ?: 5_000L
        promptStartedAtMs = System.currentTimeMillis()
        remainingMs = limit
        while (remainingMs > 0L && phase == ShootoutPhase.ANSWER_PROMPT) {
            delay(40L)
            val elapsed = System.currentTimeMillis() - promptStartedAtMs
            remainingMs = (limit - elapsed).coerceAtLeast(0L)
        }
        if (phase == ShootoutPhase.ANSWER_PROMPT) {
            resolvePlayerShot(answeredIndex = null)
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        StepShootoutFloodlightBackground(
            isSuddenDeath = isSuddenDeath,
            modifier = Modifier.fillMaxSize()
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                horizontal = AppSpacing.PageMargin,
                vertical = AppSpacing.GutterMd
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Floodlit Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBackClick),
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to StepHub",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "StepShootout",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (isSuddenDeath) {
                                Icon(
                                    imageVector = Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = Color(0xFFFFD166),
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Text(
                                text = when {
                                    phase == ShootoutPhase.MATCH_OVER -> "FULL TIME"
                                    isSuddenDeath -> "SUDDEN DEATH • KICK #$currentRoundDisplay"
                                    else -> "ROUND ${currentRoundDisplay.coerceAtMost(5)} / 5 • $totalShootoutWins WINS"
                                },
                                style = MonoSmall,
                                color = if (isSuddenDeath) Color(0xFFFFD166) else Color(0xFFFDA4AF)
                            )
                        }
                    }

                    // Live Scoreboard Pill (YOU X - Y AI)
                    Surface(
                        shape = FullRoundedShape,
                        color = Color.Black.copy(alpha = 0.45f),
                        border = BorderStroke(1.2.dp, Color(0xFFFFD166))
                    ) {
                        Text(
                            text = "YOU $playerGoals – $aiGoals AI",
                            style = MonoSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFFD166),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // 2. Classic Penalty Shootout Dot Scoreboard
            item {
                ShootoutScoreboardStrip(
                    playerMarks = playerMarks,
                    aiMarks = aiMarks,
                    isSuddenDeath = isSuddenDeath
                )
            }

            // 3. Interactive 12-Target Floodlit Goal Arena
            item {
                ShootoutGoalArena(
                    phase = phase,
                    selectedZone = selectedZone,
                    ballProgress = ballProgress.value,
                    keeperDiveProgress = keeperDiveProgress.value,
                    keeperTargetX = keeperTargetX,
                    keeperTargetY = keeperTargetY,
                    lastShotScored = lastShotScored,
                    lastShotTopBins = lastShotTopBins,
                    lastShotBanner = lastShotBanner,
                    onSelectZone = { zone ->
                        if (phase != ShootoutPhase.PICK_ZONE) return@ShootoutGoalArena
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        val question = StepShootoutQuestionBank.pickQuestion(
                            difficulty = zone.difficulty,
                            catalog = catalog,
                            usedIds = usedQuestionIds,
                            random = Random(System.nanoTime())
                        )
                        usedQuestionIds = usedQuestionIds + question.id
                        selectedZone = zone
                        activeQuestion = question
                        remainingMs = zone.difficulty.timeLimitMs
                        phase = ShootoutPhase.ANSWER_PROMPT
                    },
                    modifier = Modifier.graphicsLayer { translationX = shakeOffset }
                )
            }

            // 4. Dynamic Bottom Action Panel (Pick Instructions / 2-Choice 5s Prompt / Shot Fact / AI Turn / Final Result)
            item {
                AnimatedContent(
                    targetState = phase,
                    transitionSpec = {
                        (fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 6 }) togetherWith fadeOut(tween(130))
                    },
                    label = "shootout_phase_panel"
                ) { currentPhase ->
                    when (currentPhase) {
                        ShootoutPhase.PICK_ZONE -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(Icons.Rounded.GpsFixed, contentDescription = null, tint = Color(0xFFFFD166), modifier = Modifier.size(18.dp))
                                        Text(
                                            text = "TAP ANY OF THE 12 TARGETS TO SHOOT!",
                                            style = MonoSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        DifficultyLegendChip("EASY", "5.5s • Corners", ShootoutDifficulty.EASY.ringColor, Modifier.weight(1f))
                                        DifficultyLegendChip("MED", "5.0s • +12c", ShootoutDifficulty.MEDIUM.ringColor, Modifier.weight(1f))
                                        DifficultyLegendChip("HARD", "4.5s • Center", ShootoutDifficulty.HARD.ringColor, Modifier.weight(1f))
                                    }
                                    Text(
                                        text = "Answer in under 2.0s for a TOP BINS gold bonus!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFFFFD166),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        ShootoutPhase.ANSWER_PROMPT -> {
                            val question = activeQuestion
                            val zone = selectedZone
                            if (question != null && zone != null) {
                                val limit = zone.difficulty.timeLimitMs.coerceAtLeast(1L)
                                val frac = (remainingMs.toFloat() / limit.toFloat()).coerceIn(0f, 1f)
                                val elapsed = limit - remainingMs
                                val topBinsActive = elapsed <= StepShootoutRules.TOP_BINS_THRESHOLD_MS

                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    color = Color(0xFF141024),
                                    border = BorderStroke(1.5.dp, zone.difficulty.ringColor)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Top Metadata + Shrinking Timer
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = FullRoundedShape,
                                                    color = zone.difficulty.ringColor.copy(alpha = 0.22f),
                                                    border = BorderStroke(1.dp, zone.difficulty.ringColor)
                                                ) {
                                                    Text(
                                                        text = "${zone.label.uppercase()} • ${zone.difficulty.shortBadge}",
                                                        style = MonoSmall,
                                                        color = zone.difficulty.ringColor,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                    )
                                                }
                                                if (topBinsActive) {
                                                    Surface(shape = FullRoundedShape, color = Color(0xFFFFD166)) {
                                                        Text(
                                                            text = "⚡ TOP BINS",
                                                            style = MonoSmall,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = Color(0xFF2B1800),
                                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Timer,
                                                    contentDescription = null,
                                                    tint = if (remainingMs <= 1500L) Color(0xFFFF2E63) else Color(0xFFFFD166),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = String.format("%.1fs", remainingMs / 1000f),
                                                    style = MonoMedium,
                                                    color = if (remainingMs <= 1500L) Color(0xFFFF2E63) else Color.White
                                                )
                                            }
                                        }

                                        // Shrinking Neon Timer Bar
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(FullRoundedShape)
                                                .background(Color.White.copy(alpha = 0.14f))
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(fraction = frac)
                                                    .fillMaxHeight()
                                                    .clip(FullRoundedShape)
                                                    .background(
                                                        Brush.horizontalGradient(
                                                            colors = if (remainingMs <= 1500L) {
                                                                listOf(Color(0xFFFF2E63), Color(0xFFFB7185))
                                                            } else if (topBinsActive) {
                                                                listOf(Color(0xFFFFD166), Color(0xFF34D399))
                                                            } else {
                                                                listOf(Color(0xFF38BDF8), Color(0xFF34D399))
                                                            }
                                                        )
                                                    )
                                            )
                                        }

                                        Text(
                                            text = question.prompt,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.fillMaxWidth()
                                        )

                                        // 2 Big Thumb-Friendly Arcade Buttons!
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            ShootoutChoiceButton(
                                                text = question.optionA,
                                                gradientColors = listOf(Color(0xFFBE123C), Color(0xFFE11D48)),
                                                borderColor = Color(0xFFFDA4AF),
                                                onClick = { resolvePlayerShot(0) },
                                                modifier = Modifier.weight(1f)
                                            )
                                            ShootoutChoiceButton(
                                                text = question.optionB,
                                                gradientColors = listOf(Color(0xFF0369A1), Color(0xFF0EA5E9)),
                                                borderColor = Color(0xFF7DD3FC),
                                                onClick = { resolvePlayerShot(1) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        ShootoutPhase.PLAYER_SHOT_ANIM -> {
                            val scored = lastShotScored == true
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = if (scored) Color(0xFF064E3B).copy(alpha = 0.85f) else Color(0xFF7F1D1D).copy(alpha = 0.85f),
                                border = BorderStroke(
                                    1.4.dp,
                                    if (lastShotTopBins) Color(0xFFFFD166) else if (scored) Color(0xFF34D399) else Color(0xFFFF2E63)
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = lastShotBanner,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (lastShotTopBins) Color(0xFFFFD166) else Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = lastShotFact,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.9f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        ShootoutPhase.AI_KICK_TURN -> {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = Color(0xFF1A1230),
                                border = BorderStroke(
                                    1.4.dp,
                                    when (aiLastScored) {
                                        true -> Color(0xFFFF2E63)
                                        false -> Color(0xFF34D399)
                                        null -> Color(0xFFFFD166)
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SportsSoccer,
                                        contentDescription = null,
                                        tint = Color(0xFFFFD166),
                                        modifier = Modifier.size(22.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = aiStatusText,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        ShootoutPhase.MATCH_OVER -> {
                            val won = matchResult == ShootoutMatchResult.PLAYER_WIN
                            val (xp, coins) = StepShootoutRules.calculateRewards(
                                won = won,
                                playerMarks = playerMarks,
                                hardGoals = hardGoalsCount,
                                topBinsCount = topBinsCount
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                color = Color(0xFF141024),
                                border = BorderStroke(1.8.dp, if (won) Color(0xFFFFD166) else Color(0xFFFF2E63))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = if (won) Color(0xFFFFD166) else Color(0xFFFDA4AF),
                                        modifier = Modifier.size(40.dp)
                                    )
                                    Text(
                                        text = if (won) "SHOOTOUT VICTORY!" else "KEEPER WINS THIS TIME",
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Final Score: YOU $playerGoals – $aiGoals AI" +
                                            if (playerMarks.size > 5) " (Sudden Death)" else "",
                                        style = MonoMedium,
                                        color = Color(0xFFFFD166)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        ShootoutEndStat("Goals", "$playerGoals/${playerMarks.size}", Modifier.weight(1f))
                                        ShootoutEndStat("Top Bins", "$topBinsCount", Modifier.weight(1f))
                                        ShootoutEndStat("Rewards", "+$xp XP • +$coins c", Modifier.weight(1.4f))
                                    }

                                    Button(
                                        onClick = { sessionKey += 1 },
                                        shape = FullRoundedShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFE11D48),
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Text("Play Another Shootout", fontWeight = FontWeight.ExtraBold)
                                    }
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                            .clip(FullRoundedShape)
                                            .clickable(onClick = onBackClick),
                                        shape = FullRoundedShape,
                                        color = Color.White.copy(alpha = 0.10f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text("Back to StepHub", style = MaterialTheme.typography.labelLarge, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        CelebrationConfettiOverlay(triggerKey = confettiTrigger)
    }
}

@Composable
private fun ShootoutScoreboardStrip(
    playerMarks: List<ShootoutKickMark>,
    aiMarks: List<ShootoutKickMark>,
    isSuddenDeath: Boolean
) {
    val slots = maxOf(5, maxOf(playerMarks.size, aiMarks.size) + if (isSuddenDeath) 1 else 0).coerceAtMost(9)

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.Black.copy(alpha = 0.36f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ScoreDotRow("YOU", playerMarks, slots, Color(0xFF34D399))
            ScoreDotRow("AI", aiMarks, slots, Color(0xFFFDA4AF))
        }
    }
}

@Composable
private fun ScoreDotRow(
    label: String,
    marks: List<ShootoutKickMark>,
    totalSlots: Int,
    labelColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MonoSmall,
            fontWeight = FontWeight.ExtraBold,
            color = labelColor,
            modifier = Modifier.width(34.dp)
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (i in 0 until totalSlots) {
                val mark = marks.getOrNull(i)
                val bg = when (mark) {
                    ShootoutKickMark.TOP_BINS_GOAL -> Color(0xFFFFD166)
                    ShootoutKickMark.GOAL -> Color(0xFF10B981)
                    ShootoutKickMark.MISSED -> Color(0xFFFF2E63)
                    null -> Color.White.copy(alpha = 0.12f)
                }
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(bg)
                        .border(1.dp, Color.White.copy(alpha = if (mark != null) 0.7f else 0.22f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    when (mark) {
                        ShootoutKickMark.TOP_BINS_GOAL -> Icon(
                            Icons.Rounded.AutoAwesome,
                            contentDescription = "Top Bins Goal",
                            tint = Color(0xFF2B1800),
                            modifier = Modifier.size(13.dp)
                        )
                        ShootoutKickMark.GOAL -> Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = "Goal",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        ShootoutKickMark.MISSED -> Icon(
                            Icons.Rounded.Cancel,
                            contentDescription = "Saved",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        null -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun ShootoutGoalArena(
    phase: ShootoutPhase,
    selectedZone: ShootoutGoalZone?,
    ballProgress: Float,
    keeperDiveProgress: Float,
    keeperTargetX: Float,
    keeperTargetY: Float,
    lastShotScored: Boolean?,
    lastShotTopBins: Boolean,
    lastShotBanner: String,
    onSelectZone: (ShootoutGoalZone) -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "goal_target_pulse")
    val targetPulse by infinite.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(950, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "target_pulse"
    )
    val keeperIdleSway by infinite.animateFloat(
        initialValue = -0.04f,
        targetValue = 0.04f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "keeper_sway"
    )

    val arenaShape = RoundedCornerShape(24.dp)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(268.dp)
            .shadow(12.dp, arenaShape, ambientColor = Color(0xFFE11D48))
            .clip(arenaShape)
            .border(1.4.dp, Color(0xFFFFD166).copy(alpha = 0.5f), arenaShape)
    ) {
        val totalW = constraints.maxWidth.toFloat()
        val totalH = constraints.maxHeight.toFloat()

        // Goal Frame Bounding Box inside the Arena
        val goalLeft = totalW * 0.07f
        val goalRight = totalW * 0.93f
        val goalTop = totalH * 0.09f
        val goalBottom = totalH * 0.72f
        val goalW = goalRight - goalLeft
        val goalH = goalBottom - goalTop

        // 1. Pitch + Goal Frame + Net + Animated Goalkeeper + Flying Football Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Night stadium backdrop + pitch grass below goal line
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0A0F24), Color(0xFF15122B), Color(0xFF0B3B24)),
                    startY = 0f,
                    endY = goalBottom
                ),
                size = Size(size.width, goalBottom)
            )
            // Penalty box turf with mowed stripes
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D5C34), Color(0xFF073E22)),
                    startY = goalBottom,
                    endY = size.height
                ),
                topLeft = Offset(0f, goalBottom),
                size = Size(size.width, size.height - goalBottom)
            )
            // Goal line & penalty spot
            drawLine(
                color = Color.White.copy(alpha = 0.75f),
                start = Offset(0f, goalBottom),
                end = Offset(size.width, goalBottom),
                strokeWidth = 2.dp.toPx()
            )
            val spot = Offset(size.width * 0.5f, size.height * 0.89f)
            drawCircle(color = Color.White.copy(alpha = 0.85f), radius = 4.dp.toPx(), center = spot)

            // Goal Net Backdrop (flashes emerald/gold on GOAL!)
            val netTint = when {
                phase == ShootoutPhase.PLAYER_SHOT_ANIM && lastShotTopBins -> Color(0xFFFFD166).copy(alpha = 0.22f)
                phase == ShootoutPhase.PLAYER_SHOT_ANIM && lastShotScored == true -> Color(0xFF10B981).copy(alpha = 0.22f)
                phase == ShootoutPhase.PLAYER_SHOT_ANIM && lastShotScored == false -> Color(0xFFFF2E63).copy(alpha = 0.16f)
                else -> Color.Black.copy(alpha = 0.35f)
            }
            drawRect(
                color = netTint,
                topLeft = Offset(goalLeft, goalTop),
                size = Size(goalW, goalH)
            )

            // Fine Diamond Net Grid
            val netColor = Color.White.copy(alpha = 0.16f)
            val cols = 12
            val rows = 6
            for (c in 1 until cols) {
                val x = goalLeft + goalW * (c.toFloat() / cols)
                drawLine(netColor, Offset(x, goalTop), Offset(x, goalBottom), strokeWidth = 1.dp.toPx())
            }
            for (r in 1 until rows) {
                val y = goalTop + goalH * (r.toFloat() / rows)
                drawLine(netColor, Offset(goalLeft, y), Offset(goalRight, y), strokeWidth = 1.dp.toPx())
            }

            // Crisp Metallic Goal Posts & Crossbar
            val postStroke = 5.dp.toPx()
            drawLine(Color.White, Offset(goalLeft, goalBottom), Offset(goalLeft, goalTop), strokeWidth = postStroke, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(goalRight, goalBottom), Offset(goalRight, goalTop), strokeWidth = postStroke, cap = StrokeCap.Round)
            drawLine(Color.White, Offset(goalLeft, goalTop), Offset(goalRight, goalTop), strokeWidth = postStroke, cap = StrokeCap.Round)

            // Animated AI Goalkeeper!
            val gkNormX = if (phase == ShootoutPhase.PLAYER_SHOT_ANIM) {
                0.5f + (keeperTargetX - 0.5f) * keeperDiveProgress
            } else {
                0.5f + keeperIdleSway
            }
            val gkNormY = if (phase == ShootoutPhase.PLAYER_SHOT_ANIM) {
                0.68f + (keeperTargetY - 0.68f) * keeperDiveProgress
            } else {
                0.68f
            }
            val gkCenter = Offset(goalLeft + goalW * gkNormX, goalTop + goalH * gkNormY)
            val diveAngle = if (phase == ShootoutPhase.PLAYER_SHOT_ANIM) {
                val dir = if (keeperTargetX < 0.5f) -1f else 1f
                dir * 58f * keeperDiveProgress
            } else {
                0f
            }

            rotate(degrees = diveAngle, pivot = gkCenter) {
                // Keeper jersey torso (neon lime/gold)
                drawRoundRect(
                    color = Color(0xFF84CC16),
                    topLeft = Offset(gkCenter.x - 13.dp.toPx(), gkCenter.y - 16.dp.toPx()),
                    size = Size(26.dp.toPx(), 28.dp.toPx()),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                // Shorts
                drawRoundRect(
                    color = Color(0xFF1E293B),
                    topLeft = Offset(gkCenter.x - 11.dp.toPx(), gkCenter.y + 10.dp.toPx()),
                    size = Size(22.dp.toPx(), 13.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )
                // Head
                drawCircle(
                    color = Color(0xFFFDE68A),
                    radius = 8.dp.toPx(),
                    center = Offset(gkCenter.x, gkCenter.y - 24.dp.toPx())
                )
                // Outstretched keeper gloves
                val gloveOffset = 22.dp.toPx() + 8.dp.toPx() * keeperDiveProgress
                drawCircle(Color(0xFFFF2E63), 5.5.dp.toPx(), Offset(gkCenter.x - gloveOffset, gkCenter.y - 10.dp.toPx()))
                drawCircle(Color(0xFFFF2E63), 5.5.dp.toPx(), Offset(gkCenter.x + gloveOffset, gkCenter.y - 10.dp.toPx()))
            }

            // Animated Flying Football (curved trajectory from penalty spot -> chosen target!)
            val activeTarget = selectedZone
            val targetPx = if (activeTarget != null) {
                Offset(goalLeft + goalW * activeTarget.normX, goalTop + goalH * activeTarget.normY)
            } else {
                spot
            }
            val p = if (phase == ShootoutPhase.PLAYER_SHOT_ANIM) ballProgress else 0f
            val arcLift = -42.dp.toPx() * p * (1f - p) * 4f
            val ballCenter = Offset(
                x = spot.x + (targetPx.x - spot.x) * p,
                y = spot.y + (targetPx.y - spot.y) * p + arcLift
            )
            val ballRadius = (13.dp.toPx() * (1f - 0.38f * p))

            // Ball motion trail during flight
            if (p > 0.05f && p < 0.98f) {
                val trailColor = if (lastShotTopBins) Color(0xFFFFD166) else Color(0xFFFF2E63)
                drawLine(
                    brush = Brush.linearGradient(listOf(Color.Transparent, trailColor.copy(alpha = 0.7f))),
                    start = spot,
                    end = ballCenter,
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            // Ball shadow + crisp white sphere + pentagon core
            drawCircle(Color.Black.copy(alpha = 0.35f), radius = ballRadius * 0.95f, center = Offset(ballCenter.x, ballCenter.y + 4.dp.toPx()))
            drawCircle(Color.White, radius = ballRadius, center = ballCenter)
            drawCircle(Color(0xFF1F1B1A), radius = ballRadius * 0.42f, center = ballCenter)
            drawCircle(Color(0xFF1F1B1A), radius = ballRadius, center = ballCenter, style = Stroke(width = 1.5.dp.toPx()))
        }

        // 2. The 12 Clickable Target Points inside the Goal Mouth (4 cols × 3 rows)
        if (phase == ShootoutPhase.PICK_ZONE || phase == ShootoutPhase.ANSWER_PROMPT) {
            shootoutGoalZones.forEach { zone ->
                val isSelected = selectedZone?.id == zone.id
                val showTarget = phase == ShootoutPhase.PICK_ZONE || isSelected
                if (showTarget) {
                    val cx = goalLeft + goalW * zone.normX
                    val cy = goalTop + goalH * zone.normY
                    val nodeSizeDp = if (isSelected) 44.dp else 38.dp
                    val nodeSizePx = with(androidx.compose.ui.platform.LocalDensity.current) { nodeSizeDp.toPx() }

                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (cx - nodeSizePx / 2f).roundToInt(),
                                    y = (cy - nodeSizePx / 2f).roundToInt()
                                )
                            }
                            .size(nodeSizeDp)
                            .graphicsLayer {
                                val s = if (isSelected) targetPulse else 1f
                                scaleX = s
                                scaleY = s
                            }
                            .clip(CircleShape)
                            .background(
                                if (isSelected) zone.difficulty.ringColor.copy(alpha = 0.45f)
                                else Color.Black.copy(alpha = 0.46f)
                            )
                            .border(
                                width = if (isSelected) 2.2.dp else 1.5.dp,
                                color = zone.difficulty.ringColor,
                                shape = CircleShape
                            )
                            .clickable(enabled = phase == ShootoutPhase.PICK_ZONE) {
                                onSelectZone(zone)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = zone.difficulty.shortBadge,
                                fontFamily = OutfitFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (zone.difficulty == ShootoutDifficulty.HARD) 9.sp else 8.sp,
                                color = if (isSelected) Color.White else zone.difficulty.ringColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        // 3. Dramatic Top Bins / GOAL / SAVED Overlay Flash inside the Goal
        AnimatedVisibility(
            visible = phase == ShootoutPhase.PLAYER_SHOT_ANIM && ballProgress > 0.72f,
            enter = scaleIn(initialScale = 0.7f) + fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = FullRoundedShape,
                color = when {
                    lastShotTopBins -> Color(0xFFFFD166)
                    lastShotScored == true -> Tertiary
                    else -> Color(0xFFFF2E63)
                },
                shadowElevation = 8.dp
            ) {
                Text(
                    text = when {
                        lastShotTopBins -> "⚡ TOP BINS!"
                        lastShotScored == true -> "GOAL!"
                        else -> "SAVED!"
                    },
                    fontFamily = OutfitFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = if (lastShotTopBins) Color(0xFF2B1800) else Color.White,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ShootoutChoiceButton(
    text: String,
    gradientColors: List<Color>,
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .height(64.dp)
            .shadow(6.dp, shape, ambientColor = gradientColors.last())
            .clip(shape)
            .background(Brush.verticalGradient(gradientColors))
            .border(1.4.dp, borderColor.copy(alpha = 0.75f), shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DifficultyLegendChip(
    badge: String,
    detail: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = Color.Black.copy(alpha = 0.34f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.65f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = badge, style = MonoSmall, fontWeight = FontWeight.ExtraBold, color = color)
            Text(text = detail, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.82f), maxLines = 1)
        }
    }
}

@Composable
private fun ShootoutEndStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MonoSmall, color = Color(0xFFFFD166), fontWeight = FontWeight.Bold, maxLines = 1)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.78f))
        }
    }
}
