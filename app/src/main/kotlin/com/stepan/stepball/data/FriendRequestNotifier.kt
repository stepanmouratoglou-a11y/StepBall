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
        manager.createNotificationChannel(channel)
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
            putExtra(EXTRA_OPEN_TAB, 1)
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

    companion object {
        const val EXTRA_OPEN_TAB = "extra_open_tab"
        private const val CHANNEL_ID = "friend_requests"
        private const val PREFS_NAME = "stepball_friend_notifications"
        private const val KEY_NOTIFIED_PREFIX = "notified_requests_"
    }
}
