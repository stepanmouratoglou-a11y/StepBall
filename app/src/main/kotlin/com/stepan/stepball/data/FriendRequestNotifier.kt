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
        }
        val gameChannel = NotificationChannel(
            GAME_INVITE_CHANNEL_ID,
            "Game Invites",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications when a friend invites you to an online match"
        }
        manager.createNotificationChannel(channel)
        manager.createNotificationChannel(gameChannel)
    }

    fun hasNotificationPermission(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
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
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle("New friend request")
            .setContentText(bodyText)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(request.id.hashCode(), notification)
        }
    }

    fun notifyForNewGameInvites(uid: String, invites: List<GameInvite>) {
        if (invites.isEmpty() || !hasNotificationPermission()) return

        val key = "$KEY_GAME_INVITES_PREFIX$uid"
        val notifiedIds = prefs.getStringSet(key, emptySet())?.toMutableSet() ?: mutableSetOf()
        var updated = false

        invites.forEach { invite ->
            if (invite.id !in notifiedIds) {
                postGameInviteNotification(invite)
                notifiedIds.add(invite.id)
                updated = true
            }
        }

        if (updated) {
            prefs.edit().putStringSet(key, notifiedIds).apply()
        }
    }

    private fun postGameInviteNotification(invite: GameInvite) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val openOnlineIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_ONLINE)
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            invite.id.hashCode(),
            openOnlineIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, GAME_INVITE_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_tiki_taka)
            .setContentTitle("${invite.modeTitle} invite")
            .setContentText("${invite.fromName} invited you to play! Room ${invite.roomCode}")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(invite.id.hashCode(), notification)
        }
    }

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
        const val TAB_ONLINE = 1
        const val TAB_FRIENDS = 2
        private const val CHANNEL_ID = "friend_requests"
        private const val GAME_INVITE_CHANNEL_ID = "game_invites"
        private const val PREFS_NAME = "stepball_friend_notifications"
        private const val KEY_NOTIFIED_PREFIX = "notified_requests_"
        private const val KEY_GAME_INVITES_PREFIX = "notified_game_invites_"
    }
}
