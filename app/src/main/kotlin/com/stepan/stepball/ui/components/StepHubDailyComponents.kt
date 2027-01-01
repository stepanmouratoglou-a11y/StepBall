package com.stepan.stepball.ui.components

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.model.DailyMatchLeaderboardEntry
import com.stepan.stepball.model.DailyObjectiveProgressView
import com.stepan.stepball.model.DailyVaultOffer
import com.stepan.stepball.model.StepHubDailyClock
import com.stepan.stepball.model.StepHubDailyGenerator
import com.stepan.stepball.model.StepHubDailyState
import com.stepan.stepball.model.VaultOfferKind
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
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/**
 * Ultra-compact 2-column Daily Dock (Objectives | Match of the Day) for StepHub's above-the-fold
 * dashboard. Tapping either compact tile smoothly expands its full interactive drawer inline
 * so the Exclusive Arena games remain immediately visible on first look.
 */
@Composable
fun StepHubCompactDailyDock(
    dailyState: StepHubDailyState,
    friendsLeaderboard: List<DailyMatchLeaderboardEntry>,
    onJumpToMode: (String) -> Unit,
    onClaimObjective: (DailyObjectiveProgressView) -> Unit,
    onClaimDailyBonusPack: () -> Unit,
    onPlayDailyMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var expandedPanel by remember { mutableStateOf<Int?>(null) } // null = collapsed, 0 = Objectives, 1 = Match of Day

    val objectives = remember(dailyState) { dailyState.objectiveViews() }
    val completedCount = remember(objectives) { objectives.count { it.isCompleted } }
    val hasClaimable = remember(objectives, dailyState) {
        objectives.any { it.canClaim } || dailyState.canClaimDailyBonusPack()
    }
    val tileShape = RoundedCornerShape(18.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Left Compact Tile: Daily Objectives
            val objExpanded = expandedPanel == 0
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(78.dp)
                    .shadow(4.dp, tileShape, ambientColor = Color(0xFFC68A1E).copy(alpha = 0.22f))
                    .clip(tileShape)
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        expandedPanel = if (objExpanded) null else 0
                    },
                shape = tileShape,
                color = SurfaceContainerLowest,
                border = BorderStroke(
                    width = if (objExpanded || hasClaimable) 1.6.dp else 1.dp,
                    color = when {
                        hasClaimable -> Tertiary
                        objExpanded -> Primary
                        else -> Color(0xFFE6C27A)
                    }
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TaskAlt,
                                contentDescription = null,
                                tint = if (hasClaimable) Tertiary else Primary,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = "Objectives",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = if (objExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = OnSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            objectives.forEach { obj ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(FullRoundedShape)
                                        .background(
                                            when {
                                                obj.claimed -> Tertiary
                                                obj.isCompleted -> Color(0xFFC68A1E)
                                                obj.current > 0 -> Primary.copy(alpha = 0.45f)
                                                else -> Color(0xFFEBE2DC)
                                            }
                                        )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = FullRoundedShape,
                            color = if (hasClaimable) Tertiary else Secondary95
                        ) {
                            Text(
                                text = if (hasClaimable) "CLAIM" else "$completedCount/3",
                                style = MonoSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (hasClaimable) Color.White else Secondary10,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }

            // Right Compact Tile: Match of the Day (Wordle-Style)
            val motdExpanded = expandedPanel == 1
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(78.dp)
                    .shadow(5.dp, tileShape, ambientColor = Color(0xFF0F766E).copy(alpha = 0.3f))
                    .clip(tileShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFF132238),
                                Color(0xFF0F4C5C),
                                Color(0xFF0F766E)
                            )
                        )
                    )
                    .border(
                        width = if (motdExpanded) 1.6.dp else 1.dp,
                        color = if (motdExpanded) Color(0xFFFCE39D) else Color(0xFF99F6E4).copy(alpha = 0.55f),
                        shape = tileShape
                    )
                    .clickable {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        expandedPanel = if (motdExpanded) null else 1
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = null,
                                tint = Color(0xFF99F6E4),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Match of Day",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = if (motdExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = Color(0xFFCCFBF1),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (dailyState.dailyMatchCompleted) {
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                dailyState.dailyMatchPattern.padEnd(5, 'R').take(5).forEach { ch ->
                                    val c = when (ch) {
                                        'G' -> Color(0xFF22C55E)
                                        'Y' -> Color(0xFFFACC15)
                                        else -> Color(0xFFEF4444)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .size(11.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(c)
                                    )
                                }
                            }
                            Text(
                                text = "${dailyState.dailyMatchScore}p",
                                style = MonoSmall,
                                color = Color(0xFFFCE39D),
                                maxLines = 1,
                                softWrap = false
                            )
                        } else {
                            Surface(
                                shape = FullRoundedShape,
                                color = Color(0xFFF4CA64)
                            ) {
                                Text(
                                    text = "Play 5 Cards",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF2B1800),
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            if (friendsLeaderboard.isNotEmpty()) {
                                Text(
                                    text = "${friendsLeaderboard.size}",
                                    style = MonoSmall,
                                    color = Color(0xFFCCFBF1)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Smooth inline expandable drawers
        AnimatedVisibility(
            visible = expandedPanel == 0,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            DailyObjectivesChecklistCard(
                dailyState = dailyState,
                onJumpToMode = onJumpToMode,
                onClaimObjective = onClaimObjective,
                onClaimDailyBonusPack = onClaimDailyBonusPack
            )
        }

        AnimatedVisibility(
            visible = expandedPanel == 1,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            DailyMatchOfTheDayCard(
                dailyState = dailyState,
                friendsLeaderboard = friendsLeaderboard,
                onPlayDailyMatch = onPlayDailyMatch
            )
        }
    }
}

/**
 * 1. Compact 3-task Daily Matchday Objectives checklist that resets every 24 hours.
 * Completing all 3 unlocks a Daily Bonus Pack!
 */
@Composable
fun DailyObjectivesChecklistCard(
    dailyState: StepHubDailyState,
    onJumpToMode: (String) -> Unit,
    onClaimObjective: (DailyObjectiveProgressView) -> Unit,
    onClaimDailyBonusPack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val objectives = remember(dailyState) { dailyState.objectiveViews() }
    val completedCount = remember(objectives) { objectives.count { it.isCompleted } }
    val canClaimBonus = remember(dailyState) { dailyState.canClaimDailyBonusPack() }
    val resetCountdown = remember { StepHubDailyClock.countdownToResetLabel() }
    val cardShape = RoundedCornerShape(22.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, cardShape, ambientColor = Color(0xFFC68A1E).copy(alpha = 0.2f)),
        shape = cardShape,
        color = SurfaceContainerLowest,
        border = BorderStroke(1.2.dp, Color(0xFFE6C27A))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.GutterLg),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Primary95),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TaskAlt,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Daily Matchday Objectives",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = OnSurfaceVariant,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Resets in $resetCountdown",
                                style = MonoSmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }
                }

                Surface(
                    shape = FullRoundedShape,
                    color = if (completedCount >= 3) Tertiary95 else Secondary95,
                    border = BorderStroke(1.dp, if (completedCount >= 3) Tertiary else SecondaryContainer)
                ) {
                    Text(
                        text = "$completedCount / 3",
                        style = MonoSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (completedCount >= 3) Tertiary10 else Secondary10,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // 3 Quick Mission rows
            objectives.forEachIndexed { idx, obj ->
                if (idx > 0) {
                    HorizontalDivider(color = OutlineVariant.copy(alpha = 0.45f))
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            when {
                                obj.canClaim -> onClaimObjective(obj)
                                !obj.isCompleted -> onJumpToMode(obj.spec.type.targetModeId)
                            }
                        }
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = when {
                                    obj.claimed -> Tertiary
                                    obj.isCompleted -> Color(0xFFC68A1E)
                                    else -> OutlineVariant
                                },
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = obj.spec.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (obj.claimed) OnSurfaceVariant else OnSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(start = 22.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(5.dp)
                                    .clip(FullRoundedShape)
                                    .background(Color(0xFFEEE5DF))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(fraction = obj.progressFraction.coerceAtLeast(if (obj.current > 0) 0.1f else 0f))
                                        .fillMaxHeight()
                                        .clip(FullRoundedShape)
                                        .background(if (obj.isCompleted) Tertiary else Primary)
                                )
                            }
                            Text(
                                text = "${obj.current.coerceAtMost(obj.target)}/${obj.target}",
                                style = MonoSmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    when {
                        obj.claimed -> {
                            Surface(
                                shape = FullRoundedShape,
                                color = Tertiary95
                            ) {
                                Text(
                                    text = "Claimed",
                                    style = MonoSmall,
                                    color = Tertiary10,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                        obj.canClaim -> {
                            Surface(
                                shape = FullRoundedShape,
                                color = Tertiary,
                                shadowElevation = 2.dp
                            ) {
                                Text(
                                    text = "Claim",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                        else -> {
                            Surface(
                                shape = FullRoundedShape,
                                color = Secondary95,
                                border = BorderStroke(1.dp, SecondaryContainer)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = obj.spec.reward.label,
                                        style = MonoSmall,
                                        color = Secondary10,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = Secondary,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Daily Bonus Pack bar (unlocks on 3/3)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        if (canClaimBonus) {
                            Brush.horizontalGradient(listOf(Color(0xFF950A1A), Color(0xFFC68A1E), Color(0xFF007A33)))
                        } else {
                            Brush.horizontalGradient(listOf(Color(0xFFFFF6E5), Color(0xFFFFEFD1)))
                        }
                    )
                    .border(
                        1.dp,
                        if (canClaimBonus) Color(0xFFFCE39D) else Color(0xFFE6C27A),
                        RoundedCornerShape(14.dp)
                    )
                    .clickable(enabled = canClaimBonus) {
                        haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onClaimDailyBonusPack()
                    }
                    .padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = if (canClaimBonus) Color(0xFFFCE39D) else Color(0xFFB57614),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = when {
                                dailyState.dailyBonusPackClaimed -> "Daily Bonus All-Star Pack Claimed ✓"
                                canClaimBonus -> "All 3 Complete! Open Daily Bonus Pack"
                                else -> "Complete all 3 → Unlock Daily Bonus Pack"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (canClaimBonus) Color.White else Secondary10,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (canClaimBonus) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(shape = FullRoundedShape, color = Color.White) {
                            Text(
                                text = "OPEN",
                                style = MonoSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Primary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 2. Daily Seeded "Match of the Day" (Wordle-Style) card with Today's Friends Leaderboard.
 * Everyone plays the exact same 5 hidden StepCards for 24 hours.
 */
@Composable
fun DailyMatchOfTheDayCard(
    dailyState: StepHubDailyState,
    friendsLeaderboard: List<DailyMatchLeaderboardEntry>,
    onPlayDailyMatch: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val haptic = LocalHapticFeedback.current
    val resetCountdown = remember { StepHubDailyClock.countdownToResetLabel() }
    val cardShape = RoundedCornerShape(22.dp)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(8.dp, cardShape, ambientColor = Color(0xFF0F766E).copy(alpha = 0.35f))
            .clip(cardShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF132238),
                        Color(0xFF0F4C5C),
                        Color(0xFF0F766E)
                    )
                )
            )
            .border(1.2.dp, Color(0xFF99F6E4).copy(alpha = 0.55f), cardShape)
            .padding(AppSpacing.GutterLg)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.14f))
                            .border(1.dp, Color(0xFF99F6E4), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Today,
                            contentDescription = null,
                            tint = Color(0xFF99F6E4),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Match of the Day",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Same 5 Mystery Cards for everyone • $resetCountdown",
                            style = MonoSmall,
                            color = Color(0xFFCCFBF1),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (dailyState.dailyMatchCompleted) {
                // Wordle-style result bar + Share button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black.copy(alpha = 0.24f))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(14.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(
                            text = "Today's Result • ${dailyState.dailyMatchScore} PTS (${dailyState.dailyMatchCorrect}/5)",
                            style = MonoSmall,
                            color = Color(0xFFFCE39D)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            dailyState.dailyMatchPattern.padEnd(5, 'R').take(5).forEach { ch ->
                                val c = when (ch) {
                                    'G' -> Color(0xFF22C55E)
                                    'Y' -> Color(0xFFFACC15)
                                    else -> Color(0xFFEF4444)
                                }
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(5.dp))
                                        .background(c)
                                )
                            }
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                val text = StepHubDailyGenerator.formatShareableDailyResult(
                                    dateStr = dailyState.date,
                                    score = dailyState.dailyMatchScore,
                                    correct = dailyState.dailyMatchCorrect,
                                    total = 5,
                                    pattern = dailyState.dailyMatchPattern
                                )
                                clipboard.setText(AnnotatedString(text))
                                Toast.makeText(context, "Copied today's result!", Toast.LENGTH_SHORT).show()
                            },
                        shape = FullRoundedShape,
                        color = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Share result",
                                tint = Color(0xFF0F4C5C),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Share",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F4C5C),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            } else {
                // Play Today's Seeded Puzzle CTA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "+25 XP & +20 Coins Daily Bonus",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFCE39D),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        modifier = Modifier
                            .clip(FullRoundedShape)
                            .clickable {
                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onPlayDailyMatch()
                            },
                        shape = FullRoundedShape,
                        color = Color.White,
                        shadowElevation = 3.dp
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                tint = Color(0xFF0F4C5C),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Play Today's 5",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF0F4C5C),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // Mini Today's Friends Leaderboard
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = Color.Black.copy(alpha = 0.22f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "TODAY'S FRIENDS BOARD",
                            style = MonoSmall,
                            color = Color(0xFF99F6E4)
                        )
                        Text(
                            text = "${friendsLeaderboard.size} played",
                            style = MonoSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }

                    if (friendsLeaderboard.isEmpty()) {
                        Text(
                            text = "Be the first among your friends to post a score today!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    } else {
                        friendsLeaderboard.take(4).forEachIndexed { idx, entry ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = "#${idx + 1}",
                                        style = MonoSmall,
                                        color = if (idx == 0) Color(0xFFFCE39D) else Color.White.copy(alpha = 0.75f)
                                    )
                                    PlayerAvatar(
                                        initials = entry.initials,
                                        backgroundColor = if (entry.isCurrentUser) Primary else Color(0xFF1E3A5F),
                                        contentColor = Color.White,
                                        uid = entry.uid,
                                        photoData = entry.profilePhotoData,
                                        size = 24.dp,
                                        textStyle = MaterialTheme.typography.labelSmall
                                    )
                                    Text(
                                        text = if (entry.isCurrentUser) "${entry.displayName} (You)" else entry.displayName,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (entry.isCurrentUser) FontWeight.Bold else FontWeight.Medium,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (entry.pattern.isNotBlank()) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                                            entry.pattern.take(5).forEach { ch ->
                                                val dot = when (ch) {
                                                    'G' -> Color(0xFF22C55E)
                                                    'Y' -> Color(0xFFFACC15)
                                                    else -> Color(0xFFEF4444)
                                                }
                                                Box(
                                                    modifier = Modifier
                                                        .size(8.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(dot)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = "${entry.score} pts",
                                        style = MonoSmall,
                                        color = Color(0xFFFCE39D)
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

/**
 * 3. Daily Rotating Vault Shop Dialog (3 daily coin-sink offers + Trophy Perks tab).
 * - Slot 0: Featured StepCard the user doesn't own yet
 * - Slot 1: Rare Cosmetic (custom kit, club color palette, crest emblem, or Tiki-Taka X/O mark)
 * - Slot 2: Discounted Premium StepPack (35% OFF, 1 per day)
 */
@Composable
fun DailyRotatingVaultDialog(
    coins: Int,
    trophies: Int,
    offers: List<DailyVaultOffer>,
    canRefreshVault: Boolean = false,
    onRefreshVault: (suspend () -> Result<String>)? = null,
    onPurchaseOffer: suspend (DailyVaultOffer) -> Result<String>,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    var activeTab by remember { mutableIntStateOf(0) } // 0 = Daily Shop, 1 = Trophy Perks
    var isBuyingSlot by remember { mutableStateOf<Int?>(null) }
    var isRefreshing by remember { mutableStateOf(false) }

    val resetCountdown = remember { StepHubDailyClock.countdownToResetLabel() }
    val formattedCoins = remember(coins) { NumberFormat.getNumberInstance(Locale.US).format(coins) }
    val formattedTrophies = remember(trophies) { NumberFormat.getNumberInstance(Locale.US).format(trophies) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 680.dp),
            shape = RoundedCornerShape(26.dp),
            color = SurfaceContainerLowest,
            border = BorderStroke(1.5.dp, Color(0xFFE6C27A))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFFB57614), Color(0xFFF4CA64)))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CardGiftcard,
                                contentDescription = null,
                                tint = Color(0xFF2E1500),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Daily Vault",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface
                            )
                            Text(
                                text = "Rotates in $resetCountdown",
                                style = MonoSmall,
                                color = Secondary
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        shape = CircleShape,
                        color = SurfaceContainerLow,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", tint = OnSurface, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // Balance Bar (StepCoins + Trophies)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = Secondary95,
                        border = BorderStroke(1.dp, SecondaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = Color(0xFFC68A1E), modifier = Modifier.size(16.dp))
                            Text(text = "$formattedCoins Coins", style = MonoSmall, color = Secondary10, fontWeight = FontWeight.Bold)
                        }
                    }
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = Primary95,
                        border = BorderStroke(1.dp, Primary.copy(alpha = 0.25f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = Primary, modifier = Modifier.size(16.dp))
                            Text(text = "$formattedTrophies Crowns", style = MonoSmall, color = Primary10, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                // Tab Switcher
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = FullRoundedShape,
                    color = SurfaceContainerLow,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf("Daily Shop (${offers.size})", "Trophy Perks").forEachIndexed { idx, label ->
                            val selected = activeTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(FullRoundedShape)
                                    .background(if (selected) Primary else Color.Transparent)
                                    .clickable { activeTab = idx }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (selected) Color.White else OnSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                // Content List
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    if (activeTab == 0) {
                        if (onRefreshVault != null) {
                            item {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color(0xFFFFF8E8),
                                    border = BorderStroke(1.dp, SecondaryContainer)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "6 Rotating Vault Deals",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = OnSurface
                                            )
                                            Text(
                                                text = if (canRefreshVault) "Want fresh picks? Reroll all 6 slots once today" else "Daily reroll used • Resets at midnight",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = OnSurfaceVariant
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Button(
                                            onClick = {
                                                if (!canRefreshVault || isRefreshing || coins < 35) return@Button
                                                isRefreshing = true
                                                scope.launch {
                                                    onRefreshVault()
                                                        .onSuccess { msg -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() }
                                                        .onFailure { err -> Toast.makeText(context, err.localizedMessage ?: "Need 35 Coins", Toast.LENGTH_SHORT).show() }
                                                    isRefreshing = false
                                                }
                                            },
                                            enabled = canRefreshVault && coins >= 35 && !isRefreshing,
                                            shape = FullRoundedShape,
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Secondary,
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Text(
                                                text = if (canRefreshVault) "Reroll 35" else "Used",
                                                style = MonoSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        items(offers.size) { index ->
                            val offer = offers[index]
                            VaultDailyOfferRow(
                                offer = offer,
                                canAfford = coins >= offer.saleCostCoins,
                                isBuying = isBuyingSlot == offer.slotIndex,
                                onBuyClick = {
                                    if (isBuyingSlot != null || offer.purchasedToday) return@VaultDailyOfferRow
                                    haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                    isBuyingSlot = offer.slotIndex
                                    scope.launch {
                                        onPurchaseOffer(offer)
                                            .onSuccess { msg ->
                                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                            }
                                            .onFailure { err ->
                                                Toast.makeText(
                                                    context,
                                                    err.localizedMessage ?: "Not enough StepCoins!",
                                                    Toast.LENGTH_SHORT
                                                ).show()
                                            }
                                        isBuyingSlot = null
                                    }
                                }
                            )
                        }
                    } else {
                        val perks = listOf(
                            Triple("2x Matchday XP Boost", "Double XP highlight across StepHub sessions", 150),
                            Triple("Road to the Final Pass", "Knockout tournament entry & seasonal cups", 250),
                            Triple("Golden Profile Crest", "Metallic championship highlight on leaderboards", 500),
                            Triple("Elite Vault Access", "Priority unowned 84+ OVR Star drops in Daily Shop", 1_000),
                            Triple("Stadium Architect Badge", "Exclusive prestige border on your Identity Club", 2_000),
                            Triple("Step d'Or Contender Crest", "Elite annual contender status across all leaderboards", 3_500)
                        )
                        items(perks.size) { idx ->
                            val (title, subtitle, cost) = perks[idx]
                            val unlocked = trophies >= cost
                            val progress = (trophies.toFloat() / cost.toFloat()).coerceIn(0.04f, 1f)
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceContainerLow,
                                border = BorderStroke(1.dp, if (unlocked) Tertiary.copy(alpha = 0.45f) else OutlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = OnSurface)
                                            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Surface(
                                            shape = FullRoundedShape,
                                            color = if (unlocked) Tertiary95 else Secondary95
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                if (unlocked) {
                                                    Icon(Icons.Rounded.LockOpen, contentDescription = null, tint = Tertiary, modifier = Modifier.size(12.dp))
                                                }
                                                Text(
                                                    text = if (unlocked) "Unlocked" else "$cost",
                                                    style = MonoSmall,
                                                    color = if (unlocked) Tertiary10 else Secondary10
                                                )
                                            }
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(5.dp)
                                            .clip(FullRoundedShape)
                                            .background(Color(0xFFE7DFD8))
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(progress)
                                                .fillMaxHeight()
                                                .clip(FullRoundedShape)
                                                .background(if (unlocked) Tertiary else Secondary)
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
}

@Composable
private fun VaultDailyOfferRow(
    offer: DailyVaultOffer,
    canAfford: Boolean,
    isBuying: Boolean,
    onBuyClick: () -> Unit
) {
    val accentGradient = when (offer.kind) {
        VaultOfferKind.FEATURED_CARD -> offer.featuredCard?.rarity?.gradientColors
            ?: listOf(Color(0xFF1B3F94), Color(0xFF0A1C47))
        VaultOfferKind.RARE_COSMETIC -> listOf(Color(0xFF6E071B), Color(0xFFC68A1E))
        VaultOfferKind.DISCOUNTED_PACK -> offer.packTier?.gradientColors
            ?: listOf(Color(0xFF4C1D95), Color(0xFF9333EA))
        VaultOfferKind.MYSTERY_CRATE -> listOf(Color(0xFF065F46), Color(0xFFB57614), Color(0xFF950A1A))
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceContainerLow,
        border = BorderStroke(
            width = 1.2.dp,
            color = if (offer.purchasedToday) OutlineVariant else Color(0xFFE6C27A)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Visual Badge (OVR Card / Cosmetic / Pack)
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Brush.linearGradient(accentGradient))
                    .border(1.dp, Color(0xFFFCE39D).copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                when (offer.kind) {
                    VaultOfferKind.FEATURED_CARD -> {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "${offer.featuredCard?.ovr ?: 85}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                            Text(
                                text = offer.featuredCard?.position ?: "FWD",
                                style = MonoSmall,
                                color = Color(0xFFFCE39D)
                            )
                        }
                    }
                    VaultOfferKind.RARE_COSMETIC -> {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFCE39D),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    VaultOfferKind.DISCOUNTED_PACK -> {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    VaultOfferKind.MYSTERY_CRATE -> {
                        Icon(
                            imageVector = Icons.Rounded.CardGiftcard,
                            contentDescription = null,
                            tint = Color(0xFFFCE39D),
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Middle info
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = FullRoundedShape,
                        color = Primary95
                    ) {
                        Text(
                            text = offer.badgeText,
                            style = MonoSmall,
                            color = Primary10,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                    if (offer.discountPercent > 0 && !offer.purchasedToday) {
                        Text(
                            text = "${offer.originalCostCoins}",
                            style = MonoSmall.copy(textDecoration = TextDecoration.LineThrough),
                            color = OnSurfaceVariant
                        )
                    }
                }
                Text(
                    text = offer.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = offer.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = OnSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Buy Button
            Button(
                onClick = onBuyClick,
                enabled = !offer.purchasedToday && canAfford && !isBuying,
                shape = FullRoundedShape,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (offer.purchasedToday) Tertiary95 else Primary,
                    contentColor = if (offer.purchasedToday) Tertiary10 else Color.White,
                    disabledContainerColor = if (offer.purchasedToday) Tertiary95 else Color(0xFFE5DCD9),
                    disabledContentColor = if (offer.purchasedToday) Tertiary10 else OnSurfaceVariant
                )
            ) {
                Text(
                    text = if (offer.purchasedToday) "Owned" else "${offer.saleCostCoins}",
                    style = MonoSmall,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
