package com.stepan.stepball.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.stepan.stepball.model.GridCriterion
import com.stepan.stepball.model.ImposterPoolCategory
import com.stepan.stepball.model.OnlineGameMode
import com.stepan.stepball.model.OnlineRoomHeader
import com.stepan.stepball.model.PrivateRoomLobby
import com.stepan.stepball.model.RoomParticipant
import com.stepan.stepball.model.TikiTakaCell
import com.stepan.stepball.model.onlineGameModes
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.random.Random

class PrivateRoomRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val roomsCollection get() = firestore.collection(COLLECTION_ROOMS)
    private val invitesCollection get() = firestore.collection(COLLECTION_GAME_INVITES)
    private val usersCollection get() = firestore.collection(COLLECTION_USERS)

    /**
     * Creates a generic private room without locking it to any specific game mode yet.
     * Automatically revokes & deletes any previous orphaned rooms created by [hostUid].
     */
    suspend fun createGenericPrivateRoom(
        hostUid: String,
        hostName: String,
        hostInitials: String
    ): Result<String> = runCatching {
        closeAllRoomsHostedBy(hostUid)

        val code = RoomCodeGenerator.generateUniqueCode(roomsCollection)
        val defaultMax = onlineGameModes.maxOfOrNull { it.maxPlayers } ?: 8
        val host = RoomParticipant(
            uid = hostUid,
            displayName = hostName.ifBlank { "Host" },
            initials = hostInitials.ifBlank { "H1" }
        )

        val now = System.currentTimeMillis()
        val data = hashMapOf<String, Any>(
            "roomCode" to code,
            "modeId" to "",
            "status" to STATUS_SELECTING_GAME,
            "isPublic" to false,
            "maxPlayers" to defaultMax,
            "hostUid" to hostUid,
            "hostName" to host.displayName,
            "hostInitials" to host.initials,
            "participants" to listOf(participantToMap(host)),
            "createdAtMs" to now,
            "hostLastActiveAtMs" to now,
            "lastActivityAtMs" to now,
            "createdAt" to FieldValue.serverTimestamp()
        )

        roomsCollection.document(code).set(data).awaitLobby()
        code
    }

    /**
     * Updates the live heartbeat timestamp on the room so guests and cleanup sweeps
     * know the host is still active and online.
     */
    suspend fun touchRoomHeartbeat(roomCode: String, uid: String, isHost: Boolean) {
        val code = RoomCodeGenerator.normalize(roomCode)
        if (code.isBlank() || uid.isBlank()) return
        val now = System.currentTimeMillis()
        val updates = if (isHost) {
            mapOf(
                "hostLastActiveAtMs" to now,
                "lastActivityAtMs" to now
            )
        } else {
            mapOf("lastActivityAtMs" to now)
        }
        runCatching {
            roomsCollection.document(code).update(updates).awaitLobby()
        }
    }

    /**
     * Reads the current status and mode of any room by code (normalizing user input).
     * Automatically deletes expired/abandoned rooms if encountered.
     */
    suspend fun lookupRoomHeader(rawCode: String): Result<OnlineRoomHeader> = runCatching {
        val code = RoomCodeGenerator.normalize(rawCode)
        require(code.isNotBlank()) { "Please enter a valid room code." }
        val snap = roomsCollection.document(code).get().awaitLobby()
        if (!snap.exists() || isRoomAbandonedOrExpired(snap)) {
            if (snap.exists()) {
                forceExpireAndDeleteRoom(code)
            }
            error("Room $code has expired or was closed by the host.")
        }
        OnlineRoomHeader(
            roomCode = snap.getString("roomCode").orEmpty().ifBlank { snap.id },
            modeId = snap.getString("modeId").orEmpty(),
            status = snap.getString("status").orEmpty(),
            hostUid = snap.getString("hostUid").orEmpty(),
            hostLastActiveAtMs = snap.getLong("hostLastActiveAtMs") ?: 0L
        )
    }

    /**
     * Live listener on `status`, `modeId`, and `hostUid` so MainActivity automatically transitions
     * every connected device when the host launches a game, leaves, goes AFK, or goes offline.
     */
    fun observeRoomHeader(roomCode: String): Flow<OnlineRoomHeader?> = callbackFlow {
        val code = RoomCodeGenerator.normalize(roomCode)
        val registration = roomsCollection.document(code).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Header listener error for $code", error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists() || isRoomAbandonedOrExpired(snapshot)) {
                if (snapshot != null && snapshot.exists()) {
                    // Clean up expired/abandoned document immediately
                    roomsCollection.document(code).delete()
                }
                trySend(null)
            } else {
                trySend(
                    OnlineRoomHeader(
                        roomCode = snapshot.getString("roomCode").orEmpty().ifBlank { snapshot.id },
                        modeId = snapshot.getString("modeId").orEmpty(),
                        status = snapshot.getString("status").orEmpty(),
                        hostUid = snapshot.getString("hostUid").orEmpty(),
                        hostLastActiveAtMs = snapshot.getLong("hostLastActiveAtMs") ?: 0L
                    )
                )
            }
        }
        awaitClose { registration.remove() }
    }

    /**
     * Observes the room creator's `users/{hostUid}` presence document.
     * Emits `true` when the host is confirmed online, `false` the instant the host goes offline.
     */
    fun observeHostOnline(hostUid: String): Flow<Boolean> = callbackFlow {
        if (hostUid.isBlank()) {
            trySend(false)
            close()
            return@callbackFlow
        }
        val registration = usersCollection.document(hostUid).addSnapshotListener { snap, err ->
            if (err != null) return@addSnapshotListener
            if (snap == null || !snap.exists()) {
                trySend(false)
                return@addSnapshotListener
            }
            val onlineFlag = snap.getBoolean(PresenceRepository.FIELD_IS_ONLINE) ?: false
            val lastActive = snap.getLong(PresenceRepository.FIELD_LAST_ACTIVE_AT) ?: 0L
            trySend(PresenceRepository.isCurrentlyOnline(onlineFlag, lastActive))
        }
        awaitClose { registration.remove() }
    }

    fun observeLobby(roomCode: String): Flow<PrivateRoomLobby?> = callbackFlow {
        val code = RoomCodeGenerator.normalize(roomCode)
        val registration = roomsCollection.document(code).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Lobby listener error for $code", error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists() || isRoomAbandonedOrExpired(snapshot)) {
                trySend(null)
            } else {
                trySend(snapshot.toPrivateRoomLobby())
            }
        }
        awaitClose { registration.remove() }
    }

    /**
     * Host selects (or switches) the game mode inside the private room lobby.
     * Immediately updates `modeId`, `maxPlayers`, and host activity timestamps.
     */
    suspend fun selectGameMode(roomCode: String, mode: OnlineGameMode): Result<Unit> = runCatching {
        val code = RoomCodeGenerator.normalize(roomCode)
        val now = System.currentTimeMillis()
        roomsCollection.document(code).update(
            mapOf(
                "modeId" to mode.id,
                "maxPlayers" to mode.maxPlayers,
                "hostLastActiveAtMs" to now,
                "lastActivityAtMs" to now
            )
        ).awaitLobby()
    }

    /**
     * Joins a room that is currently in `selecting_game` status, respecting the
     * current `maxPlayers` cap (which matches the chosen game, or global max if not chosen yet).
     */
    suspend fun joinLobbyRoom(
        rawCode: String,
        uid: String,
        displayName: String,
        initials: String
    ): Result<String> = runCatching {
        val code = RoomCodeGenerator.normalize(rawCode)
        require(code.isNotBlank()) { "Please enter a valid room code." }
        val docRef = roomsCollection.document(code)

        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            if (!snap.exists() || isRoomAbandonedOrExpired(snap)) {
                throw IllegalStateException("Room $code has expired or was closed by the host.")
            }
            val lobby = snap.toPrivateRoomLobby()
            if (lobby.participants.any { it.uid == uid }) {
                return@runTransaction code
            }
            if (lobby.status != STATUS_SELECTING_GAME) {
                throw IllegalStateException("Game already started in room $code.")
            }
            val selectedMode = onlineGameModes.find { it.id == lobby.selectedModeId }
            val effectiveMax = selectedMode?.maxPlayers ?: lobby.maxPlayers
            if (lobby.participants.size >= effectiveMax) {
                val modeLabel = selectedMode?.title?.let { " for $it" }.orEmpty()
                throw IllegalStateException("Room $code is full (max $effectiveMax players$modeLabel).")
            }

            val updated = lobby.participants + RoomParticipant(
                uid = uid,
                displayName = displayName.ifBlank { "Player" },
                initials = initials.ifBlank { "PL" }
            )
            tx.update(
                docRef,
                mapOf(
                    "participants" to updated.map { participantToMap(it) },
                    "lastActivityAtMs" to System.currentTimeMillis()
                )
            )
            code
        }.awaitLobby()
    }

    /**
     * Atomically transitions the private room into the host's selected online game,
     * preserving all joined participants and enforcing the game's max player count.
     */
    suspend fun launchSelectedGame(
        roomCode: String,
        mode: OnlineGameMode,
        tikiTakaEngine: TikiTakaEngine
    ): Result<Unit> = runCatching {
        val code = RoomCodeGenerator.normalize(roomCode)
        val docRef = roomsCollection.document(code)

        val tikiBoard = if (mode.id == "tiki_taka") {
            tikiTakaEngine.generateValidBoard()
        } else {
            null
        }

        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            if (!snap.exists() || isRoomAbandonedOrExpired(snap)) {
                throw IllegalStateException("Room $code no longer exists.")
            }
            val lobby = snap.toPrivateRoomLobby()
            if (lobby.participants.size > mode.maxPlayers) {
                throw IllegalStateException(
                    "${mode.title} supports up to ${mode.maxPlayers} players, " +
                        "but ${lobby.participants.size} are currently in the room."
                )
            }

            val now = System.currentTimeMillis()

            when (mode.id) {
                "tiki_taka" -> {
                    val (rows, cols) = tikiBoard ?: error("Could not generate Tiki Taka board.")
                    val host = lobby.participants.firstOrNull { it.uid == lobby.hostUid }
                        ?: lobby.participants.firstOrNull()
                        ?: error("Room has no host.")
                    val guest = lobby.participants.firstOrNull { it.uid != host.uid }

                    val updates = hashMapOf<String, Any>(
                        "modeId" to "tiki_taka",
                        "maxPlayers" to mode.maxPlayers,
                        "status" to if (guest != null) {
                            TikiTakaOnlineRepository.STATUS_PLAYING
                        } else {
                            TikiTakaOnlineRepository.STATUS_WAITING
                        },
                        "hostUid" to host.uid,
                        "hostName" to host.displayName,
                        "hostInitials" to host.initials,
                        "guestUid" to (guest?.uid ?: ""),
                        "guestName" to (guest?.displayName ?: ""),
                        "guestInitials" to (guest?.initials ?: ""),
                        "rowHeaders" to rows.map { criterionToMap(it) },
                        "colHeaders" to cols.map { criterionToMap(it) },
                        "cells" to List(9) { cellToMap(TikiTakaCell()) },
                        "currentTurn" to "X",
                        "turnStartedAt" to now,
                        "hostLastActiveAtMs" to now,
                        "lastActivityAtMs" to now,
                        "winner" to "",
                        "winReason" to "",
                        "lastEvent" to if (guest != null) {
                            "${guest.displayName} is ready — match started!"
                        } else {
                            "Waiting for opponent to join..."
                        }
                    )
                    tx.update(docRef, updates)
                }

                FindImposterRepository.MODE_ID -> {
                    val updates = hashMapOf<String, Any?>(
                        "modeId" to FindImposterRepository.MODE_ID,
                        "maxPlayers" to mode.maxPlayers,
                        "status" to FindImposterRepository.STATUS_LOBBY,
                        "imposterCount" to 1,
                        "imposterKnowsRole" to true,
                        "imposterHintEnabled" to true,
                        "discussionTimerSeconds" to 90,
                        "poolCategory" to ImposterPoolCategory.TOP_5_LEAGUES.name,
                        "roundNumber" to 1,
                        "roundStartedAt" to 0L,
                        "hostLastActiveAtMs" to now,
                        "lastActivityAtMs" to now,
                        "crewPlayerName" to "",
                        "crewPlayerSubtitle" to "",
                        "imposterPlayerName" to "",
                        "imposterPlayerSubtitle" to "",
                        "imposterHintText" to "",
                        "imposterUids" to emptyList<String>(),
                        "votes" to emptyMap<String, String>()
                    )
                    tx.update(docRef, updates)
                }

                else -> {
                    if (!mode.isQuizDuel) {
                        throw IllegalStateException("Unsupported online game mode: ${mode.title}")
                    }
                    val host = lobby.participants.firstOrNull { it.uid == lobby.hostUid }
                        ?: lobby.participants.firstOrNull()
                        ?: error("Room has no host.")
                    val guest = lobby.participants.firstOrNull { it.uid != host.uid }
                    val seed = Random(System.nanoTime()).nextLong()

                    val updates = hashMapOf<String, Any>(
                        "modeId" to mode.id,
                        "maxPlayers" to 2,
                        "status" to if (guest != null) {
                            OnlineQuizDuelRepository.STATUS_PLAYING
                        } else {
                            OnlineQuizDuelRepository.STATUS_WAITING
                        },
                        "quizSeed" to seed,
                        "roundNumber" to 1,
                        "startedAt" to if (guest != null) now else 0L,
                        "hostLastActiveAtMs" to now,
                        "lastActivityAtMs" to now,
                        "hostUid" to host.uid,
                        "hostName" to host.displayName,
                        "hostInitials" to host.initials,
                        "hostAnswered" to 0,
                        "hostCorrect" to 0,
                        "hostFinished" to false,
                        "hostDurationMs" to 0L,
                        "guestUid" to (guest?.uid ?: ""),
                        "guestName" to (guest?.displayName ?: ""),
                        "guestInitials" to (guest?.initials ?: ""),
                        "guestAnswered" to 0,
                        "guestCorrect" to 0,
                        "guestFinished" to false,
                        "guestDurationMs" to 0L,
                        "winnerUid" to "",
                        "winReason" to "",
                        "lastReactionFromUid" to "",
                        "lastReactionFromName" to "",
                        "lastReactionEmoji" to "",
                        "lastReactionAt" to 0L
                    )
                    tx.update(docRef, updates)
                }
            }
        }.awaitLobby()
    }

    /**
     * Immediately expires and deletes a room document in Firestore (and retracts pending invites).
     */
    suspend fun forceExpireAndDeleteRoom(roomCode: String) {
        val code = RoomCodeGenerator.normalize(roomCode)
        if (code.isBlank()) return
        val docRef = roomsCollection.document(code)
        runCatching { docRef.update("status", STATUS_EXPIRED).awaitLobby() }
        runCatching { docRef.delete().awaitLobby() }
    }

    /**
     * Instant leave/revoke lifecycle handler for EVERY room type:
     * - If [uid] is the room's creator (`hostUid`), the room is IMMEDIATELY expired & deleted.
     * - If [uid] is a non-host participant, they are removed; if the room is now empty, finished,
     *   or the host is already absent/offline, the room is IMMEDIATELY expired & deleted.
     * Returns `true` if the room was destroyed, `false` otherwise.
     */
    suspend fun destroyRoomIfHost(roomCode: String, uid: String): Boolean {
        return runCatching {
            val code = RoomCodeGenerator.normalize(roomCode)
            if (code.isBlank()) return@runCatching false
            val docRef = roomsCollection.document(code)
            val snap = docRef.get().awaitLobby()
            if (!snap.exists()) return@runCatching true

            val hostUid = snap.getString("hostUid").orEmpty()
            val status = snap.getString("status").orEmpty()

            // Creator leaving OR room already abandoned/expired/hostless -> delete immediately
            if (hostUid.isBlank() || hostUid == uid || isRoomAbandonedOrExpired(snap)) {
                forceExpireAndDeleteRoom(code)
                return@runCatching true
            }

            // Multi-participant rooms (`selecting_game` or `find_imposter`)
            val rawParticipants = snap.get("participants") as? List<*>
            if (rawParticipants != null) {
                val lobby = snap.toPrivateRoomLobby()
                val remaining = lobby.participants.filterNot { it.uid == uid }
                val hostStillPresent = remaining.any { it.uid == hostUid }
                if (remaining.isEmpty() || !hostStillPresent) {
                    forceExpireAndDeleteRoom(code)
                    return@runCatching true
                }
                docRef.update(
                    mapOf(
                        "participants" to remaining.map { participantToMap(it) },
                        "lastActivityAtMs" to System.currentTimeMillis()
                    )
                ).awaitLobby()
                return@runCatching false
            }

            // 2-player rooms (`tiki_taka`, quiz duels): if guest leaves, clear guest slot;
            // if the match is finished (or host is missing), close & delete the room immediately.
            val guestUid = snap.getString("guestUid").orEmpty()
            if (guestUid == uid) {
                if (status == TikiTakaOnlineRepository.STATUS_FINISHED || status == OnlineQuizDuelRepository.STATUS_FINISHED) {
                    forceExpireAndDeleteRoom(code)
                    return@runCatching true
                }
                docRef.update(
                    mapOf(
                        "guestUid" to "",
                        "guestName" to "",
                        "guestInitials" to "",
                        "lastActivityAtMs" to System.currentTimeMillis()
                    )
                ).awaitLobby()
            }
            false
        }.getOrDefault(false)
    }

    /**
     * Revokes & deletes EVERY open room created by [hostUid], and expires their pending invites.
     * Called on startup (when not inside a room), sign-out, and right before creating a new room
     * so force-closed apps can never leave zombie rooms behind.
     */
    suspend fun closeAllRoomsHostedBy(hostUid: String): Int {
        if (hostUid.isBlank()) return 0
        return runCatching {
            val docs = roomsCollection
                .whereEqualTo("hostUid", hostUid)
                .get()
                .awaitLobby()
                .documents
            var deleted = 0
            for (doc in docs) {
                runCatching {
                    doc.reference.update("status", STATUS_EXPIRED).awaitLobby()
                }
                runCatching {
                    doc.reference.delete().awaitLobby()
                    deleted += 1
                }
            }
            // Also expire any pending invites previously sent by this host
            runCatching {
                val pendingInvites = invitesCollection
                    .whereEqualTo("fromUid", hostUid)
                    .whereEqualTo("status", "pending")
                    .get()
                    .awaitLobby()
                    .documents
                for (inv in pendingInvites) {
                    runCatching { inv.reference.update("status", "expired").awaitLobby() }
                }
            }
            deleted
        }.getOrDefault(0)
    }

    /**
     * Sweeps `online_rooms` and deletes any expired, empty, or abandoned rooms whose creator
     * stopped heartbeating or left days ago.
     */
    suspend fun purgeExpiredRooms(maxBatch: Long = 100L): Int {
        return runCatching {
            val docs = roomsCollection
                .limit(maxBatch)
                .get()
                .awaitLobby()
                .documents
            val now = System.currentTimeMillis()
            var removed = 0
            for (doc in docs) {
                if (isRoomAbandonedOrExpired(doc, nowMs = now)) {
                    runCatching {
                        doc.reference.delete().awaitLobby()
                        removed += 1
                    }
                }
            }
            removed
        }.getOrDefault(0)
    }

    suspend fun leaveLobby(roomCode: String, uid: String) {
        destroyRoomIfHost(roomCode, uid)
    }

    private fun participantToMap(p: RoomParticipant): Map<String, String> = mapOf(
        "uid" to p.uid,
        "displayName" to p.displayName,
        "initials" to p.initials
    )

    private fun criterionToMap(c: GridCriterion): Map<String, String> = mapOf(
        "type" to c.type.name,
        "value" to c.value,
        "label" to c.label
    )

    private fun cellToMap(cell: TikiTakaCell): Map<String, String> = mapOf(
        "mark" to cell.mark,
        "playerName" to cell.playerName,
        "displayName" to cell.displayName
    )

    private fun DocumentSnapshot.toPrivateRoomLobby(): PrivateRoomLobby {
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
        val defaultMax = onlineGameModes.maxOfOrNull { it.maxPlayers } ?: 8
        return PrivateRoomLobby(
            roomCode = getString("roomCode").orEmpty().ifBlank { id },
            status = getString("status").orEmpty().ifBlank { STATUS_SELECTING_GAME },
            selectedModeId = getString("modeId").orEmpty(),
            maxPlayers = getLong("maxPlayers")?.toInt() ?: defaultMax,
            hostUid = getString("hostUid").orEmpty(),
            participants = participants
        )
    }

    companion object {
        private const val TAG = "PrivateRoomRepo"
        private const val COLLECTION_ROOMS = "online_rooms"
        private const val COLLECTION_GAME_INVITES = "game_invites"
        private const val COLLECTION_USERS = "users"
        const val STATUS_SELECTING_GAME = "selecting_game"
        const val STATUS_EXPIRED = "expired"

        /** Unstarted room maximum wait window (3 minutes). */
        const val ROOM_WAIT_TTL_MS = 3 * 60 * 1000L

        /** Host writes a room heartbeat every 10 seconds while active inside the room. */
        const val HOST_HEARTBEAT_INTERVAL_MS = 10_000L

        /** If the room creator does not interact for 90 seconds, the room immediately closes (AFK). */
        const val HOST_AFK_TIMEOUT_MS = 90_000L

        /** If no host heartbeat has arrived for 35 seconds, the host is offline -> close immediately. */
        const val HOST_OFFLINE_GRACE_MS = 35_000L

        /** Finished matches with no rematch activity expire after 60 seconds. */
        const val FINISHED_ROOM_TTL_MS = 60_000L

        /**
         * Pure lifecycle evaluator used by Android listeners, Quick Match, Admin Desktop, and unit tests.
         * Returns `true` whenever a room is expired, emptied, finished & idle, or its creator went AFK/offline.
         */
        fun isRoomAbandonedOrExpired(
            status: String,
            hostUid: String,
            createdAtMs: Long,
            hostLastActiveAtMs: Long,
            lastActivityAtMs: Long,
            hasParticipantsList: Boolean,
            participantCount: Int,
            hostOnlineFlag: Boolean? = null,
            nowMs: Long = System.currentTimeMillis()
        ): Boolean {
            if (status.equals(STATUS_EXPIRED, ignoreCase = true)) return true
            if (hostUid.isBlank()) return true
            if (hasParticipantsList && participantCount <= 0) return true
            if (hostOnlineFlag == false) return true

            // Active host heartbeat check: if the room uses heartbeats and host went silent > 35s -> offline/closed
            if (hostLastActiveAtMs > 0L) {
                if ((nowMs - hostLastActiveAtMs) >= HOST_OFFLINE_GRACE_MS) return true
            } else {
                // Legacy room created before heartbeats existed: expire after ROOM_WAIT_TTL_MS (3 min)
                val referenceMs = maxOf(lastActivityAtMs, createdAtMs)
                if (referenceMs <= 0L || (nowMs - referenceMs) >= ROOM_WAIT_TTL_MS) return true
            }

            // Finished rooms should not linger after players are done
            if (status.equals("finished", ignoreCase = true)) {
                val ref = maxOf(lastActivityAtMs, hostLastActiveAtMs, createdAtMs)
                if (ref > 0L && (nowMs - ref) >= FINISHED_ROOM_TTL_MS) return true
            }

            // Unstarted waiting lobbies also respect the 3-minute waiting TTL
            val isWaitingState = status == STATUS_SELECTING_GAME ||
                status == TikiTakaOnlineRepository.STATUS_WAITING ||
                status == FindImposterRepository.STATUS_LOBBY
            if (isWaitingState && createdAtMs > 0L && (nowMs - createdAtMs) >= ROOM_WAIT_TTL_MS) {
                return true
            }

            return false
        }

        fun isRoomAbandonedOrExpired(
            snap: DocumentSnapshot,
            nowMs: Long = System.currentTimeMillis()
        ): Boolean {
            val status = snap.getString("status").orEmpty()
            val hostUid = snap.getString("hostUid").orEmpty()
            val createdMs = snap.getLong("createdAtMs")
                ?: snap.getTimestamp("createdAt")?.toDate()?.time
                ?: 0L
            val hostLastActiveMs = snap.getLong("hostLastActiveAtMs") ?: 0L
            val lastActivityMs = snap.getLong("lastActivityAtMs") ?: 0L
            val rawParticipants = snap.get("participants") as? List<*>
            return isRoomAbandonedOrExpired(
                status = status,
                hostUid = hostUid,
                createdAtMs = createdMs,
                hostLastActiveAtMs = hostLastActiveMs,
                lastActivityAtMs = lastActivityMs,
                hasParticipantsList = rawParticipants != null,
                participantCount = rawParticipants?.size ?: 0,
                nowMs = nowMs
            )
        }

        fun isUnstartedRoomExpired(
            snap: DocumentSnapshot,
            nowMs: Long = System.currentTimeMillis()
        ): Boolean = isRoomAbandonedOrExpired(snap, nowMs)
    }
}

private suspend fun <T> Task<T>.awaitLobby(): T =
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
