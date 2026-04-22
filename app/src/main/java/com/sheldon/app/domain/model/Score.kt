package com.sheldon.app.domain.model

data class Score(
    val id: Int = 0,
    val playerName: String,
    val points: Int,
    val difficulty: Difficulty,
    val timestamp: Long = System.currentTimeMillis(),
    val avgReactionMs: Long = 0
)
