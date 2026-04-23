package com.sheldon.app.domain.game

import com.sheldon.app.domain.model.AnswerOption
import com.sheldon.app.domain.model.Operation
import kotlin.random.Random

object QuestionSelector {

    private const val TRAP_PROBABILITY = 0.25f

    data class QuestionSetup(val options: List<AnswerOption>, val isTrap: Boolean)

    /**
     * Returns the pool shuffled once. Each operation appears exactly once —
     * no duplicates, no pre-injected trap copies.
     */
    fun buildSequence(operations: List<Operation>): List<Operation> = operations.shuffled()

    /**
     * Builds the 4 options for a question. With [TRAP_PROBABILITY] the correct
     * answer is withheld and all 4 options are wrong (the player must let time expire).
     * The returned [QuestionSetup.isTrap] flag drives game logic in the ViewModel.
     */
    fun buildQuestion(operation: Operation): QuestionSetup {
        val isTrap = Random.nextFloat() < TRAP_PROBABILITY
        val options = if (isTrap) {
            operation.wrongAnswers.shuffled().take(4).map { AnswerOption(it, false) }
        } else {
            val wrong = operation.wrongAnswers.shuffled().take(3)
            (wrong.map { AnswerOption(it, false) } + AnswerOption(operation.correctAnswer, true))
                .shuffled()
        }
        return QuestionSetup(options, isTrap)
    }
}
