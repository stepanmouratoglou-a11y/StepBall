package com.stepan.stepball.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.model.DailyMatchLeaderboardEntry
import com.stepan.stepball.model.DailyObjectiveType
import com.stepan.stepball.model.StepHubDailyClock
import com.stepan.stepball.model.StepHubDailyState
import com.stepan.stepball.model.TikiTakaMarkStyle
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Persists all 4 StepHub daily retention systems locally and in Firestore (`users/{uid}`):
 * - Daily Matchday Objectives (3 quick tasks + Daily Bonus Pack)
 * - Free Daily Pack + Daily Card Swap (Mini SBC)
 * - Daily Seeded "Match of the Day" + Today's Friends Leaderboard
 * - Daily Rotating Vault (3 daily coin-sink offers + unlocked Tiki-Taka X/O marks)
 */
class StepHubDailyRepository(
    context: Context,
    private val firestoreProvider: () -> FirebaseFirestore? = {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(reconcileDate(loadLocal()))
    val state: StateFlow<StepHubDailyState> = _state.asStateFlow()

    private var boundUid: String? = null
    private var userListener: ListenerRegistration? = null

    fun bindUser(uid: String?) {
        val cleanUid = uid?.takeIf { it.isNotBlank() }
        if (cleanUid == boundUid && (cleanUid == null || userListener != null)) return
        unbindUser()
        boundUid = cleanUid ?: return

        val firestore = firestoreProvider() ?: return
        userListener = firestore.collection(COLLECTION_USERS)
            .document(cleanUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "StepHubDaily listener error for uid=$cleanUid", error)
                    return@addSnapshotListener
                }
                @Suppress("UNCHECKED_CAST")
                val remoteMap = snapshot?.get(FIELD_STEP_HUB_DAILY) as? Map<String, Any>
                if (remoteMap != null) {
                    val parsed = fromFirestoreMap(remoteMap)
                    val reconciled = reconcileDate(parsed)
                    persistLocal(reconciled, ownerUid = cleanUid)
                    _state.value = reconciled
                    if (reconciled.date != parsed.date) {
                        syncToFirestore(cleanUid, reconciled)
                    }
                } else {
                    val lastOwner = prefs.getString(KEY_OWNER_UID, null)
                    val seed = if (lastOwner.isNullOrBlank() || lastOwner == cleanUid) {
                        reconcileDate(_state.value)
                    } else {
                        StepHubDailyState()
                    }
                    persistLocal(seed, ownerUid = cleanUid)
                    _state.value = seed
                    syncToFirestore(cleanUid, seed)
                }
            }
    }

    fun unbindUser() {
        userListener?.remove()
        userListener = null
        boundUid = null
    }

    /**
     * Real-time Today's Friends Leaderboard for the Daily Seeded Match of the Day.
     * Reads `dailyMatchDate`, `dailyMatchScore`, `dailyMatchCorrect`, and `dailyMatchPattern`
     * from `users/{uid}` so it works seamlessly with existing Firestore Security Rules.
     */
    fun observeDailyMatchLeaderboard(
        currentUid: String?,
        todayDate: String = StepHubDailyClock.todayDate()
    ): Flow<List<DailyMatchLeaderboardEntry>> = callbackFlow {
        val firestore = firestoreProvider()
        if (firestore == null) {
            trySend(emptyList())
            close()
            return@callbackFlow
        }
        val registration = firestore.collection(COLLECTION_USERS)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Daily Match leaderboard listener error", error)
                    return@addSnapshotListener
                }
                val entries = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    val docDate = doc.getString(FIELD_DAILY_MATCH_DATE)
                    if (docDate != todayDate) return@mapNotNull null
                    val score = (doc.getLong(FIELD_DAILY_MATCH_SCORE)?.toInt() ?: 0).coerceAtLeast(0)
                    val correct = (doc.getLong(FIELD_DAILY_MATCH_CORRECT)?.toInt() ?: 0).coerceIn(0, 5)
                    val pattern = doc.getString(FIELD_DAILY_MATCH_PATTERN).orEmpty()
                    val displayName = doc.getString("displayName")?.takeIf { it.isNotBlank() } ?: "Player"
                    val initials = doc.getString("initials")?.takeIf { it.isNotBlank() }
                        ?: displayName.take(2).uppercase()
                    val photo = doc.getString("profilePhotoData")?.takeIf { it.isNotBlank() }
                    if (photo != null) UserPhotoCache.put(doc.id, photo)

                    DailyMatchLeaderboardEntry(
                        uid = doc.id,
                        displayName = displayName,
                        initials = initials,
                        profilePhotoData = photo,
                        score = score,
                        correctCount = correct,
                        pattern = pattern,
                        isCurrentUser = currentUid != null && doc.id == currentUid
                    )
                }.sortedWith(
                    compareByDescending<DailyMatchLeaderboardEntry> { it.score }
                        .thenByDescending { it.correctCount }
                        .thenBy { it.displayName }
                )
                trySend(entries)
            }
        awaitClose { registration.remove() }
    }

    fun recordObjectiveProgress(
        type: DailyObjectiveType,
        amount: Int,
        todayDate: String = StepHubDailyClock.todayDate()
    ) {
        if (amount <= 0) return
        val current = reconcileDate(_state.value, todayDate)
        val prev = current.objectiveProgress[type.id] ?: 0
        val next = if (type.isHighWaterMark) maxOf(prev, amount) else prev + amount
        if (next == prev) return
        val updatedMap = current.objectiveProgress.toMutableMap().apply {
            put(type.id, next)
        }
        save(current.copy(objectiveProgress = updatedMap))
    }

    fun markObjectiveClaimed(
        objectiveId: String,
        todayDate: String = StepHubDailyClock.todayDate()
    ): Boolean {
        val current = reconcileDate(_state.value, todayDate)
        val view = current.objectiveViews(todayDate).find {
            it.spec.id == objectiveId || it.spec.type.id == objectiveId
        } ?: return false
        if (!view.canClaim) return false
        save(current.copy(claimedObjectiveIds = current.claimedObjectiveIds + view.spec.id + view.spec.type.id))
        return true
    }

    fun markDailyBonusPackClaimed(todayDate: String = StepHubDailyClock.todayDate()): Boolean {
        val current = reconcileDate(_state.value, todayDate)
        if (!current.canClaimDailyBonusPack(todayDate)) return false
        save(current.copy(dailyBonusPackClaimed = true))
        return true
    }

    fun markFreeDailyPackClaimed(todayDate: String = StepHubDailyClock.todayDate()): Boolean {
        val current = reconcileDate(_state.value, todayDate)
        if (current.freeDailyPackClaimed) return false
        val updatedProgress = current.objectiveProgress.toMutableMap().apply {
            val prev = this[DailyObjectiveType.OPEN_PACK.id] ?: 0
            this[DailyObjectiveType.OPEN_PACK.id] = prev + 1
        }
        save(
            current.copy(
                freeDailyPackClaimed = true,
                objectiveProgress = updatedProgress
            )
        )
        return true
    }

    fun markDailySbcCompleted(todayDate: String = StepHubDailyClock.todayDate()): Boolean {
        val current = reconcileDate(_state.value, todayDate)
        if (current.dailySbcCompleted) return false
        save(current.copy(dailySbcCompleted = true))
        return true
    }

    fun recordDailyMatchResult(
        score: Int,
        correctCount: Int,
        pattern: String,
        todayDate: String = StepHubDailyClock.todayDate()
    ) {
        val current = reconcileDate(_state.value, todayDate)
        if (current.dailyMatchCompleted) return
        val updatedProgress = current.objectiveProgress.toMutableMap().apply {
            put(DailyObjectiveType.DAILY_MATCH.id, (this[DailyObjectiveType.DAILY_MATCH.id] ?: 0) + 1)
        }
        save(
            current.copy(
                dailyMatchCompleted = true,
                dailyMatchScore = score.coerceAtLeast(0),
                dailyMatchCorrect = correctCount.coerceIn(0, 5),
                dailyMatchPattern = pattern,
                objectiveProgress = updatedProgress
            )
        )
    }

    fun applyVaultRefresh(todayDate: String = StepHubDailyClock.todayDate()): Boolean {
        val current = reconcileDate(_state.value, todayDate)
        if (current.vaultRefreshCount >= 1) return false
        save(
            current.copy(
                vaultRefreshCount = current.vaultRefreshCount + 1,
                purchasedVaultSlots = emptySet()
            )
        )
        return true
    }

    fun markVaultSlotPurchased(
        slotIndex: Int,
        unlockedTikiTakaMarkId: String? = null,
        todayDate: String = StepHubDailyClock.todayDate()
    ): Boolean {
        val current = reconcileDate(_state.value, todayDate)
        if (slotIndex in current.purchasedVaultSlots) return false
        val nextMarks = if (!unlockedTikiTakaMarkId.isNullOrBlank()) {
            current.unlockedTikiTakaMarks + unlockedTikiTakaMarkId
        } else {
            current.unlockedTikiTakaMarks
        }
        val nextEquipped = if (!unlockedTikiTakaMarkId.isNullOrBlank()) {
            unlockedTikiTakaMarkId
        } else {
            current.equippedTikiTakaMark
        }
        save(
            current.copy(
                purchasedVaultSlots = current.purchasedVaultSlots + slotIndex,
                unlockedTikiTakaMarks = nextMarks,
                equippedTikiTakaMark = nextEquipped
            )
        )
        return true
    }

    private fun save(newState: StepHubDailyState) {
        persistLocal(newState)
        _state.value = newState
        syncToFirestore(boundUid, newState)
    }

    private fun syncToFirestore(uid: String?, target: StepHubDailyState) {
        if (uid.isNullOrBlank()) return
        val firestore = firestoreProvider() ?: return
        val payload = hashMapOf<String, Any>(
            FIELD_STEP_HUB_DAILY to toFirestoreMap(target),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        if (target.dailyMatchCompleted) {
            payload[FIELD_DAILY_MATCH_DATE] = target.date
            payload[FIELD_DAILY_MATCH_SCORE] = target.dailyMatchScore
            payload[FIELD_DAILY_MATCH_CORRECT] = target.dailyMatchCorrect
            payload[FIELD_DAILY_MATCH_PATTERN] = target.dailyMatchPattern
        }
        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .set(payload, SetOptions.merge())
            .addOnFailureListener { err ->
                Log.w(TAG, "Failed to sync StepHubDaily to Firestore for uid=$uid", err)
            }
    }

    private fun loadLocal(): StepHubDailyState {
        val progressMap = mutableMapOf<String, Int>()
        prefs.getString(KEY_OBJ_PROGRESS, null).orEmpty()
            .split(",")
            .forEach { token ->
                val parts = token.split("=")
                if (parts.size == 2) {
                    val key = parts[0].trim()
                    val value = parts[1].trim().toIntOrNull()
                    if (key.isNotBlank() && value != null && value >= 0) {
                        progressMap[key] = value
                    }
                }
            }
        val claimedIds = prefs.getString(KEY_OBJ_CLAIMED, null).orEmpty()
            .split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
        val vaultSlots = prefs.getString(KEY_VAULT_SLOTS, null).orEmpty()
            .split(",").mapNotNull { it.trim().toIntOrNull() }.toSet()
        val marks = prefs.getString(KEY_TT_MARKS, null).orEmpty()
            .split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet() + TikiTakaMarkStyle.CLASSIC.id

        return StepHubDailyState(
            date = prefs.getString(KEY_DATE, null)?.takeIf { it.isNotBlank() } ?: StepHubDailyClock.todayDate(),
            objectiveProgress = progressMap,
            claimedObjectiveIds = claimedIds,
            dailyBonusPackClaimed = prefs.getBoolean(KEY_BONUS_PACK_CLAIMED, false),
            freeDailyPackClaimed = prefs.getBoolean(KEY_FREE_PACK_CLAIMED, false),
            dailySbcCompleted = prefs.getBoolean(KEY_SBC_COMPLETED, false),
            dailyMatchCompleted = prefs.getBoolean(KEY_MATCH_COMPLETED, false),
            dailyMatchScore = prefs.getInt(KEY_MATCH_SCORE, 0).coerceAtLeast(0),
            dailyMatchCorrect = prefs.getInt(KEY_MATCH_CORRECT, 0).coerceIn(0, 5),
            dailyMatchPattern = prefs.getString(KEY_MATCH_PATTERN, null).orEmpty(),
            purchasedVaultSlots = vaultSlots,
            vaultRefreshCount = prefs.getInt(KEY_VAULT_REFRESH, 0).coerceAtLeast(0),
            unlockedTikiTakaMarks = marks,
            equippedTikiTakaMark = prefs.getString(KEY_TT_EQUIPPED, null)?.takeIf { it.isNotBlank() }
                ?: TikiTakaMarkStyle.CLASSIC.id
        )
    }

    private fun persistLocal(state: StepHubDailyState, ownerUid: String? = boundUid) {
        val progressSerialized = state.objectiveProgress.entries
            .sortedBy { it.key }
            .joinToString(",") { "${it.key}=${it.value}" }
        val editor = prefs.edit()
            .putString(KEY_DATE, state.date)
            .putString(KEY_OBJ_PROGRESS, progressSerialized)
            .putString(KEY_OBJ_CLAIMED, state.claimedObjectiveIds.sorted().joinToString(","))
            .putBoolean(KEY_BONUS_PACK_CLAIMED, state.dailyBonusPackClaimed)
            .putBoolean(KEY_FREE_PACK_CLAIMED, state.freeDailyPackClaimed)
            .putBoolean(KEY_SBC_COMPLETED, state.dailySbcCompleted)
            .putBoolean(KEY_MATCH_COMPLETED, state.dailyMatchCompleted)
            .putInt(KEY_MATCH_SCORE, state.dailyMatchScore)
            .putInt(KEY_MATCH_CORRECT, state.dailyMatchCorrect)
            .putString(KEY_MATCH_PATTERN, state.dailyMatchPattern)
            .putString(KEY_VAULT_SLOTS, state.purchasedVaultSlots.sorted().joinToString(","))
            .putInt(KEY_VAULT_REFRESH, state.vaultRefreshCount)
            .putString(KEY_TT_MARKS, state.unlockedTikiTakaMarks.sorted().joinToString(","))
            .putString(KEY_TT_EQUIPPED, state.equippedTikiTakaMark)
        if (!ownerUid.isNullOrBlank()) {
            editor.putString(KEY_OWNER_UID, ownerUid)
        }
        editor.apply()
    }

    companion object {
        private const val TAG = "StepHubDailyRepository"
        private const val COLLECTION_USERS = "users"

        const val FIELD_STEP_HUB_DAILY = "stepHubDaily"
        const val FIELD_DAILY_MATCH_DATE = "dailyMatchDate"
        const val FIELD_DAILY_MATCH_SCORE = "dailyMatchScore"
        const val FIELD_DAILY_MATCH_CORRECT = "dailyMatchCorrect"
        const val FIELD_DAILY_MATCH_PATTERN = "dailyMatchPattern"

        private const val PREFS_NAME = "stepball_stephub_daily"
        private const val KEY_OWNER_UID = "owner_uid"
        private const val KEY_DATE = "date"
        private const val KEY_OBJ_PROGRESS = "obj_progress"
        private const val KEY_OBJ_CLAIMED = "obj_claimed"
        private const val KEY_BONUS_PACK_CLAIMED = "bonus_pack_claimed"
        private const val KEY_FREE_PACK_CLAIMED = "free_pack_claimed"
        private const val KEY_SBC_COMPLETED = "sbc_completed"
        private const val KEY_MATCH_COMPLETED = "match_completed"
        private const val KEY_MATCH_SCORE = "match_score"
        private const val KEY_MATCH_CORRECT = "match_correct"
        private const val KEY_MATCH_PATTERN = "match_pattern"
        private const val KEY_VAULT_SLOTS = "vault_slots"
        private const val KEY_VAULT_REFRESH = "vault_refresh"
        private const val KEY_TT_MARKS = "tt_marks"
        private const val KEY_TT_EQUIPPED = "tt_equipped"

        fun reconcileDate(
            state: StepHubDailyState,
            todayDate: String = StepHubDailyClock.todayDate()
        ): StepHubDailyState {
            if (state.date == todayDate) return state
            // Roll over to new day cleanly while keeping permanent unlocks
            return StepHubDailyState(
                date = todayDate,
                unlockedTikiTakaMarks = state.unlockedTikiTakaMarks + TikiTakaMarkStyle.CLASSIC.id,
                equippedTikiTakaMark = state.equippedTikiTakaMark.ifBlank { TikiTakaMarkStyle.CLASSIC.id }
            )
        }

        fun toFirestoreMap(state: StepHubDailyState): Map<String, Any> = hashMapOf(
            "date" to state.date,
            "objectiveProgress" to state.objectiveProgress,
            "claimedObjectiveIds" to state.claimedObjectiveIds.sorted(),
            "dailyBonusPackClaimed" to state.dailyBonusPackClaimed,
            "freeDailyPackClaimed" to state.freeDailyPackClaimed,
            "dailySbcCompleted" to state.dailySbcCompleted,
            "dailyMatchCompleted" to state.dailyMatchCompleted,
            "dailyMatchScore" to state.dailyMatchScore,
            "dailyMatchCorrect" to state.dailyMatchCorrect,
            "dailyMatchPattern" to state.dailyMatchPattern,
            "purchasedVaultSlots" to state.purchasedVaultSlots.sorted(),
            "vaultRefreshCount" to state.vaultRefreshCount,
            "unlockedTikiTakaMarks" to state.unlockedTikiTakaMarks.sorted(),
            "equippedTikiTakaMark" to state.equippedTikiTakaMark
        )

        fun fromFirestoreMap(raw: Map<String, Any>): StepHubDailyState {
            val progressMap = mutableMapOf<String, Int>()
            (raw["objectiveProgress"] as? Map<*, *>)?.forEach { (k, v) ->
                val key = k?.toString()?.takeIf { it.isNotBlank() }
                val value = (v as? Number)?.toInt()
                if (key != null && value != null && value >= 0) {
                    progressMap[key] = value
                }
            }
            val claimed = (raw["claimedObjectiveIds"] as? List<*>)
                ?.filterIsInstance<String>()
                ?.toSet()
                .orEmpty()
            val vaultSlots = (raw["purchasedVaultSlots"] as? List<*>)
                ?.mapNotNull { (it as? Number)?.toInt() }
                ?.toSet()
                .orEmpty()
            val marks = (raw["unlockedTikiTakaMarks"] as? List<*>)
                ?.filterIsInstance<String>()
                ?.toSet()
                .orEmpty() + TikiTakaMarkStyle.CLASSIC.id

            return StepHubDailyState(
                date = (raw["date"] as? String)?.takeIf { it.isNotBlank() } ?: StepHubDailyClock.todayDate(),
                objectiveProgress = progressMap,
                claimedObjectiveIds = claimed,
                dailyBonusPackClaimed = raw["dailyBonusPackClaimed"] as? Boolean ?: false,
                freeDailyPackClaimed = raw["freeDailyPackClaimed"] as? Boolean ?: false,
                dailySbcCompleted = raw["dailySbcCompleted"] as? Boolean ?: false,
                dailyMatchCompleted = raw["dailyMatchCompleted"] as? Boolean ?: false,
                dailyMatchScore = ((raw["dailyMatchScore"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
                dailyMatchCorrect = ((raw["dailyMatchCorrect"] as? Number)?.toInt() ?: 0).coerceIn(0, 5),
                dailyMatchPattern = (raw["dailyMatchPattern"] as? String).orEmpty(),
                purchasedVaultSlots = vaultSlots,
                vaultRefreshCount = ((raw["vaultRefreshCount"] as? Number)?.toInt() ?: 0).coerceAtLeast(0),
                unlockedTikiTakaMarks = marks,
                equippedTikiTakaMark = (raw["equippedTikiTakaMark"] as? String)?.takeIf { it.isNotBlank() }
                    ?: TikiTakaMarkStyle.CLASSIC.id
            )
        }
    }
}
