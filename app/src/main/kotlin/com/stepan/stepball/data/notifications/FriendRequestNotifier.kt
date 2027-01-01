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
import com.stepan.stepball.model.AdminBroadcastNotification
import com.stepan.stepball.model.AdminControlRules
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.FriendRequest
import com.stepan.stepball.model.GameInvite
import com.stepan.stepball.model.StepDorCongratulation
import com.stepan.stepball.model.StepHubTrophyRules
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.TrophyNotificationPayload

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
        val trophyChannel = NotificationChannel(
            TROPHY_AWARD_CHANNEL_ID,
            "Trophy Awards",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notifications when a friend wins a StepHub trophy or Step d'Or"
            enableVibration(true)
            enableLights(true)
        }
        val adminBroadcastChannel = NotificationChannel(
            ADMIN_BROADCAST_CHANNEL_ID,
            "App Updates & Events",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Official StepBall announcements, live events, and reward drops"
            enableVibration(true)
            enableLights(true)
        }
        manager.createNotificationChannel(channel)
        manager.createNotificationChannel(gameChannel)
        manager.createNotificationChannel(trophyChannel)
        manager.createNotificationChannel(adminBroadcastChannel)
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

    /**
     * Notifies the signed-in user whenever a friend wins a fresh StepHub Trophy (Treble, Gauntlet,
     * Career Auction, or Annual Jan 1 Ballon d'Or). Deduplicated per `eventId` in SharedPreferences
     * and ignored if older than 24 hours so historical trophies don't spam on first login.
     */
    fun notifyForFriendTrophies(uid: String, friends: List<FriendEntry>) {
        if (friends.isEmpty() || !hasNotificationPermission()) return
        val now = System.currentTimeMillis()
        val key = "$KEY_TROPHY_EVENTS_PREFIX$uid"
        val notifiedIds = prefs.getStringSet(key, emptySet())?.toMutableSet() ?: mutableSetOf()
        var updated = false

        friends.forEach { friend ->
            val award = friend.latestTrophyAward ?: return@forEach
            val ageMs = now - award.awardedAtMs
            if (ageMs < 0L || ageMs > StepHubTrophyRules.FRIEND_NOTIFICATION_MAX_AGE_MS) return@forEach
            if (award.eventId in notifiedIds) return@forEach

            postFriendTrophyNotification(friend.displayName, award)
            notifiedIds.add(award.eventId)
            updated = true
        }

        if (updated) {
            // Keep set compact (latest 100 trophy events)
            val trimmed = notifiedIds.toList().takeLast(100).toSet()
            prefs.edit().putStringSet(key, trimmed).apply()
        }
    }

    private fun postFriendTrophyNotification(friendName: String, award: TrophyNotificationPayload) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureNotificationChannel()

        val notifId = "friend_trophy_${award.eventId}".hashCode()
        val openFriendsIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_FRIENDS)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openFriendsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val isBallonDor = award.trophyId == StepHubTrophyType.BALLON_DOR.id
        val title = if (isBallonDor) {
            "Step d'Or Winner!"
        } else {
            "Friend Trophy Alert!"
        }
        val body = if (isBallonDor && award.year != null) {
            "$friendName just won the ${award.year} Step d'Or! Check out their Trophy Cabinet."
        } else {
            "$friendName just won the ${award.trophyTitle} (${award.tierLabel}) in StepHub!"
        }

        val notification = NotificationCompat.Builder(context, TROPHY_AWARD_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_account)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }

    /**
     * Notifies the Step d'Or champion whenever another player sends them applause or a
     * congratulation message for their Step d'Or win!
     */
    fun notifyForStepDorCongratulations(
        currentUid: String,
        congratulations: List<StepDorCongratulation>
    ) {
        if (congratulations.isEmpty() || !hasNotificationPermission()) return
        val now = System.currentTimeMillis()
        val key = "$KEY_STEP_DOR_CONGRATS_PREFIX$currentUid"
        val notifiedIds = prefs.getStringSet(key, emptySet())?.toMutableSet() ?: mutableSetOf()
        var updated = false

        congratulations.forEach { item ->
            if (item.winnerUid != currentUid || item.fromUid == currentUid) return@forEach
            val ageMs = now - item.sentAtMs
            if (item.sentAtMs <= 0L || ageMs < 0L || ageMs > StepHubTrophyRules.FRIEND_NOTIFICATION_MAX_AGE_MS) {
                return@forEach
            }
            val eventKey = "${item.year}_${item.fromUid}_${item.sentAtMs}"
            if (eventKey in notifiedIds) return@forEach

            postStepDorCongratsNotification(item)
            notifiedIds.add(eventKey)
            updated = true
        }

        if (updated) {
            prefs.edit().putStringSet(key, notifiedIds.toList().takeLast(100).toSet()).apply()
        }
    }

    private fun postStepDorCongratsNotification(item: StepDorCongratulation) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureNotificationChannel()

        val notifId = "step_dor_congrats_${item.year}_${item.fromUid}".hashCode()
        val openHubIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, TAB_STEPHUB)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openHubIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val body = "${item.emoji} ${item.fromName} congratulated you on winning the ${item.year} Step d'Or: \"${item.message}\""
        val notification = NotificationCompat.Builder(context, TROPHY_AWARD_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_account)
            .setContentTitle("${item.year} Step d'Or Applause!")
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setCategory(NotificationCompat.CATEGORY_SOCIAL)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notifId, notification)
        }
    }

    /**
     * Delivers global Admin Broadcast Notifications to the user's device (deduplicated per broadcast ID
     * and limited to broadcasts sent within the last 48 hours).
     */
    fun notifyForAdminBroadcasts(
        uid: String,
        broadcasts: List<AdminBroadcastNotification>
    ) {
        if (broadcasts.isEmpty() || !hasNotificationPermission()) return
        val now = System.currentTimeMillis()
        val key = "$KEY_ADMIN_BROADCASTS_PREFIX$uid"
        val notifiedIds = prefs.getStringSet(key, emptySet())?.toMutableSet() ?: mutableSetOf()
        val pending = AdminControlRules.pendingBroadcasts(broadcasts, notifiedIds, now)
        if (pending.isEmpty()) return

        pending.forEach { item ->
            postAdminBroadcastNotification(item)
            notifiedIds.add(item.id)
        }
        prefs.edit().putStringSet(key, notifiedIds.toList().takeLast(100).toSet()).apply()
    }

    fun postAdminBroadcastNotification(item: AdminBroadcastNotification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }
        ensureNotificationChannel()

        val notifId = "admin_broadcast_${item.id}".hashCode()
        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_TAB, item.targetTab.coerceIn(0, 4))
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notifId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val fullTitle = "${item.category.emoji} ${item.title}".trim()
        val notification = NotificationCompat.Builder(context, ADMIN_BROADCAST_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher)
            .setContentTitle(fullTitle)
            .setContentText(item.body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(item.body))
            .setCategory(NotificationCompat.CATEGORY_PROMO)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setDefaults(NotificationCompat.DEFAULT_ALL)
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
        private const val TROPHY_AWARD_CHANNEL_ID = "trophy_awards"
        private const val ADMIN_BROADCAST_CHANNEL_ID = "admin_broadcasts"
        private const val PREFS_NAME = "stepball_friend_notifications"
        private const val KEY_NOTIFIED_PREFIX = "notified_requests_"
        private const val KEY_GAME_INVITES_PREFIX = "notified_game_invites_"
        private const val KEY_GAME_INVITE_PAIRS_PREFIX = "notified_game_invite_pairs_"
        private const val KEY_ACTIVE_GAME_NOTIF_IDS_PREFIX = "active_game_notif_ids_"
        private const val KEY_TROPHY_EVENTS_PREFIX = "notified_friend_trophies_"
        private const val KEY_STEP_DOR_CONGRATS_PREFIX = "notified_step_dor_congrats_"
        private const val KEY_ADMIN_BROADCASTS_PREFIX = "notified_admin_broadcasts_"
    }
}
