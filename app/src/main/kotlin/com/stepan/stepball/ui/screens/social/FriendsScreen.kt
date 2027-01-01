package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsScore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.R
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.FriendH2HRecord
import com.stepan.stepball.model.FriendRequest
import com.stepan.stepball.model.ModeH2HStats
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.model.onlineGameModes
import com.stepan.stepball.ui.components.BottomBar
import com.stepan.stepball.ui.components.PlayerAvatar
import com.stepan.stepball.ui.components.StreakBadge
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
import com.stepan.stepball.ui.theme.DisplayLgMobile
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnBackground
import com.stepan.stepball.ui.theme.OnErrorContainer
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SurfaceContainer
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

@Composable
fun FriendsScreen(
    userStats: UserStats,
    friends: List<FriendEntry> = emptyList(),
    globalPlayers: List<FriendEntry> = emptyList(),
    friendRequests: List<FriendRequest> = emptyList(),
    h2hRecords: Map<String, FriendH2HRecord> = emptyMap(),
    userEmail: String? = null,
    isSignedIn: Boolean = false,
    onHomeClick: () -> Unit = {},
    onOnlineClick: () -> Unit = {},
    onStepHubClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onAcceptRequest: (FriendRequest) -> Unit = {},
    onDeclineRequest: (FriendRequest) -> Unit = {},
    onChallengeFriend: (FriendEntry) -> Unit = {},
    onViewFriendProfile: (FriendEntry) -> Unit = {},
    onSendInvite: suspend (String) -> Result<String> = { Result.failure(IllegalStateException("Sign in to add friends.")) },
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()

    var searchQuery by remember { mutableStateOf("") }
    var showInviteDialog by remember { mutableStateOf(false) }
    var toastMessage by remember { mutableStateOf<String?>(null) }
    var invitedFriendIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var dismissedRequestIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var acceptedFriends by remember { mutableStateOf<List<FriendEntry>>(emptyList()) }
    var activeBoardTab by remember { mutableStateOf(0) } // 0 = Friends, 1 = Global, 2 = Head-to-Head
    var selectedH2HModeId by remember { mutableStateOf<String?>(null) } // null = Overall
    var inspectingH2HFriend by remember { mutableStateOf<FriendEntry?>(null) }

    val profile = userStats.profile
    val currentDisplayName = profile.displayName
        .ifBlank { userStats.name }
        .ifBlank { userEmail?.substringBefore("@").orEmpty() }
        .ifBlank { "Player" }
    val currentInitials = profile.initials
        .ifBlank { userStats.initials }
        .ifBlank { currentDisplayName.take(2).uppercase() }
    val currentUsername = profile.username
        .trim()
        .removePrefix("@")
        .lowercase()
        .ifBlank {
            userEmail?.substringBefore("@")?.lowercase()?.replace(Regex("[^a-z0-9_]"), "").orEmpty()
        }
        .ifBlank { currentDisplayName.lowercase().replace(Regex("[^a-z0-9_]"), "") }
        .ifBlank { "player" }
    val currentSeasonScore = userStats.totalXp

    val visibleRequests = remember(friendRequests, dismissedRequestIds) {
        friendRequests.filter { it.id !in dismissedRequestIds }
    }

    val currentUserEntry = remember(
        currentDisplayName,
        currentUsername,
        currentInitials,
        currentSeasonScore,
        profile.profilePhotoPath
    ) {
        FriendEntry(
            id = "__current_user__",
            displayName = currentDisplayName,
            username = currentUsername,
            initials = currentInitials,
            seasonScore = currentSeasonScore,
            isCurrentUser = true,
            profilePhotoData = profile.profilePhotoPath
        )
    }

    val combinedLeaderboard = remember(friends, acceptedFriends, currentUserEntry) {
        val allOthers = (friends + acceptedFriends)
            .filterNot { it.isCurrentUser }
            .distinctBy { it.id }
        (allOthers + currentUserEntry)
            .sortedByDescending { it.seasonScore }
    }

    val friendIds = remember(friends, acceptedFriends) {
        (friends + acceptedFriends)
            .filterNot { it.isCurrentUser }
            .map { it.id }
            .toSet()
    }

    val combinedGlobalLeaderboard = remember(globalPlayers, currentUserEntry) {
        val hasMe = globalPlayers.any { it.isCurrentUser }
        val base = if (hasMe) {
            globalPlayers.map { entry ->
                if (entry.isCurrentUser) entry.copy(
                    displayName = currentUserEntry.displayName,
                    username = currentUserEntry.username,
                    initials = currentUserEntry.initials,
                    seasonScore = maxOf(entry.seasonScore, currentUserEntry.seasonScore),
                    profilePhotoData = currentUserEntry.profilePhotoData ?: entry.profilePhotoData,
                    isOnline = false
                ) else entry.copy(isOnline = false)
            }
        } else {
            globalPlayers.map { it.copy(isOnline = false) } + currentUserEntry.copy(isOnline = false)
        }
        base.distinctBy { it.id }.sortedByDescending { it.seasonScore }
    }

    val filteredGlobalLeaderboard = remember(combinedGlobalLeaderboard, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            combinedGlobalLeaderboard
        } else {
            combinedGlobalLeaderboard.filter {
                it.displayName.lowercase().contains(q) ||
                    it.username.lowercase().contains(q)
            }
        }
    }

    val filteredLeaderboard = remember(combinedLeaderboard, searchQuery) {
        val q = searchQuery.trim().lowercase()
        if (q.isEmpty()) {
            combinedLeaderboard
        } else {
            combinedLeaderboard.filter {
                it.displayName.lowercase().contains(q) ||
                    it.username.lowercase().contains(q)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Scaffold(containerColor = Color.Transparent) { innerPadding ->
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
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Section)
            ) {
                // 1. Top Brand & Streak Header + Title & Invite
                item {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher),
                                    contentDescription = "App Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(AppSpacing.GutterMd))
                                Text(
                                    text = "StepBall",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Primary
                                )
                            }

                            StreakBadge(streakDays = userStats.streakDays)
                        }

                        Spacer(modifier = Modifier.height(AppSpacing.GutterXl))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Friends",
                                style = DisplayLgMobile,
                                color = OnBackground
                            )

                            Surface(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .clickable { showInviteDialog = true },
                                shape = FullRoundedShape,
                                color = Primary,
                                border = BorderStroke(1.dp, Primary10)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAdd,
                                        contentDescription = "Invite friend",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Invite",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = toastMessage != null) {
                            toastMessage?.let { message ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = AppSpacing.GutterMd),
                                    shape = RoundedCornerShape(16.dp),
                                    color = Tertiary95,
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(AppSpacing.GutterMd),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Tertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = message,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = Tertiary10,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Dismiss",
                                            tint = Tertiary10,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { toastMessage = null }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Search Input
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = FullRoundedShape,
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.GutterLg, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                if (searchQuery.isEmpty()) {
                                    Text(
                                        text = "Search friends or @username...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OnSurfaceVariant
                                    )
                                }
                                BasicTextField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    singleLine = true,
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = OnSurface
                                    ),
                                    cursorBrush = SolidColor(Primary),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            if (searchQuery.isNotEmpty()) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Clear search",
                                    tint = OnSurfaceVariant,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { searchQuery = "" }
                                )
                            }
                        }
                    }
                }

                // 3. Friend Requests Section
                if (visibleRequests.isNotEmpty()) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Friend requests",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = OnSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(FullRoundedShape)
                                        .background(Secondary95)
                                        .padding(horizontal = 12.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${visibleRequests.size}",
                                        style = MonoSmall,
                                        color = Secondary10
                                    )
                                }
                            }

                            visibleRequests.forEach { request ->
                                FriendRequestCard(
                                    request = request,
                                    onDecline = {
                                        dismissedRequestIds = dismissedRequestIds + request.id
                                        toastMessage = "Declined request from ${request.displayName}"
                                        onDeclineRequest(request)
                                    },
                                    onAccept = {
                                        dismissedRequestIds = dismissedRequestIds + request.id
                                        acceptedFriends = acceptedFriends + FriendEntry(
                                            id = request.id,
                                            displayName = request.displayName,
                                            username = request.username,
                                            initials = request.initials,
                                            seasonScore = request.seasonScore,
                                            accentIndex = request.accentIndex
                                        )
                                        toastMessage = "Added ${request.displayName} as a friend"
                                        onAcceptRequest(request)
                                    }
                                )
                            }
                        }
                    }
                }

                // 4. Friends Leaderboard & Head-to-Head Section
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = when (activeBoardTab) {
                                    0 -> "Friends leaderboard"
                                    1 -> "Global leaderboard"
                                    else -> "Head-to-Head"
                                },
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface
                            )
                            Text(
                                text = when (activeBoardTab) {
                                    0 -> "Tap for profile"
                                    1 -> "All players"
                                    else -> "Rivalry tracker"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }

                        // Segmented Switcher: Friends | Global | H2H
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
                                listOf(
                                    0 to "Friends",
                                    1 to "Global",
                                    2 to "H2H"
                                ).forEach { (tabIdx, label) ->
                                    val selected = activeBoardTab == tabIdx
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(FullRoundedShape)
                                            .background(if (selected) Primary else Color.Transparent)
                                            .clickable { activeBoardTab = tabIdx }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) Color.White else OnSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        if (activeBoardTab == 0 || activeBoardTab == 1) {
                            val isGlobalTab = activeBoardTab == 1
                            val sourceList = if (isGlobalTab) combinedGlobalLeaderboard else combinedLeaderboard
                            val displayList = if (isGlobalTab) filteredGlobalLeaderboard else filteredLeaderboard

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(24.dp),
                                color = SurfaceContainerLowest,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(AppSpacing.GutterLg),
                                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                                ) {
                                    if (displayList.isEmpty()) {
                                        Text(
                                            text = if (searchQuery.isNotBlank()) {
                                                "No players match \"$searchQuery\"."
                                            } else {
                                                "No players ranked yet."
                                            },
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = OnSurfaceVariant
                                        )
                                    } else {
                                        displayList.forEachIndexed { index, entry ->
                                            val rank = sourceList.indexOfFirst { it.id == entry.id } + 1
                                            val overallH2H = h2hRecords[entry.id]?.statsForMode(null)
                                            LeaderboardFriendRow(
                                                rank = rank,
                                                entry = entry,
                                                overallH2H = overallH2H,
                                                isInvited = entry.id in invitedFriendIds,
                                                showOnlineIndicator = !isGlobalTab && !entry.isCurrentUser,
                                                showPlayButton = !entry.isCurrentUser && (!isGlobalTab || entry.id in friendIds),
                                                onRowClick = {
                                                    if (!entry.isCurrentUser) {
                                                        onViewFriendProfile(entry)
                                                    }
                                                },
                                                onPlayClick = {
                                                    invitedFriendIds = invitedFriendIds + entry.id
                                                    toastMessage = "Match invite sent to ${entry.displayName}"
                                                    onChallengeFriend(entry)
                                                }
                                            )

                                            if (index < displayList.lastIndex) {
                                                HorizontalDivider(
                                                    thickness = 1.dp,
                                                    color = OutlineVariant
                                                )
                                            }
                                        }
                                    }

                                    if (!isGlobalTab && combinedLeaderboard.size == 1 && searchQuery.isBlank()) {
                                        HorizontalDivider(
                                            thickness = 1.dp,
                                            color = OutlineVariant.copy(alpha = 0.6f)
                                        )
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = AppSpacing.GutterSm),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(SurfaceContainerLow),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Group,
                                                    contentDescription = null,
                                                    tint = OnSurfaceVariant,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Text(
                                                text = "No friends added yet",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = OnSurface
                                            )
                                            Text(
                                                text = "Invite friends using their username to compete on the leaderboard.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            // Head-to-Head Mode Filter Chips (Overall + every online game mode)
                            H2HModeFilterRow(
                                selectedModeId = selectedH2HModeId,
                                onSelectModeId = { selectedH2HModeId = it }
                            )

                            val friendList = combinedLeaderboard
                                .filterNot { it.isCurrentUser }
                                .filter { entry ->
                                    val q = searchQuery.trim().lowercase()
                                    q.isEmpty() ||
                                        entry.displayName.lowercase().contains(q) ||
                                        entry.username.lowercase().contains(q)
                                }
                                .sortedByDescending { entry ->
                                    h2hRecords[entry.id]?.statsForMode(selectedH2HModeId)?.totalMatches ?: 0
                                }

                            if (friendList.isEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(24.dp),
                                    color = SurfaceContainerLowest,
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(AppSpacing.GutterXl),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.SportsScore,
                                            contentDescription = null,
                                            tint = Primary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                        Text(
                                            text = "No rivalries yet",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = OnSurface
                                        )
                                        Text(
                                            text = "Add friends and play any online mode together to generate live H2H stats.",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)) {
                                    friendList.forEach { friend ->
                                        val record = h2hRecords[friend.id]
                                        val stats = record?.statsForMode(selectedH2HModeId) ?: ModeH2HStats()
                                        FriendH2HCard(
                                            friend = friend,
                                            stats = stats,
                                            winStreak = if (selectedH2HModeId == null) {
                                                record?.currentWinStreak ?: 0
                                            } else {
                                                0
                                            },
                                            modeLabel = selectedH2HModeId?.let { id ->
                                                onlineGameModes.find { it.id == id }?.title
                                            } ?: "Overall",
                                            onInspectClick = { inspectingH2HFriend = friend },
                                            onChallengeClick = {
                                                invitedFriendIds = invitedFriendIds + friend.id
                                                toastMessage = "Match invite sent to ${friend.displayName}"
                                                onChallengeFriend(friend)
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        BottomBar(
            selectedTab = 3,
            onHomeClick = onHomeClick,
            onOnlineClick = onOnlineClick,
            onStepHubClick = onStepHubClick,
            onFriendsClick = {},
            onAccountClick = onAccountClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    inspectingH2HFriend?.let { targetFriend ->
        FriendH2HDetailDialog(
            friend = targetFriend,
            record = h2hRecords[targetFriend.id],
            initialModeId = selectedH2HModeId,
            onDismiss = { inspectingH2HFriend = null },
            onViewProfileClick = {
                inspectingH2HFriend = null
                onViewFriendProfile(targetFriend)
            },
            onChallengeClick = {
                inspectingH2HFriend = null
                invitedFriendIds = invitedFriendIds + targetFriend.id
                toastMessage = "Match invite sent to ${targetFriend.displayName}"
                onChallengeFriend(targetFriend)
            }
        )
    }

    if (showInviteDialog) {
        InviteFriendDialog(
            yourUsername = "@$currentUsername",
            isSignedIn = isSignedIn,
            onDismiss = { showInviteDialog = false },
            onCopyUsername = {
                clipboardManager.setText(AnnotatedString("@$currentUsername"))
                toastMessage = "Username @$currentUsername copied"
            },
            onSendInvite = { username, onResult ->
                scope.launch {
                    val result = onSendInvite(username)
                    result.onSuccess { targetName ->
                        toastMessage = "Friend request sent to $targetName"
                        showInviteDialog = false
                        onResult(null)
                    }.onFailure { err ->
                        onResult(err.localizedMessage ?: "Could not send friend request.")
                    }
                }
            }
        )
    }
}

@Composable
private fun FriendRequestCard(
    request: FriendRequest,
    onDecline: () -> Unit,
    onAccept: () -> Unit
) {
    val avatarColors = avatarColorPair(request.accentIndex)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(avatarColors.first)
                        .border(1.dp, OutlineVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = request.initials,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = avatarColors.second
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = request.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "@${request.username.removePrefix("@")} • ${formatPoints(request.seasonScore)} pts",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(AppSpacing.GutterSm))

            Row(horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                Surface(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onDecline),
                    shape = CircleShape,
                    color = SurfaceContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Decline ${request.displayName}",
                            tint = OnSurface,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onAccept),
                    shape = CircleShape,
                    color = Tertiary
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Accept ${request.displayName}",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardFriendRow(
    rank: Int,
    entry: FriendEntry,
    overallH2H: ModeH2HStats?,
    isInvited: Boolean,
    showOnlineIndicator: Boolean = !entry.isCurrentUser,
    showPlayButton: Boolean = !entry.isCurrentUser,
    onRowClick: () -> Unit,
    onPlayClick: () -> Unit
) {
    val rowBg = if (entry.isCurrentUser) Primary95 else Color.Transparent
    val rowBorder = if (entry.isCurrentUser) BorderStroke(1.dp, OutlineVariant) else null

    val rankBg = when {
        entry.isCurrentUser -> Primary
        rank == 1 -> Secondary95
        else -> SurfaceContainer
    }
    val rankText = when {
        entry.isCurrentUser -> Color.White
        rank == 1 -> Secondary10
        else -> OnSurfaceVariant
    }

    val avatarColors = if (entry.isCurrentUser) {
        Primary to Color.White
    } else {
        avatarColorPair(entry.accentIndex)
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = !entry.isCurrentUser, onClick = onRowClick),
        shape = RoundedCornerShape(16.dp),
        color = rowBg,
        border = rowBorder
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (entry.isCurrentUser) AppSpacing.GutterMd else 0.dp,
                    vertical = if (entry.isCurrentUser) AppSpacing.GutterSm else 0.dp
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(rankBg),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$rank",
                        style = MonoSmall,
                        color = rankText
                    )
                }

                PlayerAvatar(
                    uid = if (entry.isCurrentUser) null else entry.id,
                    photoData = entry.profilePhotoData,
                    initials = entry.initials,
                    backgroundColor = avatarColors.first,
                    contentColor = avatarColors.second,
                    size = 40.dp,
                    borderColor = if (entry.isCurrentUser) Primary else OutlineVariant,
                    borderWidth = 1.dp,
                    showOnlineIndicator = showOnlineIndicator,
                    isOnline = entry.isOnline
                )

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = entry.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = if (entry.isCurrentUser) Primary10 else OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (entry.isCurrentUser) {
                            Box(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .background(SurfaceContainerLowest)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "You",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Primary
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${formatPoints(entry.seasonScore)} pts",
                            style = MonoSmall,
                            color = if (entry.isCurrentUser) Primary10 else OnSurfaceVariant
                        )
                        if (!entry.isCurrentUser && overallH2H != null && overallH2H.totalMatches > 0) {
                            val chipBg = when {
                                overallH2H.wins > overallH2H.losses -> Tertiary95
                                overallH2H.losses > overallH2H.wins -> Primary95
                                else -> Secondary95
                            }
                            val chipFg = when {
                                overallH2H.wins > overallH2H.losses -> Tertiary10
                                overallH2H.losses > overallH2H.wins -> Primary10
                                else -> Secondary10
                            }
                            Box(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .background(chipBg)
                                    .padding(horizontal = 7.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "H2H ${overallH2H.wins}-${overallH2H.losses}",
                                    style = MonoSmall,
                                    color = chipFg
                                )
                            }
                        }
                    }
                }
            }

            if (showPlayButton) {
                Spacer(modifier = Modifier.width(AppSpacing.GutterSm))

                Surface(
                    modifier = Modifier
                        .clip(FullRoundedShape)
                        .clickable(enabled = !isInvited, onClick = onPlayClick),
                    shape = FullRoundedShape,
                    color = if (isInvited) Tertiary95 else SurfaceContainerLow,
                    border = BorderStroke(1.dp, if (isInvited) Tertiary else OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (isInvited) Icons.Rounded.Check else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = if (isInvited) Tertiary else Primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (isInvited) "Invited" else "Play",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isInvited) Tertiary10 else OnSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun H2HModeFilterRow(
    selectedModeId: String?,
    onSelectModeId: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val allSelected = selectedModeId == null
        Surface(
            modifier = Modifier
                .clip(FullRoundedShape)
                .clickable { onSelectModeId(null) },
            shape = FullRoundedShape,
            color = if (allSelected) Primary else SurfaceContainerLowest,
            border = BorderStroke(1.dp, if (allSelected) Primary else OutlineVariant)
        ) {
            Text(
                text = "Overall",
                style = MaterialTheme.typography.labelSmall,
                color = if (allSelected) Color.White else OnSurface,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
            )
        }

        onlineGameModes.forEach { mode ->
            val selected = selectedModeId == mode.id
            Surface(
                modifier = Modifier
                    .clip(FullRoundedShape)
                    .clickable { onSelectModeId(mode.id) },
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
}

@Composable
private fun FriendH2HCard(
    friend: FriendEntry,
    stats: ModeH2HStats,
    winStreak: Int,
    modeLabel: String,
    onInspectClick: () -> Unit,
    onChallengeClick: () -> Unit
) {
    val avatarColors = avatarColorPair(friend.accentIndex)
    val rivalryLabel = stats.rivalryTitle(winStreak)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onInspectClick),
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
                    PlayerAvatar(
                        uid = friend.id,
                        photoData = friend.profilePhotoData,
                        initials = friend.initials,
                        backgroundColor = avatarColors.first,
                        contentColor = avatarColors.second,
                        size = 42.dp,
                        borderColor = OutlineVariant,
                        borderWidth = 1.dp,
                        textStyle = MaterialTheme.typography.titleMedium,
                        showOnlineIndicator = true,
                        isOnline = friend.isOnline
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = friend.displayName,
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Box(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .background(
                                    when {
                                        stats.wins > stats.losses -> Tertiary95
                                        stats.losses > stats.wins -> Primary95
                                        else -> Secondary95
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "$rivalryLabel • $modeLabel",
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    stats.wins > stats.losses -> Tertiary10
                                    stats.losses > stats.wins -> Primary10
                                    else -> Secondary10
                                }
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .clip(FullRoundedShape)
                        .clickable(onClick = onChallengeClick),
                    shape = FullRoundedShape,
                    color = Primary
                ) {
                    Text(
                        text = "Challenge",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }

            if (stats.totalMatches == 0) {
                Text(
                    text = "No matches played in $modeLabel yet. Tap Challenge to start the rivalry!",
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant
                )
            } else {
                // W - D - L score row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "${stats.wins}W",
                            style = MonoMedium,
                            color = Tertiary
                        )
                        Text(
                            text = "${stats.draws}D",
                            style = MonoMedium,
                            color = Secondary
                        )
                        Text(
                            text = "${stats.losses}L",
                            style = MonoMedium,
                            color = Primary
                        )
                    }
                    Text(
                        text = "${stats.winRatePercent}% win rate • ${stats.totalMatches} played",
                        style = MonoSmall,
                        color = OnSurfaceVariant
                    )
                }

                // Tug-of-War proportional win bar
                H2HTugOfWarBar(stats = stats)

                // Football-style last 5 matches form dots
                if (stats.recentForm.isNotEmpty()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent form",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            stats.recentForm.forEach { code ->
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

@Composable
private fun H2HTugOfWarBar(stats: ModeH2HStats) {
    val total = stats.totalMatches.coerceAtLeast(1).toFloat()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(9.dp)
            .clip(FullRoundedShape)
            .background(SurfaceContainerHigh)
    ) {
        if (stats.wins > 0) {
            Box(
                modifier = Modifier
                    .weight(stats.wins / total)
                    .fillMaxHeight()
                    .background(Tertiary)
            )
        }
        if (stats.draws > 0) {
            Box(
                modifier = Modifier
                    .weight(stats.draws / total)
                    .fillMaxHeight()
                    .background(Secondary)
            )
        }
        if (stats.losses > 0) {
            Box(
                modifier = Modifier
                    .weight(stats.losses / total)
                    .fillMaxHeight()
                    .background(Primary)
            )
        }
    }
}

@Composable
private fun FriendH2HDetailDialog(
    friend: FriendEntry,
    record: FriendH2HRecord?,
    initialModeId: String?,
    onDismiss: () -> Unit,
    onViewProfileClick: () -> Unit,
    onChallengeClick: () -> Unit
) {
    var modeFilter by remember(initialModeId) { mutableStateOf(initialModeId) }
    val stats = record?.statsForMode(modeFilter) ?: ModeH2HStats()
    val modeTitle = modeFilter?.let { id -> onlineGameModes.find { it.id == id }?.title } ?: "Overall"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.PageMargin),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceContainerLowest,
            border = BorderStroke(1.dp, OutlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.GutterXl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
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
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Primary95),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = Primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "You vs ${friend.displayName}",
                                style = MaterialTheme.typography.titleMedium,
                                color = OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = stats.rivalryTitle(if (modeFilter == null) record?.currentWinStreak ?: 0 else 0),
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        shape = CircleShape,
                        color = SurfaceContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close",
                                tint = OnSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                H2HModeFilterRow(
                    selectedModeId = modeFilter,
                    onSelectModeId = { modeFilter = it }
                )

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceContainerLow,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppSpacing.GutterLg),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${stats.wins}", style = DisplayLgMobile, color = Tertiary)
                                Text("Wins", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${stats.draws}", style = DisplayLgMobile, color = Secondary)
                                Text("Draws", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${stats.losses}", style = DisplayLgMobile, color = Primary)
                                Text("Losses", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
                            }
                        }

                        if (stats.totalMatches > 0) {
                            H2HTugOfWarBar(stats = stats)
                        } else {
                            Text(
                                text = "No $modeTitle games played together yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clip(FullRoundedShape)
                            .clickable(onClick = onViewProfileClick),
                        shape = FullRoundedShape,
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "View Profile",
                                style = MaterialTheme.typography.labelLarge,
                                color = OnSurface
                            )
                        }
                    }

                    Button(
                        onClick = onChallengeClick,
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Challenge",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InviteFriendDialog(
    yourUsername: String,
    isSignedIn: Boolean,
    onDismiss: () -> Unit,
    onCopyUsername: () -> Unit,
    onSendInvite: (username: String, onError: (String?) -> Unit) -> Unit
) {
    var usernameInput by remember { mutableStateOf("") }
    var copied by remember { mutableStateOf(false) }
    var isSending by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.GutterLg),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceContainerLowest,
            border = BorderStroke(1.dp, OutlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.GutterXl),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Invite a friend",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnSurface
                    )
                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        shape = CircleShape,
                        color = SurfaceContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close invite dialog",
                                tint = OnSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Shareable Username
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppSpacing.GutterMd),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Your username",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                            Text(
                                text = yourUsername,
                                style = MonoMedium,
                                color = Primary
                            )
                        }

                        Surface(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .clickable {
                                    copied = true
                                    onCopyUsername()
                                },
                            shape = FullRoundedShape,
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    tint = Primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (copied) "Copied" else "Copy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurface
                                )
                            }
                        }
                    }
                }

                // Error banner inside dialog
                AnimatedVisibility(visible = errorText != null) {
                    errorText?.let { msg ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            color = ErrorContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(AppSpacing.GutterMd),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ErrorOutline,
                                    contentDescription = null,
                                    tint = Error,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnErrorContainer
                                )
                            }
                        }
                    }
                }

                // Add by username (@ auto-prefixed by the system)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Add by username",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant
                    )
                    OutlinedTextField(
                        value = usernameInput,
                        onValueChange = { input ->
                            usernameInput = input.removePrefix("@").replace(" ", "").lowercase()
                            errorText = null
                        },
                        prefix = {
                            Text(
                                text = "@",
                                style = MonoMedium,
                                color = Primary
                            )
                        },
                        placeholder = {
                            Text(
                                text = "username",
                                style = MonoMedium,
                                color = OnSurfaceVariant
                            )
                        },
                        singleLine = true,
                        enabled = !isSending && isSignedIn,
                        textStyle = MonoMedium.copy(color = OnSurface),
                        shape = RoundedCornerShape(16.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceContainerLow,
                            unfocusedContainerColor = SurfaceContainerLow,
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant,
                            cursorColor = Primary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Button(
                    onClick = {
                        if (usernameInput.isNotBlank() && !isSending) {
                            isSending = true
                            errorText = null
                            onSendInvite(usernameInput.trim()) { err ->
                                isSending = false
                                errorText = err
                            }
                        }
                    },
                    enabled = isSignedIn && usernameInput.isNotBlank() && !isSending,
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White,
                        disabledContainerColor = ErrorContainer,
                        disabledContentColor = Error
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    if (isSending) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Text(
                            text = if (isSignedIn) "Send friend invite" else "Sign in to add friends",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

private fun avatarColorPair(index: Int): Pair<Color, Color> = when (index % 3) {
    0 -> Secondary95 to Secondary10
    1 -> Tertiary95 to Tertiary10
    else -> Primary95 to Primary10
}

private fun formatPoints(points: Int): String =
    NumberFormat.getNumberInstance(Locale.US).format(points)
