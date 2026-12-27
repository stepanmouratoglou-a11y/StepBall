package com.stepan.stepball

import com.stepan.stepball.data.OnlineQuizDuelRepository
import com.stepan.stepball.data.generatePlayerRound
import com.stepan.stepball.model.FriendH2HRecord
import com.stepan.stepball.model.ModeH2HStats
import com.stepan.stepball.model.hotOnlineGameModes
import com.stepan.stepball.model.offlineGameModes
import com.stepan.stepball.model.onlineGameModes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class OnlineAndH2HTest {

    @Test
    fun hotModesAppearFirstAndAllOfflineModesAreIncludedOnline() {
        assertEquals(2, hotOnlineGameModes.size)
        assertEquals(listOf("tiki_taka", "find_imposter"), hotOnlineGameModes.map { it.id })
        assertTrue(hotOnlineGameModes.all { it.isHot })

        // First two online modes are the Hot modes
        assertEquals("tiki_taka", onlineGameModes[0].id)
        assertEquals("find_imposter", onlineGameModes[1].id)

        // Every offline mode is also present in onlineGameModes as a 1v1 quiz duel
        val onlineIds = onlineGameModes.map { it.id }.toSet()
        offlineGameModes.forEach { offline ->
            assertTrue("Missing offline mode online: ${offline.id}", offline.id in onlineIds)
        }
        assertEquals(hotOnlineGameModes.size + offlineGameModes.size, onlineGameModes.size)
    }

    @Test
    fun sharedSeedGeneratesIdenticalQuestionsForBothOnlinePlayers() {
        val seed = 987654321L
        val player1Round = generatePlayerRound(count = 10, random = Random(seed))
        val player2Round = generatePlayerRound(count = 10, random = Random(seed))

        assertEquals(player1Round.map { it.id }, player2Round.map { it.id })
        assertEquals(player1Round.map { it.options }, player2Round.map { it.options })
    }

    @Test
    fun h2hRecordAggregatesOverallAndFiltersByMode() {
        val record = FriendH2HRecord(
            opponentUid = "friend_1",
            opponentName = "Elena",
            opponentInitials = "EM",
            byMode = mapOf(
                "tiki_taka" to ModeH2HStats(wins = 3, losses = 1, draws = 1, recentForm = listOf("W", "D", "W", "L", "W")),
                "transfer" to ModeH2HStats(wins = 2, losses = 0, draws = 0, recentForm = listOf("W", "W"))
            ),
            overallRecentForm = listOf("W", "L", "W", "W", "W"),
            currentWinStreak = 3
        )

        val overall = record.statsForMode(null)
        assertEquals(5, overall.wins)
        assertEquals(1, overall.losses)
        assertEquals(1, overall.draws)
        assertEquals(7, overall.totalMatches)
        assertEquals("On Fire (3W streak)", overall.rivalryTitle(record.currentWinStreak))

        val tikiOnly = record.statsForMode("tiki_taka")
        assertEquals(3, tikiOnly.wins)
        assertEquals(1, tikiOnly.losses)
        assertEquals(1, tikiOnly.draws)

        val unplayed = record.statsForMode("stadium")
        assertEquals(0, unplayed.totalMatches)
        assertEquals("Fresh Rivalry", unplayed.rivalryTitle())
    }

    @Test
    fun duelWinnerUsesScoreThenSpeedTiebreaker() {
        val (winnerScore, _) = OnlineQuizDuelRepository.determineDuelWinner(
            hostUid = "u1",
            guestUid = "u2",
            hostCorrect = 8,
            guestCorrect = 6,
            hostDurationMs = 90_000L,
            guestDurationMs = 50_000L
        )
        assertEquals("u1", winnerScore)

        val (winnerSpeed, reasonSpeed) = OnlineQuizDuelRepository.determineDuelWinner(
            hostUid = "u1",
            guestUid = "u2",
            hostCorrect = 7,
            guestCorrect = 7,
            hostDurationMs = 70_000L,
            guestDurationMs = 58_000L
        )
        assertEquals("u2", winnerSpeed)
        assertTrue(reasonSpeed.contains("speed", ignoreCase = true))

        val (drawResult, _) = OnlineQuizDuelRepository.determineDuelWinner(
            hostUid = "u1",
            guestUid = "u2",
            hostCorrect = 7,
            guestCorrect = 7,
            hostDurationMs = 60_000L,
            guestDurationMs = 60_800L
        )
        assertEquals("DRAW", drawResult)
    }
}
