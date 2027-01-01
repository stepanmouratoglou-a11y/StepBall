package com.stepan.stepball.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.data.FriendsRepository
import com.stepan.stepball.data.PresenceRepository
import com.stepan.stepball.data.rememberProfileImageBitmap
import com.stepan.stepball.model.BannerTheme
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.FriendH2HRecord
import com.stepan.stepball.model.ModeH2HStats
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardUtility
import com.stepan.stepball.model.onlineGameModes
import com.stepan.stepball.ui.components.ClubIdentityProfileCard
import com.stepan.stepball.ui.components.PlayerAvatar
import com.stepan.stepball.ui.components.ProfileCardShowcaseSection
import com.stepan.stepball.ui.components.ProfileStepHubGamesStatsEntryCard
import com.stepan.stepball.ui.components.ProfileStepHubRankCard
import com.stepan.stepball.ui.components.ProfileTrophyCabinetSection
import com.stepan.stepball.ui.components.StreakBadge
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95

@Composable
fun FriendProfileScreen(
    friend: FriendEntry,
    friendsRepository: FriendsRepository,
    h2hRecord: FriendH2HRecord?,
    stepCardCatalog: List<StepCard> = emptyList(),
    friendStepHubRank: Int? = null,
    onBackClick: () -> Unit,
    onChallengeFriend: (FriendEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    val fullProfileState by remember(friend.id) {
        friendsRepository.observeFriendProfile(friend.id)
    }.collectAsState(initial = null)

    var selectedH2HModeId by remember { mutableStateOf<String?>(null) }
    var showFriendStepHubStats by remember { mutableStateOf(false) }

    val fullProfile = fullProfileState
    val displayName = fullProfile?.displayName ?: friend.displayName

    if (showFriendStepHubStats && fullProfile != null) {
        BackHandler(enabled = true) { showFriendStepHubStats = false }
        StepHubStatsScreen(
            playerName = displayName,
            stepHubModeStats = fullProfile.stepHubModeStats,
            crownsState = fullProfile.stepCrownsState,
            trophyState = fullProfile.trophyCabinet,
            stepCardState = fullProfile.stepCardStats,
            globalRank = friendStepHubRank,
            onBackClick = { showFriendStepHubStats = false },
            modifier = modifier
        )
        return
    }
    val username = (fullProfile?.username ?: friend.username).trim().removePrefix("@")
    val initials = fullProfile?.initials ?: friend.initials
    val photoData = fullProfile?.profilePhotoData ?: friend.profilePhotoData
    val bannerData = fullProfile?.bannerImageData
    val bannerColor = when (fullProfile?.bannerTheme ?: BannerTheme.CRIMSON) {
        BannerTheme.CRIMSON -> Primary
        BannerTheme.PITCH -> Tertiary
        BannerTheme.AMBER -> Secondary
    }
    val bannerBitmap by rememberProfileImageBitmap(path = bannerData)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // Top Navigation Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd),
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

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Friend Profile",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
                if (username.isNotBlank()) {
                    Text(
                        text = "@$username",
                        style = MonoSmall,
                        color = OnSurfaceVariant
                    )
                }
            }

            StreakBadge(streakDays = fullProfile?.streakDays ?: 0)
        }

        if (fullProfile == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary)
            }
        } else {
            val progress = if (fullProfile.xpForNextLevel > 0) {
                (fullProfile.currentXp.toFloat() / fullProfile.xpForNextLevel.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            val friendShowcaseCards = remember(fullProfile.unlockedCardIds, fullProfile.pinnedCardIds, stepCardCatalog) {
                StepCardUtility.resolveShowcaseCards(
                    unlockedIds = fullProfile.unlockedCardIds,
                    pinnedIds = fullProfile.pinnedCardIds,
                    catalog = stepCardCatalog
                )
            }
            val friendCaptain = remember(fullProfile.captainCardId, stepCardCatalog) {
                fullProfile.captainCardId?.let { id -> stepCardCatalog.find { it.id == id } }
            }

            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    start = AppSpacing.PageMargin,
                    end = AppSpacing.PageMargin,
                    top = AppSpacing.GutterSm,
                    bottom = AppSpacing.Section
                ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Section)
            ) {
                // 1. Hero Profile Card with Banner Photo & Profile Photo
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                // Banner (104dp tall to showcase custom banner image cleanly)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(104.dp)
                                        .background(bannerColor)
                                ) {
                                    bannerBitmap?.let { bmp ->
                                        Image(
                                            bitmap = bmp,
                                            contentDescription = "$displayName banner",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }

                                // Overlapping Profile Photo Avatar with live online dot (and Captain Frame if equipped)
                                val friendCaptainCard = remember(fullProfile.captainCardId, stepCardCatalog) {
                                    fullProfile.captainCardId?.let { id -> stepCardCatalog.find { it.id == id } }
                                }
                                val captainBorderColor = friendCaptainCard?.let {
                                    StepCardUtility.captainPerkFor(it).frameColors.first()
                                } ?: Color.White
                                PlayerAvatar(
                                    initials = initials,
                                    backgroundColor = bannerColor,
                                    contentColor = Color.White,
                                    uid = fullProfile.uid,
                                    photoData = photoData,
                                    size = 76.dp,
                                    borderColor = captainBorderColor,
                                    borderWidth = if (friendCaptainCard != null) 3.5.dp else 3.dp,
                                    textStyle = MaterialTheme.typography.titleLarge,
                                    showOnlineIndicator = true,
                                    isOnline = fullProfile.isOnline,
                                    modifier = Modifier.padding(start = 18.dp, top = 66.dp)
                                )

                                // Name, Title & Level Badge below banner
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(start = 106.dp, end = 18.dp, top = 112.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = displayName,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = OnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = fullProfile.playerTitle,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurfaceVariant
                                        )
                                        Row(
                                            modifier = Modifier.padding(top = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(7.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (fullProfile.isOnline) {
                                                            Color(0xFF22C55E)
                                                        } else {
                                                            OnSurfaceVariant.copy(alpha = 0.45f)
                                                        }
                                                    )
                                            )
                                            Text(
                                                text = PresenceRepository.formatPresenceLabel(
                                                    isOnlineFlag = fullProfile.isOnline,
                                                    lastActiveAtMs = fullProfile.lastActiveAt
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (fullProfile.isOnline) Tertiary else OnSurfaceVariant
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Box(
                                        modifier = Modifier
                                            .clip(FullRoundedShape)
                                            .background(Tertiary95)
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = "Lvl. ${fullProfile.level}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = Tertiary10
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 18.dp, vertical = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Favorite Club & Bio (if set)
                                if (fullProfile.favoriteClub.isNotBlank()) {
                                    Surface(
                                        shape = FullRoundedShape,
                                        color = Secondary95,
                                        border = BorderStroke(1.dp, OutlineVariant)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = null,
                                                tint = Secondary,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = fullProfile.favoriteClub,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Secondary10
                                            )
                                        }
                                    }
                                }

                                if (fullProfile.bio.isNotBlank()) {
                                    Text(
                                        text = fullProfile.bio,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OnSurface
                                    )
                                }

                                // XP Progress Bar
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "${fullProfile.currentXp} / ${fullProfile.xpForNextLevel} XP",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = OnSurfaceVariant
                                        )
                                        Text(
                                            text = "Lvl. ${fullProfile.level + 1}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = OnSurface
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(FullRoundedShape),
                                        color = Tertiary,
                                        trackColor = Color(0xFFF0E8E6),
                                        strokeCap = StrokeCap.Round,
                                        gapSize = 0.dp,
                                        drawStopIndicator = {}
                                    )
                                }

                                Button(
                                    onClick = { onChallengeFriend(friend) },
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
                                        imageVector = Icons.Rounded.SportsSoccer,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Challenge ${displayName.substringBefore(" ")}",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        }
                    }
                }

                // 1.5. Public Identity Club Card (Club Name, Stadium Name, Badge, Kit & Club Colors)
                fullProfile.identityClub?.let { club ->
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)) {
                            Text(
                                text = "Club",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface
                            )
                            ClubIdentityProfileCard(clubState = club)
                        }
                    }
                }

                // 1.8. Friend's StepHub Rank & StepCrowns
                item {
                    ProfileStepHubRankCard(
                        crownsState = fullProfile.stepCrownsState,
                        globalRank = friendStepHubRank
                    )
                }

                // 2. Season Stats Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)) {
                        Text(
                            text = "Season stats",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                        ) {
                            FriendStatTile(
                                label = "Games played",
                                value = "${fullProfile.gamesPlayed}",
                                valueColor = OnSurface,
                                modifier = Modifier.weight(1f)
                            )
                            FriendStatTile(
                                label = "Accuracy",
                                value = if (fullProfile.gamesPlayed > 0) "${fullProfile.accuracyPercent}%" else "—",
                                valueColor = Tertiary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                        ) {
                            FriendStatTile(
                                label = "Best streak",
                                value = "${fullProfile.bestStreak}d",
                                valueColor = Secondary,
                                modifier = Modifier.weight(1f)
                            )
                            FriendStatTile(
                                label = "Total XP",
                                value = "${fullProfile.totalXp}",
                                valueColor = Primary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 2.2. Friend's Compact StepHub Arena Stats Entry Card -> opens custom color-matched StepHubStatsScreen
                item {
                    ProfileStepHubGamesStatsEntryCard(
                        stepHubModeStats = fullProfile.stepHubModeStats,
                        stepCardState = fullProfile.stepCardStats,
                        totalTrophiesWon = fullProfile.trophyCabinet.totalTrophiesWon,
                        crownsGamesPlayed = fullProfile.stepCrownsState.gamesPlayed,
                        onClick = { showFriendStepHubStats = true }
                    )
                }

                // 2.4. Friend's Trophy Cabinet (visible on public profile!)
                if (fullProfile.trophyCabinet.orderedEarned.isNotEmpty()) {
                    item {
                        ProfileTrophyCabinetSection(
                            trophyState = fullProfile.trophyCabinet,
                            canPinTrophies = false
                        )
                    }
                }

                // 2.5. Friend's Top 3 Pinned StepCards Showcase (resolved locally from tiny ID array!)
                if (friendShowcaseCards.isNotEmpty() || friendCaptain != null) {
                    item {
                        ProfileCardShowcaseSection(
                            showcaseCards = friendShowcaseCards,
                            captainCard = friendCaptain,
                            canEdit = false
                        )
                    }
                }

                // 3. Head-to-Head vs You Section (Overall & Filtered per Game Mode)
                item {
                    val h2hStats = h2hRecord?.statsForMode(selectedH2HModeId) ?: ModeH2HStats()
                    val activeModeTitle = selectedH2HModeId?.let { id ->
                        onlineGameModes.find { it.id == id }?.title
                    } ?: "Overall"

                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Head-to-Head vs You",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface
                            )
                            Text(
                                text = h2hStats.rivalryTitle(
                                    if (selectedH2HModeId == null) h2hRecord?.currentWinStreak ?: 0 else 0
                                ),
                                style = MaterialTheme.typography.labelSmall,
                                color = Primary
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val overallSelected = selectedH2HModeId == null
                            Surface(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .clickable { selectedH2HModeId = null },
                                shape = FullRoundedShape,
                                color = if (overallSelected) Primary else SurfaceContainerLowest,
                                border = BorderStroke(1.dp, if (overallSelected) Primary else OutlineVariant)
                            ) {
                                Text(
                                    text = "Overall",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (overallSelected) Color.White else OnSurface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                )
                            }
                            onlineGameModes.forEach { mode ->
                                val selected = selectedH2HModeId == mode.id
                                Surface(
                                    modifier = Modifier
                                        .clip(FullRoundedShape)
                                        .clickable { selectedH2HModeId = mode.id },
                                    shape = FullRoundedShape,
                                    color = if (selected) Primary else SurfaceContainerLowest,
                                    border = BorderStroke(1.dp, if (selected) Primary else OutlineVariant)
                                ) {
                                    Text(
                                        text = mode.title,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) Color.White else OnSurface,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(22.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(AppSpacing.GutterLg),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                if (h2hStats.totalMatches == 0) {
                                    Text(
                                        text = "No $activeModeTitle matches played against $displayName yet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "${h2hStats.wins}",
                                                fontFamily = OutfitFont,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 26.sp,
                                                color = Tertiary
                                            )
                                            Text("Your Wins", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "${h2hStats.draws}",
                                                fontFamily = OutfitFont,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 26.sp,
                                                color = Secondary
                                            )
                                            Text("Draws", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = "${h2hStats.losses}",
                                                fontFamily = OutfitFont,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 26.sp,
                                                color = Primary
                                            )
                                            Text("Their Wins", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                                        }
                                    }

                                    // Tug-of-War Win Bar
                                    val total = h2hStats.totalMatches.coerceAtLeast(1).toFloat()
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(9.dp)
                                            .clip(FullRoundedShape)
                                            .background(SurfaceContainerHigh)
                                    ) {
                                        if (h2hStats.wins > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(h2hStats.wins / total)
                                                    .fillMaxHeight()
                                                    .background(Tertiary)
                                            )
                                        }
                                        if (h2hStats.draws > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(h2hStats.draws / total)
                                                    .fillMaxHeight()
                                                    .background(Secondary)
                                            )
                                        }
                                        if (h2hStats.losses > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .weight(h2hStats.losses / total)
                                                    .fillMaxHeight()
                                                    .background(Primary)
                                            )
                                        }
                                    }

                                    if (h2hStats.recentForm.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Last ${h2hStats.recentForm.size} matches",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnSurfaceVariant
                                            )
                                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                h2hStats.recentForm.forEach { code ->
                                                    val bg = when (code) {
                                                        "W" -> Tertiary
                                                        "L" -> Primary
                                                        else -> Secondary
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .size(22.dp)
                                                            .clip(CircleShape)
                                                            .background(bg),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = code,
                                                            style = MonoSmall,
                                                            color = Color.White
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
                }
            }
        }
    }
}

@Composable
private fun FriendStatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(1.dp, OutlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterLg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterXs)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
            Text(
                text = value,
                fontFamily = OutfitFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp,
                lineHeight = 30.sp,
                color = valueColor
            )
        }
    }
}
