package com.stepan.stepball

import com.stepan.stepball.data.MIXED_MODE_ID
import com.stepan.stepball.data.MIXED_ROUND_SIZE
import com.stepan.stepball.data.MixedQuizItem
import com.stepan.stepball.data.generateMixedRound
import com.stepan.stepball.model.offlineGameModes
import com.stepan.stepball.model.onlineGameModes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class MixedQuizRoundTest {

    @Test
    fun mixedModeExistsOfflineAndOnlineAsHardQuizDuel() {
        val offline = offlineGameModes.find { it.id == MIXED_MODE_ID }
        val online = onlineGameModes.find { it.id == MIXED_MODE_ID }

        assertNotNull("Mixed mode must exist offline", offline)
        assertNotNull("Mixed mode must exist online", online)
        assertEquals("Hard", offline!!.difficultyLevel)
        assertEquals(150, offline.xpReward)
        assertTrue("Mixed mode online must be a quiz duel", online!!.isQuizDuel)
        assertEquals(2, online.maxPlayers)
    }

    @Test
    fun mixedRoundReturns15UniqueQuestionsExcludingFindImposter() {
        val round = generateMixedRound(count = MIXED_ROUND_SIZE, random = Random(42))

        assertEquals(15, round.size)
        assertEquals(15, round.map { it.uniqueKey }.distinct().size)

        val allowedModes = setOf("player", "stadium", "career", "number", "missing_xi", "transfer", "impostor")
        round.forEach { item ->
            assertTrue("Unexpected mode ${item.modeId} in mixed round", item.modeId in allowedModes)
            assertTrue("find_imposter must never appear in mixed mode", item.modeId != "find_imposter")
            when (item) {
                is MixedQuizItem.Player -> {
                    assertEquals(4, item.question.options.distinct().size)
                    assertTrue(item.question.correctPlayer in item.question.options)
                }
                is MixedQuizItem.Stadium -> {
                    assertEquals(4, item.question.options.distinct().size)
                    assertTrue(item.question.correctStadium in item.question.options)
                }
                is MixedQuizItem.Career -> {
                    assertEquals(4, item.question.options.distinct().size)
                    assertTrue(item.question.correctPlayer in item.question.options)
                }
                is MixedQuizItem.Number -> {
                    assertEquals(4, item.question.options.distinct().size)
                    assertTrue(item.question.correctNumber in item.question.options)
                }
                is MixedQuizItem.MissingXi -> {
                    assertEquals(4, item.question.options.distinct().size)
                    assertTrue(item.question.missingPlayerName in item.question.options)
                }
                is MixedQuizItem.Transfer -> {
                    assertEquals(4, item.question.options.distinct().size)
                    assertTrue(item.question.correctRange in item.question.options)
                }
                is MixedQuizItem.Impostor -> {
                    assertEquals(4, item.question.candidates.map { it.name }.distinct().size)
                    assertEquals(1, item.question.candidates.count { it.isImpostor })
                }
            }
        }
    }

    @Test
    fun mixedRoundIsRandomAcrossSeedsAndDeterministicForSameOnlineSeed() {
        val roundA = generateMixedRound(count = 15, random = Random(1234L)).map { it.uniqueKey }
        val roundASynced = generateMixedRound(count = 15, random = Random(1234L)).map { it.uniqueKey }
        val roundB = generateMixedRound(count = 15, random = Random(5678L)).map { it.uniqueKey }

        assertEquals("Same online seed must produce identical round", roundA, roundASynced)
        assertNotEquals("Different seeds must produce different random rounds", roundA, roundB)
    }
}
