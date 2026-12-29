package com.stepan.stepball.model

enum class CriterionType {
    CLUB,
    NATION,
    TROPHY
}

data class GridCriterion(
    val type: CriterionType,
    val value: String,
    val label: String
)

data class GridPlayer(
    val name: String,
    val normalizedName: String,
    val nationalities: Set<String>,
    val clubs: Set<String>,
    val trophies: Set<String> = emptySet()
) {
    val surname: String
        get() {
            val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            return if (parts.size >= 2) parts.last() else name
        }
}

data class TikiTakaCell(
    val mark: String = "",        // "", "X", or "O"
    val playerName: String = "",  // Full player name (prevents duplicates)
    val displayName: String = ""  // Short surname shown on grid tile
)

data class TikiTakaRoom(
    val roomCode: String,
    val modeId: String = "tiki_taka",
    val status: String = "waiting", // "waiting" | "playing" | "finished"
    val isPublic: Boolean = false,
    val hostUid: String = "",
    val hostName: String = "",
    val hostInitials: String = "",
    val guestUid: String = "",
    val guestName: String = "",
    val guestInitials: String = "",
    val rowHeaders: List<GridCriterion> = emptyList(),
    val colHeaders: List<GridCriterion> = emptyList(),
    val cells: List<TikiTakaCell> = List(9) { TikiTakaCell() },
    val currentTurn: String = "X", // "X" or "O"
    val turnStartedAt: Long = 0L,
    val winner: String = "",       // "", "X", "O", or "DRAW"
    val winReason: String = "",
    val lastEvent: String = ""
) {
    fun markFor(uid: String): String = when (uid) {
        hostUid -> "X"
        guestUid -> "O"
        else -> ""
    }

    val isFull: Boolean
        get() = hostUid.isNotBlank() && guestUid.isNotBlank()
}

data class GameInvite(
    val id: String,
    val fromUid: String,
    val fromName: String,
    val toUid: String,
    val roomCode: String,
    val modeId: String,
    val modeTitle: String,
    val status: String = "pending",
    val createdAtMs: Long = 0L,
    val expiresAtMs: Long = if (createdAtMs > 0L) createdAtMs + INVITE_TTL_MS else 0L
) {
    fun effectiveExpiresAtMs(): Long = when {
        expiresAtMs > 0L -> expiresAtMs
        createdAtMs > 0L -> createdAtMs + INVITE_TTL_MS
        else -> 0L
    }

    fun remainingMillis(nowMs: Long = System.currentTimeMillis()): Long {
        val exp = effectiveExpiresAtMs()
        if (exp <= 0L) return INVITE_TTL_MS
        return (exp - nowMs).coerceAtLeast(0L)
    }

    fun isExpired(nowMs: Long = System.currentTimeMillis()): Boolean {
        val exp = effectiveExpiresAtMs()
        return exp > 0L && nowMs >= exp
    }

    fun remainingLabel(nowMs: Long = System.currentTimeMillis()): String {
        val totalSec = ((remainingMillis(nowMs) + 999L) / 1000L).toInt().coerceAtLeast(0)
        val mins = totalSec / 60
        val secs = totalSec % 60
        return "%d:%02d left".format(mins, secs)
    }

    companion object {
        const val INVITE_TTL_MS: Long = 3L * 60L * 1000L // 3 minutes
    }
}
