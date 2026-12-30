package com.stepan.stepball.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.SurfaceContainerLowest

@Composable
fun BottomBar(
    selectedTab: Int = 0, // 0 = Home, 1 = Online, 2 = StepHub, 3 = Friends, 4 = Profile
    onHomeClick: () -> Unit,
    onOnlineClick: () -> Unit = {},
    onStepHubClick: () -> Unit = {},
    onFriendsClick: () -> Unit = {},
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Floating pill bar shell
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = FullRoundedShape,
            color = SurfaceContainerLowest,
            border = BorderStroke(1.dp, OutlineVariant),
            shadowElevation = 5.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                BottomBarIconItem(
                    contentDescription = "Home",
                    icon = if (selectedTab == 0) Icons.Rounded.Home else Icons.Outlined.Home,
                    isSelected = selectedTab == 0,
                    onClick = onHomeClick,
                    modifier = Modifier.weight(1f)
                )

                BottomBarIconItem(
                    contentDescription = "Online",
                    icon = if (selectedTab == 1) Icons.Rounded.Public else Icons.Outlined.Public,
                    isSelected = selectedTab == 1,
                    onClick = onOnlineClick,
                    modifier = Modifier.weight(1f)
                )

                // Center slot reserved for the raised glowing StepHub orb
                Box(modifier = Modifier.weight(1.15f))

                BottomBarIconItem(
                    contentDescription = "Friends",
                    icon = if (selectedTab == 3) Icons.Rounded.Group else Icons.Outlined.Group,
                    isSelected = selectedTab == 3,
                    onClick = onFriendsClick,
                    modifier = Modifier.weight(1f)
                )

                BottomBarIconItem(
                    contentDescription = "Profile",
                    icon = if (selectedTab == 4) Icons.Rounded.Person else Icons.Outlined.PersonOutline,
                    isSelected = selectedTab == 4,
                    onClick = onAccountClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Dynamic glowing colored StepHub center orb
        StepHubGlowingCenterButton(
            isSelected = selectedTab == 2,
            onClick = onStepHubClick,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = (-4).dp)
        )
    }
}

@Composable
private fun BottomBarIconItem(
    contentDescription: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) Primary else Color.Transparent,
        animationSpec = tween(durationMillis = 200),
        label = "bottom_bar_bg"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else OnSurfaceVariant,
        animationSpec = tween(durationMillis = 200),
        label = "bottom_bar_icon_color"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.14f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bottom_bar_icon_scale"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .height(44.dp)
            .clip(FullRoundedShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 46.dp, height = 40.dp)
                .clip(FullRoundedShape)
                .background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = iconColor,
                modifier = Modifier
                    .size(22.dp)
                    .graphicsLayer {
                        scaleX = iconScale
                        scaleY = iconScale
                    }
            )
        }
    }
}

/**
 * Dynamic, animated glowing circular StepHub VIP button anchored in the center of the BottomBar.
 */
@Composable
private fun StepHubGlowingCenterButton(
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }

    val infiniteTransition = rememberInfiniteTransition(label = "stephub_orb_anim")
    val sweepAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "stephub_sweep_angle"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.16f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "stephub_glow_pulse"
    )
    val selectedScale by animateFloatAsState(
        targetValue = if (isSelected) 1.09f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "stephub_selected_scale"
    )

    Box(
        modifier = modifier
            .size(72.dp)
            .semantics { contentDescription = "StepHub VIP" }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Tab,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        // Soft breathing ambient glow halo behind the orb
        Canvas(
            modifier = Modifier
                .size(72.dp)
                .graphicsLayer {
                    scaleX = glowPulse * selectedScale
                    scaleY = glowPulse * selectedScale
                }
        ) {
            val haloAlpha = if (isSelected) 0.52f else 0.36f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFF4CA64).copy(alpha = haloAlpha),
                        Color(0xFFB8292F).copy(alpha = haloAlpha * 0.72f),
                        Color(0xFF10C96F).copy(alpha = haloAlpha * 0.35f),
                        Color.Transparent
                    ),
                    center = center,
                    radius = size.minDimension * 0.5f
                ),
                radius = size.minDimension * 0.5f
            )
        }

        // Dynamic color-shifting circular StepHub orb
        Box(
            modifier = Modifier
                .size(54.dp)
                .graphicsLayer {
                    scaleX = selectedScale
                    scaleY = selectedScale
                }
                .clip(CircleShape)
                .border(
                    width = if (isSelected) 2.5.dp else 2.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color(0xFFFCE39D),
                            Color(0xFFF4CA64),
                            Color(0xFFFFFFFF)
                        )
                    ),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                rotate(degrees = sweepAngle, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFF8C0B23), // Deep Crimson
                                Color(0xFFD97706), // Warm Amber
                                Color(0xFFF4CA64), // Shimmering Gold
                                Color(0xFF007A33), // Emerald Pitch
                                Color(0xFF950A1A), // Primary Crimson
                                Color(0xFF8C0B23)
                            ),
                            center = center
                        )
                    )
                }
                // Inner glass highlight on top half
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.28f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.35f, size.height * 0.25f),
                        radius = size.minDimension * 0.55f
                    )
                )
            }

            // Crisp bespoke StepHub hexagonal crest emblem inside the orb
            Canvas(modifier = Modifier.size(26.dp)) {
                val w = size.width
                val h = size.height
                val shield = Path().apply {
                    moveTo(w * 0.50f, h * 0.06f)
                    lineTo(w * 0.88f, h * 0.26f)
                    lineTo(w * 0.88f, h * 0.60f)
                    cubicTo(w * 0.88f, h * 0.79f, w * 0.71f, h * 0.91f, w * 0.50f, h * 0.96f)
                    cubicTo(w * 0.29f, h * 0.91f, w * 0.12f, h * 0.79f, w * 0.12f, h * 0.60f)
                    lineTo(w * 0.12f, h * 0.26f)
                    close()
                }
                drawPath(
                    path = shield,
                    color = Color.White.copy(alpha = 0.96f),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawCircle(
                    color = Color(0xFFFFF8F6),
                    radius = w * 0.19f,
                    center = Offset(w * 0.50f, h * 0.50f)
                )
                val pentagon = Path().apply {
                    moveTo(w * 0.50f, h * 0.38f)
                    lineTo(w * 0.58f, h * 0.45f)
                    lineTo(w * 0.55f, h * 0.55f)
                    lineTo(w * 0.45f, h * 0.55f)
                    lineTo(w * 0.42f, h * 0.45f)
                    close()
                }
                drawPath(
                    path = pentagon,
                    color = Color(0xFF8C0B23)
                )
            }
        }
    }
}
