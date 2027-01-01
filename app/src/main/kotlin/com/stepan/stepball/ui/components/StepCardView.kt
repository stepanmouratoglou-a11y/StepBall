package com.stepan.stepball.ui.components

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Shield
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardRarity
import com.stepan.stepball.model.StepCardStatType
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Deterministic, copyright-free club kit colors generated from the club name so every club
 * feels visually distinct without copying any official kit or logo.
 */
private val clubKitPalettes: List<Pair<Color, Color>> = listOf(
    Color(0xFFB81D24) to Color(0xFFFFFFFF),
    Color(0xFF1D4ED8) to Color(0xFFFFFFFF),
    Color(0xFF047857) to Color(0xFFFDE68A),
    Color(0xFF18181B) to Color(0xFFF4CA64),
    Color(0xFF7C3AED) to Color(0xFFFFFFFF),
    Color(0xFFD97706) to Color(0xFF1F1B1A),
    Color(0xFF0E7490) to Color(0xFFFFFFFF),
    Color(0xFFBE185D) to Color(0xFFFFF1F2),
    Color(0xFF0F172A) to Color(0xFF38BDF8),
    Color(0xFF991B1B) to Color(0xFFFCE39D)
)

fun clubKitColorsFor(clubName: String): Pair<Color, Color> {
    val idx = abs(clubName.lowercase().hashCode()) % clubKitPalettes.size
    return clubKitPalettes[idx]
}

/**
 * Original, Play-Store-safe StepBall Collector Card with metallic rarity gradients,
 * animated holographic shimmer for All-Star & StepLegend tiers, custom vector kit emblem,
 * and 6-stat grid (ATK/CRE/TEC/DEF/PHY/IMP).
 */
@Composable
fun StepCardView(
    card: StepCard,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    hideIdentity: Boolean = false,
    revealLeagueHint: Boolean = true,
    revealClubHint: Boolean = true,
    highlightedStat: StepCardStatType? = null,
    hideHighlightedValue: Boolean = false,
    hideOvrValue: Boolean = false,
    copyCountBadge: Int? = null,
    isNewBadge: Boolean = false,
    onStatClick: ((StepCardStatType) -> Unit)? = null,
    onClick: (() -> Unit)? = null
) {
    val rarity = card.rarity
    val cardShape = RoundedCornerShape(if (compact) 18.dp else 24.dp)

    val shimmerShift = if (rarity.hasAnimatedShimmer) {
        val infinite = rememberInfiniteTransition(label = "stepcard_shimmer_${card.id}")
        infinite.animateFloat(
            initialValue = -0.6f,
            targetValue = 1.6f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2600, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "shimmer_offset"
        ).value
    } else {
        -1f
    }

    Box(
        modifier = modifier
            .shadow(
                elevation = if (rarity == StepCardRarity.STEP_LEGEND) 14.dp else 8.dp,
                shape = cardShape,
                ambientColor = rarity.borderColor.copy(alpha = 0.45f),
                spotColor = rarity.borderColor.copy(alpha = 0.55f)
            )
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = rarity.gradientColors,
                    start = Offset.Zero,
                    end = Offset(600f, 900f)
                )
            )
            .border(
                width = if (rarity == StepCardRarity.STEP_LEGEND) 2.dp else 1.4.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        rarity.borderColor,
                        rarity.borderColor.copy(alpha = 0.45f),
                        Color.White.copy(alpha = 0.9f),
                        rarity.borderColor
                    )
                ),
                shape = cardShape
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        // Decorative metallic geometric pattern + holographic sheen
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height

            // Top radial glow behind kit emblem
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        rarity.accentColor.copy(alpha = 0.24f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.58f, h * 0.26f),
                    radius = w * 0.58f
                ),
                radius = w * 0.58f,
                center = Offset(w * 0.58f, h * 0.26f)
            )

            // Fine diagonal stadium rays
            rotate(degrees = 26f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                val stripeW = 14.dp.toPx()
                val step = 36.dp.toPx()
                var x = -w
                while (x < w * 2f) {
                    drawRect(
                        color = Color.White.copy(alpha = 0.045f),
                        topLeft = Offset(x, -h),
                        size = Size(stripeW, h * 3f)
                    )
                    x += step
                }
            }

            // Inner metallic hairline border
            val inset = 6.dp.toPx()
            drawRoundRect(
                color = rarity.borderColor.copy(alpha = 0.35f),
                topLeft = Offset(inset, inset),
                size = Size(w - inset * 2f, h - inset * 2f),
                cornerRadius = CornerRadius(if (compact) 13.dp.toPx() else 18.dp.toPx()),
                style = Stroke(width = 1.dp.toPx())
            )

            // Animated holographic diagonal sweep for ALL_STAR & STEP_LEGEND
            if (rarity.hasAnimatedShimmer && shimmerShift > -0.55f) {
                val sweepCenter = w * shimmerShift
                drawRect(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.20f),
                            rarity.borderColor.copy(alpha = 0.26f),
                            Color.Transparent
                        ),
                        start = Offset(sweepCenter - w * 0.35f, 0f),
                        end = Offset(sweepCenter + w * 0.25f, h)
                    )
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (compact) 10.dp else 14.dp, vertical = if (compact) 10.dp else 13.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 9.dp)
        ) {
            // 1. Top Header Row: OVR + Position | Stylized Kit Avatar | Rarity/Copy Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (hideOvrValue) "?" else card.ovr.toString(),
                        style = if (compact) {
                            MaterialTheme.typography.headlineMedium
                        } else {
                            MaterialTheme.typography.displaySmall
                        },
                        fontWeight = FontWeight.ExtraBold,
                        color = if (rarity == StepCardRarity.STEP_LEGEND) Color(0xFFFCE39D) else Color.White,
                        lineHeight = if (compact) 26.sp else 36.sp
                    )
                    Surface(
                        shape = FullRoundedShape,
                        color = Color.Black.copy(alpha = 0.34f),
                        border = BorderStroke(1.dp, rarity.borderColor.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = card.position,
                            style = MonoSmall,
                            color = Color.White,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Surface(
                        shape = FullRoundedShape,
                        color = Color.White.copy(alpha = 0.16f)
                    ) {
                        Text(
                            text = card.nationCode,
                            style = MonoSmall,
                            color = rarity.accentColor,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }

                // Center Stylized Jersey Avatar (100% original vector art)
                Box(
                    modifier = Modifier.padding(top = if (compact) 2.dp else 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    StylizedStepCardAvatar(
                        card = card,
                        hideIdentity = hideIdentity,
                        size = if (compact) 58.dp else 82.dp
                    )
                }

                // Right Column: Rarity badge + optional NEW / xCopies pill
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        shape = FullRoundedShape,
                        color = rarity.badgeBg
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (rarity.hasAnimatedShimmer) {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = rarity.badgeFg,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                            Text(
                                text = rarity.label,
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                fontWeight = FontWeight.ExtraBold,
                                color = rarity.badgeFg,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    if (isNewBadge) {
                        Surface(
                            shape = FullRoundedShape,
                            color = Color(0xFF10C96F)
                        ) {
                            Text(
                                text = "NEW!",
                                style = MonoSmall.copy(fontSize = 10.sp),
                                color = Color(0xFF00210C),
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    } else if (copyCountBadge != null && copyCountBadge > 1) {
                        Surface(
                            shape = FullRoundedShape,
                            color = Color.Black.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, rarity.borderColor.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "×$copyCountBadge",
                                style = MonoSmall.copy(fontSize = 10.sp),
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // 2. Player Name & Club / League Banner
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = Color.Black.copy(alpha = 0.32f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = if (compact) 5.dp else 7.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = if (hideIdentity) "??? MYSTERY PLAYER ???" else card.shortName,
                        style = if (compact) MaterialTheme.typography.titleSmall else MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    val clubLabel = when {
                        !hideIdentity -> "${card.club} • ${card.league}"
                        revealClubHint && revealLeagueHint -> "${card.club} • ${card.league}"
                        revealClubHint -> card.club
                        revealLeagueHint -> "${card.league} • Age ${card.age}"
                        else -> "${card.nationality} • Age ${card.age}"
                    }
                    Text(
                        text = clubLabel,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = if (compact) 10.sp else 11.sp),
                        color = rarity.accentColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // 3. 2×3 Original StepBall Stat Grid (ATK, CRE, TEC / DEF, PHY, IMP)
            val topStats = listOf(StepCardStatType.ATK, StepCardStatType.CRE, StepCardStatType.TEC)
            val botStats = listOf(StepCardStatType.DEF, StepCardStatType.PHY, StepCardStatType.IMP)

            Column(verticalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)) {
                listOf(topStats, botStats).forEach { rowTypes ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(if (compact) 4.dp else 6.dp)
                    ) {
                        rowTypes.forEach { statType ->
                            val isHighlighted = highlightedStat == statType
                            val rawValue = card.stats.valueOf(statType)
                            val displayValue = if (isHighlighted && hideHighlightedValue) "?" else rawValue.toString()
                            val valueColor = when {
                                isHighlighted -> Color(0xFF2B1800)
                                rawValue >= 86 -> Color(0xFFFCE39D)
                                rawValue >= 76 -> Color(0xFFA5F4B6)
                                else -> Color.White
                            }

                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .then(
                                        if (onStatClick != null) {
                                            Modifier.clickable { onStatClick(statType) }
                                        } else {
                                            Modifier
                                        }
                                    ),
                                shape = RoundedCornerShape(10.dp),
                                color = if (isHighlighted) {
                                    Color(0xFFF4CA64)
                                } else {
                                    Color.Black.copy(alpha = 0.28f)
                                },
                                border = BorderStroke(
                                    width = if (isHighlighted) 1.5.dp else 0.8.dp,
                                    color = if (isHighlighted) Color.White else Color.White.copy(alpha = 0.16f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(
                                        horizontal = 4.dp,
                                        vertical = if (compact) 4.dp else 6.dp
                                    ),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = statType.label,
                                        style = MonoSmall.copy(fontSize = if (compact) 9.sp else 10.sp),
                                        color = if (isHighlighted) Color(0xFF4A2500) else Color.White.copy(alpha = 0.72f),
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Text(
                                        text = displayValue,
                                        style = if (compact) MonoSmall else MonoMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = valueColor,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StylizedStepCardAvatar(
    card: StepCard,
    hideIdentity: Boolean,
    size: Dp
) {
    val (kitPrimary, kitAccent) = if (hideIdentity) {
        Color(0xFF2B2420) to Color(0xFFF4CA64)
    } else {
        clubKitColorsFor(card.club)
    }

    Box(
        modifier = Modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height

            // Soft crest halo circle behind jersey
            drawCircle(
                color = Color.Black.copy(alpha = 0.28f),
                radius = w * 0.48f,
                center = Offset(w * 0.5f, h * 0.52f)
            )
            drawCircle(
                color = kitAccent.copy(alpha = 0.35f),
                radius = w * 0.48f,
                center = Offset(w * 0.5f, h * 0.52f),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Original geometric jersey silhouette
            val jersey = Path().apply {
                moveTo(w * 0.34f, h * 0.18f)
                lineTo(w * 0.14f, h * 0.32f)
                lineTo(w * 0.22f, h * 0.48f)
                lineTo(w * 0.30f, h * 0.43f)
                lineTo(w * 0.30f, h * 0.84f)
                lineTo(w * 0.70f, h * 0.84f)
                lineTo(w * 0.70f, h * 0.43f)
                lineTo(w * 0.78f, h * 0.48f)
                lineTo(w * 0.86f, h * 0.32f)
                lineTo(w * 0.66f, h * 0.18f)
                quadraticTo(w * 0.50f, h * 0.28f, w * 0.34f, h * 0.18f)
                close()
            }
            drawPath(path = jersey, color = kitPrimary)
            drawPath(
                path = jersey,
                color = kitAccent.copy(alpha = 0.9f),
                style = Stroke(width = 1.8.dp.toPx())
            )

            // Diagonal sash highlight on jersey
            val sash = Path().apply {
                moveTo(w * 0.36f, h * 0.22f)
                lineTo(w * 0.48f, h * 0.24f)
                lineTo(w * 0.68f, h * 0.78f)
                lineTo(w * 0.56f, h * 0.82f)
                close()
            }
            drawPath(path = sash, color = kitAccent.copy(alpha = 0.22f))
        }

        if (hideIdentity) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                contentDescription = "Mystery player",
                tint = Color(0xFFFCE39D),
                modifier = Modifier.size(size * 0.38f)
            )
        } else {
            Text(
                text = card.shirtNumber?.toString() ?: card.initials,
                style = MonoMedium.copy(fontSize = if (size < 68.dp) 14.sp else 18.sp),
                fontWeight = FontWeight.ExtraBold,
                color = kitAccent,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

/**
 * 3D flip wrapper that reveals a [StepCardView] from an ornate StepBall VIP card back.
 */
@Composable
fun FlipStepCard(
    card: StepCard,
    revealed: Boolean,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    highlightedStat: StepCardStatType? = null,
    isNewBadge: Boolean = false,
    copyCountBadge: Int? = null,
    onFlipClick: (() -> Unit)? = null
) {
    val rotation by animateFloatAsState(
        targetValue = if (revealed) 0f else 180f,
        animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing),
        label = "stepcard_3d_flip_${card.id}"
    )

    if (rotation <= 90f) {
        StepCardView(
            card = card,
            compact = compact,
            highlightedStat = highlightedStat,
            isNewBadge = isNewBadge,
            copyCountBadge = copyCountBadge,
            modifier = modifier.graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
            }
        )
    } else {
        StepCardBackView(
            rarityHint = card.rarity,
            compact = compact,
            onClick = onFlipClick,
            modifier = modifier.graphicsLayer {
                rotationY = rotation - 180f
                cameraDistance = 14f * density
            }
        )
    }
}

@Composable
fun StepCardBackView(
    rarityHint: StepCardRarity? = null,
    compact: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(if (compact) 18.dp else 24.dp)
    val glowColor = rarityHint?.borderColor ?: Color(0xFFF4CA64)

    Box(
        modifier = modifier
            .shadow(10.dp, shape, ambientColor = glowColor.copy(alpha = 0.45f))
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF2B0510), Color(0xFF6B0A1A), Color(0xFF1A1412))
                )
            )
            .border(1.6.dp, glowColor.copy(alpha = 0.85f), shape)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(if (compact) 12.dp else 18.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(if (compact) 46.dp else 64.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFB57614), Color(0xFFF4CA64), Color(0xFFFCE39D))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = "Hidden StepCard",
                    tint = Color(0xFF2E1500),
                    modifier = Modifier.size(if (compact) 26.dp else 36.dp)
                )
            }
            Text(
                text = "STEPCARD",
                style = MonoSmall,
                color = Color(0xFFFCE39D),
                letterSpacing = 1.5.sp,
                maxLines = 1,
                softWrap = false
            )
            if (onClick != null) {
                Text(
                    text = "Tap to reveal",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Compact card tile for Draft XI pitch slots and Clash hand selection.
 */
@Composable
fun StepCardMiniTile(
    card: StepCard,
    selected: Boolean = false,
    used: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(14.dp)
    val rarity = card.rarity

    Surface(
        modifier = modifier
            .clip(shape)
            .graphicsLayer { alpha = if (used) 0.40f else 1f }
            .clickable(enabled = !used, onClick = onClick),
        shape = shape,
        color = Color.Transparent,
        border = BorderStroke(
            width = if (selected) 2.2.dp else 1.dp,
            color = if (selected) Color(0xFFFCE39D) else rarity.borderColor.copy(alpha = 0.75f)
        )
    ) {
        Box(
            modifier = Modifier
                .background(Brush.verticalGradient(rarity.gradientColors))
                .padding(horizontal = 7.dp, vertical = 6.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = card.ovr.toString(),
                        style = MonoSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFCE39D),
                        maxLines = 1,
                        softWrap = false
                    )
                    Text(
                        text = card.position,
                        style = MonoSmall.copy(fontSize = 9.sp),
                        color = Color.White.copy(alpha = 0.9f),
                        maxLines = 1,
                        softWrap = false
                    )
                }
                Text(
                    text = card.shortName,
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = card.nationCode,
                    style = MonoSmall.copy(fontSize = 9.sp),
                    color = rarity.accentColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

/**
 * Welcoming VIP entrance animation played whenever the player launches any of the 5 StepCard games
 * from StepHub, themed dynamically to that game's own color palette.
 */
@Composable
fun StepCardModeEntranceOverlay(
    modeId: String,
    onRevealMode: () -> Unit,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (title, subtitle, colors, accent) = when (modeId) {
        "step_packs" -> Quad(
            "StepPacks & Binder",
            "OPEN PACKS • COLLECT LEGENDS",
            listOf(Color(0xFF3B0764), Color(0xFF7E22CE), Color(0xFFBE185D), Color(0xFF78350F)),
            Color(0xFFF5D0FE)
        )
        "step_clash" -> Quad(
            "StepCard Clash",
            "5-ROUND STAT DUEL • PICK YOUR EDGE",
            listOf(Color(0xFF0A1C47), Color(0xFF1D4ED8), Color(0xFF0284C7), Color(0xFF0E7490)),
            Color(0xFFBAE6FD)
        )
        "step_draft" -> Quad(
            "StepDraft XI",
            "BUILD 100 CHEMISTRY • 60S LIVE MATCH",
            listOf(Color(0xFF052E16), Color(0xFF047857), Color(0xFF0D9488), Color(0xFF92400E)),
            Color(0xFFA7F3D0)
        )
        "step_higher_lower" -> Quad(
            "Higher or Lower",
            "ENDLESS STEPCARD STREAK ARCADE",
            listOf(Color(0xFF7C2D12), Color(0xFFEA580C), Color(0xFFF97316), Color(0xFFB45309)),
            Color(0xFFFDE68A)
        )
        "step_daily_match" -> Quad(
            "Match of the Day",
            "SAME 5 MYSTERY CARDS • COMPARE WITH FRIENDS",
            listOf(Color(0xFF132238), Color(0xFF0F4C5C), Color(0xFF0F766E), Color(0xFF78350F)),
            Color(0xFF99F6E4)
        )
        "step_shootout" -> Quad(
            "StepShootout",
            "12 TARGET ZONES • 5-SECOND PENALTY DUEL",
            listOf(Color(0xFF0B0718), Color(0xFF881337), Color(0xFFE11D48), Color(0xFFD97706)),
            Color(0xFFFFD166)
        )
        "step_radar" -> Quad(
            "StepRadar",
            "8 GUESSES • LOCK ONTO THE HIDDEN PLAYER",
            listOf(Color(0xFF020C14), Color(0xFF0E7490), Color(0xFF059669), Color(0xFF155E75)),
            Color(0xFF67E8F9)
        )
        "step_treble" -> Quad(
            "The Treble Challenge",
            "LEAGUE • DOMESTIC CUP • CHAMPIONS FINAL",
            listOf(Color(0xFF042F2E), Color(0xFF047857), Color(0xFFB45309), Color(0xFF1E293B)),
            Color(0xFFFCE39D)
        )
        "step_gauntlet" -> Quad(
            "Step d'Or Gauntlet",
            "10 ERAS • 10-SECOND LEGENDS BOSS ROUNDS",
            listOf(Color(0xFF2B0711), Color(0xFF881337), Color(0xFFB57614), Color(0xFF451A03)),
            Color(0xFFFDE68A)
        )
        "step_auction" -> Quad(
            "Career Auction",
            "€150M BUDGET • OUTBID RIVALS FOR 81+ OVR",
            listOf(Color(0xFF2D0A1B), Color(0xFF701A3C), Color(0xFF9A3412), Color(0xFFB57614)),
            Color(0xFFFCD34D)
        )
        "step_var" -> Quad(
            "VAR Referee",
            "CALL IT LIVE • OFFSIDE LINES & PENALTIES",
            listOf(Color(0xFF0F172A), Color(0xFF1E3A8A), Color(0xFF0284C7), Color(0xFFB45309)),
            Color(0xFFBAE6FD)
        )
        "step_manager" -> Quad(
            "Touchline Manager",
            "90 MINUTES IN 60S • REAL-TIME TACTICS",
            listOf(Color(0xFF052E16), Color(0xFF065F46), Color(0xFF0F766E), Color(0xFFB45309)),
            Color(0xFFA7F3D0)
        )
        else -> Quad(
            "Mystery StepCard",
            "5 MASKED FOOTBALLERS • DECODE THE STATS",
            listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF0F766E), Color(0xFF78350F)),
            Color(0xFF99F6E4)
        )
    }

    val curtainAlpha = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.45f) }
    val emblemSpin = remember { Animatable(-24f) }
    val textAlpha = remember { Animatable(0f) }
    val exitAlpha = remember { Animatable(1f) }
    val exitScale = remember { Animatable(1f) }

    LaunchedEffect(modeId) {
        curtainAlpha.animateTo(1f, tween(200, easing = FastOutSlowInEasing))
        val spinJob = launch { emblemSpin.animateTo(0f, spring(dampingRatio = 0.65f, stiffness = Spring.StiffnessMediumLow)) }
        val fadeJob = launch { textAlpha.animateTo(1f, tween(170)) }
        emblemScale.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium))
        spinJob.join()
        fadeJob.join()
        onRevealMode()
        delay(230L)
        val scaleOut = launch { exitScale.animateTo(1.06f, tween(230, easing = FastOutSlowInEasing)) }
        exitAlpha.animateTo(0f, tween(230, easing = FastOutSlowInEasing))
        scaleOut.join()
        onFinished()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .graphicsLayer {
                alpha = curtainAlpha.value * exitAlpha.value
                scaleX = exitScale.value
                scaleY = exitScale.value
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(brush = Brush.verticalGradient(colors))
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .graphicsLayer { alpha = textAlpha.value },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier.size(164.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val glowAlpha = textAlpha.value * 0.55f
                    if (glowAlpha > 0.01f) {
                        val r = 80.dp.toPx() * emblemScale.value
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(accent.copy(alpha = glowAlpha), Color.Transparent),
                                center = center,
                                radius = r
                            ),
                            radius = r,
                            center = center
                        )
                        drawCircle(
                            color = accent.copy(alpha = glowAlpha * 0.75f),
                            radius = 62.dp.toPx() * emblemScale.value,
                            center = center,
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(86.dp)
                        .graphicsLayer {
                            scaleX = emblemScale.value
                            scaleY = emblemScale.value
                            rotationZ = emblemSpin.value
                        }
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.Black.copy(alpha = 0.28f))
                        .border(2.dp, accent, RoundedCornerShape(24.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }

            Surface(
                shape = FullRoundedShape,
                color = accent.copy(alpha = 0.20f),
                border = BorderStroke(1.dp, accent)
            ) {
                Text(
                    text = subtitle,
                    style = MonoSmall,
                    color = accent,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                textAlign = TextAlign.Center
            )
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
