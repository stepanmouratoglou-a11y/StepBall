package com.stepan.stepball

import com.stepan.stepball.model.StepDorCongratulation
import com.stepan.stepball.model.StepDorGalaRules
import com.stepan.stepball.model.StepDorUserFeedRow
import com.stepan.stepball.model.StepDorWinnerRecord
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class StepDorGalaTest {

    @Test
    fun `isJan1GalaDay is true strictly on January 1st`() {
        assertTrue(StepDorGalaRules.isJan1GalaDay(LocalDate.of(2027, 1, 1)))
        assertFalse(StepDorGalaRules.isJan1GalaDay(LocalDate.of(2026, 12, 31)))
        assertFalse(StepDorGalaRules.isJan1GalaDay(LocalDate.of(2027, 1, 2)))
        assertFalse(StepDorGalaRules.isJan1GalaDay(LocalDate.of(2027, 6, 15)))
    }

    @Test
    fun `on January 1st all users resolve the previous year Step d'Or champion even before the winner logs in`() {
        val users = listOf(
            StepDorUserFeedRow(
                uid = "u_champ",
                displayName = "Stepan",
                username = "stepan10",
                initials = "ST",
                crowns = 4_200,
                allTimeCrowns = 9_100,
                annualCrowns = 9_100,
                annualCrownsYear = 2026,
                level = 24,
                accuracyPercent = 88,
                gamesPlayed = 140,
                bestStreak = 14,
                totalTrophiesWon = 7,
                divisionTitle = "Legendary",
                clubName = "Athenian FC",
                stadiumName = "Step Arena"
            ),
            StepDorUserFeedRow(
                uid = "u_other",
                displayName = "Alex",
                username = "alex9",
                initials = "AL",
                crowns = 2_100,
                allTimeCrowns = 5_000,
                annualCrowns = 5_000,
                annualCrownsYear = 2026,
                level = 15,
                accuracyPercent = 76,
                gamesPlayed = 80
            )
        )

        // Another user (Alex) enters the app on server-verified Jan 1, 2027 before Stepan has opened the app
        val snapshot = StepDorGalaRules.resolveGalaSnapshot(
            verifiedServerDate = LocalDate.of(2027, 1, 1),
            users = users,
            currentUid = "u_other"
        )

        assertNotNull(snapshot.activeJan1Winner)
        assertEquals(2026, snapshot.activeJan1Winner!!.year)
        assertEquals("u_champ", snapshot.activeJan1Winner!!.uid)
        assertEquals("Stepan", snapshot.activeJan1Winner!!.displayName)
        assertEquals(9_100, snapshot.activeJan1Winner!!.yearlyCrowns)
        assertEquals("Athenian FC", snapshot.activeJan1Winner!!.clubName)
        assertFalse(snapshot.activeJan1Winner!!.isCurrentUser)
        // Also appears in the Hall of Fame list at the bottom of the leaderboard
        assertEquals(1, snapshot.previousWinners.size)
        assertEquals(2026, snapshot.previousWinners.first().year)
    }

    @Test
    fun `non-Jan-1 days do not trigger activeJan1Winner popup but still list all previous winners newest-first`() {
        val users = listOf(
            StepDorUserFeedRow(
                uid = "u_2025",
                displayName = "Chris",
                username = "chris7",
                initials = "CH",
                cabinetBallonDorYears = listOf(2025),
                allTimeCrowns = 7_800,
                totalTrophiesWon = 5
            ),
            StepDorUserFeedRow(
                uid = "u_2026",
                displayName = "Stepan",
                username = "stepan10",
                initials = "ST",
                officialStepDorWins = mapOf(
                    2026 to StepDorWinnerRecord(
                        year = 2026,
                        uid = "u_2026",
                        displayName = "Stepan",
                        yearlyCrowns = 12_400,
                        totalTrophiesWon = 9,
                        clubName = "Royal Step FC"
                    )
                ),
                sentCongratsByYear = emptyMap()
            ),
            StepDorUserFeedRow(
                uid = "u_fan",
                displayName = "Nikos",
                username = "nikos",
                initials = "NI",
                sentCongratsByYear = mapOf(
                    2026 to StepDorCongratulation(
                        fromUid = "u_fan",
                        winnerUid = "u_2026",
                        year = 2026,
                        fromName = "Nikos",
                        fromInitials = "NI",
                        emoji = "🐐",
                        message = "Absolute G.O.A.T.!",
                        sentAtMs = 1_700_000_000L
                    ),
                    // Congratulation with mismatched winnerUid must be ignored
                    2025 to StepDorCongratulation(
                        fromUid = "u_fan",
                        winnerUid = "wrong_uid",
                        year = 2025,
                        fromName = "Nikos",
                        fromInitials = "NI",
                        emoji = "👏",
                        message = "Wrong winner",
                        sentAtMs = 1_600_000_000L
                    )
                )
            )
        )

        val snapshot = StepDorGalaRules.resolveGalaSnapshot(
            verifiedServerDate = LocalDate.of(2027, 2, 10),
            users = users,
            currentUid = "u_fan"
        )

        assertNull(snapshot.activeJan1Winner)
        assertEquals(listOf(2026, 2025), snapshot.previousWinners.map { it.year })
        assertEquals("Stepan", snapshot.previousWinners[0].displayName)
        assertEquals("Chris", snapshot.previousWinners[1].displayName)
        assertEquals(1, snapshot.congratulationsByYear[2026]?.size)
        assertEquals("🐐", snapshot.congratulationsByYear[2026]?.first()?.emoji)
        assertTrue(snapshot.congratulationsByYear[2025].isNullOrEmpty())
    }

    @Test
    fun `null verifiedServerDate never triggers Jan 1 popup even if users have crowns`() {
        val users = listOf(
            StepDorUserFeedRow(
                uid = "u_champ",
                displayName = "Stepan",
                username = "stepan10",
                initials = "ST",
                crowns = 5_000,
                allTimeCrowns = 9_000,
                annualCrowns = 9_000,
                annualCrownsYear = 2026
            )
        )
        val snapshot = StepDorGalaRules.resolveGalaSnapshot(
            verifiedServerDate = null,
            users = users,
            currentUid = "u_champ"
        )
        assertNull(snapshot.activeJan1Winner)
    }
}
