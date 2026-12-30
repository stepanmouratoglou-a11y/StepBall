package com.stepan.stepball.data

import com.stepan.stepball.model.Top5Entry
import com.stepan.stepball.model.Top5Question
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class QuizFixesTest {

    @Test
    fun top5RevealsAllDuplicateRowsForSamePlayerInSingleGuess() {
        val question = Top5Question(
            id = "test_messi_dup",
            category = "La Liga",
            prompt = "Top 5 Single-Season La Liga Goalscorers",
            entries = listOf(
                Top5Entry(1, "Lionel Messi", "Barcelona (2011/12)", "50 goals"),
                Top5Entry(2, "Cristiano Ronaldo", "Real Madrid (2014/15)", "48 goals"),
                Top5Entry(3, "Lionel Messi", "Barcelona (2012/13)", "46 goals"),
                Top5Entry(4, "Cristiano Ronaldo", "Real Madrid (2011/12)", "46 goals"),
                Top5Entry(5, "Luis Suarez", "Barcelona (2015/16)", "40 goals")
            )
        )

        val messiMatches = question.findAllMatchingEntries("Lionel Messi", ::normalizeTop5Text)
        assertEquals(listOf(1, 3), messiMatches.map { it.rank })

        val ronaldoMatches = question.findAllMatchingEntries("Cristiano Ronaldo", ::normalizeTop5Text)
        assertEquals(listOf(2, 4), ronaldoMatches.map { it.rank })

        val suarezMatches = question.findAllMatchingEntries("Luis Suárez", ::normalizeTop5Text)
        assertEquals(listOf(5), suarezMatches.map { it.rank })
    }

    @Test
    fun offlineModeAwardsXpAndCoinsOnlyOncePerDayPerMode() {
        val today = "2026-12-30"
        val tomorrow = "2026-12-31"
        var storedDate: String? = null
        var storedModes: Set<String> = emptySet()

        // Playing the same offline mode 10 times on the same day awards XP & Coins ONLY on run #1
        var totalXp = 0
        var totalCoins = 0
        repeat(10) { attempt ->
            val res = UserStatsRepository.resolveOfflineDailyReward(
                modeId = "logo",
                isOfflineMode = true,
                xpEarned = 100,
                coinsEarned = 140,
                storedDate = storedDate,
                storedModes = storedModes,
                todayDate = today
            )
            if (attempt == 0) {
                assertFalse(res.alreadyClaimedToday)
                assertEquals(100, res.xpAwarded)
                assertEquals(140, res.coinsAwarded)
            } else {
                assertTrue(res.alreadyClaimedToday)
                assertEquals(0, res.xpAwarded)
                assertEquals(0, res.coinsAwarded)
            }
            totalXp += res.xpAwarded
            totalCoins += res.coinsAwarded
            storedDate = today
            storedModes = res.updatedModesToday
        }
        assertEquals(100, totalXp)
        assertEquals(140, totalCoins)

        // Playing a DIFFERENT offline mode on the same day still awards full rewards once
        val otherMode = UserStatsRepository.resolveOfflineDailyReward(
            modeId = "stadium",
            isOfflineMode = true,
            xpEarned = 90,
            coinsEarned = 110,
            storedDate = storedDate,
            storedModes = storedModes,
            todayDate = today
        )
        assertFalse(otherMode.alreadyClaimedToday)
        assertEquals(90, otherMode.xpAwarded)
        assertEquals(110, otherMode.coinsAwarded)
        storedModes = otherMode.updatedModesToday

        // Next day resets daily offline rewards cleanly
        val nextDay = UserStatsRepository.resolveOfflineDailyReward(
            modeId = "logo",
            isOfflineMode = true,
            xpEarned = 100,
            coinsEarned = 140,
            storedDate = storedDate,
            storedModes = storedModes,
            todayDate = tomorrow
        )
        assertFalse(nextDay.alreadyClaimedToday)
        assertEquals(100, nextDay.xpAwarded)
        assertEquals(140, nextDay.coinsAwarded)
        assertEquals(setOf("logo"), nextDay.updatedModesToday)

        // Online matches are never blocked by the offline daily mode cap
        val onlineDuel = UserStatsRepository.resolveOfflineDailyReward(
            modeId = "tiki_taka",
            isOfflineMode = false,
            xpEarned = 120,
            coinsEarned = 50,
            storedDate = today,
            storedModes = setOf("tiki_taka"),
            todayDate = today
        )
        assertFalse(onlineDuel.alreadyClaimedToday)
        assertEquals(120, onlineDuel.xpAwarded)
        assertEquals(50, onlineDuel.coinsAwarded)
    }
}
