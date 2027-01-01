package com.stepan.stepball

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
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
import com.stepan.stepball.data.AdminControlRepository
import com.stepan.stepball.data.AuthRepository
import com.stepan.stepball.data.ClubBuilderRepository
import com.stepan.stepball.data.CupTrophy
import com.stepan.stepball.data.FindImposterRepository
import com.stepan.stepball.data.FriendRequestNotifier
import com.stepan.stepball.data.FriendsRepository
import com.stepan.stepball.data.H2HRepository
import com.stepan.stepball.data.LiveQuizRepository
import com.stepan.stepball.data.OnlineQuizDuelRepository
import com.stepan.stepball.data.PresenceRepository
import com.stepan.stepball.data.PrivateRoomRepository
import com.stepan.stepball.data.RoadToFinalRepository
import com.stepan.stepball.data.StepCardRepository
import com.stepan.stepball.data.StepCrownsRepository
import com.stepan.stepball.data.StepDorAccountSession
import com.stepan.stepball.data.StepDorGalaRepository
import com.stepan.stepball.data.StepHubDailyRepository
import com.stepan.stepball.data.StepHubTrophyRepository
import com.stepan.stepball.data.StreakReminderManager
import com.stepan.stepball.data.TikiTakaEngine
import com.stepan.stepball.data.TikiTakaOnlineRepository
import com.stepan.stepball.data.UserStatsRepository
import com.stepan.stepball.model.AdminBroadcastCategory
import com.stepan.stepball.model.AdminBroadcastNotification
import com.stepan.stepball.model.AdminControlRules
import com.stepan.stepball.model.AdminCustomPopup
import com.stepan.stepball.model.AdminWorkbenchState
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
import com.stepan.stepball.model.PublicAppControlState
import com.stepan.stepball.model.StadiumTier
import com.stepan.stepball.model.StepCardUtility
import com.stepan.stepball.model.StepCrownLeaderboardEntry
import com.stepan.stepball.model.StepDorGalaRules
import com.stepan.stepball.model.StepDorGalaSnapshot
import com.stepan.stepball.model.StepDorWinnerRecord
import com.stepan.stepball.model.StepHubDailyGenerator
import com.stepan.stepball.model.StepHubTrophyRules
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.StepPackTier
import com.stepan.stepball.model.TrophyNotificationPayload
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
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.model.onlineGameModes
import com.stepan.stepball.ui.components.AccountSuspendedOverlay
import com.stepan.stepball.ui.components.AdminAnnouncementPopup
import com.stepan.stepball.ui.components.CelebrationConfettiOverlay
import com.stepan.stepball.ui.components.GameLockedPopup
import com.stepan.stepball.ui.components.MaintenanceModeOverlay
import com.stepan.stepball.ui.components.StepCardModeEntranceOverlay
import com.stepan.stepball.ui.components.StepCrownsBannerEvent
import com.stepan.stepball.ui.components.StepCrownsRewardBanner
import com.stepan.stepball.ui.components.StepDorGalaPopup
import com.stepan.stepball.ui.components.TrophyCeremonyOverlay
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.screens.AdminControlCenterScreen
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
import com.stepan.stepball.ui.screens.StepBallonGauntletScreen
import com.stepan.stepball.ui.screens.StepCardClashScreen
import com.stepan.stepball.ui.screens.StepCareerAuctionScreen
import com.stepan.stepball.ui.screens.StepDraftXiScreen
import com.stepan.stepball.ui.screens.StepHigherLowerScreen
import com.stepan.stepball.ui.screens.StepHubEntranceOverlay
import com.stepan.stepball.ui.screens.StepHubLeaderboardScreen
import com.stepan.stepball.ui.screens.StepHubScreen
import com.stepan.stepball.ui.screens.StepHubStatsScreen
import com.stepan.stepball.ui.screens.StepMysteryCardScreen
import com.stepan.stepball.ui.screens.StepTouchlineManagerScreen
import com.stepan.stepball.ui.screens.StepVarRefereeScreen
import com.stepan.stepball.ui.screens.StepPacksScreen
import com.stepan.stepball.ui.screens.StepRadarScreen
import com.stepan.stepball.ui.screens.StepShootoutScreen
import com.stepan.stepball.ui.screens.StepTrebleChallengeScreen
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
    data object AdminCenter : AppDestination { override val key = "admin_center" }
    data class StepCardGame(val modeId: String) : AppDestination { override val key = "stepcard_$modeId" }
    data object ModeBreakdown : AppDestination { override val key = "mode_breakdown" }
    data object StepHubStats : AppDestination { override val key = "stephub_stats" }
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
        val stepHubTrophyRepository = StepHubTrophyRepository(applicationContext)
        val stepDorGalaRepository = StepDorGalaRepository(applicationContext)
        val adminControlRepository = AdminControlRepository(applicationContext)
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
                var showStepHubExitDialog by remember { mutableStateOf(false) }
                var activeOnlineRoom by remember { mutableStateOf<OnlineRoomHeader?>(null) }
                var showRoomExitDialog by remember { mutableStateOf(false) }
                var showStepHubEntrance by remember { mutableStateOf(false) }
                var showRoadToFinalEntrance by remember { mutableStateOf(false) }
                var showClubBuilderEntrance by remember { mutableStateOf(false) }
                var pendingStepCardEntranceMode by remember { mutableStateOf<String?>(null) }
                var quizSessionId by remember { mutableIntStateOf(0) }
                var isEditingProfile by remember { mutableStateOf(false) }
                var isViewingModeBreakdown by remember { mutableStateOf(false) }
                var isViewingStepHubStats by remember { mutableStateOf(false) }
                var isInRoadToFinal by remember { mutableStateOf(false) }
                var isInClubBuilder by remember { mutableStateOf(false) }
                var isViewingStepHubLeaderboard by remember { mutableStateOf(false) }
                var isViewingAdminCenter by remember { mutableStateOf(false) }
                var activeAdminPopup by remember { mutableStateOf<AdminCustomPopup?>(null) }
                var lockedFeaturePopup by remember { mutableStateOf<Triple<String, String, (() -> Unit)?>?>(null) }
                var activeStepCardMode by remember { mutableStateOf<String?>(null) }
                var pendingStepHubPackReveal by remember { mutableStateOf<PackOpenResult?>(null) }
                var activeTrophyCeremony by remember { mutableStateOf<TrophyNotificationPayload?>(null) }
                var activeStepCrownsBanner by remember { mutableStateOf<StepCrownsBannerEvent?>(null) }
                var activeStepDorGalaWinner by remember { mutableStateOf<StepDorWinnerRecord?>(null) }
                var activeStepDorGalaIsLiveJan1 by remember { mutableStateOf(false) }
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
                            isViewingStepHubStats = false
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

                fun leaveActiveOnlineRoom(roomCode: String, noticeMessage: String? = null) {
                    activeOnlineRoom = null
                    showRoomExitDialog = false
                    if (!noticeMessage.isNullOrBlank()) {
                        Toast.makeText(applicationContext, noticeMessage, Toast.LENGTH_SHORT).show()
                    }
                    val uid = currentUid ?: return
                    scope.launch {
                        // Always retract any pending invites sent by this user for this room,
                        // and expire/delete the room immediately if this user is the host or if emptied.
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
                        isViewingAdminCenter ||
                        activeStepCardMode != null ||
                        isEditingProfile ||
                        isViewingModeBreakdown ||
                        isViewingStepHubStats ||
                        viewingFriendProfile != null ||
                        tabHistory.isNotEmpty() ||
                        selectedTab != 0
                    )

                BackHandler(enabled = canNavigateBack) {
                    when {
                        activeOnlineRoom != null -> showRoomExitDialog = true
                        activeMode != null -> showQuizExitDialog = true
                        isInRoadToFinal -> showStepHubExitDialog = true
                        isInClubBuilder -> isInClubBuilder = false
                        isViewingStepHubLeaderboard -> isViewingStepHubLeaderboard = false
                        isViewingAdminCenter -> isViewingAdminCenter = false
                        activeStepCardMode != null -> {
                            if (activeStepCardMode == "step_packs") {
                                activeStepCardMode = null
                            } else {
                                showStepHubExitDialog = true
                            }
                        }
                        isEditingProfile -> isEditingProfile = false
                        isViewingModeBreakdown -> isViewingModeBreakdown = false
                        isViewingStepHubStats -> isViewingStepHubStats = false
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
                                // Going background / offline immediately revokes & closes any active room
                                activeOnlineRoom?.roomCode?.let { code ->
                                    leaveActiveOnlineRoom(code)
                                }
                            }
                            else -> Unit
                        }
                    }
                    lifecycle.addObserver(observer)
                    onDispose {
                        lifecycle.removeObserver(observer)
                        currentUid?.let { presenceRepository.setOnlineStatus(it, online = false) }
                        activeOnlineRoom?.roomCode?.let { code ->
                            leaveActiveOnlineRoom(code)
                        }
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
                    stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.ANY_OFFLINE_QUIZ, 1)
                    if (correct > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.CORRECT_ANSWERS, correct)
                    if (boostedXp > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.XP_EARNED, boostedXp)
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
                val stepHubTrophyState by stepHubTrophyRepository.state.collectAsState()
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

                LaunchedEffect(currentUid) {
                    if (currentUid != null) {
                        LiveQuizRepository.startListening()
                    } else {
                        LiveQuizRepository.stopListening()
                    }
                }

                val publicAppControl by remember(currentUid) {
                    if (currentUid != null) adminControlRepository.observePublicControlState()
                    else flowOf(PublicAppControlState(isLoaded = true))
                }.collectAsState(initial = PublicAppControlState())

                LaunchedEffect(publicAppControl.liveConfig) {
                    statsRepository.activeLiveConfig = publicAppControl.liveConfig
                }

                // Deliver global admin broadcast notifications to all signed-in users
                LaunchedEffect(currentUid, publicAppControl.broadcasts) {
                    if (currentUid != null && publicAppControl.broadcasts.isNotEmpty()) {
                        friendRequestNotifier.notifyForAdminBroadcasts(currentUid, publicAppControl.broadcasts)
                    }
                }

                // Show any unseen active admin popup when user enters the game
                LaunchedEffect(showLoadingScreen, currentUid, publicAppControl.isLoaded, publicAppControl.activePopups, activeStepDorGalaWinner) {
                    if (!showLoadingScreen && publicAppControl.isLoaded && activeStepDorGalaWinner == null && activeAdminPopup == null) {
                        val dismissed = adminControlRepository.getDismissedPopupIds(currentUid)
                        val nextPopup = AdminControlRules.nextUnseenPopup(publicAppControl.activePopups, dismissed)
                        if (nextPopup != null) {
                            activeAdminPopup = nextPopup
                            if (nextPopup.bonusCoins > 0) confettiTrigger += 1
                        }
                    }
                }

                fun awardStepHubCrowns(baseReward: Int, wrongAnswers: Int, wonMatch: Boolean) {
                    val effectiveBase = publicAppControl.liveConfig.applyCrownsEvent(baseReward)
                    val delta = stepCrownsRepository.recordStepHubMatch(
                        baseRewardCrowns = effectiveBase,
                        wrongAnswersCount = wrongAnswers,
                        wonMatch = wonMatch
                    )
                    stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.ANY_STEPHUB_MATCH, 1)
                    if (delta.netDelta > 0) {
                        stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.CROWNS_EARNED, delta.netDelta)
                    }
                    scope.launch {
                        statsRepository.setTrophiesLocal(delta.newCrowns)
                    }
                    if (delta.promoted) confettiTrigger += 1
                    activeStepCrownsBanner = StepCrownsBannerEvent(
                        id = System.nanoTime(),
                        delta = delta
                    )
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
                        stepHubTrophyRepository.bindUser(currentUid)
                        // Clean up any orphaned rooms left behind by a previous force-close/crash
                        if (activeOnlineRoom == null) {
                            privateRoomRepository.closeAllRoomsHostedBy(currentUid)
                        }
                    } else {
                        roadToFinalRepository.unbindUser()
                        clubBuilderRepository.unbindUser()
                        stepCardRepository.unbindUser()
                        stepCrownsRepository.unbindUser()
                        stepHubDailyRepository.unbindUser()
                        stepHubTrophyRepository.unbindUser()
                    }
                }
                DisposableEffect(Unit) {
                    onDispose {
                        roadToFinalRepository.unbindUser()
                        clubBuilderRepository.unbindUser()
                        stepCardRepository.unbindUser()
                        stepCrownsRepository.unbindUser()
                        stepHubDailyRepository.unbindUser()
                        stepHubTrophyRepository.unbindUser()
                    }
                }

                val friends by remember(currentUid) {
                    if (currentUid != null) friendsRepository.observeFriends(currentUid)
                    else flowOf(emptyList<FriendEntry>())
                }.collectAsState(initial = emptyList())

                // Notify user in real time whenever a friend wins a StepHub trophy or Annual Ballon d'Or
                LaunchedEffect(currentUid, friends) {
                    if (currentUid != null && friends.isNotEmpty()) {
                        friendRequestNotifier.notifyForFriendTrophies(currentUid, friends)
                    }
                }

                // Automatically migrate legacy Road to the Final & Club Builder cups into the unified Trophy Cabinet
                LaunchedEffect(currentUid, roadToFinalState.unlockedCupTrophies) {
                    if (roadToFinalState.unlockedCupTrophies.isNotEmpty()) {
                        stepHubTrophyRepository.syncLegacyCupTrophies(roadToFinalState.unlockedCupTrophies)
                    }
                }

                val stepDorAccountSession by remember(currentUid) {
                    stepDorGalaRepository.observeAccountSession(currentUid)
                }.collectAsState(initial = StepDorAccountSession())

                val adminWorkbench by remember(currentUid, stepDorAccountSession.isAdmin) {
                    if (currentUid != null && stepDorAccountSession.isAdmin) {
                        adminControlRepository.observeAdminWorkbench(isAdmin = true)
                    } else {
                        flowOf(AdminWorkbenchState())
                    }
                }.collectAsState(initial = AdminWorkbenchState())

                fun isFeatureLockedForUser(
                    modeId: String? = null,
                    tabKey: String? = null,
                    title: String = "Temporarily Locked",
                    onAdminBypass: (() -> Unit)? = null
                ): Boolean {
                    val cfg = publicAppControl.liveConfig
                    if (tabKey != null && cfg.isTabLocked(tabKey)) {
                        lockedFeaturePopup = Triple(title, cfg.lockReasonForTab(tabKey), onAdminBypass)
                        return true
                    }
                    if (modeId != null && cfg.isModeLocked(modeId)) {
                        lockedFeaturePopup = Triple(title, cfg.lockReasonForMode(modeId), onAdminBypass)
                        return true
                    }
                    return false
                }

                fun openAdminStepDorGalaPreview() {
                    if (!stepDorAccountSession.isAdmin) return
                    val serverYear = stepDorAccountSession.verifiedServerDate?.year
                        ?: java.time.LocalDate.now().year
                    val topEntry = stepHubLeaderboard.maxByOrNull { it.yearlyCrownsFor(serverYear) }
                    activeStepDorGalaWinner = if (topEntry != null) {
                        StepDorWinnerRecord(
                            year = serverYear,
                            uid = topEntry.uid,
                            displayName = topEntry.displayName,
                            username = topEntry.username,
                            initials = topEntry.initials,
                            profilePhotoData = topEntry.profilePhotoData,
                            yearlyCrowns = maxOf(topEntry.yearlyCrownsFor(serverYear), topEntry.crowns),
                            totalTrophiesWon = maxOf(stepHubTrophyState.totalTrophiesWon, 4),
                            level = if (topEntry.isCurrentUser) userStats.currentLevel else 22,
                            accuracyPercent = if (topEntry.isCurrentUser) userStats.accuracyPercent else 89,
                            gamesPlayed = maxOf(topEntry.gamesPlayed, 64),
                            bestStreak = maxOf(topEntry.winStreak, 9),
                            divisionTitle = topEntry.division.title,
                            clubName = if (topEntry.isCurrentUser) clubState.clubName else "StepBall FC",
                            stadiumName = if (topEntry.isCurrentUser) clubState.stadiumName else "Step Arena",
                            stepDorTitlesCount = 1,
                            isCurrentUser = topEntry.isCurrentUser
                        )
                    } else {
                        StepDorWinnerRecord(
                            year = serverYear,
                            uid = currentUid ?: "preview_champ",
                            displayName = userStats.profile.displayName.ifBlank { userStats.name },
                            username = userStats.profile.username.trim().removePrefix("@"),
                            initials = userStats.initials.ifBlank { "AD" },
                            profilePhotoData = userStats.profile.profilePhotoPath,
                            yearlyCrowns = maxOf(stepCrownsState.currentYearCrowns, 8_450),
                            totalTrophiesWon = maxOf(stepHubTrophyState.totalTrophiesWon, 6),
                            level = userStats.currentLevel,
                            accuracyPercent = userStats.accuracyPercent.coerceAtLeast(86),
                            gamesPlayed = userStats.gamesPlayed.coerceAtLeast(75),
                            bestStreak = userStats.bestStreak.coerceAtLeast(11),
                            divisionTitle = stepCrownsState.division.title,
                            clubName = clubState.clubName,
                            stadiumName = clubState.stadiumName,
                            stepDorTitlesCount = 1,
                            isCurrentUser = true
                        )
                    }
                    activeStepDorGalaIsLiveJan1 = true
                    confettiTrigger += 1
                }

                val stepDorGalaSnapshot by remember(currentUid, stepDorAccountSession.verifiedServerDate) {
                    stepDorGalaRepository.observeGalaSnapshot(
                        currentUid = currentUid,
                        verifiedServerDate = stepDorAccountSession.verifiedServerDate
                    )
                }.collectAsState(initial = StepDorGalaSnapshot())

                // Notify the Step d'Or winner when other players send applause / congratulations
                LaunchedEffect(currentUid, stepDorGalaSnapshot.congratulationsByYear) {
                    if (currentUid != null) {
                        val allCongrats = stepDorGalaSnapshot.congratulationsByYear.values.flatten()
                        friendRequestNotifier.notifyForStepDorCongratulations(currentUid, allCongrats)
                    }
                }

                // Annual January 1st Step d'Or Gala: strictly verified against Firebase server date (immune to device clock spoofing)
                LaunchedEffect(
                    currentUid,
                    stepDorAccountSession.verifiedServerDate,
                    stepHubLeaderboard,
                    stepHubTrophyState.lastClaimedBallonDorYear,
                    clubState,
                    userStats.gamesPlayed
                ) {
                    val serverDate = stepDorAccountSession.verifiedServerDate ?: return@LaunchedEffect
                    val awardYear = StepHubTrophyRules.eligibleBallonDorYear(
                        now = serverDate,
                        lastClaimedYear = stepHubTrophyState.lastClaimedBallonDorYear,
                        allTimeLeaderboard = stepHubLeaderboard,
                        currentUid = currentUid
                    )
                    if (awardYear != null && currentUid != null) {
                        val displayName = userStats.profile.displayName.ifBlank { userStats.name }
                        val myEntry = stepHubLeaderboard.firstOrNull { it.uid == currentUid }
                        val yearlyCrowns = maxOf(
                            myEntry?.yearlyCrownsFor(awardYear) ?: 0,
                            stepCrownsState.previousYearCrowns.takeIf { stepCrownsState.previousYear == awardYear } ?: 0,
                            stepCrownsState.annualCrowns,
                            stepCrownsState.crowns
                        )
                        val payload = stepHubTrophyRepository.awardTrophy(
                            type = StepHubTrophyType.BALLON_DOR,
                            winnerName = displayName,
                            year = awardYear
                        )
                        val winnerRecord = StepDorWinnerRecord(
                            year = awardYear,
                            uid = currentUid,
                            displayName = displayName,
                            username = userStats.profile.username.trim().removePrefix("@"),
                            initials = userStats.initials.ifBlank { displayName.take(2).uppercase() },
                            profilePhotoData = userStats.profile.profilePhotoPath,
                            yearlyCrowns = yearlyCrowns,
                            totalTrophiesWon = stepHubTrophyState.totalTrophiesWon + 1,
                            level = userStats.currentLevel,
                            accuracyPercent = userStats.accuracyPercent,
                            gamesPlayed = maxOf(userStats.gamesPlayed, stepCrownsState.gamesPlayed),
                            bestStreak = maxOf(userStats.bestStreak, stepCrownsState.winStreak),
                            divisionTitle = stepCrownsState.division.title,
                            clubName = clubState.clubName,
                            stadiumName = clubState.stadiumName,
                            stepDorTitlesCount = (stepHubTrophyState.earned[StepHubTrophyType.BALLON_DOR.id]?.count ?: 0) + 1,
                            awardedAtMs = System.currentTimeMillis(),
                            isCurrentUser = true
                        )
                        stepDorGalaRepository.recordWinnerSnapshot(currentUid, winnerRecord)
                        if (StepDorGalaRules.isJan1GalaDay(serverDate)) {
                            stepDorGalaRepository.markJan1GalaPopupSeen(currentUid, awardYear)
                            activeStepDorGalaWinner = winnerRecord
                            activeStepDorGalaIsLiveJan1 = true
                        } else {
                            activeTrophyCeremony = payload
                        }
                        confettiTrigger += 1
                    }
                }

                // Every server-verified January 1st, ALL users entering the game see the Step d'Or Winner Gala Popup!
                LaunchedEffect(showLoadingScreen, currentUid, stepDorGalaSnapshot.isLoaded, stepDorGalaSnapshot.activeJan1Winner) {
                    if (!showLoadingScreen && stepDorGalaSnapshot.isLoaded) {
                        val liveWinner = stepDorGalaSnapshot.activeJan1Winner
                        if (liveWinner != null &&
                            activeStepDorGalaWinner == null &&
                            !stepDorGalaRepository.hasSeenJan1GalaPopup(currentUid, liveWinner.year)
                        ) {
                            stepDorGalaRepository.markJan1GalaPopupSeen(currentUid, liveWinner.year)
                            activeStepDorGalaWinner = liveWinner
                            activeStepDorGalaIsLiveJan1 = true
                            confettiTrigger += 1
                        }
                    }
                }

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
                var lastRoomInteractionMs by remember(activeRoomCode) { mutableLongStateOf(System.currentTimeMillis()) }

                // Admin startup sweep: automatically purge stale/expired legacy rooms in online_rooms
                LaunchedEffect(currentUid, stepDorAccountSession.isAdmin) {
                    if (currentUid != null && stepDorAccountSession.isAdmin) {
                        privateRoomRepository.purgeExpiredRooms()
                    }
                }

                // Observe live room transitions; auto-exit if the room is deleted, expired, or abandoned
                LaunchedEffect(activeRoomCode) {
                    if (activeRoomCode == null) {
                        liveRoomHeader = null
                        showRoomExitDialog = false
                        return@LaunchedEffect
                    }
                    lastRoomInteractionMs = System.currentTimeMillis()
                    var sawExistingRoom = false
                    privateRoomRepository.observeRoomHeader(activeRoomCode).collect { header ->
                        if (header != null) {
                            sawExistingRoom = true
                            liveRoomHeader = header
                        } else if (sawExistingRoom) {
                            liveRoomHeader = null
                            showRoomExitDialog = false
                            activeOnlineRoom = null
                            Toast.makeText(
                                applicationContext,
                                "Room closed.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                // Active room heartbeat + AFK instant close (host) + stale host heartbeat check (guest)
                val activeRoomHostUid = liveRoomHeader?.hostUid.orEmpty()
                LaunchedEffect(activeRoomCode, currentUid, activeRoomHostUid) {
                    val code = activeRoomCode ?: return@LaunchedEffect
                    val uid = currentUid ?: return@LaunchedEffect
                    while (activeOnlineRoom?.roomCode == code) {
                        val now = System.currentTimeMillis()
                        val isHost = activeRoomHostUid.isBlank() || activeRoomHostUid == uid
                        if (isHost) {
                            if (now - lastRoomInteractionMs >= PrivateRoomRepository.HOST_AFK_TIMEOUT_MS) {
                                leaveActiveOnlineRoom(
                                    roomCode = code,
                                    noticeMessage = "Room closed due to inactivity (AFK)."
                                )
                                break
                            }
                            privateRoomRepository.touchRoomHeartbeat(code, uid, isHost = true)
                        } else {
                            // Guest check: if host heartbeat stopped for > 35s, revoke & close room immediately
                            val lastHostBeat = liveRoomHeader?.hostLastActiveAtMs ?: 0L
                            if (lastHostBeat > 0L && (now - lastHostBeat) >= PrivateRoomRepository.HOST_OFFLINE_GRACE_MS) {
                                privateRoomRepository.forceExpireAndDeleteRoom(code)
                                leaveActiveOnlineRoom(
                                    roomCode = code,
                                    noticeMessage = "Room closed — host went AFK or offline."
                                )
                                break
                            }
                            privateRoomRepository.touchRoomHeartbeat(code, uid, isHost = false)
                        }
                        delay(PrivateRoomRepository.HOST_HEARTBEAT_INTERVAL_MS)
                    }
                }

                // Guest watches creator's live presence: the instant the host goes offline, close the room
                LaunchedEffect(activeRoomCode, currentUid, activeRoomHostUid) {
                    val code = activeRoomCode ?: return@LaunchedEffect
                    val uid = currentUid ?: return@LaunchedEffect
                    if (activeRoomHostUid.isBlank() || activeRoomHostUid == uid) return@LaunchedEffect
                    var sawHostOnline = false
                    privateRoomRepository.observeHostOnline(activeRoomHostUid).collect { hostIsOnline ->
                        if (hostIsOnline) {
                            sawHostOnline = true
                        } else if (sawHostOnline && activeOnlineRoom?.roomCode == code) {
                            privateRoomRepository.forceExpireAndDeleteRoom(code)
                            leaveActiveOnlineRoom(
                                roomCode = code,
                                noticeMessage = "Room closed — host went offline."
                            )
                        }
                    }
                }

                // Network disconnect guard: if the device drops offline while in a room, close immediately
                DisposableEffect(activeRoomCode) {
                    val code = activeRoomCode
                    if (code == null) {
                        onDispose { }
                    } else {
                        val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                        val callback = object : ConnectivityManager.NetworkCallback() {
                            override fun onLost(network: Network) {
                                runOnUiThread {
                                    if (activeOnlineRoom?.roomCode == code) {
                                        leaveActiveOnlineRoom(
                                            roomCode = code,
                                            noticeMessage = "You went offline — room closed."
                                        )
                                    }
                                }
                            }
                        }
                        val registered = runCatching {
                            cm?.registerDefaultNetworkCallback(callback)
                            cm != null
                        }.getOrDefault(false)
                        onDispose {
                            if (registered) {
                                runCatching { cm?.unregisterNetworkCallback(callback) }
                            }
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
                        isViewingAdminCenter && stepDorAccountSession.isAdmin -> AppDestination.AdminCenter
                        activeStepCardMode != null -> AppDestination.StepCardGame(activeStepCardMode!!)
                        isViewingModeBreakdown -> AppDestination.ModeBreakdown
                        isViewingStepHubStats -> AppDestination.StepHubStats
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

                            // Non-consuming pointer observer resets AFK timer on every interaction
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(roomCode) {
                                        awaitPointerEventScope {
                                            while (true) {
                                                awaitPointerEvent(PointerEventPass.Initial)
                                                lastRoomInteractionMs = System.currentTimeMillis()
                                            }
                                        }
                                    }
                            ) {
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
                                    if (outcome.newlyWonCup) {
                                        stepHubTrophyRepository.awardTrophy(
                                            type = StepHubTrophyType.CHAMPIONS_CUP,
                                            winnerName = resolvedPlayerName()
                                        )
                                    }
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
                                onBackClick = { showStepHubExitDialog = true }
                            )
                        }
                        AppDestination.ClubBuilder -> {
                            ClubBuilderScreen(
                                userStats = userStats,
                                clubState = clubState,
                                unlockedCupTrophies = roadToFinalState.unlockedCupTrophies,
                                stepHubTrophyState = stepHubTrophyState,
                                onTogglePinTrophy = { id -> stepHubTrophyRepository.togglePinnedTrophy(id) },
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
                                            val payload = stepHubTrophyRepository.awardTrophy(
                                                type = StepHubTrophyType.ARCHITECTS_CROWN,
                                                winnerName = resolvedPlayerName()
                                            )
                                            activeTrophyCeremony = payload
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
                                        awardStepHubCrowns(
                                            baseReward = 25,
                                            wrongAnswers = 0,
                                            wonMatch = true
                                        )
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
                                    allTimeCrowns = maxOf(stepCrownsState.allTimeCrowns, existingMe?.allTimeCrowns ?: 0, effectiveCrowns),
                                    annualCrowns = maxOf(stepCrownsState.annualCrowns, existingMe?.annualCrowns ?: 0, effectiveCrowns),
                                    annualCrownsYear = stepCrownsState.annualCrownsYear,
                                    previousYearCrowns = maxOf(stepCrownsState.previousYearCrowns, existingMe?.previousYearCrowns ?: 0),
                                    previousYear = if (stepCrownsState.previousYear > 0) stepCrownsState.previousYear else (existingMe?.previousYear ?: 0),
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
                                previousStepDorWinners = stepDorGalaSnapshot.previousWinners,
                                stepDorCongratsByYear = stepDorGalaSnapshot.congratulationsByYear,
                                isAdmin = stepDorAccountSession.isAdmin,
                                onAdminPreviewStepDorGala = { openAdminStepDorGalaPreview() },
                                onOpenStepDorWinner = { winnerRecord ->
                                    activeStepDorGalaWinner = winnerRecord
                                    val serverDate = stepDorAccountSession.verifiedServerDate
                                    activeStepDorGalaIsLiveJan1 = serverDate != null &&
                                        StepDorGalaRules.isJan1GalaDay(serverDate) &&
                                        winnerRecord.year == serverDate.year - 1
                                },
                                onBackClick = { isViewingStepHubLeaderboard = false }
                            )
                        }
                        AppDestination.AdminCenter -> {
                            AdminControlCenterScreen(
                                adminName = resolvedPlayerName(),
                                verifiedServerDate = stepDorAccountSession.verifiedServerDate,
                                liveConfig = publicAppControl.liveConfig,
                                workbench = adminWorkbench,
                                onSaveLiveConfig = { updated ->
                                    adminControlRepository.saveLiveConfig(updated, resolvedPlayerName()) { res ->
                                        Toast.makeText(
                                            this@MainActivity,
                                            if (res.isSuccess) "Live changes published to all users!" else "Error: ${res.exceptionOrNull()?.localizedMessage}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onCreatePopup = { popup ->
                                    adminControlRepository.createPopup(popup, resolvedPlayerName()) { res ->
                                        Toast.makeText(
                                            this@MainActivity,
                                            if (res.isSuccess) "Popup published live!" else "Error: ${res.exceptionOrNull()?.localizedMessage}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onTogglePopupActive = { id, active ->
                                    adminControlRepository.togglePopupActive(id, active) {}
                                },
                                onDeletePopup = { id ->
                                    adminControlRepository.deletePopup(id) { res ->
                                        if (res.isSuccess) Toast.makeText(this@MainActivity, "Popup deleted", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onSendBroadcast = { broadcast ->
                                    adminControlRepository.sendBroadcast(broadcast, resolvedPlayerName()) { res ->
                                        Toast.makeText(
                                            this@MainActivity,
                                            if (res.isSuccess) "Notification broadcasted to all users!" else "Error: ${res.exceptionOrNull()?.localizedMessage}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onDeleteBroadcast = { id ->
                                    adminControlRepository.deleteBroadcast(id) {}
                                },
                                onAddRoadmapItem = { item ->
                                    adminControlRepository.addRoadmapItem(item) { res ->
                                        Toast.makeText(
                                            this@MainActivity,
                                            if (res.isSuccess) "Upcoming change added!" else "Error: ${res.exceptionOrNull()?.localizedMessage}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onSeedDefaultRoadmap = {
                                    adminControlRepository.seedDefaultRoadmap { res ->
                                        Toast.makeText(
                                            this@MainActivity,
                                            if (res.isSuccess) "Starter roadmap loaded!" else "Error: ${res.exceptionOrNull()?.localizedMessage}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onUpdateRoadmapStatus = { id, st ->
                                    adminControlRepository.updateRoadmapStatus(id, st) {}
                                },
                                onDeleteRoadmapItem = { id ->
                                    adminControlRepository.deleteRoadmapItem(id) {}
                                },
                                onUpdateReportStatus = { id, status ->
                                    adminControlRepository.updateReportStatus(id, status) {}
                                },
                                onDeleteReport = { id ->
                                    adminControlRepository.deleteReport(id) {}
                                },
                                onGrantPlayerReward = { targetUid, coins, crowns ->
                                    adminControlRepository.grantPlayerReward(targetUid, coins, crowns) { res ->
                                        Toast.makeText(
                                            this@MainActivity,
                                            if (res.isSuccess) "Gift sent to player!" else "Error: ${res.exceptionOrNull()?.localizedMessage}",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                onPreviewStepDorGala = { openAdminStepDorGalaPreview() },
                                onSendLocalTestNotification = {
                                    friendRequestNotifier.postAdminBroadcastNotification(
                                        AdminBroadcastNotification(
                                            id = "local_test_${System.currentTimeMillis()}",
                                            title = "Admin Push Test",
                                            body = "Notifications are working cleanly on your device!",
                                            category = AdminBroadcastCategory.UPDATE,
                                            targetTab = 0,
                                            createdAtMs = System.currentTimeMillis(),
                                            createdBy = resolvedPlayerName()
                                        )
                                    )
                                    Toast.makeText(this@MainActivity, "Local test notification sent!", Toast.LENGTH_SHORT).show()
                                },
                                onBackClick = { isViewingAdminCenter = false }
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
                                                awardStepHubCrowns(
                                                    baseReward = 30,
                                                    wrongAnswers = 0,
                                                    wonMatch = true
                                                )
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
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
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
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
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
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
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
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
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
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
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
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
                                )
                                "step_shootout" -> StepShootoutScreen(
                                    catalog = stepCardCatalog,
                                    totalShootoutWins = stepCardState.shootoutWins,
                                    onMatchFinished = { won, playerGoals, _, missedKicks, topBinsCount, xpEarned, coinsEarned ->
                                        stepCardRepository.recordShootoutResult(won, topBinsCount)
                                        stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.SHOOTOUT_MATCH, 1)
                                        if (topBinsCount > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.SHOOTOUT_TOP_BINS, topBinsCount)
                                        if (playerGoals > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.CORRECT_ANSWERS, playerGoals)
                                        if (won) confettiTrigger += 1
                                        val (boostedXp, _) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "step_shootout", xpEarned)
                                        if (boostedXp > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.XP_EARNED, boostedXp)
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
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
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
                                        if (won) {
                                            confettiTrigger += 1
                                            stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.RADAR_WIN, 1)
                                            stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.CORRECT_ANSWERS, 1)
                                        }
                                        val (boostedXp, _) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "step_radar", xpEarned)
                                        if (boostedXp > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.XP_EARNED, boostedXp)
                                        val baseCrowns = when {
                                            !won -> 25
                                            guessCount <= 3 -> 75
                                            guessCount <= 5 -> 55
                                            else -> 40
                                        }
                                        awardStepHubCrowns(
                                            baseReward = baseCrowns,
                                            wrongAnswers = if (won) ((guessCount - 3).coerceAtLeast(0)).coerceAtMost(2) else 3,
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
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
                                )
                                "step_treble" -> StepTrebleChallengeScreen(
                                    trebleCount = stepHubTrophyState.earned[StepHubTrophyType.CONTINENTAL_TREBLE.id]?.count ?: 0,
                                    onRunFinished = { highestTrophy, legsCleared, correct, wrong, xpEarned, coinsEarned ->
                                        if (highestTrophy != null) {
                                            val payload = stepHubTrophyRepository.awardTrophy(
                                                type = highestTrophy,
                                                winnerName = resolvedPlayerName()
                                            )
                                            activeTrophyCeremony = payload
                                            confettiTrigger += 1
                                        }
                                        stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.TREBLE_MATCH, 1)
                                        if (correct > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.CORRECT_ANSWERS, correct)
                                        val (boostedXp, _) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "step_treble", xpEarned)
                                        if (boostedXp > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.XP_EARNED, boostedXp)
                                        awardStepHubCrowns(
                                            baseReward = when (legsCleared) {
                                                3 -> 75
                                                2 -> 55
                                                1 -> 40
                                                else -> 25
                                            },
                                            wrongAnswers = wrong,
                                            wonMatch = legsCleared >= 1
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_treble",
                                                correctAnswers = correct,
                                                totalQuestions = (correct + wrong).coerceAtLeast(1),
                                                xpEarned = boostedXp,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
                                )
                                "step_gauntlet" -> StepBallonGauntletScreen(
                                    gauntletWins = stepHubTrophyState.earned[StepHubTrophyType.LEGENDS_GAUNTLET.id]?.count ?: 0,
                                    onOpenLeaderboard = {
                                        activeStepCardMode = null
                                        isViewingStepHubLeaderboard = true
                                    },
                                    onRunFinished = { clearedAll, correct, wrong, xpEarned, coinsEarned ->
                                        if (clearedAll) {
                                            val payload = stepHubTrophyRepository.awardTrophy(
                                                type = StepHubTrophyType.LEGENDS_GAUNTLET,
                                                winnerName = resolvedPlayerName()
                                            )
                                            activeTrophyCeremony = payload
                                            confettiTrigger += 1
                                        }
                                        if (correct > 0) {
                                            stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.GAUNTLET_CORRECT, correct)
                                            stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.CORRECT_ANSWERS, correct)
                                        }
                                        val (boostedXp, _) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "step_gauntlet", xpEarned)
                                        if (boostedXp > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.XP_EARNED, boostedXp)
                                        awardStepHubCrowns(
                                            baseReward = if (clearedAll) 75 else (25 + correct * 4).coerceAtMost(60),
                                            wrongAnswers = wrong,
                                            wonMatch = clearedAll
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_gauntlet",
                                                correctAnswers = correct,
                                                totalQuestions = (correct + wrong).coerceAtLeast(1),
                                                xpEarned = boostedXp,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
                                )
                                "step_auction" -> StepCareerAuctionScreen(
                                    catalog = stepCardCatalog,
                                    directorTrophyCount = stepHubTrophyState.earned[StepHubTrophyType.DIRECTOR_OF_FOOTBALL.id]?.count ?: 0,
                                    onAuctionFinished = { wonTrophy, avgOvr, _, xpEarned, coinsEarned ->
                                        if (wonTrophy) {
                                            val payload = stepHubTrophyRepository.awardTrophy(
                                                type = StepHubTrophyType.DIRECTOR_OF_FOOTBALL,
                                                winnerName = resolvedPlayerName()
                                            )
                                            activeTrophyCeremony = payload
                                            confettiTrigger += 1
                                        }
                                        stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.AUCTION_SIGN, if (wonTrophy) 5 else 3)
                                        val (boostedXp, _) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "step_auction", xpEarned)
                                        if (boostedXp > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.XP_EARNED, boostedXp)
                                        awardStepHubCrowns(
                                            baseReward = if (wonTrophy) (60 + (avgOvr - 81) * 3).coerceIn(60, 75) else 25,
                                            wrongAnswers = if (wonTrophy) 0 else 2,
                                            wonMatch = wonTrophy
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_auction",
                                                correctAnswers = if (wonTrophy) 5 else 2,
                                                totalQuestions = 5,
                                                xpEarned = boostedXp,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
                                )
                                "step_var" -> StepVarRefereeScreen(
                                    goldenWhistleCount = stepHubTrophyState.earned[StepHubTrophyType.GOLDEN_WHISTLE.id]?.count ?: 0,
                                    onShiftFinished = { wonTrophy, correctCalls, missedCalls, _, xpEarned, coinsEarned, crownsBase ->
                                        if (wonTrophy) {
                                            val payload = stepHubTrophyRepository.awardTrophy(
                                                type = StepHubTrophyType.GOLDEN_WHISTLE,
                                                winnerName = resolvedPlayerName()
                                            )
                                            activeTrophyCeremony = payload
                                            confettiTrigger += 1
                                        }
                                        if (correctCalls > 0) {
                                            stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.VAR_CALLS, correctCalls)
                                            stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.CORRECT_ANSWERS, correctCalls)
                                        }
                                        val (boostedXp, _) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "step_var", xpEarned)
                                        if (boostedXp > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.XP_EARNED, boostedXp)
                                        awardStepHubCrowns(
                                            baseReward = crownsBase,
                                            wrongAnswers = missedCalls,
                                            wonMatch = wonTrophy
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_var",
                                                correctAnswers = correctCalls,
                                                totalQuestions = (correctCalls + missedCalls).coerceAtLeast(1),
                                                xpEarned = boostedXp,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
                                )
                                "step_manager" -> StepTouchlineManagerScreen(
                                    clubState = clubState,
                                    managerTrophyCount = stepHubTrophyState.earned[StepHubTrophyType.MANAGER_OF_THE_YEAR.id]?.count ?: 0,
                                    onMatchFinished = { won, draw, goalsFor, goalsAgainst, xpEarned, coinsEarned, crownsBase ->
                                        if (won) {
                                            val payload = stepHubTrophyRepository.awardTrophy(
                                                type = StepHubTrophyType.MANAGER_OF_THE_YEAR,
                                                winnerName = resolvedPlayerName()
                                            )
                                            activeTrophyCeremony = payload
                                            confettiTrigger += 1
                                        }
                                        stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.MANAGER_MATCH, 1)
                                        val (boostedXp, _) = StepCardUtility.applyCaptainXpBonus(activeCaptainCard, "step_manager", xpEarned)
                                        if (boostedXp > 0) stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.XP_EARNED, boostedXp)
                                        awardStepHubCrowns(
                                            baseReward = crownsBase,
                                            wrongAnswers = goalsAgainst,
                                            wonMatch = won
                                        )
                                        scope.launch {
                                            statsRepository.recordGameResult(
                                                modeId = "step_manager",
                                                correctAnswers = if (won) 3 else if (draw) 1 else 0,
                                                totalQuestions = 3,
                                                xpEarned = boostedXp,
                                                uid = currentUid,
                                                coinRewardOverride = coinsEarned
                                            )
                                        }
                                    },
                                    onBackClick = {
                                        if (destination.modeId == "step_packs") {
                                            activeStepCardMode = null
                                        } else {
                                            showStepHubExitDialog = true
                                        }
                                    }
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
                        AppDestination.StepHubStats -> {
                            val statsUnifiedCrowns = maxOf(stepCrownsState.crowns, userStats.trophies)
                            val statsCrownsState = remember(stepCrownsState, statsUnifiedCrowns) {
                                if (statsUnifiedCrowns != stepCrownsState.crowns) {
                                    stepCrownsState.copy(
                                        crowns = statsUnifiedCrowns,
                                        allTimeCrowns = maxOf(stepCrownsState.allTimeCrowns, statsUnifiedCrowns),
                                        legendaryLocked = stepCrownsState.legendaryLocked ||
                                            statsUnifiedCrowns >= com.stepan.stepball.model.StepCrownDivision.LEGENDARY.minCrowns
                                    )
                                } else {
                                    stepCrownsState
                                }
                            }
                            val statsGlobalRank = remember(stepHubLeaderboard, statsCrownsState) {
                                val others = stepHubLeaderboard.filterNot { it.isCurrentUser }
                                val higherCount = others.count { it.crowns > statsCrownsState.crowns }
                                if (stepHubLeaderboard.isNotEmpty() || statsCrownsState.crowns > 0) higherCount + 1 else null
                            }
                            StepHubStatsScreen(
                                playerName = resolvedPlayerName(),
                                stepHubModeStats = userStats.stepHubModeStats,
                                crownsState = statsCrownsState,
                                trophyState = stepHubTrophyState,
                                cupTrophies = roadToFinalState.unlockedCupTrophies,
                                stepCardState = stepCardState,
                                globalRank = statsGlobalRank,
                                onBackClick = { isViewingStepHubStats = false }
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
                            val friendGlobalRank = remember(stepHubLeaderboard, targetFriend.id) {
                                val sorted = stepHubLeaderboard.sortedByDescending { it.crowns }
                                val idx = sorted.indexOfFirst { it.uid == targetFriend.id }
                                if (idx >= 0) idx + 1 else null
                            }
                            FriendProfileScreen(
                                friend = targetFriend,
                                friendsRepository = friendsRepository,
                                h2hRecord = h2hRecords[targetFriend.id],
                                stepCardCatalog = stepCardCatalog,
                                friendStepHubRank = friendGlobalRank,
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
                                isAdmin = stepDorAccountSession.isAdmin,
                                adminOpenReportsCount = adminWorkbench.openReportsCount,
                                liveConfig = publicAppControl.liveConfig,
                                onOpenAdminCenter = { isViewingAdminCenter = true },
                                listState = homeListState,
                                onOnlineClick = {
                                    if (!isFeatureLockedForUser(tabKey = "online", title = "Online Arena Locked", onAdminBypass = { navigateToTab(1) })) {
                                        navigateToTab(1)
                                    }
                                },
                                onStepHubClick = {
                                    if (!isFeatureLockedForUser(tabKey = "stephub", title = "StepHub Locked", onAdminBypass = { openStepHubWithAnimation() })) {
                                        openStepHubWithAnimation()
                                    }
                                },
                                onFriendsClick = { navigateToTab(3) },
                                onAccountClick = { navigateToTab(4) },
                                onModeClick = { selectedMode ->
                                    val launchOffline = {
                                        quizSessionId += 1
                                        activeMode = selectedMode
                                    }
                                    if (!isFeatureLockedForUser(modeId = selectedMode.id, title = "${selectedMode.title} Locked", onAdminBypass = launchOffline)) {
                                        launchOffline()
                                    }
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
                                onStepHubClick = {
                                    if (!isFeatureLockedForUser(tabKey = "stephub", title = "StepHub Locked", onAdminBypass = { openStepHubWithAnimation() })) {
                                        openStepHubWithAnimation()
                                    }
                                },
                                onFriendsClick = { navigateToTab(3) },
                                onAccountClick = { navigateToTab(4) },
                                onQuickMatch = { mode ->
                                    val uid = currentUid
                                        ?: return@OnlinePlayScreen Result.failure(IllegalStateException("Sign in first."))
                                    val cfg = publicAppControl.liveConfig
                                    if (cfg.isTabLocked("online")) {
                                        lockedFeaturePopup = Triple("Online Arena Locked", cfg.lockReasonForTab("online"), null)
                                        return@OnlinePlayScreen Result.failure(IllegalStateException(cfg.lockReasonForTab("online")))
                                    }
                                    if (cfg.isModeLocked(mode.id)) {
                                        lockedFeaturePopup = Triple("${mode.title} Locked", cfg.lockReasonForMode(mode.id), null)
                                        return@OnlinePlayScreen Result.failure(IllegalStateException(cfg.lockReasonForMode(mode.id)))
                                    }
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
                                    val cfg = publicAppControl.liveConfig
                                    if (cfg.isTabLocked("online")) {
                                        lockedFeaturePopup = Triple("Online Arena Locked", cfg.lockReasonForTab("online"), null)
                                        return@OnlinePlayScreen Result.failure(IllegalStateException(cfg.lockReasonForTab("online")))
                                    }
                                    privateRoomRepository.createGenericPrivateRoom(
                                        hostUid = uid,
                                        hostName = resolvedPlayerName(),
                                        hostInitials = resolvedPlayerInitials()
                                    )
                                },
                                onJoinRoomByCode = { code ->
                                    val uid = currentUid
                                        ?: return@OnlinePlayScreen Result.failure(IllegalStateException("Sign in first."))
                                    val cfg = publicAppControl.liveConfig
                                    if (cfg.isTabLocked("online")) {
                                        lockedFeaturePopup = Triple("Online Arena Locked", cfg.lockReasonForTab("online"), null)
                                        return@OnlinePlayScreen Result.failure(IllegalStateException(cfg.lockReasonForTab("online")))
                                    }
                                    val header = privateRoomRepository
                                        .lookupRoomHeader(code)
                                        .getOrElse { return@OnlinePlayScreen Result.failure(it) }
                                    if (header.modeId.isNotBlank() && cfg.isModeLocked(header.modeId)) {
                                        val lockedTitle = onlineGameModes.find { it.id == header.modeId }?.title ?: "Game"
                                        lockedFeaturePopup = Triple("$lockedTitle Locked", cfg.lockReasonForMode(header.modeId), null)
                                        return@OnlinePlayScreen Result.failure(IllegalStateException(cfg.lockReasonForMode(header.modeId)))
                                    }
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
                                    trophyState = stepHubTrophyState,
                                    stepHubRank = myStepHubRank,
                                    dailyState = stepHubDailyState,
                                    dailyMatchFriendsBoard = myDailyFriendsBoard,
                                    onHomeClick = { navigateToTab(0) },
                                    onOnlineClick = {
                                        if (!isFeatureLockedForUser(tabKey = "online", title = "Online Arena Locked", onAdminBypass = { navigateToTab(1) })) {
                                            navigateToTab(1)
                                        }
                                    },
                                    onFriendsClick = { navigateToTab(3) },
                                    onAccountClick = { navigateToTab(4) },
                                    onOpenStepHubLeaderboard = { isViewingStepHubLeaderboard = true },
                                    onOpenRoadToFinal = {
                                        val launch = { if (!showRoadToFinalEntrance) showRoadToFinalEntrance = true }
                                        if (!isFeatureLockedForUser(modeId = "road_to_final", title = "Road to the Final Locked", onAdminBypass = launch)) launch()
                                    },
                                    onOpenClubBuilder = {
                                        val launch = { if (!showClubBuilderEntrance) showClubBuilderEntrance = true }
                                        if (!isFeatureLockedForUser(modeId = "club_builder", title = "Build Your Club Locked", onAdminBypass = launch)) launch()
                                    },
                                    onOpenStepPacks = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_packs" }; if (!isFeatureLockedForUser("step_packs", title = "StepPacks Locked", onAdminBypass = l)) l() },
                                    onOpenStepClash = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_clash" }; if (!isFeatureLockedForUser("step_clash", title = "StepCard Clash Locked", onAdminBypass = l)) l() },
                                    onOpenStepDraft = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_draft" }; if (!isFeatureLockedForUser("step_draft", title = "StepDraft XI Locked", onAdminBypass = l)) l() },
                                    onOpenStepHigherLower = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_higher_lower" }; if (!isFeatureLockedForUser("step_higher_lower", title = "Higher or Lower Locked", onAdminBypass = l)) l() },
                                    onOpenStepMystery = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_mystery" }; if (!isFeatureLockedForUser("step_mystery", title = "Mystery StepCard Locked", onAdminBypass = l)) l() },
                                    onOpenStepShootout = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_shootout" }; if (!isFeatureLockedForUser("step_shootout", title = "StepShootout Locked", onAdminBypass = l)) l() },
                                    onOpenStepVar = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_var" }; if (!isFeatureLockedForUser("step_var", title = "VAR Referee Locked", onAdminBypass = l)) l() },
                                    onOpenStepManager = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_manager" }; if (!isFeatureLockedForUser("step_manager", title = "Touchline Manager Locked", onAdminBypass = l)) l() },
                                    onOpenStepRadar = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_radar" }; if (!isFeatureLockedForUser("step_radar", title = "StepRadar Locked", onAdminBypass = l)) l() },
                                    onOpenStepTreble = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_treble" }; if (!isFeatureLockedForUser("step_treble", title = "Treble Challenge Locked", onAdminBypass = l)) l() },
                                    onOpenStepGauntlet = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_gauntlet" }; if (!isFeatureLockedForUser("step_gauntlet", title = "Step d'Or Gauntlet Locked", onAdminBypass = l)) l() },
                                    onOpenStepAuction = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_auction" }; if (!isFeatureLockedForUser("step_auction", title = "Career Auction Locked", onAdminBypass = l)) l() },
                                    onOpenDailyMatch = { val l = { if (pendingStepCardEntranceMode == null) pendingStepCardEntranceMode = "step_daily_match" }; if (!isFeatureLockedForUser("step_daily_match", title = "Match of the Day Locked", onAdminBypass = l)) l() },
                                    onClaimDailyObjective = { obj ->
                                        if (stepHubDailyRepository.markObjectiveClaimed(obj.spec.id)) {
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
                                            awardStepHubCrowns(
                                                baseReward = 35,
                                                wrongAnswers = 0,
                                                wonMatch = true
                                            )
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
                                                        is VaultCosmeticTarget.Shape -> {
                                                            clubBuilderRepository.unlockAndEquipShape(target.shape)
                                                            stepHubDailyRepository.markVaultSlotPurchased(offer.slotIndex)
                                                        }
                                                        is VaultCosmeticTarget.Pattern -> {
                                                            clubBuilderRepository.unlockAndEquipPattern(target.pattern)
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
                                                VaultOfferKind.MYSTERY_CRATE -> {
                                                    stepHubDailyRepository.markVaultSlotPurchased(offer.slotIndex)
                                                    confettiTrigger += 1
                                                    val roll = kotlin.random.Random.nextInt(100)
                                                    when {
                                                        roll < 45 -> {
                                                            stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.OPEN_PACK, 1)
                                                            pendingStepHubPackReveal = stepCardRepository.applyPackOpen(StepPackTier.ELITE)
                                                            Result.success("Mystery Crate: Unlocked an All-Star StepPack!")
                                                        }
                                                        roll < 75 -> {
                                                            stepHubDailyRepository.recordObjectiveProgress(DailyObjectiveType.OPEN_PACK, 1)
                                                            pendingStepHubPackReveal = stepCardRepository.applyPackOpen(StepPackTier.LEGEND)
                                                            Result.success("Mystery Crate JACKPOT: Unlocked a Legend StepPack!")
                                                        }
                                                        else -> {
                                                            statsRepository.awardCoins(180, uid = currentUid)
                                                            Result.success("Mystery Crate JACKPOT: +180 StepCoins!")
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    },
                                    onRefreshVault = {
                                        val spent = statsRepository.spendCoins(35, uid = currentUid)
                                        if (!spent) {
                                            Result.failure(IllegalStateException("Need 35 StepCoins to reroll the Vault!"))
                                        } else if (!stepHubDailyRepository.applyVaultRefresh()) {
                                            statsRepository.awardCoins(35, uid = currentUid)
                                            Result.failure(IllegalStateException("Daily Vault reroll already used today."))
                                        } else {
                                            Result.success("Vault refreshed with 6 brand-new deals!")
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
                                onOnlineClick = {
                                    if (!isFeatureLockedForUser(tabKey = "online", title = "Online Arena Locked", onAdminBypass = { navigateToTab(1) })) {
                                        navigateToTab(1)
                                    }
                                },
                                onStepHubClick = {
                                    if (!isFeatureLockedForUser(tabKey = "stephub", title = "StepHub Locked", onAdminBypass = { openStepHubWithAnimation() })) {
                                        openStepHubWithAnimation()
                                    }
                                },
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
                            4 -> {
                                val profileUnifiedCrowns = maxOf(stepCrownsState.crowns, userStats.trophies)
                                val profileCrownsState = remember(stepCrownsState, profileUnifiedCrowns) {
                                    if (profileUnifiedCrowns != stepCrownsState.crowns) {
                                        stepCrownsState.copy(
                                            crowns = profileUnifiedCrowns,
                                            allTimeCrowns = maxOf(stepCrownsState.allTimeCrowns, profileUnifiedCrowns),
                                            legendaryLocked = stepCrownsState.legendaryLocked ||
                                                profileUnifiedCrowns >= com.stepan.stepball.model.StepCrownDivision.LEGENDARY.minCrowns
                                        )
                                    } else {
                                        stepCrownsState
                                    }
                                }
                                val profileStepHubRank = remember(stepHubLeaderboard, profileCrownsState) {
                                    val others = stepHubLeaderboard.filterNot { it.isCurrentUser }
                                    val higherCount = others.count { it.crowns > profileCrownsState.crowns }
                                    if (stepHubLeaderboard.isNotEmpty() || profileCrownsState.crowns > 0) {
                                        higherCount + 1
                                    } else {
                                        null
                                    }
                                }
                                ProfileScreen(
                                    userStats = userStats,
                                    clubState = clubState,
                                    stepCardState = stepCardState,
                                    stepCardCatalog = stepCardCatalog,
                                    listState = profileListState,
                                    unlockedCupTrophies = roadToFinalState.unlockedCupTrophies,
                                    stepHubTrophyState = stepHubTrophyState,
                                    crownsState = profileCrownsState,
                                    stepHubRank = profileStepHubRank,
                                    onTogglePinTrophy = { id -> stepHubTrophyRepository.togglePinnedTrophy(id) },
                                    onOpenStepHubLeaderboard = { isViewingStepHubLeaderboard = true },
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
                                    onOnlineClick = {
                                        if (!isFeatureLockedForUser(tabKey = "online", title = "Online Arena Locked", onAdminBypass = { navigateToTab(1) })) {
                                            navigateToTab(1)
                                        }
                                    },
                                    onStepHubClick = {
                                        if (!isFeatureLockedForUser(tabKey = "stephub", title = "StepHub Locked", onAdminBypass = { openStepHubWithAnimation() })) {
                                            openStepHubWithAnimation()
                                        }
                                    },
                                    onFriendsClick = { navigateToTab(3) },
                                    onEditProfileClick = { isEditingProfile = true },
                                    onModeBreakdownClick = { isViewingModeBreakdown = true },
                                    onStepHubStatsClick = { isViewingStepHubStats = true },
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
                }
                    CelebrationConfettiOverlay(triggerKey = confettiTrigger)

                    StepCrownsRewardBanner(
                        event = activeStepCrownsBanner,
                        onDismiss = { activeStepCrownsBanner = null },
                        modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter)
                    )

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

                    activeTrophyCeremony?.let { award ->
                        TrophyCeremonyOverlay(
                            award = award,
                            onDismiss = { activeTrophyCeremony = null }
                        )
                    }

                    activeStepDorGalaWinner?.let { selectedWinner ->
                        val liveWinner = stepDorGalaSnapshot.previousWinners
                            .firstOrNull { it.year == selectedWinner.year }
                            ?: selectedWinner
                        val liveCongrats = stepDorGalaSnapshot.congratulationsByYear[liveWinner.year].orEmpty()
                        StepDorGalaPopup(
                            winner = liveWinner,
                            congratulations = liveCongrats,
                            currentUid = currentUid,
                            isJan1LiveGala = activeStepDorGalaIsLiveJan1,
                            onSendCongratulation = { emoji, message ->
                                stepDorGalaRepository.sendCongratulation(
                                    fromUid = currentUid,
                                    fromName = resolvedPlayerName(),
                                    fromInitials = resolvedPlayerInitials(),
                                    fromPhotoData = userStats.profile.profilePhotoPath,
                                    winnerUid = liveWinner.uid,
                                    year = liveWinner.year,
                                    emoji = emoji,
                                    message = message
                                ) { ok ->
                                    Toast.makeText(
                                        this@MainActivity,
                                        if (ok) "Applause sent to ${liveWinner.displayName}! 👏" else "Sign in to send applause",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            onDismiss = {
                                activeStepDorGalaWinner = null
                                activeStepDorGalaIsLiveJan1 = false
                            }
                        )
                    }

                    activeAdminPopup?.let { popup ->
                        AdminAnnouncementPopup(
                            popup = popup,
                            isAdminPreview = false,
                            onActionClick = {
                                adminControlRepository.markPopupDismissed(currentUid, popup.id)
                                if (popup.bonusCoins > 0) {
                                    scope.launch {
                                        statsRepository.awardCoins(popup.bonusCoins, uid = currentUid)
                                    }
                                    Toast.makeText(
                                        this@MainActivity,
                                        "Claimed +${popup.bonusCoins} StepCoins!",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                activeAdminPopup = null
                            },
                            onDismiss = {
                                adminControlRepository.markPopupDismissed(currentUid, popup.id)
                                activeAdminPopup = null
                            }
                        )
                    }

                    lockedFeaturePopup?.let { (lockTitle, lockBody, bypassAction) ->
                        GameLockedPopup(
                            title = lockTitle,
                            message = lockBody,
                            isAdmin = stepDorAccountSession.isAdmin,
                            onAdminBypass = bypassAction?.let { action ->
                                {
                                    lockedFeaturePopup = null
                                    action()
                                }
                            },
                            onDismiss = { lockedFeaturePopup = null }
                        )
                    }

                    // Account Ban / Suspension Shield (Admin always bypasses)
                    if (stepDorAccountSession.isBanned && !stepDorAccountSession.isAdmin) {
                        AccountSuspendedOverlay(
                            reason = stepDorAccountSession.banReason,
                            onSignOutClick = {
                                authRepository.signOut()
                                continuedAsGuest = false
                            }
                        )
                    }

                    // Maintenance Mode lock shield for non-admins only (Admin always bypasses)
                    if (publicAppControl.liveConfig.maintenanceMode && !stepDorAccountSession.isAdmin) {
                        MaintenanceModeOverlay(
                            message = publicAppControl.liveConfig.maintenanceMessage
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

                    if (showStepHubExitDialog && (activeStepCardMode != null || isInRoadToFinal)) {
                        val exitTitle = when {
                            isInRoadToFinal -> "Leave Road to the Final?"
                            activeStepCardMode == "step_shootout" -> "Leave StepShootout?"
                            activeStepCardMode == "step_var" -> "Leave VAR Referee?"
                            activeStepCardMode == "step_manager" -> "Leave Touchline Manager?"
                            activeStepCardMode == "step_radar" -> "Leave StepRadar?"
                            activeStepCardMode == "step_treble" -> "Leave The Treble Challenge?"
                            activeStepCardMode == "step_gauntlet" -> "Leave Step d'Or Gauntlet?"
                            activeStepCardMode == "step_auction" -> "Leave Career Auction?"
                            activeStepCardMode == "step_clash" -> "Leave StepCard Clash?"
                            activeStepCardMode == "step_draft" -> "Leave StepDraft XI?"
                            activeStepCardMode == "step_higher_lower" -> "Leave Higher or Lower?"
                            activeStepCardMode == "step_mystery" -> "Leave Mystery StepCard?"
                            activeStepCardMode == "step_daily_match" -> "Leave Match of the Day?"
                            else -> "Leave StepHub game?"
                        }
                        AlertDialog(
                            onDismissRequest = { showStepHubExitDialog = false },
                            containerColor = SurfaceContainerLowest,
                            shape = RoundedCornerShape(24.dp),
                            title = {
                                Text(
                                    text = exitTitle,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                            },
                            text = {
                                Text(
                                    text = "Are you sure you want to exit? Your current match progress will be lost.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceVariant
                                )
                            },
                            confirmButton = {
                                Button(
                                    onClick = {
                                        showStepHubExitDialog = false
                                        if (isInRoadToFinal) {
                                            isInRoadToFinal = false
                                        } else {
                                            activeStepCardMode = null
                                        }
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
                                    onClick = { showStepHubExitDialog = false }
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