package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.R
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.FriendRequest
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.components.BottomBar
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
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SurfaceContainer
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
    friendRequests: List<FriendRequest> = emptyList(),
    userEmail: String? = null,
    isSignedIn: Boolean = false,
    onHomeClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onAcceptRequest: (FriendRequest) -> Unit = {},
    onDeclineRequest: (FriendRequest) -> Unit = {},
    onChallengeFriend: (FriendEntry) -> Unit = {},
    onSendInvite: suspend (String) -> Result<String> = { Result.failure(IllegalStateException("Sign in to add friends.")) },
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
    val currentSeasonScore = remember(userStats.currentLevel, userStats.currentXp) {
        ((userStats.currentLevel - 1).coerceAtLeast(0) * 300) + userStats.currentXp
    }

    val visibleRequests = remember(friendRequests, dismissedRequestIds) {
        friendRequests.filter { it.id !in dismissedRequestIds }
    }

    val currentUserEntry = remember(
        currentDisplayName,
        currentUsername,
        currentInitials,
        currentSeasonScore
    ) {
        FriendEntry(
            id = "__current_user__",
            displayName = currentDisplayName,
            username = currentUsername,
            initials = currentInitials,
            seasonScore = currentSeasonScore,
            isCurrentUser = true
        )
    }

    val combinedLeaderboard = remember(friends, acceptedFriends, currentUserEntry) {
        val allOthers = (friends + acceptedFriends)
            .filterNot { it.isCurrentUser }
            .distinctBy { it.id }
        (allOthers + currentUserEntry)
            .sortedByDescending { it.seasonScore }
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

                // 4. Friends Leaderboard Section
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
                                text = "Friends leaderboard",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface
                            )
                            Text(
                                text = "Season score",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }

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
                                if (filteredLeaderboard.isEmpty()) {
                                    Text(
                                        text = "No friends match \"$searchQuery\".",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = OnSurfaceVariant
                                    )
                                } else {
                                    filteredLeaderboard.forEachIndexed { index, entry ->
                                        val rank = combinedLeaderboard.indexOfFirst { it.id == entry.id } + 1
                                        LeaderboardFriendRow(
                                            rank = rank,
                                            entry = entry,
                                            isInvited = entry.id in invitedFriendIds,
                                            onPlayClick = {
                                                invitedFriendIds = invitedFriendIds + entry.id
                                                toastMessage = "Match invite sent to ${entry.displayName}"
                                                onChallengeFriend(entry)
                                            }
                                        )

                                        if (index < filteredLeaderboard.lastIndex) {
                                            HorizontalDivider(
                                                thickness = 1.dp,
                                                color = OutlineVariant
                                            )
                                        }
                                    }
                                }

                                if (combinedLeaderboard.size == 1 && searchQuery.isBlank()) {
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
                    }
                }
            }
        }

        BottomBar(
            selectedTab = 1,
            onHomeClick = onHomeClick,
            onFriendsClick = {},
            onAccountClick = onAccountClick,
            modifier = Modifier.align(Alignment.BottomCenter)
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
    isInvited: Boolean,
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
        modifier = Modifier.fillMaxWidth(),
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

                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(avatarColors.first),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = entry.initials,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = avatarColors.second
                    )
                }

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

                    Text(
                        text = "${formatPoints(entry.seasonScore)} pts",
                        style = MonoSmall,
                        color = if (entry.isCurrentUser) Primary10 else OnSurfaceVariant
                    )
                }
            }

            if (!entry.isCurrentUser) {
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
