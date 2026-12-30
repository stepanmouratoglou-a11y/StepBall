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
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stepan.stepball.data.generatePlayerRound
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

private const val PLAYER_TIME_SECONDS = 20

@Composable
fun GuessThePlayerScreen(
    difficultyLabel: String = "Easy",
    xpReward: Int = 50,
    onFinish: (correctAnswers: Int, totalQuestions: Int, xpEarned: Int) -> Unit,
    onCloseClick: () -> Unit,
    roundSeed: Long? = null,
    onProgressUpdate: ((answered: Int, correct: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val roundQuestions = remember(roundSeed) {
        generatePlayerRound(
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
    var totalXpEarned by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var timeLeft by remember { mutableIntStateOf(PLAYER_TIME_SECONDS) }
    val shakeOffset = rememberWrongAnswerShakeOffset(wrongShakeKey)

    var trophiesUnlocked by remember { mutableStateOf(false) }
    var ageUnlocked by remember { mutableStateOf(false) }

    val currentQuestion = roundQuestions[currentIndex]
    val totalQuestions = roundQuestions.size

    val baseXpPerQuestion = (xpReward / totalQuestions.coerceAtLeast(1)).coerceAtLeast(1)
    val clueXpPenalty = (baseXpPerQuestion / 5).coerceAtLeast(1)
    val cluesShown = 3 + (if (trophiesUnlocked) 1 else 0) + (if (ageUnlocked) 1 else 0)
    val currentQuestionXp = (baseXpPerQuestion - (cluesShown - 3) * clueXpPenalty).coerceAtLeast(1)
    val hasLockedClues = !trophiesUnlocked || !ageUnlocked

    fun unlockNextClue() {
        when {
            !trophiesUnlocked -> trophiesUnlocked = true
            !ageUnlocked -> ageUnlocked = true
        }
    }

    fun advanceOrFinish() {
        if (currentIndex + 1 < totalQuestions) {
            currentIndex += 1
            selectedOption = null
            trophiesUnlocked = false
            ageUnlocked = false
            timeLeft = PLAYER_TIME_SECONDS
        } else {
            onFinish(correctCount, totalQuestions, totalXpEarned)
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
                    text = "Guess The Player",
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
                    modeId = "player",
                    modeTitle = "Guess The Player",
                    questionSummary = "Q${currentIndex + 1} (ID: ${currentQuestion.id}): ${currentQuestion.nationality} · ${currentQuestion.position} · ${currentQuestion.league}"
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
                // 3. Question Card with Clues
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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .background(Secondary95)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = difficultyLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Secondary
                            )
                        }

                        Text(
                            text = "$cluesShown/5 clues",
                            style = MaterialTheme.typography.labelMedium,
                            color = OnSurfaceVariant
                        )
                    }

                    Text(
                        text = "+$currentQuestionXp XP",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Tertiary
                    )
                }

                Spacer(modifier = Modifier.height(AppSpacing.GutterMd))

                Text(
                    text = "Who is this footballer?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )

                Spacer(modifier = Modifier.height(AppSpacing.GutterMd))

                // Row 1: Nationality & Position
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PlayerClueTile(
                        label = "Nationality",
                        value = currentQuestion.nationality,
                        icon = Icons.Rounded.Flag,
                        iconTint = Primary,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    PlayerClueTile(
                        label = "Position",
                        value = currentQuestion.position,
                        icon = Icons.Rounded.SportsSoccer,
                        iconTint = Tertiary,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Row 2: Full-width League strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Color(0xFFFAF2F0),
                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "League",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                        Text(
                            text = currentQuestion.league,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Row 3: Locked Bonus Clues (Trophies & Age)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LockableClueTile(
                        label = "Trophies",
                        value = currentQuestion.trophies,
                        unlocked = trophiesUnlocked,
                        clueXpPenalty = clueXpPenalty,
                        unlockedIcon = Icons.Rounded.WorkspacePremium,
                        onUnlockClick = { if (selectedOption == null) trophiesUnlocked = true },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                    LockableClueTile(
                        label = "Age",
                        value = currentQuestion.age,
                        unlocked = ageUnlocked,
                        clueXpPenalty = clueXpPenalty,
                        unlockedIcon = Icons.Rounded.Cake,
                        onUnlockClick = { if (selectedOption == null) ageUnlocked = true },
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                    )
                }
            }
        }
            }

            item {
        // 4. Answer Options (A, B, C, D)
        val letters = listOf("A", "B", "C", "D")
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            currentQuestion.options.forEachIndexed { index, option ->
                val isSelected = selectedOption == option
                val isCorrect = option == currentQuestion.correctPlayer
                val revealAnswer = selectedOption != null

                val bgColor by animateColorAsState(
                    targetValue = when {
                        revealAnswer && isCorrect -> Color(0xFFE6F4EA)
                        revealAnswer && isSelected && !isCorrect -> Primary95
                        else -> SurfaceContainerLowest
                    },
                    label = "player_option_bg"
                )
                val borderColor by animateColorAsState(
                    targetValue = when {
                        revealAnswer && isCorrect -> Tertiary
                        revealAnswer && isSelected && !isCorrect -> Primary
                        else -> OutlineVariant
                    },
                    label = "player_option_border"
                )

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .clickable(enabled = selectedOption == null) {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            selectedOption = option
                            if (option == currentQuestion.correctPlayer) {
                                correctCount += 1
                                totalXpEarned += currentQuestionXp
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
                            .graphicsLayer { translationX = if (isSelected && !isCorrect) shakeOffset else 0f }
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
        // 5. Bottom Controls (Clue | Skip Question)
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
                    .alpha(if (hasLockedClues) 1f else 0.45f)
                    .clip(FullRoundedShape)
                    .clickable(enabled = hasLockedClues && selectedOption == null) {
                        unlockNextClue()
                    },
                shape = FullRoundedShape,
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lightbulb,
                        contentDescription = "Unlock clue",
                        tint = Secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Clue",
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
            xpText = "+$currentQuestionXp XP",
            modifier = Modifier
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 84.dp)
        )
    }
}

@Composable
private fun PlayerClueTile(
    label: String,
    value: String,
    icon: ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFAF2F0),
        border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.6f))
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
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(16.dp)
                )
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

@Composable
private fun LockableClueTile(
    label: String,
    value: String,
    unlocked: Boolean,
    clueXpPenalty: Int,
    unlockedIcon: ImageVector,
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = !unlocked, onClick = onUnlockClick),
        shape = RoundedCornerShape(16.dp),
        color = if (unlocked) Color(0xFFFAF2F0) else Secondary95,
        border = BorderStroke(
            width = 1.dp,
            color = if (unlocked) OutlineVariant.copy(alpha = 0.6f) else Secondary.copy(alpha = 0.25f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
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
                    if (unlocked) {
                        Icon(
                            imageVector = unlockedIcon,
                            contentDescription = null,
                            tint = Secondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (unlocked) FontWeight.Normal else FontWeight.SemiBold,
                        color = if (unlocked) OnSurfaceVariant else OnSurface
                    )
                }

                if (!unlocked) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = Secondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            if (unlocked) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            } else {
                Text(
                    text = "Tap (-$clueXpPenalty XP)",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant
                )
            }
        }
    }
}