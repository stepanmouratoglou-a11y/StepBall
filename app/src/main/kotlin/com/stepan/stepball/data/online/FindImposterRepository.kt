package com.stepan.stepball.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.stepan.stepball.model.FindImposterRoom
import com.stepan.stepball.model.ImposterPoolCategory
import com.stepan.stepball.model.RoomParticipant
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.random.Random

class FindImposterRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val roomsCollection get() = firestore.collection(COLLECTION_ROOMS)

    /**
     * Checks what game mode (`tiki_taka` or `find_imposter`) a room code belongs to.
     */
    suspend fun lookupRoomMode(rawCode: String): Result<Pair<String, String>> = runCatching {
        val code = normalizeRoomCode(rawCode)
        require(code.isNotBlank()) { "Please enter a valid room code." }
        val snap = roomsCollection.document(code).get().awaitImp()
        if (!snap.exists()) {
            error("Room $code not found.")
        }
        val modeId = snap.getString("modeId").orEmpty().ifBlank { "tiki_taka" }
        code to modeId
    }

    /**
     * Creates a new Find the Imposter multiplayer room supporting up to 8 players.
     */
    suspend fun createRoom(
        hostUid: String,
        hostName: String,
        hostInitials: String,
        isPublic: Boolean = false
    ): Result<String> = runCatching {
        PrivateRoomRepository(firestore).closeAllRoomsHostedBy(hostUid)
        val code = generateUniqueRoomCode()
        val now = System.currentTimeMillis()
        val host = RoomParticipant(
            uid = hostUid,
            displayName = hostName.ifBlank { "Host" },
            initials = hostInitials.ifBlank { "H1" }
        )

        val data = hashMapOf<String, Any?>(
            "roomCode" to code,
            "modeId" to MODE_ID,
            "status" to STATUS_LOBBY,
            "isPublic" to isPublic,
            "maxPlayers" to MAX_PLAYERS,
            "hostUid" to hostUid,
            "hostName" to host.displayName,
            "participants" to listOf(participantToMap(host)),
            "imposterCount" to 1,
            "imposterKnowsRole" to true,
            "imposterHintEnabled" to true,
            "discussionTimerSeconds" to 90,
            "poolCategory" to ImposterPoolCategory.TOP_5_LEAGUES.name,
            "roundNumber" to 1,
            "roundStartedAt" to 0L,
            "crewPlayerName" to "",
            "crewPlayerSubtitle" to "",
            "imposterPlayerName" to "",
            "imposterPlayerSubtitle" to "",
            "imposterHintText" to "",
            "imposterUids" to emptyList<String>(),
            "votes" to emptyMap<String, String>(),
            "createdAtMs" to now,
            "hostLastActiveAtMs" to now,
            "lastActivityAtMs" to now,
            "createdAt" to FieldValue.serverTimestamp()
        )

        roomsCollection.document(code).set(data).awaitImp()
        code
    }

    /**
     * Quick match: joins an open public Find the Imposter lobby with < 8 players,
     * or creates a new public lobby.
     */
    suspend fun findOrCreateQuickMatch(
        uid: String,
        displayName: String,
        initials: String
    ): Result<String> = runCatching {
        val openRooms = roomsCollection
            .whereEqualTo("modeId", MODE_ID)
            .whereEqualTo("isPublic", true)
            .whereEqualTo("status", STATUS_LOBBY)
            .limit(10)
            .get()
            .awaitImp()
            .documents

        for (doc in openRooms) {
            if (PrivateRoomRepository.isUnstartedRoomExpired(doc)) {
                runCatching { roomsCollection.document(doc.id).delete() }
                continue
            }
            val room = doc.toFindImposterRoom()
            if (!room.isFull && room.participants.none { it.uid == uid }) {
                val joined = joinRoomByCode(doc.id, uid, displayName, initials)
                if (joined.isSuccess) return@runCatching doc.id
            }
        }

        createRoom(
            hostUid = uid,
            hostName = displayName,
            hostInitials = initials,
            isPublic = true
        ).getOrThrow()
    }

    /**
     * Atomically adds [uid] to a Find the Imposter room (enforces max 8 players).
     */
    suspend fun joinRoomByCode(
        rawCode: String,
        uid: String,
        displayName: String,
        initials: String
    ): Result<String> = runCatching {
        val code = normalizeRoomCode(rawCode)
        require(code.isNotBlank()) { "Please enter a valid room code." }

        val docRef = roomsCollection.document(code)
        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            if (!snap.exists() || PrivateRoomRepository.isUnstartedRoomExpired(snap)) {
                throw IllegalStateException("Room $code has expired or was closed by the host.")
            }
            val room = snap.toFindImposterRoom()
            if (room.participants.any { it.uid == uid }) {
                return@runTransaction code
            }
            if (room.participants.size >= room.maxPlayers) {
                throw IllegalStateException("Room $code is full (max ${room.maxPlayers} players).")
            }
            if (room.status != STATUS_LOBBY) {
                throw IllegalStateException("Round already in progress in room $code.")
            }

            val updated = room.participants + RoomParticipant(
                uid = uid,
                displayName = displayName.ifBlank { "Player" },
                initials = initials.ifBlank { "PL" }
            )
            tx.update(docRef, "participants", updated.map { participantToMap(it) })
            code
        }.awaitImp()
    }

    fun observeRoom(roomCode: String): Flow<FindImposterRoom?> = callbackFlow {
        val code = normalizeRoomCode(roomCode)
        val registration = roomsCollection.document(code).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Room $code listener error", error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(null)
            } else {
                trySend(snapshot.toFindImposterRoom())
            }
        }
        awaitClose { registration.remove() }
    }

    suspend fun updateSettings(
        roomCode: String,
        imposterCount: Int,
        imposterKnowsRole: Boolean,
        imposterHintEnabled: Boolean,
        discussionTimerSeconds: Int?,
        poolCategory: ImposterPoolCategory
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        val updates = hashMapOf<String, Any?>(
            "imposterCount" to imposterCount.coerceIn(1, 3),
            "imposterKnowsRole" to imposterKnowsRole,
            "imposterHintEnabled" to imposterHintEnabled,
            "discussionTimerSeconds" to discussionTimerSeconds,
            "poolCategory" to poolCategory.name
        )
        roomsCollection.document(code).update(updates).awaitImp()
    }

    /**
     * Host starts a round: picks random crew footballer & imposter decoy from the 400-player pool,
     * assigns random imposter UID(s) among room participants, and transitions everyone to match view.
     */
    suspend fun startRound(roomCode: String): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        val docRef = roomsCollection.document(code)

        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            val room = snap.toFindImposterRoom()
            if (room.participants.size < MIN_PLAYERS) {
                throw IllegalStateException("Need at least $MIN_PLAYERS players in the room to start.")
            }

            val random = Random(System.nanoTime())
            val (crewPlayer, imposterDecoy) = pickImposterRoundPair(room.poolCategory, random)

            val maxImposters = (room.participants.size - 1).coerceAtLeast(1)
            val actualImposterCount = room.imposterCount.coerceIn(1, minOf(3, maxImposters))
            val imposterUids = room.participants
                .map { it.uid }
                .shuffled(random)
                .take(actualImposterCount)

            val updates = hashMapOf<String, Any?>(
                "status" to STATUS_PLAYING,
                "roundStartedAt" to System.currentTimeMillis(),
                "crewPlayerName" to crewPlayer.name,
                "crewPlayerSubtitle" to crewPlayer.cardSubtitle,
                "imposterPlayerName" to imposterDecoy.name,
                "imposterPlayerSubtitle" to imposterDecoy.cardSubtitle,
                "imposterHintText" to crewPlayer.subtleHint,
                "imposterUids" to imposterUids,
                "votes" to emptyMap<String, String>()
            )
            tx.update(docRef, updates)
        }.awaitImp()
    }

    /**
     * Records or updates [voterUid]'s vote for [targetUid].
     */
    suspend fun castVote(
        roomCode: String,
        voterUid: String,
        targetUid: String
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        roomsCollection.document(code)
            .update("votes.$voterUid", targetUid)
            .awaitImp()
    }

    /**
     * Ends discussion/voting and shows the round results overlay to every player in the room.
     */
    suspend fun revealResults(roomCode: String): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        roomsCollection.document(code)
            .update("status", STATUS_RESULTS)
            .awaitImp()
    }

    /**
     * Returns everyone to the room lobby for the next round (preserving players & settings).
     */
    suspend fun returnToLobby(roomCode: String): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        val docRef = roomsCollection.document(code)
        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            val currentRound = snap.getLong("roundNumber")?.toInt() ?: 1
            tx.update(
                docRef,
                mapOf(
                    "status" to STATUS_LOBBY,
                    "roundNumber" to (currentRound + 1),
                    "votes" to emptyMap<String, String>()
                )
            )
        }.awaitImp()
    }

    suspend fun leaveRoom(roomCode: String, uid: String) {
        runCatching {
            val code = normalizeRoomCode(roomCode)
            val docRef = roomsCollection.document(code)
            val snap = docRef.get().awaitImp()
            if (!snap.exists()) return
            val room = snap.toFindImposterRoom()
            val remaining = room.participants.filterNot { it.uid == uid }
            // Rooms expire & close IMMEDIATELY when the creator leaves or the room becomes empty!
            if (room.hostUid == uid || remaining.isEmpty() || remaining.none { it.uid == room.hostUid }) {
                runCatching { docRef.update("status", PrivateRoomRepository.STATUS_EXPIRED).awaitImp() }
                runCatching { docRef.delete().awaitImp() }
            } else {
                docRef.update(
                    mapOf(
                        "participants" to remaining.map { participantToMap(it) },
                        "lastActivityAtMs" to System.currentTimeMillis()
                    )
                ).awaitImp()
            }
        }
    }

    private suspend fun generateUniqueRoomCode(): String =
        RoomCodeGenerator.generateUniqueCode(roomsCollection)

    private fun normalizeRoomCode(raw: String): String =
        RoomCodeGenerator.normalize(raw)

    private fun participantToMap(p: RoomParticipant): Map<String, String> = mapOf(
        "uid" to p.uid,
        "displayName" to p.displayName,
        "initials" to p.initials
    )

    private fun DocumentSnapshot.toFindImposterRoom(): FindImposterRoom {
        @Suppress("UNCHECKED_CAST")
        val rawParticipants = (get("participants") as? List<Map<String, Any>>).orEmpty()
        val participants = rawParticipants.mapNotNull { m ->
            val uid = m["uid"] as? String ?: return@mapNotNull null
            RoomParticipant(
                uid = uid,
                displayName = m["displayName"] as? String ?: "Player",
                initials = m["initials"] as? String ?: "PL"
            )
        }

        @Suppress("UNCHECKED_CAST")
        val imposterUids = (get("imposterUids") as? List<*>)
            ?.filterIsInstance<String>()
            .orEmpty()

        @Suppress("UNCHECKED_CAST")
        val rawVotes = (get("votes") as? Map<String, Any>).orEmpty()
        val votes = rawVotes.mapNotNull { (k, v) ->
            val target = v as? String ?: return@mapNotNull null
            k to target
        }.toMap()

        val poolStr = getString("poolCategory").orEmpty()
        val poolCategory = runCatching { ImposterPoolCategory.valueOf(poolStr) }
            .getOrDefault(ImposterPoolCategory.TOP_5_LEAGUES)

        return FindImposterRoom(
            roomCode = getString("roomCode").orEmpty().ifBlank { id },
            modeId = getString("modeId").orEmpty().ifBlank { MODE_ID },
            status = getString("status").orEmpty().ifBlank { STATUS_LOBBY },
            isPublic = getBoolean("isPublic") ?: false,
            maxPlayers = getLong("maxPlayers")?.toInt() ?: MAX_PLAYERS,
            hostUid = getString("hostUid").orEmpty(),
            participants = participants,
            imposterCount = getLong("imposterCount")?.toInt() ?: 1,
            imposterKnowsRole = getBoolean("imposterKnowsRole") ?: true,
            imposterHintEnabled = getBoolean("imposterHintEnabled") ?: true,
            discussionTimerSeconds = getLong("discussionTimerSeconds")?.toInt(),
            poolCategory = poolCategory,
            roundNumber = getLong("roundNumber")?.toInt() ?: 1,
            roundStartedAt = getLong("roundStartedAt") ?: 0L,
            crewPlayerName = getString("crewPlayerName").orEmpty(),
            crewPlayerSubtitle = getString("crewPlayerSubtitle").orEmpty(),
            imposterPlayerName = getString("imposterPlayerName").orEmpty(),
            imposterPlayerSubtitle = getString("imposterPlayerSubtitle").orEmpty(),
            imposterHintText = getString("imposterHintText").orEmpty(),
            imposterUids = imposterUids,
            votes = votes
        )
    }

    companion object {
        private const val TAG = "FindImposterRepo"
        private const val COLLECTION_ROOMS = "online_rooms"
        const val MODE_ID = "find_imposter"
        const val MIN_PLAYERS = 3
        const val MAX_PLAYERS = 8
        const val STATUS_LOBBY = "lobby"
        const val STATUS_PLAYING = "playing"
        const val STATUS_RESULTS = "results"
    }
}

private suspend fun <T> Task<T>.awaitImp(): T =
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
