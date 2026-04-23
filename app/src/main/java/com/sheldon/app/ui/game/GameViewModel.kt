package com.sheldon.app.ui.game

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sheldon.app.data.repository.OperationRepository
import com.sheldon.app.data.repository.ScoreRepository
import com.sheldon.app.domain.game.QuestionSelector
import com.sheldon.app.domain.model.*
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GameUiState(
    val playerName: String                = "",
    val difficulty: Difficulty            = Difficulty.EASY,
    val isTrainingMode: Boolean           = false,
    val currentOperation: Operation?      = null,
    val isTrap: Boolean                   = false,
    val answerOptions: List<AnswerOption> = emptyList(),
    val score: Int                        = 0,
    val questionIndex: Int                = 0,
    val timeRemaining: Int                = 10,
    val maxTime: Int                      = 10,
    val correctInCurrentLevel: Int        = 0,
    val lives: Int                        = 3,
    // Reaction times for non-trap questions only — used to compute the average shown at end.
    val reactionTimes: List<Long>         = emptyList(),
    val questionStartTime: Long           = 0L,
    val phase: GamePhase                  = GamePhase.Question
)

sealed interface GamePhase {
    data object Question : GamePhase
    data class  Feedback(
        val wasCorrect: Boolean,
        val correctAnswer: Int,
        val isTrap: Boolean = false
    ) : GamePhase
    data class  LevelUp(val newDifficulty: Difficulty) : GamePhase
    data object Finished : GamePhase
}

@HiltViewModel
class GameViewModel @Inject constructor(
    private val operationRepo: OperationRepository,
    private val scoreRepo: ScoreRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private var sequence: List<Operation> = emptyList()
    private var timerJob: Job? = null
    private var correctToLevelUp: Int = 5

    companion object {
        const val FEEDBACK_DELAY_MS   = 1200L
        const val LEVEL_UP_DISPLAY_MS = 1800L
        const val MAX_LIVES           = 3
    }

    fun startGame(playerName: String, difficulty: Difficulty, secondsPerQuestion: Int, correctToLevelUp: Int) {
        this.correctToLevelUp = correctToLevelUp
        val pool = operationRepo.getByDifficulty(effectiveDifficulty(difficulty))
        sequence = QuestionSelector.buildSequence(pool)

        _uiState.update {
            it.copy(
                playerName            = playerName,
                difficulty            = difficulty,
                isTrainingMode        = difficulty == Difficulty.TRAINING,
                score                 = 0,
                questionIndex         = 0,
                correctInCurrentLevel = 0,
                lives                 = MAX_LIVES,
                reactionTimes         = emptyList(),
                questionStartTime     = 0L,
                maxTime               = secondsPerQuestion
            )
        }
        loadQuestion(0)
    }

    fun onAnswerSelected(option: AnswerOption) {
        if (_uiState.value.phase != GamePhase.Question) return
        timerJob?.cancel()

        val isTrap     = _uiState.value.isTrap
        val wasCorrect = if (isTrap) false else option.isCorrect
        val reactionMs = System.currentTimeMillis() - _uiState.value.questionStartTime
        val currentOp  = _uiState.value.currentOperation ?: return

        applyAnswerResult(wasCorrect, currentOp.correctAnswer, isTrap, reactionMs)
    }

    fun stopGame() {
        timerJob?.cancel()
        _uiState.update { it.copy(phase = GamePhase.Finished) }
        persistScore()
    }

    private fun applyAnswerResult(
        wasCorrect: Boolean,
        correctAnswer: Int,
        isTrap: Boolean,
        reactionMs: Long
    ) {
        val newLives   = if (wasCorrect) _uiState.value.lives else _uiState.value.lives - 1
        val newCorrect = if (wasCorrect) _uiState.value.correctInCurrentLevel + 1
                         else _uiState.value.correctInCurrentLevel

        // Trap questions are excluded from the reaction-time average.
        val newReactionTimes = if (isTrap) _uiState.value.reactionTimes
                               else _uiState.value.reactionTimes + reactionMs

        _uiState.update {
            it.copy(
                score                 = if (wasCorrect) it.score + 1 else it.score,
                correctInCurrentLevel = newCorrect,
                lives                 = newLives,
                reactionTimes         = newReactionTimes,
                phase                 = GamePhase.Feedback(wasCorrect, correctAnswer, isTrap)
            )
        }

        when {
            newLives <= 0 -> viewModelScope.launch {
                delay(FEEDBACK_DELAY_MS)
                finishGame()
            }
            wasCorrect &&
            newCorrect >= correctToLevelUp &&
            nextLevel(_uiState.value.difficulty) != null -> {
                scheduleLevelUp(nextLevel(_uiState.value.difficulty)!!)
            }
            else -> scheduleNextQuestion()
        }
    }

    private fun loadQuestion(index: Int) {
        if (index >= sequence.size) {
            val pool = operationRepo.getByDifficulty(effectiveDifficulty(_uiState.value.difficulty))
            sequence = QuestionSelector.buildSequence(pool)
            _uiState.update { it.copy(questionIndex = 0) }
            loadQuestion(0)
            return
        }
        val operation = sequence[index]
        val setup     = QuestionSelector.buildQuestion(operation)

        _uiState.update {
            it.copy(
                currentOperation  = operation,
                isTrap            = setup.isTrap,
                answerOptions     = setup.options,
                questionIndex     = index,
                timeRemaining     = it.maxTime,
                questionStartTime = System.currentTimeMillis(),
                phase             = GamePhase.Question
            )
        }
        startTimer()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            val maxTime = _uiState.value.maxTime
            for (remaining in maxTime downTo 0) {
                _uiState.update { it.copy(timeRemaining = remaining) }
                if (remaining == 0) {
                    handleTimeout()
                    return@launch
                }
                delay(1000L)
            }
        }
    }

    private fun handleTimeout() {
        val isTrap    = _uiState.value.isTrap
        val currentOp = _uiState.value.currentOperation ?: return
        val reactionMs = _uiState.value.maxTime * 1000L

        if (isTrap) {
            // Trap expired without tap → player wins the point; no reaction time counted.
            applyAnswerResult(wasCorrect = true, correctAnswer = -1, isTrap = true, reactionMs = reactionMs)
        } else {
            applyAnswerResult(wasCorrect = false, correctAnswer = currentOp.correctAnswer, isTrap = false, reactionMs = reactionMs)
        }
    }

    private fun scheduleNextQuestion() {
        viewModelScope.launch {
            delay(FEEDBACK_DELAY_MS)
            loadQuestion(_uiState.value.questionIndex + 1)
        }
    }

    private fun scheduleLevelUp(next: Difficulty) {
        viewModelScope.launch {
            delay(FEEDBACK_DELAY_MS)
            _uiState.update { it.copy(phase = GamePhase.LevelUp(next)) }
            delay(LEVEL_UP_DISPLAY_MS)

            val pool = operationRepo.getByDifficulty(next)
            sequence = QuestionSelector.buildSequence(pool)
            _uiState.update {
                it.copy(
                    difficulty            = next,
                    correctInCurrentLevel = 0,
                    questionIndex         = 0
                )
            }
            loadQuestion(0)
        }
    }

    private fun finishGame() {
        _uiState.update { it.copy(phase = GamePhase.Finished) }
        persistScore()
    }

    private fun persistScore() {
        if (_uiState.value.isTrainingMode) return
        viewModelScope.launch {
            val state = _uiState.value
            val avgMs = if (state.reactionTimes.isEmpty()) 0L
                        else state.reactionTimes.sum() / state.reactionTimes.size
            scoreRepo.saveScore(
                Score(
                    playerName    = state.playerName,
                    points        = state.score,
                    difficulty    = state.difficulty,
                    avgReactionMs = avgMs
                )
            )
        }
    }

    private fun nextLevel(current: Difficulty): Difficulty? = when (current) {
        Difficulty.TRAINING -> Difficulty.MEDIUM
        Difficulty.EASY     -> Difficulty.MEDIUM
        Difficulty.MEDIUM   -> Difficulty.HARD
        Difficulty.HARD     -> null
    }

    private fun effectiveDifficulty(difficulty: Difficulty): Difficulty =
        if (difficulty == Difficulty.TRAINING) Difficulty.EASY else difficulty

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }
}
