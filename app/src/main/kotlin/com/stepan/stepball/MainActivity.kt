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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.core.util.Consumer
import com.stepan.stepball.data.AuthRepository
import com.stepan.stepball.data.FriendRequestNotifier
import com.stepan.stepball.data.FriendsRepository
import com.stepan.stepball.data.UserStatsRepository
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.FriendRequest
import com.stepan.stepball.model.GameMode
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.screens.AuthScreen
import com.stepan.stepball.ui.screens.CareerPathScreen
import com.stepan.stepball.ui.screens.EditProfileScreen
import com.stepan.stepball.ui.screens.FriendsScreen
import com.stepan.stepball.ui.screens.GuessTheLogoScreen
import com.stepan.stepball.ui.screens.GuessTheNumberScreen
import com.stepan.stepball.ui.screens.GuessThePlayerScreen
import com.stepan.stepball.ui.screens.GuessTheStadiumScreen
import com.stepan.stepball.ui.screens.GuessTheTransferScreen
import com.stepan.stepball.ui.screens.HomeScreen
import com.stepan.stepball.ui.screens.LoadingScreen
import com.stepan.stepball.ui.screens.MissingXiScreen
import com.stepan.stepball.ui.screens.ProfileScreen
import com.stepan.stepball.ui.theme.StepBallTheme
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val statsRepository = UserStatsRepository(applicationContext)
        val authRepository = AuthRepository()
        val friendsRepository = FriendsRepository()
        val friendRequestNotifier = FriendRequestNotifier(applicationContext)

        setContent {
            StepBallTheme {
                val scope = rememberCoroutineScope()
                var showLoadingScreen by rememberSaveable { mutableStateOf(true) }
                var continuedAsGuest by rememberSaveable { mutableStateOf(false) }
                val initialTab = intent?.getIntExtra(FriendRequestNotifier.EXTRA_OPEN_TAB, 0) ?: 0
                var selectedTab by rememberSaveable { mutableIntStateOf(initialTab) }
                val tabHistory = remember { mutableStateListOf<Int>() }
                var activeMode by remember { mutableStateOf<GameMode?>(null) }
                var quizSessionId by remember { mutableIntStateOf(0) }
                var isEditingProfile by remember { mutableStateOf(false) }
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

                // Handle tapping a friend-request notification while app is already open
                DisposableEffect(Unit) {
                    val listener = Consumer<Intent> { newIntent ->
                        val targetTab = newIntent.getIntExtra(FriendRequestNotifier.EXTRA_OPEN_TAB, -1)
                        if (targetTab in 0..2) {
                            activeMode = null
                            isEditingProfile = false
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
                    activeMode != null ||
                        isEditingProfile ||
                        tabHistory.isNotEmpty() ||
                        selectedTab != 0
                    )

                BackHandler(enabled = canNavigateBack) {
                    when {
                        activeMode != null -> activeMode = null
                        isEditingProfile -> isEditingProfile = false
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

                // Real-time Firestore listener on users/{uid} when signed in (local DataStore when guest)
                val userStats by remember(currentUid) {
                    statsRepository.observeUserStats(currentUid)
                }.collectAsState(initial = UserStats())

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

                val friendRequests by remember(currentUid) {
                    if (currentUid != null) friendsRepository.observeIncomingRequests(currentUid)
                    else flowOf(emptyList<FriendRequest>())
                }.collectAsState(initial = emptyList())

                // Trigger system notification whenever a new incoming friend request arrives
                LaunchedEffect(currentUid, friendRequests, hasNotificationPermission) {
                    if (currentUid != null && hasNotificationPermission) {
                        friendRequestNotifier.notifyForNewRequests(currentUid, friendRequests)
                    }
                }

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
                } else {
                    val mode = activeMode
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
                                else -> {
                                    activeMode = null
                                }
                            }
                        }
                    } else {
                        when (selectedTab) {
                            0 -> HomeScreen(
                                userStats = userStats,
                                onFriendsClick = { navigateToTab(1) },
                                onAccountClick = { navigateToTab(2) },
                                onModeClick = { selectedMode ->
                                    quizSessionId += 1
                                    activeMode = selectedMode
                                }
                            )
                            1 -> FriendsScreen(
                                userStats = userStats,
                                friends = friends,
                                friendRequests = friendRequests,
                                userEmail = currentUser?.email,
                                isSignedIn = currentUid != null,
                                onHomeClick = { navigateToTab(0) },
                                onAccountClick = { navigateToTab(2) },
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
                                        val displayName = userStats.profile.displayName
                                            .ifBlank { userStats.name }
                                            .ifBlank { currentUser?.email?.substringBefore("@").orEmpty() }
                                            .ifBlank { "Player" }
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
                            2 -> ProfileScreen(
                                userStats = userStats,
                                onHomeClick = { navigateToTab(0) },
                                onFriendsClick = { navigateToTab(1) },
                                onEditProfileClick = { isEditingProfile = true }
                            )
                        }
                    }
                }
            }
        }
    }
}