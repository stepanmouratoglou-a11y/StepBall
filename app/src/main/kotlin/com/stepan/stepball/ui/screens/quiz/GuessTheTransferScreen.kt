package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Payments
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stepan.stepball.data.generateTransferRound
import com.stepan.stepball.ui.components.ReportProblemButton
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.Surface as SurfaceBg
import com.stepan.stepball.ui.theme.SurfaceContainer
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val TRANSFER_TIME_SECONDS = 20

@Composable
fun GuessTheTransferScreen(
    difficultyLabel: String = "Medium",
    xpReward: Int = 100,
    onFinish: (correctAnswers: Int, totalQuestions: Int, xpEarned: Int) -> Unit,
    onCloseClick: () -> Unit,
    roundSeed: Long? = null,
    onProgressUpdate: ((answered: Int, correct: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val roundQuestions = remember(roundSeed) {
        generateTransferRound(
            count = 10,
            random = roundSeed?.let { Random(it) } ?: Random(System.nanoTime())
        )
    }
    val hapticFeedback = LocalHapticFeedback.current

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var timeLeft by remember { mutableIntStateOf(TRANSFER_TIME_SECONDS) }

    var fiftyFiftyUsed by remember { mutableStateOf(false) }
    var eliminatedOptions by remember { mutableStateOf<Set<String>>(emptySet()) }

    val currentQuestion = roundQuestions[currentIndex]
    val totalQuestions = roundQuestions.size
    val xpPerQuestion = (xpReward / totalQuestions.coerceAtLeast(1)).coerceAtLeast(1)
    val revealAnswer = selectedOption != null

    fun advanceOrFinish() {
        if (currentIndex + 1 < totalQuestions) {
            currentIndex += 1
            selectedOption = null
            eliminatedOptions = emptySet()
            timeLeft = TRANSFER_TIME_SECONDS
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

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .then(if (roundSeed == null) Modifier.statusBarsPadding() else Modifier)
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd)
    ) {
        // 1. Top Header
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
                    text = "Transfer Fee",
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
                    modeId = "transfer",
                    modeTitle = "Guess the Transfer Fee",
                    questionSummary = "Q${currentIndex + 1} (ID: ${currentQuestion.id}): ${currentQuestion.playerName} (${currentQuestion.fromClub} → ${currentQuestion.toClub}, ${currentQuestion.year})"
                )
                Surface(
                    shape = FullRoundedShape,
                    color = Secondary95,
                    border = BorderStroke(1.dp, OutlineVariant)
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
                            style = MonoSmall,
                            color = Secondary10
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
                .height(8.dp)
                .clip(FullRoundedShape),
            color = Tertiary,
            trackColor = SurfaceContainerHigh,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )

        val listState = rememberLazyListState()
        LaunchedEffect(currentIndex) {
            listState.scrollToItem(0)
        }

        // 3. Scrollable Main Body (Transfer Prompt Card + 4 Fee Range Choices + Actions)
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = AppSpacing.GutterMd, bottom = AppSpacing.Section),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
        ) {
            item {
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)) {
            // Transfer Prompt Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.GutterXl),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
                ) {
                    // Badge + XP row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .background(Primary95)
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = difficultyLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = Primary10
                            )
                        }

                        Text(
                            text = "+$xpPerQuestion XP",
                            style = MonoSmall,
                            color = Tertiary
                        )
                    }

                    // Player Identity (Initials Crest, no face)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                    ) {
                        Surface(
                            modifier = Modifier.size(56.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = Primary,
                            border = BorderStroke(1.dp, Primary10)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = currentQuestion.playerInitials,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                            }
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = currentQuestion.playerName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${currentQuestion.position} • ${currentQuestion.windowLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }

                    // From Club -> To Club Route Box
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AppSpacing.GutterMd),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // From Club
                            Column(
                                modifier = Modifier.weight(2f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Secondary95)
                                        .border(1.dp, OutlineVariant, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = currentQuestion.fromClubCode,
                                        style = MonoSmall,
                                        color = Secondary10
                                    )
                                }
                                Text(
                                    text = currentQuestion.fromClub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Arrow + Year pill
                            Column(
                                modifier = Modifier.weight(1.2f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Transferred to",
                                    tint = Primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Surface(
                                    shape = FullRoundedShape,
                                    color = SurfaceContainerLowest,
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Text(
                                        text = currentQuestion.year,
                                        style = MonoSmall,
                                        color = OnSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            // To Club
                            Column(
                                modifier = Modifier.weight(2f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(Primary95)
                                        .border(1.dp, OutlineVariant, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = currentQuestion.toClubCode,
                                        style = MonoSmall,
                                        color = Primary10
                                    )
                                }
                                Text(
                                    text = currentQuestion.toClub,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Exact Fee Reveal Pill (shown after answering)
                    AnimatedVisibility(visible = revealAnswer) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Tertiary95,
                            border = BorderStroke(1.dp, Tertiary)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.GutterMd, vertical = AppSpacing.GutterSm),
                                horizontalArrangement = Arrangement.spacedBy(
                                    AppSpacing.GutterSm,
                                    Alignment.CenterHorizontally
                                ),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Payments,
                                    contentDescription = null,
                                    tint = Tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Confirmed fee: ${currentQuestion.confirmedFeeLabel}",
                                    style = MonoMedium,
                                    color = Tertiary10
                                )
                            }
                        }
                    }

                    Text(
                        text = "What was the initial transfer fee?",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 4 Fee Range Choices (A, B, C, D)
            val letters = listOf("A", "B", "C", "D")
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                currentQuestion.options.forEachIndexed { index, rangeOption ->
                    val isEliminated = rangeOption in eliminatedOptions
                    val isSelected = selectedOption == rangeOption
                    val isCorrect = rangeOption == currentQuestion.correctRange

                    val bgColor by animateColorAsState(
                        targetValue = when {
                            revealAnswer && isCorrect -> Tertiary95
                            revealAnswer && isSelected && !isCorrect -> ErrorContainer
                            else -> SurfaceContainerLowest
                        },
                        label = "transfer_option_bg"
                    )
                    val borderColor by animateColorAsState(
                        targetValue = when {
                            revealAnswer && isCorrect -> Tertiary
                            revealAnswer && isSelected && !isCorrect -> Error
                            else -> OutlineVariant
                        },
                        label = "transfer_option_border"
                    )

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (isEliminated) 0.4f else 1f)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(enabled = !revealAnswer && !isEliminated) {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                selectedOption = rangeOption
                                if (rangeOption == currentQuestion.correctRange) {
                                    correctCount += 1
                                }
                            },
                        shape = RoundedCornerShape(18.dp),
                        color = bgColor,
                        border = BorderStroke(1.dp, borderColor)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = AppSpacing.GutterLg,
                                    vertical = AppSpacing.GutterMd
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(SurfaceContainer),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = letters.getOrElse(index) { "" },
                                        style = MonoSmall,
                                        color = OnSurface
                                    )
                                }

                                Text(
                                    text = rangeOption,
                                    style = MonoMedium,
                                    color = OnSurface
                                )
                            }

                            if (revealAnswer && (isCorrect || isSelected)) {
                                Icon(
                                    imageVector = if (isCorrect) {
                                        Icons.Rounded.CheckCircle
                                    } else {
                                        Icons.Rounded.Cancel
                                    },
                                    contentDescription = if (isCorrect) "Correct" else "Wrong",
                                    tint = if (isCorrect) Tertiary else Error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }
            }
            }

            item {
        // 4. Bottom Action Row (50/50 | Skip Question / Next)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AppSpacing.GutterMd),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .height(52.dp)
                    .alpha(if (fiftyFiftyUsed || revealAnswer) 0.45f else 1f)
                    .clip(FullRoundedShape)
                    .clickable(enabled = !fiftyFiftyUsed && !revealAnswer) {
                        fiftyFiftyUsed = true
                        eliminatedOptions = currentQuestion.options
                            .filter { it != currentQuestion.correctRange }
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
                    text = if (revealAnswer) "Next" else "Skip Question",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
            }
        }
    }
}
