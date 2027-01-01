package com.stepan.stepball

import com.stepan.stepball.data.BallonGauntletQuestionBank
import com.stepan.stepball.ui.screens.GauntletUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class StepGauntletStateTest {

    @Test
    fun fullTenRoundGauntletIncludingBossRound3AcceptsAnswersAndMarksMistakes() {
        val ladder = BallonGauntletQuestionBank.generateLadder(Random(42L))
        assertEquals(10, ladder.size)
        assertTrue(ladder[2].isBoss) // Round 3 is Boss Round

        var state = GauntletUiState.newSession(sessionId = 1, ladder = ladder)

        // Round 1 (correct)
        state = state.selectAnswer(ladder[0].correctAnswer)
        assertEquals(true, state.roundResults[0])
        assertEquals(1, state.correctCount)
        assertEquals(0, state.wrongCount)
        assertEquals(2, state.lives)
        state = state.advanceAfterReveal()
        assertEquals(1, state.roundIdx)
        assertNull(state.selectedAnswer)

        // Round 2 (wrong -> loses 1 life, marked false in roundResults)
        val wrongR2 = ladder[1].options.first { it != ladder[1].correctAnswer }
        state = state.selectAnswer(wrongR2)
        assertEquals(false, state.roundResults[1])
        assertEquals(1, state.correctCount)
        assertEquals(1, state.wrongCount)
        assertEquals(1, state.lives)
        state = state.advanceAfterReveal()

        // Round 3 (Boss Round -> 10s timer, must accept selection cleanly!)
        assertEquals(2, state.roundIdx)
        assertEquals(10, state.timeLeft)
        assertNull(state.selectedAnswer)
        assertFalse(state.finished)

        state = state.selectAnswer(ladder[2].correctAnswer)
        assertEquals(true, state.roundResults[2])
        assertEquals(2, state.correctCount)
        state = state.advanceAfterReveal()
        assertEquals(3, state.roundIdx)

        // Complete remaining rounds 4..10 correctly
        for (i in 3 until 10) {
            assertNull(state.selectedAnswer)
            state = state.selectAnswer(ladder[i].correctAnswer)
            state = state.advanceAfterReveal()
        }

        assertTrue(state.finished)
        assertTrue(state.clearedAll)
        assertEquals(9, state.correctCount)
        assertEquals(1, state.wrongCount)
        assertEquals(false, state.roundResults[1])
    }
}
