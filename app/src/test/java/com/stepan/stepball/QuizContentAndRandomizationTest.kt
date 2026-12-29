package com.stepan.stepball

import com.stepan.stepball.data.generateCareerPathQuestions
import com.stepan.stepball.data.generateCareerPathRound
import com.stepan.stepball.data.generateLogoQuestions
import com.stepan.stepball.data.generateLogoRound
import com.stepan.stepball.data.generateMissingXiQuestions
import com.stepan.stepball.data.generateMissingXiRound
import com.stepan.stepball.data.generatePlayerQuestions
import com.stepan.stepball.data.generatePlayerRound
import com.stepan.stepball.data.generateShirtNumberQuestions
import com.stepan.stepball.data.generateShirtNumberRound
import com.stepan.stepball.data.generateStadiumQuestions
import com.stepan.stepball.data.generateStadiumRound
import com.stepan.stepball.data.generateTransferQuestions
import com.stepan.stepball.data.generateTransferRound
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class QuizContentAndRandomizationTest {

    @Test
    fun missingXiDatasetMatchesCountsAndValidatesEveryLineup() {
        val all = generateMissingXiQuestions(Random(7))

        // 38 original + 35 new = 73 total XIs
        assertTrue("Expected at least 73 Missing XI entries, got ${all.size}", all.size >= 73)
        assertEquals("All Missing XI IDs must be unique", all.size, all.map { it.id }.distinct().size)

        // Verify category counts include all newly requested XIs
        val uclFinals = all.count { it.competitionBadge.startsWith("UCL Final") }
        val uclSemis = all.count { it.competitionBadge.startsWith("UCL Semi-Final") }
        val euroSemis = all.count { it.competitionBadge.startsWith("Euro Semi-Final") }
        val euroQuarters = all.count { it.competitionBadge.startsWith("Euro Quarter-Final") }
        val copaFinals = all.count { it.competitionBadge.startsWith("Copa América Final") }
        val copaSemis = all.count { it.competitionBadge.startsWith("Copa América SF") }

        assertTrue("UCL Finals >= 23, got $uclFinals", uclFinals >= 23)
        assertTrue("UCL Semi-Finals >= 12, got $uclSemis", uclSemis >= 12)
        assertTrue("Euro Semi-Finals >= 12, got $euroSemis", euroSemis >= 12)
        assertTrue("Euro Quarter-Finals >= 2, got $euroQuarters", euroQuarters >= 2)
        assertTrue("Copa América Finals >= 8, got $copaFinals", copaFinals >= 8)
        assertTrue("Copa América Semi-Finals >= 4, got $copaSemis", copaSemis >= 4)

        all.forEach { q ->
            val players = q.rows.flatten()
            assertEquals("XI ${q.id} must have 11 starters", 11, players.size)
            assertEquals("XI ${q.id} must have exactly 1 missing player", 1, players.count { it.isMissing })
            assertEquals("XI ${q.id} must have 4 options", 4, q.options.size)
            assertEquals("XI ${q.id} options must be distinct", 4, q.options.map { it.lowercase() }.distinct().size)
            assertTrue("XI ${q.id} options must include missing player", q.missingPlayerName in q.options)
            val otherStarters = players.filterNot { it.isMissing }.map { it.shortName.lowercase() }.toSet()
            val wrongOptions = q.options.filter { !it.equals(q.missingPlayerName, ignoreCase = true) }
            assertTrue(
                "XI ${q.id} wrong options must not include visible starters",
                wrongOptions.none { it.lowercase() in otherStarters }
            )
        }

        // Verify wrong options are randomized across runs (not always the same 3)
        val firstPass = generateMissingXiQuestions(Random(11)).associateBy { it.id }
        val secondPass = generateMissingXiQuestions(Random(22)).associateBy { it.id }
        val changedWrongOptionSets = firstPass.keys.count { id ->
            firstPass.getValue(id).options.toSet() != secondPass.getValue(id).options.toSet()
        }
        assertTrue("Expected Missing XI wrong options to vary randomly across runs", changedWrongOptionSets > 30)

        // Verify rounds pick random questions in random order
        val roundA = generateMissingXiRound(10, Random(101)).map { it.id }
        val roundB = generateMissingXiRound(10, Random(202)).map { it.id }
        assertEquals(10, roundA.distinct().size)
        assertNotEquals(roundA, roundB)
    }

    @Test
    fun transferFeeDatasetHas190UniqueCasesWithRandomizedOptions() {
        val all = generateTransferQuestions(Random(13))
        assertEquals(190, all.size)
        assertEquals(190, all.map { it.id }.distinct().size)

        all.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
            assertTrue(q.correctRange in q.options)
        }

        val r1 = generateTransferRound(10, Random(1)).map { it.id }
        val r2 = generateTransferRound(10, Random(2)).map { it.id }
        assertEquals(10, r1.distinct().size)
        assertNotEquals(r1, r2)
    }

    @Test
    fun shirtNumberDatasetHas80UniqueCasesWithRandomizedWrongNumbers() {
        val all = generateShirtNumberQuestions(Random(17))
        assertEquals(80, all.size)
        assertEquals(80, all.map { it.id }.distinct().size)

        all.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.distinct().size)
            assertTrue(q.correctNumber in q.options)
        }

        val passA = generateShirtNumberQuestions(Random(101)).associateBy { it.id }
        val passB = generateShirtNumberQuestions(Random(202)).associateBy { it.id }
        val changedOptionSets = passA.keys.count { id ->
            passA.getValue(id).options.toSet() != passB.getValue(id).options.toSet()
        }
        assertTrue("Expected Shirt Number wrong options to vary randomly", changedOptionSets > 40)

        val r1 = generateShirtNumberRound(10, Random(5)).map { it.id }
        val r2 = generateShirtNumberRound(10, Random(6)).map { it.id }
        assertEquals(10, r1.distinct().size)
        assertNotEquals(r1, r2)
    }

    @Test
    fun careerPathDatasetHas102UniqueCasesWithRandomizedOptions() {
        val all = generateCareerPathQuestions(Random(23))
        assertTrue("Expected at least 102 Career Path entries, got ${all.size}", all.size >= 102)
        assertEquals(all.size, all.map { it.id }.distinct().size)

        all.forEach { q ->
            assertTrue("Career ${q.id} needs >= 2 stops", q.stops.size >= 2)
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.map { it.lowercase() }.distinct().size)
            assertTrue(q.correctPlayer in q.options)
        }

        val r1 = generateCareerPathRound(10, Random(31)).map { it.id }
        val r2 = generateCareerPathRound(10, Random(32)).map { it.id }
        assertEquals(10, r1.distinct().size)
        assertNotEquals(r1, r2)
    }

    @Test
    fun guessThePlayerDatasetHas78UniqueCasesWithNoStatCollisions() {
        val all = generatePlayerQuestions(Random(29))
        assertTrue("Expected at least 78 Player entries, got ${all.size}", all.size >= 78)
        assertEquals(all.size, all.map { it.id }.distinct().size)

        all.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.map { it.lowercase() }.distinct().size)
            assertTrue(q.correctPlayer in q.options)
        }

        val r1 = generatePlayerRound(10, Random(41))
        val r2 = generatePlayerRound(10, Random(42))
        assertEquals(10, r1.size)
        assertEquals(10, r1.map { Triple(it.nationality.lowercase(), it.position.lowercase(), it.league.lowercase()) }.distinct().size)
        assertNotEquals(r1.map { it.id }, r2.map { it.id })
    }

    @Test
    fun logoAndStadiumModesGenerateRandomizedRoundsAndOptions() {
        val logoAll = generateLogoQuestions(Random(51))
        logoAll.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.map { it.lowercase() }.distinct().size)
            assertTrue(q.correctClub in q.options)
        }
        val logoR1 = generateLogoRound(10, Random(51)).map { it.id }
        val logoR2 = generateLogoRound(10, Random(52)).map { it.id }
        assertNotEquals(logoR1, logoR2)

        val stadiumAll = generateStadiumQuestions(Random(61))
        stadiumAll.forEach { q ->
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.map { it.lowercase() }.distinct().size)
            assertTrue(q.correctStadium in q.options)
        }
        val stadR1 = generateStadiumRound(10, Random(61)).map { it.id }
        val stadR2 = generateStadiumRound(10, Random(62)).map { it.id }
        assertEquals(10, stadR1.distinct().size)
        assertNotEquals(stadR1, stadR2)
    }
}
