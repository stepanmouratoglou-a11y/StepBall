package com.stepan.stepball.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrackChanges
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.data.TikiTakaEngine
import com.stepan.stepball.model.RadarGuessRow
import com.stepan.stepball.model.RadarMode
import com.stepan.stepball.model.RadarPingType
import com.stepan.stepball.model.RadarPoolFilter
import com.stepan.stepball.model.RadarScoutPing
import com.stepan.stepball.model.RadarTileStatus
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepRadarEngine
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.StepCardView
import com.stepan.stepball.ui.components.StepRadarSonarBackground
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

private val RadarCyan = Color(0xFF22D3EE)
private val RadarCyanSoft = Color(0xFF67E8F9)
private val RadarGreen = Color(0xFF10B981)
private val RadarGreenDark = Color(0xFF064E3B)
private val RadarAmber = Color(0xFFF59E0B)
private val RadarAmberDark = Color(0xFF78350F)
private val RadarSlate = Color(0xFF1E293B)
private val RadarSlateBorder = Color(0xFF475569)

/**
 * StepRadar — Attribute-based football deduction game powered by StepCards + `players_master.json`
 * transfer history. Features Daily Radar (deterministic date seed + shareable emoji grid) and
 * Unlimited Arcade (coin-farming tiers), live narrowing radar counter, staggered 3D tile flips,
 * and Scout Ping hints.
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
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    // Load club transfer history from cached TikiTakaEngine (`players_master.json`) off main thread
    var clubHistoryIndex by remember { mutableStateOf<Map<String, Set<String>>>(emptyMap()) }
    LaunchedEffect(Unit) {
        clubHistoryIndex = withContext(Dispatchers.IO) {
            runCatching {
                val master = TikiTakaEngine.getInstance(context.applicationContext).players
                StepRadarEngine.buildClubHistoryIndex(master)
            }.getOrDefault(emptyMap())
        }
    }

    var mode by remember { mutableStateOf(if (dailyCompletedToday) RadarMode.ARCADE else RadarMode.DAILY) }
    var arcadeFilter by remember { mutableStateOf(RadarPoolFilter.ALL_STARS) }
    var arcadeRoundKey by remember { mutableIntStateOf(0) }
    var recentArcadeIds by remember { mutableStateOf<Set<Int>>(emptySet()) }

    val activePool = remember(catalog, mode, arcadeFilter) {
        if (mode == RadarMode.DAILY) {
            StepRadarEngine.poolForFilter(catalog, RadarPoolFilter.ALL_STARS)
        } else {
            StepRadarEngine.poolForFilter(catalog, arcadeFilter)
        }
    }

    val targetCard = remember(catalog, mode, todayDateStr, arcadeFilter, arcadeRoundKey) {
        if (catalog.isEmpty()) null
        else if (mode == RadarMode.DAILY) {
            StepRadarEngine.pickDailyTarget(catalog, todayDateStr)
        } else {
            StepRadarEngine.pickArcadeTarget(
                catalog = catalog,
                filter = arcadeFilter,
                excludeIds = recentArcadeIds,
                random = Random(System.nanoTime())
            )
        }
    }

    var guesses by remember(mode, arcadeRoundKey, arcadeFilter) { mutableStateOf<List<RadarGuessRow>>(emptyList()) }
    var revealedPings by remember(mode, arcadeRoundKey, arcadeFilter) { mutableStateOf<List<RadarScoutPing>>(emptyList()) }
    var freePingUsed by remember(mode, arcadeRoundKey, arcadeFilter) { mutableStateOf(false) }
    var query by remember(mode, arcadeRoundKey, arcadeFilter) { mutableStateOf("") }
    var showIntelDrawer by remember(mode, arcadeRoundKey, arcadeFilter) { mutableStateOf(false) }
    var roundFinished by remember(mode, arcadeRoundKey, arcadeFilter) { mutableStateOf(false) }
    var roundWon by remember(mode, arcadeRoundKey, arcadeFilter) { mutableStateOf(false) }
    var rewardSummary by remember(mode, arcadeRoundKey, arcadeFilter) { mutableStateOf<Triple<String, Int, Int>?>(null) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    val isDailyLockedDone = mode == RadarMode.DAILY && dailyCompletedToday && !roundFinished

    val liveInRange = remember(activePool, guesses, clubHistoryIndex) {
        if (guesses.isEmpty()) activePool.size
        else guesses.last().remainingInRange
    }
    val animatedInRange by animateIntAsState(
        targetValue = liveInRange,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "radar_in_range"
    )

    val guessedIds = remember(guesses) { guesses.map { it.guessedCard.id }.toSet() }
    val searchResults = remember(catalog, query, guessedIds) {
        StepRadarEngine.searchPlayers(catalog, query, guessedIds, limit = 7)
    }
    val constraints = remember(guesses) { StepRadarEngine.summarizeConstraints(guesses) }

    val freePingReady = guesses.size >= StepRadarEngine.FREE_PING_AFTER_GUESS && !freePingUsed
    val nextPingAvailable = remember(targetCard, revealedPings) {
        val t = targetCard ?: return@remember null
        StepRadarEngine.nextScoutPing(t, revealedPings.map { it.type }.toSet())
    }

    fun submitGuess(picked: StepCard) {
        val target = targetCard ?: return
        if (roundFinished || isDailyLockedDone || picked.id in guessedIds) return
        val provisionalRow = StepRadarEngine.evaluateGuess(picked, target, clubHistoryIndex)
        val provisionalList = guesses + provisionalRow
        val remaining = if (picked.id == target.id) {
            1
        } else {
            StepRadarEngine.countPlayersInRange(activePool, provisionalList, clubHistoryIndex)
        }
        val finalRow = provisionalRow.copy(remainingInRange = remaining)
        val updatedGuesses = guesses + finalRow
        guesses = updatedGuesses
        query = ""

        val wonNow = picked.id == target.id
        val lostNow = !wonNow && updatedGuesses.size >= StepRadarEngine.MAX_GUESSES

        if (wonNow || lostNow) {
            roundFinished = true
            roundWon = wonNow
            if (wonNow) {
                confettiTrigger += 1
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            }
            val rewards = StepRadarEngine.calculateRewards(
                won = wonNow,
                guessCount = updatedGuesses.size,
                isDaily = mode == RadarMode.DAILY
            )
            rewardSummary = rewards
            if (mode == RadarMode.ARCADE) {
                recentArcadeIds = (recentArcadeIds.toList() + target.id).takeLast(30).toSet()
            }
            onRoundFinished(
                mode == RadarMode.DAILY,
                wonNow,
                updatedGuesses.size,
                rewards.third,
                rewards.second
            )
        }
    }

    fun triggerScoutPing() {
        val nextPing = nextPingAvailable ?: return
        if (roundFinished || isDailyLockedDone) return
        if (freePingReady) {
            freePingUsed = true
            revealedPings = revealedPings + nextPing
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
        } else {
            scope.launch {
                val paid = onSpendCoinsForPing(StepRadarEngine.PAID_PING_COST_COINS)
                if (paid) {
                    revealedPings = revealedPings + nextPing
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                } else {
                    Toast.makeText(
                        context,
                        "Need ${StepRadarEngine.PAID_PING_COST_COINS} StepCoins (or wait until Guess 4 for a Free Ping!)",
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
        Toast.makeText(context, "Spoiler-free Radar grid copied!", Toast.LENGTH_SHORT).show()
    }

    Box(modifier = modifier.fillMaxSize()) {
        StepRadarSonarBackground(
            isLockedOn = roundWon,
            modifier = Modifier.fillMaxSize()
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                horizontal = AppSpacing.PageMargin,
                vertical = AppSpacing.GutterMd
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Tactical Radar Header + Live Glowing Range Counter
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
                        color = Color.White.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, RadarCyan.copy(alpha = 0.35f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to StepHub",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "StepRadar",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = if (mode == RadarMode.DAILY) {
                                "DAILY STREAK $radarDailyStreak • $radarWins LOCKED"
                            } else {
                                "$radarWins LOCKED • $userCoins COINS"
                            },
                            style = MonoSmall,
                            color = RadarCyanSoft,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    LiveRadarRangePill(
                        inRange = animatedInRange,
                        isLocked = roundWon || animatedInRange <= 1,
                        onClick = { showIntelDrawer = !showIntelDrawer }
                    )
                }
            }

            // 2. Collapsible Radar Lock Intel Drawer (confirmed constraints so far)
            item {
                AnimatedVisibility(
                    visible = showIntelDrawer,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    RadarIntelSummaryCard(
                        constraints = constraints,
                        inRange = liveInRange,
                        totalPool = activePool.size
                    )
                }
            }

            // 3. Mode Switcher (Daily Radar | Unlimited Arcade) + Pool Selector
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = FullRoundedShape,
                        color = Color(0xFF04141F).copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, RadarCyan.copy(alpha = 0.28f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            RadarMode.entries.forEach { tab ->
                                val selected = mode == tab
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(FullRoundedShape)
                                        .clickable { mode = tab },
                                    shape = FullRoundedShape,
                                    color = if (selected) RadarCyan.copy(alpha = 0.22f) else Color.Transparent,
                                    border = if (selected) BorderStroke(1.dp, RadarCyan) else null
                                ) {
                                    Row(
                                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            color = if (selected) Color.White else Color.White.copy(alpha = 0.65f),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                        if (tab == RadarMode.DAILY && dailyCompletedToday) {
                                            Spacer(Modifier.width(5.dp))
                                            Icon(
                                                imageVector = Icons.Rounded.CheckCircle,
                                                contentDescription = "Daily complete",
                                                tint = RadarGreen,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Arcade pool toggle (only changeable before first guess of an Arcade round)
                    if (mode == RadarMode.ARCADE) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "GUESS ${guesses.size} / ${StepRadarEngine.MAX_GUESSES}",
                                style = MonoSmall,
                                color = RadarCyanSoft,
                                maxLines = 1,
                                softWrap = false
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                RadarPoolFilter.entries.forEach { f ->
                                    val sel = arcadeFilter == f
                                    Surface(
                                        modifier = Modifier
                                            .clip(FullRoundedShape)
                                            .clickable(enabled = guesses.isEmpty() || roundFinished) {
                                                arcadeFilter = f
                                                arcadeRoundKey += 1
                                            },
                                        shape = FullRoundedShape,
                                        color = if (sel) RadarGreen.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (sel) RadarGreen else Color.White.copy(alpha = 0.18f)
                                        )
                                    ) {
                                        Text(
                                            text = f.label,
                                            style = MonoSmall,
                                            color = if (sel) Color(0xFFA7F3D0) else Color.White.copy(alpha = 0.7f),
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 4. Daily Already Completed Banner (if returning to Daily Radar today)
            if (isDailyLockedDone && targetCard != null) {
                item {
                    DailyCompletedSummaryCard(
                        targetCard = targetCard,
                        todayDateStr = todayDateStr,
                        won = dailyWonToday,
                        guessCount = dailyGuessesToday,
                        onPlayArcade = { mode = RadarMode.ARCADE }
                    )
                }
            }

            // 5. Search Input + Autocomplete Dropdown + Scout Ping Bar (when active)
            if (!roundFinished && !isDailyLockedDone) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF061B27).copy(alpha = 0.94f),
                            border = BorderStroke(1.3.dp, RadarCyan.copy(alpha = 0.55f)),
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
                                    tint = RadarCyan,
                                    modifier = Modifier.size(20.dp)
                                )
                                Box(modifier = Modifier.weight(1f)) {
                                    if (query.isEmpty()) {
                                        Text(
                                            text = "Search footballer (Guess ${guesses.size + 1}/${StepRadarEngine.MAX_GUESSES})...",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White.copy(alpha = 0.48f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = query,
                                        onValueChange = { query = it },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            color = Color.White,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        cursorBrush = SolidColor(RadarCyan),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (query.isNotEmpty()) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Clear search",
                                        tint = Color.White.copy(alpha = 0.7f),
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clickable { query = "" }
                                    )
                                }
                            }
                        }

                        // Autocomplete Dropdown
                        if (searchResults.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF072130),
                                border = BorderStroke(1.dp, RadarCyan.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column {
                                    searchResults.forEachIndexed { idx, candidate ->
                                        val isScouted = candidate.id in ownedCardIds
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { submitGuess(candidate) }
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = candidate.name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (isScouted) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Star,
                                                            contentDescription = "Owned in Binder",
                                                            tint = Color(0xFFFCD34D),
                                                            modifier = Modifier.size(13.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = "${candidate.club} • ${candidate.league} • ${candidate.nationCode}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Color.White.copy(alpha = 0.65f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Surface(
                                                    shape = FullRoundedShape,
                                                    color = Color.White.copy(alpha = 0.12f)
                                                ) {
                                                    Text(
                                                        text = candidate.position,
                                                        style = MonoSmall,
                                                        color = RadarCyanSoft,
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Surface(
                                                    shape = FullRoundedShape,
                                                    color = RadarCyan.copy(alpha = 0.22f)
                                                ) {
                                                    Text(
                                                        text = "${candidate.ovr}",
                                                        style = MonoSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.White,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        if (idx < searchResults.lastIndex) {
                                            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                                        }
                                    }
                                }
                            }
                        }

                        // Scout Ping Action Bar
                        if (nextPingAvailable != null) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { triggerScoutPing() },
                                shape = RoundedCornerShape(14.dp),
                                color = if (freePingReady) {
                                    RadarGreen.copy(alpha = 0.20f)
                                } else {
                                    Color(0xFF0A2434).copy(alpha = 0.9f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (freePingReady) RadarGreen else Color(0xFFFBBF24).copy(alpha = 0.45f)
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 9.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Radar,
                                            contentDescription = "Scout Ping",
                                            tint = if (freePingReady) Color(0xFF34D399) else Color(0xFFFBBF24),
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = "Scout Ping: ${nextPingAvailable.type.title}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = FullRoundedShape,
                                        color = if (freePingReady) RadarGreen else Color(0xFFF59E0B).copy(alpha = 0.25f)
                                    ) {
                                        Text(
                                            text = if (freePingReady) "FREE" else "${StepRadarEngine.PAID_PING_COST_COINS} COINS",
                                            style = MonoSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (freePingReady) Color(0xFF022C22) else Color(0xFFFDE68A),
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Active Scout Ping Clues (if any revealed)
            if (revealedPings.isNotEmpty() && !isDailyLockedDone) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        revealedPings.forEach { ping ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFF082F49).copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, RadarCyan.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.AutoAwesome,
                                            contentDescription = null,
                                            tint = RadarCyan,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = ping.detail,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFFE0F2FE),
                                            maxLines = 2
                                        )
                                    }
                                    Surface(
                                        shape = FullRoundedShape,
                                        color = RadarCyan.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = ping.badge,
                                            style = MonoSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = RadarCyanSoft,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. End-of-Round Result Card (with Target StepCard Reveal + Share Result)
            if (roundFinished && targetCard != null && rewardSummary != null) {
                item {
                    val (rankLabel, coinsEarned, xpEarned) = rewardSummary!!
                    RadarRoundResultCard(
                        targetCard = targetCard,
                        won = roundWon,
                        rankLabel = rankLabel,
                        guessCount = guesses.size,
                        coinsEarned = coinsEarned,
                        xpEarned = xpEarned,
                        isDaily = mode == RadarMode.DAILY,
                        onShareClick = { copyShareGrid() },
                        onNextClick = {
                            if (mode == RadarMode.DAILY) {
                                mode = RadarMode.ARCADE
                            } else {
                                arcadeRoundKey += 1
                            }
                        }
                    )
                }
            }

            // 8. 5-Column Radar Board Headers
            if (!isDailyLockedDone) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("NAT", "LGE", "CLUB", "POS", "OVR").forEach { col ->
                            Text(
                                text = col,
                                style = MonoSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = RadarCyanSoft.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 9. Submitted Guesses (newest first or chronological? Chronological feels like Wordle/Who Are Ya)
                itemsIndexed(guesses, key = { idx, row -> "${row.guessedCard.id}_$idx" }) { index, row ->
                    RadarGuessFlipRow(
                        guessNumber = index + 1,
                        row = row,
                        onGreenTileReveal = {
                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    )
                }

                // 10. Remaining Empty Slots (shows how many guesses remain)
                if (!roundFinished) {
                    val remainingSlots = (StepRadarEngine.MAX_GUESSES - guesses.size).coerceAtLeast(0)
                    if (remainingSlots > 0) {
                        item {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                repeat(minOf(remainingSlots, 3)) { offset ->
                                    val slotNum = guesses.size + offset + 1
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color.White.copy(alpha = 0.04f),
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.10f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "SCAN SLOT #$slotNum",
                                                style = MonoSmall,
                                                color = Color.White.copy(alpha = 0.35f)
                                            )
                                            Text(
                                                text = if (slotNum == StepRadarEngine.FREE_PING_AFTER_GUESS + 1) {
                                                    "Free Ping unlocked after #4"
                                                } else {
                                                    "Awaiting target..."
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White.copy(alpha = 0.32f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 11. Legend Footer
                item {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.Black.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            LegendDot(color = RadarGreen, label = "Exact")
                            LegendDot(color = RadarAmber, label = "Close / Ex-Club / ±2")
                            LegendDot(color = RadarSlateBorder, label = "Miss")
                        }
                    }
                }
            }
        }

        CelebrationConfettiOverlay(
            triggerKey = confettiTrigger,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun LiveRadarRangePill(
    inRange: Int,
    isLocked: Boolean,
    onClick: () -> Unit
) {
    val infinite = rememberInfiniteTransition(label = "radar_dot_pulse")
    val pulse by infinite.animateFloat(
        initialValue = 0.82f,
        targetValue = 1.22f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_scale"
    )
    val accent = if (isLocked) RadarGreen else RadarCyan

    Surface(
        modifier = Modifier
            .clip(FullRoundedShape)
            .clickable(onClick = onClick),
        shape = FullRoundedShape,
        color = Color(0xFF041C28).copy(alpha = 0.92f),
        border = BorderStroke(1.2.dp, accent)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .scale(pulse)
                    .clip(CircleShape)
                    .background(accent)
            )
            Text(
                text = if (isLocked) "LOCKED" else "$inRange LEFT",
                style = MonoSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (isLocked) Color(0xFFA7F3D0) else RadarCyanSoft,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun RadarIntelSummaryCard(
    constraints: com.stepan.stepball.model.RadarConstraintSummary,
    inRange: Int,
    totalPool: Int
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF05202E).copy(alpha = 0.94f),
        border = BorderStroke(1.dp, RadarCyan.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.GpsFixed,
                        contentDescription = null,
                        tint = RadarCyan,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Radar Lock Intel",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
                Text(
                    text = "$inRange / $totalPool in range",
                    style = MonoSmall,
                    color = RadarCyanSoft
                )
            }
            Text(
                text = buildString {
                    append("Nation: ${constraints.confirmedNation ?: constraints.confirmedContinent?.let { "$it (Region)" } ?: "Unknown"}")
                    append("  •  League: ${constraints.confirmedLeague ?: "Unknown"}\n")
                    append("Club: ${constraints.confirmedClub ?: if (constraints.formerClubs.isNotEmpty()) "Ex: ${constraints.formerClubs.joinToString()}" else "Unknown"}")
                    append("  •  Pos: ${constraints.confirmedPosition ?: "Any"}\n")
                    append("OVR Window: ${constraints.minOvr} – ${constraints.maxOvr}")
                },
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
                lineHeight = 18.sp
            )
        }
    }
}

/**
 * Renders one submitted guess row with 5 staggered 3D-flipping attribute tiles (120 ms apart).
 */
@Composable
private fun RadarGuessFlipRow(
    guessNumber: Int,
    row: RadarGuessRow,
    onGreenTileReveal: () -> Unit
) {
    val card = row.guessedCard
    val tileFlipProgress = remember(card.id, guessNumber) {
        List(5) { Animatable(0f) }
    }
    val statuses = listOf(
        row.nationStatus,
        row.leagueStatus,
        row.clubStatus,
        row.positionStatus,
        row.ovrStatus
    )

    LaunchedEffect(card.id, guessNumber) {
        tileFlipProgress.forEachIndexed { idx, anim ->
            launch {
                delay(idx * 120L)
                anim.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing)
                )
                if (statuses[idx] == RadarTileStatus.EXACT) {
                    onGreenTileReveal()
                }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFF061B26).copy(alpha = 0.88f),
        border = BorderStroke(
            1.dp,
            if (row.isExactHit) RadarGreen else Color.White.copy(alpha = 0.12f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "#$guessNumber  ${card.name}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (row.isExactHit) "TARGET LOCKED" else "→ ${row.remainingInRange} left",
                    style = MonoSmall,
                    color = if (row.isExactHit) Color(0xFF34D399) else RadarCyanSoft.copy(alpha = 0.8f),
                    maxLines = 1,
                    softWrap = false
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                RadarFlipTile(
                    value = card.nationCode,
                    subTag = if (row.nationStatus == RadarTileStatus.CLOSE) "REG" else null,
                    status = row.nationStatus,
                    flipProgress = tileFlipProgress[0].value,
                    modifier = Modifier.weight(1f)
                )
                RadarFlipTile(
                    value = StepRadarEngine.shortLeagueLabel(card.league),
                    subTag = null,
                    status = row.leagueStatus,
                    flipProgress = tileFlipProgress[1].value,
                    modifier = Modifier.weight(1f)
                )
                RadarFlipTile(
                    value = StepRadarEngine.shortClubLabel(card.club),
                    subTag = if (row.clubIsFormer) "EX" else null,
                    status = row.clubStatus,
                    flipProgress = tileFlipProgress[2].value,
                    modifier = Modifier.weight(1f)
                )
                RadarFlipTile(
                    value = card.position,
                    subTag = if (row.positionStatus == RadarTileStatus.CLOSE) "NEAR" else null,
                    status = row.positionStatus,
                    flipProgress = tileFlipProgress[3].value,
                    modifier = Modifier.weight(1f)
                )
                RadarFlipTile(
                    value = "${card.ovr}${row.ovrArrow.symbol}",
                    subTag = if (row.ovrStatus == RadarTileStatus.CLOSE) "±2" else null,
                    status = row.ovrStatus,
                    flipProgress = tileFlipProgress[4].value,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun RadarFlipTile(
    value: String,
    subTag: String?,
    status: RadarTileStatus,
    flipProgress: Float,
    modifier: Modifier = Modifier
) {
    // 0f -> 0.5f rotates 0 -> 90deg (unflipped slate); 0.5f -> 1f rotates -90 -> 0deg (revealed color)
    val revealed = flipProgress >= 0.5f
    val rotY = if (!revealed) flipProgress * 180f else (flipProgress - 1f) * 180f

    val (bgColor, borderColor, textColor) = if (!revealed) {
        Triple(Color(0xFF0F2536), RadarCyan.copy(alpha = 0.25f), Color.White.copy(alpha = 0.45f))
    } else {
        when (status) {
            RadarTileStatus.EXACT -> Triple(RadarGreenDark, RadarGreen, Color(0xFFECFDF5))
            RadarTileStatus.CLOSE -> Triple(RadarAmberDark, RadarAmber, Color(0xFFFEF3C7))
            RadarTileStatus.MISS -> Triple(RadarSlate, RadarSlateBorder, Color(0xFFCBD5E1))
        }
    }

    Box(
        modifier = modifier
            .height(50.dp)
            .graphicsLayer {
                rotationY = rotY
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(10.dp))
            .background(bgColor)
            .border(1.2.dp, borderColor, RoundedCornerShape(10.dp))
            .padding(horizontal = 3.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (!revealed) {
            Icon(
                imageVector = Icons.Rounded.TrackChanges,
                contentDescription = null,
                tint = RadarCyan.copy(alpha = 0.45f),
                modifier = Modifier.size(16.dp)
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = value,
                    style = MonoSmall.copy(fontSize = 11.sp),
                    fontWeight = FontWeight.ExtraBold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                if (subTag != null) {
                    Text(
                        text = subTag,
                        style = MonoSmall.copy(fontSize = 8.5.sp),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFDE68A),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun RadarRoundResultCard(
    targetCard: StepCard,
    won: Boolean,
    rankLabel: String,
    guessCount: Int,
    coinsEarned: Int,
    xpEarned: Int,
    isDaily: Boolean,
    onShareClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF041C28).copy(alpha = 0.96f),
        border = BorderStroke(1.5.dp, if (won) RadarGreen else Color(0xFFF87171)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = if (won) Color(0xFFFCD34D) else Color(0xFFFCA5A5),
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = if (won) "$rankLabel • $guessCount/${StepRadarEngine.MAX_GUESSES}" else "Signal Lost",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }

            StepCardView(
                card = targetCard,
                compact = true,
                modifier = Modifier.width(178.dp)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = FullRoundedShape,
                    color = Color(0xFFF59E0B).copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color(0xFFFBBF24))
                ) {
                    Text(
                        text = "+$coinsEarned Coins",
                        style = MonoMedium,
                        color = Color(0xFFFDE68A),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Surface(
                    shape = FullRoundedShape,
                    color = RadarCyan.copy(alpha = 0.20f),
                    border = BorderStroke(1.dp, RadarCyan)
                ) {
                    Text(
                        text = "+$xpEarned XP",
                        style = MonoMedium,
                        color = RadarCyanSoft,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onShareClick,
                    shape = FullRoundedShape,
                    border = BorderStroke(1.dp, RadarCyan),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RadarCyanSoft),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("Share Grid", maxLines = 1, softWrap = false)
                }

                Button(
                    onClick = onNextClick,
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RadarGreen,
                        contentColor = Color(0xFF022C22)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = if (isDaily) "Play Arcade" else "Next Target",
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }
    }
}

@Composable
private fun DailyCompletedSummaryCard(
    targetCard: StepCard,
    todayDateStr: String,
    won: Boolean,
    guessCount: Int,
    onPlayArcade: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = Color(0xFF041C28).copy(alpha = 0.94f),
        border = BorderStroke(1.2.dp, RadarCyan.copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "DAILY RADAR COMPLETE • $todayDateStr",
                style = MonoSmall,
                color = RadarCyanSoft
            )
            Text(
                text = if (won) "Target Locked in $guessCount/${StepRadarEngine.MAX_GUESSES}!" else "Today's Target Escaped",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            StepCardView(
                card = targetCard,
                compact = true,
                modifier = Modifier.width(172.dp)
            )
            Text(
                text = "A fresh Daily Radar target drops at midnight. Keep farming coins in Unlimited Arcade!",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFCBD5E1),
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onPlayArcade,
                shape = FullRoundedShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RadarCyan,
                    contentColor = Color(0xFF021620)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Switch to Unlimited Arcade",
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f),
            maxLines = 1,
            softWrap = false
        )
    }
}
