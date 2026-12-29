package com.stepan.stepball.model

data class ScoreQuestion(
    val id: String,
    val competition: String,
    val stage: String,
    val year: String,
    val venue: String,
    val homeTeam: String,
    val homeCode: String,
    val awayTeam: String,
    val awayCode: String,
    val homeGoals: Int,
    val awayGoals: Int,
    val note: String,
    val clue: String,
    val options: List<String>,
    val homeAccentColor: Long = 0xFF950A1A,
    val awayAccentColor: Long = 0xFF1D4ED8
) {
    val correctScore: String
        get() = "$homeGoals – $awayGoals"
}
