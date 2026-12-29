package com.stepan.stepball.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary95


@Composable
fun StreakBadge(
    streakDays: Int,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier = modifier,
        shape = FullRoundedShape,
        color = Secondary95,
        border = BorderStroke(1.dp, OutlineVariant)
    ){
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (streakDays > 0) {
                RedOrangeFireObject(size = 16.dp)
            } else {
                Icon(
                    imageVector = Icons.Rounded.LocalFireDepartment,
                    contentDescription = "Streak",
                    tint = Secondary.copy(alpha = 0.55f),
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = "${streakDays}d streak",
                style = MonoSmall,
                color = OnSurface
            )
        }
    }
}