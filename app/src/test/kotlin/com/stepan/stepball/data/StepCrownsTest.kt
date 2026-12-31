package com.stepan.stepball.data

import com.stepan.stepball.model.StepCrownDivision
import com.stepan.stepball.model.StepCrownsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StepCrownsTest {

    @Test
    fun divisionsSpanTwelveLevelsFromBronzeIToLegendary() {
        assertEquals(12, StepCrownDivision.entries.size)
        assertEquals(StepCrownDivision.BRONZE_I, StepCrownDivision.entries.first())
        assertEquals(StepCrownDivision.LEGENDARY, StepCrownDivision.entries.last())
        assertTrue(StepCrownDivision.LEGENDARY.isRelegationProtected)

        for (i in 0 until StepCrownDivision.entries.lastIndex) {
            assertTrue(StepCrownDivision.entries[i + 1].minCrowns > StepCrownDivision.entries[i].minCrowns)
        }
    }

    @Test
    fun matchRewardsRange25To75AndDeduct10PerWrongAnswerWithDailyBoosts() {
        val season = "2026-12"
        val today = "2026-12-30"
        val initial = StepCrownsState(crowns = 220, seasonId = season)

        // First win of the day: base 60 + Daily Surge (+25) - 2 wrong (-20) = +65 -> 285 (Promoted to Bronze II at 250!)
        val (afterWin1, delta1) = StepCrownsRepository.applyMatchResult(
            state = initial,
            baseRewardCrowns = 60,
            wrongAnswersCount = 2,
            wonMatch = true,
            todayDate = today,
            currentSeason = season
        )
        assertEquals(60, delta1.baseEarned)
        assertEquals(20, delta1.wrongPenalty)
        assertEquals(25, delta1.dailySurgeBonus)
        assertEquals(285, afterWin1.crowns)
        assertTrue(delta1.promoted)
        assertEquals(StepCrownDivision.BRONZE_II, afterWin1.division)

        // Bad loss on same day: base 25 - 6 wrong (-60) = -35, Daily Crown Shield saves +20 -> net -15 -> 270
        val (afterLoss1, delta2) = StepCrownsRepository.applyMatchResult(
            state = afterWin1,
            baseRewardCrowns = 25,
            wrongAnswersCount = 6,
            wonMatch = false,
            todayDate = today,
            currentSeason = season
        )
        assertEquals(20, delta2.shieldSaved)
        assertEquals(-15, delta2.netDelta)
        assertEquals(270, afterLoss1.crowns)

        // Second bad loss on same day: Daily Shield already used -> full -35 penalty -> 235 (Relegated back to Bronze I!)
        val (afterLoss2, delta3) = StepCrownsRepository.applyMatchResult(
            state = afterLoss1,
            baseRewardCrowns = 25,
            wrongAnswersCount = 6,
            wonMatch = false,
            todayDate = today,
            currentSeason = season
        )
        assertEquals(0, delta3.shieldSaved)
        assertEquals(-35, delta3.netDelta)
        assertEquals(235, afterLoss2.crowns)
        assertTrue(delta3.relegated)
        assertEquals(StepCrownDivision.BRONZE_I, afterLoss2.division)
    }

    @Test
    fun legendaryPreventsRelegationUntilMonthlySeasonReset() {
        val dec = "2026-12"
        val jan = "2027-01"
        val today = "2026-12-30"

        // Reach Legendary (7,500+)
        val nearLegend = StepCrownsState(crowns = 7_480, seasonId = dec, dailyFirstWinDate = today, dailyShieldDate = today)
        val (legendState, promoDelta) = StepCrownsRepository.applyMatchResult(
            state = nearLegend,
            baseRewardCrowns = 50,
            wrongAnswersCount = 0,
            wonMatch = true,
            todayDate = today,
            currentSeason = dec
        )
        assertEquals(7_530, legendState.crowns)
        assertTrue(legendState.legendaryLocked)
        assertTrue(promoDelta.promoted)
        assertEquals(StepCrownDivision.LEGENDARY, legendState.division)

        // Suffer a huge penalty (8 wrong = -80, base 25 -> net -55): clamped at 7,500 Legendary floor!
        val (protectedState, lossDelta) = StepCrownsRepository.applyMatchResult(
            state = legendState,
            baseRewardCrowns = 25,
            wrongAnswersCount = 8,
            wonMatch = false,
            todayDate = today,
            currentSeason = dec
        )
        assertEquals(StepCrownDivision.LEGENDARY.minCrowns, protectedState.crowns)
        assertTrue(protectedState.legendaryLocked)
        assertTrue(lossDelta.protectedByLegendaryFloor)
        assertFalse(lossDelta.relegated)
        assertEquals(StepCrownDivision.LEGENDARY, protectedState.division)

        // When next 1-month season starts, Legendary lock clears and soft-reset places player at Silver I (900)
        val newSeasonState = StepCrownsRepository.reconcileSeason(protectedState, currentSeason = jan)
        assertEquals(jan, newSeasonState.seasonId)
        assertFalse(newSeasonState.legendaryLocked)
        assertEquals(StepCrownDivision.SILVER_I.minCrowns, newSeasonState.crowns)
        assertEquals("Legendary", newSeasonState.previousSeasonBestTitle)
    }
}
