package com.stepan.stepball.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.data.BallonGauntletQuestionBank
import com.stepan.stepball.data.GauntletEra
import com.stepan.stepball.data.GauntletQuestion
import com.stepan.stepball.model.StepHubTrophyRules
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.TrophyMetalTier
import com.stepan.stepball.ui.components.BallonGauntletBackground
import com.stepan.stepball.ui.components.StepHubTrophyArtwork
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlin.random.Random

private val GauntletCrimson = Color(0xFF881337)
private val GauntletGold = Color(0xFFC68A1E)
private val GauntletGoldLight = Color(0xFFFCE39D)
private val GauntletGoldMid = Color(0xFFF4CA64)

private fun eraHeaderGradient(era: GauntletEra, isBoss: Boolean): List<Color> = when {
    isBoss -> listOf(Color(0xFF28050E), Color(0xFF7E0B26), Color(0xFFB57614))
    era == GauntletEra.ERA_1990S -> listOf(Color(0xFF1A2444), Color(0xFF2A3E70), Color(0xFF9E6B13))
    era == GauntletEra.ERA_2000S -> listOf(Color(0xFF2B124C), Color(0xFF5B21B6), Color(0xFFB57614))
    era == GauntletEra.ERA_2010S -> listOf(Color(0xFF4A0613), Color(0xFF950A1A), Color(0xFFB57614))
    era == GauntletEra.ERA_2020S -> listOf(Color(0xFF063826), Color(0xFF047857), Color(0xFFB57614))
    else -> listOf(Color(0xFF28050E), Color(0xFF7E0B26), Color(0xFFB57614))
}

private fun eraSubtitleTag(era: GauntletEra): String = when (era) {
    GauntletEra.ERA_1990S -> "GOLDEN ERA ARCHIVE"
    GauntletEra.ERA_2000S -> "GALÁCTICOS & ICONS"
    GauntletEra.ERA_2010S -> "DUOPOLY & LEGENDS"
    GauntletEra.ERA_2020S -> "MODERN SUPERSTARS"
    GauntletEra.BOSS_FINALE -> "HALL OF FAME RECORD"
}

/**
 * Step d'Or Gauntlet — 10-round escalating Legends Boss Ladder across football eras
 * (1990s -> 2000s -> 2010s -> 2020s -> All-Time Boss Finale) with ornate Gala question cards
 * and 10s Boss Rounds! Clearing all 10 rounds awards the Legends Gauntlet Crown Trophy.
 */
@Composable
fun StepBallonGauntletScreen(
    gauntletWins: Int,
    onOpenLeaderboard: () -> Unit,
    onRunFinished: (
        clearedAll: Boolean,
        correctAnswers: Int,
        wrongAnswers: Int,
        xpEarned: Int,
        coinsEarned: Int
    ) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sessionKey by remember { mutableIntStateOf(0) }
    val ladder = remember(sessionKey) { BallonGauntletQuestionBank.generateLadder(Random(System.nanoTime())) }
    val scrollState = rememberScrollState()

    var roundIdx by remember(sessionKey) { mutableIntStateOf(0) }
    var lives by remember(sessionKey) { mutableIntStateOf(2) }
    var correctCount by remember(sessionKey) { mutableIntStateOf(0) }
    var wrongCount by remember(sessionKey) { mutableIntStateOf(0) }
    var selectedAnswer by remember(sessionKey, roundIdx) { mutableStateOf<String?>(null) }
    var finished by remember(sessionKey) { mutableStateOf(false) }
    var clearedAll by remember(sessionKey) { mutableStateOf(false) }

    val currentQ = ladder.getOrNull(roundIdx)
    val roundSeconds = if (currentQ?.isBoss == true) 10 else 16
    val questionKey = "${sessionKey}_${roundIdx}_${currentQ?.id.orEmpty()}"
    var timeLeft by remember(questionKey) { mutableIntStateOf(roundSeconds) }
    val jan1Countdown = remember { StepHubTrophyRules.nextBallonDorCeremonyLabel() }

    LaunchedEffect(questionKey) {
        runCatching { scrollState.scrollTo(0) }
    }

    fun conclude(won: Boolean, correct: Int, wrong: Int) {
        if (finished) return
        finished = true
        clearedAll = won
        val xp = if (won) 180 else (35 + correct * 10)
        val coins = if (won) 110 else (15 + correct * 5)
        onRunFinished(won, correct, wrong, xp, coins)
    }

    fun recordSelection(choice: String?) {
        val q = currentQ ?: return
        if (selectedAnswer != null || finished) return
        val isCorrect = choice != null && choice == q.correctAnswer
        selectedAnswer = choice ?: "__TIMEOUT__"
        if (isCorrect) {
            correctCount += 1
        } else {
            wrongCount += 1
            lives = (lives - 1).coerceAtLeast(0)
        }
    }

    // Single structured, cancellation-safe state machine (eliminates scope.launch race & touch freeze)
    LaunchedEffect(questionKey, selectedAnswer, finished) {
        if (finished || currentQ == null) return@LaunchedEffect
        if (selectedAnswer == null) {
            while (timeLeft > 0) {
                delay(1000L)
                timeLeft -= 1
            }
            recordSelection(null)
        } else {
            delay(1150L)
            if (lives <= 0) {
                conclude(won = false, correct = correctCount, wrong = wrongCount)
            } else if (roundIdx + 1 >= ladder.size) {
                conclude(won = true, correct = correctCount, wrong = wrongCount)
            } else {
                roundIdx += 1
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        BallonGauntletBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.PageMargin, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Fixed Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBackClick,
                    modifier = Modifier.size(40.dp),
                    shape = CircleShape,
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = OnSurface,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Step d'Or Gauntlet",
                        fontFamily = OutfitFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = OnSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "10 ERAS • 10S BOSSES • $gauntletWins CROWNS",
                        style = MonoSmall,
                        color = GauntletGold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                Surface(
                    shape = FullRoundedShape,
                    color = Primary95,
                    border = BorderStroke(1.dp, Primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        repeat(2) { idx ->
                            Icon(
                                imageVector = if (idx < lives) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Life",
                                tint = if (idx < lives) Primary else OnSurfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // 2. Scrollable Body (plain verticalScroll Column — zero LazyColumn + AnimatedContent freeze)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(scrollState),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Annual Jan 1 Step d'Or Race Strip
                Surface(
                    onClick = onOpenLeaderboard,
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(16.dp), ambientColor = GauntletGold.copy(alpha = 0.3f)),
                    shape = RoundedCornerShape(16.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, GauntletGoldMid)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(listOf(Color(0xFF1F1404), Color(0xFF422A06), Color(0xFF261705)))
                            )
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StepHubTrophyArtwork(
                                type = StepHubTrophyType.BALLON_DOR,
                                metalTier = TrophyMetalTier.PRESTIGE_GOLD,
                                modifier = Modifier.size(34.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Annual Step d'Or • $jan1Countdown",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GauntletGoldLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Awarded every Jan 1 to #1 Yearly StepCrowns • Tap to view race",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.82f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                // Ornate 10-Step Era Ladder Node Track
                GauntletLadderTrack(
                    ladder = ladder,
                    currentIndex = roundIdx,
                    finished = finished,
                    clearedAll = clearedAll
                )

                if (finished) {
                    val summaryShape = RoundedCornerShape(24.dp)
                    val baseCrowns = if (clearedAll) 75 else (25 + correctCount * 4).coerceAtMost(60)
                    Surface(
                        shape = summaryShape,
                        color = SurfaceContainerLowest,
                        border = BorderStroke(
                            1.5.dp,
                            if (clearedAll) Brush.linearGradient(listOf(GauntletGoldMid, GauntletGoldLight, GauntletGold))
                            else Brush.linearGradient(listOf(OutlineVariant, OutlineVariant))
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, summaryShape, ambientColor = GauntletGold.copy(alpha = 0.25f))
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (clearedAll) {
                                StepHubTrophyArtwork(
                                    type = StepHubTrophyType.LEGENDS_GAUNTLET,
                                    metalTier = TrophyMetalTier.GOLD,
                                    modifier = Modifier.size(96.dp)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(Primary95)
                                        .border(1.5.dp, Primary.copy(alpha = 0.4f), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Primary, modifier = Modifier.size(32.dp))
                                }
                            }
                            Text(
                                text = if (clearedAll) "GAUNTLET CONQUERED!" else "Eliminated at Round ${roundIdx + 1}",
                                fontFamily = OutfitFont,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "$correctCount / 10 correct • ${if (clearedAll) "Legends Gauntlet Crown added to your Trophy Cabinet!" else "Beat all 10 eras & boss rounds to lift the Crown."}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                shape = FullRoundedShape,
                                color = Color(0xFFFFF7E6),
                                border = BorderStroke(1.dp, GauntletGoldMid)
                            ) {
                                Text(
                                    text = "👑 +$baseCrowns Base StepCrowns (minus 10 per wrong)",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GauntletGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Button(
                                onClick = { sessionKey += 1 },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(containerColor = GauntletCrimson, contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Run Gauntlet Again", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                } else if (currentQ != null) {
                    // Isolated 1-second timer strip — never recomposes the card or buttons
                    GauntletTimerStrip(
                        isBoss = currentQ.isBoss,
                        totalSeconds = roundSeconds,
                        timeLeftProvider = { timeLeft }
                    )

                    // Keyed question card + answer buttons (fresh interactive nodes per round, always 100% visible)
                    key(questionKey) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            GauntletDecoratedQuestionCard(
                                question = currentQ,
                                roundNumber = roundIdx + 1,
                                totalRounds = ladder.size
                            )

                            val letters = listOf("A", "B", "C", "D")
                            Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                                currentQ.options.forEachIndexed { optIdx, option ->
                                    key(questionKey, optIdx) {
                                        val isSelected = selectedAnswer == option
                                        val isCorrect = option == currentQ.correctAnswer
                                        val reveal = selectedAnswer != null

                                        val cardBg = when {
                                            reveal && isCorrect -> Tertiary95
                                            reveal && isSelected && !isCorrect -> Primary95
                                            else -> SurfaceContainerLowest
                                        }
                                        val cardBorder = when {
                                            reveal && isCorrect -> Tertiary
                                            reveal && isSelected && !isCorrect -> Primary
                                            currentQ.isBoss -> GauntletGoldMid.copy(alpha = 0.85f)
                                            else -> OutlineVariant
                                        }
                                        val badgeBg = when {
                                            reveal && isCorrect -> Tertiary
                                            reveal && isSelected && !isCorrect -> Primary
                                            currentQ.isBoss -> Color(0xFF2B1803)
                                            else -> Secondary95
                                        }
                                        val badgeFg = when {
                                            reveal && (isCorrect || isSelected) -> Color.White
                                            currentQ.isBoss -> GauntletGoldLight
                                            else -> Secondary10
                                        }

                                        Surface(
                                            onClick = { recordSelection(option) },
                                            enabled = selectedAnswer == null,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .shadow(
                                                    elevation = if (reveal && (isCorrect || isSelected)) 4.dp else 2.dp,
                                                    shape = RoundedCornerShape(18.dp),
                                                    ambientColor = cardBorder.copy(alpha = 0.25f)
                                                ),
                                            shape = RoundedCornerShape(18.dp),
                                            color = cardBg,
                                            border = BorderStroke(
                                                width = if (reveal && (isCorrect || isSelected)) 1.8.dp else 1.1.dp,
                                                color = cardBorder
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(badgeBg)
                                                        .border(
                                                            1.dp,
                                                            if (currentQ.isBoss && !reveal) GauntletGoldMid else Color.Transparent,
                                                            CircleShape
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = letters.getOrElse(optIdx) { "${optIdx + 1}" },
                                                        style = MonoSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = badgeFg
                                                    )
                                                }

                                                Text(
                                                    text = option,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (reveal && isCorrect) Tertiary10 else OnSurface,
                                                    modifier = Modifier.weight(1f)
                                                )

                                                if (reveal && isCorrect) {
                                                    Icon(
                                                        Icons.Rounded.CheckCircle,
                                                        contentDescription = null,
                                                        tint = Tertiary,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                } else if (reveal && isSelected) {
                                                    Icon(
                                                        Icons.Rounded.Close,
                                                        contentDescription = null,
                                                        tint = Primary,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                if (selectedAnswer != null && currentQ.fact.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(0xFFFFF8E8),
                                        border = BorderStroke(1.2.dp, GauntletGoldMid),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.HistoryEdu,
                                                contentDescription = null,
                                                tint = GauntletGold,
                                                modifier = Modifier
                                                    .padding(top = 2.dp)
                                                    .size(18.dp)
                                            )
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "GALA ARCHIVE NOTE",
                                                    style = MonoSmall.copy(fontSize = 10.sp),
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = GauntletGold
                                                )
                                                Text(
                                                    text = currentQ.fact,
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
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun GauntletTimerStrip(
    isBoss: Boolean,
    totalSeconds: Int,
    timeLeftProvider: () -> Int
) {
    val timeLeft = timeLeftProvider()
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isBoss) "BOSS CLOCK • RAPID FIRE" else "ERA CLOCK",
                style = MonoSmall,
                fontWeight = FontWeight.Bold,
                color = if (isBoss) GauntletGold else OnSurfaceVariant
            )
            Surface(
                shape = FullRoundedShape,
                color = if (timeLeft <= 4) Primary95 else SurfaceContainerLowest,
                border = BorderStroke(1.dp, if (timeLeft <= 4) Primary else GauntletGoldMid)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = if (timeLeft <= 4) Primary else GauntletCrimson,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${timeLeft}s",
                        style = MonoSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (timeLeft <= 4) Primary else OnSurface
                    )
                }
            }
        }
        LinearProgressIndicator(
            progress = { (timeLeft.toFloat() / totalSeconds.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(FullRoundedShape),
            color = if (timeLeft <= 4) Primary else if (isBoss) GauntletGold else GauntletCrimson,
            trackColor = SurfaceContainerLow
        )
    }
}

/**
 * Decorated Gala Question Card modeled after Road to the Final's Championship Question Card:
 * Metallic gold border, era-themed broadcast ribbon, custom Canvas filigree & spotlight rays,
 * sculpted trophy emblem medallion, era decade crest, and dramatic Velvet-Gold Boss styling.
 * Zero 60fps infinite recomposition so touch hit-testing stays 100% responsive.
 */
@Composable
private fun GauntletDecoratedQuestionCard(
    question: GauntletQuestion,
    roundNumber: Int,
    totalRounds: Int
) {
    val cardShape = RoundedCornerShape(24.dp)
    val isBoss = question.isBoss
    val headerGradient = eraHeaderGradient(question.era, isBoss)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isBoss) 14.dp else 9.dp,
                shape = cardShape,
                ambientColor = GauntletGold.copy(alpha = if (isBoss) 0.45f else 0.25f)
            ),
        shape = cardShape,
        color = if (isBoss) Color(0xFF210710) else SurfaceContainerLowest,
        border = BorderStroke(
            width = if (isBoss) 2.dp else 1.4.dp,
            brush = Brush.linearGradient(
                if (isBoss) {
                    listOf(
                        GauntletGoldLight,
                        GauntletGoldMid,
                        Color(0xFFBE123C),
                        GauntletGoldLight
                    )
                } else {
                    listOf(GauntletGoldMid, Color(0xFFE5C99A), GauntletGold)
                }
            )
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Ornate Broadcast Gala Header Ribbon
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(headerGradient))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (isBoss) Icons.Rounded.Bolt else Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = GauntletGoldLight,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBoss) "BOSS ROUND" else question.era.label.uppercase(),
                            style = MonoSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = GauntletGoldLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "• ${eraSubtitleTag(question.era)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.84f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(Modifier.width(8.dp))

                    Surface(
                        shape = FullRoundedShape,
                        color = Color.Black.copy(alpha = 0.30f),
                        border = BorderStroke(1.dp, GauntletGoldLight.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "R$roundNumber / $totalRounds",
                            style = MonoSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = GauntletGoldLight,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // 2. Decorated Card Body with Subtle Spotlight Rays & Golden Corner Filigree
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        if (isBoss) {
                            Modifier.background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFF2B0814), Color(0xFF470D21), Color(0xFF261206))
                                )
                            )
                        } else {
                            Modifier.background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFFFFFF), Color(0xFFFFFBF2))
                                )
                            )
                        }
                    )
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val w = size.width
                    val h = size.height
                    val accent = if (isBoss) GauntletGoldMid.copy(alpha = 0.22f) else GauntletGold.copy(alpha = 0.14f)

                    val beam = Path().apply {
                        moveTo(w * 0.65f, 0f)
                        lineTo(w, 0f)
                        lineTo(w * 0.42f, h)
                        lineTo(w * 0.18f, h)
                        close()
                    }
                    drawPath(
                        path = beam,
                        brush = Brush.verticalGradient(
                            listOf(
                                GauntletGoldLight.copy(alpha = if (isBoss) 0.10f else 0.14f),
                                Color.Transparent
                            )
                        )
                    )

                    val pad = 10.dp.toPx()
                    val arm = 14.dp.toPx()
                    val stroke = 1.6.dp.toPx()
                    drawLine(accent, Offset(pad, h - pad), Offset(pad + arm, h - pad), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(pad, h - pad), Offset(pad, h - pad - arm), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(w - pad, h - pad), Offset(w - pad - arm, h - pad), stroke, StrokeCap.Round)
                    drawLine(accent, Offset(w - pad, h - pad), Offset(w - pad, h - pad - arm), stroke, StrokeCap.Round)
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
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
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isBoss) Color(0xFF3D1A06) else Color(0xFFFFF3D6)
                                    )
                                    .border(
                                        1.4.dp,
                                        if (isBoss) GauntletGoldMid else GauntletGold.copy(alpha = 0.55f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                StepHubTrophyArtwork(
                                    type = if (isBoss) StepHubTrophyType.LEGENDS_GAUNTLET else StepHubTrophyType.BALLON_DOR,
                                    metalTier = if (isBoss) TrophyMetalTier.PRESTIGE_GOLD else TrophyMetalTier.GOLD,
                                    modifier = Modifier.size(32.dp)
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text(
                                    text = if (isBoss) "THEATRE DU CHÂTELET • BOSS" else "ERA • ${question.era.badge}",
                                    style = MonoSmall.copy(fontSize = 10.5.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isBoss) GauntletGoldLight else GauntletGold
                                )
                                Text(
                                    text = if (isBoss) "10-second pressure test" else question.era.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isBoss) Color.White.copy(alpha = 0.8f) else OnSurfaceVariant
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isBoss) GauntletGoldMid.copy(alpha = 0.22f) else Secondary95,
                            border = BorderStroke(
                                1.dp,
                                if (isBoss) GauntletGoldLight else SecondaryContainer
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = if (isBoss) GauntletGoldLight else GauntletGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isBoss) "BOSS" else "ERA",
                                    style = MonoSmall.copy(fontSize = 10.sp),
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isBoss) GauntletGoldLight else Secondary10
                                )
                            }
                        }
                    }

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                    ) {
                        val cy = size.height / 2f
                        val cx = size.width / 2f
                        val lineBrush = Brush.horizontalGradient(
                            listOf(
                                Color.Transparent,
                                GauntletGoldMid.copy(alpha = 0.7f),
                                GauntletGoldLight,
                                GauntletGoldMid.copy(alpha = 0.7f),
                                Color.Transparent
                            )
                        )
                        drawLine(lineBrush, Offset(0f, cy), Offset(cx - 8.dp.toPx(), cy), strokeWidth = 1.2.dp.toPx())
                        drawLine(lineBrush, Offset(cx + 8.dp.toPx(), cy), Offset(size.width, cy), strokeWidth = 1.2.dp.toPx())
                        val r = 4.dp.toPx()
                        val diamond = Path().apply {
                            moveTo(cx, cy - r)
                            lineTo(cx + r, cy)
                            lineTo(cx, cy + r)
                            lineTo(cx - r, cy)
                            close()
                        }
                        drawPath(diamond, color = if (isBoss) GauntletGoldLight else GauntletGold)
                    }

                    Text(
                        text = question.prompt,
                        fontFamily = OutfitFont,
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isBoss) Color.White else OnSurface,
                        lineHeight = 26.sp
                    )
                }
            }
        }
    }
}

/**
 * 10-node horizontal Gauntlet Podium Track with golden Boss markers on Rounds 3, 6, 9, and 10.
 */
@Composable
private fun GauntletLadderTrack(
    ladder: List<GauntletQuestion>,
    currentIndex: Int,
    finished: Boolean,
    clearedAll: Boolean
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(1.dp, OutlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ladder.forEachIndexed { idx, q ->
                val completed = idx < currentIndex || clearedAll
                val active = !finished && idx == currentIndex
                val nodeSize = if (q.isBoss) 28.dp else 24.dp
                val bg = when {
                    completed -> Tertiary
                    active && q.isBoss -> GauntletGold
                    active -> GauntletCrimson
                    q.isBoss -> Color(0xFFFFF3D1)
                    else -> SurfaceContainerLow
                }
                val border = when {
                    completed -> Tertiary
                    active -> GauntletGoldMid
                    q.isBoss -> GauntletGoldMid
                    else -> OutlineVariant
                }
                Box(
                    modifier = Modifier
                        .size(nodeSize)
                        .clip(CircleShape)
                        .background(bg)
                        .border(if (active || q.isBoss) 1.4.dp else 1.dp, border, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        completed -> Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        q.isBoss -> Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = "Boss Round",
                            tint = if (active) Color.White else GauntletGold,
                            modifier = Modifier.size(14.dp)
                        )
                        else -> Text(
                            text = "${idx + 1}",
                            style = MonoSmall.copy(fontSize = 10.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (active) Color.White else OnSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
