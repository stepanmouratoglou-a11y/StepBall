package com.stepan.stepball.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.data.FindImposterRepository
import com.stepan.stepball.model.FindImposterRoom
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.ImposterPoolCategory
import com.stepan.stepball.ui.components.PlayerAvatar
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.HeadlineLgMobile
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
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.stepan.stepball.ui.theme.Surface as SurfaceBg

@Composable
fun FindTheImposterScreen(
    roomCode: String,
    currentUid: String,
    friends: List<FriendEntry>,
    repository: FindImposterRepository,
    onInviteFriendToRoom: suspend (FriendEntry, String) -> Result<Unit>,
    onRoundXpEarned: (won: Boolean, xpEarned: Int) -> Unit,
    onH2HRoundResult: (opponents: List<com.stepan.stepball.model.RoomParticipant>, iWon: Boolean, matchKey: String) -> Unit = { _, _, _ -> },
    onLeaveRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val hapticFeedback = LocalHapticFeedback.current

    val roomState by remember(roomCode) {
        repository.observeRoom(roomCode)
    }.collectAsState(initial = null)

    var copiedCode by remember { mutableStateOf(false) }
    var showInviteDialog by remember { mutableStateOf(false) }
    var isSendingInvite by remember { mutableStateOf(false) }
    var invitedFriendExpiries by remember(roomCode) { mutableStateOf<Map<String, Long>>(emptyMap()) }
    var actionError by remember { mutableStateOf<String?>(null) }
    var isStarting by remember { mutableStateOf(false) }
    var cardRevealed by remember { mutableStateOf(false) }
    var recordedResultKey by remember { mutableStateOf<String?>(null) }

    val room = roomState

    // Always re-hide secret card when a new round starts
    LaunchedEffect(room?.roundNumber, room?.status) {
        cardRevealed = false
    }

    LaunchedEffect(room?.status, room?.roundNumber, room?.roundStartedAt) {
        if (room != null && room.status == FindImposterRepository.STATUS_RESULTS) {
            val key = "${room.roomCode}_${room.roundNumber}_${room.roundStartedAt}"
            if (recordedResultKey != key) {
                recordedResultKey = key
                val amImposter = currentUid in room.imposterUids
                val topVotedUid = computeMostVotedUid(room.votes)
                val imposterCaught = topVotedUid != null && topVotedUid in room.imposterUids
                val iWon = if (amImposter) !imposterCaught else imposterCaught
                onRoundXpEarned(iWon, if (iWon) 45 else 15)
                val opposingTeam = room.participants.filter { participant ->
                    participant.uid != currentUid &&
                        (if (amImposter) participant.uid !in room.imposterUids else participant.uid in room.imposterUids)
                }
                if (opposingTeam.isNotEmpty()) {
                    onH2HRoundResult(opposingTeam, iWon, key)
                }
            }
        }
    }

    if (room == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(SurfaceBg)
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                CircularProgressIndicator(color = Primary)
                Text(
                    text = "Joining room $roomCode...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )
            }
        }
        return
    }

    val isHost = room.hostUid == currentUid

    if (room.status == FindImposterRepository.STATUS_LOBBY) {
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(SurfaceBg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Surface(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .clickable {
                            scope.launch {
                                repository.leaveRoom(room.roomCode, currentUid)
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
                            contentDescription = "Back to Online Play",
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
                        text = "Find the Imposter",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnSurface
                    )
                    Surface(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .clickable {
                                clipboardManager.setText(AnnotatedString(room.roomCode))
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
                                text = if (copiedCode) "Copied" else room.roomCode,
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

            Spacer(modifier = Modifier.height(AppSpacing.GutterMd))

            // Scrollable Lobby Body (LazyColumn to prevent folding on any screen)
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = AppSpacing.GutterMd),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
            ) {
                // Error Banner
                actionError?.let { msg ->
                    item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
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
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = msg,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnErrorContainer,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    }
                }

                // 1. Players in Room (up to 8)
                item {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Players in room",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Text(
                            text = "${room.participants.size} / ${room.maxPlayers} joined",
                            style = MonoSmall,
                            color = Tertiary
                        )
                    }

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(22.dp),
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
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                room.participants.forEachIndexed { idx, p ->
                                    val isRoomHost = p.uid == room.hostUid
                                    val colors = when {
                                        isRoomHost -> Primary to Color.White
                                        idx % 3 == 1 -> Tertiary95 to Tertiary10
                                        idx % 3 == 2 -> Secondary95 to Secondary10
                                        else -> Primary95 to Primary10
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        PlayerAvatar(
                                            uid = p.uid,
                                            initials = p.initials,
                                            backgroundColor = colors.first,
                                            contentColor = colors.second,
                                            size = 40.dp,
                                            borderColor = if (isRoomHost) Primary else OutlineVariant,
                                            borderWidth = if (isRoomHost) 2.dp else 1.dp,
                                            textStyle = MaterialTheme.typography.labelSmall
                                        )
                                        Text(
                                            text = if (isRoomHost) "Host" else p.displayName.split(" ").first(),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isRoomHost) Primary else OnSurfaceVariant,
                                            maxLines = 1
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
                                color = SurfaceContainerLow,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PersonAdd,
                                        contentDescription = "Invite friends",
                                        tint = Primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "Invite",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSurface
                                    )
                                }
                            }
                        }
                    }
                }
                }

                // 2. Game Settings Card
                item {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Game settings",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        if (!isHost) {
                            Text(
                                text = "Host controls",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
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
                            // Setting 1: Number of Imposters (1, 2, 3)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Imposters",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnSurface
                                    )
                                    Text(
                                        text = "Players with a different card",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = FullRoundedShape,
                                    color = SurfaceContainerLow,
                                    border = BorderStroke(1.dp, OutlineVariant)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        listOf(1, 2, 3).forEach { count ->
                                            val selected = room.imposterCount == count
                                            Box(
                                                modifier = Modifier
                                                    .size(32.dp)
                                                    .clip(CircleShape)
                                                    .background(if (selected) Primary else Color.Transparent)
                                                    .clickable(enabled = isHost) {
                                                        scope.launch {
                                                            repository.updateSettings(
                                                                roomCode = room.roomCode,
                                                                imposterCount = count,
                                                                imposterKnowsRole = room.imposterKnowsRole,
                                                                imposterHintEnabled = room.imposterHintEnabled,
                                                                discussionTimerSeconds = room.discussionTimerSeconds,
                                                                poolCategory = room.poolCategory
                                                            )
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "$count",
                                                    style = MonoSmall,
                                                    color = if (selected) Color.White else OnSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 1.dp, color = OutlineVariant)

                            // Setting 2: Imposter Knows Role
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Imposter knows role",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnSurface
                                    )
                                    Text(
                                        text = "Show \"Imposter\" instead of another player",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = room.imposterKnowsRole,
                                    enabled = isHost,
                                    onCheckedChange = { checked ->
                                        scope.launch {
                                            repository.updateSettings(
                                                roomCode = room.roomCode,
                                                imposterCount = room.imposterCount,
                                                imposterKnowsRole = checked,
                                                imposterHintEnabled = room.imposterHintEnabled,
                                                discussionTimerSeconds = room.discussionTimerSeconds,
                                                poolCategory = room.poolCategory
                                            )
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = Tertiary,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = SurfaceContainerHigh,
                                        uncheckedBorderColor = OutlineVariant
                                    )
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = OutlineVariant)

                            // Setting 3: Hint for Imposter
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Hint for imposter",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnSurface
                                    )
                                    Text(
                                        text = "Reveal a subtle league or position clue",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Switch(
                                    checked = room.imposterHintEnabled,
                                    enabled = isHost,
                                    onCheckedChange = { checked ->
                                        scope.launch {
                                            repository.updateSettings(
                                                roomCode = room.roomCode,
                                                imposterCount = room.imposterCount,
                                                imposterKnowsRole = room.imposterKnowsRole,
                                                imposterHintEnabled = checked,
                                                discussionTimerSeconds = room.discussionTimerSeconds,
                                                poolCategory = room.poolCategory
                                            )
                                        }
                                    },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = Tertiary,
                                        uncheckedThumbColor = Color.White,
                                        uncheckedTrackColor = SurfaceContainerHigh,
                                        uncheckedBorderColor = OutlineVariant
                                    )
                                )
                            }

                            HorizontalDivider(thickness = 1.dp, color = OutlineVariant)

                            // Setting 4: Discussion Timer (None / 60s / 90s / 2m)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Discussion timer",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = OnSurface
                                        )
                                        Text(
                                            text = "Choose None to end whenever you want",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurfaceVariant
                                        )
                                    }
                                }

                                val timerOptions: List<Pair<String, Int?>> = listOf(
                                    "None" to null,
                                    "60s" to 60,
                                    "90s" to 90,
                                    "2m" to 120
                                )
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
                                        timerOptions.forEach { (label, seconds) ->
                                            val selected = room.discussionTimerSeconds == seconds
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clip(FullRoundedShape)
                                                    .background(if (selected) Primary else Color.Transparent)
                                                    .clickable(enabled = isHost) {
                                                        scope.launch {
                                                            repository.updateSettings(
                                                                roomCode = room.roomCode,
                                                                imposterCount = room.imposterCount,
                                                                imposterKnowsRole = room.imposterKnowsRole,
                                                                imposterHintEnabled = room.imposterHintEnabled,
                                                                discussionTimerSeconds = seconds,
                                                                poolCategory = room.poolCategory
                                                            )
                                                        }
                                                    }
                                                    .padding(vertical = 7.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MonoSmall,
                                                    color = if (selected) Color.White else OnSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(thickness = 1.dp, color = OutlineVariant)

                            // Setting 5: Player Pool (400 active & retired players)
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Player pool",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = OnSurface
                                    )
                                    Text(
                                        text = "400 footballers",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OnSurfaceVariant
                                    )
                                }

                                val categories = ImposterPoolCategory.entries
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    categories.chunked(2).forEach { rowCats ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            rowCats.forEach { cat ->
                                                val selected = room.poolCategory == cat
                                                Surface(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .clickable(enabled = isHost) {
                                                            scope.launch {
                                                                repository.updateSettings(
                                                                    roomCode = room.roomCode,
                                                                    imposterCount = room.imposterCount,
                                                                    imposterKnowsRole = room.imposterKnowsRole,
                                                                    imposterHintEnabled = room.imposterHintEnabled,
                                                                    discussionTimerSeconds = room.discussionTimerSeconds,
                                                                    poolCategory = cat
                                                                )
                                                            }
                                                        },
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = if (selected) Primary95 else SurfaceContainerLow,
                                                    border = BorderStroke(
                                                        width = 1.dp,
                                                        color = if (selected) Primary else OutlineVariant
                                                    )
                                                ) {
                                                    Text(
                                                        text = cat.label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (selected) Primary10 else OnSurfaceVariant,
                                                        textAlign = TextAlign.Center,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(vertical = 10.dp, horizontal = 8.dp)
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

            // Primary Start Game CTA (Host starts, guests wait)
            Box(modifier = Modifier.padding(top = AppSpacing.GutterMd)) {
                if (isHost) {
                    Button(
                        onClick = {
                            scope.launch {
                                isStarting = true
                                actionError = null
                                repository.startRound(room.roomCode)
                                    .onFailure { err ->
                                        actionError = err.localizedMessage ?: "Could not start game."
                                    }
                                isStarting = false
                            }
                        },
                        enabled = !isStarting && room.participants.size >= FindImposterRepository.MIN_PLAYERS,
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        if (isStarting) {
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
                                text = if (room.participants.size < FindImposterRepository.MIN_PLAYERS) {
                                    "Waiting for players (${room.participants.size}/${FindImposterRepository.MIN_PLAYERS} min)"
                                } else {
                                    "Start Game"
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = FullRoundedShape,
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Waiting for host to start the game...",
                                style = MaterialTheme.typography.labelLarge,
                                color = OnSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    } else {
        // =====================================================================
        // ACTIVE MATCH: SECRET REVEAL CARD + DISCUSSION & VOTING (HTML Demo 2)
        // =====================================================================
        val totalSeconds = room.discussionTimerSeconds
        var secondsLeft by remember(room.roundStartedAt, totalSeconds) {
            mutableIntStateOf(totalSeconds ?: 0)
        }

        LaunchedEffect(room.status, room.roundStartedAt, totalSeconds) {
            if (room.status != FindImposterRepository.STATUS_PLAYING || totalSeconds == null) {
                return@LaunchedEffect
            }
            while (true) {
                val elapsed = ((System.currentTimeMillis() - room.roundStartedAt) / 1000L).toInt()
                val remaining = (totalSeconds - elapsed).coerceAtLeast(0)
                secondsLeft = remaining
                if (remaining <= 0) break
                delay(500L)
            }
        }

        val amImposter = currentUid in room.imposterUids
        val myVote = room.votes[currentUid]

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(SurfaceBg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable {
                                if (isHost) {
                                    scope.launch { repository.returnToLobby(room.roomCode) }
                                } else {
                                    scope.launch {
                                        repository.leaveRoom(room.roomCode, currentUid)
                                        onLeaveRoom()
                                    }
                                }
                            },
                        shape = CircleShape,
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Back to room setup",
                                tint = OnSurface,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Find the Imposter",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                        Text(
                            text = "Round ${room.roundNumber} • Discussion",
                            style = MonoMedium,
                            color = OnSurface
                        )
                    }

                    Surface(
                        shape = FullRoundedShape,
                        color = Secondary95,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (totalSeconds != null) Icons.Rounded.Timer else Icons.Rounded.AllInclusive,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (totalSeconds != null) "${secondsLeft}s" else "No limit",
                                style = MonoSmall,
                                color = Secondary10
                            )
                        }
                    }
                }

                if (totalSeconds != null && totalSeconds > 0) {
                    LinearProgressIndicator(
                        progress = { (secondsLeft.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(FullRoundedShape),
                        color = if (secondsLeft <= 10) Error else Tertiary,
                        trackColor = SurfaceContainerHigh,
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.GutterMd))

            // Scrollable Match Body (LazyColumn to prevent folding on any screen)
            val voteCounts = remember(room.votes) {
                room.votes.values.groupingBy { it }.eachCount()
            }
            val participantRows = remember(room.participants) {
                room.participants.chunked(2)
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(bottom = AppSpacing.GutterMd),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                // 1. Secret Reveal Card (Tap to Peek / Hide)
                item {
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Your reveal card",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Text(
                            text = if (cardRevealed) "Tap to hide" else "Tap to peek",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                    }

                    SecretRevealCard(
                        revealed = cardRevealed,
                        amImposter = amImposter,
                        imposterKnowsRole = room.imposterKnowsRole,
                        imposterHintEnabled = room.imposterHintEnabled,
                        crewName = room.crewPlayerName,
                        crewSubtitle = room.crewPlayerSubtitle,
                        imposterDecoyName = room.imposterPlayerName,
                        imposterDecoySubtitle = room.imposterPlayerSubtitle,
                        imposterHint = room.imposterHintText,
                        onToggle = {
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            cardRevealed = !cardRevealed
                        }
                    )
                }
                }

                // 2. Vote the Imposter Header
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = AppSpacing.GutterXs),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Vote the imposter",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Box(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .background(Secondary95)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            val count = room.imposterUids.size.coerceAtLeast(1)
                            Text(
                                text = "$count ${if (count == 1) "imposter" else "imposters"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Secondary10
                            )
                        }
                    }
                }

                // 3. Vote Grid Rows (2 columns per LazyColumn row)
                items(participantRows) { rowParticipants ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                            ) {
                                rowParticipants.forEach { participant ->
                                    val isMe = participant.uid == currentUid
                                    val isVoted = myVote == participant.uid
                                    val votesOnPlayer = voteCounts[participant.uid] ?: 0
                                    val idx = room.participants.indexOfFirst { it.uid == participant.uid }
                                    val avatarColors = when {
                                        isMe -> Primary to Color.White
                                        idx % 3 == 1 -> Tertiary95 to Tertiary10
                                        idx % 3 == 2 -> Secondary95 to Secondary10
                                        else -> Primary95 to Primary10
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(18.dp))
                                            .clickable(enabled = !isMe && room.status == FindImposterRepository.STATUS_PLAYING) {
                                                hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                                scope.launch {
                                                    repository.castVote(
                                                        roomCode = room.roomCode,
                                                        voterUid = currentUid,
                                                        targetUid = participant.uid
                                                    )
                                                }
                                            },
                                        shape = RoundedCornerShape(18.dp),
                                        color = when {
                                            isVoted -> Primary95
                                            isMe -> SurfaceContainerLow
                                            else -> SurfaceContainerLowest
                                        },
                                        border = BorderStroke(
                                            width = if (isVoted) 2.dp else 1.dp,
                                            color = if (isVoted) Primary else OutlineVariant
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(AppSpacing.GutterMd),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            PlayerAvatar(
                                                uid = participant.uid,
                                                initials = participant.initials,
                                                backgroundColor = avatarColors.first,
                                                contentColor = avatarColors.second,
                                                size = 38.dp,
                                                borderColor = OutlineVariant,
                                                borderWidth = 1.dp
                                            )

                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = participant.displayName,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = OnSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = when {
                                                        isMe -> "You"
                                                        isVoted -> "Voted"
                                                        votesOnPlayer > 0 -> "$votesOnPlayer ${if (votesOnPlayer == 1) "vote" else "votes"}"
                                                        else -> "Tap to vote"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (isVoted) Primary else OnSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                                if (rowParticipants.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                }
            }

            // Footer CTA: Reveal Results (Host anytime, or anyone when timer hits 0 / unlimited)
            val canReveal = isHost || totalSeconds == null || secondsLeft == 0
            Box(modifier = Modifier.padding(top = AppSpacing.GutterMd)) {
                Button(
                    onClick = {
                        scope.launch { repository.revealResults(room.roomCode) }
                    },
                    enabled = canReveal && room.status == FindImposterRepository.STATUS_PLAYING,
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.HowToVote,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (canReveal) {
                            "Reveal Results (${room.votes.size}/${room.participants.size} voted)"
                        } else {
                            "Votes cast: ${room.votes.size}/${room.participants.size}"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Round Results Overlay
        if (room.status == FindImposterRepository.STATUS_RESULTS) {
            FindImposterResultsDialog(
                room = room,
                isHost = isHost,
                onPlayAnotherRound = {
                    scope.launch { repository.returnToLobby(room.roomCode) }
                },
                onBackToOnline = {
                    scope.launch {
                        repository.leaveRoom(room.roomCode, currentUid)
                        onLeaveRoom()
                    }
                }
            )
        }
    }

    // Invite Friends Dialog inside Lobby
    if (showInviteDialog) {
        val now = System.currentTimeMillis()
        val alreadyInvitedIds = invitedFriendExpiries.filterValues { it > now }.keys
        LobbyInviteFriendsDialog(
            friends = friends.filter { f -> room.participants.none { it.uid == f.id } },
            roomCode = room.roomCode,
            alreadyInvitedIds = alreadyInvitedIds,
            isSending = isSendingInvite,
            onDismiss = { showInviteDialog = false },
            onInvite = { friend ->
                if (isSendingInvite || friend.id in alreadyInvitedIds) return@LobbyInviteFriendsDialog
                scope.launch {
                    isSendingInvite = true
                    onInviteFriendToRoom(friend, room.roomCode)
                        .onSuccess {
                            invitedFriendExpiries = invitedFriendExpiries +
                                (friend.id to (System.currentTimeMillis() + com.stepan.stepball.model.GameInvite.INVITE_TTL_MS))
                        }
                        .onFailure { err ->
                            actionError = err.localizedMessage ?: "Could not invite friend."
                        }
                    isSendingInvite = false
                    showInviteDialog = false
                }
            }
        )
    }
}

@Composable
private fun SecretRevealCard(
    revealed: Boolean,
    amImposter: Boolean,
    imposterKnowsRole: Boolean,
    imposterHintEnabled: Boolean,
    crewName: String,
    crewSubtitle: String,
    imposterDecoyName: String,
    imposterDecoySubtitle: String,
    imposterHint: String,
    onToggle: () -> Unit
) {
    val showAsImposterCard = revealed && amImposter && imposterKnowsRole
    val showAsFootballerCard = revealed && (!amImposter || !imposterKnowsRole)

    val bgColor = when {
        showAsImposterCard -> Primary95
        showAsFootballerCard -> Tertiary95
        else -> SurfaceContainerLowest
    }
    val borderColor = when {
        showAsImposterCard -> Primary
        showAsFootballerCard -> Tertiary
        else -> Primary
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(bgColor)
            .clickable(onClick = onToggle)
    ) {
        // Dashed border when hidden, solid border when revealed
        Canvas(modifier = Modifier.matchParentSize()) {
            val stroke = if (!revealed) {
                Stroke(
                    width = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                )
            } else {
                Stroke(width = 2.dp.toPx())
            }
            drawRoundRect(
                color = borderColor,
                cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx()),
                style = stroke
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.GutterXl, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        when {
                            showAsImposterCard -> Primary
                            showAsFootballerCard -> Tertiary
                            else -> Primary95
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        showAsImposterCard -> Icons.Rounded.WarningAmber
                        showAsFootballerCard -> Icons.Rounded.SportsSoccer
                        else -> Icons.Rounded.Visibility
                    },
                    contentDescription = null,
                    tint = if (revealed) Color.White else Primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = when {
                        !revealed -> "Tap to reveal player"
                        showAsImposterCard -> "You are the Imposter"
                        amImposter -> imposterDecoyName
                        else -> crewName
                    },
                    style = HeadlineLgMobile,
                    color = OnSurface,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = when {
                        !revealed -> "Keep your screen hidden from nearby players"
                        showAsImposterCard -> if (imposterHintEnabled) {
                            "Hint: $imposterHint"
                        } else {
                            "Blend in without knowing the player (Tap to hide)"
                        }
                        amImposter -> "$imposterDecoySubtitle (Tap to hide)"
                        else -> "$crewSubtitle (Tap to hide)"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun FindImposterResultsDialog(
    room: FindImposterRoom,
    isHost: Boolean,
    onPlayAnotherRound: () -> Unit,
    onBackToOnline: () -> Unit
) {
    val imposterNames = room.participants
        .filter { it.uid in room.imposterUids }
        .map { it.displayName }
        .ifEmpty { listOf("Unknown") }

    val topVotedUid = computeMostVotedUid(room.votes)
    val imposterCaught = topVotedUid != null && topVotedUid in room.imposterUids
    val voteCounts = room.votes.values.groupingBy { it }.eachCount()

    val headline = if (imposterNames.size == 1) {
        "${imposterNames.first()} was the Imposter!"
    } else {
        "${imposterNames.joinToString(" & ")} were the Imposters!"
    }

    Dialog(
        onDismissRequest = {},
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
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(if (imposterCaught) Tertiary95 else Primary95),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = if (imposterCaught) Tertiary else Primary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .background(if (imposterCaught) Tertiary95 else Primary95)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = if (imposterCaught) "Crew Wins!" else "Imposter Wins!",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (imposterCaught) Tertiary10 else Primary10
                        )
                    }

                    Text(
                        text = headline,
                        style = HeadlineLgMobile,
                        color = OnSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (room.imposterKnowsRole) {
                            "Crew had ${room.crewPlayerName} • Imposter knew their role"
                        } else {
                            "Crew had ${room.crewPlayerName} • Imposter had ${room.imposterPlayerName}"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                if (voteCounts.isNotEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AppSpacing.GutterMd),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Vote breakdown",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                            voteCounts.entries.sortedByDescending { it.value }.forEach { (uid, count) ->
                                val name = room.participants.firstOrNull { it.uid == uid }?.displayName ?: "Player"
                                val wasImp = uid in room.imposterUids
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (wasImp) "$name (Imposter)" else name,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (wasImp) FontWeight.Bold else FontWeight.Normal,
                                        color = if (wasImp) Primary else OnSurface
                                    )
                                    Text(
                                        text = "$count ${if (count == 1) "vote" else "votes"}",
                                        style = MonoSmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                ) {
                    if (isHost) {
                        Button(
                            onClick = onPlayAnotherRound,
                            shape = FullRoundedShape,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Primary,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text("Play Another Round", style = MaterialTheme.typography.labelLarge)
                        }
                    } else {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = FullRoundedShape,
                            color = Secondary95
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "Waiting for host to start next round...",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Secondary10
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(FullRoundedShape)
                            .clickable(onClick = onBackToOnline),
                        shape = FullRoundedShape,
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Back to Online Play",
                                style = MaterialTheme.typography.labelLarge,
                                color = OnSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LobbyInviteFriendsDialog(
    friends: List<FriendEntry>,
    roomCode: String,
    alreadyInvitedIds: Set<String> = emptySet(),
    isSending: Boolean = false,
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
                            text = "Room $roomCode • Up to 8 players",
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
                    Text(
                        text = "All your friends are already here (or add friends by username in the Friends tab). You can also share code $roomCode with anyone!",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        friends.sortedByDescending { it.isOnline }.forEach { friend ->
                            val alreadyInvited = friend.id in alreadyInvitedIds
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable(enabled = !alreadyInvited && !isSending) {
                                        onInvite(friend)
                                    },
                                shape = RoundedCornerShape(14.dp),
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
                                        PlayerAvatar(
                                            uid = friend.id,
                                            photoData = friend.profilePhotoData,
                                            initials = friend.initials,
                                            backgroundColor = Primary95,
                                            contentColor = Primary10,
                                            size = 36.dp,
                                            showOnlineIndicator = true,
                                            isOnline = friend.isOnline
                                        )
                                        Column {
                                            Text(
                                                text = friend.displayName,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = OnSurface
                                            )
                                            Text(
                                                text = if (friend.isOnline) "@${friend.username} • Online" else "@${friend.username}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = if (friend.isOnline) Tertiary else OnSurfaceVariant
                                            )
                                        }
                                    }
                                    Surface(
                                        shape = FullRoundedShape,
                                        color = if (alreadyInvited) Tertiary95 else Primary
                                    ) {
                                        Text(
                                            text = if (alreadyInvited) "Invited" else "Invite",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (alreadyInvited) Tertiary10 else Color.White,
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

private fun computeMostVotedUid(votes: Map<String, String>): String? {
    if (votes.isEmpty()) return null
    val counts = votes.values.groupingBy { it }.eachCount()
    val maxVotes = counts.values.maxOrNull() ?: return null
    val top = counts.filterValues { it == maxVotes }.keys
    return if (top.size == 1) top.first() else null
}
