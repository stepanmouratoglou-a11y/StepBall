package com.stepan.stepball.data

import android.content.Context
import androidx.annotation.DrawableRes
import com.stepan.stepball.R
import com.stepan.stepball.model.CriterionType
import com.stepan.stepball.model.GridCriterion
import com.stepan.stepball.model.GridPlayer
import org.json.JSONArray
import java.io.InputStream
import java.text.Normalizer
import kotlin.random.Random

/**
 * Loads `assets/players_grid_clean.json`, generates guaranteed-solvable random 3x3 Tiki Taka
 * boards, validates player selections against the dataset, and maps clubs to geometric icons.
 */
class TikiTakaEngine(val players: List<GridPlayer>) {

    private val playersByClub: Map<String, Set<Int>>
    private val playersByNation: Map<String, Set<Int>>

    init {
        val clubMap = HashMap<String, MutableSet<Int>>()
        val nationMap = HashMap<String, MutableSet<Int>>()
        players.forEachIndexed { idx, player ->
            player.clubs.forEach { club ->
                clubMap.getOrPut(club) { HashSet() }.add(idx)
            }
            player.nationalities.forEach { nation ->
                nationMap.getOrPut(nation) { HashSet() }.add(idx)
            }
        }
        playersByClub = clubMap
        playersByNation = nationMap
    }

    /**
     * Generates a valid random 3x3 board (rows x columns) where EVERY ONE of the 9 cells has
     * at least [minPlayersPerCell] valid matching players in `players_grid_clean.json`.
     * Randomly mixes Clubs × Nations (primary) and Clubs × Clubs boards for high variety.
     */
    fun generateValidBoard(
        random: Random = Random(System.nanoTime()),
        minPlayersPerCell: Int = 3
    ): Pair<List<GridCriterion>, List<GridCriterion>> {
        val availableClubs = clubCatalog.filter { (playersByClub[it.value]?.size ?: 0) >= 40 }
        val availableNations = nationCatalog.filter { (playersByNation[it.value]?.size ?: 0) >= 40 }

        // 75% Clubs × Nationalities, 25% Clubs × Clubs
        val preferClubVsClub = random.nextInt(100) < 25

        repeat(250) { attempt ->
            val clubVsClub = if (attempt < 150) preferClubVsClub else false
            val rows = availableClubs.shuffled(random).take(3)
            val cols = if (clubVsClub) {
                availableClubs
                    .filter { c -> rows.none { it.value == c.value } }
                    .shuffled(random)
                    .take(3)
            } else {
                availableNations.shuffled(random).take(3)
            }

            if (rows.size == 3 && cols.size == 3 && isBoardSolvable(rows, cols, minPlayersPerCell)) {
                return rows to cols
            }
        }

        // Guaranteed fallback board verified against players_grid_clean.json
        val fallbackRows = listOf(
            GridCriterion(CriterionType.CLUB, "Barcelona", "Barcelona"),
            GridCriterion(CriterionType.CLUB, "Real Madrid", "R. Madrid"),
            GridCriterion(CriterionType.CLUB, "Man City", "Man City")
        )
        val fallbackCols = listOf(
            GridCriterion(CriterionType.NATION, "Spain", "Spain"),
            GridCriterion(CriterionType.NATION, "Brazil", "Brazil"),
            GridCriterion(CriterionType.NATION, "France", "France")
        )
        return fallbackRows to fallbackCols
    }

    private fun isBoardSolvable(
        rows: List<GridCriterion>,
        cols: List<GridCriterion>,
        minPlayersPerCell: Int
    ): Boolean {
        for (r in rows) {
            val rowSet = matchingIndices(r)
            if (rowSet.isEmpty()) return false
            for (c in cols) {
                val colSet = matchingIndices(c)
                var count = 0
                for (idx in rowSet) {
                    if (idx in colSet) {
                        count += 1
                        if (count >= minPlayersPerCell) break
                    }
                }
                if (count < minPlayersPerCell) return false
            }
        }
        return true
    }

    private fun matchingIndices(criterion: GridCriterion): Set<Int> = when (criterion.type) {
        CriterionType.CLUB -> playersByClub[criterion.value].orEmpty()
        CriterionType.NATION -> playersByNation[criterion.value].orEmpty()
    }

    /**
     * Checks whether [player] satisfies BOTH [row] and [col] criteria according to `players_grid_clean.json`.
     */
    fun matchesBoth(player: GridPlayer, row: GridCriterion, col: GridCriterion): Boolean =
        matchesCriterion(player, row) && matchesCriterion(player, col)

    fun matchesCriterion(player: GridPlayer, criterion: GridCriterion): Boolean = when (criterion.type) {
        CriterionType.CLUB -> criterion.value in player.clubs
        CriterionType.NATION -> criterion.value in player.nationalities
    }

    /**
     * Counts how many players in the JSON satisfy both criteria (useful for testing & validation).
     */
    fun countValidPlayers(row: GridCriterion, col: GridCriterion): Int {
        val rowSet = matchingIndices(row)
        val colSet = matchingIndices(col)
        return rowSet.count { it in colSet }
    }

    /**
     * Accent-insensitive search across all 4,169 players in `players_grid_clean.json`
     * excluding players already claimed on the board.
     */
    fun searchPlayers(
        query: String,
        usedPlayerNames: Set<String>,
        limit: Int = 25
    ): List<GridPlayer> {
        val normalizedQuery = normalizeText(query)
        if (normalizedQuery.isEmpty()) return emptyList()

        val startsWithMatches = ArrayList<GridPlayer>(limit)
        val containsMatches = ArrayList<GridPlayer>(limit)

        for (player in players) {
            if (player.name in usedPlayerNames) continue
            val norm = player.normalizedName
            if (norm.startsWith(normalizedQuery) || norm.contains(" $normalizedQuery")) {
                startsWithMatches.add(player)
                if (startsWithMatches.size >= limit) break
            } else if (norm.contains(normalizedQuery) && containsMatches.size < limit) {
                containsMatches.add(player)
            }
        }

        return (startsWithMatches + containsMatches).take(limit)
    }

    companion object {
        @Volatile
        private var cachedInstance: TikiTakaEngine? = null

        fun getInstance(context: Context): TikiTakaEngine {
            cachedInstance?.let { return it }
            return synchronized(this) {
                cachedInstance ?: fromInputStream(
                    context.assets.open("players_grid_clean.json")
                ).also { cachedInstance = it }
            }
        }

        fun fromInputStream(inputStream: InputStream): TikiTakaEngine {
            val jsonText = inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
            return fromJsonString(jsonText)
        }

        fun fromJsonString(jsonText: String): TikiTakaEngine {
            val array = JSONArray(jsonText)
            val list = ArrayList<GridPlayer>(array.length())
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val name = obj.getString("name").trim()
                if (name.isEmpty()) continue

                val natArr = obj.optJSONArray("nationalities")
                val nationalities = HashSet<String>()
                if (natArr != null) {
                    for (j in 0 until natArr.length()) {
                        nationalities.add(natArr.getString(j))
                    }
                }

                val clubArr = obj.optJSONArray("clubs")
                val clubs = HashSet<String>()
                if (clubArr != null) {
                    for (j in 0 until clubArr.length()) {
                        clubs.add(clubArr.getString(j))
                    }
                }

                list.add(
                    GridPlayer(
                        name = name,
                        normalizedName = normalizeText(name),
                        nationalities = nationalities,
                        clubs = clubs
                    )
                )
            }
            return TikiTakaEngine(list)
        }

        fun normalizeText(input: String): String {
            val decomposed = Normalizer.normalize(input.trim(), Normalizer.Form.NFD)
            return decomposed
                .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
                .lowercase()
        }

        /**
         * Returns the simplified geometric vector drawable for any club in the catalog,
         * or a clean generic shield fallback for unlisted clubs.
         */
        @DrawableRes
        fun clubIconRes(clubValue: String): Int = clubIconMap[clubValue] ?: R.drawable.ic_shield

        private val clubIconMap: Map<String, Int> = mapOf(
            "Barcelona" to R.drawable.ic_club_barcelona,
            "Real Madrid" to R.drawable.ic_club_real_madrid,
            "Atlético Madrid" to R.drawable.ic_club_atletico_madrid,
            "Sevilla FC" to R.drawable.ic_club_sevilla,
            "Valencia" to R.drawable.ic_club_valencia,
            "Villarreal" to R.drawable.ic_club_villarreal,
            "Real Betis" to R.drawable.ic_club_real_betis,
            "Espanyol" to R.drawable.ic_club_espanyol,
            "Man City" to R.drawable.ic_club_man_city,
            "Man Utd" to R.drawable.ic_club_man_utd,
            "Liverpool" to R.drawable.ic_club_liverpool,
            "Arsenal" to R.drawable.ic_club_arsenal,
            "Chelsea" to R.drawable.ic_club_chelsea,
            "Tottenham" to R.drawable.ic_club_tottenham,
            "Newcastle" to R.drawable.ic_club_newcastle,
            "Aston Villa" to R.drawable.ic_club_aston_villa,
            "West Ham" to R.drawable.ic_club_west_ham,
            "Everton" to R.drawable.ic_club_everton,
            "Fulham" to R.drawable.ic_club_fulham,
            "Leicester" to R.drawable.ic_club_leicester,
            "Southampton" to R.drawable.ic_club_southampton,
            "Forest" to R.drawable.ic_club_forest,
            "Brighton" to R.drawable.ic_club_brighton,
            "Crystal Palace" to R.drawable.ic_club_crystal_palace,
            "Wolves" to R.drawable.ic_club_wolves,
            "Leeds" to R.drawable.ic_club_leeds,
            "Sunderland" to R.drawable.ic_club_sunderland,
            "Inter" to R.drawable.ic_club_inter,
            "AC Milan" to R.drawable.ic_club_ac_milan,
            "Juventus" to R.drawable.ic_club_juventus,
            "AS Roma" to R.drawable.ic_club_as_roma,
            "Napoli" to R.drawable.ic_club_napoli,
            "Lazio" to R.drawable.ic_club_lazio,
            "Fiorentina" to R.drawable.ic_club_fiorentina,
            "Atalanta BC" to R.drawable.ic_club_atalanta,
            "Bologna" to R.drawable.ic_club_bologna,
            "Torino" to R.drawable.ic_club_torino,
            "Sampdoria" to R.drawable.ic_club_sampdoria,
            "Genoa" to R.drawable.ic_club_genoa,
            "Udinese" to R.drawable.ic_club_udinese,
            "Parma" to R.drawable.ic_club_parma,
            "Bayern Munich" to R.drawable.ic_club_bayern_munich,
            "Bor. Dortmund" to R.drawable.ic_club_bor_dortmund,
            "E. Frankfurt" to R.drawable.ic_club_e_frankfurt,
            "VfL Wolfsburg" to R.drawable.ic_club_vfl_wolfsburg,
            "FC Schalke 04" to R.drawable.ic_club_fc_schalke_04,
            "VfB Stuttgart" to R.drawable.ic_club_vfb_stuttgart,
            "TSG Hoffenheim" to R.drawable.ic_club_tsg_hoffenheim,
            "Paris SG" to R.drawable.ic_club_paris_sg,
            "Monaco" to R.drawable.ic_club_monaco,
            "Marseille" to R.drawable.ic_club_marseille,
            "Olympique Lyon" to R.drawable.ic_club_olympique_lyon,
            "LOSC Lille" to R.drawable.ic_club_losc_lille,
            "Stade Rennais" to R.drawable.ic_club_stade_rennais,
            "OGC Nice" to R.drawable.ic_club_ogc_nice,
            "Ajax" to R.drawable.ic_club_ajax,
            "PSV Eindhoven" to R.drawable.ic_club_psv_eindhoven,
            "Feyenoord" to R.drawable.ic_club_feyenoord,
            "Benfica" to R.drawable.ic_club_benfica,
            "FC Porto" to R.drawable.ic_club_fc_porto,
            "Sporting CP" to R.drawable.ic_club_sporting_cp,
            "Galatasaray" to R.drawable.ic_club_galatasaray,
            "Fenerbahce" to R.drawable.ic_club_fenerbahce,
            "Besiktas" to R.drawable.ic_club_besiktas,
            "Olympiacos" to R.drawable.ic_club_olympiacos
        )

        val clubCatalog: List<GridCriterion> = listOf(
            GridCriterion(CriterionType.CLUB, "Barcelona", "Barcelona"),
            GridCriterion(CriterionType.CLUB, "Real Madrid", "R. Madrid"),
            GridCriterion(CriterionType.CLUB, "Atlético Madrid", "Atlético"),
            GridCriterion(CriterionType.CLUB, "Sevilla FC", "Sevilla"),
            GridCriterion(CriterionType.CLUB, "Valencia", "Valencia"),
            GridCriterion(CriterionType.CLUB, "Villarreal", "Villarreal"),
            GridCriterion(CriterionType.CLUB, "Real Betis", "Betis"),
            GridCriterion(CriterionType.CLUB, "Man City", "Man City"),
            GridCriterion(CriterionType.CLUB, "Man Utd", "Man Utd"),
            GridCriterion(CriterionType.CLUB, "Liverpool", "Liverpool"),
            GridCriterion(CriterionType.CLUB, "Arsenal", "Arsenal"),
            GridCriterion(CriterionType.CLUB, "Chelsea", "Chelsea"),
            GridCriterion(CriterionType.CLUB, "Tottenham", "Tottenham"),
            GridCriterion(CriterionType.CLUB, "Newcastle", "Newcastle"),
            GridCriterion(CriterionType.CLUB, "Aston Villa", "A. Villa"),
            GridCriterion(CriterionType.CLUB, "West Ham", "West Ham"),
            GridCriterion(CriterionType.CLUB, "Everton", "Everton"),
            GridCriterion(CriterionType.CLUB, "Leicester", "Leicester"),
            GridCriterion(CriterionType.CLUB, "Inter", "Inter"),
            GridCriterion(CriterionType.CLUB, "AC Milan", "AC Milan"),
            GridCriterion(CriterionType.CLUB, "Juventus", "Juventus"),
            GridCriterion(CriterionType.CLUB, "AS Roma", "AS Roma"),
            GridCriterion(CriterionType.CLUB, "Napoli", "Napoli"),
            GridCriterion(CriterionType.CLUB, "Lazio", "Lazio"),
            GridCriterion(CriterionType.CLUB, "Fiorentina", "Fiorentina"),
            GridCriterion(CriterionType.CLUB, "Atalanta BC", "Atalanta"),
            GridCriterion(CriterionType.CLUB, "Bayern Munich", "Bayern"),
            GridCriterion(CriterionType.CLUB, "Bor. Dortmund", "Dortmund"),
            GridCriterion(CriterionType.CLUB, "E. Frankfurt", "Frankfurt"),
            GridCriterion(CriterionType.CLUB, "VfL Wolfsburg", "Wolfsburg"),
            GridCriterion(CriterionType.CLUB, "FC Schalke 04", "Schalke"),
            GridCriterion(CriterionType.CLUB, "Paris SG", "PSG"),
            GridCriterion(CriterionType.CLUB, "Monaco", "Monaco"),
            GridCriterion(CriterionType.CLUB, "Marseille", "Marseille"),
            GridCriterion(CriterionType.CLUB, "Olympique Lyon", "Lyon"),
            GridCriterion(CriterionType.CLUB, "LOSC Lille", "Lille"),
            GridCriterion(CriterionType.CLUB, "Ajax", "Ajax"),
            GridCriterion(CriterionType.CLUB, "PSV Eindhoven", "PSV"),
            GridCriterion(CriterionType.CLUB, "Benfica", "Benfica"),
            GridCriterion(CriterionType.CLUB, "FC Porto", "FC Porto"),
            GridCriterion(CriterionType.CLUB, "Sporting CP", "Sporting"),
            GridCriterion(CriterionType.CLUB, "Galatasaray", "Gala"),
            GridCriterion(CriterionType.CLUB, "Fenerbahce", "Fener"),
            GridCriterion(CriterionType.CLUB, "Besiktas", "Besiktas"),
            GridCriterion(CriterionType.CLUB, "Olympiacos", "Olympiacos")
        )

        val nationCatalog: List<GridCriterion> = listOf(
            GridCriterion(CriterionType.NATION, "Spain", "Spain"),
            GridCriterion(CriterionType.NATION, "Brazil", "Brazil"),
            GridCriterion(CriterionType.NATION, "France", "France"),
            GridCriterion(CriterionType.NATION, "Italy", "Italy"),
            GridCriterion(CriterionType.NATION, "England", "England"),
            GridCriterion(CriterionType.NATION, "Argentina", "Argentina"),
            GridCriterion(CriterionType.NATION, "Germany", "Germany"),
            GridCriterion(CriterionType.NATION, "Portugal", "Portugal"),
            GridCriterion(CriterionType.NATION, "Netherlands", "Netherlands"),
            GridCriterion(CriterionType.NATION, "Belgium", "Belgium"),
            GridCriterion(CriterionType.NATION, "Croatia", "Croatia"),
            GridCriterion(CriterionType.NATION, "Uruguay", "Uruguay"),
            GridCriterion(CriterionType.NATION, "Colombia", "Colombia"),
            GridCriterion(CriterionType.NATION, "Morocco", "Morocco"),
            GridCriterion(CriterionType.NATION, "Senegal", "Senegal"),
            GridCriterion(CriterionType.NATION, "Nigeria", "Nigeria"),
            GridCriterion(CriterionType.NATION, "Serbia", "Serbia"),
            GridCriterion(CriterionType.NATION, "Denmark", "Denmark"),
            GridCriterion(CriterionType.NATION, "Switzerland", "Switzerland"),
            GridCriterion(CriterionType.NATION, "Türkiye", "Türkiye")
        )
    }
}
