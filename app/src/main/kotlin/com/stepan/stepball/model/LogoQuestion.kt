package com.stepan.stepball.model

import androidx.annotation.DrawableRes

data class LogoQuestion(
    val id: String,
    @DrawableRes val logoRes: Int,
    val correctClub: String,
    val options: List<String>,
    val league: String = ""
)