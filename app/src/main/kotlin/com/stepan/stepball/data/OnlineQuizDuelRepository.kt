package com.stepan.stepball.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.stepan.stepball.model.OnlineGameMode
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlin.math.abs
import kotlin.random.Random

data class QuizDuelRoom(
    val roomCode: String = "",
    val modeId: String = "",
    val status: String = OnlineQuizDuelRepository.STATUS_WAITING,
    val isPublic: Boolean = false,
    val quizSeed: Long = 0L,
    val roundNumber: Int = 1,
    val startedAt: Long = 0L,
    val hostUid: String = "",
    val hostName: String = "",
    val hostInitials: String = "",
    val hostAnswered: Int = 0,
    val hostCorrect: Int = 0,
    val hostFinished: Boolean = false,
    val hostDurationMs: Long = 0L,
    val guestUid: String = "",
    val guestName: String = "",
    val guestInitials: String = "",
    val guestAnswered: Int = 0,
    val guestCorrect: Int = 0,
    val guestFinished: Boolean = false,
    val guestDurationMs: Long = 0L,
    val winnerUid: String = "",
    val winReason: String = "",
    val lastReactionFromUid: String = "",
    val lastReactionFromName: String = "",
    val lastReactionEmoji: String = "",
    val lastReactionAt: Long = 0L
) {
    fun isHost(uid: String): Boolean = hostUid.isNotBlank() && hostUid == uid
    fun opponentUid(myUid: String): String = if (isHost(myUid)) guestUid else hostUid
    fun opponentName(myUid: String): String = if (isHost(myUid)) guestName else hostName
    fun opponentInitials(myUid: String): String = if (isHost(myUid)) guestInitials else hostInitials
}

class OnlineQuizDuelRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val roomsCollection get() = firestore.collection(COLLECTION_ROOMS)

    suspend fun createRoom(
        hostUid: String,
        hostName: String,
        hostInitials: String,
        mode: OnlineGameMode,
        isPublic: Boolean = false
    ): Result<String> = runCatching {
        PrivateRoomRepository(firestore).closeAllRoomsHostedBy(hostUid)
        val code = RoomCodeGenerator.generateUniqueCode(roomsCollection)
        val seed = Random(System.nanoTime()).nextLong()
        val now = System.currentTimeMillis()
        val data = hashMapOf<String, Any>(
            "roomCode" to code,
            "modeId" to mode.id,
            "status" to STATUS_WAITING,
            "isPublic" to isPublic,
            "maxPlayers" to 2,
            "quizSeed" to seed,
            "roundNumber" to 1,
            "startedAt" to 0L,
            "hostUid" to hostUid,
            "hostName" to hostName.ifBlank { "Player" },
            "hostInitials" to hostInitials.ifBlank { "P1" },
            "hostAnswered" to 0,
            "hostCorrect" to 0,
            "hostFinished" to false,
            "hostDurationMs" to 0L,
            "guestUid" to "",
            "guestName" to "",
            "guestInitials" to "",
            "guestAnswered" to 0,
            "guestCorrect" to 0,
            "guestFinished" to false,
            "guestDurationMs" to 0L,
            "winnerUid" to "",
            "winReason" to "",
            "lastReactionFromUid" to "",
            "lastReactionFromName" to "",
            "lastReactionEmoji" to "",
            "lastReactionAt" to 0L,
            "createdAtMs" to now,
            "hostLastActiveAtMs" to now,
            "lastActivityAtMs" to now,
            "createdAt" to FieldValue.serverTimestamp()
        )
        roomsCollection.document(code).set(data).awaitDuel()
        code
    }

    suspend fun findOrCreateQuickMatch(
        uid: String,
        displayName: String,
        initials: String,
        mode: OnlineGameMode
    ): Result<String> = runCatching {
        val openRooms = roomsCollection
            .whereEqualTo("modeId", mode.id)
            .whereEqualTo("isPublic", true)
            .whereEqualTo("status", STATUS_WAITING)
            .limit(10)
            .get()
            .awaitDuel()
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
                if (joined.isSuccess) return@runCatching doc.id
            }
        }

        createRoom(
            hostUid = uid,
            hostName = displayName,
            hostInitials = initials,
            mode = mode,
            isPublic = true
        ).getOrThrow()
    }

    suspend fun joinRoomByCode(
        rawCode: String,
        guestUid: String,
        guestName: String,
        guestInitials: String
    ): Result<String> = runCatching {
        val code = RoomCodeGenerator.normalize(rawCode)
        require(code.isNotBlank()) { "Please enter a valid room code." }
        val docRef = roomsCollection.document(code)

        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            if (!snap.exists() || PrivateRoomRepository.isUnstartedRoomExpired(snap)) {
                throw IllegalStateException("Room $code has expired or was closed by the host.")
            }

            val hostUid = snap.getString("hostUid").orEmpty()
            val existingGuest = snap.getString("guestUid").orEmpty()
            val status = snap.getString("status").orEmpty()

            if (hostUid == guestUid || existingGuest == guestUid) {
                return@runTransaction code
            }
            if (existingGuest.isNotBlank()) {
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
                    "startedAt" to System.currentTimeMillis(),
                    "lastActivityAtMs" to System.currentTimeMillis()
                )
            )
            code
        }.awaitDuel()
    }

    fun observeRoom(roomCode: String): Flow<QuizDuelRoom?> = callbackFlow {
        val code = RoomCodeGenerator.normalize(roomCode)
        val registration = roomsCollection.document(code).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "Duel room $code listener error", error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(null)
            } else {
                trySend(snapshot.toQuizDuelRoom())
            }
        }
        awaitClose { registration.remove() }
    }

    suspend fun updateLiveProgress(
        roomCode: String,
        isHost: Boolean,
        answered: Int,
        correct: Int
    ) {
        runCatching {
            val code = RoomCodeGenerator.normalize(roomCode)
            val prefix = if (isHost) "host" else "guest"
            roomsCollection.document(code).update(
                mapOf(
                    "${prefix}Answered" to answered,
                    "${prefix}Correct" to correct
                )
            ).awaitDuel()
        }
    }

    suspend fun submitFinalResult(
        roomCode: String,
        uid: String,
        correctAnswers: Int,
        totalQuestions: Int
    ): Result<Unit> = runCatching {
        val code = RoomCodeGenerator.normalize(roomCode)
        val docRef = roomsCollection.document(code)

        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            val room = snap.toQuizDuelRoom()
            if (room.status == STATUS_FINISHED) return@runTransaction

            val isHost = room.isHost(uid)
            val durationMs = if (room.startedAt > 0L) {
                (System.currentTimeMillis() - room.startedAt).coerceAtLeast(1000L)
            } else {
                0L
            }

            val hostFinished = if (isHost) true else room.hostFinished
            val guestFinished = if (!isHost) true else room.guestFinished
            val hostCorrect = if (isHost) correctAnswers else room.hostCorrect
            val guestCorrect = if (!isHost) correctAnswers else room.guestCorrect
            val hostDuration = if (isHost) durationMs else room.hostDurationMs
            val guestDuration = if (!isHost) durationMs else room.guestDurationMs

            val updates = hashMapOf<String, Any>(
                (if (isHost) "hostAnswered" else "guestAnswered") to totalQuestions,
                (if (isHost) "hostCorrect" else "guestCorrect") to correctAnswers,
                (if (isHost) "hostFinished" else "guestFinished") to true,
                (if (isHost) "hostDurationMs" else "guestDurationMs") to durationMs
            )

            if (hostFinished && guestFinished) {
                val (winnerUid, reason) = determineDuelWinner(
                    hostUid = room.hostUid,
                    guestUid = room.guestUid,
                    hostCorrect = hostCorrect,
                    guestCorrect = guestCorrect,
                    hostDurationMs = hostDuration,
                    guestDurationMs = guestDuration
                )
                updates["status"] = STATUS_FINISHED
                updates["winnerUid"] = winnerUid
                updates["winReason"] = reason
            }

            tx.update(docRef, updates)
        }.awaitDuel()
    }

    suspend fun sendReaction(
        roomCode: String,
        fromUid: String,
        fromName: String,
        emoji: String
    ) {
        runCatching {
            val code = RoomCodeGenerator.normalize(roomCode)
            roomsCollection.document(code).update(
                mapOf(
                    "lastReactionFromUid" to fromUid,
                    "lastReactionFromName" to fromName.ifBlank { "Rival" },
                    "lastReactionEmoji" to emoji,
                    "lastReactionAt" to System.currentTimeMillis()
                )
            ).awaitDuel()
        }
    }

    suspend fun forfeitRoom(roomCode: String, uid: String) {
        runCatching {
            val code = RoomCodeGenerator.normalize(roomCode)
            val docRef = roomsCollection.document(code)
            firestore.runTransaction { tx ->
                val snap = tx.get(docRef)
                val room = snap.toQuizDuelRoom()
                if (room.status == STATUS_FINISHED) return@runTransaction
                val isHost = room.isHost(uid)
                val winnerUid = if (isHost) room.guestUid else room.hostUid
                val quitterName = if (isHost) room.hostName else room.guestName
                tx.update(
                    docRef,
                    mapOf(
                        "status" to STATUS_FINISHED,
                        "winnerUid" to winnerUid.ifBlank { "DRAW" },
                        "winReason" to "$quitterName forfeited"
                    )
                )
            }.awaitDuel()
        }
    }

    suspend fun requestRematch(roomCode: String): Result<Unit> = runCatching {
        val code = RoomCodeGenerator.normalize(roomCode)
        val docRef = roomsCollection.document(code)
        val freshSeed = Random(System.nanoTime()).nextLong()
        firestore.runTransaction { tx ->
            val snap = tx.get(docRef)
            val prevRound = snap.getLong("roundNumber")?.toInt() ?: 1
            tx.update(
                docRef,
                mapOf(
                    "status" to STATUS_PLAYING,
                    "quizSeed" to freshSeed,
                    "roundNumber" to (prevRound + 1),
                    "startedAt" to System.currentTimeMillis(),
                    "hostAnswered" to 0,
                    "hostCorrect" to 0,
                    "hostFinished" to false,
                    "hostDurationMs" to 0L,
                    "guestAnswered" to 0,
                    "guestCorrect" to 0,
                    "guestFinished" to false,
                    "guestDurationMs" to 0L,
                    "winnerUid" to "",
                    "winReason" to ""
                )
            )
        }.awaitDuel()
    }

    private fun DocumentSnapshot.toQuizDuelRoom(): QuizDuelRoom = QuizDuelRoom(
        roomCode = getString("roomCode").orEmpty().ifBlank { id },
        modeId = getString("modeId").orEmpty(),
        status = getString("status").orEmpty().ifBlank { STATUS_WAITING },
        isPublic = getBoolean("isPublic") ?: false,
        quizSeed = getLong("quizSeed") ?: 0L,
        roundNumber = getLong("roundNumber")?.toInt() ?: 1,
        startedAt = getLong("startedAt") ?: 0L,
        hostUid = getString("hostUid").orEmpty(),
        hostName = getString("hostName").orEmpty(),
        hostInitials = getString("hostInitials").orEmpty(),
        hostAnswered = getLong("hostAnswered")?.toInt() ?: 0,
        hostCorrect = getLong("hostCorrect")?.toInt() ?: 0,
        hostFinished = getBoolean("hostFinished") ?: false,
        hostDurationMs = getLong("hostDurationMs") ?: 0L,
        guestUid = getString("guestUid").orEmpty(),
        guestName = getString("guestName").orEmpty(),
        guestInitials = getString("guestInitials").orEmpty(),
        guestAnswered = getLong("guestAnswered")?.toInt() ?: 0,
        guestCorrect = getLong("guestCorrect")?.toInt() ?: 0,
        guestFinished = getBoolean("guestFinished") ?: false,
        guestDurationMs = getLong("guestDurationMs") ?: 0L,
        winnerUid = getString("winnerUid").orEmpty(),
        winReason = getString("winReason").orEmpty(),
        lastReactionFromUid = getString("lastReactionFromUid").orEmpty(),
        lastReactionFromName = getString("lastReactionFromName").orEmpty(),
        lastReactionEmoji = getString("lastReactionEmoji").orEmpty(),
        lastReactionAt = getLong("lastReactionAt") ?: 0L
    )

    companion object {
        private const val TAG = "OnlineQuizDuelRepo"
        private const val COLLECTION_ROOMS = "online_rooms"
        const val STATUS_WAITING = "waiting"
        const val STATUS_PLAYING = "playing"
        const val STATUS_FINISHED = "finished"

        fun determineDuelWinner(
            hostUid: String,
            guestUid: String,
            hostCorrect: Int,
            guestCorrect: Int,
            hostDurationMs: Long,
            guestDurationMs: Long
        ): Pair<String, String> {
            return when {
                hostCorrect > guestCorrect -> hostUid to "$hostCorrect–$guestCorrect score victory"
                guestCorrect > hostCorrect -> guestUid to "$guestCorrect–$hostCorrect score victory"
                hostDurationMs > 0L && guestDurationMs > 0L && abs(hostDurationMs - guestDurationMs) >= 1500L -> {
                    if (hostDurationMs < guestDurationMs) {
                        hostUid to "Tied $hostCorrect–$guestCorrect • Won on speed!"
                    } else {
                        guestUid to "Tied $hostCorrect–$guestCorrect • Won on speed!"
                    }
                }
                else -> "DRAW" to "Dead heat at $hostCorrect–$guestCorrect"
            }
        }
    }
}

private suspend fun <T> Task<T>.awaitDuel(): T =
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
