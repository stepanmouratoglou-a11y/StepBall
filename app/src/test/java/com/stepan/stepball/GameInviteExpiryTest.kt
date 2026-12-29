package com.stepan.stepball

import com.stepan.stepball.data.TikiTakaOnlineRepository
import com.stepan.stepball.model.GameInvite
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameInviteExpiryTest {

    @Test
    fun inviteTtlIsExactlyThreeMinutes() {
        assertEquals(180_000L, GameInvite.INVITE_TTL_MS)
    }

    @Test
    fun inviteExpiresAtExactThreeMinuteBoundary() {
        val createdAt = 1_750_000_000_000L
        val invite = GameInvite(
            id = "inv-1",
            fromUid = "u1",
            fromName = "Alice",
            toUid = "u2",
            roomCode = "QB-7K4M9P",
            modeId = "tiki_taka",
            modeTitle = "Tiki Taka",
            createdAtMs = createdAt,
            expiresAtMs = createdAt + GameInvite.INVITE_TTL_MS
        )

        assertFalse(invite.isExpired(createdAt))
        assertFalse(invite.isExpired(createdAt + 179_999L))
        assertTrue(invite.isExpired(createdAt + 180_000L))
        assertTrue(invite.isExpired(createdAt + 240_000L))

        assertEquals(180_000L, invite.remainingMillis(createdAt))
        assertEquals(45_000L, invite.remainingMillis(createdAt + 135_000L))
        assertEquals(0L, invite.remainingMillis(createdAt + 180_000L))
        assertEquals(0L, invite.remainingMillis(createdAt + 500_000L))
    }

    @Test
    fun remainingLabelFormatsMinutesAndSecondsCleanly() {
        val createdAt = 1_750_000_000_000L
        val invite = GameInvite(
            id = "inv-2",
            fromUid = "u1",
            fromName = "Alice",
            toUid = "u2",
            roomCode = "QB-7K4M9P",
            modeId = "tiki_taka",
            modeTitle = "Tiki Taka",
            createdAtMs = createdAt,
            expiresAtMs = createdAt + GameInvite.INVITE_TTL_MS
        )

        assertEquals("3:00 left", invite.remainingLabel(createdAt))
        assertEquals("2:45 left", invite.remainingLabel(createdAt + 15_000L))
        assertEquals("0:05 left", invite.remainingLabel(createdAt + 175_000L))
        assertEquals("0:00 left", invite.remainingLabel(createdAt + 180_000L))
    }

    @Test
    fun deduplicateActiveInvitesDropsExpiredAndCollapsesSameSenderRoom() {
        val now = 1_750_000_200_000L

        val expired = GameInvite(
            id = "expired-1",
            fromUid = "u1",
            fromName = "Alice",
            toUid = "u2",
            roomCode = "QB-AAAA11",
            modeId = "tiki_taka",
            modeTitle = "Tiki Taka",
            createdAtMs = now - 200_000L,
            expiresAtMs = now - 20_000L
        )
        val olderDuplicate = GameInvite(
            id = "dup-old",
            fromUid = "u1",
            fromName = "Alice",
            toUid = "u2",
            roomCode = "qb-7k4m9p",
            modeId = "tiki_taka",
            modeTitle = "Tiki Taka",
            createdAtMs = now - 60_000L,
            expiresAtMs = now + 120_000L
        )
        val newerDuplicate = GameInvite(
            id = "dup-new",
            fromUid = "u1",
            fromName = "Alice",
            toUid = "u2",
            roomCode = "QB-7K4M9P",
            modeId = "tiki_taka",
            modeTitle = "Tiki Taka",
            createdAtMs = now - 10_000L,
            expiresAtMs = now + 170_000L
        )
        val otherFriendSameRoom = GameInvite(
            id = "other-sender",
            fromUid = "u3",
            fromName = "Bob",
            toUid = "u2",
            roomCode = "QB-7K4M9P",
            modeId = "tiki_taka",
            modeTitle = "Tiki Taka",
            createdAtMs = now - 20_000L,
            expiresAtMs = now + 160_000L
        )

        val result = TikiTakaOnlineRepository.deduplicateActiveInvites(
            invites = listOf(expired, olderDuplicate, newerDuplicate, otherFriendSameRoom),
            nowMs = now
        )

        assertEquals(2, result.size)
        assertEquals("dup-new", result[0].id)
        assertEquals("other-sender", result[1].id)
    }
}
