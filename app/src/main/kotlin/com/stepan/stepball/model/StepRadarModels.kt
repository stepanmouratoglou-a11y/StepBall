package com.stepan.stepball.model

import java.text.Normalizer
import kotlin.math.abs
import kotlin.random.Random

enum class RadarTileStatus {
    EXACT, // Green
    CLOSE, // Yellow (same continent, former club, adjacent sector, or within ±2 OVR)
    MISS   // Slate/Grey
}

enum class RadarArrow(val symbol: String, val emoji: String) {
    NONE("", ""),
    UP("↑", "⬆️"),
    DOWN("↓", "⬇️")
}

enum class RadarMode(val label: String) {
    DAILY("Daily Radar"),
    ARCADE("Unlimited Arcade")
}

enum class RadarPoolFilter(val label: String, val minOvr: Int) {
    ALL_STARS("Stars (77+)", 77),
    FULL_POOL("Full Pool", 0)
}

enum class RadarPingType(val title: String) {
    TOP_STAT("Peak StepCard Stat"),
    BIO_INTEL("Jersey & Age Scan"),
    SIGNATURE_SCAN("Rarity & Name Initial")
}

data class RadarScoutPing(
    val type: RadarPingType,
    val badge: String,
    val detail: String
)

data class RadarGuessRow(
    val guessedCard: StepCard,
    val nationStatus: RadarTileStatus,
    val leagueStatus: RadarTileStatus,
    val clubStatus: RadarTileStatus,
    val clubIsFormer: Boolean,
    val positionStatus: RadarTileStatus,
    val ovrStatus: RadarTileStatus,
    val ovrArrow: RadarArrow,
    val remainingInRange: Int
) {
    val isExactHit: Boolean
        get() = nationStatus == RadarTileStatus.EXACT &&
            leagueStatus == RadarTileStatus.EXACT &&
            clubStatus == RadarTileStatus.EXACT &&
            positionStatus == RadarTileStatus.EXACT &&
            ovrStatus == RadarTileStatus.EXACT &&
            ovrArrow == RadarArrow.NONE
}

data class RadarConstraintSummary(
    val confirmedNation: String? = null,
    val confirmedContinent: String? = null,
    val confirmedLeague: String? = null,
    val confirmedClub: String? = null,
    val formerClubs: Set<String> = emptySet(),
    val confirmedPosition: String? = null,
    val minOvr: Int = 50,
    val maxOvr: Int = 99
)

object StepRadarEngine {
    const val MAX_GUESSES = 8
    const val FREE_PING_AFTER_GUESS = 4
    const val PAID_PING_COST_COINS = 25

    fun normalizeText(raw: String): String {
        val decomposed = Normalizer.normalize(raw.trim().lowercase(), Normalizer.Form.NFD)
        return decomposed
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .replace(Regex("[^a-z0-9 ]"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun canonicalClub(raw: String): String {
        val norm = normalizeText(raw)
        return CLUB_ALIASES[norm] ?: norm
    }

    fun continentOf(nationality: String): String {
        val norm = normalizeText(nationality)
        return NATION_CONTINENT[norm] ?: "OTHER"
    }

    fun shortClubLabel(club: String): String {
        val c = club.trim()
        return SHORT_CLUB_LABELS[c.lowercase()] ?: when {
            c.length <= 10 -> c
            else -> c.split(" ").firstOrNull()?.take(9) ?: c.take(9)
        }
    }

    fun shortLeagueLabel(league: String): String = when (league.trim().lowercase()) {
        "premier league" -> "EPL"
        "la liga" -> "LaLiga"
        "serie a" -> "Serie A"
        "bundesliga" -> "Buli"
        "ligue 1" -> "Ligue 1"
        "champions league" -> "UCL"
        else -> league.take(7)
    }

    /**
     * Builds a normalized-name -> set of canonicalized club names map from `players_master.json`
     * (reusing TikiTakaEngine's cached players with zero extra JSON parsing).
     */
    fun buildClubHistoryIndex(masterPlayers: List<GridPlayer>): Map<String, Set<String>> {
        val index = HashMap<String, MutableSet<String>>(masterPlayers.size * 2)
        masterPlayers.forEach { gp ->
            val clubs = gp.clubs.mapTo(HashSet()) { canonicalClub(it) }
            if (clubs.isEmpty()) return@forEach
            val fullKey = normalizeText(gp.name)
            if (fullKey.isNotBlank()) {
                index.getOrPut(fullKey) { HashSet() }.addAll(clubs)
            }
            // Also index abbreviated form like "b saka" from "bukayo saka" so StepCard short names match
            val parts = fullKey.split(" ").filter { it.isNotBlank() }
            if (parts.size >= 2) {
                val abbrev = "${parts.first().first()} ${parts.last()}"
                index.getOrPut(abbrev) { HashSet() }.addAll(clubs)
            }
        }
        return index
    }

    /**
     * Resolves all canonicalized clubs (current + former) that [card] has played for.
     */
    fun clubsPlayedBy(
        card: StepCard,
        clubHistoryIndex: Map<String, Set<String>>
    ): Set<String> {
        val result = HashSet<String>()
        result.add(canonicalClub(card.club))
        val nameKey = normalizeText(card.name)
        val shortKey = normalizeText(card.shortName)
        clubHistoryIndex[nameKey]?.let { result.addAll(it) }
        clubHistoryIndex[shortKey]?.let { result.addAll(it) }
        return result
    }

    private fun isAdjacentPosition(a: String, b: String): Boolean {
        val pa = a.uppercase()
        val pb = b.uppercase()
        if (pa == pb) return false
        return (pa == "FWD" && pb == "MID") ||
            (pa == "MID" && pb == "FWD") ||
            (pa == "MID" && pb == "DEF") ||
            (pa == "DEF" && pb == "MID")
    }

    fun evaluateGuess(
        guess: StepCard,
        target: StepCard,
        clubHistoryIndex: Map<String, Set<String>>,
        remainingInRange: Int = 0
    ): RadarGuessRow {
        val nationStatus = when {
            normalizeText(guess.nationality) == normalizeText(target.nationality) -> RadarTileStatus.EXACT
            continentOf(guess.nationality) != "OTHER" &&
                continentOf(guess.nationality) == continentOf(target.nationality) -> RadarTileStatus.CLOSE
            else -> RadarTileStatus.MISS
        }

        val leagueStatus = if (normalizeText(guess.league) == normalizeText(target.league)) {
            RadarTileStatus.EXACT
        } else {
            RadarTileStatus.MISS
        }

        val guessClubCanon = canonicalClub(guess.club)
        val targetClubCanon = canonicalClub(target.club)
        val targetHistory = clubsPlayedBy(target, clubHistoryIndex)
        val isFormerClub = guessClubCanon != targetClubCanon && guessClubCanon in targetHistory
        val clubStatus = when {
            guessClubCanon == targetClubCanon -> RadarTileStatus.EXACT
            isFormerClub -> RadarTileStatus.CLOSE
            else -> RadarTileStatus.MISS
        }

        val positionStatus = when {
            guess.position.equals(target.position, ignoreCase = true) -> RadarTileStatus.EXACT
            isAdjacentPosition(guess.position, target.position) -> RadarTileStatus.CLOSE
            else -> RadarTileStatus.MISS
        }

        val ovrDiff = target.ovr - guess.ovr
        val ovrStatus = when {
            ovrDiff == 0 -> RadarTileStatus.EXACT
            abs(ovrDiff) <= 2 -> RadarTileStatus.CLOSE
            else -> RadarTileStatus.MISS
        }
        val ovrArrow = when {
            ovrDiff > 0 -> RadarArrow.UP
            ovrDiff < 0 -> RadarArrow.DOWN
            else -> RadarArrow.NONE
        }

        return RadarGuessRow(
            guessedCard = guess,
            nationStatus = nationStatus,
            leagueStatus = leagueStatus,
            clubStatus = clubStatus,
            clubIsFormer = isFormerClub,
            positionStatus = positionStatus,
            ovrStatus = ovrStatus,
            ovrArrow = ovrArrow,
            remainingInRange = remainingInRange
        )
    }

    /**
     * Counts how many players in [pool] are still 100% consistent with every clue received so far.
     * Powers the live glowing Radar Counter (e.g. 478 -> 64 -> 9 -> 1).
     */
    fun countPlayersInRange(
        pool: List<StepCard>,
        guesses: List<RadarGuessRow>,
        clubHistoryIndex: Map<String, Set<String>>
    ): Int {
        if (guesses.isEmpty()) return pool.size
        return pool.count { candidate ->
            guesses.all { row ->
                val sim = evaluateGuess(row.guessedCard, candidate, clubHistoryIndex)
                sim.nationStatus == row.nationStatus &&
                    sim.leagueStatus == row.leagueStatus &&
                    sim.clubStatus == row.clubStatus &&
                    sim.positionStatus == row.positionStatus &&
                    sim.ovrStatus == row.ovrStatus &&
                    sim.ovrArrow == row.ovrArrow
            }
        }.coerceAtLeast(1)
    }

    fun summarizeConstraints(guesses: List<RadarGuessRow>): RadarConstraintSummary {
        var confirmedNation: String? = null
        var confirmedContinent: String? = null
        var confirmedLeague: String? = null
        var confirmedClub: String? = null
        val formerClubs = mutableSetOf<String>()
        var confirmedPosition: String? = null
        var minOvr = 50
        var maxOvr = 99

        guesses.forEach { row ->
            val card = row.guessedCard
            if (row.nationStatus == RadarTileStatus.EXACT) {
                confirmedNation = card.nationality
                confirmedContinent = continentOf(card.nationality)
            } else if (row.nationStatus == RadarTileStatus.CLOSE && confirmedContinent == null) {
                confirmedContinent = continentOf(card.nationality)
            }
            if (row.leagueStatus == RadarTileStatus.EXACT) {
                confirmedLeague = card.league
            }
            if (row.clubStatus == RadarTileStatus.EXACT) {
                confirmedClub = card.club
            } else if (row.clubStatus == RadarTileStatus.CLOSE) {
                formerClubs.add(card.club)
            }
            if (row.positionStatus == RadarTileStatus.EXACT) {
                confirmedPosition = card.position
            }
            when (row.ovrStatus) {
                RadarTileStatus.EXACT -> {
                    minOvr = card.ovr
                    maxOvr = card.ovr
                }
                RadarTileStatus.CLOSE -> {
                    if (row.ovrArrow == RadarArrow.UP) {
                        minOvr = maxOf(minOvr, card.ovr + 1)
                        maxOvr = minOf(maxOvr, card.ovr + 2)
                    } else if (row.ovrArrow == RadarArrow.DOWN) {
                        minOvr = maxOf(minOvr, card.ovr - 2)
                        maxOvr = minOf(maxOvr, card.ovr - 1)
                    }
                }
                RadarTileStatus.MISS -> {
                    if (row.ovrArrow == RadarArrow.UP) {
                        minOvr = maxOf(minOvr, card.ovr + 3)
                    } else if (row.ovrArrow == RadarArrow.DOWN) {
                        maxOvr = minOf(maxOvr, card.ovr - 3)
                    }
                }
            }
        }
        return RadarConstraintSummary(
            confirmedNation = confirmedNation,
            confirmedContinent = confirmedContinent,
            confirmedLeague = confirmedLeague,
            confirmedClub = confirmedClub,
            formerClubs = formerClubs,
            confirmedPosition = confirmedPosition,
            minOvr = minOvr,
            maxOvr = maxOf(minOvr, maxOvr)
        )
    }

    /**
     * Generates the next guaranteed Scout Ping clue for [target].
     */
    fun nextScoutPing(
        target: StepCard,
        alreadyRevealed: Set<RadarPingType>
    ): RadarScoutPing? {
        if (RadarPingType.TOP_STAT !in alreadyRevealed) {
            val bestStat = StepCardStatType.entries.maxByOrNull { target.stats.valueOf(it) }
                ?: StepCardStatType.ATK
            val statVal = target.stats.valueOf(bestStat)
            return RadarScoutPing(
                type = RadarPingType.TOP_STAT,
                badge = "$statVal ${bestStat.label}",
                detail = "Highest StepCard stat: $statVal ${bestStat.fullName} (${bestStat.label})"
            )
        }
        if (RadarPingType.BIO_INTEL !in alreadyRevealed) {
            val shirtText = target.shirtNumber?.let { "#$it • " } ?: ""
            return RadarScoutPing(
                type = RadarPingType.BIO_INTEL,
                badge = "${shirtText}Age ${target.age}",
                detail = if (target.shirtNumber != null) {
                    "Wears shirt #${target.shirtNumber} • Age ${target.age}"
                } else {
                    "Age ${target.age} • ${target.seasonTotals.goals}G / ${target.seasonTotals.assists}A this season"
                }
            )
        }
        if (RadarPingType.SIGNATURE_SCAN !in alreadyRevealed) {
            val firstLetter = target.name.trim().firstOrNull()?.uppercaseChar() ?: '?'
            return RadarScoutPing(
                type = RadarPingType.SIGNATURE_SCAN,
                badge = "${target.rarity.label} • \"$firstLetter...\"",
                detail = "${target.rarity.label} card • Name starts with \"$firstLetter\""
            )
        }
        return null
    }

    fun poolForFilter(catalog: List<StepCard>, filter: RadarPoolFilter): List<StepCard> {
        val filtered = catalog.filter { it.ovr >= filter.minOvr }
        return if (filtered.size >= 25) filtered else catalog
    }

    /**
     * Deterministic Daily Radar target from recognizable stars (78+ OVR) so every player gets
     * the exact same footballer each day with zero backend setup.
     */
    fun pickDailyTarget(catalog: List<StepCard>, dateStr: String): StepCard {
        val stars = catalog.filter { it.ovr >= 78 }.sortedBy { it.id }
        val pool = stars.ifEmpty { catalog.sortedBy { it.id } }
        val seed = "StepRadar::Daily::$dateStr".fold(1125899906842597L) { acc, ch ->
            acc * 31L + ch.code.toLong()
        }
        val idx = Random(seed).nextInt(pool.size)
        return pool[idx]
    }

    fun pickArcadeTarget(
        catalog: List<StepCard>,
        filter: RadarPoolFilter,
        excludeIds: Set<Int> = emptySet(),
        random: Random = Random(System.nanoTime())
    ): StepCard {
        val base = poolForFilter(catalog, filter)
        val candidates = base.filterNot { it.id in excludeIds }.ifEmpty { base }
        return candidates[random.nextInt(candidates.size)]
    }

    fun searchPlayers(
        pool: List<StepCard>,
        query: String,
        alreadyGuessedIds: Set<Int>,
        limit: Int = 8
    ): List<StepCard> {
        val q = normalizeText(query)
        if (q.length < 2) return emptyList()
        return pool
            .asSequence()
            .filter { it.id !in alreadyGuessedIds }
            .mapNotNull { card ->
                val nName = normalizeText(card.name)
                val nShort = normalizeText(card.shortName)
                val nClub = normalizeText(card.club)
                val nNat = normalizeText(card.nationality)
                val score = when {
                    nName.startsWith(q) || nShort.startsWith(q) -> 4
                    nName.split(" ").any { it.startsWith(q) } -> 3
                    nName.contains(q) || nShort.contains(q) -> 2
                    nClub.contains(q) || nNat.contains(q) -> 1
                    else -> 0
                }
                if (score > 0) score to card else null
            }
            .sortedWith(compareByDescending<Pair<Int, StepCard>> { it.first }.thenByDescending { it.second.ovr })
            .take(limit)
            .map { it.second }
            .toList()
    }

    /**
     * Coin & XP payouts matching StepRadar's arcade tiers:
     * - 1–3 guesses: +75 Coins (Master Scout)
     * - 4–5 guesses: +50 Coins (Sharp Radar)
     * - 6–8 guesses: +25 Coins (Locked On)
     * Daily mode adds +15 bonus Coins on a win.
     */
    fun calculateRewards(
        won: Boolean,
        guessCount: Int,
        isDaily: Boolean
    ): Triple<String, Int, Int> {
        if (!won) return Triple("Signal Lost", 10, 30)
        val dailyBonus = if (isDaily) 15 else 0
        return when (guessCount) {
            in 1..3 -> Triple("Master Scout", 75 + dailyBonus, 120)
            in 4..5 -> Triple("Sharp Radar", 50 + dailyBonus, 90)
            else -> Triple("Locked On", 25 + dailyBonus, 65)
        }
    }

    fun buildShareGrid(
        dateStr: String,
        won: Boolean,
        guesses: List<RadarGuessRow>,
        isDaily: Boolean,
        pingsUsed: Int
    ): String {
        val header = if (isDaily) {
            "StepRadar $dateStr • ${if (won) "${guesses.size}/$MAX_GUESSES" else "X/$MAX_GUESSES"} 🎯"
        } else {
            "StepRadar Arcade • ${if (won) "${guesses.size}/$MAX_GUESSES" else "X/$MAX_GUESSES"} 🎯"
        }
        val lines = guesses.map { row ->
            fun tile(s: RadarTileStatus) = when (s) {
                RadarTileStatus.EXACT -> "🟩"
                RadarTileStatus.CLOSE -> "🟨"
                RadarTileStatus.MISS -> "⬜"
            }
            "${tile(row.nationStatus)}${tile(row.leagueStatus)}${tile(row.clubStatus)}${tile(row.positionStatus)}${tile(row.ovrStatus)}${row.ovrArrow.emoji}"
        }
        val pingLine = if (pingsUsed > 0) "\nScout Pings used: $pingsUsed" else ""
        return (listOf(header) + lines).joinToString("\n") + pingLine
    }

    private val CLUB_ALIASES: Map<String, String> = mapOf(
        "manchester united" to "man utd",
        "manchester united f c" to "man utd",
        "man united" to "man utd",
        "man utd" to "man utd",
        "manchester city" to "man city",
        "manchester city f c" to "man city",
        "man city" to "man city",
        "tottenham hotspur" to "tottenham",
        "spurs" to "tottenham",
        "wolverhampton wanderers" to "wolves",
        "wolves" to "wolves",
        "newcastle united" to "newcastle",
        "west ham united" to "west ham",
        "brighton hove albion" to "brighton",
        "brighton and hove albion" to "brighton",
        "nottingham forest" to "nottingham forest",
        "forest" to "nottingham forest",
        "leicester city" to "leicester",
        "ipswich town" to "ipswich",
        "crystal palace" to "crystal palace",
        "aston villa" to "aston villa",
        "afc bournemouth" to "bournemouth",
        "fc barcelona" to "barcelona",
        "real madrid cf" to "real madrid",
        "atletico madrid" to "atletico madrid",
        "atletico de madrid" to "atletico madrid",
        "club atletico de madrid" to "atletico madrid",
        "athletic bilbao" to "athletic club",
        "athletic club" to "athletic club",
        "sevilla fc" to "sevilla",
        "real betis balompie" to "real betis",
        "rc celta de vigo" to "celta vigo",
        "celta de vigo" to "celta vigo",
        "ud las palmas" to "las palmas",
        "cd leganes" to "leganes",
        "paris saint germain" to "paris sg",
        "psg" to "paris sg",
        "fc bayern munich" to "bayern munich",
        "bayern munchen" to "bayern munich",
        "borussia dortmund" to "bor dortmund",
        "bor dortmund" to "bor dortmund",
        "inter milan" to "inter",
        "fc internazionale milano" to "inter"
    )

    private val SHORT_CLUB_LABELS: Map<String, String> = mapOf(
        "manchester united" to "Man Utd",
        "manchester city" to "Man City",
        "nottingham forest" to "Nottm For",
        "crystal palace" to "Palace",
        "athletic club" to "Athletic",
        "atletico madrid" to "Atlético",
        "real madrid" to "R. Madrid",
        "real sociedad" to "Sociedad",
        "real betis" to "Betis",
        "aston villa" to "A. Villa",
        "bournemouth" to "B'mouth",
        "southampton" to "Soton",
        "tottenham" to "Spurs",
        "newcastle" to "Newcastle",
        "liverpool" to "Liverpool",
        "barcelona" to "Barça",
        "villarreal" to "Villarreal",
        "celta vigo" to "Celta",
        "las palmas" to "Las Palmas"
    )

    private val NATION_CONTINENT: Map<String, String> = mapOf(
        // Europe
        "england" to "Europe", "spain" to "Europe", "france" to "Europe",
        "germany" to "Europe", "italy" to "Europe", "portugal" to "Europe",
        "netherlands" to "Europe", "belgium" to "Europe", "croatia" to "Europe",
        "norway" to "Europe", "sweden" to "Europe", "denmark" to "Europe",
        "switzerland" to "Europe", "austria" to "Europe", "poland" to "Europe",
        "serbia" to "Europe", "scotland" to "Europe", "wales" to "Europe",
        "ireland" to "Europe", "republic of ireland" to "Europe", "northern ireland" to "Europe",
        "czechia" to "Europe", "czech republic" to "Europe", "slovakia" to "Europe",
        "slovenia" to "Europe", "hungary" to "Europe", "romania" to "Europe",
        "bulgaria" to "Europe", "greece" to "Europe", "turkey" to "Europe",
        "turkiye" to "Europe", "ukraine" to "Europe", "finland" to "Europe",
        "iceland" to "Europe", "bosnia and herzegovina" to "Europe", "montenegro" to "Europe",
        "albania" to "Europe", "kosovo" to "Europe", "north macedonia" to "Europe",
        "georgia" to "Europe", "armenia" to "Europe", "luxembourg" to "Europe",
        "israel" to "Europe", "cyprus" to "Europe", "russia" to "Europe",
        // South America
        "brazil" to "South America", "argentina" to "South America", "uruguay" to "South America",
        "colombia" to "South America", "chile" to "South America", "ecuador" to "South America",
        "paraguay" to "South America", "peru" to "South America", "venezuela" to "South America",
        "bolivia" to "South America",
        // Africa
        "morocco" to "Africa", "senegal" to "Africa", "egypt" to "Africa",
        "nigeria" to "Africa", "ghana" to "Africa", "cameroon" to "Africa",
        "cote d ivoire" to "Africa", "ivory coast" to "Africa", "algeria" to "Africa",
        "tunisia" to "Africa", "mali" to "Africa", "burkina faso" to "Africa",
        "guinea" to "Africa", "congo dr" to "Africa", "dr congo" to "Africa",
        "south africa" to "Africa", "gabon" to "Africa", "zambia" to "Africa",
        "zimbabwe" to "Africa", "angola" to "Africa", "mozambique" to "Africa",
        "gambia" to "Africa", "guinea bissau" to "Africa", "cape verde" to "Africa",
        "togo" to "Africa", "benin" to "Africa", "kenya" to "Africa",
        // North & Central America
        "usa" to "North America", "united states" to "North America", "canada" to "North America",
        "mexico" to "North America", "jamaica" to "North America", "costa rica" to "North America",
        "panama" to "North America", "honduras" to "North America", "trinidad and tobago" to "North America",
        "dominican republic" to "North America", "suriname" to "North America",
        // Asia
        "japan" to "Asia", "south korea" to "Asia", "korea republic" to "Asia",
        "iran" to "Asia", "saudi arabia" to "Asia", "qatar" to "Asia",
        "iraq" to "Asia", "uzbekistan" to "Asia", "china" to "Asia",
        "indonesia" to "Asia", "jordan" to "Asia", "syria" to "Asia",
        // Oceania
        "australia" to "Oceania", "new zealand" to "Oceania"
    )
}
