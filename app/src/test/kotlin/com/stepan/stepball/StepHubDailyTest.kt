package com.stepan.stepball

import com.stepan.stepball.data.StepCardRepository
import com.stepan.stepball.data.StepHubDailyRepository
import com.stepan.stepball.model.DailyObjectiveType
import com.stepan.stepball.model.MyClubState
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCardRarity
import com.stepan.stepball.model.StepCardStats
import com.stepan.stepball.model.StepHubDailyGenerator
import com.stepan.stepball.model.StepHubDailyState
import com.stepan.stepball.model.TikiTakaMarkStyle
import com.stepan.stepball.model.VaultOfferKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StepHubDailyTest {

    private fun sampleCatalog(): List<StepCard> = listOf(
        StepCard(1, "Kylian Mbappe", "Mbappe", "France", 26, "Real Madrid", "LaLiga", "FWD", 9, 91, StepCardRarity.STEP_LEGEND, StepCardStats(94, 84, 92, 38, 80, 91)),
        StepCard(2, "Jude Bellingham", "Bellingham", "England", 21, "Real Madrid", "LaLiga", "MID", 5, 89, StepCardRarity.ALL_STAR, StepCardStats(86, 87, 88, 78, 86, 90)),
        StepCard(3, "Vinicius Junior", "Vini Jr", "Brazil", 24, "Real Madrid", "LaLiga", "FWD", 7, 90, StepCardRarity.STEP_LEGEND, StepCardStats(91, 85, 93, 35, 74, 89)),
        StepCard(4, "Lamine Yamal", "Yamal", "Spain", 17, "Barcelona", "LaLiga", "FWD", 19, 86, StepCardRarity.ALL_STAR, StepCardStats(83, 88, 91, 36, 65, 87)),
        StepCard(5, "Pedri Gonzalez", "Pedri", "Spain", 22, "Barcelona", "LaLiga", "MID", 8, 86, StepCardRarity.ALL_STAR, StepCardStats(74, 89, 90, 70, 70, 84)),
        StepCard(6, "Bukayo Saka", "Saka", "England", 23, "Arsenal", "Premier League", "FWD", 7, 87, StepCardRarity.ALL_STAR, StepCardStats(85, 87, 88, 60, 75, 86)),
        StepCard(7, "Martin Odegaard", "Odegaard", "Norway", 26, "Arsenal", "Premier League", "MID", 8, 87, StepCardRarity.ALL_STAR, StepCardStats(80, 91, 89, 64, 70, 86)),
        StepCard(8, "William Saliba", "Saliba", "France", 24, "Arsenal", "Premier League", "DEF", 2, 87, StepCardRarity.ALL_STAR, StepCardStats(45, 65, 74, 90, 86, 85)),
        StepCard(9, "Erling Haaland", "Haaland", "Norway", 24, "Manchester City", "Premier League", "FWD", 9, 91, StepCardRarity.STEP_LEGEND, StepCardStats(95, 72, 81, 45, 92, 92)),
        StepCard(10, "Rodri Hernandez", "Rodri", "Spain", 28, "Manchester City", "Premier League", "MID", 16, 91, StepCardRarity.STEP_LEGEND, StepCardStats(78, 88, 87, 89, 88, 92)),
        StepCard(11, "Academy Prospect", "Prospect", "England", 19, "Arsenal", "Premier League", "MID", 42, 68, StepCardRarity.ACADEMY, StepCardStats(65, 66, 68, 60, 64, 65))
    )

    @Test
    fun dailySeededMysteryCardsAreDeterministicForSameDate() {
        val catalog = sampleCatalog()
        val runA = StepHubDailyGenerator.buildDailySeededMysteryCards("2026-12-30", catalog, count = 5)
        val runB = StepHubDailyGenerator.buildDailySeededMysteryCards("2026-12-30", catalog.reversed(), count = 5)
        assertEquals(5, runA.size)
        assertEquals(runA.map { it.id }, runB.map { it.id })
    }

    @Test
    fun dailyObjectivesAlwaysReturn3UniqueMissionsAndUnlockBonusPackAt3of3() {
        val date = "2026-12-30"
        val specs = StepHubDailyGenerator.generateDailyObjectives(date)
        assertEquals(3, specs.size)
        assertEquals(3, specs.map { it.type }.toSet().size)

        val progress = specs.associate { it.type.id to it.target }
        val state = StepHubDailyState(date = date, objectiveProgress = progress)
        assertEquals(3, state.completedObjectivesCount(date))
        assertTrue(state.canClaimDailyBonusPack(date))

        val claimed = state.copy(dailyBonusPackClaimed = true)
        assertFalse(claimed.canClaimDailyBonusPack(date))
    }

    @Test
    fun dailySbcConsumesLowestRarityDuplicatesWithoutDeletingUniqueCopy() {
        val catalog = sampleCatalog()
        // 1 unique copy of id=1, 3 copies of id=11 (2 dupes, Academy), 2 copies of id=6 (1 dupe, All-Star)
        val owned = mapOf(1 to 1, 11 to 3, 6 to 2)
        val afterTwo = StepCardRepository.consumeDuplicatesFromMap(owned, catalog, requiredDupes = 2)
        assertNotNull(afterTwo)
        // Academy dupes consumed first; unique copy of id=11 preserved, All-Star dupe untouched!
        assertEquals(1, afterTwo!![1])
        assertEquals(1, afterTwo[11])
        assertEquals(2, afterTwo[6])

        // Requesting more duplicates than available returns null safely
        val impossible = StepCardRepository.consumeDuplicatesFromMap(owned, catalog, requiredDupes = 4)
        assertNull(impossible)
    }

    @Test
    fun dailyRotatingVaultGeneratesThreeDistinctOffersWithUnownedCardPriority() {
        val catalog = sampleCatalog()
        val collection = StepCardCollectionState(ownedCardCounts = mapOf(1 to 1, 2 to 1, 3 to 1))
        val offers = StepHubDailyGenerator.generateDailyVaultOffers(
            dateStr = "2026-12-30",
            catalog = catalog,
            collectionState = collection,
            clubState = MyClubState(),
            unlockedTikiTakaMarks = setOf(TikiTakaMarkStyle.CLASSIC.id),
            purchasedSlotsToday = emptySet()
        )
        assertEquals(6, offers.size)
        assertEquals(VaultOfferKind.FEATURED_CARD, offers[0].kind)
        assertEquals(VaultOfferKind.FEATURED_CARD, offers[1].kind)
        assertEquals(VaultOfferKind.RARE_COSMETIC, offers[2].kind)
        assertEquals(VaultOfferKind.RARE_COSMETIC, offers[3].kind)
        assertEquals(VaultOfferKind.DISCOUNTED_PACK, offers[4].kind)
        assertEquals(VaultOfferKind.MYSTERY_CRATE, offers[5].kind)
        val featuredId = offers[0].featuredCard?.id
        assertNotNull(featuredId)
        assertFalse("Featured Vault card should prioritize an unowned player", featuredId in setOf(1, 2, 3))
        assertTrue("Vault pack should be discounted below original price", offers[4].saleCostCoins < offers[4].originalCostCoins)
    }

    @Test
    fun stepHubDailyFirestoreRoundTripAndMidnightResetPreservePermanentUnlocks() {
        val original = StepHubDailyState(
            date = "2026-12-29",
            objectiveProgress = mapOf(DailyObjectiveType.DRAFT_XI.id to 1, DailyObjectiveType.HIGHER_LOWER_STREAK.id to 6),
            claimedObjectiveIds = setOf(DailyObjectiveType.DRAFT_XI.id),
            dailyBonusPackClaimed = true,
            freeDailyPackClaimed = true,
            dailySbcCompleted = true,
            dailyMatchCompleted = true,
            dailyMatchScore = 215,
            dailyMatchCorrect = 4,
            dailyMatchPattern = "GGYRG",
            purchasedVaultSlots = setOf(0, 2),
            unlockedTikiTakaMarks = setOf(TikiTakaMarkStyle.CLASSIC.id, TikiTakaMarkStyle.GOLD_CROWN.id),
            equippedTikiTakaMark = TikiTakaMarkStyle.GOLD_CROWN.id
        )

        val restored = StepHubDailyRepository.fromFirestoreMap(StepHubDailyRepository.toFirestoreMap(original))
        assertEquals(original, restored)

        // Rolling over to next day clears daily tasks/pack/vault slots while keeping permanent unlocks!
        val nextDay = StepHubDailyRepository.reconcileDate(restored, todayDate = "2026-12-30")
        assertEquals("2026-12-30", nextDay.date)
        assertTrue(nextDay.objectiveProgress.isEmpty())
        assertFalse(nextDay.freeDailyPackClaimed)
        assertFalse(nextDay.dailySbcCompleted)
        assertFalse(nextDay.dailyMatchCompleted)
        assertTrue(nextDay.purchasedVaultSlots.isEmpty())
        assertTrue(TikiTakaMarkStyle.GOLD_CROWN.id in nextDay.unlockedTikiTakaMarks)
        assertEquals(TikiTakaMarkStyle.GOLD_CROWN.id, nextDay.equippedTikiTakaMark)
    }
}
