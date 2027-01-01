package com.stepan.stepball.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocationOn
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stepan.stepball.R
import com.stepan.stepball.data.generateStadiumRound
import androidx.compose.ui.graphics.graphicsLayer
import com.stepan.stepball.ui.components.FloatingXpBurst
import com.stepan.stepball.ui.components.QuizComboStreakBadge
import com.stepan.stepball.ui.components.ReportProblemButton
import com.stepan.stepball.ui.components.rememberWrongAnswerShakeOffset
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val STADIUM_TIME_SECONDS = 20

@Composable
fun GuessTheStadiumScreen(
    difficultyLabel: String = "Medium",
    xpReward: Int = 100,
    onFinish: (correctAnswers: Int, totalQuestions: Int, xpEarned: Int) -> Unit,
    onCloseClick: () -> Unit,
    roundSeed: Long? = null,
    onProgressUpdate: ((answered: Int, correct: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val roundQuestions = remember(roundSeed) {
        generateStadiumRound(
            count = 10,
            random = roundSeed?.let { Random(it) } ?: Random(System.nanoTime())
        )
    }
    val hapticFeedback = LocalHapticFeedback.current

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var comboStreak by remember { mutableIntStateOf(0) }
    var xpBurstKey by remember { mutableIntStateOf(0) }
    var wrongShakeKey by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var timeLeft by remember { mutableIntStateOf(STADIUM_TIME_SECONDS) }
    val shakeOffset = rememberWrongAnswerShakeOffset(wrongShakeKey)

    var fiftyFiftyUsed by remember { mutableStateOf(false) }
    var eliminatedOptions by remember { mutableStateOf<Set<String>>(emptySet()) }

    val currentQuestion = roundQuestions[currentIndex]
    val totalQuestions = roundQuestions.size
    val xpPerQuestion = (xpReward / totalQuestions.coerceAtLeast(1)).coerceAtLeast(1)

    fun advanceOrFinish() {
        if (currentIndex + 1 < totalQuestions) {
            currentIndex += 1
            selectedOption = null
            eliminatedOptions = emptySet()
            timeLeft = STADIUM_TIME_SECONDS
        } else {
            val totalXp = if (correctCount == totalQuestions) xpReward else correctCount * xpPerQuestion
            onFinish(correctCount, totalQuestions, totalXp)
        }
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
            .background(Color(0xFFFFF8F6))
    ) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .then(if (roundSeed == null) Modifier.statusBarsPadding() else Modifier)
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.GutterLg, vertical = AppSpacing.GutterMd)
    ) {
        // 1. Top Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onCloseClick),
                shape = CircleShape,
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = OnSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Guess The Stadium",
                    style = MaterialTheme.typography.labelMedium,
                    color = OnSurfaceVariant
                )
                Text(
                    text = "Q${currentIndex + 1} / $totalQuestions",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReportProblemButton(
                    modeId = "stadium",
                    modeTitle = "Guess The Stadium",
                    questionSummary = "Q${currentIndex + 1} (ID: ${currentQuestion.id}): ${currentQuestion.league} · ${currentQuestion.nickname}"
                )
                Surface(
                    shape = FullRoundedShape,
                    color = Secondary95,
                    border = BorderStroke(1.dp, Secondary.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = Secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "${timeLeft}s",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = Secondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(AppSpacing.GutterMd))

        // 2. Progress Bar
        LinearProgressIndicator(
            progress = { (currentIndex + 1f) / totalQuestions.toFloat() },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(FullRoundedShape),
            color = Tertiary,
            trackColor = OutlineVariant.copy(alpha = 0.5f),
            strokeCap = StrokeCap.Round
        )

        if (comboStreak >= 2) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AppSpacing.GutterSm),
                contentAlignment = Alignment.Center
            ) {
                QuizComboStreakBadge(combo = comboStreak)
            }
        }

        val listState = rememberLazyListState()
        LaunchedEffect(currentIndex) {
            listState.scrollToItem(0)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = AppSpacing.GutterMd, bottom = AppSpacing.Section),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
        ) {
            item {
                // 3. Question Card with 2x2 Facts Grid
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceContainerLowest,
            border = BorderStroke(1.dp, OutlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.GutterLg)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .background(Color(0xFFC8FFC8))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = difficultyLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurface
                        )
                    }

                    Text(
                        text = "+$xpPerQuestion XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Tertiary
                    )
                }

                Spacer(modifier = Modifier.height(AppSpacing.GutterMd))

                Text(
                    text = "Which stadium\nmatches these facts?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )

                Spacer(modifier = Modifier.height(AppSpacing.GutterMd))

                // 2x2 Facts Grid (scrolls smoothly with outer LazyColumn)
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StadiumFactTile(
                            label = "League",
                            value = currentQuestion.league,
                            icon = Icons.Rounded.LocationOn,
                            iconTint = Primary,
                            backgroundColor = Color(0xFFFAF2F0),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        StadiumFactTile(
                            label = "Capacity",
                            value = currentQuestion.capacity,
                            icon = Icons.Rounded.Groups,
                            iconTint = Tertiary,
                            backgroundColor = Color(0xFFFAF2F0),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StadiumFactTile(
                            label = "Opened",
                            value = currentQuestion.opened,
                            icon = Icons.Rounded.CalendarToday,
                            iconTint = Secondary,
                            backgroundColor = Color(0xFFFAF2F0),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                        StadiumFactTile(
                            label = "Nickname",
                            value = currentQuestion.nickname,
                            iconRes = R.drawable.ic_stadium,
                            iconTint = Secondary,
                            backgroundColor = Secondary95,
                            borderColor = Secondary.copy(alpha = 0.25f),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                }
            }
        }
            }

            item {
        // 4. Answer Options (A, B, C, D)
        val letters = listOf("A", "B", "C", "D")
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer { translationX = shakeOffset },
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            currentQuestion.options.forEachIndexed { index, option ->
                val isEliminated = option in eliminatedOptions
                val isSelected = selectedOption == option
                val isCorrect = option == currentQuestion.correctStadium
                val revealAnswer = selectedOption != null

                val bgColor by animateColorAsState(
                    targetValue = when {
                        revealAnswer && isCorrect -> Color(0xFFE6F4EA)
                        revealAnswer && isSelected && !isCorrect -> Primary95
                        else -> SurfaceContainerLowest
                    },
                    label = "stadium_option_bg"
                )
                val borderColor by animateColorAsState(
                    targetValue = when {
                        revealAnswer && isCorrect -> Tertiary
                        revealAnswer && isSelected && !isCorrect -> Primary
                        else -> OutlineVariant
                    },
                    label = "stadium_option_border"
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .alpha(if (isEliminated) 0.35f else 1f)
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(
                            enabled = selectedOption == null && !isEliminated
                        ) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            selectedOption = option
                            if (option == currentQuestion.correctStadium) {
                                correctCount += 1
                                comboStreak += 1
                                xpBurstKey += 1
                            } else {
                                comboStreak = 0
                                wrongShakeKey += 1
                            }
                        },
                    shape = RoundedCornerShape(20.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, borderColor)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF5ECEA)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = letters.getOrElse(index) { "" },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Text(
                            text = option,
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface
                        )
                    }
                }
            }
        }
            }

            item {
        // 5. Bottom Controls (50/50 | Skip Question)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AppSpacing.GutterMd),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .height(52.dp)
                    .alpha(if (fiftyFiftyUsed) 0.45f else 1f)
                    .clip(FullRoundedShape)
                    .clickable(enabled = !fiftyFiftyUsed && selectedOption == null) {
                        fiftyFiftyUsed = true
                        eliminatedOptions = currentQuestion.options
                            .filter { it != currentQuestion.correctStadium }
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
                        fontWeight = FontWeight.SemiBold,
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
                    text = if (selectedOption != null) "Next" else "Skip Question",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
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
                .padding(top = 84.dp)
        )
    }
}

@Composable
private fun StadiumFactTile(
    label: String,
    value: String,
    iconTint: Color,
    backgroundColor: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    iconRes: Int? = null,
    borderColor: Color = OutlineVariant.copy(alpha = 0.6f)
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                } else if (iconRes != null) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = iconTint,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )
        }
    }
}