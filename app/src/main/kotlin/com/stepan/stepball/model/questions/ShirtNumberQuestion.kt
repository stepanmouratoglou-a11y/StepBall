package com.stepan.stepball.model

enum class JerseyPattern {
    SOLID,
    VERTICAL_STRIPES,
    HORIZONTAL_HOOPS,
    CENTER_STRIPE,
    DIAGONAL_SASH,
    RAGLAN_SLEEVES,
    HALVED
}

data class JerseyStyle(
    val primaryColor: Long,
    val secondaryColor: Long,
    val trimColor: Long,
    val textColor: Long = 0xFFFFFFFF,
    val pattern: JerseyPattern = JerseyPattern.SOLID
)

data class ShirtNumberQuestion(
    val id: String,
    val playerShortName: String,
    val jerseyNameplate: String,
    val club: String,
    val season: String,
    val correctNumber: Int,
    val options: List<Int>,
    val jerseyStyle: JerseyStyle
)
