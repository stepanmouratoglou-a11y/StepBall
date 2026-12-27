package com.stepan.stepball.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.SurfaceContainerLowest

@Composable
fun BottomBar(
    selectedTab: Int = 0, // 0 = Home, 1 = Friends, 2 = Profile
    onHomeClick: () -> Unit,
    onFriendsClick: () -> Unit = {},
    onAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.GutterMd)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = FullRoundedShape,
            color = SurfaceContainerLowest,
            border = BorderStroke(1.dp, OutlineVariant),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BottomBarItem(
                    label = "Home",
                    icon = Icons.Rounded.Home,
                    isSelected = selectedTab == 0,
                    onClick = onHomeClick,
                    modifier = Modifier.weight(1f)
                )

                BottomBarItem(
                    label = "Friends",
                    icon = if (selectedTab == 1) Icons.Rounded.Group else Icons.Outlined.Group,
                    isSelected = selectedTab == 1,
                    onClick = onFriendsClick,
                    modifier = Modifier.weight(1f)
                )

                BottomBarItem(
                    label = "Profile",
                    icon = if (selectedTab == 2) Icons.Rounded.Person else Icons.Outlined.PersonOutline,
                    isSelected = selectedTab == 2,
                    onClick = onAccountClick,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun BottomBarItem(
    label: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isSelected) Primary else Color.Transparent
    val contentColor = if (isSelected) Color.White else OnSurfaceVariant

    Row(
        modifier = modifier
            .height(48.dp)
            .clip(FullRoundedShape)
            .background(bgColor)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor
        )
    }
}