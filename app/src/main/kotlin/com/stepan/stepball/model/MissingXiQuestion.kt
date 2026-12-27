package com.stepan.stepball.model

data class LineupPlayer(
    val shortName: String,
    val number: Int,
    val isMissing: Boolean = false
)

data class MissingXiQuestion(
    val id: String,
    val competitionBadge: String,
    val matchTitle: String,
    val subtitle: String,
    val rows: List<List<LineupPlayer>>,
    val missingPlayerName: String,
    val missingPlayerNumber: Int,
    val options: List<String>,
    val outfieldKit: JerseyStyle,
    val goalkeeperKit: JerseyStyle
)
