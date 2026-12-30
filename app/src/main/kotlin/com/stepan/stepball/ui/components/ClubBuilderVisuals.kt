package com.stepan.stepball.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Stadium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.model.ClubColorPalette
import com.stepan.stepball.model.ClubKitPattern
import com.stepan.stepball.model.CrestEmblem
import com.stepan.stepball.model.CrestPattern
import com.stepan.stepball.model.CrestShape
import com.stepan.stepball.model.MyClubState
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.DisplayLgMobile
import com.stepan.stepball.ui.theme.OnPrimaryContainer
import com.stepan.stepball.ui.theme.SplineSansMonoFont
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Live animated vector Stadium showcase that visually evolves across all 5 tiers:
 * 0: Dusty Sunday-League Pitch
 * 1: Wooden Grandstand
 * 2: Floodlit Town Ground (animated glowing searchlights)
 * 3: 45k European Bowl (club-colored double-tier stands + LED boards)
 * 4: 90,000-Seat Iconic Arena (monumental steel roof arch + twinkling camera flashes + golden beams)
 */
@Composable
fun LiveStadiumVisualCanvas(
    clubState: MyClubState,
    upgradeScale: Float = 1f,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "stadium_live_anim")
    val beamSway by infiniteTransition.animateFloat(
        initialValue = -10f,
        targetValue = 10f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floodlight_sway"
    )
    val flashPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "crowd_flash_phase"
    )
    val ledPulse by infiniteTransition.animateFloat(
        initialValue = 0.65f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "led_board_pulse"
    )

    val level = clubState.stadiumLevel
    val primary = clubState.palette.primaryColor
    val secondary = clubState.palette.secondaryColor
    val accent = clubState.palette.accentColor

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(215.dp)
            .graphicsLayer {
                scaleX = upgradeScale
                scaleY = upgradeScale
            }
    ) {
        val w = size.width
        val h = size.height

        // 1. Dynamic Sky Backdrop (evolves from afternoon park -> golden dusk -> Champions night)
        val skyColors = when (level) {
            0 -> listOf(Color(0xFF87CEEB), Color(0xFFD6EEF8), Color(0xFFF3E7D3))
            1 -> listOf(Color(0xFF5CA4E6), Color(0xFFA8D5F7), Color(0xFFE7F2E4))
            2 -> listOf(Color(0xFF1D2B4E), Color(0xFF3E4E7C), Color(0xFFD98B5F))
            3 -> listOf(Color(0xFF10182F), Color(0xFF212E57), Color(0xFF47253B))
            else -> listOf(Color(0xFF0A0D1F), Color(0xFF2A091B), Color(0xFF123624))
        }
        drawRect(
            brush = Brush.verticalGradient(
                colors = skyColors,
                startY = 0f,
                endY = h * 0.62f
            )
        )

        // Subtle stars in night tiers (Tier 2+)
        if (level >= 2) {
            val starCoords = listOf(
                0.10f to 0.12f, 0.22f to 0.08f, 0.35f to 0.16f, 0.52f to 0.07f,
                0.68f to 0.14f, 0.81f to 0.09f, 0.91f to 0.18f, 0.44f to 0.20f
            )
            starCoords.forEachIndexed { i, (sx, sy) ->
                val twinkle = 0.35f + 0.55f * ((sin((flashPhase * 2f * PI + i).toDouble()).toFloat() + 1f) * 0.5f)
                drawCircle(
                    color = Color.White.copy(alpha = twinkle),
                    radius = if (i % 2 == 0) 1.7.dp.toPx() else 1.2.dp.toPx(),
                    center = Offset(w * sx, h * sy)
                )
            }
        }

        // 2. Tier-Specific Stadium Architecture
        when (level) {
            0 -> drawSundayLeagueBackdrop(w, h)
            1 -> drawWoodenGrandstand(w, h, primary, secondary)
            2 -> drawFloodlitGround(w, h, primary, secondary, beamSway)
            3 -> drawEuropeanBowl(w, h, primary, secondary, accent, beamSway, ledPulse, flashPhase)
            else -> drawIconic90kArena(w, h, primary, secondary, accent, beamSway, ledPulse, flashPhase)
        }

        // 3. The Pitch (evolves from patchy dusty turf -> manicured striped emerald carpet)
        val pitchTop = h * 0.56f
        val pitchHeight = h - pitchTop
        if (level == 0) {
            drawRect(
                color = Color(0xFF6B8E4E),
                topLeft = Offset(0f, pitchTop),
                size = Size(w, pitchHeight)
            )
            // Dusty mud patches in the goalmouths and center
            drawOval(
                color = Color(0xFFA88C64).copy(alpha = 0.72f),
                topLeft = Offset(w * 0.42f, pitchTop + pitchHeight * 0.36f),
                size = Size(w * 0.16f, pitchHeight * 0.24f)
            )
            drawOval(
                color = Color(0xFF9C815B).copy(alpha = 0.65f),
                topLeft = Offset(w * 0.08f, pitchTop + pitchHeight * 0.25f),
                size = Size(w * 0.14f, pitchHeight * 0.35f)
            )
            drawOval(
                color = Color(0xFF9C815B).copy(alpha = 0.65f),
                topLeft = Offset(w * 0.78f, pitchTop + pitchHeight * 0.25f),
                size = Size(w * 0.14f, pitchHeight * 0.35f)
            )
        } else {
            // Manicured mowing stripes
            val stripeCount = if (level >= 3) 10 else 6
            val stripeW = w / stripeCount
            for (i in 0 until stripeCount) {
                val grassColor = if (i % 2 == 0) {
                    if (level >= 3) Color(0xFF1A8744) else Color(0xFF28964F)
                } else {
                    if (level >= 3) Color(0xFF157338) else Color(0xFF228243)
                }
                drawRect(
                    color = grassColor,
                    topLeft = Offset(i * stripeW, pitchTop),
                    size = Size(stripeW + 1f, pitchHeight)
                )
            }
        }

        // Pitch chalk markings (perspective trapezoid)
        val lineColor = Color.White.copy(alpha = if (level == 0) 0.55f else 0.85f)
        val lineStroke = Stroke(width = 1.6.dp.toPx())
        val insetTop = w * 0.09f
        val insetBottom = w * 0.03f
        val pitchPath = Path().apply {
            moveTo(insetTop, pitchTop + 6.dp.toPx())
            lineTo(w - insetTop, pitchTop + 6.dp.toPx())
            lineTo(w - insetBottom, h - 8.dp.toPx())
            lineTo(insetBottom, h - 8.dp.toPx())
            close()
        }
        drawPath(pitchPath, color = lineColor, style = lineStroke)

        // Halfway line & center circle
        drawLine(
            color = lineColor,
            start = Offset(w * 0.5f, pitchTop + 6.dp.toPx()),
            end = Offset(w * 0.5f, h - 8.dp.toPx()),
            strokeWidth = 1.5.dp.toPx()
        )
        drawOval(
            color = lineColor,
            topLeft = Offset(w * 0.42f, pitchTop + pitchHeight * 0.28f),
            size = Size(w * 0.16f, pitchHeight * 0.40f),
            style = lineStroke
        )
        drawCircle(
            color = if (level >= 4) Color(0xFFF4CA64) else lineColor,
            radius = 3.dp.toPx(),
            center = Offset(w * 0.5f, pitchTop + pitchHeight * 0.48f)
        )

        // Left & right penalty boxes
        drawRect(
            color = lineColor,
            topLeft = Offset(insetBottom + 6.dp.toPx(), pitchTop + pitchHeight * 0.24f),
            size = Size(w * 0.10f, pitchHeight * 0.46f),
            style = lineStroke
        )
        drawRect(
            color = lineColor,
            topLeft = Offset(w - insetBottom - 6.dp.toPx() - w * 0.10f, pitchTop + pitchHeight * 0.24f),
            size = Size(w * 0.10f, pitchHeight * 0.46f),
            style = lineStroke
        )

        // Corner flags (Tier 1+)
        if (level >= 1) {
            listOf(insetTop to (pitchTop + 6.dp.toPx()), (w - insetTop) to (pitchTop + 6.dp.toPx())).forEach { (fx, fy) ->
                drawLine(
                    color = Color.White,
                    start = Offset(fx, fy),
                    end = Offset(fx, fy - 10.dp.toPx()),
                    strokeWidth = 1.5.dp.toPx()
                )
                val flagPath = Path().apply {
                    moveTo(fx, fy - 10.dp.toPx())
                    lineTo(fx + 7.dp.toPx(), fy - 8.dp.toPx())
                    lineTo(fx, fy - 5.dp.toPx())
                    close()
                }
                drawPath(flagPath, color = primary)
            }
        }
    }
}

private fun DrawScope.drawSundayLeagueBackdrop(w: Float, h: Float) {
    // Soft clouds
    drawCircle(Color.White.copy(alpha = 0.7f), radius = 16.dp.toPx(), center = Offset(w * 0.20f, h * 0.18f))
    drawCircle(Color.White.copy(alpha = 0.7f), radius = 20.dp.toPx(), center = Offset(w * 0.25f, h * 0.16f))
    drawCircle(Color.White.copy(alpha = 0.65f), radius = 15.dp.toPx(), center = Offset(w * 0.78f, h * 0.20f))

    // Park trees & bush silhouettes behind pitch
    val treePositions = listOf(0.08f, 0.16f, 0.30f, 0.70f, 0.84f, 0.93f)
    treePositions.forEachIndexed { idx, xFrac ->
        val tx = w * xFrac
        val baseY = h * 0.56f
        val trunkH = if (idx % 2 == 0) 20.dp.toPx() else 14.dp.toPx()
        drawRect(
            color = Color(0xFF6D4C41),
            topLeft = Offset(tx - 3.dp.toPx(), baseY - trunkH),
            size = Size(6.dp.toPx(), trunkH)
        )
        drawCircle(
            color = if (idx % 2 == 0) Color(0xFF2E6B38) else Color(0xFF3E8248),
            radius = if (idx % 2 == 0) 16.dp.toPx() else 12.dp.toPx(),
            center = Offset(tx, baseY - trunkH - 6.dp.toPx())
        )
    }

    // Chain-link park fence + two wooden dugouts
    drawLine(
        color = Color(0xFF64748B).copy(alpha = 0.65f),
        start = Offset(0f, h * 0.53f),
        end = Offset(w, h * 0.53f),
        strokeWidth = 1.5.dp.toPx()
    )
    // Simple wooden dugout shelter
    drawRoundRect(
        color = Color(0xFF8D6E63),
        topLeft = Offset(w * 0.42f, h * 0.46f),
        size = Size(w * 0.16f, h * 0.10f),
        cornerRadius = CornerRadius(4.dp.toPx())
    )
}

private fun DrawScope.drawWoodenGrandstand(w: Float, h: Float, primary: Color, secondary: Color) {
    // Soft clouds
    drawCircle(Color.White.copy(alpha = 0.75f), radius = 18.dp.toPx(), center = Offset(w * 0.18f, h * 0.15f))
    drawCircle(Color.White.copy(alpha = 0.7f), radius = 16.dp.toPx(), center = Offset(w * 0.80f, h * 0.18f))

    // Main timber grandstand centered behind pitch
    val standLeft = w * 0.14f
    val standWidth = w * 0.72f
    val standTop = h * 0.30f
    val standBottom = h * 0.56f

    // Slanted roof
    val roofPath = Path().apply {
        moveTo(standLeft - 8.dp.toPx(), standTop + 6.dp.toPx())
        lineTo(standLeft + 6.dp.toPx(), standTop - 8.dp.toPx())
        lineTo(standLeft + standWidth - 6.dp.toPx(), standTop - 8.dp.toPx())
        lineTo(standLeft + standWidth + 8.dp.toPx(), standTop + 6.dp.toPx())
        close()
    }
    drawPath(roofPath, color = primary)

    // Timber terrace body
    drawRect(
        color = Color(0xFF5D4037),
        topLeft = Offset(standLeft, standTop + 6.dp.toPx()),
        size = Size(standWidth, standBottom - standTop - 6.dp.toPx())
    )

    // Wooden seating rows + supporters dots
    val rows = 4
    for (r in 0 until rows) {
        val ry = standTop + 14.dp.toPx() + r * 9.dp.toPx()
        drawLine(
            color = Color(0xFF8D6E63),
            start = Offset(standLeft + 6.dp.toPx(), ry),
            end = Offset(standLeft + standWidth - 6.dp.toPx(), ry),
            strokeWidth = 3.dp.toPx()
        )
    }

    // Club-colored front fascia banner
    drawRect(
        color = primary,
        topLeft = Offset(standLeft, standBottom - 7.dp.toPx()),
        size = Size(standWidth, 7.dp.toPx())
    )
    drawRect(
        color = secondary,
        topLeft = Offset(w * 0.42f, standBottom - 6.dp.toPx()),
        size = Size(w * 0.16f, 5.dp.toPx())
    )
}

private fun DrawScope.drawFloodlitGround(
    w: Float,
    h: Float,
    primary: Color,
    secondary: Color,
    beamSway: Float
) {
    // 4 steel floodlight pylons + animated searchlight cones
    val pylonXs = listOf(w * 0.10f, w * 0.27f, w * 0.73f, w * 0.90f)
    pylonXs.forEachIndexed { idx, px ->
        val topY = h * 0.12f
        val baseY = h * 0.56f

        // Light cone beam
        val tilt = if (idx < 2) (18f + beamSway * 0.4f) else (-18f - beamSway * 0.4f)
        rotate(degrees = tilt, pivot = Offset(px, topY)) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFFF8DC).copy(alpha = 0.34f),
                        Color(0xFFFFE082).copy(alpha = 0.08f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(px - 14.dp.toPx(), topY),
                size = Size(28.dp.toPx(), h * 0.65f)
            )
        }

        // Steel mast
        drawLine(
            color = Color(0xFFCBD5E1),
            start = Offset(px, topY),
            end = Offset(px, baseY),
            strokeWidth = 2.5.dp.toPx()
        )
        // Lamp head
        drawRoundRect(
            color = Color(0xFFFFFBEB),
            topLeft = Offset(px - 8.dp.toPx(), topY - 4.dp.toPx()),
            size = Size(16.dp.toPx(), 7.dp.toPx()),
            cornerRadius = CornerRadius(2.dp.toPx())
        )
    }

    // Twin covered stands
    drawRoundRect(
        color = Color(0xFF1E293B),
        topLeft = Offset(w * 0.12f, h * 0.32f),
        size = Size(w * 0.76f, h * 0.24f),
        cornerRadius = CornerRadius(8.dp.toPx())
    )
    // Club canopy roof
    drawRoundRect(
        color = primary,
        topLeft = Offset(w * 0.10f, h * 0.29f),
        size = Size(w * 0.80f, 8.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx())
    )
    // Crowd dots in club colors
    for (row in 0..3) {
        val cy = h * 0.36f + row * 9.dp.toPx()
        for (col in 0..18) {
            val cx = w * 0.15f + col * (w * 0.70f / 18f)
            drawCircle(
                color = if ((row + col) % 3 == 0) primary else if ((row + col) % 2 == 0) secondary else Color(0xFF94A3B8),
                radius = 2.dp.toPx(),
                center = Offset(cx, cy)
            )
        }
    }
}

private fun DrawScope.drawEuropeanBowl(
    w: Float,
    h: Float,
    primary: Color,
    secondary: Color,
    accent: Color,
    beamSway: Float,
    ledPulse: Float,
    flashPhase: Float
) {
    // Sweeping stadium roof floodlights
    listOf(w * 0.16f to 16f, w * 0.84f to -16f).forEach { (lx, baseAngle) ->
        rotate(degrees = baseAngle + beamSway * 0.5f, pivot = Offset(lx, h * 0.16f)) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.24f),
                        accent.copy(alpha = 0.06f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(lx - 26.dp.toPx(), h * 0.16f),
                size = Size(52.dp.toPx(), h * 0.70f)
            )
        }
    }

    // Wrap-around curved outer bowl shell
    val bowlPath = Path().apply {
        moveTo(w * 0.04f, h * 0.56f)
        lineTo(w * 0.08f, h * 0.22f)
        quadraticTo(w * 0.50f, h * 0.12f, w * 0.92f, h * 0.22f)
        lineTo(w * 0.96f, h * 0.56f)
        close()
    }
    drawPath(bowlPath, color = Color(0xFF182034))

    // Curved roof rim in club primary + accent trim
    val roofArc = Path().apply {
        moveTo(w * 0.06f, h * 0.23f)
        quadraticTo(w * 0.50f, h * 0.11f, w * 0.94f, h * 0.23f)
    }
    drawPath(roofArc, color = primary, style = Stroke(width = 7.dp.toPx(), cap = StrokeCap.Round))
    drawPath(roofArc, color = accent.copy(alpha = 0.85f), style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round))

    // Double-tier packed crowd + camera flashes
    for (tier in 0..4) {
        val cy = h * 0.28f + tier * 10.dp.toPx()
        for (col in 0..24) {
            val cx = w * 0.10f + col * (w * 0.80f / 24f)
            val isFlash = ((tier * 7 + col * 13) % 19) == ((flashPhase * 19f).toInt() % 19)
            drawCircle(
                color = when {
                    isFlash -> Color.White
                    (tier + col) % 3 == 0 -> primary
                    (tier + col) % 2 == 0 -> secondary.copy(alpha = 0.85f)
                    else -> accent.copy(alpha = 0.7f)
                },
                radius = if (isFlash) 3.dp.toPx() else 1.8.dp.toPx(),
                center = Offset(cx, cy)
            )
        }
    }

    // Glowing LED Perimeter Advertising Ribbon
    drawRect(
        brush = Brush.horizontalGradient(
            colors = listOf(
                primary.copy(alpha = ledPulse),
                accent.copy(alpha = ledPulse),
                primary.copy(alpha = ledPulse)
            )
        ),
        topLeft = Offset(w * 0.06f, h * 0.525f),
        size = Size(w * 0.88f, 5.dp.toPx())
    )
}

private fun DrawScope.drawIconic90kArena(
    w: Float,
    h: Float,
    primary: Color,
    secondary: Color,
    accent: Color,
    beamSway: Float,
    ledPulse: Float,
    flashPhase: Float
) {
    // Monumental Wembley-style steel roof arch glowing over the entire arena!
    val archPath = Path().apply {
        moveTo(w * 0.12f, h * 0.26f)
        quadraticTo(w * 0.50f, -h * 0.04f, w * 0.88f, h * 0.26f)
    }
    // Arch ambient golden glow
    drawPath(
        path = archPath,
        color = Color(0xFFF4CA64).copy(alpha = 0.32f * ledPulse),
        style = Stroke(width = 10.dp.toPx(), cap = StrokeCap.Round)
    )
    drawPath(
        path = archPath,
        brush = Brush.horizontalGradient(
            colors = listOf(Color(0xFFE2E8F0), Color(0xFFFCE39D), Color(0xFFE2E8F0))
        ),
        style = Stroke(width = 3.5.dp.toPx(), cap = StrokeCap.Round)
    )

    // Triple sweeping Champions-night golden & white spotlights
    listOf(w * 0.14f to 20f, w * 0.50f to 0f, w * 0.86f to -20f).forEach { (lx, baseAngle) ->
        rotate(degrees = baseAngle + beamSway * 0.65f, pivot = Offset(lx, h * 0.12f)) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFFCE39D).copy(alpha = 0.26f),
                        Color(0xFFF4CA64).copy(alpha = 0.07f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(lx - 24.dp.toPx(), h * 0.12f),
                size = Size(48.dp.toPx(), h * 0.78f)
            )
        }
    }

    // Colossal 3-tier bowl
    drawEuropeanBowl(w, h, primary, secondary, Color(0xFFF4CA64), beamSway, ledPulse, flashPhase)

    // Giant golden VIP scoreboard arch header
    drawRoundRect(
        color = Color(0xFF0F172A),
        topLeft = Offset(w * 0.38f, h * 0.17f),
        size = Size(w * 0.24f, 13.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx())
    )
    drawRoundRect(
        color = Color(0xFFF4CA64),
        topLeft = Offset(w * 0.38f, h * 0.17f),
        size = Size(w * 0.24f, 13.dp.toPx()),
        cornerRadius = CornerRadius(4.dp.toPx()),
        style = Stroke(width = 1.2.dp.toPx())
    )
}

/**
 * Custom vector Club Crest rendered dynamically from the player's chosen shape, pattern, emblem, and palette.
 */
@Composable
fun CustomClubCrestCanvas(
    shape: CrestShape,
    pattern: CrestPattern,
    emblem: CrestEmblem,
    palette: ClubColorPalette,
    size: Dp = 76.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height

        val outlinePath = when (shape) {
            CrestShape.CLASSIC_SHIELD -> Path().apply {
                moveTo(w * 0.14f, h * 0.10f)
                lineTo(w * 0.86f, h * 0.10f)
                lineTo(w * 0.86f, h * 0.54f)
                cubicTo(w * 0.86f, h * 0.78f, w * 0.68f, h * 0.90f, w * 0.50f, h * 0.95f)
                cubicTo(w * 0.32f, h * 0.90f, w * 0.14f, h * 0.78f, w * 0.14f, h * 0.54f)
                close()
            }
            CrestShape.HEXAGON -> Path().apply {
                moveTo(w * 0.50f, h * 0.05f)
                lineTo(w * 0.90f, h * 0.24f)
                lineTo(w * 0.90f, h * 0.60f)
                cubicTo(w * 0.90f, h * 0.79f, w * 0.72f, h * 0.90f, w * 0.50f, h * 0.95f)
                cubicTo(w * 0.28f, h * 0.90f, w * 0.10f, h * 0.79f, w * 0.10f, h * 0.60f)
                lineTo(w * 0.10f, h * 0.24f)
                close()
            }
            CrestShape.LAUREL_CIRCLE -> Path().apply {
                addOval(Rect(w * 0.10f, h * 0.10f, w * 0.90f, h * 0.90f))
            }
            CrestShape.ROYAL_DIAMOND -> Path().apply {
                moveTo(w * 0.50f, h * 0.04f)
                lineTo(w * 0.92f, h * 0.44f)
                lineTo(w * 0.50f, h * 0.96f)
                lineTo(w * 0.08f, h * 0.44f)
                close()
            }
        }

        // Clipped crest fill & pattern
        clipPath(outlinePath) {
            drawRect(color = palette.primaryColor)
            when (pattern) {
                CrestPattern.SOLID -> Unit
                CrestPattern.VERTICAL_STRIPES -> {
                    for (i in 0..4 step 2) {
                        drawRect(
                            color = palette.secondaryColor.copy(alpha = 0.92f),
                            topLeft = Offset(w * (0.10f + i * 0.17f), 0f),
                            size = Size(w * 0.12f, h)
                        )
                    }
                }
                CrestPattern.DIAGONAL_SASH -> {
                    val sash = Path().apply {
                        moveTo(0f, h * 0.20f)
                        lineTo(w * 0.25f, 0f)
                        lineTo(w, h * 0.78f)
                        lineTo(w * 0.75f, h)
                        close()
                    }
                    drawPath(sash, color = palette.secondaryColor.copy(alpha = 0.92f))
                }
                CrestPattern.SPLIT_HALVES -> {
                    drawRect(
                        color = palette.secondaryColor.copy(alpha = 0.92f),
                        topLeft = Offset(w * 0.50f, 0f),
                        size = Size(w * 0.50f, h)
                    )
                }
                CrestPattern.CHEVRON -> {
                    val chevron = Path().apply {
                        moveTo(0f, h * 0.36f)
                        lineTo(w * 0.50f, h * 0.62f)
                        lineTo(w, h * 0.36f)
                        lineTo(w, h * 0.54f)
                        lineTo(w * 0.50f, h * 0.80f)
                        lineTo(0f, h * 0.54f)
                        close()
                    }
                    drawPath(chevron, color = palette.secondaryColor.copy(alpha = 0.92f))
                }
            }

            // Subtle glossy top highlight
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.22f), Color.Transparent),
                    startY = 0f,
                    endY = h * 0.45f
                )
            )
        }

        // Border frame
        drawPath(
            path = outlinePath,
            color = palette.accentColor,
            style = Stroke(width = (size.toPx() * 0.045f).coerceAtLeast(2.dp.toPx()))
        )

        // Center emblem inside a crisp medallion
        val medallionRadius = w * 0.20f
        drawCircle(
            color = Color(0xFFFFF8F6).copy(alpha = 0.95f),
            radius = medallionRadius,
            center = Offset(w * 0.50f, h * 0.48f)
        )
        drawCircle(
            color = palette.primaryColor,
            radius = medallionRadius,
            center = Offset(w * 0.50f, h * 0.48f),
            style = Stroke(width = 1.5.dp.toPx())
        )

        val cx = w * 0.50f
        val cy = h * 0.48f
        val r = medallionRadius * 0.68f
        when (emblem) {
            CrestEmblem.BALL -> {
                val pent = Path().apply {
                    for (i in 0 until 5) {
                        val angle = -PI / 2.0 + i * (2.0 * PI / 5.0)
                        val px = cx + (r * cos(angle)).toFloat()
                        val py = cy + (r * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(pent, color = palette.primaryColor)
            }
            CrestEmblem.STAR -> {
                val star = Path().apply {
                    for (i in 0 until 10) {
                        val rad = if (i % 2 == 0) r * 1.05f else r * 0.45f
                        val angle = -PI / 2.0 + i * (PI / 5.0)
                        val px = cx + (rad * cos(angle)).toFloat()
                        val py = cy + (rad * sin(angle)).toFloat()
                        if (i == 0) moveTo(px, py) else lineTo(px, py)
                    }
                    close()
                }
                drawPath(star, color = Color(0xFFD97706))
            }
            CrestEmblem.CROWN -> {
                val crown = Path().apply {
                    moveTo(cx - r, cy + r * 0.55f)
                    lineTo(cx - r * 0.85f, cy - r * 0.45f)
                    lineTo(cx - r * 0.30f, cy + r * 0.05f)
                    lineTo(cx, cy - r * 0.72f)
                    lineTo(cx + r * 0.30f, cy + r * 0.05f)
                    lineTo(cx + r * 0.85f, cy - r * 0.45f)
                    lineTo(cx + r, cy + r * 0.55f)
                    close()
                }
                drawPath(crown, color = Color(0xFFC68A1E))
            }
            CrestEmblem.BOLT -> {
                val bolt = Path().apply {
                    moveTo(cx + r * 0.15f, cy - r)
                    lineTo(cx - r * 0.60f, cy + r * 0.10f)
                    lineTo(cx - r * 0.05f, cy + r * 0.10f)
                    lineTo(cx - r * 0.25f, cy + r)
                    lineTo(cx + r * 0.60f, cy - r * 0.15f)
                    lineTo(cx + r * 0.05f, cy - r * 0.15f)
                    close()
                }
                drawPath(bolt, color = palette.primaryColor)
            }
            CrestEmblem.TROPHY -> {
                // Simplified golden cup silhouette
                val cup = Path().apply {
                    moveTo(cx - r * 0.72f, cy - r * 0.68f)
                    lineTo(cx + r * 0.72f, cy - r * 0.68f)
                    lineTo(cx + r * 0.45f, cy + r * 0.15f)
                    lineTo(cx - r * 0.45f, cy + r * 0.15f)
                    close()
                }
                drawPath(cup, color = Color(0xFFC68A1E))
                drawRect(
                    color = Color(0xFFC68A1E),
                    topLeft = Offset(cx - r * 0.18f, cy + r * 0.15f),
                    size = Size(r * 0.36f, r * 0.45f)
                )
                drawRect(
                    color = Color(0xFF92400E),
                    topLeft = Offset(cx - r * 0.52f, cy + r * 0.58f),
                    size = Size(r * 1.04f, r * 0.26f)
                )
            }
        }
    }
}

/**
 * Custom Matchday Home Kit Jersey Preview with club colors, pattern, miniature crest & squad number.
 */
@Composable
fun CustomClubJerseyCanvas(
    clubState: MyClubState,
    size: Dp = 156.dp,
    modifier: Modifier = Modifier
) {
    val palette = clubState.palette
    val kitPattern = clubState.kitPattern
    val numberColor = if (palette.primaryColor.luminance() > 0.45f) Color(0xFF1F1B1A) else Color.White

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            val jerseyPath = Path().apply {
                moveTo(w * 0.33f, h * 0.10f)
                quadraticTo(w * 0.50f, h * 0.20f, w * 0.67f, h * 0.10f)
                lineTo(w * 0.92f, h * 0.24f)
                lineTo(w * 0.82f, h * 0.46f)
                lineTo(w * 0.72f, h * 0.40f)
                lineTo(w * 0.72f, h * 0.92f)
                lineTo(w * 0.28f, h * 0.92f)
                lineTo(w * 0.28f, h * 0.40f)
                lineTo(w * 0.18f, h * 0.46f)
                lineTo(w * 0.08f, h * 0.24f)
                close()
            }

            clipPath(jerseyPath) {
                drawRect(color = palette.primaryColor)

                when (kitPattern) {
                    ClubKitPattern.PLAIN -> Unit
                    ClubKitPattern.VERTICAL_STRIPES -> {
                        for (i in 0..5 step 2) {
                            drawRect(
                                color = palette.secondaryColor.copy(alpha = 0.92f),
                                topLeft = Offset(w * (0.20f + i * 0.11f), 0f),
                                size = Size(w * 0.08f, h)
                            )
                        }
                    }
                    ClubKitPattern.HORIZONTAL_HOOPS -> {
                        for (i in 0..5 step 2) {
                            drawRect(
                                color = palette.secondaryColor.copy(alpha = 0.92f),
                                topLeft = Offset(0f, h * (0.18f + i * 0.13f)),
                                size = Size(w, h * 0.09f)
                            )
                        }
                    }
                    ClubKitPattern.DIAGONAL_SASH -> {
                        val sash = Path().apply {
                            moveTo(w * 0.22f, h * 0.08f)
                            lineTo(w * 0.36f, h * 0.08f)
                            lineTo(w * 0.78f, h * 0.94f)
                            lineTo(w * 0.62f, h * 0.94f)
                            close()
                        }
                        drawPath(sash, color = palette.secondaryColor.copy(alpha = 0.92f))
                    }
                    ClubKitPattern.HALF_AND_HALF -> {
                        drawRect(
                            color = palette.secondaryColor.copy(alpha = 0.92f),
                            topLeft = Offset(w * 0.50f, 0f),
                            size = Size(w * 0.50f, h)
                        )
                    }
                    ClubKitPattern.VIP_GOLD_TRIM -> {
                        // Subtle golden geometric chevron + gold shoulder stripes
                        val gold = Color(0xFFF4CA64)
                        val chevron = Path().apply {
                            moveTo(w * 0.25f, h * 0.28f)
                            lineTo(w * 0.50f, h * 0.42f)
                            lineTo(w * 0.75f, h * 0.28f)
                            lineTo(w * 0.75f, h * 0.34f)
                            lineTo(w * 0.50f, h * 0.48f)
                            lineTo(w * 0.25f, h * 0.34f)
                            close()
                        }
                        drawPath(chevron, color = gold.copy(alpha = 0.85f))
                        drawRect(
                            color = gold,
                            topLeft = Offset(0f, h * 0.87f),
                            size = Size(w, h * 0.06f)
                        )
                    }
                }
            }

            // Jersey outline & collar trim
            val trimColor = if (kitPattern == ClubKitPattern.VIP_GOLD_TRIM) {
                Color(0xFFF4CA64)
            } else {
                palette.accentColor
            }
            drawPath(
                path = jerseyPath,
                color = trimColor,
                style = Stroke(width = 2.5.dp.toPx())
            )
            // Collar arc
            val collar = Path().apply {
                moveTo(w * 0.33f, h * 0.10f)
                quadraticTo(w * 0.50f, h * 0.21f, w * 0.67f, h * 0.10f)
            }
            drawPath(collar, color = trimColor, style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round))
        }

        // Miniature Club Crest stitched on the left chest
        CustomClubCrestCanvas(
            shape = clubState.crestShape,
            pattern = clubState.crestPattern,
            emblem = clubState.crestEmblem,
            palette = clubState.palette,
            size = size * 0.17f,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .graphicsLayer {
                    translationX = -(size.toPx() * 0.31f)
                    translationY = size.toPx() * 0.25f
                }
        )

        // Squad Number centered on jersey
        Text(
            text = "${clubState.kitNumber}",
            fontFamily = SplineSansMonoFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = (size.value * 0.25f).sp,
            color = if (kitPattern == ClubKitPattern.HALF_AND_HALF) Color(0xFFF4CA64) else numberColor,
            modifier = Modifier.graphicsLayer {
                translationY = size.toPx() * 0.14f
            }
        )
    }
}

/**
 * Clean public-profile Identity Club showcase card.
 * Displays ONLY the customized club-colored card backdrop, the club name, the stadium name,
 * the custom badge (crest), and the custom home kit (jersey) so players stand out on profiles.
 */
@Composable
fun ClubIdentityProfileCard(
    clubState: MyClubState,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(24.dp)
    val baseColor = clubState.palette.primaryColor
    val midColor = lerp(baseColor, Color(0xFF141112), 0.28f)
    val goldAccent = Color(0xFFF4CA64)
    val gradientColors = listOf(baseColor, midColor, Color(0xFFC68A1E))

    val infinite = rememberInfiniteTransition(label = "club_identity_card_shimmer")
    val shimmerSweep by infinite.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "club_identity_shimmer_sweep"
    )

    val interactiveModifier = if (onClick != null) {
        Modifier.clickable(onClick = onClick)
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = cardShape,
                ambientColor = baseColor,
                spotColor = goldAccent
            )
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = gradientColors,
                    start = Offset.Zero,
                    end = Offset(1000f, 700f)
                )
            )
            .border(
                width = 1.2.dp,
                color = goldAccent.copy(alpha = 0.55f),
                shape = cardShape
            )
            .then(interactiveModifier)
    ) {
        // Diagonal stadium light rays + gentle metallic sheen matching the customized club card
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            val sweepX = w * shimmerSweep
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.White.copy(alpha = 0.13f),
                        goldAccent.copy(alpha = 0.15f),
                        Color.Transparent
                    ),
                    start = Offset(sweepX - w * 0.32f, 0f),
                    end = Offset(sweepX + w * 0.22f, h)
                )
            )

            rotate(degrees = 28f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                val stripeWidth = 22.dp.toPx()
                val gapWidth = 34.dp.toPx()
                val step = stripeWidth + gapWidth
                var x = -w
                while (x < w * 2f) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.055f),
                        topLeft = Offset(x, -h),
                        size = Size(stripeWidth, h * 3f)
                    )
                    x += step
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.GutterXl, vertical = AppSpacing.GutterLg),
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = clubState.clubName,
                    style = DisplayLgMobile,
                    color = Color.White,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Stadium,
                        contentDescription = null,
                        tint = goldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = clubState.stadiumName,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = OnPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Black.copy(alpha = 0.24f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CustomClubCrestCanvas(
                        shape = clubState.crestShape,
                        pattern = clubState.crestPattern,
                        emblem = clubState.crestEmblem,
                        palette = clubState.palette,
                        size = 46.dp
                    )
                    CustomClubJerseyCanvas(
                        clubState = clubState,
                        size = 48.dp
                    )
                }
            }
        }
    }
}
