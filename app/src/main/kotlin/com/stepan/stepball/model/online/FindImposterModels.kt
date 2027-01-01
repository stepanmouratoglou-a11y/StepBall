package com.stepan.stepball.model

enum class ImposterPoolCategory(val label: String) {
    ALL("All (400)"),
    TOP_5_LEAGUES("Top 5 Leagues"),
    UCL_LEGENDS("UCL Legends"),
    WORLD_CUP("World Cup")
}

data class PoolFootballer(
    val name: String,
    val clubOrEra: String,
    val position: String,
    val nationality: String,
    val league: String,
    val isActive: Boolean,
    val categories: Set<ImposterPoolCategory>
) {
    val subtleHint: String
        get() = "$nationality $position • $league"

    val cardSubtitle: String
        get() = "$clubOrEra • $position • $nationality"
}

data class RoomParticipant(
    val uid: String,
    val displayName: String,
    val initials: String
)

data class FindImposterRoom(
    val roomCode: String,
    val modeId: String = "find_imposter",
    val status: String = "lobby", // "lobby" | "playing" | "results"
    val isPublic: Boolean = false,
    val maxPlayers: Int = 8,
    val hostUid: String = "",
    val participants: List<RoomParticipant> = emptyList(),
    // Configurable settings
    val imposterCount: Int = 1,
    val imposterKnowsRole: Boolean = true,
    val imposterHintEnabled: Boolean = true,
    val discussionTimerSeconds: Int? = 90, // null = unlimited (players end whenever they want)
    val poolCategory: ImposterPoolCategory = ImposterPoolCategory.TOP_5_LEAGUES,
    // Round state
    val roundNumber: Int = 1,
    val roundStartedAt: Long = 0L,
    val crewPlayerName: String = "",
    val crewPlayerSubtitle: String = "",
    val imposterPlayerName: String = "",
    val imposterPlayerSubtitle: String = "",
    val imposterHintText: String = "",
    val imposterUids: List<String> = emptyList(),
    val votes: Map<String, String> = emptyMap() // voterUid -> votedTargetUid
) {
    val isFull: Boolean
        get() = participants.size >= maxPlayers
}
