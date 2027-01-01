package com.stepan.stepball.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.R
import com.stepan.stepball.model.AdminLiveConfig
import com.stepan.stepball.model.GameMode
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.model.offlineGameModes
import com.stepan.stepball.ui.components.BottomBar
import com.stepan.stepball.ui.components.DailyChallengeBentoRow
import com.stepan.stepball.ui.components.GameModeCard
import com.stepan.stepball.ui.components.StreakBadge
import com.stepan.stepball.ui.components.XpBar
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
import com.stepan.stepball.ui.theme.DisplayLgMobile
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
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
    isAdmin: Boolean = false,
    adminOpenReportsCount: Int = 0,
    liveConfig: AdminLiveConfig = AdminLiveConfig(),
    onOpenAdminCenter: () -> Unit = {},
    onOnlineClick: () -> Unit = {},
    onStepHubClick: () -> Unit = {},
    onFriendsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onModeClick: (GameMode) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {

    val gameModes = offlineGameModes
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
                state = listState,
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
                                if (isAdmin) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        onClick = onOpenAdminCenter,
                                        shape = FullRoundedShape,
                                        color = Color(0xFF141926),
                                        border = BorderStroke(1.dp, Color(0xFFF4CA64))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Shield,
                                                contentDescription = "Admin",
                                                tint = Color(0xFFF4CA64),
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "ADMIN",
                                                style = MonoSmall.copy(fontSize = 10.sp),
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFFFCE39D)
                                            )
                                        }
                                    }
                                }
                            }
                            StreakBadge(streakDays = userStats.streakDays)
                        }

                        // Exclusive Admin Command Center Card (100% hidden from casual users!)
                        if (isAdmin) {
                            Spacer(modifier = Modifier.height(AppSpacing.GutterMd))
                            Surface(
                                onClick = onOpenAdminCenter,
                                shape = RoundedCornerShape(20.dp),
                                color = Color.Transparent,
                                border = BorderStroke(1.3.dp, Color(0xFFF4CA64)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(
                                            Brush.linearGradient(
                                                listOf(Color(0xFF0E1320), Color(0xFF1C2336), Color(0xFF131826))
                                            )
                                        )
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(40.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0x2BF4CA64)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Shield,
                                                    contentDescription = null,
                                                    tint = Color(0xFFF4CA64),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(
                                                    text = "Admin Command Center",
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                                Text(
                                                    text = buildString {
                                                        append("Popups • Notify • Changes")
                                                        if (adminOpenReportsCount > 0) append(" • $adminOpenReportsCount reports")
                                                        if (liveConfig.maintenanceMode) append(" • MAINT ON")
                                                    },
                                                    style = MonoSmall.copy(fontSize = 10.5.sp),
                                                    color = Color(0xFFFCE39D),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(32.dp)
                                                .clip(CircleShape)
                                                .background(Color(0xFFF4CA64)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                contentDescription = "Open Admin Center",
                                                tint = Color(0xFF1F1303),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Global Live Announcement / Boost Event Strip (visible to all users when active)
                        if (liveConfig.globalBannerText.isNotBlank() || liveConfig.hasAnyActiveBoost) {
                            Spacer(modifier = Modifier.height(AppSpacing.GutterMd))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFF281805),
                                border = BorderStroke(1.dp, Color(0xFFF4CA64)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (liveConfig.globalBannerText.isNotBlank()) Icons.Rounded.Campaign else Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color(0xFFF4CA64),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = buildString {
                                            if (liveConfig.globalBannerText.isNotBlank()) {
                                                append(liveConfig.globalBannerText)
                                            }
                                            if (liveConfig.hasAnyActiveBoost) {
                                                if (isNotEmpty()) append(" • ")
                                                val parts = buildList {
                                                    if (liveConfig.safeXpMultiplier > 1.0) add("${liveConfig.safeXpMultiplier}× XP")
                                                    if (liveConfig.safeCoinsMultiplier > 1.0) add("${liveConfig.safeCoinsMultiplier}× Coins")
                                                    if (liveConfig.doubleCrownsEvent) add("2× StepCrowns")
                                                }
                                                append("LIVE: ${parts.joinToString(" & ")}")
                                            }
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFFF4D2)
                                    )
                                }
                            }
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
                        isRewardClaimedToday = userStats.isOfflineModeRewardClaimedToday(mode.id),
                        onClick = { onModeClick(mode) }
                    )
                }
            }
        }
        BottomBar(
            selectedTab = 0,
            onHomeClick = {},
            onOnlineClick = onOnlineClick,
            onStepHubClick = onStepHubClick,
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