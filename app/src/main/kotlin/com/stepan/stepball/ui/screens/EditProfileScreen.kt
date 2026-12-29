package com.stepan.stepball.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.stepan.stepball.data.ProfileImageStorage
import com.stepan.stepball.data.rememberProfileImageBitmap
import com.stepan.stepball.model.BannerTheme
import com.stepan.stepball.model.UserProfile
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import kotlinx.coroutines.launch

@Composable
fun EditProfileScreen(
    initialProfile: UserProfile,
    currentLevel: Int,
    onSave: (UserProfile) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var displayName by remember(initialProfile) { mutableStateOf(initialProfile.displayName) }
    var initials by remember(initialProfile) { mutableStateOf(initialProfile.initials) }
    var username by remember(initialProfile) {
        mutableStateOf(initialProfile.username.trim().removePrefix("@"))
    }
    var playerTitle by remember(initialProfile) { mutableStateOf(initialProfile.playerTitle) }
    var favoriteClub by remember(initialProfile) { mutableStateOf(initialProfile.favoriteClub) }
    var bio by remember(initialProfile) { mutableStateOf(initialProfile.bio) }
    var bannerTheme by remember(initialProfile) { mutableStateOf(initialProfile.bannerTheme) }
    var profilePhotoPath by remember(initialProfile) { mutableStateOf(initialProfile.profilePhotoPath) }
    var bannerImagePath by remember(initialProfile) { mutableStateOf(initialProfile.bannerImagePath) }
    var pendingProfilePhotoUri by remember(initialProfile) { mutableStateOf<Uri?>(null) }
    var pendingBannerImageUri by remember(initialProfile) { mutableStateOf<Uri?>(null) }
    var isSaving by remember { mutableStateOf(false) }
    var showExitConfirmDialog by remember { mutableStateOf(false) }
    var showOnLeaderboard by remember(initialProfile) { mutableStateOf(initialProfile.showOnLeaderboard) }
    var publicProfile by remember(initialProfile) { mutableStateOf(initialProfile.publicProfile) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    fun saveProfileChanges() {
        if (isSaving) return
        val pendingAvatar = pendingProfilePhotoUri
        val pendingBanner = pendingBannerImageUri
        isSaving = true
        scope.launch {
            val savedAvatarPath = if (pendingAvatar != null) {
                val result = ProfileImageStorage.saveProfilePhoto(
                    context = context,
                    sourceUri = pendingAvatar,
                    previousPath = initialProfile.profilePhotoPath
                )
                if (result == null) {
                    Toast.makeText(
                        context,
                        "Could not save profile photo",
                        Toast.LENGTH_SHORT
                    ).show()
                    profilePhotoPath
                } else {
                    result
                }
            } else {
                profilePhotoPath
            }

            val savedBannerPath = if (pendingBanner != null) {
                val result = ProfileImageStorage.saveBannerImage(
                    context = context,
                    sourceUri = pendingBanner,
                    previousPath = initialProfile.bannerImagePath
                )
                if (result == null) {
                    Toast.makeText(
                        context,
                        "Could not save banner image",
                        Toast.LENGTH_SHORT
                    ).show()
                    bannerImagePath
                } else {
                    result
                }
            } else {
                if (bannerImagePath == null && initialProfile.bannerImagePath != null) {
                    ProfileImageStorage.deleteIfManaged(context, initialProfile.bannerImagePath)
                }
                bannerImagePath
            }

            isSaving = false
            onSave(
                UserProfile(
                    displayName = displayName,
                    initials = initials,
                    username = username,
                    playerTitle = playerTitle,
                    favoriteClub = favoriteClub,
                    bio = bio,
                    bannerTheme = bannerTheme,
                    profilePhotoPath = savedAvatarPath,
                    bannerImagePath = savedBannerPath,
                    showOnLeaderboard = showOnLeaderboard,
                    publicProfile = publicProfile
                )
            )
        }
    }

    BackHandler(enabled = !isSaving) {
        showExitConfirmDialog = true
    }

    val bannerPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingBannerImageUri = uri
        }
    }

    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            pendingProfilePhotoUri = uri
        }
    }

    val bannerBitmap by rememberProfileImageBitmap(
        path = bannerImagePath,
        pendingUri = pendingBannerImageUri,
        maxDimension = 1280
    )
    val avatarBitmap by rememberProfileImageBitmap(
        path = profilePhotoPath,
        pendingUri = pendingProfilePhotoUri,
        maxDimension = 512
    )

    val activeBannerColor = when (bannerTheme) {
        BannerTheme.CRIMSON -> Primary
        BannerTheme.PITCH -> Tertiary
        BannerTheme.AMBER -> Secondary
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8F6))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        // 1. Top Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.GutterLg, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .clickable(enabled = !isSaving) { showExitConfirmDialog = true },
                shape = CircleShape,
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back",
                        tint = OnSurface,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = "Edit profile",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = OnSurface,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 40.dp)
            )
        }

        // 2. Scrollable Body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.GutterLg),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // --- Appearance Section ---
            Text(
                text = "Appearance",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Live preview banner + avatar (non-overlapping layout)
                    Box(modifier = Modifier.fillMaxWidth()) {
                        // 1. Banner (strictly 64.dp tall)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .background(activeBannerColor)
                        ) {
                            bannerBitmap?.let { bitmap ->
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = "Profile banner",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 12.dp, end = 14.dp)
                                    .clip(FullRoundedShape)
                                    .clickable {
                                        bannerPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                shape = FullRoundedShape,
                                color = SurfaceContainerLowest
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = null,
                                        tint = activeBannerColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Change banner",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = OnSurface
                                    )
                                }
                            }
                        }

                        // 2. Single overlapping circular avatar + camera badge
                        Box(
                            modifier = Modifier
                                .padding(start = 16.dp, top = 32.dp)
                                .clickable {
                                    avatarPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                            contentAlignment = Alignment.BottomEnd
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(activeBannerColor)
                                    .border(3.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                val currentAvatarBitmap = avatarBitmap
                                if (currentAvatarBitmap != null) {
                                    Image(
                                        bitmap = currentAvatarBitmap,
                                        contentDescription = "Profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Text(
                                        text = initials.uppercase().take(2).ifBlank { "?" },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                            Surface(
                                modifier = Modifier.size(22.dp),
                                shape = CircleShape,
                                color = SurfaceContainerLowest,
                                border = BorderStroke(1.dp, OutlineVariant)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.PhotoCamera,
                                        contentDescription = "Change profile photo",
                                        tint = activeBannerColor,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }

                        // 3. Name, Title, and Level pill (strictly BELOW the 64.dp banner)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 94.dp, end = 16.dp, top = 72.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayName.ifBlank { "Player" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                                Text(
                                    text = playerTitle.ifBlank { "Rookie" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = OnSurfaceVariant
                                )
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Box(
                                modifier = Modifier
                                    .clip(FullRoundedShape)
                                    .background(Color(0xFFC8FFC8))
                                    .padding(horizontal = 10.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "Lvl. $currentLevel",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                            }
                        }
                    }

                    // Banner theme selector pills
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Banner theme",
                            style = MaterialTheme.typography.labelSmall,
                            color = OnSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BannerTheme.entries.forEach { theme ->
                                val selected = bannerTheme == theme
                                val color = when (theme) {
                                    BannerTheme.CRIMSON -> Primary
                                    BannerTheme.PITCH -> Tertiary
                                    BannerTheme.AMBER -> Secondary
                                }
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .clip(FullRoundedShape)
                                        .clickable {
                                            bannerTheme = theme
                                            pendingBannerImageUri = null
                                            bannerImagePath = null
                                        },
                                    shape = FullRoundedShape,
                                    color = color
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        if (selected) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                        }
                                        Text(
                                            text = theme.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- Player details Section ---
            Text(
                text = "Player details",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProfileInputField(
                            label = "Display name",
                            value = displayName,
                            onValueChange = { displayName = it },
                            placeholder = "Enter display name",
                            modifier = Modifier.weight(2f)
                        )
                        ProfileInputField(
                            label = "Initials",
                            value = initials,
                            onValueChange = { if (it.length <= 2) initials = it.uppercase() },
                            placeholder = "AB",
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    ProfileInputField(
                        label = "Username",
                        value = username,
                        onValueChange = { input ->
                            username = input.removePrefix("@").replace(" ", "").lowercase()
                        },
                        placeholder = "username",
                        prefix = "@"
                    )

                    ProfileInputField(
                        label = "Player title",
                        value = playerTitle,
                        onValueChange = { playerTitle = it },
                        placeholder = "e.g. Rookie"
                    )

                    ProfileInputField(
                        label = "Favorite club",
                        value = favoriteClub,
                        onValueChange = { favoriteClub = it },
                        placeholder = "Your club"
                    )

                    ProfileInputField(
                        label = "Bio",
                        value = bio,
                        onValueChange = { bio = it },
                        placeholder = "Tell us about yourself...",
                        singleLine = false,
                        minHeight = 76
                    )
                }
            }

            // --- Privacy Section ---
            Text(
                text = "Privacy",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    PrivacyToggleRow(
                        title = "Show on leaderboard",
                        subtitle = "Display your streak and XP rank",
                        checked = showOnLeaderboard,
                        onCheckedChange = { showOnLeaderboard = it }
                    )
                    HorizontalDivider(color = OutlineVariant.copy(alpha = 0.5f))
                    PrivacyToggleRow(
                        title = "Public profile",
                        subtitle = "Allow friends to view your stats",
                        checked = publicProfile,
                        onCheckedChange = { publicProfile = it }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        // 3. Bottom Action Bar (Cancel | Save changes)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.GutterLg, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
                    .clip(FullRoundedShape)
                    .clickable(enabled = !isSaving) { showExitConfirmDialog = true },
                shape = FullRoundedShape,
                color = Color(0xFFF5ECEA)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "Cancel",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = OnSurface
                    )
                }
            }

            Button(
                enabled = !isSaving,
                onClick = { saveProfileChanges() },
                shape = FullRoundedShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Primary,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .weight(1f)
                    .height(50.dp)
            ) {
                Text(
                    text = "Save changes",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    if (showExitConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showExitConfirmDialog = false },
            containerColor = SurfaceContainerLowest,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(
                    text = "Save changes?",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            },
            text = {
                Text(
                    text = "Do you want to save your profile changes before leaving?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnSurfaceVariant
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showExitConfirmDialog = false
                        saveProfileChanges()
                    },
                    shape = FullRoundedShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = "Save",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showExitConfirmDialog = false
                        onCancel()
                    }
                ) {
                    Text(
                        text = "Discard",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurfaceVariant
                    )
                }
            }
        )
    }
}

@Composable
private fun ProfileInputField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    prefix: String? = null,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true,
    minHeight: Int = 46,
    textAlign: TextAlign = TextAlign.Start
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = OnSurfaceVariant,
            modifier = Modifier.padding(bottom = 6.dp)
        )
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFFAF2F0),
            border = BorderStroke(1.dp, OutlineVariant.copy(alpha = 0.6f))
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                singleLine = singleLine,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = OnSurface,
                    textAlign = textAlign,
                    fontWeight = if (textAlign == TextAlign.Center) FontWeight.Bold else FontWeight.Normal
                ),
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (!prefix.isNullOrEmpty()) {
                            Text(
                                text = prefix,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = Primary
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            if (value.isEmpty() && placeholder.isNotEmpty()) {
                                Text(
                                    text = placeholder,
                                    style = MaterialTheme.typography.bodyMedium.copy(textAlign = textAlign),
                                    color = OnSurfaceVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            innerTextField()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
                    .height(if (singleLine) 22.dp else minHeight.dp)
            )
        }
    }
}

@Composable
private fun PrivacyToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = OnSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = Tertiary
            )
        )
    }
}