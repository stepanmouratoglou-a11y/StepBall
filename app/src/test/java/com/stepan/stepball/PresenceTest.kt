package com.stepan.stepball

import com.stepan.stepball.data.PresenceRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PresenceTest {

    @Test
    fun onlineStatusRespectsFlagAndHeartbeatStaleness() {
        val now = 1_750_000_000_000L

        assertTrue(
            PresenceRepository.isCurrentlyOnline(
                isOnlineFlag = true,
                lastActiveAtMs = now - 30_000L,
                nowMs = now
            )
        )
        assertFalse(
            PresenceRepository.isCurrentlyOnline(
                isOnlineFlag = false,
                lastActiveAtMs = now - 5_000L,
                nowMs = now
            )
        )
        // Stale heartbeat (4 minutes old) must fall back to offline even if flag stayed true
        assertFalse(
            PresenceRepository.isCurrentlyOnline(
                isOnlineFlag = true,
                lastActiveAtMs = now - 240_000L,
                nowMs = now
            )
        )
        assertFalse(
            PresenceRepository.isCurrentlyOnline(
                isOnlineFlag = true,
                lastActiveAtMs = 0L,
                nowMs = now
            )
        )
    }

    @Test
    fun presenceLabelsFormatClearly() {
        val now = 1_750_000_000_000L

        assertEquals("Online", PresenceRepository.formatPresenceLabel(true, now - 10_000L, now))
        assertEquals("Active 12m ago", PresenceRepository.formatPresenceLabel(false, now - 12 * 60_000L, now))
        assertEquals("Active 3h ago", PresenceRepository.formatPresenceLabel(false, now - 3 * 3600_000L, now))
        assertEquals("Active 2d ago", PresenceRepository.formatPresenceLabel(false, now - 2 * 24 * 3600_000L, now))
        assertEquals("Offline", PresenceRepository.formatPresenceLabel(false, 0L, now))
    }
}
