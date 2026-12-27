package com.stepan.stepball.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.stepan.stepball.R
import com.stepan.stepball.model.GameMode
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.components.BottomBar
import com.stepan.stepball.ui.components.DailyChallengeBentoRow
import com.stepan.stepball.ui.components.GameModeCard
import com.stepan.stepball.ui.components.StreakBadge
import com.stepan.stepball.ui.components.XpBar
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
import com.stepan.stepball.ui.theme.DisplayLgMobile
import com.stepan.stepball.ui.theme.OnBackground
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary95

@Composable
fun HomeScreen(
    userStats: UserStats,
    onOnlineClick: () -> Unit = {},
    onFriendsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onModeClick: (GameMode) -> Unit = {},
    modifier: Modifier = Modifier
) {

    val gameModes = listOf(
        GameMode(
            id = "player",
            title = "Guess The Player",
            description = "Identify the footballer from silhouettes and stats.",
            difficultyLevel = "Easy",
            iconRes = R.drawable.ic_account
        ),
        GameMode(
            id = "stadium",
            title = "Guess The Stadium",
            description = "Match iconic grounds to home clubs.",
            difficultyLevel = "Medium",
            iconRes = R.drawable.ic_stadium
        ),
        /*
        GameMode(
            id = "logo",
            title = "Guess The Logo",
            description = "Identify the club logo.",
            difficultyLevel = "Medium",
            iconRes = R.drawable.ic_shield
        ),*/
        GameMode(
            id = "career",
            title = "Career Path",
            description = "Guess the footballer from their club timeline.",
            difficultyLevel = "Medium",
            iconRes = R.drawable.ic_career_path
        ),
        GameMode(
            id = "number",
            title = "Guess The Number",
            description = "Match iconic players to their shirt numbers.",
            difficultyLevel = "Hard",
            iconRes = R.drawable.ic_jersey
        ),
        GameMode(
            id = "missing_xi",
            title = "Missing Player from Starting XI",
            description = "Spot the missing starter from iconic tournament lineups.",
            difficultyLevel = "Hard",
            iconRes = R.drawable.ic_pitch
        ),
        GameMode(
            id = "transfer",
            title = "Guess The Transfer Fee",
            description = "Guess the initial fee paid for iconic football transfers.",
            difficultyLevel = "Medium",
            iconRes = R.drawable.ic_transfer
        ),
        GameMode(
            id = "impostor",
            title = "Who's the Impostor?",
            description = "Three share a hidden connection. Spot the one who doesn't belong.",
            difficultyLevel = "Hard",
            iconRes = R.drawable.ic_impostor
        )
    )
//    val cardColors = listOf(
//        Color(0xFFE53935).copy(alpha = 0.85f), // Red
//        Color(0xFFFDD835).copy(alpha = 0.85f), // Yellow
//        Color(0xFF1E88E5).copy(alpha = 0.85f), // Blue
//        Color(0xFF43A047).copy(alpha = 0.85f), // Green
//        Color(0xFFFB8C00).copy(alpha = 0.85f)  // Orange
//    )

    Box(modifier = modifier
        .fillMaxSize()
        .background(Background)
    ) {

        Scaffold(
            containerColor = Color.Transparent
        ) { innerPadding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = AppSpacing.PageMargin,
                    end = AppSpacing.PageMargin,
                    top = AppSpacing.GutterSm,
                    bottom = 96.dp
                ),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.Section)
            ) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ){
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_launcher),
                                    contentDescription = "App Logo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Spacer(modifier = Modifier.width(AppSpacing.GutterMd))

                                Text(
                                    text = "StepBall",
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Primary
                                )
                            }
                            StreakBadge(streakDays = userStats.streakDays)
                        }

                        Spacer(modifier = Modifier.height(AppSpacing.GutterXl))

                        Text(
                            text = "Launch new game",
                            style = DisplayLgMobile,
                            color = OnBackground
                        )

                        Spacer(modifier = Modifier.height(AppSpacing.GutterLg))

                        XpBar(
                            currentLevel = userStats.currentLevel,
                            currentXp = userStats.currentXp,
                            xpForNextLevel = userStats.xpForNextLevel
                        )

                        Spacer(modifier = Modifier.height(AppSpacing.GutterLg))

                        DailyChallengeBentoRow(
                            streakDays = userStats.streakDays,
                            bestStreak = userStats.bestStreak,
                            completedDaysInCycle = userStats.completedDaysInCycle,
                            onPlayDailyClick = { /* TODO: Navigate to Daily Challenge */ }
                        )
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Game modes",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )
                        Text(
                            text = "${gameModes.size} modes",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }

                itemsIndexed(gameModes) { index, mode ->
                    val usePrimary = index % 2 == 0
                    GameModeCard(
                        mode = mode,
                        cardColor = if (usePrimary) Primary95 else Secondary95,
                        accentColor = if (usePrimary) Primary else Secondary,
                        onClick = { onModeClick(mode) }
                    )
                }
            }
        }
        BottomBar(
            selectedTab = 0,
            onHomeClick = {},
            onOnlineClick = onOnlineClick,
            onFriendsClick = onFriendsClick,
            onAccountClick = onAccountClick,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

//@Preview(showBackground = true)
//@Composable
//fun HomeScreenPreview() {
//    QuizBallTheme {
//        HomeScreen()
//    }
//}