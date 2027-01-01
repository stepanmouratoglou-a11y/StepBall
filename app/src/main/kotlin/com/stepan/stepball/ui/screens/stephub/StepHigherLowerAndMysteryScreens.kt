package com.stepan.stepball.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.NorthWest
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stepan.stepball.data.TikiTakaEngine
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardStatType
import com.stepan.stepball.model.StepCardUtility
import com.stepan.stepball.model.StepHubDailyGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.StepCardView
import com.stepan.stepball.ui.components.StepHigherLowerSunsetBackground
import com.stepan.stepball.ui.components.StepMysteryRadarBackground
import com.stepan.stepball.ui.components.rememberWrongAnswerShakeOffset
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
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
import com.stepan.stepball.ui.theme.SurfaceContainer
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import java.text.Normalizer
import kotlin.random.Random

private enum class HigherLowerMetric(val label: String, val statType: StepCardStatType?) {
    OVR("Overall Rating (OVR)", null),
    ATK("Attacking (ATK)", StepCardStatType.ATK),
    CRE("Creativity (CRE)", StepCardStatType.CRE),
    TEC("Technique (TEC)", StepCardStatType.TEC),
    DEF("Defending (DEF)", StepCardStatType.DEF),
    PHY("Physical (PHY)", StepCardStatType.PHY),
    IMP("Match Impact (IMP)", StepCardStatType.IMP);

    fun valueFor(card: StepCard): Int = statType?.let { card.stats.valueOf(it) } ?: card.ovr
}

/**
 * StepHub VIP Mode: Higher or Lower: StepCards — Endless Arcade Streak Mode!
 */
@Composable
fun StepHigherLowerScreen(
    catalog: List<StepCard>,
    bestStreak: Int,
    onRunFinished: (streak: Int, xpEarned: Int, coinsEarned: Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var runSeed by remember { mutableIntStateOf(0) }

    val deck = remember(catalog, runSeed) {
        catalog.shuffled(Random(System.nanoTime() + runSeed * 4099L))
    }

    var pairIndex by remember(runSeed) { mutableIntStateOf(0) }
    var streak by remember(runSeed) { mutableIntStateOf(0) }
    var activeMetric by remember(runSeed, pairIndex) {
        val rng = Random(System.nanoTime() + pairIndex * 313L)
        mutableStateOf(HigherLowerMetric.entries[rng.nextInt(HigherLowerMetric.entries.size)])
    }
    var roundAnswered by remember(runSeed, pairIndex) { mutableStateOf(false) }
    var lastGuessCorrect by remember(runSeed, pairIndex) { mutableStateOf(false) }
    var runOver by remember(runSeed) { mutableStateOf(false) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var missShakeKey by remember { mutableIntStateOf(0) }

    val streakPop = remember { Animatable(1f) }
    val missShakeOffset = rememberWrongAnswerShakeOffset(missShakeKey)

    LaunchedEffect(streak) {
        if (streak > 0) {
            streakPop.snapTo(1.28f)
            streakPop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }

    val leftCard = deck.getOrNull(pairIndex % deck.size.coerceAtLeast(1))
    val rightCard = deck.getOrNull((pairIndex + 1) % deck.size.coerceAtLeast(1))

    fun submitChoice(guessHigher: Boolean) {
        if (roundAnswered || runOver || leftCard == null || rightCard == null) return
        val leftVal = activeMetric.valueFor(leftCard)
        val rightVal = activeMetric.valueFor(rightCard)
        val correct = if (guessHigher) rightVal >= leftVal else rightVal <= leftVal

        roundAnswered = true
        lastGuessCorrect = correct
        if (correct) {
            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
            streak += 1
            if (streak > 0 && streak % 5 == 0) confettiTrigger += 1
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            missShakeKey += 1
            runOver = true
            val xp = (streak * 15).coerceAtLeast(10)
            val coins = (streak * 10).coerceAtLeast(5)
            onRunFinished(streak, xp, coins)
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        StepHigherLowerSunsetBackground(streak = streak, modifier = Modifier.fillMaxSize())
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            // 1. Header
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
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = OnSurface, modifier = Modifier.size(20.dp))
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Higher or Lower",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Text(
                            text = "Best Streak: ${maxOf(bestStreak, streak)}",
                            style = MonoSmall,
                            color = Color(0xFFEA580C)
                        )
                    }

                    Surface(
                        modifier = Modifier.graphicsLayer {
                            scaleX = streakPop.value
                            scaleY = streakPop.value
                        },
                        shape = FullRoundedShape,
                        color = Color(0xFFFFEDD5),
                        border = BorderStroke(1.dp, Color(0xFFFB923C))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = Color(0xFFEA580C), modifier = Modifier.size(16.dp))
                            Text(
                                text = "$streak",
                                style = MonoSmall,
                                color = Color(0xFF9A3412),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            if (leftCard != null && rightCard != null) {
                // 2. Reference Card (Stat Visible)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "CURRENT CARD • ${activeMetric.label.uppercase()}: ${activeMetric.valueFor(leftCard)}",
                            style = MonoSmall,
                            color = OnSurfaceVariant
                        )
                        StepCardView(
                            card = leftCard,
                            compact = true,
                            highlightedStat = activeMetric.statType,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 3. Challenge Banner
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = Secondary95,
                        border = BorderStroke(1.dp, Color(0xFFFB923C))
                    ) {
                        Text(
                            text = "Is ${rightCard.shortName}'s ${activeMetric.label} HIGHER or LOWER than ${activeMetric.valueFor(leftCard)}?",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Secondary10,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }

                // 4. Challenger Card (Animated slide-in + miss shake)
                item {
                    AnimatedContent(
                        targetState = rightCard.id to roundAnswered,
                        transitionSpec = {
                            (fadeIn(tween(240)) + slideInHorizontally(initialOffsetX = { it / 5 }) + scaleIn(initialScale = 0.94f)) togetherWith
                                (fadeOut(tween(180)) + slideOutHorizontally(targetOffsetX = { -it / 6 }))
                        },
                        label = "hl_challenger_card"
                    ) { (_, answered) ->
                        StepCardView(
                            card = rightCard,
                            compact = true,
                            highlightedStat = activeMetric.statType,
                            hideHighlightedValue = !answered && activeMetric.statType != null,
                            hideOvrValue = !answered && activeMetric == HigherLowerMetric.OVR,
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer { translationX = missShakeOffset }
                        )
                    }
                }

                // 5. Higher / Lower Buttons OR Next / Game Over Panel
                item {
                    if (!roundAnswered) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = { submitChoice(guessHigher = true) },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Tertiary, contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("HIGHER", fontWeight = FontWeight.ExtraBold)
                            }
                            Button(
                                onClick = { submitChoice(guessHigher = false) },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEA580C), contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                            ) {
                                Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("LOWER", fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    } else if (!runOver) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = Tertiary95,
                            border = BorderStroke(1.2.dp, Tertiary)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "SPOT ON! ${rightCard.shortName} has ${activeMetric.valueFor(rightCard)} (${activeMetric.label})!",
                                    style = MonoSmall,
                                    color = Tertiary10,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { pairIndex += 1 },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Tertiary, contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                ) {
                                    Text("Next Card →", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        val earnedXp = (streak * 15).coerceAtLeast(10)
                        val earnedCoins = (streak * 10).coerceAtLeast(5)
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = Primary95,
                            border = BorderStroke(1.5.dp, Primary)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "STREAK ENDED AT $streak!",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Primary10
                                )
                                Text(
                                    text = "${rightCard.shortName} had ${activeMetric.valueFor(rightCard)} vs ${activeMetric.valueFor(leftCard)} • +$earnedXp XP • +$earnedCoins StepCoins",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Primary10,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { runSeed += 1 },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text("Play Again", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        CelebrationConfettiOverlay(triggerKey = confettiTrigger)
    }
}

/**
 * StepHub VIP Mode: Mystery StepCard — Identify 5 hidden footballers from their OVR,
 * Position, Nationality, Age, and 6 StepBall stat bars (with optional League & Club hints).
 */
@Composable
fun StepMysteryCardScreen(
    catalog: List<StepCard>,
    bestScore: Int,
    dailySeedDate: String? = null,
    onQuizFinished: (score: Int, correctCount: Int, xpEarned: Int, coinsEarned: Int) -> Unit,
    onDailyQuizFinished: ((score: Int, correctCount: Int, pattern: String, xpEarned: Int, coinsEarned: Int) -> Unit)? = null,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val isDailyMode = !dailySeedDate.isNullOrBlank()
    var sessionSeed by remember { mutableIntStateOf(0) }

    val roundCards = remember(catalog, sessionSeed, dailySeedDate) {
        if (!dailySeedDate.isNullOrBlank()) {
            StepHubDailyGenerator.buildDailySeededMysteryCards(
                dateStr = dailySeedDate,
                catalog = catalog,
                count = 5
            )
        } else {
            catalog.shuffled(Random(System.nanoTime() + sessionSeed * 2027L)).take(5)
        }
    }

    var currentIdx by remember(sessionSeed, dailySeedDate) { mutableIntStateOf(0) }
    var totalScore by remember(sessionSeed, dailySeedDate) { mutableIntStateOf(0) }
    var correctCount by remember(sessionSeed, dailySeedDate) { mutableIntStateOf(0) }
    var resultPattern by remember(sessionSeed, dailySeedDate) { mutableStateOf("") }
    var searchQuery by remember(sessionSeed, dailySeedDate, currentIdx) { mutableStateOf("") }
    var leagueHintUsed by remember(sessionSeed, dailySeedDate, currentIdx) { mutableStateOf(false) }
    var clubHintUsed by remember(sessionSeed, dailySeedDate, currentIdx) { mutableStateOf(false) }
    var guessesLeft by remember(sessionSeed, dailySeedDate, currentIdx) { mutableIntStateOf(3) }
    var triedKeys by remember(sessionSeed, dailySeedDate, currentIdx) { mutableStateOf<Set<String>>(emptySet()) }
    var roundResolved by remember(sessionSeed, dailySeedDate, currentIdx) { mutableStateOf(false) }
    var roundWon by remember(sessionSeed, dailySeedDate, currentIdx) { mutableStateOf(false) }
    var quizFinished by remember(sessionSeed, dailySeedDate) { mutableStateOf(false) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var wrongGuessShakeKey by remember { mutableIntStateOf(0) }

    // Merge StepCard catalog + all 8,651 footballers from players_master.json for rich search
    var searchPool by remember(catalog) {
        mutableStateOf(
            catalog.map { card ->
                MysterySearchCandidate(
                    normKey = normalizeSearch(card.name),
                    displayName = card.name,
                    subtitle = "${card.position} • ${card.nationality} • ${card.club}",
                    searchBlob = normalizeSearch("${card.name} ${card.shortName} ${card.club}"),
                    cardId = card.id
                )
            }
        )
    }
    LaunchedEffect(catalog) {
        val merged = withContext(Dispatchers.IO) {
            val byKey = LinkedHashMap<String, MysterySearchCandidate>(9000)
            catalog.forEach { card ->
                val k = normalizeSearch(card.name)
                if (k.isNotBlank()) {
                    byKey[k] = MysterySearchCandidate(
                        normKey = k,
                        displayName = card.name,
                        subtitle = "${card.position} • ${card.nationality} • ${card.club}",
                        searchBlob = normalizeSearch("${card.name} ${card.shortName} ${card.club}"),
                        cardId = card.id
                    )
                }
            }
            runCatching {
                TikiTakaEngine.getInstance(context).players.forEach { player ->
                    val k = normalizeSearch(player.name)
                    if (k.isNotBlank() && k !in byKey) {
                        val nat = player.nationalities.firstOrNull().orEmpty()
                        val club = player.clubs.firstOrNull().orEmpty()
                        val sub = listOf(nat, club).filter { it.isNotBlank() }.joinToString(" • ")
                            .ifBlank { "Footballer" }
                        byKey[k] = MysterySearchCandidate(
                            normKey = k,
                            displayName = player.name,
                            subtitle = sub,
                            searchBlob = normalizeSearch("${player.name} $club"),
                            cardId = null
                        )
                    }
                }
            }
            byKey.values.toList()
        }
        if (merged.isNotEmpty()) {
            searchPool = merged
        }
    }

    val mysteryPop = remember { Animatable(1f) }
    val wrongGuessShake = rememberWrongAnswerShakeOffset(wrongGuessShakeKey)

    LaunchedEffect(roundWon, currentIdx) {
        if (roundWon) {
            mysteryPop.snapTo(0.92f)
            mysteryPop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }

    val currentCard = roundCards.getOrNull(currentIdx)
    val potentialPoints = (50 - (if (leagueHintUsed) 10 else 0) - (if (clubHintUsed) 15 else 0)).coerceAtLeast(15)

    val searchMatches = remember(searchQuery, searchPool, triedKeys) {
        val normQ = normalizeSearch(searchQuery)
        if (normQ.length < 2) {
            emptyList()
        } else {
            val starts = ArrayList<MysterySearchCandidate>(25)
            val contains = ArrayList<MysterySearchCandidate>(25)
            for (item in searchPool) {
                if (item.normKey in triedKeys) continue
                if (item.normKey.startsWith(normQ)) {
                    starts.add(item)
                } else if (item.searchBlob.contains(normQ)) {
                    contains.add(item)
                }
                if (starts.size >= 25) break
            }
            (starts + contains).take(25)
        }
    }

    fun submitPlayerGuess(guessed: MysterySearchCandidate) {
        if (roundResolved || currentCard == null) return
        searchQuery = ""
        triedKeys = triedKeys + guessed.normKey

        val targetKeys = StepCardUtility.buildScoutedNameKeys(listOf(currentCard.id), listOf(currentCard))
        val isMatch = (guessed.cardId != null && guessed.cardId == currentCard.id) ||
            guessed.normKey == normalizeSearch(currentCard.name) ||
            StepCardUtility.isPlayerScouted(guessed.displayName, targetKeys)

        if (isMatch) {
            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
            roundResolved = true
            roundWon = true
            correctCount += 1
            totalScore += potentialPoints
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            wrongGuessShakeKey += 1
            guessesLeft -= 1
            if (guessesLeft <= 0) {
                roundResolved = true
                roundWon = false
            }
        }
    }

    fun nextOrFinish() {
        val stepCode = when {
            !roundWon -> 'R'
            !leagueHintUsed && !clubHintUsed && guessesLeft == 3 -> 'G'
            else -> 'Y'
        }
        val nextPattern = resultPattern + stepCode
        resultPattern = nextPattern
        if (currentIdx + 1 < roundCards.size) {
            currentIdx += 1
        } else {
            quizFinished = true
            if (correctCount >= 3) confettiTrigger += 1
            val xp = (correctCount * 28 + totalScore / 5 + if (isDailyMode) 25 else 0).coerceAtLeast(15)
            val coins = (correctCount * 15 + if (correctCount >= 4) 30 else 0 + if (isDailyMode) 20 else 0).coerceAtLeast(10)
            if (isDailyMode && onDailyQuizFinished != null) {
                onDailyQuizFinished(totalScore, correctCount, nextPattern, xp, coins)
            } else {
                onQuizFinished(totalScore, correctCount, xp, coins)
            }
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        StepMysteryRadarBackground(modifier = Modifier.fillMaxSize())
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            contentPadding = PaddingValues(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            // 1. Header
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
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = OnSurface, modifier = Modifier.size(20.dp))
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (isDailyMode) "Match of the Day" else "Mystery StepCard",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Text(
                            text = if (isDailyMode) {
                                "Card ${(currentIdx + 1).coerceAtMost(roundCards.size)} / ${roundCards.size} • Daily Seed $dailySeedDate"
                            } else {
                                "Card ${(currentIdx + 1).coerceAtMost(roundCards.size)} / ${roundCards.size} • Best $bestScore pts"
                            },
                            style = MonoSmall,
                            color = Color(0xFF0F766E)
                        )
                    }

                    Surface(
                        shape = FullRoundedShape,
                        color = Color(0xFF1E1B4B),
                        border = BorderStroke(1.dp, Color(0xFFF4CA64))
                    ) {
                        Text(
                            text = "$totalScore PTS",
                            style = MonoSmall,
                            color = Color(0xFFFCE39D),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (quizFinished) {
                item {
                    val xp = (correctCount * 28 + totalScore / 5 + if (isDailyMode) 25 else 0).coerceAtLeast(15)
                    val coins = (correctCount * 15 + if (correctCount >= 4) 30 else 0 + if (isDailyMode) 20 else 0).coerceAtLeast(10)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.5.dp, Color(0xFF0F766E))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AppSpacing.GutterXl),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFC68A1E), modifier = Modifier.size(42.dp))
                            Text(
                                text = if (isDailyMode) "Match of the Day Complete!" else "Mystery Challenge Complete!",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "$correctCount / ${roundCards.size} Identified • $totalScore PTS",
                                style = MonoMedium,
                                color = Color(0xFF0F766E)
                            )
                            if (resultPattern.isNotEmpty()) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    resultPattern.forEach { ch ->
                                        val tileColor = when (ch) {
                                            'G' -> Color(0xFF16A34A)
                                            'Y' -> Color(0xFFEAB308)
                                            else -> Color(0xFFDC2626)
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(28.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(tileColor)
                                        )
                                    }
                                }
                            }
                            Surface(shape = FullRoundedShape, color = Tertiary95) {
                                Text(
                                    text = "+$xp XP • +$coins StepCoins earned!",
                                    style = MonoSmall,
                                    color = Tertiary10,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }
                            if (isDailyMode && dailySeedDate != null) {
                                Button(
                                    onClick = {
                                        val shareText = StepHubDailyGenerator.formatShareableDailyResult(
                                            dateStr = dailySeedDate,
                                            score = totalScore,
                                            correct = correctCount,
                                            total = roundCards.size,
                                            pattern = resultPattern
                                        )
                                        clipboard.setText(AnnotatedString(shareText))
                                        Toast.makeText(context, "Daily result copied to clipboard!", Toast.LENGTH_SHORT).show()
                                    },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E), contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Copy Shareable Result", fontWeight = FontWeight.Bold)
                                }
                            } else {
                                Button(
                                    onClick = { sessionSeed += 1 },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E), contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text("Play New 5 Cards", fontWeight = FontWeight.Bold)
                                }
                            }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .clip(FullRoundedShape)
                                    .clickable(onClick = onBackClick),
                                shape = FullRoundedShape,
                                color = SurfaceContainerLow,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("Back to StepHub", style = MaterialTheme.typography.labelLarge, color = OnSurface)
                                }
                            }
                        }
                    }
                }
            } else if (currentCard != null) {
                // 2. Masked StepCard (animated slide between cards + shake on miss + pop on reveal)
                item {
                    AnimatedContent(
                        targetState = currentIdx,
                        transitionSpec = {
                            (fadeIn(tween(240)) + slideInHorizontally(initialOffsetX = { it / 4 }) + scaleIn(initialScale = 0.94f)) togetherWith
                                (fadeOut(tween(180)) + slideOutHorizontally(targetOffsetX = { -it / 5 }))
                        },
                        label = "mystery_card_slide"
                    ) { idx ->
                        val card = roundCards.getOrNull(idx) ?: currentCard
                        StepCardView(
                            card = card,
                            hideIdentity = !roundResolved,
                            revealLeagueHint = leagueHintUsed,
                            revealClubHint = clubHintUsed,
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    scaleX = mysteryPop.value
                                    scaleY = mysteryPop.value
                                    translationX = wrongGuessShake
                                }
                        )
                    }
                }

                // 3. Progressive Hints + Lives Strip
                if (!roundResolved) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(FullRoundedShape)
                                    .clickable(enabled = !leagueHintUsed) {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        leagueHintUsed = true
                                    },
                                shape = FullRoundedShape,
                                color = if (leagueHintUsed) SurfaceContainer else Secondary95,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = Secondary, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = if (leagueHintUsed) " ${currentCard.league}" else " League (-10)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Secondary10,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(FullRoundedShape)
                                    .clickable(enabled = !clubHintUsed) {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        clubHintUsed = true
                                    },
                                shape = FullRoundedShape,
                                color = if (clubHintUsed) SurfaceContainer else Secondary95,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Rounded.Lightbulb, contentDescription = null, tint = Secondary, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = if (clubHintUsed) " ${currentCard.club}" else " Club (-15)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Secondary10,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 4. Live Player Search Dropdown
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Worth +$potentialPoints pts",
                                    style = MonoSmall,
                                    color = Tertiary
                                )
                                Text(
                                    text = "$guessesLeft guess${if (guessesLeft == 1) "" else "es"} left",
                                    style = MonoSmall,
                                    color = if (guessesLeft == 1) Primary else OnSurfaceVariant
                                )
                            }

                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                placeholder = { Text("Type footballer name...") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (searchQuery.isNotEmpty()) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Clear",
                                            modifier = Modifier
                                                .size(18.dp)
                                                .clickable { searchQuery = "" }
                                        )
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = SurfaceContainerLowest,
                                    unfocusedContainerColor = SurfaceContainerLowest,
                                    focusedBorderColor = Color(0xFF0F766E),
                                    unfocusedBorderColor = OutlineVariant
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            AnimatedVisibility(visible = searchMatches.isNotEmpty()) {
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 220.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    color = SurfaceContainerLowest,
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        searchMatches.forEachIndexed { idx, candidate ->
                                            if (idx > 0) HorizontalDivider(color = OutlineVariant.copy(alpha = 0.5f))
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable { submitPlayerGuess(candidate) }
                                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = candidate.displayName,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = OnSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = candidate.subtitle,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = OnSurfaceVariant,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                Icon(Icons.Rounded.NorthWest, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Give up & reveal player",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = OnSurfaceVariant,
                                    modifier = Modifier
                                        .clip(FullRoundedShape)
                                        .clickable {
                                            roundResolved = true
                                            roundWon = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                } else {
                    // 5. Round Result & Next CTA
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = if (roundWon) Tertiary95 else Primary95,
                            border = BorderStroke(1.2.dp, if (roundWon) Tertiary else Primary)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (roundWon) {
                                        "CORRECT! ${currentCard.name} (+$potentialPoints PTS)"
                                    } else {
                                        "It was ${currentCard.name} (${currentCard.club})!"
                                    },
                                    style = MonoSmall,
                                    color = if (roundWon) Tertiary10 else Primary10,
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = { nextOrFinish() },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E), contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(46.dp)
                                ) {
                                    Text(
                                        text = if (currentIdx + 1 >= roundCards.size) "Finish Challenge" else "Next Card →",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        CelebrationConfettiOverlay(triggerKey = confettiTrigger)
    }
}

private data class MysterySearchCandidate(
    val normKey: String,
    val displayName: String,
    val subtitle: String,
    val searchBlob: String,
    val cardId: Int?
)

private fun normalizeSearch(text: String): String {
    val decomposed = Normalizer.normalize(text.trim().lowercase(), Normalizer.Form.NFD)
    return decomposed.replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
}
