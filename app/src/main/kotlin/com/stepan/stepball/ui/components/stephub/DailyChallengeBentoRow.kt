package com.stepan.stepball.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary

@Composable
fun DailyChallengeBentoRow(
    streakDays: Int,
    bestStreak: Int,
    completedDaysInCycle: Int,
    onPlayDailyClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val dailyCardScale = remember { Animatable(1f) }
    var isLaunchingDaily by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
    ) {
        Surface(
            modifier = Modifier
                .weight(1.4f)
                .fillMaxHeight()
                .graphicsLayer {
                    scaleX = dailyCardScale.value
                    scaleY = dailyCardScale.value
                },
            shape = RoundedCornerShape(16.dp),
            color = Secondary95,
            border = BorderStroke(1.dp, OutlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.GutterLg),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Today",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Primary)
                        )
                    }

                    Spacer(modifier = Modifier.height(AppSpacing.GutterXs))

                    Text(
                        text = "Daily Challenge",
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnSurface
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "5 mixed questions · +50 XP",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(AppSpacing.GutterMd))

                Button(
                    onClick = {
                        if (isLaunchingDaily) return@Button
                        isLaunchingDaily = true
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        scope.launch {
                            dailyCardScale.animateTo(
                                targetValue = 0.94f,
                                animationSpec = tween(durationMillis = 75, easing = FastOutSlowInEasing)
                            )
                            val rebound = launch {
                                dailyCardScale.animateTo(
                                    targetValue = 1f,
                                    animationSpec = spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessMedium
                                    )
                                )
                            }
                            delay(55L)
                            onPlayDailyClick()
                            rebound.join()
                            isLaunchingDaily = false
                        }
                    },
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    modifier = Modifier.height(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Play Daily",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            shape = RoundedCornerShape(16.dp),
            color = SurfaceContainerLowest,
            border = BorderStroke(1.dp, OutlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.GutterLg),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Streak",
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "$streakDays",
                            fontFamily = OutfitFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 32.sp,
                            lineHeight = 34.sp,
                            color = OnSurface
                        )
                        Text(
                            text = "days",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            modifier = Modifier.padding(bottom = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(AppSpacing.GutterMd))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(5) { index ->
                            when {
                                index < completedDaysInCycle -> {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(Tertiary),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Completed",
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                                index == completedDaysInCycle -> {
                                    // Today (Trophy Amber bolt)
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(SecondaryContainer),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bolt,
                                            contentDescription = "Today",
                                            tint = Color.Black,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                                else -> {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(SurfaceContainerHigh)
                                    )
                                }
                            }
                        }
                    }
                    Text(
                        text = "Best: ${bestStreak}d",
                        style = MonoSmall,
                        color = OnSurfaceVariant
                    )
                }
            }
        }
    }
}