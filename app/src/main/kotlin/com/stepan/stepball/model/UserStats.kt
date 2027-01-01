package com.stepan.stepball.model

import androidx.annotation.DrawableRes

enum class BannerTheme(val label: String) {
    CRIMSON("Crimson"),
    PITCH("Pitch"),
    AMBER("Amber")
}

data class ModeStat(
    val id: String,
    val title: String,
    val bestScore: Int,
    val maxScore: Int = 10,
    val roundsPlayed: Int,
    val accuracyPercent: Int,
    @DrawableRes val iconRes: Int,
    val isPrimaryAccent: Boolean = true, // true = Crimson, false = Amber
    val isStepHub: Boolean = false
)

data class UserStats(
    val name: String = "Player",
    val initials: String = "PL",
    val rankTitle: String = "Rookie Striker",
    val currentLevel: Int = 1,
    val currentXp: Int = 0,
    val totalXp: Int = 0,
    val xpForNextLevel: Int = 300,
    val streakDays: Int = 0,
    val bestStreak: Int = 0,
    val lastPlayedDate: String = "",
    val completedDaysInCycle: Int = 0,
    val gamesPlayed: Int = 0,
    val accuracyPercent: Int = 0,
    val dailyWins: Int = 0,
    val trophies: Int = 0,
    val coins: Int = 150,
    val dailyRewardedModes: Set<String> = emptySet(),
    val modeStats: List<ModeStat> = emptyList(),
    val profile: UserProfile = UserProfile()
) {
    val playedModes: List<ModeStat>
        get() = modeStats.filter { it.roundsPlayed > 0 }

    val stepHubModeStats: List<ModeStat>
        get() = modeStats.filter { it.isStepHub }

    val playedStepHubModes: List<ModeStat>
        get() = modeStats.filter { it.isStepHub && it.roundsPlayed > 0 }

    val classicModeStats: List<ModeStat>
        get() = modeStats.filter { !it.isStepHub }

    fun isOfflineModeRewardClaimedToday(modeId: String): Boolean = false
}

data class UserProfile(
    val displayName: String = "",
    val initials: String = "",
    val username: String = "",
    val playerTitle: String = "",
    val favoriteClub: String = "",
    val bio: String = "",
    val bannerTheme: BannerTheme = BannerTheme.CRIMSON,
    val profilePhotoPath: String? = null,
    val bannerImagePath: String? = null,
    val showOnLeaderboard: Boolean = true,
    val publicProfile: Boolean = true
)