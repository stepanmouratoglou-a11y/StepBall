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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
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
import com.stepan.stepball.model.StepDorCongratulation
import com.stepan.stepball.model.StepDorWinnerRecord
import com.stepan.stepball.model.StepHubTrophyRules
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.TrophyMetalTier
import com.stepan.stepball.ui.components.PlayerAvatar
import com.stepan.stepball.ui.components.RoadToFinalVipBackground
import com.stepan.stepball.ui.components.StepHubTrophyArtwork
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
    previousStepDorWinners: List<StepDorWinnerRecord> = emptyList(),
    stepDorCongratsByYear: Map<Int, List<StepDorCongratulation>> = emptyMap(),
    isAdmin: Boolean = false,
    onAdminPreviewStepDorGala: () -> Unit = {},
    onOpenStepDorWinner: (StepDorWinnerRecord) -> Unit = {},
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeFilter by remember { mutableIntStateOf(0) } // 0 = Season, 1 = Step d'Or (12-Month), 2 = Friends
    var showRulesDialog by remember { mutableStateOf(false) }
    val currentYear = remember { java.time.LocalDate.now().year }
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

    val displayedEntries = remember(leaderboardEntries, friendUids, activeFilter, currentYear) {
        when (activeFilter) {
            0 -> leaderboardEntries.sortedByDescending { it.crowns }
            1 -> leaderboardEntries.sortedWith(
                compareByDescending<StepCrownLeaderboardEntry> { it.yearlyCrownsFor(currentYear) }
                    .thenByDescending { it.crowns }
            )
            else -> leaderboardEntries
                .filter { it.isCurrentUser || it.uid in friendUids }
                .sortedByDescending { it.crowns }
        }
    }

    val stepDorCountdown = remember { StepHubTrophyRules.nextBallonDorCeremonyLabel() }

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
            // 1. Header (Back + Top-Left ? Info Button | Title)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .size(38.dp)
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
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Surface(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .clickable { showRulesDialog = true },
                            shape = CircleShape,
                            color = Color(0xFFFFF5DC),
                            border = BorderStroke(1.dp, Color(0xFFE6C27A))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                                    contentDescription = "Leaderboard & Step d'Or Rules",
                                    tint = Secondary10,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = "StepHub Leaderboard",
                            style = MaterialTheme.typography.titleMedium,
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

                    Spacer(modifier = Modifier.size(12.dp))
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

            // 4.5 Compact Annual Step d'Or Banner (details live in the top-left ? modal; no leader shown)
            item {
                val nf = remember { NumberFormat.getNumberInstance(Locale.US) }
                Surface(
                    onClick = { showRulesDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.3.dp, Color(0xFFF4CA64))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFF1F1504), Color(0xFF4A3107), Color(0xFF281905))
                                )
                            )
                            .padding(horizontal = 14.dp, vertical = 11.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StepHubTrophyArtwork(
                                type = StepHubTrophyType.BALLON_DOR,
                                metalTier = TrophyMetalTier.PRESTIGE_GOLD,
                                modifier = Modifier.size(48.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "ANNUAL STEP D'OR",
                                        style = MonoSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFFFCE39D)
                                    )
                                    Text(
                                        text = stepDorCountdown,
                                        style = MonoSmall,
                                        color = Color(0xFFF4CA64),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                                Text(
                                    text = "$currentYear Trophies: ${nf.format(crownsState.currentYearCrowns)}",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFFFEAB6),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // 5. Season vs Step d'Or (12-Month) vs Friends Switcher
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
                        listOf("Season", "Step d'Or", "Friends").forEachIndexed { idx, label ->
                            val selected = activeFilter == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(FullRoundedShape)
                                    .background(
                                        when {
                                            selected && idx == 1 -> Color(0xFFB57614)
                                            selected -> Primary
                                            else -> Color.Transparent
                                        }
                                    )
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
                                val shownCrowns = if (activeFilter == 1) entry.yearlyCrownsFor(currentYear) else entry.crowns
                                Text(
                                    text = NumberFormat.getNumberInstance(Locale.US).format(shownCrowns),
                                    style = MonoMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (activeFilter == 1) Color(0xFFB57614) else Primary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                Text(
                                    text = if (activeFilter == 1) "$currentYear" else "Crowns",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            // 7. Previous Step d'Or Winners (Hall of Fame at the bottom of the Leaderboard)
            item {
                val nf = remember { NumberFormat.getNumberInstance(Locale.US) }
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF281905))
                                    .border(1.dp, Color(0xFFF4CA64), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WorkspacePremium,
                                    contentDescription = null,
                                    tint = Color(0xFFFCE39D),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Previous Step d'Or Winners",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = OnSurface
                                )
                                Text(
                                    text = "Annual January 1st Hall of Fame",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariant
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isAdmin) {
                                Surface(
                                    onClick = onAdminPreviewStepDorGala,
                                    shape = FullRoundedShape,
                                    color = Color(0xFF281905),
                                    border = BorderStroke(1.dp, Color(0xFFF4CA64))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Shield,
                                            contentDescription = null,
                                            tint = Color(0xFFFCE39D),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = "Preview Gala",
                                            style = MonoSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFFCE39D),
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            } else if (previousStepDorWinners.isNotEmpty()) {
                                Surface(
                                    shape = FullRoundedShape,
                                    color = Color(0xFFFFF5DC),
                                    border = BorderStroke(1.dp, Color(0xFFE6C27A))
                                ) {
                                    Text(
                                        text = "${previousStepDorWinners.size} Crowned",
                                        style = MonoSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Secondary10,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (previousStepDorWinners.isEmpty()) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Transparent,
                            border = BorderStroke(1.2.dp, Color(0xFFE6C27A))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF231705), Color(0xFF3D2707), Color(0xFF1E1304))
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 16.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    StepHubTrophyArtwork(
                                        type = StepHubTrophyType.BALLON_DOR,
                                        metalTier = TrophyMetalTier.PRESTIGE_GOLD,
                                        modifier = Modifier.size(50.dp)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = "Inaugural Champion Awaits",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFFFFF4D2)
                                        )
                                        Text(
                                            text = "Every January 1st, the player with the most StepCrowns across the 12-month year is immortalized here with a global Standing Ovation.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.78f)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            previousStepDorWinners.forEach { winner ->
                                val applauseCount = stepDorCongratsByYear[winner.year].orEmpty().size
                                Surface(
                                    onClick = { onOpenStepDorWinner(winner) },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.Transparent,
                                    border = BorderStroke(1.3.dp, Color(0xFFF4CA64))
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(
                                                Brush.linearGradient(
                                                    listOf(
                                                        Color(0xFF211504),
                                                        Color(0xFF3E2807),
                                                        Color(0xFF1C1204)
                                                    )
                                                )
                                            )
                                            .padding(horizontal = 13.dp, vertical = 12.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(11.dp)
                                        ) {
                                            // Year Medallion + Mini Step d'Or Trophy
                                            Column(
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                StepHubTrophyArtwork(
                                                    type = StepHubTrophyType.BALLON_DOR,
                                                    metalTier = TrophyMetalTier.PRESTIGE_GOLD,
                                                    modifier = Modifier.size(40.dp)
                                                )
                                                Surface(
                                                    shape = FullRoundedShape,
                                                    color = Color(0xFFF4CA64)
                                                ) {
                                                    Text(
                                                        text = "${winner.year}",
                                                        style = MonoSmall,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color(0xFF261603),
                                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }

                                            PlayerAvatar(
                                                uid = winner.uid,
                                                photoData = winner.profilePhotoData,
                                                initials = winner.initials,
                                                backgroundColor = Color(0xFF5A3706),
                                                contentColor = Color(0xFFFFF4D2),
                                                size = 44.dp
                                            )

                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Text(
                                                    text = if (winner.isCurrentUser) "${winner.displayName} (You)" else winner.displayName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = buildString {
                                                        append("${nf.format(winner.yearlyCrowns)} Crowns")
                                                        if (winner.clubName.isNotBlank()) append(" • ${winner.clubName}")
                                                    },
                                                    style = MonoSmall,
                                                    color = Color(0xFFFCE39D),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "Tap to view overview & applaud",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White.copy(alpha = 0.65f),
                                                    maxLines = 1
                                                )
                                            }

                                            Surface(
                                                shape = FullRoundedShape,
                                                color = Color(0x33F4CA64),
                                                border = BorderStroke(1.dp, Color(0xFFF4CA64))
                                            ) {
                                                Text(
                                                    text = "👏 $applauseCount",
                                                    style = MonoSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFFFCE39D),
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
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
    }

    if (showRulesDialog) {
        val nf = remember { NumberFormat.getNumberInstance(Locale.US) }
        AlertDialog(
            onDismissRequest = { showRulesDialog = false },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "StepHub Leaderboard & Step d'Or",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = OnSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Annual Step d'Or (January 1st)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB57614)
                    )
                    Text(
                        text = "Awarded every January 1st to the #1 player who gathered the most trophies (StepCrowns) across all 12 months of the calendar year (Jan–Dec). The yearly Step d'Or count resets each January 1st for the next year's race.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface
                    )
                    Text(
                        text = "Monthly Ranked Divisions",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Primary
                    )
                    Text(
                        text = "Climb 12 divisions from Bronze I (0) to Legendary (${nf.format(StepCrownDivision.LEGENDARY.minCrowns)}+). Seasons reset every month with a soft head start. Reaching Legendary locks your division with relegation immunity until month-end.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface
                    )
                    Text(
                        text = "Scoring & Daily Boosts",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Tertiary
                    )
                    Text(
                        text = "• Every StepHub match awards +25 to +75 base StepCrowns.\n• Each wrong answer or mistake costs -10 StepCrowns.\n• Daily First-Win Surge (+25), Hot Streak 3+ wins (+10), and Daily Crown Shield (absorbs up to 20 lost crowns once per day).",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurface
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showRulesDialog = false }) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        )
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
