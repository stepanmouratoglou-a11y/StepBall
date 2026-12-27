package com.stepan.stepball.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.stepan.stepball.data.rememberUserAvatarBitmap

private val OnlineDotGreen = Color(0xFF22C55E)

/**
 * Reusable circular player avatar that renders the user's synced profile photo
 * (via direct [photoData] or cached Firestore lookup by [uid]) and falls back to crisp initials.
 * Optionally renders a live green online indicator dot at the bottom-right corner.
 */
@Composable
fun PlayerAvatar(
    initials: String,
    backgroundColor: Color,
    contentColor: Color,
    modifier: Modifier = Modifier,
    uid: String? = null,
    photoData: String? = null,
    size: Dp = 40.dp,
    borderColor: Color? = null,
    borderWidth: Dp = 1.dp,
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    showOnlineIndicator: Boolean = false,
    isOnline: Boolean = false
) {
    val avatarBitmap by rememberUserAvatarBitmap(uid = uid, photoData = photoData)

    val borderModifier = if (borderColor != null) {
        Modifier.border(borderWidth, borderColor, CircleShape)
    } else {
        Modifier
    }

    Box(modifier = modifier.size(size)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(backgroundColor)
                .then(borderModifier),
            contentAlignment = Alignment.Center
        ) {
            val bmp = avatarBitmap
            if (bmp != null) {
                Image(
                    bitmap = bmp,
                    contentDescription = "Profile photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = initials.ifBlank { "?" },
                    style = textStyle,
                    fontWeight = FontWeight.Bold,
                    color = contentColor
                )
            }
        }

        if (showOnlineIndicator && isOnline) {
            val dotSize = (size.value * 0.28f).coerceIn(10f, 16f).dp
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(OnlineDotGreen)
                    .border(2.dp, Color.White, CircleShape)
            )
        }
    }
}
