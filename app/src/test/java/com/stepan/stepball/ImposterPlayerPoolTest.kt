package com.stepan.stepball

import com.stepan.stepball.data.imposterFootballerPool
import com.stepan.stepball.data.pickImposterRoundPair
import com.stepan.stepball.model.ImposterPoolCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ImposterPlayerPoolTest {

    @Test
    fun verify400ActiveAndRetiredFootballers() {
        assertEquals("Expected exactly 400 footballers", 400, imposterFootballerPool.size)
        assertEquals(
            "All 400 footballer names must be unique",
            400,
            imposterFootballerPool.map { it.name.lowercase() }.distinct().size
        )

        val activeCount = imposterFootballerPool.count { it.isActive }
        val legendCount = imposterFootballerPool.count { !it.isActive }
        assertTrue("Expected both active and retired players", activeCount > 200 && legendCount > 100)

        ImposterPoolCategory.entries.forEach { cat ->
            val matching = imposterFootballerPool.filter { cat in it.categories }
            assertTrue("Category ${cat.label} should have at least 50 players", matching.size >= 50)
            val (crew, decoy) = pickImposterRoundPair(cat, Random(42))
            assertNotEquals("Crew and imposter decoy must be distinct", crew.name, decoy.name)
            assertTrue(crew.subtleHint.isNotBlank())
            assertTrue(crew.cardSubtitle.isNotBlank())
        }
    }
}
