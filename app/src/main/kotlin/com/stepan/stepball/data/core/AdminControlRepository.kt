package com.stepan.stepball.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.model.AdminBroadcastCategory
import com.stepan.stepball.model.AdminBroadcastNotification
import com.stepan.stepball.model.AdminControlRules
import com.stepan.stepball.model.AdminCustomPopup
import com.stepan.stepball.model.AdminLiveConfig
import com.stepan.stepball.model.AdminPopupTheme
import com.stepan.stepball.model.AdminQuizReport
import com.stepan.stepball.model.AdminRoadmapItem
import com.stepan.stepball.model.AdminUserSummary
import com.stepan.stepball.model.AdminWorkbenchState
import com.stepan.stepball.model.PublicAppControlState
import com.stepan.stepball.model.RoadmapStatus
import com.stepan.stepball.model.StepCrownDivision
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import java.util.UUID

/**
 * Real-time Firestore backend for the StepBall Admin Control Center.
 *
 * Collections used:
 * - `app_control/live_config` (read: all authenticated users; write: admins only)
 * - `app_control/popups/items/{id}` (read: all authenticated users; write: admins only)
 * - `app_control/broadcasts/items/{id}` (read: all authenticated users; write: admins only)
 * - `app_control/roadmap/items/{id}` (read/write: admins only)
 * - `quiz_reports/{id}` (create: any user; read/update/delete: admins only)
 * - `users/{uid}` (live user analytics + admin reward grants)
 */
class AdminControlRepository(
    context: Context,
    private val firestoreProvider: () -> FirebaseFirestore? = {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    /**
     * Observed by ALL authenticated users so live config changes, custom popups, and
     * admin broadcast notifications take effect immediately in real time.
     */
    fun observePublicControlState(): Flow<PublicAppControlState> = callbackFlow {
        val firestore = firestoreProvider()
        if (firestore == null) {
            trySend(PublicAppControlState(isLoaded = true))
            close()
            return@callbackFlow
        }

        var currentConfig = AdminLiveConfig()
        var currentPopups: List<AdminCustomPopup> = emptyList()
        var currentBroadcasts: List<AdminBroadcastNotification> = emptyList()

        fun emit() {
            trySend(
                PublicAppControlState(
                    liveConfig = currentConfig,
                    activePopups = currentPopups.filter { it.active },
                    broadcasts = currentBroadcasts,
                    isLoaded = true
                )
            )
        }

        val configReg = firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_LIVE_CONFIG)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w(TAG, "Public live_config listener error", err)
                    emit()
                    return@addSnapshotListener
                }
                currentConfig = parseLiveConfig(snap)
                emit()
            }

        val popupsReg = firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_POPUPS)
            .collection(SUBCOLLECTION_ITEMS)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w(TAG, "Public popups listener error", err)
                    return@addSnapshotListener
                }
                currentPopups = snap?.documents.orEmpty()
                    .mapNotNull { parsePopup(it) }
                    .sortedByDescending { it.createdAtMs }
                emit()
            }

        val broadcastsReg = firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_BROADCASTS)
            .collection(SUBCOLLECTION_ITEMS)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w(TAG, "Public broadcasts listener error", err)
                    return@addSnapshotListener
                }
                currentBroadcasts = snap?.documents.orEmpty()
                    .mapNotNull { parseBroadcast(it) }
                    .sortedByDescending { it.createdAtMs }
                emit()
            }

        awaitClose {
            configReg.remove()
            popupsReg.remove()
            broadcastsReg.remove()
        }
    }

    /**
     * One-shot fetch of recent global admin broadcast notifications for background WorkManager sync.
     */
    suspend fun fetchBroadcastsOnce(): List<AdminBroadcastNotification> {
        val firestore = firestoreProvider() ?: return emptyList()
        return runCatching {
            val snap = kotlinx.coroutines.suspendCancellableCoroutine { cont ->
                firestore.collection(COLLECTION_APP_CONTROL)
                    .document(DOC_BROADCASTS)
                    .collection(SUBCOLLECTION_ITEMS)
                    .get()
                    .addOnSuccessListener { result ->
                        if (cont.isActive) cont.resumeWith(Result.success(result))
                    }
                    .addOnFailureListener { err ->
                        if (cont.isActive) cont.resumeWith(Result.failure(err))
                    }
            }
            snap.documents
                .mapNotNull { parseBroadcast(it) }
                .sortedByDescending { it.createdAtMs }
        }.getOrDefault(emptyList())
    }

    /**
     * Observed ONLY when the signed-in user has `isAdmin == true` on their Firestore document.
     * Streams all popups, broadcasts, upcoming roadmap changes, user quiz reports, and player directory.
     */
    fun observeAdminWorkbench(isAdmin: Boolean): Flow<AdminWorkbenchState> = callbackFlow {
        val firestore = firestoreProvider()
        if (!isAdmin || firestore == null) {
            trySend(AdminWorkbenchState())
            close()
            return@callbackFlow
        }

        var popups: List<AdminCustomPopup> = emptyList()
        var broadcasts: List<AdminBroadcastNotification> = emptyList()
        var roadmap: List<AdminRoadmapItem> = emptyList()
        var reports: List<AdminQuizReport> = emptyList()
        var users: List<AdminUserSummary> = emptyList()
        var lastError: String? = null

        fun emit() {
            trySend(
                AdminWorkbenchState(
                    allPopups = popups,
                    broadcasts = broadcasts,
                    roadmapItems = roadmap,
                    quizReports = reports,
                    users = users,
                    lastError = lastError
                )
            )
        }

        val popupsReg = firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_POPUPS)
            .collection(SUBCOLLECTION_ITEMS)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    lastError = "Popups: ${err.localizedMessage}"
                    emit()
                    return@addSnapshotListener
                }
                popups = snap?.documents.orEmpty()
                    .mapNotNull { parsePopup(it) }
                    .sortedByDescending { it.createdAtMs }
                emit()
            }

        val broadcastsReg = firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_BROADCASTS)
            .collection(SUBCOLLECTION_ITEMS)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    lastError = "Broadcasts: ${err.localizedMessage}"
                    emit()
                    return@addSnapshotListener
                }
                broadcasts = snap?.documents.orEmpty()
                    .mapNotNull { parseBroadcast(it) }
                    .sortedByDescending { it.createdAtMs }
                emit()
            }

        val roadmapReg = firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_ROADMAP)
            .collection(SUBCOLLECTION_ITEMS)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    lastError = "Roadmap: ${err.localizedMessage}"
                    emit()
                    return@addSnapshotListener
                }
                roadmap = snap?.documents.orEmpty()
                    .mapNotNull { parseRoadmapItem(it) }
                    .sortedByDescending { it.createdAtMs }
                emit()
            }

        val reportsReg = firestore.collection(QuizReportRepository.COLLECTION_QUIZ_REPORTS)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    lastError = "Reports: ${err.localizedMessage}"
                    emit()
                    return@addSnapshotListener
                }
                reports = snap?.documents.orEmpty()
                    .mapNotNull { parseReport(it) }
                    .sortedWith(
                        compareBy<AdminQuizReport> { it.isResolved }
                            .thenByDescending { it.createdAtMs }
                    )
                emit()
            }

        val usersReg = firestore.collection(COLLECTION_USERS)
            .addSnapshotListener { snap, err ->
                if (err != null) {
                    Log.w(TAG, "Admin users directory listener error", err)
                    return@addSnapshotListener
                }
                val nowMs = System.currentTimeMillis()
                users = snap?.documents.orEmpty()
                    .map { parseUserSummary(it, nowMs) }
                    .sortedWith(
                        compareByDescending<AdminUserSummary> { it.isOnline }
                            .thenByDescending { it.crowns }
                            .thenByDescending { it.xp }
                    )
                emit()
            }

        awaitClose {
            popupsReg.remove()
            broadcastsReg.remove()
            roadmapReg.remove()
            reportsReg.remove()
            usersReg.remove()
        }
    }

    // ─── Admin Write Operations ───────────────────────────────────────────────────────────────

    fun saveLiveConfig(
        config: AdminLiveConfig,
        adminName: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val firestore = firestoreProvider()
        if (firestore == null) {
            onResult(Result.failure(IllegalStateException("Firestore unavailable")))
            return
        }
        val payload = hashMapOf<String, Any>(
            "maintenanceMode" to config.maintenanceMode,
            "maintenanceMessage" to config.maintenanceMessage.trim().take(240),
            "globalBannerText" to config.globalBannerText.trim().take(180),
            "xpMultiplier" to config.safeXpMultiplier,
            "coinsMultiplier" to config.safeCoinsMultiplier,
            "doubleCrownsEvent" to config.doubleCrownsEvent,
            "lockedModes" to config.lockedModes,
            "lockedTabs" to config.lockedTabs,
            "updatedAtMs" to System.currentTimeMillis(),
            "updatedBy" to adminName.ifBlank { "Admin" },
            "updatedAt" to FieldValue.serverTimestamp()
        )
        // Full overwrite (not SetOptions.merge) so removed keys in lockedModes/lockedTabs are deleted!
        firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_LIVE_CONFIG)
            .set(payload)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun createPopup(
        popup: AdminCustomPopup,
        adminName: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val firestore = firestoreProvider()
        if (firestore == null) {
            onResult(Result.failure(IllegalStateException("Firestore unavailable")))
            return
        }
        val id = popup.id.ifBlank { "popup_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}" }
        val payload = hashMapOf<String, Any>(
            "id" to id,
            "badge" to popup.badge.trim().ifBlank { "ANNOUNCEMENT" }.take(36),
            "title" to popup.title.trim().take(80),
            "message" to popup.message.trim().take(420),
            "ctaLabel" to popup.ctaLabel.trim().ifBlank { "Got it!" }.take(32),
            "theme" to popup.theme.id,
            "bonusCoins" to popup.bonusCoins.coerceIn(0, 10_000),
            "active" to popup.active,
            "createdAtMs" to System.currentTimeMillis(),
            "createdBy" to adminName.ifBlank { "Admin" },
            "createdAt" to FieldValue.serverTimestamp()
        )
        firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_POPUPS)
            .collection(SUBCOLLECTION_ITEMS)
            .document(id)
            .set(payload)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun togglePopupActive(popupId: String, active: Boolean, onResult: (Result<Unit>) -> Unit) {
        val firestore = firestoreProvider() ?: return
        firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_POPUPS)
            .collection(SUBCOLLECTION_ITEMS)
            .document(popupId)
            .update("active", active)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun deletePopup(popupId: String, onResult: (Result<Unit>) -> Unit) {
        val firestore = firestoreProvider() ?: return
        firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_POPUPS)
            .collection(SUBCOLLECTION_ITEMS)
            .document(popupId)
            .delete()
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun sendBroadcast(
        broadcast: AdminBroadcastNotification,
        adminName: String,
        onResult: (Result<Unit>) -> Unit
    ) {
        val firestore = firestoreProvider()
        if (firestore == null) {
            onResult(Result.failure(IllegalStateException("Firestore unavailable")))
            return
        }
        val id = broadcast.id.ifBlank { "bcast_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}" }
        val payload = hashMapOf<String, Any>(
            "id" to id,
            "title" to broadcast.title.trim().take(80),
            "body" to broadcast.body.trim().take(320),
            "category" to broadcast.category.id,
            "targetTab" to broadcast.targetTab.coerceIn(0, 4),
            "createdAtMs" to System.currentTimeMillis(),
            "createdBy" to adminName.ifBlank { "Admin" },
            "createdAt" to FieldValue.serverTimestamp()
        )
        firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_BROADCASTS)
            .collection(SUBCOLLECTION_ITEMS)
            .document(id)
            .set(payload)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun deleteBroadcast(broadcastId: String, onResult: (Result<Unit>) -> Unit) {
        val firestore = firestoreProvider() ?: return
        firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_BROADCASTS)
            .collection(SUBCOLLECTION_ITEMS)
            .document(broadcastId)
            .delete()
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun addRoadmapItem(item: AdminRoadmapItem, onResult: (Result<Unit>) -> Unit) {
        val firestore = firestoreProvider()
        if (firestore == null) {
            onResult(Result.failure(IllegalStateException("Firestore unavailable")))
            return
        }
        val id = item.id.ifBlank { "road_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}" }
        val payload = hashMapOf<String, Any>(
            "id" to id,
            "title" to item.title.trim().take(90),
            "description" to item.description.trim().take(320),
            "versionTag" to item.versionTag.trim().ifBlank { "v1.1" }.take(20),
            "etaLabel" to item.etaLabel.trim().ifBlank { "Soon" }.take(24),
            "status" to item.status.id,
            "createdAtMs" to (if (item.createdAtMs > 0L) item.createdAtMs else System.currentTimeMillis())
        )
        firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_ROADMAP)
            .collection(SUBCOLLECTION_ITEMS)
            .document(id)
            .set(payload)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun seedDefaultRoadmap(onResult: (Result<Unit>) -> Unit) {
        val firestore = firestoreProvider()
        if (firestore == null) {
            onResult(Result.failure(IllegalStateException("Firestore unavailable")))
            return
        }
        val batch = firestore.batch()
        val col = firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_ROADMAP)
            .collection(SUBCOLLECTION_ITEMS)
        AdminControlRules.DEFAULT_ROADMAP_ITEMS.forEach { item ->
            batch.set(
                col.document(item.id),
                hashMapOf<String, Any>(
                    "id" to item.id,
                    "title" to item.title,
                    "description" to item.description,
                    "versionTag" to item.versionTag,
                    "etaLabel" to item.etaLabel,
                    "status" to item.status.id,
                    "createdAtMs" to item.createdAtMs
                )
            )
        }
        batch.commit()
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun updateRoadmapStatus(itemId: String, status: RoadmapStatus, onResult: (Result<Unit>) -> Unit) {
        val firestore = firestoreProvider() ?: return
        firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_ROADMAP)
            .collection(SUBCOLLECTION_ITEMS)
            .document(itemId)
            .update("status", status.id)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun deleteRoadmapItem(itemId: String, onResult: (Result<Unit>) -> Unit) {
        val firestore = firestoreProvider() ?: return
        firestore.collection(COLLECTION_APP_CONTROL)
            .document(DOC_ROADMAP)
            .collection(SUBCOLLECTION_ITEMS)
            .document(itemId)
            .delete()
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun updateReportStatus(reportId: String, status: String, onResult: (Result<Unit>) -> Unit) {
        val firestore = firestoreProvider() ?: return
        firestore.collection(QuizReportRepository.COLLECTION_QUIZ_REPORTS)
            .document(reportId)
            .update("status", status)
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun deleteReport(reportId: String, onResult: (Result<Unit>) -> Unit) {
        val firestore = firestoreProvider() ?: return
        firestore.collection(QuizReportRepository.COLLECTION_QUIZ_REPORTS)
            .document(reportId)
            .delete()
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    fun grantPlayerReward(
        targetUid: String,
        deltaCoins: Int,
        deltaCrowns: Int,
        onResult: (Result<Unit>) -> Unit
    ) {
        val firestore = firestoreProvider()
        if (firestore == null || targetUid.isBlank()) {
            onResult(Result.failure(IllegalArgumentException("Invalid target user")))
            return
        }
        val updates = hashMapOf<String, Any>(
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (deltaCoins != 0) {
            updates["coins"] = FieldValue.increment(deltaCoins.toLong())
        }
        if (deltaCrowns != 0) {
            updates[StepCrownsRepository.FIELD_CROWNS] = FieldValue.increment(deltaCrowns.toLong())
            updates[StepCrownsRepository.FIELD_TROPHIES] = FieldValue.increment(deltaCrowns.toLong())
            updates[StepCrownsRepository.FIELD_ALL_TIME_CROWNS] = FieldValue.increment(deltaCrowns.toLong())
            updates[StepCrownsRepository.FIELD_ANNUAL_CROWNS] = FieldValue.increment(deltaCrowns.toLong())
        }
        firestore.collection(COLLECTION_USERS)
            .document(targetUid)
            .set(updates, SetOptions.merge())
            .addOnSuccessListener { onResult(Result.success(Unit)) }
            .addOnFailureListener { err -> onResult(Result.failure(err)) }
    }

    // ─── Local Popup Dismissal Tracking (Per User) ────────────────────────────────────────────

    fun getDismissedPopupIds(uid: String?): Set<String> {
        val owner = uid?.takeIf { it.isNotBlank() } ?: "guest"
        return prefs.getStringSet("$KEY_DISMISSED_POPUPS_PREFIX$owner", emptySet()).orEmpty()
    }

    fun markPopupDismissed(uid: String?, popupId: String) {
        if (popupId.isBlank()) return
        val owner = uid?.takeIf { it.isNotBlank() } ?: "guest"
        val key = "$KEY_DISMISSED_POPUPS_PREFIX$owner"
        val next = (prefs.getStringSet(key, emptySet()).orEmpty() + popupId).toList().takeLast(120).toSet()
        prefs.edit().putStringSet(key, next).apply()
    }

    companion object {
        private const val TAG = "AdminControlRepo"
        private const val COLLECTION_USERS = "users"
        const val COLLECTION_APP_CONTROL = "app_control"
        private const val DOC_LIVE_CONFIG = "live_config"
        private const val DOC_POPUPS = "popups"
        private const val DOC_BROADCASTS = "broadcasts"
        private const val DOC_ROADMAP = "roadmap"
        private const val SUBCOLLECTION_ITEMS = "items"

        private const val PREFS_NAME = "stepball_admin_control"
        private const val KEY_DISMISSED_POPUPS_PREFIX = "dismissed_popups_"

        private fun numInt(raw: Any?): Int? = when (raw) {
            is Number -> raw.toInt()
            is String -> raw.trim().toDoubleOrNull()?.toInt()
            else -> null
        }

        private fun numLong(raw: Any?): Long? = when (raw) {
            is Number -> raw.toLong()
            is String -> raw.trim().toLongOrNull()
            else -> null
        }

        private fun numDouble(raw: Any?): Double? = when (raw) {
            is Number -> raw.toDouble()
            is String -> raw.trim().toDoubleOrNull()
            else -> null
        }

        @Suppress("UNCHECKED_CAST")
        fun parseLiveConfig(doc: DocumentSnapshot?): AdminLiveConfig {
            if (doc == null || !doc.exists()) return AdminLiveConfig()
            val rawLockedModes = (doc.get("lockedModes") as? Map<*, *>)
                ?.mapNotNull { (k, v) ->
                    val key = k?.toString()?.trim().orEmpty()
                    if (key.isBlank()) null else key to (v?.toString()?.trim().orEmpty())
                }
                ?.toMap()
                .orEmpty()
            val rawLockedTabs = (doc.get("lockedTabs") as? Map<*, *>)
                ?.mapNotNull { (k, v) ->
                    val key = k?.toString()?.trim().orEmpty()
                    if (key.isBlank()) null else key to (v?.toString()?.trim().orEmpty())
                }
                ?.toMap()
                .orEmpty()
            return AdminLiveConfig(
                maintenanceMode = doc.getBoolean("maintenanceMode") ?: false,
                maintenanceMessage = doc.getString("maintenanceMessage")?.takeIf { it.isNotBlank() }
                    ?: AdminLiveConfig().maintenanceMessage,
                globalBannerText = doc.getString("globalBannerText")?.trim().orEmpty(),
                xpMultiplier = (numDouble(doc.get("xpMultiplier")) ?: 1.0).coerceIn(1.0, 5.0),
                coinsMultiplier = (numDouble(doc.get("coinsMultiplier")) ?: 1.0).coerceIn(1.0, 5.0),
                doubleCrownsEvent = doc.getBoolean("doubleCrownsEvent") ?: false,
                lockedModes = rawLockedModes,
                lockedTabs = rawLockedTabs,
                updatedAtMs = numLong(doc.get("updatedAtMs")) ?: 0L,
                updatedBy = doc.getString("updatedBy").orEmpty()
            )
        }

        fun parsePopup(doc: DocumentSnapshot): AdminCustomPopup? {
            val title = doc.getString("title")?.trim().orEmpty()
            if (title.isBlank()) return null
            return AdminCustomPopup(
                id = doc.id,
                badge = doc.getString("badge")?.takeIf { it.isNotBlank() } ?: "ANNOUNCEMENT",
                title = title,
                message = doc.getString("message")?.trim().orEmpty(),
                ctaLabel = doc.getString("ctaLabel")?.takeIf { it.isNotBlank() } ?: "Got it!",
                theme = AdminPopupTheme.fromId(doc.getString("theme")),
                bonusCoins = (numInt(doc.get("bonusCoins")) ?: 0).coerceAtLeast(0),
                active = doc.getBoolean("active") ?: true,
                createdAtMs = numLong(doc.get("createdAtMs")) ?: 0L,
                createdBy = doc.getString("createdBy").orEmpty()
            )
        }

        fun parseBroadcast(doc: DocumentSnapshot): AdminBroadcastNotification? {
            val title = doc.getString("title")?.trim().orEmpty()
            if (title.isBlank()) return null
            return AdminBroadcastNotification(
                id = doc.id,
                title = title,
                body = doc.getString("body")?.trim().orEmpty(),
                category = AdminBroadcastCategory.fromId(doc.getString("category")),
                targetTab = (numInt(doc.get("targetTab")) ?: 0).coerceIn(0, 4),
                createdAtMs = numLong(doc.get("createdAtMs")) ?: 0L,
                createdBy = doc.getString("createdBy").orEmpty()
            )
        }

        fun parseRoadmapItem(doc: DocumentSnapshot): AdminRoadmapItem? {
            val title = doc.getString("title")?.trim().orEmpty()
            if (title.isBlank()) return null
            return AdminRoadmapItem(
                id = doc.id,
                title = title,
                description = doc.getString("description")?.trim().orEmpty(),
                versionTag = doc.getString("versionTag")?.takeIf { it.isNotBlank() } ?: "v1.1",
                etaLabel = doc.getString("etaLabel")?.takeIf { it.isNotBlank() } ?: "Soon",
                status = RoadmapStatus.fromId(doc.getString("status")),
                createdAtMs = numLong(doc.get("createdAtMs")) ?: 0L
            )
        }

        fun parseReport(doc: DocumentSnapshot): AdminQuizReport? {
            val msg = doc.getString("message")?.trim().orEmpty()
            if (msg.isBlank()) return null
            return AdminQuizReport(
                id = doc.id,
                modeId = doc.getString("modeId").orEmpty(),
                modeTitle = doc.getString("modeTitle")?.takeIf { it.isNotBlank() } ?: "Quiz",
                questionSummary = doc.getString("questionSummary").orEmpty(),
                category = doc.getString("category")?.takeIf { it.isNotBlank() } ?: "Issue",
                message = msg,
                reporterUid = doc.getString("reporterUid").orEmpty(),
                reporterEmail = doc.getString("reporterEmail").orEmpty(),
                status = doc.getString("status")?.takeIf { it.isNotBlank() } ?: "open",
                createdAtMs = numLong(doc.get("createdAtMs")) ?: 0L
            )
        }

        @Suppress("UNCHECKED_CAST")
        fun parseUserSummary(doc: DocumentSnapshot, nowMs: Long): AdminUserSummary {
            val displayName = doc.getString("displayName")?.takeIf { it.isNotBlank() } ?: "Player"
            val username = doc.getString("username")?.trim()?.removePrefix("@").orEmpty()
            val initials = doc.getString("initials")?.takeIf { it.isNotBlank() } ?: displayName.take(2).uppercase()
            val photo = doc.getString("profilePhotoData")?.takeIf { it.isNotBlank() }
            if (photo != null) UserPhotoCache.put(doc.id, photo)
            val crowns = maxOf(
                numInt(doc.get(StepCrownsRepository.FIELD_CROWNS)) ?: 0,
                numInt(doc.get(StepCrownsRepository.FIELD_TROPHIES)) ?: 0
            ).coerceAtLeast(0)
            val lastActiveMs = numLong(doc.get(PresenceRepository.FIELD_LAST_ACTIVE_AT))
                ?: numLong(doc.get("lastSeenAtMs"))
                ?: doc.getTimestamp("lastSeenAt")?.toDate()?.time
                ?: 0L
            val isOnlineFlag = doc.getBoolean(PresenceRepository.FIELD_IS_ONLINE) ?: false
            val isOnline = PresenceRepository.isCurrentlyOnline(
                isOnlineFlag = isOnlineFlag,
                lastActiveAtMs = lastActiveMs,
                nowMs = nowMs
            )
            val clubMap = doc.get(ClubBuilderRepository.FIELD_CLUB_BUILDER) as? Map<String, Any>
            val clubName = (clubMap?.get("clubName") as? String)?.trim().orEmpty()
            val cabinet = StepHubTrophyRepository.fromFirestoreSnapshot(doc)
            return AdminUserSummary(
                uid = doc.id,
                displayName = displayName,
                username = username,
                initials = initials,
                profilePhotoData = photo,
                level = (numInt(doc.get("level")) ?: 1).coerceAtLeast(1),
                xp = (numInt(doc.get("xp")) ?: 0).coerceAtLeast(0),
                coins = (numInt(doc.get("coins")) ?: 0).coerceAtLeast(0),
                crowns = crowns,
                division = doc.getString(StepCrownsRepository.FIELD_DIVISION)?.takeIf { it.isNotBlank() }
                    ?: StepCrownDivision.forCrowns(crowns).title,
                gamesPlayed = (numInt(doc.get("gamesPlayed")) ?: 0).coerceAtLeast(0),
                accuracyPercent = (numInt(doc.get("accuracyPercent")) ?: 0).coerceIn(0, 100),
                isAdmin = (doc.getBoolean("isAdmin") == true) ||
                    doc.getString("role").equals("admin", ignoreCase = true),
                isOnline = isOnline,
                clubName = clubName,
                totalTrophies = cabinet.totalTrophiesWon
            )
        }
    }
}
