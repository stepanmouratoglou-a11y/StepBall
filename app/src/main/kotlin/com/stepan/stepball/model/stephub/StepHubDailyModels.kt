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
    ),
    SHOOTOUT_MATCH(
        id = "obj_shootout_match",
        title = "Play 1 StepShootout",
        subtitle = "Complete a 12-target shootout vs AI",
        target = 1,
        targetModeId = "step_shootout"
    ),
    SHOOTOUT_TOP_BINS(
        id = "obj_shootout_top_bins",
        title = "Score 2 Top Bins",
        subtitle = "Answer under 2 seconds in StepShootout",
        target = 2,
        targetModeId = "step_shootout"
    ),
    RADAR_WIN(
        id = "obj_radar_win",
        title = "Lock On 1 StepRadar Target",
        subtitle = "Deduce a hidden footballer in StepRadar",
        target = 1,
        targetModeId = "step_radar"
    ),
    VAR_CALLS(
        id = "obj_var_calls",
        title = "Make 6 Accurate VAR Calls",
        subtitle = "Nail live offside & penalty calls",
        target = 6,
        targetModeId = "step_var"
    ),
    MANAGER_MATCH(
        id = "obj_manager_match",
        title = "Coach 1 Touchline Match",
        subtitle = "Manage a 90' match in Touchline Manager",
        target = 1,
        targetModeId = "step_manager"
    ),
    TREBLE_MATCH(
        id = "obj_treble_match",
        title = "Enter The Treble Challenge",
        subtitle = "Play a 3-life Treble survival run",
        target = 1,
        targetModeId = "step_treble"
    ),
    GAUNTLET_CORRECT(
        id = "obj_gauntlet_correct",
        title = "Answer 5 in Step d'Or Gauntlet",
        subtitle = "Score 5 right answers in the Gauntlet",
        target = 5,
        targetModeId = "step_gauntlet"
    ),
    AUCTION_SIGN(
        id = "obj_auction_sign",
        title = "Sign 5 Players in Career Auction",
        subtitle = "Win auction lots under your €150M budget",
        target = 5,
        targetModeId = "step_auction"
    ),
    ANY_STEPHUB_MATCH(
        id = "obj_any_stephub",
        title = "Play 2 StepHub Games",
        subtitle = "Complete any 2 Exclusive Arena games",
        target = 2,
        targetModeId = "step_shootout"
    ),
    ANY_OFFLINE_QUIZ(
        id = "obj_any_offline",
        title = "Finish 1 Classic Quiz",
        subtitle = "Complete any quiz on the Home tab",
        target = 1,
        targetModeId = "home"
    ),
    CORRECT_ANSWERS(
        id = "obj_correct_answers",
        title = "Answer 10 Questions Right",
        subtitle = "Get 10 correct answers across any modes",
        target = 10,
        targetModeId = "step_shootout"
    ),
    CROWNS_EARNED(
        id = "obj_crowns_earned",
        title = "Earn 60 StepCrowns",
        subtitle = "Collect StepCrowns in any StepHub game",
        target = 60,
        targetModeId = "step_var"
    ),
    XP_EARNED(
        id = "obj_xp_earned",
        title = "Earn 150 XP Today",
        subtitle = "Gain XP across any game mode",
        target = 150,
        targetModeId = "step_manager"
    ),
    DAILY_MATCH(
        id = "obj_daily_match",
        title = "Play Match of the Day",
        subtitle = "Complete today's 5-card seeded puzzle",
        target = 1,
        targetModeId = "step_daily_match"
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
    val reward: DailyObjectiveReward,
    val id: String = type.id,
    val title: String = type.title,
    val subtitle: String = type.subtitle,
    val target: Int = type.target
)

data class DailyObjectiveProgressView(
    val spec: DailyObjectiveSpec,
    val current: Int,
    val claimed: Boolean
) {
    val target: Int get() = spec.target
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
// 4. Daily Rotating Vault (6 Rich Daily Coin-Sink Offers + Mystery Crate)
// ---------------------------------------------------------------------------

enum class VaultOfferKind {
    FEATURED_CARD,
    RARE_COSMETIC,
    DISCOUNTED_PACK,
    MYSTERY_CRATE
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
    MIDNIGHT_ICE("midnight_ice", "Midnight Diamond X/O", "Crisp sapphire & silver marks for Tiki-Taka", 280),
    OBSIDIAN_GOLD("obsidian_gold", "Obsidian Gold X/O", "Sleek onyx & gilded Step d'Or trim marks", 300),
    CHAMPIONS_STAR("champions_star", "Champions Star X/O", "Starball metallic night-match marks", 310),
    SUNSET_BLAZE("sunset_blaze", "Sunset Blaze X/O", "Coral-amber gradient Tiki-Taka marks", 250),
    EMERALD_CROWN("emerald_crown", "Emerald Crown X/O", "Pitch-velvet & gold crest marks", 270);

    companion object {
        fun fromId(id: String?): TikiTakaMarkStyle =
            entries.find { it.id == id } ?: CLASSIC
    }
}

sealed class VaultCosmeticTarget {
    data class Kit(val kit: ClubKitPattern) : VaultCosmeticTarget()
    data class Palette(val palette: ClubColorPalette) : VaultCosmeticTarget()
    data class Emblem(val emblem: CrestEmblem) : VaultCosmeticTarget()
    data class Shape(val shape: CrestShape) : VaultCosmeticTarget()
    data class Pattern(val pattern: CrestPattern) : VaultCosmeticTarget()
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
    val vaultRefreshCount: Int = 0,
    val unlockedTikiTakaMarks: Set<String> = setOf(TikiTakaMarkStyle.CLASSIC.id),
    val equippedTikiTakaMark: String = TikiTakaMarkStyle.CLASSIC.id
) {
    fun objectiveViews(dateStr: String = date): List<DailyObjectiveProgressView> =
        StepHubDailyGenerator.generateDailyObjectives(dateStr).map { spec ->
            DailyObjectiveProgressView(
                spec = spec,
                current = (objectiveProgress[spec.type.id] ?: 0).coerceAtLeast(0),
                claimed = spec.id in claimedObjectiveIds || spec.type.id in claimedObjectiveIds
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

    /**
     * Picks 3 distinct daily objectives (from 3 distinct modes/types) out of the 330+ template pool
     * in [DailyObjectivesCatalog], deterministically seeded for [dateStr].
     */
    fun generateDailyObjectives(dateStr: String = StepHubDailyClock.todayDate()): List<DailyObjectiveSpec> {
        val rng = Random(StepHubDailyClock.daySeed("objectives_v2", dateStr))
        val byType = DailyObjectivesCatalog.allTemplates.groupBy { it.type }
        val chosenTypes = byType.keys.toList().shuffled(rng).take(3)
        return chosenTypes.map { type ->
            val templates = byType[type].orEmpty()
            templates[rng.nextInt(templates.size)]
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
     * Builds 6 rich daily rotating offers inside the Enhanced StepHub Vault:
     * Slot 0: Featured Elite Unowned StepCard (82+ OVR, 20% off)
     * Slot 1: Featured Second Unowned Star / Rising Gem StepCard (25% off)
     * Slot 2: Rare Club Builder Cosmetic (locked Kit, Palette, Emblem, Shape or Pattern at 25% off)
     * Slot 3: Exclusive Tiki-Taka X/O Mark Style (from 8 themes at 25% off)
     * Slot 4: Discounted Premium StepPack (All-Star or Legend Pack at 35% off)
     * Slot 5: Vault Mystery Crate (Surprise Pack, Rare Card, or Coin Jackpot!)
     */
    fun generateDailyVaultOffers(
        dateStr: String = StepHubDailyClock.todayDate(),
        catalog: List<StepCard>,
        collectionState: StepCardCollectionState,
        clubState: MyClubState,
        unlockedTikiTakaMarks: Set<String>,
        purchasedSlotsToday: Set<Int>,
        refreshCount: Int = 0
    ): List<DailyVaultOffer> {
        val rng = Random(StepHubDailyClock.daySeed("daily_vault_r$refreshCount", dateStr))
        val offers = mutableListOf<DailyVaultOffer>()

        val sortedCatalog = catalog.sortedBy { it.id }
        val ownedIds = collectionState.ownedCardCounts.filterValues { it > 0 }.keys
        val unownedStars = sortedCatalog.filter { it.id !in ownedIds && it.ovr >= 82 }
        val unownedAny = sortedCatalog.filter { it.id !in ownedIds }
        val cardPool = when {
            unownedStars.isNotEmpty() -> unownedStars
            unownedAny.isNotEmpty() -> unownedAny
            else -> sortedCatalog.filter { it.ovr >= 84 }.ifEmpty { sortedCatalog }
        }

        // Slot 0: Featured Elite Unowned StepCard
        val pickedCard0 = cardPool.takeIf { it.isNotEmpty() }?.let { it[rng.nextInt(it.size)] }
        if (pickedCard0 != null) {
            val basePrice = when (pickedCard0.rarity) {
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
                    id = "vault_card0_${dateStr}_${refreshCount}_${pickedCard0.id}",
                    kind = VaultOfferKind.FEATURED_CARD,
                    title = pickedCard0.name,
                    subtitle = "${pickedCard0.ovr} OVR • ${pickedCard0.position} • ${pickedCard0.club}",
                    badgeText = if (pickedCard0.id !in ownedIds) "NEW FOR BINDER" else "ELITE FEATURED",
                    originalCostCoins = basePrice,
                    saleCostCoins = salePrice,
                    featuredCard = pickedCard0,
                    purchasedToday = 0 in purchasedSlotsToday
                )
            )
        }

        // Slot 1: Second Featured Star / Rising Gem StepCard (distinct from Slot 0)
        val secondPool = (unownedAny.filter { it.id != pickedCard0?.id && it.ovr in 76..86 }
            .ifEmpty { cardPool.filter { it.id != pickedCard0?.id } })
        val pickedCard1 = secondPool.takeIf { it.isNotEmpty() }?.let { it[rng.nextInt(it.size)] }
        if (pickedCard1 != null) {
            val basePrice = when (pickedCard1.rarity) {
                StepCardRarity.STEP_LEGEND -> 360
                StepCardRarity.ALL_STAR -> 240
                StepCardRarity.CAPTAIN -> 160
                StepCardRarity.FIRST_TEAM -> 110
                StepCardRarity.ACADEMY -> 75
            }
            val salePrice = (basePrice * 0.75f).toInt().coerceAtLeast(50)
            offers.add(
                DailyVaultOffer(
                    slotIndex = 1,
                    id = "vault_card1_${dateStr}_${refreshCount}_${pickedCard1.id}",
                    kind = VaultOfferKind.FEATURED_CARD,
                    title = pickedCard1.name,
                    subtitle = "${pickedCard1.ovr} OVR • ${pickedCard1.league} • ${pickedCard1.club}",
                    badgeText = "SCOUT PICK 25% OFF",
                    originalCostCoins = basePrice,
                    saleCostCoins = salePrice,
                    featuredCard = pickedCard1,
                    purchasedToday = 1 in purchasedSlotsToday
                )
            )
        }

        // Slot 2: Rare Club Builder Cosmetic (Kit, Palette, Emblem, Crest Shape, or Crest Pattern)
        val clubCosmeticCandidates = buildList {
            ClubKitPattern.entries
                .filter { it.costCoins > 0 && it.id !in clubState.unlockedKits }
                .forEach { add(VaultCosmeticTarget.Kit(it)) }
            ClubColorPalette.entries
                .filter { it.costCoins > 0 && it.id !in clubState.unlockedPalettes }
                .forEach { add(VaultCosmeticTarget.Palette(it)) }
            CrestEmblem.entries
                .filter { it.costCoins > 0 && it.id !in clubState.unlockedEmblems }
                .forEach { add(VaultCosmeticTarget.Emblem(it)) }
            CrestShape.entries
                .filter { it.costCoins > 0 && it.id !in clubState.unlockedShapes }
                .forEach { add(VaultCosmeticTarget.Shape(it)) }
            CrestPattern.entries
                .filter { it.costCoins > 0 && it.id !in clubState.unlockedPatterns }
                .forEach { add(VaultCosmeticTarget.Pattern(it)) }
        }
        val chosenClubCosmetic = (clubCosmeticCandidates.ifEmpty {
            listOf(VaultCosmeticTarget.Kit(ClubKitPattern.VIP_GOLD_TRIM))
        }).let { it[rng.nextInt(it.size)] }

        val (cosTitle, cosSubtitle, cosBadge, cosOrig) = when (chosenClubCosmetic) {
            is VaultCosmeticTarget.Kit -> Quad("${chosenClubCosmetic.kit.label} Kit", "Rare Club Home Jersey pattern", "CLUB KIT", chosenClubCosmetic.kit.costCoins)
            is VaultCosmeticTarget.Palette -> Quad("${chosenClubCosmetic.palette.label} Colors", "Rare Club & Card colour palette", "CLUB THEME", chosenClubCosmetic.palette.costCoins)
            is VaultCosmeticTarget.Emblem -> Quad("${chosenClubCosmetic.emblem.label} Emblem", "Rare Crest centerpiece emblem", "CLUB CREST", chosenClubCosmetic.emblem.costCoins)
            is VaultCosmeticTarget.Shape -> Quad("${chosenClubCosmetic.shape.label} Shield", "Rare Club Crest silhouette", "CREST SHAPE", chosenClubCosmetic.shape.costCoins)
            is VaultCosmeticTarget.Pattern -> Quad("${chosenClubCosmetic.pattern.label} Crest", "Rare Club Crest pattern", "CREST STYLE", chosenClubCosmetic.pattern.costCoins)
            is VaultCosmeticTarget.TikiTakaMark -> Quad(chosenClubCosmetic.mark.title, chosenClubCosmetic.mark.subtitle, "TIKI-TAKA MARK", chosenClubCosmetic.mark.costCoins)
        }
        offers.add(
            DailyVaultOffer(
                slotIndex = 2,
                id = "vault_clubcos_${dateStr}_$refreshCount",
                kind = VaultOfferKind.RARE_COSMETIC,
                title = cosTitle,
                subtitle = cosSubtitle,
                badgeText = cosBadge,
                originalCostCoins = cosOrig,
                saleCostCoins = (cosOrig * 0.75f).toInt().coerceAtLeast(55),
                cosmeticTarget = chosenClubCosmetic,
                purchasedToday = 2 in purchasedSlotsToday || clubCosmeticCandidates.isEmpty()
            )
        )

        // Slot 3: Exclusive Tiki-Taka X/O Mark Style
        val lockedMarks = TikiTakaMarkStyle.entries.filter { it.costCoins > 0 && it.id !in unlockedTikiTakaMarks }
        val chosenMark = (lockedMarks.ifEmpty { TikiTakaMarkStyle.entries.filter { it.costCoins > 0 } })
            .let { it[rng.nextInt(it.size)] }
        offers.add(
            DailyVaultOffer(
                slotIndex = 3,
                id = "vault_mark_${dateStr}_${refreshCount}_${chosenMark.id}",
                kind = VaultOfferKind.RARE_COSMETIC,
                title = chosenMark.title,
                subtitle = chosenMark.subtitle,
                badgeText = "TIKI-TAKA MARK",
                originalCostCoins = chosenMark.costCoins,
                saleCostCoins = (chosenMark.costCoins * 0.75f).toInt().coerceAtLeast(150),
                cosmeticTarget = VaultCosmeticTarget.TikiTakaMark(chosenMark),
                purchasedToday = 3 in purchasedSlotsToday || lockedMarks.isEmpty()
            )
        )

        // Slot 4: Discounted Premium StepPack (35% off)
        val packTier = if (rng.nextBoolean()) StepPackTier.LEGEND else StepPackTier.ELITE
        val discountedPackPrice = (packTier.costCoins * 0.65f).toInt()
        offers.add(
            DailyVaultOffer(
                slotIndex = 4,
                id = "vault_pack_${dateStr}_${refreshCount}_${packTier.id}",
                kind = VaultOfferKind.DISCOUNTED_PACK,
                title = "Vault ${packTier.title}",
                subtitle = "${packTier.subtitle} • 1 per day",
                badgeText = "35% OFF PACK",
                originalCostCoins = packTier.costCoins,
                saleCostCoins = discountedPackPrice,
                packTier = packTier,
                purchasedToday = 4 in purchasedSlotsToday
            )
        )

        // Slot 5: Vault Mystery Crate (Surprise Pack, Star StepCard, or Coin + XP Jackpot!)
        offers.add(
            DailyVaultOffer(
                slotIndex = 5,
                id = "vault_crate_${dateStr}_$refreshCount",
                kind = VaultOfferKind.MYSTERY_CRATE,
                title = "Vault Mystery Crate",
                subtitle = "Surprise pull: Elite/Legend Pack, Rare Card, or +180 Coins Jackpot!",
                badgeText = "MYSTERY DROP",
                originalCostCoins = 140,
                saleCostCoins = 95,
                packTier = StepPackTier.ELITE,
                purchasedToday = 5 in purchasedSlotsToday
            )
        )

        return offers
    }

    private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
}
