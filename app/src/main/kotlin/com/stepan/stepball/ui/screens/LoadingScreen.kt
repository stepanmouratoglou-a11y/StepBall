package com.stepan.stepball.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lightbulb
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.stepan.stepball.R
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.DisplayLgMobile
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary10
import com.stepan.stepball.ui.theme.Secondary
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SurfaceContainerHigh
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import kotlinx.coroutines.delay
import com.stepan.stepball.ui.theme.Surface as SurfaceBg

private const val LOADING_DURATION_MS = 3500

private val matchdayQuotes: List<String> = listOf(
    "\"I learned all about life with a ball at my feet.\" — Ronaldinho",
    "\"Talent without working hard is nothing.\" — Cristiano Ronaldo",
    "\"You have to fight to reach your dream. You have to sacrifice and work hard for it.\" — Lionel Messi",
    "\"Success is no accident. It is hard work, perseverance, learning, and love of what you do.\" — Pelé",
    "\"Football is simple, but it is difficult to play simple.\" — Johan Cruyff",
    "\"Football is a game of mistakes. Whoever makes the fewest mistakes wins.\" — Johan Cruyff",
    "\"Form is temporary, class is permanent.\" — Bill Shankly",
    "\"Some people think football is a matter of life and death. It is much more serious than that.\" — Bill Shankly",
    "\"The more difficult the victory, the greater the happiness in winning.\" — Pelé",
    "\"The ball is round, the game lasts ninety minutes, and everything else is just theory.\" — Sepp Herberger",
    "\"If I have to make a tackle, then I have already made a mistake.\" — Paolo Maldini",
    "\"Football is played with your head. Your feet are just the tools.\" — Andrea Pirlo",
    "\"In football, the worst blindness is only seeing the ball.\" — Nelson Rodrigues",
    "\"Attack wins you games, defence wins you titles.\" — Sir Alex Ferguson",
    "\"Great players win games, but great teams win trophies.\" — Sir Alex Ferguson",
    "\"If you do not believe you can do it, then you have no chance at all.\" — Arsène Wenger",
    "\"The secret is to believe in your dreams and your potential.\" — Neymar",
    "\"I have never tried to hide the fact that it is my intention to become the best.\" — Thierry Henry",
    "\"I hate losing, and that gives you an extra determination to work harder.\" — Wayne Rooney",
    "\"Everything I know about morality and the obligations of men, I owe to football.\" — Albert Camus",
    "\"Football is the ballet of the masses.\" — Dmitri Shostakovich",
    "\"It's not just about winning. It's about how you win.\" — Pep Guardiola",
    "\"A team is not just eleven players; it is a family on the pitch.\" — Jürgen Klopp",
    "\"You don't support a club because of the trophies; you support it because you found a place you belong.\" — Dennis Bergkamp",
    "\"When the seagulls follow the trawler, it is because they think sardines will be thrown into the sea.\" — Eric Cantona",
    "\"I am not afraid to miss. I am afraid not to try.\" — Zinedine Zidane",
    "\"Every defeat teaches you something that victory never could.\" — Carlo Ancelotti",
    "\"The pitch does not care about your name; it only cares about your game.\" — Luka Modrić",
    "\"You don't win anything with kids.\" — Alan Hansen",
    "\"The vision of a champion is bent over, drenched in sweat, refusing to give up.\" — Mia Hamm"
)

@Composable
fun LoadingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedQuote = remember { matchdayQuotes.random() }
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        progressAnim.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = LOADING_DURATION_MS,
                easing = FastOutSlowInEasing
            )
        )
        delay(200L)
        onFinished()
    }

    val progress = progressAnim.value.coerceIn(0f, 1f)
    val percent = (progress * 100).toInt()
    val statusText = when {
        progress < 0.30f -> "Warming up the squad..."
        progress < 0.65f -> "Loading club crests..."
        progress < 0.92f -> "Scouting legendary players..."
        else -> "Kickoff ready!"
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SurfaceBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = AppSpacing.PageMargin, vertical = AppSpacing.Section),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Season Pill
        Box(modifier = Modifier.padding(top = AppSpacing.GutterSm)) {
            Surface(
                shape = FullRoundedShape,
                color = SurfaceContainerLow,
                border = BorderStroke(1.dp, OutlineVariant)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = AppSpacing.GutterMd, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterXs)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_stadium),
                        contentDescription = null,
                        tint = Primary,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Matchday 2026/27",
                        style = MonoSmall,
                        color = OnSurfaceVariant
                    )
                }
            }
        }

        // Center Brand Mark & Loading Progress
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.Section)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
            ) {
                // Brand Emblem using ic_launcher with subtle bottom accent matching design
                Box(
                    modifier = Modifier
                        .size(96.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Primary10)
                        .padding(bottom = 3.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_launcher),
                        contentDescription = "StepBall logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(RoundedCornerShape(16.dp))
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterXs)
                ) {
                    Text(
                        text = "StepBall",
                        style = DisplayLgMobile,
                        color = OnSurface,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Football trivia, every matchday",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Loading Progress Track
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 260.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterSm)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp),
                    shape = FullRoundedShape,
                    color = SurfaceContainerHigh,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(fraction = progress)
                                .clip(FullRoundedShape)
                                .background(Tertiary)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.labelSmall,
                        color = OnSurfaceVariant
                    )
                    Text(
                        text = "$percent%",
                        style = MonoSmall,
                        color = Tertiary
                    )
                }
            }
        }

        // Bottom Matchday Quote Card & Continue Link
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = AppSpacing.GutterSm),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterLg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(OutlineVariant)
                    .padding(bottom = 2.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(AppSpacing.GutterLg),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.GutterMd)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Secondary95),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Lightbulb,
                                contentDescription = null,
                                tint = Secondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(AppSpacing.GutterXs)
                        ) {
                            Text(
                                text = "Matchday quote",
                                style = MaterialTheme.typography.labelSmall,
                                color = Secondary10
                            )
                            Text(
                                text = selectedQuote,
                                style = MaterialTheme.typography.bodySmall,
                                color = OnSurfaceVariant
                            )
                        }
                    }
                }
            }

            Text(
                text = "Continue to Home",
                style = MaterialTheme.typography.labelSmall,
                color = OnSurfaceVariant,
                modifier = Modifier
                    .clip(FullRoundedShape)
                    .clickable(onClick = onFinished)
                    .padding(horizontal = AppSpacing.GutterMd, vertical = 6.dp)
            )
        }
    }
}
