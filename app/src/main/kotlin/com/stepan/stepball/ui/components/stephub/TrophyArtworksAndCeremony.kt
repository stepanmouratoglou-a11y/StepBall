package com.stepan.stepball.ui.components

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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.data.CupTrophy
import com.stepan.stepball.model.EarnedTrophyRecord
import com.stepan.stepball.model.StepHubTrophyRules
import com.stepan.stepball.model.StepHubTrophyState
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.TrophyMetalTier
import com.stepan.stepball.model.TrophyNotificationPayload
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Hand-crafted Canvas sculpted vector artwork for every StepHub Trophy & Award.
 */
@Composable
fun StepHubTrophyArtwork(
    type: StepHubTrophyType,
    metalTier: TrophyMetalTier,
    modifier: Modifier = Modifier
) {
    val main = metalTier.primaryColor
    val light = metalTier.highlightColor
    val dark = metalTier.shadowColor

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val metalBrush = Brush.linearGradient(listOf(light, main, dark))

        when (type) {
            StepHubTrophyType.BALLON_DOR -> {
                // Dark marble crystalline plinth
                val basePath = Path().apply {
                    moveTo(w * 0.24f, h * 0.92f)
                    lineTo(w * 0.76f, h * 0.92f)
                    lineTo(w * 0.68f, h * 0.68f)
                    lineTo(w * 0.32f, h * 0.68f)
                    close()
                }
                drawPath(
                    path = basePath,
                    brush = Brush.verticalGradient(listOf(Color(0xFF4B371C), Color(0xFF1A1208)))
                )
                drawPath(basePath, color = light.copy(alpha = 0.75f), style = Stroke(1.4.dp.toPx()))
                // Gold collar plate
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(dark, light, dark)),
                    topLeft = Offset(w * 0.33f, h * 0.77f),
                    size = Size(w * 0.34f, h * 0.08f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                // Sculpted Golden Football Sphere
                val ballR = w * 0.30f
                val ballCenter = Offset(cx, h * 0.39f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFFBE6), light, main, dark),
                        center = Offset(cx - ballR * 0.32f, ballCenter.y - ballR * 0.32f),
                        radius = ballR * 1.45f
                    ),
                    radius = ballR,
                    center = ballCenter
                )
                // Etched pentagon seams on the golden ball
                val pentPath = Path()
                for (i in 0 until 5) {
                    val a = (-90.0 + i * 72.0) * PI / 180.0
                    val px = ballCenter.x + (cos(a) * ballR * 0.36f).toFloat()
                    val py = ballCenter.y + (sin(a) * ballR * 0.36f).toFloat()
                    if (i == 0) pentPath.moveTo(px, py) else pentPath.lineTo(px, py)
                    val ox = ballCenter.x + (cos(a) * ballR * 0.88f).toFloat()
                    val oy = ballCenter.y + (sin(a) * ballR * 0.88f).toFloat()
                    drawLine(dark.copy(alpha = 0.55f), Offset(px, py), Offset(ox, oy), strokeWidth = 1.4.dp.toPx())
                }
                pentPath.close()
                drawPath(pentPath, color = dark.copy(alpha = 0.35f))
                drawPath(pentPath, color = dark.copy(alpha = 0.65f), style = Stroke(1.3.dp.toPx()))
                drawCircle(light.copy(alpha = 0.9f), radius = ballR, center = ballCenter, style = Stroke(1.6.dp.toPx()))
            }

            StepHubTrophyType.CONTINENTAL_TREBLE -> {
                // Big twin-handled European Treble Cup with emerald jewel centerpiece
                val handleStroke = Stroke(width = 3.2.dp.toPx(), cap = StrokeCap.Round)
                drawArc(
                    color = main,
                    startAngle = 105f,
                    sweepAngle = 155f,
                    useCenter = false,
                    topLeft = Offset(w * 0.10f, h * 0.18f),
                    size = Size(w * 0.28f, h * 0.36f),
                    style = handleStroke
                )
                drawArc(
                    color = main,
                    startAngle = -80f,
                    sweepAngle = 155f,
                    useCenter = false,
                    topLeft = Offset(w * 0.62f, h * 0.18f),
                    size = Size(w * 0.28f, h * 0.36f),
                    style = handleStroke
                )
                // Cup bowl
                val cup = Path().apply {
                    moveTo(w * 0.26f, h * 0.14f)
                    lineTo(w * 0.74f, h * 0.14f)
                    cubicTo(w * 0.72f, h * 0.52f, w * 0.60f, h * 0.60f, cx, h * 0.64f)
                    cubicTo(w * 0.40f, h * 0.60f, w * 0.28f, h * 0.52f, w * 0.26f, h * 0.14f)
                    close()
                }
                drawPath(cup, brush = Brush.horizontalGradient(listOf(dark, light, main, dark)))
                drawPath(cup, color = light, style = Stroke(1.4.dp.toPx()))
                // Stem & base
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(dark, light, dark)),
                    topLeft = Offset(cx - w * 0.06f, h * 0.62f),
                    size = Size(w * 0.12f, h * 0.18f),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFF064E3B), Color(0xFF10B981), Color(0xFF064E3B))),
                    topLeft = Offset(w * 0.24f, h * 0.79f),
                    size = Size(w * 0.52f, h * 0.13f),
                    cornerRadius = CornerRadius(5.dp.toPx())
                )
                // 3 stars / emerald crown crest on bowl
                drawCircle(Color(0xFF059669), radius = w * 0.10f, center = Offset(cx, h * 0.35f))
                drawCircle(Color(0xFFA7F3D0), radius = w * 0.10f, center = Offset(cx, h * 0.35f), style = Stroke(1.4.dp.toPx()))
                drawCircle(light, radius = w * 0.032f, center = Offset(cx - w * 0.10f, h * 0.22f))
                drawCircle(light, radius = w * 0.038f, center = Offset(cx, h * 0.19f))
                drawCircle(light, radius = w * 0.032f, center = Offset(cx + w * 0.10f, h * 0.22f))
            }

            StepHubTrophyType.DOMESTIC_DOUBLE -> {
                // Ribboned Double Championship Medallion
                val leftRibbon = Path().apply {
                    moveTo(w * 0.26f, h * 0.08f)
                    lineTo(w * 0.44f, h * 0.08f)
                    lineTo(cx, h * 0.42f)
                    lineTo(w * 0.36f, h * 0.42f)
                    close()
                }
                val rightRibbon = Path().apply {
                    moveTo(w * 0.74f, h * 0.08f)
                    lineTo(w * 0.56f, h * 0.08f)
                    lineTo(cx, h * 0.42f)
                    lineTo(w * 0.64f, h * 0.42f)
                    close()
                }
                drawPath(leftRibbon, color = Color(0xFF0F766E))
                drawPath(rightRibbon, color = Color(0xFF950A1A))
                val medalC = Offset(cx, h * 0.60f)
                val medalR = w * 0.28f
                drawCircle(
                    brush = Brush.linearGradient(listOf(light, main, dark)),
                    radius = medalR,
                    center = medalC
                )
                drawCircle(light, radius = medalR * 0.80f, center = medalC, style = Stroke(1.6.dp.toPx()))
                // Twin stars
                drawCircle(Color.White, radius = w * 0.055f, center = Offset(cx - w * 0.09f, medalC.y))
                drawCircle(Color.White, radius = w * 0.055f, center = Offset(cx + w * 0.09f, medalC.y))
            }

            StepHubTrophyType.LEAGUE_SHIELD -> {
                // Ornate Hexagonal Championship Shield
                val shield = Path().apply {
                    moveTo(cx, h * 0.10f)
                    lineTo(w * 0.82f, h * 0.24f)
                    lineTo(w * 0.76f, h * 0.66f)
                    lineTo(cx, h * 0.90f)
                    lineTo(w * 0.24f, h * 0.66f)
                    lineTo(w * 0.18f, h * 0.24f)
                    close()
                }
                drawPath(shield, brush = Brush.linearGradient(listOf(light, main, dark)))
                drawPath(shield, color = Color.White.copy(alpha = 0.85f), style = Stroke(2.dp.toPx()))
                // Inner chevron band
                val inner = Path().apply {
                    moveTo(w * 0.28f, h * 0.44f)
                    lineTo(cx, h * 0.58f)
                    lineTo(w * 0.72f, h * 0.44f)
                }
                drawPath(inner, color = Color.White, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(Color.White, radius = w * 0.07f, center = Offset(cx, h * 0.34f))
            }

            StepHubTrophyType.LEGENDS_GAUNTLET -> {
                // Imperial 5-Pointed Crown on Laurel Arc
                drawArc(
                    color = light.copy(alpha = 0.85f),
                    startAngle = 25f,
                    sweepAngle = 130f,
                    useCenter = false,
                    topLeft = Offset(w * 0.14f, h * 0.44f),
                    size = Size(w * 0.72f, h * 0.42f),
                    style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                )
                val crown = Path().apply {
                    moveTo(w * 0.18f, h * 0.68f)
                    lineTo(w * 0.14f, h * 0.30f)
                    lineTo(w * 0.34f, h * 0.48f)
                    lineTo(cx, h * 0.20f)
                    lineTo(w * 0.66f, h * 0.48f)
                    lineTo(w * 0.86f, h * 0.30f)
                    lineTo(w * 0.82f, h * 0.68f)
                    close()
                }
                drawPath(crown, brush = Brush.linearGradient(listOf(light, main, dark)))
                drawPath(crown, color = Color.White.copy(alpha = 0.85f), style = Stroke(1.5.dp.toPx()))
                // Crimson jewel centerpiece + crown tip gems
                drawCircle(Color(0xFFBE123C), radius = w * 0.06f, center = Offset(cx, h * 0.54f))
                drawCircle(light, radius = w * 0.042f, center = Offset(cx, h * 0.19f))
                drawCircle(light, radius = w * 0.036f, center = Offset(w * 0.14f, h * 0.29f))
                drawCircle(light, radius = w * 0.036f, center = Offset(w * 0.86f, h * 0.29f))
            }

            StepHubTrophyType.DIRECTOR_OF_FOOTBALL -> {
                // Sculpted Auction House Golden Gavel & Executive Pedestal
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFF3F0D24), Color(0xFF701A3C), Color(0xFF3F0D24))),
                    topLeft = Offset(w * 0.20f, h * 0.76f),
                    size = Size(w * 0.60f, h * 0.14f),
                    cornerRadius = CornerRadius(5.dp.toPx())
                )
                drawRoundRect(
                    color = light.copy(alpha = 0.7f),
                    topLeft = Offset(w * 0.20f, h * 0.76f),
                    size = Size(w * 0.60f, h * 0.14f),
                    cornerRadius = CornerRadius(5.dp.toPx()),
                    style = Stroke(1.3.dp.toPx())
                )
                rotate(degrees = -34f, pivot = Offset(cx, h * 0.44f)) {
                    // Handle
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(dark, main, light)),
                        topLeft = Offset(cx - w * 0.05f, h * 0.36f),
                        size = Size(w * 0.10f, h * 0.38f),
                        cornerRadius = CornerRadius(4.dp.toPx())
                    )
                    // Gavel head
                    drawRoundRect(
                        brush = Brush.verticalGradient(listOf(light, main, dark)),
                        topLeft = Offset(cx - w * 0.26f, h * 0.22f),
                        size = Size(w * 0.52f, h * 0.20f),
                        cornerRadius = CornerRadius(6.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.8f),
                        topLeft = Offset(cx - w * 0.26f, h * 0.22f),
                        size = Size(w * 0.52f, h * 0.20f),
                        cornerRadius = CornerRadius(6.dp.toPx()),
                        style = Stroke(1.4.dp.toPx())
                    )
                }
            }

            StepHubTrophyType.GOLDEN_WHISTLE -> {
                // Sculpted Golden Referee Whistle with lanyard ring & VAR broadcast sound arcs
                // Sound wave arcs (top-left)
                for (i in 1..2) {
                    drawArc(
                        color = light.copy(alpha = 0.85f - i * 0.22f),
                        startAngle = 195f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = Offset(w * (0.16f - i * 0.06f), h * (0.14f - i * 0.05f)),
                        size = Size(w * (0.28f + i * 0.12f), h * (0.28f + i * 0.12f)),
                        style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
                // Lanyard ring on right
                drawCircle(
                    color = light,
                    radius = w * 0.09f,
                    center = Offset(w * 0.78f, h * 0.56f),
                    style = Stroke(2.6.dp.toPx())
                )
                // Whistle mouthpiece + chamber body
                val bodyPath = Path().apply {
                    moveTo(w * 0.16f, h * 0.42f)
                    lineTo(w * 0.52f, h * 0.36f)
                    lineTo(w * 0.52f, h * 0.52f)
                    lineTo(w * 0.16f, h * 0.54f)
                    close()
                }
                drawPath(bodyPath, brush = Brush.verticalGradient(listOf(light, main, dark)))
                drawPath(bodyPath, color = Color.White.copy(alpha = 0.8f), style = Stroke(1.4.dp.toPx()))
                // Circular chamber
                val chamberCenter = Offset(w * 0.54f, h * 0.56f)
                val chamberR = w * 0.22f
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(Color(0xFFFFFBE6), light, main, dark),
                        center = Offset(chamberCenter.x - chamberR * 0.3f, chamberCenter.y - chamberR * 0.3f),
                        radius = chamberR * 1.4f
                    ),
                    radius = chamberR,
                    center = chamberCenter
                )
                drawCircle(Color.White.copy(alpha = 0.85f), radius = chamberR, center = chamberCenter, style = Stroke(1.5.dp.toPx()))
                drawCircle(dark.copy(alpha = 0.6f), radius = chamberR * 0.32f, center = chamberCenter)
            }

            StepHubTrophyType.MANAGER_OF_THE_YEAR -> {
                // Sculpted Golden Tactical Clipboard & Victory Crest Statue
                // Pedestal base
                drawRoundRect(
                    brush = Brush.horizontalGradient(listOf(Color(0xFF052E16), Color(0xFF059669), Color(0xFF052E16))),
                    topLeft = Offset(w * 0.20f, h * 0.80f),
                    size = Size(w * 0.60f, h * 0.12f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                // Tactical board plate
                drawRoundRect(
                    brush = Brush.linearGradient(listOf(light, main, dark)),
                    topLeft = Offset(w * 0.22f, h * 0.18f),
                    size = Size(w * 0.56f, h * 0.60f),
                    cornerRadius = CornerRadius(8.dp.toPx())
                )
                drawRoundRect(
                    color = Color.White.copy(alpha = 0.85f),
                    topLeft = Offset(w * 0.22f, h * 0.18f),
                    size = Size(w * 0.56f, h * 0.60f),
                    cornerRadius = CornerRadius(8.dp.toPx()),
                    style = Stroke(1.6.dp.toPx())
                )
                // Top clipboard metallic clasp
                drawRoundRect(
                    color = dark,
                    topLeft = Offset(w * 0.36f, h * 0.12f),
                    size = Size(w * 0.28f, h * 0.11f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                // Etched tactical formation X/O + arrow on board
                val pitchColor = Color(0xFF064E3B).copy(alpha = 0.85f)
                drawRoundRect(
                    color = pitchColor,
                    topLeft = Offset(w * 0.28f, h * 0.28f),
                    size = Size(w * 0.44f, h * 0.44f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawCircle(light, radius = w * 0.042f, center = Offset(w * 0.38f, h * 0.58f))
                drawCircle(light, radius = w * 0.042f, center = Offset(w * 0.62f, h * 0.58f))
                drawCircle(Color.White, radius = w * 0.048f, center = Offset(cx, h * 0.38f))
                drawLine(light, Offset(w * 0.38f, h * 0.55f), Offset(cx, h * 0.42f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
                drawLine(light, Offset(w * 0.62f, h * 0.55f), Offset(cx, h * 0.42f), strokeWidth = 1.8.dp.toPx(), cap = StrokeCap.Round)
            }

            StepHubTrophyType.CHAMPIONS_CUP -> {
                // Iconic Big-Eared Champions Cup Chalice
                // Twin sweeping handles ("big ears")
                val leftEar = Path().apply {
                    moveTo(w * 0.32f, h * 0.24f)
                    cubicTo(w * 0.08f, h * 0.16f, w * 0.08f, h * 0.52f, w * 0.35f, h * 0.52f)
                }
                val rightEar = Path().apply {
                    moveTo(w * 0.68f, h * 0.24f)
                    cubicTo(w * 0.92f, h * 0.16f, w * 0.92f, h * 0.52f, w * 0.65f, h * 0.52f)
                }
                drawPath(leftEar, brush = metalBrush, style = Stroke(width = w * 0.068f, cap = StrokeCap.Round))
                drawPath(rightEar, brush = metalBrush, style = Stroke(width = w * 0.068f, cap = StrokeCap.Round))

                // Chalice bowl
                val cup = Path().apply {
                    moveTo(w * 0.27f, h * 0.16f)
                    lineTo(w * 0.73f, h * 0.16f)
                    cubicTo(w * 0.71f, h * 0.52f, w * 0.60f, h * 0.60f, w * 0.54f, h * 0.65f)
                    lineTo(w * 0.46f, h * 0.65f)
                    cubicTo(w * 0.40f, h * 0.60f, w * 0.29f, h * 0.52f, w * 0.27f, h * 0.16f)
                    close()
                }
                drawPath(cup, brush = metalBrush)
                drawPath(cup, color = dark.copy(alpha = 0.45f), style = Stroke(width = 1.6.dp.toPx()))

                // Highlight sheen & rim
                drawOval(
                    color = light.copy(alpha = 0.7f),
                    topLeft = Offset(w * 0.28f, h * 0.14f),
                    size = Size(w * 0.44f, h * 0.055f)
                )
                // Tapered stem & plinth
                drawRect(brush = metalBrush, topLeft = Offset(w * 0.44f, h * 0.64f), size = Size(w * 0.12f, h * 0.14f))
                drawRoundRect(
                    brush = metalBrush,
                    topLeft = Offset(w * 0.26f, h * 0.77f),
                    size = Size(w * 0.48f, h * 0.13f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawRoundRect(
                    color = dark.copy(alpha = 0.55f),
                    topLeft = Offset(w * 0.26f, h * 0.77f),
                    size = Size(w * 0.48f, h * 0.13f),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                    style = Stroke(width = 1.4.dp.toPx())
                )
                // Center star emblem on bowl
                drawCircle(color = Color.White.copy(alpha = 0.90f), radius = w * 0.068f, center = Offset(cx, h * 0.37f))
                drawCircle(color = dark.copy(alpha = 0.55f), radius = w * 0.032f, center = Offset(cx, h * 0.37f))
            }

            StepHubTrophyType.ARCHITECTS_CROWN -> {
                // Iconic 90,000-Seat Stadium Arch & Royal Crown Trophy
                // Stadium roof grand arch
                drawArc(
                    brush = metalBrush,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(w * 0.12f, h * 0.14f),
                    size = Size(w * 0.76f, h * 0.52f),
                    style = Stroke(width = w * 0.065f, cap = StrokeCap.Round)
                )
                // Twin floodlight beam accents
                drawLine(light.copy(alpha = 0.85f), Offset(w * 0.22f, h * 0.36f), Offset(cx, h * 0.52f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(light.copy(alpha = 0.85f), Offset(w * 0.78f, h * 0.36f), Offset(cx, h * 0.52f), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)

                // Stepped stadium bowl body
                val bowl = Path().apply {
                    moveTo(w * 0.16f, h * 0.44f)
                    lineTo(w * 0.84f, h * 0.44f)
                    lineTo(w * 0.76f, h * 0.74f)
                    lineTo(w * 0.24f, h * 0.74f)
                    close()
                }
                drawPath(bowl, brush = metalBrush)
                drawPath(bowl, color = dark.copy(alpha = 0.55f), style = Stroke(width = 1.6.dp.toPx()))
                // Illuminated inner pitch ribbon
                drawRoundRect(
                    color = Color(0xFF059669),
                    topLeft = Offset(w * 0.28f, h * 0.51f),
                    size = Size(w * 0.44f, h * 0.11f),
                    cornerRadius = CornerRadius(4.dp.toPx())
                )
                drawLine(Color.White.copy(alpha = 0.85f), Offset(cx, h * 0.51f), Offset(cx, h * 0.62f), strokeWidth = 1.4.dp.toPx())
                // Plinth base
                drawRoundRect(
                    brush = metalBrush,
                    topLeft = Offset(w * 0.22f, h * 0.76f),
                    size = Size(w * 0.56f, h * 0.14f),
                    cornerRadius = CornerRadius(5.dp.toPx())
                )
                // Apex crown star
                drawCircle(light, radius = w * 0.055f, center = Offset(cx, h * 0.16f))
            }
        }
    }
}

/**
 * Full-screen Trophy Win Ceremony Animation — plays whenever a player unlocks a StepHub Trophy
 * or wins the Annual January 1st Ballon d'Or Gala!
 */
@Composable
fun TrophyCeremonyOverlay(
    award: TrophyNotificationPayload,
    onDismiss: () -> Unit
) {
    val type = award.type ?: StepHubTrophyType.CONTINENTAL_TREBLE
    val isBallonDor = type == StepHubTrophyType.BALLON_DOR
    val metalTier = TrophyMetalTier.entries.find { it.label.equals(award.tierLabel, ignoreCase = true) }
        ?: if (isBallonDor) TrophyMetalTier.PRESTIGE_GOLD else TrophyMetalTier.GOLD

    val scaleAnim = remember { Animatable(0.35f) }
    val alphaAnim = remember { Animatable(0f) }
    var confettiTrigger by remember { mutableIntStateOf(0) }

    val infinite = rememberInfiniteTransition(label = "ceremony_rays")
    val rayAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(14_000, easing = LinearEasing), RepeatMode.Restart),
        label = "sunburst_spin"
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(tween(1200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "glow_pulse"
    )

    LaunchedEffect(award.eventId) {
        confettiTrigger += 1
        launch { alphaAnim.animateTo(1f, tween(280)) }
        scaleAnim.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessLow
            )
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        if (isBallonDor) {
                            listOf(Color(0xF2120B03), Color(0xF22D1B05), Color(0xF2120B03))
                        } else {
                            listOf(Color(0xEB07141F), Color(0xEB102330), Color(0xEB07141F))
                        }
                    )
                )
                .graphicsLayer { alpha = alphaAnim.value },
            contentAlignment = Alignment.Center
        ) {
            // Sweeping Golden Sunburst Rays behind the sculpted trophy
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.37f)
                val maxR = size.maxDimension * 0.65f
                rotate(degrees = rayAngle, pivot = center) {
                    val rayCount = 14
                    for (i in 0 until rayCount) {
                        drawArc(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    metalTier.highlightColor.copy(alpha = if (isBallonDor) 0.24f else 0.16f),
                                    Color.Transparent
                                ),
                                center = center,
                                radius = maxR
                            ),
                            startAngle = i * (360f / rayCount),
                            sweepAngle = 360f / (rayCount * 2.2f),
                            useCenter = true,
                            topLeft = Offset(center.x - maxR, center.y - maxR),
                            size = Size(maxR * 2f, maxR * 2f)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = FullRoundedShape,
                    color = metalTier.primaryColor.copy(alpha = 0.22f),
                    border = BorderStroke(1.2.dp, metalTier.highlightColor)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = metalTier.highlightColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (isBallonDor && award.year != null) {
                                "JAN 1 GALA • ${award.year} STEP D'OR"
                            } else {
                                "TROPHY UNLOCKED • ${award.tierLabel.uppercase()}"
                            },
                            style = MonoSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = metalTier.highlightColor,
                            letterSpacing = 1.sp
                        )
                    }
                }

                // Glowing Trophy Stage
                Box(
                    modifier = Modifier
                        .size(188.dp)
                        .graphicsLayer {
                            scaleX = scaleAnim.value * glowPulse.coerceIn(0.95f, 1.04f)
                            scaleY = scaleAnim.value * glowPulse.coerceIn(0.95f, 1.04f)
                        }
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(
                                    metalTier.highlightColor.copy(alpha = 0.30f),
                                    metalTier.primaryColor.copy(alpha = 0.12f),
                                    Color.Transparent
                                )
                            )
                        )
                        .border(2.dp, metalTier.highlightColor.copy(alpha = 0.7f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    StepHubTrophyArtwork(
                        type = type,
                        metalTier = metalTier,
                        modifier = Modifier.size(134.dp)
                    )
                }

                Text(
                    text = if (isBallonDor && award.year != null) {
                        "${award.year} Step d'Or"
                    } else {
                        type.title
                    },
                    fontFamily = OutfitFont,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = if (isBallonDor) {
                        "Congratulations ${award.winnerName}! You gathered the most trophies across all 12 months of ${award.year ?: "the year"}."
                    } else {
                        "${type.description}\nYour friends have been notified of your win!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.86f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                Spacer(Modifier.height(6.dp))

                Button(
                    onClick = onDismiss,
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = metalTier.highlightColor,
                        contentColor = Color(0xFF1A1205)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Display in Trophy Cabinet",
                        fontFamily = OutfitFont,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            CelebrationConfettiOverlay(triggerKey = confettiTrigger, modifier = Modifier.fillMaxSize())
        }
    }
}

/**
 * Shared Museum-Style Trophy Cabinet Section for both [ProfileScreen] (editable pinning)
 * and [FriendProfileScreen] (read-only).
 * Automatically unifies legacy Road to the Final & Club Builder [CupTrophy] items with all
 * StepHub awards so every trophy shares sculpted Canvas artwork, metal tiers, click inspection,
 * and pinning — wrapped in a framed showcase with clear horizontal scroll cues.
 */
@Composable
fun ProfileTrophyCabinetSection(
    trophyState: StepHubTrophyState,
    cupTrophies: List<CupTrophy> = emptyList(),
    canPinTrophies: Boolean = false,
    onTogglePinTrophy: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val unifiedState = remember(trophyState, cupTrophies) {
        StepHubTrophyRules.mergeLegacyCupTrophies(
            base = trophyState,
            legacyCupIdsAndSeasons = cupTrophies.map { Triple(it.id, it.cupName, it.earnedAtMs) }
        )
    }
    val earnedAwards = unifiedState.orderedEarned
    val totalCount = unifiedState.totalTrophiesWon

    var inspectingRecord by remember { mutableStateOf<EarnedTrophyRecord?>(null) }
    var showAllGalleryDialog by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val canScrollBackward by remember {
        derivedStateOf { listState.canScrollBackward }
    }
    val canScrollForward by remember {
        derivedStateOf { listState.canScrollForward }
    }
    val scrollProgress by remember(earnedAwards.size) {
        derivedStateOf {
            val total = earnedAwards.size
            if (total <= 1) return@derivedStateOf 1f
            val info = listState.layoutInfo
            val visibleCount = info.visibleItemsInfo.size.coerceAtLeast(1)
            val maxFirst = (total - visibleCount).coerceAtLeast(1)
            val firstIdx = listState.firstVisibleItemIndex.coerceIn(0, maxFirst)
            if (!listState.canScrollForward) 1f
            else ((firstIdx.toFloat() + 1f) / (maxFirst + 1f)).coerceIn(0.18f, 1f)
        }
    }

    // Subtle gliding arrow cue so users immediately notice horizontal scrolling
    val cueInfinite = rememberInfiniteTransition(label = "cabinet_swipe_cue")
    val arrowNudge by cueInfinite.animateFloat(
        initialValue = 0f,
        targetValue = 4.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "arrow_nudge"
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Section Header with count + Scroll/Gallery affordances
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Trophy cabinet",
                    style = MaterialTheme.typography.headlineMedium,
                    color = OnSurface
                )
                if (totalCount > 0) {
                    Surface(
                        shape = FullRoundedShape,
                        color = Color(0xFFFFF4DC),
                        border = BorderStroke(1.dp, Color(0xFFE6C27A))
                    ) {
                        Text(
                            text = "$totalCount won",
                            style = MonoSmall.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.Bold,
                            color = Secondary10,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (earnedAwards.size > 2) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (canScrollForward) {
                        Surface(
                            onClick = {
                                val nextIndex = (listState.firstVisibleItemIndex + 2)
                                    .coerceAtMost(earnedAwards.lastIndex)
                                coroutineScope.launch { listState.animateScrollToItem(nextIndex) }
                            },
                            shape = FullRoundedShape,
                            color = Color(0xFFFFF8EB),
                            border = BorderStroke(1.dp, Color(0xFFE5C487))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = "Swipe",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Secondary10
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                    contentDescription = "Scroll right for more trophies",
                                    tint = Secondary,
                                    modifier = Modifier
                                        .size(13.dp)
                                        .offset(x = arrowNudge.dp)
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = { showAllGalleryDialog = true },
                        shape = FullRoundedShape,
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = "View all trophies",
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "All",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                        }
                    }
                }
            }
        }

        if (earnedAwards.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Secondary95)
                            .border(1.dp, SecondaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEvents,
                            contentDescription = null,
                            tint = Secondary,
                            modifier = Modifier.size(23.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Your showcase is waiting",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Text(
                            text = "Win Road to the Final, VAR Referee, Touchline Manager, The Treble, Step d'Or Gauntlet, Auction, or Jan 1 Step d'Or!",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // Framed Stadium Glass Display Case
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = Color.Transparent,
                border = BorderStroke(1.2.dp, Color(0xFFE7D3AF)),
                shadowElevation = 3.dp
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFFFFFCF6),
                                    Color(0xFFFAF2E3),
                                    Color(0xFFF3E6CE)
                                )
                            )
                        )
                        .padding(top = 12.dp, bottom = 10.dp)
                ) {
                    // Cabinet Shelf Gallery with Edge Fade Scrims + Floating Arrow Buttons
                    Box(modifier = Modifier.fillMaxWidth()) {
                        LazyRow(
                            state = listState,
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(11.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(earnedAwards, key = { it.typeId }) { rec ->
                                val isPinned = rec.typeId in unifiedState.pinnedTrophyIds
                                TrophyCabinetCard(
                                    record = rec,
                                    isPinned = isPinned,
                                    onClick = { inspectingRecord = rec }
                                )
                            }
                        }

                        // Left Edge Fade + Back Arrow when scrolled right
                        if (canScrollBackward) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .width(34.dp)
                                    .height(176.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xEBFAF2E3), Color.Transparent)
                                        )
                                    )
                            )
                            Surface(
                                onClick = {
                                    val prev = (listState.firstVisibleItemIndex - 1).coerceAtLeast(0)
                                    coroutineScope.launch { listState.animateScrollToItem(prev) }
                                },
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.94f),
                                border = BorderStroke(1.dp, Color(0xFFE2C99A)),
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .padding(start = 4.dp)
                                    .size(30.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronLeft,
                                        contentDescription = "Scroll left",
                                        tint = Secondary10,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        // Right Edge Fade + Forward Arrow when more trophies exist off-screen
                        if (canScrollForward) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(42.dp)
                                    .height(176.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, Color(0xF2FAF2E3))
                                        )
                                    )
                            )
                            Surface(
                                onClick = {
                                    val next = (listState.firstVisibleItemIndex + 1)
                                        .coerceAtMost(earnedAwards.lastIndex)
                                    coroutineScope.launch { listState.animateScrollToItem(next) }
                                },
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.96f),
                                border = BorderStroke(1.2.dp, Color(0xFFD99B1E)),
                                shadowElevation = 5.dp,
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .padding(end = 5.dp)
                                    .size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "More trophies to the right",
                                        tint = Secondary,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Polished Cabinet Shelf Rail & Scroll Progress Indicator
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = if (canPinTrophies) {
                                "Tap any trophy to inspect or pin (${unifiedState.pinnedTrophyIds.size}/${StepHubTrophyRules.MAX_PINNED_TROPHIES})"
                            } else {
                                "Tap any trophy for details • ${earnedAwards.size} awards"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF7B6342),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        if (earnedAwards.size > 2) {
                            Spacer(modifier = Modifier.width(10.dp))
                            // Horizontal shelf progress capsule
                            Box(
                                modifier = Modifier
                                    .width(56.dp)
                                    .height(5.dp)
                                    .clip(FullRoundedShape)
                                    .background(Color(0xFFE3D2B4))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(scrollProgress)
                                        .fillMaxHeight()
                                        .clip(FullRoundedShape)
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color(0xFFB57614), Color(0xFFD99B1E))
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Full 2-Column Cabinet Gallery Dialog ("All" button)
    if (showAllGalleryDialog) {
        Dialog(onDismissRequest = { showAllGalleryDialog = false }) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color(0xFFFFFCF6),
                border = BorderStroke(1.5.dp, Color(0xFFE2C99A)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Trophy Cabinet",
                                fontFamily = OutfitFont,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface
                            )
                            Text(
                                text = "${earnedAwards.size} unique • $totalCount total won",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant
                            )
                        }
                        Surface(
                            onClick = { showAllGalleryDialog = false },
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.dp, OutlineVariant),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = OnSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 420.dp)
                    ) {
                        gridItems(earnedAwards, key = { it.typeId }) { rec ->
                            TrophyCabinetCard(
                                record = rec,
                                isPinned = rec.typeId in unifiedState.pinnedTrophyIds,
                                onClick = {
                                    showAllGalleryDialog = false
                                    inspectingRecord = rec
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }

    // Trophy Detail Inspector Dialog (Works for ALL trophies — including old Road to Final & Club Builder cups!)
    inspectingRecord?.let { rec ->
        val type = rec.type
        if (type != null) {
            val tier = rec.metalTier
            val isPinned = rec.typeId in unifiedState.pinnedTrophyIds
            Dialog(onDismissRequest = { inspectingRecord = null }) {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.5.dp, tier.primaryColor.copy(alpha = 0.70f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = FullRoundedShape,
                                color = tier.badgeBg,
                                border = BorderStroke(1.dp, tier.primaryColor.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "${tier.label} • Won ×${rec.count}",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = tier.badgeFg,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Surface(
                                onClick = { inspectingRecord = null },
                                shape = CircleShape,
                                color = Color(0xFFF5F3F0),
                                modifier = Modifier.size(32.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Close",
                                        tint = OnSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }

                        // Spotlight Pedestal Stage
                        Box(
                            modifier = Modifier
                                .size(134.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            tier.highlightColor.copy(alpha = 0.45f),
                                            tier.badgeBg.copy(alpha = 0.75f),
                                            Color.Transparent
                                        )
                                    )
                                )
                                .border(1.5.dp, tier.primaryColor.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            StepHubTrophyArtwork(
                                type = type,
                                metalTier = tier,
                                modifier = Modifier.size(98.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = type.title,
                                fontFamily = OutfitFont,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = type.sourceLabel,
                                style = MonoSmall,
                                color = Secondary
                            )
                        }

                        Text(
                            text = type.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant,
                            textAlign = TextAlign.Center
                        )

                        // Next tier upgrade hint pill
                        Surface(
                            shape = FullRoundedShape,
                            color = Color(0xFFF8F5EF),
                            border = BorderStroke(1.dp, Color(0xFFE7DEC9))
                        ) {
                            Text(
                                text = StepHubTrophyRules.nextTierRequirementText(type, rec.count),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF6B532F),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }

                        if (rec.yearsWon.isNotEmpty()) {
                            Text(
                                text = "Years Won: ${rec.yearsWon.joinToString(" • ")}",
                                style = MonoSmall,
                                fontWeight = FontWeight.Bold,
                                color = Secondary
                            )
                        }

                        if (canPinTrophies) {
                            Button(
                                onClick = {
                                    onTogglePinTrophy(rec.typeId)
                                    inspectingRecord = null
                                },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isPinned) Secondary95 else Primary,
                                    contentColor = if (isPinned) Secondary10 else Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.PushPin, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isPinned) {
                                        "Pinned to Front • Tap to Unpin"
                                    } else {
                                        "Pin to Front (${unifiedState.pinnedTrophyIds.size}/${StepHubTrophyRules.MAX_PINNED_TROPHIES})"
                                    },
                                    fontWeight = FontWeight.Bold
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
private fun TrophyCabinetCard(
    record: EarnedTrophyRecord,
    isPinned: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val type = record.type ?: return
    val tier = record.metalTier
    val isBallonDor = type == StepHubTrophyType.BALLON_DOR

    Box(
        modifier = modifier
            .width(142.dp)
            .shadow(
                elevation = if (isBallonDor || isPinned) 6.dp else 3.dp,
                shape = RoundedCornerShape(20.dp),
                ambientColor = tier.primaryColor.copy(alpha = 0.35f)
            )
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.verticalGradient(
                    colors = if (isBallonDor) {
                        listOf(Color(0xFF211605), Color(0xFF4A3107), Color(0xFF221504))
                    } else {
                        listOf(Color.White, Color(0xFFFFFEFB), tier.badgeBg)
                    }
                )
            )
            .border(
                width = if (isPinned || isBallonDor) 1.7.dp else 1.dp,
                color = if (isPinned) Color(0xFFD99B1E) else tier.primaryColor.copy(alpha = 0.65f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable(onClick = onClick)
            .padding(11.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            // Top bar: Metal Tier + Pin icon + Win Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = FullRoundedShape,
                    color = tier.badgeBg,
                    border = BorderStroke(0.8.dp, tier.primaryColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = tier.label,
                        style = MonoSmall.copy(fontSize = 9.5.sp),
                        fontWeight = FontWeight.ExtraBold,
                        color = tier.badgeFg,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isPinned) {
                        Box(
                            modifier = Modifier
                                .size(19.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF4CA64)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Pinned",
                                tint = Color(0xFF3E2200),
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                    Surface(
                        shape = FullRoundedShape,
                        color = if (isBallonDor) Color(0xFFF4CA64) else Primary
                    ) {
                        Text(
                            text = "×${record.count}",
                            style = MonoSmall.copy(fontSize = 9.5.sp),
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isBallonDor) Color(0xFF2A1B04) else Color.White,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Sculpted Trophy Artwork on subtle spotlight halo
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                tier.highlightColor.copy(alpha = if (isBallonDor) 0.28f else 0.42f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                StepHubTrophyArtwork(
                    type = type,
                    metalTier = tier,
                    modifier = Modifier.size(62.dp)
                )
            }

            // Engraved Nameplate
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = type.shortTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isBallonDor) Color(0xFFFFF3C4) else OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = if (record.yearsWon.isNotEmpty()) {
                        record.yearsWon.joinToString(", ")
                    } else {
                        type.sourceLabel
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isBallonDor) Color(0xFFF4CA64) else OnSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
