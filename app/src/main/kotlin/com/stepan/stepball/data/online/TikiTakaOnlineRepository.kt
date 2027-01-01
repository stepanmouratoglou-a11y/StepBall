package com.stepan.stepball.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.stepan.stepball.model.CriterionType
import com.stepan.stepball.model.GameInvite
import com.stepan.stepball.model.GridCriterion
import com.stepan.stepball.model.GridPlayer
import com.stepan.stepball.model.TikiTakaCell
import com.stepan.stepball.model.TikiTakaRoom
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.random.Random

class TikiTakaOnlineRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val roomsCollection get() = firestore.collection(COLLECTION_ROOMS)
    private val invitesCollection get() = firestore.collection(COLLECTION_GAME_INVITES)
    private val inviteSendLock = Any()
    private val inFlightInviteKeys = mutableSetOf<String>()
    private val recentSentInvites = mutableMapOf<String, Long>()
    suspend fun createRoom(
        hostUid: String,
        hostName: String,
        hostInitials: String,
        engine: TikiTakaEngine,
        isPublic: Boolean = false,
        modeId: String = "tiki_taka"
    ): Result<String> = runCatching {
        PrivateRoomRepository(firestore).closeAllRoomsHostedBy(hostUid)
        val (rows, cols) = engine.generateValidBoard()
        val code = generateUniqueRoomCode()
        val now = System.currentTimeMillis()

        val roomData = hashMapOf<String, Any>(
            "roomCode" to code,
            "modeId" to modeId,
            "status" to STATUS_WAITING,
            "isPublic" to isPublic,
            "maxPlayers" to 2,
            "hostUid" to hostUid,
            "hostName" to hostName.ifBlank { "Player" },
            "hostInitials" to hostInitials.ifBlank { "P1" },
            "guestUid" to "",
            "guestName" to "",
            "guestInitials" to "",
            "rowHeaders" to rows.map { criterionToMap(it) },
            "colHeaders" to cols.map { criterionToMap(it) },
            "cells" to List(9) { cellToMap(TikiTakaCell()) },
            "currentTurn" to "X",
            "turnStartedAt" to now,
            "winner" to "",
            "winReason" to "",
            "lastEvent" to "",
            "createdAtMs" to now,
            "hostLastActiveAtMs" to now,
            "lastActivityAtMs" to now,
            "createdAt" to FieldValue.serverTimestamp()
        )

        roomsCollection.document(code).set(roomData).awaitOnline()
        code
    }

    suspend fun findOrCreateQuickMatch(
        uid: String,
        displayName: String,
        initials: String,
        engine: TikiTakaEngine,
        modeId: String = "tiki_taka"
    ): Result<String> = runCatching {
        val openRooms = roomsCollection
            .whereEqualTo("modeId", modeId)
            .whereEqualTo("isPublic", true)
            .whereEqualTo("status", STATUS_WAITING)
            .limit(10)
            .get()
            .awaitOnline()
            .documents

        for (doc in openRooms) {
            if (PrivateRoomRepository.isUnstartedRoomExpired(doc)) {
                runCatching { roomsCollection.document(doc.id).delete() }
                continue
            }
            val hostUid = doc.getString("hostUid").orEmpty()
            val guestUid = doc.getString("guestUid").orEmpty()
            if (hostUid.isNotBlank() && hostUid != uid && guestUid.isBlank()) {
                val joined = joinRoomByCode(doc.id, uid, displayName, initials)
                if (joined.isSuccess) {
                    return@runCatching doc.id
                }
            }
        }

        createRoom(
            hostUid = uid,
            hostName = displayName,
            hostInitials = initials,
            engine = engine,
            isPublic = true,
            modeId = modeId
        ).getOrThrow()
    }

    suspend fun joinRoomByCode(
        rawCode: String,
        guestUid: String,
        guestName: String,
        guestInitials: String
    ): Result<String> = runCatching {
        val code = normalizeRoomCode(rawCode)
        require(code.isNotBlank()) { "Please enter a valid room code." }

        val docRef = roomsCollection.document(code)
        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            if (!snap.exists() || PrivateRoomRepository.isUnstartedRoomExpired(snap)) {
                throw IllegalStateException("Room $code has expired or was closed by the host.")
            }
            val hostUid = snap.getString("hostUid").orEmpty()
            val existingGuestUid = snap.getString("guestUid").orEmpty()
            val status = snap.getString("status").orEmpty()

            // Re-entering your own room is allowed
            if (hostUid == guestUid || existingGuestUid == guestUid) {
                return@runTransaction code
            }
            if (existingGuestUid.isNotBlank()) {
                throw IllegalStateException("Room $code is already full (max 2 players).")
            }
            if (status == STATUS_FINISHED) {
                throw IllegalStateException("Match in room $code has already ended.")
            }

            tx.update(
                docRef,
                mapOf(
                    "guestUid" to guestUid,
                    "guestName" to guestName.ifBlank { "Opponent" },
                    "guestInitials" to guestInitials.ifBlank { "P2" },
                    "status" to STATUS_PLAYING,
                    "turnStartedAt" to System.currentTimeMillis(),
                    "lastActivityAtMs" to System.currentTimeMillis(),
                    "lastEvent" to "${guestName.ifBlank { "Opponent" }} joined the match!"
                )
            )
            code
        }.awaitOnline()
    }

    fun observeRoom(roomCode: String): Flow<TikiTakaRoom?> = callbackFlow {
        val code = normalizeRoomCode(roomCode)
        val registration = roomsCollection.document(code).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Room $code listener error", error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(null)
            } else {
                runCatching { snapshot.toTikiTakaRoom() }
                    .onSuccess { trySend(it) }
                    .onFailure { Log.w(TAG, "Failed to parse room $code", it) }
            }
        }
        awaitClose { registration.remove() }
    }

    suspend fun cancelWaitingRoom(roomCode: String, uid: String) {
        runCatching {
            val code = normalizeRoomCode(roomCode)
            val docRef = roomsCollection.document(code)
            val snap = docRef.get().awaitOnline()
            if (snap.exists() &&
                snap.getString("hostUid") == uid &&
                snap.getString("status") == STATUS_WAITING
            ) {
                docRef.delete().awaitOnline()
            }
        }
    }

    suspend fun submitMove(
        roomCode: String,
        uid: String,
        cellIndex: Int,
        chosenPlayer: GridPlayer,
        engine: TikiTakaEngine
    ): Result<Boolean> = runCatching {
        val code = normalizeRoomCode(roomCode)
        val docRef = roomsCollection.document(code)

        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            if (!snap.exists() || PrivateRoomRepository.isUnstartedRoomExpired(snap)) {
                throw IllegalStateException("Room $code has expired or was closed by the host.")
            }
            val room = snap.toTikiTakaRoom()
            if (room.status != STATUS_PLAYING) {
                throw IllegalStateException("Waiting for match to start.")
            }
            if (room.rowHeaders.size < 3 || room.colHeaders.size < 3 || room.cells.size < 9) {
                throw IllegalStateException("Board is still syncing. Please try again.")
            }
            val myMark = room.markFor(uid)
            if (myMark.isBlank() || room.currentTurn != myMark) {
                throw IllegalStateException("It's not your turn.")
            }
            if (cellIndex !in 0..8 || room.cells[cellIndex].mark.isNotBlank()) {
                throw IllegalStateException("That square is already claimed.")
            }
            if (room.cells.any { it.playerName.equals(chosenPlayer.name, ignoreCase = true) }) {
                throw IllegalStateException("${chosenPlayer.name} has already been used on this board.")
            }

            val rowCriterion = room.rowHeaders[cellIndex / 3]
            val colCriterion = room.colHeaders[cellIndex % 3]
            val nextTurn = if (myMark == "X") "O" else "X"
            val now = System.currentTimeMillis()
            val actorName = if (myMark == "X") room.hostName else room.guestName

            val isValid = engine.matchesBoth(chosenPlayer, rowCriterion, colCriterion)
            if (!isValid) {
                tx.update(
                    docRef,
                    mapOf(
                        "currentTurn" to nextTurn,
                        "turnStartedAt" to now,
                        "lastEvent" to "${chosenPlayer.surname} doesn't fit ${rowCriterion.label} × ${colCriterion.label} — turn passed!"
                    )
                )
                return@runTransaction false
            }

            val updatedCells = room.cells.toMutableList()
            updatedCells[cellIndex] = TikiTakaCell(
                mark = myMark,
                playerName = chosenPlayer.name,
                displayName = chosenPlayer.surname
            )

            val hasWon = WIN_LINES.any { (a, b, c) ->
                updatedCells[a].mark == myMark &&
                    updatedCells[b].mark == myMark &&
                    updatedCells[c].mark == myMark
            }
            val isDraw = !hasWon && updatedCells.all { it.mark.isNotBlank() }

            val updates = hashMapOf<String, Any>(
                "cells" to updatedCells.map { cellToMap(it) },
                "turnStartedAt" to now
            )

            when {
                hasWon -> {
                    updates["status"] = STATUS_FINISHED
                    updates["winner"] = myMark
                    updates["winReason"] = "Three in a row"
                    updates["lastEvent"] = "$actorName claimed ${chosenPlayer.surname} for the win!"
                }
                isDraw -> {
                    updates["status"] = STATUS_FINISHED
                    updates["winner"] = "DRAW"
                    updates["winReason"] = "All 9 cells filled"
                    updates["lastEvent"] = "Draw! All 9 cells completed."
                }
                else -> {
                    updates["currentTurn"] = nextTurn
                    updates["lastEvent"] = "$actorName placed ${chosenPlayer.surname}"
                }
            }

            tx.update(docRef, updates)
            true
        }.awaitOnline()
    }

    suspend fun timeoutTurn(roomCode: String, expectedTurn: String) {
        runCatching {
            val code = normalizeRoomCode(roomCode)
            val docRef = roomsCollection.document(code)
            firestore.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) return@runTransaction
                val room = snap.toTikiTakaRoom()
                if (room.status != STATUS_PLAYING || room.currentTurn != expectedTurn) return@runTransaction
                val nextTurn = if (expectedTurn == "X") "O" else "X"
                tx.update(
                    docRef,
                    mapOf(
                        "currentTurn" to nextTurn,
                        "turnStartedAt" to System.currentTimeMillis(),
                        "lastEvent" to "Time ran out — turn passed!"
                    )
                )
            }.awaitOnline()
        }
    }
    suspend fun forfeitRoom(roomCode: String, uid: String) {
        runCatching {
            val code = normalizeRoomCode(roomCode)
            val docRef = roomsCollection.document(code)
            firestore.runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) return@runTransaction
                val room = snap.toTikiTakaRoom()
                if (room.status == STATUS_FINISHED) return@runTransaction
                val myMark = room.markFor(uid)
                if (myMark.isBlank()) return@runTransaction
                val winnerMark = if (myMark == "X") "O" else "X"
                val quitterName = if (myMark == "X") room.hostName else room.guestName
                tx.update(
                    docRef,
                    mapOf(
                        "status" to STATUS_FINISHED,
                        "winner" to winnerMark,
                        "winReason" to "$quitterName forfeited",
                        "lastEvent" to "$quitterName forfeited the match."
                    )
                )
            }.awaitOnline()
        }
    }
    suspend fun resetRoomWithNewBoard(
        roomCode: String,
        engine: TikiTakaEngine
    ): Result<Unit> = runCatching {
        val code = normalizeRoomCode(roomCode)
        val (rows, cols) = engine.generateValidBoard()
        roomsCollection.document(code).update(
            mapOf(
                "status" to STATUS_PLAYING,
                "rowHeaders" to rows.map { criterionToMap(it) },
                "colHeaders" to cols.map { criterionToMap(it) },
                "cells" to List(9) { cellToMap(TikiTakaCell()) },
                "currentTurn" to if (Random.nextBoolean()) "X" else "O",
                "turnStartedAt" to System.currentTimeMillis(),
                "winner" to "",
                "winReason" to "",
                "lastEvent" to "Rematch started with a fresh grid!"
            )
        ).awaitOnline()
    }

    suspend fun sendGameInvite(
        fromUid: String,
        fromName: String,
        toUid: String,
        roomCode: String,
        modeId: String = "tiki_taka",
        modeTitle: String = "Tiki Taka"
    ): Result<Unit> = runCatching {
        require(fromUid.isNotBlank() && toUid.isNotBlank()) { "Invalid player information." }
        require(fromUid != toUid) { "You cannot invite yourself." }

        val normalizedCode = normalizeRoomCode(roomCode)
        require(normalizedCode.isNotBlank()) { "Invalid room code." }

        val now = System.currentTimeMillis()
        val inviteKey = "${fromUid}_${toUid}_${normalizedCode}"
        synchronized(inviteSendLock) {
            val cachedExpiry = recentSentInvites[inviteKey]
            if (inviteKey in inFlightInviteKeys || (cachedExpiry != null && now < cachedExpiry)) {
                throw IllegalStateException("Invite already sent to this friend for room $normalizedCode.")
            }
            inFlightInviteKeys.add(inviteKey)
        }

        try {
            val existingSent = invitesCollection
                .whereEqualTo("fromUid", fromUid)
                .get()
                .awaitOnline()
                .documents

            for (doc in existingSent) {
                val docToUid = doc.getString("toUid").orEmpty()
                val docStatus = doc.getString("status").orEmpty()
                if (docToUid != toUid || docStatus != "pending") continue

                val docRoomCode = normalizeRoomCode(doc.getString("roomCode").orEmpty())
                val createdMs = doc.getLong("createdAtMs")
                    ?: doc.getTimestamp("createdAt")?.toDate()?.time
                    ?: 0L
                val expiresMs = doc.getLong("expiresAtMs")
                    ?: if (createdMs > 0L) createdMs + GameInvite.INVITE_TTL_MS else 0L
                val expired = expiresMs > 0L && now >= expiresMs

                if (!expired && docRoomCode == normalizedCode) {
                    synchronized(inviteSendLock) {
                        if (expiresMs > now) {
                            recentSentInvites[inviteKey] = expiresMs
                        }
                    }
                    throw IllegalStateException("Invite already sent to this friend for room $normalizedCode.")
                }
            }

            val expiresAt = now + GameInvite.INVITE_TTL_MS
            val data = hashMapOf<String, Any>(
                "fromUid" to fromUid,
                "fromName" to fromName.ifBlank { "Player" },
                "toUid" to toUid,
                "roomCode" to normalizedCode,
                "modeId" to modeId,
                "modeTitle" to modeTitle,
                "status" to "pending",
                "createdAtMs" to now,
                "expiresAtMs" to expiresAt,
                "createdAt" to FieldValue.serverTimestamp()
            )
            invitesCollection.add(data).awaitOnline()
            synchronized(inviteSendLock) {
                recentSentInvites[inviteKey] = expiresAt
            }
        } finally {
            synchronized(inviteSendLock) {
                inFlightInviteKeys.remove(inviteKey)
            }
        }
    }

    fun observeIncomingGameInvites(uid: String): Flow<List<GameInvite>> = callbackFlow {
        val registration = invitesCollection
            .whereEqualTo("toUid", uid)
            .whereEqualTo("status", "pending")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    android.util.Log.w(TAG, "observeIncomingGameInvites error", error)
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val now = System.currentTimeMillis()
                val activeInvites = mutableListOf<GameInvite>()

                snapshot?.documents.orEmpty().forEach { doc ->
                    val roomCode = doc.getString("roomCode").orEmpty()
                    if (roomCode.isBlank()) return@forEach

                    val createdMs = doc.getLong("createdAtMs")
                        ?: doc.getTimestamp("createdAt")?.toDate()?.time
                        ?: now
                    val expiresMs = doc.getLong("expiresAtMs")
                        ?: (createdMs + GameInvite.INVITE_TTL_MS)

                    val invite = GameInvite(
                        id = doc.id,
                        fromUid = doc.getString("fromUid").orEmpty(),
                        fromName = doc.getString("fromName").orEmpty().ifBlank { "Player" },
                        toUid = doc.getString("toUid").orEmpty(),
                        roomCode = normalizeRoomCode(roomCode),
                        modeId = doc.getString("modeId").orEmpty().ifBlank { "tiki_taka" },
                        modeTitle = doc.getString("modeTitle").orEmpty().ifBlank { "Tiki Taka" },
                        status = doc.getString("status").orEmpty().ifBlank { "pending" },
                        createdAtMs = createdMs,
                        expiresAtMs = expiresMs
                    )

                    if (invite.isExpired(now)) {
                        // Mark expired in Firestore so stale pending invites don't accumulate
                        invitesCollection.document(doc.id).update("status", "expired")
                            .addOnFailureListener { e -> Log.w(TAG, "Failed to expire invite ${doc.id}", e) }
                    } else {
                        activeInvites.add(invite)
                    }
                }

                // Deduplicate by (fromUid, roomCode), keeping the most recent active invite
                val deduplicated = deduplicateActiveInvites(activeInvites, now)
                val keptIds = deduplicated.map { it.id }.toSet()
                activeInvites.forEach { invite ->
                    if (invite.id !in keptIds) {
                        invitesCollection.document(invite.id).update("status", "expired")
                            .addOnFailureListener { e -> Log.w(TAG, "Failed to expire duplicate invite ${invite.id}", e) }
                    }
                }
                trySend(deduplicated)
            }
        awaitClose { registration.remove() }
    }

    suspend fun respondToGameInvite(inviteId: String, status: String) {
        runCatching {
            invitesCollection.document(inviteId).update("status", status).awaitOnline()
        }
    }

    /**
     * Retracts (cancels) all pending game invites sent by [fromUid] for [roomCode]
     * when the room creator leaves and destroys the room.
     */
    suspend fun retractInvitesForRoom(roomCode: String, fromUid: String) {
        runCatching {
            val normalizedCode = normalizeRoomCode(roomCode)
            if (normalizedCode.isBlank() || fromUid.isBlank()) return
            val snapshot = invitesCollection
                .whereEqualTo("fromUid", fromUid)
                .whereEqualTo("status", "pending")
                .get()
                .awaitOnline()

            snapshot.documents.forEach { doc ->
                val docCode = normalizeRoomCode(doc.getString("roomCode").orEmpty())
                if (docCode == normalizedCode) {
                    invitesCollection.document(doc.id)
                        .update("status", "cancelled")
                        .awaitOnline()
                }
            }
            synchronized(inviteSendLock) {
                recentSentInvites.keys.removeAll { it.endsWith("_$normalizedCode") }
            }
        }.onFailure { e ->
            Log.w(TAG, "Failed to retract invites for room $roomCode", e)
        }
    }

    private suspend fun generateUniqueRoomCode(): String =
        RoomCodeGenerator.generateUniqueCode(roomsCollection)

    private fun normalizeRoomCode(raw: String): String =
        RoomCodeGenerator.normalize(raw)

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

    private fun DocumentSnapshot.toTikiTakaRoom(): TikiTakaRoom {
        val rawRows = (get("rowHeaders") as? List<*>)?.mapNotNull { it as? Map<*, *> }.orEmpty()
        val rawCols = (get("colHeaders") as? List<*>)?.mapNotNull { it as? Map<*, *> }.orEmpty()
        val rawCells = (get("cells") as? List<*>)?.map { it as? Map<*, *> }.orEmpty()

        fun parseCriterion(map: Map<*, *>): GridCriterion {
            val typeStr = map["type"] as? String ?: CriterionType.CLUB.name
            val type = runCatching { CriterionType.valueOf(typeStr) }.getOrDefault(CriterionType.CLUB)
            val value = map["value"] as? String ?: ""
            val label = map["label"] as? String ?: value
            return GridCriterion(type = type, value = value, label = label)
        }

        val cells = List(9) { idx ->
            val m = rawCells.getOrNull(idx)
            TikiTakaCell(
                mark = m?.get("mark") as? String ?: "",
                playerName = m?.get("playerName") as? String ?: "",
                displayName = m?.get("displayName") as? String ?: ""
            )
        }

        return TikiTakaRoom(
            roomCode = getString("roomCode").orEmpty().ifBlank { id },
            modeId = getString("modeId").orEmpty().ifBlank { "tiki_taka" },
            status = getString("status").orEmpty().ifBlank { STATUS_WAITING },
            isPublic = getBoolean("isPublic") ?: false,
            hostUid = getString("hostUid").orEmpty(),
            hostName = getString("hostName").orEmpty(),
            hostInitials = getString("hostInitials").orEmpty(),
            guestUid = getString("guestUid").orEmpty(),
            guestName = getString("guestName").orEmpty(),
            guestInitials = getString("guestInitials").orEmpty(),
            rowHeaders = rawRows.map { parseCriterion(it) },
            colHeaders = rawCols.map { parseCriterion(it) },
            cells = cells,
            currentTurn = getString("currentTurn").orEmpty().ifBlank { "X" },
            turnStartedAt = getLong("turnStartedAt") ?: 0L,
            winner = getString("winner").orEmpty(),
            winReason = getString("winReason").orEmpty(),
            lastEvent = getString("lastEvent").orEmpty()
        )
    }

    companion object {
        private const val TAG = "TikiTakaOnlineRepo"
        private const val COLLECTION_ROOMS = "online_rooms"
        private const val COLLECTION_GAME_INVITES = "game_invites"

        const val STATUS_WAITING = "waiting"
        const val STATUS_PLAYING = "playing"
        const val STATUS_FINISHED = "finished"

        fun deduplicateActiveInvites(
            invites: List<GameInvite>,
            nowMs: Long = System.currentTimeMillis()
        ): List<GameInvite> = invites
            .filterNot { it.isExpired(nowMs) }
            .sortedByDescending { it.createdAtMs }
            .distinctBy { "${it.fromUid}_${RoomCodeGenerator.normalize(it.roomCode)}" }

        private val WIN_LINES = listOf(
            Triple(0, 1, 2),
            Triple(3, 4, 5),
            Triple(6, 7, 8),
            Triple(0, 3, 6),
            Triple(1, 4, 7),
            Triple(2, 5, 8),
            Triple(0, 4, 8),
            Triple(2, 4, 6)
        )
    }
}

private suspend fun <T> Task<T>.awaitOnline(): T =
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
