package com.playandlearn.kids.models

data class QuizQuestion(
    val question: String = "",
    val options: List<String> = emptyList(),
    val correctAnswerIndex: Int = 0,
    val category: String = "",
    val emoji: String = ""
)
