package com.stepan.stepball.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.android.gms.tasks.Task
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.stepan.stepball.R
import com.stepan.stepball.model.BannerTheme
import com.stepan.stepball.model.ModeStat
import com.stepan.stepball.model.UserProfile
import com.stepan.stepball.model.UserStats
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.suspendCancellableCoroutine
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "stepball_stats")

data class GameRecordOutcome(
    val xpAwarded: Int,
    val coinsAwarded: Int,
    val alreadyClaimedToday: Boolean
)

class UserStatsRepository(
    private val context: Context,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private object Keys {
        val DISPLAY_NAME = stringPreferencesKey("profile_display_name")
        val INITIALS = stringPreferencesKey("profile_initials")
        val USERNAME = stringPreferencesKey("profile_username")
        val PLAYER_TITLE = stringPreferencesKey("profile_title")
        val FAVORITE_CLUB = stringPreferencesKey("profile_favorite_club")
        val BIO = stringPreferencesKey("profile_bio")
        val BANNER_THEME = stringPreferencesKey("profile_banner_theme")
        val PROFILE_PHOTO_PATH = stringPreferencesKey("profile_photo_path")
        val BANNER_IMAGE_PATH = stringPreferencesKey("banner_image_path")
        val SHOW_ON_LEADERBOARD = booleanPreferencesKey("profile_show_leaderboard")
        val PUBLIC_PROFILE = booleanPreferencesKey("profile_public")
        val LEVEL = intPreferencesKey("level")
        val CURRENT_XP = intPreferencesKey("current_xp")
        val STREAK_DAYS = intPreferencesKey("streak_days")
        val BEST_STREAK = intPreferencesKey("best_streak")
        val LAST_PLAYED_DATE = stringPreferencesKey("last_played_date")
        val GAMES_PLAYED = intPreferencesKey("games_played")
        val TOTAL_CORRECT = intPreferencesKey("total_correct")
        val TOTAL_QUESTIONS = intPreferencesKey("total_questions")
        val DAILY_WINS = intPreferencesKey("daily_wins")
        val TROPHIES = intPreferencesKey("trophies")
        val COINS = intPreferencesKey("coins")
        val DAILY_REWARD_DATE = stringPreferencesKey("daily_reward_date")
        val DAILY_REWARDED_MODES = stringPreferencesKey("daily_rewarded_modes")

        fun modeRounds(id: String) = intPreferencesKey("mode_${id}_rounds")
        fun modeBestScore(id: String) = intPreferencesKey("mode_${id}_best")
        fun modeCorrect(id: String) = intPreferencesKey("mode_${id}_correct")
        fun modeQuestions(id: String) = intPreferencesKey("mode_${id}_questions")
    }

    private data class ModeMeta(
        val id: String,
        val title: String,
        val iconRes: Int,
        val isPrimaryAccent: Boolean,
        val isStepHub: Boolean = false,
        val defaultMaxScore: Int = 10
    )

    private val allModes = listOf(
        ModeMeta("stadium", "Guess The Stadium", R.drawable.ic_stadium, isPrimaryAccent = true),
        ModeMeta("logo", "Guess The Logo", R.drawable.ic_shield, isPrimaryAccent = false),
        ModeMeta("player", "Guess The Player", R.drawable.ic_account, isPrimaryAccent = true),
        ModeMeta("career", "Career Path", R.drawable.ic_career_path, isPrimaryAccent = false),
        ModeMeta("number", "Guess The Number", R.drawable.ic_jersey, isPrimaryAccent = true),
        ModeMeta("missing_xi", "Missing Player from Starting XI", R.drawable.ic_pitch, isPrimaryAccent = false),
        ModeMeta("transfer", "Guess The Transfer Fee", R.drawable.ic_transfer, isPrimaryAccent = true),
        ModeMeta("impostor", "Who's the Impostor?", R.drawable.ic_impostor, isPrimaryAccent = false),
        ModeMeta("mixed", "All-In Mixed Quiz", R.drawable.ic_mixed, isPrimaryAccent = true),
        ModeMeta("top_5", "Top 5", R.drawable.ic_top_5, isPrimaryAccent = false),
        ModeMeta("score", "Guess The Score", R.drawable.ic_scoreboard, isPrimaryAccent = true),
        ModeMeta("tiki_taka", "Tiki Taka", R.drawable.ic_tiki_taka, isPrimaryAccent = true),
        ModeMeta("find_imposter", "Find the Imposter", R.drawable.ic_impostor, isPrimaryAccent = false),
        // StepHub Exclusive Arena Modes
        ModeMeta("road_to_final", "Road to the Final", R.drawable.ic_shield, isPrimaryAccent = true, isStepHub = true, defaultMaxScore = 9),
        ModeMeta("step_shootout", "StepShootout", R.drawable.ic_scoreboard, isPrimaryAccent = false, isStepHub = true, defaultMaxScore = 5),
        ModeMeta("step_var", "VAR Referee", R.drawable.ic_pitch, isPrimaryAccent = true, isStepHub = true, defaultMaxScore = 10),
        ModeMeta("step_manager", "Touchline Manager", R.drawable.ic_stadium, isPrimaryAccent = false, isStepHub = true, defaultMaxScore = 3),
        ModeMeta("step_radar", "StepRadar", R.drawable.ic_account, isPrimaryAccent = true, isStepHub = true, defaultMaxScore = 8),
        ModeMeta("step_treble", "The Treble Challenge", R.drawable.ic_shield, isPrimaryAccent = false, isStepHub = true, defaultMaxScore = 12),
        ModeMeta("step_gauntlet", "Step d'Or Gauntlet", R.drawable.ic_mixed, isPrimaryAccent = true, isStepHub = true, defaultMaxScore = 10),
        ModeMeta("step_auction", "Career Auction", R.drawable.ic_transfer, isPrimaryAccent = false, isStepHub = true, defaultMaxScore = 5),
        ModeMeta("step_clash", "StepCard Clash", R.drawable.ic_tiki_taka, isPrimaryAccent = true, isStepHub = true, defaultMaxScore = 5),
        ModeMeta("step_draft", "StepDraft XI", R.drawable.ic_pitch, isPrimaryAccent = false, isStepHub = true, defaultMaxScore = 5),
        ModeMeta("step_higher_lower", "Higher or Lower", R.drawable.ic_top_5, isPrimaryAccent = true, isStepHub = true, defaultMaxScore = 15),
        ModeMeta("step_mystery", "Mystery StepCard", R.drawable.ic_impostor, isPrimaryAccent = false, isStepHub = true, defaultMaxScore = 5)
    )

    /**
     * Local DataStore flow (used directly in guest mode, and for device-local image paths).
     */
    val userStatsFlow: Flow<UserStats> = context.dataStore.data.map { prefs ->
        mapPrefsToUserStats(prefs)
    }

    /**
     * Real-time source-of-truth flow:
     * - When [uid] is null (guest mode), reads from local DataStore.
     * - When [uid] is non-null, attaches a real-time Firestore `addSnapshotListener` to
     *   `users/{uid}` so any change in Firestore (even direct edits in the Firebase Console
     *   or play from another device) updates the UI immediately.
     */
    fun observeUserStats(uid: String?): Flow<UserStats> {
        if (uid.isNullOrBlank()) return userStatsFlow

        val remoteDocFlow: Flow<DocumentSnapshot?> = callbackFlow {
            val registration = firestore.collection(COLLECTION_USERS)
                .document(uid)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        Log.w(TAG, "users/$uid listener error", error)
                        return@addSnapshotListener
                    }
                    trySend(snapshot)
                }
            awaitClose { registration.remove() }
        }

        return combine(userStatsFlow, remoteDocFlow) { localStats, remoteDoc ->
            if (remoteDoc != null && remoteDoc.exists()) {
                mapRemoteDocToUserStats(remoteDoc, localStats)
            } else {
                localStats
            }
        }
    }

    /**
     * Called once on sign-in. Creates `users/{uid}` ONLY if the document does not exist yet in
     * Firestore — never overwrites an existing Firestore profile with stale local data on launch.
     */
    suspend fun ensureRemoteUserInitialized(
        uid: String,
        authDisplayName: String? = null,
        authEmail: String? = null
    ) {
        runCatching {
            val docRef = firestore.collection(COLLECTION_USERS).document(uid)
            val existing = docRef.get().awaitTask()
            if (existing.exists()) {
                // Firestore already has this user's source-of-truth document; do NOT overwrite existing stats!
                // Backfill only fields that are missing (handles older docs or sub-field writes arriving first).
                val localPrefs = context.dataStore.data.first()
                val localStats = mapPrefsToUserStats(localPrefs)
                val localProfile = localStats.profile
                val fallbackDisplayName = localProfile.displayName
                    .ifBlank { authDisplayName.orEmpty() }
                    .ifBlank { authEmail?.substringBefore("@").orEmpty() }
                    .ifBlank { "Player" }
                val fallbackInitials = localProfile.initials
                    .ifBlank { computeInitials(fallbackDisplayName) }
                val fallbackUsername = localProfile.username
                    .trim()
                    .removePrefix("@")
                    .lowercase()
                    .ifBlank {
                        authEmail?.substringBefore("@")?.lowercase()
                            ?.replace(Regex("[^a-z0-9_]"), "").orEmpty()
                    }
                    .ifBlank { fallbackDisplayName.lowercase().replace(Regex("[^a-z0-9_]"), "") }
                    .ifBlank { "player" }

                val backfillUpdates = hashMapOf<String, Any>()
                if (!existing.contains("uid")) {
                    backfillUpdates["uid"] = uid
                }
                if (existing.getString("displayName").isNullOrBlank()) {
                    backfillUpdates["displayName"] = fallbackDisplayName
                }
                if (existing.getString("initials").isNullOrBlank()) {
                    backfillUpdates["initials"] = fallbackInitials
                }
                if (existing.getString("username").isNullOrBlank()) {
                    backfillUpdates["username"] = fallbackUsername
                }
                if (!existing.contains("playerTitle")) {
                    backfillUpdates["playerTitle"] = localProfile.playerTitle
                }
                if (!existing.contains("favoriteClub")) {
                    backfillUpdates["favoriteClub"] = localProfile.favoriteClub
                }
                if (!existing.contains("bio")) {
                    backfillUpdates["bio"] = localProfile.bio
                }
                if (!existing.contains("bannerTheme")) {
                    backfillUpdates["bannerTheme"] = localProfile.bannerTheme.name
                }
                if (!existing.contains("showOnLeaderboard")) {
                    backfillUpdates["showOnLeaderboard"] = localProfile.showOnLeaderboard
                }
                if (!existing.contains("publicProfile")) {
                    backfillUpdates["publicProfile"] = localProfile.publicProfile
                }
                if (!existing.contains("level")) {
                    backfillUpdates["level"] = localStats.currentLevel
                }
                if (!existing.contains("xp")) {
                    backfillUpdates["xp"] = localStats.totalXp
                }
                if (!existing.contains("streakDays")) {
                    backfillUpdates["streakDays"] = localStats.streakDays
                }
                if (!existing.contains("friends")) {
                    backfillUpdates["friends"] = emptyList<String>()
                }
                if (existing.getString("profilePhotoData").isNullOrBlank() &&
                    !localProfile.profilePhotoPath.isNullOrBlank()
                ) {
                    ProfileImageStorage.encodeImageForCloud(
                        path = localProfile.profilePhotoPath,
                        maxDimension = ProfileImageStorage.CLOUD_AVATAR_MAX_PX,
                        quality = ProfileImageStorage.CLOUD_AVATAR_QUALITY
                    )?.let { encoded ->
                        backfillUpdates["profilePhotoData"] = encoded
                        UserPhotoCache.put(uid, encoded)
                    }
                }
                if (existing.getString("bannerImageData").isNullOrBlank() &&
                    !localProfile.bannerImagePath.isNullOrBlank()
                ) {
                    ProfileImageStorage.encodeImageForCloud(
                        path = localProfile.bannerImagePath,
                        maxDimension = ProfileImageStorage.CLOUD_BANNER_MAX_PX,
                        quality = ProfileImageStorage.CLOUD_BANNER_QUALITY
                    )?.let { encoded ->
                        backfillUpdates["bannerImageData"] = encoded
                    }
                }
                if (!existing.contains("trophies")) {
                    backfillUpdates["trophies"] = localStats.trophies
                }
                if (!existing.contains("coins")) {
                    backfillUpdates["coins"] = localStats.coins
                }
                if (!existing.contains("totalCorrect")) {
                    backfillUpdates["totalCorrect"] = localPrefs[Keys.TOTAL_CORRECT] ?: 0
                }
                if (!existing.contains("totalQuestions")) {
                    backfillUpdates["totalQuestions"] = localPrefs[Keys.TOTAL_QUESTIONS] ?: 0
                }
                if (!existing.contains("accuracyPercent")) {
                    backfillUpdates["accuracyPercent"] = localStats.accuracyPercent
                }
                if (!existing.contains("lastPlayedDate")) {
                    backfillUpdates["lastPlayedDate"] = localStats.lastPlayedDate
                }
                if (!existing.contains("bestStreak")) {
                    backfillUpdates["bestStreak"] = localStats.bestStreak
                }
                if (!existing.contains("gamesPlayed")) {
                    backfillUpdates["gamesPlayed"] = localStats.gamesPlayed
                }
                if (!existing.contains("dailyWins")) {
                    backfillUpdates["dailyWins"] = localStats.dailyWins
                }
                if (!existing.contains("dailyRewardDate")) {
                    backfillUpdates["dailyRewardDate"] = LocalDate.now().toString()
                }
                if (!existing.contains("dailyRewardedModes")) {
                    backfillUpdates["dailyRewardedModes"] = localStats.dailyRewardedModes.sorted()
                }
                if (backfillUpdates.isNotEmpty()) {
                    backfillUpdates["updatedAt"] = FieldValue.serverTimestamp()
                    docRef.set(backfillUpdates, SetOptions.merge()).awaitTask()
                }
                return
            }

            // First-time sign-in: read actual persisted DataStore values (not empty initial state)
            val localPrefs = context.dataStore.data.first()
            val localStats = mapPrefsToUserStats(localPrefs)
            val profile = localStats.profile

            val displayName = profile.displayName
                .ifBlank { authDisplayName.orEmpty() }
                .ifBlank { authEmail?.substringBefore("@").orEmpty() }
                .ifBlank { "Player" }

            val initials = profile.initials
                .ifBlank { computeInitials(displayName) }

            val username = profile.username
                .trim()
                .removePrefix("@")
                .lowercase()
                .ifBlank {
                    authEmail?.substringBefore("@")?.lowercase()
                        ?.replace(Regex("[^a-z0-9_]"), "").orEmpty()
                }
                .ifBlank { displayName.lowercase().replace(Regex("[^a-z0-9_]"), "") }
                .ifBlank { "player" }

            val initialData = hashMapOf<String, Any>(
                "uid" to uid,
                "displayName" to displayName,
                "initials" to initials,
                "username" to username,
                "playerTitle" to profile.playerTitle,
                "favoriteClub" to profile.favoriteClub,
                "bio" to profile.bio,
                "bannerTheme" to profile.bannerTheme.name,
                "showOnLeaderboard" to profile.showOnLeaderboard,
                "publicProfile" to profile.publicProfile,
                "level" to localStats.currentLevel,
                "xp" to localStats.totalXp,
                "streakDays" to localStats.streakDays,
                "bestStreak" to localStats.bestStreak,
                "lastPlayedDate" to localStats.lastPlayedDate,
                "gamesPlayed" to localStats.gamesPlayed,
                "totalCorrect" to (localPrefs[Keys.TOTAL_CORRECT] ?: 0),
                "totalQuestions" to (localPrefs[Keys.TOTAL_QUESTIONS] ?: 0),
                "accuracyPercent" to localStats.accuracyPercent,
                "dailyWins" to localStats.dailyWins,
                "trophies" to localStats.trophies,
                "coins" to localStats.coins,
                "dailyRewardDate" to LocalDate.now().toString(),
                "dailyRewardedModes" to localStats.dailyRewardedModes.sorted(),
                "friends" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            allModes.forEach { meta ->
                val rounds = localPrefs[Keys.modeRounds(meta.id)] ?: 0
                if (rounds > 0) {
                    initialData["mode_${meta.id}_rounds"] = rounds
                    initialData["mode_${meta.id}_best"] = localPrefs[Keys.modeBestScore(meta.id)] ?: 0
                    initialData["mode_${meta.id}_correct"] = localPrefs[Keys.modeCorrect(meta.id)] ?: 0
                    initialData["mode_${meta.id}_questions"] = localPrefs[Keys.modeQuestions(meta.id)] ?: 0
                }
            }

            docRef.set(initialData, SetOptions.merge()).awaitTask()
            Log.d(TAG, "Initialized new Firestore document users/$uid (@$username)")
        }.onFailure { err ->
            Log.e(TAG, "ensureRemoteUserInitialized failed for uid=$uid", err)
        }
    }

    /**
     * Keeps local DataStore trophies mirrored with the unified StepCrowns / Trophies balance.
     */
    suspend fun setTrophiesLocal(newTotal: Int) {
        context.dataStore.edit { prefs ->
            prefs[Keys.TROPHIES] = newTotal.coerceAtLeast(0)
        }
    }

    /**
     * Awards StepHub trophies locally and atomically in Firestore (`users/{uid}.trophies` & `stepCrowns`).
     */
    suspend fun awardTrophies(deltaTrophies: Int, uid: String? = null) {
        if (deltaTrophies <= 0) return
        context.dataStore.edit { prefs ->
            prefs[Keys.TROPHIES] = (prefs[Keys.TROPHIES] ?: 0) + deltaTrophies
        }
        if (!uid.isNullOrBlank()) {
            runCatching {
                val docRef = firestore.collection(COLLECTION_USERS).document(uid)
                firestore.runTransaction { tx ->
                    val snap = tx.get(docRef)
                    val prevTrophies = snap.getLong("trophies")?.toInt() ?: 0
                    val prevCrowns = snap.getLong("stepCrowns")?.toInt() ?: 0
                    val updated = maxOf(prevTrophies, prevCrowns) + deltaTrophies
                    tx.set(
                        docRef,
                        mapOf(
                            "trophies" to updated,
                            "stepCrowns" to updated,
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                }.awaitTask()
            }.onFailure { err ->
                Log.w(TAG, "awardTrophies sync failed for uid=$uid", err)
            }
        }
    }

    /**
     * Awards StepCoins locally and atomically in Firestore (`users/{uid}.coins`).
     */
    suspend fun awardCoins(deltaCoins: Int, uid: String? = null) {
        if (deltaCoins <= 0) return
        val localBefore = context.dataStore.data.first()[Keys.COINS] ?: STARTING_COINS
        context.dataStore.edit { prefs ->
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: STARTING_COINS) + deltaCoins
        }
        if (!uid.isNullOrBlank()) {
            runCatching {
                val docRef = firestore.collection(COLLECTION_USERS).document(uid)
                firestore.runTransaction { tx ->
                    val snap = tx.get(docRef)
                    val prev = snap.getLong("coins")?.toInt() ?: localBefore
                    tx.set(
                        docRef,
                        mapOf(
                            "coins" to (prev + deltaCoins),
                            "updatedAt" to FieldValue.serverTimestamp()
                        ),
                        SetOptions.merge()
                    )
                }.awaitTask()
            }.onFailure { err ->
                Log.w(TAG, "awardCoins sync failed for uid=$uid", err)
            }
        }
    }

    /**
     * Spends StepCoins atomically for Club Builder upgrades & unlocks.
     * Returns `true` if the player had enough coins and the deduction succeeded.
     */
    suspend fun spendCoins(cost: Int, uid: String? = null): Boolean {
        if (cost <= 0) return true
        if (!uid.isNullOrBlank()) {
            val localBefore = context.dataStore.data.first()[Keys.COINS] ?: STARTING_COINS
            val remoteResult = runCatching {
                val docRef = firestore.collection(COLLECTION_USERS).document(uid)
                firestore.runTransaction { tx ->
                    val snap = tx.get(docRef)
                    val current = snap.getLong("coins")?.toInt() ?: localBefore
                    if (current < cost) {
                        -1
                    } else {
                        val updated = current - cost
                        tx.set(
                            docRef,
                            mapOf(
                                "coins" to updated,
                                "updatedAt" to FieldValue.serverTimestamp()
                            ),
                            SetOptions.merge()
                        )
                        updated
                    }
                }.awaitTask()
            }
            if (remoteResult.isSuccess) {
                val updatedBalance = remoteResult.getOrDefault(-1)
                if (updatedBalance < 0) return false
                context.dataStore.edit { prefs ->
                    prefs[Keys.COINS] = updatedBalance
                }
                return true
            }
            Log.w(TAG, "spendCoins remote transaction failed, falling back to local balance", remoteResult.exceptionOrNull())
        }

        var deducted = false
        context.dataStore.edit { prefs ->
            val current = prefs[Keys.COINS] ?: STARTING_COINS
            if (current >= cost) {
                prefs[Keys.COINS] = current - cost
                deducted = true
            }
        }
        return deducted
    }

    /**
     * Records a completed quiz round locally AND atomically updates `users/{uid}` in Firestore
     * via a transaction (reading the latest remote `xp`, `streakDays`, etc. first so Console
     * or multi-device updates are never overwritten).
     */
    @Volatile
    var activeLiveConfig: com.stepan.stepball.model.AdminLiveConfig =
        com.stepan.stepball.model.AdminLiveConfig()

    suspend fun recordGameResult(
        modeId: String,
        correctAnswers: Int,
        totalQuestions: Int,
        xpEarned: Int,
        uid: String? = null,
        isDailyChallenge: Boolean = false,
        isOfflineMode: Boolean = false,
        coinRewardOverride: Int? = null
    ): GameRecordOutcome {
        val today = LocalDate.now()
        val todayStr = today.toString()
        val effectiveXpEarned = activeLiveConfig.applyXpMultiplier(xpEarned)
        val baseCoinsEarned = coinRewardOverride
            ?: ((correctAnswers * 10) +
                if (totalQuestions > 0 && correctAnswers * 10 >= totalQuestions * 7) 40 else 0)
        val matchCoinsEarned = activeLiveConfig.applyCoinsMultiplier(baseCoinsEarned)

        var finalOutcome = GameRecordOutcome(
            xpAwarded = effectiveXpEarned,
            coinsAwarded = matchCoinsEarned,
            alreadyClaimedToday = false
        )

        // 1. Update local DataStore cache
        context.dataStore.edit { prefs ->
            val localResolution = resolveOfflineDailyReward(
                modeId = modeId,
                isOfflineMode = isOfflineMode,
                xpEarned = effectiveXpEarned,
                coinsEarned = matchCoinsEarned,
                storedDate = prefs[Keys.DAILY_REWARD_DATE],
                storedModes = parseModeSet(prefs[Keys.DAILY_REWARDED_MODES]),
                todayDate = todayStr
            )
            finalOutcome = GameRecordOutcome(
                xpAwarded = localResolution.xpAwarded,
                coinsAwarded = localResolution.coinsAwarded,
                alreadyClaimedToday = localResolution.alreadyClaimedToday
            )

            var level = prefs[Keys.LEVEL] ?: 1
            var xp = (prefs[Keys.CURRENT_XP] ?: 0) + localResolution.xpAwarded
            while (xp >= xpRequiredForLevel(level)) {
                xp -= xpRequiredForLevel(level)
                level += 1
            }
            prefs[Keys.LEVEL] = level
            prefs[Keys.CURRENT_XP] = xp
            prefs[Keys.COINS] = (prefs[Keys.COINS] ?: STARTING_COINS) + localResolution.coinsAwarded
            if (isOfflineMode) {
                prefs[Keys.DAILY_REWARD_DATE] = todayStr
                prefs[Keys.DAILY_REWARDED_MODES] = localResolution.updatedModesToday.sorted().joinToString(",")
            }

            val lastPlayedStr = prefs[Keys.LAST_PLAYED_DATE]
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val newStreak = computeNextStreak(lastPlayedStr, currentStreak, today)

            prefs[Keys.STREAK_DAYS] = newStreak
            prefs[Keys.BEST_STREAK] = maxOf(prefs[Keys.BEST_STREAK] ?: 0, newStreak)
            prefs[Keys.LAST_PLAYED_DATE] = todayStr

            prefs[Keys.GAMES_PLAYED] = (prefs[Keys.GAMES_PLAYED] ?: 0) + 1
            prefs[Keys.TOTAL_CORRECT] = (prefs[Keys.TOTAL_CORRECT] ?: 0) + correctAnswers
            prefs[Keys.TOTAL_QUESTIONS] = (prefs[Keys.TOTAL_QUESTIONS] ?: 0) + totalQuestions
            if (isDailyChallenge && correctAnswers > 0) {
                prefs[Keys.DAILY_WINS] = (prefs[Keys.DAILY_WINS] ?: 0) + 1
            }

            prefs[Keys.modeRounds(modeId)] = (prefs[Keys.modeRounds(modeId)] ?: 0) + 1
            val prevBest = prefs[Keys.modeBestScore(modeId)] ?: 0
            prefs[Keys.modeBestScore(modeId)] = maxOf(prevBest, correctAnswers)
            prefs[Keys.modeCorrect(modeId)] = (prefs[Keys.modeCorrect(modeId)] ?: 0) + correctAnswers
            prefs[Keys.modeQuestions(modeId)] = (prefs[Keys.modeQuestions(modeId)] ?: 0) + totalQuestions
        }

        // 2. If signed in, atomically update Firestore source-of-truth via Transaction
        if (!uid.isNullOrBlank()) {
            runCatching {
                val docRef = firestore.collection(COLLECTION_USERS).document(uid)
                val remoteOutcome = firestore.runTransaction { tx ->
                    val snap = tx.get(docRef)
                    val remoteStoredDate = snap.getString("dailyRewardDate")
                    val remoteStoredModes = (snap.get("dailyRewardedModes") as? List<*>)
                        ?.filterIsInstance<String>()
                        ?.toSet()
                        .orEmpty()
                    val remoteResolution = resolveOfflineDailyReward(
                        modeId = modeId,
                        isOfflineMode = isOfflineMode,
                        xpEarned = effectiveXpEarned,
                        coinsEarned = matchCoinsEarned,
                        storedDate = remoteStoredDate,
                        storedModes = remoteStoredModes,
                        todayDate = todayStr
                    )

                    val prevTotalXp = (snap.getLong("xp")?.toInt())
                        ?: run {
                            val lvl = snap.getLong("level")?.toInt() ?: 1
                            cumulativeXpFor(lvl, 0)
                        }
                    val newTotalXp = (prevTotalXp + remoteResolution.xpAwarded).coerceAtLeast(0)
                    val (newLevel, _) = levelAndProgressFromTotalXp(newTotalXp)

                    val lastPlayedStr = snap.getString("lastPlayedDate")
                    val prevStreak = snap.getLong("streakDays")?.toInt() ?: 0
                    val newStreak = computeNextStreak(lastPlayedStr, prevStreak, today)
                    val newBestStreak = maxOf(snap.getLong("bestStreak")?.toInt() ?: 0, newStreak)

                    val newGamesPlayed = (snap.getLong("gamesPlayed")?.toInt() ?: 0) + 1
                    val newCoins = (snap.getLong("coins")?.toInt() ?: STARTING_COINS) + remoteResolution.coinsAwarded
                    val newTotalCorrect = (snap.getLong("totalCorrect")?.toInt() ?: 0) + correctAnswers
                    val newTotalQuestions = (snap.getLong("totalQuestions")?.toInt() ?: 0) + totalQuestions
                    val newAccuracyPercent = if (newTotalQuestions > 0) {
                        ((newTotalCorrect.toFloat() / newTotalQuestions) * 100).toInt()
                    } else {
                        0
                    }
                    val prevDailyWins = snap.getLong("dailyWins")?.toInt() ?: 0
                    val newDailyWins = if (isDailyChallenge && correctAnswers > 0) {
                        prevDailyWins + 1
                    } else {
                        prevDailyWins
                    }

                    val roundsKey = "mode_${modeId}_rounds"
                    val bestKey = "mode_${modeId}_best"
                    val correctKey = "mode_${modeId}_correct"
                    val questionsKey = "mode_${modeId}_questions"

                    val updates = hashMapOf<String, Any>(
                        "uid" to uid,
                        "xp" to newTotalXp,
                        "level" to newLevel,
                        "streakDays" to newStreak,
                        "bestStreak" to newBestStreak,
                        "lastPlayedDate" to todayStr,
                        "gamesPlayed" to newGamesPlayed,
                        "coins" to newCoins,
                        "totalCorrect" to newTotalCorrect,
                        "totalQuestions" to newTotalQuestions,
                        "accuracyPercent" to newAccuracyPercent,
                        "dailyWins" to newDailyWins,
                        "updatedAt" to FieldValue.serverTimestamp(),
                        roundsKey to ((snap.getLong(roundsKey)?.toInt() ?: 0) + 1),
                        bestKey to maxOf(snap.getLong(bestKey)?.toInt() ?: 0, correctAnswers),
                        correctKey to ((snap.getLong(correctKey)?.toInt() ?: 0) + correctAnswers),
                        questionsKey to ((snap.getLong(questionsKey)?.toInt() ?: 0) + totalQuestions)
                    )
                    if (isOfflineMode) {
                        updates["dailyRewardDate"] = todayStr
                        updates["dailyRewardedModes"] = remoteResolution.updatedModesToday.sorted()
                    }
                    tx.set(docRef, updates, SetOptions.merge())
                    GameRecordOutcome(
                        xpAwarded = remoteResolution.xpAwarded,
                        coinsAwarded = remoteResolution.coinsAwarded,
                        alreadyClaimedToday = remoteResolution.alreadyClaimedToday
                    )
                }.awaitTask()
                finalOutcome = remoteOutcome
            }.onFailure { err ->
                Log.e(TAG, "Failed to update Firestore game result for uid=$uid", err)
            }
        }
        return finalOutcome
    }

    /**
     * Saves user profile edits locally AND merges them into `users/{uid}` in Firestore
     * without touching `xp`, `level`, `streakDays`, or `friends`.
     */
    suspend fun updateProfile(profile: UserProfile, uid: String? = null) {
        val cleanDisplayName = profile.displayName.trim()
        val cleanInitials = profile.initials.trim().uppercase().take(2)
        val cleanUsername = profile.username.trim().removePrefix("@").replace(" ", "").lowercase()

        context.dataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = cleanDisplayName
            prefs[Keys.INITIALS] = cleanInitials
            prefs[Keys.USERNAME] = cleanUsername
            prefs[Keys.PLAYER_TITLE] = profile.playerTitle.trim()
            prefs[Keys.FAVORITE_CLUB] = profile.favoriteClub.trim()
            prefs[Keys.BIO] = profile.bio.trim()
            prefs[Keys.BANNER_THEME] = profile.bannerTheme.name
            if (profile.profilePhotoPath.isNullOrBlank()) {
                prefs.remove(Keys.PROFILE_PHOTO_PATH)
            } else {
                prefs[Keys.PROFILE_PHOTO_PATH] = profile.profilePhotoPath
            }
            if (profile.bannerImagePath.isNullOrBlank()) {
                prefs.remove(Keys.BANNER_IMAGE_PATH)
            } else {
                prefs[Keys.BANNER_IMAGE_PATH] = profile.bannerImagePath
            }
            prefs[Keys.SHOW_ON_LEADERBOARD] = profile.showOnLeaderboard
            prefs[Keys.PUBLIC_PROFILE] = profile.publicProfile
        }

        if (!uid.isNullOrBlank()) {
            runCatching {
                val cloudPhoto = ProfileImageStorage.encodeImageForCloud(
                    path = profile.profilePhotoPath,
                    maxDimension = ProfileImageStorage.CLOUD_AVATAR_MAX_PX,
                    quality = ProfileImageStorage.CLOUD_AVATAR_QUALITY
                ).orEmpty()
                val cloudBanner = ProfileImageStorage.encodeImageForCloud(
                    path = profile.bannerImagePath,
                    maxDimension = ProfileImageStorage.CLOUD_BANNER_MAX_PX,
                    quality = ProfileImageStorage.CLOUD_BANNER_QUALITY
                ).orEmpty()

                val updates = hashMapOf<String, Any>(
                    "uid" to uid,
                    "displayName" to cleanDisplayName.ifBlank { "Player" },
                    "initials" to cleanInitials.ifBlank { computeInitials(cleanDisplayName) },
                    "username" to cleanUsername.ifBlank {
                        cleanDisplayName.lowercase().replace(Regex("[^a-z0-9_]"), "").ifBlank { "player" }
                    },
                    "playerTitle" to profile.playerTitle.trim(),
                    "favoriteClub" to profile.favoriteClub.trim(),
                    "bio" to profile.bio.trim(),
                    "bannerTheme" to profile.bannerTheme.name,
                    "profilePhotoData" to cloudPhoto,
                    "bannerImageData" to cloudBanner,
                    "showOnLeaderboard" to profile.showOnLeaderboard,
                    "publicProfile" to profile.publicProfile,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                firestore.collection(COLLECTION_USERS)
                    .document(uid)
                    .set(updates, SetOptions.merge())
                    .awaitTask()
                UserPhotoCache.put(uid, cloudPhoto)
            }.onFailure { err ->
                Log.e(TAG, "Failed to update Firestore profile for uid=$uid", err)
            }
        }
    }

    private fun mapPrefsToUserStats(prefs: Preferences): UserStats {
        val level = prefs[Keys.LEVEL] ?: 1
        val currentXp = prefs[Keys.CURRENT_XP] ?: 0
        val totalXp = cumulativeXpFor(level, currentXp)
        val storedStreak = prefs[Keys.STREAK_DAYS] ?: 0
        val bestStreak = prefs[Keys.BEST_STREAK] ?: 0
        val lastPlayedStr = prefs[Keys.LAST_PLAYED_DATE]
        val gamesPlayed = prefs[Keys.GAMES_PLAYED] ?: 0
        val totalCorrect = prefs[Keys.TOTAL_CORRECT] ?: 0
        val totalQuestions = prefs[Keys.TOTAL_QUESTIONS] ?: 0
        val dailyWins = prefs[Keys.DAILY_WINS] ?: 0

        val profile = UserProfile(
            displayName = prefs[Keys.DISPLAY_NAME] ?: "",
            initials = prefs[Keys.INITIALS] ?: "",
            username = prefs[Keys.USERNAME] ?: "",
            playerTitle = prefs[Keys.PLAYER_TITLE] ?: "",
            favoriteClub = prefs[Keys.FAVORITE_CLUB] ?: "",
            bio = prefs[Keys.BIO] ?: "",
            bannerTheme = prefs[Keys.BANNER_THEME]?.let { name ->
                runCatching { BannerTheme.valueOf(name) }.getOrNull()
            } ?: BannerTheme.CRIMSON,
            profilePhotoPath = prefs[Keys.PROFILE_PHOTO_PATH]?.takeIf { it.isNotBlank() },
            bannerImagePath = prefs[Keys.BANNER_IMAGE_PATH]?.takeIf { it.isNotBlank() },
            showOnLeaderboard = prefs[Keys.SHOW_ON_LEADERBOARD] ?: true,
            publicProfile = prefs[Keys.PUBLIC_PROFILE] ?: true
        )

        val today = LocalDate.now()
        val activeStreak = if (lastPlayedStr != null) {
            val lastPlayed = runCatching { LocalDate.parse(lastPlayedStr) }.getOrNull()
            if (lastPlayed != null && ChronoUnit.DAYS.between(lastPlayed, today) <= 1) {
                storedStreak
            } else {
                0
            }
        } else {
            0
        }

        val accuracy = if (totalQuestions > 0) {
            ((totalCorrect.toFloat() / totalQuestions) * 100).toInt()
        } else {
            0
        }

        val xpForNextLevel = xpRequiredForLevel(level)

        val modeStats = allModes.map { meta ->
            val rounds = prefs[Keys.modeRounds(meta.id)] ?: 0
            val best = prefs[Keys.modeBestScore(meta.id)] ?: 0
            val correct = prefs[Keys.modeCorrect(meta.id)] ?: 0
            val questions = prefs[Keys.modeQuestions(meta.id)] ?: 0
            val modeAcc = if (questions > 0) {
                ((correct.toFloat() / questions) * 100).toInt()
            } else {
                0
            }

            ModeStat(
                id = meta.id,
                title = meta.title,
                bestScore = best,
                maxScore = meta.defaultMaxScore,
                roundsPlayed = rounds,
                accuracyPercent = modeAcc,
                iconRes = meta.iconRes,
                isPrimaryAccent = meta.isPrimaryAccent,
                isStepHub = meta.isStepHub
            )
        }

        val todayStr = today.toString()
        val dailyRewardedModes = if (prefs[Keys.DAILY_REWARD_DATE] == todayStr) {
            parseModeSet(prefs[Keys.DAILY_REWARDED_MODES])
        } else {
            emptySet()
        }

        return UserStats(
            currentLevel = level,
            currentXp = currentXp,
            totalXp = totalXp,
            xpForNextLevel = xpForNextLevel,
            streakDays = activeStreak,
            bestStreak = bestStreak,
            lastPlayedDate = lastPlayedStr.orEmpty(),
            completedDaysInCycle = (activeStreak % 5).let { if (activeStreak > 0 && it == 0) 5 else it },
            gamesPlayed = gamesPlayed,
            accuracyPercent = accuracy,
            dailyWins = dailyWins,
            trophies = prefs[Keys.TROPHIES] ?: 0,
            coins = prefs[Keys.COINS] ?: STARTING_COINS,
            dailyRewardedModes = dailyRewardedModes,
            modeStats = modeStats,
            profile = profile
        )
    }

    private fun mapRemoteDocToUserStats(
        doc: DocumentSnapshot,
        localFallback: UserStats
    ): UserStats {
        val remoteXp = doc.getLong("xp")?.toInt()
        val remoteLevel = doc.getLong("level")?.toInt()

        val (level, currentXp, totalXp) = when {
            remoteXp != null -> {
                val (derivedLevel, progressXp) = levelAndProgressFromTotalXp(remoteXp)
                // If someone edited `level` directly in Console while xp is 0, honor remoteLevel
                if (remoteXp == 0 && remoteLevel != null && remoteLevel > 1) {
                    Triple(remoteLevel, 0, cumulativeXpFor(remoteLevel, 0))
                } else {
                    Triple(derivedLevel, progressXp, remoteXp)
                }
            }
            remoteLevel != null -> {
                val cleanLevel = remoteLevel.coerceAtLeast(1)
                Triple(cleanLevel, 0, cumulativeXpFor(cleanLevel, 0))
            }
            else -> Triple(localFallback.currentLevel, localFallback.currentXp, localFallback.totalXp)
        }

        val lastPlayedStr = doc.getString("lastPlayedDate")
        val storedStreak = doc.getLong("streakDays")?.toInt() ?: 0
        val activeStreak = if (lastPlayedStr != null) {
            val lastPlayed = runCatching { LocalDate.parse(lastPlayedStr) }.getOrNull()
            if (lastPlayed != null && ChronoUnit.DAYS.between(lastPlayed, LocalDate.now()) <= 1) {
                storedStreak
            } else {
                0
            }
        } else {
            // If streakDays was set directly in Console without lastPlayedDate, show it directly!
            storedStreak
        }

        val bestStreak = maxOf(
            doc.getLong("bestStreak")?.toInt() ?: localFallback.bestStreak,
            activeStreak
        )
        val gamesPlayed = doc.getLong("gamesPlayed")?.toInt() ?: localFallback.gamesPlayed
        val totalCorrect = doc.getLong("totalCorrect")?.toInt()
        val totalQuestions = doc.getLong("totalQuestions")?.toInt()
        val accuracy = if (totalCorrect != null && totalQuestions != null && totalQuestions > 0) {
            ((totalCorrect.toFloat() / totalQuestions) * 100).toInt()
        } else if (doc.contains("totalQuestions")) {
            0
        } else {
            localFallback.accuracyPercent
        }
        val dailyWins = doc.getLong("dailyWins")?.toInt() ?: localFallback.dailyWins

        val displayName = doc.getString("displayName") ?: localFallback.profile.displayName
        val initials = doc.getString("initials")
            ?.ifBlank { computeInitials(displayName) }
            ?: localFallback.profile.initials.ifBlank { computeInitials(displayName) }
        val username = doc.getString("username")
            ?.trim()
            ?.removePrefix("@")
            ?: localFallback.profile.username

        val remoteTheme = doc.getString("bannerTheme")?.let { name ->
            runCatching { BannerTheme.valueOf(name) }.getOrNull()
        }

        val remotePhoto = doc.getString("profilePhotoData")?.takeIf { it.isNotBlank() }
        val remoteBanner = doc.getString("bannerImageData")?.takeIf { it.isNotBlank() }
        if (remotePhoto != null) {
            UserPhotoCache.put(doc.id, remotePhoto)
        }

        val mergedProfile = UserProfile(
            displayName = displayName,
            initials = initials,
            username = username,
            playerTitle = doc.getString("playerTitle") ?: localFallback.profile.playerTitle,
            favoriteClub = doc.getString("favoriteClub") ?: localFallback.profile.favoriteClub,
            bio = doc.getString("bio") ?: localFallback.profile.bio,
            bannerTheme = remoteTheme ?: localFallback.profile.bannerTheme,
            // Prefer local full-res image if present; fall back to cloud-synced Base64 image
            profilePhotoPath = localFallback.profile.profilePhotoPath?.takeIf { it.isNotBlank() } ?: remotePhoto,
            bannerImagePath = localFallback.profile.bannerImagePath?.takeIf { it.isNotBlank() } ?: remoteBanner,
            showOnLeaderboard = doc.getBoolean("showOnLeaderboard")
                ?: localFallback.profile.showOnLeaderboard,
            publicProfile = doc.getBoolean("publicProfile")
                ?: localFallback.profile.publicProfile
        )

        val modeStats = allModes.mapIndexed { idx, meta ->
            val roundsKey = "mode_${meta.id}_rounds"
            if (doc.contains(roundsKey)) {
                val rounds = doc.getLong(roundsKey)?.toInt() ?: 0
                val best = doc.getLong("mode_${meta.id}_best")?.toInt() ?: 0
                val correct = doc.getLong("mode_${meta.id}_correct")?.toInt() ?: 0
                val questions = doc.getLong("mode_${meta.id}_questions")?.toInt() ?: 0
                val modeAcc = if (questions > 0) {
                    ((correct.toFloat() / questions) * 100).toInt()
                } else {
                    0
                }
                ModeStat(
                    id = meta.id,
                    title = meta.title,
                    bestScore = best,
                    maxScore = meta.defaultMaxScore,
                    roundsPlayed = rounds,
                    accuracyPercent = modeAcc,
                    iconRes = meta.iconRes,
                    isPrimaryAccent = meta.isPrimaryAccent,
                    isStepHub = meta.isStepHub
                )
            } else {
                localFallback.modeStats.getOrNull(idx) ?: ModeStat(
                    id = meta.id,
                    title = meta.title,
                    bestScore = 0,
                    maxScore = meta.defaultMaxScore,
                    roundsPlayed = 0,
                    accuracyPercent = 0,
                    iconRes = meta.iconRes,
                    isPrimaryAccent = meta.isPrimaryAccent,
                    isStepHub = meta.isStepHub
                )
            }
        }

        val todayStr = LocalDate.now().toString()
        val remoteRewardDate = doc.getString("dailyRewardDate")
        val dailyRewardedModes = when {
            remoteRewardDate == todayStr -> (doc.get("dailyRewardedModes") as? List<*>)
                ?.filterIsInstance<String>()
                ?.toSet()
                .orEmpty()
            remoteRewardDate != null -> emptySet()
            else -> localFallback.dailyRewardedModes
        }

        val remoteCrowns = doc.getLong("stepCrowns")?.toInt()
        val remoteTrophies = doc.getLong("trophies")?.toInt()
        val unifiedTrophies = when {
            remoteCrowns != null && remoteTrophies != null -> maxOf(remoteCrowns, remoteTrophies)
            remoteCrowns != null -> remoteCrowns
            remoteTrophies != null -> remoteTrophies
            else -> localFallback.trophies
        }.coerceAtLeast(0)

        return UserStats(
            name = displayName.ifBlank { "Player" },
            initials = initials.ifBlank { "PL" },
            currentLevel = level,
            currentXp = currentXp,
            totalXp = totalXp,
            xpForNextLevel = xpRequiredForLevel(level),
            streakDays = activeStreak,
            bestStreak = bestStreak,
            lastPlayedDate = lastPlayedStr.orEmpty(),
            completedDaysInCycle = (activeStreak % 5).let { if (activeStreak > 0 && it == 0) 5 else it },
            gamesPlayed = gamesPlayed,
            accuracyPercent = accuracy,
            dailyWins = dailyWins,
            trophies = unifiedTrophies,
            coins = doc.getLong("coins")?.toInt() ?: localFallback.coins,
            dailyRewardedModes = dailyRewardedModes,
            modeStats = modeStats,
            profile = mergedProfile
        )
    }

    private fun computeNextStreak(
        lastPlayedStr: String?,
        previousStreak: Int,
        today: LocalDate
    ): Int {
        if (lastPlayedStr.isNullOrBlank()) return maxOf(1, previousStreak)
        val lastPlayed = runCatching { LocalDate.parse(lastPlayedStr) }.getOrNull() ?: return 1
        return when (ChronoUnit.DAYS.between(lastPlayed, today)) {
            0L -> previousStreak.coerceAtLeast(1)
            1L -> previousStreak + 1
            else -> 1
        }
    }

    private fun xpRequiredForLevel(level: Int): Int = 200 + (level * 100)

    private fun cumulativeXpFor(level: Int, currentXp: Int): Int {
        var total = 0
        for (l in 1 until level.coerceAtLeast(1)) {
            total += xpRequiredForLevel(l)
        }
        return total + currentXp.coerceAtLeast(0)
    }

    private fun levelAndProgressFromTotalXp(totalXp: Int): Pair<Int, Int> {
        var level = 1
        var remaining = totalXp.coerceAtLeast(0)
        while (remaining >= xpRequiredForLevel(level)) {
            remaining -= xpRequiredForLevel(level)
            level += 1
        }
        return level to remaining
    }

    private fun computeInitials(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0].first()}${parts[1].first()}".uppercase()
            parts.size == 1 -> parts[0].take(2).uppercase()
            else -> "PL"
        }
    }

    private fun parseModeSet(raw: String?): Set<String> =
        raw.orEmpty()
            .split(",")
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .toSet()

    companion object {
        private const val TAG = "UserStatsRepository"
        private const val COLLECTION_USERS = "users"
        const val STARTING_COINS = 150
        const val ONLINE_WIN_COINS = 60
        const val ONLINE_DRAW_COINS = 25
        const val ONLINE_PLAY_COINS = 15

        fun onlineMatchCoins(won: Boolean, draw: Boolean = false): Int = when {
            won -> ONLINE_WIN_COINS
            draw -> ONLINE_DRAW_COINS
            else -> ONLINE_PLAY_COINS
        }

        data class DailyRewardResolution(
            val xpAwarded: Int,
            val coinsAwarded: Int,
            val alreadyClaimedToday: Boolean,
            val updatedModesToday: Set<String>
        )

        /**
         * Awards full XP and StepCoins on every completed game (both online and offline),
         * regardless of how many times the player replays the same mode in a day.
         */
        fun resolveOfflineDailyReward(
            modeId: String,
            isOfflineMode: Boolean,
            xpEarned: Int,
            coinsEarned: Int,
            storedDate: String?,
            storedModes: Set<String>,
            todayDate: String
        ): DailyRewardResolution {
            val activeToday = if (storedDate == todayDate) storedModes else emptySet()
            return DailyRewardResolution(
                xpAwarded = xpEarned,
                coinsAwarded = coinsEarned,
                alreadyClaimedToday = false,
                updatedModesToday = if (isOfflineMode) activeToday + modeId else activeToday
            )
        }
    }
}

private suspend fun <T> Task<T>.awaitTask(): T =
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
