package com.stepan.stepball.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.stepan.stepball.model.StepCrownDivision
import com.stepan.stepball.model.StepCrownLeaderboardEntry
import com.stepan.stepball.model.StepCrownSeasonClock
import com.stepan.stepball.model.StepCrownsState
import com.stepan.stepball.ui.components.PlayerAvatar
import com.stepan.stepball.ui.components.RoadToFinalVipBackground
import com.stepan.stepball.ui.theme.AppSpacing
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
import java.text.NumberFormat
import java.util.Locale

@Composable
fun StepHubLeaderboardScreen(
    crownsState: StepCrownsState,
    leaderboardEntries: List<StepCrownLeaderboardEntry>,
    friendUids: Set<String>,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableIntStateOf(0) } // 0 = Global VIP, 1 = Friends
    val division = crownsState.division
    val nextDivision = crownsState.nextDivision
    val seasonLabel = remember { StepCrownSeasonClock.currentSeasonDisplayName() }
    val seasonCountdown = remember { StepCrownSeasonClock.countdownLabel() }
    val surgeAvailable = remember(crownsState.dailyFirstWinDate) { crownsState.isDailyFirstWinAvailable() }
    val shieldAvailable = remember(crownsState.dailyShieldDate) { crownsState.isDailyShieldAvailable() }

    val animatedProgress by animateFloatAsState(
        targetValue = crownsState.divisionProgressFraction.coerceAtLeast(0.05f),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "crowns_division_progress"
    )

    val displayedEntries = remember(leaderboardEntries, friendUids, activeFilter) {
        if (activeFilter == 0) {
            leaderboardEntries
        } else {
            leaderboardEntries.filter { it.isCurrentUser || it.uid in friendUids }
        }
    }

    val myGlobalRank = remember(leaderboardEntries) {
        val idx = leaderboardEntries.indexOfFirst { it.isCurrentUser }
        if (idx >= 0) idx + 1 else null
    }

    val formattedCrowns = remember(crownsState.crowns) {
        NumberFormat.getNumberInstance(Locale.US).format(crownsState.crowns)
    }

    Box(modifier = modifier.fillMaxSize()) {
        RoadToFinalVipBackground(modifier = Modifier.fillMaxSize())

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
                                contentDescription = "Back to StepHub",
                                tint = OnSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 8.dp)
                    ) {
                        Text(
                            text = "StepHub Leaderboard",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnSurface,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = seasonLabel,
                                style = MonoSmall,
                                color = Primary,
                                maxLines = 1,
                                softWrap = false
                            )
                            Text(
                                text = "•",
                                style = MonoSmall,
                                color = OnSurfaceVariant
                            )
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = Color(0xFFB57614),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = seasonCountdown,
                                style = MonoSmall,
                                color = Secondary10,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Spacer(modifier = Modifier.size(40.dp))
                }
            }

            // 2. Hero Division & Daily Boosts Card
            item {
                val cardShape = RoundedCornerShape(24.dp)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(12.dp, cardShape, ambientColor = division.primaryColor.copy(alpha = 0.45f))
                        .clip(cardShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    division.primaryColor,
                                    division.primaryColor.copy(alpha = 0.85f),
                                    division.secondaryColor
                                )
                            )
                        )
                        .border(1.4.dp, Color.White.copy(alpha = 0.45f), cardShape)
                        .padding(AppSpacing.GutterLg)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                                        .size(50.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.28f))
                                        .border(1.5.dp, Color(0xFFFCE39D), CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = Color(0xFFFCE39D),
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = division.title.uppercase(),
                                        style = DisplayLgMobile,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = buildString {
                                            append("$formattedCrowns StepCrowns")
                                            if (myGlobalRank != null) append(" • Rank #$myGlobalRank")
                                        },
                                        style = MonoSmall,
                                        color = Color(0xFFFFF4D8),
                                        maxLines = 1
                                    )
                                }
                            }

                            if (crownsState.legendaryLocked) {
                                Surface(
                                    shape = FullRoundedShape,
                                    color = Color(0xFFF4CA64)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = Color(0xFF2B1800), modifier = Modifier.size(13.dp))
                                        Text(
                                            text = "LOCKED",
                                            style = MonoSmall,
                                            color = Color(0xFF2B1800),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }

                        // Progress to Next Division
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(9.dp)
                                    .clip(FullRoundedShape)
                                    .background(Color.Black.copy(alpha = 0.28f))
                                    .padding(1.5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animatedProgress)
                                        .fillMaxHeight()
                                        .clip(FullRoundedShape)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFF10C96F), Color(0xFFF4CA64), Color.White)
                                            )
                                        )
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (crownsState.legendaryLocked) {
                                        "Relegation Immune until end of month!"
                                    } else {
                                        "Division ${division.rankIndex + 1} / 12"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                                Text(
                                    text = if (nextDivision != null) {
                                        "${crownsState.crownsToNextDivision} to ${nextDivision.title}"
                                    } else {
                                        "Top Division Reached!"
                                    },
                                    style = MonoSmall,
                                    color = Color(0xFFFCE39D)
                                )
                            }
                        }

                        // Daily Motivation Boosts Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DailyBoostPill(
                                icon = Icons.Rounded.Bolt,
                                title = "First-Win +25",
                                status = if (surgeAvailable) "READY" else "Done ✓",
                                active = surgeAvailable,
                                modifier = Modifier.weight(1f)
                            )
                            DailyBoostPill(
                                icon = Icons.Rounded.Shield,
                                title = "Daily Shield",
                                status = if (shieldAvailable) "ACTIVE" else "Used ✓",
                                active = shieldAvailable,
                                modifier = Modifier.weight(1f)
                            )
                            DailyBoostPill(
                                icon = Icons.Rounded.LocalFireDepartment,
                                title = "Streak",
                                status = if (crownsState.winStreak >= 3) "${crownsState.winStreak} (+10!)" else "${crownsState.winStreak} W",
                                active = crownsState.winStreak >= 3,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 3. Scoring Rules Strip
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = Color(0xFFC68A1E), modifier = Modifier.size(18.dp))
                        Text(
                            text = "Earn +25 to +75 StepCrowns per StepHub game. Each wrong answer costs -10 Crowns. Reach Legendary (${NumberFormat.getNumberInstance(Locale.US).format(StepCrownDivision.LEGENDARY.minCrowns)}) for no-relegation protection all month!",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }
            }

            // 4. Division Ladder Strip (Bronze I -> Legendary)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StepCrownDivision.entries.forEach { div ->
                        val isCurrent = div == division
                        val unlocked = crownsState.crowns >= div.minCrowns || (div == StepCrownDivision.LEGENDARY && crownsState.legendaryLocked)
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isCurrent) div.primaryColor else if (unlocked) div.badgeBg else SurfaceContainerLowest,
                            border = BorderStroke(
                                width = if (isCurrent) 2.dp else 1.dp,
                                color = if (isCurrent) Color(0xFFF4CA64) else OutlineVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    if (div.isRelegationProtected) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shield,
                                            contentDescription = null,
                                            tint = if (isCurrent) Color(0xFFFCE39D) else div.primaryColor,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                    Text(
                                        text = div.title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isCurrent) Color.White else if (unlocked) div.badgeFg else OnSurfaceVariant,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Text(
                                    text = "${div.minCrowns}+ 👑",
                                    style = MonoSmall,
                                    color = if (isCurrent) Color(0xFFFCE39D) else OnSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // 5. Global vs Friends Switcher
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
                        listOf("Global (${leaderboardEntries.size})", "Friends").forEachIndexed { idx, label ->
                            val selected = activeFilter == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(FullRoundedShape)
                                    .background(if (selected) Primary else Color.Transparent)
                                    .clickable { activeFilter = idx }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else OnSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }
            }

            // 6. Ranked Leaderboard Rows
            if (displayedEntries.isEmpty()) {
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
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Color(0xFFC68A1E), modifier = Modifier.size(36.dp))
                            Text(
                                text = "Claim the #1 Spot!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                            Text(
                                text = "Play any StepHub game to earn StepCrowns and appear on this month's StepHub Leaderboard.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                itemsIndexed(displayedEntries, key = { _, item -> item.uid }) { index, entry ->
                    val rank = index + 1
                    val div = entry.division
                    val isTop3 = rank <= 3
                    val rowBg = when {
                        entry.isCurrentUser -> Color(0xFFFFF5DE)
                        rank == 1 -> Color(0xFFFFFBF0)
                        else -> SurfaceContainerLowest
                    }
                    val rowBorder = when {
                        entry.isCurrentUser -> Color(0xFFC68A1E)
                        rank == 1 -> Color(0xFFF4CA64)
                        else -> OutlineVariant
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = rowBg,
                        border = BorderStroke(if (entry.isCurrentUser || rank == 1) 1.5.dp else 1.dp, rowBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Rank Badge
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when (rank) {
                                            1 -> Color(0xFFF4CA64)
                                            2 -> Color(0xFFCBD5E1)
                                            3 -> Color(0xFFD99A6C)
                                            else -> SurfaceContainerLow
                                        }
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "#$rank",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (isTop3) Color(0xFF1F1B1A) else OnSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }

                            PlayerAvatar(
                                uid = entry.uid,
                                photoData = entry.profilePhotoData,
                                initials = entry.initials,
                                backgroundColor = div.badgeBg,
                                contentColor = div.badgeFg,
                                size = 38.dp
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (entry.isCurrentUser) "${entry.displayName} (You)" else entry.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = OnSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    if (entry.legendaryLocked) {
                                        Icon(Icons.Rounded.Shield, contentDescription = "Legendary Protected", tint = Color(0xFFC68A1E), modifier = Modifier.size(14.dp))
                                    }
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(shape = FullRoundedShape, color = div.badgeBg) {
                                        Text(
                                            text = div.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = div.badgeFg,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                        )
                                    }
                                    if (entry.winStreak >= 2) {
                                        Text(
                                            text = "🔥${entry.winStreak}",
                                            style = MonoSmall,
                                            color = Color(0xFFEA580C),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = NumberFormat.getNumberInstance(Locale.US).format(entry.crowns),
                                    style = MonoMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Primary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = "Crowns",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun DailyBoostPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    status: String,
    active: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (active) Color.White.copy(alpha = 0.22f) else Color.Black.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, if (active) Color(0xFFFCE39D) else Color.White.copy(alpha = 0.16f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (active) Color(0xFFFCE39D) else Color.White.copy(alpha = 0.65f),
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = status,
                style = MonoSmall,
                color = if (active) Color(0xFFA5F4B6) else Color.White.copy(alpha = 0.7f),
                maxLines = 1,
                softWrap = false
            )
        }
    }
}
