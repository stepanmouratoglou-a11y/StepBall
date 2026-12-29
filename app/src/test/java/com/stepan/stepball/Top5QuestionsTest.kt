package com.stepan.stepball

import com.stepan.stepball.data.allTop5Questions
import com.stepan.stepball.data.buildTop5SearchPool
import com.stepan.stepball.data.generateTop5Round
import com.stepan.stepball.data.normalizeTop5Text
import com.stepan.stepball.data.searchTop5Players
import com.stepan.stepball.model.offlineGameModes
import com.stepan.stepball.model.onlineGameModes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class Top5QuestionsTest {

    @Test
    fun datasetHasAtLeast150UniqueValidTop5Questions() {
        val all = allTop5Questions
        assertTrue("Expected at least 150 Top 5 questions, got ${all.size}", all.size >= 150)
        assertEquals("All Top 5 question IDs must be unique", all.size, all.map { it.id }.distinct().size)

        all.forEach { q ->
            assertTrue("Prompt blank for ${q.id}", q.prompt.isNotBlank())
            assertTrue("Category blank for ${q.id}", q.category.isNotBlank())
            assertEquals("Question ${q.id} must have exactly 5 entries", 5, q.entries.size)
            assertEquals(
                "Question ${q.id} ranks must be 1..5",
                listOf(1, 2, 3, 4, 5),
                q.entries.map { it.rank }.sorted()
            )
            q.entries.forEach { entry ->
                assertTrue("Entry name blank in ${q.id}", entry.name.isNotBlank())
                assertTrue("Entry stat blank in ${q.id}", entry.statLabel.isNotBlank())
            }
        }
    }

    @Test
    fun accentInsensitiveSearchAndRankMatchingWork() {
        val plAllTime = allTop5Questions.first { it.id == "pl_alltime_goals" }
        val pool = buildTop5SearchPool()

        val found = plAllTime.findRankEntry("Alan Shearer", ::normalizeTop5Text)
        assertNotNull(found)
        assertEquals(1, found!!.rank)

        val nearMiss = plAllTime.findNearMiss("Sergio Aguero", ::normalizeTop5Text)
        assertNotNull(nearMiss)
        assertEquals(6, nearMiss!!.actualRank)

        val searchResults = searchTop5Players(
            query = "aguero",
            pool = pool,
            alreadyGuessed = emptySet(),
            limit = 6
        )
        assertTrue(searchResults.any { it.first.contains("Agüero") })
    }

    @Test
    fun roundSelectionIsRandomAcrossSeedsAndDeterministicForSameOnlineSeed() {
        val r1 = generateTop5Round(count = 1, random = Random(11L)).first().id
        val r1Synced = generateTop5Round(count = 1, random = Random(11L)).first().id
        assertEquals(r1, r1Synced)

        val multi = generateTop5Round(count = 10, random = Random(2026L)).map { it.id }
        val multiOther = generateTop5Round(count = 10, random = Random(9999L)).map { it.id }
        assertEquals(10, multi.distinct().size)
        assertNotEquals(multi, multiOther)
    }

    @Test
    fun top5ModeRegisteredOfflineAndOnlineAs2PlayerQuizDuel() {
        val offline = offlineGameModes.find { it.id == "top_5" }
        val online = onlineGameModes.find { it.id == "top_5" }
        assertNotNull("top_5 must exist offline", offline)
        assertNotNull("top_5 must exist online", online)
        assertEquals(2, online!!.maxPlayers)
        assertTrue(online.isQuizDuel)
    }
}
