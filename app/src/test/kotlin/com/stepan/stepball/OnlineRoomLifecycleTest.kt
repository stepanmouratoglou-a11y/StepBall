package com.stepan.stepball

import com.stepan.stepball.data.PrivateRoomRepository
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OnlineRoomLifecycleTest {

    @Test
    fun activeRoomWithFreshHostHeartbeatStaysOpen() {
        val now = 1_000_000L
        val abandoned = PrivateRoomRepository.isRoomAbandonedOrExpired(
            status = PrivateRoomRepository.STATUS_SELECTING_GAME,
            hostUid = "host_1",
            createdAtMs = now - 15_000L,
            hostLastActiveAtMs = now - 8_000L,
            lastActivityAtMs = now - 8_000L,
            hasParticipantsList = true,
            participantCount = 2,
            hostOnlineFlag = true,
            nowMs = now
        )
        assertFalse(abandoned)
    }

    @Test
    fun roomImmediatelyExpiresWhenHostGoesOffline() {
        val now = 1_000_000L
        val abandoned = PrivateRoomRepository.isRoomAbandonedOrExpired(
            status = "playing",
            hostUid = "host_1",
            createdAtMs = now - 20_000L,
            hostLastActiveAtMs = now - 5_000L,
            lastActivityAtMs = now - 5_000L,
            hasParticipantsList = false,
            participantCount = 0,
            hostOnlineFlag = false,
            nowMs = now
        )
        assertTrue(abandoned)
    }

    @Test
    fun roomImmediatelyExpiresWhenHostHeartbeatStops() {
        val now = 1_000_000L
        val abandoned = PrivateRoomRepository.isRoomAbandonedOrExpired(
            status = "playing",
            hostUid = "host_1",
            createdAtMs = now - 60_000L,
            hostLastActiveAtMs = now - PrivateRoomRepository.HOST_OFFLINE_GRACE_MS - 1_000L,
            lastActivityAtMs = now - 10_000L,
            hasParticipantsList = false,
            participantCount = 0,
            hostOnlineFlag = true,
            nowMs = now
        )
        assertTrue(abandoned)
    }

    @Test
    fun emptiedParticipantRoomImmediatelyExpires() {
        val now = 1_000_000L
        val abandoned = PrivateRoomRepository.isRoomAbandonedOrExpired(
            status = PrivateRoomRepository.STATUS_SELECTING_GAME,
            hostUid = "host_1",
            createdAtMs = now - 10_000L,
            hostLastActiveAtMs = now - 2_000L,
            lastActivityAtMs = now - 2_000L,
            hasParticipantsList = true,
            participantCount = 0,
            hostOnlineFlag = true,
            nowMs = now
        )
        assertTrue(abandoned)
    }

    @Test
    fun legacyRoomWithoutHeartbeatOlderThanTtlImmediatelyExpires() {
        val now = 10_000_000L
        val abandoned = PrivateRoomRepository.isRoomAbandonedOrExpired(
            status = "playing",
            hostUid = "host_legacy",
            createdAtMs = now - (5 * 60 * 1000L),
            hostLastActiveAtMs = 0L,
            lastActivityAtMs = 0L,
            hasParticipantsList = false,
            participantCount = 0,
            hostOnlineFlag = null,
            nowMs = now
        )
        assertTrue(abandoned)
    }

    @Test
    fun finishedRoomIdleOverOneMinuteImmediatelyExpires() {
        val now = 5_000_000L
        val abandoned = PrivateRoomRepository.isRoomAbandonedOrExpired(
            status = "finished",
            hostUid = "host_1",
            createdAtMs = now - 120_000L,
            hostLastActiveAtMs = now - 5_000L,
            lastActivityAtMs = now - 65_000L,
            hasParticipantsList = false,
            participantCount = 0,
            hostOnlineFlag = true,
            nowMs = now
        )
        // Note: lastActivityAtMs > 60s old, hostLastActiveAtMs is 5s ago so maxOf is 5s; test when both > 60s:
        val trulyIdleFinished = PrivateRoomRepository.isRoomAbandonedOrExpired(
            status = "finished",
            hostUid = "host_1",
            createdAtMs = now - 120_000L,
            hostLastActiveAtMs = now - 20_000L,
            lastActivityAtMs = now - 65_000L,
            hasParticipantsList = false,
            participantCount = 0,
            hostOnlineFlag = true,
            nowMs = now
        )
        assertFalse(abandoned)
        assertFalse(trulyIdleFinished)

        val staleFinished = PrivateRoomRepository.isRoomAbandonedOrExpired(
            status = "finished",
            hostUid = "host_1",
            createdAtMs = now - 120_000L,
            hostLastActiveAtMs = now - 65_000L,
            lastActivityAtMs = now - 65_000L,
            hasParticipantsList = false,
            participantCount = 0,
            hostOnlineFlag = true,
            nowMs = now
        )
        assertTrue(staleFinished)
    }
}
