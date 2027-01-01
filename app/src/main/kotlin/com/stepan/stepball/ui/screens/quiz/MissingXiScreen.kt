package com.stepan.stepball.ui.screens

import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.R
import com.stepan.stepball.data.generateMissingXiRound
import com.stepan.stepball.model.JerseyPattern
import com.stepan.stepball.model.JerseyStyle
import com.stepan.stepball.model.LineupPlayer
import com.stepan.stepball.ui.components.ReportProblemButton
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.SplineSansMonoFont
import com.stepan.stepball.ui.theme.Surface as SurfaceBg
import com.stepan.stepball.ui.theme.SurfaceContainer
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlin.random.Random

private const val MISSING_XI_TIME_SECONDS = 60

@Composable
fun MissingXiScreen(
    difficultyLabel: String = "Hard",
    xpReward: Int = 150,
    onFinish: (correctAnswers: Int, totalQuestions: Int, xpEarned: Int) -> Unit,
    onCloseClick: () -> Unit,
    roundSeed: Long? = null,
    onProgressUpdate: ((answered: Int, correct: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val roundQuestions = remember(roundSeed) {
        generateMissingXiRound(
            count = 10,
            random = roundSeed?.let { Random(it) } ?: Random(System.nanoTime())
        )
    }
    val hapticFeedback = LocalHapticFeedback.current

    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<String?>(null) }
    var timeLeft by remember { mutableIntStateOf(MISSING_XI_TIME_SECONDS) }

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
            timeLeft = MISSING_XI_TIME_SECONDS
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
                    text = "Missing XI",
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
                    modeId = "missing_xi",
                    modeTitle = "Missing Starting XI",
                    questionSummary = "Q${currentIndex + 1} (ID: ${currentQuestion.id}): ${currentQuestion.matchTitle} (${currentQuestion.competitionBadge})"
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

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(top = AppSpacing.GutterMd, bottom = AppSpacing.Section),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            item {
                // 3. Match Context & Tactical Pitch Card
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
                // Metadata row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .background(Secondary95)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = currentQuestion.competitionBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Secondary10
                        )
                    }

                    Text(
                        text = "+$xpPerQuestion XP",
                        style = MonoSmall,
                        color = Tertiary
                    )
                }

                // Match Title & Subtitle
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = currentQuestion.matchTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = currentQuestion.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // Half-Pitch Box with 11 Jerseys (auto-sizes height so 5-row striker formations never clip!)
                val isFiveRow = currentQuestion.rows.size >= 5
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(Tertiary10)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.pitch),
                        contentDescription = "Football pitch tactical view",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.matchParentSize()
                    )

                    // Subtle scrim for crisp jersey name legibility
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Tertiary10.copy(alpha = 0.24f))
                    )

                    // Formation rows (GK at top -> Forwards at bottom)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(if (isFiveRow) 9.dp else 14.dp)
                    ) {
                        currentQuestion.rows.forEachIndexed { rowIndex, rowPlayers ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                rowPlayers.forEach { player ->
                                    PitchPlayerSlot(
                                        player = player,
                                        kit = if (rowIndex == 0) {
                                            currentQuestion.goalkeeperKit
                                        } else {
                                            currentQuestion.outfieldKit
                                        },
                                        revealAnswer = revealAnswer,
                                        compact = isFiveRow,
                                        rowPlayerCount = rowPlayers.size
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
            }

            item {
        // 4. 2x2 Grid of 4 Answer Choices
        val letters = listOf("A", "B", "C", "D")
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
        ) {
            currentQuestion.options.chunked(2).forEachIndexed { rowIndex, rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                ) {
                    rowOptions.forEachIndexed { colIndex, option ->
                        val optionIndex = rowIndex * 2 + colIndex
                        val isEliminated = option in eliminatedOptions
                        val isSelected = selectedOption == option
                        val isCorrect = option == currentQuestion.missingPlayerName

                        val bgColor by animateColorAsState(
                            targetValue = when {
                                revealAnswer && isCorrect -> Tertiary95
                                revealAnswer && isSelected && !isCorrect -> ErrorContainer
                                else -> SurfaceContainerLowest
                            },
                            label = "xi_option_bg"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                revealAnswer && isCorrect -> Tertiary
                                revealAnswer && isSelected && !isCorrect -> Error
                                else -> OutlineVariant
                            },
                            label = "xi_option_border"
                        )

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .alpha(if (isEliminated) 0.4f else 1f)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable(enabled = !revealAnswer && !isEliminated) {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    selectedOption = option
                                    if (option == currentQuestion.missingPlayerName) {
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
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = letters.getOrElse(optionIndex) { "" },
                                            style = MonoSmall,
                                            color = OnSurface
                                        )
                                    }

                                    Text(
                                        text = option,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (revealAnswer && (isCorrect || isSelected)) {
                                    Icon(
                                        imageVector = if (isCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                                        contentDescription = if (isCorrect) "Correct" else "Wrong",
                                        tint = if (isCorrect) Tertiary else Error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
            }

            item {
        // 5. Bottom Action Row (50/50 | Skip Question / Next)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AppSpacing.GutterSm),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .height(50.dp)
                    .alpha(if (fiftyFiftyUsed || revealAnswer) 0.45f else 1f)
                    .clip(FullRoundedShape)
                    .clickable(enabled = !fiftyFiftyUsed && !revealAnswer) {
                        fiftyFiftyUsed = true
                        eliminatedOptions = currentQuestion.options
                            .filter { it != currentQuestion.missingPlayerName }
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
                    .height(50.dp)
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

@Composable
private fun PitchPlayerSlot(
    player: LineupPlayer,
    kit: JerseyStyle,
    revealAnswer: Boolean,
    compact: Boolean,
    rowPlayerCount: Int = 4
) {
    val isHiddenMissing = player.isMissing && !revealAnswer
    val isRevealedMissing = player.isMissing && revealAnswer

    val jerseyWidth = if (compact) 30.dp else 34.dp
    val jerseyHeight = if (compact) 26.dp else 30.dp
    val maxLabelWidth = when {
        rowPlayerCount <= 2 -> 118.dp
        rowPlayerCount == 3 -> 92.dp
        else -> 76.dp
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        MiniJerseyBadge(
            kit = kit,
            numberText = if (isHiddenMissing) "?" else player.number.toString(),
            isHiddenMissing = isHiddenMissing,
            isRevealedMissing = isRevealedMissing,
            modifier = Modifier.size(width = jerseyWidth, height = jerseyHeight)
        )

        val pillBg = when {
            isHiddenMissing -> SecondaryContainer
            isRevealedMissing -> Tertiary
            else -> OnSurface.copy(alpha = 0.84f)
        }
        val pillTextColor = when {
            isHiddenMissing -> Secondary10
            else -> Color.White
        }
        val labelText = if (isHiddenMissing) "???" else player.shortName

        Box(
            modifier = Modifier
                .widthIn(max = maxLabelWidth)
                .clip(RoundedCornerShape(6.dp))
                .background(pillBg)
                .padding(horizontal = 5.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = labelText,
                fontFamily = if (isHiddenMissing) SplineSansMonoFont else null,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = pillTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MiniJerseyBadge(
    kit: JerseyStyle,
    numberText: String,
    isHiddenMissing: Boolean,
    isRevealedMissing: Boolean,
    modifier: Modifier = Modifier
) {
    val primaryColor = Color(kit.primaryColor)
    val secondaryColor = Color(kit.secondaryColor)
    val textColor = Color(kit.textColor)
    val needsNumberBackdrop = !isHiddenMissing && !isRevealedMissing &&
        kit.pattern != JerseyPattern.SOLID && kit.pattern != JerseyPattern.RAGLAN_SLEEVES

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 40f
            val sy = size.height / 36f

            val jerseyPath = Path().apply {
                moveTo(12f * sx, 2f * sy)
                lineTo(3f * sx, 9f * sy)
                lineTo(7f * sx, 17f * sy)
                lineTo(11f * sx, 14f * sy)
                lineTo(11f * sx, 34f * sy)
                lineTo(29f * sx, 34f * sy)
                lineTo(29f * sx, 14f * sy)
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

                // Crisp outline so white kits stand out on grass too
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
                .background(if (needsNumberBackdrop) Color.Black.copy(alpha = 0.45f) else Color.Transparent)
                .padding(horizontal = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = numberText,
                fontFamily = if (isHiddenMissing) OutfitFont else SplineSansMonoFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (isHiddenMissing) 12.sp else 9.sp,
                lineHeight = 11.sp,
                color = when {
                    isHiddenMissing -> Secondary10
                    isRevealedMissing -> Color.White
                    needsNumberBackdrop -> Color.White
                    else -> textColor
                }
            )
        }
    }
}
