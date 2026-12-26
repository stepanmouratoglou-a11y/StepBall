package com.stepan.stepball

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.screens.HomeScreen
import com.stepan.stepball.ui.screens.ProfileScreen
import com.stepan.stepball.ui.theme.QuizBallTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuizBallTheme {
                var selectedTab by remember { mutableIntStateOf(0) }
                var userStats by remember { mutableStateOf(UserStats()) }

                when (selectedTab) {
                    0 -> HomeScreen(
                        userStats = userStats,
                        onAccountClick = { selectedTab = 1 }
                    )
                    1 -> ProfileScreen(
                        userStats = userStats,
                        onHomeClick = { selectedTab = 0 }
                    )
                }
            }
        }
    }
}