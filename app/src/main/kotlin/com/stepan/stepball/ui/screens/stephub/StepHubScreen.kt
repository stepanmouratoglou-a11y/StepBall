package com.stepan.stepball.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.data.RoadToFinalState
import com.stepan.stepball.model.DailyMatchLeaderboardEntry
import com.stepan.stepball.model.DailyObjectiveProgressView
import com.stepan.stepball.model.DailyVaultOffer
import com.stepan.stepball.model.MyClubState
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCrownSeasonClock
import com.stepan.stepball.model.StepCrownsState
import com.stepan.stepball.model.StepHubDailyGenerator
import com.stepan.stepball.model.StepHubDailyState
import com.stepan.stepball.model.StepHubTrophyState
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.components.BottomBar
import com.stepan.stepball.ui.components.CustomClubCrestCanvas
import com.stepan.stepball.ui.components.CustomClubJerseyCanvas
import com.stepan.stepball.ui.components.DailyRotatingVaultDialog
import com.stepan.stepball.ui.components.StepHubCompactDailyDock
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.DisplayLgMobile
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.HeadlineLgMobile
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnPrimaryContainer
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary90
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.hypot

/**
 * Reusable descriptor for StepHub VIP featured modes so every future StepHub game mode
 * shares the same elevated stadium hero card design.
 */
data class StepHubGameMode(
    val id: String,
    val seasonLabel: String,
    val arenaBadge: String,
    val title: String,
    val stageSubtitle: String,
    val progressFraction: Float,
    val ctaLabel: String = "Play Now",
    val prizeLabel: String = "Grand Prize",
    val prizeValue: String,
    val gradientColors: List<Color> = listOf(
        Color(0xFF6E071B),
        Color(0xFF8C0B23),
        Color(0xFF005C28),
        Color(0xFF7A510A)
    ),
    val accentTint: Color = Color(0xFFF4CA64)
)

private data class VipTierInfo(
    val name: String,
    val nextTierName: String,
    val minTrophies: Int,
    val nextTierTrophies: Int
)

private fun resolveVipTier(trophies: Int): VipTierInfo = when {
    trophies >= 7_500 -> VipTierInfo("Legend", "Max Tier", 7_500, 7_500)
    trophies >= 2_450 -> VipTierInfo("Gold", "Legend", 2_450, 7_500)
    trophies >= 900 -> VipTierInfo("Silver", "Gold", 900, 2_450)
    else -> VipTierInfo("Bronze", "Silver", 0, 900)
}

private data class TrophyVaultPerk(
    val title: String,
    val subtitle: String,
    val costTrophies: Int
)

private val trophyVaultPerks = listOf(
    TrophyVaultPerk(
        title = "Road to the Final Pass",
        subtitle = "Unlock knockout tournament entry & bonus XP",
        costTrophies = 250
    ),
    TrophyVaultPerk(
        title = "2x Matchday XP Boost",
        subtitle = "Double XP across all modes for 24 hours",
        costTrophies = 150
    ),
    TrophyVaultPerk(
        title = "Golden Profile Crest",
        subtitle = "Exclusive metallic gold badge on leaderboards",
        costTrophies = 500
    )
)

val stepHubGameModes: List<StepHubGameMode> = listOf(
    StepHubGameMode(
        id = "road_to_final",
        seasonLabel = "SEASON 1 • CHAMPIONS CUP",
        arenaBadge = "StepHub Arena",
        title = "Road to the Final",
        stageSubtitle = "Stage 0 / 5 • Knockout Cup",
        progressFraction = 0.08f,
        ctaLabel = "Play Now",
        prizeLabel = "Grand Prize",
        prizeValue = "+500 XP Trophy"
    ),
    StepHubGameMode(
        id = "step_shootout",
        seasonLabel = "FLOODLIT PENALTIES • 12 TARGETS",
        arenaBadge = "5 Rounds + SD",
        title = "StepShootout",
        stageSubtitle = "Pick from 12 difficulty spots & beat the 5s clock vs AI keeper",
        progressFraction = 0.14f,
        ctaLabel = "Take Penalties",
        prizeLabel = "Top Bins",
        prizeValue = "12 Targets",
        gradientColors = listOf(
            Color(0xFF0B0718),
            Color(0xFF881337),
            Color(0xFFE11D48),
            Color(0xFFD97706)
        ),
        accentTint = Color(0xFFFFD166)
    ),
    StepHubGameMode(
        id = "step_var",
        seasonLabel = "LIVE 2D PITCH • 10 SPLIT-SECOND CALLS",
        arenaBadge = "Arcade Ref",
        title = "VAR Referee",
        stageSubtitle = "Call live offsides & penalty box fouls before the freeze timer runs out",
        progressFraction = 0.14f,
        ctaLabel = "Enter VAR Booth",
        prizeLabel = "Trophy Award",
        prizeValue = "Golden Whistle",
        gradientColors = listOf(
            Color(0xFF0A1633),
            Color(0xFF1D4ED8),
            Color(0xFF0369A1),
            Color(0xFFB45309)
        ),
        accentTint = Color(0xFF93C5FD)
    ),
    StepHubGameMode(
        id = "step_manager",
        seasonLabel = "LIVE 90' TACTICAL SIM • 60 SECONDS",
        arenaBadge = "Dugout Sim",
        title = "Touchline Manager",
        stageSubtitle = "Coach your club live with mentality shifts, counters & Super-Subs",
        progressFraction = 0.14f,
        ctaLabel = "Take Touchline",
        prizeLabel = "Trophy Award",
        prizeValue = "Manager Cup",
        gradientColors = listOf(
            Color(0xFF052E16),
            Color(0xFF065F46),
            Color(0xFF0F766E),
            Color(0xFFB45309)
        ),
        accentTint = Color(0xFFA7F3D0)
    ),
    StepHubGameMode(
        id = "step_radar",
        seasonLabel = "DAILY & ARCADE • 8 GUESSES",
        arenaBadge = "Daily Ready!",
        title = "StepRadar",
        stageSubtitle = "Lock onto hidden footballers with 5 radar clues & Scout Pings",
        progressFraction = 0.14f,
        ctaLabel = "Launch Radar",
        prizeLabel = "Master Scout",
        prizeValue = "+75 Coins",
        gradientColors = listOf(
            Color(0xFF020C14),
            Color(0xFF0E7490),
            Color(0xFF059669),
            Color(0xFF155E75)
        ),
        accentTint = Color(0xFF67E8F9)
    ),
    StepHubGameMode(
        id = "step_treble",
        seasonLabel = "3-LEG SURVIVAL • 3 LIVES",
        arenaBadge = "Trophy Mode",
        title = "The Treble Challenge",
        stageSubtitle = "Conquer League, Domestic Cup & Champions Final in one run",
        progressFraction = 0.14f,
        ctaLabel = "Chase Treble",
        prizeLabel = "Grand Award",
        prizeValue = "Treble Trophy",
        gradientColors = listOf(
            Color(0xFF042F2E),
            Color(0xFF047857),
            Color(0xFFB45309),
            Color(0xFF1E293B)
        ),
        accentTint = Color(0xFFFCE39D)
    ),
    StepHubGameMode(
        id = "step_gauntlet",
        seasonLabel = "10 ERAS • 10S BOSS ROUNDS",
        arenaBadge = "Legends",
        title = "Step d'Or Gauntlet",
        stageSubtitle = "Beat 10 football eras & bosses to lift the Legends Crown",
        progressFraction = 0.14f,
        ctaLabel = "Enter Gauntlet",
        prizeLabel = "Trophy Award",
        prizeValue = "Legends Crown",
        gradientColors = listOf(
            Color(0xFF2B0711),
            Color(0xFF881337),
            Color(0xFFB57614),
            Color(0xFF451A03)
        ),
        accentTint = Color(0xFFFDE68A)
    ),
    StepHubGameMode(
        id = "step_auction",
        seasonLabel = "€150M BUDGET • 5-A-SIDE",
        arenaBadge = "Transfer Room",
        title = "Career Auction",
        stageSubtitle = "Outbid rival clubs on mystery players for an 81+ Avg OVR squad",
        progressFraction = 0.14f,
        ctaLabel = "Enter Auction",
        prizeLabel = "Trophy Award",
        prizeValue = "Director Cup",
        gradientColors = listOf(
            Color(0xFF2D0A1B),
            Color(0xFF701A3C),
            Color(0xFF9A3412),
            Color(0xFFB57614)
        ),
        accentTint = Color(0xFFFCD34D)
    ),
    StepHubGameMode(
        id = "step_packs",
        seasonLabel = "STEPCARDS • PACKS & BINDER",
        arenaBadge = "Collect",
        title = "StepPacks & Binder",
        stageSubtitle = "Open StepPacks with coins & build your collection",
        progressFraction = 0.12f,
        ctaLabel = "Open Packs",
        prizeLabel = "Top Rarity",
        prizeValue = "StepLegend",
        gradientColors = listOf(
            Color(0xFF3B0764),
            Color(0xFF7E22CE),
            Color(0xFFBE185D),
            Color(0xFFC68A1E)
        ),
        accentTint = Color(0xFFF5D0FE)
    ),
    StepHubGameMode(
        id = "step_clash",
        seasonLabel = "STEPCARDS • 5-ROUND STAT DUEL",
        arenaBadge = "Card Battle",
        title = "StepCard Clash",
        stageSubtitle = "Challenge ATK, CRE, TEC, DEF, PHY or IMP vs AI",
        progressFraction = 0.15f,
        ctaLabel = "Start Clash",
        prizeLabel = "Win Reward",
        prizeValue = "+65 Coins",
        gradientColors = listOf(
            Color(0xFF0A1C47),
            Color(0xFF1D4ED8),
            Color(0xFF0284C7),
            Color(0xFF06B6D4)
        ),
        accentTint = Color(0xFFBAE6FD)
    ),
    StepHubGameMode(
        id = "step_draft",
        seasonLabel = "STEPCARDS • SQUAD BUILDER",
        arenaBadge = "Chemistry",
        title = "StepDraft XI",
        stageSubtitle = "Draft 11 StepCards, link chemistry & sim the match",
        progressFraction = 0.15f,
        ctaLabel = "Draft XI",
        prizeLabel = "Win Reward",
        prizeValue = "+75 Coins",
        gradientColors = listOf(
            Color(0xFF052E16),
            Color(0xFF047857),
            Color(0xFF0D9488),
            Color(0xFFD97706)
        ),
        accentTint = Color(0xFFA7F3D0)
    ),
    StepHubGameMode(
        id = "step_higher_lower",
        seasonLabel = "STEPCARDS • ENDLESS ARCADE",
        arenaBadge = "Streak Mode",
        title = "Higher or Lower",
        stageSubtitle = "Guess if the next StepCard stat is higher or lower",
        progressFraction = 0.15f,
        ctaLabel = "Start Streak",
        prizeLabel = "Per Correct",
        prizeValue = "+10 Coins",
        gradientColors = listOf(
            Color(0xFF7C2D12),
            Color(0xFFEA580C),
            Color(0xFFF97316),
            Color(0xFFF59E0B)
        ),
        accentTint = Color(0xFFFDE68A)
    ),
    StepHubGameMode(
        id = "step_mystery",
        seasonLabel = "STEPCARDS • TRIVIA TWIST",
        arenaBadge = "5 Cards",
        title = "Mystery StepCard",
        stageSubtitle = "Identify the hidden footballer from their stat bars",
        progressFraction = 0.15f,
        ctaLabel = "Solve Cards",
        prizeLabel = "Perfect Run",
        prizeValue = "+105 Coins",
        gradientColors = listOf(
            Color(0xFF1E1B4B),
            Color(0xFF312E81),
            Color(0xFF0F766E),
            Color(0xFFC68A1E)
        ),
        accentTint = Color(0xFF99F6E4)
    )
)

@Composable
fun StepHubScreen(
    userStats: UserStats,
    roadState: RoadToFinalState = RoadToFinalState(),
    clubState: MyClubState = MyClubState(),
    stepCardState: StepCardCollectionState = StepCardCollectionState(),
    stepCardCatalog: List<StepCard> = emptyList(),
    stepCardCatalogSize: Int = stepCardCatalog.size.coerceAtLeast(50),
    crownsState: StepCrownsState = StepCrownsState(),
    trophyState: StepHubTrophyState = StepHubTrophyState(),
    stepHubRank: Int? = null,
    dailyState: StepHubDailyState = StepHubDailyState(),
    dailyMatchFriendsBoard: List<DailyMatchLeaderboardEntry> = emptyList(),
    onHomeClick: () -> Unit,
    onOnlineClick: () -> Unit,
    onFriendsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onOpenStepHubLeaderboard: () -> Unit = {},
    onOpenRoadToFinal: () -> Unit = {},
    onOpenClubBuilder: () -> Unit = {},
    onOpenStepPacks: () -> Unit = {},
    onOpenStepClash: () -> Unit = {},
    onOpenStepDraft: () -> Unit = {},
    onOpenStepHigherLower: () -> Unit = {},
    onOpenStepMystery: () -> Unit = {},
    onOpenStepShootout: () -> Unit = {},
    onOpenStepVar: () -> Unit = {},
    onOpenStepManager: () -> Unit = {},
    onOpenStepRadar: () -> Unit = {},
    onOpenStepTreble: () -> Unit = {},
    onOpenStepGauntlet: () -> Unit = {},
    onOpenStepAuction: () -> Unit = {},
    onOpenDailyMatch: () -> Unit = {},
    onClaimDailyObjective: (DailyObjectiveProgressView) -> Unit = {},
    onClaimDailyBonusPack: () -> Unit = {},
    onPurchaseVaultOffer: suspend (DailyVaultOffer) -> Result<String> = {
        Result.failure(IllegalStateException("Vault unavailable"))
    },
    onRefreshVault: (suspend () -> Result<String>)? = null,
    onPlayStepHubMode: (StepHubGameMode) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    var previewingMode by remember { mutableStateOf<StepHubGameMode?>(null) }
    var showVaultDialog by remember { mutableStateOf(false) }

    val formattedTrophies = remember(userStats.trophies) {
        NumberFormat.getNumberInstance(Locale.US).format(userStats.trophies)
    }
    val formattedCoins = remember(userStats.coins) {
        NumberFormat.getNumberInstance(Locale.US).format(userStats.coins)
    }
    val tierInfo = remember(userStats.trophies) { resolveVipTier(userStats.trophies) }
    val vaultOffers = remember(
        dailyState.date,
        dailyState.purchasedVaultSlots,
        dailyState.vaultRefreshCount,
        dailyState.unlockedTikiTakaMarks,
        stepCardCatalog,
        stepCardState.ownedCardCounts,
        clubState.unlockedKits,
        clubState.unlockedPalettes,
        clubState.unlockedEmblems,
        clubState.unlockedShapes,
        clubState.unlockedPatterns
    ) {
        StepHubDailyGenerator.generateDailyVaultOffers(
            dateStr = dailyState.date,
            catalog = stepCardCatalog,
            collectionState = stepCardState,
            clubState = clubState,
            unlockedTikiTakaMarks = dailyState.unlockedTikiTakaMarks,
            purchasedSlotsToday = dailyState.purchasedVaultSlots,
            refreshCount = dailyState.vaultRefreshCount
        )
    }
    val liveModes = remember(roadState, stepCardState, stepCardCatalogSize, formattedCoins, dailyState.freeDailyPackClaimed, trophyState) {
        stepHubGameModes.map { mode ->
            when (mode.id) {
                "road_to_final" -> mode.copy(
                    seasonLabel = "SEASON ${roadState.seasonNumber} • ${roadState.cupName}",
                    arenaBadge = "Resets ${roadState.refreshCountdownLabel()}",
                    stageSubtitle = roadState.stageSummaryText,
                    progressFraction = roadState.progressFraction.coerceAtLeast(0.06f),
                    ctaLabel = if (roadState.completedStageCount > 0) "Continue" else "Play Now"
                )
                "step_packs" -> {
                    val safeTotal = stepCardCatalogSize.coerceAtLeast(1)
                    val pct = (stepCardState.uniqueOwnedCount.toFloat() / safeTotal.toFloat()).coerceIn(0.08f, 1f)
                    mode.copy(
                        seasonLabel = "${stepCardState.uniqueOwnedCount} / $safeTotal CARDS • ${stepCardState.packsOpened} PACKS",
                        arenaBadge = when {
                            !dailyState.freeDailyPackClaimed -> "Free Pack Ready!"
                            stepCardState.totalDuplicateCount > 0 -> "${stepCardState.totalDuplicateCount} Dupes"
                            else -> "$formattedCoins Coins"
                        },
                        stageSubtitle = "Claim Free Daily Pack, swap dupes (SBC) & build your Binder",
                        progressFraction = pct
                    )
                }
                "step_clash" -> mode.copy(
                    seasonLabel = "${stepCardState.clashWins} CLASH WINS • ${stepCardState.clashPlayed} PLAYED",
                    stageSubtitle = "5-Round Stat Duel • Play Fair Draft or your own Binder",
                    progressFraction = (stepCardState.clashWins / 10f).coerceIn(0.12f, 1f)
                )
                "step_draft" -> mode.copy(
                    seasonLabel = "BEST DRAFT ${stepCardState.draftBestScore} • ${stepCardState.draftWins} WINS",
                    stageSubtitle = "Pick a formation, build Club/Nation Chemistry & sim the match",
                    progressFraction = (stepCardState.draftBestScore / 185f).coerceIn(0.12f, 1f)
                )
                "step_higher_lower" -> mode.copy(
                    seasonLabel = "BEST STREAK ${stepCardState.higherLowerBestStreak} • ARCADE",
                    stageSubtitle = "Compare OVR & 6 StepCard stats to build an unstoppable streak",
                    progressFraction = (stepCardState.higherLowerBestStreak / 15f).coerceIn(0.12f, 1f)
                )
                "step_mystery" -> mode.copy(
                    seasonLabel = "BEST SCORE ${stepCardState.mysteryBestScore} PTS • 5 CARDS",
                    stageSubtitle = "Guess hidden footballers from OVR, Position & 6 stat bars",
                    progressFraction = (stepCardState.mysteryBestScore / 250f).coerceIn(0.12f, 1f)
                )
                "step_shootout" -> mode.copy(
                    seasonLabel = "${stepCardState.shootoutWins} SHOOTOUT WINS • ${stepCardState.shootoutTopBins} TOP BINS",
                    stageSubtitle = "Aim at 12 difficulty spots • 5s rapid prompts • Sudden Death",
                    progressFraction = (stepCardState.shootoutWins / 10f).coerceIn(0.14f, 1f)
                )
                "step_var" -> {
                    val whistles = trophyState.earned[StepHubTrophyType.GOLDEN_WHISTLE.id]?.count ?: 0
                    mode.copy(
                        seasonLabel = "$whistles GOLDEN WHISTLES • LIVE 2D VAR",
                        stageSubtitle = "Freeze-frame offside lines & penalty box tackles • 8/10 wins trophy",
                        progressFraction = (whistles / 5f).coerceIn(0.14f, 1f)
                    )
                }
                "step_manager" -> {
                    val cups = trophyState.earned[StepHubTrophyType.MANAGER_OF_THE_YEAR.id]?.count ?: 0
                    mode.copy(
                        seasonLabel = "$cups MANAGER CUPS • LIVE 60S MATCH",
                        stageSubtitle = "Switch Low Block / Gegenpress & trigger Counter, Set-Piece & Super-Sub",
                        progressFraction = (cups / 5f).coerceIn(0.14f, 1f)
                    )
                }
                "step_radar" -> {
                    val dailyDone = stepCardState.radarLastDailyDate == dailyState.date && dailyState.date.isNotBlank()
                    mode.copy(
                        seasonLabel = "${stepCardState.radarWins} TARGETS LOCKED • ${stepCardState.radarDailyStreak}D STREAK",
                        arenaBadge = if (dailyDone) "Arcade Open" else "Daily Ready!",
                        stageSubtitle = "5 radar columns, former-club clues & live narrowing range counter",
                        progressFraction = (stepCardState.radarWins / 12f).coerceIn(0.14f, 1f)
                    )
                }
                "step_treble" -> {
                    val trebles = trophyState.earned[StepHubTrophyType.CONTINENTAL_TREBLE.id]?.count ?: 0
                    val shields = trophyState.earned[StepHubTrophyType.LEAGUE_SHIELD.id]?.count ?: 0
                    mode.copy(
                        seasonLabel = "$trebles TREBLES • $shields SHIELDS • 3 LIVES",
                        stageSubtitle = "Clear League, Domestic Cup & Champions Final to lift all 3 awards",
                        progressFraction = (trebles / 5f).coerceIn(0.14f, 1f)
                    )
                }
                "step_gauntlet" -> {
                    val crowns = trophyState.earned[StepHubTrophyType.LEGENDS_GAUNTLET.id]?.count ?: 0
                    mode.copy(
                        seasonLabel = "$crowns LEGENDS CROWNS • 10 ERAS",
                        stageSubtitle = "1990s to 2020s Legends ladder with 10s Boss Rounds & Trophy Cabinet award",
                        progressFraction = (crowns / 5f).coerceIn(0.14f, 1f)
                    )
                }
                "step_auction" -> {
                    val wins = trophyState.earned[StepHubTrophyType.DIRECTOR_OF_FOOTBALL.id]?.count ?: 0
                    mode.copy(
                        seasonLabel = "$wins DIRECTOR TROPHIES • €150M BUDGET",
                        stageSubtitle = "Bid on mystery players using scouting clues to beat 81+ Avg OVR",
                        progressFraction = (wins / 5f).coerceIn(0.14f, 1f)
                    )
                }
                else -> mode
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Unique luxury champagne-gold & stadium-glow VIP background
        StepHubVipBackground(modifier = Modifier.fillMaxSize())

        Scaffold(
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = AppSpacing.PageMargin,
                    end = AppSpacing.PageMargin,
                    top = AppSpacing.GutterSm,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // 1. Top VIP Header: Hexagonal Shield Crest + StepHub VIP + Trophy Points Pill
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                        ) {
                            StepHubHexagonalCrest(modifier = Modifier.size(width = 40.dp, height = 44.dp))

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "StepHub",
                                    style = HeadlineLgMobile,
                                    color = Primary
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(FullRoundedShape)
                                        .background(
                                            Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFFB57614),
                                                    Color(0xFFF4CA64),
                                                    Color(0xFFC68A1E),
                                                    Color(0xFFFCE39D)
                                                )
                                            )
                                        )
                                        .padding(horizontal = 8.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "VIP",
                                        style = MonoSmall,
                                        color = Secondary10,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }

                        // Trophy Points Pill (clickable to open Trophy Vault)
                        Box(
                            modifier = Modifier
                                .shadow(
                                    elevation = 4.dp,
                                    shape = FullRoundedShape,
                                    ambientColor = Color(0xFFC68A1E),
                                    spotColor = Color(0xFFC68A1E)
                                )
                                .clip(FullRoundedShape)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White,
                                            Color(0xFFFFF3DE)
                                        )
                                    )
                                )
                                .border(1.dp, SecondaryContainer, FullRoundedShape)
                                .clickable { showVaultDialog = true }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EmojiEvents,
                                    contentDescription = "Trophies",
                                    tint = Secondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = formattedTrophies,
                                    style = MonoSmall,
                                    color = Secondary10
                                )
                            }
                        }
                    }
                }

                // 2. Compact Trophy Pass & Daily Vault Strip (single slim bar to keep Exclusive Arena above the fold)
                item {
                    CompactTrophyVaultStrip(
                        trophies = userStats.trophies,
                        tierInfo = tierInfo,
                        hasVaultDeals = vaultOffers.any { !it.purchasedToday },
                        onOpenVault = { showVaultDialog = true }
                    )
                }

                // 2b. Side-by-side Bento Rectangles: StepHub Rank (left) & My Club (right)
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StepCrownsCompactTile(
                            crownsState = crownsState,
                            myRank = stepHubRank,
                            onOpenLeaderboard = onOpenStepHubLeaderboard,
                            modifier = Modifier.weight(1f)
                        )
                        StepHubClubCompactTile(
                            clubState = clubState,
                            onCustomizeClub = onOpenClubBuilder,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2c. Compact 2-Column Daily Dock (Objectives | Match of the Day) with inline expand drawers
                item {
                    StepHubCompactDailyDock(
                        dailyState = dailyState,
                        friendsLeaderboard = dailyMatchFriendsBoard,
                        onJumpToMode = { modeId ->
                            when (modeId) {
                                "road_to_final" -> onOpenRoadToFinal()
                                "step_packs" -> onOpenStepPacks()
                                "step_clash" -> onOpenStepClash()
                                "step_draft" -> onOpenStepDraft()
                                "step_higher_lower" -> onOpenStepHigherLower()
                                "step_mystery" -> onOpenStepMystery()
                                "step_shootout" -> onOpenStepShootout()
                                "step_var" -> onOpenStepVar()
                                "step_manager" -> onOpenStepManager()
                                "step_radar" -> onOpenStepRadar()
                                "step_treble" -> onOpenStepTreble()
                                "step_gauntlet" -> onOpenStepGauntlet()
                                "step_auction" -> onOpenStepAuction()
                                "step_daily_match" -> onOpenDailyMatch()
                                "home" -> onHomeClick()
                            }
                        },
                        onClaimObjective = onClaimDailyObjective,
                        onClaimDailyBonusPack = onClaimDailyBonusPack,
                        onPlayDailyMatch = onOpenDailyMatch
                    )
                }

                // 3. Section Header for Exclusive Game Modes
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Exclusive Arena",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )
                        Surface(
                            shape = FullRoundedShape,
                            color = Color(0xFFFFF3DE),
                            border = BorderStroke(1.dp, Color(0xFFE6C27A))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFB57614),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Exclusive",
                                    style = MonoSmall,
                                    color = Secondary10
                                )
                            }
                        }
                    }
                }

                // 4. StepHub Featured Game Modes
                items(liveModes, key = { it.id }) { mode ->
                    StepHubHeroModeCard(
                        mode = mode,
                        onPlayClick = {
                            onPlayStepHubMode(mode)
                            when (mode.id) {
                                "road_to_final" -> onOpenRoadToFinal()
                                "step_packs" -> onOpenStepPacks()
                                "step_clash" -> onOpenStepClash()
                                "step_draft" -> onOpenStepDraft()
                                "step_higher_lower" -> onOpenStepHigherLower()
                                "step_mystery" -> onOpenStepMystery()
                                "step_shootout" -> onOpenStepShootout()
                                "step_var" -> onOpenStepVar()
                                "step_manager" -> onOpenStepManager()
                                "step_radar" -> onOpenStepRadar()
                                "step_treble" -> onOpenStepTreble()
                                "step_gauntlet" -> onOpenStepGauntlet()
                                "step_auction" -> onOpenStepAuction()
                                else -> previewingMode = mode
                            }
                        }
                    )
                }
            }
        }

        BottomBar(
            selectedTab = 2,
            onHomeClick = onHomeClick,
            onOnlineClick = onOnlineClick,
            onStepHubClick = {},
            onFriendsClick = onFriendsClick,
            onAccountClick = onAccountClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showVaultDialog) {
        DailyRotatingVaultDialog(
            coins = userStats.coins,
            trophies = userStats.trophies,
            offers = vaultOffers,
            canRefreshVault = dailyState.vaultRefreshCount < 1,
            onRefreshVault = onRefreshVault,
            onPurchaseOffer = onPurchaseVaultOffer,
            onDismiss = { showVaultDialog = false }
        )
    }

    previewingMode?.let { mode ->
        AlertDialog(
            onDismissRequest = { previewingMode = null },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(24.dp),
            icon = {
                Icon(
                    imageVector = Icons.Rounded.EmojiEvents,
                    contentDescription = null,
                    tint = Color(0xFFC68A1E),
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = mode.title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    text = "Road to the Final is being prepared for StepHub! Collect trophies and stay tuned for kickoff.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            },
            confirmButton = {
                Button(
                    onClick = { previewingMode = null },
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Got it",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        )
    }
}

/**
 * Unique VIP champagne-gold & subtle stadium-aura background exclusive to StepHub.
 */
@Composable
private fun StepHubVipBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Base warm luxury champagne-ivory vertical gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFF6E5), // Warm champagne gold tint at top
                    Color(0xFFFFF9F2), // Soft ivory cream
                    Color(0xFFFAF0E8), // Subtle rose-parchment midtone
                    Color(0xFFFFF6EE)  // Warm glow near bottom orb
                )
            )
        )

        // Ambient golden spotlight glow at top-right
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFF4CA64).copy(alpha = 0.24f),
                    Color(0xFFFEA047).copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(w * 0.90f, h * 0.08f),
                radius = w * 0.80f
            )
        )

        // Subtle crimson luxury glow at top-left
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF950A1A).copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(w * 0.12f, h * 0.14f),
                radius = w * 0.65f
            )
        )

        // Subtle emerald-gold glow near the bottom behind the StepHub orb
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF10C96F).copy(alpha = 0.07f),
                    Color(0xFFF4CA64).copy(alpha = 0.09f),
                    Color.Transparent
                ),
                center = Offset(w * 0.50f, h * 0.96f),
                radius = w * 0.72f
            )
        )

        // Ultra-fine diagonal champagne pinstripe lattice (luxury VIP lounge texture)
        rotate(degrees = 32f, pivot = Offset(w * 0.5f, h * 0.5f)) {
            val step = 36.dp.toPx()
            val strokePx = 1.dp.toPx()
            val lineColor = Color(0xFFC68A1E).copy(alpha = 0.055f)
            var x = -w
            while (x < w * 2f) {
                drawLine(
                    color = lineColor,
                    start = Offset(x, -h),
                    end = Offset(x, h * 2f),
                    strokeWidth = strokePx
                )
                x += step
            }
        }
    }
}

/**
 * Slim single-row Trophy Pass & Daily Vault bar so Exclusive Arena stays visible on first look.
 */
@Composable
private fun CompactTrophyVaultStrip(
    trophies: Int,
    tierInfo: VipTierInfo,
    hasVaultDeals: Boolean,
    onOpenVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val span = (tierInfo.nextTierTrophies - tierInfo.minTrophies).coerceAtLeast(1)
    val rawProgress = if (tierInfo.nextTierName == "Max Tier") {
        1f
    } else {
        ((trophies - tierInfo.minTrophies).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceAtLeast(0.06f),
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "compact_tier_progress"
    )
    val barShape = RoundedCornerShape(16.dp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .shadow(4.dp, barShape, ambientColor = Color(0xFFC68A1E).copy(alpha = 0.2f))
            .clip(barShape)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Color.White, Color(0xFFFFFBF0), Color(0xFFFFF1D6))
                )
            )
            .border(1.dp, Color(0xFFE6C27A), barShape)
            .clickable(onClick = onOpenVault)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(Color(0xFFB57614), Color(0xFFF4CA64)))),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = null,
                tint = Color(0xFF2E1500),
                modifier = Modifier.size(17.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${tierInfo.name} Pass",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = OnSurface,
                    maxLines = 1
                )
                Text(
                    text = if (tierInfo.nextTierName == "Max Tier") "MAX" else "$trophies / ${tierInfo.nextTierTrophies}",
                    style = MonoSmall,
                    color = Secondary10
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(FullRoundedShape)
                    .background(Color(0xFFEDE0CC))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = animatedProgress)
                        .fillMaxHeight()
                        .clip(FullRoundedShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFB57614), Color(0xFFF4CA64), Color(0xFF10C96F))
                            )
                        )
                )
            }
        }

        Surface(
            shape = FullRoundedShape,
            color = Primary95,
            border = BorderStroke(1.dp, Primary.copy(alpha = 0.28f))
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CardGiftcard,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Vault",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = Primary10,
                    maxLines = 1,
                    softWrap = false
                )
                if (hasVaultDeals) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Tertiary)
                    )
                }
            }
        }
    }
}

/**
 * Compact rectangular StepHub Ranked Leaderboard tile — displays ONLY division colors,
 * division icon, division title, and rank/crowns (zero description clutter).
 */
@Composable
private fun StepCrownsCompactTile(
    crownsState: StepCrownsState,
    myRank: Int?,
    onOpenLeaderboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val division = crownsState.division
    val formattedCrowns = remember(crownsState.crowns) {
        NumberFormat.getNumberInstance(Locale.US).format(crownsState.crowns)
    }
    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .height(104.dp)
            .shadow(6.dp, cardShape, ambientColor = division.primaryColor.copy(alpha = 0.35f))
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        division.primaryColor,
                        division.primaryColor.copy(alpha = 0.88f),
                        division.secondaryColor
                    )
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.45f), cardShape)
            .clickable(onClick = onOpenLeaderboard)
            .padding(horizontal = 12.dp, vertical = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.28f))
                        .border(1.2.dp, Color(0xFFFCE39D), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Leaderboard,
                        contentDescription = "StepHub Leaderboard",
                        tint = Color(0xFFFCE39D),
                        modifier = Modifier.size(20.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    if (crownsState.legendaryLocked) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Legendary Protected",
                            tint = Color(0xFFFCE39D),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Surface(
                        shape = FullRoundedShape,
                        color = Color.Black.copy(alpha = 0.26f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = if (myRank != null) "#$myRank" else "RANK",
                            style = MonoSmall,
                            color = Color(0xFFFCE39D),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = division.title,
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
                        imageVector = Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = Color(0xFFFCE39D),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = formattedCrowns,
                        style = MonoSmall,
                        color = Color(0xFFFFF4D8),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Compact rectangular Club tile paired beside the Rank tile — displays ONLY the user's
 * custom club colors, club crest logo, home kit, and club name.
 */
@Composable
private fun StepHubClubCompactTile(
    clubState: MyClubState,
    onCustomizeClub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseColor = clubState.palette.primaryColor
    val midColor = lerp(baseColor, Color(0xFF141112), 0.28f)
    val goldAccent = Color(0xFFF4CA64)
    val cardShape = RoundedCornerShape(20.dp)

    Box(
        modifier = modifier
            .height(104.dp)
            .shadow(6.dp, cardShape, ambientColor = baseColor.copy(alpha = 0.35f))
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(baseColor, midColor, Color(0xFFC68A1E))
                )
            )
            .border(1.2.dp, goldAccent.copy(alpha = 0.55f), cardShape)
            .clickable(onClick = onCustomizeClub)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            rotate(degrees = 28f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                val stripeWidth = 14.dp.toPx()
                val gapWidth = 24.dp.toPx()
                val step = stripeWidth + gapWidth
                var x = -w
                while (x < w * 2f) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.055f),
                        topLeft = Offset(x, -h),
                        size = Size(stripeWidth, h * 3f)
                    )
                    x += step
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.26f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CustomClubCrestCanvas(
                        shape = clubState.crestShape,
                        pattern = clubState.crestPattern,
                        emblem = clubState.crestEmblem,
                        palette = clubState.palette,
                        size = 34.dp
                    )
                    CustomClubJerseyCanvas(
                        clubState = clubState,
                        size = 36.dp
                    )
                }
            }

            Text(
                text = clubState.clubName,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Creative VIP Trophy Vault & Tier Pass overview displayed above the StepHub game mode cards.
 */
@Composable
private fun VipTrophyPassCard(
    trophies: Int,
    tierInfo: VipTierInfo,
    onOpenVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formattedTrophies = remember(trophies) {
        NumberFormat.getNumberInstance(Locale.US).format(trophies)
    }
    val span = (tierInfo.nextTierTrophies - tierInfo.minTrophies).coerceAtLeast(1)
    val rawProgress = if (tierInfo.nextTierName == "Max Tier") {
        1f
    } else {
        ((trophies - tierInfo.minTrophies).toFloat() / span.toFloat()).coerceIn(0f, 1f)
    }
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress.coerceAtLeast(0.06f),
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "vip_tier_progress"
    )
    val remaining = (tierInfo.nextTierTrophies - trophies).coerceAtLeast(0)

    val cardShape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = cardShape,
                ambientColor = Color(0xFFC68A1E).copy(alpha = 0.25f),
                spotColor = Color(0xFFC68A1E).copy(alpha = 0.25f)
            )
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color.White,
                        Color(0xFFFFFBF2),
                        Color(0xFFFFF2DB)
                    )
                )
            )
            .border(
                width = 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFF4CA64),
                        Color(0xFFE2BEBC),
                        Color(0xFFC68A1E)
                    )
                ),
                shape = cardShape
            )
            .padding(AppSpacing.GutterLg)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            // Top Row: VIP Pass Title + Redeem Vault Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFFB57614), Color(0xFFF4CA64))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = Color(0xFF2E1500),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tierInfo.name} Trophy Pass",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Redeem trophies for exclusive perks",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .clip(FullRoundedShape)
                        .clickable(onClick = onOpenVault),
                    shape = FullRoundedShape,
                    color = Primary95,
                    border = BorderStroke(1.dp, Primary.copy(alpha = 0.28f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Vault",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Primary10,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // 3-tile Mini VIP Metric Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                VipMiniStatTile(
                    label = "Trophies",
                    value = formattedTrophies,
                    bgColor = Secondary95,
                    valueColor = Secondary10,
                    modifier = Modifier.weight(1f)
                )
                VipMiniStatTile(
                    label = "Tier",
                    value = tierInfo.name,
                    bgColor = Primary95,
                    valueColor = Primary10,
                    modifier = Modifier.weight(1f)
                )
                VipMiniStatTile(
                    label = if (tierInfo.nextTierName == "Max Tier") "Status" else "To ${tierInfo.nextTierName}",
                    value = if (tierInfo.nextTierName == "Max Tier") "Max" else "$remaining",
                    bgColor = Tertiary95,
                    valueColor = Tertiary10,
                    modifier = Modifier.weight(1f)
                )
            }

            // Tier Progress Bar
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(FullRoundedShape)
                        .background(Color(0xFFEDE0CC))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = animatedProgress)
                            .fillMaxHeight()
                            .clip(FullRoundedShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        Color(0xFFB57614),
                                        Color(0xFFF4CA64),
                                        Color(0xFF10C96F)
                                    )
                                )
                            )
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${tierInfo.name} Tier",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant
                    )
                    Text(
                        text = if (tierInfo.nextTierName == "Max Tier") {
                            "Champions Legend unlocked"
                        } else {
                            "${tierInfo.nextTierTrophies} trophies for ${tierInfo.nextTierName}"
                        },
                        style = MonoSmall,
                        color = Secondary10
                    )
                }
            }
        }
    }
}

@Composable
private fun StepCrownsRankedBanner(
    crownsState: StepCrownsState,
    myRank: Int?,
    onOpenLeaderboard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val division = crownsState.division
    val nextDiv = crownsState.nextDivision
    val formattedCrowns = remember(crownsState.crowns) {
        NumberFormat.getNumberInstance(Locale.US).format(crownsState.crowns)
    }
    val countdown = remember { StepCrownSeasonClock.countdownLabel() }
    val surgeReady = remember(crownsState.dailyFirstWinDate) { crownsState.isDailyFirstWinAvailable() }
    val cardShape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, cardShape, ambientColor = division.primaryColor.copy(alpha = 0.35f))
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        division.primaryColor,
                        division.primaryColor.copy(alpha = 0.88f),
                        division.secondaryColor
                    )
                )
            )
            .border(1.2.dp, Color.White.copy(alpha = 0.45f), cardShape)
            .clickable(onClick = onOpenLeaderboard)
            .padding(AppSpacing.GutterLg)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.28f))
                            .border(1.2.dp, Color(0xFFFCE39D), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Leaderboard,
                            contentDescription = "StepHub Ranked Leaderboard",
                            tint = Color(0xFFFCE39D),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = division.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (crownsState.legendaryLocked) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = "Legendary Protected",
                                    tint = Color(0xFFFCE39D),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                        Text(
                            text = buildString {
                                append("$formattedCrowns StepCrowns")
                                if (myRank != null) append(" • #$myRank")
                                append(" • $countdown")
                            },
                            style = MonoSmall,
                            color = Color(0xFFFFF4D8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = FullRoundedShape,
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Leaderboard",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Primary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (nextDiv != null) {
                        "${crownsState.crownsToNextDivision} Crowns to ${nextDiv.title}"
                    } else {
                        "Legendary Floor Locked • No Relegation!"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.92f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (surgeReady) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = FullRoundedShape,
                        color = Color(0xFFF4CA64)
                    ) {
                        Text(
                            text = "First-Win +25 READY",
                            style = MonoSmall,
                            color = Color(0xFF2B1800),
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

/**
 * Compact StepHub Identity Club banner placed directly below the Rank card so it is
 * clearly recognized as every StepHub member's personal club identity (where StepCoins
 * are redeemed for crest, kit, colors & stadium), rather than a game mode.
 */
@Composable
private fun StepHubIdentityClubBanner(
    clubState: MyClubState,
    formattedCoins: String,
    onCustomizeClub: () -> Unit,
    modifier: Modifier = Modifier
) {
    val baseColor = clubState.palette.primaryColor
    val midColor = lerp(baseColor, Color(0xFF141112), 0.28f)
    val goldAccent = Color(0xFFF4CA64)
    val cardShape = RoundedCornerShape(22.dp)
    val ticketsReady = remember(clubState.lastIncomeClaimMs) { clubState.canClaimMatchdayIncome() }
    val formattedSeats = remember(clubState.stadiumTier.capacity) {
        NumberFormat.getNumberInstance(Locale.US).format(clubState.stadiumTier.capacity)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, cardShape, ambientColor = baseColor.copy(alpha = 0.35f))
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        baseColor,
                        midColor,
                        Color(0xFFC68A1E)
                    )
                )
            )
            .border(1.2.dp, goldAccent.copy(alpha = 0.55f), cardShape)
            .clickable(onClick = onCustomizeClub)
    ) {
        // Subtle diagonal floodlight stripes matching the club card
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            rotate(degrees = 28f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                val stripeWidth = 18.dp.toPx()
                val gapWidth = 30.dp.toPx()
                val step = stripeWidth + gapWidth
                var x = -w
                while (x < w * 2f) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.05f),
                        topLeft = Offset(x, -h),
                        size = Size(stripeWidth, h * 3f)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Black.copy(alpha = 0.26f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.26f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            CustomClubCrestCanvas(
                                shape = clubState.crestShape,
                                pattern = clubState.crestPattern,
                                emblem = clubState.crestEmblem,
                                palette = clubState.palette,
                                size = 34.dp
                            )
                            CustomClubJerseyCanvas(
                                clubState = clubState,
                                size = 36.dp
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = clubState.clubName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = clubState.stadiumName,
                            style = MonoSmall,
                            color = Color(0xFFFFF4D8),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = FullRoundedShape,
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "Customize",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Primary,
                            maxLines = 1,
                            softWrap = false
                        )
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${clubState.stadiumTier.title} • $formattedSeats seats",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.90f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = FullRoundedShape,
                    color = if (ticketsReady) Color(0xFFF4CA64) else Color.Black.copy(alpha = 0.28f),
                    border = if (ticketsReady) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Text(
                        text = if (ticketsReady) "Tickets Ready!" else "$formattedCoins Coins",
                        style = MonoSmall,
                        color = if (ticketsReady) Color(0xFF2B1800) else Color(0xFFFFF4D8),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VipMiniStatTile(
    label: String,
    value: String,
    bgColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(bgColor.copy(alpha = 0.72f))
            .border(1.dp, OutlineVariant.copy(alpha = 0.55f), RoundedCornerShape(14.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value,
            style = MonoSmall,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun TrophyVaultDialog(
    trophies: Int,
    onDismiss: () -> Unit
) {
    val formattedTrophies = remember(trophies) {
        NumberFormat.getNumberInstance(Locale.US).format(trophies)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceContainerLowest,
        shape = RoundedCornerShape(24.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.CardGiftcard,
                contentDescription = null,
                tint = Color(0xFFB57614),
                modifier = Modifier.size(30.dp)
            )
        },
        title = {
            Text(
                text = "Trophy Vault",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = Secondary95,
                    border = BorderStroke(1.dp, SecondaryContainer)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your balance",
                            style = MaterialTheme.typography.labelMedium,
                            color = Secondary10
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "$formattedTrophies Trophies",
                                style = MonoSmall,
                                color = Secondary10,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                trophyVaultPerks.forEachIndexed { idx, perk ->
                    val canAfford = trophies >= perk.costTrophies
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = perk.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = OnSurface
                            )
                            Text(
                                text = perk.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = FullRoundedShape,
                            color = if (canAfford) Tertiary95 else Secondary95,
                            border = BorderStroke(
                                1.dp,
                                if (canAfford) Tertiary.copy(alpha = 0.4f) else OutlineVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                if (canAfford) {
                                    Icon(
                                        imageVector = Icons.Rounded.LockOpen,
                                        contentDescription = null,
                                        tint = Tertiary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = "${perk.costTrophies}",
                                    style = MonoSmall,
                                    color = if (canAfford) Tertiary10 else Secondary10
                                )
                            }
                        }
                    }
                    if (idx < trophyVaultPerks.lastIndex) {
                        HorizontalDivider(color = OutlineVariant.copy(alpha = 0.6f))
                    }
                }

                Text(
                    text = "Redemptions open alongside Road to the Final.",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                shape = FullRoundedShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "Close",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    )
}

/**
 * Reusable VIP stadium hero card used for Road to the Final and all upcoming StepHub game modes.
 */
@Composable
fun StepHubHeroModeCard(
    mode: StepHubGameMode,
    onPlayClick: () -> Unit,
    clubPreviewState: MyClubState? = null,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val buttonScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 90, easing = FastOutSlowInEasing),
        label = "stephub_cta_scale"
    )

    val cardShape = RoundedCornerShape(24.dp)
    val glowBase = mode.gradientColors.firstOrNull() ?: Color(0xFF8C0B23)
    val infinite = rememberInfiniteTransition(label = "stephub_card_shimmer_${mode.id}")
    val shimmerSweep by infinite.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_sweep_${mode.id}"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = glowBase,
                spotColor = mode.accentTint
            )
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = mode.gradientColors,
                    start = Offset.Zero,
                    end = Offset(1000f, 800f)
                )
            )
            .border(
                width = 1.2.dp,
                color = mode.accentTint.copy(alpha = 0.55f),
                shape = cardShape
            )
    ) {
        // Diagonal Stadium Light-Beam Texture + Dynamic Shimmer Sweep
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Animated holographic light sweep
            val sweepX = w * shimmerSweep
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.14f),
                        mode.accentTint.copy(alpha = 0.16f),
                        Color.Transparent
                    ),
                    start = Offset(sweepX - w * 0.32f, 0f),
                    end = Offset(sweepX + w * 0.22f, h)
                )
            )

            // Repeating tilted stadium floodlight rays
            rotate(degrees = 28f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                val stripeWidth = 22.dp.toPx()
                val gapWidth = 34.dp.toPx()
                val step = stripeWidth + gapWidth
                var x = -w
                while (x < w * 2f) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.055f),
                        topLeft = Offset(x, -h),
                        size = Size(stripeWidth, h * 3f)
                    )
                    x += step
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterXl),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
        ) {
            // Top Season & VIP Arena Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = mode.seasonLabel,
                    style = MonoSmall,
                    color = Secondary90,
                    letterSpacing = 0.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = FullRoundedShape,
                    color = Color.White.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = SecondaryContainer,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = mode.arenaBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            // Title & Stage Subtitle (with live Crest + Home Kit preview for Build Your Own Club)
            if (clubPreviewState != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterXs)
                    ) {
                        Text(
                            text = mode.title,
                            style = DisplayLgMobile,
                            color = Color.White,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = mode.stageSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnPrimaryContainer,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = Color.Black.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            CustomClubCrestCanvas(
                                shape = clubPreviewState.crestShape,
                                pattern = clubPreviewState.crestPattern,
                                emblem = clubPreviewState.crestEmblem,
                                palette = clubPreviewState.palette,
                                size = 44.dp
                            )
                            CustomClubJerseyCanvas(
                                clubState = clubPreviewState,
                                size = 46.dp
                            )
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterXs)) {
                    Text(
                        text = mode.title,
                        style = DisplayLgMobile,
                        color = Color.White
                    )
                    Text(
                        text = mode.stageSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnPrimaryContainer
                    )
                }
            }

            // Glowing Emerald-to-Gold Progress Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(FullRoundedShape)
                    .background(Color.White.copy(alpha = 0.20f))
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = mode.progressFraction.coerceIn(0.05f, 1f))
                        .fillMaxHeight()
                        .clip(FullRoundedShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF10C96F),
                                    Color(0xFF007A33),
                                    Color(0xFFF4CA64)
                                )
                            )
                        )
                )
            }

            // Bottom CTA Button & Grand Prize
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = AppSpacing.GutterXs),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier
                        .graphicsLayer {
                            scaleX = buttonScale
                            scaleY = buttonScale
                        }
                        .clip(FullRoundedShape)
                        .clickable(
                            interactionSource = interactionSource,
                            indication = null,
                            onClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onPlayClick()
                            }
                        ),
                    shape = FullRoundedShape,
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, Secondary90),
                    shadowElevation = 4.dp
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = mode.ctaLabel,
                            style = MaterialTheme.typography.labelLarge,
                            color = Primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = mode.prizeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Text(
                        text = mode.prizeValue,
                        style = MonoSmall,
                        color = Color.White
                    )
                    Text(
                        text = if (mode.id == "step_packs") "👑 +30 Crowns (Daily SBC)" else "👑 +25–75 StepCrowns",
                        style = MonoSmall.copy(fontSize = 10.sp),
                        color = Color(0xFFFCE39D),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Full-screen VIP portal entrance played before revealing StepHub:
 * 1) Expanding crimson-gold-emerald portal sweeps up from the bottom-center StepHub orb
 * 2) Hexagonal StepHub VIP crest springs in at center with rotating golden light ring
 * 3) Switches tab to StepHub behind the veil, then smoothly dissolves to reveal the screen
 */
@Composable
fun StepHubEntranceOverlay(
    onSwitchToStepHub: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val portalReveal = remember { Animatable(0f) }
    val crestScale = remember { Animatable(0.55f) }
    val crestAlpha = remember { Animatable(0f) }
    val ringRotation = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        // Phase 1: Expand glowing VIP portal from bottom-center orb
        val ringJob = launch {
            ringRotation.animateTo(
                targetValue = 160f,
                animationSpec = tween(durationMillis = 760, easing = LinearEasing)
            )
        }
        portalReveal.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 270, easing = FastOutSlowInEasing)
        )

        // Phase 2: Spring in the StepHub VIP crest & title
        val fadeInJob = launch {
            crestAlpha.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 150)
            )
        }
        crestScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        )
        fadeInJob.join()

        // Switch underlying screen to StepHub while fully veiled
        onSwitchToStepHub()
        delay(170L)

        // Phase 3: Smoothly dissolve veil to reveal StepHub underneath
        val scaleOutJob = launch {
            exitScale.animateTo(
                targetValue = 1.07f,
                animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
            )
        }
        exitAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 250, easing = FastOutSlowInEasing)
        )
        scaleOutJob.join()
        ringJob.cancel()
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        // Expanding VIP crimson-gold-emerald portal canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val origin = Offset(w * 0.5f, h - 44.dp.toPx())
            val maxRadius = hypot(w, h) * 1.12f
            val currentRadius = (portalReveal.value * maxRadius).coerceAtLeast(1f)

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFF950A1A),
                        Color(0xFF6E071B),
                        Color(0xFF005C28),
                        Color(0xFF7A510A)
                    ),
                    center = origin,
                    radius = currentRadius
                ),
                radius = currentRadius,
                center = origin
            )

            // Golden glowing leading ring on the expanding wave
            if (portalReveal.value < 0.98f) {
                drawCircle(
                    color = Color(0xFFF4CA64).copy(alpha = (1f - portalReveal.value) * 0.85f),
                    radius = currentRadius,
                    center = origin,
                    style = Stroke(width = 4.dp.toPx())
                )
            }
        }

        // Center StepHub Hexagonal Crest + VIP Emblem
        Column(
            modifier = Modifier.graphicsLayer {
                alpha = crestAlpha.value
                scaleX = crestScale.value
                scaleY = crestScale.value
            },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val haloAlpha = crestAlpha.value * 0.65f
                    if (haloAlpha > 0.01f) {
                        val haloRadius = 78.dp.toPx()
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFF4CA64).copy(alpha = haloAlpha * 0.55f),
                                    Color(0xFF10C96F).copy(alpha = haloAlpha * 0.22f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = haloRadius
                            ),
                            radius = haloRadius,
                            center = center
                        )
                        rotate(degrees = ringRotation.value, pivot = center) {
                            drawCircle(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        Color(0xFFFCE39D).copy(alpha = haloAlpha),
                                        Color.Transparent,
                                        Color(0xFFF4CA64).copy(alpha = haloAlpha * 0.85f),
                                        Color.Transparent
                                    ),
                                    center = center
                                ),
                                radius = 62.dp.toPx(),
                                center = center,
                                style = Stroke(width = 2.5.dp.toPx())
                            )
                        }
                    }
                }
                StepHubHexagonalCrest(modifier = Modifier.size(width = 76.dp, height = 84.dp))
            }

            Text(
                text = "StepHub",
                style = DisplayLgMobile,
                color = Color.White
            )
        }
    }
}

/**
 * Custom StepBall Hexagonal Shield Crest matching the StepHub VIP brand icon.
 */
@Composable
private fun StepHubHexagonalCrest(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val shieldPath = Path().apply {
            moveTo(w * 0.50f, h * 0.045f)
            lineTo(w * 0.90f, h * 0.238f)
            lineTo(w * 0.90f, h * 0.580f)
            cubicTo(w * 0.90f, h * 0.761f, w * 0.73f, h * 0.891f, w * 0.50f, h * 0.955f)
            cubicTo(w * 0.27f, h * 0.891f, w * 0.10f, h * 0.761f, w * 0.10f, h * 0.580f)
            lineTo(w * 0.10f, h * 0.238f)
            close()
        }

        drawPath(
            path = shieldPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF8C0B23),
                    Color(0xFFB8292F),
                    Color(0xFFC68A1E)
                ),
                start = Offset(w * 0.10f, h * 0.05f),
                end = Offset(w * 0.90f, h * 0.95f)
            )
        )
        drawPath(
            path = shieldPath,
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFF4CA64), Color(0xFFC68A1E)),
                start = Offset(w * 0.10f, h * 0.05f),
                end = Offset(w * 0.90f, h * 0.95f)
            ),
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = Color(0xFFFFF8F6).copy(alpha = 0.95f),
            radius = w * 0.1625f,
            center = Offset(w * 0.50f, h * 0.477f)
        )
        val pentagon = Path().apply {
            moveTo(w * 0.50f, h * 0.375f)
            lineTo(w * 0.565f, h * 0.427f)
            lineTo(w * 0.54f, h * 0.50f)
            lineTo(w * 0.46f, h * 0.50f)
            lineTo(w * 0.435f, h * 0.427f)
            close()
        }
        drawPath(
            path = pentagon,
            color = Color(0xFF8C0B23)
        )
    }
}
