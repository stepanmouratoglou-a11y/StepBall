package com.stepan.stepball.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.model.AdminCustomPopup
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OutfitFont
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.util.Locale

/**
 * Custom styled in-app announcement & gift-drop popup created by the Admin in the Admin Control Center.
 * Displayed automatically to users when active (or in Admin Preview mode).
 */
@Composable
fun AdminAnnouncementPopup(
    popup: AdminCustomPopup,
    isAdminPreview: Boolean = false,
    onActionClick: () -> Unit,
    onDismiss: () -> Unit
) {
    val theme = popup.theme
    val nf = remember { NumberFormat.getNumberInstance(Locale.US) }
    val scale = remember { Animatable(0.84f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(popup.id) {
        launch { alpha.animateTo(1f, tween(220)) }
        launch {
            scale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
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
                .background(Color.Black.copy(alpha = 0.72f))
                .padding(horizontal = 22.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        this.alpha = alpha.value
                    }
                    .clip(RoundedCornerShape(28.dp))
                    .background(Brush.verticalGradient(theme.gradientColors))
                    .border(1.6.dp, theme.accentColor.copy(alpha = 0.85f), RoundedCornerShape(28.dp))
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = FullRoundedShape,
                            color = theme.accentColor.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, theme.accentColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (popup.bonusCoins > 0) Icons.Rounded.CardGiftcard else Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = theme.accentColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isAdminPreview) {
                                        "PREVIEW • ${popup.badge.uppercase()}"
                                    } else {
                                        popup.badge.uppercase()
                                    },
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = theme.accentColor,
                                    letterSpacing = 0.7.sp
                                )
                            }
                        }

                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(66.dp)
                            .clip(CircleShape)
                            .background(theme.accentColor.copy(alpha = 0.18f))
                            .border(1.5.dp, theme.accentColor.copy(alpha = 0.75f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (popup.bonusCoins > 0) Icons.Rounded.CardGiftcard else Icons.Rounded.Campaign,
                            contentDescription = null,
                            tint = theme.accentColor,
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = popup.title,
                        fontFamily = OutfitFont,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    if (popup.message.isNotBlank()) {
                        Text(
                            text = popup.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.88f),
                            textAlign = TextAlign.Center
                        )
                    }

                    if (popup.bonusCoins > 0) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.2.dp, theme.accentColor)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CardGiftcard,
                                    contentDescription = null,
                                    tint = theme.accentColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "+${nf.format(popup.bonusCoins)} StepCoins Gift!",
                                    style = MonoMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = theme.accentColor
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(2.dp))

                    Button(
                        onClick = onActionClick,
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = theme.buttonBg,
                            contentColor = theme.buttonFg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = if (popup.bonusCoins > 0 && !isAdminPreview) {
                                "Claim +${nf.format(popup.bonusCoins)} Coins & ${popup.ctaLabel}"
                            } else {
                                popup.ctaLabel
                            },
                            fontFamily = OutfitFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

/**
 * Full-screen maintenance shield shown ONLY to non-admin users when Maintenance Mode is enabled
 * in the Admin Control Center. Admins bypass this screen automatically.
 */
@Composable
fun MaintenanceModeOverlay(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF140D0B), Color(0xFF2B1214), Color(0xFF120C0A))
                )
            )
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF211614),
            border = BorderStroke(1.5.dp, Color(0xFFF4CA64).copy(alpha = 0.7f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(Color(0x33F4CA64))
                        .border(1.5.dp, Color(0xFFF4CA64), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Construction,
                        contentDescription = null,
                        tint = Color(0xFFF4CA64),
                        modifier = Modifier.size(38.dp)
                    )
                }

                Surface(
                    shape = FullRoundedShape,
                    color = Color(0x33F4CA64),
                    border = BorderStroke(1.dp, Color(0xFFF4CA64))
                ) {
                    Text(
                        text = "PITCH MAINTENANCE",
                        style = MonoSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFCE39D),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "StepBall is Upgrading",
                    fontFamily = OutfitFont,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = message.ifBlank { "We're deploying fresh football trivia & improvements. Check back in a few minutes!" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.84f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

/**
 * Full-screen Account Suspended shield shown in real time if an admin bans an account.
 */
@Composable
fun AccountSuspendedOverlay(
    reason: String,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF1A0709), Color(0xFF33090E), Color(0xFF140507))
                )
            )
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF240B0E),
            border = BorderStroke(1.5.dp, Color(0xFFF87171)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Surface(
                    shape = FullRoundedShape,
                    color = Color(0x33F87171),
                    border = BorderStroke(1.dp, Color(0xFFF87171))
                ) {
                    Text(
                        text = "ACCOUNT SUSPENDED",
                        style = MonoSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFFECACA),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Text(
                    text = "Access Restricted",
                    fontFamily = OutfitFont,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = reason.ifBlank { "Your account has been suspended by a StepBall administrator." },
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.86f),
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = onSignOutClick,
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFF87171),
                        contentColor = Color(0xFF2B0407)
                    ),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text("Sign Out", fontFamily = OutfitFont, fontWeight = FontWeight.ExtraBold)
                }
            }
        }
    }
}

/**
 * Custom styled popup displayed whenever a user taps a game mode or section locked by the Admin.
 * Shows the game title, animated padlock crest, and the admin's custom lock message.
 * Admins also see a secondary "Admin Bypass" button so they can both test the lock popup and still enter!
 */
@Composable
fun GameLockedPopup(
    title: String,
    message: String,
    isAdmin: Boolean = false,
    onAdminBypass: (() -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val scale = remember { Animatable(0.84f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(title, message) {
        launch { alpha.animateTo(1f, tween(200)) }
        launch {
            scale.animateTo(
                1f,
                spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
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
                .background(Color.Black.copy(alpha = 0.76f))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        scaleX = scale.value
                        scaleY = scale.value
                        this.alpha = alpha.value
                    }
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF240A0E), Color(0xFF420C14), Color(0xFF1A070A))
                        )
                    )
                    .border(1.6.dp, Color(0xFFF4CA64).copy(alpha = 0.85f), RoundedCornerShape(28.dp))
                    .padding(22.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = FullRoundedShape,
                            color = Color(0x33F87171),
                            border = BorderStroke(1.dp, Color(0xFFF87171))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFFFECACA),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "GAME LOCKED",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFFFECACA),
                                    letterSpacing = 0.8.sp
                                )
                            }
                        }

                        Surface(
                            onClick = onDismiss,
                            shape = CircleShape,
                            color = Color.White.copy(alpha = 0.14f),
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close",
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0x55F4CA64), Color(0x28F87171), Color.Transparent)
                                )
                            )
                            .border(1.8.dp, Color(0xFFF4CA64), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = Color(0xFFFCE39D),
                            modifier = Modifier.size(34.dp)
                        )
                    }

                    Text(
                        text = title,
                        fontFamily = OutfitFont,
                        fontSize = 23.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.Black.copy(alpha = 0.30f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.14f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = message.ifBlank { "This game mode is temporarily locked by the StepBall team. Check back soon!" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.90f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        shape = FullRoundedShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFF4CA64),
                            contentColor = Color(0xFF1F1303)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "Got it",
                            fontFamily = OutfitFont,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    if (isAdmin && onAdminBypass != null) {
                        Surface(
                            onClick = onAdminBypass,
                            shape = FullRoundedShape,
                            color = Color.White.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, Color(0xFFF4CA64).copy(alpha = 0.55f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 10.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Shield,
                                    contentDescription = null,
                                    tint = Color(0xFFFCE39D),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Admin Bypass • Enter Anyway",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.Bold,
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
