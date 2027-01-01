package com.stepan.stepball

import com.stepan.stepball.data.StepCardRepository
import com.stepan.stepball.model.GridPlayer
import com.stepan.stepball.model.RadarArrow
import com.stepan.stepball.model.RadarMasterEntry
import com.stepan.stepball.model.RadarTileStatus
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCardRarity
import com.stepan.stepball.model.StepCardStats
import com.stepan.stepball.model.StepRadarEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StepRadarTest {

    private fun card(
        id: Int,
        name: String,
        nation: String,
        club: String,
        league: String,
        pos: String,
        ovr: Int
    ) = StepCard(
        id = id,
        name = name,
        shortName = name,
        nationality = nation,
        age = 25,
        club = club,
        league = league,
        position = pos,
        shirtNumber = 10,
        ovr = ovr,
        rarity = StepCardRarity.ALL_STAR,
        stats = StepCardStats(88, 92, 90, 62, 80, 86)
    )

    @Test
    fun evaluatesAllFiveRadarColumnsIncludingFormerClubAndArrows() {
        val target = card(1, "C. Palmer", "England", "Chelsea", "Premier League", "MID", 83)
        val guess = card(2, "J. Doku", "Belgium", "Manchester City", "Premier League", "FWD", 82)

        // Palmer previously played for Man City -> club should be CLOSE + clubIsFormer = true
        val history = StepRadarEngine.buildClubHistoryIndex(
            listOf(
                GridPlayer(
                    name = "Cole Palmer",
                    normalizedName = "cole palmer",
                    nationalities = setOf("England"),
                    clubs = setOf("Man City", "Chelsea")
                )
            )
        )

        val row = StepRadarEngine.evaluateGuess(guess, target, history)
        assertEquals(RadarTileStatus.CLOSE, row.nationStatus) // Europe == Europe
        assertEquals(RadarTileStatus.EXACT, row.leagueStatus) // Premier League
        assertEquals(RadarTileStatus.CLOSE, row.clubStatus)   // Former club Man City!
        assertTrue(row.clubIsFormer)
        assertEquals(RadarTileStatus.CLOSE, row.positionStatus) // FWD adjacent to MID
        assertEquals(RadarTileStatus.CLOSE, row.ovrStatus)    // |83 - 82| <= 2
        assertEquals(RadarArrow.UP, row.ovrArrow)             // Target 83 > Guess 82
        assertFalse(row.isExactHit)
    }

    @Test
    fun liveRadarCounterNarrowsAccurately() {
        val target = card(1, "Pedri", "Spain", "Barcelona", "La Liga", "MID", 85)
        val p2 = card(2, "Raphinha", "Brazil", "Barcelona", "La Liga", "FWD", 89)
        val p3 = card(3, "B. Saka", "England", "Arsenal", "Premier League", "FWD", 86)
        val p4 = card(4, "Dani Olmo", "Spain", "Barcelona", "La Liga", "MID", 80)
        val pool = listOf(target, p2, p3, p4)

        val g1 = StepRadarEngine.evaluateGuess(p3, target, emptyMap())
        val afterG1 = StepRadarEngine.countPlayersInRange(pool, listOf(g1), emptyMap())
        assertTrue("Expected pool to narrow after first guess", afterG1 < pool.size)
        assertTrue("Target must remain in range", afterG1 >= 1)

        val g2 = StepRadarEngine.evaluateGuess(target, target, emptyMap())
        val afterG2 = StepRadarEngine.countPlayersInRange(pool, listOf(g1, g2), emptyMap())
        assertEquals(1, afterG2)
    }

    @Test
    fun dailyTargetIsDeterministicAndShareGridIsSpoilerFree() {
        val pool = listOf(
            card(10, "Pedri", "Spain", "Barcelona", "La Liga", "MID", 85),
            card(20, "B. Saka", "England", "Arsenal", "Premier League", "FWD", 86),
            card(30, "C. Palmer", "England", "Chelsea", "Premier League", "MID", 83)
        )
        val pickA = StepRadarEngine.pickDailyTarget(pool, "2026-12-31")
        val pickB = StepRadarEngine.pickDailyTarget(pool, "2026-12-31")
        assertEquals(pickA.id, pickB.id)

        val row = StepRadarEngine.evaluateGuess(pool[1], pool[0], emptyMap())
        val share = StepRadarEngine.buildShareGrid("2026-12-31", won = true, guesses = listOf(row), isDaily = true, pingsUsed = 0)
        assertTrue(share.contains("StepRadar 2026-12-31"))
        assertFalse("Share grid must not leak player name", share.contains("Pedri"))
        assertTrue(share.contains("🟨") || share.contains("🟩") || share.contains("⬜"))
    }

    @Test
    fun rewardTiersAndFirestoreRoundTripWork() {
        assertEquals(Triple("Master Scout", 75, 120), StepRadarEngine.calculateRewards(true, 2, isDaily = false))
        assertEquals(Triple("Sharp Radar", 50, 90), StepRadarEngine.calculateRewards(true, 5, isDaily = false))
        assertEquals(Triple("Locked On", 25, 65), StepRadarEngine.calculateRewards(true, 7, isDaily = false))
        assertEquals(Triple("Master Scout", 90, 120), StepRadarEngine.calculateRewards(true, 3, isDaily = true))

        val state = StepCardCollectionState(
            radarWins = 11,
            radarDailyStreak = 4,
            radarLastDailyDate = "2026-12-31",
            radarLastDailyWon = true,
            radarLastDailyGuesses = 3
        )
        val map = StepCardRepository.toFirestoreMap(state, nowMs = 999L)
        val restored = StepCardRepository.fromFirestoreMap(map)
        assertEquals(11, restored.radarWins)
        assertEquals(4, restored.radarDailyStreak)
        assertEquals("2026-12-31", restored.radarLastDailyDate)
        assertTrue(restored.radarLastDailyWon)
        assertEquals(3, restored.radarLastDailyGuesses)
    }

    @Test
    fun unifiedDatabaseMergesMasterPlayersAndMatchesFullNameAliases() {
        val sakaCard = card(1460, "B. Saka", "England", "Arsenal", "Premier League", "FWD", 86)
        val ferminCard = card(340626, "Fermín", "Spain", "Barcelona", "La Liga", "MID", 78)
        val entries = listOf(
            RadarMasterEntry("Bukayo Saka", listOf("England"), "England", "Arsenal", listOf("Arsenal"), "FWD"),
            RadarMasterEntry("Fermín López", listOf("Spain"), "Spain", "Barcelona", listOf("Barcelona"), "MID"),
            RadarMasterEntry("Jude Bellingham", listOf("England", "Ireland"), "England", "Real Madrid", listOf("Birmingham", "Bor. Dortmund", "Real Madrid"), "MID", listOf("Champions League")),
            RadarMasterEntry("Kylian Mbappé", listOf("France", "Cameroon"), "France", "Real Madrid", listOf("Monaco", "Paris SG", "Real Madrid"), "FWD", listOf("World Cup")),
            RadarMasterEntry("Paulo Dybala", listOf("Argentina", "Italy"), "Argentina", "AS Roma", listOf("Juventus", "AS Roma"), "FWD", listOf("World Cup"))
        )

        val db = StepRadarEngine.buildUnifiedDatabaseFromEntries(listOf(sakaCard, ferminCard), entries)
        assertEquals(5, db.unifiedPool.size)
        assertEquals("Bukayo Saka", db.fullNameAliases[1460])
        assertEquals("Fermín López", db.fullNameAliases[340626])

        val ferminSearch = StepRadarEngine.searchIndexedPlayers(db.searchIndex, "Fermin", emptySet())
        assertEquals(1, ferminSearch.size)
        assertEquals(340626, ferminSearch.first().id)

        val dybalaSearch = StepRadarEngine.searchPlayers(db.unifiedPool, "Dybala", emptySet(), db.fullNameAliases)
        assertEquals(1, dybalaSearch.size)
        assertEquals("Argentina", dybalaSearch.first().nationality)

        val sakaSearch = StepRadarEngine.searchPlayers(db.unifiedPool, "Bukayo Saka", emptySet(), db.fullNameAliases)
        assertEquals(1, sakaSearch.size)
        assertEquals(1460, sakaSearch.first().id)

        val bellinghamSearch = StepRadarEngine.searchPlayers(db.unifiedPool, "Bellingham", emptySet(), db.fullNameAliases)
        assertEquals(1, bellinghamSearch.size)
        assertEquals("Jude Bellingham", bellinghamSearch.first().name)
        assertEquals("La Liga", bellinghamSearch.first().league)
        assertEquals("England", bellinghamSearch.first().nationality)

        val mbappeSearch = StepRadarEngine.searchPlayers(db.unifiedPool, "mbappe", emptySet(), db.fullNameAliases)
        assertEquals(1, mbappeSearch.size)
        assertEquals("France", mbappeSearch.first().nationality)

        // Verify pre-indexed fast search matches all queries and excludes already-guessed players
        assertEquals(5, db.searchIndex.size)
        assertEquals(1460, StepRadarEngine.searchIndexedPlayers(db.searchIndex, "Bukayo Saka", emptySet()).first().id)
        assertEquals("Kylian Mbappé", StepRadarEngine.searchIndexedPlayers(db.searchIndex, "mbappe", emptySet()).first().name)
        assertTrue(StepRadarEngine.searchIndexedPlayers(db.searchIndex, "Bukayo Saka", setOf(1460)).isEmpty())
        assertEquals("Jude Bellingham", StepRadarEngine.searchIndexedPlayers(db.searchIndex, "bellingham", emptySet()).first().name)

        assertTrue(StepRadarEngine.isFamousTarget(sakaCard, db.fullNameAliases))
        assertTrue(StepRadarEngine.isFamousTarget(bellinghamSearch.first(), db.fullNameAliases))
        val obscureCard = card(999, "M. Travers", "Republic of Ireland", "Everton", "Premier League", "GK", 83)
        assertFalse(StepRadarEngine.isFamousTarget(obscureCard, db.fullNameAliases))
    }
}
