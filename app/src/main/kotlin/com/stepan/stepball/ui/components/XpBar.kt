package com.stepan.stepball.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private object XpBarAnimationState {
    var lastXp: Int = 0
    var lastProgress: Float = 0f
}

@Composable
fun XpBar(
    currentLevel: Int,
    currentXp: Int,
    xpForNextLevel: Int,
    modifier: Modifier = Modifier
) {
    val targetProgress = (currentXp.toFloat() / xpForNextLevel.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val animatedProgress = remember { Animatable(XpBarAnimationState.lastProgress) }
    val animatedXp = remember { Animatable(XpBarAnimationState.lastXp.toFloat()) }

    LaunchedEffect(currentXp, xpForNextLevel) {
        val progressJob = launch {
            animatedProgress.animateTo(
                targetValue = targetProgress,
                animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
            )
            XpBarAnimationState.lastProgress = targetProgress
        }
        val xpJob = launch {
            animatedXp.animateTo(
                targetValue = currentXp.toFloat(),
                animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing)
            )
            XpBarAnimationState.lastXp = currentXp
        }
        progressJob.join()
        xpJob.join()
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceContainerLowest,
        border = BorderStroke(1.dp, OutlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterMd)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .background(Tertiary95)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "Lvl. $currentLevel",
                            style = MonoSmall,
                            color = Tertiary10
                        )
                    }
                    Text(
                        text = "${animatedXp.value.roundToInt()} / $xpForNextLevel XP",
                        style = MonoSmall,
                        color = OnSurfaceVariant
                    )
                }

                Text(
                    text = "Lvl. ${currentLevel + 1}",
                    style = MonoSmall,
                    color = OnSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(FullRoundedShape)
                    .background(SurfaceContainerHigh)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = animatedProgress.value.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(FullRoundedShape)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Tertiary, Color(0xFF1F8A4C))
                            )
                        )
                )
            }
        }
    }
}