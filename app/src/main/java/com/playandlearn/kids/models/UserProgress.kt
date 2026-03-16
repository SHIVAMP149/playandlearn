package com.playandlearn.kids.models

data class UserProgress(
    val alphabetsCompleted: Boolean = false,
    val numbersCompleted: Boolean = false,
    val animalsCompleted: Boolean = false,
    val colorsCompleted: Boolean = false,
    val shapesCompleted: Boolean = false,
    val mathCompleted: Boolean = false,
    val totalStars: Int = 0,
    val dailyChallengeCompleted: Boolean = false,
    val lastDailyChallengeDate: String = ""
)
