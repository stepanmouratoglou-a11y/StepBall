package com.stepan.stepball.model

import com.stepan.stepball.data.ClubBuilderRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClubBuilderTest {

    @Test
    fun stadiumTiersProgressFromSundayLeagueTo90kArena() {
        assertEquals(5, StadiumTier.entries.size)
        assertEquals(150, StadiumTier.SUNDAY_LEAGUE.capacity)
        assertEquals(0, StadiumTier.SUNDAY_LEAGUE.upgradeCostCoins)
        assertEquals(StadiumTier.WOODEN_STANDS, StadiumTier.SUNDAY_LEAGUE.nextTier)

        assertEquals(90_000, StadiumTier.ICONIC_ARENA.capacity)
        assertNull(StadiumTier.ICONIC_ARENA.nextTier)

        // Each tier strictly increases capacity and matchday income
        val tiers = StadiumTier.entries
        for (i in 0 until tiers.lastIndex) {
            assertTrue(tiers[i + 1].capacity > tiers[i].capacity)
            assertTrue(tiers[i + 1].matchdayIncomeCoins > tiers[i].matchdayIncomeCoins)
            assertTrue(tiers[i + 1].upgradeCostCoins > tiers[i].upgradeCostCoins)
        }
    }

    @Test
    fun defaultClubStartsWithSundayLeaguePitchAndGenericCrest() {
        val state = MyClubState()
        assertEquals(StadiumTier.SUNDAY_LEAGUE, state.stadiumTier)
        assertEquals(CrestShape.CLASSIC_SHIELD, state.crestShape)
        assertEquals(CrestPattern.SOLID, state.crestPattern)
        assertEquals(CrestEmblem.BALL, state.crestEmblem)
        assertEquals(ClubColorPalette.GENERIC_SLATE, state.palette)
        assertEquals(ClubKitPattern.PLAIN, state.kitPattern)
        assertTrue(state.canClaimMatchdayIncome(nowMs = 1_000L))
    }

    @Test
    fun prestigeIncreasesWithUpgradesAndIncomeCooldownApplies() {
        val starter = MyClubState()
        val upgraded = starter.copy(
            stadiumLevel = StadiumTier.ICONIC_ARENA.level,
            unlockedShapes = setOf("classic", "hexagon", "circle"),
            unlockedKits = setOf("plain", "stripes", "vip_gold"),
            lastIncomeClaimMs = 10_000L
        )
        assertTrue(upgraded.prestigeRating > starter.prestigeRating)
        assertFalse(upgraded.canClaimMatchdayIncome(nowMs = 10_000L + 60_000L))
        assertTrue(upgraded.canClaimMatchdayIncome(nowMs = 10_000L + MyClubState.MATCHDAY_INCOME_COOLDOWN_MS))
    }

    @Test
    fun firestoreRoundTripPreservesStadiumCrestKitsAndUnlocks() {
        val original = MyClubState(
            clubName = "Athens Legends FC",
            clubTag = "ALF",
            stadiumName = "Olympia Arena",
            stadiumLevel = StadiumTier.EUROPEAN_BOWL.level,
            crestShapeId = CrestShape.HEXAGON.id,
            crestPatternId = CrestPattern.VERTICAL_STRIPES.id,
            crestEmblemId = CrestEmblem.CROWN.id,
            paletteId = ClubColorPalette.MIDNIGHT_GOLD.id,
            kitPatternId = ClubKitPattern.VIP_GOLD_TRIM.id,
            kitNumber = 7,
            unlockedShapes = setOf(CrestShape.CLASSIC_SHIELD.id, CrestShape.HEXAGON.id),
            unlockedPatterns = setOf(CrestPattern.SOLID.id, CrestPattern.VERTICAL_STRIPES.id),
            unlockedEmblems = setOf(CrestEmblem.BALL.id, CrestEmblem.CROWN.id),
            unlockedPalettes = setOf(ClubColorPalette.GENERIC_SLATE.id, ClubColorPalette.MIDNIGHT_GOLD.id),
            unlockedKits = setOf(ClubKitPattern.PLAIN.id, ClubKitPattern.VIP_GOLD_TRIM.id),
            lastIncomeClaimMs = 1_760_123_456_000L
        )

        val map = ClubBuilderRepository.toFirestoreMap(original, nowMs = 1_760_123_999_000L)
        assertEquals(StadiumTier.EUROPEAN_BOWL.capacity, map["stadiumCapacity"])
        assertEquals(StadiumTier.EUROPEAN_BOWL.title, map["stadiumTierName"])
        assertEquals(original.prestigeRating, map["clubPrestige"])

        val restored = ClubBuilderRepository.fromFirestoreMap(map)
        assertEquals(original, restored)
    }
}
