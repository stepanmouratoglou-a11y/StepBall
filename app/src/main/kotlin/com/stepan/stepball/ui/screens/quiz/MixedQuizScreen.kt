package com.stepan.stepball.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.R
import com.stepan.stepball.data.MIXED_ROUND_SIZE
import com.stepan.stepball.data.MixedQuizItem
import com.stepan.stepball.data.generateMixedRound
import com.stepan.stepball.model.JerseyPattern
import com.stepan.stepball.model.JerseyStyle
import com.stepan.stepball.model.LineupPlayer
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
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.SplineSansMonoFont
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

private fun timeLimitFor(item: MixedQuizItem): Int = when (item) {
    is MixedQuizItem.MissingXi -> 60
    is MixedQuizItem.Impostor -> 90
    is MixedQuizItem.Career -> 30
    else -> 25
}

@Composable
fun MixedQuizScreen(
    difficultyLabel: String = "Hard",
    xpReward: Int = 150,
    onFinish: (correctAnswers: Int, totalQuestions: Int, xpEarned: Int) -> Unit,
    onCloseClick: () -> Unit,
    roundSeed: Long? = null,
    onProgressUpdate: ((answered: Int, correct: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val roundQuestions = remember(roundSeed) {
        generateMixedRound(
            count = MIXED_ROUND_SIZE,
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
    var selectedAnswer by remember { mutableStateOf<String?>(null) }
    var timeLeft by remember { mutableIntStateOf(timeLimitFor(roundQuestions.first())) }
    var clueUsed by remember { mutableStateOf(false) }
    var eliminatedOptions by remember { mutableStateOf<Set<String>>(emptySet()) }
    val shakeOffset = rememberWrongAnswerShakeOffset(wrongShakeKey)

    val currentItem = roundQuestions[currentIndex]
    val totalQuestions = roundQuestions.size
    val revealAnswer = selectedAnswer != null
    val xpPerQuestion = (xpReward / totalQuestions.coerceAtLeast(1)).coerceAtLeast(1)

    val correctAnswerText = remember(currentItem) {
        when (currentItem) {
            is MixedQuizItem.Player -> currentItem.question.correctPlayer
            is MixedQuizItem.Stadium -> currentItem.question.correctStadium
            is MixedQuizItem.Career -> currentItem.question.correctPlayer
            is MixedQuizItem.Number -> currentItem.question.correctNumber.toString()
            is MixedQuizItem.MissingXi -> currentItem.question.missingPlayerName
            is MixedQuizItem.Transfer -> currentItem.question.correctRange
            is MixedQuizItem.Impostor -> currentItem.question.impostor.name
        }
    }

    val optionsList = remember(currentItem) {
        when (currentItem) {
            is MixedQuizItem.Player -> currentItem.question.options
            is MixedQuizItem.Stadium -> currentItem.question.options
            is MixedQuizItem.Career -> currentItem.question.options
            is MixedQuizItem.Number -> currentItem.question.options.map { it.toString() }
            is MixedQuizItem.MissingXi -> currentItem.question.options
            is MixedQuizItem.Transfer -> currentItem.question.options
            is MixedQuizItem.Impostor -> currentItem.question.candidates.map { it.name }
        }
    }

    fun advanceOrFinish() {
        if (currentIndex + 1 < totalQuestions) {
            val nextIdx = currentIndex + 1
            currentIndex = nextIdx
            selectedAnswer = null
            clueUsed = false
            eliminatedOptions = emptySet()
            timeLeft = timeLimitFor(roundQuestions[nextIdx])
        } else {
            val totalXp = if (correctCount == totalQuestions) xpReward else correctCount * xpPerQuestion
            onFinish(correctCount, totalQuestions, totalXp)
        }
    }

    fun handleSelectOption(choice: String) {
        if (selectedAnswer != null) return
        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
        selectedAnswer = choice
        if (choice == correctAnswerText) {
            correctCount += 1
            comboStreak += 1
            xpBurstKey += 1
        } else {
            comboStreak = 0
            wrongShakeKey += 1
        }
    }

    LaunchedEffect(currentIndex) {
        listState.scrollToItem(0)
    }

    LaunchedEffect(currentIndex, selectedAnswer, correctCount) {
        val answered = currentIndex + if (selectedAnswer != null) 1 else 0
        onProgressUpdate?.invoke(answered, correctCount)
    }

    LaunchedEffect(currentIndex, selectedAnswer) {
        if (selectedAnswer != null) return@LaunchedEffect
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
        // Header: Close | Mode + Q X / 15 | Timer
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
                    text = "All-In Mixed",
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
                    modeId = "mixed",
                    modeTitle = "All-In Mixed (${currentItem.modeLabel})",
                    questionSummary = "Q${currentIndex + 1} [${currentItem.modeLabel}] (${currentItem.uniqueKey})"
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
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            // 1. Prompt Card (adapts cleanly to each of the 7 game modes)
            item {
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
                        // Top metadata badges: Sub-mode + Difficulty + XP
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
                                        text = currentItem.modeLabel,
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

                        when (currentItem) {
                            is MixedQuizItem.Player -> {
                                val q = currentItem.question
                                Text(
                                    text = "Guess the player from these clues",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                MixedInfoRow("Nationality", q.nationality)
                                MixedInfoRow("Position", q.position)
                                MixedInfoRow("League", q.league)
                                if (clueUsed || revealAnswer) {
                                    MixedInfoRow("Trophies", q.trophies, highlight = true)
                                    MixedInfoRow("Age", q.age, highlight = true)
                                }
                            }

                            is MixedQuizItem.Stadium -> {
                                val q = currentItem.question
                                Text(
                                    text = "Which iconic stadium is this?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                MixedInfoRow("League", q.league)
                                MixedInfoRow("Capacity", q.capacity)
                                MixedInfoRow("Opened", q.opened)
                                MixedInfoRow("Nickname", q.nickname, highlight = true)
                            }

                            is MixedQuizItem.Career -> {
                                val q = currentItem.question
                                val careerScrollState = rememberScrollState()
                                val consumeOuterScroll = remember {
                                    object : NestedScrollConnection {
                                        override fun onPostScroll(
                                            consumed: Offset,
                                            available: Offset,
                                            source: NestedScrollSource
                                        ): Offset = Offset(0f, available.y)

                                        override suspend fun onPostFling(
                                            consumed: Velocity,
                                            available: Velocity
                                        ): Velocity = Velocity(0f, available.y)
                                    }
                                }
                                LaunchedEffect(currentIndex) {
                                    careerScrollState.scrollTo(0)
                                }
                                Text(
                                    text = "Which player had this career path?",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 200.dp)
                                        .nestedScroll(consumeOuterScroll)
                                        .verticalScroll(careerScrollState),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    q.stops.forEachIndexed { idx, stop ->
                                        Surface(
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                            color = SurfaceContainerLow,
                                            border = BorderStroke(1.dp, OutlineVariant)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${idx + 1}. ${stop.club}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = OnSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text(
                                                    text = stop.years,
                                                    style = MonoSmall,
                                                    color = OnSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                                if (q.stops.size > 3) {
                                    Text(
                                        text = if (careerScrollState.canScrollForward) {
                                            "Scroll for more clubs (${q.stops.size} stops)"
                                        } else {
                                            "End of career timeline (${q.stops.size} stops)"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSurfaceVariant,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            is MixedQuizItem.Number -> {
                                val q = currentItem.question
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                                ) {
                                    Text(
                                        text = "What shirt number did ${q.playerShortName} wear?",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "${q.club} • ${q.season}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                    MixedJerseyGraphic(
                                        kit = q.jerseyStyle,
                                        numberText = if (revealAnswer) q.correctNumber.toString() else "?",
                                        width = 110.dp,
                                        height = 100.dp,
                                        fontSizeSp = 28f,
                                        isHiddenMissing = !revealAnswer,
                                        isRevealedMissing = revealAnswer
                                    )
                                }
                            }

                            is MixedQuizItem.MissingXi -> {
                                val q = currentItem.question
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = q.matchTitle,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnSurface,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "${q.competitionBadge} • ${q.subtitle}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    val isFiveRow = q.rows.size >= 5
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color(0xFF0A3A20))
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.pitch),
                                            contentDescription = "Football pitch",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.matchParentSize()
                                        )
                                        Box(
                                            modifier = Modifier
                                                .matchParentSize()
                                                .background(Color(0xFF00210C).copy(alpha = 0.24f))
                                        )
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 10.dp, horizontal = 4.dp),
                                            verticalArrangement = Arrangement.spacedBy(if (isFiveRow) 8.dp else 14.dp)
                                        ) {
                                            q.rows.forEachIndexed { rowIdx, rowPlayers ->
                                                val kit = if (rowIdx == 0) q.goalkeeperKit else q.outfieldKit
                                                val maxPillWidth = if (rowPlayers.size <= 2) 118.dp else if (rowPlayers.size == 3) 92.dp else 72.dp
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    rowPlayers.forEach { player: LineupPlayer ->
                                                        val hiddenMissing = player.isMissing && !revealAnswer
                                                        val revealedMissing = player.isMissing && revealAnswer
                                                        Column(
                                                            horizontalAlignment = Alignment.CenterHorizontally,
                                                            modifier = Modifier.widthIn(min = 48.dp, max = maxPillWidth)
                                                        ) {
                                                            MixedJerseyGraphic(
                                                                kit = kit,
                                                                numberText = if (hiddenMissing) "?" else player.number.toString(),
                                                                width = if (isFiveRow) 28.dp else 32.dp,
                                                                height = if (isFiveRow) 25.dp else 29.dp,
                                                                fontSizeSp = 9f,
                                                                isHiddenMissing = hiddenMissing,
                                                                isRevealedMissing = revealedMissing
                                                            )
                                                            Surface(
                                                                shape = RoundedCornerShape(5.dp),
                                                                color = when {
                                                                    hiddenMissing -> SecondaryContainer
                                                                    revealedMissing -> Tertiary
                                                                    else -> Color(0xFF00210C).copy(alpha = 0.84f)
                                                                },
                                                                modifier = Modifier.padding(top = 2.dp)
                                                            ) {
                                                                Text(
                                                                    text = if (hiddenMissing) "???" else player.shortName,
                                                                    fontSize = 9.5.sp,
                                                                    lineHeight = 12.sp,
                                                                    fontWeight = FontWeight.SemiBold,
                                                                    color = if (hiddenMissing) Secondary10 else Color.White,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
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

                            is MixedQuizItem.Transfer -> {
                                val q = currentItem.question
                                Text(
                                    text = "${q.playerName} (${q.windowLabel})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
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
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(q.fromClubCode, style = MonoMedium, color = Secondary10)
                                            Text(
                                                text = q.fromClub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = null,
                                                tint = Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Text(
                                                text = if (revealAnswer) q.confirmedFeeLabel else "€ ???",
                                                style = MonoSmall,
                                                color = if (revealAnswer) Tertiary else Primary
                                            )
                                        }
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(q.toClubCode, style = MonoMedium, color = Primary10)
                                            Text(
                                                text = q.toClub,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            is MixedQuizItem.Impostor -> {
                                val q = currentItem.question
                                Text(
                                    text = "Three share a hidden connection. Tap the impostor.",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                if (clueUsed && !revealAnswer) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = Secondary95,
                                        border = BorderStroke(1.dp, OutlineVariant)
                                    ) {
                                        Text(
                                            text = "Clue: ${q.clue}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Secondary10,
                                            modifier = Modifier.padding(AppSpacing.GutterSm)
                                        )
                                    }
                                }
                                if (revealAnswer) {
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = Tertiary95,
                                        border = BorderStroke(1.dp, Tertiary)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(AppSpacing.GutterSm),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Connection: ${q.connectionTitle}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Tertiary10
                                            )
                                            Text(
                                                text = q.explanation,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Tertiary10
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 2. Options (4 randomized choices in random order)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                    optionsList.forEachIndexed { idx, option ->
                        val isEliminated = option in eliminatedOptions && !revealAnswer
                        val isSelected = selectedAnswer == option
                        val isCorrect = option == correctAnswerText
                        val labelLetter = ('A' + idx).toString()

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

                        val subtitleText = if (currentItem is MixedQuizItem.Impostor) {
                            currentItem.question.candidates.find { it.name == option }?.subtitle
                        } else {
                            null
                        }

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { translationX = shakeOffset }
                                .alpha(if (isEliminated) 0.4f else 1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable(enabled = !revealAnswer && !isEliminated) {
                                    handleSelectOption(option)
                                },
                            shape = RoundedCornerShape(16.dp),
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
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when {
                                                    revealAnswer && isCorrect -> Tertiary
                                                    revealAnswer && isSelected && !isCorrect -> Error
                                                    else -> SurfaceContainer
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = labelLetter,
                                            style = MonoSmall,
                                            color = if (revealAnswer && (isCorrect || isSelected)) Color.White else OnSurfaceVariant
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = OnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (!subtitleText.isNullOrBlank()) {
                                            Text(
                                                text = subtitleText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }

                                if (revealAnswer && (isCorrect || isSelected)) {
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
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

            // 3. Bottom Action Row (Clue / 50-50 | Next / Skip)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.GutterSm),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val usesClueLabel = currentItem is MixedQuizItem.Player || currentItem is MixedQuizItem.Impostor
                    Surface(
                        modifier = Modifier
                            .height(52.dp)
                            .alpha(if (clueUsed || revealAnswer) 0.45f else 1f)
                            .clip(FullRoundedShape)
                            .clickable(enabled = !clueUsed && !revealAnswer) {
                                clueUsed = true
                                if (!usesClueLabel) {
                                    eliminatedOptions = optionsList
                                        .filter { it != correctAnswerText }
                                        .shuffled()
                                        .take(2)
                                        .toSet()
                                }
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
                                contentDescription = if (usesClueLabel) "Clue" else "50/50",
                                tint = Secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (usesClueLabel) "Clue" else "50/50",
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

@Composable
private fun MixedInfoRow(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (highlight) Secondary95 else SurfaceContainerLow,
        border = BorderStroke(1.dp, OutlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (highlight) Secondary10 else OnSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = OnSurface
            )
        }
    }
}

@Composable
private fun MixedJerseyGraphic(
    kit: JerseyStyle,
    numberText: String,
    width: Dp,
    height: Dp,
    fontSizeSp: Float,
    isHiddenMissing: Boolean,
    isRevealedMissing: Boolean
) {
    val primaryColor = Color(kit.primaryColor)
    val secondaryColor = Color(kit.secondaryColor)
    val textColor = Color(kit.textColor)
    val needsBackdrop = !isHiddenMissing && !isRevealedMissing &&
        kit.pattern in setOf(
            JerseyPattern.VERTICAL_STRIPES,
            JerseyPattern.HORIZONTAL_HOOPS,
            JerseyPattern.HALVED
        )

    Box(
        modifier = Modifier.size(width = width, height = height),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 40f
            val sy = size.height / 36f
            val jerseyPath = Path().apply {
                moveTo(12f * sx, 2f * sy)
                lineTo(3f * sx, 9f * sy)
                lineTo(7f * sx, 17f * sy)
                lineTo(11f * sx, 15f * sy)
                lineTo(11f * sx, 34f * sy)
                lineTo(29f * sx, 34f * sy)
                lineTo(29f * sx, 15f * sy)
                lineTo(33f * sx, 17f * sy)
                lineTo(37f * sx, 9f * sy)
                lineTo(28f * sx, 2f * sy)
                lineTo(24f * sx, 5f * sy)
                cubicTo(21f * sx, 7f * sy, 19f * sx, 7f * sy, 16f * sx, 5f * sy)
                close()
            }

            if (isHiddenMissing) {
                drawPath(path = jerseyPath, color = SecondaryContainer)
                drawPath(
                    path = jerseyPath,
                    color = OnSurface,
                    style = Stroke(
                        width = 1.8f * sx,
                        join = StrokeJoin.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5f * sx, 3f * sx), 0f)
                    )
                )
            } else if (isRevealedMissing) {
                drawPath(path = jerseyPath, color = Tertiary)
                drawPath(
                    path = jerseyPath,
                    color = Color.White,
                    style = Stroke(width = 1.5f * sx, join = StrokeJoin.Round)
                )
            } else {
                clipPath(jerseyPath) {
                    drawRect(color = primaryColor)
                    when (kit.pattern) {
                        JerseyPattern.SOLID -> Unit
                        JerseyPattern.VERTICAL_STRIPES -> {
                            val stripeW = size.width / 7f
                            var x = stripeW
                            while (x < size.width) {
                                drawRect(
                                    color = secondaryColor,
                                    topLeft = Offset(x, 0f),
                                    size = Size(stripeW, size.height)
                                )
                                x += stripeW * 2f
                            }
                        }
                        JerseyPattern.HORIZONTAL_HOOPS -> {
                            val hoopH = size.height / 6f
                            var y = hoopH
                            while (y < size.height) {
                                drawRect(
                                    color = secondaryColor,
                                    topLeft = Offset(0f, y),
                                    size = Size(size.width, hoopH)
                                )
                                y += hoopH * 2f
                            }
                        }
                        JerseyPattern.CENTER_STRIPE -> {
                            drawRect(
                                color = secondaryColor,
                                topLeft = Offset(16f * sx, 0f),
                                size = Size(8f * sx, size.height)
                            )
                        }
                        JerseyPattern.DIAGONAL_SASH -> {
                            val sash = Path().apply {
                                moveTo(8f * sx, 0f)
                                lineTo(15f * sx, 0f)
                                lineTo(34f * sx, 36f * sy)
                                lineTo(27f * sx, 36f * sy)
                                close()
                            }
                            drawPath(path = sash, color = secondaryColor)
                        }
                        JerseyPattern.RAGLAN_SLEEVES -> {
                            drawRect(
                                color = secondaryColor,
                                topLeft = Offset(0f, 0f),
                                size = Size(11f * sx, size.height)
                            )
                            drawRect(
                                color = secondaryColor,
                                topLeft = Offset(29f * sx, 0f),
                                size = Size(11f * sx, size.height)
                            )
                        }
                        JerseyPattern.HALVED -> {
                            drawRect(
                                color = secondaryColor,
                                topLeft = Offset(size.width / 2f, 0f),
                                size = Size(size.width / 2f, size.height)
                            )
                        }
                    }
                }
                val outlineColor = if (kit.primaryColor == 0xFFF7F7F7L) {
                    Color(kit.trimColor)
                } else {
                    Color.White.copy(alpha = 0.85f)
                }
                drawPath(
                    path = jerseyPath,
                    color = outlineColor,
                    style = Stroke(width = 1.4f * sx, join = StrokeJoin.Round)
                )
            }
        }

        Box(
            modifier = Modifier
                .padding(top = 3.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(if (needsBackdrop) Color.Black.copy(alpha = 0.45f) else Color.Transparent)
                .padding(horizontal = 3.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = numberText,
                fontFamily = if (isHiddenMissing) OutfitFont else SplineSansMonoFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = fontSizeSp.sp,
                color = when {
                    isHiddenMissing -> Secondary10
                    isRevealedMissing -> Color.White
                    needsBackdrop -> Color.White
                    else -> textColor
                }
            )
        }
    }
}
