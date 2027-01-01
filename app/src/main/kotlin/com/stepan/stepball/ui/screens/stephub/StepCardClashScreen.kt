package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCardStatType
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.FlipStepCard
import com.stepan.stepball.ui.components.StepCardClashArenaBackground
import com.stepan.stepball.ui.components.StepCardMiniTile
import com.stepan.stepball.ui.components.StepCardView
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
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlin.random.Random

private data class ClashRoundResult(
    val stat: StepCardStatType,
    val myValue: Int,
    val aiValue: Int,
    val outcome: Int // 1 = win, 0 = draw, -1 = loss
)

/**
 * StepHub VIP Mode: StepCard Clash — 5-round Top-Trumps style stat duel!
 * Play using a Fair Random Draft or your own StepCard Binder, pick a card from your hand,
 * and tap any of its 6 attributes (ATK/CRE/TEC/DEF/PHY/IMP) to battle the AI's hidden card.
 */
@Composable
fun StepCardClashScreen(
    catalog: List<StepCard>,
    collectionState: StepCardCollectionState,
    onMatchFinished: (won: Boolean, myScore: Int, aiScore: Int, xpEarned: Int, coinsEarned: Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val ownedCards = remember(catalog, collectionState.ownedCardCounts) {
        catalog.filter { (collectionState.ownedCardCounts[it.id] ?: 0) > 0 }
    }
    val canUseBinder = ownedCards.size >= 5

    var useBinderDeck by remember { mutableStateOf(false) }
    var matchSeed by remember { mutableIntStateOf(0) }

    val (myHand, aiHand) = remember(catalog, ownedCards, useBinderDeck, matchSeed) {
        val rng = Random(System.nanoTime() + matchSeed * 7919L)
        val shuffledCatalog = catalog.shuffled(rng)
        val playerCards = if (useBinderDeck && ownedCards.size >= 5) {
            ownedCards.shuffled(rng).take(5)
        } else {
            shuffledCatalog.take(5)
        }
        val playerIds = playerCards.map { it.id }.toSet()
        val opponentPool = shuffledCatalog.filter { it.id !in playerIds }.ifEmpty { shuffledCatalog }
        val opponentCards = opponentPool.take(5)
        playerCards to opponentCards
    }

    var roundIndex by remember(matchSeed, useBinderDeck) { mutableIntStateOf(0) }
    var usedCardIndices by remember(matchSeed, useBinderDeck) { mutableStateOf<Set<Int>>(emptySet()) }
    var selectedHandIndex by remember(matchSeed, useBinderDeck) { mutableIntStateOf(0) }
    var myScore by remember(matchSeed, useBinderDeck) { mutableIntStateOf(0) }
    var aiScore by remember(matchSeed, useBinderDeck) { mutableIntStateOf(0) }
    var activeRoundResult by remember(matchSeed, useBinderDeck) { mutableStateOf<ClashRoundResult?>(null) }
    var matchEnded by remember(matchSeed, useBinderDeck) { mutableStateOf(false) }
    var rewardRecorded by remember(matchSeed, useBinderDeck) { mutableStateOf(false) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var lossShakeKey by remember { mutableIntStateOf(0) }

    val cardLunge = remember { Animatable(0f) }
    val scorePop = remember { Animatable(1f) }
    val shakeOffset = rememberWrongAnswerShakeOffset(lossShakeKey)

    LaunchedEffect(activeRoundResult) {
        if (activeRoundResult != null) {
            cardLunge.animateTo(-18f, tween(110, easing = FastOutSlowInEasing))
            cardLunge.animateTo(0f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
            if (activeRoundResult?.outcome == -1) {
                lossShakeKey += 1
            } else if (activeRoundResult?.outcome == 1) {
                scorePop.snapTo(1.22f)
                scorePop.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
            }
        }
    }

    val currentMyCard = myHand.getOrNull(selectedHandIndex) ?: myHand.firstOrNull()
    val currentAiCard = aiHand.getOrNull(roundIndex) ?: aiHand.firstOrNull()

    fun triggerClash(stat: StepCardStatType) {
        if (activeRoundResult != null || matchEnded || currentMyCard == null || currentAiCard == null) return
        val myVal = currentMyCard.stats.valueOf(stat)
        val aiVal = currentAiCard.stats.valueOf(stat)
        val outcome = when {
            myVal > aiVal -> 1
            myVal < aiVal -> -1
            else -> 0
        }
        if (outcome >= 0) {
            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
        } else {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        }
        if (outcome == 1) myScore += 1
        if (outcome == -1) aiScore += 1
        usedCardIndices = usedCardIndices + selectedHandIndex
        activeRoundResult = ClashRoundResult(stat, myVal, aiVal, outcome)
    }

    fun advanceRound() {
        val nextRound = roundIndex + 1
        if (nextRound >= 5 || usedCardIndices.size >= myHand.size) {
            matchEnded = true
            if (!rewardRecorded) {
                rewardRecorded = true
                val won = myScore > aiScore
                val draw = myScore == aiScore
                if (won) confettiTrigger += 1
                val xp = when {
                    won -> 120
                    draw -> 60
                    else -> 35
                }
                val coins = when {
                    won -> 65
                    draw -> 30
                    else -> 15
                }
                onMatchFinished(won, myScore, aiScore, xp, coins)
            }
        } else {
            roundIndex = nextRound
            activeRoundResult = null
            val nextAvailable = myHand.indices.firstOrNull { it !in usedCardIndices } ?: 0
            selectedHandIndex = nextAvailable
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        StepCardClashArenaBackground(modifier = Modifier.fillMaxSize())
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            // 1. Top Bar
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
                            text = "StepCard Clash",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Text(
                            text = "Round ${(roundIndex + 1).coerceAtMost(5)} / 5",
                            style = MonoSmall,
                            color = Color(0xFF1D4ED8)
                        )
                    }

                    // Live Score Pill
                    Surface(
                        modifier = Modifier.graphicsLayer {
                            scaleX = scorePop.value
                            scaleY = scorePop.value
                        },
                        shape = FullRoundedShape,
                        color = Color(0xFF0F2D6B),
                        border = BorderStroke(1.dp, Color(0xFF60A5FA))
                    ) {
                        Text(
                            text = "YOU $myScore - $aiScore AI",
                            style = MonoSmall,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // 2. Deck Mode Selector (before first clash)
            if (roundIndex == 0 && activeRoundResult == null && !matchEnded) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = FullRoundedShape,
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(false to "Fair Random Draft", true to if (canUseBinder) "My Binder (${ownedCards.size})" else "Binder (Need 5)").forEach { (isBinder, label) ->
                                val selected = useBinderDeck == isBinder
                                val enabled = !isBinder || canUseBinder
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(FullRoundedShape)
                                        .background(if (selected) Color(0xFF1D4ED8) else Color.Transparent)
                                        .clickable(enabled = enabled) { useBinderDeck = isBinder }
                                        .padding(vertical = 8.dp, horizontal = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = when {
                                            selected -> Color.White
                                            enabled -> OnSurfaceVariant
                                            else -> OnSurfaceVariant.copy(alpha = 0.45f)
                                        },
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (matchEnded) {
                // Match Summary Card
                item {
                    val won = myScore > aiScore
                    val draw = myScore == aiScore
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.5.dp, if (won) Tertiary else if (draw) Color(0xFFC68A1E) else Primary)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AppSpacing.GutterXl),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .clip(CircleShape)
                                    .background(if (won) Tertiary95 else if (draw) Secondary95 else Primary95),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (won) Tertiary else if (draw) Color(0xFFB57614) else Primary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                            Text(
                                text = when {
                                    won -> "CLASH VICTORY!"
                                    draw -> "HARD-FOUGHT DRAW!"
                                    else -> "AI TAKES THE CLASH"
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Final Score: YOU $myScore — $aiScore AI",
                                style = MonoMedium,
                                color = OnSurfaceVariant
                            )
                            val rewardSummary = when {
                                won -> "+120 XP • +65 StepCoins earned!"
                                draw -> "+60 XP • +30 StepCoins earned!"
                                else -> "+35 XP • +15 StepCoins earned!"
                            }
                            Surface(
                                shape = FullRoundedShape,
                                color = Tertiary95
                            ) {
                                Text(
                                    text = rewardSummary,
                                    style = MonoSmall,
                                    color = Tertiary10,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Button(
                                onClick = { matchSeed += 1 },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8), contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Play New Clash", fontWeight = FontWeight.Bold)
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
            } else if (currentMyCard != null && currentAiCard != null) {
                // 3. Opponent Card (flips open once stat is picked)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "OPPONENT CARD",
                            style = MonoSmall,
                            color = OnSurfaceVariant
                        )
                        FlipStepCard(
                            card = currentAiCard,
                            revealed = activeRoundResult != null,
                            compact = true,
                            highlightedStat = activeRoundResult?.stat,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // 4. Live Clash Outcome Banner + Next Round CTA
                item {
                    AnimatedVisibility(visible = activeRoundResult != null) {
                        activeRoundResult?.let { res ->
                            val bg = when (res.outcome) {
                                1 -> Tertiary95
                                -1 -> Primary95
                                else -> Secondary95
                            }
                            val fg = when (res.outcome) {
                                1 -> Tertiary10
                                -1 -> Primary10
                                else -> Secondary10
                            }
                            val headline = when (res.outcome) {
                                1 -> "ROUND WON! ${res.stat.fullName}: ${res.myValue} vs ${res.aiValue}"
                                -1 -> "ROUND LOST! ${res.stat.fullName}: ${res.myValue} vs ${res.aiValue}"
                                else -> "DRAW! ${res.stat.fullName}: ${res.myValue} vs ${res.aiValue}"
                            }
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(18.dp),
                                color = bg,
                                border = BorderStroke(1.2.dp, fg.copy(alpha = 0.35f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = headline,
                                        style = MonoSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = fg,
                                        textAlign = TextAlign.Center
                                    )
                                    // Animated Head-to-Head Stat Power Comparison Bars
                                    val myBar by animateFloatAsState(
                                        targetValue = (res.myValue / 100f).coerceIn(0f, 1f),
                                        animationSpec = tween(420, easing = FastOutSlowInEasing),
                                        label = "clash_my_bar"
                                    )
                                    val aiBar by animateFloatAsState(
                                        targetValue = (res.aiValue / 100f).coerceIn(0f, 1f),
                                        animationSpec = tween(420, easing = FastOutSlowInEasing),
                                        label = "clash_ai_bar"
                                    )
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text("YOU (${res.myValue})", style = MonoSmall, color = Tertiary10)
                                            Text("AI (${res.aiValue})", style = MonoSmall, color = Primary10)
                                        }
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            LinearProgressIndicator(
                                                progress = { myBar },
                                                modifier = Modifier.weight(1f).height(8.dp).clip(FullRoundedShape),
                                                color = Tertiary,
                                                trackColor = Color.White.copy(alpha = 0.6f),
                                                strokeCap = StrokeCap.Round,
                                                gapSize = 0.dp,
                                                drawStopIndicator = {}
                                            )
                                            LinearProgressIndicator(
                                                progress = { aiBar },
                                                modifier = Modifier.weight(1f).height(8.dp).clip(FullRoundedShape),
                                                color = Primary,
                                                trackColor = Color.White.copy(alpha = 0.6f),
                                                strokeCap = StrokeCap.Round,
                                                gapSize = 0.dp,
                                                drawStopIndicator = {}
                                            )
                                        }
                                    }
                                    Button(
                                        onClick = { advanceRound() },
                                        shape = FullRoundedShape,
                                        colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp)
                                    ) {
                                        Text(
                                            text = if (roundIndex >= 4) "See Final Results" else "Next Round →",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (activeRoundResult == null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = FullRoundedShape,
                            color = Color(0xFFDBEAFE),
                            border = BorderStroke(1.dp, Color(0xFF93C5FD))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = Color(0xFF1D4ED8), modifier = Modifier.size(16.dp))
                                Text(
                                    text = " Pick a card below, then tap any stat to challenge!",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0A1C47),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // 5. Your Active StepCard (interactive stat buttons!)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "YOUR ACTIVE CARD (TAP A STAT)",
                            style = MonoSmall,
                            color = Primary
                        )
                        StepCardView(
                            card = currentMyCard,
                            highlightedStat = activeRoundResult?.stat,
                            onStatClick = if (activeRoundResult == null) { stat -> triggerClash(stat) } else null,
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    translationY = cardLunge.value
                                    translationX = shakeOffset
                                }
                        )
                    }
                }

                // 6. Your 5-Card Hand Selector
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "YOUR HAND (${myHand.size - usedCardIndices.size} LEFT)",
                            style = MonoSmall,
                            color = OnSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            myHand.forEachIndexed { idx, card ->
                                StepCardMiniTile(
                                    card = card,
                                    selected = idx == selectedHandIndex,
                                    used = idx in usedCardIndices,
                                    onClick = {
                                        if (activeRoundResult == null && idx !in usedCardIndices) {
                                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                            selectedHandIndex = idx
                                        }
                                    },
                                    modifier = Modifier.weight(1f)
                                )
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
