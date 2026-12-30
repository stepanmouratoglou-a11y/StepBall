package com.stepan.stepball.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Stadium
import androidx.compose.material.icons.rounded.Upgrade
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stepan.stepball.data.CupTrophy
import com.stepan.stepball.model.ClubColorPalette
import com.stepan.stepball.model.ClubKitPattern
import com.stepan.stepball.model.CrestEmblem
import com.stepan.stepball.model.CrestPattern
import com.stepan.stepball.model.CrestShape
import com.stepan.stepball.model.MyClubState
import com.stepan.stepball.model.StadiumTier
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.ClubBuilderVipBackground
import com.stepan.stepball.ui.components.CustomClubCrestCanvas
import com.stepan.stepball.ui.components.CustomClubJerseyCanvas
import com.stepan.stepball.ui.components.LiveStadiumVisualCanvas
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
import com.stepan.stepball.ui.theme.DisplayLgMobile
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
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
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/**
 * StepHub VIP Mode: Build Your Own Club / Stadium.
 * Players start with a dusty Sunday-league pitch and generic crest, and spend StepCoins earned
 * from winning matches to upgrade their stadium (up to a 90,000-seat iconic arena), customize
 * their club crest & home jersey, collect matchday ticket revenue, and showcase trophies.
 */
@Composable
fun ClubBuilderScreen(
    userStats: UserStats,
    clubState: MyClubState,
    unlockedCupTrophies: List<CupTrophy>,
    onUpgradeStadium: suspend (costCoins: Int) -> Result<StadiumTier>,
    onSelectShape: suspend (CrestShape, Int) -> Boolean,
    onSelectPattern: suspend (CrestPattern, Int) -> Boolean,
    onSelectEmblem: suspend (CrestEmblem, Int) -> Boolean,
    onSelectPalette: suspend (ClubColorPalette, Int) -> Boolean,
    onSelectKit: suspend (ClubKitPattern, Int) -> Boolean,
    onUpdateIdentity: (clubName: String, clubTag: String, stadiumName: String, kitNumber: Int) -> Unit,
    onClaimMatchdayIncome: suspend () -> Int,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current

    // 0 = Stadium, 1 = Crest, 2 = Kits, 3 = Trophies
    var activeStudioTab by remember { mutableIntStateOf(0) }
    var showEditIdentityDialog by remember { mutableStateOf(false) }
    var confettiTrigger by remember { mutableIntStateOf(0) }
    var isPurchasing by remember { mutableStateOf(false) }

    val stadiumUpgradeScale = remember { Animatable(1f) }
    val previewBounceScale = remember { Animatable(1f) }

    val formattedCoins = remember(userStats.coins) {
        NumberFormat.getNumberInstance(Locale.US).format(userStats.coins)
    }
    val formattedCapacity = remember(clubState.stadiumTier.capacity) {
        NumberFormat.getNumberInstance(Locale.US).format(clubState.stadiumTier.capacity)
    }

    fun pulsePreview() {
        scope.launch {
            previewBounceScale.snapTo(0.92f)
            previewBounceScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    fun triggerStadiumCelebration() {
        confettiTrigger += 1
        scope.launch {
            stadiumUpgradeScale.snapTo(0.92f)
            stadiumUpgradeScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
    }

    Box(
        modifier = modifier.fillMaxSize()
    ) {
        ClubBuilderVipBackground(
            clubPrimary = clubState.palette.primaryColor,
            clubAccent = clubState.palette.accentColor,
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
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
        ) {
            // 1. Header: Back | Club Name + Prestige Rating | StepCoins Balance Pill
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
                                contentDescription = "Back to StepHub",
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
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showEditIdentityDialog = true }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = clubState.clubName,
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit club identity",
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = "${clubState.clubTag} • OVR ${clubState.prestigeRating} • MY CLUB",
                            style = MonoSmall,
                            color = Primary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // StepCoins Pill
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
                                    colors = listOf(Color.White, Color(0xFFFFF3DE))
                                )
                            )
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
                                color = Secondary10
                            )
                        }
                    }
                }
            }

            // 2. Live Animated Showcase Card (adapts to Stadium / Crest / Kit tabs!)
            item {
                val cardShape = RoundedCornerShape(24.dp)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(10.dp, cardShape, ambientColor = clubState.palette.primaryColor.copy(alpha = 0.35f)),
                    shape = cardShape,
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.2.dp, SecondaryContainer.copy(alpha = 0.65f))
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        AnimatedContent(
                            targetState = activeStudioTab,
                            transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                            label = "club_studio_preview"
                        ) { tab ->
                            when (tab) {
                                0, 3 -> {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        LiveStadiumVisualCanvas(
                                            clubState = clubState,
                                            upgradeScale = stadiumUpgradeScale.value
                                        )

                                        // Floating Club Crest badge in top-left of stadium canvas
                                        Surface(
                                            modifier = Modifier
                                                .align(Alignment.TopStart)
                                                .padding(12.dp),
                                            shape = RoundedCornerShape(16.dp),
                                            color = Color(0xCC141112),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                CustomClubCrestCanvas(
                                                    shape = clubState.crestShape,
                                                    pattern = clubState.crestPattern,
                                                    emblem = clubState.crestEmblem,
                                                    palette = clubState.palette,
                                                    size = 28.dp
                                                )
                                                Column {
                                                    Text(
                                                        text = clubState.stadiumName,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "$formattedCapacity seats · Tier ${clubState.stadiumLevel + 1}/5",
                                                        style = MonoSmall,
                                                        color = Secondary90,
                                                        maxLines = 1,
                                                        softWrap = false
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                                1 -> {
                                    // Crest Studio Live Stage
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(215.dp)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        clubState.palette.primaryColor.copy(alpha = 0.22f),
                                                        Color(0xFFFFF8F2)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = previewBounceScale.value
                                                scaleY = previewBounceScale.value
                                            }
                                        ) {
                                            CustomClubCrestCanvas(
                                                shape = clubState.crestShape,
                                                pattern = clubState.crestPattern,
                                                emblem = clubState.crestEmblem,
                                                palette = clubState.palette,
                                                size = 128.dp
                                            )
                                            Text(
                                                text = "${clubState.clubName} (${clubState.clubTag})",
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = OnSurface
                                            )
                                        }
                                    }
                                }
                                else -> {
                                    // Kit Studio Live Stage
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(215.dp)
                                            .background(
                                                Brush.radialGradient(
                                                    colors = listOf(
                                                        clubState.palette.primaryColor.copy(alpha = 0.20f),
                                                        Color(0xFFFFF8F2)
                                                    )
                                                )
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.graphicsLayer {
                                                scaleX = previewBounceScale.value
                                                scaleY = previewBounceScale.value
                                            }
                                        ) {
                                            CustomClubJerseyCanvas(
                                                clubState = clubState,
                                                size = 152.dp
                                            )
                                            Text(
                                                text = "${clubState.palette.label} · ${clubState.kitPattern.label} Home Kit",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = OnSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Matchday Ticket Revenue Strip inside Showcase Card
                        val canClaim = clubState.canClaimMatchdayIncome()
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFFFF9F0))
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Matchday Ticket Revenue",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                                Text(
                                    text = if (canClaim) {
                                        "+${clubState.stadiumTier.matchdayIncomeCoins} StepCoins ready to collect!"
                                    } else {
                                        "Next gate opens in ${clubState.nextIncomeCooldownLabel()}"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (canClaim) Tertiary else OnSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .clickable(enabled = canClaim && !isPurchasing) {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        scope.launch {
                                            val earned = onClaimMatchdayIncome()
                                            if (earned > 0) {
                                                confettiTrigger += 1
                                                Toast.makeText(
                                                    context,
                                                    "Collected +$earned StepCoins from matchday tickets!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        }
                                    },
                                shape = FullRoundedShape,
                                color = if (canClaim) Tertiary else SurfaceContainerLow,
                                border = BorderStroke(
                                    1.dp,
                                    if (canClaim) Tertiary else OutlineVariant
                                )
                            ) {
                                Text(
                                    text = if (canClaim) "Claim +${clubState.stadiumTier.matchdayIncomeCoins}" else "Claimed",
                                    style = MonoSmall,
                                    color = if (canClaim) Color.White else OnSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 3. Studio Segmented Switcher: Stadium | Crest | Kits | Trophies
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
                        listOf("Stadium", "Crest", "Kits", "Trophies").forEachIndexed { idx, label ->
                            val selected = activeStudioTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(FullRoundedShape)
                                    .background(if (selected) Primary else Color.Transparent)
                                    .clickable { activeStudioTab = idx }
                                    .padding(horizontal = 4.dp, vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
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

            // 4. Active Studio Tab Content
            when (activeStudioTab) {
                0 -> {
                    // STADIUM UPGRADE ROADMAP
                    item {
                        val nextTier = clubState.stadiumTier.nextTier
                        if (nextTier != null) {
                            val canAfford = userStats.coins >= nextTier.upgradeCostCoins
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = if (canAfford) Color(0xFFFFF5E5) else SurfaceContainerLowest,
                                border = BorderStroke(
                                    width = if (canAfford) 1.5.dp else 1.dp,
                                    color = if (canAfford) Color(0xFFC68A1E) else OutlineVariant
                                )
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
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "NEXT STADIUM UPGRADE",
                                                style = MonoSmall,
                                                color = Primary
                                            )
                                            Text(
                                                text = nextTier.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = OnSurface
                                            )
                                            Text(
                                                text = nextTier.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .clip(CircleShape)
                                                .background(Primary95),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Stadium,
                                                contentDescription = null,
                                                tint = Primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        MiniPerkPill(
                                            text = "${NumberFormat.getNumberInstance(Locale.US).format(nextTier.capacity)} seats",
                                            bg = Tertiary95,
                                            fg = Tertiary10
                                        )
                                        MiniPerkPill(
                                            text = "+${nextTier.matchdayIncomeCoins} / matchday",
                                            bg = Secondary95,
                                            fg = Secondary10
                                        )
                                    }

                                    Button(
                                        enabled = canAfford && !isPurchasing,
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                            isPurchasing = true
                                            scope.launch {
                                                onUpgradeStadium(nextTier.upgradeCostCoins)
                                                    .onSuccess { upgraded ->
                                                        triggerStadiumCelebration()
                                                        val extra = if (upgraded == StadiumTier.ICONIC_ARENA) {
                                                            " Architect's Crown Trophy unlocked in your Profile!"
                                                        } else {
                                                            ""
                                                        }
                                                        Toast.makeText(
                                                            context,
                                                            "Upgraded to ${upgraded.title}!$extra",
                                                            Toast.LENGTH_LONG
                                                        ).show()
                                                    }
                                                    .onFailure { err ->
                                                        Toast.makeText(
                                                            context,
                                                            err.localizedMessage ?: "Not enough StepCoins.",
                                                            Toast.LENGTH_SHORT
                                                        ).show()
                                                    }
                                                isPurchasing = false
                                            }
                                        },
                                        shape = FullRoundedShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Primary,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Upgrade,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (canAfford) {
                                                "Upgrade Stadium · ${nextTier.upgradeCostCoins} Coins"
                                            } else {
                                                "Need ${nextTier.upgradeCostCoins - userStats.coins} more Coins"
                                            },
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                        } else {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = Tertiary95,
                                border = BorderStroke(1.2.dp, Tertiary.copy(alpha = 0.45f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(AppSpacing.GutterLg),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EmojiEvents,
                                        contentDescription = null,
                                        tint = Tertiary,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Column {
                                        Text(
                                            text = "90,000-Seat Iconic Arena Maxed!",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Tertiary10
                                        )
                                        Text(
                                            text = "Your world-class arena generates +300 StepCoins per matchday.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Tertiary10
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // All 5 Stadium Tiers Checklist
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Stadium Blueprint (5 Tiers)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                            StadiumTier.entries.forEach { tier ->
                                val built = clubState.stadiumLevel >= tier.level
                                val current = clubState.stadiumLevel == tier.level
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (current) Primary95 else if (built) Tertiary95.copy(alpha = 0.6f) else SurfaceContainerLowest,
                                    border = BorderStroke(
                                        1.dp,
                                        if (current) Primary else if (built) Tertiary.copy(alpha = 0.35f) else OutlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = if (built) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                                contentDescription = null,
                                                tint = if (current) Primary else if (built) Tertiary else OnSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${tier.level + 1}. ${tier.title}",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = OnSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${NumberFormat.getNumberInstance(Locale.US).format(tier.capacity)} seats",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OnSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (built) "Built" else "${tier.upgradeCostCoins} Coins",
                                            style = MonoSmall,
                                            color = if (built) Tertiary10 else Secondary10,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // CREST STUDIO
                    item {
                        StudioOptionSection(title = "Club Colors") {
                            ClubColorPalette.entries.forEach { pal ->
                                val unlocked = pal.id in clubState.unlockedPalettes
                                val selected = clubState.paletteId == pal.id
                                CosmeticChoiceChip(
                                    label = pal.label,
                                    costCoins = pal.costCoins,
                                    unlocked = unlocked,
                                    selected = selected,
                                    swatchColor = pal.primaryColor,
                                    onClick = {
                                        if (isPurchasing) return@CosmeticChoiceChip
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        isPurchasing = true
                                        scope.launch {
                                            val ok = onSelectPalette(pal, if (unlocked) 0 else pal.costCoins)
                                            if (ok) {
                                                pulsePreview()
                                                if (!unlocked) confettiTrigger += 1
                                            } else {
                                                Toast.makeText(context, "Need ${pal.costCoins} StepCoins!", Toast.LENGTH_SHORT).show()
                                            }
                                            isPurchasing = false
                                        }
                                    }
                                )
                            }
                        }
                    }

                    item {
                        StudioOptionSection(title = "Shield Shape") {
                            CrestShape.entries.forEach { shape ->
                                val unlocked = shape.id in clubState.unlockedShapes
                                val selected = clubState.crestShapeId == shape.id
                                CosmeticChoiceChip(
                                    label = shape.label,
                                    costCoins = shape.costCoins,
                                    unlocked = unlocked,
                                    selected = selected,
                                    onClick = {
                                        if (isPurchasing) return@CosmeticChoiceChip
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        isPurchasing = true
                                        scope.launch {
                                            val ok = onSelectShape(shape, if (unlocked) 0 else shape.costCoins)
                                            if (ok) {
                                                pulsePreview()
                                                if (!unlocked) confettiTrigger += 1
                                            } else {
                                                Toast.makeText(context, "Need ${shape.costCoins} StepCoins!", Toast.LENGTH_SHORT).show()
                                            }
                                            isPurchasing = false
                                        }
                                    }
                                )
                            }
                        }
                    }

                    item {
                        StudioOptionSection(title = "Crest Pattern") {
                            CrestPattern.entries.forEach { pat ->
                                val unlocked = pat.id in clubState.unlockedPatterns
                                val selected = clubState.crestPatternId == pat.id
                                CosmeticChoiceChip(
                                    label = pat.label,
                                    costCoins = pat.costCoins,
                                    unlocked = unlocked,
                                    selected = selected,
                                    onClick = {
                                        if (isPurchasing) return@CosmeticChoiceChip
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        isPurchasing = true
                                        scope.launch {
                                            val ok = onSelectPattern(pat, if (unlocked) 0 else pat.costCoins)
                                            if (ok) {
                                                pulsePreview()
                                                if (!unlocked) confettiTrigger += 1
                                            } else {
                                                Toast.makeText(context, "Need ${pat.costCoins} StepCoins!", Toast.LENGTH_SHORT).show()
                                            }
                                            isPurchasing = false
                                        }
                                    }
                                )
                            }
                        }
                    }

                    item {
                        StudioOptionSection(title = "Center Emblem") {
                            CrestEmblem.entries.forEach { emb ->
                                val unlocked = emb.id in clubState.unlockedEmblems
                                val selected = clubState.crestEmblemId == emb.id
                                CosmeticChoiceChip(
                                    label = emb.label,
                                    costCoins = emb.costCoins,
                                    unlocked = unlocked,
                                    selected = selected,
                                    onClick = {
                                        if (isPurchasing) return@CosmeticChoiceChip
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        isPurchasing = true
                                        scope.launch {
                                            val ok = onSelectEmblem(emb, if (unlocked) 0 else emb.costCoins)
                                            if (ok) {
                                                pulsePreview()
                                                if (!unlocked) confettiTrigger += 1
                                            } else {
                                                Toast.makeText(context, "Need ${emb.costCoins} StepCoins!", Toast.LENGTH_SHORT).show()
                                            }
                                            isPurchasing = false
                                        }
                                    }
                                )
                            }
                        }
                    }
                }

                2 -> {
                    // KITS / JERSEY STUDIO
                    item {
                        StudioOptionSection(title = "Home Jersey Design") {
                            ClubKitPattern.entries.forEach { kit ->
                                val unlocked = kit.id in clubState.unlockedKits
                                val selected = clubState.kitPatternId == kit.id
                                CosmeticChoiceChip(
                                    label = kit.label,
                                    costCoins = kit.costCoins,
                                    unlocked = unlocked,
                                    selected = selected,
                                    onClick = {
                                        if (isPurchasing) return@CosmeticChoiceChip
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        isPurchasing = true
                                        scope.launch {
                                            val ok = onSelectKit(kit, if (unlocked) 0 else kit.costCoins)
                                            if (ok) {
                                                pulsePreview()
                                                if (!unlocked) confettiTrigger += 1
                                            } else {
                                                Toast.makeText(context, "Need ${kit.costCoins} StepCoins!", Toast.LENGTH_SHORT).show()
                                            }
                                            isPurchasing = false
                                        }
                                    }
                                )
                            }
                        }
                    }

                    item {
                        StudioOptionSection(title = "Kit Colorway") {
                            ClubColorPalette.entries.forEach { pal ->
                                val unlocked = pal.id in clubState.unlockedPalettes
                                val selected = clubState.paletteId == pal.id
                                CosmeticChoiceChip(
                                    label = pal.label,
                                    costCoins = pal.costCoins,
                                    unlocked = unlocked,
                                    selected = selected,
                                    swatchColor = pal.primaryColor,
                                    onClick = {
                                        if (isPurchasing) return@CosmeticChoiceChip
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        isPurchasing = true
                                        scope.launch {
                                            val ok = onSelectPalette(pal, if (unlocked) 0 else pal.costCoins)
                                            if (ok) {
                                                pulsePreview()
                                                if (!unlocked) confettiTrigger += 1
                                            } else {
                                                Toast.makeText(context, "Need ${pal.costCoins} StepCoins!", Toast.LENGTH_SHORT).show()
                                            }
                                            isPurchasing = false
                                        }
                                    }
                                )
                            }
                        }
                    }

                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { showEditIdentityDialog = true },
                            shape = RoundedCornerShape(18.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AppSpacing.GutterLg),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Squad Number & Club Name",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Shirt #${clubState.kitNumber} · ${clubState.clubName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = FullRoundedShape,
                                    color = Primary95
                                ) {
                                    Text(
                                        text = "Customize",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Primary10,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                else -> {
                    // CLUB TROPHY ROOM
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "${clubState.clubName} Trophy Room",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                            if (unlockedCupTrophies.isEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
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
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = Secondary,
                                            modifier = Modifier.size(34.dp)
                                        )
                                        Text(
                                            text = "Your Trophy Room is Ready",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OnSurface
                                        )
                                        Text(
                                            text = "Win Road to the Final or upgrade to the 90,000-Seat Iconic Arena to place permanent silverware here & in your Profile!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurfaceVariant,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                unlockedCupTrophies.forEach { cup ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(18.dp),
                                        color = Color(0xFFFFF8E8),
                                        border = BorderStroke(1.dp, SecondaryContainer)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(14.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(
                                                            listOf(Color(0xFFB57614), Color(0xFFF4CA64))
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.EmojiEvents,
                                                    contentDescription = null,
                                                    tint = Color(0xFF2E1500),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = cup.cupName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = OnSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Season ${cup.seasonNumber} · ${cup.finalVenue}",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OnSurfaceVariant,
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
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }

        CelebrationConfettiOverlay(triggerKey = confettiTrigger)
    }

    if (showEditIdentityDialog) {
        EditClubIdentityDialog(
            clubState = clubState,
            onSave = { name, tag, stadium, num ->
                onUpdateIdentity(name, tag, stadium, num)
                showEditIdentityDialog = false
            },
            onDismiss = { showEditIdentityDialog = false }
        )
    }
}

@Composable
private fun MiniPerkPill(text: String, bg: Color, fg: Color) {
    Surface(shape = FullRoundedShape, color = bg) {
        Text(
            text = text,
            style = MonoSmall,
            color = fg,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun StudioOptionSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = OnSurface
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun CosmeticChoiceChip(
    label: String,
    costCoins: Int,
    unlocked: Boolean,
    selected: Boolean,
    swatchColor: Color? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = when {
            selected -> Primary95
            unlocked -> SurfaceContainerLowest
            else -> SurfaceContainerLow
        },
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) Primary else OutlineVariant
        )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (swatchColor != null) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(swatchColor)
                        .border(1.dp, OutlineVariant, CircleShape)
                )
            }
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (selected) Primary10 else OnSurface
                )
                Text(
                    text = when {
                        selected -> "Equipped"
                        unlocked -> "Owned"
                        else -> "$costCoins Coins"
                    },
                    style = MonoSmall,
                    color = if (selected) Primary else if (unlocked) Tertiary else Secondary10
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = Primary,
                    modifier = Modifier.size(16.dp)
                )
            } else if (!unlocked) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = OnSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun EditClubIdentityDialog(
    clubState: MyClubState,
    onSave: (clubName: String, clubTag: String, stadiumName: String, kitNumber: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var clubName by remember { mutableStateOf(clubState.clubName) }
    var clubTag by remember { mutableStateOf(clubState.clubTag) }
    var stadiumName by remember { mutableStateOf(clubState.stadiumName) }
    var kitNumText by remember { mutableStateOf(clubState.kitNumber.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceContainerLowest,
        shape = RoundedCornerShape(24.dp),
        title = {
            Text(
                text = "Club Identity",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = clubName,
                    onValueChange = { clubName = it.take(24) },
                    label = { Text("Club Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = OutlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = clubTag,
                        onValueChange = { clubTag = it.uppercase().filter { ch -> ch.isLetterOrDigit() }.take(3) },
                        label = { Text("3-Letter Tag") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = kitNumText,
                        onValueChange = { kitNumText = it.filter { ch -> ch.isDigit() }.take(2) },
                        label = { Text("Shirt #") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = stadiumName,
                    onValueChange = { stadiumName = it.take(28) },
                    label = { Text("Stadium Name") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = OutlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val num = kitNumText.toIntOrNull()?.coerceIn(1, 99) ?: clubState.kitNumber
                    onSave(clubName, clubTag, stadiumName, num)
                },
                shape = FullRoundedShape,
                colors = ButtonDefaults.buttonColors(containerColor = Primary, contentColor = Color.White)
            ) {
                Text("Save", style = MaterialTheme.typography.labelLarge)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", style = MaterialTheme.typography.labelLarge, color = OnSurfaceVariant)
            }
        }
    )
}

/**
 * Welcoming VIP entrance animation played when entering Build Your Own Club / Stadium from StepHub.
 */
@Composable
fun ClubBuilderEntranceOverlay(
    clubState: MyClubState,
    onRevealClub: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val curtainAlpha = remember { Animatable(0f) }
    val crestScale = remember { Animatable(0.50f) }
    val contentAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(Unit) {
        curtainAlpha.animateTo(1f, tween(210, easing = FastOutSlowInEasing))
        val fadeJob = launch { contentAlpha.animateTo(1f, tween(170)) }
        crestScale.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
        fadeJob.join()
        onRevealClub()
        delay(240L)
        val scaleOut = launch { exitScale.animateTo(1.06f, tween(250, easing = FastOutSlowInEasing)) }
        exitAlpha.animateTo(0f, tween(250, easing = FastOutSlowInEasing))
        scaleOut.join()
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = curtainAlpha.value * exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0A2416),
                        Color(0xFF0F3D24),
                        Color(0xFF152744),
                        Color(0xFF3E2605)
                    )
                )
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal = AppSpacing.PageMargin)
                .graphicsLayer { alpha = contentAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(168.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val glowAlpha = contentAlpha.value * 0.55f
                    if (glowAlpha > 0.01f) {
                        val r = 82.dp.toPx() * crestScale.value
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFF4CA64).copy(alpha = glowAlpha),
                                    Color(0xFF10C96F).copy(alpha = glowAlpha * 0.35f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = r
                            ),
                            radius = r,
                            center = center
                        )
                        drawCircle(
                            color = Color(0xFFFCE39D).copy(alpha = glowAlpha * 0.7f),
                            radius = 66.dp.toPx() * crestScale.value,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }
                CustomClubCrestCanvas(
                    shape = clubState.crestShape,
                    pattern = clubState.crestPattern,
                    emblem = clubState.crestEmblem,
                    palette = clubState.palette,
                    size = 96.dp,
                    modifier = Modifier.graphicsLayer {
                        scaleX = crestScale.value
                        scaleY = crestScale.value
                    }
                )
            }

            Surface(
                shape = FullRoundedShape,
                color = Color(0xFFF4CA64).copy(alpha = 0.22f),
                border = BorderStroke(1.dp, Color(0xFFF4CA64))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFCE39D),
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "MY CLUB & STADIUM",
                        style = MonoSmall,
                        color = Color(0xFFFCE39D)
                    )
                }
            }

            Text(
                text = clubState.clubName,
                style = DisplayLgMobile,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Text(
                text = "${clubState.stadiumName} • ${clubState.stadiumTier.title}",
                style = MaterialTheme.typography.bodyMedium,
                color = OnPrimaryContainer,
                textAlign = TextAlign.Center
            )
        }
    }
}
