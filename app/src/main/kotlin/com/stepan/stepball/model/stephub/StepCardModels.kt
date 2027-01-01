package com.stepan.stepball.model

import androidx.compose.ui.graphics.Color

enum class StepCardRarity(
    val id: String,
    val label: String,
    val quickSellCoins: Int,
    val gradientColors: List<Color>,
    val borderColor: Color,
    val accentColor: Color,
    val badgeBg: Color,
    val badgeFg: Color,
    val hasAnimatedShimmer: Boolean
) {
    STEP_LEGEND(
        id = "STEP_LEGEND",
        label = "StepLegend",
        quickSellCoins = 160,
        gradientColors = listOf(Color(0xFF14110E), Color(0xFF3E2908), Color(0xFF9E6B13), Color(0xFF103E26)),
        borderColor = Color(0xFFFCE39D),
        accentColor = Color(0xFFF4CA64),
        badgeBg = Color(0xFFF4CA64),
        badgeFg = Color(0xFF2B1800),
        hasAnimatedShimmer = true
    ),
    ALL_STAR(
        id = "ALL_STAR",
        label = "All-Star",
        quickSellCoins = 90,
        gradientColors = listOf(Color(0xFF4A0410), Color(0xFF950A1A), Color(0xFFC2303B), Color(0xFF7B2446)),
        borderColor = Color(0xFFFFB8B8),
        accentColor = Color(0xFFFFD3D0),
        badgeBg = Color(0xFFFFD3D0),
        badgeFg = Color(0xFF410005),
        hasAnimatedShimmer = true
    ),
    CAPTAIN(
        id = "CAPTAIN",
        label = "Captain",
        quickSellCoins = 45,
        gradientColors = listOf(Color(0xFF0A1C47), Color(0xFF1B3F94), Color(0xFF2563EB), Color(0xFF0F2D6B)),
        borderColor = Color(0xFF93C5FD),
        accentColor = Color(0xFFDBEAFE),
        badgeBg = Color(0xFFDBEAFE),
        badgeFg = Color(0xFF0A1C47),
        hasAnimatedShimmer = false
    ),
    FIRST_TEAM(
        id = "FIRST_TEAM",
        label = "First Team",
        quickSellCoins = 25,
        gradientColors = listOf(Color(0xFF05331E), Color(0xFF0B6138), Color(0xFF15803D), Color(0xFF064E3B)),
        borderColor = Color(0xFF86EFAC),
        accentColor = Color(0xFFDCFCE7),
        badgeBg = Color(0xFFDCFCE7),
        badgeFg = Color(0xFF052E16),
        hasAnimatedShimmer = false
    ),
    ACADEMY(
        id = "ACADEMY",
        label = "Academy",
        quickSellCoins = 12,
        gradientColors = listOf(Color(0xFF2B2420), Color(0xFF57443A), Color(0xFF785A4B), Color(0xFF3E302A)),
        borderColor = Color(0xFFE7D3C5),
        accentColor = Color(0xFFF5ECEA),
        badgeBg = Color(0xFFF5ECEA),
        badgeFg = Color(0xFF2B2420),
        hasAnimatedShimmer = false
    );

    companion object {
        fun fromId(raw: String?): StepCardRarity =
            entries.find { it.id.equals(raw?.trim(), ignoreCase = true) } ?: ACADEMY
    }
}

enum class StepCardStatType(val key: String, val label: String, val fullName: String) {
    ATK("atk", "ATK", "Attacking"),
    CRE("cre", "CRE", "Creativity"),
    TEC("tec", "TEC", "Technique"),
    DEF("def", "DEF", "Defending"),
    PHY("phy", "PHY", "Physical"),
    IMP("imp", "IMP", "Impact")
}

data class StepCardStats(
    val atk: Int,
    val cre: Int,
    val tec: Int,
    val def: Int,
    val phy: Int,
    val imp: Int
) {
    fun valueOf(type: StepCardStatType): Int = when (type) {
        StepCardStatType.ATK -> atk
        StepCardStatType.CRE -> cre
        StepCardStatType.TEC -> tec
        StepCardStatType.DEF -> def
        StepCardStatType.PHY -> phy
        StepCardStatType.IMP -> imp
    }
}

data class StepCardSeasonTotals(
    val apps: Int = 0,
    val minutes: Int = 0,
    val goals: Int = 0,
    val assists: Int = 0
)

data class StepCard(
    val id: Int,
    val name: String,
    val shortName: String,
    val nationality: String,
    val age: Int,
    val club: String,
    val league: String,
    val position: String, // GK, DEF, MID, FWD
    val shirtNumber: Int? = null,
    val ovr: Int,
    val rarity: StepCardRarity,
    val stats: StepCardStats,
    val seasonTotals: StepCardSeasonTotals = StepCardSeasonTotals()
) {
    val nationCode: String
        get() {
            val clean = nationality.trim()
            if (clean.length <= 3) return clean.uppercase()
            return NATION_CODES[clean.lowercase()] ?: clean.take(3).uppercase()
        }

    val initials: String
        get() {
            val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            return when {
                parts.size >= 2 -> "${parts.first().first()}${parts.last().first()}".uppercase()
                parts.size == 1 -> parts[0].take(2).uppercase()
                else -> "SB"
            }
        }

    companion object {
        private val NATION_CODES = mapOf(
            "england" to "ENG",
            "france" to "FRA",
            "spain" to "ESP",
            "germany" to "GER",
            "italy" to "ITA",
            "portugal" to "POR",
            "brazil" to "BRA",
            "argentina" to "ARG",
            "netherlands" to "NED",
            "belgium" to "BEL",
            "croatia" to "CRO",
            "uruguay" to "URU",
            "colombia" to "COL",
            "morocco" to "MAR",
            "senegal" to "SEN",
            "egypt" to "EGY",
            "nigeria" to "NGA",
            "ghana" to "GHA",
            "cameroon" to "CMR",
            "ivory coast" to "CIV",
            "cote d'ivoire" to "CIV",
            "côte d'ivoire" to "CIV",
            "algeria" to "ALG",
            "tunisia" to "TUN",
            "guinea" to "GUI",
            "guinea-bissau" to "GNB",
            "mali" to "MLI",
            "burkina faso" to "BFA",
            "dr congo" to "COD",
            "congo dr" to "COD",
            "gabon" to "GAB",
            "gambia" to "GAM",
            "angola" to "ANG",
            "mozambique" to "MOZ",
            "south africa" to "RSA",
            "zambia" to "ZAM",
            "zimbabwe" to "ZIM",
            "cape verde" to "CPV",
            "norway" to "NOR",
            "sweden" to "SWE",
            "denmark" to "DEN",
            "switzerland" to "SUI",
            "austria" to "AUT",
            "poland" to "POL",
            "serbia" to "SER",
            "scotland" to "SCO",
            "wales" to "WAL",
            "ireland" to "IRL",
            "republic of ireland" to "IRL",
            "northern ireland" to "NIR",
            "united states" to "USA",
            "usa" to "USA",
            "canada" to "CAN",
            "mexico" to "MEX",
            "jamaica" to "JAM",
            "costa rica" to "CRC",
            "panama" to "PAN",
            "japan" to "JPN",
            "korea republic" to "KOR",
            "south korea" to "KOR",
            "australia" to "AUS",
            "iran" to "IRN",
            "saudi arabia" to "KSA",
            "uzbekistan" to "UZB",
            "turkey" to "TUR",
            "türkiye" to "TUR",
            "greece" to "GRE",
            "ukraine" to "UKR",
            "czech republic" to "CZE",
            "czechia" to "CZE",
            "slovakia" to "SVK",
            "slovenia" to "SVN",
            "hungary" to "HUN",
            "romania" to "ROU",
            "bulgaria" to "BUL",
            "georgia" to "GEO",
            "albania" to "ALB",
            "kosovo" to "KOS",
            "bosnia-herzegovina" to "BIH",
            "bosnia and herzegovina" to "BIH",
            "montenegro" to "MNE",
            "north macedonia" to "MKD",
            "finland" to "FIN",
            "iceland" to "ISL",
            "ecuador" to "ECU",
            "chile" to "CHI",
            "paraguay" to "PAR",
            "peru" to "PER",
            "venezuela" to "VEN",
            "bolivia" to "BOL"
        )
    }
}

enum class StepPackTier(
    val id: String,
    val title: String,
    val subtitle: String,
    val costCoins: Int,
    val cardCount: Int,
    val guaranteeLabel: String,
    val gradientColors: List<Color>,
    val accentColor: Color
) {
    ACADEMY(
        id = "academy_pack",
        title = "Club Pack",
        subtitle = "3 StepCards • Guaranteed First Team+",
        costCoins = 80,
        cardCount = 3,
        guaranteeLabel = "1× First Team+",
        gradientColors = listOf(Color(0xFF064E3B), Color(0xFF0F766E), Color(0xFF10B981)),
        accentColor = Color(0xFFA7F3D0)
    ),
    ELITE(
        id = "elite_pack",
        title = "All-Star Pack",
        subtitle = "3 StepCards • Guaranteed Captain+ & High All-Star Odds",
        costCoins = 200,
        cardCount = 3,
        guaranteeLabel = "1× Captain+",
        gradientColors = listOf(Color(0xFF4C1D95), Color(0xFF9333EA), Color(0xFFEC4899)),
        accentColor = Color(0xFFF5D0FE)
    ),
    LEGEND(
        id = "legend_pack",
        title = "Legend Pack",
        subtitle = "3 StepCards • Guaranteed All-Star+ & Boosted StepLegend!",
        costCoins = 420,
        cardCount = 3,
        guaranteeLabel = "1× All-Star+",
        gradientColors = listOf(Color(0xFF1C140A), Color(0xFF8F4E00), Color(0xFFF4CA64)),
        accentColor = Color(0xFFFCE39D)
    )
}

data class PackOpenResult(
    val tier: StepPackTier,
    val pulledCards: List<PulledStepCard>,
    val totalDuplicateRefundCoins: Int
)

data class PulledStepCard(
    val card: StepCard,
    val isNew: Boolean,
    val newCopyCount: Int
)

enum class DraftFormation(
    val id: String,
    val label: String,
    val defCount: Int,
    val midCount: Int,
    val fwdCount: Int
) {
    F_433("4-3-3", "4-3-3 Attack", defCount = 4, midCount = 3, fwdCount = 3),
    F_442("4-4-2", "4-4-2 Classic", defCount = 4, midCount = 4, fwdCount = 2),
    F_352("3-5-2", "3-5-2 Wingback", defCount = 3, midCount = 5, fwdCount = 2);

    val slotPositions: List<String>
        get() = buildList {
            repeat(fwdCount) { add("FWD") }
            repeat(midCount) { add("MID") }
            repeat(defCount) { add("DEF") }
            add("GK")
        }
}

data class StepCardCollectionState(
    val ownedCardCounts: Map<Int, Int> = emptyMap(), // cardId -> copies owned
    val packsOpened: Int = 0,
    val clashWins: Int = 0,
    val clashPlayed: Int = 0,
    val higherLowerBestStreak: Int = 0,
    val draftBestScore: Int = 0,
    val draftWins: Int = 0,
    val mysteryBestScore: Int = 0,
    val shootoutWins: Int = 0,
    val shootoutTopBins: Int = 0,
    val radarWins: Int = 0,
    val radarDailyStreak: Int = 0,
    val radarLastDailyDate: String = "",
    val radarLastDailyWon: Boolean = false,
    val radarLastDailyGuesses: Int = 0,
    val captainCardId: Int? = null,
    val pinnedCardIds: List<Int> = emptyList()
) {
    val uniqueOwnedCount: Int get() = ownedCardCounts.count { it.value > 0 }
    val totalDuplicateCount: Int get() = ownedCardCounts.values.sumOf { (it - 1).coerceAtLeast(0) }
    val unlockedCardIds: List<Int> get() = ownedCardCounts.filterValues { it > 0 }.keys.sorted()
}

data class CaptainPerk(
    val bonusPercent: Int,
    val eligibleModeIds: Set<String>,
    val specialtyLabel: String,
    val frameColors: List<Color>,
    val badgeColor: Color
) {
    val summaryText: String get() = "+$bonusPercent% XP on Tiki-Taka & $specialtyLabel"
}

/**
 * Gives StepCards real utility across StepBall:
 * - Active Captain cosmetic badge frame + XP bonus perk
 * - "Scouted" player familiarity badges inside Top 5 and Tiki-Taka search
 * - Top 3 Profile Card Showcase resolution (manual pins with rarest auto-fill)
 */
object StepCardUtility {
    const val MAX_PINNED_CARDS = 3

    private val rarityRank = mapOf(
        StepCardRarity.STEP_LEGEND to 5,
        StepCardRarity.ALL_STAR to 4,
        StepCardRarity.CAPTAIN to 3,
        StepCardRarity.FIRST_TEAM to 2,
        StepCardRarity.ACADEMY to 1
    )

    fun captainPerkFor(card: StepCard): CaptainPerk {
        val bonusPercent = when (card.rarity) {
            StepCardRarity.STEP_LEGEND -> 10
            StepCardRarity.ALL_STAR, StepCardRarity.CAPTAIN -> 7
            StepCardRarity.FIRST_TEAM, StepCardRarity.ACADEMY -> 5
        }
        val (specialtyModeId, specialtyLabel) = when (card.position.uppercase()) {
            "FWD" -> "top_5" to "Top 5"
            "MID" -> "step_mystery" to "Mystery Card"
            "DEF" -> "score" to "Guess Score"
            "GK" -> "missing_xi" to "Starting XI"
            else -> "top_5" to "Top 5"
        }
        val frameColors = when (card.rarity) {
            StepCardRarity.STEP_LEGEND -> listOf(Color(0xFFFCE39D), Color(0xFFC68A1E), Color(0xFF10C96F))
            StepCardRarity.ALL_STAR -> listOf(Color(0xFFFFB8B8), Color(0xFF950A1A), Color(0xFFF4CA64))
            StepCardRarity.CAPTAIN -> listOf(Color(0xFF93C5FD), Color(0xFF1D4ED8), Color(0xFF38BDF8))
            StepCardRarity.FIRST_TEAM -> listOf(Color(0xFF86EFAC), Color(0xFF007A33), Color(0xFF34D399))
            StepCardRarity.ACADEMY -> listOf(Color(0xFFE7D3C5), Color(0xFF785A4B), Color(0xFFD6B59C))
        }
        return CaptainPerk(
            bonusPercent = bonusPercent,
            eligibleModeIds = setOf("tiki_taka", specialtyModeId),
            specialtyLabel = specialtyLabel,
            frameColors = frameColors,
            badgeColor = card.rarity.accentColor
        )
    }

    /**
     * Applies the equipped Captain's XP perk if [modeId] matches.
     * Returns `(boostedXp, bonusXpAdded)`.
     */
    fun applyCaptainXpBonus(captain: StepCard?, modeId: String, rawXp: Int): Pair<Int, Int> {
        if (captain == null || rawXp <= 0) return rawXp to 0
        val perk = captainPerkFor(captain)
        if (modeId !in perk.eligibleModeIds) return rawXp to 0
        val bonus = ((rawXp * perk.bonusPercent) / 100f).toInt().coerceAtLeast(1)
        return (rawXp + bonus) to bonus
    }

    /**
     * Resolves up to 3 showcase cards for a user's Profile:
     * uses their manually pinned owned IDs first, then auto-fills remaining slots with their
     * rarest & highest-OVR owned cards so every collector immediately shines on their profile.
     */
    fun resolveShowcaseCards(
        unlockedIds: Collection<Int>,
        pinnedIds: List<Int>,
        catalog: List<StepCard>
    ): List<StepCard> {
        if (unlockedIds.isEmpty() || catalog.isEmpty()) return emptyList()
        val ownedSet = unlockedIds.toSet()
        val byId = catalog.associateBy { it.id }

        val manual = pinnedIds
            .distinct()
            .filter { it in ownedSet }
            .mapNotNull { byId[it] }
            .take(MAX_PINNED_CARDS)

        if (manual.size >= MAX_PINNED_CARDS) return manual

        val usedIds = manual.map { it.id }.toSet()
        val autoFill = ownedSet
            .asSequence()
            .filter { it !in usedIds }
            .mapNotNull { byId[it] }
            .sortedWith(
                compareByDescending<StepCard> { rarityRank[it.rarity] ?: 0 }
                    .thenByDescending { it.ovr }
                    .thenBy { it.name }
            )
            .take(MAX_PINNED_CARDS - manual.size)
            .toList()

        return manual + autoFill
    }

    fun normalizePlayerKey(raw: String): String {
        val decomposed = java.text.Normalizer.normalize(raw, java.text.Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
            .replace(Regex("[^a-z0-9\\s]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    /**
     * Builds normalized lookup keys from the player's owned StepCards so pulling a card
     * marks that player as "Scouted" inside Top 5 and Tiki-Taka search.
     * Supports both full names ("bruno fernandes") and abbreviated names ("b fernandes").
     */
    fun buildScoutedNameKeys(
        unlockedIds: Collection<Int>,
        catalog: List<StepCard>
    ): Set<String> {
        if (unlockedIds.isEmpty() || catalog.isEmpty()) return emptySet()
        val ownedSet = unlockedIds.toSet()
        val keys = mutableSetOf<String>()
        catalog.forEach { card ->
            if (card.id in ownedSet) {
                val full = normalizePlayerKey(card.name)
                val short = normalizePlayerKey(card.shortName)
                if (full.isNotBlank()) {
                    keys.add(full)
                    addInitialSurnameKey(full, keys)
                }
                if (short.isNotBlank()) {
                    keys.add(short)
                    addInitialSurnameKey(short, keys)
                }
            }
        }
        return keys
    }

    fun isPlayerScouted(playerName: String, scoutedKeys: Set<String>): Boolean {
        if (scoutedKeys.isEmpty() || playerName.isBlank()) return false
        val norm = normalizePlayerKey(playerName)
        if (norm in scoutedKeys) return true
        val parts = norm.split(" ").filter { it.isNotBlank() }
        if (parts.size >= 2) {
            val initialKey = "${parts.first().first()} ${parts.last()}"
            if (initialKey in scoutedKeys) return true
        }
        return false
    }

    private fun addInitialSurnameKey(normalized: String, out: MutableSet<String>) {
        val parts = normalized.split(" ").filter { it.isNotBlank() }
        if (parts.size >= 2 && parts.last().length >= 3) {
            out.add("${parts.first().first()} ${parts.last()}")
        }
    }
}
