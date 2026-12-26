package com.stepan.stepball.model

data class CareerStop(
    val club: String,
    val country: String,
    val years: String
)

data class CareerPathQuestion(
    val id: String,
    val stops: List<CareerStop>,
    val correctPlayer: String,
    val options: List<String> // 4 choices including correctPlayer
)