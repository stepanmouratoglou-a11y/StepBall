package com.stepan.stepball.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.data.OnlineQuizDuelRepository
import com.stepan.stepball.data.QuizDuelRoom
import com.stepan.stepball.model.onlineGameModes
import com.stepan.stepball.ui.components.FloatingEmojiReactionOverlay
import com.stepan.stepball.ui.components.PlayerAvatar
import com.stepan.stepball.ui.components.PulsingRadarIndicator
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.HeadlineLgMobile
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.Surface as SurfaceBg
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Reuses all existing offline quiz screens as live 1v1 online duels with a shared random seed,
 * live opponent score HUD, quick emoji reactions, speed tiebreaker, and H2H stat reporting.
 */
@Composable
fun OnlineQuizDuelScreen(
    roomCode: String,
    currentUid: String,
    currentUserName: String,
    repository: OnlineQuizDuelRepository,
    onDuelFinished: (
        modeId: String,
        opponentUid: String,
        opponentName: String,
        opponentInitials: String,
        won: Boolean,
        draw: Boolean,
        xpEarned: Int,
        matchKey: String
    ) -> Unit,
    onLeaveRoom: () -> Unit,
    scoutedPlayerKeys: Set<String> = emptySet(),
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val clipboardManager = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current

    val roomState by remember(roomCode) {
        repository.observeRoom(roomCode)
    }.collectAsState(initial = null)

    var copiedCode by remember { mutableStateOf(false) }
    var recordedFinishKey by remember { mutableStateOf<String?>(null) }
    var activeToastReaction by remember { mutableStateOf<String?>(null) }

    val room = roomState
    val modeMeta = remember(room?.modeId) {
        onlineGameModes.find { it.id == room?.modeId }
    }

    // Floating opponent reaction toast
    LaunchedEffect(room?.lastReactionAt, room?.lastReactionFromUid) {
        if (room != null &&
            room.lastReactionEmoji.isNotBlank() &&
            room.lastReactionAt > 0L &&
            System.currentTimeMillis() - room.lastReactionAt < 5000L &&
            room.lastReactionFromUid != currentUid
        ) {
            activeToastReaction = "${room.lastReactionFromName.substringBefore(" ")} ${room.lastReactionEmoji}"
            delay(2500L)
            activeToastReaction = null
        }
    }

    // Record XP and H2H once per finished round
    LaunchedEffect(room?.status, room?.roundNumber, room?.winnerUid) {
        if (room != null && room.status == OnlineQuizDuelRepository.STATUS_FINISHED) {
            val matchKey = "${room.roomCode}_r${room.roundNumber}_${room.startedAt}"
            if (recordedFinishKey != matchKey) {
                recordedFinishKey = matchKey
                val won = room.winnerUid == currentUid
                val draw = room.winnerUid == "DRAW"
                val baseXp = modeMeta?.xpReward ?: 100
                val xp = when {
                    won -> baseXp
                    draw -> (baseXp * 0.6f).toInt()
                    else -> (baseXp * 0.35f).toInt()
                }
                val oppUid = room.opponentUid(currentUid)
                if (oppUid.isNotBlank()) {
                    onDuelFinished(
                        room.modeId,
                        oppUid,
                        room.opponentName(currentUid),
                        room.opponentInitials(currentUid),
                        won,
                        draw,
                        xp,
                        matchKey
                    )
                }
            }
        }
    }

    if (room == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(SurfaceBg),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                CircularProgressIndicator(color = Primary)
                Text(
                    text = "Connecting to duel $roomCode...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )
            }
        }
        return
    }

    val isHost = room.isHost(currentUid)
    val totalQuestionsForMode = when (room.modeId) {
        "mixed" -> 15
        "top_5" -> 5
        else -> 10
    }
    val myFinished = if (isHost) room.hostFinished else room.guestFinished
    val myCorrect = if (isHost) room.hostCorrect else room.guestCorrect
    val myAnswered = if (isHost) room.hostAnswered else room.guestAnswered
    val oppCorrect = if (isHost) room.guestCorrect else room.hostCorrect
    val oppAnswered = if (isHost) room.guestAnswered else room.hostAnswered
    val oppUid = room.opponentUid(currentUid)
    val oppName = room.opponentName(currentUid).ifBlank { "Opponent" }
    val oppInitials = room.opponentInitials(currentUid).ifBlank { oppName.take(2).uppercase() }
    val myInitials = (if (isHost) room.hostInitials else room.guestInitials).ifBlank {
        currentUserName.take(2).uppercase()
    }

    Box(modifier = Modifier.fillMaxSize()) {
    when {
        room.status == OnlineQuizDuelRepository.STATUS_WAITING -> {
            DuelWaitingLobby(
                roomCode = room.roomCode,
                modeTitle = modeMeta?.title ?: "Quiz Duel",
                copiedCode = copiedCode,
                onCopyCode = {
                    clipboardManager.setText(AnnotatedString(room.roomCode))
                    copiedCode = true
                    scope.launch {
                        delay(1500L)
                        copiedCode = false
                    }
                },
                onBackClick = onLeaveRoom,
                modifier = modifier
            )
        }

        room.status == OnlineQuizDuelRepository.STATUS_PLAYING && !myFinished -> {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .background(SurfaceBg)
            ) {
                // Live 1v1 Rivalry HUD + Quick Reactions pinned cleanly above the reused quiz
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = AppSpacing.PageMargin, vertical = 6.dp),
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlayerAvatar(
                                    uid = currentUid,
                                    initials = myInitials,
                                    backgroundColor = Primary,
                                    contentColor = Color.White,
                                    size = 32.dp,
                                    borderColor = Primary,
                                    borderWidth = 1.5.dp,
                                    textStyle = MaterialTheme.typography.labelSmall
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "You • $myCorrect pts",
                                        style = MonoSmall,
                                        color = Primary
                                    )
                                    LinearProgressIndicator(
                                        progress = { (myAnswered / totalQuestionsForMode.toFloat()).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 3.dp)
                                            .height(5.dp)
                                            .clip(FullRoundedShape),
                                        color = Primary,
                                        trackColor = SurfaceContainerHigh,
                                        strokeCap = StrokeCap.Round,
                                        gapSize = 0.dp,
                                        drawStopIndicator = {}
                                    )
                                }
                            }

                            Text(
                                text = "VS",
                                style = MonoSmall,
                                color = OnSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )

                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    Text(
                                        text = "${oppName.substringBefore(" ")} • $oppCorrect pts",
                                        style = MonoSmall,
                                        color = Tertiary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    LinearProgressIndicator(
                                        progress = { (oppAnswered / totalQuestionsForMode.toFloat()).coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 3.dp)
                                            .height(5.dp)
                                            .clip(FullRoundedShape),
                                        color = Tertiary,
                                        trackColor = SurfaceContainerHigh,
                                        strokeCap = StrokeCap.Round,
                                        gapSize = 0.dp,
                                        drawStopIndicator = {}
                                    )
                                }
                                PlayerAvatar(
                                    uid = oppUid.takeIf { it.isNotBlank() },
                                    initials = oppInitials,
                                    backgroundColor = Tertiary95,
                                    contentColor = Tertiary10,
                                    size = 32.dp,
                                    borderColor = Tertiary,
                                    borderWidth = 1.5.dp,
                                    textStyle = MaterialTheme.typography.labelSmall
                                )
                            }
                        }

                        // Quick live reactions row (fixed height so tapping reactions never shifts the quiz)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(28.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                listOf("🔥", "👏", "⚽", "🤯").forEach { emoji ->
                                    Surface(
                                        modifier = Modifier
                                            .height(26.dp)
                                            .clip(FullRoundedShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                                scope.launch {
                                                    repository.sendReaction(
                                                        roomCode = room.roomCode,
                                                        fromUid = currentUid,
                                                        fromName = currentUserName,
                                                        emoji = emoji
                                                    )
                                                }
                                            },
                                        shape = FullRoundedShape,
                                        color = SurfaceContainerLow,
                                        border = BorderStroke(1.dp, OutlineVariant)
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 8.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = emoji,
                                                fontSize = 13.sp,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(start = 8.dp),
                                contentAlignment = Alignment.CenterEnd
                            ) {
                                androidx.compose.animation.AnimatedVisibility(
                                    visible = activeToastReaction != null,
                                    enter = fadeIn(),
                                    exit = fadeOut()
                                ) {
                                    activeToastReaction?.let { bubble ->
                                        Surface(
                                            modifier = Modifier.height(26.dp),
                                            shape = FullRoundedShape,
                                            color = Secondary95,
                                            border = BorderStroke(1.dp, OutlineVariant)
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(horizontal = 8.dp),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = bubble,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Secondary10,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Directly reuse the existing offline quiz screen with shared room.quizSeed!
                Box(modifier = Modifier.weight(1f)) {
                    val onQuizFinish: (Int, Int, Int) -> Unit = { correct, total, _ ->
                        scope.launch {
                            repository.submitFinalResult(
                                roomCode = room.roomCode,
                                uid = currentUid,
                                correctAnswers = correct,
                                totalQuestions = total
                            )
                        }
                    }
                    val onProgress: (Int, Int) -> Unit = { answered, correct ->
                        scope.launch {
                            repository.updateLiveProgress(
                                roomCode = room.roomCode,
                                isHost = isHost,
                                answered = answered,
                                correct = correct
                            )
                        }
                    }
                    val onForfeitClose: () -> Unit = {
                        scope.launch {
                            repository.forfeitRoom(room.roomCode, currentUid)
                            onLeaveRoom()
                        }
                    }

                    key(room.roundNumber, room.quizSeed) {
                        when (room.modeId) {
                            "player" -> GuessThePlayerScreen(
                                difficultyLabel = modeMeta?.difficultyLevel ?: "Easy",
                                xpReward = modeMeta?.xpReward ?: 50,
                                onFinish = onQuizFinish,
                                onCloseClick = onForfeitClose,
                                roundSeed = room.quizSeed,
                                onProgressUpdate = onProgress
                            )
                            "stadium" -> GuessTheStadiumScreen(
                                difficultyLabel = modeMeta?.difficultyLevel ?: "Medium",
                                xpReward = modeMeta?.xpReward ?: 100,
                                onFinish = onQuizFinish,
                                onCloseClick = onForfeitClose,
                                roundSeed = room.quizSeed,
                                onProgressUpdate = onProgress
                            )
                            "career" -> CareerPathScreen(
                                difficultyLabel = modeMeta?.difficultyLevel ?: "Medium",
                                xpReward = modeMeta?.xpReward ?: 100,
                                onFinish = onQuizFinish,
                                onCloseClick = onForfeitClose,
                                roundSeed = room.quizSeed,
                                onProgressUpdate = onProgress
                            )
                            "number" -> GuessTheNumberScreen(
                                difficultyLabel = modeMeta?.difficultyLevel ?: "Hard",
                                xpReward = modeMeta?.xpReward ?: 150,
                                onFinish = onQuizFinish,
                                onCloseClick = onForfeitClose,
                                roundSeed = room.quizSeed,
                                onProgressUpdate = onProgress
                            )
                            "missing_xi" -> MissingXiScreen(
                                difficultyLabel = modeMeta?.difficultyLevel ?: "Hard",
                                xpReward = modeMeta?.xpReward ?: 150,
                                onFinish = onQuizFinish,
                                onCloseClick = onForfeitClose,
                                roundSeed = room.quizSeed,
                                onProgressUpdate = onProgress
                            )
                            "transfer" -> GuessTheTransferScreen(
                                difficultyLabel = modeMeta?.difficultyLevel ?: "Medium",
                                xpReward = modeMeta?.xpReward ?: 100,
                                onFinish = onQuizFinish,
                                onCloseClick = onForfeitClose,
                                roundSeed = room.quizSeed,
                                onProgressUpdate = onProgress
                            )
                            "impostor" -> WhosTheImpostorScreen(
                                difficultyLabel = modeMeta?.difficultyLevel ?: "Hard",
                                xpReward = modeMeta?.xpReward ?: 150,
                                onFinish = onQuizFinish,
                                onCloseClick = onForfeitClose,
                                roundSeed = room.quizSeed,
                                onProgressUpdate = onProgress
                            )
                            "mixed" -> MixedQuizScreen(
                                difficultyLabel = modeMeta?.difficultyLevel ?: "Hard",
                                xpReward = modeMeta?.xpReward ?: 150,
                                onFinish = onQuizFinish,
                                onCloseClick = onForfeitClose,
                                roundSeed = room.quizSeed,
                                onProgressUpdate = onProgress
                            )
                            "top_5" -> Top5Screen(
                                difficultyLabel = modeMeta?.difficultyLevel ?: "Hard",
                                xpReward = modeMeta?.xpReward ?: 150,
                                onFinish = onQuizFinish,
                                onCloseClick = onForfeitClose,
                                roundSeed = room.quizSeed,
                                onProgressUpdate = onProgress,
                                scoutedPlayerKeys = scoutedPlayerKeys
                            )
                            "score" -> GuessTheScoreScreen(
                                difficultyLabel = modeMeta?.difficultyLevel ?: "Medium",
                                xpReward = modeMeta?.xpReward ?: 100,
                                onFinish = onQuizFinish,
                                onCloseClick = onForfeitClose,
                                roundSeed = room.quizSeed,
                                onProgressUpdate = onProgress
                            )
                            else -> onLeaveRoom()
                        }
                    }
                }
            }
        }

        else -> {
            // Either waiting for opponent to finish, or match finished
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(SurfaceBg)
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(AppSpacing.PageMargin),
                contentAlignment = Alignment.Center
            ) {
                if (room.status != OnlineQuizDuelRepository.STATUS_FINISHED) {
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
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                        ) {
                            CircularProgressIndicator(color = Primary)
                            Text(
                                text = "You finished! $myCorrect / $totalQuestionsForMode",
                                style = HeadlineLgMobile,
                                color = OnSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Waiting for $oppName (Q$oppAnswered / $totalQuestionsForMode • $oppCorrect pts)...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .clickable(onClick = onLeaveRoom),
                                shape = FullRoundedShape,
                                color = SurfaceContainerLow,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Text(
                                    text = "Leave Room",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = OnSurface,
                                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                } else {
                    DuelSummaryDialog(
                        room = room,
                        currentUid = currentUid,
                        modeTitle = modeMeta?.title ?: "Quiz Duel",
                        onRematch = {
                            scope.launch { repository.requestRematch(room.roomCode) }
                        },
                        onBackOnline = onLeaveRoom
                    )
                }
            }
        }
    }

        FloatingEmojiReactionOverlay(
            emoji = room.lastReactionEmoji.ifBlank { null },
            triggerKey = room.lastReactionAt
        )
    }
}

@Composable
private fun DuelWaitingLobby(
    roomCode: String,
    modeTitle: String,
    copiedCode: Boolean,
    onCopyCode: () -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentPadding = PaddingValues(AppSpacing.PageMargin),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.Section)
    ) {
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
                        contentDescription = "Leave",
                        tint = OnSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Text(
                text = modeTitle,
                style = MaterialTheme.typography.headlineMedium,
                color = OnSurface
            )
            Spacer(modifier = Modifier.size(40.dp))
        }
        }

        item {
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
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                PulsingRadarIndicator(
                    color = Primary,
                    size = 64.dp
                )
                Text(
                    text = "Waiting for rival...",
                    style = HeadlineLgMobile,
                    color = OnSurface
                )
                Text(
                    text = "Share this code so your rival can join this 1v1 $modeTitle battle. Both players get the exact same 10 questions!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Surface(
                    modifier = Modifier
                        .clip(FullRoundedShape)
                        .clickable(onClick = onCopyCode),
                    shape = FullRoundedShape,
                    color = Secondary95,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (copiedCode) "Copied!" else roomCode,
                            style = MonoMedium,
                            color = Secondary10
                        )
                        Icon(
                            imageVector = if (copiedCode) Icons.Rounded.Check else Icons.Rounded.ContentCopy,
                            contentDescription = "Copy",
                            tint = Secondary10,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun DuelSummaryDialog(
    room: QuizDuelRoom,
    currentUid: String,
    modeTitle: String,
    onRematch: () -> Unit,
    onBackOnline: () -> Unit
) {
    val iWon = room.winnerUid == currentUid
    val isDraw = room.winnerUid == "DRAW"
    val isHost = room.isHost(currentUid)
    val myScore = if (isHost) room.hostCorrect else room.guestCorrect
    val oppScore = if (isHost) room.guestCorrect else room.hostCorrect
    val oppName = room.opponentName(currentUid).ifBlank { "Opponent" }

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
        iWon -> "Victory!"
        isDraw -> "Draw Match"
        else -> "${oppName.substringBefore(" ")} Wins"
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
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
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
                        text = "$modeTitle • ${room.winReason}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceContainerLow,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PlayerAvatar(
                                uid = currentUid,
                                initials = (if (isHost) room.hostInitials else room.guestInitials).ifBlank { "ME" },
                                backgroundColor = Primary,
                                contentColor = Color.White,
                                size = 40.dp,
                                borderColor = Primary,
                                borderWidth = 1.5.dp
                            )
                            Text("You", style = MaterialTheme.typography.labelSmall, color = Primary)
                            Text(
                                text = "$myScore / 10",
                                style = MonoMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                        }
                        Text("VS", style = MonoSmall, color = OnSurfaceVariant)
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            PlayerAvatar(
                                uid = room.opponentUid(currentUid).takeIf { it.isNotBlank() },
                                initials = room.opponentInitials(currentUid).ifBlank { oppName.take(2).uppercase() },
                                backgroundColor = Tertiary95,
                                contentColor = Tertiary10,
                                size = 40.dp,
                                borderColor = Tertiary,
                                borderWidth = 1.5.dp
                            )
                            Text(
                                text = oppName.substringBefore(" "),
                                style = MaterialTheme.typography.labelSmall,
                                color = Tertiary
                            )
                            Text(
                                text = "$oppScore / 10",
                                style = MonoMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                ) {
                    Button(
                        onClick = onRematch,
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                    ) {
                        Text("Play Rematch", style = MaterialTheme.typography.labelLarge)
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(FullRoundedShape)
                            .clickable(onClick = onBackOnline),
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
