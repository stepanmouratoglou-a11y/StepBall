package com.stepan.stepball.ui.screens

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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.stepan.stepball.model.RadarLoadedDatabase
import com.stepan.stepball.model.RadarPoolFilter
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardStatType
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.StepRadarEngine
import com.stepan.stepball.model.TrophyMetalTier
import com.stepan.stepball.ui.components.CareerAuctionBackground
import com.stepan.stepball.ui.components.StepHubTrophyArtwork
import com.stepan.stepball.ui.theme.AppSpacing
import com.stepan.stepball.ui.theme.FullRoundedShape
import com.stepan.stepball.ui.theme.MonoSmall
import com.stepan.stepball.ui.theme.OnSurface
import com.stepan.stepball.ui.theme.OnSurfaceVariant
import com.stepan.stepball.ui.theme.OutfitFont
import com.stepan.stepball.ui.theme.OutlineVariant
import com.stepan.stepball.ui.theme.Primary
import com.stepan.stepball.ui.theme.Primary95
import com.stepan.stepball.ui.theme.Secondary10
import com.stepan.stepball.ui.theme.Secondary95
import com.stepan.stepball.ui.theme.SecondaryContainer
import com.stepan.stepball.ui.theme.SurfaceContainerLow
import com.stepan.stepball.ui.theme.SurfaceContainerLowest
import com.stepan.stepball.ui.theme.Tertiary
import com.stepan.stepball.ui.theme.Tertiary10
import com.stepan.stepball.ui.theme.Tertiary95
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
import kotlin.random.Random

private val AuctionPlum = Color(0xFF701A3C)
private val AuctionGold = Color(0xFFB57614)

private val rivalClubs = listOf(
    "Bayern Bid Desk",
    "Madrid Transfer Room",
    "Paris Sporting",
    "Milan Scouting",
    "London Analytics",
    "Catalonia Board"
)

data class AuctionLot(
    val card: StepCard,
    val displayName: String,
    val openingPriceM: Int,
    val aiMaxBidM: Int,
    val instantBuyM: Int,
    val ovrRangeMin: Int,
    val ovrRangeMax: Int,
    val peakStatLabel: String,
    val rivalName: String
)

data class SignedAuctionPlayer(
    val slotLabel: String,
    val card: StepCard,
    val displayName: String,
    val feePaidM: Int
)

object StepCareerAuctionEngine {
    const val STARTING_BUDGET_M = 150
    const val SQUAD_SIZE = 5
    const val TOTAL_LOTS = 10
    const val TARGET_AVG_OVR = 81

    val slotLabels = listOf("GK", "DEF", "MID", "FWD", "FLEX")

    fun generateLots(
        pool: List<StepCard>,
        aliases: Map<Int, String>,
        random: Random = Random(System.nanoTime())
    ): List<AuctionLot> {
        if (pool.isEmpty()) return emptyList()
        val byPos = pool.groupBy { it.position.uppercase() }
        val chosen = mutableListOf<StepCard>()
        val used = mutableSetOf<Int>()

        fun pickFrom(pos: String?) {
            val candidates = (if (pos != null) byPos[pos].orEmpty() else pool)
                .filter { it.id !in used }
                .ifEmpty { pool.filter { it.id !in used } }
            if (candidates.isEmpty()) return
            val c = candidates[random.nextInt(candidates.size)]
            used.add(c.id)
            chosen.add(c)
        }

        // Guarantee at least 2 GKs, 2 DEFs, 2 MIDs, 2 FWDs + 2 wildcards across the 10 lots
        listOf("GK", "DEF", "MID", "FWD", "GK", "DEF", "MID", "FWD", null, null).forEach { pickFrom(it) }
        val shuffled = chosen.shuffled(random)

        return shuffled.map { card ->
            val fairValueM = when {
                card.ovr >= 88 -> random.nextInt(42, 56)
                card.ovr >= 84 -> random.nextInt(32, 44)
                card.ovr >= 80 -> random.nextInt(22, 34)
                card.ovr >= 76 -> random.nextInt(14, 24)
                else -> random.nextInt(8, 16)
            }
            val opening = (fairValueM - random.nextInt(8, 14)).coerceAtLeast(5)
            val aiMax = (fairValueM + random.nextInt(-5, 8)).coerceAtLeast(opening + 5)
            val instant = (aiMax + 10).coerceAtMost(65)
            val lowJitter = random.nextInt(1, 4)
            val highJitter = random.nextInt(1, 4)
            val bestStat = StepCardStatType.entries.maxByOrNull { card.stats.valueOf(it) } ?: StepCardStatType.ATK
            AuctionLot(
                card = card,
                displayName = aliases[card.id] ?: card.name,
                openingPriceM = opening,
                aiMaxBidM = aiMax,
                instantBuyM = instant,
                ovrRangeMin = (card.ovr - lowJitter).coerceAtLeast(65),
                ovrRangeMax = (card.ovr + highJitter).coerceAtMost(95),
                peakStatLabel = "${card.stats.valueOf(bestStat)} ${bestStat.label}",
                rivalName = rivalClubs[random.nextInt(rivalClubs.size)]
            )
        }
    }

    fun matchingSlotFor(card: StepCard, signed: List<SignedAuctionPlayer>): String? {
        val filled = signed.map { it.slotLabel }.toSet()
        val pos = card.position.uppercase()
        if (pos in slotLabels && pos !in filled) return pos
        if ("FLEX" !in filled) return "FLEX"
        return slotLabels.firstOrNull { it !in filled }
    }
}

/**
 * Career Auction (Squad Value) — Given €150M and 5 mystery 5-a-side slots, outbid AI clubs using
 * limited scouting clues (League, Nation, Age, Position, OVR Range, Peak Stat) to build an 81+ Avg
 * OVR squad under budget and lift the Director of Football Trophy!
 */
@Composable
fun StepCareerAuctionScreen(
    catalog: List<StepCard>,
    directorTrophyCount: Int,
    onAuctionFinished: (
        wonTrophy: Boolean,
        avgOvr: Int,
        budgetLeftM: Int,
        xpEarned: Int,
        coinsEarned: Int
    ) -> Unit,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var db by remember { mutableStateOf(RadarLoadedDatabase(catalog, emptyMap())) }
    LaunchedEffect(catalog) {
        db = withContext(Dispatchers.IO) {
            StepRadarEngine.loadUnifiedDatabase(context.applicationContext, catalog)
        }
    }
    val auctionPool = remember(db) {
        val stars = StepRadarEngine.poolForFilter(db.unifiedPool, RadarPoolFilter.ALL_STARS, db.fullNameAliases)
        (stars + db.unifiedPool.filter { it.ovr in 74..79 }.take(40)).distinctBy { it.id }
    }

    var sessionKey by remember { mutableIntStateOf(0) }
    val lots = remember(auctionPool, sessionKey) {
        StepCareerAuctionEngine.generateLots(auctionPool, db.fullNameAliases, Random(System.nanoTime()))
    }

    var lotIdx by remember(sessionKey) { mutableIntStateOf(0) }
    var budgetM by remember(sessionKey) { mutableIntStateOf(StepCareerAuctionEngine.STARTING_BUDGET_M) }
    var signedSquad by remember(sessionKey) { mutableStateOf<List<SignedAuctionPlayer>>(emptyList()) }
    var currentBidM by remember(sessionKey, lotIdx) {
        mutableIntStateOf(lots.getOrNull(lotIdx)?.openingPriceM ?: 15)
    }
    var statusLog by remember(sessionKey, lotIdx) {
        mutableStateOf("Opening floor price set. Outbid the rival desk, Deep Scout, or pass.")
    }
    var deepScouted by remember(sessionKey, lotIdx) { mutableStateOf(false) }
    var revealedLotResult by remember(sessionKey) { mutableStateOf<String?>(null) }
    var revealedWasSigned by remember(sessionKey) { mutableStateOf(false) }
    var revealedCard by remember(sessionKey) { mutableStateOf<Pair<StepCard, String>?>(null) }
    var finished by remember(sessionKey) { mutableStateOf(false) }

    val activeLot = lots.getOrNull(lotIdx)
    val slotsLeft = (StepCareerAuctionEngine.SQUAD_SIZE - signedSquad.size).coerceAtLeast(0)
    val remainingLotsAfter = (lots.size - (lotIdx + 1)).coerceAtLeast(0)
    val mustSignRemaining = remainingLotsAfter < slotsLeft
    val avgBudgetPerSlot = if (slotsLeft > 0) budgetM / slotsLeft else budgetM
    // Reserve at least €5M per remaining future slot so player can't soft-lock
    val maxSpendThisLot = (budgetM - ((slotsLeft - 1).coerceAtLeast(0) * 5)).coerceAtLeast(0)
    val avgOvr = if (signedSquad.isEmpty()) 0 else signedSquad.map { it.card.ovr }.average().roundToInt()
    val nextMatchingSlot = remember(activeLot, signedSquad) {
        activeLot?.let { StepCareerAuctionEngine.matchingSlotFor(it.card, signedSquad) }
    }

    fun finishAuction(finalSquad: List<SignedAuctionPlayer>, finalBudget: Int) {
        if (finished) return
        finished = true
        val finalAvg = if (finalSquad.size < StepCareerAuctionEngine.SQUAD_SIZE) 0
        else finalSquad.map { it.card.ovr }.average().roundToInt()
        val won = finalSquad.size == StepCareerAuctionEngine.SQUAD_SIZE &&
            finalAvg >= StepCareerAuctionEngine.TARGET_AVG_OVR
        val xp = if (won) 140 + (finalAvg - StepCareerAuctionEngine.TARGET_AVG_OVR) * 10 else 40
        val coins = if (won) 85 + (finalBudget / 2).coerceAtMost(40) else 20
        onAuctionFinished(won, finalAvg, finalBudget, xp, coins)
    }

    fun advanceLot(updatedSquad: List<SignedAuctionPlayer>, updatedBudget: Int) {
        if (updatedSquad.size >= StepCareerAuctionEngine.SQUAD_SIZE || lotIdx + 1 >= lots.size) {
            finishAuction(updatedSquad, updatedBudget)
        } else {
            lotIdx += 1
            revealedLotResult = null
            revealedCard = null
        }
    }

    fun signCurrentLot(feeM: Int) {
        val lot = activeLot ?: return
        val slot = StepCareerAuctionEngine.matchingSlotFor(lot.card, signedSquad) ?: return
        val newBudget = (budgetM - feeM).coerceAtLeast(0)
        val nextSquad = signedSquad + SignedAuctionPlayer(slot, lot.card, lot.displayName, feeM)
        budgetM = newBudget
        signedSquad = nextSquad
        revealedCard = lot.card to lot.displayName
        revealedWasSigned = true
        revealedLotResult = "SOLD! Signed ${lot.displayName} (${lot.card.ovr} OVR) for €${feeM}M → $slot slot!"
        scope.launch {
            delay(1450L)
            if (revealedLotResult != null) {
                advanceLot(nextSquad, newBudget)
            }
        }
    }

    fun placeBid(incrementM: Int) {
        val lot = activeLot ?: return
        if (revealedLotResult != null || finished) return
        val myBid = currentBidM + incrementM
        if (myBid > maxSpendThisLot) {
            statusLog = "Reserve €5M per remaining slot! Max allowed bid on this lot: €${maxSpendThisLot}M."
            return
        }
        if (myBid >= lot.aiMaxBidM) {
            signCurrentLot(myBid)
        } else {
            val counter = (myBid + listOf(2, 3, 5).random()).coerceAtMost(lot.aiMaxBidM)
            currentBidM = counter
            statusLog = "${lot.rivalName} countered with €${counter}M! Raise again, Instant Buy, or Pass."
        }
    }

    fun runDeepScout() {
        val lot = activeLot ?: return
        if (deepScouted || revealedLotResult != null || finished) return
        val scoutCost = 5
        if (budgetM - scoutCost < slotsLeft * 5) {
            statusLog = "Need €${slotsLeft * 5 + scoutCost}M+ to afford a €5M Deep Scout report."
            return
        }
        budgetM -= scoutCost
        deepScouted = true
        statusLog = "Scout Dossier unlocked! Plays for ${lot.card.club} • Tight OVR estimate: ${(lot.card.ovr - 1).coerceAtLeast(65)}–${(lot.card.ovr + 1).coerceAtMost(95)}."
    }

    fun passLot() {
        val lot = activeLot ?: return
        if (revealedLotResult != null || finished) return
        if (mustSignRemaining) {
            statusLog = "Must sign remaining lots to complete all 5 squad slots!"
            return
        }
        revealedCard = lot.card to lot.displayName
        revealedWasSigned = false
        revealedLotResult = "Passed — ${lot.rivalName} signed ${lot.displayName} (${lot.card.ovr} OVR) for €${currentBidM}M."
        scope.launch {
            delay(1250L)
            if (revealedLotResult != null) {
                advanceLot(signedSquad, budgetM)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        CareerAuctionBackground(modifier = Modifier.fillMaxSize())

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(horizontal = AppSpacing.PageMargin, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onBackClick),
                        shape = CircleShape,
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.dp, OutlineVariant)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = OnSurface, modifier = Modifier.size(20.dp))
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Career Auction",
                            fontFamily = OutfitFont,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = OnSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                        Text(
                            text = "TARGET ${StepCareerAuctionEngine.TARGET_AVG_OVR}+ AVG OVR • $directorTrophyCount TROPHIES",
                            style = MonoSmall,
                            color = AuctionPlum,
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    // Budget Pill
                    Surface(
                        shape = FullRoundedShape,
                        color = Secondary95,
                        border = BorderStroke(1.2.dp, SecondaryContainer)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.AccountBalance, contentDescription = null, tint = AuctionGold, modifier = Modifier.size(15.dp))
                            Text(
                                text = "€${budgetM}M",
                                style = MonoSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Secondary10,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            // 2. 5-a-Side Squad Bar
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = SurfaceContainerLowest,
                    border = BorderStroke(1.dp, OutlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "5-a-Side Squad (${signedSquad.size}/5)",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = OnSurface
                                )
                                Text(
                                    text = if (slotsLeft > 0) "Advisor: ~€${avgBudgetPerSlot}M / open slot • Max bid €${maxSpendThisLot}M" else "Squad complete!",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = OnSurfaceVariant
                                )
                            }
                            Surface(
                                shape = FullRoundedShape,
                                color = if (avgOvr >= StepCareerAuctionEngine.TARGET_AVG_OVR) Tertiary95 else Primary95
                            ) {
                                Text(
                                    text = if (signedSquad.isEmpty()) "Target ${StepCareerAuctionEngine.TARGET_AVG_OVR}+" else "$avgOvr / ${StepCareerAuctionEngine.TARGET_AVG_OVR}+",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (avgOvr >= StepCareerAuctionEngine.TARGET_AVG_OVR) Tertiary10 else AuctionPlum,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = {
                                if (signedSquad.isEmpty()) 0.04f
                                else ((avgOvr - 70f) / (StepCareerAuctionEngine.TARGET_AVG_OVR - 70f)).coerceIn(0.08f, 1f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(FullRoundedShape),
                            color = if (avgOvr >= StepCareerAuctionEngine.TARGET_AVG_OVR) Tertiary else AuctionGold,
                            trackColor = Color(0xFFECE6E2)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StepCareerAuctionEngine.slotLabels.forEach { slot ->
                                val player = signedSquad.find { it.slotLabel == slot }
                                Surface(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (player != null) Tertiary95 else SurfaceContainerLow,
                                    border = BorderStroke(1.dp, if (player != null) Tertiary else OutlineVariant)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 7.dp, horizontal = 3.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = slot,
                                            style = MonoSmall.copy(fontSize = 9.5.sp),
                                            color = if (player != null) Tertiary10 else OnSurfaceVariant
                                        )
                                        Text(
                                            text = player?.card?.ovr?.toString() ?: "—",
                                            fontFamily = OutfitFont,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (player != null) Tertiary else OnSurfaceVariant
                                        )
                                        Text(
                                            text = player?.displayName?.substringAfterLast(" ") ?: "Open",
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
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

            // 3. Final Summary OR Live Auction Lot Card
            if (finished) {
                item {
                    val won = signedSquad.size == StepCareerAuctionEngine.SQUAD_SIZE &&
                        avgOvr >= StepCareerAuctionEngine.TARGET_AVG_OVR
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = SurfaceContainerLowest,
                        border = BorderStroke(1.5.dp, if (won) AuctionGold else OutlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(22.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            if (won) {
                                StepHubTrophyArtwork(
                                    type = StepHubTrophyType.DIRECTOR_OF_FOOTBALL,
                                    metalTier = TrophyMetalTier.GOLD,
                                    modifier = Modifier.size(92.dp)
                                )
                            }
                            Text(
                                text = if (won) "DIRECTOR OF FOOTBALL!" else "Transfer Window Closed",
                                fontFamily = OutfitFont,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = OnSurface,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (won) {
                                    "Built an $avgOvr Avg OVR squad with €${budgetM}M left in the bank!"
                                } else {
                                    "Finished at $avgOvr Avg OVR (${signedSquad.size}/5 slots). Reach ${StepCareerAuctionEngine.TARGET_AVG_OVR}+ to lift the trophy!"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = OnSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            if (signedSquad.isNotEmpty()) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    signedSquad.forEach { p ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = SurfaceContainerLow,
                                            border = BorderStroke(1.dp, OutlineVariant),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${p.slotLabel} • ${p.displayName}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.Bold,
                                                    color = OnSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Text(
                                                    text = "${p.card.ovr} OVR • €${p.feePaidM}M",
                                                    style = MonoSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Tertiary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                            Button(
                                onClick = { sessionKey += 1 },
                                shape = FullRoundedShape,
                                colors = ButtonDefaults.buttonColors(containerColor = AuctionPlum, contentColor = Color.White),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("New Transfer Window", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else if (activeLot != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color.Transparent,
                        border = BorderStroke(1.4.dp, Color(0xFFD99B1E).copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(listOf(Color(0xFF2D0A1B), Color(0xFF631736), Color(0xFF7C3A06)))
                                )
                                .padding(18.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "LOT #${lotIdx + 1} / ${lots.size} • MYSTERY SIGNING",
                                        style = MonoSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFCE39D)
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (nextMatchingSlot != null) {
                                            Surface(
                                                shape = FullRoundedShape,
                                                color = Color(0xFF10B981).copy(alpha = 0.28f),
                                                border = BorderStroke(1.dp, Color(0xFF6EE7B7).copy(alpha = 0.7f))
                                            ) {
                                                Text(
                                                    text = "Fills $nextMatchingSlot",
                                                    style = MonoSmall.copy(fontSize = 10.sp),
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFA7F3D0),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = FullRoundedShape,
                                            color = Color.White.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                text = activeLot.card.position,
                                                style = MonoSmall,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color.White.copy(alpha = 0.14f))
                                            .border(1.dp, Color(0xFFFCE39D).copy(alpha = 0.6f), RoundedCornerShape(16.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (revealedCard != null) {
                                            Text(
                                                text = "${revealedCard!!.first.ovr}",
                                                fontFamily = OutfitFont,
                                                fontSize = 24.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFFFCE39D)
                                            )
                                        } else {
                                            Icon(Icons.Rounded.Person, contentDescription = null, tint = Color.White.copy(alpha = 0.4f), modifier = Modifier.size(44.dp))
                                            Text("?", fontFamily = OutfitFont, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                        }
                                    }

                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        val displayedLow = if (deepScouted) (activeLot.card.ovr - 1).coerceAtLeast(65) else activeLot.ovrRangeMin
                                        val displayedHigh = if (deepScouted) (activeLot.card.ovr + 1).coerceAtMost(95) else activeLot.ovrRangeMax
                                        Text(
                                            text = revealedCard?.second ?: if (deepScouted) "${activeLot.card.club} ${activeLot.card.position}" else "Mystery ${activeLot.card.position}",
                                            fontFamily = OutfitFont,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${activeLot.card.league} • ${activeLot.card.nationality} • Age ${activeLot.card.age}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Color.White.copy(alpha = 0.85f)
                                        )
                                        Text(
                                            text = "Est. $displayedLow–$displayedHigh OVR • Peak ${activeLot.peakStatLabel}",
                                            style = MonoSmall,
                                            color = Color(0xFFFCE39D)
                                        )
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = Color.Black.copy(alpha = 0.28f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 14.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("CURRENT FLOOR BID", style = MonoSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.7f))
                                            Text(
                                                text = "€${currentBidM}M",
                                                fontFamily = OutfitFont,
                                                fontSize = 26.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color(0xFFFCE39D)
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("RIVAL INTEREST", style = MonoSmall.copy(fontSize = 10.sp), color = Color.White.copy(alpha = 0.7f))
                                            Text(
                                                text = activeLot.rivalName,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Live Floor Status Banner (tap to skip wait after reveal!)
                item {
                    val statusBg = when {
                        revealedLotResult != null && revealedWasSigned -> Tertiary95
                        revealedLotResult != null -> Secondary95
                        else -> SurfaceContainerLowest
                    }
                    val statusBorder = when {
                        revealedLotResult != null && revealedWasSigned -> Tertiary
                        revealedLotResult != null -> SecondaryContainer
                        else -> OutlineVariant
                    }
                    Surface(
                        onClick = {
                            if (revealedLotResult != null) {
                                advanceLot(signedSquad, budgetM)
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = statusBg,
                        border = BorderStroke(1.2.dp, statusBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = revealedLotResult ?: statusLog,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (revealedLotResult != null && revealedWasSigned) Tertiary10 else OnSurface,
                                modifier = Modifier.weight(1f)
                            )
                            if (revealedLotResult != null) {
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Next →",
                                    style = MonoSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AuctionPlum
                                )
                            }
                        }
                    }
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Row 1: Primary Bid Raises (generous padding so prices never clip)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { placeBid(3) },
                                enabled = revealedLotResult == null && currentBidM + 3 <= maxSpendThisLot,
                                shape = FullRoundedShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AuctionPlum, contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Icon(Icons.Rounded.Gavel, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = "+€3M (€${currentBidM + 3}M)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            Button(
                                onClick = { placeBid(7) },
                                enabled = revealedLotResult == null && currentBidM + 7 <= maxSpendThisLot,
                                shape = FullRoundedShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = AuctionGold, contentColor = Color.White),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Text(
                                    text = "+€7M (€${currentBidM + 7}M)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        // Row 2: Buy Now & Deep Scout (2 spacious equal-width buttons — zero clipping!)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { signCurrentLot(activeLot.instantBuyM) },
                                enabled = revealedLotResult == null && activeLot.instantBuyM <= maxSpendThisLot,
                                shape = FullRoundedShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                border = BorderStroke(1.2.dp, Tertiary),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                Text(
                                    text = "Buy Now (€${activeLot.instantBuyM}M)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Tertiary,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                            OutlinedButton(
                                onClick = { runDeepScout() },
                                enabled = revealedLotResult == null && !deepScouted && budgetM - 5 >= slotsLeft * 5,
                                shape = FullRoundedShape,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                border = BorderStroke(1.2.dp, AuctionGold),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(46.dp)
                            ) {
                                Icon(Icons.Rounded.Search, contentDescription = null, tint = AuctionGold, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text(
                                    text = if (deepScouted) "Scouted ✓" else "Deep Scout (€5M)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = AuctionGold,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        // Row 3: Full-width Pass Lot button
                        OutlinedButton(
                            onClick = { passLot() },
                            enabled = revealedLotResult == null && !mustSignRemaining,
                            shape = FullRoundedShape,
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                            border = BorderStroke(1.dp, OutlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                        ) {
                            Icon(Icons.Rounded.SkipNext, contentDescription = null, tint = OnSurfaceVariant, modifier = Modifier.size(17.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (mustSignRemaining) "Must Sign Remaining Lots to Complete Squad" else "Pass Lot & Save Budget",
                                style = MaterialTheme.typography.labelLarge,
                                color = OnSurfaceVariant,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}
