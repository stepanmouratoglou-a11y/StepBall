package com.stepan.stepball.model

data class FriendEntry(
    val id: String,
    val displayName: String,
    val username: String,
    val initials: String,
    val seasonScore: Int,
    val isCurrentUser: Boolean = false,
    val accentIndex: Int = 0
)

data class FriendRequest(
    val id: String,
    val displayName: String,
    val username: String,
    val initials: String,
    val seasonScore: Int,
    val accentIndex: Int = 0
)
