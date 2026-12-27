package com.stepan.stepball.data

import com.google.firebase.firestore.CollectionReference
import kotlinx.coroutines.suspendCancellableCoroutine
import java.security.SecureRandom
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Generates high-entropy, easy-to-share room codes (`QB-XXXXXX`).
 *
 * Uses a 32-character unambiguous uppercase alphanumeric alphabet (excluding 0/O and 1/I/L):
 * - 6 characters = 32^6 = 1,073,741,824 (~1.07 billion) unique room codes
 * - 8-character fallback = 32^8 > 1 trillion unique room codes
 */
object RoomCodeGenerator {
    const val PREFIX = "QB-"
    const val DEFAULT_CODE_LENGTH = 6
    const val FALLBACK_CODE_LENGTH = 8
    const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    private val secureRandom = SecureRandom()

    fun randomCandidate(length: Int = DEFAULT_CODE_LENGTH): String {
        val chars = CharArray(length) {
            ALPHABET[secureRandom.nextInt(ALPHABET.length)]
        }
        return "$PREFIX${String(chars)}"
    }

    suspend fun generateUniqueCode(roomsCollection: CollectionReference): String {
        repeat(10) {
            val candidate = randomCandidate(DEFAULT_CODE_LENGTH)
            val exists = documentExists(roomsCollection, candidate)
            if (!exists) return candidate
        }
        repeat(5) {
            val candidate = randomCandidate(FALLBACK_CODE_LENGTH)
            val exists = documentExists(roomsCollection, candidate)
            if (!exists) return candidate
        }
        return randomCandidate(FALLBACK_CODE_LENGTH)
    }

    /**
     * Normalizes user-typed room codes so inputs like `7k4m9p`, `qb7k4m9p`, `QB-7K4M9P`,
     * or legacy `719` all resolve consistently to `QB-XXXXXX` (or `QB-719`).
     */
    fun normalize(raw: String): String {
        val cleaned = raw.trim()
            .uppercase()
            .replace(" ", "")
            .replace("_", "-")
        if (cleaned.isEmpty()) return ""
        if (cleaned.startsWith(PREFIX)) return cleaned
        if (cleaned.startsWith("QB") && cleaned.length >= 5) {
            val suffix = cleaned.removePrefix("QB").removePrefix("-")
            if (suffix.matches(Regex("^[A-Z0-9]{3,10}$"))) {
                return "$PREFIX$suffix"
            }
        }
        return if (cleaned.matches(Regex("^[A-Z0-9]{3,10}$"))) {
            "$PREFIX$cleaned"
        } else {
            cleaned
        }
    }

    private suspend fun documentExists(
        collection: CollectionReference,
        docId: String
    ): Boolean = suspendCancellableCoroutine { continuation ->
        collection.document(docId).get()
            .addOnSuccessListener { snap ->
                if (continuation.isActive) {
                    continuation.resume(snap.exists())
                }
            }
            .addOnFailureListener { err ->
                if (continuation.isActive) {
                    continuation.resumeWithException(err)
                }
            }
            .addOnCanceledListener {
                continuation.cancel()
            }
    }
}
