package com.stepan.stepball.model

data class TransferQuestion(
    val id: String,
    val playerName: String,
    val playerInitials: String,
    val position: String,
    val windowLabel: String,
    val year: String,
    val fromClub: String,
    val fromClubCode: String,
    val toClub: String,
    val toClubCode: String,
    val confirmedFeeLabel: String,
    val correctRange: String,
    val options: List<String>
)
