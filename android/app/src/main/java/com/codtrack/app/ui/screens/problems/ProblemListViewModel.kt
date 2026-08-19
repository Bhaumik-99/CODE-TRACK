package com.codtrack.app.ui.screens.problems

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codtrack.app.data.remote.dto.ProblemListItemDto
import com.codtrack.app.data.repository.ProblemRepository
import com.codtrack.app.util.Resource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ProblemListUiState(
    val isLoading: Boolean = false,
    val problems: List<ProblemListItemDto> = emptyList(),
    val selectedTopic: String? = null,
    val selectedDifficulty: String? = null,
    val searchQuery: String = "",
    val showBookmarkedOnly: Boolean = false,
    val errorMessage: String? = null
)

class ProblemListViewModel(
    private val problemRepository: ProblemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProblemListUiState())
    val uiState: StateFlow<ProblemListUiState> = _uiState.asStateFlow()

    val topics = listOf(
        "All",
        "Arrays",
        "Strings",
        "Binary Search",
        "Linked List",
        "Stack & Queue",
        "Trees",
        "Graphs",
        "Dynamic Programming"
    )

    val difficulties = listOf("All", "Easy", "Medium", "Hard")

    private var searchJob: Job? = null

    init {
        loadProblems()
        observeLocalCache()
    }

    private fun observeLocalCache() {
        viewModelScope.launch {
            problemRepository.cachedProblemsFlow.collect { cached ->
                if (_uiState.value.problems.isEmpty() && cached.isNotEmpty()) {
                    _uiState.value = _uiState.value.copy(problems = cached)
                }
            }
        }
    }

    fun loadProblems() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            val topic = if (_uiState.value.selectedTopic == "All") null else _uiState.value.selectedTopic
            val difficulty = if (_uiState.value.selectedDifficulty == "All") null else _uiState.value.selectedDifficulty
            val search = if (_uiState.value.searchQuery.isBlank()) null else _uiState.value.searchQuery
            val bookmarked = if (_uiState.value.showBookmarkedOnly) true else null

            when (val result = problemRepository.getProblems(topic, difficulty, search, bookmarked)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        problems = result.data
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

    fun selectTopic(topic: String) {
        val newTopic = if (topic == "All" || _uiState.value.selectedTopic == topic) null else topic
        _uiState.value = _uiState.value.copy(selectedTopic = newTopic)
        loadProblems()
    }

    fun selectDifficulty(difficulty: String) {
        val newDiff = if (difficulty == "All" || _uiState.value.selectedDifficulty == difficulty) null else difficulty
        _uiState.value = _uiState.value.copy(selectedDifficulty = newDiff)
        loadProblems()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350) // Debounce search
            loadProblems()
        }
    }

    fun toggleBookmarkedFilter() {
        _uiState.value = _uiState.value.copy(showBookmarkedOnly = !_uiState.value.showBookmarkedOnly)
        loadProblems()
    }

    fun toggleBookmark(problemId: Int) {
        viewModelScope.launch {
            when (val result = problemRepository.toggleBookmark(problemId)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        problems = _uiState.value.problems.map {
                            if (it.id == problemId) it.copy(bookmarked = result.data) else it
                        }
                    )
                }
                is Resource.Error -> {}
                is Resource.Loading -> {}
            }
        }
    }
}
