package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.data.generateScoreRound
import com.stepan.stepball.ui.components.FloatingXpBurst
import com.stepan.stepball.ui.components.QuizComboStreakBadge
import com.stepan.stepball.ui.components.ReportProblemButton
import com.stepan.stepball.ui.components.rememberWrongAnswerShakeOffset
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnErrorContainer
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SplineSansMonoFont
import com.stepan.stepball.ui.theme.Surface as SurfaceBg
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val SCORE_TIME_SECONDS = 25

@Composable
fun GuessTheScoreScreen(
    difficultyLabel: String = "Medium",
    xpReward: Int = 100,
    onFinish: (correctAnswers: Int, totalQuestions: Int, xpEarned: Int) -> Unit,
    onCloseClick: () -> Unit,
    roundSeed: Long? = null,
    onProgressUpdate: ((answered: Int, correct: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val roundQuestions = remember(roundSeed) {
        generateScoreRound(
            count = 10,
            random = roundSeed?.let { Random(it) } ?: Random(System.nanoTime())
        )
    }
    val haptic = LocalHapticFeedback.current
    val listState = rememberLazyListState()

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var comboStreak by remember { mutableIntStateOf(0) }
    var xpBurstKey by remember { mutableIntStateOf(0) }
    var wrongShakeKey by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var timeLeft by remember { mutableIntStateOf(SCORE_TIME_SECONDS) }
    var clueShown by remember { mutableStateOf(false) }
    var fiftyFiftyUsed by remember { mutableStateOf(false) }
    var eliminatedOptions by remember { mutableStateOf<Set<String>>(emptySet()) }
    val shakeOffset = rememberWrongAnswerShakeOffset(wrongShakeKey)

    val currentQuestion = roundQuestions[currentIndex]
    val totalQuestions = roundQuestions.size
    val revealAnswer = selectedOption != null
    val xpPerQuestion = (xpReward / totalQuestions.coerceAtLeast(1)).coerceAtLeast(1)

    fun advanceOrFinish() {
        if (currentIndex + 1 < totalQuestions) {
            currentIndex += 1
            selectedOption = null
            clueShown = false
            eliminatedOptions = emptySet()
            timeLeft = SCORE_TIME_SECONDS
        } else {
            val totalXp = if (correctCount == totalQuestions) xpReward else correctCount * xpPerQuestion
            onFinish(correctCount, totalQuestions, totalXp)
        }
    }

    LaunchedEffect(currentIndex) {
        listState.scrollToItem(0)
    }

    LaunchedEffect(currentIndex, selectedOption, correctCount) {
        val answered = currentIndex + if (selectedOption != null) 1 else 0
        onProgressUpdate?.invoke(answered, correctCount)
    }

    LaunchedEffect(currentIndex, selectedOption) {
        if (selectedOption != null) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
        }
        advanceOrFinish()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(if (roundSeed == null) Modifier.statusBarsPadding() else Modifier)
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd)
    ) {
        // 1. Header: Close | Title + Q X / 10 | Timer
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCloseClick),
                shape = CircleShape,
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Exit match",
                        tint = OnSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Guess The Score",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant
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
                    modeId = "score",
                    modeTitle = "Guess The Score",
                    questionSummary = "Q${currentIndex + 1} (ID: ${currentQuestion.id}): ${currentQuestion.homeTeam} vs ${currentQuestion.awayTeam} (${currentQuestion.competition}, ${currentQuestion.year})"
                )
                Surface(
                    shape = FullRoundedShape,
                    color = if (timeLeft <= 5) ErrorContainer else Secondary95,
                    border = BorderStroke(1.dp, if (timeLeft <= 5) Error else OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (timeLeft <= 5) Error else Secondary,
                            modifier = Modifier.size(16.dp)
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

        LinearProgressIndicator(
            progress = { ((currentIndex + 1).toFloat() / totalQuestions.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AppSpacing.GutterMd, bottom = AppSpacing.GutterSm)
                .height(8.dp)
                .clip(FullRoundedShape),
            color = Tertiary,
            trackColor = SurfaceContainerHigh,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )

        if (comboStreak >= 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = AppSpacing.GutterSm),
                contentAlignment = Alignment.Center
            ) {
                QuizComboStreakBadge(combo = comboStreak)
            }
        } else {
            Spacer(modifier = Modifier.height(AppSpacing.GutterXs))
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = AppSpacing.GutterLg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
        ) {
            // 2. Matchday Scoreboard Card
            item {
                val isCorrectChoice = selectedOption == currentQuestion.correctScore
                val scoreScale by animateFloatAsState(
                    targetValue = if (revealAnswer) 1.05f else 1f,
                    animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
                    label = "score_reveal_scale"
                )
                val ledColor by animateColorAsState(
                    targetValue = when {
                        !revealAnswer -> Color(0xFFFFD54F)
                        isCorrectChoice -> Color(0xFF4ADE80)
                        else -> Color(0xFFFF8A80)
                    },
                    animationSpec = tween(durationMillis = 250),
                    label = "score_led_color"
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppSpacing.GutterLg),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                    ) {
                        // Top metadata pills
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = FullRoundedShape, color = Primary95) {
                                    Text(
                                        text = "${currentQuestion.competition} • ${currentQuestion.year}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Primary10,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(shape = FullRoundedShape, color = Secondary95) {
                                    Text(
                                        text = difficultyLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Secondary10,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text(
                                text = "+$xpPerQuestion XP",
                                style = MonoSmall,
                                color = Tertiary
                            )
                        }

                        // Match stage title
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = currentQuestion.stage,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = OnSurfaceVariant,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = currentQuestion.venue,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Retro-Modern Stadium LED Scoreboard
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFF1B1817),
                            border = BorderStroke(1.5.dp, Color(0xFF3A3432))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    // Home Team Crest
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(Color(currentQuestion.homeAccentColor))
                                                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = currentQuestion.homeCode,
                                                fontFamily = SplineSansMonoFont,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp,
                                                color = Color.White
                                            )
                                        }
                                        Text(
                                            text = currentQuestion.homeTeam,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    // Center LED Score Display
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.padding(horizontal = 6.dp)
                                    ) {
                                        Surface(
                                            shape = FullRoundedShape,
                                            color = if (revealAnswer) {
                                                ledColor.copy(alpha = 0.16f)
                                            } else {
                                                Color.White.copy(alpha = 0.08f)
                                            }
                                        ) {
                                            Text(
                                                text = if (revealAnswer) "FULL TIME" else "FINAL SCORE?",
                                                fontFamily = SplineSansMonoFont,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 9.sp,
                                                color = if (revealAnswer) ledColor else Color.White.copy(alpha = 0.7f),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = if (revealAnswer) currentQuestion.correctScore else "? – ?",
                                            fontFamily = SplineSansMonoFont,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 30.sp,
                                            color = ledColor,
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = scoreScale
                                                scaleY = scoreScale
                                            }
                                        )
                                    }

                                    // Away Team Crest
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(Color(currentQuestion.awayAccentColor))
                                                .border(2.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = currentQuestion.awayCode,
                                                fontFamily = SplineSansMonoFont,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp,
                                                color = Color.White
                                            )
                                        }
                                        Text(
                                            text = currentQuestion.awayTeam,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        // Optional Clue Toggle Chip
                        if (!revealAnswer) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.Center
                            ) {
                                if (!clueShown) {
                                    Surface(
                                        modifier = Modifier
                                            .clip(FullRoundedShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                                clueShown = true
                                            },
                                        shape = FullRoundedShape,
                                        color = Secondary95,
                                        border = BorderStroke(1.dp, OutlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lightbulb,
                                                contentDescription = null,
                                                tint = Secondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = "Show match clue",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Secondary10
                                            )
                                        }
                                    }
                                } else {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = Secondary95,
                                        border = BorderStroke(1.dp, OutlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Lightbulb,
                                                contentDescription = null,
                                                tint = Secondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = currentQuestion.clue,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Secondary10
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Post-answer iconic match note reveal
                        AnimatedVisibility(
                            visible = revealAnswer,
                            enter = fadeIn(),
                            exit = fadeOut()
                        ) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = if (isCorrectChoice) Tertiary95 else Primary95,
                                border = BorderStroke(1.dp, if (isCorrectChoice) Tertiary else Primary)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.SportsScore,
                                        contentDescription = null,
                                        tint = if (isCorrectChoice) Tertiary else Primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column {
                                        Text(
                                            text = if (isCorrectChoice) "Spot on!" else "Final score: ${currentQuestion.correctScore}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (isCorrectChoice) Tertiary10 else Primary10
                                        )
                                        Text(
                                            text = currentQuestion.note,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isCorrectChoice) Tertiary10 else Primary10
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. 2x2 Tactile Scoreline Options Grid
            item {
                Column(
                    modifier = Modifier.graphicsLayer { translationX = shakeOffset },
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                ) {
                    currentQuestion.options.chunked(2).forEach { rowOptions ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                        ) {
                            rowOptions.forEach { option ->
                                val isEliminated = option in eliminatedOptions && !revealAnswer
                                val isSelected = selectedOption == option
                                val isCorrect = option == currentQuestion.correctScore

                                val bgColor = when {
                                    revealAnswer && isCorrect -> Tertiary95
                                    revealAnswer && isSelected && !isCorrect -> ErrorContainer
                                    isEliminated -> SurfaceContainerLow
                                    else -> SurfaceContainerLowest
                                }
                                val borderColor = when {
                                    revealAnswer && isCorrect -> Tertiary
                                    revealAnswer && isSelected && !isCorrect -> Error
                                    isEliminated -> OutlineVariant.copy(alpha = 0.4f)
                                    else -> OutlineVariant
                                }
                                val textColor = when {
                                    revealAnswer && isCorrect -> Tertiary10
                                    revealAnswer && isSelected && !isCorrect -> OnErrorContainer
                                    else -> OnSurface
                                }

                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(68.dp)
                                        .alpha(if (isEliminated) 0.35f else 1f)
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable(enabled = !revealAnswer && !isEliminated) {
                                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                            selectedOption = option
                                            if (option == currentQuestion.correctScore) {
                                                correctCount += 1
                                                comboStreak += 1
                                                xpBurstKey += 1
                                            } else {
                                                comboStreak = 0
                                                wrongShakeKey += 1
                                            }
                                        },
                                    shape = RoundedCornerShape(18.dp),
                                    color = bgColor,
                                    border = BorderStroke(
                                        width = if (revealAnswer && (isCorrect || isSelected)) 2.dp else 1.dp,
                                        color = borderColor
                                    )
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 12.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = option,
                                            fontFamily = SplineSansMonoFont,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 22.sp,
                                            color = textColor
                                        )
                                        if (revealAnswer && (isCorrect || isSelected)) {
                                            Icon(
                                                imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                                contentDescription = if (isCorrect) "Correct" else "Wrong",
                                                tint = if (isCorrect) Tertiary else Error,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(top = 6.dp, end = 6.dp)
                                                    .size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Bottom Action Row (50/50 | Skip / Next / Finish)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.GutterSm),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .height(52.dp)
                            .alpha(if (fiftyFiftyUsed || revealAnswer) 0.45f else 1f)
                            .clip(FullRoundedShape)
                            .clickable(enabled = !fiftyFiftyUsed && !revealAnswer) {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                fiftyFiftyUsed = true
                                eliminatedOptions = currentQuestion.options
                                    .filter { it != currentQuestion.correctScore }
                                    .shuffled()
                                    .take(2)
                                    .toSet()
                            },
                        shape = FullRoundedShape,
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = "50/50",
                                tint = Secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "50/50",
                                style = MaterialTheme.typography.labelLarge,
                                color = OnSurface
                            )
                        }
                    }

                    Button(
                        onClick = { advanceOrFinish() },
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Text(
                            text = when {
                                revealAnswer && currentIndex + 1 == totalQuestions -> "Finish"
                                revealAnswer -> "Next"
                                else -> "Skip"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }

        FloatingXpBurst(
            triggerKey = xpBurstKey,
            xpText = "+$xpPerQuestion XP",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 64.dp)
        )
    }
}
