package com.stepan.stepball.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.stepan.stepball.model.OnlineGameMode
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest

/**
 * Custom multi-layered red & orange animated fire graphic used on Hot online game modes.
 */
@Composable
fun RedOrangeFireObject(
    modifier: Modifier = Modifier,
    size: Dp = 20.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hot_fire_pulse")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.07f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "fire_scale"
    )

    Canvas(
        modifier = modifier
            .size(size)
            .graphicsLayer {
                scaleX = pulse
                scaleY = pulse
            }
    ) {
        val w = this.size.width
        val h = this.size.height

        // Outer crimson-red flame
        val outerFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.04f)
            cubicTo(w * 0.72f, h * 0.24f, w * 0.92f, h * 0.44f, w * 0.86f, h * 0.68f)
            cubicTo(w * 0.81f, h * 0.88f, w * 0.66f, h * 0.96f, w * 0.50f, h * 0.96f)
            cubicTo(w * 0.30f, h * 0.96f, w * 0.14f, h * 0.84f, w * 0.14f, h * 0.64f)
            cubicTo(w * 0.14f, h * 0.46f, w * 0.28f, h * 0.34f, w * 0.32f, h * 0.22f)
            cubicTo(w * 0.38f, h * 0.30f, w * 0.39f, h * 0.36f, w * 0.42f, h * 0.38f)
            cubicTo(w * 0.44f, h * 0.24f, w * 0.46f, h * 0.12f, w * 0.50f, h * 0.04f)
            close()
        }
        drawPath(
            path = outerFlame,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFE53935), Color(0xFFB71C1C))
            )
        )

        // Mid bright-orange flame
        val midFlame = Path().apply {
            moveTo(w * 0.52f, h * 0.26f)
            cubicTo(w * 0.69f, h * 0.44f, w * 0.78f, h * 0.58f, w * 0.73f, h * 0.75f)
            cubicTo(w * 0.68f, h * 0.89f, w * 0.59f, h * 0.94f, w * 0.50f, h * 0.94f)
            cubicTo(w * 0.36f, h * 0.94f, w * 0.26f, h * 0.83f, w * 0.26f, h * 0.68f)
            cubicTo(w * 0.26f, h * 0.54f, w * 0.39f, h * 0.42f, w * 0.52f, h * 0.26f)
            close()
        }
        drawPath(
            path = midFlame,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFFFF9800), Color(0xFFFF5722))
            )
        )

        // Warm golden-orange core
        val coreFlame = Path().apply {
            moveTo(w * 0.50f, h * 0.52f)
            cubicTo(w * 0.61f, h * 0.64f, w * 0.64f, h * 0.76f, w * 0.58f, h * 0.86f)
            cubicTo(w * 0.55f, h * 0.91f, w * 0.45f, h * 0.91f, w * 0.42f, h * 0.86f)
            cubicTo(w * 0.36f, h * 0.76f, w * 0.40f, h * 0.64f, w * 0.50f, h * 0.52f)
            close()
        }
        drawPath(path = coreFlame, color = Color(0xFFFFD54F))
    }
}

@Composable
fun HotFlameBadge(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(FullRoundedShape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color(0xFFD32F2F), Color(0xFFFF6F00))
                )
            )
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            RedOrangeFireObject(size = 13.dp)
            Text(
                text = "Hot",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }
}

/**
 * Shared "Choose a mode" featured box used by both OnlinePlayScreen and PrivateRoomLobbyScreen:
 * - Shows a "Hot" header with the red & orange fire graphic
 * - Features Tiki Taka & Find the Imposter first inside the box with Hot badges
 * - Has an "Explore more" button at the bottom of the box revealing all offline quiz modes online!
 */
@Composable
fun OnlineModeSelectorBox(
    modes: List<OnlineGameMode>,
    selectedMode: OnlineGameMode?,
    onSelectMode: (OnlineGameMode) -> Unit,
    enabled: Boolean = true,
    showPlayerCapBadge: Boolean = false,
    modifier: Modifier = Modifier
) {
    val hotModes = remember(modes) { modes.filter { it.isHot } }
    val moreModes = remember(modes) {
        modes.filterNot { it.isHot }.sortedBy {
            when (it.id) {
                "mixed" -> 0
                "top_5" -> 1
                else -> 2
            }
        }
    }
    var expanded by rememberSaveable {
        mutableStateOf(selectedMode != null && !selectedMode.isHot)
    }
    val scope = rememberCoroutineScope()
    val initialPage = remember(moreModes) {
        selectedMode?.let { sel -> moreModes.indexOfFirst { it.id == sel.id } }
            ?.takeIf { it >= 0 } ?: 0
    }
    val pagerState = rememberPagerState(
        initialPage = initialPage.coerceIn(0, (moreModes.size - 1).coerceAtLeast(0)),
        pageCount = { moreModes.size }
    )
    LaunchedEffect(selectedMode?.id, moreModes) {
        val target = selectedMode?.let { sel -> moreModes.indexOfFirst { it.id == sel.id } } ?: -1
        if (target >= 0 && target != pagerState.currentPage) {
            pagerState.animateScrollToPage(target)
        }
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(1.5.dp, Primary.copy(alpha = 0.28f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterMd),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
        ) {
            // Hot Header Bar with Red & Orange Fire Object
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RedOrangeFireObject(size = 22.dp)
                    Box(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(Color(0xFFC62828), Color(0xFFFF6D00))
                                )
                            )
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Hot",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Trending Online",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurface
                    )
                }

                Text(
                    text = "${hotModes.size} featured",
                    style = MaterialTheme.typography.labelSmall,
                    color = OnSurfaceVariant
                )
            }

            // First 2 Hot modes: Tiki Taka & Find the Imposter
            hotModes.forEach { mode ->
                OnlineModeOptionRow(
                    mode = mode,
                    isSelected = selectedMode?.id == mode.id,
                    showHotBadge = true,
                    showPlayerCapBadge = showPlayerCapBadge,
                    enabled = enabled,
                    onClick = { onSelectMode(mode) }
                )
            }

            // Expandable Online Quiz Duels: compact horizontal pager showing 1 game at a time (Mixed first) + dots
            AnimatedVisibility(
                visible = expanded && moreModes.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                ) {
                    HorizontalDivider(thickness = 1.dp, color = OutlineVariant.copy(alpha = 0.6f))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "1v1 Quiz Duels",
                            style = MaterialTheme.typography.labelLarge,
                            color = OnSurface
                        )
                        Text(
                            text = "Swipe • ${pagerState.currentPage + 1} / ${moreModes.size}",
                            style = MonoSmall,
                            color = OnSurfaceVariant
                        )
                    }

                    HorizontalPager(
                        state = pagerState,
                        pageSpacing = AppSpacing.GutterSm,
                        modifier = Modifier.fillMaxWidth()
                    ) { page ->
                        val mode = moreModes[page]
                        OnlineModeOptionRow(
                            mode = mode,
                            isSelected = selectedMode?.id == mode.id,
                            showHotBadge = false,
                            showPlayerCapBadge = showPlayerCapBadge,
                            enabled = enabled,
                            onClick = { onSelectMode(mode) }
                        )
                    }

                    // Page indicator dots (1 dot per game; active game is colored)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        repeat(moreModes.size) { index ->
                            val isActive = index == pagerState.currentPage
                            val dotWidth by animateDpAsState(
                                targetValue = if (isActive) 18.dp else 7.dp,
                                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                                label = "mode_dot_width"
                            )
                            val dotColor by animateColorAsState(
                                targetValue = if (isActive) Primary else OutlineVariant,
                                animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                                label = "mode_dot_color"
                            )
                            Box(
                                modifier = Modifier
                                    .height(7.dp)
                                    .width(dotWidth)
                                    .clip(FullRoundedShape)
                                    .background(dotColor)
                                    .clickable {
                                        scope.launch {
                                            pagerState.animateScrollToPage(index)
                                        }
                                    }
                            )
                        }
                    }
                }
            }

            // Bottom "Explore more" button inside the box
            if (moreModes.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                        .clip(FullRoundedShape)
                        .clickable { expanded = !expanded },
                    shape = FullRoundedShape,
                    color = if (expanded) SurfaceContainerLow else Secondary95,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (expanded) {
                                "Show less"
                            } else {
                                "Explore more"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = if (expanded) OnSurface else Secondary10
                        )
                        if (!expanded) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .background(SurfaceContainerLowest)
                                    .padding(horizontal = 7.dp, vertical = 1.dp)
                            ) {
                                Text(
                                    text = "+${moreModes.size}",
                                    style = MonoSmall,
                                    color = Primary
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (expanded) {
                                Icons.Rounded.ExpandLess
                            } else {
                                Icons.Rounded.ExpandMore
                            },
                            contentDescription = null,
                            tint = if (expanded) OnSurfaceVariant else Secondary10,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun OnlineModeOptionRow(
    mode: OnlineGameMode,
    isSelected: Boolean,
    showHotBadge: Boolean,
    showPlayerCapBadge: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) Primary95.copy(alpha = 0.55f) else SurfaceContainerLow,
        border = BorderStroke(
            width = if (isSelected) 2.dp else 1.dp,
            color = if (isSelected) Primary else OutlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterMd),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (showHotBadge) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HotFlameBadge()
                    Text(
                        text = mode.playerFormatLabel,
                        style = MonoSmall,
                        color = OnSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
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
                            .size(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (showHotBadge || isSelected) Primary95 else SurfaceContainerLowest),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            painter = painterResource(id = mode.iconRes),
                            contentDescription = mode.title,
                            tint = if (showHotBadge) Primary else Secondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = mode.title,
                            style = MaterialTheme.typography.titleMedium,
                            color = OnSurface
                        )
                        Text(
                            text = mode.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                        if (showPlayerCapBadge) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .clip(FullRoundedShape)
                                    .background(Secondary95)
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "Max ${mode.maxPlayers} players",
                                    style = MonoSmall,
                                    color = Secondary10
                                )
                            }
                        }
                    }
                }

                Icon(
                    imageVector = if (isSelected) {
                        Icons.Rounded.CheckCircle
                    } else {
                        Icons.Rounded.RadioButtonUnchecked
                    },
                    contentDescription = null,
                    tint = if (isSelected) Primary else OutlineVariant,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}
