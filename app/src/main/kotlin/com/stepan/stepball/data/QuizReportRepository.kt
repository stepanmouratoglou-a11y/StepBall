package com.stepan.stepball.data

import android.util.Log
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/**
 * Stores user-submitted quiz problem reports in Cloud Firestore under `quiz_reports`.
 * Reports can be viewed directly in Firebase Console -> Firestore Database -> `quiz_reports`.
 */
object QuizReportRepository {
    private const val TAG = "QuizReportRepo"
    const val COLLECTION_QUIZ_REPORTS = "quiz_reports"

    suspend fun submitReport(
        modeId: String,
        modeTitle: String,
        questionSummary: String,
        category: String,
        message: String
    ): Result<Unit> = runCatching {
        val trimmedMessage = message.trim()
        require(trimmedMessage.isNotBlank()) { "Please describe the problem." }

        val authUser = runCatching { FirebaseAuth.getInstance().currentUser }.getOrNull()
        val data = hashMapOf<String, Any>(
            "modeId" to modeId,
            "modeTitle" to modeTitle,
            "questionSummary" to questionSummary.take(240),
            "category" to category,
            "message" to trimmedMessage.take(1000),
            "reporterUid" to (authUser?.uid ?: "guest"),
            "reporterEmail" to authUser?.email.orEmpty(),
            "status" to "open",
            "createdAtMs" to System.currentTimeMillis(),
            "createdAt" to FieldValue.serverTimestamp()
        )

        FirebaseFirestore.getInstance()
            .collection(COLLECTION_QUIZ_REPORTS)
            .add(data)
            .awaitReport()
        Unit
    }.onFailure { err ->
        Log.w(TAG, "Failed to submit quiz report for $modeId", err)
    }
}

private suspend fun <T> Task<T>.awaitReport(): T =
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
