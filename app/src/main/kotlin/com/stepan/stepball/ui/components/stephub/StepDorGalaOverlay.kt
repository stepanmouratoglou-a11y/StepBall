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
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Celebration
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stadium
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.model.StepDorCongratulation
import com.stepan.stepball.model.StepDorGalaRules
import com.stepan.stepball.model.StepDorWinnerRecord
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.TrophyMetalTier
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OutfitFont
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Full-screen January 1st Annual Step d'Or Gala Winner Spotlight & Applause Popup.
 * Shown automatically to ALL users who enter the app on January 1st, and also launchable anytime
 * from the "Previous Step d'Or Winners" Hall of Fame at the bottom of StepHub Leaderboard.
 */
@Composable
fun StepDorGalaPopup(
    winner: StepDorWinnerRecord,
    congratulations: List<StepDorCongratulation>,
    currentUid: String?,
    isJan1LiveGala: Boolean,
    onSendCongratulation: (emoji: String, message: String) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val nf = remember { NumberFormat.getNumberInstance(Locale.US) }
    val existingMyCongrats = remember(congratulations, currentUid) {
        if (currentUid.isNullOrBlank()) null
        else congratulations.firstOrNull { it.fromUid == currentUid }
    }

    var selectedEmoji by remember(winner.year, existingMyCongrats?.emoji) {
        mutableStateOf(existingMyCongrats?.emoji ?: StepDorGalaRules.QUICK_APPLAUSE_PRESETS.first().first)
    }
    var customMessage by remember(winner.year, existingMyCongrats?.message) {
        mutableStateOf(existingMyCongrats?.message ?: StepDorGalaRules.QUICK_APPLAUSE_PRESETS.first().second)
    }
    var hasSentLocal by remember(winner.year, existingMyCongrats) {
        mutableStateOf(existingMyCongrats != null)
    }
    var applauseBurstKey by remember { mutableIntStateOf(1) }
    var confettiTrigger by remember { mutableIntStateOf(1) }

    val entryScale = remember { Animatable(0.82f) }
    val entryAlpha = remember { Animatable(0f) }

    val infinite = rememberInfiniteTransition(label = "step_dor_gala")
    val rayAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(18_000, easing = LinearEasing), RepeatMode.Restart),
        label = "gala_sunburst"
    )
    val haloPulse by infinite.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.06f,
        animationSpec = infiniteRepeatable(tween(1300, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "gala_halo_pulse"
    )

    LaunchedEffect(winner.year, winner.uid) {
        launch { entryAlpha.animateTo(1f, tween(280)) }
        launch {
            entryScale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
            )
        }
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
                        listOf(
                            Color(0xF7120A02),
                            Color(0xF7271604),
                            Color(0xF7160C02)
                        )
                    )
                )
                .graphicsLayer { alpha = entryAlpha.value }
        ) {
            // Sweeping Golden Stage Sunburst Rays
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(size.width * 0.5f, size.height * 0.24f)
                val maxR = size.maxDimension * 0.72f
                rotate(degrees = rayAngle, pivot = center) {
                    val rayCount = 16
                    for (i in 0 until rayCount) {
                        drawArc(
                            brush = Brush.radialGradient(
                                colors = listOf(Color(0x3AFCE39D), Color.Transparent),
                                center = center,
                                radius = maxR
                            ),
                            startAngle = i * (360f / rayCount),
                            sweepAngle = 360f / (rayCount * 2.3f),
                            useCenter = true,
                            topLeft = Offset(center.x - maxR, center.y - maxR),
                            size = Size(maxR * 2f, maxR * 2f)
                        )
                    }
                }
            }

            // Main Scrollable Gala Spotlight Content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 14.dp)
                    .graphicsLayer {
                        scaleX = entryScale.value
                        scaleY = entryScale.value
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Top Gala Bar: Event Pill + Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = FullRoundedShape,
                        color = Color(0x38F4CA64),
                        border = BorderStroke(1.2.dp, Color(0xFFFCE39D))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFCE39D),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isJan1LiveGala) {
                                    "JAN 1 GALA • ${winner.year} STEP D'OR"
                                } else {
                                    "HALL OF FAME • ${winner.year} STEP D'OR"
                                },
                                style = MonoSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFFFFF4D2),
                                letterSpacing = 0.8.sp
                            )
                        }
                    }

                    Surface(
                        onClick = onDismiss,
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, Color(0xFFF4CA64).copy(alpha = 0.55f)),
                        modifier = Modifier.size(38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close Gala",
                                tint = Color(0xFFFFF4D2),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }

                // Hero Spotlight Stage: Sculpted Step d'Or Trophy + Laureled Champion Avatar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF3E2607),
                                    Color(0xFF231504),
                                    Color(0xFF170D03)
                                )
                            )
                        )
                        .border(1.6.dp, Color(0xFFF4CA64), RoundedCornerShape(26.dp))
                        .padding(horizontal = 16.dp, vertical = 18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Standing Ovation Tag
                        Text(
                            text = if (winner.isCurrentUser) {
                                "👏 STANDING OVATION FOR YOU! 👏"
                            } else {
                                "👏 STANDING OVATION • WORLD #1 👏"
                            },
                            style = MonoSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFF4CA64),
                            letterSpacing = 1.sp,
                            textAlign = TextAlign.Center
                        )

                        // Avatar + Trophy Showcase Row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(92.dp)
                                    .graphicsLayer {
                                        scaleX = haloPulse
                                        scaleY = haloPulse
                                    }
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0x70FCE39D), Color(0x22C68A1E), Color.Transparent)
                                        )
                                    )
                                    .border(2.5.dp, Color(0xFFFCE39D), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                PlayerAvatar(
                                    uid = winner.uid,
                                    photoData = winner.profilePhotoData,
                                    initials = winner.initials,
                                    backgroundColor = Color(0xFF523100),
                                    contentColor = Color(0xFFFFF4D2),
                                    size = 78.dp
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            listOf(Color(0x55FCE39D), Color(0x18B57614), Color.Transparent)
                                        )
                                    )
                                    .border(1.4.dp, Color(0xFFF4CA64).copy(alpha = 0.7f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                StepHubTrophyArtwork(
                                    type = StepHubTrophyType.BALLON_DOR,
                                    metalTier = TrophyMetalTier.PRESTIGE_GOLD,
                                    modifier = Modifier.size(76.dp)
                                )
                            }
                        }

                        // Champion Name & Identity
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = winner.displayName,
                                fontFamily = OutfitFont,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = buildString {
                                if (winner.username.isNotBlank()) append("@${winner.username} • ")
                                append("Level ${winner.level}")
                                if (winner.divisionTitle.isNotBlank()) append(" • ${winner.divisionTitle}")
                            }
                            Text(
                                text = subtitle,
                                style = MonoSmall,
                                color = Color(0xFFFCE39D),
                                textAlign = TextAlign.Center
                            )
                        }

                        // Badges Row: Career Titles + Club Identity
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = FullRoundedShape,
                                color = Color(0xFFF4CA64)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WorkspacePremium,
                                        contentDescription = null,
                                        tint = Color(0xFF2B1800),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (winner.stepDorTitlesCount > 1) {
                                            "${winner.stepDorTitlesCount}× Step d'Or Winner"
                                        } else {
                                            "${winner.year} Step d'Or Champion"
                                        },
                                        style = MonoSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF2B1800)
                                    )
                                }
                            }

                            if (winner.clubName.isNotBlank()) {
                                Surface(
                                    shape = FullRoundedShape,
                                    color = Color.White.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, Color(0xFFF4CA64).copy(alpha = 0.5f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Stadium,
                                            contentDescription = null,
                                            tint = Color(0xFFFCE39D),
                                            modifier = Modifier.size(13.dp)
                                        )
                                        Text(
                                            text = winner.clubName,
                                            style = MonoSmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        // Champion's Year Overview Description
                        Text(
                            text = "Crowned #1 in StepBall after gathering the most StepCrowns across all 12 months of ${winner.year}. Give it up for this year's undisputed football trivia king!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.86f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )

                        // Champion Overview 2x3 Stat Grid
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GalaStatTile(
                                    label = "${winner.year} CROWNS",
                                    value = nf.format(winner.yearlyCrowns),
                                    highlight = true,
                                    modifier = Modifier.weight(1f)
                                )
                                GalaStatTile(
                                    label = "TROPHIES",
                                    value = "${winner.totalTrophiesWon}",
                                    highlight = false,
                                    modifier = Modifier.weight(1f)
                                )
                                GalaStatTile(
                                    label = "ACCURACY",
                                    value = if (winner.accuracyPercent > 0) "${winner.accuracyPercent}%" else "—",
                                    highlight = false,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                GalaStatTile(
                                    label = "MATCHES",
                                    value = nf.format(winner.gamesPlayed),
                                    highlight = false,
                                    modifier = Modifier.weight(1f)
                                )
                                GalaStatTile(
                                    label = "BEST STREAK",
                                    value = if (winner.bestStreak > 0) "🔥 ${winner.bestStreak}" else "—",
                                    highlight = false,
                                    modifier = Modifier.weight(1f)
                                )
                                GalaStatTile(
                                    label = "RANK",
                                    value = winner.divisionTitle.ifBlank { "Legendary" },
                                    highlight = false,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Applause & Congratulate Card
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = Color(0xFF1F1406),
                    border = BorderStroke(1.2.dp, Color(0xFFF4CA64).copy(alpha = 0.6f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Celebration,
                                    contentDescription = null,
                                    tint = Color(0xFFF4CA64),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (winner.isCurrentUser) "Crowd Applause" else "Congratulate ${winner.displayName}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Surface(
                                shape = FullRoundedShape,
                                color = Color(0x33F4CA64),
                                border = BorderStroke(1.dp, Color(0xFFF4CA64))
                            ) {
                                Text(
                                    text = "👏 ${congratulations.size}",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFCE39D),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (!winner.isCurrentUser) {
                            // One-tap Applause Reaction Presets
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StepDorGalaRules.QUICK_APPLAUSE_PRESETS.forEach { (emoji, label) ->
                                    val isSelected = selectedEmoji == emoji && customMessage == label
                                    Surface(
                                        onClick = {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            selectedEmoji = emoji
                                            customMessage = label
                                        },
                                        shape = FullRoundedShape,
                                        color = if (isSelected) Color(0xFFF4CA64) else Color.White.copy(alpha = 0.09f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSelected) Color(0xFFFFF4D2) else Color(0xFFF4CA64).copy(alpha = 0.35f)
                                        )
                                    ) {
                                        Text(
                                            text = "$emoji $label",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) Color(0xFF2B1800) else Color(0xFFFFF4D2),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }

                            // Optional Personal Congratulation Note
                            OutlinedTextField(
                                value = customMessage,
                                onValueChange = { if (it.length <= 120) customMessage = it },
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = "Write a short congratulation...",
                                        color = Color.White.copy(alpha = 0.45f),
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                },
                                leadingIcon = {
                                    Text(text = selectedEmoji, fontSize = 18.sp)
                                },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = Color(0xFFF4CA64),
                                    unfocusedBorderColor = Color(0xFFF4CA64).copy(alpha = 0.4f),
                                    cursorColor = Color(0xFFF4CA64),
                                    focusedContainerColor = Color.Black.copy(alpha = 0.32f),
                                    unfocusedContainerColor = Color.Black.copy(alpha = 0.24f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            // Primary Applaud & Congratulate CTA
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onSendCongratulation(selectedEmoji, customMessage)
                                    hasSentLocal = true
                                    applauseBurstKey += 1
                                    confettiTrigger += 1
                                },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (hasSentLocal) Color(0xFF10B981) else Color(0xFFF4CA64),
                                    contentColor = if (hasSentLocal) Color.White else Color(0xFF211303)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(
                                    imageVector = if (hasSentLocal) Icons.Rounded.CheckCircle else Icons.Rounded.Send,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (hasSentLocal) {
                                        "Congratulated! Tap for Encore Applause 👏"
                                    } else {
                                        "Applaud & Congratulate 👏"
                                    },
                                    fontFamily = OutfitFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        } else {
                            // Winner's own celebration button
                            Button(
                                onClick = {
                                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                    applauseBurstKey += 1
                                    confettiTrigger += 1
                                },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFF4CA64),
                                    contentColor = Color(0xFF211303)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Take a Bow & Trigger Applause 👏",
                                    fontFamily = OutfitFont,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        // Live Applause Wall (Recent Congratulations from Players)
                        if (congratulations.isNotEmpty()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "RECENT CONGRATULATIONS",
                                    style = MonoSmall,
                                    color = Color(0xFFF4CA64),
                                    fontWeight = FontWeight.Bold
                                )
                                congratulations.take(6).forEach { note ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(Color.White.copy(alpha = 0.07f))
                                            .padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        PlayerAvatar(
                                            uid = note.fromUid,
                                            photoData = note.fromPhotoData,
                                            initials = note.fromInitials,
                                            backgroundColor = Color(0xFF4A3107),
                                            contentColor = Color(0xFFFFF4D2),
                                            size = 28.dp
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = note.fromName,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFFFF4D2),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = note.message,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = Color.White.copy(alpha = 0.82f),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = note.emoji,
                                            fontSize = 18.sp
                                        )
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = if (winner.isCurrentUser) {
                                    "As players open StepBall today, their applause & congratulations will appear right here!"
                                } else {
                                    "Be the first player to give ${winner.displayName} a standing ovation!"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Bottom Dismiss Button
                Surface(
                    onClick = onDismiss,
                    shape = FullRoundedShape,
                    color = Color.White.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color(0xFFF4CA64).copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isJan1LiveGala) "Continue to StepBall" else "Close Spotlight",
                        fontFamily = OutfitFont,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFF4D2),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 13.dp)
                    )
                }

                Spacer(Modifier.height(8.dp))
            }

            // Golden Confetti + Rising Standing-Ovation Applause Particles Overlay
            CelebrationConfettiOverlay(triggerKey = confettiTrigger, modifier = Modifier.fillMaxSize())
            RisingApplauseBurstOverlay(triggerKey = applauseBurstKey, modifier = Modifier.fillMaxSize())
        }
    }
}

@Composable
private fun GalaStatTile(
    label: String,
    value: String,
    highlight: Boolean,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (highlight) Color(0x36F4CA64) else Color.White.copy(alpha = 0.08f),
        border = BorderStroke(
            1.dp,
            if (highlight) Color(0xFFF4CA64) else Color.White.copy(alpha = 0.16f)
        )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = MonoMedium,
                fontWeight = FontWeight.ExtraBold,
                color = if (highlight) Color(0xFFFCE39D) else Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = label,
                style = MonoSmall.copy(fontSize = 9.5.sp),
                color = Color.White.copy(alpha = 0.68f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Animated rising applause emoji wave (👏 🏆 ✨ 👑) that erupts from the bottom of the screen
 * whenever the Gala opens or a player sends applause.
 */
@Composable
private fun RisingApplauseBurstOverlay(
    triggerKey: Int,
    modifier: Modifier = Modifier
) {
    val progress = remember { Animatable(1f) }
    val emojis = remember { listOf("👏", "🏆", "👏", "✨", "👏", "👑", "👏", "🔥", "👏", "🎉", "👏", "🏆") }

    LaunchedEffect(triggerKey) {
        if (triggerKey > 0) {
            progress.snapTo(0f)
            progress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing)
            )
        }
    }

    val t = progress.value
    if (t >= 0.99f) return

    BoxWithConstraints(modifier = modifier) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(320f)
        val heightPx = constraints.maxHeight.toFloat().coerceAtLeast(600f)
        emojis.forEachIndexed { idx, emoji ->
            val stagger = (idx % 4) * 0.08f
            val localT = ((t - stagger) / (1f - stagger)).coerceIn(0f, 1f)
            if (localT > 0f && localT < 1f) {
                val xFraction = 0.06f + (idx / emojis.size.toFloat()) * 0.84f
                val swayPx = sin(localT * 9f + idx) * (widthPx * 0.03f)
                val alpha = when {
                    localT < 0.15f -> localT / 0.15f
                    localT > 0.72f -> (1f - localT) / 0.28f
                    else -> 1f
                }.coerceIn(0f, 1f)
                val risePx = heightPx * 0.78f * localT
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset {
                            IntOffset(
                                x = ((xFraction * widthPx) + swayPx).roundToInt(),
                                y = (-risePx).roundToInt()
                            )
                        }
                        .alpha(alpha)
                ) {
                    Text(
                        text = emoji,
                        fontSize = (22 + (idx % 3) * 6).sp
                    )
                }
            }
        }
    }
}
