package com.stepan.stepball.ui.components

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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardUtility
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutfitFont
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

/**
 * Displays a player's Top 3 pinned StepCards showcase + active Captain perk strip
 * right under Season Stats on both your Profile and Friends' Public Profiles.
 */
@Composable
fun ProfileCardShowcaseSection(
    showcaseCards: List<StepCard>,
    captainCard: StepCard?,
    ownedCards: List<StepCard> = emptyList(),
    pinnedCardIds: List<Int> = emptyList(),
    canEdit: Boolean = false,
    onSetCaptain: ((Int?) -> Unit)? = null,
    onTogglePin: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var showManagerDialog by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Card showcase",
                style = MaterialTheme.typography.headlineMedium,
                color = OnSurface
            )

            if (canEdit && ownedCards.isNotEmpty()) {
                Surface(
                    modifier = Modifier
                        .clip(FullRoundedShape)
                        .clickable { showManagerDialog = true },
                    shape = FullRoundedShape,
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Edit showcase & captain",
                            tint = Primary,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Captain & Pins",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Active Captain Perk Strip (when a Captain is equipped)
        captainCard?.let { cap ->
            val perk = remember(cap) { StepCardUtility.captainPerkFor(cap) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Brush.horizontalGradient(cap.rarity.gradientColors))
                    .border(1.2.dp, cap.rarity.borderColor, RoundedCornerShape(16.dp))
                    .then(
                        if (canEdit && ownedCards.isNotEmpty()) {
                            Modifier.clickable { showManagerDialog = true }
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 12.dp, vertical = 9.dp)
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
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF4CA64)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "C",
                                fontFamily = OutfitFont,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 14.sp,
                                color = Color(0xFF2B1800)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Captain: ${cap.shortName} (${cap.ovr} ${cap.position})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = perk.summaryText,
                                style = MonoSmall,
                                color = Color(0xFFFCE39D),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFFCE39D),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        // Top 3 Rarest / Pinned Cards Row
        if (showcaseCards.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = SurfaceContainerLowest,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(AppSpacing.GutterLg),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Primary95)
                            .border(1.dp, OutlineVariant, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Style,
                            contentDescription = null,
                            tint = Primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "No StepCards pinned yet",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        Text(
                            text = "Open your Free Daily Pack in StepHub to showcase your Top 3 cards & equip a Captain!",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (slot in 0 until StepCardUtility.MAX_PINNED_CARDS) {
                    val card = showcaseCards.getOrNull(slot)
                    if (card != null) {
                        MiniShowcaseStepCard(
                            card = card,
                            isCaptain = captainCard?.id == card.id,
                            onClick = if (canEdit && ownedCards.isNotEmpty()) {
                                { showManagerDialog = true }
                            } else null,
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(136.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(SurfaceContainerLow)
                                .border(1.dp, OutlineVariant, RoundedCornerShape(18.dp))
                                .then(
                                    if (canEdit && ownedCards.isNotEmpty()) {
                                        Modifier.clickable { showManagerDialog = true }
                                    } else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = null,
                                    tint = OnSurfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Slot ${slot + 1}",
                                    style = MonoSmall,
                                    color = OnSurfaceVariant.copy(alpha = 0.6f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showManagerDialog && canEdit && onSetCaptain != null && onTogglePin != null) {
        CardShowcaseManagerDialog(
            ownedCards = ownedCards,
            captainCardId = captainCard?.id,
            pinnedCardIds = pinnedCardIds,
            onSetCaptain = onSetCaptain,
            onTogglePin = onTogglePin,
            onDismiss = { showManagerDialog = false }
        )
    }
}

@Composable
private fun MiniShowcaseStepCard(
    card: StepCard,
    isCaptain: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .height(136.dp)
            .shadow(6.dp, cardShape, ambientColor = card.rarity.gradientColors.first().copy(alpha = 0.45f))
            .clip(cardShape)
            .background(Brush.linearGradient(card.rarity.gradientColors))
            .border(
                width = if (isCaptain) 2.dp else 1.2.dp,
                color = if (isCaptain) Color(0xFFFCE39D) else card.rarity.borderColor,
                shape = cardShape
            )
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 8.dp, vertical = 9.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        text = "${card.ovr}",
                        fontFamily = OutfitFont,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 20.sp,
                        lineHeight = 20.sp,
                        color = Color.White
                    )
                    Text(
                        text = card.position,
                        style = MonoSmall,
                        fontSize = 10.sp,
                        color = card.rarity.accentColor
                    )
                }

                if (isCaptain) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFF4CA64)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "C",
                            fontFamily = OutfitFont,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp,
                            color = Color(0xFF2B1800)
                        )
                    }
                } else {
                    Text(
                        text = card.nationCode,
                        style = MonoSmall,
                        fontSize = 9.sp,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Compact Jersey Emblem
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.25f))
                    .border(1.dp, card.rarity.borderColor.copy(alpha = 0.65f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = card.shirtNumber?.toString() ?: card.initials,
                    fontFamily = OutfitFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = card.shortName,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = card.rarity.label,
                style = MonoSmall,
                fontSize = 9.sp,
                color = card.rarity.accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CardShowcaseManagerDialog(
    ownedCards: List<StepCard>,
    captainCardId: Int?,
    pinnedCardIds: List<Int>,
    onSetCaptain: (Int?) -> Unit,
    onTogglePin: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(ownedCards, query) {
        val q = query.trim().lowercase()
        ownedCards
            .sortedWith(compareByDescending<StepCard> { it.ovr }.thenBy { it.name })
            .filter { c ->
                q.isBlank() ||
                    c.name.lowercase().contains(q) ||
                    c.club.lowercase().contains(q) ||
                    c.position.lowercase().contains(q)
            }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .heightIn(max = 640.dp),
            shape = RoundedCornerShape(26.dp),
            color = SurfaceContainerLowest,
            border = BorderStroke(1.2.dp, OutlineVariant)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Captain & Top 3 Showcase",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnSurface
                        )
                        Text(
                            text = "Equip a Captain for +5%–10% XP & avatar frame • Pin up to 3 cards",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                    Surface(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss),
                        shape = CircleShape,
                        color = SurfaceContainerLow
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close", modifier = Modifier.size(18.dp))
                        }
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    placeholder = { Text("Search your Binder...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceContainerLow,
                        unfocusedContainerColor = SurfaceContainerLow,
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = OutlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    items(filtered.size) { idx ->
                        val card = filtered[idx]
                        val isCap = card.id == captainCardId
                        val isPinned = card.id in pinnedCardIds
                        val perk = StepCardUtility.captainPerkFor(card)

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            color = SurfaceContainerLow,
                            border = BorderStroke(
                                1.dp,
                                when {
                                    isCap -> Color(0xFFC68A1E)
                                    isPinned -> Tertiary.copy(alpha = 0.6f)
                                    else -> OutlineVariant
                                }
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(11.dp))
                                            .background(Brush.linearGradient(card.rarity.gradientColors)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "${card.ovr}",
                                            fontFamily = OutfitFont,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 15.sp,
                                            color = Color.White
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = card.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = OnSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${card.position} • ${perk.summaryText}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = OnSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        modifier = Modifier
                                            .clip(FullRoundedShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                                onSetCaptain(if (isCap) null else card.id)
                                            },
                                        shape = FullRoundedShape,
                                        color = if (isCap) Color(0xFFF4CA64) else Secondary95,
                                        border = BorderStroke(1.dp, SecondaryContainer)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = "Set Captain",
                                                tint = Secondary10,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = if (isCap) "Cap" else "Cap",
                                                style = MonoSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Secondary10,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                        }
                                    }

                                    Surface(
                                        modifier = Modifier
                                            .clip(FullRoundedShape)
                                            .clickable {
                                                haptic.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                                onTogglePin(card.id)
                                            },
                                        shape = FullRoundedShape,
                                        color = if (isPinned) Tertiary else Primary95,
                                        border = BorderStroke(1.dp, if (isPinned) Tertiary else OutlineVariant)
                                    ) {
                                        Text(
                                            text = if (isPinned) "Pinned" else "Pin",
                                            style = MonoSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isPinned) Color.White else Primary10,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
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
