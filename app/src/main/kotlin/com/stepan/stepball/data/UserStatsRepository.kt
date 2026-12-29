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

        fun modeRounds(id: String) = intPreferencesKey("mode_${id}_rounds")
        fun modeBestScore(id: String) = intPreferencesKey("mode_${id}_best")
        fun modeCorrect(id: String) = intPreferencesKey("mode_${id}_correct")
        fun modeQuestions(id: String) = intPreferencesKey("mode_${id}_questions")
    }

    private data class ModeMeta(
        val id: String,
        val title: String,
        val iconRes: Int,
        val isPrimaryAccent: Boolean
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
        ModeMeta("find_imposter", "Find the Imposter", R.drawable.ic_impostor, isPrimaryAccent = false)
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
                // Firestore already has this user's source-of-truth document; do NOT overwrite stats!
                // Only backfill missing cloud photo/banner if the user already picked one locally.
                val localProfile = mapPrefsToUserStats(context.dataStore.data.first()).profile
                val mediaUpdates = hashMapOf<String, Any>()
                if (existing.getString("profilePhotoData").isNullOrBlank() &&
                    !localProfile.profilePhotoPath.isNullOrBlank()
                ) {
                    ProfileImageStorage.encodeImageForCloud(
                        path = localProfile.profilePhotoPath,
                        maxDimension = ProfileImageStorage.CLOUD_AVATAR_MAX_PX,
                        quality = ProfileImageStorage.CLOUD_AVATAR_QUALITY
                    )?.let { encoded ->
                        mediaUpdates["profilePhotoData"] = encoded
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
                        mediaUpdates["bannerImageData"] = encoded
                    }
                }
                if (mediaUpdates.isNotEmpty()) {
                    docRef.set(mediaUpdates, SetOptions.merge()).awaitTask()
                }
                return
            }

            // First-time sign-in: read actual persisted DataStore values (not empty initial state)
            val localStats = mapPrefsToUserStats(context.dataStore.data.first())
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
                "gamesPlayed" to localStats.gamesPlayed,
                "dailyWins" to localStats.dailyWins,
                "friends" to emptyList<String>()
            )

            docRef.set(initialData, SetOptions.merge()).awaitTask()
            Log.d(TAG, "Initialized new Firestore document users/$uid (@$username)")
        }.onFailure { err ->
            Log.e(TAG, "ensureRemoteUserInitialized failed for uid=$uid", err)
        }
    }

    /**
     * Records a completed quiz round locally AND atomically updates `users/{uid}` in Firestore
     * via a transaction (reading the latest remote `xp`, `streakDays`, etc. first so Console
     * or multi-device updates are never overwritten).
     */
    suspend fun recordGameResult(
        modeId: String,
        correctAnswers: Int,
        totalQuestions: Int,
        xpEarned: Int,
        uid: String? = null,
        isDailyChallenge: Boolean = false
    ) {
        val today = LocalDate.now()

        // 1. Update local DataStore cache
        context.dataStore.edit { prefs ->
            var level = prefs[Keys.LEVEL] ?: 1
            var xp = (prefs[Keys.CURRENT_XP] ?: 0) + xpEarned
            while (xp >= xpRequiredForLevel(level)) {
                xp -= xpRequiredForLevel(level)
                level += 1
            }
            prefs[Keys.LEVEL] = level
            prefs[Keys.CURRENT_XP] = xp

            val lastPlayedStr = prefs[Keys.LAST_PLAYED_DATE]
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0
            val newStreak = computeNextStreak(lastPlayedStr, currentStreak, today)

            prefs[Keys.STREAK_DAYS] = newStreak
            prefs[Keys.BEST_STREAK] = maxOf(prefs[Keys.BEST_STREAK] ?: 0, newStreak)
            prefs[Keys.LAST_PLAYED_DATE] = today.toString()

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
                firestore.runTransaction { tx ->
                    val snap = tx.get(docRef)
                    val prevTotalXp = (snap.getLong("xp")?.toInt())
                        ?: run {
                            val lvl = snap.getLong("level")?.toInt() ?: 1
                            cumulativeXpFor(lvl, 0)
                        }
                    val newTotalXp = (prevTotalXp + xpEarned).coerceAtLeast(0)
                    val (newLevel, _) = levelAndProgressFromTotalXp(newTotalXp)

                    val lastPlayedStr = snap.getString("lastPlayedDate")
                    val prevStreak = snap.getLong("streakDays")?.toInt() ?: 0
                    val newStreak = computeNextStreak(lastPlayedStr, prevStreak, today)
                    val newBestStreak = maxOf(snap.getLong("bestStreak")?.toInt() ?: 0, newStreak)

                    val newGamesPlayed = (snap.getLong("gamesPlayed")?.toInt() ?: 0) + 1
                    val newTotalCorrect = (snap.getLong("totalCorrect")?.toInt() ?: 0) + correctAnswers
                    val newTotalQuestions = (snap.getLong("totalQuestions")?.toInt() ?: 0) + totalQuestions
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
                        "lastPlayedDate" to today.toString(),
                        "gamesPlayed" to newGamesPlayed,
                        "totalCorrect" to newTotalCorrect,
                        "totalQuestions" to newTotalQuestions,
                        "dailyWins" to newDailyWins,
                        roundsKey to ((snap.getLong(roundsKey)?.toInt() ?: 0) + 1),
                        bestKey to maxOf(snap.getLong(bestKey)?.toInt() ?: 0, correctAnswers),
                        correctKey to ((snap.getLong(correctKey)?.toInt() ?: 0) + correctAnswers),
                        questionsKey to ((snap.getLong(questionsKey)?.toInt() ?: 0) + totalQuestions)
                    )
                    tx.set(docRef, updates, SetOptions.merge())
                }.awaitTask()
            }.onFailure { err ->
                Log.e(TAG, "Failed to update Firestore game result for uid=$uid", err)
            }
        }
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
                    "publicProfile" to profile.publicProfile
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
                maxScore = 10,
                roundsPlayed = rounds,
                accuracyPercent = modeAcc,
                iconRes = meta.iconRes,
                isPrimaryAccent = meta.isPrimaryAccent
            )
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
                    maxScore = 10,
                    roundsPlayed = rounds,
                    accuracyPercent = modeAcc,
                    iconRes = meta.iconRes,
                    isPrimaryAccent = meta.isPrimaryAccent
                )
            } else {
                localFallback.modeStats.getOrNull(idx) ?: ModeStat(
                    id = meta.id,
                    title = meta.title,
                    bestScore = 0,
                    maxScore = 10,
                    roundsPlayed = 0,
                    accuracyPercent = 0,
                    iconRes = meta.iconRes,
                    isPrimaryAccent = meta.isPrimaryAccent
                )
            }
        }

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

    companion object {
        private const val TAG = "UserStatsRepository"
        private const val COLLECTION_USERS = "users"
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
