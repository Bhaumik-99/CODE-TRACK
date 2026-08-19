package com.codtrack.app.ui.screens.revision

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codtrack.app.data.remote.dto.RevisionItemDto
import com.codtrack.app.data.repository.RevisionRepository
import com.codtrack.app.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RevisionUiState(
    val isLoading: Boolean = false,
    val totalCount: Int = 0,
    val completedCount: Int = 0,
    val revisions: List<RevisionItemDto> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class RevisionViewModel(
    private val revisionRepository: RevisionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RevisionUiState())
    val uiState: StateFlow<RevisionUiState> = _uiState.asStateFlow()

    init {
        loadRevisions()
    }

    fun loadRevisions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            when (val result = revisionRepository.getTodayRevisions()) {
                is Resource.Success -> {
                    _uiState.value = RevisionUiState(
                        isLoading = false,
                        totalCount = result.data.total,
                        completedCount = result.data.completed,
                        revisions = result.data.revisions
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

    fun completeRevision(revisionId: Int) {
        viewModelScope.launch {
            when (val result = revisionRepository.completeRevision(revisionId)) {
                is Resource.Success -> {
                    _uiState.value = _uiState.value.copy(
                        completedCount = _uiState.value.completedCount + 1,
                        revisions = _uiState.value.revisions.filter { it.id != revisionId },
                        successMessage = "Revision completed! Keep it up! 🎉"
                    )
                }
                is Resource.Error -> {
                    _uiState.value = _uiState.value.copy(errorMessage = result.message)
                }
                is Resource.Loading -> {}
            }
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
