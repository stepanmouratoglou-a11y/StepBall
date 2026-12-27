package com.stepan.stepball

import com.stepan.stepball.data.RoomCodeGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomCodeGeneratorTest {

    @Test
    fun generatedCodesMatchExpandedFormatAndAlphabet() {
        val pattern = Regex("^QB-[${RoomCodeGenerator.ALPHABET}]{6}$")
        val sample = (1..2000).map { RoomCodeGenerator.randomCandidate() }

        sample.forEach { code ->
            assertTrue("Unexpected code format: $code", pattern.matches(code))
        }
        // With 32^6 (>1B) possibilities, 2000 codes should be virtually 100% unique
        assertTrue(
            "Expected high uniqueness, got ${sample.toSet().size}/2000",
            sample.toSet().size >= 1995
        )
    }

    @Test
    fun normalizeHandlesExpandedDashlessAndLegacyCodes() {
        assertEquals("QB-7K4M9P", RoomCodeGenerator.normalize("7k4m9p"))
        assertEquals("QB-7K4M9P", RoomCodeGenerator.normalize("qb7k4m9p"))
        assertEquals("QB-7K4M9P", RoomCodeGenerator.normalize("  QB-7K4M9P "))
        assertEquals("QB-7K4M9P", RoomCodeGenerator.normalize("qb 7k4m9p"))
        assertEquals("QB-719", RoomCodeGenerator.normalize("719"))
        assertEquals("QB-719", RoomCodeGenerator.normalize("QB-719"))
        assertEquals("", RoomCodeGenerator.normalize("   "))
    }
}
