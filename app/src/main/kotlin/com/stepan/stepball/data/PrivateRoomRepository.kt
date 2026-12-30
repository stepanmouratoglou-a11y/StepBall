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

    /**
     * Creates a generic private room without locking it to any specific game mode yet.
     * The host selects one of [onlineGameModes] inside the room lobby, which sets the
     * room's player cap accordingly.
     */
    suspend fun createGenericPrivateRoom(
        hostUid: String,
        hostName: String,
        hostInitials: String
    ): Result<String> = runCatching {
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
            "createdAt" to FieldValue.serverTimestamp()
        )

        roomsCollection.document(code).set(data).awaitLobby()
        code
    }

    /**
     * Reads the current status and mode of any room by code (normalizing user input).
     */
    suspend fun lookupRoomHeader(rawCode: String): Result<OnlineRoomHeader> = runCatching {
        val code = RoomCodeGenerator.normalize(rawCode)
        require(code.isNotBlank()) { "Please enter a valid room code." }
        val snap = roomsCollection.document(code).get().awaitLobby()
        if (!snap.exists() || isUnstartedRoomExpired(snap)) {
            if (snap.exists() && snap.getString("status") != STATUS_EXPIRED) {
                roomsCollection.document(code).update("status", STATUS_EXPIRED)
            }
            error("Room $code has expired or was closed by the host.")
        }
        OnlineRoomHeader(
            roomCode = snap.getString("roomCode").orEmpty().ifBlank { snap.id },
            modeId = snap.getString("modeId").orEmpty(),
            status = snap.getString("status").orEmpty()
        )
    }

    /**
     * Live listener on `status` and `modeId` so MainActivity automatically transitions
     * every connected device when the host launches a selected online game.
     */
    fun observeRoomHeader(roomCode: String): Flow<OnlineRoomHeader?> = callbackFlow {
        val code = RoomCodeGenerator.normalize(roomCode)
        val registration = roomsCollection.document(code).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Header listener error for $code", error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists() || snapshot.getString("status") == STATUS_EXPIRED) {
                trySend(null)
            } else {
                trySend(
                    OnlineRoomHeader(
                        roomCode = snapshot.getString("roomCode").orEmpty().ifBlank { snapshot.id },
                        modeId = snapshot.getString("modeId").orEmpty(),
                        status = snapshot.getString("status").orEmpty()
                    )
                )
            }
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
            if (snapshot == null || !snapshot.exists() || snapshot.getString("status") == STATUS_EXPIRED) {
                trySend(null)
            } else {
                trySend(snapshot.toPrivateRoomLobby())
            }
        }
        awaitClose { registration.remove() }
    }

    /**
     * Host selects (or switches) the game mode inside the private room lobby.
     * Immediately updates `modeId` and `maxPlayers` in Firestore so the player cap
     * dynamically reflects the chosen game.
     */
    suspend fun selectGameMode(roomCode: String, mode: OnlineGameMode): Result<Unit> = runCatching {
        val code = RoomCodeGenerator.normalize(roomCode)
        roomsCollection.document(code).update(
            mapOf(
                "modeId" to mode.id,
                "maxPlayers" to mode.maxPlayers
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
            if (!snap.exists() || isUnstartedRoomExpired(snap)) {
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
            tx.update(docRef, "participants", updated.map { participantToMap(it) })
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
            if (!snap.exists()) {
                throw IllegalStateException("Room $code no longer exists.")
            }
            val lobby = snap.toPrivateRoomLobby()
            if (lobby.participants.size > mode.maxPlayers) {
                throw IllegalStateException(
                    "${mode.title} supports up to ${mode.maxPlayers} players, " +
                        "but ${lobby.participants.size} are currently in the room."
                )
            }

            when (mode.id) {
                "tiki_taka" -> {
                    val (rows, cols) = tikiBoard ?: error("Could not generate Tiki Taka board.")
                    val host = lobby.participants.firstOrNull { it.uid == lobby.hostUid }
                        ?: lobby.participants.firstOrNull()
                        ?: error("Room has no host.")
                    val guest = lobby.participants.firstOrNull { it.uid != host.uid }
                    val now = System.currentTimeMillis()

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
                    val now = System.currentTimeMillis()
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
     * Destroys the room document in Firestore if [uid] is the room's host/creator.
     * If [uid] is a non-host participant in a lobby, removes them cleanly from the participant list.
     * Returns `true` if the room was destroyed (host left), `false` otherwise.
     */
    suspend fun destroyRoomIfHost(roomCode: String, uid: String): Boolean {
        return runCatching {
            val code = RoomCodeGenerator.normalize(roomCode)
            if (code.isBlank()) return@runCatching false
            val docRef = roomsCollection.document(code)
            val snap = docRef.get().awaitLobby()
            if (!snap.exists()) return@runCatching false

            val hostUid = snap.getString("hostUid").orEmpty()
            if (hostUid == uid) {
                // Immediately mark expired first so nobody can join even if delete is slow/retried
                runCatching { docRef.update("status", STATUS_EXPIRED).awaitLobby() }
                runCatching { docRef.delete().awaitLobby() }
                return@runCatching true
            }

            if (snap.getString("status") == STATUS_SELECTING_GAME) {
                val lobby = snap.toPrivateRoomLobby()
                val remaining = lobby.participants.filterNot { it.uid == uid }
                docRef.update(
                    mapOf("participants" to remaining.map { participantToMap(it) })
                ).awaitLobby()
            }
            false
        }.getOrDefault(false)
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
        const val STATUS_SELECTING_GAME = "selecting_game"
        const val STATUS_EXPIRED = "expired"
        const val ROOM_WAIT_TTL_MS = 3 * 60 * 1000L

        fun isUnstartedRoomExpired(
            snap: DocumentSnapshot,
            nowMs: Long = System.currentTimeMillis()
        ): Boolean {
            val status = snap.getString("status").orEmpty()
            if (status == STATUS_EXPIRED) return true
            val isWaitingState = status == STATUS_SELECTING_GAME ||
                status == TikiTakaOnlineRepository.STATUS_WAITING ||
                status == FindImposterRepository.STATUS_LOBBY
            if (!isWaitingState) return false
            val createdMs = snap.getLong("createdAtMs")
                ?: snap.getTimestamp("createdAt")?.toDate()?.time
                ?: 0L
            return createdMs > 0L && (nowMs - createdMs) >= ROOM_WAIT_TTL_MS
        }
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
