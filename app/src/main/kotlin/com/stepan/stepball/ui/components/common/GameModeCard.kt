package com.stepan.stepball.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.MonetizationOn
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.stepan.stepball.model.GameMode
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun GameModeCard(
    mode: GameMode,
    cardColor: Color,    // Primary95 or Secondary95
    accentColor: Color,  // Primary or Secondary
    onClick: () -> Unit,
    isRewardClaimedToday: Boolean = false,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 80, easing = FastOutSlowInEasing),
        label = "card_press_scale"
    )
    val bounceScale = remember { Animatable(1f) }
    var isLaunching by remember { mutableStateOf(false) }

    val combinedScale = pressScale * bounceScale.value
    val xpReward = mode.xpReward

    val cardShape = RoundedCornerShape(24.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = combinedScale
                scaleY = combinedScale
            }
            .clip(cardShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = !isLaunching,
                onClick = {
                    if (isLaunching) return@clickable
                    isLaunching = true
                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    scope.launch {
                        // Tiny push to the back, then spring bounce forward into the quiz transition
                        bounceScale.animateTo(
                            targetValue = 0.93f,
                            animationSpec = tween(durationMillis = 75, easing = FastOutSlowInEasing)
                        )
                        val rebound = launch {
                            bounceScale.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                        delay(55L)
                        onClick()
                        rebound.join()
                        isLaunching = false
                    }
                }
            ),
        shape = cardShape,
        color = cardColor,
        border = BorderStroke(1.dp, OutlineVariant),
        shadowElevation = 0.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            cardColor,
                            cardColor.copy(alpha = 0.90f),
                            accentColor.copy(alpha = 0.12f)
                        )
                    )
                )
        ) {
            // Subtle oversized geometric watermark behind the card content
            Icon(
                painter = painterResource(id = mode.iconRes),
                contentDescription = null,
                tint = accentColor.copy(alpha = 0.08f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = 14.dp, y = 14.dp)
                    .size(104.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.GutterLg)
            ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = mode.iconRes),
                        contentDescription = mode.title,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (!isRewardClaimedToday) {
                        Box(
                            modifier = Modifier
                                .clip(FullRoundedShape)
                                .background(Secondary95)
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MonetizationOn,
                                    contentDescription = "StepCoins",
                                    tint = Color(0xFFC68A1E),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "+${mode.maxCoinReward}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Secondary10,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .background(if (isRewardClaimedToday) Tertiary95 else SurfaceContainerLowest)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = if (isRewardClaimedToday) "Claimed ✓" else "+${xpReward} XP",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isRewardClaimedToday) Tertiary else accentColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Box(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .background(SurfaceContainerLowest)
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Text(
                            text = mode.difficultyLevel,
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(AppSpacing.GutterMd))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = mode.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = OnSurface
                    )

                    Spacer(modifier = Modifier.height(AppSpacing.GutterXs))

                    Text(
                        text = mode.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(AppSpacing.GutterMd))

                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(SurfaceContainerLowest),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Play ${mode.title}",
                        tint = OnSurface,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        }
    }
}