package com.stepan.stepball

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.util.Consumer
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.stepan.stepball.data.AuthRepository
import com.stepan.stepball.data.FindImposterRepository
import com.stepan.stepball.data.FriendRequestNotifier
import com.stepan.stepball.data.FriendsRepository
import com.stepan.stepball.data.H2HRepository
import com.stepan.stepball.data.OnlineQuizDuelRepository
import com.stepan.stepball.data.PresenceRepository
import com.stepan.stepball.data.PrivateRoomRepository
import com.stepan.stepball.data.StreakReminderManager
import com.stepan.stepball.data.TikiTakaEngine
import com.stepan.stepball.data.TikiTakaOnlineRepository
import com.stepan.stepball.data.UserStatsRepository
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.FriendH2HRecord
import com.stepan.stepball.model.FriendRequest
import com.stepan.stepball.model.GameInvite
import com.stepan.stepball.model.GameMode
import com.stepan.stepball.model.H2HOutcome
import com.stepan.stepball.model.OnlineRoomHeader
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.model.onlineGameModes
import com.stepan.stepball.ui.screens.AuthScreen
import com.stepan.stepball.ui.screens.CareerPathScreen
import com.stepan.stepball.ui.screens.EditProfileScreen
import com.stepan.stepball.ui.screens.FindTheImposterScreen
import com.stepan.stepball.ui.screens.FriendProfileScreen
import com.stepan.stepball.ui.screens.FriendsScreen
import com.stepan.stepball.ui.screens.GuessTheLogoScreen
import com.stepan.stepball.ui.screens.GuessTheNumberScreen
import com.stepan.stepball.ui.screens.GuessThePlayerScreen
import com.stepan.stepball.ui.screens.GuessTheScoreScreen
import com.stepan.stepball.ui.screens.GuessTheStadiumScreen
import com.stepan.stepball.ui.screens.GuessTheTransferScreen
import com.stepan.stepball.ui.screens.HomeScreen
import com.stepan.stepball.ui.screens.LoadingScreen
import com.stepan.stepball.ui.screens.MissingXiScreen
import com.stepan.stepball.ui.screens.MixedQuizScreen
import com.stepan.stepball.ui.screens.OnlinePlayScreen
import com.stepan.stepball.ui.screens.OnlineQuizDuelScreen
import com.stepan.stepball.ui.screens.PrivateRoomLobbyScreen
import com.stepan.stepball.ui.screens.ProfileScreen
import com.stepan.stepball.ui.screens.TikiTakaScreen
import com.stepan.stepball.ui.screens.Top5Screen
import com.stepan.stepball.ui.screens.WhosTheImpostorScreen
import com.stepan.stepball.ui.theme.StepBallTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val statsRepository = UserStatsRepository(applicationContext)
        val authRepository = AuthRepository()
        val friendsRepository = FriendsRepository()
        val onlineRepository = TikiTakaOnlineRepository()
        val findImposterRepository = FindImposterRepository()
        val privateRoomRepository = PrivateRoomRepository()
        val onlineQuizDuelRepository = OnlineQuizDuelRepository()
        val h2hRepository = H2HRepository()
        val presenceRepository = PresenceRepository()
        val friendRequestNotifier = FriendRequestNotifier(applicationContext)
        val streakReminderManager = StreakReminderManager(applicationContext)
        streakReminderManager.rescheduleIfEnabled()

        setContent {
            StepBallTheme {
                val scope = rememberCoroutineScope()
                val initialTab = intent?.getIntExtra(FriendRequestNotifier.EXTRA_OPEN_TAB, 0) ?: 0
                var showLoadingScreen by rememberSaveable { mutableStateOf(initialTab == 0) }
                var continuedAsGuest by rememberSaveable { mutableStateOf(false) }
                var selectedTab by rememberSaveable { mutableIntStateOf(initialTab) }
                val tabHistory = remember { mutableStateListOf<Int>() }
                var activeMode by remember { mutableStateOf<GameMode?>(null) }
                var activeOnlineRoom by remember { mutableStateOf<OnlineRoomHeader?>(null) }
                var quizSessionId by remember { mutableIntStateOf(0) }
                var isEditingProfile by remember { mutableStateOf(false) }
                var viewingFriendProfile by remember { mutableStateOf<FriendEntry?>(null) }
                var hasNotificationPermission by remember {
                    mutableStateOf(friendRequestNotifier.hasNotificationPermission())
                }

                fun navigateToTab(targetTab: Int) {
                    if (targetTab != selectedTab) {
                        tabHistory.add(selectedTab)
                        if (tabHistory.size > 16) {
                            tabHistory.removeAt(0)
                        }
                        selectedTab = targetTab
                    }
                }

                // Handle tapping a friend-request or game-invite notification while app is already open
                DisposableEffect(Unit) {
                    val listener = Consumer<Intent> { newIntent ->
                        val targetTab = newIntent.getIntExtra(FriendRequestNotifier.EXTRA_OPEN_TAB, -1)
                        if (targetTab in 0..3) {
                            activeMode = null
                            activeOnlineRoom = null
                            isEditingProfile = false
                            viewingFriendProfile = null
                            showLoadingScreen = false
                            navigateToTab(targetTab)
                        }
                    }
                    addOnNewIntentListener(listener)
                    onDispose { removeOnNewIntentListener(listener) }
                }

                // Intercept OS Back button / gesture to return to previous screen instead of exiting app
                val isInMainShell = !showLoadingScreen &&
                    (authRepository.currentUser != null || continuedAsGuest)
                val canNavigateBack = isInMainShell && (
                    activeOnlineRoom != null ||
                        activeMode != null ||
                        isEditingProfile ||
                        viewingFriendProfile != null ||
                        tabHistory.isNotEmpty() ||
                        selectedTab != 0
                    )

                BackHandler(enabled = canNavigateBack) {
                    when {
                        activeOnlineRoom != null -> activeOnlineRoom = null
                        activeMode != null -> activeMode = null
                        isEditingProfile -> isEditingProfile = false
                        viewingFriendProfile != null -> viewingFriendProfile = null
                        tabHistory.isNotEmpty() -> {
                            selectedTab = tabHistory.removeAt(tabHistory.lastIndex)
                        }
                        selectedTab != 0 -> selectedTab = 0
                    }
                }

                val currentUser by authRepository.authStateFlow.collectAsState(
                    initial = authRepository.currentUser
                )
                val currentUid = currentUser?.uid

                // Live online presence: marks user online while in foreground with 60s heartbeat,
                // and offline immediately when backgrounded or signed out.
                var isAppForeground by remember { mutableStateOf(true) }
                DisposableEffect(currentUid) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> {
                                isAppForeground = true
                                hasNotificationPermission = friendRequestNotifier.hasNotificationPermission()
                            }
                            Lifecycle.Event.ON_STOP -> {
                                isAppForeground = false
                                currentUid?.let { presenceRepository.setOnlineStatus(it, online = false) }
                            }
                            else -> Unit
                        }
                    }
                    lifecycle.addObserver(observer)
                    onDispose {
                        lifecycle.removeObserver(observer)
                        currentUid?.let { presenceRepository.setOnlineStatus(it, online = false) }
                    }
                }
                LaunchedEffect(currentUid, isAppForeground) {
                    if (currentUid != null && isAppForeground) {
                        while (true) {
                            presenceRepository.setOnlineStatus(currentUid, online = true)
                            delay(PresenceRepository.HEARTBEAT_INTERVAL_MS)
                        }
                    }
                }

                // Real-time Firestore listener on users/{uid} when signed in (local DataStore when guest)
                val userStats by remember(currentUid) {
                    statsRepository.observeUserStats(currentUid)
                }.collectAsState(initial = UserStats())

                val streakReminderSettings by streakReminderManager.settings.collectAsState()

                LaunchedEffect(userStats.streakDays, userStats.lastPlayedDate) {
                    streakReminderManager.updateStreakSnapshot(
                        streakDays = userStats.streakDays,
                        lastPlayedDate = userStats.lastPlayedDate
                    )
                }

                val notificationPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    hasNotificationPermission = granted
                }

                // On sign-in: request notification permission (API 33+) and create users/{uid} ONLY if missing
                LaunchedEffect(currentUid) {
                    if (currentUid != null) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !hasNotificationPermission
                        ) {
                            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        statsRepository.ensureRemoteUserInitialized(
                            uid = currentUid,
                            authDisplayName = currentUser?.displayName,
                            authEmail = currentUser?.email
                        )
                    }
                }

                val friends by remember(currentUid) {
                    if (currentUid != null) friendsRepository.observeFriends(currentUid)
                    else flowOf(emptyList<FriendEntry>())
                }.collectAsState(initial = emptyList())

                val globalPlayers by remember(currentUid) {
                    if (currentUid != null) friendsRepository.observeGlobalLeaderboard(currentUid)
                    else flowOf(emptyList<FriendEntry>())
                }.collectAsState(initial = emptyList())

                val friendRequests by remember(currentUid) {
                    if (currentUid != null) friendsRepository.observeIncomingRequests(currentUid)
                    else flowOf(emptyList<FriendRequest>())
                }.collectAsState(initial = emptyList())

                val incomingGameInvites by remember(currentUid) {
                    if (currentUid != null) onlineRepository.observeIncomingGameInvites(currentUid)
                    else flowOf(emptyList<GameInvite>())
                }.collectAsState(initial = emptyList())

                val h2hRecords by remember(currentUid) {
                    if (currentUid != null) h2hRepository.observeH2HRecords(currentUid)
                    else flowOf(emptyMap<String, FriendH2HRecord>())
                }.collectAsState(initial = emptyMap())

                val activeRoomCode = activeOnlineRoom?.roomCode
                val liveRoomHeader by remember(activeRoomCode) {
                    if (activeRoomCode != null) privateRoomRepository.observeRoomHeader(activeRoomCode)
                    else flowOf(null)
                }.collectAsState(initial = activeOnlineRoom)

                // Live 1-second ticker so incoming 3-minute room invites count down smoothly
                // and expire/cleanup automatically the instant they reach 0:00.
                var inviteNowMs by remember { mutableLongStateOf(System.currentTimeMillis()) }
                LaunchedEffect(incomingGameInvites) {
                    inviteNowMs = System.currentTimeMillis()
                    while (incomingGameInvites.isNotEmpty()) {
                        val now = System.currentTimeMillis()
                        inviteNowMs = now
                        incomingGameInvites.forEach { invite ->
                            if (invite.isExpired(now)) {
                                friendRequestNotifier.cancelGameInviteNotification(invite)
                                onlineRepository.respondToGameInvite(invite.id, "expired")
                            }
                        }
                        delay(1_000L)
                    }
                }
                val activeIncomingInvites = remember(incomingGameInvites, inviteNowMs) {
                    incomingGameInvites.filterNot { it.isExpired(inviteNowMs) }
                }

                // Trigger system notifications for incoming friend requests & game invites
                LaunchedEffect(currentUid, friendRequests, hasNotificationPermission) {
                    if (currentUid != null && hasNotificationPermission) {
                        friendRequestNotifier.notifyForNewRequests(currentUid, friendRequests)
                    }
                }
                LaunchedEffect(currentUid, activeIncomingInvites, activeRoomCode, hasNotificationPermission) {
                    if (currentUid != null && hasNotificationPermission) {
                        friendRequestNotifier.notifyForNewGameInvites(
                            uid = currentUid,
                            invites = activeIncomingInvites,
                            activeRoomCode = activeRoomCode
                        )
                    }
                }

                fun resolvedPlayerName(): String = userStats.profile.displayName
                    .ifBlank { userStats.name }
                    .ifBlank { currentUser?.displayName.orEmpty() }
                    .ifBlank { currentUser?.email?.substringBefore("@").orEmpty() }
                    .ifBlank { "Player" }

                fun resolvedPlayerInitials(): String = userStats.profile.initials
                    .ifBlank { userStats.initials }
                    .ifBlank { resolvedPlayerName().take(2).uppercase() }

                if (showLoadingScreen) {
                    LoadingScreen(
                        onFinished = { showLoadingScreen = false }
                    )
                } else if (currentUser == null && !continuedAsGuest) {
                    AuthScreen(
                        authRepository = authRepository,
                        onAuthSuccess = { /* authStateFlow updates currentUser automatically */ },
                        onContinueAsGuest = { continuedAsGuest = true }
                    )
                } else if (activeOnlineRoom != null && currentUid != null) {
                    val effectiveHeader = liveRoomHeader ?: activeOnlineRoom!!
                    val roomCode = effectiveHeader.roomCode
                    val roomStatus = effectiveHeader.status
                    val roomModeId = effectiveHeader.modeId

                    when {
                        roomStatus == PrivateRoomRepository.STATUS_SELECTING_GAME -> {
                            PrivateRoomLobbyScreen(
                                roomCode = roomCode,
                                currentUid = currentUid,
                                friends = friends,
                                repository = privateRoomRepository,
                                onInviteFriendToRoom = { friend, code, chosenMode ->
                                    onlineRepository.sendGameInvite(
                                        fromUid = currentUid,
                                        fromName = resolvedPlayerName(),
                                        toUid = friend.id,
                                        roomCode = code,
                                        modeId = chosenMode?.id ?: "lobby",
                                        modeTitle = chosenMode?.title ?: "Private Room"
                                    )
                                },
                                onLeaveRoom = { activeOnlineRoom = null }
                            )
                        }
                        roomModeId == FindImposterRepository.MODE_ID -> {
                            FindTheImposterScreen(
                                roomCode = roomCode,
                                currentUid = currentUid,
                                friends = friends,
                                repository = findImposterRepository,
                                onInviteFriendToRoom = { friend, code ->
                                    onlineRepository.sendGameInvite(
                                        fromUid = currentUid,
                                        fromName = resolvedPlayerName(),
                                        toUid = friend.id,
                                        roomCode = code,
                                        modeId = FindImposterRepository.MODE_ID,
                                        modeTitle = "Find the Imposter"
                                    )
                                },
                                onRoundXpEarned = { won, xpEarned ->
                                    scope.launch {
                                        statsRepository.recordGameResult(
                                            modeId = "find_imposter",
                                            correctAnswers = if (won) 1 else 0,
                                            totalQuestions = 1,
                                            xpEarned = xpEarned,
                                            uid = currentUid
                                        )
                                    }
                                },
                                onH2HRoundResult = { opponents, iWon, matchKey ->
                                    scope.launch {
                                        val outcome = if (iWon) H2HOutcome.WIN else H2HOutcome.LOSS
                                        opponents.forEach { rival ->
                                            h2hRepository.recordH2HMatch(
                                                myUid = currentUid,
                                                opponentUid = rival.uid,
                                                opponentName = rival.displayName,
                                                opponentInitials = rival.initials,
                                                modeId = FindImposterRepository.MODE_ID,
                                                outcome = outcome,
                                                matchKey = "${matchKey}_${rival.uid}"
                                            )
                                        }
                                    }
                                },
                                onLeaveRoom = { activeOnlineRoom = null }
                            )
                        }
                        onlineGameModes.any { it.id == roomModeId && it.isQuizDuel } -> {
                            OnlineQuizDuelScreen(
                                roomCode = roomCode,
                                currentUid = currentUid,
                                currentUserName = resolvedPlayerName(),
                                repository = onlineQuizDuelRepository,
                                onDuelFinished = { modeId, oppUid, oppName, oppInitials, won, draw, xpEarned, matchKey ->
                                    scope.launch {
                                        statsRepository.recordGameResult(
                                            modeId = modeId,
                                            correctAnswers = if (won) 1 else 0,
                                            totalQuestions = 1,
                                            xpEarned = xpEarned,
                                            uid = currentUid
                                        )
                                        val outcome = when {
                                            won -> H2HOutcome.WIN
                                            draw -> H2HOutcome.DRAW
                                            else -> H2HOutcome.LOSS
                                        }
                                        h2hRepository.recordH2HMatch(
                                            myUid = currentUid,
                                            opponentUid = oppUid,
                                            opponentName = oppName,
                                            opponentInitials = oppInitials,
                                            modeId = modeId,
                                            outcome = outcome,
                                            matchKey = matchKey
                                        )
                                    }
                                },
                                onLeaveRoom = { activeOnlineRoom = null }
                            )
                        }
                        else -> {
                            TikiTakaScreen(
                                roomCode = roomCode,
                                currentUid = currentUid,
                                onlineRepository = onlineRepository,
                                onMatchXpEarned = { won, _, xpEarned ->
                                    scope.launch {
                                        statsRepository.recordGameResult(
                                            modeId = "tiki_taka",
                                            correctAnswers = if (won) 1 else 0,
                                            totalQuestions = 1,
                                            xpEarned = xpEarned,
                                            uid = currentUid
                                        )
                                    }
                                },
                                onH2HResult = { oppUid, oppName, oppInitials, won, draw, matchKey ->
                                    scope.launch {
                                        val outcome = when {
                                            won -> H2HOutcome.WIN
                                            draw -> H2HOutcome.DRAW
                                            else -> H2HOutcome.LOSS
                                        }
                                        h2hRepository.recordH2HMatch(
                                            myUid = currentUid,
                                            opponentUid = oppUid,
                                            opponentName = oppName,
                                            opponentInitials = oppInitials,
                                            modeId = "tiki_taka",
                                            outcome = outcome,
                                            matchKey = matchKey
                                        )
                                    }
                                },
                                onLeaveRoom = { activeOnlineRoom = null }
                            )
                        }
                    }
                } else if (isEditingProfile) {
                    EditProfileScreen(
                        initialProfile = userStats.profile,
                        currentLevel = userStats.currentLevel,
                        onSave = { updated ->
                            scope.launch {
                                statsRepository.updateProfile(updated, uid = currentUid)
                                isEditingProfile = false
                            }
                        },
                        onCancel = { isEditingProfile = false }
                    )
                } else if (viewingFriendProfile != null) {
                    val targetFriend = viewingFriendProfile!!
                    FriendProfileScreen(
                        friend = targetFriend,
                        friendsRepository = friendsRepository,
                        h2hRecord = h2hRecords[targetFriend.id],
                        onBackClick = { viewingFriendProfile = null },
                        onChallengeFriend = { challenged ->
                            viewingFriendProfile = null
                            if (currentUid != null) {
                                scope.launch {
                                    privateRoomRepository.createGenericPrivateRoom(
                                        hostUid = currentUid,
                                        hostName = resolvedPlayerName(),
                                        hostInitials = resolvedPlayerInitials()
                                    ).onSuccess { code ->
                                        onlineRepository.sendGameInvite(
                                            fromUid = currentUid,
                                            fromName = resolvedPlayerName(),
                                            toUid = challenged.id,
                                            roomCode = code,
                                            modeId = "lobby",
                                            modeTitle = "Private Room"
                                        )
                                        activeOnlineRoom = OnlineRoomHeader(
                                            roomCode = code,
                                            modeId = "",
                                            status = PrivateRoomRepository.STATUS_SELECTING_GAME
                                        )
                                    }
                                }
                            }
                        }
                    )
                } else {
                    AnimatedContent(
                        targetState = activeMode,
                        contentKey = { mode ->
                            if (mode != null) "quiz_${mode.id}_$quizSessionId" else "main_tabs"
                        },
                        transitionSpec = {
                            if (targetState != null) {
                                // Entering a quiz: quiz gently rises & scales in while Home recedes slightly back
                                (fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        initialScale = 0.94f,
                                        animationSpec = spring(
                                            dampingRatio = 0.84f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) +
                                    slideInVertically(
                                        initialOffsetY = { it / 16 },
                                        animationSpec = tween(240, easing = FastOutSlowInEasing)
                                    )) togetherWith
                                    (fadeOut(animationSpec = tween(170)) +
                                        scaleOut(
                                            targetScale = 0.95f,
                                            animationSpec = tween(190, easing = FastOutSlowInEasing)
                                        ))
                            } else {
                                // Returning from a quiz: quiz subtly shrinks away while Home comes back forward
                                (fadeIn(animationSpec = tween(210, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        initialScale = 0.96f,
                                        animationSpec = tween(220, easing = FastOutSlowInEasing)
                                    )) togetherWith
                                    (fadeOut(animationSpec = tween(160)) +
                                        scaleOut(
                                            targetScale = 0.94f,
                                            animationSpec = tween(180, easing = FastOutSlowInEasing)
                                        ) +
                                        slideOutVertically(
                                            targetOffsetY = { it / 18 },
                                            animationSpec = tween(180, easing = FastOutSlowInEasing)
                                        ))
                            }
                        },
                        label = "quiz_screen_transition"
                    ) { mode ->
                        if (mode != null) {
                            key(quizSessionId) {
                                when (mode.id) {
                                    "logo" -> GuessTheLogoScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "logo",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    "career" -> CareerPathScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "career",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    "stadium" -> GuessTheStadiumScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "stadium",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    "player" -> GuessThePlayerScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "player",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    "number" -> GuessTheNumberScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "number",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    "missing_xi" -> MissingXiScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "missing_xi",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    "transfer" -> GuessTheTransferScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "transfer",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    "impostor" -> WhosTheImpostorScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "impostor",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    "mixed" -> MixedQuizScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "mixed",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    "top_5" -> Top5Screen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "top_5",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    "score" -> GuessTheScoreScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            scope.launch {
                                                statsRepository.recordGameResult(
                                                    modeId = "score",
                                                    correctAnswers = correct,
                                                    totalQuestions = total,
                                                    xpEarned = xpEarned,
                                                    uid = currentUid
                                                )
                                            }
                                            activeMode = null
                                        },
                                        onCloseClick = { activeMode = null }
                                    )
                                    else -> {
                                        activeMode = null
                                    }
                                }
                            }
                        } else {
                            when (selectedTab) {
                            0 -> HomeScreen(
                                userStats = userStats,
                                onOnlineClick = { navigateToTab(1) },
                                onFriendsClick = { navigateToTab(2) },
                                onAccountClick = { navigateToTab(3) },
                                onModeClick = { selectedMode ->
                                    quizSessionId += 1
                                    activeMode = selectedMode
                                }
                            )
                            1 -> OnlinePlayScreen(
                                isSignedIn = currentUid != null,
                                friends = friends,
                                incomingInvites = activeIncomingInvites,
                                nowMs = inviteNowMs,
                                modes = onlineGameModes,
                                onBackClick = { navigateToTab(0) },
                                onHomeClick = { navigateToTab(0) },
                                onFriendsClick = { navigateToTab(2) },
                                onAccountClick = { navigateToTab(3) },
                                onQuickMatch = { mode ->
                                    val uid = currentUid
                                        ?: return@OnlinePlayScreen Result.failure(IllegalStateException("Sign in first."))
                                    when {
                                        mode.id == FindImposterRepository.MODE_ID -> {
                                            findImposterRepository.findOrCreateQuickMatch(
                                                uid = uid,
                                                displayName = resolvedPlayerName(),
                                                initials = resolvedPlayerInitials()
                                            )
                                        }
                                        mode.isQuizDuel -> {
                                            onlineQuizDuelRepository.findOrCreateQuickMatch(
                                                uid = uid,
                                                displayName = resolvedPlayerName(),
                                                initials = resolvedPlayerInitials(),
                                                mode = mode
                                            )
                                        }
                                        else -> {
                                            val engine = withContext(Dispatchers.IO) {
                                                TikiTakaEngine.getInstance(applicationContext)
                                            }
                                            onlineRepository.findOrCreateQuickMatch(
                                                uid = uid,
                                                displayName = resolvedPlayerName(),
                                                initials = resolvedPlayerInitials(),
                                                engine = engine,
                                                modeId = mode.id
                                            )
                                        }
                                    }
                                },
                                onCancelQuickMatch = { code ->
                                    if (currentUid != null) {
                                        onlineRepository.cancelWaitingRoom(code, currentUid)
                                        findImposterRepository.leaveRoom(code, currentUid)
                                        privateRoomRepository.leaveLobby(code, currentUid)
                                    }
                                },
                                onCreatePrivateRoom = {
                                    val uid = currentUid
                                        ?: return@OnlinePlayScreen Result.failure(IllegalStateException("Sign in first."))
                                    privateRoomRepository.createGenericPrivateRoom(
                                        hostUid = uid,
                                        hostName = resolvedPlayerName(),
                                        hostInitials = resolvedPlayerInitials()
                                    )
                                },
                                onJoinRoomByCode = { code ->
                                    val uid = currentUid
                                        ?: return@OnlinePlayScreen Result.failure(IllegalStateException("Sign in first."))
                                    val header = privateRoomRepository
                                        .lookupRoomHeader(code)
                                        .getOrElse { return@OnlinePlayScreen Result.failure(it) }
                                    when {
                                        header.status == PrivateRoomRepository.STATUS_SELECTING_GAME -> {
                                            privateRoomRepository.joinLobbyRoom(
                                                rawCode = header.roomCode,
                                                uid = uid,
                                                displayName = resolvedPlayerName(),
                                                initials = resolvedPlayerInitials()
                                            )
                                        }
                                        header.modeId == FindImposterRepository.MODE_ID -> {
                                            findImposterRepository.joinRoomByCode(
                                                rawCode = header.roomCode,
                                                uid = uid,
                                                displayName = resolvedPlayerName(),
                                                initials = resolvedPlayerInitials()
                                            )
                                        }
                                        onlineGameModes.any { it.id == header.modeId && it.isQuizDuel } -> {
                                            onlineQuizDuelRepository.joinRoomByCode(
                                                rawCode = header.roomCode,
                                                guestUid = uid,
                                                guestName = resolvedPlayerName(),
                                                guestInitials = resolvedPlayerInitials()
                                            )
                                        }
                                        else -> {
                                            onlineRepository.joinRoomByCode(
                                                rawCode = header.roomCode,
                                                guestUid = uid,
                                                guestName = resolvedPlayerName(),
                                                guestInitials = resolvedPlayerInitials()
                                            )
                                        }
                                    }
                                },
                                onOpenRoom = { code ->
                                    scope.launch {
                                        val header = privateRoomRepository
                                            .lookupRoomHeader(code)
                                            .getOrDefault(
                                                OnlineRoomHeader(
                                                    roomCode = code,
                                                    modeId = "",
                                                    status = PrivateRoomRepository.STATUS_SELECTING_GAME
                                                )
                                            )
                                        activeOnlineRoom = header
                                    }
                                },
                                onInviteFriendToRoom = { friend, existingRoomCode ->
                                    val uid = currentUid
                                        ?: return@OnlinePlayScreen Result.failure(IllegalStateException("Sign in first."))
                                    val code = existingRoomCode ?: privateRoomRepository.createGenericPrivateRoom(
                                        hostUid = uid,
                                        hostName = resolvedPlayerName(),
                                        hostInitials = resolvedPlayerInitials()
                                    ).getOrElse { return@OnlinePlayScreen Result.failure(it) }
                                    val header = privateRoomRepository.lookupRoomHeader(code).getOrNull()
                                    val chosenMode = onlineGameModes.find { it.id == header?.modeId }
                                    onlineRepository.sendGameInvite(
                                        fromUid = uid,
                                        fromName = resolvedPlayerName(),
                                        toUid = friend.id,
                                        roomCode = code,
                                        modeId = chosenMode?.id ?: "lobby",
                                        modeTitle = chosenMode?.title ?: "Private Room"
                                    ).map { code }
                                },
                                onAcceptGameInvite = { invite ->
                                    val uid = currentUid
                                        ?: return@OnlinePlayScreen Result.failure(IllegalStateException("Sign in first."))
                                    if (invite.isExpired()) {
                                        friendRequestNotifier.cancelGameInviteNotification(invite)
                                        onlineRepository.respondToGameInvite(invite.id, "expired")
                                        return@OnlinePlayScreen Result.failure(
                                            IllegalStateException("This invite expired (invites last 3 minutes).")
                                        )
                                    }
                                    val header = privateRoomRepository
                                        .lookupRoomHeader(invite.roomCode)
                                        .getOrElse { return@OnlinePlayScreen Result.failure(it) }
                                    val joinRes = when {
                                        header.status == PrivateRoomRepository.STATUS_SELECTING_GAME -> {
                                            privateRoomRepository.joinLobbyRoom(
                                                rawCode = header.roomCode,
                                                uid = uid,
                                                displayName = resolvedPlayerName(),
                                                initials = resolvedPlayerInitials()
                                            )
                                        }
                                        header.modeId == FindImposterRepository.MODE_ID -> {
                                            findImposterRepository.joinRoomByCode(
                                                rawCode = header.roomCode,
                                                uid = uid,
                                                displayName = resolvedPlayerName(),
                                                initials = resolvedPlayerInitials()
                                            )
                                        }
                                        onlineGameModes.any { it.id == header.modeId && it.isQuizDuel } -> {
                                            onlineQuizDuelRepository.joinRoomByCode(
                                                rawCode = header.roomCode,
                                                guestUid = uid,
                                                guestName = resolvedPlayerName(),
                                                guestInitials = resolvedPlayerInitials()
                                            )
                                        }
                                        else -> {
                                            onlineRepository.joinRoomByCode(
                                                rawCode = header.roomCode,
                                                guestUid = uid,
                                                guestName = resolvedPlayerName(),
                                                guestInitials = resolvedPlayerInitials()
                                            )
                                        }
                                    }
                                    if (joinRes.isSuccess) {
                                        friendRequestNotifier.cancelGameInviteNotification(invite)
                                        onlineRepository.respondToGameInvite(invite.id, "accepted")
                                    }
                                    joinRes
                                },
                                onDeclineGameInvite = { invite ->
                                    friendRequestNotifier.cancelGameInviteNotification(invite)
                                    scope.launch {
                                        onlineRepository.respondToGameInvite(invite.id, "declined")
                                    }
                                }
                            )
                            2 -> FriendsScreen(
                                userStats = userStats,
                                friends = friends,
                                globalPlayers = globalPlayers,
                                friendRequests = friendRequests,
                                h2hRecords = h2hRecords,
                                userEmail = currentUser?.email,
                                isSignedIn = currentUid != null,
                                onHomeClick = { navigateToTab(0) },
                                onOnlineClick = { navigateToTab(1) },
                                onAccountClick = { navigateToTab(3) },
                                onViewFriendProfile = { friend ->
                                    viewingFriendProfile = friend
                                },
                                onChallengeFriend = { friend ->
                                    if (currentUid != null) {
                                        scope.launch {
                                            privateRoomRepository.createGenericPrivateRoom(
                                                hostUid = currentUid,
                                                hostName = resolvedPlayerName(),
                                                hostInitials = resolvedPlayerInitials()
                                            ).onSuccess { code ->
                                                onlineRepository.sendGameInvite(
                                                    fromUid = currentUid,
                                                    fromName = resolvedPlayerName(),
                                                    toUid = friend.id,
                                                    roomCode = code,
                                                    modeId = "lobby",
                                                    modeTitle = "Private Room"
                                                )
                                                activeOnlineRoom = OnlineRoomHeader(
                                                    roomCode = code,
                                                    modeId = "",
                                                    status = PrivateRoomRepository.STATUS_SELECTING_GAME
                                                )
                                            }
                                        }
                                    }
                                },
                                onAcceptRequest = { request ->
                                    if (currentUid != null) {
                                        scope.launch {
                                            friendsRepository.acceptFriendRequest(
                                                requestId = request.id,
                                                currentUid = currentUid
                                            )
                                        }
                                    }
                                },
                                onDeclineRequest = { request ->
                                    scope.launch {
                                        friendsRepository.declineFriendRequest(request.id)
                                    }
                                },
                                onSendInvite = { targetUsername ->
                                    if (currentUid == null) {
                                        Result.failure(IllegalStateException("Sign in to add friends."))
                                    } else {
                                        val displayName = resolvedPlayerName()
                                        val username = userStats.profile.username
                                            .trim()
                                            .removePrefix("@")
                                            .lowercase()
                                            .ifBlank {
                                                currentUser?.email?.substringBefore("@")?.lowercase()
                                                    ?.replace(Regex("[^a-z0-9_]"), "").orEmpty()
                                            }
                                            .ifBlank { displayName.lowercase().replace(Regex("[^a-z0-9_]"), "") }
                                        friendsRepository.sendFriendRequest(
                                            fromUid = currentUid,
                                            fromName = displayName,
                                            fromUsername = username,
                                            fromXp = userStats.totalXp,
                                            targetUsername = targetUsername
                                        )
                                    }
                                }
                            )
                            3 -> ProfileScreen(
                                userStats = userStats,
                                streakReminderSettings = streakReminderSettings,
                                onToggleStreakReminder = { enabled ->
                                    if (enabled &&
                                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                        !hasNotificationPermission
                                    ) {
                                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                    streakReminderManager.setEnabled(enabled)
                                },
                                onStreakReminderTimeChange = { hour, minute ->
                                    streakReminderManager.setReminderTime(hour, minute)
                                },
                                onHomeClick = { navigateToTab(0) },
                                onOnlineClick = { navigateToTab(1) },
                                onFriendsClick = { navigateToTab(2) },
                                onEditProfileClick = { isEditingProfile = true }
                            )
                            }
                        }
                    }
                }
            }
        }
    }
}