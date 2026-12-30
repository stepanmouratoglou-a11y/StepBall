package com.stepan.stepball.ui.screens

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stepan.stepball.data.RoadStageTier
import com.stepan.stepball.data.RoadThemePack
import com.stepan.stepball.data.RoadToFinalRepository
import com.stepan.stepball.data.RoadToFinalState
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.FloatingXpBurst
import com.stepan.stepball.ui.components.QuizComboStreakBadge
import com.stepan.stepball.ui.components.ReportProblemButton
import com.stepan.stepball.ui.components.RoadChampionshipQuestionCard
import com.stepan.stepball.ui.components.RoadToFinalVipBackground
import com.stepan.stepball.ui.components.rememberWrongAnswerShakeOffset
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
import com.stepan.stepball.ui.theme.DisplayLgMobile
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnErrorContainer
import com.stepan.stepball.ui.theme.OnPrimaryContainer
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary90
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.Surface as SurfaceBg
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.random.Random

@Composable
fun RoadToFinalScreen(
    userStats: UserStats,
    roadState: RoadToFinalState,
    onBeginStageAttempt: (stageIndex: Int) -> Boolean,
    onStageFinished: (stageIndex: Int, correctAnswers: Int, totalQuestions: Int, earnedTrophies: Int) -> Unit,
    onManualRefreshBracket: () -> Boolean = { false },
    onStartNewSeasonDraw: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeStageIndex by remember { mutableStateOf<Int?>(null) }
    var stageAttemptSeed by remember { mutableIntStateOf(0) }
    var justClearedStageIndex by remember { mutableStateOf<Int?>(null) }
    var showRefreshDialog by remember { mutableStateOf(false) }

    // Choreographed 3-beat unlock animation when advancing from a cleared stage back to the ladder
    val clearedStampScale = remember { Animatable(1f) }
    val connectorFillProgress = remember { Animatable(1f) }
    val unlockedCardPop = remember { Animatable(1f) }
    val unlockedGlowAlpha = remember { Animatable(0f) }

    LaunchedEffect(justClearedStageIndex, activeStageIndex) {
        val clearedIdx = justClearedStageIndex
        if (clearedIdx != null && activeStageIndex == null) {
            clearedStampScale.snapTo(0.88f)
            connectorFillProgress.snapTo(0f)
            unlockedCardPop.snapTo(0.94f)
            unlockedGlowAlpha.snapTo(0f)

            // Beat 1: Cleared stage stamps emerald checkmark + score pill
            clearedStampScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )

            // Beat 2: Connector line fills upward in emerald/gold to the next stage
            if (clearedIdx < 4) {
                connectorFillProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
                )

                // Beat 3: Next stage unlocks & glows in crimson-gold
                val glowJob = launch {
                    unlockedGlowAlpha.animateTo(1f, tween(220))
                    delay(450L)
                    unlockedGlowAlpha.animateTo(0f, tween(380))
                }
                unlockedCardPop.animateTo(
                    targetValue = 1f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                )
                glowJob.join()
            }
            justClearedStageIndex = null
        }
    }

    if (activeStageIndex != null) {
        val stageIdx = activeStageIndex!!
        val tier = RoadStageTier.entries[stageIdx]
        val theme = roadState.themeForStage(stageIdx)
        RoadToFinalStageQuizScreen(
            stageIndex = stageIdx,
            tier = tier,
            theme = theme,
            cupName = roadState.cupName,
            seasonNumber = roadState.seasonNumber,
            nextWeeklyCupCountdown = roadState.refreshCountdownLabel(),
            attemptKey = stageAttemptSeed,
            retriesRemaining = roadState.retriesRemaining,
            onCompleteStage = { correct, total, earnedTrophies ->
                onStageFinished(stageIdx, correct, total, earnedTrophies)
            },
            onRetryStage = {
                if (onBeginStageAttempt(stageIdx)) {
                    stageAttemptSeed += 1
                } else {
                    Toast.makeText(
                        context,
                        "No retries left in this tournament. Start a new Cup Draw!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onStartNewCupDraw = {
                onStartNewSeasonDraw()
                justClearedStageIndex = null
                activeStageIndex = null
            },
            onAdvanceToPath = { qualified ->
                justClearedStageIndex = if (qualified) stageIdx else null
                activeStageIndex = null
            },
            modifier = modifier
        )
        return
    }

    val formattedTrophies = remember(userStats.trophies) {
        NumberFormat.getNumberInstance(Locale.US).format(userStats.trophies)
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        RoadToFinalVipBackground(modifier = Modifier.fillMaxSize())
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                horizontal = AppSpacing.PageMargin,
                vertical = AppSpacing.GutterMd
            ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
        ) {
            // 1. StepHub Header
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
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to StepHub",
                                tint = OnSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "Road to the Final",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "SEASON ${roadState.seasonNumber} • ${roadState.cupName}",
                            style = MonoSmall,
                            color = Primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Trophy Points Pill
                    Box(
                        modifier = Modifier
                            .shadow(
                                elevation = 4.dp,
                                shape = FullRoundedShape,
                                ambientColor = Color(0xFFC68A1E),
                                spotColor = Color(0xFFC68A1E)
                            )
                            .clip(FullRoundedShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.White, Color(0xFFFFF3DE))
                                )
                            )
                            .border(1.dp, SecondaryContainer, FullRoundedShape)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = "Trophies",
                                tint = Secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = formattedTrophies,
                                style = MonoSmall,
                                color = Secondary10
                            )
                        }
                    }
                }
            }

            // 2. Cup Progress Hero Card (with 7-day weekly refresh countdown)
            item {
                CupProgressHeroCard(
                    userInitials = userStats.initials.ifBlank { "PL" },
                    roadState = roadState
                )
            }

            // 3. Knockout Path Header (2 clean rows so pills & "Stage X / 5" never fold)
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Knockout Path",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            maxLines = 1,
                            softWrap = false
                        )

                        if (roadState.isTournamentWon || roadState.isEliminated) {
                            Surface(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .clickable(onClick = onStartNewSeasonDraw),
                                shape = FullRoundedShape,
                                color = Primary95,
                                border = BorderStroke(1.dp, Primary.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = "New Cup Draw",
                                        tint = Primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Next Cup",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Primary10,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = FullRoundedShape,
                                color = SurfaceContainerLow,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Text(
                                    text = "Stage ${roadState.currentStageIndex + 1} / 5",
                                    style = MonoSmall,
                                    color = OnSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Manual Bracket Refresh Button (1 Free + 1 recharged on every Tournament Win)
                        Surface(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .clickable {
                                    if (roadState.canManualRefresh) {
                                        showRefreshDialog = true
                                    } else {
                                        Toast.makeText(
                                            context,
                                            "No refreshes left — win a tournament to earn a Win Refresh!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                            shape = FullRoundedShape,
                            color = if (roadState.canManualRefresh) Tertiary95 else SurfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (roadState.canManualRefresh) Tertiary.copy(alpha = 0.45f) else OutlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Refresh,
                                    contentDescription = "Refresh bracket quizzes",
                                    tint = if (roadState.canManualRefresh) Tertiary else OnSurfaceVariant,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Refresh (${roadState.refreshesAvailable})",
                                    style = MonoSmall,
                                    color = if (roadState.canManualRefresh) Tertiary10 else OnSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        // Knockout Retry Budget Pill (Stage 1 replays are free; R16..Final share 2 retries)
                        Surface(
                            shape = FullRoundedShape,
                            color = if (roadState.retriesRemaining > 0) Secondary95 else ErrorContainer,
                            border = BorderStroke(
                                1.dp,
                                if (roadState.retriesRemaining > 0) SecondaryContainer else Error.copy(alpha = 0.45f)
                            )
                        ) {
                            Text(
                                text = "${roadState.retriesRemaining}/${RoadToFinalRepository.MAX_RETRIES_PER_TOURNAMENT} Retries",
                                style = MonoSmall,
                                color = if (roadState.retriesRemaining > 0) Secondary10 else OnErrorContainer,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }
            }

            if (roadState.isEliminated) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = ErrorContainer,
                        border = BorderStroke(1.dp, Error.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Knocked Out — 0 Retries Left",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnErrorContainer
                                )
                                Text(
                                    text = "Next weekly cup resets in ${roadState.refreshCountdownLabel()}, or start a fresh draw now.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnErrorContainer
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = onStartNewSeasonDraw,
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(text = "New Draw", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            // 4. Vertical Knockout Path: Stage 5 (Final) at Summit -> Stage 1 (Group Stage) at Base
            item {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val stagesTopToBottom = RoadStageTier.entries.reversed()
                    stagesTopToBottom.forEachIndexed { visualIdx, tier ->
                        val stageIndex = tier.stageNumber - 1
                        val theme = roadState.themeForStage(stageIndex)
                        val isCompleted = roadState.isStageCompleted(stageIndex)
                        val isUnlocked = roadState.isStageUnlocked(stageIndex)
                        val isActive = isUnlocked && !isCompleted
                        val isRetryAttempt = roadState.isRetryForStage(stageIndex)
                        val canPlayThisStage = roadState.canPlayStage(stageIndex)
                        val bestTrophies = roadState.trophiesForStage(stageIndex)
                        val isFinal = tier == RoadStageTier.FINAL

                        val isJustCleared = justClearedStageIndex == stageIndex
                        val isJustUnlocked = justClearedStageIndex != null && justClearedStageIndex!! + 1 == stageIndex

                        val animScale = when {
                            isJustCleared -> clearedStampScale.value
                            isJustUnlocked -> unlockedCardPop.value
                            else -> 1f
                        }
                        val unlockGlow = if (isJustUnlocked) unlockedGlowAlpha.value else 0f

                        KnockoutStageCard(
                            tier = tier,
                            theme = theme,
                            isFinal = isFinal,
                            isCompleted = isCompleted,
                            isActive = isActive,
                            isRetryAttempt = isRetryAttempt,
                            canPlayThisStage = canPlayThisStage,
                            bestTrophies = bestTrophies,
                            unlockGlowAlpha = unlockGlow,
                            modifier = Modifier.graphicsLayer {
                                scaleX = animScale
                                scaleY = animScale
                            },
                            onClick = {
                                if (!isUnlocked) {
                                    val prevTier = RoadStageTier.entries.getOrNull(stageIndex - 1)
                                    val msg = if (prevTier != null) {
                                        "Earn at least ${prevTier.requiredTrophies} 🏆 in ${prevTier.stageLabel} to unlock."
                                    } else {
                                        "Complete the previous stage to unlock."
                                    }
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                } else if (!canPlayThisStage) {
                                    Toast.makeText(
                                        context,
                                        "No knockout retries left in this tournament (max ${RoadToFinalRepository.MAX_RETRIES_PER_TOURNAMENT}).",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                } else if (onBeginStageAttempt(stageIndex)) {
                                    stageAttemptSeed += 1
                                    activeStageIndex = stageIndex
                                }
                            }
                        )

                        // Vertical connector linking upward from the stage below into this stage
                        if (visualIdx < stagesTopToBottom.lastIndex) {
                            val lowerStageIndex = stageIndex - 1
                            val isAnimatingConnector = justClearedStageIndex == lowerStageIndex
                            val connectorStyle = when {
                                isAnimatingConnector -> ConnectorStyle.ANIMATING_UPWARD
                                isCompleted -> ConnectorStyle.SOLID_GREEN
                                isActive -> ConnectorStyle.CRIMSON_TO_GREEN
                                else -> ConnectorStyle.DASHED_LOCKED
                            }
                            KnockoutPathConnector(
                                style = connectorStyle,
                                fillUpwardProgress = if (isAnimatingConnector) connectorFillProgress.value else 1f
                            )
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }

        if (showRefreshDialog) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { showRefreshDialog = false },
                containerColor = SurfaceContainerLowest,
                shape = RoundedCornerShape(24.dp),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        tint = Tertiary,
                        modifier = Modifier.size(30.dp)
                    )
                },
                title = {
                    Text(
                        text = "Refresh Bracket Quizzes?",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Draws 5 brand-new quizzes for Group Stage through the Final and resets this run's retries.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariant
                        )
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceContainerLow,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Free Refresh", style = MaterialTheme.typography.labelMedium, color = OnSurface)
                                    Text(
                                        text = if (roadState.freeRefreshAvailable) "Available ✓" else "Used",
                                        style = MonoSmall,
                                        color = if (roadState.freeRefreshAvailable) Tertiary else OnSurfaceVariant
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("Tournament Win Refresh", style = MaterialTheme.typography.labelMedium, color = OnSurface)
                                    Text(
                                        text = if (roadState.winRefreshAvailable) "Available ✓" else "Win Cup to earn",
                                        style = MonoSmall,
                                        color = if (roadState.winRefreshAvailable) Tertiary else Secondary
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showRefreshDialog = false
                            if (onManualRefreshBracket()) {
                                justClearedStageIndex = null
                                Toast.makeText(context, "Bracket refreshed with 5 new quizzes!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(containerColor = Tertiary, contentColor = Color.White)
                    ) {
                        Text("Refresh Now", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    androidx.compose.material3.TextButton(onClick = { showRefreshDialog = false }) {
                        Text("Cancel", color = OnSurfaceVariant)
                    }
                }
            )
        }
    }
}

private enum class ConnectorStyle {
    DASHED_LOCKED,
    CRIMSON_TO_GREEN,
    SOLID_GREEN,
    ANIMATING_UPWARD
}

@Composable
private fun KnockoutPathConnector(
    style: ConnectorStyle,
    fillUpwardProgress: Float = 1f
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
            .padding(start = 33.dp)
    ) {
        Canvas(
            modifier = Modifier
                .width(6.dp)
                .fillMaxHeight()
        ) {
            val centerX = size.width / 2f
            when (style) {
                ConnectorStyle.DASHED_LOCKED -> {
                    drawLine(
                        color = Color(0xFFC7A6A4),
                        start = Offset(centerX, 0f),
                        end = Offset(centerX, size.height),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                }
                ConnectorStyle.CRIMSON_TO_GREEN -> {
                    drawLine(
                        brush = Brush.verticalGradient(
                            colors = listOf(Primary, Color(0xFF007A33))
                        ),
                        start = Offset(centerX, 0f),
                        end = Offset(centerX, size.height),
                        strokeWidth = 2.5.dp.toPx()
                    )
                }
                ConnectorStyle.SOLID_GREEN -> {
                    drawLine(
                        color = Color(0xFF007A33),
                        start = Offset(centerX, 0f),
                        end = Offset(centerX, size.height),
                        strokeWidth = 2.5.dp.toPx()
                    )
                }
                ConnectorStyle.ANIMATING_UPWARD -> {
                    // Base dashed track
                    drawLine(
                        color = Color(0xFFC7A6A4),
                        start = Offset(centerX, 0f),
                        end = Offset(centerX, size.height),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    )
                    // Emerald-to-gold fill growing UPWARD from bottom to top
                    val p = fillUpwardProgress.coerceIn(0f, 1f)
                    val topY = size.height * (1f - p)
                    if (p > 0.01f) {
                        drawLine(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0xFFF4CA64), Color(0xFF10C96F), Color(0xFF007A33)),
                                startY = topY,
                                endY = size.height
                            ),
                            start = Offset(centerX, topY),
                            end = Offset(centerX, size.height),
                            strokeWidth = 3.dp.toPx()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CupProgressHeroCard(
    userInitials: String,
    roadState: RoadToFinalState
) {
    val cardShape = RoundedCornerShape(24.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 12.dp,
                shape = cardShape,
                ambientColor = Color(0xFF8C0B23),
                spotColor = Color(0xFFC68A1E)
            )
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF6E071B),
                        Color(0xFF8C0B23),
                        Color(0xFF005C28),
                        Color(0xFF7A510A)
                    ),
                    start = Offset.Zero,
                    end = Offset(1000f, 600f)
                )
            )
            .border(1.dp, SecondaryContainer.copy(alpha = 0.5f), cardShape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            rotate(degrees = 28f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                val stripeWidth = 22.dp.toPx()
                val step = stripeWidth + 34.dp.toPx()
                var x = -w
                while (x < w * 2f) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.055f),
                        topLeft = Offset(x, -h),
                        size = Size(stripeWidth, h * 3f)
                    )
                    x += step
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterLg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerLowest)
                            .border(1.dp, Secondary90, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userInitials.take(2).uppercase(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Primary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Cup Progress",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnPrimaryContainer
                        )
                        Text(
                            text = "${roadState.currentStageDisplayName} • ${roadState.progressPercent}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = FullRoundedShape,
                    color = Color.White.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = SecondaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "+${RoadToFinalRepository.GRAND_PRIZE_XP} XP Cup",
                            style = MonoSmall,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(FullRoundedShape)
                    .background(Color.White.copy(alpha = 0.20f))
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = roadState.progressFraction.coerceIn(0.05f, 1f))
                        .fillMaxHeight()
                        .clip(FullRoundedShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF10C96F),
                                    Color(0xFF007A33),
                                    Color(0xFFF4CA64)
                                )
                            )
                        )
                )
            }

            // 7-Day Weekly Cup Refresh Countdown Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Schedule,
                        contentDescription = null,
                        tint = Secondary90,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Weekly Cup resets in ${roadState.refreshCountdownLabel()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Secondary90
                    )
                }
                Text(
                    text = "7-day cycle",
                    style = MonoSmall,
                    color = Color.White.copy(alpha = 0.78f)
                )
            }
        }
    }
}

@Composable
private fun KnockoutStageCard(
    tier: RoadStageTier,
    theme: RoadThemePack,
    isFinal: Boolean,
    isCompleted: Boolean,
    isActive: Boolean,
    isRetryAttempt: Boolean,
    canPlayThisStage: Boolean,
    bestTrophies: Int,
    unlockGlowAlpha: Float = 0f,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(22.dp)
    val bgBrush = when {
        isActive -> Brush.linearGradient(listOf(Color.White, Color(0xFFFFF0EE)))
        isCompleted -> Brush.linearGradient(listOf(Color.White, Color(0xFFECFCF2)))
        isFinal -> Brush.linearGradient(listOf(Color.White, Color(0xFFFFF6E3)))
        else -> Brush.linearGradient(listOf(SurfaceContainerLowest, SurfaceContainerLowest))
    }
    val borderBrush = when {
        unlockGlowAlpha > 0.05f -> Brush.linearGradient(
            listOf(Color(0xFFF4CA64), Primary, Color(0xFFF4CA64))
        )
        isActive -> Brush.linearGradient(listOf(Primary, Primary))
        isCompleted -> Brush.linearGradient(listOf(Tertiary.copy(alpha = 0.42f), Tertiary.copy(alpha = 0.42f)))
        isFinal -> Brush.linearGradient(listOf(SecondaryContainer.copy(alpha = 0.65f), SecondaryContainer.copy(alpha = 0.65f)))
        else -> Brush.linearGradient(listOf(OutlineVariant, OutlineVariant))
    }
    val borderWidth = if (unlockGlowAlpha > 0.05f) 2.5.dp else if (isActive) 2.dp else 1.dp

    val stageLabelColor = when {
        isActive -> Primary
        isCompleted -> Tertiary
        isFinal -> Secondary
        else -> OnSurfaceVariant
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (unlockGlowAlpha > 0.05f) 14.dp else if (isActive) 8.dp else 3.dp,
                shape = cardShape,
                ambientColor = if (unlockGlowAlpha > 0.05f) Color(0xFFF4CA64) else if (isActive) Primary.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.08f)
            )
            .clip(cardShape)
            .background(bgBrush)
            .border(borderWidth, borderBrush, cardShape)
            .clickable(onClick = onClick)
            .padding(AppSpacing.GutterMd)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val badgeBg = when {
                isActive -> Primary
                isCompleted -> Tertiary
                isFinal -> Secondary95
                else -> SurfaceContainerLow
            }
            val badgeBorder = when {
                isActive -> Primary
                isCompleted -> Tertiary
                isFinal -> SecondaryContainer
                else -> OutlineVariant
            }
            val badgeIconTint = when {
                isActive || isCompleted -> Color.White
                isFinal -> Secondary
                else -> OnSurfaceVariant
            }
            val badgeIcon = when {
                isCompleted -> Icons.Rounded.Check
                isActive -> Icons.Rounded.SportsSoccer
                isFinal -> Icons.Rounded.EmojiEvents
                else -> Icons.Rounded.Lock
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(badgeBg)
                    .border(1.dp, badgeBorder, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = badgeIcon,
                    contentDescription = tier.stageLabel,
                    tint = badgeIconTint,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = tier.stageLabel,
                        style = MonoSmall,
                        color = stageLabelColor,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "• ${theme.venueTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Text(
                    text = theme.challengeTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = when {
                        isCompleted -> "Cleared · $bestTrophies/${tier.maxTrophies} 🏆 · ${tier.difficultyLabel}"
                        isActive -> "Need ${tier.requiredTrophies} 🏆 · ${tier.questionTimeSeconds}s/Q · ${tier.difficultyLabel}"
                        else -> "Requires ${tier.requiredTrophies} 🏆 · ${tier.difficultyLabel}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (isActive) Primary10 else OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Right Status / Action Pill
            when {
                isActive && canPlayThisStage -> {
                    Surface(
                        shape = FullRoundedShape,
                        color = Primary
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = if (isRetryAttempt) "Retry" else "Play",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                            Icon(
                                imageVector = if (isRetryAttempt) Icons.Rounded.Refresh else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }
                }
                isActive && !canPlayThisStage -> {
                    Surface(
                        shape = FullRoundedShape,
                        color = ErrorContainer,
                        border = BorderStroke(1.dp, Error.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = "Out",
                            style = MonoSmall,
                            color = OnErrorContainer,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                isCompleted -> {
                    Surface(
                        shape = FullRoundedShape,
                        color = Tertiary95,
                        border = BorderStroke(1.dp, Tertiary.copy(alpha = 0.3f))
                    ) {
                        Text(
                            text = "$bestTrophies/${tier.maxTrophies} 🏆",
                            style = MonoSmall,
                            color = Tertiary10,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                else -> {
                    Surface(
                        shape = FullRoundedShape,
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "Locked",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Themed 6-question knockout stage quiz with escalating timers and instant Qualification / Trophy Ceremony overlays.
 */
@Composable
private fun RoadToFinalStageQuizScreen(
    stageIndex: Int,
    tier: RoadStageTier,
    theme: RoadThemePack,
    cupName: String,
    seasonNumber: Int,
    nextWeeklyCupCountdown: String,
    attemptKey: Int,
    retriesRemaining: Int,
    onCompleteStage: (correctAnswers: Int, totalQuestions: Int, earnedTrophies: Int) -> Unit,
    onRetryStage: () -> Unit,
    onStartNewCupDraw: () -> Unit,
    onAdvanceToPath: (qualified: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    val questions = remember(theme.id, attemptKey) {
        theme.buildRound(count = 6, random = Random(System.nanoTime()))
    }

    var currentIndex by remember(attemptKey) { mutableIntStateOf(0) }
    var correctCount by remember(attemptKey) { mutableIntStateOf(0) }
    var comboStreak by remember(attemptKey) { mutableIntStateOf(0) }
    var burstKey by remember(attemptKey) { mutableIntStateOf(0) }
    var shakeKey by remember(attemptKey) { mutableIntStateOf(0) }
    var selectedOption by remember(attemptKey) { mutableStateOf<String?>(null) }
    var timeLeft by remember(attemptKey) { mutableIntStateOf(tier.questionTimeSeconds) }
    var finished by remember(attemptKey) { mutableStateOf(false) }
    var showExitConfirm by remember { mutableStateOf(false) }

    val earnedTrophies = correctCount * RoadToFinalRepository.TROPHIES_PER_CORRECT_ANSWER
    val passedStage = earnedTrophies >= tier.requiredTrophies
    val shakeOffset = rememberWrongAnswerShakeOffset(shakeKey)

    BackHandler(enabled = true) {
        if (finished) {
            onAdvanceToPath(passedStage)
        } else {
            showExitConfirm = true
        }
    }

    if (finished) {
        if (passedStage && tier == RoadStageTier.FINAL) {
            RoadChampionCeremonyScreen(
                cupName = cupName,
                seasonNumber = seasonNumber,
                finalVenue = theme.venueTag,
                correctCount = correctCount,
                totalQuestions = questions.size,
                nextWeeklyCupCountdown = nextWeeklyCupCountdown,
                onStartNextCupNow = onStartNewCupDraw,
                onViewKnockoutPath = { onAdvanceToPath(true) },
                modifier = modifier
            )
        } else {
            RoadStageQualificationView(
                stageIndex = stageIndex,
                tier = tier,
                theme = theme,
                correctCount = correctCount,
                totalQuestions = questions.size,
                earnedTrophies = earnedTrophies,
                passedStage = passedStage,
                retriesRemaining = retriesRemaining,
                onRetry = onRetryStage,
                onStartNewCupDraw = onStartNewCupDraw,
                onAdvanceToPath = { onAdvanceToPath(passedStage) },
                modifier = modifier
            )
        }
        return
    }

    val currentQuestion = questions[currentIndex]
    val totalQuestions = questions.size
    val revealAnswer = selectedOption != null

    fun advanceOrFinish() {
        if (currentIndex + 1 < totalQuestions) {
            currentIndex += 1
            selectedOption = null
            timeLeft = tier.questionTimeSeconds
        } else {
            finished = true
            onCompleteStage(correctCount, totalQuestions, earnedTrophies)
        }
    }

    LaunchedEffect(currentIndex) {
        listState.scrollToItem(0)
    }

    LaunchedEffect(currentIndex, selectedOption) {
        if (selectedOption != null) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
        }
        comboStreak = 0
        advanceOrFinish()
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        RoadToFinalVipBackground(modifier = Modifier.fillMaxSize())
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd)
        ) {
            // Header: Close | Stage • Venue | Report + Timer
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable { showExitConfirm = true },
                    shape = CircleShape,
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Exit stage",
                            tint = OnSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = "${tier.stageLabel} • ${theme.venueTag}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Primary,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Q${currentIndex + 1} / $totalQuestions",
                        style = MonoMedium,
                        color = OnSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    ReportProblemButton(
                        modeId = "road_to_final_${theme.id}",
                        modeTitle = "Road to the Final (${theme.venueTag})",
                        questionSummary = "${currentQuestion.id}: ${currentQuestion.prompt}"
                    )
                    Surface(
                        shape = FullRoundedShape,
                        color = if (timeLeft <= 5) ErrorContainer else Secondary95,
                        border = BorderStroke(1.dp, if (timeLeft <= 5) Error else OutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = if (timeLeft <= 5) Error else Secondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "${timeLeft}s",
                                style = MonoSmall,
                                color = if (timeLeft <= 5) OnErrorContainer else Secondary10
                            )
                        }
                    }
                }
            }

            // Stage Trophy Gate Meter + Combo Badge
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = FullRoundedShape,
                    color = if (passedStage) Tertiary95 else Secondary95,
                    border = BorderStroke(
                        1.dp,
                        if (passedStage) Tertiary.copy(alpha = 0.45f) else SecondaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = if (passedStage) Tertiary else Secondary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (passedStage) {
                                "$earnedTrophies / ${tier.requiredTrophies} 🏆 Qualified!"
                            } else {
                                "$earnedTrophies / ${tier.requiredTrophies} 🏆 needed"
                            },
                            style = MonoSmall,
                            color = if (passedStage) Tertiary10 else Secondary10
                        )
                    }
                }

                QuizComboStreakBadge(combo = comboStreak)
            }

            LinearProgressIndicator(
                progress = { ((currentIndex + 1f) / totalQuestions.toFloat()).coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = AppSpacing.GutterMd)
                    .height(7.dp)
                    .clip(FullRoundedShape),
                color = if (passedStage) Tertiary else Primary,
                trackColor = SurfaceContainerHigh,
                strokeCap = StrokeCap.Round,
                gapSize = 0.dp,
                drawStopIndicator = {}
            )

            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = AppSpacing.GutterLg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                // Upgraded StepHub Championship Question Card (renders authentic original visual formats + luxury polish)
                item {
                    AnimatedContent(
                        targetState = currentQuestion,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInHorizontally(tween(240)) { it / 5 }) togetherWith
                                (fadeOut(tween(150)) + slideOutHorizontally(tween(180)) { -it / 6 })
                        },
                        label = "road_question_transition"
                    ) { q ->
                        RoadChampionshipQuestionCard(
                            question = q,
                            theme = theme,
                            tier = tier,
                            revealAnswer = revealAnswer,
                            selectedOption = selectedOption
                        )
                    }
                }

                // 4 Options
                item {
                    val letters = listOf("A", "B", "C", "D")
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer { translationX = shakeOffset },
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        currentQuestion.options.forEachIndexed { idx, option ->
                            val isSelected = selectedOption == option
                            val isCorrect = option == currentQuestion.correctAnswer

                            val bgColor by animateColorAsState(
                                targetValue = when {
                                    revealAnswer && isCorrect -> Tertiary95
                                    revealAnswer && isSelected && !isCorrect -> ErrorContainer
                                    else -> SurfaceContainerLowest
                                },
                                label = "road_opt_bg"
                            )
                            val borderColor by animateColorAsState(
                                targetValue = when {
                                    revealAnswer && isCorrect -> Tertiary
                                    revealAnswer && isSelected && !isCorrect -> Error
                                    else -> Color(0xFFE6C27A).copy(alpha = 0.75f)
                                },
                                label = "road_opt_border"
                            )

                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable(enabled = !revealAnswer) {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        selectedOption = option
                                        if (option == currentQuestion.correctAnswer) {
                                            correctCount += 1
                                            comboStreak += 1
                                            burstKey += 1
                                        } else {
                                            comboStreak = 0
                                            shakeKey += 1
                                        }
                                    },
                                shape = RoundedCornerShape(18.dp),
                                color = bgColor,
                                border = BorderStroke(if (revealAnswer && (isCorrect || isSelected)) 2.dp else 1.dp, borderColor)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    when {
                                                        revealAnswer && isCorrect -> Tertiary
                                                        revealAnswer && isSelected && !isCorrect -> Error
                                                        else -> SurfaceContainerLow
                                                    }
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = letters.getOrElse(idx) { "" },
                                                style = MonoSmall,
                                                color = if (revealAnswer && (isCorrect || isSelected)) Color.White else OnSurface
                                            )
                                        }
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = OnSurface
                                        )
                                    }

                                    if (revealAnswer && (isCorrect || isSelected)) {
                                        Icon(
                                            imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                            contentDescription = null,
                                            tint = if (isCorrect) Tertiary else Error,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Next / Skip Button
                item {
                    Button(
                        onClick = { advanceOrFinish() },
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = when {
                                revealAnswer && currentIndex + 1 == totalQuestions -> "View Match Result"
                                revealAnswer -> "Next"
                                else -> "Skip"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        FloatingXpBurst(
            triggerKey = burstKey,
            xpText = "+${RoadToFinalRepository.TROPHIES_PER_CORRECT_ANSWER} 🏆",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 72.dp)
        )
    }

    if (showExitConfirm) {
        AlertDialog(
            onDismissRequest = { showExitConfirm = false },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Leave ${tier.stageLabel}?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            },
            text = {
                Text(
                    text = "Your progress in this knockout stage won't be saved.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirm = false
                        onAdvanceToPath(false)
                    },
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    )
                ) {
                    Text(text = "Exit", style = MaterialTheme.typography.labelLarge)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitConfirm = false }) {
                    Text(
                        text = "Stay",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurfaceVariant
                    )
                }
            }
        )
    }
}

/**
 * Step 1 of the post-match transition loop: Instant Match Result & Qualification Card.
 */
@Composable
private fun RoadStageQualificationView(
    stageIndex: Int,
    tier: RoadStageTier,
    theme: RoadThemePack,
    correctCount: Int,
    totalQuestions: Int,
    earnedTrophies: Int,
    passedStage: Boolean,
    retriesRemaining: Int,
    onRetry: () -> Unit,
    onStartNewCupDraw: () -> Unit,
    onAdvanceToPath: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isGroupStage = stageIndex == 0
    val isKnockedOut = !passedStage && !isGroupStage && retriesRemaining <= 0
    val performanceTag = when {
        correctCount == totalQuestions && isGroupStage -> "$correctCount/$totalQuestions • Group Winner"
        correctCount == totalQuestions -> "$correctCount/$totalQuestions • Flawless!"
        passedStage -> "$correctCount/$totalQuestions • Qualified"
        else -> "$correctCount/$totalQuestions • Missed the Cut"
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        RoadToFinalVipBackground(modifier = Modifier.fillMaxSize())
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(AppSpacing.PageMargin),
            shape = RoundedCornerShape(28.dp),
            color = if (passedStage) SurfaceContainerLowest else Color(0xFFFFF4F3),
            border = BorderStroke(
                width = 1.5.dp,
                color = if (passedStage) Tertiary.copy(alpha = 0.55f) else Primary.copy(alpha = 0.4f)
            ),
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.GutterXl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                // Emerald Qualification Banner OR Soft Crimson Eliminated Banner
                Surface(
                    shape = FullRoundedShape,
                    color = if (passedStage) Tertiary else Primary
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = if (passedStage) Icons.Rounded.CheckCircle else Icons.Rounded.SportsSoccer,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (passedStage) {
                                tier.nextRoundBannerTitle
                            } else if (isKnockedOut) {
                                "ELIMINATED — 0 RETRIES LEFT"
                            } else {
                                "ELIMINATED — TRY AGAIN"
                            },
                            style = MonoSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = performanceTag,
                    style = DisplayLgMobile,
                    color = OnSurface,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "${tier.stageLabel} • ${theme.venueTag}",
                    style = MonoSmall,
                    color = if (passedStage) Tertiary else Primary
                )

                // Short Reward Tally Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = if (passedStage) Tertiary95 else Secondary95,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+${if (passedStage) tier.stageBonusXp else (correctCount * 10).coerceAtLeast(10)} XP",
                                style = MonoMedium,
                                color = if (passedStage) Tertiary10 else OnSurface
                            )
                            Text(
                                text = "Match XP",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+$earnedTrophies 🏆",
                                style = MonoMedium,
                                color = Secondary10
                            )
                            Text(
                                text = "Stage Trophies",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${tier.requiredTrophies} 🏆",
                                style = MonoMedium,
                                color = OnSurface
                            )
                            Text(
                                text = "Target",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }
                }

                Text(
                    text = when {
                        passedStage -> "Brilliant display at ${theme.venueTag}! Tap below to unlock your next knockout match."
                        isGroupStage -> "No penalty at the Group Stage — replay immediately to earn ${tier.requiredTrophies} 🏆 and qualify!"
                        isKnockedOut -> "You used both knockout retries in this tournament. Start a fresh Cup Draw to go again!"
                        else -> "You stay in ${tier.stageLabel} — replay to hit ${tier.requiredTrophies} 🏆 ($retriesRemaining ${if (retriesRemaining == 1) "retry" else "retries"} left)."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Single Primary CTA when Qualified; Instant Replay / New Cup Draw when Eliminated
                if (passedStage) {
                    Button(
                        onClick = onAdvanceToPath,
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Tertiary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text(
                            text = tier.advanceButtonLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (isGroupStage || retriesRemaining > 0) {
                            Button(
                                onClick = onRetry,
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text(
                                    text = if (isGroupStage) "Replay Match" else "Replay ($retriesRemaining left)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        } else {
                            Button(
                                onClick = onStartNewCupDraw,
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Text(
                                    text = "New Cup Draw",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }

                        Button(
                            onClick = onAdvanceToPath,
                            shape = FullRoundedShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceContainerLow,
                                contentColor = OnSurface
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                        ) {
                            Text(
                                text = "Knockout Path",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Full-screen Championship Trophy Ceremony played when conquering Stage 5 (the Final):
 * gold confetti, rotating golden cup aura, Profile Trophy Cabinet unlock callout,
 * and countdown / immediate Next Cup rotation.
 */
@Composable
private fun RoadChampionCeremonyScreen(
    cupName: String,
    seasonNumber: Int,
    finalVenue: String,
    correctCount: Int,
    totalQuestions: Int,
    nextWeeklyCupCountdown: String,
    onStartNextCupNow: () -> Unit,
    onViewKnockoutPath: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "champion_ceremony")
    val haloSpin by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "champion_halo_spin"
    )
    val trophyPop = remember { Animatable(0.55f) }
    var confettiKey by remember { mutableIntStateOf(0) }

    LaunchedEffect(Unit) {
        confettiKey = 1
        trophyPop.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF4A0612),
                        Color(0xFF7A0A1E),
                        Color(0xFF00451E),
                        Color(0xFF2E1A04)
                    )
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(AppSpacing.PageMargin),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Rotating Golden Aura + Trophy Emblem
            Box(
                modifier = Modifier
                    .size(136.dp)
                    .graphicsLayer {
                        scaleX = trophyPop.value
                        scaleY = trophyPop.value
                    },
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFF4CA64).copy(alpha = 0.55f),
                                Color(0xFFFEA047).copy(alpha = 0.22f),
                                Color.Transparent
                            ),
                            center = center,
                            radius = size.minDimension * 0.5f
                        )
                    )
                    rotate(degrees = haloSpin, pivot = center) {
                        drawCircle(
                            brush = Brush.sweepGradient(
                                colors = listOf(
                                    Color(0xFFFCE39D),
                                    Color.Transparent,
                                    Color(0xFFF4CA64),
                                    Color.Transparent
                                ),
                                center = center
                            ),
                            radius = size.minDimension * 0.44f,
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFB57614), Color(0xFFF4CA64), Color(0xFFFCE39D))
                            )
                        )
                        .border(2.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Season Cup Trophy",
                        tint = Color(0xFF2E1500),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Surface(
                shape = FullRoundedShape,
                color = Color(0xFFF4CA64).copy(alpha = 0.22f),
                border = BorderStroke(1.dp, Color(0xFFF4CA64))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFCE39D),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "SEASON $seasonNumber • $cupName",
                        style = MonoSmall,
                        color = Color(0xFFFCE39D)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "TOURNAMENT CHAMPION!",
                style = DisplayLgMobile,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Conquered the Final at $finalVenue ($correctCount/$totalQuestions)",
                style = MaterialTheme.typography.bodyMedium,
                color = OnPrimaryContainer,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Grand Prize Rewards Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, Color(0xFFF4CA64).copy(alpha = 0.45f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.GutterLg),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+${RoadToFinalRepository.GRAND_PRIZE_XP} XP",
                                style = MonoMedium,
                                color = Color(0xFFA5F4B6),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Cup Bonus",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "+${RoadToFinalRepository.GRAND_PRIZE_BONUS_TROPHIES} 🏆",
                                style = MonoMedium,
                                color = Color(0xFFFCE39D),
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Trophy Haul",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Color(0xFFF4CA64).copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color(0xFFF4CA64).copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WorkspacePremium,
                                contentDescription = null,
                                tint = Color(0xFFFCE39D),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Season $seasonNumber Cup Trophy unlocked in your Profile Trophy Cabinet!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Countdown until next weekly cup
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = Secondary90,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Next Weekly Cup in $nextWeeklyCupCountdown",
                    style = MonoSmall,
                    color = Secondary90
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Actions: Unlock Next Cup Immediately OR View Knockout Path
            Button(
                onClick = onStartNextCupNow,
                shape = FullRoundedShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFF4CA64),
                    contentColor = Color(0xFF2E1500)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = "Start Next Cup Now →",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            TextButton(onClick = onViewKnockoutPath) {
                Text(
                    text = "Return to Knockout Path",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White
                )
            }
        }

        CelebrationConfettiOverlay(triggerKey = confettiKey)
    }
}

/**
 * Dramatic matchday welcoming animation played when tapping Start / Continue on Road to the Final
 * before revealing the Knockout Path.
 */
@Composable
fun RoadToFinalEntranceOverlay(
    roadState: RoadToFinalState,
    onRevealKnockoutPath: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val curtainAlpha = remember { Animatable(0f) }
    val beamSweep = remember { Animatable(-28f) }
    val trophyScale = remember { Animatable(0.50f) }
    val contentAlpha = remember { Animatable(0f) }
    val textSlideY = remember { Animatable(26f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Phase 1: Stadium night backdrop + sweeping floodlight beams enter
        val beamJob = launch {
            beamSweep.animateTo(
                targetValue = 28f,
                animationSpec = tween(durationMillis = 880, easing = FastOutSlowInEasing)
            )
        }
        curtainAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)
        )

        // Phase 2: Golden Cup Trophy + Season Title spring into view
        val textFadeJob = launch {
            contentAlpha.animateTo(1f, tween(durationMillis = 180))
        }
        val textSlideJob = launch {
            textSlideY.animateTo(0f, tween(durationMillis = 240, easing = FastOutSlowInEasing))
        }
        trophyScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
        textFadeJob.join()
        textSlideJob.join()

        // Switch underlying screen to RoadToFinalScreen while veiled
        onRevealKnockoutPath()
        delay(260L)

        // Phase 3: Dissolve stadium veil to reveal the Knockout Path
        val scaleOutJob = launch {
            exitScale.animateTo(
                targetValue = 1.07f,
                animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
            )
        }
        exitAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing)
        )
        scaleOutJob.join()
        beamJob.cancel()
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = curtainAlpha.value * exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        // Stadium Floodlight Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF410410),
                        Color(0xFF7D0A20),
                        Color(0xFF004C22),
                        Color(0xFF3E2605)
                    )
                )
            )

            // Left & Right sweeping golden stadium floodlight beams
            rotate(degrees = beamSweep.value, pivot = Offset(w * 0.10f, 0f)) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFCE39D).copy(alpha = 0.24f),
                            Color(0xFFF4CA64).copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    ),
                    topLeft = Offset(w * 0.02f, -h * 0.1f),
                    size = Size(w * 0.28f, h * 1.3f)
                )
            }
            rotate(degrees = -beamSweep.value, pivot = Offset(w * 0.90f, 0f)) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFCE39D).copy(alpha = 0.24f),
                            Color(0xFF10C96F).copy(alpha = 0.07f),
                            Color.Transparent
                        )
                    ),
                    topLeft = Offset(w * 0.70f, -h * 0.1f),
                    size = Size(w * 0.28f, h * 1.3f)
                )
            }
        }

        Column(
            modifier = Modifier
                .padding(horizontal = AppSpacing.PageMargin)
                .graphicsLayer {
                    alpha = contentAlpha.value
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val glowAlpha = contentAlpha.value * 0.65f
                    if (glowAlpha > 0.01f) {
                        val r = 80.dp.toPx() * trophyScale.value
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFF4CA64).copy(alpha = glowAlpha),
                                    Color(0xFFFEA047).copy(alpha = glowAlpha * 0.35f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = r
                            ),
                            radius = r,
                            center = center
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .graphicsLayer {
                            scaleX = trophyScale.value
                            scaleY = trophyScale.value
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFFB57614), Color(0xFFF4CA64), Color(0xFFFCE39D))
                            )
                        )
                        .border(2.5.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = "Road to the Final",
                        tint = Color(0xFF2E1500),
                        modifier = Modifier.size(48.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.graphicsLayer { translationY = textSlideY.value },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = FullRoundedShape,
                    color = Color(0xFFF4CA64).copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color(0xFFF4CA64))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFCE39D),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "SEASON ${roadState.seasonNumber} • ${roadState.cupName}",
                            style = MonoSmall,
                            color = Color(0xFFFCE39D)
                        )
                    }
                }

                Text(
                    text = "Road to the Final",
                    style = DisplayLgMobile,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (roadState.completedStageCount == 0) {
                        "5 Knockout Stages • 1 Champion"
                    } else {
                        roadState.stageSummaryText
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnPrimaryContainer,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
