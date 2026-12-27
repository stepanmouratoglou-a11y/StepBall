package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.GameInvite
import com.stepan.stepball.model.OnlineGameMode
import com.stepan.stepball.model.onlineGameModes
import com.stepan.stepball.ui.components.BottomBar
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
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
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.launch

@Composable
fun OnlinePlayScreen(
    isSignedIn: Boolean,
    friends: List<FriendEntry>,
    incomingInvites: List<GameInvite>,
    modes: List<OnlineGameMode> = onlineGameModes,
    onBackClick: () -> Unit,
    onHomeClick: () -> Unit,
    onFriendsClick: () -> Unit,
    onAccountClick: () -> Unit,
    onQuickMatch: suspend (OnlineGameMode) -> Result<String>,
    onCancelQuickMatch: suspend (String) -> Unit,
    onCreatePrivateRoom: suspend () -> Result<String>,
    onJoinRoomByCode: suspend (String) -> Result<String>,
    onOpenRoom: (String) -> Unit,
    onInviteFriendToRoom: suspend (friend: FriendEntry, existingRoomCode: String?) -> Result<String>,
    onAcceptGameInvite: suspend (GameInvite) -> Result<String>,
    onDeclineGameInvite: (GameInvite) -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current

    var selectedMode by remember(modes) { mutableStateOf(modes.first()) }
    var joinCodeInput by remember { mutableStateOf("") }
    var createdRoomCode by remember { mutableStateOf<String?>(null) }
    var searchingRoomCode by remember { mutableStateOf<String?>(null) }
    var isBusy by remember { mutableStateOf(false) }
    var copiedCreatedCode by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var showInviteFriendsDialog by remember { mutableStateOf(false) }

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
                    top = AppSpacing.GutterMd,
                    bottom = 112.dp
                ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Section)
            ) {
                // Header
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
                                    contentDescription = "Back to Home",
                                    tint = OnSurface,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Text(
                            text = "Online Play",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )

                        Surface(
                            shape = FullRoundedShape,
                            color = Tertiary95,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isSignedIn) Tertiary else Secondary)
                                )
                                Text(
                                    text = if (isSignedIn) "Live" else "Guest",
                                    style = MonoSmall,
                                    color = Tertiary10
                                )
                            }
                        }
                    }
                }

                // Error / Status Banners
                if (errorMessage != null || statusMessage != null) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                            errorMessage?.let { msg ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = ErrorContainer,
                                    border = BorderStroke(1.dp, Error.copy(alpha = 0.4f))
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
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = msg,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnErrorContainer,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "Dismiss",
                                            tint = OnErrorContainer,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clickable { errorMessage = null }
                                        )
                                    }
                                }
                            }
                            statusMessage?.let { msg ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = Tertiary95,
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(AppSpacing.GutterMd),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = null,
                                            tint = Tertiary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = msg,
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
                                                .clickable { statusMessage = null }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Incoming Game Invites from Friends
                if (incomingInvites.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Game invites",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = OnSurface
                                )
                                Box(
                                    modifier = Modifier
                                        .clip(FullRoundedShape)
                                        .background(Secondary95)
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "${incomingInvites.size}",
                                        style = MonoSmall,
                                        color = Secondary10
                                    )
                                }
                            }

                            incomingInvites.forEach { invite ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(20.dp),
                                    color = SurfaceContainerLowest,
                                    border = BorderStroke(1.dp, Primary.copy(alpha = 0.4f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(AppSpacing.GutterLg),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "${invite.fromName} invited you",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = OnSurface
                                            )
                                            Text(
                                                text = "${invite.modeTitle} • Room ${invite.roomCode}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant
                                            )
                                        }

                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Surface(
                                                modifier = Modifier
                                                    .size(36.dp)
                                                    .clip(CircleShape)
                                                    .clickable { onDeclineGameInvite(invite) },
                                                shape = CircleShape,
                                                color = SurfaceContainer
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Close,
                                                        contentDescription = "Decline",
                                                        tint = OnSurface,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Surface(
                                                modifier = Modifier
                                                    .clip(FullRoundedShape)
                                                    .clickable(enabled = !isBusy) {
                                                        scope.launch {
                                                            isBusy = true
                                                            errorMessage = null
                                                            onAcceptGameInvite(invite)
                                                                .onSuccess { code -> onOpenRoom(code) }
                                                                .onFailure { err ->
                                                                    errorMessage = err.localizedMessage
                                                                        ?: "Could not join room."
                                                                }
                                                            isBusy = false
                                                        }
                                                    },
                                                shape = FullRoundedShape,
                                                color = Tertiary
                                            ) {
                                                Text(
                                                    text = "Join",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 1. Dynamic Online Game Modes (powered by OnlineGameMode)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Choose a mode",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface
                            )
                            Text(
                                text = selectedMode.playerFormatLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                            modes.forEach { mode ->
                                val isSelected = mode.id == selectedMode.id
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(20.dp))
                                        .clickable {
                                            if (selectedMode.id != mode.id) {
                                                selectedMode = mode
                                            }
                                        },
                                    shape = RoundedCornerShape(20.dp),
                                    color = SurfaceContainerLowest,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) Primary else OutlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(AppSpacing.GutterMd),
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
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(Primary95),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    painter = painterResource(id = mode.iconRes),
                                                    contentDescription = mode.title,
                                                    tint = Primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = mode.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = OnSurface
                                                )
                                                Text(
                                                    text = mode.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = OnSurfaceVariant
                                                )
                                            }
                                        }

                                        Icon(
                                            imageVector = if (isSelected) {
                                                Icons.Rounded.CheckCircle
                                            } else {
                                                Icons.Rounded.RadioButtonUnchecked
                                            },
                                            contentDescription = null,
                                            tint = if (isSelected) Primary else OutlineVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. Find Online Opponent (Quick Match)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                        if (searchingRoomCode == null) {
                            Button(
                                onClick = {
                                    if (!isSignedIn) {
                                        errorMessage = "Sign in to play online matches."
                                        return@Button
                                    }
                                    scope.launch {
                                        isBusy = true
                                        errorMessage = null
                                        onQuickMatch(selectedMode)
                                            .onSuccess { code ->
                                                searchingRoomCode = code
                                                onOpenRoom(code)
                                            }
                                            .onFailure { err ->
                                                errorMessage = err.localizedMessage
                                                    ?: "Could not start matchmaking."
                                            }
                                        isBusy = false
                                    }
                                },
                                enabled = !isBusy,
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Primary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                if (isBusy) {
                                    CircularProgressIndicator(
                                        color = Color.White,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Rounded.Public,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (selectedMode.maxPlayers > 2) "Find Online Room" else "Find Online Opponent",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            }
                        } else {
                            val activeCode = searchingRoomCode!!
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = SurfaceContainerLowest,
                                border = BorderStroke(1.dp, Primary)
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
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(Primary95),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Radar,
                                                contentDescription = null,
                                                tint = Primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = if (selectedMode.maxPlayers > 2) "Finding players..." else "Finding opponent...",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = OnSurface
                                            )
                                            Text(
                                                text = "${selectedMode.title} • $activeCode",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            modifier = Modifier
                                                .clip(FullRoundedShape)
                                                .clickable { onOpenRoom(activeCode) },
                                            shape = FullRoundedShape,
                                            color = Tertiary
                                        ) {
                                            Text(
                                                text = "Join",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                        Surface(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    scope.launch {
                                                        onCancelQuickMatch(activeCode)
                                                        searchingRoomCode = null
                                                    }
                                                },
                                            shape = CircleShape,
                                            color = SurfaceContainer
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Close,
                                                    contentDescription = "Cancel matchmaking",
                                                    tint = OnSurfaceVariant,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Private Rooms (Create Room / Invite Friends / Join with Code)
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)) {
                        Text(
                            text = "Private rooms",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )

                        // Create Room & Invite Friends Card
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
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "Create a private room",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = OnSurface
                                        )
                                        Text(
                                            text = "Share code or invite friends, then pick a game inside",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurfaceVariant
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Surface(
                                        modifier = Modifier
                                            .clip(FullRoundedShape)
                                            .clickable(enabled = !isBusy) {
                                                if (!isSignedIn) {
                                                    errorMessage = "Sign in to create a room."
                                                    return@clickable
                                                }
                                                scope.launch {
                                                    isBusy = true
                                                    errorMessage = null
                                                    copiedCreatedCode = false
                                                    onCreatePrivateRoom()
                                                        .onSuccess { code ->
                                                            createdRoomCode = code
                                                            onOpenRoom(code)
                                                        }
                                                        .onFailure { err ->
                                                            errorMessage = err.localizedMessage
                                                                ?: "Could not create room."
                                                        }
                                                    isBusy = false
                                                }
                                            },
                                        shape = FullRoundedShape,
                                        color = Secondary95,
                                        border = BorderStroke(1.dp, OutlineVariant)
                                    ) {
                                        Text(
                                            text = "Create Room",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Secondary10,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                        )
                                    }
                                }

                                AnimatedVisibility(visible = createdRoomCode != null) {
                                    createdRoomCode?.let { code ->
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
                                                Column {
                                                    Text(
                                                        text = "Room ready",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = OnSurfaceVariant
                                                    )
                                                    Text(
                                                        text = code,
                                                        style = MonoMedium,
                                                        color = Primary
                                                    )
                                                }

                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Surface(
                                                        modifier = Modifier
                                                            .clip(FullRoundedShape)
                                                            .clickable {
                                                                clipboardManager.setText(AnnotatedString(code))
                                                                copiedCreatedCode = true
                                                                statusMessage = "Room code $code copied"
                                                            },
                                                        shape = FullRoundedShape,
                                                        color = SurfaceContainerLowest,
                                                        border = BorderStroke(1.dp, OutlineVariant)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                        ) {
                                                            Icon(
                                                                imageVector = if (copiedCreatedCode) {
                                                                    Icons.Rounded.Check
                                                                } else {
                                                                    Icons.Rounded.ContentCopy
                                                                },
                                                                contentDescription = null,
                                                                tint = Primary,
                                                                modifier = Modifier.size(14.dp)
                                                            )
                                                            Text(
                                                                text = if (copiedCreatedCode) "Copied" else "Copy",
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = OnSurface
                                                            )
                                                        }
                                                    }

                                                    Surface(
                                                        modifier = Modifier
                                                            .clip(FullRoundedShape)
                                                            .clickable { onOpenRoom(code) },
                                                        shape = FullRoundedShape,
                                                        color = Primary
                                                    ) {
                                                        Text(
                                                            text = "Open",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(thickness = 1.dp, color = OutlineVariant)

                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (!isSignedIn) {
                                                errorMessage = "Sign in to invite friends."
                                            } else {
                                                showInviteFriendsDialog = true
                                            }
                                        }
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.GroupAdd,
                                            contentDescription = null,
                                            tint = Primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = "Invite Friends to a Game",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = OnSurface
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = OnSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Join with Room Code Card (works for both friends & non-friends)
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
                                Text(
                                    text = "Join with room code",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = OnSurface
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    OutlinedTextField(
                                        value = joinCodeInput,
                                        onValueChange = {
                                            if (it.length <= 12) {
                                                joinCodeInput = it.uppercase()
                                                errorMessage = null
                                            }
                                        },
                                        placeholder = {
                                            Text(
                                                text = "e.g. QB-7K4M9P",
                                                style = MonoMedium,
                                                color = OnSurfaceVariant
                                            )
                                        },
                                        singleLine = true,
                                        textStyle = MonoMedium.copy(color = OnSurface),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = SurfaceContainerLow,
                                            unfocusedContainerColor = SurfaceContainerLow,
                                            focusedBorderColor = Primary,
                                            unfocusedBorderColor = OutlineVariant,
                                            cursorColor = Primary
                                        ),
                                        modifier = Modifier.weight(1f)
                                    )

                                    Button(
                                        onClick = {
                                            if (!isSignedIn) {
                                                errorMessage = "Sign in to join an online room."
                                                return@Button
                                            }
                                            if (joinCodeInput.isBlank()) return@Button
                                            scope.launch {
                                                isBusy = true
                                                errorMessage = null
                                                onJoinRoomByCode(joinCodeInput)
                                                    .onSuccess { code ->
                                                        joinCodeInput = ""
                                                        onOpenRoom(code)
                                                    }
                                                    .onFailure { err ->
                                                        errorMessage = err.localizedMessage
                                                            ?: "Could not join room."
                                                    }
                                                isBusy = false
                                            }
                                        },
                                        enabled = !isBusy && joinCodeInput.isNotBlank(),
                                        shape = FullRoundedShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Primary,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.height(52.dp)
                                    ) {
                                        Text(
                                            text = "Join",
                                            style = MaterialTheme.typography.labelLarge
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
            onOnlineClick = {},
            onFriendsClick = onFriendsClick,
            onAccountClick = onAccountClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showInviteFriendsDialog) {
        InviteFriendsToMatchDialog(
            friends = friends,
            onDismiss = { showInviteFriendsDialog = false },
            onGoToFriends = {
                showInviteFriendsDialog = false
                onFriendsClick()
            },
            onSelectFriend = { friend ->
                scope.launch {
                    isBusy = true
                    errorMessage = null
                    onInviteFriendToRoom(friend, createdRoomCode)
                        .onSuccess { code ->
                            createdRoomCode = code
                            statusMessage = "Invited ${friend.displayName} to Room $code"
                            showInviteFriendsDialog = false
                            onOpenRoom(code)
                        }
                        .onFailure { err ->
                            errorMessage = err.localizedMessage ?: "Could not send game invite."
                            showInviteFriendsDialog = false
                        }
                    isBusy = false
                }
            }
        )
    }
}

@Composable
private fun InviteFriendsToMatchDialog(
    friends: List<FriendEntry>,
    onDismiss: () -> Unit,
    onGoToFriends: () -> Unit,
    onSelectFriend: (FriendEntry) -> Unit
) {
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Invite a friend",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )
                        Text(
                            text = "Private room • Pick your online game inside",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }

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
                                contentDescription = "Close",
                                tint = OnSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                if (friends.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = AppSpacing.GutterMd),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                    ) {
                        Text(
                            text = "No friends added yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface
                        )
                        Text(
                            text = "Add friends by username first, or share a private room code with anyone.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                        Button(
                            onClick = onGoToFriends,
                            shape = FullRoundedShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = Color.White
                            )
                        ) {
                            Text("Go to Friends", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        friends.forEach { friend ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onSelectFriend(friend) },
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
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(Primary95),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = friend.initials,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = Primary10
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = friend.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = OnSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "@${friend.username}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = OnSurfaceVariant
                                            )
                                        }
                                    }

                                    Surface(
                                        shape = FullRoundedShape,
                                        color = Primary
                                    ) {
                                        Text(
                                            text = "Invite",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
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
