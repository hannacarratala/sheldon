package com.sheldon.app.ui.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sheldon.app.data.repository.ScoreRepository
import com.sheldon.app.domain.model.Difficulty
import com.sheldon.app.domain.model.Score
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ResultUiState(
    val topScores: Map<Difficulty, List<Score>> = emptyMap(),
    val isLoading: Boolean = true
)

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val scoreRepo: ScoreRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ResultUiState())
    val uiState: StateFlow<ResultUiState> = _uiState.asStateFlow()

    fun loadScores() {
        viewModelScope.launch {
            val map = Difficulty.entries.associateWith { diff ->
                scoreRepo.getTopScores(diff)
            }
            _uiState.update { it.copy(topScores = map, isLoading = false) }
        }
    }
}
