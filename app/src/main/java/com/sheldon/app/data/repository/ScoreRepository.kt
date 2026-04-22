package com.sheldon.app.data.repository

import com.sheldon.app.data.local.db.ScoreDao
import com.sheldon.app.data.local.db.ScoreEntity
import com.sheldon.app.domain.model.Difficulty
import com.sheldon.app.domain.model.Score
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScoreRepository @Inject constructor(
    private val dao: ScoreDao
) {
    suspend fun saveScore(score: Score) {
        dao.insert(
            ScoreEntity(
                playerName    = score.playerName,
                points        = score.points,
                difficulty    = score.difficulty.jsonKey,
                timestamp     = score.timestamp,
                avgReactionMs = score.avgReactionMs
            )
        )
    }

    suspend fun getTopScores(difficulty: Difficulty): List<Score> =
        dao.getTopByDifficulty(difficulty.jsonKey).map {
            Score(
                id            = it.id,
                playerName    = it.playerName,
                points        = it.points,
                difficulty    = difficulty,
                timestamp     = it.timestamp,
                avgReactionMs = it.avgReactionMs
            )
        }
}
