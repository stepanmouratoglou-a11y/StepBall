package com.stepan.stepball.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PlayArrow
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
import com.stepan.stepball.model.MyClubState
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.components.BottomBar
import com.stepan.stepball.ui.components.CustomClubCrestCanvas
import com.stepan.stepball.ui.components.CustomClubJerseyCanvas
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
    )
)

private data class VipTierInfo(
    val name: String,
    val nextTierName: String,
    val minTrophies: Int,
    val nextTierTrophies: Int
)

private fun resolveVipTier(trophies: Int): VipTierInfo = when {
    trophies >= 2500 -> VipTierInfo("Legend", "Max Tier", 2500, 2500)
    trophies >= 1000 -> VipTierInfo("Gold", "Legend", 1000, 2500)
    trophies >= 300 -> VipTierInfo("Silver", "Gold", 300, 1000)
    else -> VipTierInfo("Bronze", "Silver", 0, 300)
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
        title = "Golden VIP Profile Crest",
        subtitle = "Exclusive metallic gold badge on leaderboards",
        costTrophies = 500
    )
)

val stepHubGameModes: List<StepHubGameMode> = listOf(
    StepHubGameMode(
        id = "road_to_final",
        seasonLabel = "SEASON 1 • CHAMPIONS CUP",
        arenaBadge = "VIP Arena",
        title = "Road to the Final",
        stageSubtitle = "Stage 0 / 5 • Knockout Cup",
        progressFraction = 0.08f,
        ctaLabel = "Play Now",
        prizeLabel = "Grand Prize",
        prizeValue = "+500 XP Trophy"
    ),
    StepHubGameMode(
        id = "club_builder",
        seasonLabel = "VIP BUILDER • MY CLUB",
        arenaBadge = "Premium",
        title = "Build Your Own Club",
        stageSubtitle = "Tier 1 / 5 • Sunday-League Pitch",
        progressFraction = 0.20f,
        ctaLabel = "Enter Club",
        prizeLabel = "Max Arena",
        prizeValue = "90,000 Seats",
        gradientColors = listOf(
            Color(0xFF0B3D24),
            Color(0xFF0F4C5C),
            Color(0xFF1B2A59),
            Color(0xFF7A510A)
        )
    )
)

@Composable
fun StepHubScreen(
    userStats: UserStats,
    roadState: RoadToFinalState = RoadToFinalState(),
    clubState: MyClubState = MyClubState(),
    onHomeClick: () -> Unit,
    onOnlineClick: () -> Unit,
    onFriendsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onOpenRoadToFinal: () -> Unit = {},
    onOpenClubBuilder: () -> Unit = {},
    onPlayStepHubMode: (StepHubGameMode) -> Unit = {},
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
    val liveModes = remember(roadState, clubState, formattedCoins) {
        stepHubGameModes.map { mode ->
            when (mode.id) {
                "road_to_final" -> mode.copy(
                    seasonLabel = "SEASON ${roadState.seasonNumber} • ${roadState.cupName}",
                    arenaBadge = "Resets ${roadState.refreshCountdownLabel()}",
                    stageSubtitle = roadState.stageSummaryText,
                    progressFraction = roadState.progressFraction.coerceAtLeast(0.06f),
                    ctaLabel = if (roadState.completedStageCount > 0) "Continue" else "Play Now"
                )
                "club_builder" -> {
                    val seats = NumberFormat.getNumberInstance(Locale.US).format(clubState.stadiumTier.capacity)
                    val baseColor = clubState.palette.primaryColor
                    val midColor = lerp(baseColor, Color(0xFF141112), 0.28f)
                    mode.copy(
                        seasonLabel = "${clubState.clubTag} • OVR ${clubState.prestigeRating}",
                        arenaBadge = if (clubState.canClaimMatchdayIncome()) "Tickets Ready!" else "$formattedCoins Coins",
                        title = clubState.clubName,
                        stageSubtitle = "${clubState.stadiumName} • ${clubState.stadiumTier.title} • $seats seats",
                        progressFraction = ((clubState.stadiumLevel + 1) / 5f).coerceIn(0.2f, 1f),
                        ctaLabel = "Enter Club",
                        prizeLabel = "Matchday Gate",
                        prizeValue = "+${clubState.stadiumTier.matchdayIncomeCoins} Coins",
                        gradientColors = listOf(baseColor, midColor, Color(0xFFC68A1E))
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
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = AppSpacing.PageMargin,
                    end = AppSpacing.PageMargin,
                    top = AppSpacing.GutterSm,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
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

                // 2. VIP Trophy Vault & Membership Pass Card (before the game mode cards)
                item {
                    VipTrophyPassCard(
                        trophies = userStats.trophies,
                        tierInfo = tierInfo,
                        onOpenVault = { showVaultDialog = true }
                    )
                }

                // 3. Section Header for VIP Game Modes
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
                                    text = "VIP Modes",
                                    style = MonoSmall,
                                    color = Secondary10
                                )
                            }
                        }
                    }
                }

                // 4. StepHub VIP Featured Game Modes
                items(liveModes, key = { it.id }) { mode ->
                    StepHubHeroModeCard(
                        mode = mode,
                        clubPreviewState = if (mode.id == "club_builder") clubState else null,
                        onPlayClick = {
                            onPlayStepHubMode(mode)
                            when (mode.id) {
                                "road_to_final" -> onOpenRoadToFinal()
                                "club_builder" -> onOpenClubBuilder()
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
        TrophyVaultDialog(
            trophies = userStats.trophies,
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
                    text = "Road to the Final is being prepared for StepHub VIP! Collect trophies and stay tuned for kickoff.",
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
                            text = "${tierInfo.name} VIP Pass",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Redeem trophies for VIP perks",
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

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 14.dp,
                shape = cardShape,
                ambientColor = Color(0xFF8C0B23),
                spotColor = Color(0xFFC68A1E)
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
                width = 1.dp,
                color = SecondaryContainer.copy(alpha = 0.5f),
                shape = cardShape
            )
    ) {
        // Diagonal Stadium Light-Beam Texture
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Soft diagonal shimmer beam
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f),
                        Color.Transparent,
                        Color(0xFFFFE8A3).copy(alpha = 0.11f),
                        Color.Transparent
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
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

                Column(horizontalAlignment = Alignment.End) {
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

            // Center rotating golden halo ring behind crest
            val haloAlpha = crestAlpha.value * 0.65f
            if (haloAlpha > 0.01f) {
                val haloRadius = 86.dp.toPx() * crestScale.value
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFFF4CA64).copy(alpha = haloAlpha * 0.55f),
                            Color(0xFF10C96F).copy(alpha = haloAlpha * 0.22f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = haloRadius * 1.45f
                    ),
                    radius = haloRadius * 1.45f,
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
                        radius = haloRadius * 0.82f,
                        center = center,
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                }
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StepHubHexagonalCrest(modifier = Modifier.size(width = 76.dp, height = 84.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "StepHub",
                    style = DisplayLgMobile,
                    color = Color.White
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
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "VIP",
                        style = MonoSmall,
                        color = Secondary10,
                        letterSpacing = 1.2.sp
                    )
                }
            }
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
