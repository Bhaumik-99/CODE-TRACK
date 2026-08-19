package com.codtrack.app.ui.screens.problems

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codtrack.app.data.remote.dto.ProblemDetailDto
import com.codtrack.app.data.repository.ProblemRepository
import com.codtrack.app.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProblemDetailUiState(
    val isLoading: Boolean = false,
    val problem: ProblemDetailDto? = null,
    val isSolved: Boolean = false,
    val isBookmarked: Boolean = false,
    val notes: String = "",
    val isSavingNotes: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ProblemDetailViewModel(
    private val problemId: Int,
    private val problemRepository: ProblemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProblemDetailUiState())
    val uiState: StateFlow<ProblemDetailUiState> = _uiState.asStateFlow()

    init {
        loadProblemDetail()
    }

    fun loadProblemDetail() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = problemRepository.getProblemDetail(problemId)) {
                is Resource.Success -> {
                    val detail = result.data
                    _uiState.value = ProblemDetailUiState(
                        isLoading = false,
                        problem = detail,
                        isSolved = detail.userStatus?.solved ?: false,
                        isBookmarked = detail.userStatus?.bookmarked ?: false,
                        notes = detail.userStatus?.notes ?: ""
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun toggleSolve() {
        val currentSolved = _uiState.value.isSolved
        viewModelScope.launch {
            if (currentSolved) {
                when (val result = problemRepository.unsolveProblem(problemId)) {
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isSolved = false,
                            successMessage = "Marked as unsolved"
                        )
                        loadProblemDetail()
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(errorMessage = result.message)
                    }
                    is Resource.Loading -> {}
                }
            } else {
                when (val result = problemRepository.solveProblem(problemId)) {
                    is Resource.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isSolved = true,
                            successMessage = "Solved! Spaced revision scheduled (Day 1, 3, 7, 14)"
                        )
                        loadProblemDetail()
                    }
                    is Resource.Error -> {
                        _uiState.value = _uiState.value.copy(errorMessage = result.message)
                    }
                    is Resource.Loading -> {}
                }
            }
        }
    }

    fun toggleBookmark() {
        viewModelScope.launch {
            when (val result = problemRepository.toggleBookmark(problemId)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(isBookmarked = result.data)
                }
                is Resource.Error -> {}
                is Resource.Loading -> {}
            }
        }
    }

    fun onNotesChanged(newNotes: String) {
        _uiState.value = _uiState.value.copy(notes = newNotes)
    }

    fun saveNotes() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSavingNotes = true)
            when (val result = problemRepository.updateNotes(problemId, _uiState.value.notes)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isSavingNotes = false,
                        successMessage = "Notes saved!"
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(
                        isSavingNotes = false,
                        errorMessage = result.message
                    )
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
