package com.stepan.stepball.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.R
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.components.BottomBar
import com.stepan.stepball.ui.components.StreakBadge
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
import com.stepan.stepball.ui.theme.DisplayLgMobile
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnBackground
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95

@Composable
fun ProfileScreen(
    userStats: UserStats,
    onHomeClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var soundEffectsEnabled by remember { mutableStateOf(true) }
    var dailyReminderEnabled by remember { mutableStateOf(true) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            bottomBar = {
                BottomBar(
                    selectedTab = 1,
                    onHomeClick = onHomeClick,
                    onAccountClick = {}
                )
            }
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
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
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
                            text = "Player profile",
                            style = DisplayLgMobile,
                            color = OnBackground
                        )

                        Spacer(modifier = Modifier.height(AppSpacing.GutterLg))

                        PlayerIdentityCard(
                            initials = userStats.initials,
                            name = userStats.name,
                            rankTitle = userStats.rankTitle,
                            currentLevel = userStats.currentLevel,
                            currentXp = userStats.currentXp,
                            xpForNextLevel = userStats.xpForNextLevel
                        )
                    }
                }

                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                    ) {
                        Text(
                            text = "Season stats",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                        ) {
                            StatTile(
                                label = "Games played",
                                value = "${userStats.gamesPlayed}",
                                valueColor = OnSurface,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                label = "Accuracy",
                                value = if (userStats.gamesPlayed > 0) "${userStats.accuracyPercent}%" else "—",
                                valueColor = Tertiary,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                        ) {
                            StatTile(
                                label = "Best streak",
                                value = "${userStats.bestStreak}d",
                                valueColor = Secondary,
                                modifier = Modifier.weight(1f)
                            )
                            StatTile(
                                label = "Daily wins",
                                value = "${userStats.dailyWins}",
                                valueColor = Primary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 3. Mode breakdown
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                    ) {
                        Text(
                            text = "Mode breakdown",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )

                        if (userStats.playedModes.isEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                color = SurfaceContainerLowest,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Text(
                                    text = "Play a game mode to see your stats here.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = OnSurfaceVariant,
                                    modifier = Modifier.padding(AppSpacing.GutterLg)
                                )
                            }
                        } else {
                            userStats.playedModes.forEach { stat ->
                                val roundLabel = if (stat.roundsPlayed == 1) "round" else "rounds"
                                ModeBreakdownRow(
                                    title = stat.title,
                                    subtitle = "Best: ${stat.bestScore}/${stat.maxScore} · ${stat.roundsPlayed} $roundLabel",
                                    accuracy = "${stat.accuracyPercent}%",
                                    iconRes = stat.iconRes,
                                    cardColor = if (stat.isPrimaryAccent) Primary95 else Secondary95,
                                    accentColor = if (stat.isPrimaryAccent) Primary else Secondary
                                )
                            }
                        }
                    }
                }

                // 4. Preferences
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                    ) {
                        Text(
                            text = "Preferences",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceContainerLowest,
                            border = BorderStroke(1.dp, OutlineVariant)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                PreferenceToggleRow(
                                    icon = Icons.Outlined.VolumeUp,
                                    label = "Sound effects",
                                    checked = soundEffectsEnabled,
                                    onCheckedChange = { soundEffectsEnabled = it }
                                )

                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = AppSpacing.GutterLg),
                                    thickness = 1.dp,
                                    color = OutlineVariant.copy(alpha = 0.5f)
                                )

                                PreferenceToggleRow(
                                    icon = Icons.Outlined.Notifications,
                                    label = "Daily reminder",
                                    checked = dailyReminderEnabled,
                                    onCheckedChange = { dailyReminderEnabled = it }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerIdentityCard(
    initials: String,
    name: String,
    rankTitle: String,
    currentLevel: Int,
    currentXp: Int,
    xpForNextLevel: Int,
    modifier: Modifier = Modifier
) {
    val targetProgress = (currentXp.toFloat() / xpForNextLevel.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 250),
        label = "profile_xp_progress"
    )

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(1.dp, OutlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterLg)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Initials Avatar
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(Primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            fontFamily = OutfitFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.width(AppSpacing.GutterMd))

                    Column {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )
                        Text(
                            text = rankTitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }

                // Pitch Green "Lvl. 1" pill
                Box(
                    modifier = Modifier
                        .clip(FullRoundedShape)
                        .background(Tertiary95)
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Lvl. $currentLevel",
                        style = MonoSmall,
                        color = Tertiary10
                    )
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.GutterLg))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$currentXp / $xpForNextLevel XP",
                    style = MonoSmall,
                    color = OnSurfaceVariant
                )
                Text(
                    text = "Lvl. ${currentLevel + 1}",
                    style = MonoSmall,
                    color = OnSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(FullRoundedShape)
                    .background(SurfaceContainerHigh)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = animatedProgress)
                        .fillMaxHeight()
                        .clip(FullRoundedShape)
                        .background(Tertiary)
                )
            }
        }
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(1.dp, OutlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterLg),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterXs)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
            Text(
                text = value,
                fontFamily = OutfitFont,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                lineHeight = 32.sp,
                color = valueColor
            )
        }
    }
}

@Composable
private fun ModeBreakdownRow(
    title: String,
    subtitle: String,
    accuracy: String,
    iconRes: Int,
    cardColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = cardColor,
        border = BorderStroke(1.dp, OutlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterMd),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = title,
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(AppSpacing.GutterMd))

                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = OnSurface
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }
            Text(
                text = accuracy,
                style = MonoMedium,
                color = accentColor,
                modifier = Modifier.padding(end = 4.dp)
            )
        }
    }
}

@Composable
private fun PreferenceToggleRow(
    icon: ImageVector,
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = AppSpacing.GutterLg, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = OnSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = OnSurface
            )
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Tertiary, // Pitch Green when enabled
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = SurfaceContainerHigh,
                uncheckedBorderColor = OutlineVariant
            )
        )
    }
}

//@Preview(showBackground = true)
//@Composable
//fun ProfileScreenPreview() {
//    QuizBallTheme {
//        ProfileScreen()
//    }
//}