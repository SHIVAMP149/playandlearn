package com.playandlearn.kids.models

data class UserProgress(
    val alphabetsCompleted: Boolean = false,
    val numbersCompleted: Boolean = false,
    val animalsCompleted: Boolean = false,
    val colorsCompleted: Boolean = false
)
