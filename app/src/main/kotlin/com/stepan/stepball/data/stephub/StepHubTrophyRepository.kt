package com.stepan.stepball.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.model.EarnedTrophyRecord
import com.stepan.stepball.model.StepHubTrophyRules
import com.stepan.stepball.model.StepHubTrophyState
import com.stepan.stepball.model.StepHubTrophyType
import com.stepan.stepball.model.TrophyNotificationPayload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Persists a player's StepHub Trophy Cabinet (Treble, Gauntlet, Career Auction, and Jan 1st Ballon d'Or)
 * locally in SharedPreferences and in real-time Firestore directly on `users/{uid}` (`trophyCabinet`
 * + `latestTrophyAward`), which works with existing Firestore Security Rules AND notifies friends in real time.
 */
class StepHubTrophyRepository(
    context: Context,
    private val firestoreProvider: () -> FirebaseFirestore? = {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(loadLocal())
    val state: StateFlow<StepHubTrophyState> = _state.asStateFlow()

    private var boundUid: String? = null
    private var listener: ListenerRegistration? = null

    fun bindUser(uid: String?) {
        val cleanUid = uid?.takeIf { it.isNotBlank() }
        if (cleanUid == boundUid && (cleanUid == null || listener != null)) return
        unbindUser()
        boundUid = cleanUid ?: return

        val firestore = firestoreProvider() ?: return
        listener = firestore.collection(COLLECTION_USERS)
            .document(cleanUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "Trophy cabinet listener error for uid=$cleanUid", error)
                    return@addSnapshotListener
                }
                if (snapshot != null && snapshot.exists() && snapshot.contains(FIELD_TROPHY_CABINET)) {
                    val parsed = fromFirestoreSnapshot(snapshot)
                    persistLocal(parsed, ownerUid = cleanUid)
                    _state.value = parsed
                } else {
                    val lastOwner = prefs.getString(KEY_OWNER_UID, null)
                    val seed = if (lastOwner.isNullOrBlank() || lastOwner == cleanUid) {
                        _state.value
                    } else {
                        StepHubTrophyState()
                    }
                    persistLocal(seed, ownerUid = cleanUid)
                    _state.value = seed
                    if (seed.earned.isNotEmpty()) {
                        syncToFirestore(cleanUid, seed)
                    }
                }
            }
    }

    fun unbindUser() {
        listener?.remove()
        listener = null
        boundUid = null
    }

    /**
     * Awards [type] to the signed-in player, increments its win counter (upgrading Bronze -> Silver ->
     * Gold -> Diamond), records [year] for annual Ballon d'Or awards, and writes `latestTrophyAward`
     * on `users/{uid}` so all connected friends immediately receive a Trophy Alert notification!
     */
    fun awardTrophy(
        type: StepHubTrophyType,
        winnerName: String,
        year: Int? = null,
        nowMs: Long = System.currentTimeMillis()
    ): TrophyNotificationPayload {
        val current = _state.value
        val existing = current.earned[type.id]
        val nextCount = (existing?.count ?: 0) + 1
        val nextYears = if (year != null) {
            ((existing?.yearsWon.orEmpty()) + year).distinct().sorted()
        } else {
            existing?.yearsWon.orEmpty()
        }
        val nextRecord = EarnedTrophyRecord(
            typeId = type.id,
            count = nextCount,
            lastWonAtMs = nowMs,
            yearsWon = nextYears
        )
        val tierLabel = nextRecord.metalTier.label
        val payload = TrophyNotificationPayload(
            eventId = "${type.id}_${nowMs}_${UUID.randomUUID().toString().take(6)}",
            trophyId = type.id,
            trophyTitle = type.title,
            tierLabel = tierLabel,
            year = year,
            winnerName = winnerName.ifBlank { "Player" },
            awardedAtMs = nowMs
        )
        val updatedEarned = current.earned.toMutableMap().apply {
            put(type.id, nextRecord)
        }
        val autoPinned = if (current.pinnedTrophyIds.size < StepHubTrophyRules.MAX_PINNED_TROPHIES &&
            type.id !in current.pinnedTrophyIds
        ) {
            current.pinnedTrophyIds + type.id
        } else {
            current.pinnedTrophyIds
        }
        val updated = current.copy(
            earned = updatedEarned,
            pinnedTrophyIds = autoPinned,
            lastClaimedBallonDorYear = if (type == StepHubTrophyType.BALLON_DOR && year != null) {
                maxOf(current.lastClaimedBallonDorYear, year)
            } else {
                current.lastClaimedBallonDorYear
            },
            latestAward = payload
        )
        save(updated)
        return payload
    }

    fun togglePinnedTrophy(typeId: String) {
        val current = _state.value
        if ((current.earned[typeId]?.count ?: 0) <= 0) return
        val existing = current.pinnedTrophyIds.filter { (current.earned[it]?.count ?: 0) > 0 }
        val updatedPinned = if (typeId in existing) {
            existing.filterNot { it == typeId }
        } else {
            (existing + typeId).takeLast(StepHubTrophyRules.MAX_PINNED_TROPHIES)
        }
        save(current.copy(pinnedTrophyIds = updatedPinned))
    }

    /**
     * Migrates any legacy Road to the Final / Club Builder [CupTrophy] items into the unified
     * StepHub Trophy Cabinet so they become clickable, pinnable, tiered, and visible to friends.
     */
    fun syncLegacyCupTrophies(cupTrophies: List<CupTrophy>) {
        if (cupTrophies.isEmpty()) return
        val current = _state.value
        val merged = StepHubTrophyRules.mergeLegacyCupTrophies(
            base = current,
            legacyCupIdsAndSeasons = cupTrophies.map { Triple(it.id, it.cupName, it.earnedAtMs) }
        )
        if (merged != current) {
            save(merged)
        }
    }

    private fun save(newState: StepHubTrophyState) {
        persistLocal(newState)
        _state.value = newState
        syncToFirestore(boundUid, newState)
    }

    private fun syncToFirestore(uid: String?, state: StepHubTrophyState) {
        if (uid.isNullOrBlank()) return
        val firestore = firestoreProvider() ?: return
        val payload = hashMapOf<String, Any>(
            FIELD_TROPHY_CABINET to toFirestoreMap(state),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        state.latestAward?.let { award ->
            payload[FIELD_LATEST_TROPHY_AWARD] = latestAwardToMap(award)
        }
        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .set(payload, SetOptions.merge())
            .addOnFailureListener { err ->
                Log.w(TAG, "Failed to sync trophy cabinet for uid=$uid", err)
            }
    }

    private fun loadLocal(): StepHubTrophyState {
        val earned = mutableMapOf<String, EarnedTrophyRecord>()
        val raw = prefs.getString(KEY_EARNED, null).orEmpty()
        raw.split(";").forEach { entry ->
            val parts = entry.split("|")
            if (parts.size >= 3) {
                val id = parts[0].trim()
                val count = parts[1].toIntOrNull() ?: 0
                val ts = parts[2].toLongOrNull() ?: 0L
                val years = parts.getOrNull(3).orEmpty()
                    .split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                if (id.isNotBlank() && count > 0) {
                    earned[id] = EarnedTrophyRecord(id, count, ts, years)
                }
            }
        }
        val pinned = prefs.getString(KEY_PINNED, null).orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() && (earned[it]?.count ?: 0) > 0 }
            .distinct()
            .take(StepHubTrophyRules.MAX_PINNED_TROPHIES)
        val lastYear = prefs.getInt(KEY_LAST_BALLON_YEAR, 0).coerceAtLeast(0)
        return StepHubTrophyState(
            earned = earned,
            pinnedTrophyIds = pinned,
            lastClaimedBallonDorYear = lastYear
        )
    }

    private fun persistLocal(state: StepHubTrophyState, ownerUid: String? = boundUid) {
        val encoded = state.earned.values
            .filter { it.count > 0 }
            .joinToString(";") { rec ->
                "${rec.typeId}|${rec.count}|${rec.lastWonAtMs}|${rec.yearsWon.joinToString(",")}"
            }
        val editor = prefs.edit()
            .putString(KEY_EARNED, encoded)
            .putString(KEY_PINNED, state.pinnedTrophyIds.joinToString(","))
            .putInt(KEY_LAST_BALLON_YEAR, state.lastClaimedBallonDorYear)
        if (!ownerUid.isNullOrBlank()) {
            editor.putString(KEY_OWNER_UID, ownerUid)
        }
        editor.apply()
    }

    companion object {
        private const val TAG = "StepHubTrophyRepo"
        private const val COLLECTION_USERS = "users"
        const val FIELD_TROPHY_CABINET = "trophyCabinet"
        const val FIELD_LATEST_TROPHY_AWARD = "latestTrophyAward"

        private const val PREFS_NAME = "stepball_trophy_cabinet"
        private const val KEY_OWNER_UID = "owner_uid"
        private const val KEY_EARNED = "earned_records"
        private const val KEY_PINNED = "pinned_ids"
        private const val KEY_LAST_BALLON_YEAR = "last_ballon_year"

        fun toFirestoreMap(state: StepHubTrophyState): Map<String, Any> {
            val earnedMap = state.earned.values
                .filter { it.count > 0 }
                .associate { rec ->
                    rec.typeId to mapOf(
                        "count" to rec.count,
                        "lastWonAtMs" to rec.lastWonAtMs,
                        "yearsWon" to rec.yearsWon
                    )
                }
            return hashMapOf(
                "earned" to earnedMap,
                "pinnedTrophyIds" to state.pinnedTrophyIds.take(StepHubTrophyRules.MAX_PINNED_TROPHIES),
                "lastClaimedBallonDorYear" to state.lastClaimedBallonDorYear,
                "totalTrophiesWon" to state.totalTrophiesWon
            )
        }

        fun latestAwardToMap(award: TrophyNotificationPayload): Map<String, Any> {
            val m = hashMapOf<String, Any>(
                "eventId" to award.eventId,
                "trophyId" to award.trophyId,
                "trophyTitle" to award.trophyTitle,
                "tierLabel" to award.tierLabel,
                "winnerName" to award.winnerName,
                "awardedAtMs" to award.awardedAtMs
            )
            award.year?.let { m["year"] = it }
            return m
        }

        fun fromFirestoreSnapshot(doc: DocumentSnapshot): StepHubTrophyState {
            @Suppress("UNCHECKED_CAST")
            val rawCabinet = doc.get(FIELD_TROPHY_CABINET) as? Map<String, Any>
            @Suppress("UNCHECKED_CAST")
            val rawLatest = doc.get(FIELD_LATEST_TROPHY_AWARD) as? Map<String, Any>
            return fromFirestoreMap(rawCabinet, rawLatest)
        }

        fun fromFirestoreMap(
            rawCabinet: Map<String, Any>?,
            rawLatest: Map<String, Any>? = null
        ): StepHubTrophyState {
            if (rawCabinet == null) return StepHubTrophyState(latestAward = parseLatestAward(rawLatest))
            val parsedEarned = mutableMapOf<String, EarnedTrophyRecord>()
            (rawCabinet["earned"] as? Map<*, *>)?.forEach { (k, v) ->
                val id = k?.toString()?.trim().orEmpty()
                val recMap = v as? Map<*, *> ?: return@forEach
                val count = (recMap["count"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0
                val lastWon = (recMap["lastWonAtMs"] as? Number)?.toLong() ?: 0L
                val years = (recMap["yearsWon"] as? List<*>)
                    ?.mapNotNull { (it as? Number)?.toInt() }
                    .orEmpty()
                if (id.isNotBlank() && count > 0) {
                    parsedEarned[id] = EarnedTrophyRecord(id, count, lastWon, years)
                }
            }
            val pinned = (rawCabinet["pinnedTrophyIds"] as? List<*>)
                ?.mapNotNull { it?.toString()?.trim() }
                ?.filter { (parsedEarned[it]?.count ?: 0) > 0 }
                ?.distinct()
                ?.take(StepHubTrophyRules.MAX_PINNED_TROPHIES)
                .orEmpty()
            val lastYear = (rawCabinet["lastClaimedBallonDorYear"] as? Number)?.toInt()?.coerceAtLeast(0) ?: 0
            return StepHubTrophyState(
                earned = parsedEarned,
                pinnedTrophyIds = pinned,
                lastClaimedBallonDorYear = lastYear,
                latestAward = parseLatestAward(rawLatest)
            )
        }

        fun parseLatestAward(raw: Map<String, Any>?): TrophyNotificationPayload? {
            if (raw == null) return null
            val eventId = (raw["eventId"] as? String)?.takeIf { it.isNotBlank() } ?: return null
            val trophyId = (raw["trophyId"] as? String)?.takeIf { it.isNotBlank() } ?: return null
            val trophyTitle = (raw["trophyTitle"] as? String)?.takeIf { it.isNotBlank() }
                ?: StepHubTrophyType.fromId(trophyId)?.title ?: return null
            val tierLabel = (raw["tierLabel"] as? String)?.ifBlank { "Gold" } ?: "Gold"
            val winnerName = (raw["winnerName"] as? String)?.ifBlank { "Player" } ?: "Player"
            val awardedAtMs = (raw["awardedAtMs"] as? Number)?.toLong() ?: 0L
            val year = (raw["year"] as? Number)?.toInt()
            return TrophyNotificationPayload(
                eventId = eventId,
                trophyId = trophyId,
                trophyTitle = trophyTitle,
                tierLabel = tierLabel,
                year = year,
                winnerName = winnerName,
                awardedAtMs = awardedAtMs
            )
        }
    }
}
