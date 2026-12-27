package com.stepan.stepball

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.stepan.stepball.data.UserStatsRepository
import com.stepan.stepball.model.GameMode
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.screens.CareerPathScreen
import com.stepan.stepball.ui.screens.EditProfileScreen
import com.stepan.stepball.ui.screens.FriendsScreen
import com.stepan.stepball.ui.screens.GuessTheLogoScreen
import com.stepan.stepball.ui.screens.GuessTheNumberScreen
import com.stepan.stepball.ui.screens.GuessThePlayerScreen
import com.stepan.stepball.ui.screens.GuessTheStadiumScreen
import com.stepan.stepball.ui.screens.HomeScreen
import com.stepan.stepball.ui.screens.LoadingScreen
import com.stepan.stepball.ui.screens.ProfileScreen
import com.stepan.stepball.ui.theme.StepBallTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val statsRepository = UserStatsRepository(applicationContext)

        setContent {
            StepBallTheme {
                val scope = rememberCoroutineScope()
                var showLoadingScreen by rememberSaveable { mutableStateOf(true) }
                var selectedTab by remember { mutableIntStateOf(0) }
                var activeMode by remember { mutableStateOf<GameMode?>(null) }
                var quizSessionId by remember { mutableIntStateOf(0) }
                var isEditingProfile by remember { mutableStateOf(false) }
                val userStats by statsRepository.userStatsFlow.collectAsState(initial = UserStats())

                if (showLoadingScreen) {
                    LoadingScreen(
                        onFinished = { showLoadingScreen = false }
                    )
                } else if (isEditingProfile) {
                    EditProfileScreen(
                        initialProfile = userStats.profile,
                        currentLevel = userStats.currentLevel,
                        onSave = { updated ->
                            scope.launch {
                                statsRepository.updateProfile(updated)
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
                                                xpEarned = xpEarned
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
                                                xpEarned = xpEarned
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
                                                xpEarned = xpEarned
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
                                                xpEarned = xpEarned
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
                                                xpEarned = xpEarned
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
                                onFriendsClick = { selectedTab = 1 },
                                onAccountClick = { selectedTab = 2 },
                                onModeClick = { selectedMode ->
                                    quizSessionId += 1
                                    activeMode = selectedMode
                                }
                            )
                            1 -> FriendsScreen(
                                userStats = userStats,
                                onHomeClick = { selectedTab = 0 },
                                onAccountClick = { selectedTab = 2 }
                            )
                            2 -> ProfileScreen(
                                userStats = userStats,
                                onHomeClick = { selectedTab = 0 },
                                onFriendsClick = { selectedTab = 1 },
                                onEditProfileClick = { isEditingProfile = true }
                            )
                        }
                    }
                }
            }
        }
    }
}