package com.stepan.stepball.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.data.PrivateRoomRepository
import com.stepan.stepball.data.TikiTakaEngine
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.OnlineGameMode
import com.stepan.stepball.model.onlineGameModes
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnErrorContainer
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.Surface as SurfaceBg
import com.stepan.stepball.ui.theme.SurfaceContainer
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PrivateRoomLobbyScreen(
    roomCode: String,
    currentUid: String,
    friends: List<FriendEntry>,
    repository: PrivateRoomRepository,
    modes: List<OnlineGameMode> = onlineGameModes,
    onInviteFriendToRoom: suspend (friend: FriendEntry, roomCode: String, selectedMode: OnlineGameMode?) -> Result<Unit>,
    onLeaveRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current

    val lobbyState by remember(roomCode) {
        repository.observeLobby(roomCode)
    }.collectAsState(initial = null)

    var copiedCode by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isLaunching by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }

    val lobby = lobbyState
    val isHost = lobby?.isHost(currentUid) == true
    val selectedMode = modes.find { it.id == lobby?.selectedModeId }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Top Bar: Back + Title + Copyable Room Code
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable {
                        scope.launch {
                            repository.leaveLobby(roomCode, currentUid)
                            onLeaveRoom()
                        }
                    },
                shape = CircleShape,
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Leave room",
                        tint = OnSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Private Room",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnSurface
                )
                Surface(
                    modifier = Modifier
                        .clip(FullRoundedShape)
                        .clickable {
                            clipboardManager.setText(AnnotatedString(roomCode))
                            copiedCode = true
                            scope.launch {
                                delay(1500L)
                                copiedCode = false
                            }
                        },
                    shape = FullRoundedShape,
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (copiedCode) "Copied" else roomCode,
                            style = MonoSmall,
                            color = OnSurface
                        )
                        Icon(
                            imageVector = if (copiedCode) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Copy room code",
                            tint = OnSurfaceVariant,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.size(40.dp))
        }

        if (lobby == null) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                ) {
                    CircularProgressIndicator(color = Primary)
                    Text(
                        text = "Opening room $roomCode...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }
            }
        } else {
            val tooManyPlayers = selectedMode != null && lobby.participants.size > selectedMode.maxPlayers

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = AppSpacing.GutterMd),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
            ) {
                // Error / Status Feedback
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
                                style = MaterialTheme.typography.labelMedium,
                                color = Tertiary10,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 2. Players in Room Section
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Players in room",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface
                        )
                        Text(
                            text = if (selectedMode != null) {
                                "${lobby.participants.size} / ${selectedMode.maxPlayers} joined"
                            } else {
                                "${lobby.participants.size} joined"
                            },
                            style = MonoSmall,
                            color = if (tooManyPlayers) Error else Tertiary
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceContainerLowest,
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
                                modifier = Modifier
                                    .weight(1f)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val avatarPalette = listOf(
                                    Tertiary95 to Tertiary10,
                                    Secondary95 to Secondary10,
                                    Primary95 to Primary10
                                )
                                lobby.participants.forEachIndexed { idx, participant ->
                                    val isPlayerHost = participant.uid == lobby.hostUid
                                    val (bg, fg) = if (isPlayerHost) {
                                        Primary to Color.White
                                    } else {
                                        avatarPalette[idx % avatarPalette.size]
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .background(bg)
                                                .border(
                                                    width = if (isPlayerHost) 2.dp else 1.dp,
                                                    color = if (isPlayerHost) Primary else OutlineVariant,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = participant.initials.ifBlank { "PL" },
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = fg
                                            )
                                        }
                                        Text(
                                            text = if (isPlayerHost) "Host" else participant.displayName.substringBefore(" "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isPlayerHost) Primary else OnSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .clickable { showInviteDialog = true },
                                shape = FullRoundedShape,
                                color = Primary95,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAdd,
                                        contentDescription = "Invite friends",
                                        tint = Primary10,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Invite",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Primary10
                                    )
                                }
                            }
                        }
                    }
                }

                // 3. Choose an Online Game Section
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Choose a game",
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface
                        )
                        if (!isHost) {
                            Text(
                                text = "Host decides",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Pick any online game for this room. Player limit adjusts automatically to the game you choose.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                        modes.forEach { mode ->
                            val isSelected = selectedMode?.id == mode.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(20.dp))
                                    .clickable(enabled = isHost && !isLaunching) {
                                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        errorMessage = null
                                        scope.launch {
                                            repository.selectGameMode(roomCode, mode)
                                                .onFailure { err ->
                                                    errorMessage = err.localizedMessage
                                                        ?: "Could not select ${mode.title}."
                                                }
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
                                                .background(if (isSelected) Primary95 else SurfaceContainerLow),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                painter = painterResource(id = mode.iconRes),
                                                contentDescription = mode.title,
                                                tint = Primary,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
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
                                            Box(
                                                modifier = Modifier
                                                    .clip(FullRoundedShape)
                                                    .background(Secondary95)
                                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                            ) {
                                                Text(
                                                    text = "Max ${mode.maxPlayers} players",
                                                    style = MonoSmall,
                                                    color = Secondary10
                                                )
                                            }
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

                    if (tooManyPlayers && selectedMode != null) {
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
                                    text = "${selectedMode.title} allows max ${selectedMode.maxPlayers} players, " +
                                        "but ${lobby.participants.size} players are in the room.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnErrorContainer
                                )
                            }
                        }
                    }
                }
            }

            // 4. Footer CTA: Host launches chosen game; guests wait live
            if (isHost) {
                Button(
                    onClick = {
                        val modeToLaunch = selectedMode ?: return@Button
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        scope.launch {
                            isLaunching = true
                            errorMessage = null
                            val engine = withContext(Dispatchers.IO) {
                                TikiTakaEngine.getInstance(context)
                            }
                            repository.launchSelectedGame(
                                roomCode = roomCode,
                                mode = modeToLaunch,
                                tikiTakaEngine = engine
                            ).onFailure { err ->
                                errorMessage = err.localizedMessage ?: "Could not launch ${modeToLaunch.title}."
                            }
                            isLaunching = false
                        }
                    },
                    enabled = !isLaunching && selectedMode != null && !tooManyPlayers,
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                ) {
                    if (isLaunching) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (selectedMode != null) {
                                "Continue to ${selectedMode.title}"
                            } else {
                                "Choose a Game to Continue"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            } else {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = FullRoundedShape,
                    color = SurfaceContainerLow,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 15.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (selectedMode != null) {
                                "Host selected ${selectedMode.title} — waiting to launch..."
                            } else {
                                "Waiting for host to choose a game..."
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = OnSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showInviteDialog) {
        PrivateRoomInviteFriendsDialog(
            friends = friends,
            roomCode = roomCode,
            selectedMode = selectedMode,
            onDismiss = { showInviteDialog = false },
            onInvite = { friend ->
                scope.launch {
                    showInviteDialog = false
                    onInviteFriendToRoom(friend, roomCode, selectedMode)
                        .onSuccess {
                            statusMessage = "Invited ${friend.displayName} to room $roomCode"
                        }
                        .onFailure { err ->
                            errorMessage = err.localizedMessage ?: "Could not send invite."
                        }
                }
            }
        )
    }
}

@Composable
private fun PrivateRoomInviteFriendsDialog(
    friends: List<FriendEntry>,
    roomCode: String,
    selectedMode: OnlineGameMode?,
    onDismiss: () -> Unit,
    onInvite: (FriendEntry) -> Unit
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
                    Column {
                        Text(
                            text = "Invite friends",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )
                        Text(
                            text = if (selectedMode != null) {
                                "Room $roomCode • ${selectedMode.title} (max ${selectedMode.maxPlayers})"
                            } else {
                                "Room $roomCode • Private Room"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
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

                if (friends.isEmpty()) {
                    Text(
                        text = "No friends added yet. Share room code $roomCode with anyone to let them join.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        friends.forEach { friend ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onInvite(friend) },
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
                                                .size(36.dp)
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
