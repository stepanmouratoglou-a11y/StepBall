package com.stepan.stepball.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.stepan.stepball.R
import com.stepan.stepball.model.BannerTheme
import com.stepan.stepball.model.ModeStat
import com.stepan.stepball.model.UserProfile
import com.stepan.stepball.model.UserStats
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.temporal.ChronoUnit

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "stepball_stats")

class UserStatsRepository(private val context: Context) {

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
        val LAST_PLAYED_DATE = stringPreferencesKey("last_played_date") // ISO-8601 e.g. "2026-12-26"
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
        ModeMeta("number", "Guess The Number", R.drawable.ic_jersey, isPrimaryAccent = true)
    )

    val userStatsFlow: Flow<UserStats> = context.dataStore.data.map { prefs ->
        val level = prefs[Keys.LEVEL] ?: 1
        val currentXp = prefs[Keys.CURRENT_XP] ?: 0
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
        // Check if streak expired while user was away
        val today = LocalDate.now()
        val activeStreak = if (lastPlayedStr != null) {
            val lastPlayed = LocalDate.parse(lastPlayedStr)
            val daysSince = ChronoUnit.DAYS.between(lastPlayed, today)
            if (daysSince <= 1) storedStreak else 0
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

        UserStats(
            currentLevel = level,
            currentXp = currentXp,
            xpForNextLevel = xpForNextLevel,
            streakDays = activeStreak,
            bestStreak = bestStreak,
            completedDaysInCycle = (activeStreak % 5).let { if (activeStreak > 0 && it == 0) 5 else it },
            gamesPlayed = gamesPlayed,
            accuracyPercent = accuracy,
            dailyWins = dailyWins,
            modeStats = modeStats,
            profile = profile
        )
    }

    /**
     * Call this whenever a player finishes a game round.
     */
    suspend fun recordGameResult(
        modeId: String,
        correctAnswers: Int,
        totalQuestions: Int,
        xpEarned: Int,
        isDailyChallenge: Boolean = false
    ) {
        context.dataStore.edit { prefs ->
            var level = prefs[Keys.LEVEL] ?: 1
            var xp = (prefs[Keys.CURRENT_XP] ?: 0) + xpEarned
            while (xp >= xpRequiredForLevel(level)) {
                xp -= xpRequiredForLevel(level)
                level += 1
            }
            prefs[Keys.LEVEL] = level
            prefs[Keys.CURRENT_XP] = xp

            val today = LocalDate.now()
            val lastPlayedStr = prefs[Keys.LAST_PLAYED_DATE]
            val currentStreak = prefs[Keys.STREAK_DAYS] ?: 0

            val newStreak = if (lastPlayedStr == null) {
                1
            } else {
                val lastPlayed = LocalDate.parse(lastPlayedStr)
                when (ChronoUnit.DAYS.between(lastPlayed, today)) {
                    0L -> currentStreak.coerceAtLeast(1) // Already played today
                    1L -> currentStreak + 1              // Consecutive day!
                    else -> 1                            // Missed a day -> reset to 1
                }
            }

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
    }
    suspend fun updateProfile(profile: UserProfile) {
        context.dataStore.edit { prefs ->
            prefs[Keys.DISPLAY_NAME] = profile.displayName.trim()
            prefs[Keys.INITIALS] = profile.initials.trim().uppercase().take(2)
            prefs[Keys.USERNAME] = profile.username.trim()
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
    }
    private fun xpRequiredForLevel(level: Int): Int = 200 + (level * 100)
}