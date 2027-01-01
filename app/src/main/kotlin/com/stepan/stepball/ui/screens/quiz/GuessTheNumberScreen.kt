package com.stepan.stepball.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.data.generateShirtNumberRound
import com.stepan.stepball.model.JerseyPattern
import com.stepan.stepball.model.JerseyStyle
import com.stepan.stepball.ui.components.ReportProblemButton
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.HeadlineLgMobile
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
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
import com.stepan.stepball.ui.theme.SplineSansMonoFont
import com.stepan.stepball.ui.theme.SurfaceContainer
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlin.random.Random
import com.stepan.stepball.ui.theme.Surface as SurfaceBg

private const val NUMBER_TIME_SECONDS = 20

@Composable
fun GuessTheNumberScreen(
    difficultyLabel: String = "Medium",
    xpReward: Int = 100,
    onFinish: (correctAnswers: Int, totalQuestions: Int, xpEarned: Int) -> Unit,
    onCloseClick: () -> Unit,
    roundSeed: Long? = null,
    onProgressUpdate: ((answered: Int, correct: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val roundQuestions = remember(roundSeed) {
        generateShirtNumberRound(
            count = 10,
            random = roundSeed?.let { Random(it) } ?: Random(System.nanoTime())
        )
    }
    val hapticFeedback = LocalHapticFeedback.current
    val haptic = LocalHapticFeedback.current
    var currentIndex by remember { mutableIntStateOf(0) }
    var correctCount by remember { mutableIntStateOf(0) }
    var selectedOption by remember { mutableStateOf<Int?>(null) }
    var timeLeft by remember { mutableIntStateOf(NUMBER_TIME_SECONDS) }

    var fiftyFiftyUsed by remember { mutableStateOf(false) }
    var eliminatedOptions by remember { mutableStateOf<Set<Int>>(emptySet()) }

    val currentQuestion = roundQuestions[currentIndex]
    val totalQuestions = roundQuestions.size
    val xpPerQuestion = (xpReward / totalQuestions.coerceAtLeast(1)).coerceAtLeast(1)
    val revealAnswer = selectedOption != null

    fun advanceOrFinish() {
        if (currentIndex + 1 < totalQuestions) {
            currentIndex += 1
            selectedOption = null
            eliminatedOptions = emptySet()
            timeLeft = NUMBER_TIME_SECONDS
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
                    text = "Shirt Number",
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
                    modeId = "number",
                    modeTitle = "Guess The Number",
                    questionSummary = "Q${currentIndex + 1} (ID: ${currentQuestion.id}): ${currentQuestion.playerShortName} (${currentQuestion.club}, ${currentQuestion.season})"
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
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
        ) {
            item {
                // 3. Question Card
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
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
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

                // Mystery Club Home Jersey Back
                Box(
                    modifier = Modifier
                        .size(136.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(SurfaceContainerLow)
                        .padding(AppSpacing.GutterSm),
                    contentAlignment = Alignment.Center
                ) {
                    JerseyBackGraphic(
                        jerseyStyle = currentQuestion.jerseyStyle,
                        nameplate = currentQuestion.jerseyNameplate,
                        numberText = if (revealAnswer) currentQuestion.correctNumber.toString() else "?",
                        modifier = Modifier.size(112.dp)
                    )
                }

                // 3-Column Player / Club / Season Strip
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Min)
                            .padding(horizontal = 10.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ContextCell(
                            label = "Player",
                            value = currentQuestion.playerShortName,
                            valueColor = OnSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(OutlineVariant)
                        )
                        ContextCell(
                            label = "Club",
                            value = currentQuestion.club,
                            valueColor = OnSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(OutlineVariant)
                        )
                        ContextCell(
                            label = "Season",
                            value = currentQuestion.season,
                            valueColor = Primary,
                            isMono = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                Text(
                    text = "Which shirt number did he wear?",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnSurface,
                    textAlign = TextAlign.Center
                )
            }
        }
            }

            item {
        // 4. 2x2 Grid of Shirt Number Choices
        val letters = listOf("A", "B", "C", "D")
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            currentQuestion.options.chunked(2).forEachIndexed { rowIndex, rowOptions ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                ) {
                    rowOptions.forEachIndexed { colIndex, numberOption ->
                        val optionIndex = rowIndex * 2 + colIndex
                        val isEliminated = numberOption in eliminatedOptions
                        val isSelected = selectedOption == numberOption
                        val isCorrect = numberOption == currentQuestion.correctNumber

                        val bgColor by animateColorAsState(
                            targetValue = when {
                                revealAnswer && isCorrect -> Tertiary95
                                revealAnswer && isSelected && !isCorrect -> ErrorContainer
                                else -> SurfaceContainerLowest
                            },
                            label = "number_option_bg"
                        )
                        val borderColor by animateColorAsState(
                            targetValue = when {
                                revealAnswer && isCorrect -> Tertiary
                                revealAnswer && isSelected && !isCorrect -> Error
                                else -> OutlineVariant
                            },
                            label = "number_option_border"
                        )

                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .alpha(if (isEliminated) 0.4f else 1f)
                                .clip(RoundedCornerShape(20.dp))
                                .clickable(enabled = !revealAnswer && !isEliminated) {
                                    hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    selectedOption = numberOption
                                    if (numberOption == currentQuestion.correctNumber) {
                                        correctCount += 1
                                    }
                                },
                            shape = RoundedCornerShape(20.dp),
                            color = bgColor,
                            border = BorderStroke(1.dp, borderColor)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.GutterLg, vertical = AppSpacing.GutterLg),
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
                                            text = letters.getOrElse(optionIndex) { "" },
                                            style = MonoSmall,
                                            color = OnSurface
                                        )
                                    }

                                    Text(
                                        text = "#$numberOption",
                                        style = HeadlineLgMobile,
                                        color = OnSurface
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
        // 5. Bottom Action Row (50/50 | Skip / Next Question)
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
                            .filter { it != currentQuestion.correctNumber }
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

@Composable
private fun ContextCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    isMono: Boolean = false
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = if (isMono) MonoMedium else MaterialTheme.typography.titleMedium,
            color = valueColor,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            fontSize = if (isMono) 13.sp else 14.sp,
            lineHeight = 16.sp
        )
    }
}

@Composable
private fun JerseyBackGraphic(
    jerseyStyle: JerseyStyle,
    nameplate: String,
    numberText: String,
    modifier: Modifier = Modifier
) {
    val primaryColor = Color(jerseyStyle.primaryColor)
    val secondaryColor = Color(jerseyStyle.secondaryColor)
    val trimColor = Color(jerseyStyle.trimColor)
    val textColor = Color(jerseyStyle.textColor)

    // Subtle dark pill behind text on striped/split kits for crisp readability
    val needsBackdrop = jerseyStyle.pattern != JerseyPattern.SOLID &&
        jerseyStyle.pattern != JerseyPattern.RAGLAN_SLEEVES

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / 120f
            val sy = size.height / 116f

            val jerseyPath = Path().apply {
                moveTo(36f * sx, 12f * sy)
                lineTo(12f * sx, 28f * sy)
                lineTo(22f * sx, 50f * sy)
                lineTo(34f * sx, 44f * sy)
                lineTo(34f * sx, 104f * sy)
                lineTo(86f * sx, 104f * sy)
                lineTo(86f * sx, 44f * sy)
                lineTo(98f * sx, 50f * sy)
                lineTo(108f * sx, 28f * sy)
                lineTo(84f * sx, 12f * sy)
                lineTo(72f * sx, 18f * sy)
                cubicTo(65f * sx, 22f * sy, 55f * sx, 22f * sy, 48f * sx, 18f * sy)
                close()
            }

            // Base fill + authentic kit pattern clipped strictly inside jersey silhouette
            clipPath(jerseyPath) {
                drawRect(color = primaryColor)

                when (jerseyStyle.pattern) {
                    JerseyPattern.SOLID -> Unit

                    JerseyPattern.VERTICAL_STRIPES -> {
                        val stripeWidth = size.width / 9f
                        var x = stripeWidth
                        while (x < size.width) {
                            drawRect(
                                color = secondaryColor,
                                topLeft = Offset(x, 0f),
                                size = Size(stripeWidth, size.height)
                            )
                            x += stripeWidth * 2f
                        }
                    }

                    JerseyPattern.HORIZONTAL_HOOPS -> {
                        val hoopHeight = size.height / 7f
                        var y = hoopHeight
                        while (y < size.height) {
                            drawRect(
                                color = secondaryColor,
                                topLeft = Offset(0f, y),
                                size = Size(size.width, hoopHeight)
                            )
                            y += hoopHeight * 2f
                        }
                    }

                    JerseyPattern.CENTER_STRIPE -> {
                        drawRect(
                            color = secondaryColor,
                            topLeft = Offset(48f * sx, 0f),
                            size = Size(24f * sx, size.height)
                        )
                    }

                    JerseyPattern.DIAGONAL_SASH -> {
                        val sash = Path().apply {
                            moveTo(20f * sx, 0f)
                            lineTo(40f * sx, 0f)
                            lineTo(100f * sx, 116f * sy)
                            lineTo(78f * sx, 116f * sy)
                            close()
                        }
                        drawPath(path = sash, color = secondaryColor)
                    }

                    JerseyPattern.RAGLAN_SLEEVES -> {
                        drawRect(
                            color = secondaryColor,
                            topLeft = Offset(0f, 0f),
                            size = Size(34f * sx, size.height)
                        )
                        drawRect(
                            color = secondaryColor,
                            topLeft = Offset(86f * sx, 0f),
                            size = Size(34f * sx, size.height)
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

            // Jersey outline
            drawPath(
                path = jerseyPath,
                color = Primary10.copy(alpha = 0.7f),
                style = Stroke(width = 3f * sx, join = StrokeJoin.Round)
            )

            // Collar trim
            val collarPath = Path().apply {
                moveTo(48f * sx, 14f * sy)
                cubicTo(55f * sx, 21f * sy, 65f * sx, 21f * sy, 72f * sx, 14f * sy)
            }
            drawPath(
                path = collarPath,
                color = trimColor,
                style = Stroke(width = 4f * sx, cap = StrokeCap.Round)
            )

            // Sleeve cuffs
            drawLine(
                color = trimColor,
                start = Offset(13f * sx, 30f * sy),
                end = Offset(21f * sx, 48f * sy),
                strokeWidth = 3.5f * sx,
                cap = StrokeCap.Round
            )
            drawLine(
                color = trimColor,
                start = Offset(107f * sx, 30f * sy),
                end = Offset(99f * sx, 48f * sy),
                strokeWidth = 3.5f * sx,
                cap = StrokeCap.Round
            )
        }

        // Nameplate & Mystery / Revealed Number overlaid cleanly on jersey back
        Column(
            modifier = Modifier.padding(top = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(if (needsBackdrop) Color.Black.copy(alpha = 0.38f) else Color.Transparent)
                    .padding(horizontal = 4.dp, vertical = 1.dp)
            ) {
                Text(
                    text = nameplate.take(11),
                    fontFamily = SplineSansMonoFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 7.sp,
                    letterSpacing = 0.6.sp,
                    color = if (needsBackdrop) Color.White else textColor,
                    maxLines = 1
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (needsBackdrop) Color.Black.copy(alpha = 0.38f) else Color.Transparent)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = numberText,
                    fontFamily = OutfitFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 34.sp,
                    lineHeight = 36.sp,
                    color = if (needsBackdrop) Color.White else textColor
                )
            }
        }
    }
}
