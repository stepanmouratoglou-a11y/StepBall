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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PersonSearch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.data.generateImpostorRound
import com.stepan.stepball.model.ImpostorCandidate
import com.stepan.stepball.model.ImpostorQuestion
import com.stepan.stepball.ui.components.ReportProblemButton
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
import com.stepan.stepball.ui.theme.SurfaceContainer
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlin.random.Random
import com.stepan.stepball.ui.theme.Surface as SurfaceBg

private const val IMPOSTOR_TIME_SECONDS = 180

@Composable
fun WhosTheImpostorScreen(
    difficultyLabel: String = "Hard",
    xpReward: Int = 150,
    onFinish: (correctAnswers: Int, totalQuestions: Int, xpEarned: Int) -> Unit,
    onCloseClick: () -> Unit,
    roundSeed: Long? = null,
    onProgressUpdate: ((answered: Int, correct: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val roundQuestions = remember(roundSeed) {
        generateImpostorRound(
            count = 10,
            random = roundSeed?.let { Random(it) } ?: Random(System.nanoTime())
        )
    }
    val hapticFeedback = LocalHapticFeedback.current

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedCandidate by remember { mutableStateOf<ImpostorCandidate?>(null) }
    var showRevealDialog by remember { mutableStateOf(false) }
    var clueRevealed by remember { mutableStateOf(false) }
    var timeLeft by remember { mutableIntStateOf(IMPOSTOR_TIME_SECONDS) }

    val currentQuestion = roundQuestions[currentIndex]
    val totalQuestions = roundQuestions.size
    val xpPerQuestion = (xpReward / totalQuestions.coerceAtLeast(1)).coerceAtLeast(1)
    val revealAnswer = selectedCandidate != null

    fun advanceOrFinish() {
        showRevealDialog = false
        if (currentIndex + 1 < totalQuestions) {
            currentIndex += 1
            selectedCandidate = null
            clueRevealed = false
            timeLeft = IMPOSTOR_TIME_SECONDS
        } else {
            val totalXp = if (correctCount == totalQuestions) xpReward else correctCount * xpPerQuestion
            onFinish(correctCount, totalQuestions, totalXp)
        }
    }

    LaunchedEffect(currentIndex, selectedCandidate, correctCount) {
        val answered = currentIndex + if (selectedCandidate != null) 1 else 0
        onProgressUpdate?.invoke(answered, correctCount)
    }

    LaunchedEffect(currentIndex, selectedCandidate) {
        if (selectedCandidate != null) return@LaunchedEffect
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
                    text = "Who's the Impostor?",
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
                    modeId = "impostor",
                    modeTitle = "Who's the Impostor?",
                    questionSummary = "Q${currentIndex + 1} (${currentQuestion.groupId}): ${currentQuestion.candidates.joinToString(", ") { it.name }}"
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

        // 3. Scrollable Main Area (Prompt Card + 2x2 Candidate Grid + Actions)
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
            // Prompt Card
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
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                ) {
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

                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Primary95)
                            .border(1.dp, OutlineVariant, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PersonSearch,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Spot the impostor",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Three share a hidden connection. Tap the one who doesn't belong.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }

                    // Optional Clue Banner
                    AnimatedVisibility(visible = clueRevealed && !revealAnswer) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Secondary95,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Text(
                                text = "Clue: ${currentQuestion.clue}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Secondary10,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.GutterMd, vertical = AppSpacing.GutterSm)
                            )
                        }
                    }

                    // Inline Connection Reveal (visible if user dismissed dialog to inspect grid)
                    AnimatedVisibility(visible = revealAnswer) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            color = Tertiary95,
                            border = BorderStroke(1.dp, Tertiary)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.GutterMd, vertical = AppSpacing.GutterSm),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "Connection: ${currentQuestion.connectionTitle}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Tertiary10,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = currentQuestion.explanation,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Tertiary10,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            // 2x2 Grid of 4 Candidates
            val letters = listOf("A", "B", "C", "D")
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                currentQuestion.candidates.chunked(2).forEachIndexed { rowIndex, rowCandidates ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                    ) {
                        rowCandidates.forEachIndexed { colIndex, candidate ->
                            val idx = rowIndex * 2 + colIndex
                            val isSelected = selectedCandidate == candidate
                            val isCorrect = candidate.isImpostor

                            val bgColor by animateColorAsState(
                                targetValue = when {
                                    revealAnswer && isCorrect -> Tertiary95
                                    revealAnswer && isSelected && !isCorrect -> ErrorContainer
                                    else -> SurfaceContainerLowest
                                },
                                label = "impostor_card_bg"
                            )
                            val borderColor by animateColorAsState(
                                targetValue = when {
                                    revealAnswer && isCorrect -> Tertiary
                                    revealAnswer && isSelected && !isCorrect -> Error
                                    else -> OutlineVariant
                                },
                                label = "impostor_card_border"
                            )

                            val avatarColors = when (idx % 3) {
                                0 -> Primary95 to Primary10
                                1 -> Secondary95 to Secondary10
                                else -> Tertiary95 to Tertiary10
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(22.dp))
                                    .clickable(enabled = !revealAnswer) {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        selectedCandidate = candidate
                                        if (candidate.isImpostor) {
                                            correctCount += 1
                                        }
                                        showRevealDialog = true
                                    },
                                shape = RoundedCornerShape(22.dp),
                                color = bgColor,
                                border = BorderStroke(1.dp, borderColor)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(AppSpacing.GutterLg),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(CircleShape)
                                                .background(SurfaceContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = letters.getOrElse(idx) { "" },
                                                style = MonoSmall,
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
                                                contentDescription = if (isCorrect) "Impostor" else "Wrong",
                                                tint = if (isCorrect) Tertiary else Error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(AppSpacing.GutterSm))

                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(avatarColors.first)
                                            .border(1.dp, OutlineVariant, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = candidate.initials,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = avatarColors.second
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(AppSpacing.GutterSm))

                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = candidate.shortName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = OnSurface,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = candidate.subtitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurfaceVariant,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
            }

            item {
        // 4. Bottom Action Row (Clue | Skip Question / Next)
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
                    .alpha(if (clueRevealed || revealAnswer) 0.45f else 1f)
                    .clip(FullRoundedShape)
                    .clickable(enabled = !clueRevealed && !revealAnswer) {
                        clueRevealed = true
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
                        contentDescription = "Clue",
                        tint = Secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Clue",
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

    // Impostor Reveal Card Dialog (matches the Impostor Reveal Card demo)
    val picked = selectedCandidate
    if (showRevealDialog && picked != null) {
        ImpostorRevealDialog(
            question = currentQuestion,
            selectedCandidate = picked,
            xpEarnedForQuestion = if (picked.isImpostor) xpPerQuestion else 0,
            isLastQuestion = currentIndex + 1 >= totalQuestions,
            onDismiss = { showRevealDialog = false },
            onNextClick = { advanceOrFinish() }
        )
    }
}

@Composable
private fun ImpostorRevealDialog(
    question: ImpostorQuestion,
    selectedCandidate: ImpostorCandidate,
    xpEarnedForQuestion: Int,
    isLastQuestion: Boolean,
    onDismiss: () -> Unit,
    onNextClick: () -> Unit
) {
    val isCorrect = selectedCandidate.isImpostor
    val impostor = question.impostor

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.PageMargin),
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
                // 1. Outcome Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(if (isCorrect) Tertiary95 else ErrorContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isCorrect) {
                                    Icons.Rounded.CheckCircle
                                } else {
                                    Icons.Rounded.Cancel
                                },
                                contentDescription = null,
                                tint = if (isCorrect) Tertiary else Error,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = if (isCorrect) "Impostor spotted!" else "Not the impostor",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (isCorrect) Tertiary10 else OnErrorContainer
                            )
                            Text(
                                text = "Your pick: ${selectedCandidate.name}",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .background(if (isCorrect) Tertiary95 else ErrorContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "+$xpEarnedForQuestion XP",
                            style = MonoSmall,
                            color = if (isCorrect) Tertiary10 else OnErrorContainer
                        )
                    }
                }

                // 2. Actual Impostor Callout
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppSpacing.GutterMd),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Tertiary),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = impostor.initials,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = impostor.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = question.impostorTagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .background(Tertiary95)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Impostor",
                                style = MaterialTheme.typography.labelSmall,
                                color = Tertiary10
                            )
                        }
                    }
                }

                // 3. What Was the Catch
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = Secondary95,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppSpacing.GutterMd),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "What was the catch?",
                                style = MaterialTheme.typography.labelSmall,
                                color = Secondary10
                            )
                        }
                        Text(
                            text = question.connectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface
                        )
                        Text(
                            text = question.explanation,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }

                // 4. Connected Trio Summary (3 columns)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    question.connectedTrio.forEach { member ->
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(14.dp),
                            color = SurfaceContainerLow,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = member.shortName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = question.trioTag,
                                    style = MonoSmall,
                                    fontSize = 10.sp,
                                    lineHeight = 13.sp,
                                    color = Tertiary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 5. Next CTA
                Button(
                    onClick = onNextClick,
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text(
                        text = if (isLastQuestion) "Finish" else "Next",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
