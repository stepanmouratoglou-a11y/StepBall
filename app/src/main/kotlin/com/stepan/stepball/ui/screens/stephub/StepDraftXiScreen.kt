package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsSoccer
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.data.StepCardRepository
import com.stepan.stepball.model.DraftFormation
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.StepCardMiniTile
import com.stepan.stepball.ui.components.StepCardView
import com.stepan.stepball.ui.components.StepDraftPitchBackground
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
import kotlinx.coroutines.delay
import kotlin.random.Random

const val DRAFT_MATCH_DURATION_SECONDS = 60

enum class DraftTactic(val label: String, val atkMod: Double, val defMod: Double) {
    DEFENSIVE("Park Bus", atkMod = -0.05, defMod = +0.06),
    BALANCED("Balanced", atkMod = 0.0, defMod = 0.0),
    ATTACKING("All-Out", atkMod = +0.06, defMod = -0.05)
}

enum class DraftEventTone { MY_GOAL, RIVAL_GOAL, SAVE_OR_WOODWORK, CARD_OR_VAR, CHANCE }

data class DraftMatchEvent(
    val id: Int,
    val minute: Int,
    val text: String,
    val tone: DraftEventTone
)

private data class DraftSimResult(
    val myGoals: Int,
    val rivalGoals: Int,
    val myShots: Int,
    val rivalShots: Int,
    val myPossessionPct: Int,
    val rivalName: String,
    val rivalScore: Int,
    val draftScore: Int,
    val events: List<DraftMatchEvent>
)

/**
 * Pure procedural event generator for StepDraft XI (zero hardcoded fixed scripts).
 * Uses real drafted players' ATK/CRE/TEC/DEF/PHY/IMP stats, squad chemistry, and active tactic
 * against a high-rated Rival XI so every 60-second match plays out completely differently.
 */
object DraftMatchEngine {
    private val rivalClubs = listOf(
        "Champions Select XI",
        "European Elite FC",
        "Continental Titans",
        "Super Cup All-Stars",
        "Royal Heritage XI",
        "Invincibles United"
    )

    fun buildRivalSquad(catalog: List<StepCard>, excludeIds: Set<Int>, random: Random): Pair<String, List<StepCard>> {
        val name = rivalClubs[random.nextInt(rivalClubs.size)]
        // Tougher opponent: draw primarily from the top half of the catalog by OVR
        val sorted = catalog.filter { it.id !in excludeIds }.sortedByDescending { it.ovr }
        val elitePool = sorted.take((sorted.size * 0.65).toInt().coerceAtLeast(11)).ifEmpty { catalog }
        val rivalXi = elitePool.shuffled(random).take(11)
        return name to rivalXi
    }

    fun computeRivalPower(rivalXi: List<StepCard>, random: Random): Int {
        val avgOvr = if (rivalXi.isEmpty()) 80 else rivalXi.sumOf { it.ovr } / rivalXi.size
        val rivalChem = (StepCardRepository.computeDraftChemistry(rivalXi) + random.nextInt(25, 45)).coerceIn(60, 96)
        return avgOvr + rivalChem
    }

    data class TickOutput(
        val event: DraftMatchEvent?,
        val myGoalDelta: Int = 0,
        val rivalGoalDelta: Int = 0,
        val myShotDelta: Int = 0,
        val rivalShotDelta: Int = 0,
        val ballZone: Float // 0f = rival goal, 0.5f = midfield, 1f = my goal
    )

    fun simulateStep(
        minute: Int,
        eventId: Int,
        mySquad: List<StepCard>,
        rivalSquad: List<StepCard>,
        myDraftScore: Int,
        rivalPower: Int,
        tactic: DraftTactic,
        teamTalkActive: Boolean,
        random: Random
    ): TickOutput {
        val myAtk = mySquad.filter { it.position == "FWD" || it.position == "MID" }
            .ifEmpty { mySquad }
        val myDef = mySquad.filter { it.position == "DEF" || it.position == "MID" }
            .ifEmpty { mySquad }
        val myGk = mySquad.firstOrNull { it.position == "GK" } ?: mySquad.first()
        val rivalAtk = rivalSquad.filter { it.position == "FWD" || it.position == "MID" }
            .ifEmpty { rivalSquad }
        val rivalGk = rivalSquad.firstOrNull { it.position == "GK" } ?: rivalSquad.firstOrNull()

        val boost = if (teamTalkActive) 0.045 else 0.0
        // Harder difficulty: equal power slightly favors rival unless user builds strong chemistry & OVR
        val powerDiff = (myDraftScore - rivalPower) / 140.0
        val myAttackEdge = (powerDiff + tactic.atkMod + boost).coerceIn(-0.14, 0.16)
        val myDefenseEdge = (powerDiff + tactic.defMod + boost).coerceIn(-0.14, 0.16)

        val ballBias = (0.5 - (myAttackEdge * 1.4)).toFloat().coerceIn(0.18f, 0.82f)
        val jitterZone = (ballBias + (random.nextFloat() - 0.5f) * 0.42f).coerceIn(0.08f, 0.92f)

        // ~32% chance of a notable match event on any given 1-second tick (~16-22 events per 60s match)
        if (random.nextDouble() > 0.32) {
            return TickOutput(event = null, ballZone = jitterZone)
        }

        val myStriker = weightedPick(myAtk, random) { it.stats.atk + it.stats.imp / 2 }
        val myCreator = weightedPick(mySquad.filter { it.id != myStriker.id }.ifEmpty { mySquad }, random) { it.stats.cre + it.stats.tec }
        val myDefender = weightedPick(myDef, random) { it.stats.def + it.stats.phy }
        val rivalStriker = if (rivalAtk.isNotEmpty()) weightedPick(rivalAtk, random) { it.stats.atk } else null
        val rivalStrikerName = rivalStriker?.shortName ?: "Rival Striker"
        val rivalGkName = rivalGk?.shortName ?: "Rival Keeper"

        val roll = random.nextDouble()
        val myGoalProb = (0.14 + myAttackEdge * 0.55).coerceIn(0.05, 0.26)
        val rivalGoalProb = (0.15 - myDefenseEdge * 0.55).coerceIn(0.06, 0.27)
        val myChanceProb = 0.22
        val rivalChanceProb = 0.21

        return when {
            roll < myGoalProb -> {
                val templates = listOf(
                    "⚽ GOAL! ${myStriker.shortName} rifles a rocket into the top corner from ${myCreator.shortName}'s pass!",
                    "⚽ GOAL! Clinical low finish by ${myStriker.shortName} after a sharp one-two with ${myCreator.shortName}!",
                    "⚽ GOAL! ${myStriker.shortName} curls a stunning strike past $rivalGkName!",
                    "⚽ GOAL! Bullet header by ${myStriker.shortName} off a whipped cross from ${myCreator.shortName}!",
                    "⚽ GOAL! Ice-cold penalty conversion by ${myStriker.shortName} — keeper sent the wrong way!",
                    "⚽ GOAL! Counter-attack perfection — ${myCreator.shortName} splits the line and ${myStriker.shortName} buries it!"
                )
                TickOutput(
                    event = DraftMatchEvent(eventId, minute, templates[random.nextInt(templates.size)], DraftEventTone.MY_GOAL),
                    myGoalDelta = 1,
                    myShotDelta = 1,
                    ballZone = 0.06f
                )
            }
            roll < myGoalProb + rivalGoalProb -> {
                val templates = listOf(
                    "🥅 GOAL CONCEDED! $rivalStrikerName sneaks past ${myDefender.shortName} and beats ${myGk.shortName}.",
                    "🥅 GOAL CONCEDED! Brutal volley from $rivalStrikerName leaves ${myGk.shortName} no chance.",
                    "🥅 GOAL CONCEDED! Deflected strike off a corner by $rivalStrikerName finds the bottom corner.",
                    "🥅 GOAL CONCEDED! Fast break by $rivalStrikerName punishes space behind ${myDefender.shortName}."
                )
                TickOutput(
                    event = DraftMatchEvent(eventId, minute, templates[random.nextInt(templates.size)], DraftEventTone.RIVAL_GOAL),
                    rivalGoalDelta = 1,
                    rivalShotDelta = 1,
                    ballZone = 0.94f
                )
            }
            roll < myGoalProb + rivalGoalProb + myChanceProb -> {
                val templates = listOf(
                    "🔥 SO CLOSE! ${myStriker.shortName} rattles the crossbar from 20 yards!",
                    "🎯 Big chance! ${myCreator.shortName} threads it through — $rivalGkName makes a reflex save on ${myStriker.shortName}!",
                    "⚡ ${myStriker.shortName} dances past two markers and forces a diving stop from $rivalGkName!",
                    "🚩 VAR DRAMA! ${myStriker.shortName} taps it in, but VAR rules it offside by inches!"
                )
                val isVar = templates.last()
                val chosen = templates[random.nextInt(templates.size)]
                TickOutput(
                    event = DraftMatchEvent(
                        eventId,
                        minute,
                        chosen,
                        if (chosen == isVar) DraftEventTone.CARD_OR_VAR else DraftEventTone.CHANCE
                    ),
                    myShotDelta = 1,
                    ballZone = 0.16f
                )
            }
            roll < myGoalProb + rivalGoalProb + myChanceProb + rivalChanceProb -> {
                val templates = listOf(
                    "🧤 WORLD-CLASS SAVE! ${myGk.shortName} tips $rivalStrikerName's curler onto the post!",
                    "🛡️ Heroic goal-line block by ${myDefender.shortName} denies $rivalStrikerName!",
                    "🧤 ${myGk.shortName} charges out bravely to smother $rivalStrikerName 1-on-1!",
                    "💨 $rivalStrikerName drags a dangerous shot inches wide of ${myGk.shortName}'s post!"
                )
                TickOutput(
                    event = DraftMatchEvent(eventId, minute, templates[random.nextInt(templates.size)], DraftEventTone.SAVE_OR_WOODWORK),
                    rivalShotDelta = 1,
                    ballZone = 0.84f
                )
            }
            else -> {
                val templates = listOf(
                    "🟨 Tactical yellow card for ${myDefender.shortName} to halt a dangerous rival counter.",
                    "💪 ${myDefender.shortName} wins a thunderous aerial duel to spark possession.",
                    "🎩 Silky nutmeg by ${myCreator.shortName} in midfield lifts the crowd!",
                    "📣 Corner won! ${myCreator.shortName} whips it in, cleared at the near post.",
                    "🟨 Rival midfielder booked for hauling down ${myStriker.shortName} on the break!"
                )
                val chosen = templates[random.nextInt(templates.size)]
                TickOutput(
                    event = DraftMatchEvent(
                        eventId,
                        minute,
                        chosen,
                        if (chosen.startsWith("🟨")) DraftEventTone.CARD_OR_VAR else DraftEventTone.CHANCE
                    ),
                    ballZone = jitterZone
                )
            }
        }
    }

    private fun weightedPick(cards: List<StepCard>, random: Random, weightFn: (StepCard) -> Int): StepCard {
        val total = cards.sumOf { weightFn(it).coerceAtLeast(1) }
        var target = random.nextInt(total)
        for (card in cards) {
            target -= weightFn(card).coerceAtLeast(1)
            if (target < 0) return card
        }
        return cards.first()
    }
}

/**
 * StepHub VIP Mode: StepDraft XI — Pick a formation, draft 11 StepCards (1 of 3 per slot),
 * build high Club/Nation/League Chemistry, and manage a live 60-second randomized match
 * with real-time tactics, live animated pitch tracker, and dynamic procedural match events!
 */
@Composable
fun StepDraftXiScreen(
    catalog: List<StepCard>,
    bestDraftScore: Int,
    onDraftMatchFinished: (draftScore: Int, won: Boolean, draw: Boolean, goalsConceded: Int, xpEarned: Int, coinsEarned: Int) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current

    var formation by remember { mutableStateOf(DraftFormation.F_433) }
    var draftSession by remember { mutableIntStateOf(0) }
    var draftedBySlot by remember(formation, draftSession) { mutableStateOf<Map<Int, StepCard>>(emptyMap()) }
    var pickingSlotIndex by remember(formation, draftSession) { mutableStateOf<Int?>(null) }
    var slotOptionsCache by remember(formation, draftSession) { mutableStateOf<Map<Int, List<StepCard>>>(emptyMap()) }
    var lastDraftedSlot by remember(formation, draftSession) { mutableIntStateOf(-1) }

    // Live 60-second match state
    var isSimulating by remember(formation, draftSession) { mutableStateOf(false) }
    var secondsRemaining by remember(formation, draftSession) { mutableIntStateOf(DRAFT_MATCH_DURATION_SECONDS) }
    var matchMinute by remember(formation, draftSession) { mutableIntStateOf(0) }
    var myGoals by remember(formation, draftSession) { mutableIntStateOf(0) }
    var rivalGoals by remember(formation, draftSession) { mutableIntStateOf(0) }
    var myShots by remember(formation, draftSession) { mutableIntStateOf(0) }
    var rivalShots by remember(formation, draftSession) { mutableIntStateOf(0) }
    var rivalName by remember(formation, draftSession) { mutableStateOf("Champions Select XI") }
    var rivalPower by remember(formation, draftSession) { mutableIntStateOf(165) }
    var activeTactic by remember(formation, draftSession) { mutableStateOf(DraftTactic.BALANCED) }
    var teamTalkUsed by remember(formation, draftSession) { mutableStateOf(false) }
    var teamTalkActiveTicks by remember(formation, draftSession) { mutableIntStateOf(0) }
    var ballZoneTarget by remember(formation, draftSession) { mutableFloatStateOf(0.5f) }
    var liveEvents by remember(formation, draftSession) { mutableStateOf<List<DraftMatchEvent>>(emptyList()) }
    var simResult by remember(formation, draftSession) { mutableStateOf<DraftSimResult?>(null) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    val animatedBallZone by animateFloatAsState(
        targetValue = ballZoneTarget,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessLow),
        label = "draft_ball_zone"
    )
    val scoreBounce = remember { Animatable(1f) }
    val slotPopScale = remember { Animatable(1f) }

    val slotPositions = formation.slotPositions
    val draftedList = draftedBySlot.values.toList()
    val avgOvr = if (draftedList.isEmpty()) 0 else draftedList.sumOf { it.ovr } / draftedList.size
    val chemistry = remember(draftedList) { StepCardRepository.computeDraftChemistry(draftedList) }
    val draftScore = avgOvr + chemistry
    val isSquadComplete = draftedBySlot.size == 11

    val animatedOvrProgress by animateFloatAsState(
        targetValue = (avgOvr / 95f).coerceIn(0f, 1f),
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "draft_ovr_bar"
    )
    val animatedChemProgress by animateFloatAsState(
        targetValue = (chemistry / 100f).coerceIn(0f, 1f),
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "draft_chem_bar"
    )

    LaunchedEffect(lastDraftedSlot) {
        if (lastDraftedSlot >= 0) {
            slotPopScale.snapTo(0.84f)
            slotPopScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }

    LaunchedEffect(myGoals, rivalGoals) {
        if (myGoals > 0 || rivalGoals > 0) {
            scoreBounce.snapTo(1.22f)
            scoreBounce.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        }
    }

    fun openPickerForSlot(slotIdx: Int) {
        if (slotIdx in draftedBySlot || isSimulating || simResult != null) return
        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
        if (slotIdx !in slotOptionsCache) {
            val requiredPos = slotPositions[slotIdx]
            val usedIds = draftedBySlot.values.map { it.id }.toSet()
            val rng = Random(System.nanoTime() + slotIdx * 997L)
            val exactPosPool = catalog.filter { it.position == requiredPos && it.id !in usedIds }.shuffled(rng)
            val fallbackPool = catalog.filter { it.id !in usedIds }.shuffled(rng)
            val options = (exactPosPool + fallbackPool).distinctBy { it.id }.take(3)
            slotOptionsCache = slotOptionsCache + (slotIdx to options)
        }
        pickingSlotIndex = slotIdx
    }

    // Real-time 60-second randomized match simulation (1 real second = 1.5 match minutes -> 60s = 90')
    LaunchedEffect(isSimulating) {
        if (!isSimulating) return@LaunchedEffect
        val rng = Random(System.nanoTime())
        val myIds = draftedList.map { it.id }.toSet()
        val (genRivalName, rivalXi) = DraftMatchEngine.buildRivalSquad(catalog, myIds, rng)
        val genRivalPower = DraftMatchEngine.computeRivalPower(rivalXi, rng)

        rivalName = genRivalName
        rivalPower = genRivalPower
        myGoals = 0
        rivalGoals = 0
        myShots = 0
        rivalShots = 0
        secondsRemaining = DRAFT_MATCH_DURATION_SECONDS
        matchMinute = 0
        liveEvents = listOf(
            DraftMatchEvent(0, 1, "🏟️ Kick-off! Your Draft XI ($draftScore) vs $genRivalName ($genRivalPower)!", DraftEventTone.CHANCE)
        )

        var eventCounter = 1
        var myPossessionSamples = 0
        for (sec in 1..DRAFT_MATCH_DURATION_SECONDS) {
            delay(1_000L)
            secondsRemaining = DRAFT_MATCH_DURATION_SECONDS - sec
            val currentMin = ((sec * 90) / DRAFT_MATCH_DURATION_SECONDS).coerceIn(1, 90)
            matchMinute = currentMin

            val talkActive = teamTalkActiveTicks > 0
            if (talkActive) teamTalkActiveTicks -= 1

            val step = DraftMatchEngine.simulateStep(
                minute = currentMin,
                eventId = eventCounter,
                mySquad = draftedList,
                rivalSquad = rivalXi,
                myDraftScore = draftScore,
                rivalPower = genRivalPower,
                tactic = activeTactic,
                teamTalkActive = talkActive,
                random = rng
            )
            ballZoneTarget = step.ballZone
            if (step.ballZone < 0.5f) myPossessionSamples += 1

            if (step.myGoalDelta > 0) {
                myGoals += step.myGoalDelta
                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
            }
            if (step.rivalGoalDelta > 0) {
                rivalGoals += step.rivalGoalDelta
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            myShots += step.myShotDelta
            rivalShots += step.rivalShotDelta

            step.event?.let { ev ->
                eventCounter += 1
                liveEvents = listOf(ev) + liveEvents
            }
        }

        val won = myGoals > rivalGoals
        val draw = myGoals == rivalGoals
        if (won) confettiTrigger += 1

        val possPct = ((myPossessionSamples.toFloat() / DRAFT_MATCH_DURATION_SECONDS) * 100f)
            .toInt()
            .coerceIn(32, 68)

        simResult = DraftSimResult(
            myGoals = myGoals,
            rivalGoals = rivalGoals,
            myShots = myShots,
            rivalShots = rivalShots,
            myPossessionPct = possPct,
            rivalName = genRivalName,
            rivalScore = genRivalPower,
            draftScore = draftScore,
            events = liveEvents
        )
        isSimulating = false

        val xp = when {
            won -> 160
            draw -> 85
            else -> 40
        }
        val coins = when {
            won -> 85
            draw -> 40
            else -> 20
        }
        onDraftMatchFinished(draftScore, won, draw, rivalGoals, xp, coins)
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        StepDraftPitchBackground(modifier = Modifier.fillMaxSize())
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
                            text = "StepDraft XI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Text(
                            text = if (isSimulating) {
                                "LIVE ${matchMinute}' • ${secondsRemaining}s left"
                            } else {
                                "Best Draft: $bestDraftScore • ${draftedBySlot.size}/11 Picked"
                            },
                            style = MonoSmall,
                            color = if (isSimulating) Primary else Tertiary
                        )
                    }

                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(enabled = !isSimulating) { draftSession += 1 },
                        shape = CircleShape,
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset Draft", tint = if (isSimulating) OnSurfaceVariant.copy(alpha = 0.4f) else OnSurface, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // 2. Formation Switcher (while drafting)
            if (!isSimulating && simResult == null) {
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
                            DraftFormation.entries.forEach { form ->
                                val selected = formation == form
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(FullRoundedShape)
                                        .background(if (selected) Tertiary else Color.Transparent)
                                        .clickable { formation = form }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = form.id,
                                        style = MonoSmall,
                                        color = if (selected) Color.White else OnSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Squad OVR & Chemistry Meters
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Squad OVR", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                                Text("$avgOvr", style = MonoSmall, color = Primary)
                            }
                            LinearProgressIndicator(
                                progress = { animatedOvrProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(FullRoundedShape),
                                color = Primary,
                                trackColor = Primary95,
                                strokeCap = StrokeCap.Round,
                                gapSize = 0.dp,
                                drawStopIndicator = {}
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Chemistry", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                                Text("$chemistry/100", style = MonoSmall, color = Tertiary)
                            }
                            LinearProgressIndicator(
                                progress = { animatedChemProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(FullRoundedShape),
                                color = Tertiary,
                                trackColor = Tertiary95,
                                strokeCap = StrokeCap.Round,
                                gapSize = 0.dp,
                                drawStopIndicator = {}
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = Secondary95,
                            border = BorderStroke(1.dp, Color(0xFFE6C27A))
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("POWER", style = MonoSmall.copy(fontSize = MaterialTheme.typography.labelSmall.fontSize), color = Secondary10)
                                Text("$draftScore", style = MonoMedium, color = Secondary10, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }
            }

            // 4. Live 60-Second Match Scoreboard, Animated Ball Momentum & Tactical Controls
            if (isSimulating || simResult != null) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = Color(0xFF0A2416),
                        border = BorderStroke(1.5.dp, if (isSimulating) Color(0xFF10C96F) else Color(0xFFF4CA64))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Top clock + timer bar
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = FullRoundedShape,
                                    color = if (isSimulating) Primary else Tertiary
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Timer, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                        Text(
                                            text = if (isSimulating) "${matchMinute}' • ${secondsRemaining}s" else "FULL TIME 90'",
                                            style = MonoSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                                Text(
                                    text = "Shots: $myShots - $rivalShots",
                                    style = MonoSmall,
                                    color = Color(0xFFA5F4B6)
                                )
                            }

                            // Animated Scoreboard
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .graphicsLayer {
                                        scaleX = scoreBounce.value
                                        scaleY = scoreBounce.value
                                    },
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("YOUR DRAFT XI", style = MonoSmall, color = Color(0xFFA5F4B6), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Power $draftScore", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                                }
                                Text(
                                    text = "$myGoals - $rivalGoals",
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFCE39D),
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                )
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(rivalName.uppercase(), style = MonoSmall, color = Color(0xFFFFB8B8), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Power $rivalPower", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
                                }
                            }

                            // Live Animated Pitch Radar (ball moves horizontally toward rival goal / your goal)
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color(0xFF0F5130))
                                    .border(1.dp, Color.White.copy(alpha = 0.28f), RoundedCornerShape(12.dp))
                            ) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val w = size.width
                                    val h = size.height
                                    drawLine(Color.White.copy(alpha = 0.35f), Offset(w * 0.5f, 0f), Offset(w * 0.5f, h), strokeWidth = 1.5.dp.toPx())
                                    drawCircle(Color.White.copy(alpha = 0.28f), radius = h * 0.34f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(1.2.dp.toPx()))

                                    // Left = Your Defense (1f), Right = Rival Goal (0f)
                                    val ballX = w * (1f - animatedBallZone).coerceIn(0.06f, 0.94f)
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color(0xFFFCE39D).copy(alpha = 0.65f), Color.Transparent),
                                            center = Offset(ballX, h * 0.5f),
                                            radius = 18.dp.toPx()
                                        ),
                                        radius = 18.dp.toPx(),
                                        center = Offset(ballX, h * 0.5f)
                                    )
                                    drawCircle(Color.White, radius = 6.dp.toPx(), center = Offset(ballX, h * 0.5f))
                                    drawCircle(Color(0xFF141112), radius = 2.5.dp.toPx(), center = Offset(ballX, h * 0.5f))
                                }
                            }

                            // Active Tactical Controls during the 60-second match!
                            if (isSimulating) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    DraftTactic.entries.forEach { tac ->
                                        val selected = activeTactic == tac
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(FullRoundedShape)
                                                .clickable {
                                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                                    activeTactic = tac
                                                },
                                            shape = FullRoundedShape,
                                            color = if (selected) Color(0xFFF4CA64) else Color.White.copy(alpha = 0.12f),
                                            border = BorderStroke(1.dp, if (selected) Color.White else Color.White.copy(alpha = 0.25f))
                                        ) {
                                            Text(
                                                text = tac.label,
                                                style = MonoSmall,
                                                color = if (selected) Color(0xFF2B1800) else Color.White,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                softWrap = false,
                                                modifier = Modifier.padding(vertical = 7.dp, horizontal = 4.dp)
                                            )
                                        }
                                    }
                                }

                                Button(
                                    enabled = !teamTalkUsed,
                                    onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        teamTalkUsed = true
                                        teamTalkActiveTicks = 12
                                        liveEvents = listOf(
                                            DraftMatchEvent(
                                                id = 9999,
                                                minute = matchMinute.coerceAtLeast(1),
                                                text = "🔥 MANAGER BOOST ACTIVATED! Your Draft XI surges forward for 12 seconds!",
                                                tone = DraftEventTone.MY_GOAL
                                            )
                                        ) + liveEvents
                                    },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF10C96F),
                                        contentColor = Color(0xFF00210C),
                                        disabledContainerColor = Color.White.copy(alpha = 0.15f),
                                        disabledContentColor = Color.White.copy(alpha = 0.6f)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(42.dp)
                                ) {
                                    Text(
                                        text = if (teamTalkActiveTicks > 0) "Manager Boost Active (${teamTalkActiveTicks}s)!" else if (teamTalkUsed) "Manager Boost Used" else "Activate Manager Boost (1×)",
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }

                // Final Results Summary Card
                simResult?.let { res ->
                    item {
                        val won = res.myGoals > res.rivalGoals
                        val draw = res.myGoals == res.rivalGoals
                        val xp = if (won) 160 else if (draw) 85 else 40
                        val coins = if (won) 85 else if (draw) 40 else 20
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.5.dp, if (won) Tertiary else if (draw) Color(0xFFC68A1E) else Primary)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AppSpacing.GutterLg),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = if (won) Tertiary else if (draw) Color(0xFFB57614) else Primary,
                                    modifier = Modifier.size(34.dp)
                                )
                                Text(
                                    text = if (won) "DRAFT XI VICTORY!" else if (draw) "HARD-FOUGHT DRAW!" else "RIVAL XI TAKES IT",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OnSurface
                                )
                                Text(
                                    text = "Possession ${res.myPossessionPct}% • Shots ${res.myShots}-${res.rivalShots}",
                                    style = MonoSmall,
                                    color = OnSurfaceVariant
                                )
                                Surface(shape = FullRoundedShape, color = Tertiary95) {
                                    Text(
                                        text = "+$xp XP • +$coins StepCoins earned!",
                                        style = MonoSmall,
                                        color = Tertiary10,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                                Button(
                                    onClick = { draftSession += 1 },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = Tertiary, contentColor = Color.White),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text("Start New Draft XI", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Live Procedural Match Commentary Feed
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "LIVE MATCH EVENTS (${liveEvents.size})",
                            style = MonoSmall,
                            color = OnSurfaceVariant
                        )
                        liveEvents.take(12).forEach { ev ->
                            val bg = when (ev.tone) {
                                DraftEventTone.MY_GOAL -> Tertiary95
                                DraftEventTone.RIVAL_GOAL -> Primary95
                                DraftEventTone.CARD_OR_VAR -> Secondary95
                                else -> SurfaceContainerLowest
                            }
                            val fg = when (ev.tone) {
                                DraftEventTone.MY_GOAL -> Tertiary10
                                DraftEventTone.RIVAL_GOAL -> Primary10
                                DraftEventTone.CARD_OR_VAR -> Secondary10
                                else -> OnSurface
                            }
                            AnimatedVisibility(
                                visible = true,
                                enter = fadeIn(tween(220)) + slideInVertically(initialOffsetY = { -16 })
                            ) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = bg,
                                    border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.7f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${ev.minute}'",
                                            style = MonoSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = fg
                                        )
                                        Text(
                                            text = ev.text,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = fg,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Interactive Tactical Pitch (always visible when drafting, compact summary below live match)
            if (!isSimulating && simResult == null) {
                item {
                    val pitchShape = RoundedCornerShape(24.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(pitchShape)
                            .border(1.5.dp, Color(0xFF86EFAC).copy(alpha = 0.65f), pitchShape)
                    ) {
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val w = size.width
                            val h = size.height
                            drawRect(
                                brush = Brush.verticalGradient(
                                    listOf(Color(0xFF0A4D2A), Color(0xFF0F6B3A), Color(0xFF0A4D2A))
                                )
                            )
                            val stripes = 7
                            val sh = h / stripes
                            for (i in 0 until stripes step 2) {
                                drawRect(
                                    color = Color.White.copy(alpha = 0.045f),
                                    topLeft = Offset(0f, i * sh),
                                    size = Size(w, sh)
                                )
                            }
                            val line = Color.White.copy(alpha = 0.25f)
                            val stroke = Stroke(width = 1.5.dp.toPx())
                            drawRect(color = line, topLeft = Offset(12f, 12f), size = Size(w - 24f, h - 24f), style = stroke)
                            drawLine(color = line, start = Offset(12f, h * 0.5f), end = Offset(w - 12f, h * 0.5f), strokeWidth = 1.5.dp.toPx())
                            drawCircle(color = line, radius = w * 0.14f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
                        }

                        val fwdRange = 0 until formation.fwdCount
                        val midRange = formation.fwdCount until (formation.fwdCount + formation.midCount)
                        val defRange = (formation.fwdCount + formation.midCount) until 10
                        val gkRange = 10..10

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            listOf(fwdRange, midRange, defRange, gkRange).forEach { range ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                                ) {
                                    range.forEach { slotIdx ->
                                        val picked = draftedBySlot[slotIdx]
                                        val baseMod = if (range == gkRange) Modifier.fillMaxWidth(0.32f) else Modifier.weight(1f)
                                        val popMod = if (slotIdx == lastDraftedSlot) {
                                            baseMod.graphicsLayer {
                                                scaleX = slotPopScale.value
                                                scaleY = slotPopScale.value
                                            }
                                        } else {
                                            baseMod
                                        }
                                        if (picked != null) {
                                            StepCardMiniTile(
                                                card = picked,
                                                onClick = {},
                                                modifier = popMod
                                            )
                                        } else {
                                            DraftEmptySlot(
                                                position = slotPositions[slotIdx],
                                                onClick = { openPickerForSlot(slotIdx) },
                                                modifier = baseMod
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Button(
                        enabled = isSquadComplete,
                        onClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            isSimulating = true
                        },
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Tertiary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Rounded.SportsSoccer, contentDescription = null, modifier = Modifier.size(18.dp))
                        Text(
                            text = if (isSquadComplete) " Kick Off 60s Live Match!" else " Draft ${11 - draftedBySlot.size} more player${if (11 - draftedBySlot.size == 1) "" else "s"} on pitch",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        CelebrationConfettiOverlay(triggerKey = confettiTrigger)
    }

    // Pick 1 of 3 StepCards Modal
    pickingSlotIndex?.let { slotIdx ->
        val options = slotOptionsCache[slotIdx].orEmpty()
        Dialog(
            onDismissRequest = { pickingSlotIndex = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(26.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "DRAFT YOUR ${slotPositions[slotIdx]}",
                                style = MonoSmall,
                                color = Tertiary
                            )
                            Text(
                                text = "Choose 1 of 3 StepCards",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                        }
                    }

                    items(options.size) { idx ->
                        val candidate = options[idx]
                        val chemAfter = StepCardRepository.computeDraftChemistry(draftedList + candidate)
                        val chemGain = (chemAfter - chemistry).coerceAtLeast(0)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (chemGain > 0) {
                                Surface(shape = FullRoundedShape, color = Tertiary95) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Tertiary, modifier = Modifier.size(12.dp))
                                        Text(
                                            text = "+$chemGain Chemistry Link",
                                            style = MonoSmall,
                                            color = Tertiary10
                                        )
                                    }
                                }
                            }
                            StepCardView(
                                card = candidate,
                                compact = true,
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    draftedBySlot = draftedBySlot + (slotIdx to candidate)
                                    lastDraftedSlot = slotIdx
                                    pickingSlotIndex = null
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DraftEmptySlot(
    position: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "draft_slot_pulse_$position")
    val pulseAlpha by infinite.animateFloat(
        initialValue = 0.42f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    val shape = RoundedCornerShape(14.dp)
    Surface(
        modifier = modifier
            .height(62.dp)
            .clip(shape)
            .clickable(onClick = onClick),
        shape = shape,
        color = Color.Black.copy(alpha = 0.28f),
        border = BorderStroke(1.2.dp, Color(0xFFFCE39D).copy(alpha = pulseAlpha))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Add,
                contentDescription = "Draft $position",
                tint = Color(0xFFFCE39D),
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = position,
                style = MonoSmall,
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
