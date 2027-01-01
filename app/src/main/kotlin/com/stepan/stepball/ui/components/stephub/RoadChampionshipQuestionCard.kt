package com.stepan.stepball.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Stadium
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.R
import com.stepan.stepball.data.RoadQuestionVisual
import com.stepan.stepball.data.RoadStageQuestion
import com.stepan.stepball.data.RoadStageTier
import com.stepan.stepball.data.RoadThemePack
import com.stepan.stepball.data.RoadToFinalRepository
import com.stepan.stepball.model.JerseyPattern
import com.stepan.stepball.model.JerseyStyle
import com.stepan.stepball.model.LineupPlayer
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoMedium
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
import com.stepan.stepball.ui.theme.SplineSansMonoFont
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95

/**
 * Championship-grade question card for StepHub's Road to the Final.
 * Preserves the authentic rich visual format of every original game mode (Pitch XI, Jersey Kit,
 * Transfer Ticket, Broadcast Scoreboard, Career Timeline, Scout Dossier, Stadium Spec, Impostor Grid)
 * upgraded with StepHub's gold/crimson/emerald matchday presentation.
 */
@Composable
fun RoadChampionshipQuestionCard(
    question: RoadStageQuestion,
    theme: RoadThemePack,
    tier: RoadStageTier,
    revealAnswer: Boolean,
    selectedOption: String?,
    modifier: Modifier = Modifier
) {
    val cardShape = RoundedCornerShape(24.dp)
    val formatTag = question.visual?.formatBadge ?: if (tier == RoadStageTier.FINAL) "CHAMPIONSHIP FINAL" else "MATCHDAY TRIVIA"
    val headerGradient = when (tier) {
        RoadStageTier.FINAL -> listOf(Color(0xFF4A0613), Color(0xFF8C0B23), Color(0xFFB57614))
        RoadStageTier.SEMI_FINAL -> listOf(Color(0xFF5A0817), Color(0xFF950A1A), Color(0xFF005629))
        else -> listOf(Color(0xFF6E071B), Color(0xFF950A1A), Color(0xFF005C28))
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(10.dp, cardShape, ambientColor = Color(0xFFC68A1E).copy(alpha = 0.25f)),
        shape = cardShape,
        color = SurfaceContainerLowest,
        border = BorderStroke(
            width = 1.4.dp,
            brush = Brush.linearGradient(listOf(Color(0xFFF4CA64), Color(0xFFE2BEBC), Color(0xFFC68A1E)))
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Premium Matchday Broadcast Ribbon Header
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(headerGradient))
                    .padding(horizontal = 14.dp, vertical = 10.dp)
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
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = Color(0xFFFCE39D),
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = formatTag,
                            style = MonoSmall,
                            color = Color(0xFFFCE39D),
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "• ${theme.venueTag}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Surface(
                        shape = FullRoundedShape,
                        color = Color.Black.copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, Color(0xFFFCE39D).copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "+${RoadToFinalRepository.TROPHIES_PER_CORRECT_ANSWER} 🏆",
                            style = MonoSmall,
                            color = Color(0xFFFCE39D),
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            // Question Body (adapts cleanly to every original format!)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(AppSpacing.GutterLg),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
            ) {
                when (val visual = question.visual) {
                    null -> {
                        // Classic & Championship Final Spotlight Trivia
                        Text(
                            text = question.prompt,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnSurface
                        )
                    }

                    is RoadQuestionVisual.PlayerDossier -> {
                        val q = visual.question
                        Text(
                            text = "Scout Dossier — Identify the Footballer",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RoadSpecTile("NATIONALITY", q.nationality, Modifier.weight(1f))
                                RoadSpecTile("POSITION", q.position, Modifier.weight(1f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RoadSpecTile("LEAGUE", q.league, Modifier.weight(1.2f))
                                RoadSpecTile("AGE", q.age, Modifier.weight(0.8f))
                            }
                            RoadSpecTile("HONOURS / TROPHIES", q.trophies, Modifier.fillMaxWidth(), goldHighlight = true)
                        }
                    }

                    is RoadQuestionVisual.StadiumCard -> {
                        val q = visual.question
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Rounded.Stadium, contentDescription = null, tint = Primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Which Iconic Stadium Is This?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            RoadSpecTile("NICKNAME", "“${q.nickname}”", Modifier.fillMaxWidth(), goldHighlight = true)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RoadSpecTile("LEAGUE", q.league, Modifier.weight(1f))
                                RoadSpecTile("CAPACITY", q.capacity, Modifier.weight(1f))
                            }
                            RoadSpecTile("OPENED", q.opened, Modifier.fillMaxWidth())
                        }
                    }

                    is RoadQuestionVisual.CareerTimeline -> {
                        val q = visual.question
                        val careerScroll = rememberScrollState()
                        val consumeOuter = remember(careerScroll) {
                            object : NestedScrollConnection {
                                override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                                    // Only absorb leftover scroll when the inner timeline actually scrolled in that direction
                                    val innerMoving = (available.y < 0f && careerScroll.canScrollForward) ||
                                        (available.y > 0f && careerScroll.canScrollBackward)
                                    return if (innerMoving) Offset(0f, available.y) else Offset.Zero
                                }
                                override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                                    val innerMoving = (available.y < 0f && careerScroll.canScrollForward) ||
                                        (available.y > 0f && careerScroll.canScrollBackward)
                                    return if (innerMoving) Velocity(0f, available.y) else Velocity.Zero
                                }
                            }
                        }
                        LaunchedEffect(question.id) { careerScroll.scrollTo(0) }

                        Text(
                            text = "Trace the Career Path",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 210.dp)
                                .nestedScroll(consumeOuter)
                                .verticalScroll(careerScroll),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            q.stops.forEachIndexed { idx, stop ->
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (idx == q.stops.lastIndex) Color(0xFFFFF6E5) else SurfaceContainerLow,
                                    border = BorderStroke(
                                        1.dp,
                                        if (idx == q.stops.lastIndex) Color(0xFFE6C27A) else OutlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                                    .size(22.dp)
                                                    .clip(CircleShape)
                                                    .background(if (idx == q.stops.lastIndex) Color(0xFFC68A1E) else Primary),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = "${idx + 1}",
                                                    style = MonoSmall,
                                                    color = Color.White,
                                                    fontSize = 10.sp
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = stop.club,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    color = OnSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = stop.country,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = OnSurfaceVariant,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stop.years,
                                            style = MonoSmall,
                                            color = Secondary10
                                        )
                                    }
                                }
                            }
                        }
                        if (q.stops.size > 3) {
                            Text(
                                text = "Scroll timeline (${q.stops.size} clubs)",
                                style = MaterialTheme.typography.labelSmall,
                                color = OnSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    is RoadQuestionVisual.JerseyNumber -> {
                        val q = visual.question
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Which shirt number did ${q.playerShortName} wear?",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                shape = FullRoundedShape,
                                color = Secondary95,
                                border = BorderStroke(1.dp, SecondaryContainer)
                            ) {
                                Text(
                                    text = "${q.club} • ${q.season}",
                                    style = MonoSmall,
                                    color = Secondary10,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            RoadJerseyCanvas(
                                kit = q.jerseyStyle,
                                numberText = if (revealAnswer) q.correctNumber.toString() else "?",
                                width = 120.dp,
                                height = 108.dp,
                                fontSizeSp = 30f,
                                isHiddenMissing = !revealAnswer,
                                isRevealedMissing = revealAnswer
                            )
                        }
                    }

                    is RoadQuestionVisual.MissingXiPitch -> {
                        val q = visual.question
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = q.matchTitle,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${q.competitionBadge} • ${q.subtitle}",
                                style = MonoSmall,
                                color = Secondary,
                                textAlign = TextAlign.Center
                            )
                            val isFiveRow = q.rows.size >= 5
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .border(1.5.dp, Color(0xFFE6C27A), RoundedCornerShape(18.dp))
                                    .background(Color(0xFF0A3A20))
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.pitch),
                                    contentDescription = "Football pitch",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(Color(0xFF00210C).copy(alpha = 0.24f))
                                )
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 10.dp, horizontal = 4.dp),
                                    verticalArrangement = Arrangement.spacedBy(if (isFiveRow) 8.dp else 14.dp)
                                ) {
                                    q.rows.forEachIndexed { rowIdx, rowPlayers ->
                                        val kit = if (rowIdx == 0) q.goalkeeperKit else q.outfieldKit
                                        val maxPillWidth = if (rowPlayers.size <= 2) 118.dp else if (rowPlayers.size == 3) 92.dp else 72.dp
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            rowPlayers.forEach { player: LineupPlayer ->
                                                val hiddenMissing = player.isMissing && !revealAnswer
                                                val revealedMissing = player.isMissing && revealAnswer
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    modifier = Modifier.widthIn(min = 48.dp, max = maxPillWidth)
                                                ) {
                                                    RoadJerseyCanvas(
                                                        kit = kit,
                                                        numberText = if (hiddenMissing) "?" else player.number.toString(),
                                                        width = if (isFiveRow) 28.dp else 32.dp,
                                                        height = if (isFiveRow) 25.dp else 29.dp,
                                                        fontSizeSp = 9f,
                                                        isHiddenMissing = hiddenMissing,
                                                        isRevealedMissing = revealedMissing
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(5.dp),
                                                        color = when {
                                                            hiddenMissing -> Color(0xFFF4CA64)
                                                            revealedMissing -> Tertiary
                                                            else -> Color(0xFF00210C).copy(alpha = 0.84f)
                                                        },
                                                        modifier = Modifier.padding(top = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = if (hiddenMissing) "???" else player.shortName,
                                                            fontSize = 9.5.sp,
                                                            lineHeight = 12.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (hiddenMissing) Color(0xFF2B1800) else Color.White,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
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

                    is RoadQuestionVisual.TransferTicket -> {
                        val q = visual.question
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = q.playerName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "${q.position} • ${q.windowLabel} ${q.year}",
                                style = MonoSmall,
                                color = Secondary
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF1F1B1A), Color(0xFF3A1A1E), Color(0xFF1F1B1A))
                                        )
                                    )
                                    .border(1.2.dp, Color(0xFFF4CA64).copy(alpha = 0.65f), RoundedCornerShape(18.dp))
                                    .padding(horizontal = 14.dp, vertical = 14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(q.fromClubCode, style = MonoMedium, color = Color(0xFFFCE39D))
                                        Text(
                                            text = q.fromClub,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = Color(0xFFF4CA64),
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Surface(
                                            shape = FullRoundedShape,
                                            color = if (revealAnswer) Tertiary else Color(0xFFF4CA64)
                                        ) {
                                            Text(
                                                text = if (revealAnswer) q.confirmedFeeLabel else "€ ??? M",
                                                style = MonoSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (revealAnswer) Color.White else Color(0xFF2B1800),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(q.toClubCode, style = MonoMedium, color = Color(0xFFFCE39D))
                                        Text(
                                            text = q.toClub,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }

                    is RoadQuestionVisual.ScoreboardMatch -> {
                        val q = visual.question
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF131520), Color(0xFF251118), Color(0xFF0E291A))
                                        )
                                    )
                                    .border(1.4.dp, Color(0xFFF4CA64).copy(alpha = 0.7f), RoundedCornerShape(18.dp))
                                    .padding(14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "${q.competition.uppercase()} • ${q.stage.uppercase()} • ${q.year}",
                                        style = MonoSmall,
                                        color = Color(0xFFFCE39D),
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(q.homeAccentColor))
                                                    .border(1.5.dp, Color.White.copy(alpha = 0.75f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = q.homeCode,
                                                    style = MonoSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = q.homeTeam,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (revealAnswer) Tertiary else Color.Black.copy(alpha = 0.5f),
                                            border = BorderStroke(1.2.dp, Color(0xFFFCE39D))
                                        ) {
                                            Text(
                                                text = if (revealAnswer) q.correctScore else "? - ?",
                                                fontFamily = OutfitFont,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 24.sp,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }

                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(q.awayAccentColor))
                                                    .border(1.5.dp, Color.White.copy(alpha = 0.75f), CircleShape),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = q.awayCode,
                                                    style = MonoSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(4.dp))
                                            Text(
                                                text = q.awayTeam,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }

                                    Text(
                                        text = "${q.venue} • ${q.clue}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.82f),
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    is RoadQuestionVisual.ImpostorGrid -> {
                        val q = visual.question
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Three share a hidden link — spot the Impostor!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = OnSurface,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = Secondary95,
                                border = BorderStroke(1.dp, SecondaryContainer)
                            ) {
                                Text(
                                    text = if (revealAnswer) "Connection: ${q.connectionTitle}" else "Clue: ${q.clue}",
                                    style = MonoSmall,
                                    color = Secondary10,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            q.candidates.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    pair.forEach { cand ->
                                        val isImp = cand.isImpostor
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(14.dp),
                                            color = when {
                                                revealAnswer && isImp -> Primary95
                                                revealAnswer && !isImp -> Tertiary95
                                                else -> SurfaceContainerLow
                                            },
                                            border = BorderStroke(
                                                1.dp,
                                                when {
                                                    revealAnswer && isImp -> Primary
                                                    revealAnswer && !isImp -> Tertiary
                                                    else -> OutlineVariant
                                                }
                                            )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(if (revealAnswer && isImp) Primary else Color(0xFF2B2420)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(cand.initials, style = MonoSmall, color = Color.White, fontSize = 10.sp)
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = cand.shortName,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = OnSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = cand.subtitle,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = OnSurfaceVariant,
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
                    }
                }

                // Animated Post-Answer Fact Insight Banner
                AnimatedVisibility(
                    visible = revealAnswer,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val isRight = selectedOption == question.correctAnswer
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (isRight) Tertiary95 else Primary95,
                        border = BorderStroke(1.2.dp, if (isRight) Tertiary else Primary)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = if (isRight) Tertiary else Primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = question.factNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (isRight) Tertiary10 else Primary10
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RoadSpecTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    goldHighlight: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (goldHighlight) Color(0xFFFFF6E5) else SurfaceContainerLow,
        border = BorderStroke(1.dp, if (goldHighlight) Color(0xFFE6C27A) else OutlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                style = MonoSmall,
                fontSize = 10.sp,
                color = if (goldHighlight) Secondary else OnSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = OnSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RoadJerseyCanvas(
    kit: JerseyStyle,
    numberText: String,
    width: Dp,
    height: Dp,
    fontSizeSp: Float,
    isHiddenMissing: Boolean,
    isRevealedMissing: Boolean
) {
    val primary = if (isHiddenMissing) Color(0xFFC68A1E) else Color(kit.primaryColor)
    val secondary = if (isHiddenMissing) Color(0xFF8F4E00) else Color(kit.secondaryColor)
    val trim = if (isRevealedMissing) Tertiary else if (isHiddenMissing) Color(0xFFFCE39D) else Color(kit.trimColor)
    val textColor = if (isHiddenMissing) Color.White else Color(kit.textColor)

    Box(
        modifier = Modifier.size(width = width, height = height),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val jerseyPath = Path().apply {
                moveTo(w * 0.34f, h * 0.08f)
                lineTo(w * 0.66f, h * 0.08f)
                lineTo(w * 0.94f, h * 0.28f)
                lineTo(w * 0.82f, h * 0.50f)
                lineTo(w * 0.72f, h * 0.44f)
                lineTo(w * 0.72f, h * 0.94f)
                lineTo(w * 0.28f, h * 0.94f)
                lineTo(w * 0.28f, h * 0.44f)
                lineTo(w * 0.18f, h * 0.50f)
                lineTo(w * 0.06f, h * 0.28f)
                close()
            }

            clipPath(jerseyPath) {
                drawRect(color = primary)
                if (!isHiddenMissing) {
                    when (kit.pattern) {
                        JerseyPattern.SOLID -> Unit
                        JerseyPattern.VERTICAL_STRIPES -> {
                            val stripeW = w * 0.12f
                            var x = w * 0.14f
                            while (x < w) {
                                drawRect(secondary, Offset(x, 0f), Size(stripeW, h))
                                x += stripeW * 2f
                            }
                        }
                        JerseyPattern.HORIZONTAL_HOOPS -> {
                            val hoopH = h * 0.16f
                            var y = h * 0.18f
                            while (y < h) {
                                drawRect(secondary, Offset(0f, y), Size(w, hoopH))
                                y += hoopH * 2f
                            }
                        }
                        JerseyPattern.CENTER_STRIPE -> {
                            drawRect(secondary, Offset(w * 0.40f, 0f), Size(w * 0.20f, h))
                        }
                        JerseyPattern.DIAGONAL_SASH -> {
                            val sash = Path().apply {
                                moveTo(w * 0.18f, 0f)
                                lineTo(w * 0.38f, 0f)
                                lineTo(w * 0.82f, h)
                                lineTo(w * 0.62f, h)
                                close()
                            }
                            drawPath(sash, color = secondary)
                        }
                        JerseyPattern.RAGLAN_SLEEVES -> {
                            drawRect(secondary, Offset(0f, 0f), Size(w * 0.28f, h * 0.55f))
                            drawRect(secondary, Offset(w * 0.72f, 0f), Size(w * 0.28f, h * 0.55f))
                        }
                        JerseyPattern.HALVED -> {
                            drawRect(secondary, Offset(w * 0.5f, 0f), Size(w * 0.5f, h))
                        }
                    }
                }
            }

            drawPath(
                path = jerseyPath,
                color = trim,
                style = Stroke(width = 2.dp.toPx(), join = StrokeJoin.Round, cap = StrokeCap.Round)
            )
            // Collar detail
            val collar = Path().apply {
                moveTo(w * 0.36f, h * 0.08f)
                quadraticTo(w * 0.50f, h * 0.20f, w * 0.64f, h * 0.08f)
            }
            drawPath(collar, color = trim, style = Stroke(width = 2.4.dp.toPx(), cap = StrokeCap.Round))
        }

        Text(
            text = numberText,
            fontFamily = SplineSansMonoFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = fontSizeSp.sp,
            color = textColor,
            modifier = Modifier.padding(top = height * 0.14f)
        )
    }
}
