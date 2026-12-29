package com.stepan.stepball

import com.stepan.stepball.data.generateImpostorQuestions
import com.stepan.stepball.data.generateImpostorRound
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ImpostorQuestionsTest {

    @Test
    fun verifyAll430ImpostorCases() {
        val allCases = generateImpostorQuestions(Random(42))

        // 1. Exact count of 430 cases (43 groups × 10)
        assertEquals("Expected exactly 430 impostor cases", 430, allCases.size)

        // 2. All 430 IDs are unique
        assertEquals(430, allCases.map { it.id }.distinct().size)

        // 3. 43 distinct connection groups
        assertEquals(43, allCases.map { it.groupId }.distinct().size)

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
    fun verifyRoundHas10DistinctRandomConnections() {
        val roundA = generateImpostorRound(count = 10, random = Random(99))
        val roundB = generateImpostorRound(count = 10, random = Random(100))
        assertEquals(10, roundA.size)
        assertEquals(10, roundA.map { it.groupId }.distinct().size)
        assertNotEquals(roundA.map { it.groupId }, roundB.map { it.groupId })
    }
}
