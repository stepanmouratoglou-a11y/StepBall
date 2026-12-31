package com.stepan.stepball

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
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
import com.stepan.stepball.data.ClubBuilderRepository
import com.stepan.stepball.data.CupTrophy
import com.stepan.stepball.data.FindImposterRepository
import com.stepan.stepball.data.FriendRequestNotifier
import com.stepan.stepball.data.FriendsRepository
import com.stepan.stepball.data.H2HRepository
import com.stepan.stepball.data.OnlineQuizDuelRepository
import com.stepan.stepball.data.PresenceRepository
import com.stepan.stepball.data.PrivateRoomRepository
import com.stepan.stepball.data.RoadToFinalRepository
import com.stepan.stepball.data.StepCardRepository
import com.stepan.stepball.data.StepCrownsRepository
import com.stepan.stepball.data.StepHubDailyRepository
import com.stepan.stepball.data.StreakReminderManager
import com.stepan.stepball.data.TikiTakaEngine
import com.stepan.stepball.data.TikiTakaOnlineRepository
import com.stepan.stepball.data.UserStatsRepository
import com.stepan.stepball.model.DailyMatchLeaderboardEntry
import com.stepan.stepball.model.DailyObjectiveReward
import com.stepan.stepball.model.DailyObjectiveType
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.FriendH2HRecord
import com.stepan.stepball.model.FriendRequest
import com.stepan.stepball.model.GameInvite
import com.stepan.stepball.model.GameMode
import com.stepan.stepball.model.H2HOutcome
import com.stepan.stepball.model.OnlineRoomHeader
import com.stepan.stepball.model.PackOpenResult
import com.stepan.stepball.model.StadiumTier
import com.stepan.stepball.model.StepCardUtility
import com.stepan.stepball.model.StepCrownLeaderboardEntry
import com.stepan.stepball.model.StepHubDailyGenerator
import com.stepan.stepball.model.StepPackTier
import com.stepan.stepball.model.VaultCosmeticTarget
import com.stepan.stepball.model.VaultOfferKind
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.model.onlineGameModes
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.StepCardModeEntranceOverlay
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.screens.AuthScreen
import com.stepan.stepball.ui.screens.CareerPathScreen
import com.stepan.stepball.ui.screens.ClubBuilderEntranceOverlay
import com.stepan.stepball.ui.screens.ClubBuilderScreen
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
import com.stepan.stepball.ui.screens.ModeBreakdownScreen
import com.stepan.stepball.ui.screens.OnlinePlayScreen
import com.stepan.stepball.ui.screens.OnlineQuizDuelScreen
import com.stepan.stepball.ui.screens.PackRevealDialog
import com.stepan.stepball.ui.screens.PrivateRoomLobbyScreen
import com.stepan.stepball.ui.screens.ProfileScreen
import com.stepan.stepball.ui.screens.RoadToFinalEntranceOverlay
import com.stepan.stepball.ui.screens.RoadToFinalScreen
import com.stepan.stepball.ui.screens.StepCardClashScreen
import com.stepan.stepball.ui.screens.StepDraftXiScreen
import com.stepan.stepball.ui.screens.StepHigherLowerScreen
import com.stepan.stepball.ui.screens.StepHubEntranceOverlay
import com.stepan.stepball.ui.screens.StepHubLeaderboardScreen
import com.stepan.stepball.ui.screens.StepHubScreen
import com.stepan.stepball.ui.screens.StepMysteryCardScreen
import com.stepan.stepball.ui.screens.StepPacksScreen
import com.stepan.stepball.ui.screens.StepRadarScreen
import com.stepan.stepball.ui.screens.StepShootoutScreen
import com.stepan.stepball.ui.screens.TikiTakaScreen
import com.stepan.stepball.ui.screens.Top5Screen
import com.stepan.stepball.ui.screens.WhosTheImpostorScreen
import com.stepan.stepball.ui.theme.StepBallTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private sealed interface AppDestination {
    val key: String
    data object MainTabs : AppDestination { override val key = "main_tabs" }
    data class OnlineRoom(val header: OnlineRoomHeader, val uid: String) : AppDestination {
        override val key = "room_${header.roomCode}"
    }
    data object RoadToFinal : AppDestination { override val key = "road_to_final" }
    data object ClubBuilder : AppDestination { override val key = "club_builder" }
    data object StepHubLeaderboard : AppDestination { override val key = "stephub_leaderboard" }
    data class StepCardGame(val modeId: String) : AppDestination { override val key = "stepcard_$modeId" }
    data object ModeBreakdown : AppDestination { override val key = "mode_breakdown" }
    data object EditProfile : AppDestination { override val key = "edit_profile" }
    data class FriendProfile(val friend: FriendEntry) : AppDestination { override val key = "friend_${friend.id}" }
    data class OfflineQuiz(val mode: GameMode, val sessionId: Int) : AppDestination {
        override val key = "quiz_${mode.id}_$sessionId"
    }
}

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
        val roadToFinalRepository = RoadToFinalRepository(applicationContext)
        val clubBuilderRepository = ClubBuilderRepository(applicationContext)
        val stepCardRepository = StepCardRepository(applicationContext)
        val stepCrownsRepository = StepCrownsRepository(applicationContext)
        val stepHubDailyRepository = StepHubDailyRepository(applicationContext)
        streakReminderManager.rescheduleIfEnabled()

        setContent {
            StepBallTheme {
                val scope = rememberCoroutineScope()
                val initialTab = intent?.getIntExtra(FriendRequestNotifier.EXTRA_OPEN_TAB, 0) ?: 0
                var showLoadingScreen by rememberSaveable { mutableStateOf(initialTab == 0) }
                var continuedAsGuest by rememberSaveable { mutableStateOf(false) }
                var selectedTab by rememberSaveable { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
                val tabHistory = remember { mutableStateListOf<Int>() }
                val homeListState = rememberLazyListState()
                val onlineListState = rememberLazyListState()
                val stepHubListState = rememberLazyListState()
                val friendsListState = rememberLazyListState()
                val profileListState = rememberLazyListState()
                var activeMode by remember { mutableStateOf<GameMode?>(null) }
                var showQuizExitDialog by remember { mutableStateOf(false) }
                var activeOnlineRoom by remember { mutableStateOf<OnlineRoomHeader?>(null) }
                var showRoomExitDialog by remember { mutableStateOf(false) }
                var showStepHubEntrance by remember { mutableStateOf(false) }
                var showRoadToFinalEntrance by remember { mutableStateOf(false) }
                var showClubBuilderEntrance by remember { mutableStateOf(false) }
                var pendingStepCardEntranceMode by remember { mutableStateOf<String?>(null) }
                var quizSessionId by remember { mutableIntStateOf(0) }
                var isEditingProfile by remember { mutableStateOf(false) }
                var isViewingModeBreakdown by remember { mutableStateOf(false) }
                var isInRoadToFinal by remember { mutableStateOf(false) }
                var isInClubBuilder by remember { mutableStateOf(false) }
                var isViewingStepHubLeaderboard by remember { mutableStateOf(false) }
                var activeStepCardMode by remember { mutableStateOf<String?>(null) }
                var pendingStepHubPackReveal by remember { mutableStateOf<PackOpenResult?>(null) }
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

                fun openStepHubWithAnimation() {
                    if (selectedTab == 2 || showStepHubEntrance) return
                    showStepHubEntrance = true
                }

                // Handle tapping a friend-request or game-invite notification while app is already open
                DisposableEffect(Unit) {
                    val listener = Consumer<Intent> { newIntent ->
                        val targetTab = newIntent.getIntExtra(FriendRequestNotifier.EXTRA_OPEN_TAB, -1)
                        if (targetTab in 0..4) {
                            activeMode = null
                            activeOnlineRoom = null
                            isEditingProfile = false
                            isViewingModeBreakdown = false
                            isInRoadToFinal = false
                            isInClubBuilder = false
                            isViewingStepHubLeaderboard = false
                            activeStepCardMode = null
                            viewingFriendProfile = null
                            showLoadingScreen = false
                            navigateToTab(targetTab)
                        }
                    }
                    addOnNewIntentListener(listener)
                    onDispose { removeOnNewIntentListener(listener) }
                }

                val currentUser by authRepository.authStateFlow.collectAsState(
                    initial = authRepository.currentUser
                )
                val currentUid = currentUser?.uid

                fun leaveActiveOnlineRoom(roomCode: String) {
                    activeOnlineRoom = null
                    val uid = currentUid ?: return
                    scope.launch {
                        // Always retract any pending invites sent by this user for this room,
                        // and expire/delete the room immediately if this user is the host.
                        onlineRepository.retractInvitesForRoom(roomCode, uid)
                        val destroyed = privateRoomRepository.destroyRoomIfHost(roomCode, uid)
                        if (!destroyed) {
                            findImposterRepository.leaveRoom(roomCode, uid)
                        }
                    }
                }

                // Intercept OS Back button / gesture to return to previous screen instead of exiting app
                val isInMainShell = !showLoadingScreen &&
                    (authRepository.currentUser != null || continuedAsGuest)
                val canNavigateBack = isInMainShell && (
                    activeOnlineRoom != null ||
                        activeMode != null ||
                        isInRoadToFinal ||
                        isInClubBuilder ||
                        isViewingStepHubLeaderboard ||
                        activeStepCardMode != null ||
                        isEditingProfile ||
                        isViewingModeBreakdown ||
                        viewingFriendProfile != null ||
                        tabHistory.isNotEmpty() ||
                        selectedTab != 0
                    )

                BackHandler(enabled = canNavigateBack) {
                    when {
                        activeOnlineRoom != null -> showRoomExitDialog = true
                        activeMode != null -> showQuizExitDialog = true
                        isInRoadToFinal -> isInRoadToFinal = false
                        isInClubBuilder -> isInClubBuilder = false
                        isViewingStepHubLeaderboard -> isViewingStepHubLeaderboard = false
                        activeStepCardMode != null -> activeStepCardMode = null
                        isEditingProfile -> isEditingProfile = false
                        isViewingModeBreakdown -> isViewingModeBreakdown = false
                        viewingFriendProfile != null -> viewingFriendProfile = null
                        tabHistory.isNotEmpty() -> {
                            selectedTab = tabHistory.removeAt(tabHistory.lastIndex)
                        }
                        selectedTab != 0 -> selectedTab = 0
                    }
                }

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

                var confettiTrigger by remember { mutableIntStateOf(0) }
                var lastObservedLevel by remember(currentUid) { mutableIntStateOf(0) }
                LaunchedEffect(userStats.currentLevel) {
                    if (lastObservedLevel in 1 until userStats.currentLevel) {
                        confettiTrigger += 1
                    }
                    if (userStats.currentLevel > 0) {
                        lastObservedLevel = userStats.currentLevel
                    }
                }

                fun recordOfflineQuizRewards(modeId: String, correct: Int, total: Int, xpEarned: Int) {
                    if (total > 0 && correct * 10 >= total * 7) {
                        confettiTrigger += 1
                    }
                    val activeCap = stepCardRepository.state.value.captainCardId?.let { id ->
                        stepCardRepository.getCatalog().find { it.id == id }
                    }
                    val (boostedXp, captainBonus) = StepCardUtility.applyCaptainXpBonus(activeCap, modeId, xpEarned)
                    scope.launch {
                        val outcome = statsRepository.recordGameResult(
                            modeId = modeId,
                            correctAnswers = correct,
                            totalQuestions = total,
                            xpEarned = boostedXp,
                            uid = currentUid,
                            isOfflineMode = true
                        )
                        val capTag = if (captainBonus > 0) " (incl. +$captainBonus Captain XP)" else ""
                        val msg = "+${outcome.xpAwarded} XP$capTag • +${outcome.coinsAwarded} StepCoins earned!"
                        Toast.makeText(applicationContext, msg, Toast.LENGTH_SHORT).show()
                    }
                }

                fun finishOfflineQuiz(modeId: String, correct: Int, total: Int, xpEarned: Int) {
                    recordOfflineQuizRewards(modeId, correct, total, xpEarned)
                    activeMode = null
                }

                val streakReminderSettings by streakReminderManager.settings.collectAsState()
                val roadToFinalState by roadToFinalRepository.state.collectAsState()
                val clubState by clubBuilderRepository.state.collectAsState()
                val stepCardState by stepCardRepository.state.collectAsState()
                val stepCardCatalog = remember { stepCardRepository.getCatalog() }
                val activeCaptainCard = remember(stepCardState.captainCardId, stepCardCatalog) {
                    stepCardState.captainCardId?.let { id -> stepCardCatalog.find { it.id == id } }
                }
                val scoutedPlayerKeys = remember(stepCardState.ownedCardCounts, stepCardCatalog) {
                    StepCardUtility.buildScoutedNameKeys(stepCardState.unlockedCardIds, stepCardCatalog)
                }
                val stepCrownsState by stepCrownsRepository.state.collectAsState()
                val stepHubDailyState by stepHubDailyRepository.state.collectAsState()
                val stepHubLeaderboard by remember(currentUid) {
                    if (currentUid != null) stepCrownsRepository.observeStepHubLeaderboard(currentUid)
                    else flowOf(emptyList<StepCrownLeaderboardEntry>())
                }.collectAsState(initial = emptyList())
                val dailyMatchLeaderboardAll by remember(currentUid, stepHubDailyState.date) {
                    if (currentUid != null) {
                        stepHubDailyRepository.observeDailyMatchLeaderboard(currentUid, stepHubDailyState.date)
                    } else {
                        flowOf(emptyList<DailyMatchLeaderboardEntry>())
                    }
                }.collectAsState(initial = emptyList())

                fun awardStepHubCrowns(baseReward: Int, wrongAnswers: Int, wonMatch: Boolean) {
                    val delta = stepCrownsRepository.recordStepHubMatch(
                        baseRewardCrowns = baseReward,
                        wrongAnswersCount = wrongAnswers,
                        wonMatch = wonMatch
                    )
                    scope.launch {
                        statsRepository.setTrophiesLocal(delta.newCrowns)
                    }
                    if (delta.promoted) confettiTrigger += 1
                    val sign = if (delta.netDelta >= 0) "+${delta.netDelta}" else "${delta.netDelta}"
                    val promoMsg = when {
                        delta.promoted -> " • PROMOTED to ${delta.newDivision.title}!"
                        delta.protectedByLegendaryFloor -> " • Legendary Floor Protected!"
                        delta.shieldSaved > 0 -> " • Shield saved +${delta.shieldSaved}!"
                        delta.dailySurgeBonus > 0 -> " • Daily +25 Surge!"
                        else -> ""
                    }
                    Toast.makeText(
                        applicationContext,
                        "$sign StepCrowns (${delta.newDivision.title})$promoMsg",
                        Toast.LENGTH_SHORT
                    ).show()
                }

                LaunchedEffect(isInRoadToFinal, selectedTab) {
                    roadToFinalRepository.refreshIfWeeklyCycleElapsed()
                }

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

                // On sign-in: request notification permission (API 33+), initialize/backfill users/{uid},
                // and attach real-time Firestore sync for Road to the Final & Club Builder progress.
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
                        roadToFinalRepository.bindUser(currentUid)
                        clubBuilderRepository.bindUser(currentUid)
                        stepCardRepository.bindUser(currentUid)
                        stepCrownsRepository.bindUser(currentUid)
                        stepHubDailyRepository.bindUser(currentUid)
                    } else {
                        roadToFinalRepository.unbindUser()
                        clubBuilderRepository.unbindUser()
                        stepCardRepository.unbindUser()
                        stepCrownsRepository.unbindUser()
                        stepHubDailyRepository.unbindUser()
                    }
                }
                DisposableEffect(Unit) {
                    onDispose {
                        roadToFinalRepository.unbindUser()
                        clubBuilderRepository.unbindUser()
                        stepCardRepository.unbindUser()
                        stepCrownsRepository.unbindUser()
                        stepHubDailyRepository.unbindUser()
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
                var liveRoomHeader by remember(activeRoomCode) { mutableStateOf(activeOnlineRoom) }

                // Observe live room transitions; only auto-exit if a room that existed is deleted by the host
                LaunchedEffect(activeRoomCode) {
                    if (activeRoomCode == null) {
                        liveRoomHeader = null
                        showRoomExitDialog = false
                        return@LaunchedEffect
                    }
                    var sawExistingRoom = false
                    privateRoomRepository.observeRoomHeader(activeRoomCode).collect { header ->
                        if (header != null) {
                            sawExistingRoom = true
                            liveRoomHeader = header
                        } else if (sawExistingRoom) {
                            liveRoomHeader = null
                            showRoomExitDialog = false
                            activeOnlineRoom = null
                        }
                    }
                }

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

                Box(modifier = Modifier.fillMaxSize()) {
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
                } else {
                    val currentDestination: AppDestination = when {
                        activeOnlineRoom != null && currentUid != null ->
                            AppDestination.OnlineRoom(liveRoomHeader ?: activeOnlineRoom!!, currentUid)
                        isInRoadToFinal -> AppDestination.RoadToFinal
                        isInClubBuilder -> AppDestination.ClubBuilder
                        isViewingStepHubLeaderboard -> AppDestination.StepHubLeaderboard
                        activeStepCardMode != null -> AppDestination.StepCardGame(activeStepCardMode!!)
                        isViewingModeBreakdown -> AppDestination.ModeBreakdown
                        isEditingProfile -> AppDestination.EditProfile
                        viewingFriendProfile != null -> AppDestination.FriendProfile(viewingFriendProfile!!)
                        activeMode != null -> AppDestination.OfflineQuiz(activeMode!!, quizSessionId)
                        else -> AppDestination.MainTabs
                    }

                    AnimatedContent(
                        targetState = currentDestination,
                        contentKey = { it.key },
                        transitionSpec = {
                            val isGoingBack = targetState is AppDestination.MainTabs && initialState !is AppDestination.MainTabs
                            if (isGoingBack) {
                                // Smooth back transition: previous screen gently scales & fades forward while leaving screen glides down & fades out
                                (fadeIn(animationSpec = tween(280, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        initialScale = 0.95f,
                                        animationSpec = tween(280, easing = FastOutSlowInEasing)
                                    )) togetherWith
                                    (fadeOut(animationSpec = tween(240, easing = FastOutSlowInEasing)) +
                                        scaleOut(
                                            targetScale = 0.93f,
                                            animationSpec = tween(250, easing = FastOutSlowInEasing)
                                        ) +
                                        slideOutVertically(
                                            targetOffsetY = { it / 14 },
                                            animationSpec = tween(260, easing = FastOutSlowInEasing)
                                        ))
                            } else {
                                // Entering a game or sub-screen: rises & springs gently in while underlying screen recedes
                                (fadeIn(animationSpec = tween(240, easing = FastOutSlowInEasing)) +
                                    scaleIn(
                                        initialScale = 0.94f,
                                        animationSpec = spring(
                                            dampingRatio = 0.84f,
                                            stiffness = Spring.StiffnessMediumLow
                                        )
                                    ) +
                                    slideInVertically(
                                        initialOffsetY = { it / 15 },
                                        animationSpec = tween(260, easing = FastOutSlowInEasing)
                                    )) togetherWith
                                    (fadeOut(animationSpec = tween(190, easing = FastOutSlowInEasing)) +
                                        scaleOut(
                                            targetScale = 0.95f,
                                            animationSpec = tween(210, easing = FastOutSlowInEasing)
                                        ))
                            }
                        },
                        label = "app_destination_transition"
                    ) { destination ->
                        when (destination) {
                        is AppDestination.OnlineRoom -> {
                            val effectiveHeader = if (liveRoomHeader?.roomCode == destination.header.roomCode) {
                                liveRoomHeader!!
                            } else {
                                destination.header
                            }
                            val roomCode = effectiveHeader.roomCode
                            val roomStatus = effectiveHeader.status
                            val roomModeId = effectiveHeader.modeId
                            val roomUid = destination.uid

                            when {
                                roomStatus == PrivateRoomRepository.STATUS_SELECTING_GAME -> {
                                    PrivateRoomLobbyScreen(
                                        roomCode = roomCode,
                                        currentUid = roomUid,
                                        friends = friends,
                                        repository = privateRoomRepository,
                                        onInviteFriendToRoom = { friend, code, chosenMode ->
                                            onlineRepository.sendGameInvite(
                                                fromUid = roomUid,
                                                fromName = resolvedPlayerName(),
                                                toUid = friend.id,
                                                roomCode = code,
                                                modeId = chosenMode?.id ?: "lobby",
                                                modeTitle = chosenMode?.title ?: "Private Room"
                                            )
                                        },
                                        onLeaveRoom = { showRoomExitDialog = true }
                                    )
                                }
                                roomModeId == FindImposterRepository.MODE_ID -> {
                                    FindTheImposterScreen(
                                        roomCode = roomCode,
                                        currentUid = roomUid,
                                        friends = friends,
                                        repository = findImposterRepository,
                                        onInviteFriendToRoom = { friend, code ->
                                            onlineRepository.sendGameInvite(
                                                fromUid = roomUid,
                                                fromName = resolvedPlayerName(),
                                                toUid = friend.id,
                                                roomCode = code,
                                                modeId = FindImposterRepository.MODE_ID,
                                                modeTitle = "Find the Imposter"
                                            )
                                        },
                                        onRoundXpEarned = { won, xpEarned ->
                                            scope.launch {
                                                val coins = UserStatsRepository.onlineMatchCoins(won = won)
                                                val outcome = statsRepository.recordGameResult(
                                                    modeId = "find_imposter",
                                                    correctAnswers = if (won) 1 else 0,
                                                    totalQuestions = 1,
                                                    xpEarned = xpEarned,
                                                    uid = roomUid,
                                                    coinRewardOverride = coins
                                                )
                                                Toast.makeText(
                                                    applicationContext,
                                                    "+${outcome.xpAwarded} XP • +${outcome.coinsAwarded} StepCoins!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        },
                                        onH2HRoundResult = { opponents, iWon, matchKey ->
                                            scope.launch {
                                                val outcome = if (iWon) H2HOutcome.WIN else H2HOutcome.LOSS
                                                opponents.forEach { rival ->
                                                    h2hRepository.recordH2HMatch(
                                                        myUid = roomUid,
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
                                        onLeaveRoom = { showRoomExitDialog = true }
                                    )
                                }
                                onlineGameModes.any { it.id == roomModeId && it.isQuizDuel } -> {
                                    OnlineQuizDuelScreen(
                                        roomCode = roomCode,
                                        currentUid = roomUid,
                                        currentUserName = resolvedPlayerName(),
                                        repository = onlineQuizDuelRepository,
                                        scoutedPlayerKeys = scoutedPlayerKeys,
                                        onDuelFinished = { modeId, oppUid, oppName, oppInitials, won, draw, xpEarned, matchKey ->
                                            if (won) {
                                                confettiTrigger += 1
                                            }
                                            val (boostedXp, captainBonus) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, modeId, xpEarned)
                                            scope.launch {
                                                val coins = UserStatsRepository.onlineMatchCoins(won = won, draw = draw)
                                                val outcome = statsRepository.recordGameResult(
                                                    modeId = modeId,
                                                    correctAnswers = if (won) 1 else 0,
                                                    totalQuestions = 1,
                                                    xpEarned = boostedXp,
                                                    uid = roomUid,
                                                    coinRewardOverride = coins
                                                )
                                                val capTag = if (captainBonus > 0) " (+$captainBonus Cap)" else ""
                                                Toast.makeText(
                                                    applicationContext,
                                                    "+${outcome.xpAwarded} XP$capTag • +${outcome.coinsAwarded} StepCoins!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                                val outcomeH2H = when {
                                                    won -> H2HOutcome.WIN
                                                    draw -> H2HOutcome.DRAW
                                                    else -> H2HOutcome.LOSS
                                                }
                                                h2hRepository.recordH2HMatch(
                                                    myUid = roomUid,
                                                    opponentUid = oppUid,
                                                    opponentName = oppName,
                                                    opponentInitials = oppInitials,
                                                    modeId = modeId,
                                                    outcome = outcomeH2H,
                                                    matchKey = matchKey
                                                )
                                            }
                                        },
                                        onLeaveRoom = { showRoomExitDialog = true }
                                    )
                                }
                                else -> {
                                    TikiTakaScreen(
                                        roomCode = roomCode,
                                        currentUid = roomUid,
                                        onlineRepository = onlineRepository,
                                        scoutedPlayerKeys = scoutedPlayerKeys,
                                        onMatchXpEarned = { won, draw, xpEarned ->
                                            val (boostedXp, captainBonus) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "tiki_taka", xpEarned)
                                            scope.launch {
                                                val coins = UserStatsRepository.onlineMatchCoins(won = won, draw = draw)
                                                val outcome = statsRepository.recordGameResult(
                                                    modeId = "tiki_taka",
                                                    correctAnswers = if (won) 1 else 0,
                                                    totalQuestions = 1,
                                                    xpEarned = boostedXp,
                                                    uid = roomUid,
                                                    coinRewardOverride = coins
                                                )
                                                val capTag = if (captainBonus > 0) " (+$captainBonus Captain XP)" else ""
                                                Toast.makeText(
                                                    applicationContext,
                                                    "+${outcome.xpAwarded} XP$capTag • +${outcome.coinsAwarded} StepCoins!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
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
                                                    myUid = roomUid,
                                                    opponentUid = oppUid,
                                                    opponentName = oppName,
                                                    opponentInitials = oppInitials,
                                                    modeId = "tiki_taka",
                                                    outcome = outcome,
                                                    matchKey = matchKey
                                                )
                                            }
                                        },
                                        onLeaveRoom = { showRoomExitDialog = true }
                                    )
                                }
                            }
                        }
                        AppDestination.RoadToFinal -> {
                            RoadToFinalScreen(
                                userStats = userStats,
                                roadState = roadToFinalState,
                                onBeginStageAttempt = { stageIndex ->
                                    roadToFinalRepository.beginStageAttempt(stageIndex)
                                },
                                onStageFinished = { stageIndex, correct, total, earnedTrophies ->
                                    val outcome = roadToFinalRepository.recordStageResult(
                                        stageIndex = stageIndex,
                                        correctAnswers = correct,
                                        earnedTrophies = earnedTrophies
                                    )
                                    if (outcome.newlyWonCup || outcome.qualifiedStage) {
                                        confettiTrigger += 1
                                    }
                                    val rtfBaseCrowns = if (outcome.qualifiedStage) (35 + stageIndex * 10).coerceIn(25, 75) else 25
                                    awardStepHubCrowns(
                                        baseReward = rtfBaseCrowns,
                                        wrongAnswers = (total - correct).coerceAtLeast(0),
                                        wonMatch = outcome.qualifiedStage
                                    )
                                    stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.ROAD_TO_FINAL_STAGE, 1)
                                    scope.launch {
                                        val gameOutcome = statsRepository.recordGameResult(
                                            modeId = "road_to_final",
                                            correctAnswers = correct,
                                            totalQuestions = total,
                                            xpEarned = outcome.stageXpAwarded,
                                            uid = currentUid
                                        )
                                        Toast.makeText(
                                            applicationContext,
                                            "+${gameOutcome.xpAwarded} XP • +${gameOutcome.coinsAwarded} StepCoins!",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onManualRefreshBracket = {
                                    roadToFinalRepository.useManualRefresh()
                                },
                                onStartNewSeasonDraw = {
                                    roadToFinalRepository.startNewSeasonDraw()
                                },
                                onBackClick = { isInRoadToFinal = false }
                            )
                        }
                        AppDestination.ClubBuilder -> {
                            ClubBuilderScreen(
                                userStats = userStats,
                                clubState = clubState,
                                unlockedCupTrophies = roadToFinalState.unlockedCupTrophies,
                                onUpgradeStadium = { costCoins ->
                                    val spent = statsRepository.spendCoins(costCoins, uid = currentUid)
                                    if (!spent) {
                                        Result.failure(
                                            IllegalStateException("Not enough StepCoins! Play matches to earn more.")
                                        )
                                    } else {
                                        val upgraded = clubBuilderRepository.applyStadiumUpgrade()
                                        if (upgraded == StadiumTier.ICONIC_ARENA) {
                                            roadToFinalRepository.unlockMilestoneTrophy(
                                                CupTrophy(
                                                    id = "club_arena_90k",
                                                    seasonNumber = roadToFinalState.seasonNumber,
                                                    cupName = "ARCHITECT'S CROWN",
                                                    finalVenue = clubBuilderRepository.state.value.stadiumName,
                                                    earnedAtMs = System.currentTimeMillis()
                                                )
                                            )
                                            confettiTrigger += 1
                                        }
                                        Result.success(upgraded)
                                    }
                                },
                                onSelectShape = { shape, cost ->
                                    val ok = cost == 0 || statsRepository.spendCoins(cost, uid = currentUid)
                                    if (ok) clubBuilderRepository.unlockAndEquipShape(shape)
                                    ok
                                },
                                onSelectPattern = { pattern, cost ->
                                    val ok = cost == 0 || statsRepository.spendCoins(cost, uid = currentUid)
                                    if (ok) clubBuilderRepository.unlockAndEquipPattern(pattern)
                                    ok
                                },
                                onSelectEmblem = { emblem, cost ->
                                    val ok = cost == 0 || statsRepository.spendCoins(cost, uid = currentUid)
                                    if (ok) clubBuilderRepository.unlockAndEquipEmblem(emblem)
                                    ok
                                },
                                onSelectPalette = { palette, cost ->
                                    val ok = cost == 0 || statsRepository.spendCoins(cost, uid = currentUid)
                                    if (ok) clubBuilderRepository.unlockAndEquipPalette(palette)
                                    ok
                                },
                                onSelectKit = { kit, cost ->
                                    val ok = cost == 0 || statsRepository.spendCoins(cost, uid = currentUid)
                                    if (ok) clubBuilderRepository.unlockAndEquipKit(kit)
                                    ok
                                },
                                onUpdateIdentity = { clubName, clubTag, stadiumName, kitNumber ->
                                    clubBuilderRepository.updateIdentity(
                                        clubName = clubName,
                                        clubTag = clubTag,
                                        stadiumName = stadiumName,
                                        kitNumber = kitNumber
                                    )
                                },
                                onClaimMatchdayIncome = {
                                    val earned = clubBuilderRepository.markMatchdayIncomeClaimed()
                                    if (earned > 0) {
                                        statsRepository.awardCoins(earned, uid = currentUid)
                                    }
                                    earned
                                },
                                onBackClick = { isInClubBuilder = false }
                            )
                        }
                        AppDestination.StepHubLeaderboard -> {
                            val mergedBoard = remember(stepHubLeaderboard, stepCrownsState, userStats, currentUid) {
                                val others = stepHubLeaderboard.filterNot { it.isCurrentUser }
                                val existingMe = stepHubLeaderboard.firstOrNull { it.isCurrentUser }
                                val effectiveCrowns = maxOf(stepCrownsState.crowns, userStats.trophies, existingMe?.crowns ?: 0)
                                val effectiveLocked = stepCrownsState.legendaryLocked ||
                                    (existingMe?.legendaryLocked == true) ||
                                    effectiveCrowns >= com.stepan.stepball.model.StepCrownDivision.LEGENDARY.minCrowns
                                val syncedMe = StepCrownLeaderboardEntry(
                                    uid = currentUid ?: existingMe?.uid ?: "__local__",
                                    displayName = resolvedPlayerName(),
                                    username = userStats.profile.username.ifBlank { existingMe?.username.orEmpty() },
                                    initials = resolvedPlayerInitials(),
                                    crowns = effectiveCrowns,
                                    legendaryLocked = effectiveLocked,
                                    winStreak = maxOf(stepCrownsState.winStreak, existingMe?.winStreak ?: 0),
                                    gamesPlayed = maxOf(stepCrownsState.gamesPlayed, existingMe?.gamesPlayed ?: 0),
                                    profilePhotoData = userStats.profile.profilePhotoPath ?: existingMe?.profilePhotoData,
                                    isCurrentUser = true
                                )
                                (others + syncedMe).sortedWith(
                                    compareByDescending<StepCrownLeaderboardEntry> { it.crowns }
                                        .thenByDescending { it.legendaryLocked }
                                        .thenByDescending { it.winStreak }
                                        .thenBy { it.displayName }
                                )
                            }
                            val syncedState = remember(stepCrownsState, mergedBoard) {
                                val myEntry = mergedBoard.firstOrNull { it.isCurrentUser }
                                if (myEntry != null && myEntry.crowns != stepCrownsState.crowns) {
                                    stepCrownsState.copy(
                                        crowns = myEntry.crowns,
                                        legendaryLocked = stepCrownsState.legendaryLocked || myEntry.legendaryLocked
                                    )
                                } else {
                                    stepCrownsState
                                }
                            }
                            StepHubLeaderboardScreen(
                                crownsState = syncedState,
                                leaderboardEntries = mergedBoard,
                                friendUids = friends.map { it.id }.toSet(),
                                onBackClick = { isViewingStepHubLeaderboard = false }
                            )
                        }
                        is AppDestination.StepCardGame -> {
                            when (destination.modeId) {
                                "step_packs" -> StepPacksScreen(
                                    userStats = userStats,
                                    catalog = stepCardCatalog,
                                    collectionState = stepCardState,
                                    dailyState = stepHubDailyState,
                                    onOpenPack = { tier ->
                                        val spent = statsRepository.spendCoins(tier.costCoins, uid = currentUid)
                                        if (!spent) {
                                            Result.failure(IllegalStateException("Need ${tier.costCoins} StepCoins to open ${tier.title}!"))
                                        } else {
                                            stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.OPEN_PACK, 1)
                                            Result.success(stepCardRepository.applyPackOpen(tier))
                                        }
                                    },
                                    onClaimFreeDailyPack = {
                                        if (!stepHubDailyRepository.markFreeDailyPackClaimed()) {
                                            Result.failure(IllegalStateException("Free Daily Pack already claimed today!"))
                                        } else {
                                            Result.success(stepCardRepository.applyPackOpen(StepPackTier.ACADEMY))
                                        }
                                    },
                                    onSubmitDailySbc = { sbc ->
                                        val eval = StepHubDailyGenerator.evaluateSbc(
                                            sbc = sbc,
                                            collectionState = stepCardState,
                                            catalog = stepCardCatalog,
                                            completedToday = stepHubDailyState.dailySbcCompleted
                                        )
                                        if (!eval.canSubmit) {
                                            Result.failure(IllegalStateException("Meet both duplicate & binder conditions first!"))
                                        } else {
                                            val result = stepCardRepository.consumeDuplicatesAndOpenPack(
                                                requiredDupes = sbc.requiredDuplicates,
                                                rewardTier = sbc.rewardTier
                                            )
                                            if (result == null) {
                                                Result.failure(IllegalStateException("Not enough duplicate cards to trade!"))
                                            } else {
                                                stepHubDailyRepository.markDailySbcCompleted()
                                                stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.OPEN_PACK, 1)
                                                Result.success(result)
                                            }
                                        }
                                    },
                                    onQuickSellAllDuplicates = {
                                        val earned = stepCardRepository.quickSellAllDuplicates()
                                        if (earned > 0) statsRepository.awardCoins(earned, uid = currentUid)
                                        earned
                                    },
                                    onQuickSellSingleDuplicate = { cardId ->
                                        val earned = stepCardRepository.quickSellSingleDuplicate(cardId)
                                        if (earned > 0) statsRepository.awardCoins(earned, uid = currentUid)
                                        earned
                                    },
                                    onSetCaptainCard = { cardId -> stepCardRepository.setCaptainCard(cardId) },
                                    onTogglePinnedCard = { cardId -> stepCardRepository.togglePinnedCard(cardId) },
                                    onBackClick = { activeStepCardMode = null }
                                )
                                "step_clash" -> StepCardClashScreen(
                                    catalog = stepCardCatalog,
                                    collectionState = stepCardState,
                                    onMatchFinished = { won, myScore, aiScore, xpEarned, coinsEarned ->
                                        stepCardRepository.recordClashResult(won)
                                        if (won) {
                                            confettiTrigger += 1
                                            stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.CLASH_WIN, 1)
                                        }
                                        val clashBase = when {
                                            won -> 70
                                            myScore == aiScore -> 40
                                            else -> 25
                                        }
                                        awardStepHubCrowns(
                                            baseReward = clashBase,
                                            wrongAnswers = aiScore,
                                            wonMatch = won
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_clash",
                                                correctAnswers = myScore,
                                                totalQuestions = 5,
                                                xpEarned = xpEarned,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = { activeStepCardMode = null }
                                )
                                "step_draft" -> StepDraftXiScreen(
                                    catalog = stepCardCatalog,
                                    bestDraftScore = stepCardState.draftBestScore,
                                    onDraftMatchFinished = { draftScore, won, draw, goalsConceded, xpEarned, coinsEarned ->
                                        stepCardRepository.recordDraftResult(draftScore, won)
                                        stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.DRAFT_XI, 1)
                                        if (won) confettiTrigger += 1
                                        val draftBase = when {
                                            won -> 75
                                            draw -> 45
                                            else -> 25
                                        }
                                        awardStepHubCrowns(
                                            baseReward = draftBase,
                                            wrongAnswers = goalsConceded,
                                            wonMatch = won
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_draft",
                                                correctAnswers = if (won) 1 else 0,
                                                totalQuestions = 1,
                                                xpEarned = xpEarned,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = { activeStepCardMode = null }
                                )
                                "step_higher_lower" -> StepHigherLowerScreen(
                                    catalog = stepCardCatalog,
                                    bestStreak = stepCardState.higherLowerBestStreak,
                                    onRunFinished = { streak, xpEarned, coinsEarned ->
                                        stepCardRepository.recordHigherLowerStreak(streak)
                                        stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.HIGHER_LOWER_STREAK, streak)
                                        awardStepHubCrowns(
                                            baseReward = (25 + streak * 5).coerceIn(25, 75),
                                            wrongAnswers = 1,
                                            wonMatch = streak >= 3
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_higher_lower",
                                                correctAnswers = streak,
                                                totalQuestions = streak + 1,
                                                xpEarned = xpEarned,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = { activeStepCardMode = null }
                                )
                                "step_mystery" -> StepMysteryCardScreen(
                                    catalog = stepCardCatalog,
                                    bestScore = stepCardState.mysteryBestScore,
                                    onQuizFinished = { score, correct, xpEarned, coinsEarned ->
                                        stepCardRepository.recordMysteryScore(score)
                                        stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.MYSTERY_SOLVE, correct)
                                        if (correct >= 4) confettiTrigger += 1
                                        val (boostedXp, _) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "step_mystery", xpEarned)
                                        awardStepHubCrowns(
                                            baseReward = (25 + correct * 10).coerceIn(25, 75),
                                            wrongAnswers = (5 - correct).coerceAtLeast(0),
                                            wonMatch = correct >= 3
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_mystery",
                                                correctAnswers = correct,
                                                totalQuestions = 5,
                                                xpEarned = boostedXp,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = { activeStepCardMode = null }
                                )
                                "step_daily_match" -> StepMysteryCardScreen(
                                    catalog = stepCardCatalog,
                                    bestScore = stepCardState.mysteryBestScore,
                                    dailySeedDate = stepHubDailyState.date,
                                    onQuizFinished = { _, _, _, _ -> },
                                    onDailyQuizFinished = { score, correct, pattern, xpEarned, coinsEarned ->
                                        stepCardRepository.recordMysteryScore(score)
                                        stepHubDailyRepository.recordDailyMatchResult(score, correct, pattern)
                                        stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.MYSTERY_SOLVE, correct)
                                        if (correct >= 3) confettiTrigger += 1
                                        awardStepHubCrowns(
                                            baseReward = (30 + correct * 9).coerceIn(25, 75),
                                            wrongAnswers = (5 - correct).coerceAtLeast(0),
                                            wonMatch = correct >= 3
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_mystery",
                                                correctAnswers = correct,
                                                totalQuestions = 5,
                                                xpEarned = xpEarned,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = { activeStepCardMode = null }
                                )
                                "step_shootout" -> StepShootoutScreen(
                                    catalog = stepCardCatalog,
                                    totalShootoutWins = stepCardState.shootoutWins,
                                    onMatchFinished = { won, playerGoals, _, missedKicks, topBinsCount, xpEarned, coinsEarned ->
                                        stepCardRepository.recordShootoutResult(won, topBinsCount)
                                        if (won) confettiTrigger += 1
                                        val (boostedXp, _) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "step_shootout", xpEarned)
                                        awardStepHubCrowns(
                                            baseReward = if (won) (60 + topBinsCount * 3).coerceAtMost(75) else 25,
                                            wrongAnswers = missedKicks,
                                            wonMatch = won
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_shootout",
                                                correctAnswers = playerGoals,
                                                totalQuestions = (playerGoals + missedKicks).coerceAtLeast(1),
                                                xpEarned = boostedXp,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = { activeStepCardMode = null }
                                )
                                "step_radar" -> StepRadarScreen(
                                    catalog = stepCardCatalog,
                                    ownedCardIds = stepCardState.unlockedCardIds.toSet(),
                                    userCoins = userStats.coins,
                                    todayDateStr = stepHubDailyState.date,
                                    dailyCompletedToday = stepCardState.radarLastDailyDate == stepHubDailyState.date && stepHubDailyState.date.isNotBlank(),
                                    dailyWonToday = stepCardState.radarLastDailyWon,
                                    dailyGuessesToday = stepCardState.radarLastDailyGuesses,
                                    radarWins = stepCardState.radarWins,
                                    radarDailyStreak = stepCardState.radarDailyStreak,
                                    onSpendCoinsForPing = { cost ->
                                        statsRepository.spendCoins(cost, uid = currentUid)
                                    },
                                    onRoundFinished = { isDaily, won, guessCount, xpEarned, coinsEarned ->
                                        stepCardRepository.recordRadarResult(
                                            isDaily = isDaily,
                                            dateStr = stepHubDailyState.date,
                                            won = won,
                                            guessCount = guessCount
                                        )
                                        if (won) confettiTrigger += 1
                                        val (boostedXp, _) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "step_radar", xpEarned)
                                        val baseCrowns = when {
                                            !won -> 25
                                            guessCount <= 3 -> 75
                                            guessCount <= 5 -> 55
                                            else -> 40
                                        }
                                        awardStepHubCrowns(
                                            baseReward = baseCrowns,
                                            wrongAnswers = if (won) (guessCount - 1).coerceAtLeast(0) else 3,
                                            wonMatch = won
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_radar",
                                                correctAnswers = if (won) 1 else 0,
                                                totalQuestions = 1,
                                                xpEarned = boostedXp,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = { activeStepCardMode = null }
                                )
                                else -> {
                                    activeStepCardMode = null
                                }
                            }
                        }
                        AppDestination.ModeBreakdown -> {
                            ModeBreakdownScreen(
                                userStats = userStats,
                                onBackClick = { isViewingModeBreakdown = false }
                            )
                        }
                        AppDestination.EditProfile -> {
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
                        }
                        is AppDestination.FriendProfile -> {
                            val targetFriend = destination.friend
                            FriendProfileScreen(
                                friend = targetFriend,
                                friendsRepository = friendsRepository,
                                h2hRecord = h2hRecords[targetFriend.id],
                                stepCardCatalog = stepCardCatalog,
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
                        }
                        is AppDestination.OfflineQuiz -> {
                            val mode = destination.mode
                            key(destination.sessionId) {
                                when (mode.id) {
                                    "logo" -> GuessTheLogoScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("logo", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    "career" -> CareerPathScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("career", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    "stadium" -> GuessTheStadiumScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("stadium", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    "player" -> GuessThePlayerScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("player", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    "number" -> GuessTheNumberScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("number", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    "missing_xi" -> MissingXiScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("missing_xi", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    "transfer" -> GuessTheTransferScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("transfer", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    "impostor" -> WhosTheImpostorScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("impostor", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    "mixed" -> MixedQuizScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("mixed", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    "top_5" -> Top5Screen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        isPracticeMode = false,
                                        scoutedPlayerKeys = scoutedPlayerKeys,
                                        onRoundPlayAgainAward = { correct, total, xpEarned ->
                                            recordOfflineQuizRewards("top_5", correct, total, xpEarned)
                                        },
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("top_5", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    "score" -> GuessTheScoreScreen(
                                        difficultyLabel = mode.difficultyLevel,
                                        xpReward = mode.xpReward,
                                        onFinish = { correct, total, xpEarned ->
                                            finishOfflineQuiz("score", correct, total, xpEarned)
                                        },
                                        onCloseClick = { showQuizExitDialog = true }
                                    )
                                    else -> {
                                        activeMode = null
                                    }
                                }
                            }
                        }
                        AppDestination.MainTabs -> {
                            AnimatedContent(
                                targetState = selectedTab,
                                transitionSpec = {
                                    (fadeIn(tween(220, easing = FastOutSlowInEasing)) +
                                        scaleIn(initialScale = 0.985f, animationSpec = tween(220, easing = FastOutSlowInEasing))) togetherWith
                                        fadeOut(tween(160, easing = FastOutSlowInEasing))
                                },
                                label = "main_tab_transition"
                            ) { tab ->
                            when (tab) {
                            0 -> HomeScreen(
                                userStats = userStats,
                                listState = homeListState,
                                onOnlineClick = { navigateToTab(1) },
                                onStepHubClick = { openStepHubWithAnimation() },
                                onFriendsClick = { navigateToTab(3) },
                                onAccountClick = { navigateToTab(4) },
                                onModeClick = { selectedMode ->
                                    quizSessionId += 1
                                    activeMode = selectedMode
                                }
                            )
                            1 -> OnlinePlayScreen(
                                isSignedIn = currentUid != null,
                                listState = onlineListState,
                                friends = friends,
                                incomingInvites = activeIncomingInvites,
                                nowMs = inviteNowMs,
                                modes = onlineGameModes,
                                onBackClick = { navigateToTab(0) },
                                onHomeClick = { navigateToTab(0) },
                                onStepHubClick = { openStepHubWithAnimation() },
                                onFriendsClick = { navigateToTab(3) },
                                onAccountClick = { navigateToTab(4) },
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
                                        privateRoomRepository.destroyRoomIfHost(code, currentUid)
                                        onlineRepository.retractInvitesForRoom(code, currentUid)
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
                                        .getOrElse { err ->
                                            friendRequestNotifier.cancelGameInviteNotification(invite)
                                            onlineRepository.respondToGameInvite(invite.id, "expired")
                                            return@OnlinePlayScreen Result.failure(err)
                                        }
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
                                    } else {
                                        friendRequestNotifier.cancelGameInviteNotification(invite)
                                        onlineRepository.respondToGameInvite(invite.id, "expired")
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
                            2 -> {
                                val unifiedCrowns = maxOf(stepCrownsState.crowns, userStats.trophies)
                                val syncedStepHubCrowns = remember(stepCrownsState, unifiedCrowns) {
                                    if (unifiedCrowns != stepCrownsState.crowns) {
                                        stepCrownsState.copy(
                                            crowns = unifiedCrowns,
                                            legendaryLocked = stepCrownsState.legendaryLocked ||
                                                unifiedCrowns >= com.stepan.stepball.model.StepCrownDivision.LEGENDARY.minCrowns
                                        )
                                    } else {
                                        stepCrownsState
                                    }
                                }
                                val myStepHubRank = remember(stepHubLeaderboard, syncedStepHubCrowns) {
                                    val others = stepHubLeaderboard.filterNot { it.isCurrentUser }
                                    val higherCount = others.count { it.crowns > syncedStepHubCrowns.crowns }
                                    if (stepHubLeaderboard.isNotEmpty() || syncedStepHubCrowns.crowns > 0) {
                                        higherCount + 1
                                    } else {
                                        null
                                    }
                                }
                                val myDailyFriendsBoard = remember(dailyMatchLeaderboardAll, friends, stepHubDailyState, currentUid, userStats.profile) {
                                    val friendIds = friends.map { it.id }.toSet()
                                    val filtered = dailyMatchLeaderboardAll.filter { it.isCurrentUser || it.uid in friendIds }
                                    val hasMe = filtered.any { it.isCurrentUser }
                                    val merged = if (stepHubDailyState.dailyMatchCompleted && !hasMe) {
                                        filtered + DailyMatchLeaderboardEntry(
                                            uid = currentUid ?: "local",
                                            displayName = resolvedPlayerName(),
                                            initials = resolvedPlayerInitials(),
                                            profilePhotoData = userStats.profile.profilePhotoPath,
                                            score = stepHubDailyState.dailyMatchScore,
                                            correctCount = stepHubDailyState.dailyMatchCorrect,
                                            pattern = stepHubDailyState.dailyMatchPattern,
                                            isCurrentUser = true
                                        )
                                    } else {
                                        filtered
                                    }
                                    merged.sortedWith(
                                        compareByDescending<DailyMatchLeaderboardEntry> { it.score }
                                            .thenByDescending { it.correctCount }
                                            .thenBy { it.displayName }
                                    )
                                }
                                StepHubScreen(
                                    userStats = userStats.copy(trophies = unifiedCrowns),
                                    listState = stepHubListState,
                                    roadState = roadToFinalState,
                                    clubState = clubState,
                                    stepCardState = stepCardState,
                                    stepCardCatalog = stepCardCatalog,
                                    stepCardCatalogSize = stepCardCatalog.size,
                                    crownsState = syncedStepHubCrowns,
                                    stepHubRank = myStepHubRank,
                                    dailyState = stepHubDailyState,
                                    dailyMatchFriendsBoard = myDailyFriendsBoard,
                                    onHomeClick = { navigateToTab(0) },
                                    onOnlineClick = { navigateToTab(1) },
                                    onFriendsClick = { navigateToTab(3) },
                                    onAccountClick = { navigateToTab(4) },
                                    onOpenStepHubLeaderboard = { isViewingStepHubLeaderboard = true },
                                    onOpenRoadToFinal = {
                                        if (!showRoadToFinalEntrance) {
                                            showRoadToFinalEntrance = true
                                        }
                                    },
                                    onOpenClubBuilder = {
                                        if (!showClubBuilderEntrance) {
                                            showClubBuilderEntrance = true
                                        }
                                    },
                                    onOpenStepPacks = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_packs" },
                                    onOpenStepClash = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_clash" },
                                    onOpenStepDraft = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_draft" },
                                    onOpenStepHigherLower = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_higher_lower" },
                                    onOpenStepMystery = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_mystery" },
                                    onOpenStepShootout = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_shootout" },
                                    onOpenStepRadar = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_radar" },
                                    onOpenDailyMatch = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_daily_match" },
                                    onClaimDailyObjective = { obj ->
                                        if (stepHubDailyRepository.markObjectiveClaimed(obj.spec.type.id)) {
                                            confettiTrigger += 1
                                            when (val reward = obj.spec.reward) {
                                                is DailyObjectiveReward.Coins -> {
                                                    scope.launch { statsRepository.awardCoins(reward.amount, uid = currentUid) }
                                                    Toast.makeText(applicationContext, "Objective claimed! +${reward.amount} StepCoins", Toast.LENGTH_SHORT).show()
                                                }
                                                is DailyObjectiveReward.Xp -> {
                                                    scope.launch {
                                                        statsRepository.recordGameResult(
                                                            modeId = "daily_objective",
                                                            correctAnswers = 1,
                                                            totalQuestions = 1,
                                                            xpEarned = reward.amount,
                                                            uid = currentUid,
                                                            coinRewardOverride = 0
                                                        )
                                                    }
                                                    Toast.makeText(applicationContext, "Objective claimed! +${reward.amount} XP", Toast.LENGTH_SHORT).show()
                                                }
                                                is DailyObjectiveReward.Pack -> {
                                                    pendingStepHubPackReveal = stepCardRepository.applyPackOpen(reward.tier)
                                                }
                                            }
                                        }
                                    },
                                    onClaimDailyBonusPack = {
                                        if (stepHubDailyRepository.markDailyBonusPackClaimed()) {
                                            confettiTrigger += 1
                                            pendingStepHubPackReveal = stepCardRepository.applyPackOpen(StepPackTier.ELITE)
                                        }
                                    },
                                    onPurchaseVaultOffer = { offer ->
                                        val spent = statsRepository.spendCoins(offer.saleCostCoins, uid = currentUid)
                                        if (!spent) {
                                            Result.failure(IllegalStateException("Need ${offer.saleCostCoins} StepCoins!"))
                                        } else {
                                            when (offer.kind) {
                                                VaultOfferKind.FEATURED_CARD -> {
                                                    val card = offer.featuredCard
                                                        ?: return@StepHubScreen Result.failure(IllegalStateException("Card unavailable"))
                                                    stepCardRepository.grantSpecificCard(card)
                                                    stepHubDailyRepository.markVaultSlotPurchased(offer.slotIndex)
                                                    confettiTrigger += 1
                                                    Result.success("${card.name} (${card.ovr} OVR) added to your Binder!")
                                                }
                                                VaultOfferKind.RARE_COSMETIC -> {
                                                    when (val target = offer.cosmeticTarget) {
                                                        is VaultCosmeticTarget.Kit -> {
                                                            clubBuilderRepository.unlockAndEquipKit(target.kit)
                                                            stepHubDailyRepository.markVaultSlotPurchased(offer.slotIndex)
                                                        }
                                                        is VaultCosmeticTarget.Palette -> {
                                                            clubBuilderRepository.unlockAndEquipPalette(target.palette)
                                                            stepHubDailyRepository.markVaultSlotPurchased(offer.slotIndex)
                                                        }
                                                        is VaultCosmeticTarget.Emblem -> {
                                                            clubBuilderRepository.unlockAndEquipEmblem(target.emblem)
                                                            stepHubDailyRepository.markVaultSlotPurchased(offer.slotIndex)
                                                        }
                                                        is VaultCosmeticTarget.TikiTakaMark -> {
                                                            stepHubDailyRepository.markVaultSlotPurchased(
                                                                slotIndex = offer.slotIndex,
                                                                unlockedTikiTakaMarkId = target.mark.id
                                                            )
                                                        }
                                                        null -> stepHubDailyRepository.markVaultSlotPurchased(offer.slotIndex)
                                                    }
                                                    confettiTrigger += 1
                                                    Result.success("Unlocked ${offer.title}!")
                                                }
                                                VaultOfferKind.DISCOUNTED_PACK -> {
                                                    val tier = offer.packTier ?: StepPackTier.ELITE
                                                    stepHubDailyRepository.markVaultSlotPurchased(offer.slotIndex)
                                                    stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.OPEN_PACK, 1)
                                                    pendingStepHubPackReveal = stepCardRepository.applyPackOpen(tier)
                                                    Result.success("Opened Vault ${tier.title}!")
                                                }
                                            }
                                        }
                                    }
                                )
                            }
                            3 -> FriendsScreen(
                                userStats = userStats,
                                listState = friendsListState,
                                friends = friends,
                                globalPlayers = globalPlayers,
                                friendRequests = friendRequests,
                                h2hRecords = h2hRecords,
                                userEmail = currentUser?.email,
                                isSignedIn = currentUid != null,
                                onHomeClick = { navigateToTab(0) },
                                onOnlineClick = { navigateToTab(1) },
                                onStepHubClick = { openStepHubWithAnimation() },
                                onAccountClick = { navigateToTab(4) },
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
                            4 -> ProfileScreen(
                                userStats = userStats,
                                clubState = clubState,
                                stepCardState = stepCardState,
                                stepCardCatalog = stepCardCatalog,
                                listState = profileListState,
                                unlockedCupTrophies = roadToFinalState.unlockedCupTrophies,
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
                                onStepHubClick = { openStepHubWithAnimation() },
                                onFriendsClick = { navigateToTab(3) },
                                onEditProfileClick = { isEditingProfile = true },
                                onModeBreakdownClick = { isViewingModeBreakdown = true },
                                onClubCardClick = {
                                    if (!showClubBuilderEntrance) {
                                        showClubBuilderEntrance = true
                                    }
                                },
                                onSetCaptainCard = { cardId -> stepCardRepository.setCaptainCard(cardId) },
                                onTogglePinnedCard = { cardId -> stepCardRepository.togglePinnedCard(cardId) }
                            )
                            }
                            }
                        }
                        }
                    }
                }
                    CelebrationConfettiOverlay(triggerKey = confettiTrigger)

                    if (showStepHubEntrance) {
                        StepHubEntranceOverlay(
                            onSwitchToStepHub = { navigateToTab(2) },
                            onFinished = { showStepHubEntrance = false }
                        )
                    }

                    if (showRoadToFinalEntrance) {
                        RoadToFinalEntranceOverlay(
                            roadState = roadToFinalState,
                            onRevealKnockoutPath = { isInRoadToFinal = true },
                            onFinished = { showRoadToFinalEntrance = false }
                        )
                    }

                    if (showClubBuilderEntrance) {
                        ClubBuilderEntranceOverlay(
                            clubState = clubState,
                            onRevealClub = { isInClubBuilder = true },
                            onFinished = { showClubBuilderEntrance = false }
                        )
                    }

                    pendingStepCardEntranceMode?.let { launchingMode ->
                        StepCardModeEntranceOverlay(
                            modeId = launchingMode,
                            onRevealMode = { activeStepCardMode = launchingMode },
                            onFinished = { pendingStepCardEntranceMode = null }
                        )
                    }

                    pendingStepHubPackReveal?.let { revealResult ->
                        PackRevealDialog(
                            result = revealResult,
                            onHighRarityRevealed = { confettiTrigger += 1 },
                            onDismiss = { pendingStepHubPackReveal = null }
                        )
                    }

                    if (showRoomExitDialog && activeOnlineRoom != null) {
                        AlertDialog(
                            onDismissRequest = { showRoomExitDialog = false },
                            containerColor = SurfaceContainerLowest,
                            shape = RoundedCornerShape(24.dp),
                            title = {
                                Text(
                                    text = "Leave room?",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                            },
                            text = {
                                Text(
                                    text = "Are you sure you want to leave? If you created this room, it will be closed and any pending friend invites will be cancelled.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceVariant
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        val code = activeOnlineRoom?.roomCode
                                        showRoomExitDialog = false
                                        if (code != null) {
                                            leaveActiveOnlineRoom(code)
                                        }
                                    },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Primary,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "Leave",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { showRoomExitDialog = false }
                                ) {
                                    Text(
                                        text = "Stay",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }
                        )
                    }

                    if (showQuizExitDialog && activeMode != null) {
                        AlertDialog(
                            onDismissRequest = { showQuizExitDialog = false },
                            containerColor = SurfaceContainerLowest,
                            shape = RoundedCornerShape(24.dp),
                            title = {
                                Text(
                                    text = "Leave ${activeMode?.title ?: "quiz"}?",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                            },
                            text = {
                                Text(
                                    text = "Are you sure you want to exit? Your progress in this match won't be saved.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceVariant
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        showQuizExitDialog = false
                                        activeMode = null
                                    },
                                    shape = FullRoundedShape,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Primary,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "Exit",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { showQuizExitDialog = false }
                                ) {
                                    Text(
                                        text = "Stay",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}