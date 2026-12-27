package com.stepan.stepball.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.FriendRequest
import com.stepan.stepball.model.UserStats
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FriendsRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val usersCollection get() = firestore.collection(COLLECTION_USERS)
    private val requestsCollection get() = firestore.collection(COLLECTION_FRIEND_REQUESTS)

    /**
     * Ensures `users/{uid}` exists and syncs the current player's stats/profile
     * without overwriting their `friends` array.
     */
    suspend fun syncCurrentUserProfile(
        uid: String,
        userStats: UserStats,
        fallbackEmail: String? = null
    ): Result<String> = runCatching {
        val docRef = usersCollection.document(uid)
        val existing = docRef.get().awaitFirestore()

        val profile = userStats.profile
        val displayName = profile.displayName
            .ifBlank { userStats.name }
            .ifBlank { fallbackEmail?.substringBefore("@").orEmpty() }
            .ifBlank { "Player" }

        val username = profile.username
            .trim()
            .removePrefix("@")
            .lowercase()
            .ifBlank {
                fallbackEmail?.substringBefore("@")?.lowercase()?.replace(Regex("[^a-z0-9_]"), "").orEmpty()
            }
            .ifBlank {
                displayName.lowercase().replace(Regex("[^a-z0-9_]"), "")
            }
            .ifBlank { "player" }

        val totalXp = ((userStats.currentLevel - 1).coerceAtLeast(0) * 300) + userStats.currentXp

        val data = hashMapOf<String, Any>(
            FIELD_UID to uid,
            FIELD_DISPLAY_NAME to displayName,
            FIELD_USERNAME to username,
            FIELD_LEVEL to userStats.currentLevel,
            FIELD_XP to totalXp,
            FIELD_STREAK_DAYS to userStats.streakDays,
            FIELD_PUBLIC_PROFILE to profile.publicProfile
        )

        if (!existing.exists() || existing.get(FIELD_FRIENDS) == null) {
            data[FIELD_FRIENDS] = emptyList<String>()
        }

        docRef.set(data, SetOptions.merge()).awaitFirestore()
        Log.d(TAG, "Synced user profile uid=$uid username=$username")
        username
    }.onFailure { err ->
        Log.e(TAG, "Failed to sync user profile uid=$uid", err)
    }

    /**
     * Observes accepted friends for [uid] in real time by listening both to
     * `users/{uid}.friends` AND to each friend's profile document so XP/level/name
     * updates appear immediately without manual polling.
     */
    fun observeFriends(uid: String): Flow<List<FriendEntry>> = callbackFlow {
        var friendChunkRegistrations: List<ListenerRegistration> = emptyList()
        val chunkEntries = mutableMapOf<Int, List<FriendEntry>>()

        fun clearFriendListeners() {
            friendChunkRegistrations.forEach { it.remove() }
            friendChunkRegistrations = emptyList()
            chunkEntries.clear()
        }

        val userRegistration = usersCollection.document(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                clearFriendListeners()
                trySend(emptyList())
                return@addSnapshotListener
            }

            @Suppress("UNCHECKED_CAST")
            val friendUids = (snapshot?.get(FIELD_FRIENDS) as? List<*>)
                ?.filterIsInstance<String>()
                ?.filter { it.isNotBlank() && it != uid }
                ?.distinct()
                .orEmpty()

            clearFriendListeners()

            if (friendUids.isEmpty()) {
                trySend(emptyList())
                return@addSnapshotListener
            }

            // Firestore whereIn supports up to 30 document IDs per live listener
            friendChunkRegistrations = friendUids.chunked(30).mapIndexed { chunkIndex, chunk ->
                usersCollection
                    .whereIn(FieldPath.documentId(), chunk)
                    .addSnapshotListener { chunkSnap, chunkErr ->
                        if (chunkErr != null) return@addSnapshotListener
                        val mapped = chunkSnap?.documents.orEmpty().mapIndexed { docIdx, doc ->
                            doc.toFriendEntry(accentIndex = chunkIndex * 30 + docIdx)
                        }
                        chunkEntries[chunkIndex] = mapped
                        val merged = chunkEntries.values
                            .flatten()
                            .distinctBy { it.id }
                            .sortedByDescending { it.seasonScore }
                        trySend(merged)
                    }
            }
        }

        awaitClose {
            clearFriendListeners()
            userRegistration.remove()
        }
    }

    /**
     * Observes incoming pending friend requests addressed to [uid].
     */
    fun observeIncomingRequests(uid: String): Flow<List<FriendRequest>> = callbackFlow {
        val registration = requestsCollection
            .whereEqualTo(FIELD_TO_UID, uid)
            .whereEqualTo(FIELD_STATUS, STATUS_PENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val requests = snapshot?.documents.orEmpty().mapIndexed { index, doc ->
                    val fromName = doc.getString(FIELD_FROM_NAME).orEmpty().ifBlank { "Player" }
                    val fromUsername = doc.getString(FIELD_FROM_USERNAME).orEmpty()
                        .ifBlank { fromName.lowercase().replace(Regex("[^a-z0-9_]"), "") }
                    val fromXp = doc.getLong(FIELD_FROM_XP)?.toInt() ?: 0
                    FriendRequest(
                        id = doc.id,
                        displayName = fromName,
                        username = fromUsername,
                        initials = computeInitials(fromName),
                        seasonScore = fromXp,
                        accentIndex = index
                    )
                }
                trySend(requests)
            }
        awaitClose { registration.remove() }
    }

    /**
     * Finds another player by their `username` (case-insensitive, with or without leading "@"),
     * with fallback to case-insensitive `displayName` match.
     * Throws a clear message if the user searches for themselves or a private profile.
     */
    suspend fun findUserByUsername(
        username: String,
        currentUid: String
    ): Result<FriendEntry?> = runCatching {
        val cleanHandle = username.trim().removePrefix("@")
        val normalized = cleanHandle.lowercase()
        if (normalized.isEmpty()) return@runCatching null

        // 1. Fast indexed queries first
        var candidates = usersCollection
            .whereEqualTo(FIELD_USERNAME, normalized)
            .limit(10)
            .get()
            .awaitFirestore()
            .documents

        if (candidates.isEmpty()) {
            candidates = usersCollection
                .whereEqualTo(FIELD_USERNAME, "@$normalized")
                .limit(10)
                .get()
                .awaitFirestore()
                .documents
        }

        if (candidates.isEmpty()) {
            candidates = usersCollection
                .whereEqualTo(FIELD_DISPLAY_NAME, cleanHandle)
                .limit(10)
                .get()
                .awaitFirestore()
                .documents
        }

        // 2. Fallback: case-insensitive scan across users (handles mixed-case docs in Firestore)
        if (candidates.isEmpty()) {
            val allDocs = usersCollection
                .limit(200)
                .get()
                .awaitFirestore()
                .documents

            candidates = allDocs.filter { doc ->
                val docUsername = doc.getString(FIELD_USERNAME)
                    .orEmpty()
                    .trim()
                    .removePrefix("@")
                    .lowercase()
                val docDisplayName = doc.getString(FIELD_DISPLAY_NAME)
                    .orEmpty()
                    .trim()
                    .lowercase()
                docUsername == normalized || docDisplayName == normalized
            }
        }

        if (candidates.isEmpty()) {
            return@runCatching null
        }

        val otherUsers = candidates.filter { it.id != currentUid }
        if (otherUsers.isEmpty()) {
            error("You can't send a friend request to yourself.")
        }

        val publicMatch = otherUsers.firstOrNull { it.getBoolean(FIELD_PUBLIC_PROFILE) != false }
            ?: error("@$cleanHandle has a private profile.")

        publicMatch.toFriendEntry(accentIndex = 0)
    }

    /**
     * Looks up a player by username and creates a pending
     * document in `friend_requests/{requestId}`.
     */
    suspend fun sendFriendRequest(
        fromUid: String,
        fromName: String,
        fromUsername: String,
        fromXp: Int,
        targetUsername: String
    ): Result<String> = runCatching {
        val cleanHandle = targetUsername.trim().removePrefix("@")
        val target = findUserByUsername(cleanHandle, fromUid).getOrThrow()
            ?: error("No player found with username @$cleanHandle.")

        // Prevent duplicate friendship
        val myDoc = usersCollection.document(fromUid).get().awaitFirestore()
        @Suppress("UNCHECKED_CAST")
        val existingFriends = (myDoc.get(FIELD_FRIENDS) as? List<*>)
            ?.filterIsInstance<String>()
            .orEmpty()
        if (target.id in existingFriends) {
            error("You are already friends with ${target.displayName}.")
        }

        // Prevent duplicate pending request
        val existingPending = requestsCollection
            .whereEqualTo(FIELD_FROM_UID, fromUid)
            .whereEqualTo(FIELD_TO_UID, target.id)
            .whereEqualTo(FIELD_STATUS, STATUS_PENDING)
            .limit(1)
            .get()
            .awaitFirestore()
        if (!existingPending.isEmpty) {
            error("A friend request to ${target.displayName} is already pending.")
        }

        val requestData = hashMapOf<String, Any>(
            FIELD_FROM_UID to fromUid,
            FIELD_FROM_NAME to fromName.ifBlank { "Player" },
            FIELD_FROM_USERNAME to fromUsername.removePrefix("@").lowercase(),
            FIELD_FROM_XP to fromXp,
            FIELD_TO_UID to target.id,
            FIELD_STATUS to STATUS_PENDING,
            FIELD_CREATED_AT to FieldValue.serverTimestamp()
        )

        requestsCollection.add(requestData).awaitFirestore()
        target.displayName
    }

    /**
     * Accepts a pending friend request and atomically adds each user to the other's
     * `friends` array (compliant with the Firestore security rules).
     */
    suspend fun acceptFriendRequest(
        requestId: String,
        currentUid: String
    ): Result<Unit> = runCatching {
        val requestRef = requestsCollection.document(requestId)
        val requestSnap = requestRef.get().awaitFirestore()
        val fromUid = requestSnap.getString(FIELD_FROM_UID)
            ?: error("Friend request sender not found.")
        val toUid = requestSnap.getString(FIELD_TO_UID)
            ?: error("Friend request receiver not found.")

        require(toUid == currentUid) { "Only the recipient can accept this request." }

        val batch = firestore.batch()
        batch.update(requestRef, FIELD_STATUS, STATUS_ACCEPTED)
        batch.update(usersCollection.document(toUid), FIELD_FRIENDS, FieldValue.arrayUnion(fromUid))
        batch.update(usersCollection.document(fromUid), FIELD_FRIENDS, FieldValue.arrayUnion(toUid))
        batch.commit().awaitFirestore()
    }

    /**
     * Declines a pending friend request by setting its status to `"declined"`.
     */
    suspend fun declineFriendRequest(requestId: String): Result<Unit> = runCatching {
        requestsCollection
            .document(requestId)
            .update(FIELD_STATUS, STATUS_DECLINED)
            .awaitFirestore()
    }

    private suspend fun fetchUsersByUids(uids: List<String>): List<FriendEntry> {
        val results = mutableListOf<FriendEntry>()
        // Firestore whereIn supports up to 30 values per query
        uids.chunked(30).forEach { chunk ->
            val snapshot = usersCollection
                .whereIn(FieldPath.documentId(), chunk)
                .get()
                .awaitFirestore()
            snapshot.documents.forEachIndexed { idx, doc ->
                results.add(doc.toFriendEntry(accentIndex = results.size + idx))
            }
        }
        return results.sortedByDescending { it.seasonScore }
    }

    private fun DocumentSnapshot.toFriendEntry(accentIndex: Int): FriendEntry {
        val uid = getString(FIELD_UID).orEmpty().ifBlank { id }
        val name = getString(FIELD_DISPLAY_NAME).orEmpty().ifBlank { "Player" }
        val username = getString(FIELD_USERNAME).orEmpty()
            .ifBlank { name.lowercase().replace(Regex("[^a-z0-9_]"), "") }
        val xp = getLong(FIELD_XP)?.toInt() ?: 0
        return FriendEntry(
            id = uid,
            displayName = name,
            username = username,
            initials = computeInitials(name),
            seasonScore = xp,
            isCurrentUser = false,
            accentIndex = accentIndex
        )
    }

    private fun computeInitials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "PL"
        }
    }

    companion object {
        private const val TAG = "FriendsRepository"
        private const val COLLECTION_USERS = "users"
        private const val COLLECTION_FRIEND_REQUESTS = "friend_requests"

        private const val FIELD_UID = "uid"
        private const val FIELD_DISPLAY_NAME = "displayName"
        private const val FIELD_USERNAME = "username"
        private const val FIELD_LEVEL = "level"
        private const val FIELD_XP = "xp"
        private const val FIELD_STREAK_DAYS = "streakDays"
        private const val FIELD_PUBLIC_PROFILE = "publicProfile"
        private const val FIELD_FRIENDS = "friends"

        private const val FIELD_FROM_UID = "fromUid"
        private const val FIELD_FROM_NAME = "fromName"
        private const val FIELD_FROM_USERNAME = "fromUsername"
        private const val FIELD_FROM_XP = "fromXp"
        private const val FIELD_TO_UID = "toUid"
        private const val FIELD_STATUS = "status"
        private const val FIELD_CREATED_AT = "createdAt"

        private const val STATUS_PENDING = "pending"
        private const val STATUS_ACCEPTED = "accepted"
        private const val STATUS_DECLINED = "declined"
    }
}

private suspend fun <T> Task<T>.awaitFirestore(): T =
    suspendCancellableCoroutine { continuation ->
        addOnSuccessListener { value ->
            if (continuation.isActive) {
                continuation.resume(value)
            }
        }
        addOnFailureListener { exception ->
            if (continuation.isActive) {
                continuation.resumeWithException(exception)
            }
        }
        addOnCanceledListener {
            continuation.cancel()
        }
    }
