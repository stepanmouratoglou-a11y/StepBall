package com.stepan.stepball.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.R
import com.stepan.stepball.model.BannerTheme
import com.stepan.stepball.model.FriendEntry
import com.stepan.stepball.model.FriendFullProfile
import com.stepan.stepball.model.FriendRequest
import com.stepan.stepball.model.ModeStat
import com.stepan.stepball.model.StepCardCollectionState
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
     * Observes the top global players ordered by XP descending, regardless of friendship.
     * Private profiles (`publicProfile == false`) are excluded except for the signed-in user.
     * Presence/online indicator is intentionally disabled for global leaderboard entries.
     */
    fun observeGlobalLeaderboard(
        currentUid: String,
        limit: Long = 50L
    ): Flow<List<FriendEntry>> = callbackFlow {
        val registration = usersCollection
            .orderBy(FIELD_XP, Query.Direction.DESCENDING)
            .limit(limit)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "observeGlobalLeaderboard error", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }

                val entries = snapshot?.documents.orEmpty()
                    .mapIndexedNotNull { index, doc ->
                        val isMe = doc.id == currentUid
                        val isPublic = doc.getBoolean(FIELD_PUBLIC_PROFILE) ?: true
                        if (!isPublic && !isMe) return@mapIndexedNotNull null
                        doc.toFriendEntry(accentIndex = index).copy(
                            isCurrentUser = isMe,
                            isOnline = false
                        )
                    }
                    .sortedByDescending { it.seasonScore }
                trySend(entries)
            }
        awaitClose { registration.remove() }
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

    /**
     * Live listener on a friend's full public profile document (`users/{friendUid}`),
     * including their cloud-synced profile photo, banner image, bio, favorite club, and stats.
     */
    fun observeFriendProfile(friendUid: String): Flow<FriendFullProfile?> = callbackFlow {
        if (friendUid.isBlank()) {
            trySend(null)
            close()
            return@callbackFlow
        }
        val registration = usersCollection.document(friendUid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "observeFriendProfile error for $friendUid", error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(null)
            } else {
                trySend(snapshot.toFriendFullProfile())
            }
        }
        awaitClose { registration.remove() }
    }

    private fun DocumentSnapshot.toFriendEntry(accentIndex: Int): FriendEntry {
        val uid = getString(FIELD_UID).orEmpty().ifBlank { id }
        val name = getString(FIELD_DISPLAY_NAME).orEmpty().ifBlank { "Player" }
        val username = getString(FIELD_USERNAME).orEmpty()
            .ifBlank { name.lowercase().replace(Regex("[^a-z0-9_]"), "") }
        val xp = getLong(FIELD_XP)?.toInt() ?: 0
        val photoData = getString(FIELD_PROFILE_PHOTO_DATA)?.takeIf { it.isNotBlank() }
        if (photoData != null) {
            UserPhotoCache.put(uid, photoData)
        }
        val rawOnline = getBoolean(PresenceRepository.FIELD_IS_ONLINE) ?: false
        val lastActiveAt = getLong(PresenceRepository.FIELD_LAST_ACTIVE_AT) ?: 0L
        @Suppress("UNCHECKED_CAST")
        val rawLatestTrophy = get(StepHubTrophyRepository.FIELD_LATEST_TROPHY_AWARD) as? Map<String, Any>
        val latestTrophy = StepHubTrophyRepository.parseLatestAward(rawLatestTrophy)
        return FriendEntry(
            id = uid,
            displayName = name,
            username = username,
            initials = getString("initials")?.ifBlank { computeInitials(name) } ?: computeInitials(name),
            seasonScore = xp,
            isCurrentUser = false,
            accentIndex = accentIndex,
            profilePhotoData = photoData,
            isOnline = PresenceRepository.isCurrentlyOnline(rawOnline, lastActiveAt),
            lastActiveAt = lastActiveAt,
            latestTrophyAward = latestTrophy
        )
    }

    private fun DocumentSnapshot.toFriendFullProfile(): FriendFullProfile {
        val uid = getString(FIELD_UID).orEmpty().ifBlank { id }
        val name = getString(FIELD_DISPLAY_NAME).orEmpty().ifBlank { "Player" }
        val username = getString(FIELD_USERNAME).orEmpty()
            .trim()
            .removePrefix("@")
            .ifBlank { name.lowercase().replace(Regex("[^a-z0-9_]"), "") }
        val initials = getString("initials")?.ifBlank { computeInitials(name) } ?: computeInitials(name)
        val totalXp = (getLong(FIELD_XP)?.toInt() ?: 0).coerceAtLeast(0)
        val (derivedLevel, progressXp) = deriveLevelFromTotalXp(totalXp)
        val storedLevel = getLong(FIELD_LEVEL)?.toInt()
        val level = if (totalXp == 0 && storedLevel != null && storedLevel > 1) storedLevel else derivedLevel
        val xpNeeded = xpRequiredForLevel(level)

        val totalCorrect = getLong("totalCorrect")?.toInt() ?: 0
        val totalQuestions = getLong("totalQuestions")?.toInt() ?: 0
        val accuracy = if (totalQuestions > 0) ((totalCorrect.toFloat() / totalQuestions) * 100f).toInt() else 0

        val bannerTheme = getString("bannerTheme")?.let { themeName ->
            runCatching { BannerTheme.valueOf(themeName) }.getOrNull()
        } ?: BannerTheme.CRIMSON

        val photoData = getString(FIELD_PROFILE_PHOTO_DATA)?.takeIf { it.isNotBlank() }
        val bannerData = getString(FIELD_BANNER_IMAGE_DATA)?.takeIf { it.isNotBlank() }
        if (photoData != null) {
            UserPhotoCache.put(uid, photoData)
        }

        val streakDays = getLong(FIELD_STREAK_DAYS)?.toInt() ?: 0
        val bestStreak = maxOf(getLong("bestStreak")?.toInt() ?: 0, streakDays)
        val rawOnline = getBoolean(PresenceRepository.FIELD_IS_ONLINE) ?: false
        val lastActiveAt = getLong(PresenceRepository.FIELD_LAST_ACTIVE_AT) ?: 0L

        @Suppress("UNCHECKED_CAST")
        val clubMap = get(ClubBuilderRepository.FIELD_CLUB_BUILDER) as? Map<String, Any>
        val identityClub = clubMap?.let { ClubBuilderRepository.fromFirestoreMap(it) }

        @Suppress("UNCHECKED_CAST")
        val stepCardsMap = get(StepCardRepository.FIELD_STEP_CARDS) as? Map<String, Any>
        val parsedCardsState = stepCardsMap?.let { StepCardRepository.fromFirestoreMap(it) }
        val topUnlocked = (get(StepCardRepository.FIELD_UNLOCKED_CARDS) as? List<*>)
            ?.mapNotNull { (it as? Number)?.toInt() }
            .orEmpty()
        val unlockedIds = if (topUnlocked.isNotEmpty()) topUnlocked else parsedCardsState?.unlockedCardIds.orEmpty()
        val topPinned = (get(StepCardRepository.FIELD_PINNED_CARDS) as? List<*>)
            ?.mapNotNull { (it as? Number)?.toInt() }
            .orEmpty()
        val pinnedIds = if (topPinned.isNotEmpty()) topPinned else parsedCardsState?.pinnedCardIds.orEmpty()
        val captainId = (get(StepCardRepository.FIELD_CAPTAIN_CARD_ID) as? Number)?.toInt()
            ?: parsedCardsState?.captainCardId
        val trophyCabinet = StepHubTrophyRepository.fromFirestoreSnapshot(this)
        val stepCrownsState = StepCrownsRepository.reconcileSeason(
            StepCrownsRepository.fromFirestoreFields(this)
        )
        val stepHubModeStats = parseStepHubModeStatsFromSnapshot(this)

        return FriendFullProfile(
            uid = uid,
            displayName = name,
            username = username,
            initials = initials,
            playerTitle = getString("playerTitle").orEmpty().ifBlank { "Rookie" },
            favoriteClub = getString("favoriteClub").orEmpty(),
            bio = getString("bio").orEmpty(),
            bannerTheme = bannerTheme,
            profilePhotoData = photoData,
            bannerImageData = bannerData,
            isOnline = PresenceRepository.isCurrentlyOnline(rawOnline, lastActiveAt),
            lastActiveAt = lastActiveAt,
            level = level,
            currentXp = progressXp,
            xpForNextLevel = xpNeeded,
            totalXp = totalXp,
            streakDays = streakDays,
            bestStreak = bestStreak,
            gamesPlayed = getLong("gamesPlayed")?.toInt() ?: 0,
            accuracyPercent = accuracy,
            dailyWins = getLong("dailyWins")?.toInt() ?: 0,
            identityClub = identityClub,
            unlockedCardIds = unlockedIds,
            pinnedCardIds = pinnedIds,
            captainCardId = captainId,
            trophyCabinet = trophyCabinet,
            stepCrownsState = stepCrownsState,
            stepHubModeStats = stepHubModeStats,
            stepCardStats = parsedCardsState ?: StepCardCollectionState()
        )
    }

    private fun parseStepHubModeStatsFromSnapshot(doc: DocumentSnapshot): List<ModeStat> {
        val defs = listOf(
            Triple("road_to_final", "Road to the Final", R.drawable.ic_shield),
            Triple("step_shootout", "StepShootout", R.drawable.ic_scoreboard),
            Triple("step_var", "VAR Referee", R.drawable.ic_pitch),
            Triple("step_manager", "Touchline Manager", R.drawable.ic_stadium),
            Triple("step_radar", "StepRadar", R.drawable.ic_account),
            Triple("step_treble", "The Treble Challenge", R.drawable.ic_shield),
            Triple("step_gauntlet", "Step d'Or Gauntlet", R.drawable.ic_mixed),
            Triple("step_auction", "Career Auction", R.drawable.ic_transfer),
            Triple("step_clash", "StepCard Clash", R.drawable.ic_tiki_taka),
            Triple("step_draft", "StepDraft XI", R.drawable.ic_pitch),
            Triple("step_higher_lower", "Higher or Lower", R.drawable.ic_top_5),
            Triple("step_mystery", "Mystery StepCard", R.drawable.ic_impostor)
        )
        return defs.mapIndexed { idx, (id, title, iconRes) ->
            val rounds = doc.getLong("mode_${id}_rounds")?.toInt() ?: 0
            val best = doc.getLong("mode_${id}_best")?.toInt() ?: 0
            val correct = doc.getLong("mode_${id}_correct")?.toInt() ?: 0
            val questions = doc.getLong("mode_${id}_questions")?.toInt() ?: 0
            val modeAcc = if (questions > 0) ((correct.toFloat() / questions) * 100f).toInt() else 0
            ModeStat(
                id = id,
                title = title,
                bestScore = best,
                maxScore = 10,
                roundsPlayed = rounds,
                accuracyPercent = modeAcc,
                iconRes = iconRes,
                isPrimaryAccent = idx % 2 == 0,
                isStepHub = true
            )
        }
    }

    private fun xpRequiredForLevel(level: Int): Int = 300 + ((level.coerceAtLeast(1) - 1) * 150)

    private fun deriveLevelFromTotalXp(totalXp: Int): Pair<Int, Int> {
        var lvl = 1
        var remaining = totalXp.coerceAtLeast(0)
        while (remaining >= xpRequiredForLevel(lvl)) {
            remaining -= xpRequiredForLevel(lvl)
            lvl += 1
        }
        return lvl to remaining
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
        private const val FIELD_PROFILE_PHOTO_DATA = "profilePhotoData"
        private const val FIELD_BANNER_IMAGE_DATA = "bannerImageData"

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
