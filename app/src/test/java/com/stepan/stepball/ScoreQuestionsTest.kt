package com.stepan.stepball

import com.stepan.stepball.data.generateScoreQuestions
import com.stepan.stepball.data.generateScoreRound
import com.stepan.stepball.model.offlineGameModes
import com.stepan.stepball.model.onlineGameModes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ScoreQuestionsTest {

    @Test
    fun datasetCoversAllRequestedCompetitionsWithUniqueIdsAndValidOptions() {
        val all = generateScoreQuestions(Random(77))
        assertTrue("Expected at least 110 historical matches, got ${all.size}", all.size >= 110)
        assertEquals("All match IDs must be unique", all.size, all.map { it.id }.distinct().size)

        val comps = all.map { it.competition }.toSet()
        assertTrue("Champions League" in comps)
        assertTrue("World Cup" in comps)
        assertTrue("Europa League" in comps)
        assertTrue("UEFA Euro" in comps)
        assertTrue("Copa América" in comps)
        assertTrue("FA Cup" in comps)

        all.forEach { q ->
            assertEquals("Match ${q.id} must have 4 options", 4, q.options.size)
            assertEquals("Match ${q.id} options must be distinct", 4, q.options.distinct().size)
            assertTrue("Match ${q.id} must contain correct score", q.correctScore in q.options)
            assertTrue("Match ${q.id} note blank", q.note.isNotBlank())
            assertTrue("Match ${q.id} clue blank", q.clue.isNotBlank())
        }
    }

    @Test
    fun roundSelectionIsRandomizedAndSeedDeterministic() {
        val rA = generateScoreRound(10, Random(101L)).map { it.id }
        val rASynced = generateScoreRound(10, Random(101L)).map { it.id }
        val rB = generateScoreRound(10, Random(202L)).map { it.id }

        assertEquals(10, rA.distinct().size)
        assertEquals(rA, rASynced)
        assertNotEquals(rA, rB)
    }

    @Test
    fun guessTheScoreRegisteredOfflineAndOnlineAsMediumDuel() {
        val offline = offlineGameModes.find { it.id == "score" }
        val online = onlineGameModes.find { it.id == "score" }

        assertNotNull("score mode must exist offline", offline)
        assertNotNull("score mode must exist online", online)
        assertEquals("Medium", offline!!.difficultyLevel)
        assertEquals(100, offline.xpReward)
        assertTrue(online!!.isQuizDuel)
        assertEquals(2, online.maxPlayers)
    }
}
