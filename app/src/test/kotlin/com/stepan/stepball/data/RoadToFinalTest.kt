package com.stepan.stepball.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class RoadToFinalTest {

    @Test
    fun themePacksAreRichUniqueAndWellFormed() {
        assertTrue("Expected at least 300 distinct themes, got ${roadToFinalThemePacks.size}", roadToFinalThemePacks.size >= 300)
        assertEquals(55, roadToFinalThemePacks.count { it.id.startsWith("gs_mix_") })
        assertEquals(55, roadToFinalThemePacks.count { it.id.startsWith("r16_mix_") })
        assertEquals(55, roadToFinalThemePacks.count { it.id.startsWith("qf_mix_") })
        assertEquals(55, roadToFinalThemePacks.count { it.id.startsWith("sf_mix_") })
        assertEquals(60, roadToFinalThemePacks.count { it.id.startsWith("fin_mix_") })
        assertEquals(
            "All theme IDs must be unique",
            roadToFinalThemePacks.size,
            roadToFinalThemePacks.map { it.id }.distinct().size
        )

        val totalQuestions = roadToFinalThemePacks.sumOf { it.questionCount }
        assertTrue("Expected at least 160 themed questions, got $totalQuestions", totalQuestions >= 160)

        roadToFinalThemePacks.forEach { pack ->
            assertTrue("${pack.id} should have at least 6 questions", pack.questionCount >= 6)
            val round = pack.buildRound(count = 6, random = Random(42L))
            assertEquals(6, round.size)
            assertEquals(6, round.map { it.id }.distinct().size)
            round.forEach { q ->
                assertEquals("${q.id} must have 4 options", 4, q.options.size)
                assertEquals("${q.id} options must be distinct", 4, q.options.distinct().size)
                assertTrue("${q.id} options must contain correct answer", q.correctAnswer in q.options)
                assertTrue("${q.id} factNote must not be blank", q.factNote.isNotBlank())
            }
        }
    }

    @Test
    fun bracketDrawProducesFiveDistinctThemesRandomly() {
        val draws = (1..15).map { seed ->
            val ids = generateRoadBracketThemeIds(Random(seed.toLong() * 997L))
            assertEquals(5, ids.size)
            assertEquals(5, ids.distinct().size)
            ids.forEach { id -> assertTrue(findRoadThemePack(id) != null) }
            ids
        }
        assertTrue("Expected randomized brackets across seeds", draws.distinct().size >= 5)
    }

    @Test
    fun trophyGatingUnlocksStagesStrictlyInOrder() {
        val base = RoadToFinalState(
            seasonNumber = 1,
            stageThemeIds = generateRoadBracketThemeIds(Random(7L)),
            stageBestTrophies = emptyMap()
        )

        assertTrue(base.isStageUnlocked(0))
        assertFalse(base.isStageUnlocked(1))
        assertFalse(base.isStageUnlocked(2))
        assertEquals(0, base.currentStageIndex)
        assertFalse(base.isTournamentWon)

        // Insufficient trophies in Group Stage (20 < 30) keeps Round of 16 locked
        val failedGroup = base.copy(stageBestTrophies = mapOf(0 to 20))
        assertFalse(failedGroup.isStageCompleted(0))
        assertFalse(failedGroup.isStageUnlocked(1))

        // Reaching 30 trophies in Group Stage unlocks Round of 16
        val passedGroup = base.copy(stageBestTrophies = mapOf(0 to 30))
        assertTrue(passedGroup.isStageCompleted(0))
        assertTrue(passedGroup.isStageUnlocked(1))
        assertFalse(passedGroup.isStageUnlocked(2))
        assertEquals(1, passedGroup.currentStageIndex)

        // Clearing all 5 stages wins the Champions Cup
        val champion = base.copy(
            stageBestTrophies = mapOf(0 to 40, 1 to 50, 2 to 40, 3 to 50, 4 to 60)
        )
        assertEquals(5, champion.completedStageCount)
        assertTrue(champion.isTournamentWon)
        assertEquals(100, champion.progressPercent)
    }

    @Test
    fun tournamentAllowsAtMostTwoKnockoutRetriesWhileGroupStageIsFree() {
        val fresh = RoadToFinalState(
            seasonNumber = 1,
            seasonStartedAtMs = 1_000_000L,
            stageThemeIds = generateRoadBracketThemeIds(Random(11L))
        )
        assertEquals(2, fresh.retriesRemaining)
        assertTrue(fresh.canPlayStage(0))
        assertFalse(fresh.isRetryForStage(0))
        assertFalse(fresh.isEliminated)

        // Stage 1 (Group Stage) replays are forgiving / free (do NOT consume a knockout retry)
        val afterFirstGroupFail = fresh.copy(attemptedStages = setOf(0), retriesUsed = 0)
        assertFalse(afterFirstGroupFail.isRetryForStage(0))
        assertTrue(afterFirstGroupFail.canPlayStage(0))
        assertFalse(afterFirstGroupFail.isEliminated)

        // Knockout Stage 1 (Round of 16) uses the 2-retry tournament cap
        val r16State = fresh.copy(
            stageBestTrophies = mapOf(0 to 30),
            attemptedStages = setOf(0, 1),
            retriesUsed = 0
        )
        assertTrue(r16State.isRetryForStage(1))
        assertTrue(r16State.canPlayStage(1))

        val outOfRetriesOnR16 = r16State.copy(retriesUsed = 2)
        assertEquals(0, outOfRetriesOnR16.retriesRemaining)
        assertFalse(outOfRetriesOnR16.canRetry)
        assertFalse(outOfRetriesOnR16.canPlayStage(1))
        assertTrue(outOfRetriesOnR16.isEliminated)

        // Weekly 7-day refresh triggers cleanly after 7 full days
        assertFalse(fresh.isWeeklyRefreshDue(nowMs = 1_000_000L + 6L * 24L * 3600L * 1000L))
        assertTrue(fresh.isWeeklyRefreshDue(nowMs = 1_000_000L + RoadToFinalRepository.WEEKLY_REFRESH_MS))
    }

    @Test
    fun firestoreRoundTripPreservesRoadProgressAndCupTrophies() {
        val themeIds = generateRoadBracketThemeIds(Random(123L))
        val cup = CupTrophy(
            id = "cup_s2_999",
            seasonNumber = 2,
            cupName = "EUROPA CUP",
            finalVenue = "San Siro",
            earnedAtMs = 1_750_000_000_000L
        )
        val original = RoadToFinalState(
            seasonNumber = 3,
            cupName = "WORLD CUP CLASSICS",
            seasonStartedAtMs = 1_760_000_000_000L,
            stageThemeIds = themeIds,
            stageBestTrophies = mapOf(0 to 50, 1 to 40, 2 to 20, 3 to 0, 4 to 0),
            attemptedStages = setOf(0, 1, 2),
            retriesUsed = 1,
            freeRefreshAvailable = false,
            winRefreshAvailable = true,
            cupGrandPrizeClaimed = false,
            unlockedCupTrophies = listOf(cup)
        )

        assertEquals(1, original.refreshesAvailable)
        assertTrue(original.canManualRefresh)
        val bothCharges = original.copy(freeRefreshAvailable = true, winRefreshAvailable = true)
        assertEquals(2, bothCharges.refreshesAvailable)
        val noCharges = original.copy(freeRefreshAvailable = false, winRefreshAvailable = false)
        assertEquals(0, noCharges.refreshesAvailable)
        assertFalse(noCharges.canManualRefresh)

        val map = RoadToFinalRepository.toFirestoreMap(original, nowMs = 1_760_000_123_000L)
        assertEquals(2, map["completedStageCount"])
        assertEquals(40, map["progressPercent"])
        assertEquals(1, map["unlockedCupCount"])

        val restored = RoadToFinalRepository.fromFirestoreMap(map)
        assertEquals(original, restored)
    }
}
