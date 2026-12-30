package com.stepan.stepball.data

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.model.ClubColorPalette
import com.stepan.stepball.model.ClubKitPattern
import com.stepan.stepball.model.CrestEmblem
import com.stepan.stepball.model.CrestPattern
import com.stepan.stepball.model.CrestShape
import com.stepan.stepball.model.MyClubState
import com.stepan.stepball.model.StadiumTier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists the player's customizable Club & Stadium state locally and syncs in real time
 * with Firestore (`users/{uid}.clubBuilder`).
 */
class ClubBuilderRepository(
    context: Context,
    private val firestoreProvider: () -> FirebaseFirestore? = {
        runCatching { FirebaseFirestore.getInstance() }.getOrNull()
    }
) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _state = MutableStateFlow(load())
    val state: StateFlow<MyClubState> = _state.asStateFlow()

    private var boundUid: String? = null
    private var remoteListener: ListenerRegistration? = null

    /**
     * Attaches a real-time Firestore listener to `users/{uid}` so stadium upgrades, unlocked
     * crests/kits, club identity, and matchday revenue cooldown stay tracked in Firebase.
     */
    fun bindUser(uid: String?) {
        val cleanUid = uid?.takeIf { it.isNotBlank() }
        if (cleanUid == boundUid && (cleanUid == null || remoteListener != null)) return
        unbindUser()
        boundUid = cleanUid ?: return

        val firestore = firestoreProvider() ?: return
        remoteListener = firestore.collection(COLLECTION_USERS)
            .document(cleanUid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w(TAG, "ClubBuilder listener error for uid=$cleanUid", error)
                    return@addSnapshotListener
                }
                @Suppress("UNCHECKED_CAST")
                val remoteMap = snapshot?.get(FIELD_CLUB_BUILDER) as? Map<String, Any>
                if (remoteMap != null) {
                    val parsed = fromFirestoreMap(remoteMap)
                    persistLocal(parsed, ownerUid = cleanUid)
                    _state.value = parsed
                } else {
                    val lastOwner = prefs.getString(KEY_OWNER_UID, null)
                    val seedState = if (lastOwner.isNullOrBlank() || lastOwner == cleanUid) {
                        _state.value
                    } else {
                        MyClubState()
                    }
                    persistLocal(seedState, ownerUid = cleanUid)
                    _state.value = seedState
                    syncStateToFirestore(cleanUid, seedState)
                }
            }
    }

    fun unbindUser() {
        remoteListener?.remove()
        remoteListener = null
        boundUid = null
    }

    private fun syncStateToFirestore(uid: String?, targetState: MyClubState) {
        if (uid.isNullOrBlank()) return
        val firestore = firestoreProvider() ?: return
        val payload = hashMapOf<String, Any>(
            FIELD_CLUB_BUILDER to toFirestoreMap(targetState),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        firestore.collection(COLLECTION_USERS)
            .document(uid)
            .set(payload, SetOptions.merge())
            .addOnFailureListener { err ->
                Log.w(TAG, "Failed to sync ClubBuilder to Firestore for uid=$uid", err)
            }
    }

    private fun load(): MyClubState {
        val level = prefs.getInt(KEY_STADIUM_LEVEL, 0).coerceIn(0, StadiumTier.entries.lastIndex)
        val defaultStadium = StadiumTier.fromLevel(level).defaultStadiumName
        return MyClubState(
            clubName = prefs.getString(KEY_CLUB_NAME, null)?.takeIf { it.isNotBlank() } ?: "My Sunday FC",
            clubTag = prefs.getString(KEY_CLUB_TAG, null)?.takeIf { it.isNotBlank() } ?: "MFC",
            stadiumName = prefs.getString(KEY_STADIUM_NAME, null)?.takeIf { it.isNotBlank() } ?: defaultStadium,
            stadiumLevel = level,
            crestShapeId = prefs.getString(KEY_CREST_SHAPE, CrestShape.CLASSIC_SHIELD.id) ?: CrestShape.CLASSIC_SHIELD.id,
            crestPatternId = prefs.getString(KEY_CREST_PATTERN, CrestPattern.SOLID.id) ?: CrestPattern.SOLID.id,
            crestEmblemId = prefs.getString(KEY_CREST_EMBLEM, CrestEmblem.BALL.id) ?: CrestEmblem.BALL.id,
            paletteId = prefs.getString(KEY_PALETTE, ClubColorPalette.GENERIC_SLATE.id) ?: ClubColorPalette.GENERIC_SLATE.id,
            kitPatternId = prefs.getString(KEY_KIT_PATTERN, ClubKitPattern.PLAIN.id) ?: ClubKitPattern.PLAIN.id,
            kitNumber = prefs.getInt(KEY_KIT_NUMBER, 10).coerceIn(1, 99),
            unlockedShapes = loadSet(KEY_UNLOCKED_SHAPES, CrestShape.CLASSIC_SHIELD.id),
            unlockedPatterns = loadSet(KEY_UNLOCKED_PATTERNS, CrestPattern.SOLID.id),
            unlockedEmblems = loadSet(KEY_UNLOCKED_EMBLEMS, CrestEmblem.BALL.id),
            unlockedPalettes = loadSet(KEY_UNLOCKED_PALETTES, ClubColorPalette.GENERIC_SLATE.id),
            unlockedKits = loadSet(KEY_UNLOCKED_KITS, ClubKitPattern.PLAIN.id),
            lastIncomeClaimMs = prefs.getLong(KEY_LAST_INCOME_MS, 0L)
        )
    }

    private fun loadSet(key: String, defaultId: String): Set<String> {
        val raw = prefs.getString(key, null).orEmpty()
        val parsed = raw.split(",").map { it.trim() }.filter { it.isNotBlank() }.toSet()
        return parsed + defaultId
    }

    private fun persistLocal(newState: MyClubState, ownerUid: String? = boundUid) {
        val editor = prefs.edit()
            .putString(KEY_CLUB_NAME, newState.clubName)
            .putString(KEY_CLUB_TAG, newState.clubTag)
            .putString(KEY_STADIUM_NAME, newState.stadiumName)
            .putInt(KEY_STADIUM_LEVEL, newState.stadiumLevel)
            .putString(KEY_CREST_SHAPE, newState.crestShapeId)
            .putString(KEY_CREST_PATTERN, newState.crestPatternId)
            .putString(KEY_CREST_EMBLEM, newState.crestEmblemId)
            .putString(KEY_PALETTE, newState.paletteId)
            .putString(KEY_KIT_PATTERN, newState.kitPatternId)
            .putInt(KEY_KIT_NUMBER, newState.kitNumber)
            .putString(KEY_UNLOCKED_SHAPES, newState.unlockedShapes.joinToString(","))
            .putString(KEY_UNLOCKED_PATTERNS, newState.unlockedPatterns.joinToString(","))
            .putString(KEY_UNLOCKED_EMBLEMS, newState.unlockedEmblems.joinToString(","))
            .putString(KEY_UNLOCKED_PALETTES, newState.unlockedPalettes.joinToString(","))
            .putString(KEY_UNLOCKED_KITS, newState.unlockedKits.joinToString(","))
            .putLong(KEY_LAST_INCOME_MS, newState.lastIncomeClaimMs)
        if (!ownerUid.isNullOrBlank()) {
            editor.putString(KEY_OWNER_UID, ownerUid)
        }
        editor.apply()
    }

    private fun save(newState: MyClubState) {
        persistLocal(newState)
        _state.value = newState
        syncStateToFirestore(boundUid, newState)
    }

    fun updateIdentity(clubName: String, clubTag: String, stadiumName: String, kitNumber: Int) {
        val current = _state.value
        val cleanName = clubName.trim().take(24).ifBlank { current.clubName }
        val cleanTag = clubTag.trim().uppercase().replace(Regex("[^A-Z0-9]"), "").take(3).ifBlank { current.clubTag }
        val cleanStadium = stadiumName.trim().take(28).ifBlank { current.stadiumName }
        save(
            current.copy(
                clubName = cleanName,
                clubTag = cleanTag,
                stadiumName = cleanStadium,
                kitNumber = kitNumber.coerceIn(1, 99)
            )
        )
    }

    /**
     * Advances stadium to the next tier (caller verifies & spends StepCoins first).
     * Returns the newly reached [StadiumTier].
     */
    fun applyStadiumUpgrade(): StadiumTier {
        val current = _state.value
        val next = current.stadiumTier.nextTier ?: return current.stadiumTier
        val updatedStadiumName = if (current.stadiumName == current.stadiumTier.defaultStadiumName) {
            next.defaultStadiumName
        } else {
            current.stadiumName
        }
        save(
            current.copy(
                stadiumLevel = next.level,
                stadiumName = updatedStadiumName
            )
        )
        return next
    }

    fun unlockAndEquipShape(shape: CrestShape) {
        val current = _state.value
        save(
            current.copy(
                crestShapeId = shape.id,
                unlockedShapes = current.unlockedShapes + shape.id
            )
        )
    }

    fun unlockAndEquipPattern(pattern: CrestPattern) {
        val current = _state.value
        save(
            current.copy(
                crestPatternId = pattern.id,
                unlockedPatterns = current.unlockedPatterns + pattern.id
            )
        )
    }

    fun unlockAndEquipEmblem(emblem: CrestEmblem) {
        val current = _state.value
        save(
            current.copy(
                crestEmblemId = emblem.id,
                unlockedEmblems = current.unlockedEmblems + emblem.id
            )
        )
    }

    fun unlockAndEquipPalette(palette: ClubColorPalette) {
        val current = _state.value
        save(
            current.copy(
                paletteId = palette.id,
                unlockedPalettes = current.unlockedPalettes + palette.id
            )
        )
    }

    fun unlockAndEquipKit(kit: ClubKitPattern) {
        val current = _state.value
        save(
            current.copy(
                kitPatternId = kit.id,
                unlockedKits = current.unlockedKits + kit.id
            )
        )
    }

    fun markMatchdayIncomeClaimed(nowMs: Long = System.currentTimeMillis()): Int {
        val current = _state.value
        if (!current.canClaimMatchdayIncome(nowMs)) return 0
        val amount = current.stadiumTier.matchdayIncomeCoins
        save(current.copy(lastIncomeClaimMs = nowMs))
        return amount
    }

    companion object {
        private const val TAG = "ClubBuilderRepository"
        private const val COLLECTION_USERS = "users"
        const val FIELD_CLUB_BUILDER = "clubBuilder"

        private const val PREFS_NAME = "stepball_club_builder"
        private const val KEY_OWNER_UID = "owner_uid"
        private const val KEY_CLUB_NAME = "club_name"
        private const val KEY_CLUB_TAG = "club_tag"
        private const val KEY_STADIUM_NAME = "stadium_name"
        private const val KEY_STADIUM_LEVEL = "stadium_level"
        private const val KEY_CREST_SHAPE = "crest_shape"
        private const val KEY_CREST_PATTERN = "crest_pattern"
        private const val KEY_CREST_EMBLEM = "crest_emblem"
        private const val KEY_PALETTE = "palette"
        private const val KEY_KIT_PATTERN = "kit_pattern"
        private const val KEY_KIT_NUMBER = "kit_number"
        private const val KEY_UNLOCKED_SHAPES = "unlocked_shapes"
        private const val KEY_UNLOCKED_PATTERNS = "unlocked_patterns"
        private const val KEY_UNLOCKED_EMBLEMS = "unlocked_emblems"
        private const val KEY_UNLOCKED_PALETTES = "unlocked_palettes"
        private const val KEY_UNLOCKED_KITS = "unlocked_kits"
        private const val KEY_LAST_INCOME_MS = "last_income_ms"

        fun toFirestoreMap(state: MyClubState, nowMs: Long = System.currentTimeMillis()): Map<String, Any> =
            hashMapOf(
                "clubName" to state.clubName,
                "clubTag" to state.clubTag,
                "stadiumName" to state.stadiumName,
                "stadiumLevel" to state.stadiumLevel,
                "stadiumTierName" to state.stadiumTier.title,
                "stadiumCapacity" to state.stadiumTier.capacity,
                "clubPrestige" to state.prestigeRating,
                "crestShapeId" to state.crestShapeId,
                "crestPatternId" to state.crestPatternId,
                "crestEmblemId" to state.crestEmblemId,
                "paletteId" to state.paletteId,
                "kitPatternId" to state.kitPatternId,
                "kitNumber" to state.kitNumber,
                "unlockedShapes" to state.unlockedShapes.sorted(),
                "unlockedPatterns" to state.unlockedPatterns.sorted(),
                "unlockedEmblems" to state.unlockedEmblems.sorted(),
                "unlockedPalettes" to state.unlockedPalettes.sorted(),
                "unlockedKits" to state.unlockedKits.sorted(),
                "lastIncomeClaimMs" to state.lastIncomeClaimMs,
                "updatedAtMs" to nowMs
            )

        fun fromFirestoreMap(raw: Map<String, Any>): MyClubState {
            val level = (raw["stadiumLevel"] as? Number)?.toInt()
                ?.coerceIn(0, StadiumTier.entries.lastIndex) ?: 0
            val defaultStadium = StadiumTier.fromLevel(level).defaultStadiumName

            fun stringSet(key: String, defaultId: String): Set<String> {
                val list = (raw[key] as? List<*>)
                    ?.filterIsInstance<String>()
                    ?.filter { it.isNotBlank() }
                    ?.toSet()
                    .orEmpty()
                return list + defaultId
            }

            return MyClubState(
                clubName = (raw["clubName"] as? String)?.takeIf { it.isNotBlank() } ?: "My Sunday FC",
                clubTag = (raw["clubTag"] as? String)?.takeIf { it.isNotBlank() } ?: "MFC",
                stadiumName = (raw["stadiumName"] as? String)?.takeIf { it.isNotBlank() } ?: defaultStadium,
                stadiumLevel = level,
                crestShapeId = (raw["crestShapeId"] as? String)?.takeIf { it.isNotBlank() }
                    ?: CrestShape.CLASSIC_SHIELD.id,
                crestPatternId = (raw["crestPatternId"] as? String)?.takeIf { it.isNotBlank() }
                    ?: CrestPattern.SOLID.id,
                crestEmblemId = (raw["crestEmblemId"] as? String)?.takeIf { it.isNotBlank() }
                    ?: CrestEmblem.BALL.id,
                paletteId = (raw["paletteId"] as? String)?.takeIf { it.isNotBlank() }
                    ?: ClubColorPalette.GENERIC_SLATE.id,
                kitPatternId = (raw["kitPatternId"] as? String)?.takeIf { it.isNotBlank() }
                    ?: ClubKitPattern.PLAIN.id,
                kitNumber = (raw["kitNumber"] as? Number)?.toInt()?.coerceIn(1, 99) ?: 10,
                unlockedShapes = stringSet("unlockedShapes", CrestShape.CLASSIC_SHIELD.id),
                unlockedPatterns = stringSet("unlockedPatterns", CrestPattern.SOLID.id),
                unlockedEmblems = stringSet("unlockedEmblems", CrestEmblem.BALL.id),
                unlockedPalettes = stringSet("unlockedPalettes", ClubColorPalette.GENERIC_SLATE.id),
                unlockedKits = stringSet("unlockedKits", ClubKitPattern.PLAIN.id),
                lastIncomeClaimMs = (raw["lastIncomeClaimMs"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L
            )
        }
    }
}
