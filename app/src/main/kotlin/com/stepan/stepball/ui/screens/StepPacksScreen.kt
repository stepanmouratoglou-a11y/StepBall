package com.stepan.stepball.ui.screens

import android.widget.Toast
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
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
import com.stepan.stepball.model.DailySbcChallenge
import com.stepan.stepball.model.DailySbcEvaluation
import com.stepan.stepball.model.PackOpenResult
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCardRarity
import com.stepan.stepball.model.StepCardUtility
import com.stepan.stepball.model.StepHubDailyClock
import com.stepan.stepball.model.StepHubDailyGenerator
import com.stepan.stepball.model.StepHubDailyState
import com.stepan.stepball.model.StepPackTier
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.FlipStepCard
import com.stepan.stepball.ui.components.StepCardView
import com.stepan.stepball.ui.components.StepPacksVaultBackground
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
import com.stepan.stepball.ui.theme.DisplayLgMobile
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
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun StepPacksScreen(
    userStats: UserStats,
    catalog: List<StepCard>,
    collectionState: StepCardCollectionState,
    dailyState: StepHubDailyState = StepHubDailyState(),
    onOpenPack: suspend (StepPackTier) -> Result<PackOpenResult>,
    onClaimFreeDailyPack: suspend () -> Result<PackOpenResult> = {
        Result.failure(IllegalStateException("Free pack already claimed today"))
    },
    onSubmitDailySbc: suspend (DailySbcChallenge) -> Result<PackOpenResult> = {
        Result.failure(IllegalStateException("Daily swap unavailable"))
    },
    onQuickSellAllDuplicates: suspend () -> Int,
    onQuickSellSingleDuplicate: suspend (Int) -> Int,
    onSetCaptainCard: (Int?) -> Unit = {},
    onTogglePinnedCard: (Int) -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    var activeTab by remember { mutableIntStateOf(0) } // 0 = Packs, 1 = Binder
    var isOpening by remember { mutableStateOf(false) }
    var activePackResult by remember { mutableStateOf<PackOpenResult?>(null) }
    var inspectingCard by remember { mutableStateOf<StepCard?>(null) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    var searchQuery by remember { mutableStateOf("") }
    var selectedRarityFilter by remember { mutableStateOf<StepCardRarity?>(null) }

    val formattedCoins = remember(userStats.coins) {
        NumberFormat.getNumberInstance(Locale.US).format(userStats.coins)
    }
    val resetCountdown = remember { StepHubDailyClock.countdownToResetLabel() }
    val todaySbc = remember(dailyState.date, catalog) {
        StepHubDailyGenerator.generateDailySbc(dailyState.date, catalog)
    }
    val sbcEval = remember(todaySbc, collectionState, catalog, dailyState.dailySbcCompleted) {
        StepHubDailyGenerator.evaluateSbc(
            sbc = todaySbc,
            collectionState = collectionState,
            catalog = catalog,
            completedToday = dailyState.dailySbcCompleted
        )
    }

    val ownedCards = remember(catalog, collectionState.ownedCardCounts) {
        catalog.filter { (collectionState.ownedCardCounts[it.id] ?: 0) > 0 }
            .sortedWith(compareByDescending<StepCard> { it.ovr }.thenBy { it.name })
    }

    val filteredBinder = remember(ownedCards, searchQuery, selectedRarityFilter) {
        val q = searchQuery.trim().lowercase()
        ownedCards.filter { card ->
            val matchesRarity = selectedRarityFilter == null || card.rarity == selectedRarityFilter
            val matchesQuery = q.isBlank() ||
                card.name.lowercase().contains(q) ||
                card.club.lowercase().contains(q) ||
                card.league.lowercase().contains(q) ||
                card.nationality.lowercase().contains(q)
            matchesRarity && matchesQuery
        }
    }

    val duplicateValueCoins = remember(catalog, collectionState.ownedCardCounts) {
        val byId = catalog.associateBy { it.id }
        collectionState.ownedCardCounts.entries.sumOf { (id, count) ->
            if (count > 1) (count - 1) * (byId[id]?.rarity?.quickSellCoins ?: 12) else 0
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        StepPacksVaultBackground(modifier = Modifier.fillMaxSize())
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                horizontal = AppSpacing.PageMargin,
                vertical = AppSpacing.GutterMd
            ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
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
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = OnSurface,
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
                            text = "StepPacks & Binder",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${collectionState.uniqueOwnedCount} / ${catalog.size} Cards • ${collectionState.packsOpened} Packs",
                            style = MonoSmall,
                            color = Primary,
                            maxLines = 1
                        )
                    }

                    Box(
                        modifier = Modifier
                            .shadow(4.dp, FullRoundedShape, ambientColor = Color(0xFFC68A1E))
                            .clip(FullRoundedShape)
                            .background(Brush.verticalGradient(listOf(Color.White, Color(0xFFFFF3DE))))
                            .border(1.dp, SecondaryContainer, FullRoundedShape)
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = "StepCoins",
                                tint = Color(0xFFC68A1E),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = formattedCoins,
                                style = MonoSmall,
                                color = Secondary10,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // 2. Segmented Switcher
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
                        listOf("Open Packs", "My Binder (${collectionState.uniqueOwnedCount})").forEachIndexed { idx, label ->
                            val selected = activeTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(FullRoundedShape)
                                    .background(if (selected) Color(0xFF6D28D9) else Color.Transparent)
                                    .clickable { activeTab = idx }
                                    .padding(vertical = 10.dp, horizontal = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else OnSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (activeTab == 0) {
                // 2a. Free Daily StepPack (24-hour reset timer)
                item {
                    FreeDailyPackBanner(
                        claimedToday = dailyState.freeDailyPackClaimed,
                        resetCountdown = resetCountdown,
                        isOpening = isOpening,
                        onClaimClick = {
                            if (isOpening || dailyState.freeDailyPackClaimed) return@FreeDailyPackBanner
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            isOpening = true
                            scope.launch {
                                onClaimFreeDailyPack()
                                    .onSuccess { result ->
                                        activePackResult = result
                                    }
                                    .onFailure { err ->
                                        Toast.makeText(
                                            context,
                                            err.localizedMessage ?: "Free pack already claimed today!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                isOpening = false
                            }
                        }
                    )
                }

                // 2b. Daily Card Swap (Mini SBC: trade duplicates + binder condition for Gold/Legend Pack)
                item {
                    DailyCardSwapSbcCard(
                        sbc = todaySbc,
                        evaluation = sbcEval,
                        resetCountdown = resetCountdown,
                        isSubmitting = isOpening,
                        onSubmitClick = {
                            if (isOpening || !sbcEval.canSubmit) return@DailyCardSwapSbcCard
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            isOpening = true
                            scope.launch {
                                onSubmitDailySbc(todaySbc)
                                    .onSuccess { result ->
                                        activePackResult = result
                                    }
                                    .onFailure { err ->
                                        Toast.makeText(
                                            context,
                                            err.localizedMessage ?: "Swap requirements not met yet!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                isOpening = false
                            }
                        }
                    )
                }

                // PACK SHOP
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)) {
                        StepPackTier.entries.forEach { tier ->
                            val canAfford = userStats.coins >= tier.costCoins
                            StepPackShopCard(
                                tier = tier,
                                canAfford = canAfford,
                                isOpening = isOpening,
                                onOpenClick = {
                                    if (isOpening) return@StepPackShopCard
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    isOpening = true
                                    scope.launch {
                                        onOpenPack(tier)
                                            .onSuccess { result ->
                                                activePackResult = result
                                            }
                                            .onFailure { err ->
                                                Toast.makeText(
                                                    context,
                                                    err.localizedMessage ?: "Not enough StepCoins!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        isOpening = false
                                    }
                                }
                            )
                        }
                    }
                }
            } else {
                // CARD BINDER
                if (collectionState.totalDuplicateCount > 0) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = Secondary95,
                            border = BorderStroke(1.dp, SecondaryContainer)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${collectionState.totalDuplicateCount} Duplicate Card${if (collectionState.totalDuplicateCount == 1) "" else "s"}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Secondary10
                                    )
                                    Text(
                                        text = "Quick-sell extras for StepCoins",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    modifier = Modifier
                                        .clip(FullRoundedShape)
                                        .clickable {
                                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                            scope.launch {
                                                val earned = onQuickSellAllDuplicates()
                                                if (earned > 0) {
                                                    Toast.makeText(
                                                        context,
                                                        "Sold duplicates for +$earned StepCoins!",
                                                        Toast.LENGTH_SHORT
                                                    ).show()
                                                }
                                            }
                                        },
                                    shape = FullRoundedShape,
                                    color = Tertiary
                                ) {
                                    Text(
                                        text = "Sell +$duplicateValueCoins",
                                        style = MonoSmall,
                                        color = Color.White,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        singleLine = true,
                        placeholder = { Text("Search name, club, league, nation...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceContainerLowest,
                            unfocusedContainerColor = SurfaceContainerLowest,
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPill(
                            label = "All (${ownedCards.size})",
                            selected = selectedRarityFilter == null,
                            onClick = { selectedRarityFilter = null }
                        )
                        StepCardRarity.entries.forEach { rarity ->
                            val count = ownedCards.count { it.rarity == rarity }
                            FilterPill(
                                label = "${rarity.label} ($count)",
                                selected = selectedRarityFilter == rarity,
                                onClick = {
                                    selectedRarityFilter = if (selectedRarityFilter == rarity) null else rarity
                                }
                            )
                        }
                    }
                }

                if (filteredBinder.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AppSpacing.GutterXl),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Style,
                                    contentDescription = null,
                                    tint = Color(0xFF6D28D9),
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = if (ownedCards.isEmpty()) "Your Card Binder is Empty" else "No Matching Cards",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                                Text(
                                    text = if (ownedCards.isEmpty()) {
                                        "Open your first StepPack with StepCoins to start collecting players for Clash & Binder!"
                                    } else {
                                        "Try clearing your search or rarity filter."
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    val pairs = filteredBinder.chunked(2)
                    items(pairs.size) { rowIndex ->
                        val pair = pairs[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { card ->
                                StepCardView(
                                    card = card,
                                    compact = true,
                                    copyCountBadge = collectionState.ownedCardCounts[card.id],
                                    onClick = { inspectingCard = card },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        CelebrationConfettiOverlay(triggerKey = confettiTrigger)
    }

    // Animated Pack Reveal Ceremony Modal
    activePackResult?.let { result ->
        PackRevealDialog(
            result = result,
            onHighRarityRevealed = { confettiTrigger += 1 },
            onDismiss = { activePackResult = null }
        )
    }

    // Full Card Inspector Modal
    inspectingCard?.let { card ->
        val copies = collectionState.ownedCardCounts[card.id] ?: 1
        Dialog(
            onDismissRequest = { inspectingCard = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.PageMargin),
                shape = RoundedCornerShape(26.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.GutterLg),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "StepCard Details",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Surface(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable { inspectingCard = null },
                            shape = CircleShape,
                            color = SurfaceContainerLow
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    StepCardView(
                        card = card,
                        copyCountBadge = copies,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SeasonMiniStat("Apps", card.seasonTotals.apps.toString(), Modifier.weight(1f))
                        SeasonMiniStat("Mins", card.seasonTotals.minutes.toString(), Modifier.weight(1f))
                        SeasonMiniStat("Goals", card.seasonTotals.goals.toString(), Modifier.weight(1f))
                        SeasonMiniStat("Assists", card.seasonTotals.assists.toString(), Modifier.weight(1f))
                    }

                    // Active Captain & Profile Top-3 Pin controls
                    val isCaptain = collectionState.captainCardId == card.id
                    val isPinned = card.id in collectionState.pinnedCardIds
                    val capPerk = remember(card) { StepCardUtility.captainPerkFor(card) }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = Secondary95,
                        border = BorderStroke(1.dp, SecondaryContainer)
                    ) {
                        Text(
                            text = "Captain Perk: ${capPerk.summaryText} • Scouted in Top 5 & Tiki-Taka",
                            style = MonoSmall,
                            color = Secondary10,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onSetCaptainCard(if (isCaptain) null else card.id)
                                Toast.makeText(
                                    context,
                                    if (isCaptain) "Captain unequipped" else "${card.shortName} set as Active Captain!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            shape = FullRoundedShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCaptain) Color(0xFFF4CA64) else Primary,
                                contentColor = if (isCaptain) Color(0xFF2B1800) else Color.White
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isCaptain) "Captain ✓" else "Set Captain",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                        Button(
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onTogglePinnedCard(card.id)
                                Toast.makeText(
                                    context,
                                    if (isPinned) "Removed from Profile Showcase" else "Pinned to Profile Top 3!",
                                    Toast.LENGTH_SHORT
                                ).show()
                            },
                            shape = FullRoundedShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPinned) Tertiary else SurfaceContainerLow,
                                contentColor = if (isPinned) Color.White else OnSurface
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isPinned) "Pinned ✓" else "Pin Top 3",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    if (copies > 1) {
                        Button(
                            onClick = {
                                scope.launch {
                                    val earned = onQuickSellSingleDuplicate(card.id)
                                    if (earned > 0) {
                                        Toast.makeText(
                                            context,
                                            "Sold 1 duplicate for +$earned StepCoins!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            shape = FullRoundedShape,
                            colors = ButtonDefaults.buttonColors(containerColor = Tertiary, contentColor = Color.White),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Quick-Sell 1 Duplicate (+${card.rarity.quickSellCoins} Coins)")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StepPackShopCard(
    tier: StepPackTier,
    canAfford: Boolean,
    isOpening: Boolean,
    onOpenClick: () -> Unit
) {
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(10.dp, shape, ambientColor = tier.gradientColors.first().copy(alpha = 0.45f))
            .clip(shape)
            .background(Brush.linearGradient(tier.gradientColors))
            .border(1.3.dp, tier.accentColor.copy(alpha = 0.65f), shape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            rotate(degrees = 24f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                var x = -w
                val step = 42.dp.toPx()
                while (x < w * 2f) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.06f),
                        topLeft = Offset(x, -h),
                        size = Size(16.dp.toPx(), h * 3f)
                    )
                    x += step
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterLg),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = FullRoundedShape,
                    color = Color.Black.copy(alpha = 0.28f),
                    border = BorderStroke(1.dp, tier.accentColor.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = tier.accentColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = tier.guaranteeLabel,
                            style = MonoSmall,
                            color = tier.accentColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Text(
                    text = "${tier.cardCount} CARDS",
                    style = MonoSmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    softWrap = false
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tier.title,
                    style = DisplayLgMobile,
                    color = Color.White
                )
                Text(
                    text = tier.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = tier.accentColor
                )
            }

            Button(
                enabled = canAfford && !isOpening,
                onClick = onOpenClick,
                shape = FullRoundedShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFF1F1B1A),
                    disabledContainerColor = Color.White.copy(alpha = 0.35f),
                    disabledContentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.MonetizationOn,
                    contentDescription = null,
                    tint = Color(0xFFC68A1E),
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (canAfford) "Open Pack · ${tier.costCoins} StepCoins" else "Need ${tier.costCoins} StepCoins",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun FreeDailyPackBanner(
    claimedToday: Boolean,
    resetCountdown: String,
    isOpening: Boolean,
    onClaimClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(22.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(8.dp, cardShape, ambientColor = Color(0xFF005629))
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = if (claimedToday) {
                        listOf(Color(0xFF2B282A), Color(0xFF423D40))
                    } else {
                        listOf(Color(0xFF004D25), Color(0xFF007A33), Color(0xFFC68A1E))
                    }
                )
            )
            .border(
                1.2.dp,
                if (claimedToday) Color.White.copy(alpha = 0.22f) else Color(0xFFFCE39D),
                cardShape
            )
            .clickable(enabled = !claimedToday && !isOpening, onClick = onClaimClick)
            .padding(AppSpacing.GutterLg)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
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
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.25f))
                        .border(1.dp, Color(0xFFFCE39D), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (claimedToday) Icons.Rounded.CheckCircle else Icons.Rounded.CardGiftcard,
                        contentDescription = null,
                        tint = Color(0xFFFCE39D),
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Free Daily StepPack",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Timer,
                            contentDescription = null,
                            tint = Color(0xFFFFF4D8),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (claimedToday) {
                                "Claimed • Next in $resetCountdown"
                            } else {
                                "3 StepCards FREE • Resets in $resetCountdown"
                            },
                            style = MonoSmall,
                            color = Color(0xFFFFF4D8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Surface(
                shape = FullRoundedShape,
                color = if (claimedToday) Color.White.copy(alpha = 0.16f) else Color.White
            ) {
                Text(
                    text = if (claimedToday) "Claimed" else "FREE",
                    style = MonoSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (claimedToday) Color.White else Tertiary,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun DailyCardSwapSbcCard(
    sbc: DailySbcChallenge,
    evaluation: DailySbcEvaluation,
    resetCountdown: String,
    isSubmitting: Boolean,
    onSubmitClick: () -> Unit
) {
    val cardShape = RoundedCornerShape(22.dp)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = cardShape,
        color = SurfaceContainerLowest,
        border = BorderStroke(
            width = 1.4.dp,
            color = if (evaluation.canSubmit) Color(0xFFC68A1E) else OutlineVariant
        ),
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterLg),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF3E8FF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SwapHoriz,
                            contentDescription = null,
                            tint = Color(0xFF7E22CE),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Card Swap • ${sbc.title}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Reward: ${sbc.rewardTier.title} • Resets in $resetCountdown",
                            style = MonoSmall,
                            color = Color(0xFF7E22CE),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Two crisp requirement pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SbcRequirementChip(
                    label = "Dupes ${evaluation.availableDuplicates.coerceAtMost(evaluation.requiredDuplicates)}/${evaluation.requiredDuplicates}",
                    met = evaluation.dupesMet,
                    modifier = Modifier.weight(1f)
                )
                val binderDesc = if (sbc.requiredLeague != null) {
                    "${sbc.requiredLeague} ${sbc.minOvr}+ (${evaluation.matchingBinderCards.coerceAtMost(evaluation.requiredBinderMatches)}/${evaluation.requiredBinderMatches})"
                } else {
                    "Binder ${sbc.minOvr}+ (${evaluation.matchingBinderCards.coerceAtMost(evaluation.requiredBinderMatches)}/${evaluation.requiredBinderMatches})"
                }
                SbcRequirementChip(
                    label = binderDesc,
                    met = evaluation.binderMet,
                    modifier = Modifier.weight(1.35f)
                )
            }

            Button(
                onClick = onSubmitClick,
                enabled = evaluation.canSubmit && !isSubmitting,
                shape = FullRoundedShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF7E22CE),
                    contentColor = Color.White,
                    disabledContainerColor = SurfaceContainerLow,
                    disabledContentColor = OnSurfaceVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                Text(
                    text = when {
                        evaluation.completedToday -> "Daily Swap Completed ✓"
                        evaluation.canSubmit -> "Trade ${sbc.requiredDuplicates} Dupes → Open ${sbc.rewardTier.title}"
                        else -> "Collect Dupes & Binder Cards to Swap"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun SbcRequirementChip(
    label: String,
    met: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = if (met) Tertiary95 else Secondary95,
        border = BorderStroke(1.dp, if (met) Tertiary.copy(alpha = 0.45f) else SecondaryContainer)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (met) Icons.Rounded.CheckCircle else Icons.Rounded.SwapHoriz,
                contentDescription = null,
                tint = if (met) Tertiary else Secondary10,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (met) Tertiary10 else Secondary10,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun PackRevealDialog(
    result: PackOpenResult,
    onHighRarityRevealed: () -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var packUnsealed by remember(result) { mutableStateOf(false) }
    var revealedIndices by remember(result) { mutableStateOf<Set<Int>>(emptySet()) }
    val allRevealed = packUnsealed && revealedIndices.size >= result.pulledCards.size

    val packScale = remember(result) { Animatable(0.72f) }
    val packWobble = remember(result) { Animatable(0f) }
    val cardsEntrance = remember(result) { Animatable(0f) }

    LaunchedEffect(result) {
        packScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        repeat(2) {
            packWobble.animateTo(-5f, tween(80))
            packWobble.animateTo(5f, tween(80))
        }
        packWobble.animateTo(0f, tween(80))
    }

    LaunchedEffect(packUnsealed) {
        if (packUnsealed) {
            cardsEntrance.snapTo(0f)
            cardsEntrance.animateTo(1f, spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow))
        }
    }

    fun revealIndex(idx: Int) {
        if (idx in revealedIndices) return
        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
        revealedIndices = revealedIndices + idx
        val card = result.pulledCards[idx].card
        if (card.rarity == StepCardRarity.ALL_STAR || card.rarity == StepCardRarity.STEP_LEGEND) {
            onHighRarityRevealed()
        }
    }

    Dialog(
        onDismissRequest = { if (allRevealed) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF161114),
            border = BorderStroke(1.5.dp, Color(0xFFF4CA64))
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxWidth(),
                contentPadding = PaddingValues(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = result.tier.title.uppercase(),
                            style = MonoSmall,
                            color = Color(0xFFFCE39D)
                        )
                        Text(
                            text = when {
                                !packUnsealed -> "Tap Pack to Tear Open!"
                                allRevealed -> "Pack Unboxed!"
                                else -> "Tap Cards to Flip!"
                            },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                }

                if (!packUnsealed) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.76f)
                                .height(220.dp)
                                .graphicsLayer {
                                    scaleX = packScale.value
                                    scaleY = packScale.value
                                    rotationZ = packWobble.value
                                }
                                .shadow(16.dp, RoundedCornerShape(26.dp), ambientColor = result.tier.accentColor)
                                .clip(RoundedCornerShape(26.dp))
                                .background(Brush.linearGradient(result.tier.gradientColors))
                                .border(2.dp, result.tier.accentColor, RoundedCornerShape(26.dp))
                                .clickable {
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    packUnsealed = true
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = result.tier.accentColor,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = result.tier.title.uppercase(),
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    textAlign = TextAlign.Center
                                )
                                Surface(
                                    shape = FullRoundedShape,
                                    color = Color.White.copy(alpha = 0.20f),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = "TAP TO UNSEAL",
                                        style = MonoSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(result.pulledCards.size) { idx ->
                        val pull = result.pulledCards[idx]
                        val cardScale = 0.86f + 0.14f * cardsEntrance.value
                        FlipStepCard(
                            card = pull.card,
                            revealed = idx in revealedIndices,
                            isNewBadge = pull.isNew,
                            copyCountBadge = pull.newCopyCount,
                            onFlipClick = { revealIndex(idx) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .graphicsLayer {
                                    scaleX = cardScale
                                    scaleY = cardScale
                                    alpha = cardsEntrance.value.coerceIn(0f, 1f)
                                }
                        )
                    }

                    item {
                        if (!allRevealed) {
                            Button(
                                onClick = {
                                    result.pulledCards.indices.forEach { revealIndex(it) }
                                },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF4CA64),
                                    contentColor = Color(0xFF2B1800)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Reveal All Cards", fontWeight = FontWeight.ExtraBold)
                            }
                        } else {
                            Button(
                                onClick = onDismiss,
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Tertiary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text("Send to Binder", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FilterPill(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .clip(FullRoundedShape)
            .clickable(onClick = onClick),
        shape = FullRoundedShape,
        color = if (selected) Primary else SurfaceContainerLowest,
        border = BorderStroke(1.dp, if (selected) Primary else OutlineVariant)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else OnSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SeasonMiniStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = SurfaceContainerLow,
        border = BorderStroke(1.dp, OutlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MonoMedium, color = OnSurface, fontWeight = FontWeight.Bold)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
        }
    }
}
