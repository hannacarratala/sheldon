package com.sheldon.app.data.repository

import com.sheldon.app.data.local.assets.OperationsLoader
import com.sheldon.app.domain.model.Difficulty
import com.sheldon.app.domain.model.Operation
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OperationRepository @Inject constructor(
    private val loader: OperationsLoader
) {
    fun getByDifficulty(difficulty: Difficulty): List<Operation> =
        loader.load().filter { difficulty.levelIndex in it.levels }

    fun getAll(): List<Operation> = loader.load()
}
