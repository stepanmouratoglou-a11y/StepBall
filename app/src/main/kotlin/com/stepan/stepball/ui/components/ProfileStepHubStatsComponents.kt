package com.stepan.stepball.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.model.ModeStat
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCrownDivision
import com.stepan.stepball.model.StepCrownsState
import com.stepan.stepball.ui.screens.stepHubGameModes
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import java.text.NumberFormat
import java.util.Locale

/**
 * Shared StepHub Ranked Status card for both [ProfileScreen] and [FriendProfileScreen].
 * Displays Division rank, Global Rank position, Season StepCrowns, All-Time StepCrowns,
 * and next-division progression.
 */
@Composable
fun ProfileStepHubRankCard(
    crownsState: StepCrownsState,
    globalRank: Int? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val division = crownsState.division
    val nextDiv = division.nextDivision
    val isLegendary = division == StepCrownDivision.LEGENDARY
    val formattedCrowns = remember(crownsState.crowns) {
        NumberFormat.getNumberInstance(Locale.US).format(crownsState.crowns)
    }
    val formattedAllTime = remember(crownsState.allTimeCrowns, crownsState.crowns) {
        NumberFormat.getNumberInstance(Locale.US).format(maxOf(crownsState.allTimeCrowns, crownsState.crowns))
    }
    val crownsToNext = nextDiv?.let { (it.minCrowns - crownsState.crowns).coerceAtLeast(0) } ?: 0
    val progress = remember(crownsState.crowns, division) {
        if (nextDiv == null) {
            1f
        } else {
            val span = (nextDiv.minCrowns - division.minCrowns).coerceAtLeast(1)
            ((crownsState.crowns - division.minCrowns).toFloat() / span.toFloat()).coerceIn(0.05f, 1f)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "StepHub rank",
                style = MaterialTheme.typography.headlineMedium,
                color = OnSurface
            )
            if (globalRank != null && globalRank > 0) {
                Surface(
                    shape = FullRoundedShape,
                    color = division.badgeBg,
                    border = BorderStroke(1.dp, division.primaryColor.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Leaderboard,
                            contentDescription = null,
                            tint = division.primaryColor,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "#$globalRank Global",
                            style = MonoSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = division.badgeFg
                        )
                    }
                }
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
            shape = RoundedCornerShape(22.dp),
            color = Color.Transparent,
            border = BorderStroke(
                width = if (isLegendary) 1.6.dp else 1.1.dp,
                color = division.primaryColor.copy(alpha = 0.50f)
            ),
            shadowElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = if (isLegendary) {
                                listOf(Color(0xFF3E0511), Color(0xFF6B0B1E), Color(0xFF472706))
                            } else {
                                listOf(Color.White, Color(0xFFFFFDF9), division.badgeBg.copy(alpha = 0.65f))
                            }
                        )
                    )
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        // Division Shield Emblem
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(division.primaryColor, division.secondaryColor)
                                    )
                                )
                                .border(1.5.dp, Color.White.copy(alpha = 0.65f), RoundedCornerShape(15.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isLegendary) Icons.Rounded.WorkspacePremium else Icons.Rounded.Shield,
                                contentDescription = division.title,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = division.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isLegendary) Color(0xFFFFF4D2) else OnSurface
                            )
                            Text(
                                text = if (isLegendary && crownsState.legendaryLocked) {
                                    "Season Floor Protected"
                                } else if (nextDiv != null) {
                                    "$crownsToNext StepCrowns to ${nextDiv.title}"
                                } else {
                                    "Top Ranked Division"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isLegendary) Color(0xFFF4CA64) else OnSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (onClick != null) {
                        Surface(
                            shape = CircleShape,
                            color = if (isLegendary) Color.White.copy(alpha = 0.14f) else SurfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                if (isLegendary) Color.White.copy(alpha = 0.25f) else OutlineVariant
                            ),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.ChevronRight,
                                    contentDescription = "Open StepHub Leaderboard",
                                    tint = if (isLegendary) Color.White else OnSurface,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                // Division progress bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(FullRoundedShape)
                        .background(
                            if (isLegendary) Color.White.copy(alpha = 0.18f) else Color(0xFFE7E2DC)
                        )
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress)
                            .fillMaxHeight()
                            .clip(FullRoundedShape)
                            .background(
                                Brush.horizontalGradient(
                                    listOf(division.primaryColor, division.secondaryColor)
                                )
                            )
                    )
                }

                // StepCrowns Metrics Strip (Season Crowns | All-Time Crowns | Peak / Streak)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StepCrownMetricPill(
                        label = "StepCrowns",
                        value = formattedCrowns,
                        icon = Icons.Rounded.EmojiEvents,
                        tint = if (isLegendary) Color(0xFFF4CA64) else Secondary,
                        darkSurface = isLegendary,
                        modifier = Modifier.weight(1f)
                    )
                    StepCrownMetricPill(
                        label = "All-Time",
                        value = formattedAllTime,
                        icon = Icons.Rounded.WorkspacePremium,
                        tint = if (isLegendary) Color(0xFFFDE68A) else division.primaryColor,
                        darkSurface = isLegendary,
                        modifier = Modifier.weight(1f)
                    )
                    StepCrownMetricPill(
                        label = if (crownsState.winStreak >= 2) "Win Streak" else "Season Peak",
                        value = if (crownsState.winStreak >= 2) "${crownsState.winStreak}W" else "${crownsState.seasonPeakCrowns}",
                        icon = Icons.Rounded.LocalFireDepartment,
                        tint = if (isLegendary) Color(0xFFFDA4AF) else Primary,
                        darkSurface = isLegendary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun StepCrownMetricPill(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    darkSurface: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (darkSurface) Color.White.copy(alpha = 0.10f) else Color.White.copy(alpha = 0.90f),
        border = BorderStroke(
            1.dp,
            if (darkSurface) Color.White.copy(alpha = 0.16f) else Color(0xFFE7DFD5)
        ),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (darkSurface) Color.White.copy(alpha = 0.72f) else OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.ExtraBold,
                color = if (darkSurface) Color.White else OnSurface,
                maxLines = 1
            )
        }
    }
}

/**
 * Compact clickable StepHub Games Stats entry card for both [ProfileScreen] and
 * [FriendProfileScreen] — styled with StepHub's luxury champagne-crimson-gold aesthetic
 * and colored arena swatches, opening the dedicated custom-themed [StepHubStatsScreen].
 */
@Composable
fun ProfileStepHubGamesStatsEntryCard(
    stepHubModeStats: List<ModeStat>,
    stepCardState: StepCardCollectionState = StepCardCollectionState(),
    totalTrophiesWon: Int = 0,
    crownsGamesPlayed: Int = 0,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val playedModes = remember(stepHubModeStats) {
        stepHubModeStats
            .filter { it.roundsPlayed > 0 }
            .sortedByDescending { it.roundsPlayed }
    }
    val totalStepHubRounds = remember(playedModes, crownsGamesPlayed) {
        maxOf(playedModes.sumOf { it.roundsPlayed }, crownsGamesPlayed)
    }
    val avgStepHubAccuracy = remember(playedModes) {
        val totalR = playedModes.sumOf { it.roundsPlayed }
        if (totalR <= 0) 0
        else (playedModes.sumOf { it.accuracyPercent * it.roundsPlayed } / totalR).coerceIn(0, 100)
    }

    // Grab color swatches from the player's top played (or featured) StepHub modes
    val modePaletteLookup = remember {
        stepHubGameModes.associate { it.id to it.gradientColors }
    }
    val previewSwatches = remember(playedModes) {
        val ids = if (playedModes.isNotEmpty()) {
            playedModes.take(5).map { it.id }
        } else {
            listOf("road_to_final", "step_shootout", "step_var", "step_manager", "step_radar")
        }
        ids.mapNotNull { modePaletteLookup[it] }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = Color.Transparent,
        border = BorderStroke(1.3.dp, Color(0xFFE5C484)),
        shadowElevation = 3.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF470815),
                            Color(0xFF7B0E24),
                            Color(0xFF0A4D2A),
                            Color(0xFF734B0D)
                        )
                    )
                )
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFB57614), Color(0xFFF4CA64))
                                )
                            )
                            .border(1.dp, Color(0xFFFFF3C4), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "StepHub stats",
                            tint = Color(0xFF3E2200),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "StepHub Arena Stats",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (playedModes.isEmpty()) {
                                "Explore all ${stepHubModeStats.size.coerceAtLeast(12)} themed StepHub arenas"
                            } else {
                                "${playedModes.size} of ${stepHubModeStats.size.coerceAtLeast(12)} arenas played • $avgStepHubAccuracy% avg"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFFCE39D),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.dp))

                Surface(
                    modifier = Modifier.size(38.dp),
                    shape = CircleShape,
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color(0xFFF4CA64).copy(alpha = 0.7f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = "Open StepHub Stats",
                            tint = Color(0xFFFFF3C4),
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            // Compact Frosted Summary Pills + Arena Color Swatch Preview
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EntryCompactPill("$totalStepHubRounds Matches")
                    EntryCompactPill("$totalTrophiesWon Trophies")
                    EntryCompactPill("${stepCardState.uniqueOwnedCount} Cards")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    previewSwatches.forEach { grad ->
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(grad))
                                .border(1.dp, Color.White.copy(alpha = 0.75f), CircleShape)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryCompactPill(text: String) {
    Surface(
        shape = FullRoundedShape,
        color = Color.Black.copy(alpha = 0.26f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
    ) {
        Text(
            text = text,
            style = MonoSmall.copy(fontSize = 10.sp),
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
