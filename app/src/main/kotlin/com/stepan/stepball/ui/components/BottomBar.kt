package com.stepan.stepball.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.SurfaceContainerLowest

private object BottomBarAnimationState {
    var lastSelectedTab: Int = 0
}

@Composable
fun BottomBar(
    selectedTab: Int = 0, // 0 = Home, 1 = Online, 2 = Friends, 3 = Profile
    onHomeClick: () -> Unit,
    onOnlineClick: () -> Unit = {},
    onFriendsClick: () -> Unit = {},
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FullRoundedShape,
            color = SurfaceContainerLowest,
            border = BorderStroke(1.dp, OutlineVariant),
            shadowElevation = 3.dp
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp)
            ) {
                val tabCount = 4
                val itemWidth = maxWidth / tabCount
                val clampedTab = selectedTab.coerceIn(0, tabCount - 1)
                val pillPosition = remember {
                    Animatable(BottomBarAnimationState.lastSelectedTab.coerceIn(0, tabCount - 1).toFloat())
                }
                LaunchedEffect(clampedTab) {
                    pillPosition.animateTo(
                        targetValue = clampedTab.toFloat(),
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioLowBouncy,
                            stiffness = Spring.StiffnessMediumLow
                        )
                    )
                    BottomBarAnimationState.lastSelectedTab = clampedTab
                }

                // Animated sliding active pill (glides across tab switches even across AnimatedContent)
                Box(
                    modifier = Modifier
                        .offset(x = itemWidth * pillPosition.value)
                        .width(itemWidth)
                        .height(46.dp)
                        .clip(FullRoundedShape)
                        .background(Primary)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomBarItem(
                        label = "Home",
                        icon = Icons.Rounded.Home,
                        isSelected = selectedTab == 0,
                        onClick = onHomeClick,
                        modifier = Modifier.weight(1f)
                    )

                    BottomBarItem(
                        label = "Online",
                        icon = if (selectedTab == 1) Icons.Rounded.Public else Icons.Outlined.Public,
                        isSelected = selectedTab == 1,
                        onClick = onOnlineClick,
                        modifier = Modifier.weight(1f)
                    )

                    BottomBarItem(
                        label = "Friends",
                        icon = if (selectedTab == 2) Icons.Rounded.Group else Icons.Outlined.Group,
                        isSelected = selectedTab == 2,
                        onClick = onFriendsClick,
                        modifier = Modifier.weight(1f)
                    )

                    BottomBarItem(
                        label = "Profile",
                        icon = if (selectedTab == 3) Icons.Rounded.Person else Icons.Outlined.PersonOutline,
                        isSelected = selectedTab == 3,
                        onClick = onAccountClick,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) Color.White else OnSurfaceVariant,
        animationSpec = tween(durationMillis = 180),
        label = "bottom_bar_item_color"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (isSelected) 1.12f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "bottom_bar_icon_scale"
    )
    val interactionSource = remember { MutableInteractionSource() }

    Row(
        modifier = modifier
            .height(46.dp)
            .clip(FullRoundedShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier
                .size(17.dp)
                .graphicsLayer {
                    scaleX = iconScale
                    scaleY = iconScale
                }
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 11.sp,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}