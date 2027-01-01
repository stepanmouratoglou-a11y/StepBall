package com.stepan.stepball.model

data class FriendEntry(
    val id: String,
    val displayName: String,
    val username: String,
    val initials: String,
    val seasonScore: Int,
    val isCurrentUser: Boolean = false,
    val accentIndex: Int = 0,
    val profilePhotoData: String? = null,
    val isOnline: Boolean = false,
    val lastActiveAt: Long = 0L,
    val latestTrophyAward: TrophyNotificationPayload? = null
)

data class FriendFullProfile(
    val uid: String,
    val displayName: String = "Player",
    val username: String = "",
    val initials: String = "PL",
    val playerTitle: String = "Rookie",
    val favoriteClub: String = "",
    val bio: String = "",
    val bannerTheme: BannerTheme = BannerTheme.CRIMSON,
    val profilePhotoData: String? = null,
    val bannerImageData: String? = null,
    val isOnline: Boolean = false,
    val lastActiveAt: Long = 0L,
    val level: Int = 1,
    val currentXp: Int = 0,
    val xpForNextLevel: Int = 300,
    val totalXp: Int = 0,
    val streakDays: Int = 0,
    val bestStreak: Int = 0,
    val gamesPlayed: Int = 0,
    val accuracyPercent: Int = 0,
    val dailyWins: Int = 0,
    val identityClub: MyClubState? = null,
    val unlockedCardIds: List<Int> = emptyList(),
    val pinnedCardIds: List<Int> = emptyList(),
    val captainCardId: Int? = null,
    val trophyCabinet: StepHubTrophyState = StepHubTrophyState(),
    val stepCrownsState: StepCrownsState = StepCrownsState(),
    val stepHubModeStats: List<ModeStat> = emptyList(),
    val stepCardStats: StepCardCollectionState = StepCardCollectionState()
)

data class FriendRequest(
    val id: String,
    val displayName: String,
    val username: String,
    val initials: String,
    val seasonScore: Int,
    val accentIndex: Int = 0
)

enum class H2HOutcome(val code: String) {
    WIN("W"),
    LOSS("L"),
    DRAW("D")
}

data class ModeH2HStats(
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val recentForm: List<String> = emptyList()
) {
    val totalMatches: Int get() = wins + losses + draws

    val winRatePercent: Int
        get() = if (totalMatches == 0) 0 else ((wins.toFloat() / totalMatches) * 100f).toInt()

    fun rivalryTitle(winStreak: Int = 0): String = when {
        totalMatches == 0 -> "Fresh Rivalry"
        winStreak >= 3 -> "On Fire (${winStreak}W streak)"
        totalMatches >= 10 && wins == losses -> "Eternal Rivals"
        wins - losses >= 3 -> "Derby Boss"
        losses - wins >= 3 -> "Revenge Tour"
        wins == losses && totalMatches >= 2 -> "Deadlock Derby"
        wins > losses -> "Edge Ahead"
        else -> "Chasing Back"
    }
}

data class FriendH2HRecord(
    val opponentUid: String,
    val opponentName: String = "",
    val opponentInitials: String = "",
    val byMode: Map<String, ModeH2HStats> = emptyMap(),
    val overallRecentForm: List<String> = emptyList(),
    val currentWinStreak: Int = 0,
    val lastPlayedAt: Long = 0L
) {
    fun statsForMode(modeId: String?): ModeH2HStats {
        if (modeId.isNullOrBlank()) {
            val totalW = byMode.values.sumOf { it.wins }
            val totalL = byMode.values.sumOf { it.losses }
            val totalD = byMode.values.sumOf { it.draws }
            return ModeH2HStats(
                wins = totalW,
                losses = totalL,
                draws = totalD,
                recentForm = overallRecentForm
            )
        }
        return byMode[modeId] ?: ModeH2HStats()
    }
}
