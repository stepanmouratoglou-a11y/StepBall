package com.stepan.stepball.data

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

/**
 * Tracks live user online presence in `users/{uid}` (`isOnline` + `lastActiveAt`).
 * Combining an explicit foreground flag with a staleness timeout guarantees force-closed
 * or disconnected apps automatically fall back to offline.
 */
class PresenceRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    fun setOnlineStatus(uid: String, online: Boolean) {
        if (uid.isBlank()) return
        val updates = mapOf(
            FIELD_IS_ONLINE to online,
            FIELD_LAST_ACTIVE_AT to System.currentTimeMillis()
        )
        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .set(updates, SetOptions.merge())
            .addOnFailureListener { err ->
                Log.w(TAG, "Failed to update presence for $uid", err)
            }
    }

    companion object {
        private const val TAG = "PresenceRepository"
        private const val COLLECTION_USERS = "users"
        const val FIELD_IS_ONLINE = "isOnline"
        const val FIELD_LAST_ACTIVE_AT = "lastActiveAt"

        /** Heartbeat interval while app is open in the foreground (60 seconds). */
        const val HEARTBEAT_INTERVAL_MS = 60_000L

        /** Presence expires if no heartbeat has been received within 2.5 minutes. */
        const val ONLINE_STALENESS_MS = 150_000L

        fun isCurrentlyOnline(
            isOnlineFlag: Boolean,
            lastActiveAtMs: Long,
            nowMs: Long = System.currentTimeMillis()
        ): Boolean {
            if (!isOnlineFlag || lastActiveAtMs <= 0L) return false
            val ageMs = nowMs - lastActiveAtMs
            return ageMs in -60_000L..ONLINE_STALENESS_MS
        }

        fun formatPresenceLabel(
            isOnlineFlag: Boolean,
            lastActiveAtMs: Long,
            nowMs: Long = System.currentTimeMillis()
        ): String {
            if (isCurrentlyOnline(isOnlineFlag, lastActiveAtMs, nowMs)) {
                return "Online"
            }
            if (lastActiveAtMs <= 0L) return "Offline"
            val elapsedMin = ((nowMs - lastActiveAtMs).coerceAtLeast(0L)) / 60_000L
            return when {
                elapsedMin < 1L -> "Just now"
                elapsedMin < 60L -> "Active ${elapsedMin}m ago"
                elapsedMin < 24L * 60L -> "Active ${elapsedMin / 60L}h ago"
                elapsedMin < 7L * 24L * 60L -> "Active ${elapsedMin / (24L * 60L)}d ago"
                else -> "Offline"
            }
        }
    }
}
