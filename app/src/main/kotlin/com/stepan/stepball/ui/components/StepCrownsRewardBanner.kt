package com.stepan.stepball.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.model.StepCrownMatchDelta
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OutfitFont
import kotlinx.coroutines.delay
import java.text.NumberFormat
import java.util.Locale

data class StepCrownsBannerEvent(
    val id: Long,
    val delta: StepCrownMatchDelta
)

/**
 * Compact, non-blocking top banner shown whenever a player finishes any StepHub game or challenge
 * and earns/updates their StepCrowns. Auto-dismisses after 3.4 seconds and never blocks screen input.
 */
@Composable
fun StepCrownsRewardBanner(
    event: StepCrownsBannerEvent?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(event?.id) {
        if (event != null) {
            delay(3400L)
            onDismiss()
        }
    }

    AnimatedVisibility(
        visible = event != null,
        enter = slideInVertically(
            initialOffsetY = { -it - 40 },
            animationSpec = tween(260, easing = FastOutSlowInEasing)
        ) + fadeIn(tween(220)),
        exit = slideOutVertically(
            targetOffsetY = { -it - 40 },
            animationSpec = tween(220, easing = FastOutSlowInEasing)
        ) + fadeOut(tween(180)),
        modifier = modifier
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        val delta = event?.delta ?: return@AnimatedVisibility
        val isGain = delta.netDelta >= 0
        val sign = if (isGain) "+${delta.netDelta}" else "${delta.netDelta}"
        val formattedTotal = NumberFormat.getNumberInstance(Locale.US).format(delta.newCrowns)

        val bgGradient = when {
            delta.promoted -> listOf(Color(0xFF2B1803), Color(0xFF78350F), Color(0xFFB45309))
            isGain -> listOf(Color(0xFF042F2E), Color(0xFF065F46), Color(0xFF047857))
            else -> listOf(Color(0xFF3F0D18), Color(0xFF881337), Color(0xFF9F1239))
        }
        val borderColor = when {
            delta.promoted -> Color(0xFFFDE68A)
            isGain -> Color(0xFFF4CA64)
            else -> Color(0xFFFDA4AF)
        }
        val extraBadge = when {
            delta.promoted -> "PROMOTED • ${delta.newDivision.title.uppercase()}"
            delta.protectedByLegendaryFloor -> "LEGENDARY FLOOR PROTECTED"
            delta.shieldSaved > 0 -> "CROWN SHIELD SAVED +${delta.shieldSaved}"
            delta.dailySurgeBonus > 0 -> "DAILY FIRST-WIN +25 SURGE"
            delta.streakBonus > 0 -> "HOT STREAK +${delta.streakBonus}"
            delta.wrongPenalty > 0 -> "BASE +${delta.baseEarned} • -${delta.wrongPenalty} PENALTY"
            else -> null
        }

        Surface(
            onClick = onDismiss,
            shape = RoundedCornerShape(20.dp),
            color = Color.Transparent,
            border = BorderStroke(1.4.dp, borderColor),
            modifier = Modifier
                .fillMaxWidth()
                .shadow(12.dp, RoundedCornerShape(20.dp), ambientColor = borderColor.copy(alpha = 0.4f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(bgGradient))
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(11.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                delta.promoted -> Icons.Rounded.WorkspacePremium
                                delta.shieldSaved > 0 || delta.protectedByLegendaryFloor -> Icons.Rounded.Shield
                                else -> Icons.Rounded.EmojiEvents
                            },
                            contentDescription = "StepCrowns",
                            tint = Color(0xFFFCE39D),
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "$sign StepCrowns",
                                fontFamily = OutfitFont,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1
                            )
                            Surface(
                                shape = FullRoundedShape,
                                color = Color.Black.copy(alpha = 0.28f),
                                border = BorderStroke(0.8.dp, borderColor.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "${delta.newDivision.title} • $formattedTotal",
                                    style = MonoSmall.copy(fontSize = 10.sp),
                                    color = Color(0xFFFCE39D),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }

                        if (extraBadge != null) {
                            Text(
                                text = extraBadge,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
