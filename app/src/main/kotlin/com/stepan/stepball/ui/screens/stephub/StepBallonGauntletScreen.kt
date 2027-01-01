package com.stepan.stepball.ui.screens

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
 * Single atomic, immutable state machine for Step d'Or Gauntlet so round index,
 * selected answer, lives, timer, and per-round check/X results can never desync.
 */
internal data class GauntletUiState(
    val sessionId: Int = 0,
    val ladder: List<GauntletQuestion> = emptyList(),
    val roundIdx: Int = 0,
    val lives: Int = 2,
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val roundResults: Map<Int, Boolean> = emptyMap(),
    val selectedAnswer: String? = null,
    val timeLeft: Int = 16,
    val finished: Boolean = false,
    val clearedAll: Boolean = false,
    val finishReported: Boolean = false
) {
    val currentQuestion: GauntletQuestion? get() = ladder.getOrNull(roundIdx)
    val roundTotalSeconds: Int get() = if (currentQuestion?.isBoss == true) 10 else 16

    fun selectAnswer(choice: String?): GauntletUiState {
        val q = currentQuestion ?: return this
        if (selectedAnswer != null || finished) return this
        val isCorrect = choice != null && choice.trim().equals(q.correctAnswer.trim(), ignoreCase = true)
        return copy(
            selectedAnswer = choice ?: "__TIMEOUT__",
            roundResults = roundResults + (roundIdx to isCorrect),
            correctCount = correctCount + if (isCorrect) 1 else 0,
            wrongCount = wrongCount + if (isCorrect) 0 else 1,
            lives = if (isCorrect) lives else (lives - 1).coerceAtLeast(0)
        )
    }

    fun tickOneSecond(): GauntletUiState {
        if (finished || selectedAnswer != null || currentQuestion == null) return this
        val next = timeLeft - 1
        return if (next <= 0) {
            copy(timeLeft = 0).selectAnswer(null)
        } else {
            copy(timeLeft = next)
        }
    }

    fun advanceAfterReveal(): GauntletUiState {
        if (finished || selectedAnswer == null) return this
        if (lives <= 0) {
            return copy(finished = true, clearedAll = false)
        }
        val nextIdx = roundIdx + 1
        if (nextIdx >= ladder.size) {
            return copy(finished = true, clearedAll = true)
        }
        val nextQ = ladder[nextIdx]
        return copy(
            roundIdx = nextIdx,
            selectedAnswer = null,
            timeLeft = if (nextQ.isBoss) 10 else 16
        )
    }

    companion object {
        fun newSession(sessionId: Int, ladder: List<GauntletQuestion>): GauntletUiState {
            val firstSeconds = if (ladder.firstOrNull()?.isBoss == true) 10 else 16
            return GauntletUiState(
                sessionId = sessionId,
                ladder = ladder,
                roundIdx = 0,
                lives = 2,
                correctCount = 0,
                wrongCount = 0,
                roundResults = emptyMap(),
                selectedAnswer = null,
                timeLeft = firstSeconds,
                finished = ladder.isEmpty(),
                clearedAll = false,
                finishReported = false
            )
        }
    }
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
    var uiState by remember {
        mutableStateOf(
            GauntletUiState.newSession(
                sessionId = 0,
                ladder = BallonGauntletQuestionBank.generateLadder(Random(System.nanoTime()))
            )
        )
    }
    val jan1Countdown = remember { StepHubTrophyRules.nextBallonDorCeremonyLabel() }

    // Report rewards exactly once when run finishes
    LaunchedEffect(uiState.sessionId, uiState.finished) {
        if (uiState.finished && !uiState.finishReported) {
            val won = uiState.clearedAll
            val correct = uiState.correctCount
            val wrong = uiState.wrongCount
            val xp = if (won) 180 else (35 + correct * 10)
            val coins = if (won) 110 else (15 + correct * 5)
            uiState = uiState.copy(finishReported = true)
            onRunFinished(won, correct, wrong, xp, coins)
        }
    }

    // Countdown timer — runs ONLY while current round is unanswered.
    // Once answered, the player can read the Gala Archive Note and tap "Next Round →" at their own pace
    // (zero mid-scroll auto-advance or scrollTo(0) race!).
    LaunchedEffect(uiState.sessionId, uiState.roundIdx, uiState.selectedAnswer, uiState.finished) {
        if (uiState.finished || uiState.currentQuestion == null || uiState.selectedAnswer != null) return@LaunchedEffect
        while (!uiState.finished && uiState.selectedAnswer == null) {
            delay(1000L)
            uiState = uiState.tickOneSecond()
        }
    }

    val currentQ = uiState.currentQuestion

    Box(modifier = modifier.fillMaxSize()) {
        BallonGauntletBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.PageMargin, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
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
                                imageVector = if (idx < uiState.lives) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Life",
                                tint = if (idx < uiState.lives) Primary else OnSurfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // 2. Fixed 10-Step Era Ladder + Timer Strip
            GauntletLadderTrack(
                ladder = uiState.ladder,
                currentIndex = uiState.roundIdx,
                finished = uiState.finished,
                roundResults = uiState.roundResults
            )

            if (!uiState.finished && currentQ != null) {
                GauntletTimerStrip(
                    isBoss = currentQ.isBoss,
                    totalSeconds = uiState.roundTotalSeconds,
                    timeLeft = uiState.timeLeft
                )
            }

            // 3. Per-round freshly keyed ScrollState(0) — NEVER stuck at previous round's scroll offset!
            key(uiState.sessionId, uiState.roundIdx, uiState.finished) {
                val roundScroll = rememberScrollState(initial = 0)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(roundScroll)
                        .padding(bottom = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (uiState.finished) {
                        // Annual Jan 1 Step d'Or Race Strip on summary
                        Surface(
                            onClick = onOpenLeaderboard,
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF2B1A05),
                            border = BorderStroke(1.2.dp, GauntletGoldMid),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = null,
                                    tint = GauntletGoldLight,
                                    modifier = Modifier.size(26.dp)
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

                        val summaryShape = RoundedCornerShape(24.dp)
                        val baseCrowns = if (uiState.clearedAll) 75 else (25 + uiState.correctCount * 4).coerceAtMost(60)
                        Surface(
                            shape = summaryShape,
                            color = SurfaceContainerLowest,
                            shadowElevation = 6.dp,
                            border = BorderStroke(
                                1.5.dp,
                                if (uiState.clearedAll) Brush.linearGradient(listOf(GauntletGoldMid, GauntletGoldLight, GauntletGold))
                                else Brush.linearGradient(listOf(OutlineVariant, OutlineVariant))
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (uiState.clearedAll) {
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
                                    text = if (uiState.clearedAll) "GAUNTLET CONQUERED!" else "Eliminated at Round ${uiState.roundIdx + 1}",
                                    fontFamily = OutfitFont,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OnSurface,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "${uiState.correctCount} / ${uiState.ladder.size} correct • ${if (uiState.clearedAll) "Legends Gauntlet Crown added to your Trophy Cabinet!" else "Beat all 10 eras & boss rounds to lift the Crown."}",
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
                                    onClick = {
                                        uiState = GauntletUiState.newSession(
                                            sessionId = uiState.sessionId + 1,
                                            ladder = BallonGauntletQuestionBank.generateLadder(Random(System.nanoTime()))
                                        )
                                    },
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
                        GauntletDecoratedQuestionCard(
                            question = currentQ,
                            roundNumber = uiState.roundIdx + 1,
                            totalRounds = uiState.ladder.size
                        )

                        // Show Gala Archive Note + Next Round button right below the question card so no scrolling is needed!
                        if (uiState.selectedAnswer != null) {
                            if (currentQ.fact.isNotBlank()) {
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

                            Button(
                                onClick = { uiState = uiState.advanceAfterReveal() },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (uiState.lives <= 0) Primary else GauntletCrimson,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = when {
                                        uiState.lives <= 0 -> "View Final Result →"
                                        uiState.roundIdx + 1 >= uiState.ladder.size -> "Claim Gauntlet Crown →"
                                        else -> "Next Round (R${uiState.roundIdx + 2}) →"
                                    },
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        val letters = listOf("A", "B", "C", "D")
                        currentQ.options.forEachIndexed { optIdx, option ->
                            val isSelected = uiState.selectedAnswer == option
                            val isCorrect = option.trim().equals(currentQ.correctAnswer.trim(), ignoreCase = true)
                            val reveal = uiState.selectedAnswer != null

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

                            Button(
                                onClick = {
                                    if (uiState.selectedAnswer == null && !uiState.finished) {
                                        uiState = uiState.selectAnswer(option)
                                    }
                                },
                                shape = RoundedCornerShape(18.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = cardBg,
                                    contentColor = OnSurface
                                ),
                                border = BorderStroke(
                                    width = if (reveal && (isCorrect || isSelected)) 1.8.dp else 1.1.dp,
                                    color = cardBorder
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp, pressedElevation = 0.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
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
                                        textAlign = TextAlign.Start,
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
                }
            }
        }
    }
}

@Composable
private fun GauntletTimerStrip(
    isBoss: Boolean,
    totalSeconds: Int,
    timeLeft: Int
) {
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
 * Decorated Gala Question Card — pure Compose Material/Vector rendering (zero custom Canvas Path overlays)
 * so Boss Rounds and Era Rounds remain 100% smooth and touch-responsive on all Android GPUs.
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
    val bodyGradient = if (isBoss) {
        Brush.verticalGradient(listOf(Color(0xFF2B0814), Color(0xFF470D21), Color(0xFF261206)))
    } else {
        Brush.verticalGradient(listOf(Color(0xFFFFFFFF), Color(0xFFFFFBF2)))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = cardShape,
        color = if (isBoss) Color(0xFF210710) else SurfaceContainerLowest,
        shadowElevation = if (isBoss) 6.dp else 3.dp,
        border = BorderStroke(
            width = if (isBoss) 2.dp else 1.4.dp,
            color = if (isBoss) GauntletGoldMid else Color(0xFFE5C99A)
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // 1. Broadcast Gala Header Ribbon
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(headerGradient))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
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

            // 2. Decorated Card Body
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(bodyGradient)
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
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(if (isBoss) Color(0xFF3D1A06) else Color(0xFFFFF3D6))
                                .border(
                                    1.4.dp,
                                    if (isBoss) GauntletGoldMid else GauntletGold.copy(alpha = 0.55f),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isBoss) Icons.Rounded.WorkspacePremium else Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (isBoss) GauntletGoldLight else GauntletGold,
                                modifier = Modifier.size(22.dp)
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

                HorizontalDivider(
                    thickness = 1.dp,
                    color = if (isBoss) GauntletGoldMid.copy(alpha = 0.45f) else GauntletGold.copy(alpha = 0.25f)
                )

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

/**
 * 10-node horizontal Gauntlet Podium Track with golden Boss markers on Rounds 3, 6, 9, and 10.
 */
@Composable
private fun GauntletLadderTrack(
    ladder: List<GauntletQuestion>,
    currentIndex: Int,
    finished: Boolean,
    roundResults: Map<Int, Boolean>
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
                val outcome = roundResults[idx]
                val isCorrectNode = outcome == true
                val isWrongNode = outcome == false
                val active = !finished && idx == currentIndex && outcome == null
                val nodeSize = if (q.isBoss) 28.dp else 24.dp
                val bg = when {
                    isCorrectNode -> Tertiary
                    isWrongNode -> Primary
                    active && q.isBoss -> GauntletGold
                    active -> GauntletCrimson
                    q.isBoss -> Color(0xFFFFF3D1)
                    else -> SurfaceContainerLow
                }
                val border = when {
                    isCorrectNode -> Tertiary
                    isWrongNode -> Primary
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
                        isCorrectNode -> Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Correct",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        isWrongNode -> Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Wrong",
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
