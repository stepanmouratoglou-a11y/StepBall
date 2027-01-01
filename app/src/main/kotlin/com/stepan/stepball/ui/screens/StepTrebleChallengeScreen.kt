package com.stepan.stepball.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Refresh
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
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
import com.stepan.stepball.data.RoadStageQuestion
import com.stepan.stepball.data.RoadStageTier
import com.stepan.stepball.data.RoadThemePack
import com.stepan.stepball.data.roadToFinalThemePacks
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.TrophyMetalTier
import com.stepan.stepball.ui.components.RoadChampionshipQuestionCard
import com.stepan.stepball.ui.components.StepHubTrophyArtwork
import com.stepan.stepball.ui.components.TrebleStadiumBackground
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

private val TrebleEmerald = Color(0xFF047857)
private val TrebleGold = Color(0xFFB45309)

private enum class TrebleLeg(
    val legIndex: Int,
    val title: String,
    val subtitle: String,
    val secondsPerQuestion: Int,
    val rewardTrophy: StepHubTrophyType,
    val sourceTiers: Set<RoadStageTier>
) {
    LEAGUE(
        legIndex = 0,
        title = "Leg 1 • League",
        subtitle = "Clear 5 league tests to lift the League Shield",
        secondsPerQuestion = 16,
        rewardTrophy = StepHubTrophyType.LEAGUE_SHIELD,
        sourceTiers = setOf(RoadStageTier.GROUP_STAGE, RoadStageTier.ROUND_OF_16)
    ),
    CUP(
        legIndex = 1,
        title = "Leg 2 • Domestic Cup",
        subtitle = "Survive 5 knockout rounds for the Domestic Double",
        secondsPerQuestion = 14,
        rewardTrophy = StepHubTrophyType.DOMESTIC_DOUBLE,
        sourceTiers = setOf(RoadStageTier.QUARTER_FINAL, RoadStageTier.SEMI_FINAL)
    ),
    CHAMPIONS_FINAL(
        legIndex = 2,
        title = "Leg 3 • Champions Final",
        subtitle = "Conquer 5 final questions for the Continental Treble!",
        secondsPerQuestion = 12,
        rewardTrophy = StepHubTrophyType.CONTINENTAL_TREBLE,
        sourceTiers = setOf(RoadStageTier.FINAL)
    )
}

private data class TrebleQuestionItem(
    val question: RoadStageQuestion,
    val theme: RoadThemePack,
    val tier: RoadStageTier
)

private data class TrebleQuestionSet(
    val legQuestions: Map<TrebleLeg, List<TrebleQuestionItem>>
)

private fun buildTrebleRun(random: Random = Random(System.nanoTime())): TrebleQuestionSet {
    val usedIds = mutableSetOf<String>()
    val byLeg = TrebleLeg.entries.associateWith { leg ->
        val displayTier = when (leg) {
            TrebleLeg.LEAGUE -> RoadStageTier.GROUP_STAGE
            TrebleLeg.CUP -> RoadStageTier.QUARTER_FINAL
            TrebleLeg.CHAMPIONS_FINAL -> RoadStageTier.FINAL
        }
        val preferredPacks = roadToFinalThemePacks.filter { pack ->
            pack.preferredTiers.any { it in leg.sourceTiers }
        }.shuffled(random)
        val fallbackPacks = roadToFinalThemePacks.shuffled(random)
        val picked = mutableListOf<TrebleQuestionItem>()

        for (pack in preferredPacks + fallbackPacks) {
            if (picked.size >= 5) break
            val qs = pack.buildRound(count = 2, random = random)
            for (q in qs) {
                if (picked.size >= 5) break
                val uniqueKey = "${q.id}|${q.prompt}"
                if (uniqueKey !in usedIds && q.options.isNotEmpty()) {
                    usedIds.add(uniqueKey)
                    picked.add(TrebleQuestionItem(question = q, theme = pack, tier = displayTier))
                }
            }
        }
        picked.take(5)
    }
    return TrebleQuestionSet(byLeg)
}

/**
 * The Treble Challenge — 3-Leg Survival Marathon (League -> Domestic Cup -> Champions Final)
 * with 3 total lives. Unlocks League Shield, Domestic Double, and Continental Treble Trophies!
 */
@Composable
fun StepTrebleChallengeScreen(
    trebleCount: Int,
    onRunFinished: (
        highestTrophy: StepHubTrophyType?,
        legsCleared: Int,
        correctAnswers: Int,
        wrongAnswers: Int,
        xpEarned: Int,
        coinsEarned: Int
    ) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var sessionKey by remember { mutableIntStateOf(0) }
    val questionSet = remember(sessionKey) { buildTrebleRun(Random(System.nanoTime())) }

    var currentLegIdx by remember(sessionKey) { mutableIntStateOf(0) }
    var questionIdx by remember(sessionKey) { mutableIntStateOf(0) }
    var lives by remember(sessionKey) { mutableIntStateOf(3) }
    var correctCount by remember(sessionKey) { mutableIntStateOf(0) }
    var wrongCount by remember(sessionKey) { mutableIntStateOf(0) }
    var selectedAnswer by remember(sessionKey) { mutableStateOf<String?>(null) }
    var showingLegBanner by remember(sessionKey) { mutableStateOf<TrebleLeg?>(null) }
    var runFinished by remember(sessionKey) { mutableStateOf(false) }
    var legsCleared by remember(sessionKey) { mutableIntStateOf(0) }

    val activeLeg = TrebleLeg.entries[currentLegIdx.coerceIn(0, 2)]
    val activeQuestions = questionSet.legQuestions[activeLeg].orEmpty()
    val currentItem = activeQuestions.getOrNull(questionIdx)
    val currentQuestion = currentItem?.question

    var timeLeft by remember(sessionKey) {
        mutableIntStateOf(activeLeg.secondsPerQuestion)
    }

    fun finishRun(cleared: Int, correct: Int, wrong: Int) {
        if (runFinished) return
        runFinished = true
        legsCleared = cleared
        val highestTrophy = when (cleared) {
            3 -> StepHubTrophyType.CONTINENTAL_TREBLE
            2 -> StepHubTrophyType.DOMESTIC_DOUBLE
            1 -> StepHubTrophyType.LEAGUE_SHIELD
            else -> null
        }
        val xp = 45 + correct * 12 + cleared * 35
        val coins = 15 + correct * 5 + cleared * 25
        onRunFinished(highestTrophy, cleared, correct, wrong, xp, coins)
    }

    fun advanceNow() {
        if (runFinished || showingLegBanner != null) return
        if (lives <= 0) {
            finishRun(cleared = legsCleared, correct = correctCount, wrong = wrongCount)
        } else if (questionIdx + 1 < activeQuestions.size) {
            selectedAnswer = null
            timeLeft = activeLeg.secondsPerQuestion
            questionIdx += 1
        } else {
            val newCleared = currentLegIdx + 1
            legsCleared = newCleared
            selectedAnswer = null
            if (newCleared >= 3) {
                finishRun(cleared = 3, correct = correctCount, wrong = wrongCount)
            } else {
                showingLegBanner = activeLeg
            }
        }
    }

    fun recordSelection(choice: String?) {
        val q = currentQuestion ?: return
        if (selectedAnswer != null || runFinished || showingLegBanner != null) return
        val isCorrect = choice != null && choice == q.correctAnswer
        selectedAnswer = choice ?: "__TIMEOUT__"
        if (isCorrect) {
            correctCount += 1
        } else {
            wrongCount += 1
            lives = (lives - 1).coerceAtLeast(0)
        }
    }

    // Countdown timer — runs only while unanswered; user taps "Next →" after reading the fact note
    LaunchedEffect(sessionKey, currentLegIdx, questionIdx, selectedAnswer, showingLegBanner, runFinished) {
        if (showingLegBanner != null || runFinished || currentQuestion == null || selectedAnswer != null) return@LaunchedEffect
        while (timeLeft > 0) {
            delay(1000L)
            timeLeft -= 1
        }
        recordSelection(null)
    }

    Box(modifier = modifier.fillMaxSize()) {
        TrebleStadiumBackground(modifier = Modifier.fillMaxSize())

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.PageMargin, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Fixed Top Header (never recycled inside LazyColumn)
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
                        text = "The Treble Challenge",
                        fontFamily = OutfitFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = OnSurface,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "3 LEGS • 3 LIVES • $trebleCount TREBLES",
                        style = MonoSmall,
                        color = TrebleEmerald,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Lives Hearts Pill
                Surface(
                    shape = FullRoundedShape,
                    color = Primary95,
                    border = BorderStroke(1.dp, Primary.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(3) { idx ->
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

            // 2. 3-Leg Trophy Progress Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TrebleLeg.entries.forEach { leg ->
                    val cleared = legsCleared > leg.legIndex
                    val active = !runFinished && currentLegIdx == leg.legIndex
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = when {
                            cleared -> Tertiary95
                            active -> Color(0xFFFFF7E6)
                            else -> SurfaceContainerLowest
                        },
                        border = BorderStroke(
                            width = if (active || cleared) 1.4.dp else 1.dp,
                            color = when {
                                cleared -> Tertiary
                                active -> TrebleGold
                                else -> OutlineVariant
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = if (cleared) Icons.Rounded.CheckCircle else Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = when {
                                    cleared -> Tertiary
                                    active -> TrebleGold
                                    else -> OnSurfaceVariant
                                },
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = leg.rewardTrophy.shortTitle,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (cleared) Tertiary10 else OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // 3. Per-question freshly keyed ScrollState(0) — never stuck at previous scroll position!
            key(sessionKey, currentLegIdx, questionIdx, showingLegBanner, runFinished) {
                val questionScroll = rememberScrollState(initial = 0)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(questionScroll),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                if (runFinished) {
                    val wonTrophy = when (legsCleared) {
                        3 -> StepHubTrophyType.CONTINENTAL_TREBLE
                        2 -> StepHubTrophyType.DOMESTIC_DOUBLE
                        1 -> StepHubTrophyType.LEAGUE_SHIELD
                        else -> null
                    }
                    val baseCrowns = when (legsCleared) {
                        3 -> 75
                        2 -> 55
                        1 -> 40
                        else -> 25
                    }
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.5.dp, if (legsCleared == 3) TrebleGold else OutlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            if (wonTrophy != null) {
                                StepHubTrophyArtwork(
                                    type = wonTrophy,
                                    metalTier = if (legsCleared == 3) TrophyMetalTier.GOLD else TrophyMetalTier.SILVER,
                                    modifier = Modifier.size(92.dp)
                                )
                            }
                            Text(
                                text = when (legsCleared) {
                                    3 -> "CONTINENTAL TREBLE WON!"
                                    2 -> "Domestic Double Secured!"
                                    1 -> "League Shield Won!"
                                    else -> "Knocked Out in Leg 1"
                                },
                                fontFamily = OutfitFont,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "$correctCount correct • $legsCleared / 3 legs cleared • $lives lives left",
                                style = MonoSmall,
                                color = TrebleEmerald
                            )
                            Surface(
                                shape = FullRoundedShape,
                                color = Color(0xFFFFF7E6),
                                border = BorderStroke(1.dp, Color(0xFFE6C27A))
                            ) {
                                Text(
                                    text = "👑 +$baseCrowns Base StepCrowns (minus 10 per wrong)",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = TrebleGold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { sessionKey += 1 },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(containerColor = TrebleEmerald, contentColor = Color.White),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("New Treble Run", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                } else if (showingLegBanner != null) {
                    val clearedLeg = showingLegBanner!!
                    val nextLeg = TrebleLeg.entries[(clearedLeg.legIndex + 1).coerceAtMost(2)]
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, Color(0xFFF4CA64)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF042F2E), Color(0xFF047857), Color(0xFF92400E)))
                                )
                                .padding(22.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StepHubTrophyArtwork(
                                    type = clearedLeg.rewardTrophy,
                                    metalTier = TrophyMetalTier.GOLD,
                                    modifier = Modifier.size(84.dp)
                                )
                                Text(
                                    text = "${clearedLeg.rewardTrophy.title.uppercase()} SECURED!",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFCE39D)
                                )
                                Text(
                                    text = "Up Next: ${nextLeg.title}",
                                    fontFamily = OutfitFont,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = nextLeg.subtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f),
                                    textAlign = TextAlign.Center
                                )
                                Button(
                                    onClick = {
                                        selectedAnswer = null
                                        timeLeft = nextLeg.secondsPerQuestion
                                        currentLegIdx = nextLeg.legIndex
                                        questionIdx = 0
                                        showingLegBanner = null
                                    },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFFF4CA64),
                                        contentColor = Color(0xFF1F1604)
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text("Kick Off ${nextLeg.title}", fontWeight = FontWeight.ExtraBold)
                                    Spacer(Modifier.width(6.dp))
                                    Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                } else if (currentQuestion != null) {
                    // Isolated 1-second timer strip — recomposes ONLY this strip every second
                    TrebleTimerStrip(
                        legTitle = activeLeg.title,
                        questionNumber = questionIdx + 1,
                        totalQuestions = activeQuestions.size.coerceAtLeast(1),
                        totalSeconds = activeLeg.secondsPerQuestion,
                        timeLeftProvider = { timeLeft }
                    )

                    // Stable question card + always-enabled answer buttons (guard inside onClick prevents stuck disabled state)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RoadChampionshipQuestionCard(
                            question = currentItem.question,
                            theme = currentItem.theme,
                            tier = currentItem.tier,
                            revealAnswer = selectedAnswer != null,
                            selectedOption = selectedAnswer
                        )

                        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            currentQuestion.options.forEach { option ->
                                val isSelected = selectedAnswer == option
                                val isCorrect = option == currentQuestion.correctAnswer
                                val showState = selectedAnswer != null
                                val bg = when {
                                    showState && isCorrect -> Tertiary95
                                    showState && isSelected && !isCorrect -> Primary95
                                    else -> SurfaceContainerLowest
                                }
                                val border = when {
                                    showState && isCorrect -> Tertiary
                                    showState && isSelected && !isCorrect -> Primary
                                    else -> OutlineVariant
                                }
                                Surface(
                                    onClick = {
                                        if (selectedAnswer == null && !runFinished && showingLegBanner == null) {
                                            recordSelection(option)
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = bg,
                                    border = BorderStroke(
                                        if (showState && (isCorrect || isSelected)) 1.6.dp else 1.dp,
                                        border
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 14.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OnSurface,
                                            modifier = Modifier.weight(1f)
                                        )
                                        if (showState && isCorrect) {
                                            Icon(
                                                Icons.Rounded.CheckCircle,
                                                contentDescription = null,
                                                tint = Tertiary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        } else if (showState && isSelected) {
                                            Icon(
                                                Icons.Rounded.Close,
                                                contentDescription = null,
                                                tint = Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            if (selectedAnswer != null) {
                                if (currentQuestion.factNote.isNotBlank()) {
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = Secondary95,
                                        border = BorderStroke(1.dp, SecondaryContainer),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = currentQuestion.factNote,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Secondary10,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                                Button(
                                    onClick = { advanceNow() },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (lives <= 0) Primary else TrebleEmerald,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                ) {
                                    Text(
                                        text = when {
                                            lives <= 0 -> "View Run Summary →"
                                            questionIdx + 1 >= activeQuestions.size -> "Finish ${activeLeg.title} →"
                                            else -> "Next Question →"
                                        },
                                        fontWeight = FontWeight.ExtraBold
                                    )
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
}

@Composable
private fun TrebleTimerStrip(
    legTitle: String,
    questionNumber: Int,
    totalQuestions: Int,
    totalSeconds: Int,
    timeLeftProvider: () -> Int
) {
    val timeLeft = timeLeftProvider()
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "$legTitle • Q$questionNumber/$totalQuestions",
                style = MonoSmall,
                fontWeight = FontWeight.Bold,
                color = TrebleEmerald
            )
            Surface(
                shape = FullRoundedShape,
                color = if (timeLeft <= 4) Primary95 else Secondary95,
                border = BorderStroke(1.dp, if (timeLeft <= 4) Primary else SecondaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Rounded.Timer,
                        contentDescription = null,
                        tint = if (timeLeft <= 4) Primary else Secondary10,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "${timeLeft}s",
                        style = MonoSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (timeLeft <= 4) Primary else Secondary10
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
            color = if (timeLeft <= 4) Primary else TrebleEmerald,
            trackColor = SurfaceContainerLow
        )
    }
}
