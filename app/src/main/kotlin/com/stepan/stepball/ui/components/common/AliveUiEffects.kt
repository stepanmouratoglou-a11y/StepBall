package com.stepan.stepball.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

@Composable
fun rememberWrongAnswerShakeOffset(shakeTrigger: Int): Float {
    val density = LocalDensity.current
    val offset = remember { Animatable(0f) }
    LaunchedEffect(shakeTrigger) {
        if (shakeTrigger > 0) {
            val d1 = with(density) { 14.dp.toPx() }
            val d2 = with(density) { 10.dp.toPx() }
            val d3 = with(density) { 5.dp.toPx() }
            val sequence = listOf(-d1, d1, -d2, d2, -d3, d3, 0f)
            for (target in sequence) {
                offset.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 48, easing = LinearEasing)
                )
            }
        }
    }
    return offset.value
}

@Composable
fun QuizComboStreakBadge(
    combo: Int,
    modifier: Modifier = Modifier
) {
    val isHot = combo >= 3
    val popScale = remember { Animatable(1f) }
    LaunchedEffect(combo) {
        if (combo >= 2) {
            popScale.snapTo(1.22f)
            popScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessMedium
                )
            )
        }
    }

    AnimatedVisibility(
        visible = combo >= 2,
        enter = scaleIn(
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium
            )
        ) + fadeIn(tween(150)),
        exit = scaleOut(tween(150)) + fadeOut(tween(150)),
        modifier = modifier
    ) {
        val bgColor = if (isHot) Primary95 else Secondary95
        val borderColor = if (isHot) Primary.copy(alpha = 0.45f) else Secondary.copy(alpha = 0.45f)
        val textColor = if (isHot) Primary10 else Secondary10
        val label = when {
            combo >= 5 -> "${combo}x ON FIRE!"
            combo >= 3 -> "${combo}x Hot!"
            else -> "${combo}x Streak"
        }

        Surface(
            modifier = Modifier.graphicsLayer {
                scaleX = popScale.value
                scaleY = popScale.value
            },
            shape = FullRoundedShape,
            color = bgColor,
            border = BorderStroke(1.dp, borderColor)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (isHot) {
                    RedOrangeFireObject(size = 15.dp)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        tint = Secondary,
                        modifier = Modifier.size(15.dp)
                    )
                }
                Text(
                    text = label,
                    style = MonoSmall,
                    color = textColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun FloatingXpBurst(
    triggerKey: Int,
    xpText: String,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(1f) }
    var active by remember { mutableStateOf(false) }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            active = true
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 850, easing = FastOutSlowInEasing)
            )
            active = false
        }
    }

    if (!active) return

    val density = LocalDensity.current
    val risePx = with(density) { 64.dp.toPx() }
    val p = progress.value
    val alpha = when {
        p < 0.2f -> p / 0.2f
        p > 0.65f -> ((1f - p) / 0.35f).coerceIn(0f, 1f)
        else -> 1f
    }
    val scale = if (p < 0.22f) 0.78f + (p / 0.22f) * 0.34f else 1.12f - ((p - 0.22f) * 0.12f)

    Surface(
        modifier = modifier.graphicsLayer {
            translationY = -p * risePx
            this.alpha = alpha
            scaleX = scale
            scaleY = scale
        },
        shape = FullRoundedShape,
        color = Tertiary95,
        border = BorderStroke(1.dp, Tertiary),
        shadowElevation = 3.dp
    ) {
        Text(
            text = xpText,
            style = MonoSmall,
            color = Tertiary10,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
        )
    }
}

private data class ConfettiParticle(
    val startXFraction: Float,
    val driftX: Float,
    val speed: Float,
    val sizeDp: Float,
    val color: Color,
    val rotationSpeed: Float,
    val initialRotation: Float,
    val isCircle: Boolean
)

@Composable
fun CelebrationConfettiOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(1f) }
    var visible by remember { mutableStateOf(false) }

    val particles = remember(triggerKey) {
        val palette = listOf(
            Primary,
            Secondary,
            Tertiary,
            Color(0xFFF59E0B), // Gold
            Color(0xFF3B82F6), // Royal Blue
            Color(0xFFEC4899)  // Vivid Pink
        )
        val rng = Random(triggerKey * 31 + 7)
        List(48) {
            ConfettiParticle(
                startXFraction = rng.nextFloat(),
                driftX = (rng.nextFloat() - 0.5f) * 180f,
                speed = 0.65f + rng.nextFloat() * 0.75f,
                sizeDp = 5f + rng.nextFloat() * 6f,
                color = palette[rng.nextInt(palette.size)],
                rotationSpeed = (rng.nextFloat() - 0.5f) * 540f,
                initialRotation = rng.nextFloat() * 360f,
                isCircle = rng.nextBoolean()
            )
        }
    }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            visible = true
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 2200, easing = LinearEasing)
            )
            visible = false
        }
    }

    if (!visible) return

    val t = progress.value
    val fade = if (t > 0.75f) ((1f - t) / 0.25f).coerceIn(0f, 1f) else 1f

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        particles.forEach { p ->
            val y = (-40f) + (t * p.speed * h * 1.15f)
            if (y in -50f..(h + 50f)) {
                val sway = sin(t * 2f * PI.toFloat() * 1.5f + p.initialRotation) * 18f
                val x = (p.startXFraction * w) + (p.driftX * t) + sway
                val pxSize = p.sizeDp.dp.toPx()
                val alphaColor = p.color.copy(alpha = fade)
                if (p.isCircle) {
                    drawCircle(
                        color = alphaColor,
                        radius = pxSize * 0.5f,
                        center = Offset(x, y)
                    )
                } else {
                    rotate(degrees = p.initialRotation + p.rotationSpeed * t, pivot = Offset(x, y)) {
                        drawRect(
                            color = alphaColor,
                            topLeft = Offset(x - pxSize * 0.6f, y - pxSize * 0.35f),
                            size = Size(pxSize * 1.2f, pxSize * 0.7f)
                        )
                    }
                }
            }
        }
    }
}
@Composable
fun PulsingRadarIndicator(
    color: Color = Primary,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
    val wave1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_wave_1"
    )
    val wave2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, delayMillis = 750, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_wave_2"
    )

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxR = this.size.minDimension * 0.5f
            val minR = maxR * 0.42f

            val r1 = minR + (maxR - minR) * wave1
            drawCircle(
                color = color.copy(alpha = (1f - wave1) * 0.45f),
                radius = r1,
                style = Stroke(width = 2.dp.toPx())
            )

            val r2 = minR + (maxR - minR) * wave2
            drawCircle(
                color = color.copy(alpha = (1f - wave2) * 0.45f),
                radius = r2,
                style = Stroke(width = 2.dp.toPx())
            )
        }

        Box(
            modifier = Modifier
                .size(size * 0.58f)
                .clip(CircleShape)
                .background(color),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Radar,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(size * 0.34f)
            )
        }
    }
}
@Composable
fun FloatingEmojiReactionOverlay(
    emoji: String?,
    triggerKey: Long,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(1f) }
    var activeEmoji by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(triggerKey, emoji) {
        if (!emoji.isNullOrBlank() && triggerKey > 0L) {
            activeEmoji = emoji
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1500, easing = FastOutSlowInEasing)
            )
            activeEmoji = null
        }
    }

    val displayEmoji = activeEmoji ?: return
    val p = progress.value
    val density = LocalDensity.current
    val risePx = with(density) { 220.dp.toPx() }
    val swayPx = with(density) { 16.dp.toPx() }
    val xStepPx = with(density) { 36.dp.toPx() }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.BottomCenter
    ) {
        val offsets = listOf(-xStepPx, 0f, xStepPx)
        val delays = listOf(0.08f, 0f, 0.14f)
        val scales = listOf(0.9f, 1.2f, 0.95f)

        offsets.forEachIndexed { idx, xBase ->
            val localP = ((p - delays[idx]) / (1f - delays[idx])).coerceIn(0f, 1f)
            val alpha = when {
                localP <= 0f -> 0f
                localP < 0.18f -> localP / 0.18f
                localP > 0.7f -> ((1f - localP) / 0.3f).coerceIn(0f, 1f)
                else -> 1f
            }
            val swayX = sin(localP * PI.toFloat() * 2f) * swayPx
            Text(
                text = displayEmoji,
                fontSize = (28 * scales[idx]).sp,
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier
                    .padding(bottom = 120.dp)
                    .graphicsLayer {
                        translationX = xBase + swayX
                        translationY = -localP * risePx
                        this.alpha = alpha
                        val pop = if (localP < 0.15f) 0.6f + (localP / 0.15f) * 0.45f else 1.05f
                        scaleX = pop
                        scaleY = pop
                    }
            )
        }
    }
}

@Composable
fun StadiumSpotlightOverlay(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
    ) {
        val w = size.width
        val h = size.height

        // Warm floodlight radial glow at top-right
        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    Primary.copy(alpha = 0.08f),
                    Secondary.copy(alpha = 0.04f),
                    Color.Transparent
                ),
                center = Offset(w * 0.85f, h * 0.12f),
                radius = w * 0.75f
            )
        )

        val lineColor = Primary.copy(alpha = 0.045f)
        val stroke = Stroke(width = 1.5.dp.toPx())
        drawCircle(
            color = lineColor,
            radius = h * 0.46f,
            center = Offset(w * 0.92f, h * 0.18f),
            style = stroke
        )
        drawCircle(
            color = lineColor,
            radius = 5.dp.toPx(),
            center = Offset(w * 0.92f, h * 0.18f)
        )
        drawLine(
            color = lineColor,
            start = Offset(w * 0.50f, 0f),
            end = Offset(w * 0.50f, h * 0.62f),
            strokeWidth = 1.5.dp.toPx()
        )
    }
}
