package com.stepan.stepball

import com.stepan.stepball.data.BallonGauntletQuestionBank
import com.stepan.stepball.data.StepCrownsRepository
import com.stepan.stepball.data.StepHubTrophyRepository
import com.stepan.stepball.data.VarRefereeScenarioBank
import com.stepan.stepball.data.playerQuestions
import com.stepan.stepball.model.DailyObjectivesCatalog
import com.stepan.stepball.model.EarnedTrophyRecord
import com.stepan.stepball.model.MyClubState
import com.stepan.stepball.model.StepCard
import com.stepan.stepball.model.StepCardCollectionState
import com.stepan.stepball.model.StepCardRarity
import com.stepan.stepball.model.StepCardStats
import com.stepan.stepball.model.StepCrownLeaderboardEntry
import com.stepan.stepball.model.StepCrownsState
import com.stepan.stepball.model.StepHubDailyGenerator
import com.stepan.stepball.model.StepHubTrophyRules
import com.stepan.stepball.model.StepHubTrophyState
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.TrophyMetalTier
import com.stepan.stepball.model.TrophyNotificationPayload
import com.stepan.stepball.model.VaultOfferKind
import com.stepan.stepball.ui.screens.StepCareerAuctionEngine
import com.stepan.stepball.ui.screens.StepVarRefereeEngine
import com.stepan.stepball.ui.screens.TouchlineAction
import com.stepan.stepball.ui.screens.TouchlineDifficulty
import com.stepan.stepball.ui.screens.TouchlineManagerEngine
import com.stepan.stepball.ui.screens.TouchlineMentality
import com.stepan.stepball.ui.screens.VarCallType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import kotlin.random.Random

class StepHubTrophiesAndGamesTest {

    @Test
    fun annualBallonDorAwardedOnJan1OnlyToAllTimeLeader() {
        val board = listOf(
            StepCrownLeaderboardEntry("u1", "Alex", "alex", "AL", crowns = 400, allTimeCrowns = 9_200, legendaryLocked = false),
            StepCrownLeaderboardEntry("u2", "Chris", "chris", "CH", crowns = 900, allTimeCrowns = 8_500, legendaryLocked = false)
        )
        // Jan 1, 2027 -> awards 2026 Ballon d'Or to #1 allTimeCrowns (u1), NOT monthly leader (u2)!
        assertEquals(
            2026,
            StepHubTrophyRules.eligibleBallonDorYear(
                now = LocalDate.of(2027, 1, 1),
                lastClaimedYear = 0,
                allTimeLeaderboard = board,
                currentUid = "u1"
            )
        )
        assertNull(
            StepHubTrophyRules.eligibleBallonDorYear(
                now = LocalDate.of(2027, 1, 1),
                lastClaimedYear = 0,
                allTimeLeaderboard = board,
                currentUid = "u2"
            )
        )
        // Cannot claim 2026 twice
        assertNull(
            StepHubTrophyRules.eligibleBallonDorYear(
                now = LocalDate.of(2027, 1, 2),
                lastClaimedYear = 2026,
                allTimeLeaderboard = board,
                currentUid = "u1"
            )
        )
        // Not eligible in December
        assertNull(
            StepHubTrophyRules.eligibleBallonDorYear(
                now = LocalDate.of(2026, 12, 31),
                lastClaimedYear = 0,
                allTimeLeaderboard = board,
                currentUid = "u1"
            )
        )
    }

    @Test
    fun allTimeCrownsPersistAcrossMonthlySeasonResets() {
        val decState = StepCrownsState(crowns = 3_000, allTimeCrowns = 5_200, seasonId = "2026-12", seasonPeakCrowns = 3_000)
        val (afterWin, _) = StepCrownsRepository.applyMatchResult(
            state = decState,
            baseRewardCrowns = 60,
            wrongAnswersCount = 0,
            wonMatch = true,
            todayDate = "2026-12-31",
            currentSeason = "2026-12"
        )
        assertTrue(afterWin.allTimeCrowns > 5_200)

        val janState = StepCrownsRepository.reconcileSeason(afterWin, currentSeason = "2027-01")
        assertEquals(afterWin.allTimeCrowns, janState.allTimeCrowns)
        assertTrue(janState.crowns < janState.allTimeCrowns)
    }

    @Test
    fun trophyCabinetAndLatestAwardRoundTripFirestore() {
        val award = TrophyNotificationPayload(
            eventId = "evt_1",
            trophyId = StepHubTrophyType.CONTINENTAL_TREBLE.id,
            trophyTitle = "Continental Treble",
            tierLabel = "Silver",
            winnerName = "Stepan",
            awardedAtMs = 1_700_000_000L
        )
        val state = StepHubTrophyState(
            earned = mapOf(
                StepHubTrophyType.CONTINENTAL_TREBLE.id to EarnedTrophyRecord(StepHubTrophyType.CONTINENTAL_TREBLE.id, count = 3, lastWonAtMs = 1_700_000_000L),
                StepHubTrophyType.BALLON_DOR.id to EarnedTrophyRecord(StepHubTrophyType.BALLON_DOR.id, count = 1, lastWonAtMs = 1_700_000_000L, yearsWon = listOf(2026))
            ),
            pinnedTrophyIds = listOf(StepHubTrophyType.BALLON_DOR.id),
            lastClaimedBallonDorYear = 2026,
            latestAward = award
        )
        val restored = StepHubTrophyRepository.fromFirestoreMap(
            StepHubTrophyRepository.toFirestoreMap(state),
            StepHubTrophyRepository.latestAwardToMap(award)
        )
        assertEquals(3, restored.earned[StepHubTrophyType.CONTINENTAL_TREBLE.id]?.count)
        assertEquals(TrophyMetalTier.SILVER, restored.earned[StepHubTrophyType.CONTINENTAL_TREBLE.id]?.metalTier)
        assertEquals(listOf(2026), restored.earned[StepHubTrophyType.BALLON_DOR.id]?.yearsWon)
        assertEquals(TrophyMetalTier.PRESTIGE_GOLD, restored.earned[StepHubTrophyType.BALLON_DOR.id]?.metalTier)
        assertEquals(2026, restored.lastClaimedBallonDorYear)
        assertEquals("evt_1", restored.latestAward?.eventId)
    }

    @Test
    fun ballonGauntletAndCareerAuctionGenerateValidRounds() {
        assertTrue(BallonGauntletQuestionBank.totalCount >= 55)
        val ladder = BallonGauntletQuestionBank.generateLadder(Random(7))
        assertEquals(10, ladder.size)
        assertEquals(10, ladder.map { it.id }.toSet().size)
        assertTrue(ladder[2].isBoss && ladder[5].isBoss && ladder[8].isBoss && ladder[9].isBoss)
        ladder.forEach { q ->
            assertEquals(4, q.options.size)
            assertTrue(q.correctAnswer in q.options)
        }

        val samplePool = listOf("GK", "DEF", "MID", "FWD").flatMapIndexed { idx, pos ->
            (1..3).map { n ->
                StepCard(
                    id = idx * 10 + n,
                    name = "Player $pos $n",
                    shortName = "P$pos$n",
                    nationality = "Spain",
                    age = 25,
                    club = "Club",
                    league = "La Liga",
                    position = pos,
                    ovr = 78 + n * 3,
                    rarity = StepCardRarity.ALL_STAR,
                    stats = StepCardStats(80, 82, 84, 75, 78, 81)
                )
            }
        }
        val lots = StepCareerAuctionEngine.generateLots(samplePool, emptyMap(), Random(99))
        assertEquals(10, lots.size)
        lots.forEach { lot ->
            assertTrue(lot.openingPriceM >= 5)
            assertTrue(lot.aiMaxBidM >= lot.openingPriceM)
            assertTrue(lot.instantBuyM >= lot.aiMaxBidM)
            assertTrue(lot.ovrRangeMin <= lot.card.ovr && lot.card.ovr <= lot.ovrRangeMax)
        }
    }

    @Test
    fun varRefereeEngineGeneratesAccurateOffsideAndPenaltyCalls() {
        val shift = StepVarRefereeEngine.generateShift(10, Random(42))
        assertEquals(10, shift.size)
        assertTrue(shift.any { it.callType == VarCallType.OFFSIDE_CHECK })
        assertTrue(shift.any { it.callType == VarCallType.PENALTY_CHECK })

        shift.filter { it.callType == VarCallType.OFFSIDE_CHECK }.forEach { s ->
            // Attacking upward toward y = 0.08 -> offside means attackerFreeze.y < defenderFreeze.y
            if (s.isInfraction) {
                assertTrue("Expected offside attacker ahead of defender", s.attackerFreeze.y < s.defenderFreeze.y)
            } else {
                assertTrue("Expected onside attacker behind defender", s.attackerFreeze.y > s.defenderFreeze.y)
            }
            assertTrue(s.marginCm in 9..160)
        }

        val (xpWin, coinsWin, crownsWin) = StepVarRefereeEngine.calculateRewards(correctCalls = 9, avgReactionMs = 1_100L)
        val (xpLow, coinsLow, crownsLow) = StepVarRefereeEngine.calculateRewards(correctCalls = 4, avgReactionMs = 2_400L)
        assertTrue(xpWin > xpLow)
        assertTrue(coinsWin > coinsLow)
        assertTrue(crownsWin in 55..75)
        assertEquals(25, crownsLow)
    }

    @Test
    fun touchlineManagerEngineSimulatesTacticsStaminaAndFullMatch() {
        val rival = TouchlineManagerEngine.pickRandomRival(random = Random(5))
        var state = TouchlineManagerEngine.initialSnapshot("StepBall FC", rival)

        // Gegenpress should drain stamina; Low Block should recover stamina
        state = state.copy(mentality = TouchlineMentality.GEGENPRESS, stamina = 80f)
        state = TouchlineManagerEngine.stepMinute(state, TouchlineDifficulty.CONTENDER, "StepBall FC", rival, Random(10))
        assertTrue("Gegenpress drains stamina", state.stamina < 80f)

        val drainedStamina = state.stamina
        state = state.copy(mentality = TouchlineMentality.LOW_BLOCK)
        state = TouchlineManagerEngine.stepMinute(state, TouchlineDifficulty.CONTENDER, "StepBall FC", rival, Random(11))
        assertTrue("Low Block recovers stamina", state.stamina > drainedStamina)

        // Super-Sub boosts stamina and consumes 1 sub
        val beforeSub = state.copy(stamina = 50f)
        val afterSub = TouchlineManagerEngine.triggerAction(
            beforeSub, TouchlineAction.SUPER_SUB, TouchlineDifficulty.CONTENDER, "StepBall FC", rival, Random(12)
        )
        assertEquals(1, afterSub.subsRemaining)
        assertTrue(afterSub.stamina >= 84f)
        assertTrue((afterSub.cooldowns[TouchlineAction.SUPER_SUB] ?: 0) > 0)

        // Simulate full 90 minutes cleanly
        var sim = TouchlineManagerEngine.initialSnapshot("StepBall FC", rival)
        val rng = Random(2026)
        repeat(TouchlineManagerEngine.MATCH_MINUTES) {
            sim = TouchlineManagerEngine.stepMinute(sim, TouchlineDifficulty.DERBY, "StepBall FC", rival, rng)
        }
        assertEquals(90, sim.minute)
        assertTrue(sim.stamina in 12f..100f)

        // New trophies round-trip cleanly through Firestore map
        val trophyState = StepHubTrophyState(
            earned = mapOf(
                StepHubTrophyType.GOLDEN_WHISTLE.id to EarnedTrophyRecord(StepHubTrophyType.GOLDEN_WHISTLE.id, count = 2, lastWonAtMs = 1_700_000_000L),
                StepHubTrophyType.MANAGER_OF_THE_YEAR.id to EarnedTrophyRecord(StepHubTrophyType.MANAGER_OF_THE_YEAR.id, count = 1, lastWonAtMs = 1_700_000_000L)
            )
        )
        val restored = StepHubTrophyRepository.fromFirestoreMap(StepHubTrophyRepository.toFirestoreMap(trophyState), null)
        assertEquals(2, restored.earned[StepHubTrophyType.GOLDEN_WHISTLE.id]?.count)
        assertEquals(1, restored.earned[StepHubTrophyType.MANAGER_OF_THE_YEAR.id]?.count)
    }

    @Test
    fun legacyCupTrophiesMergeIntoUnifiedPinnableCabinetFormat() {
        val legacy = listOf(
            Triple("cup_s1", "CHAMPIONS CUP", 1_700_000_000L),
            Triple("cup_s2", "EUROPA CUP", 1_700_100_000L),
            Triple("club_arena_90k", "ARCHITECT'S CROWN", 1_700_200_000L)
        )
        val merged = StepHubTrophyRules.mergeLegacyCupTrophies(
            base = StepHubTrophyState(),
            legacyCupIdsAndSeasons = legacy
        )
        assertEquals(2, merged.earned[StepHubTrophyType.CHAMPIONS_CUP.id]?.count)
        assertEquals(TrophyMetalTier.SILVER, merged.earned[StepHubTrophyType.CHAMPIONS_CUP.id]?.metalTier)
        assertEquals(1, merged.earned[StepHubTrophyType.ARCHITECTS_CROWN.id]?.count)
        assertEquals(TrophyMetalTier.BRONZE, merged.earned[StepHubTrophyType.ARCHITECTS_CROWN.id]?.metalTier)

        // Pinning a migrated legacy trophy brings it to the front of orderedEarned!
        val withPin = merged.copy(pinnedTrophyIds = listOf(StepHubTrophyType.ARCHITECTS_CROWN.id))
        assertEquals(StepHubTrophyType.ARCHITECTS_CROWN.id, withPin.orderedEarned.first().typeId)

        // Firestore round-trip preserves migrated legacy trophies and pins
        val restored = StepHubTrophyRepository.fromFirestoreMap(
            StepHubTrophyRepository.toFirestoreMap(withPin),
            null
        )
        assertEquals(2, restored.earned[StepHubTrophyType.CHAMPIONS_CUP.id]?.count)
        assertEquals(1, restored.earned[StepHubTrophyType.ARCHITECTS_CROWN.id]?.count)
        assertEquals(listOf(StepHubTrophyType.ARCHITECTS_CROWN.id), restored.pinnedTrophyIds)
    }

    @Test
    fun expandedBanksStepDorRenameObjectivesAndEnhancedVault() {
        // 1. Copyright-safe Step d'Or branding
        assertEquals("Step d'Or", StepHubTrophyType.BALLON_DOR.title)
        assertEquals("Step d'Or Gauntlet", StepHubTrophyType.LEGENDS_GAUNTLET.sourceLabel)

        // 2. 12-month Step d'Or winner uses yearly crowns gathered across the 12 months of awardYear
        val board = listOf(
            StepCrownLeaderboardEntry(
                uid = "u_yearly_champ", displayName = "Alex", username = "alex", initials = "AL",
                crowns = 300, allTimeCrowns = 6_000, annualCrowns = 400, annualCrownsYear = 2027,
                previousYearCrowns = 5_800, previousYear = 2026, legendaryLocked = false
            ),
            StepCrownLeaderboardEntry(
                uid = "u_older_alltime", displayName = "Chris", username = "chris", initials = "CH",
                crowns = 900, allTimeCrowns = 12_000, annualCrowns = 900, annualCrownsYear = 2027,
                previousYearCrowns = 3_100, previousYear = 2026, legendaryLocked = false
            )
        )
        assertEquals(
            2026,
            StepHubTrophyRules.eligibleBallonDorYear(
                now = LocalDate.of(2027, 1, 1),
                lastClaimedYear = 0,
                allTimeLeaderboard = board,
                currentUid = "u_yearly_champ"
            )
        )
        assertNull(
            StepHubTrophyRules.eligibleBallonDorYear(
                now = LocalDate.of(2027, 1, 1),
                lastClaimedYear = 0,
                allTimeLeaderboard = board,
                currentUid = "u_older_alltime"
            )
        )

        // 3. Expanded content pools: VAR (165+), Gauntlet (240+), Guess the Player (400+), Objectives (320+)
        assertTrue("VAR blueprints >= 165", VarRefereeScenarioBank.totalCount >= 165)
        assertTrue("Step d'Or Gauntlet >= 240", BallonGauntletQuestionBank.totalCount >= 240)
        assertTrue("Guess the Player >= 400", playerQuestions.size >= 400)
        assertTrue("Daily Objectives >= 320", DailyObjectivesCatalog.totalCount >= 320)

        val todaysObjectives = StepHubDailyGenerator.generateDailyObjectives("2026-12-31")
        assertEquals(3, todaysObjectives.size)
        assertEquals(3, todaysObjectives.map { it.type }.toSet().size)

        // 4. Enhanced Daily Rotating Vault generates 6 offers including Mystery Crate
        val sampleCatalog = (1..8).map { i ->
            StepCard(
                id = i, name = "Star $i", shortName = "S$i", nationality = "Spain", age = 24,
                club = "Club $i", league = "La Liga", position = "FWD", ovr = 80 + i,
                rarity = StepCardRarity.ALL_STAR, stats = StepCardStats(82, 81, 84, 60, 78, 83)
            )
        }
        val offers = StepHubDailyGenerator.generateDailyVaultOffers(
            dateStr = "2026-12-31",
            catalog = sampleCatalog,
            collectionState = StepCardCollectionState(),
            clubState = MyClubState(),
            unlockedTikiTakaMarks = setOf("classic"),
            purchasedSlotsToday = emptySet(),
            refreshCount = 0
        )
        assertEquals(6, offers.size)
        assertTrue(offers.any { it.kind == VaultOfferKind.MYSTERY_CRATE })
    }
}
