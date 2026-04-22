package com.sheldon.app.domain.game

import com.sheldon.app.domain.model.AnswerOption
import com.sheldon.app.domain.model.Operation
import kotlin.random.Random

object QuestionSelector {

    private const val TRAP_PROBABILITY = 0.25f

    fun buildOptions(operation: Operation): List<AnswerOption> {
        return if (operation.isTrap) {
            // All 4 options are wrong — player must NOT tap
            operation.wrongAnswers.shuffled().take(4).map { AnswerOption(it, false) }
        } else {
            val wrong = operation.wrongAnswers.shuffled().take(3)
            (wrong.map { AnswerOption(it, false) } +
                    AnswerOption(operation.correctAnswer, true))
                .shuffled()
        }
    }

    /**
     * Builds the full game sequence: shuffles all available operations
     * and inserts trap questions at random positions.
     * A trap reuses an existing operation but marks it with isTrap=true
     * and its 4 wrong answers are shown — timing out earns the point.
     */
    fun buildSequence(operations: List<Operation>): List<Operation> {
        val shuffled = operations.shuffled().toMutableList()
        val result   = mutableListOf<Operation>()

        for (op in shuffled) {
            result.add(op)
            if (Random.nextFloat() < TRAP_PROBABILITY) {
                val trapBase = operations.random()
                result.add(trapBase.copy(isTrap = true))
            }
        }
        return result
    }
}
