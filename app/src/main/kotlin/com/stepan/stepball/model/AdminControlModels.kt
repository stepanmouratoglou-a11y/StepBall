package com.stepan.stepball.model

import androidx.compose.ui.graphics.Color

/**
 * Real-time global app configuration controlled exclusively by Admins from the Admin Control Center.
 * Stored in Firestore at `app_control/live_config` (readable by all signed-in users, writable only by admins).
 */
data class AdminLiveConfig(
    val maintenanceMode: Boolean = false,
    val maintenanceMessage: String = "StepBall is currently undergoing a quick upgrade. We'll be back on the pitch shortly!",
    val globalBannerText: String = "",
    val xpMultiplier: Double = 1.0,
    val coinsMultiplier: Double = 1.0,
    val doubleCrownsEvent: Boolean = false,
    /** Map of game mode ID (e.g. "top5", "step_auction", "tiki_taka") -> custom lock reason message. */
    val lockedModes: Map<String, String> = emptyMap(),
    /** Map of top-level tab key ("online", "stephub") -> custom lock reason message. */
    val lockedTabs: Map<String, String> = emptyMap(),
    val updatedAtMs: Long = 0L,
    val updatedBy: String = ""
) {
    val safeXpMultiplier: Double get() = xpMultiplier.coerceIn(1.0, 5.0)
    val safeCoinsMultiplier: Double get() = coinsMultiplier.coerceIn(1.0, 5.0)

    fun isModeLocked(modeId: String): Boolean = lockedModes.containsKey(modeId)
    fun lockReasonForMode(modeId: String): String =
        lockedModes[modeId]?.takeIf { it.isNotBlank() } ?: "This game mode is temporarily locked for maintenance."

    fun isTabLocked(tabKey: String): Boolean = lockedTabs.containsKey(tabKey)
    fun lockReasonForTab(tabKey: String): String =
        lockedTabs[tabKey]?.takeIf { it.isNotBlank() } ?: "This section is temporarily locked for maintenance."

    fun applyXpMultiplier(baseXp: Int): Int {
        if (baseXp <= 0) return 0
        return (baseXp * safeXpMultiplier).toInt().coerceAtLeast(baseXp)
    }

    fun applyCoinsMultiplier(baseCoins: Int): Int {
        if (baseCoins <= 0) return 0
        return (baseCoins * safeCoinsMultiplier).toInt().coerceAtLeast(baseCoins)
    }

    fun applyCrownsEvent(baseCrowns: Int): Int {
        if (baseCrowns <= 0) return 0
        return if (doubleCrownsEvent) (baseCrowns * 2).coerceAtMost(150) else baseCrowns
    }

    val hasAnyActiveBoost: Boolean
        get() = safeXpMultiplier > 1.0 || safeCoinsMultiplier > 1.0 || doubleCrownsEvent
}

enum class AdminPopupTheme(
    val id: String,
    val label: String,
    val gradientColors: List<Color>,
    val accentColor: Color,
    val buttonBg: Color,
    val buttonFg: Color
) {
    GOLD(
        id = "GOLD",
        label = "Prestige Gold",
        gradientColors = listOf(Color(0xFF231504), Color(0xFF4A3107), Color(0xFF1A0F03)),
        accentColor = Color(0xFFF4CA64),
        buttonBg = Color(0xFFF4CA64),
        buttonFg = Color(0xFF231504)
    ),
    CRIMSON(
        id = "CRIMSON",
        label = "StepBall Crimson",
        gradientColors = listOf(Color(0xFF4A0610), Color(0xFF8C0B23), Color(0xFF2B0309)),
        accentColor = Color(0xFFFFB3AF),
        buttonBg = Color(0xFFFFFFFF),
        buttonFg = Color(0xFF8C0B23)
    ),
    EMERALD(
        id = "EMERALD",
        label = "Pitch Emerald",
        gradientColors = listOf(Color(0xFF042F1A), Color(0xFF046A38), Color(0xFF031F11)),
        accentColor = Color(0xFF6EE7B7),
        buttonBg = Color(0xFF34D399),
        buttonFg = Color(0xFF022C22)
    ),
    ROYAL_BLUE(
        id = "ROYAL_BLUE",
        label = "UCL Royal",
        gradientColors = listOf(Color(0xFF0A193A), Color(0xFF1D4ED8), Color(0xFF081229)),
        accentColor = Color(0xFF93C5FD),
        buttonBg = Color(0xFF60A5FA),
        buttonFg = Color(0xFF0A193A)
    );

    companion object {
        fun fromId(raw: String?): AdminPopupTheme =
            entries.find { it.id.equals(raw?.trim(), ignoreCase = true) } ?: GOLD
    }
}

/**
 * Admin-created custom popup pushed to all users in real time via `app_control/popups/items/{id}`.
 * Supports optional one-time StepCoins gift drops!
 */
data class AdminCustomPopup(
    val id: String = "",
    val badge: String = "ANNOUNCEMENT",
    val title: String = "",
    val message: String = "",
    val ctaLabel: String = "Got it!",
    val theme: AdminPopupTheme = AdminPopupTheme.GOLD,
    val bonusCoins: Int = 0,
    val active: Boolean = true,
    val createdAtMs: Long = 0L,
    val createdBy: String = ""
)

enum class AdminBroadcastCategory(val id: String, val label: String, val emoji: String) {
    UPDATE("UPDATE", "Update", "🚀"),
    EVENT("EVENT", "Live Event", "⚡"),
    REWARD("REWARD", "Reward", "🎁"),
    ALERT("ALERT", "Alert", "📢");

    companion object {
        fun fromId(raw: String?): AdminBroadcastCategory =
            entries.find { it.id.equals(raw?.trim(), ignoreCase = true) } ?: UPDATE
    }
}

/**
 * Global broadcast push notification created by the Admin (`app_control/broadcasts/items/{id}`).
 * Every user's app listens in real time and posts a local heads-up notification opening [targetTab].
 */
data class AdminBroadcastNotification(
    val id: String = "",
    val title: String = "",
    val body: String = "",
    val category: AdminBroadcastCategory = AdminBroadcastCategory.UPDATE,
    val targetTab: Int = 0, // 0=Home, 1=Online, 2=StepHub, 3=Friends, 4=Profile
    val createdAtMs: Long = 0L,
    val createdBy: String = ""
)

enum class RoadmapStatus(
    val id: String,
    val label: String,
    val badgeBg: Color,
    val badgeFg: Color
) {
    PLANNED("PLANNED", "Planned", Color(0xFFE2E8F0), Color(0xFF1E293B)),
    IN_PROGRESS("IN_PROGRESS", "In Progress", Color(0xFFDBEAFE), Color(0xFF1E40AF)),
    TESTING("TESTING", "Testing", Color(0xFFFEF3C7), Color(0xFF92400E)),
    SHIPPED("SHIPPED", "Shipped", Color(0xFFD1FAE5), Color(0xFF065F46));

    fun next(): RoadmapStatus = entries[(ordinal + 1) % entries.size]

    companion object {
        fun fromId(raw: String?): RoadmapStatus =
            entries.find { it.id.equals(raw?.trim(), ignoreCase = true) } ?: PLANNED
    }
}

/**
 * Upcoming change / feature tracked in the Admin Roadmap (`app_control/roadmap/items/{id}`).
 */
data class AdminRoadmapItem(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val versionTag: String = "v1.1",
    val etaLabel: String = "Soon",
    val status: RoadmapStatus = RoadmapStatus.PLANNED,
    val createdAtMs: Long = 0L
)

/**
 * User-submitted quiz problem report from `quiz_reports/{id}`.
 */
data class AdminQuizReport(
    val id: String = "",
    val modeId: String = "",
    val modeTitle: String = "",
    val questionSummary: String = "",
    val category: String = "",
    val message: String = "",
    val reporterUid: String = "",
    val reporterEmail: String = "",
    val status: String = "open",
    val createdAtMs: Long = 0L
) {
    val isResolved: Boolean get() = status.equals("resolved", ignoreCase = true)
}

/**
 * Compact live user summary for the Admin Player Directory & Analytics dashboard.
 */
data class AdminUserSummary(
    val uid: String = "",
    val displayName: String = "Player",
    val username: String = "",
    val initials: String = "PL",
    val profilePhotoData: String? = null,
    val level: Int = 1,
    val xp: Int = 0,
    val coins: Int = 0,
    val crowns: Int = 0,
    val division: String = "Bronze I",
    val gamesPlayed: Int = 0,
    val accuracyPercent: Int = 0,
    val isAdmin: Boolean = false,
    val isOnline: Boolean = false,
    val clubName: String = "",
    val totalTrophies: Int = 0
)

/**
 * Public read-only live control state observed by ALL users.
 */
data class PublicAppControlState(
    val liveConfig: AdminLiveConfig = AdminLiveConfig(),
    val activePopups: List<AdminCustomPopup> = emptyList(),
    val broadcasts: List<AdminBroadcastNotification> = emptyList(),
    val isLoaded: Boolean = false
)

/**
 * Extended admin-only workbench data (only observed when `isAdmin == true`).
 */
data class AdminWorkbenchState(
    val allPopups: List<AdminCustomPopup> = emptyList(),
    val broadcasts: List<AdminBroadcastNotification> = emptyList(),
    val roadmapItems: List<AdminRoadmapItem> = emptyList(),
    val quizReports: List<AdminQuizReport> = emptyList(),
    val users: List<AdminUserSummary> = emptyList(),
    val lastError: String? = null
) {
    val openReportsCount: Int get() = quizReports.count { !it.isResolved }
    val onlineUsersCount: Int get() = users.count { it.isOnline }
    val activeStepHubPlayersCount: Int get() = users.count { it.crowns > 0 || it.totalTrophies > 0 }
    val totalGamesAcrossUsers: Int get() = users.sumOf { it.gamesPlayed }
}

object AdminControlRules {
    const val BROADCAST_MAX_AGE_MS = 48L * 60L * 60L * 1000L

    /** Picks the newest active popup that the user has not dismissed yet. */
    fun nextUnseenPopup(
        activePopups: List<AdminCustomPopup>,
        dismissedPopupIds: Set<String>
    ): AdminCustomPopup? = activePopups
        .filter { it.active && it.id.isNotBlank() && it.title.isNotBlank() && it.id !in dismissedPopupIds }
        .maxByOrNull { it.createdAtMs }

    /** Filters broadcasts eligible for local push delivery (fresh within 48h and not yet delivered). */
    fun pendingBroadcasts(
        broadcasts: List<AdminBroadcastNotification>,
        notifiedIds: Set<String>,
        nowMs: Long
    ): List<AdminBroadcastNotification> = broadcasts
        .filter { item ->
            val age = nowMs - item.createdAtMs
            item.id.isNotBlank() &&
                item.title.isNotBlank() &&
                item.id !in notifiedIds &&
                age in 0L..BROADCAST_MAX_AGE_MS
        }
        .sortedBy { it.createdAtMs }

    val DEFAULT_ROADMAP_ITEMS: List<AdminRoadmapItem> = listOf(
        AdminRoadmapItem(
            id = "seed_step_dor_gala",
            title = "Annual January 1st Step d'Or Gala",
            description = "Server-verified Jan 1 global winner popup, standing ovation applause wall, and Hall of Fame.",
            versionTag = "v1.0",
            etaLabel = "Jan 1",
            status = RoadmapStatus.TESTING,
            createdAtMs = 1_735_600_000_000L
        ),
        AdminRoadmapItem(
            id = "seed_tiki_taka_ai",
            title = "Tiki-Taka vs AI Smart Difficulty",
            description = "Adaptive AI opponent with Sudden Death tiebreakers for Road to the Final Semi-Finals.",
            versionTag = "v1.1",
            etaLabel = "Q1",
            status = RoadmapStatus.PLANNED,
            createdAtMs = 1_735_500_000_000L
        ),
        AdminRoadmapItem(
            id = "seed_play_store_release",
            title = "Google Play Store Production Launch",
            description = "Final copyright audit, StepHub VIP subscription billing integration, and Play Console rollout.",
            versionTag = "v1.2",
            etaLabel = "Q1",
            status = RoadmapStatus.IN_PROGRESS,
            createdAtMs = 1_735_400_000_000L
        ),
        AdminRoadmapItem(
            id = "seed_tournament_brackets",
            title = "Live 8-Player Friend Knockout Brackets",
            description = "Invite up to 7 friends into a live private mini-tournament with automated bracket progression.",
            versionTag = "v1.3",
            etaLabel = "Q2",
            status = RoadmapStatus.PLANNED,
            createdAtMs = 1_735_300_000_000L
        )
    )
}
