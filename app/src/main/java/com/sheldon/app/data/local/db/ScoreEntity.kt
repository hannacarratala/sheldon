package com.sheldon.app.data.local.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scores")
data class ScoreEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerName: String,
    val points: Int,
    val difficulty: String,
    val timestamp: Long,
    val avgReactionMs: Long = 0
)
