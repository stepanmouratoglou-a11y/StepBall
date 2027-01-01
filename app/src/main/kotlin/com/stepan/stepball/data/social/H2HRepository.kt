package com.stepan.stepball.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.model.FriendH2HRecord
import com.stepan.stepball.model.H2HOutcome
import com.stepan.stepball.model.ModeH2HStats
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Tracks live Head-to-Head (H2H) rivalry stats between friends under `users/{uid}.h2h`.
 * Uses the user's own `users/{uid}` document so it works immediately with existing Firestore rules.
 */
class H2HRepository(
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val usersCollection get() = firestore.collection(COLLECTION_USERS)

    fun observeH2HRecords(uid: String): Flow<Map<String, FriendH2HRecord>> = callbackFlow {
        if (uid.isBlank()) {
            trySend(emptyMap())
            close()
            return@callbackFlow
        }
        val registration = usersCollection.document(uid).addSnapshotListener { snapshot, error ->
            if (error != null) {
                Log.w(TAG, "H2H listener error for $uid", error)
                return@addSnapshotListener
            }
            if (snapshot == null || !snapshot.exists()) {
                trySend(emptyMap())
            } else {
                trySend(parseH2HMap(snapshot))
            }
        }
        awaitClose { registration.remove() }
    }

    /**
     * Atomically records a completed online match against [opponentUid] for [modeId],
     * deduplicated by [matchKey] so a finished match is never counted twice.
     */
    suspend fun recordH2HMatch(
        myUid: String,
        opponentUid: String,
        opponentName: String,
        opponentInitials: String,
        modeId: String,
        outcome: H2HOutcome,
        matchKey: String
    ) {
        if (myUid.isBlank() || opponentUid.isBlank() || myUid == opponentUid || modeId.isBlank()) return

        runCatching {
            val docRef = usersCollection.document(myUid)
            firestore.runTransaction { tx ->
                val snap = tx.get(docRef)
                @Suppress("UNCHECKED_CAST")
                val existingH2H = (snap.get(FIELD_H2H) as? Map<String, Any>)?.toMutableMap()
                    ?: mutableMapOf()

                @Suppress("UNCHECKED_CAST")
                val existingEntry = (existingH2H[opponentUid] as? Map<String, Any>)?.toMutableMap()
                    ?: mutableMapOf()

                @Suppress("UNCHECKED_CAST")
                val recordedKeys = (existingEntry["recordedMatchKeys"] as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.toMutableList()
                    ?: mutableListOf()

                if (matchKey in recordedKeys) {
                    return@runTransaction
                }

                recordedKeys.add(matchKey)
                val trimmedKeys = recordedKeys.takeLast(MAX_RECORDED_KEYS)

                @Suppress("UNCHECKED_CAST")
                val byMode = (existingEntry["byMode"] as? Map<String, Any>)?.toMutableMap()
                    ?: mutableMapOf()

                @Suppress("UNCHECKED_CAST")
                val modeMap = (byMode[modeId] as? Map<String, Any>)?.toMutableMap()
                    ?: mutableMapOf()

                val prevWins = (modeMap["wins"] as? Number)?.toInt() ?: 0
                val prevLosses = (modeMap["losses"] as? Number)?.toInt() ?: 0
                val prevDraws = (modeMap["draws"] as? Number)?.toInt() ?: 0
                @Suppress("UNCHECKED_CAST")
                val prevModeForm = (modeMap["recentForm"] as? List<*>)
                    ?.filterIsInstance<String>()
                    .orEmpty()

                val updatedModeMap = hashMapOf<String, Any>(
                    "wins" to (prevWins + if (outcome == H2HOutcome.WIN) 1 else 0),
                    "losses" to (prevLosses + if (outcome == H2HOutcome.LOSS) 1 else 0),
                    "draws" to (prevDraws + if (outcome == H2HOutcome.DRAW) 1 else 0),
                    "recentForm" to (prevModeForm + outcome.code).takeLast(5)
                )
                byMode[modeId] = updatedModeMap

                @Suppress("UNCHECKED_CAST")
                val prevOverallForm = (existingEntry["overallRecentForm"] as? List<*>)
                    ?.filterIsInstance<String>()
                    .orEmpty()
                val prevWinStreak = (existingEntry["currentWinStreak"] as? Number)?.toInt() ?: 0
                val nextWinStreak = when (outcome) {
                    H2HOutcome.WIN -> prevWinStreak + 1
                    H2HOutcome.LOSS -> 0
                    H2HOutcome.DRAW -> prevWinStreak
                }

                val updatedEntry = hashMapOf<String, Any>(
                    "opponentName" to opponentName.ifBlank {
                        existingEntry["opponentName"] as? String ?: "Rival"
                    },
                    "opponentInitials" to opponentInitials.ifBlank {
                        existingEntry["opponentInitials"] as? String ?: "RV"
                    },
                    "byMode" to byMode,
                    "overallRecentForm" to (prevOverallForm + outcome.code).takeLast(5),
                    "currentWinStreak" to nextWinStreak,
                    "lastPlayedAt" to System.currentTimeMillis(),
                    "recordedMatchKeys" to trimmedKeys
                )
                existingH2H[opponentUid] = updatedEntry

                tx.set(docRef, mapOf(FIELD_H2H to existingH2H), SetOptions.merge())
            }.awaitH2H()
        }.onFailure { err ->
            Log.w(TAG, "Failed to record H2H match $matchKey", err)
        }
    }

    private fun parseH2HMap(snapshot: DocumentSnapshot): Map<String, FriendH2HRecord> {
        @Suppress("UNCHECKED_CAST")
        val rawH2H = snapshot.get(FIELD_H2H) as? Map<String, Any> ?: return emptyMap()
        val result = mutableMapOf<String, FriendH2HRecord>()

        rawH2H.forEach { (oppUid, rawEntry) ->
            @Suppress("UNCHECKED_CAST")
            val entryMap = rawEntry as? Map<String, Any> ?: return@forEach

            @Suppress("UNCHECKED_CAST")
            val rawByMode = entryMap["byMode"] as? Map<String, Any> ?: emptyMap()
            val parsedByMode = mutableMapOf<String, ModeH2HStats>()

            rawByMode.forEach { (modeId, rawModeStats) ->
                @Suppress("UNCHECKED_CAST")
                val m = rawModeStats as? Map<String, Any> ?: return@forEach
                @Suppress("UNCHECKED_CAST")
                val form = (m["recentForm"] as? List<*>)?.filterIsInstance<String>().orEmpty()
                parsedByMode[modeId] = ModeH2HStats(
                    wins = (m["wins"] as? Number)?.toInt() ?: 0,
                    losses = (m["losses"] as? Number)?.toInt() ?: 0,
                    draws = (m["draws"] as? Number)?.toInt() ?: 0,
                    recentForm = form
                )
            }

            @Suppress("UNCHECKED_CAST")
            val overallForm = (entryMap["overallRecentForm"] as? List<*>)
                ?.filterIsInstance<String>()
                .orEmpty()

            result[oppUid] = FriendH2HRecord(
                opponentUid = oppUid,
                opponentName = entryMap["opponentName"] as? String ?: "",
                opponentInitials = entryMap["opponentInitials"] as? String ?: "",
                byMode = parsedByMode,
                overallRecentForm = overallForm,
                currentWinStreak = (entryMap["currentWinStreak"] as? Number)?.toInt() ?: 0,
                lastPlayedAt = (entryMap["lastPlayedAt"] as? Number)?.toLong() ?: 0L
            )
        }
        return result
    }

    companion object {
        private const val TAG = "H2HRepository"
        private const val COLLECTION_USERS = "users"
        private const val FIELD_H2H = "h2h"
        private const val MAX_RECORDED_KEYS = 40
    }
}

private suspend fun <T> Task<T>.awaitH2H(): T =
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
