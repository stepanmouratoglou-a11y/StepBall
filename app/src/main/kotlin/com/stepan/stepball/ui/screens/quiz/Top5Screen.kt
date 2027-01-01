package com.stepan.stepball.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.data.TikiTakaEngine
import com.stepan.stepball.data.buildTop5SearchPool
import com.stepan.stepball.data.generateTop5Round
import com.stepan.stepball.data.normalizeTop5Text
import com.stepan.stepball.data.searchTop5Players
import com.stepan.stepball.model.StepCardUtility
import com.stepan.stepball.model.Top5Entry
import com.stepan.stepball.model.Top5Question
import com.stepan.stepball.ui.components.ReportProblemButton
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.HeadlineLgMobile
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.random.Random
import com.stepan.stepball.ui.theme.Surface as SurfaceBg

private const val TOP5_DURATION_SECONDS = 150 // 2 minutes 30 seconds across 3 rounds
private const val TOP5_TOTAL_ROUNDS = 3
private const val TOP5_MAX_STRIKES = 3

private fun formatTop5Timer(seconds: Int): String {
    val safe = seconds.coerceAtLeast(0)
    val mins = safe / 60
    val secs = safe % 60
    return "$mins:${secs.toString().padStart(2, '0')}"
}

private data class GuessFeedback(
    val isHit: Boolean,
    val message: String,
    val tag: String
)

@Composable
fun Top5Screen(
    difficultyLabel: String = "Hard",
    xpReward: Int = 150,
    onFinish: (correctAnswers: Int, totalQuestions: Int, xpEarned: Int) -> Unit,
    onCloseClick: () -> Unit,
    roundSeed: Long? = null,
    onProgressUpdate: ((answered: Int, correct: Int) -> Unit)? = null,
    onRoundPlayAgainAward: ((correct: Int, total: Int, xpEarned: Int) -> Unit)? = null,
    isPracticeMode: Boolean = false,
    scoutedPlayerKeys: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val isOnlineDuel = onProgressUpdate != null

    var playAgainCounter by remember { mutableIntStateOf(0) }
    val sessionQuestions: List<Top5Question> = remember(roundSeed, playAgainCounter) {
        val random = if (roundSeed != null && playAgainCounter == 0) {
            Random(roundSeed)
        } else {
            Random(System.nanoTime())
        }
        generateTop5Round(count = TOP5_TOTAL_ROUNDS, random = random)
    }
    var roundIndex by remember(roundSeed, playAgainCounter) { mutableIntStateOf(0) }
    var cumulativeFound by remember(roundSeed, playAgainCounter) { mutableIntStateOf(0) }
    var timeLeft by remember(roundSeed, playAgainCounter) { mutableIntStateOf(TOP5_DURATION_SECONDS) }

    val totalRounds = sessionQuestions.size.coerceAtLeast(1)
    val currentQuestion: Top5Question = sessionQuestions.getOrElse(roundIndex) { sessionQuestions.first() }

    var searchPool by remember { mutableStateOf(buildTop5SearchPool()) }
    LaunchedEffect(Unit) {
        val assetPlayers = withContext(Dispatchers.IO) {
            runCatching {
                TikiTakaEngine.getInstance(context).players.map { player ->
                    val nation = player.nationalities.firstOrNull().orEmpty()
                    val club = player.clubs.firstOrNull().orEmpty()
                    val sub = listOf(nation, club).filter { it.isNotBlank() }.joinToString(" • ")
                        .ifBlank { "Footballer" }
                    player.name to sub
                }
            }.getOrDefault(emptyList())
        }
        if (assetPlayers.isNotEmpty()) {
            searchPool = buildTop5SearchPool(extraEntries = assetPlayers)
        }
    }

    var searchQuery by remember(currentQuestion.id, playAgainCounter, roundIndex) { mutableStateOf("") }
    var revealedRanks by remember(currentQuestion.id, playAgainCounter, roundIndex) { mutableStateOf<Set<Int>>(emptySet()) }
    var guessedNames by remember(currentQuestion.id, playAgainCounter, roundIndex) { mutableStateOf<Set<String>>(emptySet()) }
    var strikes by remember(currentQuestion.id, playAgainCounter, roundIndex) { mutableIntStateOf(0) }
    var hintUsed by remember(currentQuestion.id, playAgainCounter, roundIndex) { mutableStateOf(false) }
    var feedback by remember(currentQuestion.id, playAgainCounter, roundIndex) { mutableStateOf<GuessFeedback?>(null) }
    var roundEndedReason by remember(currentQuestion.id, playAgainCounter, roundIndex) { mutableStateOf<String?>(null) }

    val roundOver = roundEndedReason != null
    val isSessionFinished = roundOver && (roundIndex + 1 >= totalRounds || roundEndedReason == "timeout")
    val totalFoundSoFar = cumulativeFound + revealedRanks.size
    val totalSlots = totalRounds * 5
    val xpPerHit = (xpReward / totalSlots.coerceAtLeast(1)).coerceAtLeast(1)

    val searchMatches = remember(searchQuery, searchPool, guessedNames) {
        searchTop5Players(
            query = searchQuery,
            pool = searchPool,
            alreadyGuessed = guessedNames,
            limit = 30
        )
    }

    LaunchedEffect(totalFoundSoFar, strikes) {
        onProgressUpdate?.invoke(totalFoundSoFar, totalFoundSoFar)
    }

    // Shared 2:30 countdown timer across all 3 rounds (pauses during between-round summary)
    LaunchedEffect(playAgainCounter, roundIndex, roundOver) {
        if (roundOver) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
        }
        roundEndedReason = "timeout"
    }

    fun submitGuess(playerName: String) {
        if (roundOver) return
        val norm = normalizeTop5Text(playerName)
        if (guessedNames.any { normalizeTop5Text(it) == norm }) return

        guessedNames = guessedNames + playerName
        searchQuery = ""

        val matchedEntries = currentQuestion
            .findAllMatchingEntries(playerName, ::normalizeTop5Text)
            .filter { it.rank !in revealedRanks }
        if (matchedEntries.isNotEmpty()) {
            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
            val newRevealed = revealedRanks + matchedEntries.map { it.rank }
            revealedRanks = newRevealed
            val primaryMatch = matchedEntries.first()
            feedback = if (matchedEntries.size == 1) {
                GuessFeedback(
                    isHit = true,
                    message = "${primaryMatch.name} revealed at #${primaryMatch.rank}!",
                    tag = primaryMatch.statLabel
                )
            } else {
                val ranksLabel = matchedEntries.joinToString(" & ") { "#${it.rank}" }
                GuessFeedback(
                    isHit = true,
                    message = "${primaryMatch.name} revealed at $ranksLabel!",
                    tag = "${matchedEntries.size}× Hit!"
                )
            }
            if (newRevealed.size >= currentQuestion.entries.size) {
                roundEndedReason = "won"
            }
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            val nextStrikes = strikes + 1
            strikes = nextStrikes
            val nearMiss = currentQuestion.findNearMiss(playerName, ::normalizeTop5Text)
            feedback = if (nearMiss != null) {
                GuessFeedback(
                    isHit = false,
                    message = "${nearMiss.name} (#${nearMiss.actualRank}, ${nearMiss.statLabel}) — not in Top 5!",
                    tag = "Strike $nextStrikes"
                )
            } else {
                GuessFeedback(
                    isHit = false,
                    message = "$playerName is not in the Top 5!",
                    tag = "Strike $nextStrikes"
                )
            }
            if (nextStrikes >= TOP5_MAX_STRIKES) {
                roundEndedReason = "strikes"
            }
        }
    }

    val earnedXp = if (isPracticeMode) {
        0
    } else if (totalFoundSoFar >= totalSlots) {
        xpReward
    } else {
        totalFoundSoFar * xpPerHit
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .then(if (roundSeed == null) Modifier.statusBarsPadding() else Modifier)
            .navigationBarsPadding()
            .imePadding()
            .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd)
    ) {
        // 1. Header: Close | Top 5 + Found Counter | Timer Pill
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
                        contentDescription = "Exit Top 5",
                        tint = OnSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Top 5 • Round ${roundIndex + 1} / $totalRounds",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant
                )
                Text(
                    text = "${revealedRanks.size} / 5 found",
                    style = MonoMedium,
                    color = OnSurface
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ReportProblemButton(
                    modeId = "top_5",
                    modeTitle = "Top 5",
                    questionSummary = "${currentQuestion.id}: ${currentQuestion.prompt}"
                )
                Surface(
                    shape = FullRoundedShape,
                    color = if (timeLeft <= 20) ErrorContainer else Secondary95,
                    border = BorderStroke(1.dp, if (timeLeft <= 20) Error else OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = if (timeLeft <= 20) Error else Secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = formatTop5Timer(timeLeft),
                            style = MonoSmall,
                            color = if (timeLeft <= 20) OnErrorContainer else Secondary10
                        )
                    }
                }
            }
        }

        // Timer progress bar
        LinearProgressIndicator(
            progress = { (timeLeft.toFloat() / TOP5_DURATION_SECONDS.toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = AppSpacing.GutterMd, bottom = AppSpacing.GutterMd)
                .height(8.dp)
                .clip(FullRoundedShape),
            color = if (timeLeft <= 20) Error else Tertiary,
            trackColor = SurfaceContainerHigh,
            strokeCap = StrokeCap.Round,
            gapSize = 0.dp,
            drawStopIndicator = {}
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = AppSpacing.GutterLg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            // 2. Prompt & Strikes Card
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(shape = FullRoundedShape, color = Secondary95) {
                                    Text(
                                        text = currentQuestion.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Secondary10,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Surface(shape = FullRoundedShape, color = Primary95) {
                                    Text(
                                        text = difficultyLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Primary10,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            // 3 Strike Indicators
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                repeat(TOP5_MAX_STRIKES) { idx ->
                                    val used = idx < strikes
                                    Box(
                                        modifier = Modifier
                                            .size(24.dp)
                                            .clip(CircleShape)
                                            .background(if (used) Primary95 else SurfaceContainerLow)
                                            .then(
                                                Modifier.clip(CircleShape)
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Surface(
                                            shape = CircleShape,
                                            color = if (used) Primary95 else SurfaceContainerLow,
                                            border = BorderStroke(
                                                1.dp,
                                                if (used) Primary else OutlineVariant
                                            ),
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = if (used) Icons.Rounded.Close else Icons.Rounded.Remove,
                                                    contentDescription = null,
                                                    tint = if (used) Primary else OnSurfaceVariant,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = "$strikes/$TOP5_MAX_STRIKES",
                                    style = MonoSmall,
                                    color = if (strikes > 0) Primary else OnSurfaceVariant
                                )
                            }
                        }

                        Text(
                            text = currentQuestion.prompt,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )

                        if (currentQuestion.hint.isNotBlank()) {
                            AnimatedVisibility(visible = hintUsed) {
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
                                            text = currentQuestion.hint,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Secondary10
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Search Bar + Live Dropdown + Feedback Toast
            item {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { if (!roundOver) searchQuery = it },
                        enabled = !roundOver,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "Search ${searchPool.size} footballers...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceVariant
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                Surface(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable { searchQuery = "" },
                                    shape = CircleShape,
                                    color = SurfaceContainer
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear search",
                                            tint = OnSurfaceVariant,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceContainerLowest,
                            unfocusedContainerColor = SurfaceContainerLowest,
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant,
                            cursorColor = Primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Live Scrollable Search Dropdown (up to 30 matches from 4,200+ players)
                    AnimatedVisibility(visible = searchMatches.isNotEmpty() && !roundOver) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 260.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                searchMatches.forEachIndexed { idx, (name, subtitle) ->
                                    if (idx > 0) {
                                        HorizontalDivider(thickness = 1.dp, color = OutlineVariant.copy(alpha = 0.6f))
                                    }
                                    val isScouted = StepCardUtility.isPlayerScouted(name, scoutedPlayerKeys)
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(if (isScouted) Secondary95.copy(alpha = 0.45f) else Color.Transparent)
                                            .clickable { submitGuess(name) }
                                            .padding(horizontal = 14.dp, vertical = 11.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = name,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = OnSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (isScouted) {
                                                    Surface(
                                                        shape = FullRoundedShape,
                                                        color = Color(0xFFF4CA64)
                                                    ) {
                                                        Text(
                                                            text = "★ Scouted",
                                                            style = MonoSmall,
                                                            color = Color(0xFF2B1800),
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Rounded.NorthWest,
                                            contentDescription = "Select",
                                            tint = OnSurfaceVariant,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Guess Feedback Toast
                    AnimatedVisibility(
                        visible = feedback != null,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        feedback?.let { fb ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                color = if (fb.isHit) Tertiary95 else Primary95,
                                border = BorderStroke(1.dp, if (fb.isHit) Tertiary else Primary)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (fb.isHit) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline,
                                            contentDescription = null,
                                            tint = if (fb.isHit) Tertiary else Primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = fb.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (fb.isHit) Tertiary10 else Primary10
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = fb.tag,
                                        style = MonoSmall,
                                        color = if (fb.isHit) Tertiary10 else Primary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Ranked Rows Header + Hint Button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Top 5 Ranking",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (currentQuestion.hint.isNotBlank() && !hintUsed && !roundOver) {
                            Surface(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        hintUsed = true
                                    },
                                shape = FullRoundedShape,
                                color = Secondary95,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lightbulb,
                                        contentDescription = "Hint",
                                        tint = Secondary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Hint",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Secondary10
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = "Auto-reveals rank",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }
                }
            }

            // 5. The 5 Ranked Rows (#1 to #5) with smooth flip-reveal animation
            item {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                    currentQuestion.entries.sortedBy { it.rank }.forEach { entry ->
                        val isRevealed = entry.rank in revealedRanks
                        Top5RankRow(
                            entry = entry,
                            revealed = isRevealed,
                            missedHighlight = false
                        )
                    }
                }
            }

            // Subtle Give Up option
            if (!roundOver) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Give up & reveal Top 5",
                            style = MaterialTheme.typography.labelMedium,
                            color = OnSurfaceVariant,
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .clickable { roundEndedReason = "gave_up" }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        )
                    }
                }
            }
        }
    }

    // End-of-round or End-of-3-Round Summary Overlay
    if (roundOver) {
        if (isSessionFinished) {
            BackHandler(enabled = true) {
                onFinish(totalFoundSoFar, totalSlots, earnedXp)
            }
        }
        Top5EndDialog(
            question = currentQuestion,
            revealedRanks = revealedRanks,
            strikes = strikes,
            earnedXp = earnedXp,
            isPracticeMode = isPracticeMode,
            reason = roundEndedReason.orEmpty(),
            isOnlineDuel = isOnlineDuel,
            roundNumber = roundIndex + 1,
            totalRounds = totalRounds,
            totalFoundAcrossRounds = totalFoundSoFar,
            totalSlotsAcrossRounds = totalSlots,
            isFinalRound = isSessionFinished,
            onPrimaryAction = {
                if (!isSessionFinished) {
                    cumulativeFound += revealedRanks.size
                    roundIndex += 1
                } else if (isOnlineDuel) {
                    onFinish(totalFoundSoFar, totalSlots, earnedXp)
                } else {
                    onRoundPlayAgainAward?.invoke(totalFoundSoFar, totalSlots, earnedXp)
                    playAgainCounter += 1
                }
            },
            onExit = {
                onFinish(totalFoundSoFar, totalSlots, earnedXp)
            }
        )
    }
}

@Composable
private fun Top5RankRow(
    entry: Top5Entry,
    revealed: Boolean,
    missedHighlight: Boolean
) {
    val rotation by animateFloatAsState(
        targetValue = if (revealed) 0f else 180f,
        animationSpec = tween(durationMillis = 360, easing = FastOutSlowInEasing),
        label = "top5_row_flip_${entry.rank}"
    )
    val showFront = rotation <= 90f
    val isFirstPlace = entry.rank == 1

    if (showFront) {
        val bgColor = when {
            missedHighlight -> SurfaceContainerLow
            isFirstPlace -> Color(0xFFFFF4D6)
            else -> Tertiary95
        }
        val borderColor = when {
            missedHighlight -> OutlineVariant
            isFirstPlace -> Color(0xFFD4A017)
            else -> Tertiary
        }
        val badgeColor = when {
            missedHighlight -> SurfaceContainerHigh
            isFirstPlace -> Color(0xFFB8860B)
            else -> Tertiary
        }
        val badgeTextColor = if (missedHighlight) OnSurfaceVariant else Color.White

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .graphicsLayer {
                    rotationX = rotation
                    cameraDistance = 12f * density
                },
            shape = RoundedCornerShape(16.dp),
            color = bgColor,
            border = BorderStroke(if (missedHighlight) 1.dp else 2.dp, borderColor)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(badgeColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${entry.rank}",
                            style = MonoSmall,
                            color = badgeTextColor
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = entry.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = entry.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (missedHighlight) OnSurfaceVariant else Tertiary10,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = entry.statLabel,
                    style = MonoMedium,
                    color = if (missedHighlight) OnSurfaceVariant else Tertiary10
                )
            }
        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceContainerLow)
                .graphicsLayer {
                    rotationX = rotation - 180f
                    cameraDistance = 12f * density
                }
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawRoundRect(
                    color = OutlineVariant,
                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                    style = Stroke(
                        width = 1.2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                    )
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(SurfaceContainerHigh),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#${entry.rank}",
                            style = MonoSmall,
                            color = OnSurfaceVariant
                        )
                    }
                    Column {
                        Text(
                            text = "Hidden player",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurfaceVariant
                        )
                        Text(
                            text = "Search any name to reveal",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Rounded.HelpOutline,
                    contentDescription = "Hidden",
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun Top5EndDialog(
    question: Top5Question,
    revealedRanks: Set<Int>,
    strikes: Int,
    earnedXp: Int,
    isPracticeMode: Boolean,
    reason: String,
    isOnlineDuel: Boolean,
    roundNumber: Int,
    totalRounds: Int,
    totalFoundAcrossRounds: Int,
    totalSlotsAcrossRounds: Int,
    isFinalRound: Boolean,
    onPrimaryAction: () -> Unit,
    onExit: () -> Unit
) {
    val won = reason == "won"
    val titleText = when {
        isFinalRound && reason == "timeout" -> "Time's Up!"
        isFinalRound -> "3-Round Top 5 Complete!"
        reason == "won" -> "Round $roundNumber Cleared!"
        reason == "strikes" -> "Round $roundNumber — 3 Strikes"
        else -> "Round $roundNumber Revealed"
    }
    val rewardSuffix = if (isPracticeMode) "Practice" else "+$earnedXp XP"
    val subtitleText = if (isFinalRound) {
        "Total found: $totalFoundAcrossRounds / $totalSlotsAcrossRounds across $totalRounds rounds • $rewardSuffix"
    } else {
        "Round $roundNumber: ${revealedRanks.size}/5 found • Total: $totalFoundAcrossRounds/$totalSlotsAcrossRounds"
    }

    Dialog(
        onDismissRequest = {},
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
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(AppSpacing.GutterXl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                item {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(if (won) Tertiary95 else Primary95),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (won) Icons.Rounded.EmojiEvents else Icons.Rounded.Close,
                            contentDescription = null,
                            tint = if (won) Tertiary else Primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                item {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = titleText,
                            style = HeadlineLgMobile,
                            color = OnSurface,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Show the full Top 5 so players learn every answer
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        question.entries.sortedBy { it.rank }.forEach { entry ->
                            Top5RankRow(
                                entry = entry,
                                revealed = true,
                                missedHighlight = entry.rank !in revealedRanks
                            )
                        }
                    }
                }

                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                    ) {
                        Button(
                            onClick = onPrimaryAction,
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
                                text = when {
                                    !isFinalRound -> "Next Round (${roundNumber + 1}/$totalRounds)"
                                    isOnlineDuel -> "Continue to Results"
                                    else -> "Play Again (3 Rounds)"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        if (!isOnlineDuel && isFinalRound) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .clip(FullRoundedShape)
                                    .clickable(onClick = onExit),
                                shape = FullRoundedShape,
                                color = SurfaceContainerLow,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "Back to Home",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OnSurface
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
