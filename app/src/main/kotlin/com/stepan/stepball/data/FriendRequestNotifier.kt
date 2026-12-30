package com.stepan.stepball.data

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.stepan.stepball.MainActivity
import com.stepan.stepball.R
import com.stepan.stepball.model.FriendRequest
import com.stepan.stepball.model.GameInvite

class FriendRequestNotifier(private val context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    init {
        ensureNotificationChannel()
    }

    private fun ensureNotificationChannel() {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Friend Requests",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications when another player sends you a friend request"
            enableVibration(true)
            enableLights(true)
        }
        val gameChannel = NotificationChannel(
            GAME_INVITE_CHANNEL_ID,
            "Game Invites",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications when a friend invites you to an online match"
            enableVibration(true)
            enableLights(true)
        }
        manager.createNotificationChannel(channel)
        manager.createNotificationChannel(gameChannel)
    }

    fun hasNotificationPermission(): Boolean {
        val runtimeGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        return runtimeGranted && NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    fun notifyForNewRequests(uid: String, requests: List<FriendRequest>) {
        if (requests.isEmpty() || !hasNotificationPermission()) return

        val key = "$KEY_NOTIFIED_PREFIX$uid"
        val notifiedIds = prefs.getStringSet(key, emptySet())?.toMutableSet() ?: mutableSetOf()
        var updated = false

        requests.forEach { request ->
            if (request.id !in notifiedIds) {
                postNotification(request)
                notifiedIds.add(request.id)
                updated = true
            }
        }

        if (updated) {
            prefs.edit().putStringSet(key, notifiedIds).apply()
        }
    }

    private fun postNotification(request: FriendRequest) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ensureNotificationChannel()

        val openFriendsIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_FRIENDS)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            request.id.hashCode(),
            openFriendsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val cleanHandle = request.username.trim().removePrefix("@")
        val bodyText = if (cleanHandle.isNotBlank()) {
            "${request.displayName} (@$cleanHandle) sent you a friend request!"
        } else {
            "${request.displayName} sent you a friend request!"
        }

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_account)
            .setContentTitle("New friend request")
            .setContentText(bodyText)
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(request.id.hashCode(), notification)
        }
    }

    /**
     * Posts a heads-up notification for each new, non-expired room invite, deduplicated by
     * both invite ID and `(fromUid, roomCode)`, with OS-level auto-timeout matching the 3-minute TTL.
     */
    fun notifyForNewGameInvites(
        uid: String,
        invites: List<GameInvite>,
        activeRoomCode: String? = null
    ) {
        val now = System.currentTimeMillis()
        val activeNotifKey = "$KEY_ACTIVE_GAME_NOTIF_IDS_PREFIX$uid"
        val previousActiveIds = prefs.getStringSet(activeNotifKey, emptySet()).orEmpty()
        val normalizedActiveRoom = activeRoomCode?.let { RoomCodeGenerator.normalize(it) }

        val validInvites = invites.filterNot { invite ->
            val expired = invite.isExpired(now)
            if (expired) {
                cancelGameInviteNotification(invite)
            }
            expired
        }
        val currentActiveIds = validInvites
            .filter { invite ->
                val code = RoomCodeGenerator.normalize(invite.roomCode)
                normalizedActiveRoom == null || normalizedActiveRoom != code
            }
            .map { notificationIdForInvite(it).toString() }
            .toSet()

        // Pull back / dismiss any previously posted invite notification that was retracted,
        // expired, declined, or whose room was destroyed by the host.
        previousActiveIds.forEach { oldIdStr ->
            if (oldIdStr !in currentActiveIds) {
                oldIdStr.toIntOrNull()?.let { oldId ->
                    runCatching {
                        NotificationManagerCompat.from(context).cancel(oldId)
                    }
                }
            }
        }
        prefs.edit().putStringSet(activeNotifKey, currentActiveIds).apply()

        if (validInvites.isEmpty() || !hasNotificationPermission()) return

        val idKey = "$KEY_GAME_INVITES_PREFIX$uid"
        val roomPairKey = "$KEY_GAME_INVITE_PAIRS_PREFIX$uid"
        val notifiedIds = prefs.getStringSet(idKey, emptySet())?.toMutableSet() ?: mutableSetOf()
        val notifiedPairs = prefs.getStringSet(roomPairKey, emptySet())?.toMutableSet() ?: mutableSetOf()
        var updated = false

        validInvites.forEach { invite ->
            val normalizedCode = RoomCodeGenerator.normalize(invite.roomCode)
            if (normalizedActiveRoom != null && normalizedActiveRoom == normalizedCode) {
                return@forEach
            }
            // Strictly 1 notification per roomCode
            if (invite.id !in notifiedIds && normalizedCode !in notifiedPairs) {
                postGameInviteNotification(invite, now)
                notifiedIds.add(invite.id)
                notifiedPairs.add(normalizedCode)
                updated = true
            }
        }

        if (updated) {
            prefs.edit()
                .putStringSet(idKey, notifiedIds.toList().takeLast(60).toSet())
                .putStringSet(roomPairKey, notifiedPairs.toList().takeLast(60).toSet())
                .apply()
        }
    }

    fun cancelGameInviteNotification(invite: GameInvite) {
        runCatching {
            NotificationManagerCompat.from(context).cancel(notificationIdForInvite(invite))
        }
    }

    private fun notificationIdForInvite(invite: GameInvite): Int {
        // Strictly 1 notification ID per roomCode
        return ("game_invite_room_${RoomCodeGenerator.normalize(invite.roomCode)}").hashCode()
    }

    private fun postGameInviteNotification(invite: GameInvite, nowMs: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        ensureNotificationChannel()

        val remainingMs = invite.remainingMillis(nowMs)
        if (remainingMs <= 0L) return

        val notifId = notificationIdForInvite(invite)
        val openOnlineIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_ONLINE)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openOnlineIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val bodyText = "${invite.fromName} invited you to Room ${invite.roomCode} • Expires in ${invite.remainingLabel(nowMs).removeSuffix(" left")}"

        val notification = NotificationCompat.Builder(context, GAME_INVITE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tiki_taka)
            .setContentTitle("${invite.modeTitle} invite")
            .setContentText(bodyText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(bodyText))
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setOnlyAlertOnce(true)
            .setTimeoutAfter(remainingMs)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
        const val TAB_ONLINE = 1
        const val TAB_STEPHUB = 2
        const val TAB_FRIENDS = 3
        private const val CHANNEL_ID = "friend_requests"
        private const val GAME_INVITE_CHANNEL_ID = "game_invites"
        private const val PREFS_NAME = "stepball_friend_notifications"
        private const val KEY_NOTIFIED_PREFIX = "notified_requests_"
        private const val KEY_GAME_INVITES_PREFIX = "notified_game_invites_"
        private const val KEY_GAME_INVITE_PAIRS_PREFIX = "notified_game_invite_pairs_"
        private const val KEY_ACTIVE_GAME_NOTIF_IDS_PREFIX = "active_game_notif_ids_"
    }
}
