package com.stepan.stepball.model

import androidx.annotation.DrawableRes

data class GameMode(
    val title: String,
    val description: String,
    val difficultyLevel: String,
    @DrawableRes val iconRes: Int
)