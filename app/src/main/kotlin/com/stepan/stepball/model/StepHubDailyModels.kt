package com.stepan.stepball.model

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import kotlin.random.Random

/**
 * Deterministic 24-hour clock & date-seeding helpers for StepHub daily retention systems
 * (Daily Matchday Objectives, Daily Card Swap SBC, Match of the Day, and Daily Rotating Vault).
 */
object StepHubDailyClock {
    fun todayDate(now: LocalDate = LocalDate.now()): String = now.toString()

    fun daySeed(salt: String, dateStr: String = todayDate()): Long {
        var hash = 1125899906842597L
        val key = "$salt|$dateStr"
        for (ch in key) {
            hash = 31L * hash + ch.code.toLong()
        }
        return hash
    }

    fun countdownToResetLabel(now: LocalDateTime = LocalDateTime.now()): String {
        val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay()
        val duration = Duration.between(now, nextMidnight).coerceAtLeast(Duration.ZERO)
        val hours = duration.toHours()
        val minutes = duration.toMinutes() % 60
        return if (hours > 0) "${hours}h ${minutes}m" else "${minutes.coerceAtLeast(1)}m"
    }
}

// ---------------------------------------------------------------------------
// 1. Daily Matchday Objectives (3 Quick Missions + Daily Bonus Pack)
// ---------------------------------------------------------------------------

enum class DailyObjectiveType(
    val id: String,
    val title: String,
    val subtitle: String,
    val target: Int,
    val targetModeId: String,
    val isHighWaterMark: Boolean = false
) {
    DRAFT_XI(
        id = "obj_draft_xi",
        title = "Build 1 StepDraft XI",
        subtitle = "Draft a full 11 & finish a 60s match",
        target = 1,
        targetModeId = "step_draft"
    ),
    HIGHER_LOWER_STREAK(
        id = "obj_hl_streak",
        title = "Hit a 5-streak in Higher or Lower",
        subtitle = "Reach 5+ correct in a single run",
        target = 5,
        targetModeId = "step_higher_lower",
        isHighWaterMark = true
    ),
    CLASH_WIN(
        id = "obj_clash_win",
        title = "Win 1 StepCard Clash",
        subtitle = "Beat the AI in a 5-round stat duel",
        target = 1,
        targetModeId = "step_clash"
    ),
    MYSTERY_SOLVE(
        id = "obj_mystery_solve",
        title = "Identify 3 Mystery StepCards",
        subtitle = "Solve 3 hidden cards today",
        target = 3,
        targetModeId = "step_mystery"
    ),
    OPEN_PACK(
        id = "obj_open_pack",
        title = "Open 1 StepPack",
        subtitle = "Claim your Free Daily Pack or buy one",
        target = 1,
        targetModeId = "step_packs"
    ),
    ROAD_TO_FINAL_STAGE(
        id = "obj_rtf_stage",
        title = "Play 1 Road to the Final stage",
        subtitle = "Complete any Cup knockout stage",
        target = 1,
        targetModeId = "road_to_final"
    );

    companion object {
        fun fromId(id: String): DailyObjectiveType? = entries.find { it.id == id }
    }
}

sealed class DailyObjectiveReward {
    data class Coins(val amount: Int) : DailyObjectiveReward()
    data class Xp(val amount: Int) : DailyObjectiveReward()
    data class Pack(val tier: StepPackTier, val displayLabel: String) : DailyObjectiveReward()

    val label: String
        get() = when (this) {
            is Coins -> "+$amount Coins"
            is Xp -> "+$amount XP"
            is Pack -> "+1 $displayLabel"
        }
}

data class DailyObjectiveSpec(
    val type: DailyObjectiveType,
    val reward: DailyObjectiveReward
)

data class DailyObjectiveProgressView(
    val spec: DailyObjectiveSpec,
    val current: Int,
    val claimed: Boolean
) {
    val target: Int get() = spec.type.target
    val isCompleted: Boolean get() = current >= target
    val canClaim: Boolean get() = isCompleted && !claimed
    val progressFraction: Float get() = (current.toFloat() / target.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
}

// ---------------------------------------------------------------------------
// 2. Daily Card Swap (Mini SBC)
// ---------------------------------------------------------------------------

data class DailySbcChallenge(
    val id: String,
    val title: String,
    val subtitle: String,
    val requiredDuplicates: Int,
    val requiredLeague: String?, // null = any league
    val minOvr: Int,
    val requiredBinderMatches: Int,
    val rewardTier: StepPackTier
)

data class DailySbcEvaluation(
    val availableDuplicates: Int,
    val requiredDuplicates: Int,
    val matchingBinderCards: Int,
    val requiredBinderMatches: Int,
    val completedToday: Boolean
) {
    val dupesMet: Boolean get() = availableDuplicates >= requiredDuplicates
    val binderMet: Boolean get() = matchingBinderCards >= requiredBinderMatches
    val canSubmit: Boolean get() = !completedToday && dupesMet && binderMet
}

// ---------------------------------------------------------------------------
// 3. Daily Seeded "Match of the Day" (Wordle-Style)
// ---------------------------------------------------------------------------

data class DailyMatchLeaderboardEntry(
    val uid: String,
    val displayName: String,
    val initials: String,
    val profilePhotoData: String? = null,
    val score: Int,
    val correctCount: Int,
    val pattern: String, // 5 chars: 'G' = clean solve, 'Y' = solved with hint/retry, 'R' = missed
    val isCurrentUser: Boolean = false
)

// ---------------------------------------------------------------------------
// 4. Daily Rotating Vault (3 Daily Coin-Sink Offers)
// ---------------------------------------------------------------------------

enum class VaultOfferKind {
    FEATURED_CARD,
    RARE_COSMETIC,
    DISCOUNTED_PACK
}

enum class TikiTakaMarkStyle(
    val id: String,
    val title: String,
    val subtitle: String,
    val costCoins: Int
) {
    CLASSIC("classic", "Classic Crimson & Emerald", "Standard StepBall X / O marks", 0),
    GOLD_CROWN("gold_crown", "Golden Crown X/O", "Metallic championship gold marks for Tiki-Taka", 220),
    NEON_TURF("neon_turf", "Electric Emerald X/O", "Floodlit pitch-glow marks for Tiki-Taka", 240),
    ROYAL_FLAME("royal_flame", "Royal Flame X/O", "Fiery amber & crimson marks for Tiki-Taka", 260),
    MIDNIGHT_ICE("midnight_ice", "Midnight Diamond X/O", "Crisp sapphire & silver marks for Tiki-Taka", 280);

    companion object {
        fun fromId(id: String?): TikiTakaMarkStyle =
            entries.find { it.id == id } ?: CLASSIC
    }
}

sealed class VaultCosmeticTarget {
    data class Kit(val kit: ClubKitPattern) : VaultCosmeticTarget()
    data class Palette(val palette: ClubColorPalette) : VaultCosmeticTarget()
    data class Emblem(val emblem: CrestEmblem) : VaultCosmeticTarget()
    data class TikiTakaMark(val mark: TikiTakaMarkStyle) : VaultCosmeticTarget()
}

data class DailyVaultOffer(
    val slotIndex: Int, // 0 = Featured Card, 1 = Rare Cosmetic, 2 = Discounted Pack
    val id: String,
    val kind: VaultOfferKind,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val originalCostCoins: Int,
    val saleCostCoins: Int,
    val featuredCard: StepCard? = null,
    val cosmeticTarget: VaultCosmeticTarget? = null,
    val packTier: StepPackTier? = null,
    val purchasedToday: Boolean = false
) {
    val discountPercent: Int
        get() = if (originalCostCoins > saleCostCoins && originalCostCoins > 0) {
            (((originalCostCoins - saleCostCoins).toFloat() / originalCostCoins.toFloat()) * 100f).toInt()
        } else {
            0
        }
}

// ---------------------------------------------------------------------------
// Combined Daily State
// ---------------------------------------------------------------------------

data class StepHubDailyState(
    val date: String = StepHubDailyClock.todayDate(),
    val objectiveProgress: Map<String, Int> = emptyMap(),
    val claimedObjectiveIds: Set<String> = emptySet(),
    val dailyBonusPackClaimed: Boolean = false,
    val freeDailyPackClaimed: Boolean = false,
    val dailySbcCompleted: Boolean = false,
    val dailyMatchCompleted: Boolean = false,
    val dailyMatchScore: Int = 0,
    val dailyMatchCorrect: Int = 0,
    val dailyMatchPattern: String = "",
    val purchasedVaultSlots: Set<Int> = emptySet(),
    val unlockedTikiTakaMarks: Set<String> = setOf(TikiTakaMarkStyle.CLASSIC.id),
    val equippedTikiTakaMark: String = TikiTakaMarkStyle.CLASSIC.id
) {
    fun objectiveViews(dateStr: String = date): List<DailyObjectiveProgressView> =
        StepHubDailyGenerator.generateDailyObjectives(dateStr).map { spec ->
            DailyObjectiveProgressView(
                spec = spec,
                current = (objectiveProgress[spec.type.id] ?: 0).coerceAtLeast(0),
                claimed = spec.type.id in claimedObjectiveIds
            )
        }

    fun completedObjectivesCount(dateStr: String = date): Int =
        objectiveViews(dateStr).count { it.isCompleted }

    fun canClaimDailyBonusPack(dateStr: String = date): Boolean =
        !dailyBonusPackClaimed && completedObjectivesCount(dateStr) >= 3
}

/**
 * Pure deterministic generators for all 4 StepHub daily systems.
 */
object StepHubDailyGenerator {

    private val objectiveRewardByType = mapOf(
        DailyObjectiveType.DRAFT_XI to DailyObjectiveReward.Coins(50),
        DailyObjectiveType.HIGHER_LOWER_STREAK to DailyObjectiveReward.Pack(StepPackTier.ACADEMY, "Silver StepPack"),
        DailyObjectiveType.CLASH_WIN to DailyObjectiveReward.Xp(75),
        DailyObjectiveType.MYSTERY_SOLVE to DailyObjectiveReward.Coins(60),
        DailyObjectiveType.OPEN_PACK to DailyObjectiveReward.Xp(50),
        DailyObjectiveType.ROAD_TO_FINAL_STAGE to DailyObjectiveReward.Coins(65)
    )

    private val curatedTrios: List<List<DailyObjectiveType>> = listOf(
        listOf(DailyObjectiveType.DRAFT_XI, DailyObjectiveType.HIGHER_LOWER_STREAK, DailyObjectiveType.CLASH_WIN),
        listOf(DailyObjectiveType.OPEN_PACK, DailyObjectiveType.MYSTERY_SOLVE, DailyObjectiveType.CLASH_WIN),
        listOf(DailyObjectiveType.DRAFT_XI, DailyObjectiveType.MYSTERY_SOLVE, DailyObjectiveType.ROAD_TO_FINAL_STAGE),
        listOf(DailyObjectiveType.OPEN_PACK, DailyObjectiveType.HIGHER_LOWER_STREAK, DailyObjectiveType.ROAD_TO_FINAL_STAGE)
    )

    fun generateDailyObjectives(dateStr: String = StepHubDailyClock.todayDate()): List<DailyObjectiveSpec> {
        val idx = (StepHubDailyClock.daySeed("objectives", dateStr).ushr(1) % curatedTrios.size).toInt()
        return curatedTrios[idx].map { type ->
            DailyObjectiveSpec(
                type = type,
                reward = objectiveRewardByType[type] ?: DailyObjectiveReward.Coins(50)
            )
        }
    }

    /**
     * Generates a lightweight, always-completable Daily Card Swap (Mini SBC) tailored to leagues
     * actually present in the loaded StepCard catalog.
     */
    fun generateDailySbc(
        dateStr: String = StepHubDailyClock.todayDate(),
        catalog: List<StepCard>
    ): DailySbcChallenge {
        val rng = Random(StepHubDailyClock.daySeed("daily_sbc", dateStr))
        val leaguesWithDepth = catalog
            .filter { it.ovr >= 78 && it.league.isNotBlank() }
            .groupBy { it.league }
            .filterValues { it.size >= 4 }
            .keys
            .sorted()

        val templates = mutableListOf<DailySbcChallenge>()
        leaguesWithDepth.forEach { league ->
            val slug = league.lowercase().replace(Regex("[^a-z0-9]+"), "_")
            templates.add(
                DailySbcChallenge(
                    id = "sbc_${slug}_$dateStr",
                    title = "$league Upgrade Swap",
                    subtitle = "Trade 3 duplicates • Own 3 $league cards (78+ OVR)",
                    requiredDuplicates = 3,
                    requiredLeague = league,
                    minOvr = 78,
                    requiredBinderMatches = 3,
                    rewardTier = StepPackTier.ELITE
                )
            )
        }
        templates.add(
            DailySbcChallenge(
                id = "sbc_legend_tradeup_$dateStr",
                title = "5-Dupe Legend Trade-Up",
                subtitle = "Trade 5 duplicates • Own 2 cards (80+ OVR) for a Legend Pack!",
                requiredDuplicates = 5,
                requiredLeague = null,
                minOvr = 80,
                requiredBinderMatches = 2,
                rewardTier = StepPackTier.LEGEND
            )
        )
        templates.add(
            DailySbcChallenge(
                id = "sbc_gold_swap_$dateStr",
                title = "Daily Gold Swap",
                subtitle = "Trade 3 duplicates • Own 3 First Team+ cards (75+ OVR)",
                requiredDuplicates = 3,
                requiredLeague = null,
                minOvr = 75,
                requiredBinderMatches = 3,
                rewardTier = StepPackTier.ELITE
            )
        )

        return templates[rng.nextInt(templates.size)]
    }

    fun evaluateSbc(
        sbc: DailySbcChallenge,
        collectionState: StepCardCollectionState,
        catalog: List<StepCard>,
        completedToday: Boolean
    ): DailySbcEvaluation {
        val dupes = collectionState.totalDuplicateCount
        val ownedIds = collectionState.ownedCardCounts.filterValues { it > 0 }.keys
        val binderMatches = catalog.count { card ->
            card.id in ownedIds &&
                card.ovr >= sbc.minOvr &&
                (sbc.requiredLeague == null || card.league.equals(sbc.requiredLeague, ignoreCase = true))
        }
        return DailySbcEvaluation(
            availableDuplicates = dupes,
            requiredDuplicates = sbc.requiredDuplicates,
            matchingBinderCards = binderMatches,
            requiredBinderMatches = sbc.requiredBinderMatches,
            completedToday = completedToday
        )
    }

    /**
     * Deterministically selects the exact same 5 recognizable StepCards for every player on [dateStr].
     */
    fun buildDailySeededMysteryCards(
        dateStr: String = StepHubDailyClock.todayDate(),
        catalog: List<StepCard>,
        count: Int = 5
    ): List<StepCard> {
        if (catalog.isEmpty()) return emptyList()
        val sortedCatalog = catalog.sortedBy { it.id }
        val elitePool = sortedCatalog.filter { it.ovr >= 80 }
        val pool = if (elitePool.size >= count) elitePool else sortedCatalog
        val rng = Random(StepHubDailyClock.daySeed("match_of_the_day", dateStr))
        return pool.shuffled(rng).take(count)
    }

    fun formatShareableDailyResult(
        dateStr: String,
        score: Int,
        correct: Int,
        total: Int,
        pattern: String
    ): String {
        val emojiRow = pattern.map { ch ->
            when (ch) {
                'G' -> "🟩"
                'Y' -> "🟨"
                else -> "🟥"
            }
        }.joinToString("")
        return "StepBall Match of the Day ($dateStr)\n$emojiRow $correct/$total • $score PTS"
    }

    /**
     * Builds the 3 daily rotating offers inside the StepHub Daily Vault:
     * Slot 0: Featured StepCard the player doesn't own yet (or a StepLegend if binder complete)
     * Slot 1: Rare Cosmetic (locked Club Builder kit/palette/emblem or exclusive Tiki-Taka X/O mark)
     * Slot 2: Discounted Premium StepPack (All-Star or Legend Pack at 35% off)
     */
    fun generateDailyVaultOffers(
        dateStr: String = StepHubDailyClock.todayDate(),
        catalog: List<StepCard>,
        collectionState: StepCardCollectionState,
        clubState: MyClubState,
        unlockedTikiTakaMarks: Set<String>,
        purchasedSlotsToday: Set<Int>
    ): List<DailyVaultOffer> {
        val rng = Random(StepHubDailyClock.daySeed("daily_vault", dateStr))
        val offers = mutableListOf<DailyVaultOffer>()

        // Slot 0: Featured Unowned StepCard
        val sortedCatalog = catalog.sortedBy { it.id }
        val ownedIds = collectionState.ownedCardCounts.filterValues { it > 0 }.keys
        val unownedStars = sortedCatalog.filter { it.id !in ownedIds && it.ovr >= 82 }
        val unownedAny = sortedCatalog.filter { it.id !in ownedIds }
        val cardPool = when {
            unownedStars.isNotEmpty() -> unownedStars
            unownedAny.isNotEmpty() -> unownedAny
            else -> sortedCatalog.filter { it.ovr >= 84 }.ifEmpty { sortedCatalog }
        }
        val pickedCard = cardPool.takeIf { it.isNotEmpty() }?.let { it[rng.nextInt(it.size)] }
        if (pickedCard != null) {
            val basePrice = when (pickedCard.rarity) {
                StepCardRarity.STEP_LEGEND -> 380
                StepCardRarity.ALL_STAR -> 260
                StepCardRarity.CAPTAIN -> 170
                StepCardRarity.FIRST_TEAM -> 120
                StepCardRarity.ACADEMY -> 80
            }
            val salePrice = (basePrice * 0.80f).toInt().coerceAtLeast(60)
            offers.add(
                DailyVaultOffer(
                    slotIndex = 0,
                    id = "vault_card_${dateStr}_${pickedCard.id}",
                    kind = VaultOfferKind.FEATURED_CARD,
                    title = pickedCard.name,
                    subtitle = "${pickedCard.ovr} OVR • ${pickedCard.position} • ${pickedCard.club}",
                    badgeText = if (pickedCard.id !in ownedIds) "NEW FOR BINDER" else "FEATURED CARD",
                    originalCostCoins = basePrice,
                    saleCostCoins = salePrice,
                    featuredCard = pickedCard,
                    purchasedToday = 0 in purchasedSlotsToday
                )
            )
        }

        // Slot 1: Rare Cosmetic (prioritize locked cosmetics or Tiki-Taka X/O mark themes)
        val cosmeticCandidates = buildList {
            ClubKitPattern.entries
                .filter { it.costCoins > 0 && it.id !in clubState.unlockedKits }
                .forEach { add(VaultCosmeticTarget.Kit(it)) }
            ClubColorPalette.entries
                .filter { it.costCoins > 0 && it.id !in clubState.unlockedPalettes }
                .forEach { add(VaultCosmeticTarget.Palette(it)) }
            CrestEmblem.entries
                .filter { it.costCoins > 0 && it.id !in clubState.unlockedEmblems }
                .forEach { add(VaultCosmeticTarget.Emblem(it)) }
            TikiTakaMarkStyle.entries
                .filter { it.costCoins > 0 && it.id !in unlockedTikiTakaMarks }
                .forEach { add(VaultCosmeticTarget.TikiTakaMark(it)) }
        }
        val fallbackCosmetics = TikiTakaMarkStyle.entries
            .filter { it.costCoins > 0 }
            .map { VaultCosmeticTarget.TikiTakaMark(it) }
        val chosenCosmetic = (cosmeticCandidates.ifEmpty { fallbackCosmetics })
            .let { list -> list[rng.nextInt(list.size)] }

        val (cosTitle, cosSubtitle, cosBadge, cosOrig) = when (chosenCosmetic) {
            is VaultCosmeticTarget.Kit -> Quad(
                "${chosenCosmetic.kit.label} Kit",
                "Rare Club Home Jersey pattern",
                "CLUB KIT",
                chosenCosmetic.kit.costCoins
            )
            is VaultCosmeticTarget.Palette -> Quad(
                "${chosenCosmetic.palette.label} Colors",
                "Rare Club & Card colour palette",
                "CLUB THEME",
                chosenCosmetic.palette.costCoins
            )
            is VaultCosmeticTarget.Emblem -> Quad(
                "${chosenCosmetic.emblem.label} Emblem",
                "Rare Crest centerpiece emblem",
                "CLUB CREST",
                chosenCosmetic.emblem.costCoins
            )
            is VaultCosmeticTarget.TikiTakaMark -> Quad(
                chosenCosmetic.mark.title,
                chosenCosmetic.mark.subtitle,
                "TIKI-TAKA MARK",
                chosenCosmetic.mark.costCoins
            )
        }
        val cosSale = (cosOrig * 0.75f).toInt().coerceAtLeast(60)
        offers.add(
            DailyVaultOffer(
                slotIndex = 1,
                id = "vault_cosmetic_$dateStr",
                kind = VaultOfferKind.RARE_COSMETIC,
                title = cosTitle,
                subtitle = cosSubtitle,
                badgeText = cosBadge,
                originalCostCoins = cosOrig,
                saleCostCoins = cosSale,
                cosmeticTarget = chosenCosmetic,
                purchasedToday = 1 in purchasedSlotsToday || cosmeticCandidates.isEmpty()
            )
        )

        // Slot 2: Discounted Premium StepPack (~35% off)
        val packTier = if (rng.nextBoolean()) StepPackTier.LEGEND else StepPackTier.ELITE
        val discountedPackPrice = (packTier.costCoins * 0.65f).toInt()
        offers.add(
            DailyVaultOffer(
                slotIndex = 2,
                id = "vault_pack_${dateStr}_${packTier.id}",
                kind = VaultOfferKind.DISCOUNTED_PACK,
                title = "Vault ${packTier.title}",
                subtitle = "${packTier.subtitle} • 1 per day",
                badgeText = "35% OFF",
                originalCostCoins = packTier.costCoins,
                saleCostCoins = discountedPackPrice,
                packTier = packTier,
                purchasedToday = 2 in purchasedSlotsToday
            )
        )

        return offers
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
