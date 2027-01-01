package com.stepan.stepball.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.stepan.stepball.model.RadarArrow
import com.stepan.stepball.model.RadarGuessRow
import com.stepan.stepball.model.RadarLoadedDatabase
import com.stepan.stepball.model.RadarMode
import com.stepan.stepball.model.RadarPoolFilter
import com.stepan.stepball.model.RadarScoutPing
import com.stepan.stepball.model.RadarSearchEntry
import com.stepan.stepball.model.RadarTileStatus
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepRadarEngine
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.StepRadarSonarBackground
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.Primary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

// Balanced editorial palette: light neutral canvas + StepRadar Ocean Teal primary +
// Pitch Emerald (exact), Warm Amber (close), StepBall Crimson (reveal/brand), Metallic Gold (coins)
private val InkPrimary = Color(0xFF0F172A)
private val InkSecondary = Color(0xFF475569)
private val InkMuted = Color(0xFF64748B)
private val CardWhite = Color(0xFFFFFFFF)
private val CardSoft = Color(0xFFF1F5F7)
private val CardBorder = Color(0xFFDCE3E8)

private val OceanTeal = Color(0xFF0E7490)
private val OceanTealDark = Color(0xFF0B4F63)
private val OceanTealSoft = Color(0xFFE6F4F7)

private val ExactGreen = Color(0xFF059669)
private val ExactGreenBg = Color(0xFFDCFCE7)
private val ExactGreenInk = Color(0xFF065F46)

private val CloseAmber = Color(0xFFD97706)
private val CloseAmberBg = Color(0xFFFEF3C7)
private val CloseAmberInk = Color(0xFF92400E)

private val MissSlate = Color(0xFF475569)
private val MissSlateBg = Color(0xFFE2E8F0)

private val CoinGold = Color(0xFFB45309)
private val CoinGoldBg = Color(0xFFFFF8E6)
private val CoinGoldBorder = Color(0xFFE9C97B)

private val CrimsonSoft = Color(0xFFFFEDEB)
private val CrimsonBorder = Color(0xFFF2C2BE)

/**
 * StepRadar — Serious, compact footballer deduction game.
 * Top controls & search stay pinned so you never scroll up and down between guesses;
 * latest guesses appear immediately below the search bar, and finishing opens a dedicated popup.
 */
@Composable
fun StepRadarScreen(
    catalog: List<StepCard>,
    ownedCardIds: Set<Int>,
    userCoins: Int,
    todayDateStr: String,
    dailyCompletedToday: Boolean,
    dailyWonToday: Boolean,
    dailyGuessesToday: Int,
    radarWins: Int,
    radarDailyStreak: Int,
    onSpendCoinsForPing: suspend (Int) -> Boolean,
    onRoundFinished: (
        isDaily: Boolean,
        won: Boolean,
        guessCount: Int,
        xpEarned: Int,
        coinsEarned: Int
    ) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val density = LocalDensity.current
    val imeInsets = WindowInsets.ime
    val isKeyboardOpen by remember(imeInsets, density) {
        derivedStateOf { imeInsets.getBottom(density) > 0 }
    }

    var radarDb by remember {
        mutableStateOf(
            RadarLoadedDatabase(
                unifiedPool = catalog,
                clubHistoryIndex = emptyMap(),
                searchIndex = StepRadarEngine.buildSearchIndex(catalog)
            )
        )
    }
    var dbReady by remember { mutableStateOf(false) }
    LaunchedEffect(catalog) {
        radarDb = withContext(Dispatchers.IO) {
            StepRadarEngine.loadUnifiedDatabase(context.applicationContext, catalog)
        }
        dbReady = true
    }
    val unifiedCatalog = radarDb.unifiedPool
    val clubHistoryIndex = radarDb.clubHistoryIndex
    val fullNameAliases = radarDb.fullNameAliases
    val searchIndex = radarDb.searchIndex

    var mode by remember { mutableStateOf(if (dailyCompletedToday) RadarMode.ARCADE else RadarMode.DAILY) }
    var arcadeRoundKey by remember { mutableIntStateOf(0) }
    var recentArcadeIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    val activePool = remember(unifiedCatalog, fullNameAliases) {
        StepRadarEngine.poolForFilter(unifiedCatalog, RadarPoolFilter.ALL_STARS, fullNameAliases)
    }

    val targetCard = remember(unifiedCatalog, dbReady, mode, todayDateStr, arcadeRoundKey, fullNameAliases) {
        when {
            !dbReady || unifiedCatalog.isEmpty() -> null
            mode == RadarMode.DAILY -> StepRadarEngine.pickDailyTarget(unifiedCatalog, todayDateStr, fullNameAliases)
            else -> StepRadarEngine.pickArcadeTarget(
                catalog = unifiedCatalog,
                filter = RadarPoolFilter.ALL_STARS,
                excludeIds = recentArcadeIds,
                fullNameAliases = fullNameAliases,
                random = Random(System.nanoTime())
            )
        }
    }

    var guesses by remember(mode, arcadeRoundKey) { mutableStateOf<List<RadarGuessRow>>(emptyList()) }
    var revealedPings by remember(mode, arcadeRoundKey) { mutableStateOf<List<RadarScoutPing>>(emptyList()) }
    var freePingUsed by remember(mode, arcadeRoundKey) { mutableStateOf(false) }
    var roundFinished by remember(mode, arcadeRoundKey) { mutableStateOf(false) }
    var roundWon by remember(mode, arcadeRoundKey) { mutableStateOf(false) }
    var revealedByForfeit by remember(mode, arcadeRoundKey) { mutableStateOf(false) }
    var rewardSummary by remember(mode, arcadeRoundKey) { mutableStateOf<Triple<String, Int, Int>?>(null) }
    var showResultDialog by remember(mode, arcadeRoundKey) { mutableStateOf(false) }
    var showGuideDialog by remember { mutableStateOf(false) }
    var showRevealConfirmDialog by remember { mutableStateOf(false) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    val isDailyLockedDone = mode == RadarMode.DAILY && dailyCompletedToday && !roundFinished
    val constraints = remember(guesses) { StepRadarEngine.summarizeConstraints(guesses) }

    val guessedIds = remember(guesses) { guesses.map { it.guessedCard.id }.toSet() }

    val freePingReady = guesses.size >= StepRadarEngine.FREE_PING_AFTER_GUESS && !freePingUsed
    val nextPingAvailable = remember(targetCard, revealedPings) {
        val t = targetCard ?: return@remember null
        StepRadarEngine.nextScoutPing(t, revealedPings.map { it.type }.toSet())
    }

    fun displayName(card: StepCard): String = fullNameAliases[card.id] ?: card.name

    fun completeRound(won: Boolean, forfeited: Boolean, finalGuesses: List<RadarGuessRow>) {
        val target = targetCard ?: return
        roundFinished = true
        roundWon = won
        revealedByForfeit = forfeited
        showResultDialog = true
        if (won) confettiTrigger += 1

        val rewards = if (forfeited) {
            Triple("Player Revealed", 0, 10)
        } else {
            StepRadarEngine.calculateRewards(
                won = won,
                guessCount = finalGuesses.size,
                isDaily = mode == RadarMode.DAILY
            )
        }
        rewardSummary = rewards
        if (mode == RadarMode.ARCADE) {
            recentArcadeIds = (recentArcadeIds.toList() + target.id).takeLast(30).toSet()
        }
        onRoundFinished(
            mode == RadarMode.DAILY,
            won,
            finalGuesses.size.coerceAtLeast(1),
            rewards.third,
            rewards.second
        )
    }

    fun submitGuess(picked: StepCard) {
        val target = targetCard ?: return
        if (roundFinished || isDailyLockedDone || picked.id in guessedIds) return
        val provisionalRow = StepRadarEngine.evaluateGuess(picked, target, clubHistoryIndex)
        val remaining = if (picked.id == target.id) {
            1
        } else {
            StepRadarEngine.countPlayersInRange(activePool, guesses + provisionalRow, clubHistoryIndex)
        }
        val updatedGuesses = guesses + provisionalRow.copy(remainingInRange = remaining)
        guesses = updatedGuesses
        focusManager.clearFocus()
        keyboardController?.hide()

        val wonNow = picked.id == target.id
        val lostNow = !wonNow && updatedGuesses.size >= StepRadarEngine.MAX_GUESSES
        if (wonNow || lostNow) {
            completeRound(won = wonNow, forfeited = false, finalGuesses = updatedGuesses)
        }
    }

    fun triggerHint() {
        val nextPing = nextPingAvailable ?: return
        if (roundFinished || isDailyLockedDone) return
        if (freePingReady) {
            freePingUsed = true
            revealedPings = revealedPings + nextPing
        } else {
            scope.launch {
                if (onSpendCoinsForPing(StepRadarEngine.PAID_PING_COST_COINS)) {
                    revealedPings = revealedPings + nextPing
                } else {
                    Toast.makeText(
                        context,
                        "Need ${StepRadarEngine.PAID_PING_COST_COINS} StepCoins (or unlock a free hint after Guess 4).",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    fun copyShareGrid() {
        val text = StepRadarEngine.buildShareGrid(
            dateStr = todayDateStr,
            won = roundWon,
            guesses = guesses,
            isDaily = mode == RadarMode.DAILY,
            pingsUsed = revealedPings.size
        )
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.setPrimaryClip(ClipData.newPlainText("StepRadar Result", text))
        Toast.makeText(context, "Result copied to clipboard", Toast.LENGTH_SHORT).show()
    }

    fun startNextRound() {
        showResultDialog = false
        if (mode == RadarMode.DAILY) {
            mode = RadarMode.ARCADE
        } else {
            arcadeRoundKey += 1
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        StepRadarSonarBackground(isLockedOn = roundWon, modifier = Modifier.fillMaxSize())

        // Fixed top workspace (Header + Mode + Search + Actions) + scrollable board underneath
        val collapseChromeForKeyboard = isKeyboardOpen && !isDailyLockedDone && !roundFinished
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                .padding(horizontal = AppSpacing.PageMargin, vertical = if (collapseChromeForKeyboard) 6.dp else 10.dp),
            verticalArrangement = Arrangement.spacedBy(if (collapseChromeForKeyboard) 6.dp else 10.dp)
        ) {
            // 1 & 2. Compact Header + Mode Bar (collapse smoothly when keyboard is open so guesses stay clear)
            AnimatedVisibility(
                visible = !collapseChromeForKeyboard,
                enter = expandVertically(animationSpec = tween(160)) + fadeIn(animationSpec = tween(140)),
                exit = shrinkVertically(animationSpec = tween(140)) + fadeOut(animationSpec = tween(100))
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // 1. Compact Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBackClick),
                    shape = CircleShape,
                    color = CardWhite,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = InkPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "StepRadar",
                        fontFamily = OutfitFont,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = "$radarWins solved • ${radarDailyStreak}d streak",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Coins Pill
                Surface(
                    shape = FullRoundedShape,
                    color = CoinGoldBg,
                    border = BorderStroke(1.dp, CoinGoldBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = "StepCoins",
                            tint = CoinGold,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "$userCoins",
                            style = MonoSmall,
                            fontWeight = FontWeight.Bold,
                            color = CoinGold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(Modifier.width(8.dp))

                // Guide (?) button
                Surface(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable { showGuideDialog = true },
                    shape = CircleShape,
                    color = CardWhite,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                            contentDescription = "How to play",
                            tint = OceanTeal,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // 2. Compact Mode Bar + Live Counter (replaces the huge radar hero card)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = FullRoundedShape,
                    color = CardWhite,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        ModeChip(
                            label = "Daily",
                            selected = mode == RadarMode.DAILY,
                            checked = dailyCompletedToday,
                            onClick = { mode = RadarMode.DAILY }
                        )
                        ModeChip(
                            label = "Arcade",
                            selected = mode == RadarMode.ARCADE,
                            checked = false,
                            onClick = { mode = RadarMode.ARCADE }
                        )
                    }
                }

                if (!isDailyLockedDone) {
                    Surface(
                        shape = FullRoundedShape,
                        color = if (roundWon) ExactGreenBg else CardWhite,
                        border = BorderStroke(1.dp, if (roundWon) ExactGreen else CardBorder)
                    ) {
                        Text(
                            text = if (roundWon) {
                                "Solved ${guesses.size}/${StepRadarEngine.MAX_GUESSES}"
                            } else {
                                "Guesses ${guesses.size} / ${StepRadarEngine.MAX_GUESSES}"
                            },
                            style = MonoSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (roundWon) ExactGreenInk else InkPrimary,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
                }
            }

            // 3. Daily Already Completed State (compact card, no giant full-screen bloat)
            if (isDailyLockedDone && targetCard != null) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CardWhite,
                    border = BorderStroke(1.dp, CardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Daily Radar Completed",
                                    fontFamily = OutfitFont,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = InkPrimary
                                )
                                Text(
                                    text = if (dailyWonToday) {
                                        "Solved in $dailyGuessesToday/${StepRadarEngine.MAX_GUESSES} guesses • $todayDateStr"
                                    } else {
                                        "Next Daily drops at midnight • $todayDateStr"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = ExactGreen,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        CompactRevealedPlayerCard(
                            card = targetCard,
                            displayName = displayName(targetCard)
                        )

                        Button(
                            onClick = { mode = RadarMode.ARCADE },
                            shape = FullRoundedShape,
                            colors = ButtonDefaults.buttonColors(containerColor = OceanTeal, contentColor = Color.White),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Play Unlimited Arcade", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                // 4. Small Mystery Player Card (no-face silhouette) + Pinned Search Bar + Hint & Reveal Actions
                if (!roundFinished) {
                    Column(verticalArrangement = Arrangement.spacedBy(if (collapseChromeForKeyboard) 6.dp else 8.dp)) {
                        AnimatedVisibility(
                            visible = !collapseChromeForKeyboard,
                            enter = expandVertically(animationSpec = tween(160)) + fadeIn(animationSpec = tween(140)),
                            exit = shrinkVertically(animationSpec = tween(140)) + fadeOut(animationSpec = tween(100))
                        ) {
                            MysteryTargetMiniCard(
                                constraints = constraints,
                                isDaily = mode == RadarMode.DAILY
                            )
                        }

                        RadarSearchSection(
                            roundResetKey = mode to arcadeRoundKey,
                            searchIndex = searchIndex,
                            guessedIds = guessedIds,
                            ownedCardIds = ownedCardIds,
                            fullNameAliases = fullNameAliases,
                            dbReady = dbReady,
                            guessNumber = guesses.size + 1,
                            isKeyboardOpen = isKeyboardOpen,
                            onDismissKeyboard = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            },
                            onSelectPlayer = { candidate -> submitGuess(candidate) }
                        )

                        AnimatedVisibility(
                            visible = !collapseChromeForKeyboard,
                            enter = expandVertically(animationSpec = tween(160)) + fadeIn(animationSpec = tween(140)),
                            exit = shrinkVertically(animationSpec = tween(140)) + fadeOut(animationSpec = tween(100))
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Compact Action Row: Hint + Reveal Player
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (nextPingAvailable != null) {
                                Surface(
                                    modifier = Modifier
                                        .weight(1.35f)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { triggerHint() },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (freePingReady) ExactGreenBg else CloseAmberBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (freePingReady) ExactGreen.copy(alpha = 0.45f) else CloseAmber.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Lightbulb,
                                            contentDescription = null,
                                            tint = if (freePingReady) ExactGreenInk else CloseAmberInk,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (freePingReady) {
                                                "Free Hint"
                                            } else {
                                                "Hint (${StepRadarEngine.PAID_PING_COST_COINS} Coins)"
                                            },
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (freePingReady) ExactGreenInk else CloseAmberInk,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = targetCard != null) { showRevealConfirmDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                color = CrimsonSoft,
                                border = BorderStroke(1.dp, CrimsonBorder)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Visibility,
                                        contentDescription = null,
                                        tint = Primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "Reveal Player",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Primary,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }

                        // Unlocked Hint Chips (compact inline strip)
                        if (revealedPings.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                revealedPings.forEach { ping ->
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = OceanTealSoft,
                                        border = BorderStroke(1.dp, OceanTeal.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = ping.detail,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = OceanTealDark,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(Modifier.width(8.dp))
                                            Text(
                                                text = ping.badge,
                                                style = MonoSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = OceanTeal,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }
                                }
                            }
                        }
                            }
                        }
                    }
                } else {
                    // Slim post-round bar when user dismissed the result popup to inspect their board
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CardWhite,
                        border = BorderStroke(1.dp, CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { showResultDialog = true },
                                shape = FullRoundedShape,
                                border = BorderStroke(1.dp, OceanTeal),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text("View Result", color = OceanTeal, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = { startNextRound() },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(containerColor = OceanTeal, contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (mode == RadarMode.DAILY) "Play Arcade" else "Next Player",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // 5. Compact 1-Line Legend + 5 Column Headers
                AnimatedVisibility(
                    visible = !collapseChromeForKeyboard,
                    enter = expandVertically(animationSpec = tween(160)) + fadeIn(animationSpec = tween(140)),
                    exit = shrinkVertically(animationSpec = tween(140)) + fadeOut(animationSpec = tween(100))
                ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CompactLegendDot(color = ExactGreen, label = "Exact")
                        CompactLegendDot(color = CloseAmber, label = "Close")
                        CompactLegendDot(color = MissSlate, label = "Miss")
                    }
                    Text(
                        text = "Tap ? for rules",
                        style = MaterialTheme.typography.labelSmall,
                        color = OceanTeal,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.clickable { showGuideDialog = true }
                    )
                }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("NAT", "LEAGUE", "CLUB", "POS", "OVR").forEach { col ->
                        Text(
                            text = col,
                            style = MonoSmall.copy(fontSize = 10.5.sp),
                            fontWeight = FontWeight.Bold,
                            color = InkMuted,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 6. Scrollable Guess List (newest guess on top so it's visible immediately below search!)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (guesses.isEmpty()) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = CardWhite.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, CardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 18.dp, vertical = 22.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Make your first guess",
                                        fontFamily = OutfitFont,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Guess any footballer above to compare Nation, League, Club (including former clubs), Position, and OVR.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        val newestFirst = guesses.withIndex().reversed()
                        items(newestFirst, key = { "${it.value.guessedCard.id}_${it.index}" }) { indexed ->
                            RadarGuessCard(
                                guessNumber = indexed.index + 1,
                                row = indexed.value,
                                displayName = displayName(indexed.value.guessedCard)
                            )
                        }
                    }
                }
            }
        }

        // Separate End-of-Round Popup
        if (showResultDialog && roundFinished && targetCard != null && rewardSummary != null) {
            val (rankLabel, coinsEarned, xpEarned) = rewardSummary!!
            RadarResultPopup(
                targetCard = targetCard,
                targetDisplayName = displayName(targetCard),
                won = roundWon,
                revealedByForfeit = revealedByForfeit,
                rankLabel = rankLabel,
                guessCount = guesses.size,
                coinsEarned = coinsEarned,
                xpEarned = xpEarned,
                isDaily = mode == RadarMode.DAILY,
                onShareClick = { copyShareGrid() },
                onNextClick = { startNextRound() },
                onDismiss = { showResultDialog = false }
            )
        }

        // Reveal Player Confirmation Popup
        if (showRevealConfirmDialog) {
            AlertDialog(
                onDismissRequest = { showRevealConfirmDialog = false },
                containerColor = CardWhite,
                titleContentColor = InkPrimary,
                textContentColor = InkSecondary,
                title = {
                    Text(
                        text = "Reveal hidden player?",
                        fontFamily = OutfitFont,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text("This ends the current round and reveals the answer without win rewards.")
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showRevealConfirmDialog = false
                            completeRound(won = false, forfeited = true, finalGuesses = guesses)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White),
                        shape = FullRoundedShape
                    ) {
                        Text("Reveal", fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showRevealConfirmDialog = false }) {
                        Text("Keep Guessing", color = OceanTeal, fontWeight = FontWeight.SemiBold)
                    }
                }
            )
        }

        // Clear How-to-Play & Colour Guide Popup
        if (showGuideDialog) {
            RadarGuidePopup(onDismiss = { showGuideDialog = false })
        }

        CelebrationConfettiOverlay(triggerKey = confettiTrigger, modifier = Modifier.fillMaxSize())
    }
}

@Composable
private fun RadarSearchSection(
    roundResetKey: Any,
    searchIndex: List<RadarSearchEntry>,
    guessedIds: Set<Int>,
    ownedCardIds: Set<Int>,
    fullNameAliases: Map<Int, String>,
    dbReady: Boolean,
    guessNumber: Int,
    isKeyboardOpen: Boolean,
    onDismissKeyboard: () -> Unit,
    onSelectPlayer: (StepCard) -> Unit
) {
    var query by remember(roundResetKey) { mutableStateOf("") }
    var isFocused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }

    val searchResults = remember(searchIndex, query, guessedIds) {
        StepRadarEngine.searchIndexedPlayers(
            index = searchIndex,
            query = query,
            alreadyGuessedIds = guessedIds,
            limit = 6
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BasicTextField(
            value = query,
            onValueChange = { query = it },
            singleLine = true,
            textStyle = TextStyle(
                color = InkPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            ),
            cursorBrush = SolidColor(OceanTeal),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(
                onSearch = {
                    val topMatch = searchResults.firstOrNull()
                    if (topMatch != null) {
                        query = ""
                        onSelectPlayer(topMatch)
                    } else {
                        onDismissKeyboard()
                    }
                }
            ),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { isFocused = it.isFocused },
            decorationBox = { innerTextField ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CardWhite,
                    border = BorderStroke(
                        1.4.dp,
                        if (isFocused || query.isNotEmpty()) OceanTeal else CardBorder
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search footballer",
                            tint = OceanTeal,
                            modifier = Modifier.size(20.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (query.isEmpty()) {
                                Text(
                                    text = "Search footballer (Guess $guessNumber/${StepRadarEngine.MAX_GUESSES})...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = InkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            innerTextField()
                        }
                        if (query.isNotEmpty()) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear",
                                tint = InkMuted,
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable { query = "" }
                            )
                        } else if (isKeyboardOpen) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Hide keyboard",
                                tint = OceanTeal,
                                modifier = Modifier
                                    .size(22.dp)
                                    .clickable { onDismissKeyboard() }
                            )
                        }
                    }
                }
            }
        )

        // Autocomplete Dropdown (bounded compactly while keyboard is open so previous guesses stay visible)
        if (searchResults.isNotEmpty()) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CardWhite,
                border = BorderStroke(1.dp, OceanTeal.copy(alpha = 0.45f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = if (isKeyboardOpen) 168.dp else 240.dp)
            ) {
                LazyColumn {
                    items(searchResults, key = { it.id }) { candidate ->
                        val candidateName = fullNameAliases[candidate.id] ?: candidate.name
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    query = ""
                                    onSelectPlayer(candidate)
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = candidateName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = InkPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (candidate.id in ownedCardIds) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = "Owned",
                                            tint = CloseAmber,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "${candidate.club} • ${candidate.league} • ${candidate.nationCode}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = candidate.position,
                                    style = MonoSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = InkSecondary,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(CardSoft)
                                        .padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                                Text(
                                    text = "${candidate.ovr}",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OceanTealDark,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(OceanTealSoft)
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                )
                            }
                        }
                        HorizontalDivider(color = CardBorder.copy(alpha = 0.6f))
                    }
                }
            }
        } else if (query.trim().length >= 2) {
            Text(
                text = if (!dbReady) {
                    "Loading full player database..."
                } else {
                    "No footballer found for \"${query.trim()}\"."
                },
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }
}

@Composable
private fun ModeChip(
    label: String,
    selected: Boolean,
    checked: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .clip(FullRoundedShape)
            .background(if (selected) OceanTeal else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else InkSecondary,
            maxLines = 1,
            softWrap = false
        )
        if (checked) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Done",
                tint = if (selected) Color(0xFFA7F3D0) else ExactGreen,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

@Composable
private fun CompactLegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Clean, crisp guess card with 5 staggered 3D-flipping tiles (no vibration spam).
 */
@Composable
private fun RadarGuessCard(
    guessNumber: Int,
    row: RadarGuessRow,
    displayName: String
) {
    val card = row.guessedCard
    val flips = remember(card.id, guessNumber) { List(5) { Animatable(0f) } }

    LaunchedEffect(card.id, guessNumber) {
        flips.forEachIndexed { idx, anim ->
            launch {
                delay(idx * 95L)
                anim.animateTo(1f, tween(durationMillis = 280, easing = FastOutSlowInEasing))
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(
            width = if (row.isExactHit) 1.6.dp else 1.dp,
            color = if (row.isExactHit) ExactGreen else CardBorder
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "#$guessNumber",
                        style = MonoSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (row.isExactHit) ExactGreenInk else OceanTeal,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (row.isExactHit) ExactGreenBg else OceanTealSoft)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (row.isExactHit) {
                    Text(
                        text = "Match!",
                        style = MonoSmall,
                        fontWeight = FontWeight.Bold,
                        color = ExactGreen,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                RadarAttributeTile(
                    value = card.nationCode,
                    badge = if (row.nationStatus == RadarTileStatus.CLOSE) "REG" else null,
                    status = row.nationStatus,
                    arrow = RadarArrow.NONE,
                    flip = flips[0].value,
                    modifier = Modifier.weight(1f)
                )
                RadarAttributeTile(
                    value = StepRadarEngine.shortLeagueLabel(card.league),
                    badge = null,
                    status = row.leagueStatus,
                    arrow = RadarArrow.NONE,
                    flip = flips[1].value,
                    modifier = Modifier.weight(1f)
                )
                RadarAttributeTile(
                    value = StepRadarEngine.shortClubLabel(card.club),
                    badge = if (row.clubIsFormer) "EX" else null,
                    status = row.clubStatus,
                    arrow = RadarArrow.NONE,
                    flip = flips[2].value,
                    modifier = Modifier.weight(1f)
                )
                RadarAttributeTile(
                    value = card.position,
                    badge = if (row.positionStatus == RadarTileStatus.CLOSE) "NEAR" else null,
                    status = row.positionStatus,
                    arrow = RadarArrow.NONE,
                    flip = flips[3].value,
                    modifier = Modifier.weight(1f)
                )
                RadarAttributeTile(
                    value = "${card.ovr}",
                    badge = if (row.ovrStatus == RadarTileStatus.CLOSE) "±2" else null,
                    status = row.ovrStatus,
                    arrow = row.ovrArrow,
                    flip = flips[4].value,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RadarAttributeTile(
    value: String,
    badge: String?,
    status: RadarTileStatus,
    arrow: RadarArrow,
    flip: Float,
    modifier: Modifier = Modifier
) {
    val revealed = flip >= 0.5f
    val rotY = if (!revealed) flip * 180f else (flip - 1f) * 180f
    val shape = RoundedCornerShape(10.dp)

    val (bg, textColor) = if (!revealed) {
        CardSoft to InkMuted
    } else {
        when (status) {
            RadarTileStatus.EXACT -> ExactGreen to Color.White
            RadarTileStatus.CLOSE -> CloseAmber to Color.White
            RadarTileStatus.MISS -> MissSlateBg to InkPrimary
        }
    }

    Box(
        modifier = modifier
            .height(54.dp)
            .graphicsLayer {
                rotationY = rotY
                cameraDistance = 12f * density
            }
            .clip(shape)
            .background(bg)
            .padding(horizontal = 3.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (revealed) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = value,
                        fontFamily = OutfitFont,
                        fontSize = if (value.length > 6) 11.5.sp else 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = textColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (arrow != RadarArrow.NONE) {
                        Icon(
                            imageVector = if (arrow == RadarArrow.UP) Icons.Rounded.ArrowUpward else Icons.Rounded.ArrowDownward,
                            contentDescription = null,
                            tint = textColor,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
                if (badge != null) {
                    Text(
                        text = badge,
                        style = MonoSmall.copy(fontSize = 8.5.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White.copy(alpha = 0.92f),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

/**
 * Small horizontal "no-face" mystery footballer card so players immediately see
 * they are searching for a hidden player, with confirmed clues filling in cleanly.
 */
@Composable
private fun MysteryTargetMiniCard(
    constraints: com.stepan.stepball.model.RadarConstraintSummary,
    isDaily: Boolean
) {
    val confirmedParts = buildList {
        constraints.confirmedNation?.let { add(it) }
            ?: constraints.confirmedContinent?.takeIf { it != "OTHER" }?.let { add(it) }
        constraints.confirmedLeague?.let { add(it) }
        constraints.confirmedClub?.let { add(it) }
        constraints.confirmedPosition?.let { add(it) }
        if (constraints.minOvr == constraints.maxOvr) {
            add("${constraints.minOvr} OVR")
        } else if (constraints.minOvr > 50 || constraints.maxOvr < 99) {
            add("${constraints.minOvr}–${constraints.maxOvr} OVR")
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Faceless silhouette avatar box
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(listOf(OceanTealDark, OceanTeal))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = "Hidden player silhouette",
                    tint = Color.White.copy(alpha = 0.35f),
                    modifier = Modifier.size(38.dp)
                )
                Text(
                    text = "?",
                    fontFamily = OutfitFont,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = if (isDaily) "Who is Today's Player?" else "Who is the Hidden Player?",
                    fontFamily = OutfitFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (confirmedParts.isEmpty()) {
                        "Search any footballer below to narrow down the clues"
                    } else {
                        confirmedParts.joinToString(" • ")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = if (confirmedParts.isEmpty()) FontWeight.Normal else FontWeight.SemiBold,
                    color = if (confirmedParts.isEmpty()) InkMuted else OceanTealDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Compact horizontal revealed player card — rich & clear without taking over the whole screen.
 */
@Composable
private fun CompactRevealedPlayerCard(
    card: StepCard,
    displayName: String
) {
    val rarity = card.rarity
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = CardSoft,
        border = BorderStroke(1.dp, CardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Rarity-tinted compact OVR shield
            Column(
                modifier = Modifier
                    .width(58.dp)
                    .height(68.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Brush.linearGradient(rarity.gradientColors))
                    .border(1.2.dp, rarity.borderColor, RoundedCornerShape(12.dp)),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "${card.ovr}",
                    fontFamily = OutfitFont,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    lineHeight = 22.sp
                )
                Text(
                    text = card.position,
                    style = MonoSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.Bold,
                    color = rarity.accentColor
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = displayName,
                    fontFamily = OutfitFont,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = InkPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${card.club} • ${card.league}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = InkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${card.nationality}${card.shirtNumber?.let { " • #$it" } ?: ""} • Age ${card.age}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

/**
 * Separate End-of-Round Popup Dialog (compact player reveal, no share preview clutter).
 */
@Composable
private fun RadarResultPopup(
    targetCard: StepCard,
    targetDisplayName: String,
    won: Boolean,
    revealedByForfeit: Boolean,
    rankLabel: String,
    guessCount: Int,
    coinsEarned: Int,
    xpEarned: Int,
    isDaily: Boolean,
    onShareClick: () -> Unit,
    onNextClick: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, CardBorder),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        won -> ExactGreenBg
                                        revealedByForfeit -> CrimsonSoft
                                        else -> CloseAmberBg
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (won) Icons.Rounded.EmojiEvents else Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = when {
                                    won -> ExactGreen
                                    revealedByForfeit -> Primary
                                    else -> CloseAmber
                                },
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = when {
                                    won -> rankLabel
                                    revealedByForfeit -> "Player Revealed"
                                    else -> "Out of Guesses"
                                },
                                fontFamily = OutfitFont,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = InkPrimary
                            )
                            Text(
                                text = when {
                                    won -> "Solved in $guessCount of ${StepRadarEngine.MAX_GUESSES} guesses"
                                    revealedByForfeit -> "Round ended early"
                                    else -> "Better luck on the next target"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = InkMuted
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close popup",
                        tint = InkMuted,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable(onClick = onDismiss)
                    )
                }

                // Compact Player Reveal
                CompactRevealedPlayerCard(
                    card = targetCard,
                    displayName = targetDisplayName
                )

                // Rewards Strip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PopupStatChip(
                        label = "Guesses",
                        value = if (won) "$guessCount/${StepRadarEngine.MAX_GUESSES}" else "—",
                        tint = OceanTeal,
                        bg = OceanTealSoft,
                        modifier = Modifier.weight(1f)
                    )
                    PopupStatChip(
                        label = "Coins",
                        value = "+$coinsEarned",
                        tint = CoinGold,
                        bg = CoinGoldBg,
                        modifier = Modifier.weight(1f)
                    )
                    PopupStatChip(
                        label = "XP",
                        value = "+$xpEarned",
                        tint = ExactGreenInk,
                        bg = ExactGreenBg,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Actions (No share preview grid!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (guessCount > 0 || won) {
                        OutlinedButton(
                            onClick = onShareClick,
                            shape = FullRoundedShape,
                            border = BorderStroke(1.dp, CardBorder),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = InkPrimary),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Share", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                    Button(
                        onClick = onNextClick,
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(containerColor = OceanTeal, contentColor = Color.White),
                        modifier = Modifier
                            .weight(1.3f)
                            .height(46.dp)
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = if (isDaily) "Play Arcade" else "Next Player",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PopupStatChip(
    label: String,
    value: String,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bg)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            fontFamily = OutfitFont,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold,
            color = tint,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = InkSecondary,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Clean, easy-to-scan How to Play & Colour Guide popup.
 */
@Composable
private fun RadarGuidePopup(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = CardWhite,
            border = BorderStroke(1.dp, CardBorder),
            shadowElevation = 12.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "How to Play StepRadar",
                        fontFamily = OutfitFont,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = InkPrimary
                    )
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Close",
                        tint = InkMuted,
                        modifier = Modifier
                            .size(22.dp)
                            .clickable(onClick = onDismiss)
                    )
                }

                Text(
                    text = "Find the hidden footballer in 8 guesses. Every guess compares 5 attributes against the answer:",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                GuideColorRow(
                    sample = "ESP",
                    bg = ExactGreen,
                    textColor = Color.White,
                    title = "Green — Exact Match",
                    detail = "Exact country, league, current club, position, or OVR."
                )
                GuideColorRow(
                    sample = "EX",
                    bg = CloseAmber,
                    textColor = Color.White,
                    title = "Amber — Close Clue",
                    detail = "Same continent (REG) • Former club (EX) • Adjacent line (FWD↔MID, MID↔DEF) • Within ±2 OVR."
                )
                GuideColorRow(
                    sample = "82 ↑",
                    bg = MissSlateBg,
                    textColor = InkPrimary,
                    title = "Grey & OVR Arrows",
                    detail = "No match. On OVR, ↑ means the target is rated higher; ↓ means lower."
                )

                HorizontalDivider(color = CardBorder)

                Text(
                    text = "Rewards & Hints",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = InkPrimary
                )
                Text(
                    text = "• 1–3 guesses: +75 Coins  •  4–5: +50 Coins  •  6–8: +25 Coins\n• A Free Hint unlocks after Guess 4 (or spend 25 Coins anytime).",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary,
                    lineHeight = 19.sp
                )

                Button(
                    onClick = onDismiss,
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(containerColor = OceanTeal, contentColor = Color.White),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                ) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun GuideColorRow(
    sample: String,
    bg: Color,
    textColor: Color,
    title: String,
    detail: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(50.dp)
                .height(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(bg),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = sample,
                fontFamily = OutfitFont,
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = InkPrimary
            )
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color = InkMuted,
                lineHeight = 17.sp
            )
        }
    }
}
