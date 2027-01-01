package com.stepan.stepball.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SportsSoccer
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.data.TikiTakaEngine
import com.stepan.stepball.data.TikiTakaOnlineRepository
import com.stepan.stepball.data.TikiTakaTrophies
import com.stepan.stepball.model.CriterionType
import com.stepan.stepball.model.GridCriterion
import com.stepan.stepball.model.GridPlayer
import com.stepan.stepball.model.StepCardUtility
import com.stepan.stepball.model.TikiTakaCell
import com.stepan.stepball.model.TikiTakaRoom
import com.stepan.stepball.ui.components.PlayerAvatar
import com.stepan.stepball.ui.components.ReportProblemButton
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Error
import com.stepan.stepball.ui.theme.ErrorContainer
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.HeadlineLgMobile
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.Outline
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.Surface as SurfaceBg
import com.stepan.stepball.ui.theme.SurfaceContainer
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TURN_DURATION_SECONDS = 60

@Composable
fun TikiTakaScreen(
    roomCode: String,
    currentUid: String,
    onlineRepository: TikiTakaOnlineRepository,
    scoutedPlayerKeys: Set<String> = emptySet(),
    onMatchXpEarned: (won: Boolean, draw: Boolean, xpEarned: Int) -> Unit,
    onH2HResult: (opponentUid: String, opponentName: String, opponentInitials: String, won: Boolean, draw: Boolean, matchKey: String) -> Unit = { _, _, _, _, _, _ -> },
    onLeaveRoom: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val hapticFeedback = LocalHapticFeedback.current

    var engine by remember { mutableStateOf<TikiTakaEngine?>(null) }
    LaunchedEffect(Unit) {
        engine = withContext(Dispatchers.IO) {
            TikiTakaEngine.getInstance(context)
        }
    }

    val roomState by remember(roomCode) {
        onlineRepository.observeRoom(roomCode)
    }.collectAsState(initial = null)

    var copiedCode by remember { mutableStateOf(false) }
    var activeCellIndex by remember { mutableStateOf<Int?>(null) }
    var confirmForfeit by remember { mutableStateOf(false) }
    var turnSecondsLeft by remember { mutableIntStateOf(TURN_DURATION_SECONDS) }
    var moveError by remember { mutableStateOf<String?>(null) }
    var recordedFinishKey by remember { mutableStateOf<String?>(null) }

    val room = roomState
    val myMark = room?.markFor(currentUid).orEmpty()
    val isPlaying = room?.status == TikiTakaOnlineRepository.STATUS_PLAYING
    val isWaiting = room?.status == TikiTakaOnlineRepository.STATUS_WAITING
    val isFinished = room?.status == TikiTakaOnlineRepository.STATUS_FINISHED
    val isMyTurn = isPlaying && myMark.isNotBlank() && room?.currentTurn == myMark

    // Countdown timer synced to room.turnStartedAt
    LaunchedEffect(room?.status, room?.currentTurn, room?.turnStartedAt) {
        if (room == null || room.status != TikiTakaOnlineRepository.STATUS_PLAYING) {
            turnSecondsLeft = TURN_DURATION_SECONDS
            return@LaunchedEffect
        }
        while (true) {
            val elapsedSec = ((System.currentTimeMillis() - room.turnStartedAt) / 1000L).toInt()
            val remaining = (TURN_DURATION_SECONDS - elapsedSec).coerceAtLeast(0)
            turnSecondsLeft = remaining
            if (remaining <= 0) {
                if (room.currentTurn == myMark) {
                    onlineRepository.timeoutTurn(room.roomCode, room.currentTurn)
                }
                break
            }
            delay(500L)
        }
    }

    // Record XP once per finished match round
    LaunchedEffect(room?.status, room?.winner, room?.turnStartedAt) {
        if (room != null && room.status == TikiTakaOnlineRepository.STATUS_FINISHED && myMark.isNotBlank()) {
            val key = "${room.roomCode}_${room.winner}_${room.turnStartedAt}"
            if (recordedFinishKey != key) {
                recordedFinishKey = key
                val won = room.winner == myMark
                val draw = room.winner == "DRAW"
                val xp = when {
                    won -> 45
                    draw -> 25
                    else -> 15
                }
                onMatchXpEarned(won, draw, xp)
                val oppUid = if (myMark == "X") room.guestUid else room.hostUid
                val oppName = if (myMark == "X") room.guestName else room.hostName
                val oppInitials = if (myMark == "X") room.guestInitials else room.hostInitials
                if (oppUid.isNotBlank() && oppUid != currentUid) {
                    onH2HResult(oppUid, oppName, oppInitials, won, draw, key)
                }
            }
        }
    }

    // Close picker if turn changed or game ended
    LaunchedEffect(isMyTurn, isFinished) {
        if (!isMyTurn || isFinished) {
            activeCellIndex = null
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // 1. Top Bar: Back Button + Centered Title + Copyable Room Code Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onLeaveRoom),
                shape = CircleShape,
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Leave match",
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
                    text = "Tiki Taka",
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

            ReportProblemButton(
                modeId = "tiki_taka",
                modeTitle = "Tiki Taka",
                questionSummary = if (room != null && room.rowHeaders.size >= 3 && room.colHeaders.size >= 3) {
                    "Room $roomCode | Rows: ${room.rowHeaders.joinToString(", ") { it.label }} | Cols: ${room.colHeaders.joinToString(", ") { it.label }}"
                } else {
                    "Room $roomCode"
                }
            )
        }

        // 2. Main Match Content
        if (room == null || engine == null || room.rowHeaders.size < 3 || room.colHeaders.size < 3) {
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
                        text = "Loading match room $roomCode...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(vertical = AppSpacing.GutterMd),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                // Player Matchup Row with centered VS badge
                item {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                    ) {
                        val xActive = isPlaying && room.currentTurn == "X"
                        val oActive = isPlaying && room.currentTurn == "O"

                        PlayerMatchCard(
                            uid = room.hostUid,
                            initials = room.hostInitials.ifBlank { "P1" },
                            name = room.hostName.ifBlank { "Host" },
                            roleLabel = if (myMark == "X") "You" else "Opponent",
                            mark = "X",
                            isActive = xActive,
                            isMe = myMark == "X",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )

                        PlayerMatchCard(
                            uid = room.guestUid,
                            initials = room.guestInitials.ifBlank { "?" },
                            name = room.guestName.ifBlank { "Waiting..." },
                            roleLabel = when {
                                room.guestUid.isBlank() -> "Share $roomCode"
                                myMark == "O" -> "You"
                                else -> "Opponent"
                            },
                            mark = "O",
                            isActive = oActive,
                            isMe = myMark == "O",
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }

                    // Centered VS pill
                    Surface(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(32.dp),
                        shape = CircleShape,
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariant),
                        shadowElevation = 2.dp
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "VS",
                                style = MonoSmall,
                                color = Primary
                            )
                        }
                    }
                }
                }

                // Turn Indicator + Countdown Timer + Thin Progress Bar
                item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            isWaiting -> Secondary
                                            isMyTurn -> Tertiary
                                            else -> Outline
                                        }
                                    )
                            )
                            Text(
                                text = when {
                                    isWaiting -> "Waiting for opponent to join..."
                                    isFinished -> "Match finished"
                                    isMyTurn -> "Your Turn"
                                    else -> "Opponent's Turn"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = OnSurface
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${turnSecondsLeft}s",
                                style = MonoSmall,
                                color = Secondary10
                            )
                        }
                    }

                    LinearProgressIndicator(
                        progress = { (turnSecondsLeft.toFloat() / TURN_DURATION_SECONDS.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(FullRoundedShape),
                        color = if (turnSecondsLeft <= 10 && isPlaying) Error else Tertiary,
                        trackColor = SurfaceContainerHigh,
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )

                    val bannerText = moveError ?: room.lastEvent.takeIf { it.isNotBlank() }
                    if (bannerText != null) {
                        Text(
                            text = bannerText,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (moveError != null) Error else OnSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                }

                // 4x4 Football 3x3 Grid Matrix
                item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Header Row: Corner + 3 Column Headers
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier
                                .width(72.dp)
                                .fillMaxHeight(),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceContainerLow,
                            border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.6f))
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SportsSoccer,
                                    contentDescription = null,
                                    tint = Outline,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        room.colHeaders.forEach { col ->
                            GridHeaderTile(
                                criterion = col,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                    }

                    // 3 Playable Rows
                    for (rowIdx in 0 until 3) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            GridHeaderTile(
                                criterion = room.rowHeaders[rowIdx],
                                modifier = Modifier
                                    .width(72.dp)
                                    .fillMaxHeight()
                            )

                            for (colIdx in 0 until 3) {
                                val cellIndex = rowIdx * 3 + colIdx
                                val cell = room.cells.getOrNull(cellIndex) ?: TikiTakaCell()
                                val canTap = isMyTurn && cell.mark.isBlank()
                                TikiTakaGridCell(
                                    cell = cell,
                                    canTap = canTap,
                                    onClick = {
                                        hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                        moveError = null
                                        activeCellIndex = cellIndex
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                )
                            }
                        }
                    }
                }
                }

                // 3. Footer: Subtle Forfeit -> Confirm Forfeit (scrolls smoothly with board)
                item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = AppSpacing.GutterSm, bottom = AppSpacing.GutterMd),
                    contentAlignment = Alignment.Center
                ) {
                    if (!confirmForfeit) {
                        Surface(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .clickable(enabled = isPlaying || isWaiting) {
                                    if (isWaiting && room.hostUid == currentUid) {
                                        scope.launch {
                                            onlineRepository.cancelWaitingRoom(room.roomCode, currentUid)
                                            onLeaveRoom()
                                        }
                                    } else {
                                        confirmForfeit = true
                                    }
                                },
                            shape = FullRoundedShape,
                            color = Color.Transparent
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = OnSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isWaiting) "Cancel Room" else "Forfeit",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OnSurfaceVariant
                                )
                            }
                        }
                    } else {
                        Surface(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .clickable {
                                    scope.launch {
                                        onlineRepository.forfeitRoom(room.roomCode, currentUid)
                                        confirmForfeit = false
                                    }
                                },
                            shape = FullRoundedShape,
                            color = ErrorContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Flag,
                                    contentDescription = null,
                                    tint = Error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Confirm Forfeit",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Error
                                )
                            }
                        }
                    }
                }
                }
            }
        }
    }

    // Player Search & Selection Bottom Sheet Dialog
    val selectedCell = activeCellIndex
    val activeEngine = engine
    if (selectedCell != null &&
        selectedCell in 0..8 &&
        room != null &&
        room.rowHeaders.size >= 3 &&
        room.colHeaders.size >= 3 &&
        activeEngine != null
    ) {
        val rowCrit = room.rowHeaders[selectedCell / 3]
        val colCrit = room.colHeaders[selectedCell % 3]
        val usedNames = room.cells.mapNotNull { it.playerName.takeIf { n -> n.isNotBlank() } }.toSet()

        PlayerPickerDialog(
            rowCriterion = rowCrit,
            colCriterion = colCrit,
            engine = activeEngine,
            usedPlayerNames = usedNames,
            scoutedPlayerKeys = scoutedPlayerKeys,
            turnSecondsLeft = turnSecondsLeft,
            onDismiss = { activeCellIndex = null },
            onPlayerSelected = { player ->
                hapticFeedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
                activeCellIndex = null
                scope.launch {
                    onlineRepository.submitMove(
                        roomCode = room.roomCode,
                        uid = currentUid,
                        cellIndex = selectedCell,
                        chosenPlayer = player,
                        engine = activeEngine
                    ).onFailure { err ->
                        moveError = err.localizedMessage ?: "Invalid move."
                    }
                }
            }
        )
    }

    // Match Summary Overlay (Win / Loss / Draw)
    if (isFinished && room != null && activeEngine != null) {
        MatchSummaryDialog(
            room = room,
            myMark = myMark,
            onPlayAgain = {
                scope.launch {
                    onlineRepository.resetRoomWithNewBoard(room.roomCode, activeEngine)
                }
            },
            onBackHome = onLeaveRoom
        )
    }
}

@Composable
private fun PlayerMatchCard(
    uid: String,
    initials: String,
    name: String,
    roleLabel: String,
    mark: String,
    isActive: Boolean,
    isMe: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.alpha(if (isActive) 1f else 0.78f),
        shape = RoundedCornerShape(18.dp),
        color = if (isActive) SurfaceContainerLowest else SurfaceContainerLow,
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) Primary else OutlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                PlayerAvatar(
                    uid = uid.takeIf { it.isNotBlank() },
                    initials = initials,
                    backgroundColor = if (mark == "X") Primary else Secondary95,
                    contentColor = if (mark == "X") Color.White else Secondary10,
                    size = 36.dp,
                    borderColor = OutlineVariant,
                    borderWidth = 1.dp,
                    textStyle = MaterialTheme.typography.labelSmall
                )

                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (mark == "X") Primary95 else Tertiary95),
                    contentAlignment = Alignment.Center
                ) {
                    MarkGlyph(
                        mark = mark,
                        color = if (mark == "X") Primary else Tertiary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = roleLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMe) Primary else OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun GridHeaderTile(
    criterion: GridCriterion,
    modifier: Modifier = Modifier
) {
    val isTrophy = criterion.type == CriterionType.TROPHY
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = if (isTrophy) Secondary95.copy(alpha = 0.65f) else SurfaceContainerLowest,
        border = BorderStroke(1.dp, if (isTrophy) Secondary.copy(alpha = 0.45f) else OutlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
        ) {
            when (criterion.type) {
                CriterionType.NATION -> {
                    NationFlagGlyph(
                        nation = criterion.value,
                        modifier = Modifier
                            .size(width = 24.dp, height = 16.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .border(0.5.dp, OutlineVariant, RoundedCornerShape(3.dp))
                    )
                }
                CriterionType.TROPHY -> {
                    TrophyGlyph(
                        trophy = criterion.value,
                        modifier = Modifier.size(22.dp)
                    )
                }
                CriterionType.CLUB -> {
                    Image(
                        painter = painterResource(id = TikiTakaEngine.clubIconRes(criterion.value)),
                        contentDescription = criterion.label,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            Text(
                text = criterion.label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.5.sp,
                lineHeight = 12.sp,
                fontWeight = if (isTrophy) FontWeight.Bold else FontWeight.Medium,
                color = if (isTrophy) Secondary10 else OnSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Distinct simplified geometric trophy glyphs for Trophy grid headers.
 */
@Composable
private fun TrophyGlyph(
    trophy: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val gold = Color(0xFFD4A017)
        val goldLight = Color(0xFFFFD54F)
        val silver = Color(0xFFB0BEC5)
        val silverLight = Color(0xFFECEFF1)
        val darkMetal = Color(0xFF455A64)

        when (trophy) {
            "World Cup" -> {
                // Golden globe top + tapered sculptural body + malachite green base bands
                drawCircle(color = goldLight, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.28f))
                drawCircle(color = gold, radius = w * 0.26f, center = Offset(w * 0.50f, h * 0.28f), style = Stroke(width = w * 0.06f))
                val stem = Path().apply {
                    moveTo(w * 0.36f, h * 0.44f)
                    lineTo(w * 0.64f, h * 0.44f)
                    lineTo(w * 0.58f, h * 0.78f)
                    lineTo(w * 0.42f, h * 0.78f)
                    close()
                }
                drawPath(stem, gold)
                drawRect(Color(0xFF1B5E20), Offset(w * 0.28f, h * 0.78f), Size(w * 0.44f, h * 0.08f))
                drawRect(gold, Offset(w * 0.24f, h * 0.86f), Size(w * 0.52f, h * 0.10f))
            }
            "Champions League" -> {
                // Iconic silver "Big Ears" cup
                val cup = Path().apply {
                    moveTo(w * 0.28f, h * 0.16f)
                    lineTo(w * 0.72f, h * 0.16f)
                    lineTo(w * 0.60f, h * 0.64f)
                    lineTo(w * 0.40f, h * 0.64f)
                    close()
                }
                drawPath(cup, silverLight)
                drawPath(cup, darkMetal, style = Stroke(width = w * 0.05f))
                // Big curved handles
                val leftEar = Path().apply {
                    moveTo(w * 0.30f, h * 0.22f)
                    cubicTo(w * 0.06f, h * 0.18f, w * 0.06f, h * 0.54f, w * 0.36f, h * 0.54f)
                }
                val rightEar = Path().apply {
                    moveTo(w * 0.70f, h * 0.22f)
                    cubicTo(w * 0.94f, h * 0.18f, w * 0.94f, h * 0.54f, w * 0.64f, h * 0.54f)
                }
                drawPath(leftEar, silver, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
                drawPath(rightEar, silver, style = Stroke(width = w * 0.09f, cap = StrokeCap.Round))
                drawRect(silver, Offset(w * 0.44f, h * 0.64f), Size(w * 0.12f, h * 0.18f))
                drawRect(darkMetal, Offset(w * 0.28f, h * 0.82f), Size(w * 0.44f, h * 0.12f))
            }
            "Ballon d'Or" -> {
                // Golden football on pedestal
                drawCircle(color = goldLight, radius = w * 0.30f, center = Offset(w * 0.50f, h * 0.38f))
                drawCircle(color = gold, radius = w * 0.30f, center = Offset(w * 0.50f, h * 0.38f), style = Stroke(width = w * 0.07f))
                drawCircle(color = Color(0xFFB8860B), radius = w * 0.09f, center = Offset(w * 0.50f, h * 0.38f))
                val base = Path().apply {
                    moveTo(w * 0.32f, h * 0.70f)
                    lineTo(w * 0.68f, h * 0.70f)
                    lineTo(w * 0.78f, h * 0.92f)
                    lineTo(w * 0.22f, h * 0.92f)
                    close()
                }
                drawPath(base, Color(0xFF8D6E63))
                drawRect(gold, Offset(w * 0.36f, h * 0.76f), Size(w * 0.28f, h * 0.08f))
            }
            "Euro" -> {
                // Silver Henri Delaunay amphora trophy with blue ribbon accent
                val amphora = Path().apply {
                    moveTo(w * 0.34f, h * 0.14f)
                    lineTo(w * 0.66f, h * 0.14f)
                    lineTo(w * 0.70f, h * 0.48f)
                    lineTo(w * 0.56f, h * 0.72f)
                    lineTo(w * 0.44f, h * 0.72f)
                    lineTo(w * 0.30f, h * 0.48f)
                    close()
                }
                drawPath(amphora, silverLight)
                drawPath(amphora, Color(0xFF1565C0), style = Stroke(width = w * 0.055f))
                drawRect(Color(0xFF1565C0), Offset(w * 0.34f, h * 0.34f), Size(w * 0.32f, h * 0.08f))
                drawRect(silver, Offset(w * 0.44f, h * 0.72f), Size(w * 0.12f, h * 0.10f))
                drawRect(darkMetal, Offset(w * 0.30f, h * 0.82f), Size(w * 0.40f, h * 0.12f))
            }
            "Copa América" -> {
                // Classic silver chalice on tiered warm wood base
                val chalice = Path().apply {
                    moveTo(w * 0.26f, h * 0.16f)
                    lineTo(w * 0.74f, h * 0.16f)
                    lineTo(w * 0.62f, h * 0.56f)
                    lineTo(w * 0.38f, h * 0.56f)
                    close()
                }
                drawPath(chalice, silverLight)
                drawPath(chalice, darkMetal, style = Stroke(width = w * 0.05f))
                drawRect(silver, Offset(w * 0.44f, h * 0.56f), Size(w * 0.12f, h * 0.14f))
                drawRect(Color(0xFF6D4C41), Offset(w * 0.28f, h * 0.70f), Size(w * 0.44f, h * 0.10f))
                drawRect(Color(0xFF4E342E), Offset(w * 0.20f, h * 0.80f), Size(w * 0.60f, h * 0.14f))
            }
            else -> {
                // Premier League crowned trophy with royal purple ribbon
                val crown = Path().apply {
                    moveTo(w * 0.28f, h * 0.28f)
                    lineTo(w * 0.34f, h * 0.12f)
                    lineTo(w * 0.50f, h * 0.22f)
                    lineTo(w * 0.66f, h * 0.12f)
                    lineTo(w * 0.72f, h * 0.28f)
                    close()
                }
                drawPath(crown, gold)
                val body = Path().apply {
                    moveTo(w * 0.30f, h * 0.28f)
                    lineTo(w * 0.70f, h * 0.28f)
                    lineTo(w * 0.60f, h * 0.72f)
                    lineTo(w * 0.40f, h * 0.72f)
                    close()
                }
                drawPath(body, silverLight)
                drawPath(body, Color(0xFF38003C), style = Stroke(width = w * 0.05f))
                drawRect(Color(0xFF38003C), Offset(w * 0.26f, h * 0.72f), Size(w * 0.48f, h * 0.20f))
                drawRect(goldLight, Offset(w * 0.34f, h * 0.78f), Size(w * 0.32f, h * 0.08f))
            }
        }
    }
}

@Composable
private fun TikiTakaGridCell(
    cell: TikiTakaCell,
    canTap: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = canTap, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(1.dp, OutlineVariant)
    ) {
        if (cell.mark.isNotBlank()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterVertically)
            ) {
                MarkGlyph(
                    mark = cell.mark,
                    color = if (cell.mark == "X") Primary else Tertiary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = cell.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 11.sp,
                    lineHeight = 13.sp,
                    color = OnSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MarkGlyph(
    mark: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val stroke = size.minDimension * 0.14f
        if (mark == "X") {
            val pad = size.minDimension * 0.18f
            drawLine(
                color = color,
                start = Offset(pad, pad),
                end = Offset(size.width - pad, size.height - pad),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(size.width - pad, pad),
                end = Offset(pad, size.height - pad),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        } else {
            drawCircle(
                color = color,
                radius = size.minDimension * 0.34f,
                style = Stroke(width = stroke)
            )
        }
    }
}

@Composable
private fun PlayerPickerDialog(
    rowCriterion: GridCriterion,
    colCriterion: GridCriterion,
    engine: TikiTakaEngine,
    usedPlayerNames: Set<String>,
    scoutedPlayerKeys: Set<String>,
    turnSecondsLeft: Int,
    onDismiss: () -> Unit,
    onPlayerSelected: (GridPlayer) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val searchFocusRequester = remember { FocusRequester() }
    val suggestions = remember(query, usedPlayerNames) {
        engine.searchPlayers(query = query, usedPlayerNames = usedPlayerNames, limit = 30)
    }

    LaunchedEffect(Unit) {
        runCatching { searchFocusRequester.requestFocus() }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .clickable(onClick = onDismiss)
                .padding(horizontal = AppSpacing.GutterMd, vertical = AppSpacing.GutterMd),
            contentAlignment = Alignment.TopCenter
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) {},
                shape = RoundedCornerShape(24.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.GutterLg),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .background(Secondary95)
                                .padding(horizontal = 12.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = "${TikiTakaTrophies.displayPromptLabel(rowCriterion)} × ${TikiTakaTrophies.displayPromptLabel(colCriterion)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Secondary10
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .background(if (turnSecondsLeft <= 10) ErrorContainer else Secondary95)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    tint = if (turnSecondsLeft <= 10) Error else Secondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${turnSecondsLeft}s",
                                    style = MonoSmall,
                                    color = if (turnSecondsLeft <= 10) Error else Secondary10
                                )
                            }

                            Surface(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable(onClick = onDismiss),
                                shape = CircleShape,
                                color = SurfaceContainerLow
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close player search",
                                        tint = OnSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                        },
                        placeholder = {
                            Text(
                                text = "Search footballer...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceVariant
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = SurfaceContainerLow,
                            unfocusedContainerColor = SurfaceContainerLow,
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = OutlineVariant,
                            cursorColor = Primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(searchFocusRequester)
                    )

                    if (query.trim().length < 2) {
                        Text(
                            text = "Type at least 2 letters to search and select a footballer.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else if (suggestions.isEmpty()) {
                        Text(
                            text = "No matching footballers found.",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .heightIn(max = 260.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(suggestions, key = { it.name }) { player ->
                                val isScouted = StepCardUtility.isPlayerScouted(player.name, scoutedPlayerKeys)
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { onPlayerSelected(player) },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isScouted) Secondary95.copy(alpha = 0.55f) else SurfaceContainerLow,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isScouted) Color(0xFFC68A1E) else OutlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = player.name,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = OnSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            if (isScouted) {
                                                Surface(
                                                    shape = FullRoundedShape,
                                                    color = Color(0xFFF4CA64)
                                                ) {
                                                    Text(
                                                        text = "★ Scouted",
                                                        style = MonoSmall,
                                                        color = Color(0xFF2B1800),
                                                        maxLines = 1,
                                                        softWrap = false,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Select",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Primary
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

@Composable
private fun MatchSummaryDialog(
    room: TikiTakaRoom,
    myMark: String,
    onPlayAgain: () -> Unit,
    onBackHome: () -> Unit
) {
    val iWon = room.winner == myMark
    val isDraw = room.winner == "DRAW"
    val winnerName = if (room.winner == "X") room.hostName else room.guestName

    val badgeBg = when {
        iWon -> Tertiary95
        isDraw -> Secondary95
        else -> Primary95
    }
    val badgeTint = when {
        iWon -> Tertiary
        isDraw -> Secondary
        else -> Primary
    }
    val title = when {
        iWon -> "You Win!"
        isDraw -> "Draw Match"
        else -> "${winnerName.ifBlank { "Opponent" }} Wins"
    }
    val xpLabel = when {
        iWon -> "+45 XP"
        isDraw -> "+25 XP"
        else -> "+15 XP"
    }
    val subtitle = "$xpLabel • ${room.winReason.ifBlank { "Good match" }}"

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
                        .background(badgeBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isDraw) Icons.Rounded.Handshake else Icons.Rounded.EmojiEvents,
                        contentDescription = null,
                        tint = badgeTint,
                        modifier = Modifier.size(28.dp)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = title,
                        style = HeadlineLgMobile,
                        color = OnSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                ) {
                    Button(
                        onClick = onPlayAgain,
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text(text = "Play Again", style = MaterialTheme.typography.labelLarge)
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(FullRoundedShape)
                            .clickable(onClick = onBackHome),
                        shape = FullRoundedShape,
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "Back to Online",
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

/**
 * Clean geometric nation flags drawn via Compose Canvas (matching the HTML demo).
 */
@Composable
private fun NationFlagGlyph(
    nation: String,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (nation) {
            "Spain" -> {
                drawRect(Color(0xFFC60B1E), Offset(0f, 0f), Size(w, h * 0.25f))
                drawRect(Color(0xFFFFC400), Offset(0f, h * 0.25f), Size(w, h * 0.5f))
                drawRect(Color(0xFFC60B1E), Offset(0f, h * 0.75f), Size(w, h * 0.25f))
            }
            "Brazil" -> {
                drawRect(Color(0xFF009C3B))
                val diamond = Path().apply {
                    moveTo(w / 2f, h * 0.12f)
                    lineTo(w * 0.88f, h / 2f)
                    lineTo(w / 2f, h * 0.88f)
                    lineTo(w * 0.12f, h / 2f)
                    close()
                }
                drawPath(diamond, Color(0xFFFFDF00))
                drawCircle(Color(0xFF002776), radius = h * 0.2f, center = Offset(w / 2f, h / 2f))
            }
            "France" -> {
                drawRect(Color(0xFF0055A4), Offset(0f, 0f), Size(w / 3f, h))
                drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFEF4135), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
            }
            "Italy" -> {
                drawRect(Color(0xFF009246), Offset(0f, 0f), Size(w / 3f, h))
                drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFCE2B37), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
            }
            "England" -> {
                drawRect(Color.White)
                drawRect(Color(0xFFCE1124), Offset(w * 0.42f, 0f), Size(w * 0.16f, h))
                drawRect(Color(0xFFCE1124), Offset(0f, h * 0.38f), Size(w, h * 0.24f))
            }
            "Argentina" -> {
                drawRect(Color(0xFF75AADB), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFF75AADB), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
                drawCircle(Color(0xFFF6B40E), radius = h * 0.12f, center = Offset(w / 2f, h / 2f))
            }
            "Germany" -> {
                drawRect(Color(0xFF111111), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color(0xFFDD0000), Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFFFCE00), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
            }
            "Portugal" -> {
                drawRect(Color(0xFF006600), Offset(0f, 0f), Size(w * 0.4f, h))
                drawRect(Color(0xFFFF0000), Offset(w * 0.4f, 0f), Size(w * 0.6f, h))
                drawCircle(Color(0xFFFFCC00), radius = h * 0.18f, center = Offset(w * 0.4f, h / 2f))
            }
            "Netherlands" -> {
                drawRect(Color(0xFFAE1C28), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFF21468B), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
            }
            "Belgium" -> {
                drawRect(Color(0xFF111111), Offset(0f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFFDDA24), Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFEF3340), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
            }
            "Croatia" -> {
                drawRect(Color(0xFFFF0000), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFF171796), Offset(0f, 2f * h / 3f), Size(w, h / 3f))
                drawRect(Color(0xFFFF0000), Offset(w * 0.42f, h * 0.34f), Size(w * 0.16f, h * 0.32f))
            }
            "Uruguay" -> {
                drawRect(Color.White)
                drawRect(Color(0xFF0038A8), Offset(0f, h * 0.25f), Size(w, h * 0.15f))
                drawRect(Color(0xFF0038A8), Offset(0f, h * 0.55f), Size(w, h * 0.15f))
                drawRect(Color(0xFF0038A8), Offset(0f, h * 0.85f), Size(w, h * 0.15f))
                drawRect(Color.White, Offset(0f, 0f), Size(w * 0.38f, h * 0.5f))
                drawCircle(Color(0xFFFCD116), radius = h * 0.14f, center = Offset(w * 0.19f, h * 0.25f))
            }
            "Colombia" -> {
                drawRect(Color(0xFFFCD116), Offset(0f, 0f), Size(w, h * 0.5f))
                drawRect(Color(0xFF003893), Offset(0f, h * 0.5f), Size(w, h * 0.25f))
                drawRect(Color(0xFFCE1126), Offset(0f, h * 0.75f), Size(w, h * 0.25f))
            }
            "Morocco" -> {
                drawRect(Color(0xFFC1272D))
                drawCircle(Color(0xFF006233), radius = h * 0.2f, center = Offset(w / 2f, h / 2f))
            }
            "Senegal" -> {
                drawRect(Color(0xFF00853F), Offset(0f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFFDEF42), Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFFE31B23), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
                drawCircle(Color(0xFF00853F), radius = h * 0.12f, center = Offset(w / 2f, h / 2f))
            }
            "Nigeria" -> {
                drawRect(Color(0xFF008751), Offset(0f, 0f), Size(w / 3f, h))
                drawRect(Color.White, Offset(w / 3f, 0f), Size(w / 3f, h))
                drawRect(Color(0xFF008751), Offset(2f * w / 3f, 0f), Size(w / 3f, h))
            }
            "Serbia" -> {
                drawRect(Color(0xFFC6363C), Offset(0f, 0f), Size(w, h / 3f))
                drawRect(Color(0xFF0C4076), Offset(0f, h / 3f), Size(w, h / 3f))
                drawRect(Color.White, Offset(0f, 2f * h / 3f), Size(w, h / 3f))
            }
            "Denmark" -> {
                drawRect(Color(0xFFC60C30))
                drawRect(Color.White, Offset(w * 0.30f, 0f), Size(w * 0.14f, h))
                drawRect(Color.White, Offset(0f, h * 0.40f), Size(w, h * 0.20f))
            }
            "Switzerland" -> {
                drawRect(Color(0xFFFF0000))
                drawRect(Color.White, Offset(w * 0.42f, h * 0.2f), Size(w * 0.16f, h * 0.6f))
                drawRect(Color.White, Offset(w * 0.28f, h * 0.4f), Size(w * 0.44f, h * 0.2f))
            }
            "Türkiye" -> {
                drawRect(Color(0xFFE30A17))
                drawCircle(Color.White, radius = h * 0.24f, center = Offset(w * 0.42f, h / 2f))
                drawCircle(Color(0xFFE30A17), radius = h * 0.19f, center = Offset(w * 0.47f, h / 2f))
            }
            else -> {
                drawRect(Color(0xFF005629))
            }
        }
    }
}
