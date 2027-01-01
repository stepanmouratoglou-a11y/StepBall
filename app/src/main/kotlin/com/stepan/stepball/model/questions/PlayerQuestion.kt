package com.stepan.stepball.model

data class PlayerQuestion(
    val id: String,
    val nationality: String,
    val position: String,
    val league: String,
    val trophies: String,
    val age: String,
    val correctPlayer: String,
    val options: List<String>
)