package com.stepan.stepball.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.data.CupTrophy
import com.stepan.stepball.model.ModeStat
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCrownDivision
import com.stepan.stepball.model.StepCrownsState
import com.stepan.stepball.model.StepHubTrophyRules
import com.stepan.stepball.model.StepHubTrophyState
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import java.text.NumberFormat
import java.util.Locale

private data class StepHubModeVisualMeta(
    val id: String,
    val title: String,
    val tagLabel: String,
    val gradientColors: List<Color>,
    val accentTint: Color
)

private val stepHubVisualById: Map<String, StepHubModeVisualMeta> by lazy {
    stepHubGameModes.associate { mode ->
        mode.id to StepHubModeVisualMeta(
            id = mode.id,
            title = mode.title,
            tagLabel = mode.arenaBadge,
            gradientColors = mode.gradientColors,
            accentTint = mode.accentTint
        )
    }
}

/**
 * Dedicated StepHub Games Stats screen opened from the compact StepHub Stats card on
 * [ProfileScreen] or [FriendProfileScreen]. Every StepHub game card is custom-themed using its
 * exact display gradient and accent color from StepHub.
 */
@Composable
fun StepHubStatsScreen(
    playerName: String,
    stepHubModeStats: List<ModeStat>,
    crownsState: StepCrownsState,
    trophyState: StepHubTrophyState,
    cupTrophies: List<CupTrophy> = emptyList(),
    stepCardState: StepCardCollectionState = StepCardCollectionState(),
    globalRank: Int? = null,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val unifiedTrophies = remember(trophyState, cupTrophies) {
        StepHubTrophyRules.mergeLegacyCupTrophies(
            base = trophyState,
            legacyCupIdsAndSeasons = cupTrophies.map { Triple(it.id, it.cupName, it.earnedAtMs) }
        )
    }

    val playedModes = remember(stepHubModeStats) {
        stepHubModeStats
            .filter { it.roundsPlayed > 0 }
            .sortedByDescending { it.roundsPlayed }
    }
    val unplayedModes = remember(stepHubModeStats) {
        stepHubModeStats.filter { it.roundsPlayed == 0 }
    }

    val totalRounds = remember(playedModes, crownsState.gamesPlayed) {
        maxOf(playedModes.sumOf { it.roundsPlayed }, crownsState.gamesPlayed)
    }
    val avgAccuracy = remember(playedModes) {
        val sumR = playedModes.sumOf { it.roundsPlayed }
        if (sumR <= 0) 0 else (playedModes.sumOf { it.accuracyPercent * it.roundsPlayed } / sumR).coerceIn(0, 100)
    }
    val strongestMode = remember(playedModes) {
        playedModes.maxByOrNull { it.accuracyPercent * 100 + it.roundsPlayed }
    }

    val formattedCrowns = remember(crownsState.crowns) {
        NumberFormat.getNumberInstance(Locale.US).format(crownsState.crowns)
    }
    val formattedAllTime = remember(crownsState.allTimeCrowns, crownsState.crowns) {
        NumberFormat.getNumberInstance(Locale.US).format(maxOf(crownsState.allTimeCrowns, crownsState.crowns))
    }

    fun highlightBadgeFor(modeId: String): String? = when (modeId) {
        "road_to_final" -> {
            val cups = unifiedTrophies.earned[StepHubTrophyType.CHAMPIONS_CUP.id]?.count ?: 0
            if (cups > 0) "$cups ${if (cups == 1) "Cup" else "Cups"} Won" else "Knockout Cup"
        }
        "step_shootout" -> when {
            stepCardState.shootoutWins > 0 || stepCardState.shootoutTopBins > 0 ->
                "${stepCardState.shootoutWins}W • ${stepCardState.shootoutTopBins} Top Bins"
            else -> "12-Target Penalties"
        }
        "step_var" -> {
            val whistles = unifiedTrophies.earned[StepHubTrophyType.GOLDEN_WHISTLE.id]?.count ?: 0
            if (whistles > 0) "$whistles Golden ${if (whistles == 1) "Whistle" else "Whistles"}" else "Live 2D VAR"
        }
        "step_manager" -> {
            val cups = unifiedTrophies.earned[StepHubTrophyType.MANAGER_OF_THE_YEAR.id]?.count ?: 0
            if (cups > 0) "$cups Manager ${if (cups == 1) "Cup" else "Cups"}" else "90' Tactical Sim"
        }
        "step_radar" -> when {
            stepCardState.radarWins > 0 -> "${stepCardState.radarWins} Locked • ${stepCardState.radarDailyStreak}d Streak"
            else -> "5-Column Deduction"
        }
        "step_treble" -> {
            val trebles = unifiedTrophies.earned[StepHubTrophyType.CONTINENTAL_TREBLE.id]?.count ?: 0
            val shields = unifiedTrophies.earned[StepHubTrophyType.LEAGUE_SHIELD.id]?.count ?: 0
            if (trebles > 0 || shields > 0) "$trebles Trebles • $shields Shields" else "3-Leg Survival"
        }
        "step_gauntlet" -> {
            val crowns = unifiedTrophies.earned[StepHubTrophyType.LEGENDS_GAUNTLET.id]?.count ?: 0
            if (crowns > 0) "$crowns Legends ${if (crowns == 1) "Crown" else "Crowns"}" else "10 Eras Ladder"
        }
        "step_auction" -> {
            val cups = unifiedTrophies.earned[StepHubTrophyType.DIRECTOR_OF_FOOTBALL.id]?.count ?: 0
            if (cups > 0) "$cups Director ${if (cups == 1) "Cup" else "Cups"}" else "€150M Transfer Room"
        }
        "step_clash" -> if (stepCardState.clashWins > 0) "${stepCardState.clashWins} Clash Wins" else "5-Round Card Duel"
        "step_draft" -> if (stepCardState.draftBestScore > 0) "Best ${stepCardState.draftBestScore} • ${stepCardState.draftWins}W" else "Squad Chemistry"
        "step_higher_lower" -> if (stepCardState.higherLowerBestStreak > 0) "Best ${stepCardState.higherLowerBestStreak} Streak" else "Stat Streak"
        "step_mystery" -> if (stepCardState.mysteryBestScore > 0) "Best ${stepCardState.mysteryBestScore} pts" else "5 Hidden Cards"
        else -> null
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Warm Champagne-Gold StepHub Stats Backdrop
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawRect(
                brush = Brush.verticalGradient(
                    listOf(Color(0xFFFFF8EE), Color(0xFFFAF3E6), Color(0xFFF6EFE6))
                )
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFFD99B1E).copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(w * 0.88f, h * 0.06f),
                    radius = w * 0.78f
                ),
                radius = w * 0.78f,
                center = Offset(w * 0.88f, h * 0.06f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF950A1A).copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(w * 0.10f, h * 0.90f),
                    radius = w * 0.72f
                ),
                radius = w * 0.72f,
                center = Offset(w * 0.10f, h * 0.90f)
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(
                horizontal = AppSpacing.PageMargin,
                vertical = AppSpacing.GutterMd
            ),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBackClick),
                        shape = CircleShape,
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, Color(0xFFE5D2B1))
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

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "StepHub Stats",
                            fontFamily = OutfitFont,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnSurface
                        )
                        Text(
                            text = playerName.ifBlank { "Player" },
                            style = MaterialTheme.typography.labelSmall,
                            color = Secondary10
                        )
                    }

                    Surface(
                        shape = FullRoundedShape,
                        color = Color(0xFFFFF3D6),
                        border = BorderStroke(1.dp, Color(0xFFE6C27A))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = formattedCrowns,
                                style = MonoSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Secondary10
                            )
                        }
                    }
                }
            }

            // 2. Signature StepHub Arena Hero Summary Card
            item {
                val division = crownsState.division
                val isLegendary = division == StepCrownDivision.LEGENDARY
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(24.dp),
                            ambientColor = Color(0xFF8C0B23).copy(alpha = 0.32f)
                        )
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Color(0xFF560717),
                                    Color(0xFF8C0B23),
                                    Color(0xFF0A4F2B),
                                    Color(0xFF8A5A10)
                                )
                            )
                        )
                        .border(1.5.dp, Color(0xFFF4CA64).copy(alpha = 0.65f), RoundedCornerShape(24.dp))
                ) {
                    // Subtle diagonal stadium light beams
                    Canvas(modifier = Modifier.matchParentSize()) {
                        rotate(degrees = 24f, pivot = Offset(size.width * 0.2f, 0f)) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    listOf(Color.White.copy(alpha = 0.11f), Color.Transparent)
                                ),
                                topLeft = Offset(size.width * 0.12f, -40f),
                                size = androidx.compose.ui.geometry.Size(size.width * 0.28f, size.height * 1.4f)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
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
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(13.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(division.primaryColor, division.secondaryColor)
                                            )
                                        )
                                        .border(1.5.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(13.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isLegendary) Icons.Rounded.WorkspacePremium else Icons.Rounded.Shield,
                                        contentDescription = division.title,
                                        tint = Color.White,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = division.title,
                                        fontFamily = OutfitFont,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "$formattedCrowns Crowns • $formattedAllTime All-Time",
                                        style = MonoSmall,
                                        color = Color(0xFFFCE39D)
                                    )
                                }
                            }

                            if (globalRank != null && globalRank > 0) {
                                Surface(
                                    shape = FullRoundedShape,
                                    color = Color.White.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, Color(0xFFF4CA64).copy(alpha = 0.7f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Leaderboard,
                                            contentDescription = null,
                                            tint = Color(0xFFF4CA64),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "#$globalRank",
                                            style = MonoSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        // 4 Frosted Glass KPI Tiles
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StepHubHeroMetricTile("Matches", "$totalRounds", Modifier.weight(1f))
                            StepHubHeroMetricTile(
                                "Accuracy",
                                if (playedModes.isNotEmpty()) "$avgAccuracy%" else "—",
                                Modifier.weight(1f)
                            )
                            StepHubHeroMetricTile("Trophies", "${unifiedTrophies.totalTrophiesWon}", Modifier.weight(1f))
                            StepHubHeroMetricTile("Cards", "${stepCardState.uniqueOwnedCount}", Modifier.weight(1f))
                        }

                        if (strongestMode != null) {
                            Surface(
                                shape = FullRoundedShape,
                                color = Color.White.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFFF4CA64),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Best Arena: ${strongestMode.title} (${strongestMode.accuracyPercent}%)",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Played StepHub Modes — Each Custom-Colored to Match Its StepHub Card!
            if (playedModes.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Active Arenas (${playedModes.size})",
                            fontFamily = OutfitFont,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnSurface
                        )
                        Text(
                            text = "Sorted by matches",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                    }
                }

                items(playedModes, key = { it.id }) { stat ->
                    val visual = stepHubVisualById[stat.id] ?: StepHubModeVisualMeta(
                        id = stat.id,
                        title = stat.title,
                        tagLabel = "StepHub",
                        gradientColors = listOf(Color(0xFF6E071B), Color(0xFF8C0B23), Color(0xFF7A510A)),
                        accentTint = Color(0xFFF4CA64)
                    )
                    StepHubThemedStatCard(
                        stat = stat,
                        visual = visual,
                        highlightBadge = highlightBadgeFor(stat.id)
                    )
                }
            } else {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, Color(0xFFE5D2B1))
                    ) {
                        Text(
                            text = "No StepHub matches played yet. Jump into any Exclusive Arena game to light up its custom stat card here!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OnSurfaceVariant,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            // 4. Unplayed StepHub Modes — Color-Accented Preview Rows
            if (unplayedModes.isNotEmpty()) {
                item {
                    Text(
                        text = "Unplayed Arenas (${unplayedModes.size})",
                        fontFamily = OutfitFont,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                items(unplayedModes, key = { "unplayed_${it.id}" }) { stat ->
                    val visual = stepHubVisualById[stat.id] ?: StepHubModeVisualMeta(
                        id = stat.id,
                        title = stat.title,
                        tagLabel = "StepHub",
                        gradientColors = listOf(Color(0xFF6E071B), Color(0xFF8C0B23)),
                        accentTint = Color(0xFFF4CA64)
                    )
                    StepHubUnplayedArenaRow(
                        stat = stat,
                        visual = visual,
                        highlightBadge = highlightBadgeFor(stat.id)
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StepHubHeroMetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.13f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Custom-colored stat card for a played StepHub game, matching its exact StepHub display gradient
 * and accent palette!
 */
@Composable
private fun StepHubThemedStatCard(
    stat: ModeStat,
    visual: StepHubModeVisualMeta,
    highlightBadge: String?
) {
    val progress = (stat.accuracyPercent / 100f).coerceIn(0.06f, 1f)
    val primaryGlow = visual.gradientColors.getOrElse(1) { visual.gradientColors.first() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.dp,
                shape = RoundedCornerShape(22.dp),
                ambientColor = primaryGlow.copy(alpha = 0.38f),
                spotColor = primaryGlow.copy(alpha = 0.38f)
            )
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.linearGradient(colors = visual.gradientColors))
            .border(
                width = 1.3.dp,
                color = visual.accentTint.copy(alpha = 0.55f),
                shape = RoundedCornerShape(22.dp)
            )
    ) {
        // Subtle diagonal broadcast sheen matching StepHub Hero cards
        Canvas(modifier = Modifier.matchParentSize()) {
            rotate(degrees = 26f, pivot = Offset(size.width * 0.75f, 0f)) {
                drawRect(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.12f), Color.Transparent)
                    ),
                    topLeft = Offset(size.width * 0.62f, -30f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.24f, size.height * 1.4f)
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Top Row: Custom Game Icon + Title + Signature Game Highlight Pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(Color.White.copy(alpha = 0.16f))
                            .border(1.dp, visual.accentTint.copy(alpha = 0.55f), RoundedCornerShape(13.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = stat.iconRes),
                            contentDescription = stat.title,
                            tint = visual.accentTint,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = visual.title,
                            fontFamily = OutfitFont,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = visual.tagLabel.uppercase(),
                            style = MonoSmall.copy(fontSize = 10.sp),
                            color = visual.accentTint,
                            letterSpacing = 0.7.sp,
                            maxLines = 1
                        )
                    }
                }

                if (!highlightBadge.isNullOrBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = FullRoundedShape,
                        color = Color.Black.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, visual.accentTint.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = highlightBadge,
                            style = MonoSmall.copy(fontSize = 10.5.sp),
                            fontWeight = FontWeight.Bold,
                            color = visual.accentTint,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // 3-Column Frosted Metric Strip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StepHubCardMetricPill(
                    label = "Matches",
                    value = "${stat.roundsPlayed}",
                    accent = visual.accentTint,
                    modifier = Modifier.weight(1f)
                )
                StepHubCardMetricPill(
                    label = "Best Score",
                    value = "${stat.bestScore}",
                    accent = visual.accentTint,
                    modifier = Modifier.weight(1f)
                )
                StepHubCardMetricPill(
                    label = "Accuracy",
                    value = "${stat.accuracyPercent}%",
                    accent = visual.accentTint,
                    modifier = Modifier.weight(1f)
                )
            }

            // Accent-Glowing Accuracy Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(FullRoundedShape)
                    .background(Color.White.copy(alpha = 0.18f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .fillMaxHeight()
                        .clip(FullRoundedShape)
                        .background(
                            Brush.horizontalGradient(
                                listOf(visual.accentTint, Color.White)
                            )
                        )
                )
            }
        }
    }
}

@Composable
private fun StepHubCardMetricPill(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = Color.Black.copy(alpha = 0.22f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.74f),
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = accent,
                maxLines = 1
            )
        }
    }
}

/**
 * Unplayed StepHub game preview row — still color-themed with each game's exact gradient badge
 * and accent tint!
 */
@Composable
private fun StepHubUnplayedArenaRow(
    stat: ModeStat,
    visual: StepHubModeVisualMeta,
    highlightBadge: String?
) {
    val edgeColor = visual.gradientColors.getOrElse(1) { visual.gradientColors.first() }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(1.dp, edgeColor.copy(alpha = 0.26f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(11.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Brush.linearGradient(visual.gradientColors))
                        .border(1.dp, visual.accentTint.copy(alpha = 0.6f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = stat.iconRes),
                        contentDescription = visual.title,
                        tint = visual.accentTint,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = visual.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = highlightBadge ?: visual.tagLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = FullRoundedShape,
                color = edgeColor.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, edgeColor.copy(alpha = 0.22f))
            ) {
                Text(
                    text = "Not played",
                    style = MonoSmall.copy(fontSize = 10.sp),
                    color = edgeColor,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                )
            }
        }
    }
}
