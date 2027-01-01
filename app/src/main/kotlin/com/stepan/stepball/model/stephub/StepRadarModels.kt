package com.stepan.stepball.model

import android.content.Context
import org.json.JSONObject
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
    ALL_STARS("Famous Stars", 77),
    FULL_POOL("All Players", 0)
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

data class RadarMasterEntry(
    val name: String,
    val nationalities: List<String>,
    val primaryNationality: String? = null,
    val currentClub: String,
    val clubs: List<String>,
    val position: String,
    val trophies: List<String> = emptyList()
)

data class RadarSearchEntry(
    val card: StepCard,
    val nName: String,
    val nShort: String,
    val nAlias: String,
    val nClub: String,
    val nNat: String,
    val nameTokens: List<String>
)

data class RadarLoadedDatabase(
    val unifiedPool: List<StepCard>,
    val clubHistoryIndex: Map<String, Set<String>>,
    val fullNameAliases: Map<Int, String> = emptyMap(),
    val searchIndex: List<RadarSearchEntry> = emptyList()
)

object StepRadarEngine {
    const val MAX_GUESSES = 8
    const val FREE_PING_AFTER_GUESS = 4
    const val PAID_PING_COST_COINS = 25

    private val DIACRITICS_REGEX = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val NON_ALNUM_SPACE_REGEX = Regex("[^a-z0-9 ]")
    private val MULTI_SPACE_REGEX = Regex("\\s+")

    @Volatile
    private var cachedDb: RadarLoadedDatabase? = null

    /**
     * Loads and caches the unified StepRadar database once in memory:
     * - All real StepCards (`stepcards.json`) enriched with full names from `players_master.json`
     * - All additional active players with `currentClub` from `players_master.json` (Bellingham,
     *   Mbappé, Kane, Serie A, Bundesliga, Ligue 1, etc.) with inferred League & realistic OVR
     * - Full 8,600+ player club transfer history index for Yellow "EX" former-club clues.
     */
    fun loadUnifiedDatabase(
        context: Context,
        stepCards: List<StepCard>
    ): RadarLoadedDatabase {
        cachedDb?.let { if (it.unifiedPool.size >= stepCards.size) return it }
        val rawMaster = runCatching {
            context.assets.open("players_master.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
        }.getOrNull()
        val built = buildUnifiedDatabaseFromJson(stepCards, rawMaster)
        cachedDb = built
        return built
    }

    fun buildUnifiedDatabaseFromJson(
        stepCards: List<StepCard>,
        rawMasterJson: String?
    ): RadarLoadedDatabase {
        if (rawMasterJson.isNullOrBlank()) {
            return RadarLoadedDatabase(
                unifiedPool = stepCards,
                clubHistoryIndex = emptyMap(),
                fullNameAliases = emptyMap(),
                searchIndex = buildSearchIndex(stepCards, emptyMap())
            )
        }

        val parsedEntries = ArrayList<RadarMasterEntry>(9000)
        runCatching {
            val root = JSONObject(rawMasterJson)
            val arr = root.optJSONArray("players") ?: return@runCatching
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val name = obj.optString("name", "").trim()
                if (name.isBlank()) continue

                val clubsArr = obj.optJSONArray("clubs")
                val clubs = ArrayList<String>(clubsArr?.length() ?: 0)
                if (clubsArr != null) {
                    for (j in 0 until clubsArr.length()) {
                        val c = clubsArr.optString(j, "").trim()
                        if (c.isNotBlank()) clubs.add(c)
                    }
                }
                val currentClub = obj.optString("currentClub", "").trim()
                if (currentClub.isNotBlank() && currentClub !in clubs) {
                    clubs.add(currentClub)
                }

                val natArr = obj.optJSONArray("nationalities")
                val nats = ArrayList<String>(natArr?.length() ?: 0)
                if (natArr != null) {
                    for (j in 0 until natArr.length()) {
                        val n = natArr.optString(j, "").trim()
                        if (n.isNotBlank()) nats.add(n)
                    }
                }
                val primaryNat = obj.optString("primaryNationality", "").trim().takeIf { it.isNotBlank() }
                val trophyArr = obj.optJSONArray("trophies")
                val trophies = ArrayList<String>(trophyArr?.length() ?: 0)
                if (trophyArr != null) {
                    for (j in 0 until trophyArr.length()) {
                        val t = trophyArr.optString(j, "").trim()
                        if (t.isNotBlank()) trophies.add(t)
                    }
                }
                val pos = obj.optString("position", "MID").trim().uppercase()
                    .takeIf { it in setOf("GK", "DEF", "MID", "FWD") } ?: "MID"

                parsedEntries.add(
                    RadarMasterEntry(
                        name = name,
                        nationalities = nats,
                        primaryNationality = primaryNat,
                        currentClub = currentClub,
                        clubs = clubs,
                        position = pos,
                        trophies = trophies
                    )
                )
            }
        }
        return buildUnifiedDatabaseFromEntries(stepCards, parsedEntries)
    }

    fun buildUnifiedDatabaseFromEntries(
        stepCards: List<StepCard>,
        masterEntries: List<RadarMasterEntry>
    ): RadarLoadedDatabase {
        if (masterEntries.isEmpty()) {
            return RadarLoadedDatabase(
                unifiedPool = stepCards,
                clubHistoryIndex = emptyMap(),
                fullNameAliases = emptyMap(),
                searchIndex = buildSearchIndex(stepCards, emptyMap())
            )
        }

        val clubHistory = HashMap<String, MutableSet<String>>(masterEntries.size * 2)
        val fullNameByAbbrevClub = HashMap<String, String>()
        val fullNameByAbbrev = HashMap<String, String>()
        val activeMonoByClub = HashMap<String, MutableList<String>>()
        val activeMasterRows = ArrayList<RadarMasterEntry>(800)

        masterEntries.forEach { entry ->
            val canonClubs = entry.clubs.mapTo(HashSet()) { canonicalClub(it) }
            val curClubCanon = if (entry.currentClub.isNotBlank()) canonicalClub(entry.currentClub) else ""
            if (curClubCanon.isNotEmpty()) {
                canonClubs.add(curClubCanon)
            }
            val fullKey = normalizeText(entry.name)
            if (fullKey.isNotBlank() && canonClubs.isNotEmpty()) {
                clubHistory.getOrPut(fullKey) { HashSet() }.addAll(canonClubs)
                val parts = fullKey.split(" ").filter { it.isNotBlank() }
                if (parts.size >= 2 && parts.first().length > 1) {
                    val abbrev = "${parts.first().first()} ${parts.last()}"
                    clubHistory.getOrPut(abbrev) { HashSet() }.addAll(canonClubs)
                    fullNameByAbbrev.putIfAbsent(abbrev, entry.name)
                    if (curClubCanon.isNotEmpty()) {
                        fullNameByAbbrevClub["$abbrev|$curClubCanon"] = entry.name
                        activeMonoByClub.getOrPut("${parts.first()}|$curClubCanon") { ArrayList() }.add(entry.name)
                        activeMonoByClub.getOrPut("${parts.last()}|$curClubCanon") { ArrayList() }.add(entry.name)
                    }
                    canonClubs.forEach { cc ->
                        fullNameByAbbrevClub.putIfAbsent("$abbrev|$cc", entry.name)
                    }
                }
            }
            if (entry.currentClub.isNotBlank()) {
                activeMasterRows.add(entry)
            }
        }

        // 1. Enrich StepCards with full-name aliases where StepCard uses an abbreviated initial ("B. Saka")
        //    or a mononym ("Fermín" -> "Fermín López", "Bremer" -> "Gleison Bremer") at the same club
        val aliases = HashMap<Int, String>()
        val seenKeys = HashSet<String>(stepCards.size * 2)
        val merged = ArrayList<StepCard>(stepCards.size + activeMasterRows.size)

        stepCards.forEach { card ->
            val normName = normalizeText(card.name)
            val clubCanon = canonicalClub(card.club)
            seenKeys.add(normName)
            seenKeys.add("$normName|$clubCanon")
            val parts = normName.split(" ").filter { it.isNotBlank() }
            if (parts.size >= 2) {
                val abbrev = "${parts.first().first()} ${parts.last()}"
                seenKeys.add("$abbrev|$clubCanon")
                if (parts.size >= 3) {
                    seenKeys.add("${parts[0]} ${parts[1]}|$clubCanon")
                }
                if (parts.first().length == 1) {
                    val full = fullNameByAbbrevClub["$abbrev|$clubCanon"] ?: fullNameByAbbrev[abbrev]
                    if (full != null) {
                        aliases[card.id] = full
                        val normFull = normalizeText(full)
                        seenKeys.add(normFull)
                        seenKeys.add("$normFull|$clubCanon")
                    }
                }
            } else if (parts.size == 1 && parts[0].length >= 4) {
                val monoMatches = activeMonoByClub["${parts[0]}|$clubCanon"]
                if (monoMatches != null && monoMatches.size == 1) {
                    val full = monoMatches.first()
                    aliases[card.id] = full
                    val normFull = normalizeText(full)
                    seenKeys.add(normFull)
                    seenKeys.add("$normFull|$clubCanon")
                }
            }
            merged.add(card)
        }

        // 2. Append all active players from players_master.json not already in stepcards.json
        var syntheticId = 1_000_000
        activeMasterRows.forEach { row ->
            val normFull = normalizeText(row.name)
            val clubCanon = canonicalClub(row.currentClub)
            val parts = normFull.split(" ").filter { it.isNotBlank() }
            val abbrev = if (parts.size >= 2) "${parts.first().first()} ${parts.last()}" else normFull
            val firstTwoKey = if (parts.size >= 2) "${parts[0]} ${parts[1]}|$clubCanon" else null
            if (normFull in seenKeys ||
                "$normFull|$clubCanon" in seenKeys ||
                "$abbrev|$clubCanon" in seenKeys ||
                (firstTwoKey != null && firstTwoKey in seenKeys)
            ) {
                return@forEach
            }
            val league = inferLeagueFromClub(row.currentClub) ?: return@forEach
            val primaryNation = pickPrimaryNationality(row.primaryNationality, row.nationalities)
            val ovr = estimateMasterOvr(row.currentClub, league, row.trophies, row.name)
            val rarity = when {
                ovr >= 88 -> StepCardRarity.STEP_LEGEND
                ovr >= 83 -> StepCardRarity.ALL_STAR
                ovr >= 78 -> StepCardRarity.CAPTAIN
                ovr >= 74 -> StepCardRarity.FIRST_TEAM
                else -> StepCardRarity.ACADEMY
            }
            val baseStat = (ovr - 4).coerceIn(58, 92)
            val stats = when (row.position) {
                "GK" -> StepCardStats(48, 55, 60, (ovr + 6).coerceAtMost(95), (ovr + 3).coerceAtMost(92), ovr)
                "DEF" -> StepCardStats(55, 68, 72, (ovr + 5).coerceAtMost(95), (ovr + 4).coerceAtMost(94), ovr)
                "MID" -> StepCardStats(baseStat, (ovr + 5).coerceAtMost(95), (ovr + 4).coerceAtMost(95), (ovr - 8).coerceAtLeast(58), baseStat, ovr)
                else -> StepCardStats((ovr + 6).coerceAtMost(96), baseStat, (ovr + 4).coerceAtMost(95), 54, baseStat, ovr)
            }
            val shortName = if (row.name.length <= 16) row.name else {
                val p = row.name.split(" ").filter { it.isNotBlank() }
                if (p.size >= 2) "${p.first().first()}. ${p.last()}" else row.name.take(16)
            }
            seenKeys.add(normFull)
            seenKeys.add("$normFull|$clubCanon")
            merged.add(
                StepCard(
                    id = syntheticId++,
                    name = row.name,
                    shortName = shortName,
                    nationality = primaryNation,
                    age = 26,
                    club = row.currentClub,
                    league = league,
                    position = row.position,
                    shirtNumber = null,
                    ovr = ovr,
                    rarity = rarity,
                    stats = stats
                )
            )
        }

        return RadarLoadedDatabase(
            unifiedPool = merged,
            clubHistoryIndex = clubHistory,
            fullNameAliases = aliases,
            searchIndex = buildSearchIndex(merged, aliases)
        )
    }

    fun buildSearchIndex(
        pool: List<StepCard>,
        fullNameAliases: Map<Int, String> = emptyMap()
    ): List<RadarSearchEntry> {
        return pool
            .sortedByDescending { it.ovr }
            .map { card ->
                val nName = normalizeText(card.name)
                val nShort = normalizeText(card.shortName)
                val nAlias = fullNameAliases[card.id]?.let { normalizeText(it) }.orEmpty()
                val nClub = normalizeText(card.club)
                val nNat = normalizeText(card.nationality)
                val tokens = buildList {
                    if (nName.isNotEmpty()) {
                        nName.split(" ").forEach { if (it.isNotEmpty()) add(it) }
                    }
                    if (nAlias.isNotEmpty()) {
                        nAlias.split(" ").forEach { if (it.isNotEmpty()) add(it) }
                    }
                }
                RadarSearchEntry(
                    card = card,
                    nName = nName,
                    nShort = nShort,
                    nAlias = nAlias,
                    nClub = nClub,
                    nNat = nNat,
                    nameTokens = tokens
                )
            }
    }

    /**
     * Resolves a footballer's FIFA sporting nationality.
     * `players_master.json` stores `primaryNationality` (verified via Wikidata senior national
     * team / P1532, API-Football StepCards, and curated pools) and places it first in `nationalities`.
     * Never applies an arbitrary European-passport priority over South American / African nations.
     */
    private fun pickPrimaryNationality(primaryNationality: String?, nats: List<String>): String {
        if (!primaryNationality.isNullOrBlank()) return primaryNationality.trim()
        return nats.firstOrNull { it.isNotBlank() }?.trim() ?: "Unknown"
    }

    private fun inferLeagueFromClub(club: String): String? {
        val c = canonicalClub(club)
        return CLUB_TO_LEAGUE[c]
    }

    private fun estimateMasterOvr(
        club: String,
        league: String,
        trophies: List<String>,
        name: String
    ): Int {
        val n = normalizeText(name)
        ELITE_OVR_OVERRIDES[n]?.let { return it }
        val c = canonicalClub(club)
        var base = when {
            c in ELITE_CLUBS -> 81
            league in setOf("Premier League", "La Liga", "Serie A", "Bundesliga", "Ligue 1") -> 76
            else -> 74
        }
        if (trophies.any { it.contains("Ballon", ignoreCase = true) }) base += 7
        else if (trophies.any { it.contains("World Cup", ignoreCase = true) || it.contains("Champions League", ignoreCase = true) }) base += 4
        else if (trophies.isNotEmpty()) base += 2
        return base.coerceIn(72, 91)
    }

    fun normalizeText(raw: String): String {
        val decomposed = Normalizer.normalize(raw.trim().lowercase(), Normalizer.Form.NFD)
        return decomposed
            .replace(DIACRITICS_REGEX, "")
            .replace(NON_ALNUM_SPACE_REGEX, " ")
            .replace(MULTI_SPACE_REGEX, " ")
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
        "eredivisie" -> "Erediv."
        "liga portugal" -> "Liga PT"
        "süper lig", "super lig" -> "Süper L"
        "mls" -> "MLS"
        "saudi pro league" -> "SPL"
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

    fun isFamousTarget(
        card: StepCard,
        fullNameAliases: Map<Int, String> = emptyMap()
    ): Boolean {
        val normName = normalizeText(card.name)
        val normAlias = fullNameAliases[card.id]?.let { normalizeText(it) }.orEmpty()
        return normName in FAMOUS_TARGET_NAMES || (normAlias.isNotBlank() && normAlias in FAMOUS_TARGET_NAMES)
    }

    fun poolForFilter(
        catalog: List<StepCard>,
        filter: RadarPoolFilter,
        fullNameAliases: Map<Int, String> = emptyMap()
    ): List<StepCard> {
        if (filter == RadarPoolFilter.FULL_POOL) return catalog
        val famous = catalog.filter { isFamousTarget(it, fullNameAliases) }
        if (famous.size >= 25) return famous
        val highOvr = catalog.filter { it.ovr >= filter.minOvr }
        return if (highOvr.size >= 25) highOvr else catalog
    }

    /**
     * Deterministic Daily Radar target from verified household-name stars so every player gets
     * a recognizable footballer each day with zero backend setup.
     */
    fun pickDailyTarget(
        catalog: List<StepCard>,
        dateStr: String,
        fullNameAliases: Map<Int, String> = emptyMap()
    ): StepCard {
        val famous = catalog.filter { isFamousTarget(it, fullNameAliases) }.sortedBy { it.id }
        val stars = famous.ifEmpty { catalog.filter { it.ovr >= 78 }.sortedBy { it.id } }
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
        fullNameAliases: Map<Int, String> = emptyMap(),
        random: Random = Random(System.nanoTime())
    ): StepCard {
        val base = poolForFilter(catalog, filter, fullNameAliases)
        val candidates = base.filterNot { it.id in excludeIds }.ifEmpty { base }
        return candidates[random.nextInt(candidates.size)]
    }

    /**
     * Fast zero-regex, pre-indexed player search. Because [index] is pre-sorted by OVR descending,
     * collecting into 4 score buckets avoids sorting and per-keystroke normalization entirely.
     */
    fun searchIndexedPlayers(
        index: List<RadarSearchEntry>,
        query: String,
        alreadyGuessedIds: Set<Int>,
        limit: Int = 8
    ): List<StepCard> {
        val q = normalizeText(query)
        if (q.length < 2) return emptyList()
        val qTokens = q.split(" ").filter { it.isNotBlank() }
        val hasMultiTokens = qTokens.size >= 2
        val abbrevPrefix = if (hasMultiTokens) "${qTokens.first().first()} " else null
        val lastToken = if (hasMultiTokens) qTokens.last() else null

        val bucket5 = ArrayList<StepCard>(limit)
        val bucket4 = ArrayList<StepCard>(limit)
        val bucket3 = ArrayList<StepCard>(limit)
        val bucket1 = ArrayList<StepCard>(limit)

        for (entry in index) {
            val card = entry.card
            if (card.id in alreadyGuessedIds) continue

            val score = when {
                entry.nName.startsWith(q) ||
                    entry.nShort.startsWith(q) ||
                    (entry.nAlias.isNotEmpty() && entry.nAlias.startsWith(q)) -> 5
                entry.nameTokens.any { it.startsWith(q) } ||
                    (hasMultiTokens &&
                        entry.nameTokens.size >= 2 &&
                        abbrevPrefix != null &&
                        lastToken != null &&
                        entry.nName.startsWith(abbrevPrefix) &&
                        entry.nameTokens.any { it.startsWith(lastToken) }) -> 4
                hasMultiTokens && qTokens.all { tok -> entry.nameTokens.any { it.startsWith(tok) } } -> 4
                entry.nName.contains(q) ||
                    entry.nShort.contains(q) ||
                    (entry.nAlias.isNotEmpty() && entry.nAlias.contains(q)) -> 3
                entry.nClub.contains(q) || entry.nNat.contains(q) -> 1
                else -> 0
            }

            when (score) {
                5 -> {
                    if (bucket5.size < limit) bucket5.add(card)
                    if (bucket5.size >= limit) break
                }
                4 -> if (bucket4.size < limit) bucket4.add(card)
                3 -> if (bucket3.size < limit) bucket3.add(card)
                1 -> if (bucket1.size < limit) bucket1.add(card)
            }
        }

        val result = ArrayList<StepCard>(limit)
        fun append(bucket: List<StepCard>) {
            for (c in bucket) {
                if (result.size >= limit) return
                result.add(c)
            }
        }
        append(bucket5)
        append(bucket4)
        append(bucket3)
        append(bucket1)
        return result
    }

    fun searchPlayers(
        pool: List<StepCard>,
        query: String,
        alreadyGuessedIds: Set<Int>,
        fullNameAliases: Map<Int, String> = emptyMap(),
        limit: Int = 8
    ): List<StepCard> {
        val q = normalizeText(query)
        if (q.length < 2) return emptyList()
        val qTokens = q.split(" ").filter { it.isNotBlank() }
        return pool
            .asSequence()
            .filter { it.id !in alreadyGuessedIds }
            .mapNotNull { card ->
                val nName = normalizeText(card.name)
                val nShort = normalizeText(card.shortName)
                val nAlias = fullNameAliases[card.id]?.let { normalizeText(it) }.orEmpty()
                val nClub = normalizeText(card.club)
                val nNat = normalizeText(card.nationality)
                val nameTokens = (nName.split(" ") + nAlias.split(" ")).filter { it.isNotBlank() }
                val matchesAbbrevQuery = qTokens.size >= 2 &&
                    nameTokens.size >= 2 &&
                    nName.startsWith("${qTokens.first().first()} ") &&
                    nameTokens.any { it.startsWith(qTokens.last()) }

                val score = when {
                    nName.startsWith(q) || nShort.startsWith(q) || (nAlias.isNotBlank() && nAlias.startsWith(q)) -> 5
                    nameTokens.any { it.startsWith(q) } || matchesAbbrevQuery -> 4
                    qTokens.size >= 2 && qTokens.all { tok -> nameTokens.any { it.startsWith(tok) } } -> 4
                    nName.contains(q) || nShort.contains(q) || (nAlias.isNotBlank() && nAlias.contains(q)) -> 3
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
        "fc internazionale milano" to "inter",
        "ac milan" to "ac milan",
        "juventus fc" to "juventus",
        "ssc napoli" to "napoli",
        "as roma" to "as roma",
        "ss lazio" to "lazio",
        "atalanta bc" to "atalanta",
        "bayer leverkusen" to "bayer leverkusen",
        "rb leipzig" to "rb leipzig",
        "olympique de marseille" to "marseille",
        "olympique lyonnais" to "olympique lyon",
        "as monaco" to "monaco",
        "sporting cp" to "sporting cp",
        "fc porto" to "fc porto",
        "sl benfica" to "benfica",
        "psv eindhoven" to "psv eindhoven",
        "afc ajax" to "ajax"
    )

    private val ELITE_CLUBS: Set<String> = setOf(
        "real madrid", "barcelona", "atletico madrid",
        "man city", "arsenal", "liverpool", "chelsea", "man utd", "tottenham", "newcastle", "aston villa",
        "bayern munich", "bor dortmund", "bayer leverkusen", "rb leipzig",
        "inter", "ac milan", "juventus", "napoli", "as roma", "atalanta",
        "paris sg", "monaco", "marseille", "olympique lyon"
    )

    private val ELITE_OVR_OVERRIDES: Map<String, Int> = mapOf(
        "kylian mbappe" to 91,
        "jude bellingham" to 90,
        "vinicius junior" to 90,
        "harry kane" to 90,
        "mohamed salah" to 89,
        "rodri" to 90,
        "erling haaland" to 90,
        "lautaro martinez" to 88,
        "jamal musiala" to 88,
        "federico valverde" to 88,
        "florian wirtz" to 88,
        "phil foden" to 87,
        "martin odegaard" to 87,
        "antoine griezmann" to 87,
        "thibaut courtois" to 89,
        "gianluigi donnarumma" to 88,
        "achraf hakimi" to 86,
        "ousmane dembele" to 87,
        "khvicha kvaratskhelia" to 86,
        "rafael leao" to 86,
        "theo hernandez" to 86,
        "nicolo barella" to 87,
        "alessandro bastoni" to 87,
        "joshua kimmich" to 87,
        "michael olise" to 85,
        "lionel messi" to 88,
        "cristiano ronaldo" to 86
    )

    // Curated household-name footballers so Daily Radar & Famous Stars mode always feature well-known targets
    private val FAMOUS_TARGET_NAMES: Set<String> = setOf(
        "kylian mbappe", "jude bellingham", "vinicius junior", "erling haaland", "e haaland",
        "lamine yamal", "raphinha", "pedri", "bukayo saka", "b saka", "cole palmer", "c palmer",
        "alexander isak", "a isak", "bruno fernandes", "florian wirtz", "f wirtz", "harry kane",
        "virgil van dijk", "v van dijk", "declan rice", "d rice", "martin odegaard", "m odegaard",
        "william saliba", "w saliba", "julian alvarez", "j alvarez", "robert lewandowski", "r lewandowski",
        "dani olmo", "nico williams", "jamal musiala", "lautaro martinez", "rodri", "phil foden", "p foden",
        "antoine griezmann", "thibaut courtois", "alisson becker", "emiliano martinez", "e martinez",
        "jan oblak", "j oblak", "achraf hakimi", "ousmane dembele", "rafael leao", "theo hernandez",
        "nicolo barella", "alessandro bastoni", "joshua kimmich", "frenkie de jong", "f de jong",
        "josko gvardiol", "j gvardiol", "alexis mac allister", "a mac allister",
        "dominik szoboszlai", "d szoboszlai", "moises caicedo", "m caicedo", "marcus rashford", "m rashford",
        "jack grealish", "j grealish", "ollie watkins", "o watkins", "jarrod bowen", "j bowen",
        "enzo fernandez", "e fernandez", "cody gakpo", "c gakpo", "jeremy doku", "j doku",
        "jules kounde", "j kounde", "james maddison", "j maddison", "eberechi eze", "e eze",
        "mateo kovacic", "m kovacic", "ferran torres", "unai simon", "jordan pickford", "j pickford",
        "bruno guimaraes", "ryan gravenberch", "r gravenberch", "dejan kulusevski", "d kulusevski",
        "pedro porro", "lisandro martinez", "l martinez", "marco asensio", "rodrigo de paul", "r de paul",
        "omar marmoush", "bryan mbeumo", "b mbeumo", "federico valverde", "gianluigi donnarumma",
        "bernardo silva", "kevin de bruyne", "trent alexander arnold", "heung min son", "son heung min",
        "ruben dias", "gabriel magalhaes", "kai havertz", "gabriel martinelli", "gavi", "pau cubarsi",
        "rodrygo", "eduardo camavinga", "aurelien tchouameni", "antonio rudiger", "khvicha kvaratskhelia",
        "vitinha", "bradley barcola", "michael olise", "dayot upamecano", "alphonso davies",
        "serhou guirassy", "victor osimhen", "viktor gyokeres", "darwin nunez", "luis diaz", "diogo jota",
        "christian pulisic", "kenan yildiz", "dusan vlahovic", "paulo dybala", "romelu lukaku",
        "scott mctominay", "hakan calhanoglu", "marcus thuram", "federico dimarco", "matheus cunha",
        "iago aspas", "youri tielemans", "y tielemans", "diogo dalot", "marcos alonso", "bernd leno", "b leno",
        "nick pope", "n pope", "marc guehi", "m guehi", "alexis sanchez", "brahim diaz", "joao pedro",
        "amad diallo", "a diallo", "destiny udogie", "d udogie", "lucas digne", "l digne", "morgan rogers", "m rogers",
        "justin kluivert", "j kluivert", "antoine semenyo", "a semenyo", "nicolas pepe", "n pepe",
        "gerard moreno", "alex baena", "angel correa", "a correa", "fermin", "savio", "anthony elanga", "a elanga"
    )

    private val CLUB_TO_LEAGUE: Map<String, String> = mapOf(
        // Premier League
        "arsenal" to "Premier League", "aston villa" to "Premier League", "bournemouth" to "Premier League",
        "brentford" to "Premier League", "brighton" to "Premier League", "chelsea" to "Premier League",
        "crystal palace" to "Premier League", "everton" to "Premier League", "fulham" to "Premier League",
        "ipswich" to "Premier League", "leicester" to "Premier League", "liverpool" to "Premier League",
        "man city" to "Premier League", "man utd" to "Premier League", "newcastle" to "Premier League",
        "nottingham forest" to "Premier League", "southampton" to "Premier League", "tottenham" to "Premier League",
        "west ham" to "Premier League", "wolves" to "Premier League", "sunderland" to "Premier League",
        "leeds" to "Premier League", "burnley" to "Premier League",
        // La Liga
        "real madrid" to "La Liga", "barcelona" to "La Liga", "atletico madrid" to "La Liga",
        "athletic club" to "La Liga", "villarreal" to "La Liga", "real betis" to "La Liga",
        "real sociedad" to "La Liga", "sevilla" to "La Liga", "valencia" to "La Liga",
        "celta vigo" to "La Liga", "girona" to "La Liga", "getafe" to "La Liga",
        "osasuna" to "La Liga", "mallorca" to "La Liga", "rayo vallecano" to "La Liga",
        "espanyol" to "La Liga", "alaves" to "La Liga", "las palmas" to "La Liga",
        "leganes" to "La Liga", "real valladolid" to "La Liga",
        // Bundesliga
        "bayern munich" to "Bundesliga", "bor dortmund" to "Bundesliga", "bayer leverkusen" to "Bundesliga",
        "rb leipzig" to "Bundesliga", "eintracht frankfurt" to "Bundesliga", "vfb stuttgart" to "Bundesliga",
        "sc freiburg" to "Bundesliga", "vfl wolfsburg" to "Bundesliga", "werder bremen" to "Bundesliga",
        "tsg hoffenheim" to "Bundesliga", "borussia monchengladbach" to "Bundesliga", "union berlin" to "Bundesliga",
        "mainz 05" to "Bundesliga", "fc augsburg" to "Bundesliga",
        // Serie A
        "inter" to "Serie A", "ac milan" to "Serie A", "juventus" to "Serie A",
        "napoli" to "Serie A", "as roma" to "Serie A", "lazio" to "Serie A",
        "atalanta" to "Serie A", "fiorentina" to "Serie A", "bologna" to "Serie A",
        "torino" to "Serie A", "udinese" to "Serie A", "genoa" to "Serie A",
        "como" to "Serie A", "parma" to "Serie A", "cagliari" to "Serie A",
        // Ligue 1
        "paris sg" to "Ligue 1", "marseille" to "Ligue 1", "olympique lyon" to "Ligue 1",
        "monaco" to "Ligue 1", "lille" to "Ligue 1", "losc lille" to "Ligue 1",
        "ogc nice" to "Ligue 1", "lens" to "Ligue 1", "stade rennais" to "Ligue 1",
        "strasbourg" to "Ligue 1", "fc nantes" to "Ligue 1", "toulouse" to "Ligue 1",
        // Other Major Leagues
        "ajax" to "Eredivisie", "psv eindhoven" to "Eredivisie", "feyenoord" to "Eredivisie",
        "benfica" to "Liga Portugal", "fc porto" to "Liga Portugal", "sporting cp" to "Liga Portugal",
        "galatasaray" to "Süper Lig", "fenerbahce" to "Süper Lig", "besiktas" to "Süper Lig",
        "trabzonspor" to "Süper Lig", "inter miami" to "MLS", "al nassr" to "Saudi Pro League",
        "al hilal" to "Saudi Pro League", "al ittihad" to "Saudi Pro League", "al ahli" to "Saudi Pro League"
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
        "iceland" to "Europe", "bosnia and herzegovina" to "Europe", "bosnia herzegovina" to "Europe",
        "montenegro" to "Europe",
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
        "guinea" to "Africa", "congo dr" to "Africa", "dr congo" to "Africa", "congo" to "Africa",
        "south africa" to "Africa", "gabon" to "Africa", "zambia" to "Africa",
        "zimbabwe" to "Africa", "angola" to "Africa", "mozambique" to "Africa",
        "gambia" to "Africa", "guinea bissau" to "Africa", "cape verde" to "Africa",
        "togo" to "Africa", "benin" to "Africa", "kenya" to "Africa",
        "sierra leone" to "Africa", "liberia" to "Africa", "equatorial guinea" to "Africa",
        "comoros" to "Africa", "madagascar" to "Africa", "mauritania" to "Africa", "burundi" to "Africa",
        // North & Central America
        "usa" to "North America", "united states" to "North America", "canada" to "North America",
        "mexico" to "North America", "jamaica" to "North America", "costa rica" to "North America",
        "panama" to "North America", "honduras" to "North America", "trinidad and tobago" to "North America",
        "dominican republic" to "North America", "suriname" to "North America",
        "haiti" to "North America", "curacao" to "North America", "martinique" to "North America",
        "guadeloupe" to "North America", "guyana" to "North America",
        // Asia
        "japan" to "Asia", "south korea" to "Asia", "korea republic" to "Asia",
        "iran" to "Asia", "saudi arabia" to "Asia", "qatar" to "Asia",
        "iraq" to "Asia", "uzbekistan" to "Asia", "china" to "Asia",
        "indonesia" to "Asia", "jordan" to "Asia", "syria" to "Asia",
        // Oceania
        "australia" to "Oceania", "new zealand" to "Oceania"
    )
}
