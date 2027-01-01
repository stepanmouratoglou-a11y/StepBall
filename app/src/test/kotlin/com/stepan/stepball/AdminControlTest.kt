package com.stepan.stepball

import com.stepan.stepball.model.AdminBroadcastNotification
import com.stepan.stepball.model.AdminControlRules
import com.stepan.stepball.model.AdminCustomPopup
import com.stepan.stepball.model.AdminLiveConfig
import com.stepan.stepball.model.RoadmapStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AdminControlTest {

    @Test
    fun `live config multiplies XP, coins, and doubles StepCrowns safely`() {
        val cfg = AdminLiveConfig(
            xpMultiplier = 2.0,
            coinsMultiplier = 1.5,
            doubleCrownsEvent = true
        )
        assertEquals(200, cfg.applyXpMultiplier(100))
        assertEquals(150, cfg.applyCoinsMultiplier(100))
        assertEquals(100, cfg.applyCrownsEvent(50))
        assertTrue(cfg.hasAnyActiveBoost)

        val defaultCfg = AdminLiveConfig()
        assertEquals(100, defaultCfg.applyXpMultiplier(100))
        assertEquals(100, defaultCfg.applyCoinsMultiplier(100))
        assertEquals(50, defaultCfg.applyCrownsEvent(50))
    }

    @Test
    fun `nextUnseenPopup selects newest active undismissed popup`() {
        val popups = listOf(
            AdminCustomPopup(id = "p1", title = "Old Active", active = true, createdAtMs = 100L),
            AdminCustomPopup(id = "p2", title = "Newest Paused", active = false, createdAtMs = 300L),
            AdminCustomPopup(id = "p3", title = "Newest Active", active = true, createdAtMs = 200L)
        )
        assertEquals("p3", AdminControlRules.nextUnseenPopup(popups, emptySet())?.id)
        assertEquals("p1", AdminControlRules.nextUnseenPopup(popups, setOf("p3"))?.id)
        assertNull(AdminControlRules.nextUnseenPopup(popups, setOf("p3", "p1")))
    }

    @Test
    fun `pendingBroadcasts filters out stale and already-notified items`() {
        val now = 100L * 60L * 60L * 1000L
        val list = listOf(
            AdminBroadcastNotification(id = "b1", title = "Fresh", body = "Hi", createdAtMs = now - 5_000L),
            AdminBroadcastNotification(id = "b2", title = "Already Seen", body = "Hi", createdAtMs = now - 10_000L),
            AdminBroadcastNotification(id = "b3", title = "Too Old", body = "Hi", createdAtMs = now - AdminControlRules.BROADCAST_MAX_AGE_MS - 1_000L)
        )
        val pending = AdminControlRules.pendingBroadcasts(list, notifiedIds = setOf("b2"), nowMs = now)
        assertEquals(listOf("b1"), pending.map { it.id })
    }

    @Test
    fun `roadmap status cycles through all four states cleanly`() {
        assertEquals(RoadmapStatus.IN_PROGRESS, RoadmapStatus.PLANNED.next())
        assertEquals(RoadmapStatus.TESTING, RoadmapStatus.IN_PROGRESS.next())
        assertEquals(RoadmapStatus.SHIPPED, RoadmapStatus.TESTING.next())
        assertEquals(RoadmapStatus.PLANNED, RoadmapStatus.SHIPPED.next())
    }
}
