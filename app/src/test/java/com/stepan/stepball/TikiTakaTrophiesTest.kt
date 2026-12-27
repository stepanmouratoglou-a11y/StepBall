package com.stepan.stepball

import com.stepan.stepball.data.TikiTakaEngine
import com.stepan.stepball.data.TikiTakaTrophies
import com.stepan.stepball.model.CriterionType
import com.stepan.stepball.model.GridCriterion
import com.stepan.stepball.model.GridPlayer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import kotlin.random.Random

class TikiTakaTrophiesTest {

    private fun loadRealEngine(): TikiTakaEngine {
        val candidates = listOf(
            File("src/main/assets/players_grid_clean.json"),
            File("app/src/main/assets/players_grid_clean.json")
        )
        val jsonFile = candidates.firstOrNull { it.exists() }
            ?: error("Could not locate players_grid_clean.json from ${File(".").absolutePath}")

        val raw = jsonFile.readText(Charsets.UTF_8)
        val entryRegex = Regex(
            """\{"name":"([^"]+)","nationalities":\[([^\]]*)\],"clubs":\[([^\]]*)\](?:,"trophies":\[([^\]]*)\])?\}"""
        )
        val stringRegex = Regex(""""([^"]+)"""")

        val players = entryRegex.findAll(raw).map { match ->
            val name = match.groupValues[1]
            val nations = stringRegex.findAll(match.groupValues[2]).map { it.groupValues[1] }.toSet()
            val clubs = stringRegex.findAll(match.groupValues[3]).map { it.groupValues[1] }.toSet()
            val trophies = if (match.groupValues[4].isNotEmpty()) {
                stringRegex.findAll(match.groupValues[4]).map { it.groupValues[1] }.toSet()
            } else {
                emptySet()
            }
            GridPlayer(
                name = name,
                normalizedName = TikiTakaEngine.normalizeText(name),
                nationalities = nations,
                clubs = clubs,
                trophies = trophies
            )
        }.toList()

        assertTrue("Expected > 3000 players in JSON, got ${players.size}", players.size > 3000)
        assertTrue(
            "Expected > 500 enriched players with trophies in JSON",
            players.count { it.trophies.isNotEmpty() } >= 500
        )
        return TikiTakaEngine(players)
    }

    @Test
    fun salibaMatchesPremierLeagueAndFranceAndMessiMatchesWorldCupAndArgentina() {
        val engine = loadRealEngine()

        val saliba = engine.players.first { it.name == "William Saliba" }
        val premierLeague = GridCriterion(CriterionType.TROPHY, TikiTakaTrophies.PREMIER_LEAGUE, "Won PL")
        val france = GridCriterion(CriterionType.NATION, "France", "France")
        assertTrue(
            "William Saliba should match Premier League × France",
            engine.matchesBoth(saliba, premierLeague, france)
        )

        val messi = engine.players.first { it.name == "Lionel Messi" }
        val worldCup = GridCriterion(CriterionType.TROPHY, TikiTakaTrophies.WORLD_CUP, "World Cup")
        val argentina = GridCriterion(CriterionType.NATION, "Argentina", "Argentina")
        val copa = GridCriterion(CriterionType.TROPHY, TikiTakaTrophies.COPA_AMERICA, "Won Copa")
        val ballon = GridCriterion(CriterionType.TROPHY, TikiTakaTrophies.BALLON_DOR, "Ballon d'Or")
        val barca = GridCriterion(CriterionType.CLUB, "Barcelona", "Barcelona")

        assertTrue(engine.matchesBoth(messi, worldCup, argentina))
        assertTrue(engine.matchesBoth(messi, copa, argentina))
        assertTrue(engine.matchesBoth(messi, ballon, barca))
        assertFalse(engine.matchesCriterion(messi, premierLeague))

        assertEquals("Won Premier League", TikiTakaTrophies.displayPromptLabel(premierLeague))
    }

    @Test
    fun sharedNamesAreProperlyDisambiguated() {
        val engine = loadRealEngine()
        val ucl = GridCriterion(CriterionType.TROPHY, TikiTakaTrophies.CHAMPIONS_LEAGUE, "Won UCL")
        val copa = GridCriterion(CriterionType.TROPHY, TikiTakaTrophies.COPA_AMERICA, "Won Copa")
        val ballon = GridCriterion(CriterionType.TROPHY, TikiTakaTrophies.BALLON_DOR, "Ballon d'Or")

        val marcelos = engine.players.filter { it.name == "Marcelo" }
        assertTrue("Expected Real Madrid Marcelo in JSON", marcelos.any { "Real Madrid" in it.clubs })
        marcelos.forEach { m ->
            if ("Real Madrid" in m.clubs) {
                assertTrue("Real Madrid Marcelo must have UCL", engine.matchesCriterion(m, ucl))
            } else {
                assertFalse("Non-Real-Madrid Marcelo must NOT have UCL", engine.matchesCriterion(m, ucl))
            }
        }

        val suarezes = engine.players.filter { it.name == "Luis Suárez" }
        suarezes.forEach { s ->
            assertFalse("Modern Luis Suárez must NOT have 1960 Ballon d'Or", engine.matchesCriterion(s, ballon))
            if ("Uruguay" in s.nationalities) {
                assertTrue("Uruguayan Luis Suárez must have Copa América", engine.matchesCriterion(s, copa))
            } else {
                assertFalse("Non-Uruguayan Luis Suárez must NOT have Copa América", engine.matchesCriterion(s, copa))
            }
        }
    }

    @Test
    fun generatedBoardsIncludeTrophiesAndEveryCellIsSolvable() {
        val engine = loadRealEngine()
        val random = Random(42L)
        var boardsWithTrophies = 0

        repeat(80) {
            val (rows, cols) = engine.generateValidBoard(random = random)
            val hasTrophy = (rows + cols).any { it.type == CriterionType.TROPHY }
            if (hasTrophy) boardsWithTrophies += 1

            for (r in rows) {
                for (c in cols) {
                    val count = engine.countValidPlayers(r, c)
                    assertTrue(
                        "Cell ${r.label} × ${c.label} had only $count valid players",
                        count >= 2
                    )
                }
            }
        }

        assertTrue(
            "Expected Trophy criteria in many generated boards, got $boardsWithTrophies/80",
            boardsWithTrophies >= 25
        )
    }
}
