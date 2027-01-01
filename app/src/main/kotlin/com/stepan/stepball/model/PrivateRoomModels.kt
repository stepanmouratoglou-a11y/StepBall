package com.stepan.stepball.model

/**
 * Lightweight live header observed by MainActivity so all connected players automatically
 * transition from the private room lobby into the selected game screen when the host launches it.
 */
data class OnlineRoomHeader(
    val roomCode: String = "",
    val modeId: String = "",
    val status: String = "",
    val hostUid: String = "",
    val hostLastActiveAtMs: Long = 0L
)

/**
 * State of a generic private room lobby before the host picks and launches a specific online game.
 */
data class PrivateRoomLobby(
    val roomCode: String = "",
    val status: String = "selecting_game",
    val selectedModeId: String = "",
    val maxPlayers: Int = 8,
    val hostUid: String = "",
    val participants: List<RoomParticipant> = emptyList()
) {
    fun isHost(uid: String): Boolean = hostUid.isNotBlank() && hostUid == uid
    val isFull: Boolean get() = participants.size >= maxPlayers
}
