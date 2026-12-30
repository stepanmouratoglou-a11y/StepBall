package com.stepan.stepball

import com.stepan.stepball.data.StepCardRepository
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCardRarity
import com.stepan.stepball.model.StepCardStats
import com.stepan.stepball.model.StepCardUtility
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StepCardUtilityTest {

    private val catalog = listOf(
        StepCard(104, "Bruno Fernandes", "B. Fernandes", "Portugal", 30, "Manchester United", "Premier League", "MID", 8, 88, StepCardRarity.STEP_LEGEND, StepCardStats(84, 92, 87, 68, 82, 89)),
        StepCard(882, "Bukayo Saka", "B. Saka", "England", 23, "Arsenal", "Premier League", "FWD", 7, 87, StepCardRarity.ALL_STAR, StepCardStats(85, 87, 88, 60, 75, 86)),
        StepCard(3190, "William Saliba", "W. Saliba", "France", 24, "Arsenal", "Premier League", "DEF", 2, 86, StepCardRarity.CAPTAIN, StepCardStats(45, 65, 74, 90, 86, 85)),
        StepCard(4012, "Academy Keeper", "A. Keeper", "England", 19, "Arsenal", "Premier League", "GK", 31, 69, StepCardRarity.ACADEMY, StepCardStats(30, 50, 55, 70, 68, 66))
    )

    @Test
    fun captainPerkBoostsTikiTakaAndPositionSpecialtyXp() {
        val legendMid = catalog[0] // STEP_LEGEND MID -> +10% on tiki_taka & step_mystery
        val (boostedTt, bonusTt) = StepCardUtility.applyCaptainXpBonus(legendMid, "tiki_taka", 100)
        assertEquals(110, boostedTt)
        assertEquals(10, bonusTt)

        val (boostedMystery, bonusMystery) = StepCardUtility.applyCaptainXpBonus(legendMid, "step_mystery", 100)
        assertEquals(110, boostedMystery)
        assertEquals(10, bonusMystery)

        // Unrelated mode stays unmodified
        val (unboostedLogo, bonusLogo) = StepCardUtility.applyCaptainXpBonus(legendMid, "logo", 100)
        assertEquals(100, unboostedLogo)
        assertEquals(0, bonusLogo)

        // Academy GK -> +5% on tiki_taka & missing_xi
        val academyGk = catalog[3]
        val (boostedXi, bonusXi) = StepCardUtility.applyCaptainXpBonus(academyGk, "missing_xi", 100)
        assertEquals(105, boostedXi)
        assertEquals(5, bonusXi)
    }

    @Test
    fun scoutedKeysMatchFullNamesDiacriticsAndAbbreviatedInitialNames() {
        val keys = StepCardUtility.buildScoutedNameKeys(listOf(104, 882), catalog)
        assertTrue(StepCardUtility.isPlayerScouted("Bruno Fernandes", keys))
        assertTrue(StepCardUtility.isPlayerScouted("B. Fernandes", keys))
        assertTrue(StepCardUtility.isPlayerScouted("Bukayo Saka", keys))
        assertFalse(StepCardUtility.isPlayerScouted("William Saliba", keys))
    }

    @Test
    fun showcaseResolvesManualPinsFirstAndAutoFillsRarestUpToThree() {
        val unlocked = listOf(104, 882, 3190, 4012)
        // Pin only Academy Keeper -> auto-fills remaining 2 slots with StepLegend + All-Star
        val showcase = StepCardUtility.resolveShowcaseCards(unlocked, pinnedIds = listOf(4012), catalog = catalog)
        assertEquals(listOf(4012, 104, 882), showcase.map { it.id })
    }

    @Test
    fun firestorePayloadStaysTinyUsingUnlockedIdsArrayAndRoundTripsCleanly() {
        val state = StepCardCollectionState(
            ownedCardCounts = mapOf(104 to 1, 882 to 3, 3190 to 1),
            packsOpened = 4,
            captainCardId = 104,
            pinnedCardIds = listOf(104, 882, 3190)
        )
        val firestoreMap = StepCardRepository.toFirestoreMap(state, nowMs = 123456L)

        // Stores tiny integer ID array rather than full player objects
        assertEquals(listOf(104, 882, 3190), firestoreMap[StepCardRepository.FIELD_UNLOCKED_CARDS])
        assertEquals(104, firestoreMap[StepCardRepository.FIELD_CAPTAIN_CARD_ID])
        assertEquals(listOf(104, 882, 3190), firestoreMap[StepCardRepository.FIELD_PINNED_CARDS])
        // Only cards with 2+ copies appear in sparse duplicateCounts
        @Suppress("UNCHECKED_CAST")
        val dupes = firestoreMap["duplicateCounts"] as Map<String, Int>
        assertEquals(mapOf("882" to 3), dupes)

        val restored = StepCardRepository.fromFirestoreMap(firestoreMap)
        assertEquals(state, restored)
    }
}
