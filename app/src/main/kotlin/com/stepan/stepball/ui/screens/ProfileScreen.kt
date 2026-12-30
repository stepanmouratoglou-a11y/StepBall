package com.stepan.stepball.ui.screens

import android.text.format.DateFormat
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.R
import com.stepan.stepball.data.CupTrophy
import com.stepan.stepball.data.StreakReminderSettings
import com.stepan.stepball.data.rememberProfileImageBitmap
import com.stepan.stepball.model.BannerTheme
import com.stepan.stepball.model.MyClubState
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCardUtility
import com.stepan.stepball.model.UserStats
import com.stepan.stepball.ui.components.BottomBar
import com.stepan.stepball.ui.components.ClubIdentityProfileCard
import com.stepan.stepball.ui.components.ProfileCardShowcaseSection
import com.stepan.stepball.ui.components.StreakBadge
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.Background
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary

@Composable
fun ProfileScreen(
    userStats: UserStats,
    clubState: MyClubState? = null,
    stepCardState: StepCardCollectionState = StepCardCollectionState(),
    stepCardCatalog: List<StepCard> = emptyList(),
    unlockedCupTrophies: List<CupTrophy> = emptyList(),
    streakReminderSettings: StreakReminderSettings = StreakReminderSettings(),
    onToggleStreakReminder: (Boolean) -> Unit = {},
    onStreakReminderTimeChange: (hour: Int, minute: Int) -> Unit = { _, _ -> },
    onHomeClick: () -> Unit = {},
    onOnlineClick: () -> Unit = {},
    onStepHubClick: () -> Unit = {},
    onFriendsClick: () -> Unit = {},
    onEditProfileClick: () -> Unit = {},
    onModeBreakdownClick: () -> Unit = {},
    onClubCardClick: (() -> Unit)? = null,
    onSetCaptainCard: (Int?) -> Unit = {},
    onTogglePinnedCard: (Int) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val is24Hour = remember(context) { DateFormat.is24HourFormat(context) }
    var soundEffectsEnabled by remember { mutableStateOf(true) }
    var showReminderTimePicker by remember { mutableStateOf(false) }

    val activeCaptainCard = remember(stepCardState.captainCardId, stepCardCatalog) {
        stepCardState.captainCardId?.let { id -> stepCardCatalog.find { it.id == id } }
    }
    val ownedStepCards = remember(stepCardState.ownedCardCounts, stepCardCatalog) {
        stepCardCatalog.filter { (stepCardState.ownedCardCounts[it.id] ?: 0) > 0 }
    }
    val showcaseStepCards = remember(stepCardState.ownedCardCounts, stepCardState.pinnedCardIds, stepCardCatalog) {
        StepCardUtility.resolveShowcaseCards(
            unlockedIds = stepCardState.unlockedCardIds,
            pinnedIds = stepCardState.pinnedCardIds,
            catalog = stepCardCatalog
        )
    }

    Box(
        modifier = modifier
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

                        PlayerProfileHeaderAndCard(
                            userStats = userStats,
                            captainCard = activeCaptainCard,
                            onEditProfileClick = onEditProfileClick
                        )
                    }
                }

                if (clubState != null) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                        ) {
                            Text(
                                text = "My club",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface
                            )
                            ClubIdentityProfileCard(
                                clubState = clubState,
                                onClick = onClubCardClick
                            )
                        }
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

                // 2.2 Top 3 StepCard Showcase & Active Captain Perk (right under Season Stats)
                item {
                    ProfileCardShowcaseSection(
                        showcaseCards = showcaseStepCards,
                        captainCard = activeCaptainCard,
                        ownedCards = ownedStepCards,
                        pinnedCardIds = stepCardState.pinnedCardIds,
                        canEdit = true,
                        onSetCaptain = onSetCaptainCard,
                        onTogglePin = onTogglePinnedCard
                    )
                }

                // 2.5 Trophy Cabinet (Season Cup Trophies earned from Road to the Final)
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Trophy cabinet",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface
                            )
                            Text(
                                text = "${unlockedCupTrophies.size} ${if (unlockedCupTrophies.size == 1) "cup" else "cups"}",
                                style = MonoSmall,
                                color = Secondary10
                            )
                        }

                        if (unlockedCupTrophies.isEmpty()) {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(22.dp),
                                color = SurfaceContainerLowest,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(AppSpacing.GutterLg),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Secondary95)
                                            .border(1.dp, SecondaryContainer, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.EmojiEvents,
                                            contentDescription = null,
                                            tint = Secondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "No Season Cups yet",
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OnSurface
                                        )
                                        Text(
                                            text = "Conquer Road to the Final in StepHub to lift your first trophy!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = OnSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                            ) {
                                unlockedCupTrophies.forEach { cup ->
                                    Box(
                                        modifier = Modifier
                                            .width(156.dp)
                                            .clip(RoundedCornerShape(20.dp))
                                            .background(
                                                Brush.linearGradient(
                                                    colors = listOf(Color.White, Color(0xFFFFF5DF))
                                                )
                                            )
                                            .border(1.2.dp, SecondaryContainer, RoundedCornerShape(20.dp))
                                            .padding(AppSpacing.GutterMd)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(42.dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        Brush.linearGradient(
                                                            colors = listOf(Color(0xFFB57614), Color(0xFFF4CA64))
                                                        )
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.EmojiEvents,
                                                    contentDescription = cup.cupName,
                                                    tint = Color(0xFF2E1500),
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                            Text(
                                                text = "SEASON ${cup.seasonNumber}",
                                                style = MonoSmall,
                                                color = Primary,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = cup.cupName,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = OnSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "Final • ${cup.finalVenue}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnSurfaceVariant,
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

                // 3. Mode breakdown (compact clickable entry card -> opens detailed ModeBreakdownScreen)
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(22.dp))
                            .clickable(onClick = onModeBreakdownClick),
                        shape = RoundedCornerShape(22.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(AppSpacing.GutterLg),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(Primary95),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.BarChart,
                                        contentDescription = "Mode breakdown",
                                        tint = Primary,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Mode breakdown",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = OnSurface
                                    )
                                    Text(
                                        text = if (userStats.playedModes.isEmpty()) {
                                            "View detailed stats for every game mode"
                                        } else {
                                            val count = userStats.playedModes.size
                                            val label = if (count == 1) "mode" else "modes"
                                            "$count $label played · ${userStats.accuracyPercent}% overall accuracy"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = OnSurfaceVariant
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(AppSpacing.GutterMd))

                            Surface(
                                modifier = Modifier.size(38.dp),
                                shape = CircleShape,
                                color = SurfaceContainerLow,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Open mode breakdown",
                                        tint = OnSurface,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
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
                                    label = "Daily streak reminder",
                                    subtitle = if (streakReminderSettings.enabled) {
                                        "Daily at ${streakReminderSettings.formattedTime(is24Hour)} if you haven't played"
                                    } else {
                                        "Get notified daily so you don't lose your streak"
                                    },
                                    checked = streakReminderSettings.enabled,
                                    onCheckedChange = { enabled ->
                                        onToggleStreakReminder(enabled)
                                        if (enabled) {
                                            showReminderTimePicker = true
                                        }
                                    }
                                )

                                AnimatedVisibility(visible = streakReminderSettings.enabled) {
                                    Column(modifier = Modifier.fillMaxWidth()) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = AppSpacing.GutterLg),
                                            thickness = 1.dp,
                                            color = OutlineVariant.copy(alpha = 0.5f)
                                        )
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable { showReminderTimePicker = true }
                                                .padding(
                                                    horizontal = AppSpacing.GutterLg,
                                                    vertical = 12.dp
                                                ),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Schedule,
                                                    contentDescription = "Reminder time",
                                                    tint = Primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Column {
                                                    Text(
                                                        text = "Reminder time",
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = OnSurface
                                                    )
                                                    Text(
                                                        text = "Tap to schedule daily time",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = OnSurfaceVariant
                                                    )
                                                }
                                            }

                                            Surface(
                                                shape = FullRoundedShape,
                                                color = Primary95,
                                                border = BorderStroke(1.dp, OutlineVariant)
                                            ) {
                                                Text(
                                                    text = streakReminderSettings.formattedTime(is24Hour),
                                                    style = MonoSmall,
                                                    color = Primary10,
                                                    modifier = Modifier.padding(
                                                        horizontal = 12.dp,
                                                        vertical = 6.dp
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            BottomBar(
                selectedTab = 4,
                onHomeClick = onHomeClick,
                onOnlineClick = onOnlineClick,
                onStepHubClick = onStepHubClick,
                onFriendsClick = onFriendsClick,
                onAccountClick = {},
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showReminderTimePicker) {
        DailyReminderTimePickerDialog(
            initialHour = streakReminderSettings.hour,
            initialMinute = streakReminderSettings.minute,
            is24Hour = is24Hour,
            onDismiss = { showReminderTimePicker = false },
            onConfirm = { hour, minute ->
                onStreakReminderTimeChange(hour, minute)
                showReminderTimePicker = false
            }
        )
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
    subtitle: String? = null,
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
            modifier = Modifier
                .weight(1f)
                .padding(end = AppSpacing.GutterSm),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = OnSurfaceVariant,
                modifier = Modifier.size(22.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurface
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DailyReminderTimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    is24Hour: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (hour: Int, minute: Int) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour.coerceIn(0, 23),
        initialMinute = initialMinute.coerceIn(0, 59),
        is24Hour = is24Hour
    )

    Dialog(
        onDismissRequest = onDismiss,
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
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Daily streak reminder",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnSurface
                    )
                    Text(
                        text = "Choose what time each day you want to be reminded so you don't lose your streak.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }

                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = SurfaceContainerLow,
                        selectorColor = Primary,
                        containerColor = SurfaceContainerLowest,
                        periodSelectorBorderColor = OutlineVariant,
                        clockDialSelectedContentColor = Color.White,
                        clockDialUnselectedContentColor = OnSurface,
                        periodSelectorSelectedContainerColor = Primary95,
                        periodSelectorUnselectedContainerColor = SurfaceContainerLow,
                        periodSelectorSelectedContentColor = Primary10,
                        periodSelectorUnselectedContentColor = OnSurfaceVariant,
                        timeSelectorSelectedContainerColor = Primary95,
                        timeSelectorUnselectedContainerColor = SurfaceContainerLow,
                        timeSelectorSelectedContentColor = Primary10,
                        timeSelectorUnselectedContentColor = OnSurface
                    )
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Cancel",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onConfirm(timePickerState.hour, timePickerState.minute) },
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Primary,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            text = "Save Time",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun PlayerProfileHeaderAndCard(
    userStats: UserStats,
    captainCard: StepCard? = null,
    onEditProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val profile = userStats.profile
    val shownName = profile.displayName.ifBlank { "Player" }
    val shownInitials = profile.initials.ifBlank { "?" }
    val shownTitle = profile.playerTitle.ifBlank { "Rookie" }

    val bannerColor = when (profile.bannerTheme) {
        BannerTheme.CRIMSON -> Primary
        BannerTheme.PITCH -> Tertiary
        BannerTheme.AMBER -> Secondary
    }
    val bannerBitmap by rememberProfileImageBitmap(path = profile.bannerImagePath)
    val avatarBitmap by rememberProfileImageBitmap(path = profile.profilePhotoPath)
    val progress = if (userStats.xpForNextLevel > 0) {
        (userStats.currentXp.toFloat() / userStats.xpForNextLevel.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Column(modifier = modifier.fillMaxWidth()) {
        // Header row: Title + Edit profile pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Player profile",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = OnSurface
            )

            Surface(
                modifier = Modifier
                    .clip(FullRoundedShape)
                    .clickable(onClick = onEditProfileClick),
                shape = FullRoundedShape,
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Edit profile",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = OnSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Main Profile Card
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceContainerLowest,
            border = BorderStroke(1.dp, OutlineVariant)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // 1. Banner (strictly 72.dp tall)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(72.dp)
                            .background(bannerColor)
                    ) {
                        bannerBitmap?.let { bitmap ->
                            Image(
                                bitmap = bitmap,
                                contentDescription = "Profile banner",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 12.dp, end = 14.dp)
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable(onClick = onEditProfileClick),
                            shape = CircleShape,
                            color = SurfaceContainerLowest
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.PhotoCamera,
                                    contentDescription = "Change banner",
                                    tint = OnSurface,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }

                    // 2. Overlapping circular avatar (with metallic Captain Badge Frame when Captain equipped!)
                    val captainPerk = remember(captainCard) { captainCard?.let { StepCardUtility.captainPerkFor(it) } }
                    Box(
                        modifier = Modifier
                            .padding(start = 18.dp, top = 36.dp)
                            .size(70.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(bannerColor)
                                .then(
                                    if (captainPerk != null) {
                                        Modifier.border(
                                            width = 3.5.dp,
                                            brush = Brush.linearGradient(captainPerk.frameColors),
                                            shape = CircleShape
                                        )
                                    } else {
                                        Modifier.border(3.dp, Color.White, CircleShape)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            val currentAvatarBitmap = avatarBitmap
                            if (currentAvatarBitmap != null) {
                                Image(
                                    bitmap = currentAvatarBitmap,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = shownInitials,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }

                        if (captainCard != null) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF4CA64))
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "C",
                                    fontFamily = OutfitFont,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                    color = Color(0xFF2B1800)
                                )
                            }
                        }
                    }

                    // 3. Name, Title, Level badge (strictly BELOW the 72.dp banner)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 102.dp, end = 18.dp, top = 80.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = shownName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface
                            )
                            Text(
                                text = shownTitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .background(Color(0xFFC8FFC8))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Lvl. ${userStats.currentLevel}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // XP Progress Row & Clean Bar (no stop indicator dot!)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 18.dp, bottom = 18.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${userStats.currentXp} / ${userStats.xpForNextLevel} XP",
                            style = MaterialTheme.typography.labelMedium,
                            color = OnSurfaceVariant
                        )
                        Text(
                            text = "Lvl. ${userStats.currentLevel + 1}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(FullRoundedShape),
                        color = Tertiary,
                        trackColor = Color(0xFFF0E8E6),
                        strokeCap = StrokeCap.Round,
                        gapSize = 0.dp,
                        drawStopIndicator = {}
                    )
                }
            }
        }
    }
}