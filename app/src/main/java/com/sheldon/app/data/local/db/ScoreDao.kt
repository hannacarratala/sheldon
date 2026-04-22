package com.sheldon.app.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ScoreDao {

    @Insert
    suspend fun insert(score: ScoreEntity)

    @Query("""
        SELECT * FROM scores
        WHERE difficulty = :difficulty
        ORDER BY points DESC
        LIMIT 10
    """)
    suspend fun getTopByDifficulty(difficulty: String): List<ScoreEntity>
}
