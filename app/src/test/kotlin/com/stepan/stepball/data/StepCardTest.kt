package com.stepan.stepball.data

import com.stepan.stepball.model.DraftFormation
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCardRarity
import com.stepan.stepball.model.StepCardStats
import com.stepan.stepball.model.StepPackTier
import com.stepan.stepball.ui.screens.DRAFT_MATCH_DURATION_SECONDS
import com.stepan.stepball.ui.screens.DraftMatchEngine
import com.stepan.stepball.ui.screens.DraftTactic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StepCardTest {

    private fun sampleCatalog(): List<StepCard> = listOf(
        StepCard(1, "Player Legend", "P. Legend", "France", 26, "Club A", "Premier League", "FWD", 10, 91, StepCardRarity.STEP_LEGEND, StepCardStats(92, 86, 90, 48, 82, 91)),
        StepCard(2, "Player Star", "P. Star", "France", 25, "Club A", "Premier League", "MID", 8, 85, StepCardRarity.ALL_STAR, StepCardStats(78, 88, 85, 74, 80, 84)),
        StepCard(3, "Player Captain", "P. Captain", "England", 28, "Club A", "Premier League", "DEF", 4, 80, StepCardRarity.CAPTAIN, StepCardStats(55, 72, 70, 84, 82, 79)),
        StepCard(4, "Player First", "P. First", "Spain", 23, "Club B", "La Liga", "MID", 6, 75, StepCardRarity.FIRST_TEAM, StepCardStats(68, 76, 75, 70, 74, 73)),
        StepCard(5, "Player Academy", "P. Academy", "Brazil", 19, "Club C", "Serie A", "GK", 1, 68, StepCardRarity.ACADEMY, StepCardStats(45, 62, 60, 71, 69, 67))
    )

    @Test
    fun packRollsReturnDistinctCardsAndRespectLegendGuarantee() {
        val catalog = sampleCatalog()
        val pulls = StepCardRepository.rollPack(StepPackTier.LEGEND, catalog, Random(42L))
        assertEquals(3, pulls.size)
        assertEquals(3, pulls.map { it.id }.distinct().size)
        assertTrue(
            "VIP Legend Pack must include at least one ALL_STAR or STEP_LEGEND card",
            pulls.any { it.rarity == StepCardRarity.ALL_STAR || it.rarity == StepCardRarity.STEP_LEGEND }
        )
    }

    @Test
    fun draftChemistryRewardsSharedClubNationAndLeagueLinks() {
        val catalog = sampleCatalog()
        val lowChem = listOf(catalog[2], catalog[3], catalog[4]) // Different clubs, nations, leagues
        val highChem = listOf(catalog[0], catalog[1], catalog[2]) // Same club + league + shared France nation
        val lowScore = StepCardRepository.computeDraftChemistry(lowChem)
        val highScore = StepCardRepository.computeDraftChemistry(highChem)
        assertTrue("Expected shared club/nation/league ($highScore) > unrelated ($lowScore)", highScore > lowScore)
        assertTrue(highScore in 0..100)
    }

    @Test
    fun formationsAlwaysProduceElevenSlotsWithOneKeeper() {
        DraftFormation.entries.forEach { form ->
            val slots = form.slotPositions
            assertEquals(11, slots.size)
            assertEquals(1, slots.count { it == "GK" })
            assertEquals("GK", slots.last())
        }
    }

    @Test
    fun firestoreRoundTripPreservesCollectionAndMiniGameRecords() {
        val original = StepCardCollectionState(
            ownedCardCounts = mapOf(1 to 2, 2 to 1, 5 to 3),
            packsOpened = 9,
            clashWins = 4,
            clashPlayed = 6,
            higherLowerBestStreak = 12,
            draftBestScore = 178,
            draftWins = 3,
            mysteryBestScore = 215
        )
        assertEquals(3, original.uniqueOwnedCount)
        assertEquals(3, original.totalDuplicateCount)

        val map = StepCardRepository.toFirestoreMap(original, nowMs = 1_760_000_000_000L)
        assertEquals(3, map["uniqueOwnedCount"])
        val restored = StepCardRepository.fromFirestoreMap(map)
        assertEquals(original, restored)
    }

    @Test
    fun draftMatchEngineLasts60SecondsAndGeneratesDiverseRandomEvents() {
        assertEquals(60, DRAFT_MATCH_DURATION_SECONDS)
        val catalog = sampleCatalog() + (6..25).map { idx ->
            StepCard(
                id = idx, name = "Player $idx", shortName = "P. $idx",
                nationality = if (idx % 2 == 0) "France" else "Spain", age = 24,
                club = "Club ${idx % 4}", league = "Premier League",
                position = listOf("GK", "DEF", "MID", "FWD")[idx % 4],
                shirtNumber = idx, ovr = 72 + (idx % 16), rarity = StepCardRarity.CAPTAIN,
                stats = StepCardStats(74, 75, 76, 73, 74, 75)
            )
        }
        val mySquad = catalog.take(11)
        val (_, rivalSquad) = DraftMatchEngine.buildRivalSquad(catalog, mySquad.map { it.id }.toSet(), Random(7L))
        val rivalPower = DraftMatchEngine.computeRivalPower(rivalSquad, Random(7L))
        assertTrue("Rival power should be competitive (>=130), got $rivalPower", rivalPower >= 130)

        // Simulate two 60-second matches with different seeds and confirm randomized, non-identical commentary
        val run1 = (1..60).mapNotNull { sec ->
            DraftMatchEngine.simulateStep(
                minute = (sec * 90) / 60, eventId = sec, mySquad = mySquad, rivalSquad = rivalSquad,
                myDraftScore = 155, rivalPower = rivalPower, tactic = DraftTactic.BALANCED,
                teamTalkActive = false, random = Random(101L + sec)
            ).event?.text
        }
        val run2 = (1..60).mapNotNull { sec ->
            DraftMatchEngine.simulateStep(
                minute = (sec * 90) / 60, eventId = sec, mySquad = mySquad, rivalSquad = rivalSquad,
                myDraftScore = 155, rivalPower = rivalPower, tactic = DraftTactic.ATTACKING,
                teamTalkActive = false, random = Random(999L + sec)
            ).event?.text
        }
        assertTrue("Expected multiple random match events in 60s, got ${run1.size}", run1.size >= 5)
        assertTrue("Expected different random event sequences across matches", run1 != run2)
    }
}
