package com.stepan.stepball

import com.stepan.stepball.data.StepCardRepository
import com.stepan.stepball.data.StepShootoutQuestionBank
import com.stepan.stepball.model.ShootoutDifficulty
import com.stepan.stepball.model.ShootoutKickMark
import com.stepan.stepball.model.ShootoutMatchResult
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepShootoutRules
import com.stepan.stepball.model.shootoutGoalZones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StepShootoutTest {

    @Test
    fun goalHasTwelveDistinctZonesAcrossAllDifficulties() {
        assertEquals(12, shootoutGoalZones.size)
        assertEquals(12, shootoutGoalZones.map { it.id }.toSet().size)
        assertEquals(12, shootoutGoalZones.map { it.row to it.col }.toSet().size)

        val byDiff = shootoutGoalZones.groupBy { it.difficulty }
        assertEquals("Must have 4 EASY corner zones", 4, byDiff[ShootoutDifficulty.EASY]?.size)
        assertEquals("Must have 4 MEDIUM zones", 4, byDiff[ShootoutDifficulty.MEDIUM]?.size)
        assertEquals("Must have 4 HARD center zones", 4, byDiff[ShootoutDifficulty.HARD]?.size)

        // Verify exact layout: Top & Bottom Corners = EASY, 4 Center spots = HARD, remaining 4 = MEDIUM
        val cornerCoords = setOf(0 to 0, 0 to 3, 2 to 0, 2 to 3)
        val centerCoords = setOf(1 to 1, 1 to 2, 2 to 1, 2 to 2)
        shootoutGoalZones.forEach { zone ->
            val coord = zone.row to zone.col
            when (coord) {
                in cornerCoords -> assertEquals("Corner $coord must be EASY", ShootoutDifficulty.EASY, zone.difficulty)
                in centerCoords -> assertEquals("Center $coord must be HARD", ShootoutDifficulty.HARD, zone.difficulty)
                else -> assertEquals("Outer/upper $coord must be MEDIUM", ShootoutDifficulty.MEDIUM, zone.difficulty)
            }
            assertTrue(zone.row in 0..2)
            assertTrue(zone.col in 0..3)
            assertTrue(zone.normX in 0.05f..0.95f)
            assertTrue(zone.normY in 0.05f..0.95f)
        }
    }

    @Test
    fun curatedQuestionBankHasOver585ValidUniqueQuestions() {
        val all = StepShootoutQuestionBank.allCuratedQuestions
        assertTrue("Expected 585+ curated questions, got ${all.size}", all.size >= 585)
        assertEquals("All question IDs must be unique", all.size, all.map { it.id }.toSet().size)

        val byDiff = all.groupBy { it.difficulty }
        assertTrue("Need 180+ EASY questions", (byDiff[ShootoutDifficulty.EASY]?.size ?: 0) >= 180)
        assertTrue("Need 180+ MEDIUM questions", (byDiff[ShootoutDifficulty.MEDIUM]?.size ?: 0) >= 180)
        assertTrue("Need 180+ HARD questions", (byDiff[ShootoutDifficulty.HARD]?.size ?: 0) >= 180)

        all.forEach { q ->
            assertTrue("Prompt blank for ${q.id}", q.prompt.isNotBlank())
            assertTrue("Option A blank for ${q.id}", q.optionA.isNotBlank())
            assertTrue("Option B blank for ${q.id}", q.optionB.isNotBlank())
            assertFalse("Options identical for ${q.id}", q.optionA.equals(q.optionB, ignoreCase = true))
            assertTrue("correctIndex out of range for ${q.id}", q.correctIndex in 0..1)
        }
    }

    @Test
    fun shootoutRulesHandleEarlyClinchAndSuddenDeath() {
        val goal = ShootoutKickMark.GOAL
        val topBins = ShootoutKickMark.TOP_BINS_GOAL
        val miss = ShootoutKickMark.MISSED

        // Early clinch after 3 kicks each: Player 3 - 0 AI (AI has only 2 kicks left, cannot catch up)
        assertEquals(
            ShootoutMatchResult.PLAYER_WIN,
            StepShootoutRules.evaluateMatchResult(
                playerMarks = listOf(goal, topBins, goal),
                aiMarks = listOf(miss, miss, miss)
            )
        )

        // Not clinched yet: Player 2 - 1 AI after 3 kicks
        assertNull(
            StepShootoutRules.evaluateMatchResult(
                playerMarks = listOf(goal, goal, miss),
                aiMarks = listOf(goal, miss, miss)
            )
        )

        // Tied 4-4 after 5 kicks -> Sudden Death continues
        assertNull(
            StepShootoutRules.evaluateMatchResult(
                playerMarks = listOf(goal, goal, goal, goal, miss),
                aiMarks = listOf(goal, goal, goal, goal, miss)
            )
        )
        assertTrue(StepShootoutRules.isSuddenDeath(5, 5))

        // Sudden Death Kick 6: Player scores, AI misses -> Player wins
        assertEquals(
            ShootoutMatchResult.PLAYER_WIN,
            StepShootoutRules.evaluateMatchResult(
                playerMarks = listOf(goal, goal, goal, goal, miss, goal),
                aiMarks = listOf(goal, goal, goal, goal, miss, miss)
            )
        )

        // Sudden Death Kick 6: Player misses, AI scores -> AI wins
        assertEquals(
            ShootoutMatchResult.AI_WIN,
            StepShootoutRules.evaluateMatchResult(
                playerMarks = listOf(goal, goal, goal, goal, miss, miss),
                aiMarks = listOf(goal, goal, goal, goal, miss, goal)
            )
        )
    }

    @Test
    fun pickQuestionAvoidsRepeatsWithinSession() {
        val used = mutableSetOf<String>()
        val rng = Random(42)
        repeat(20) {
            val q = StepShootoutQuestionBank.pickQuestion(
                difficulty = ShootoutDifficulty.HARD,
                catalog = emptyList(),
                usedIds = used,
                random = rng
            )
            assertFalse("Repeated question ${q.id}", q.id in used)
            used.add(q.id)
        }
    }

    @Test
    fun shootoutStatsRoundTripThroughFirestoreSchema() {
        val state = StepCardCollectionState(
            ownedCardCounts = mapOf(101 to 2, 205 to 1),
            shootoutWins = 7,
            shootoutTopBins = 14
        )
        val map = StepCardRepository.toFirestoreMap(state, nowMs = 123456L)
        val restored = StepCardRepository.fromFirestoreMap(map)
        assertEquals(7, restored.shootoutWins)
        assertEquals(14, restored.shootoutTopBins)
    }
}
