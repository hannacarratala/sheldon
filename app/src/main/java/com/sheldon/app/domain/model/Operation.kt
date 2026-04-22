package com.sheldon.app.domain.model

data class Operation(
    val id: Int,
    val expression: String,
    val correctAnswer: Int,
    val wrongAnswers: List<Int>,
    val levels: List<Int>,
    val isTrap: Boolean = false
)
