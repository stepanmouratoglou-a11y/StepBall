package com.stepan.stepball

import com.stepan.stepball.data.generateImpostorQuestions
import com.stepan.stepball.data.generateImpostorRound
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ImpostorQuestionsTest {

    @Test
    fun verifyAll400ImpostorCases() {
        val allCases = generateImpostorQuestions(Random(42))

        // 1. Exact count of 400 cases
        assertEquals("Expected exactly 400 impostor cases", 400, allCases.size)

        // 2. All 400 IDs are unique
        assertEquals(400, allCases.map { it.id }.distinct().size)

        // 3. 40 distinct connection groups
        assertEquals(40, allCases.map { it.groupId }.distinct().size)

        // 4. Every case has 4 distinct candidates: 3 connected + 1 impostor, and non-blank metadata
        allCases.forEach { q ->
            assertEquals("Case ${q.id} must have 4 candidates", 4, q.candidates.size)
            assertEquals(
                "Case ${q.id} must have 4 unique candidate names",
                4,
                q.candidates.map { it.name.lowercase() }.distinct().size
            )
            assertEquals(
                "Case ${q.id} must have exactly 1 impostor",
                1,
                q.candidates.count { it.isImpostor }
            )
            assertEquals(
                "Case ${q.id} must have 3 connected trio members",
                3,
                q.connectedTrio.size
            )
            assertTrue("Case ${q.id} clue blank", q.clue.isNotBlank())
            assertTrue("Case ${q.id} connectionTitle blank", q.connectionTitle.isNotBlank())
            assertTrue("Case ${q.id} trioTag blank", q.trioTag.isNotBlank())
            assertTrue("Case ${q.id} impostorTagline blank", q.impostorTagline.isNotBlank())
            assertTrue("Case ${q.id} explanation blank", q.explanation.isNotBlank())
        }
    }

    @Test
    fun verifyRoundHas10DistinctConnections() {
        val round = generateImpostorRound(count = 10, random = Random(99))
        assertEquals(10, round.size)
        assertEquals(10, round.map { it.groupId }.distinct().size)
    }
}
