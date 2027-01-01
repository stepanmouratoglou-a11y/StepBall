package com.stepan.stepball.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 1. Road to the Final — Champions Floodlight (Warm Crimson-Champagne + Sweeping Stadium Beams).
 */
@Composable
fun RoadToFinalVipBackground(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "rtf_bg_beams")
    val sway by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "beam_sway"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFEFE9),
                    Color(0xFFFFF8F0),
                    Color(0xFFFDF2DF),
                    Color(0xFFF2FAF4)
                )
            )
        )

        // Subtle sweeping golden stadium floodlight beams from top corners
        rotate(degrees = 18f + sway, pivot = Offset(w * 0.08f, 0f)) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF4CA64).copy(alpha = 0.22f),
                        Color(0xFF950A1A).copy(alpha = 0.05f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(0f, -h * 0.05f),
                size = Size(w * 0.30f, h * 0.95f)
            )
        }
        rotate(degrees = -18f - sway, pivot = Offset(w * 0.92f, 0f)) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF4CA64).copy(alpha = 0.22f),
                        Color(0xFF006837).copy(alpha = 0.05f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(w * 0.70f, -h * 0.05f),
                size = Size(w * 0.30f, h * 0.95f)
            )
        }

        // Top crimson championship glow + bottom emerald pitch aura
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF950A1A).copy(alpha = 0.11f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.04f),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.5f, h * 0.04f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF10C96F).copy(alpha = 0.10f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.95f),
                radius = w * 0.70f
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.5f, h * 0.95f)
        )
    }
}

/**
 * 2. Build Your Own Club — Dynamic Club Blueprint (Adapts live to the player's chosen club colors
 * with architectural blueprint grid lines and faint stadium bowl curves).
 */
@Composable
fun ClubBuilderVipBackground(
    clubPrimary: Color,
    clubAccent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        val topTint = lerp(Color(0xFFFFFBF5), clubPrimary, 0.12f)
        val midTint = Color(0xFFFFFBF6)
        val botTint = lerp(Color(0xFFFFF5E6), clubAccent, 0.10f)

        drawRect(brush = Brush.verticalGradient(listOf(topTint, midTint, botTint)))

        // Architectural blueprint grid
        val step = 30.dp.toPx()
        val gridColor = clubPrimary.copy(alpha = 0.055f)
        val strokePx = 1.dp.toPx()
        var x = 0f
        while (x <= w) {
            drawLine(gridColor, Offset(x, 0f), Offset(x, h), strokeWidth = strokePx)
            x += step
        }
        var y = 0f
        while (y <= h) {
            drawLine(gridColor, Offset(0f, y), Offset(w, y), strokeWidth = strokePx)
            y += step
        }

        // Top ambient club spotlight
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(clubPrimary.copy(alpha = 0.17f), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.08f),
                radius = w * 0.75f
            ),
            radius = w * 0.75f,
            center = Offset(w * 0.85f, h * 0.08f)
        )

        // Subtle stadium bowl architectural arcs near bottom
        val arcStroke = Stroke(width = 1.5.dp.toPx())
        val arcColor = Color(0xFFC68A1E).copy(alpha = 0.12f)
        for (i in 1..3) {
            val r = w * (0.48f + i * 0.16f)
            drawCircle(
                color = arcColor,
                radius = r,
                center = Offset(w * 0.5f, h * 1.04f),
                style = arcStroke
            )
        }
    }
}

/**
 * 3. StepPacks & Binder — Royal Collector's Vault (Violet-Rose-Champagne + Prismatic Diamond Lattice
 * + gentle floating golden shimmer motes).
 */
@Composable
fun StepPacksVaultBackground(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "packs_vault_motes")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2.0 * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "mote_phase"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF3E8FF),
                    Color(0xFFFDF2F8),
                    Color(0xFFFFF7EB)
                )
            )
        )

        // Ambient violet & magenta corner glows
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF9333EA).copy(alpha = 0.16f), Color.Transparent),
                center = Offset(w * 0.12f, h * 0.10f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.12f, h * 0.10f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFF4CA64).copy(alpha = 0.22f), Color.Transparent),
                center = Offset(w * 0.90f, h * 0.22f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.90f, h * 0.22f)
        )

        // Faint prismatic diamond facet lattice
        val facetSize = 44.dp.toPx()
        val facetColor = Color(0xFF7E22CE).copy(alpha = 0.055f)
        val stroke = Stroke(width = 1.dp.toPx())
        var row = 0
        var cy = 0f
        while (cy < h + facetSize) {
            var cx = if (row % 2 == 0) 0f else facetSize * 0.5f
            while (cx < w + facetSize) {
                val diamond = Path().apply {
                    moveTo(cx, cy - facetSize * 0.45f)
                    lineTo(cx + facetSize * 0.45f, cy)
                    lineTo(cx, cy + facetSize * 0.45f)
                    lineTo(cx - facetSize * 0.45f, cy)
                    close()
                }
                drawPath(diamond, color = facetColor, style = stroke)
                cx += facetSize
            }
            cy += facetSize * 0.5f
            row += 1
        }

        // Gentle floating golden vault dust motes
        val moteSeeds = listOf(
            0.16f to 0.18f, 0.82f to 0.15f, 0.35f to 0.34f,
            0.74f to 0.48f, 0.22f to 0.66f, 0.86f to 0.72f, 0.52f to 0.85f
        )
        moteSeeds.forEachIndexed { idx, (fx, fy) ->
            val driftY = sin(phase + idx * 1.1f) * 8.dp.toPx()
            val driftX = cos(phase * 0.7f + idx * 0.8f) * 5.dp.toPx()
            val radius = (2.5f + (idx % 3) * 1.2f).dp.toPx()
            drawCircle(
                color = Color(0xFFC68A1E).copy(alpha = 0.26f),
                radius = radius,
                center = Offset(w * fx + driftX, h * fy + driftY)
            )
        }
    }
}

/**
 * 4. StepCard Clash — Electric Arena Grid (Cobalt-Sapphire & Cyan Mist + Opposing Corner Auras
 * + Diagonal Cyber Energy Lines).
 */
@Composable
fun StepCardClashArenaBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFE8F1FF),
                    Color(0xFFF3F8FF),
                    Color(0xFFE6FAFD)
                )
            )
        )

        // Opposing top-left sapphire & bottom-right cyan/crimson duel auras
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF1D4ED8).copy(alpha = 0.15f), Color.Transparent),
                center = Offset(w * 0.08f, h * 0.10f),
                radius = w * 0.75f
            ),
            radius = w * 0.75f,
            center = Offset(w * 0.08f, h * 0.10f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF06B6D4).copy(alpha = 0.17f), Color.Transparent),
                center = Offset(w * 0.92f, h * 0.86f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.92f, h * 0.86f)
        )

        // Crisp tilted diagonal energy lines
        rotate(degrees = -28f, pivot = Offset(w * 0.5f, h * 0.5f)) {
            val step = 32.dp.toPx()
            val stroke = 1.1.dp.toPx()
            var x = -w
            var idx = 0
            while (x < w * 2f) {
                val color = if (idx % 3 == 0) {
                    Color(0xFF0284C7).copy(alpha = 0.08f)
                } else {
                    Color(0xFF1D4ED8).copy(alpha = 0.045f)
                }
                drawLine(color, Offset(x, -h), Offset(x, h * 2f), strokeWidth = stroke)
                x += step
                idx += 1
            }
        }
    }
}

/**
 * 5. StepDraft XI — Tactical Pitch Chalkboard (Stadium Mint & Warm Gold-Sage + Subtle Pitch Markings).
 */
@Composable
fun StepDraftPitchBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFE6FAEE),
                    Color(0xFFF3FBF6),
                    Color(0xFFFEF7E7)
                )
            )
        )

        // Soft emerald turf glow & golden trophy corner glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF059669).copy(alpha = 0.15f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.12f),
                radius = w * 0.82f
            ),
            radius = w * 0.82f,
            center = Offset(w * 0.5f, h * 0.12f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFD97706).copy(alpha = 0.12f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.90f),
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = Offset(w * 0.88f, h * 0.90f)
        )

        // Faint tactical pitch chalkboard markings behind content
        val chalk = Color(0xFF047857).copy(alpha = 0.085f)
        val stroke = Stroke(width = 1.6.dp.toPx())
        val pad = 18.dp.toPx()
        drawRect(chalk, topLeft = Offset(pad, pad * 2f), size = Size(w - pad * 2f, h - pad * 4f), style = stroke)
        drawLine(chalk, Offset(pad, h * 0.5f), Offset(w - pad, h * 0.5f), strokeWidth = 1.6.dp.toPx())
        drawCircle(chalk, radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.5f), style = stroke)
        drawCircle(chalk, radius = 4.dp.toPx(), center = Offset(w * 0.5f, h * 0.5f))
        // Top & bottom penalty boxes
        val boxW = w * 0.54f
        val boxH = h * 0.14f
        drawRect(chalk, topLeft = Offset((w - boxW) * 0.5f, pad * 2f), size = Size(boxW, boxH), style = stroke)
        drawRect(chalk, topLeft = Offset((w - boxW) * 0.5f, h - pad * 2f - boxH), size = Size(boxW, boxH), style = stroke)
    }
}

/**
 * 6. Higher or Lower — Sunset Streak Pulse (Apricot-Coral-Amber + Up/Down Chevrons + Glow that
 * subtly intensifies as the player's streak climbs!).
 */
@Composable
fun StepHigherLowerSunsetBackground(
    streak: Int = 0,
    modifier: Modifier = Modifier
) {
    val heatBoost = (streak / 12f).coerceIn(0f, 1f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFEFE0),
                    Color(0xFFFFF8F0),
                    Color(0xFFFFE9D2)
                )
            )
        )

        // Streak-reactive fiery coral/amber corner glows
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFEA580C).copy(alpha = 0.14f + heatBoost * 0.12f),
                    Color.Transparent
                ),
                center = Offset(w * 0.88f, h * 0.08f),
                radius = w * 0.78f
            ),
            radius = w * 0.78f,
            center = Offset(w * 0.88f, h * 0.08f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFF59E0B).copy(alpha = 0.15f + heatBoost * 0.10f),
                    Color.Transparent
                ),
                center = Offset(w * 0.12f, h * 0.90f),
                radius = w * 0.74f
            ),
            radius = w * 0.74f,
            center = Offset(w * 0.12f, h * 0.90f)
        )

        // Subtle alternating up (^) and down (v) chevron rows
        val chevW = 28.dp.toPx()
        val chevH = 11.dp.toPx()
        val stepX = 48.dp.toPx()
        val stepY = 54.dp.toPx()
        val stroke = Stroke(width = 1.4.dp.toPx())
        val upColor = Color(0xFF059669).copy(alpha = 0.065f)
        val downColor = Color(0xFFEA580C).copy(alpha = 0.065f)

        var row = 0
        var y = 32.dp.toPx()
        while (y < h) {
            var x = if (row % 2 == 0) 20.dp.toPx() else 44.dp.toPx()
            val pointingUp = row % 2 == 0
            while (x < w) {
                val p = Path().apply {
                    if (pointingUp) {
                        moveTo(x - chevW * 0.5f, y + chevH * 0.5f)
                        lineTo(x, y - chevH * 0.5f)
                        lineTo(x + chevW * 0.5f, y + chevH * 0.5f)
                    } else {
                        moveTo(x - chevW * 0.5f, y - chevH * 0.5f)
                        lineTo(x, y + chevH * 0.5f)
                        lineTo(x + chevW * 0.5f, y - chevH * 0.5f)
                    }
                }
                drawPath(p, color = if (pointingUp) upColor else downColor, style = stroke)
                x += stepX
            }
            y += stepY
            row += 1
        }
    }
}

/**
 * 7. Mystery StepCard — Midnight Radar (Misty Indigo & Seafoam Teal + Concentric Detective Radar
 * Rings + Subtle Rotating Spotlight Sweep).
 */
@Composable
fun StepMysteryRadarBackground(modifier: Modifier = Modifier) {
    val infinite = rememberInfiniteTransition(label = "mystery_radar")
    val radarAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radar_angle"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val radarCenter = Offset(w * 0.5f, h * 0.34f)

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFEAEEFF),
                    Color(0xFFF0F9F8),
                    Color(0xFFFAF5EA)
                )
            )
        )

        // Indigo & teal atmospheric corner glows
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF312E81).copy(alpha = 0.13f), Color.Transparent),
                center = Offset(w * 0.15f, h * 0.08f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.15f, h * 0.08f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF0F766E).copy(alpha = 0.14f), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.88f),
                radius = w * 0.70f
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.85f, h * 0.88f)
        )

        // Concentric detective radar rings
        val ringColor = Color(0xFF0F766E).copy(alpha = 0.075f)
        val stroke = Stroke(width = 1.2.dp.toPx())
        for (i in 1..4) {
            drawCircle(
                color = ringColor,
                radius = w * (0.18f * i),
                center = radarCenter,
                style = stroke
            )
        }
        // Subtle rotating radar sweep cone
        rotate(degrees = radarAngle, pivot = radarCenter) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        Color(0xFF0F766E).copy(alpha = 0.09f),
                        Color.Transparent,
                        Color.Transparent,
                        Color.Transparent
                    ),
                    center = radarCenter
                ),
                radius = w * 0.72f,
                center = radarCenter
            )
        }
    }
}

/**
 * 8. StepShootout — Floodlit Stadium Night Arena (Obsidian Midnight Navy -> Neon Rose-Coral &
 * Electric Gold Stadium Searchlights -> Deep Illuminated Penalty Box Turf).
 * Completely distinct dark floodlit atmosphere from all other StepHub games.
 */
@Composable
fun StepShootoutFloodlightBackground(
    isSuddenDeath: Boolean = false,
    modifier: Modifier = Modifier
) {
    val infinite = rememberInfiniteTransition(label = "shootout_floodlights")
    val beamSway by infinite.animateFloat(
        initialValue = -14f,
        targetValue = 14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shootout_beam_sway"
    )
    val pulse by infinite.animateFloat(
        initialValue = 0.72f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shootout_pulse"
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Deep luxury night-stadium sky descending into dark emerald penalty turf
        drawRect(
            brush = Brush.verticalGradient(
                colors = if (isSuddenDeath) {
                    listOf(
                        Color(0xFF140510),
                        Color(0xFF2B081B),
                        Color(0xFF160B24),
                        Color(0xFF08281A)
                    )
                } else {
                    listOf(
                        Color(0xFF060A18),
                        Color(0xFF130B28),
                        Color(0xFF1D0D26),
                        Color(0xFF072B1C)
                    )
                }
            )
        )

        // Left & Right sweeping neon stadium floodlight cones (Rose-Coral & Electric Gold)
        val leftBeamColor = if (isSuddenDeath) Color(0xFFFF2E63) else Color(0xFFE11D48)
        val rightBeamColor = Color(0xFFFFD166)

        rotate(degrees = 24f + beamSway * 0.45f, pivot = Offset(0f, 0f)) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        leftBeamColor.copy(alpha = 0.24f * pulse),
                        leftBeamColor.copy(alpha = 0.06f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(-w * 0.1f, 0f),
                size = Size(w * 0.48f, h * 0.92f)
            )
        }
        rotate(degrees = -24f - beamSway * 0.45f, pivot = Offset(w, 0f)) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        rightBeamColor.copy(alpha = 0.22f * pulse),
                        rightBeamColor.copy(alpha = 0.05f),
                        Color.Transparent
                    )
                ),
                topLeft = Offset(w * 0.62f, 0f),
                size = Size(w * 0.48f, h * 0.92f)
            )
        }

        // Stadium turf glow at bottom
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF10B981).copy(alpha = 0.22f),
                    Color(0xFF059669).copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(w * 0.5f, h * 0.95f),
                radius = w * 0.92f
            ),
            radius = w * 0.92f,
            center = Offset(w * 0.5f, h * 0.95f)
        )

        // Subtle curved stadium crowd tier arcs in upper sky
        val arcStroke = Stroke(width = 1.dp.toPx())
        val arcColor = Color.White.copy(alpha = 0.05f)
        for (i in 1..4) {
            drawCircle(
                color = arcColor,
                radius = w * (0.45f + i * 0.18f),
                center = Offset(w * 0.5f, h * 0.02f),
                style = arcStroke
            )
        }
    }
}

/**
 * 8. StepRadar — Crisp Light Stadium-Slate Editorial Canvas with subtle Ocean-Teal, Warm Cream,
 * and Pitch-Emerald atmospheric accents (clean, serious, high-contrast — zero dark neon).
 */
@Composable
fun StepRadarSonarBackground(
    isLockedOn: Boolean = false,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFF3F6F8),
                    Color(0xFFF8F9FA),
                    Color(0xFFFAF7F4)
                )
            )
        )

        // Subtle Ocean-Teal top-right tint (ties cleanly to the StepRadar StepHub card)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    (if (isLockedOn) Color(0xFF059669) else Color(0xFF0E7490)).copy(alpha = 0.09f),
                    Color.Transparent
                ),
                center = Offset(w * 0.88f, h * 0.06f),
                radius = w * 0.75f
            ),
            radius = w * 0.75f,
            center = Offset(w * 0.88f, h * 0.06f)
        )

        // Warm champagne-gold whisper at bottom-left so the palette isn't monochrome teal
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFC68A1E).copy(alpha = 0.07f),
                    Color.Transparent
                ),
                center = Offset(w * 0.12f, h * 0.92f),
                radius = w * 0.70f
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.12f, h * 0.92f)
        )
    }
}

/**
 * 9. The Treble Challenge — Royal Emerald & Championship Gold stadium paper canvas.
 */
@Composable
fun TrebleStadiumBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFF1FAF5), Color(0xFFF9FAF7), Color(0xFFFFF7E8))
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF047857).copy(alpha = 0.11f), Color.Transparent),
                center = Offset(w * 0.15f, h * 0.06f),
                radius = w * 0.75f
            ),
            radius = w * 0.75f,
            center = Offset(w * 0.15f, h * 0.06f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFD99B1E).copy(alpha = 0.10f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.90f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.88f, h * 0.90f)
        )
    }
}

/**
 * 10. Ballon d'Or Gauntlet — Imperial Champagne-Ivory & Crimson Gala backdrop.
 */
@Composable
fun BallonGauntletBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFFF6EB), Color(0xFFFFFBF4), Color(0xFFFDF0F2))
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFC68A1E).copy(alpha = 0.13f), Color.Transparent),
                center = Offset(w * 0.5f, h * 0.05f),
                radius = w * 0.80f
            ),
            radius = w * 0.80f,
            center = Offset(w * 0.5f, h * 0.05f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF881337).copy(alpha = 0.08f), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.92f),
                radius = w * 0.70f
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.85f, h * 0.92f)
        )
    }
}

/**
 * 11. Career Auction — Executive Velvet Plum & Warm Alabaster Transfer Room backdrop.
 */
@Composable
fun CareerAuctionBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFFAF2F5), Color(0xFFFAF7F4), Color(0xFFFDF4E6))
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF701A3C).copy(alpha = 0.10f), Color.Transparent),
                center = Offset(w * 0.85f, h * 0.08f),
                radius = w * 0.76f
            ),
            radius = w * 0.76f,
            center = Offset(w * 0.85f, h * 0.08f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFB57614).copy(alpha = 0.09f), Color.Transparent),
                center = Offset(w * 0.14f, h * 0.90f),
                radius = w * 0.70f
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.14f, h * 0.90f)
        )
    }
}

/**
 * 12. VAR Referee: Call It Live! — Crisp Broadcast Studio Slate & Electric Blue-Gold wash.
 */
@Composable
fun VarRefereeBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFEEF4FA), Color(0xFFF6F8FB), Color(0xFFF9F6F0))
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF1D4ED8).copy(alpha = 0.10f), Color.Transparent),
                center = Offset(w * 0.86f, h * 0.06f),
                radius = w * 0.74f
            ),
            radius = w * 0.74f,
            center = Offset(w * 0.86f, h * 0.06f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFD97706).copy(alpha = 0.08f), Color.Transparent),
                center = Offset(w * 0.12f, h * 0.92f),
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.12f, h * 0.92f)
        )
    }
}

/**
 * 13. Touchline Manager — Fresh Stadium Turf Mist & Tactical Amber-Slate backdrop.
 */
@Composable
fun TouchlineManagerBackground(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFFEDF7F2), Color(0xFFF6F9F7), Color(0xFFFAF6EE))
            )
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFF065F46).copy(alpha = 0.11f), Color.Transparent),
                center = Offset(w * 0.16f, h * 0.07f),
                radius = w * 0.74f
            ),
            radius = w * 0.74f,
            center = Offset(w * 0.16f, h * 0.07f)
        )
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0xFFB45309).copy(alpha = 0.09f), Color.Transparent),
                center = Offset(w * 0.88f, h * 0.92f),
                radius = w * 0.70f
            ),
            radius = w * 0.70f,
            center = Offset(w * 0.88f, h * 0.92f)
        )
    }
}
