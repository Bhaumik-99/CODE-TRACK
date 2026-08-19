package com.codtrack.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codtrack.app.data.remote.dto.AnalyticsOverviewDto
import com.codtrack.app.data.remote.dto.RevisionItemDto
import com.codtrack.app.data.repository.AnalyticsRepository
import com.codtrack.app.data.repository.AuthRepository
import com.codtrack.app.data.repository.RevisionRepository
import com.codtrack.app.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = false,
    val userName: String = "Learner",
    val overview: AnalyticsOverviewDto? = null,
    val todayRevisions: List<RevisionItemDto> = emptyList(),
    val errorMessage: String? = null
)

class DashboardViewModel(
    private val authRepository: AuthRepository,
    private val analyticsRepository: AnalyticsRepository,
    private val revisionRepository: RevisionRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        observeUser()
        loadDashboardData()
    }

    private fun observeUser() {
        viewModelScope.launch {
            authRepository.userNameFlow.collect { name ->
                if (!name.isNullOrBlank()) {
                    _uiState.value = _uiState.value.copy(userName = name)
                }
            }
        }
    }

    fun loadDashboardData() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            // Fetch Overview
            val overviewResult = analyticsRepository.getOverview()
            val overview = if (overviewResult is Resource.Success) overviewResult.data else null

            // Fetch Revisions
            val revisionResult = revisionRepository.getTodayRevisions()
            val revisions = if (revisionResult is Resource.Success) revisionResult.data.revisions else emptyList()

            // Fetch user profile if needed
            val profileResult = authRepository.getMe()
            val name = if (profileResult is Resource.Success) profileResult.data.name else _uiState.value.userName

            _uiState.value = DashboardUiState(
                isLoading = false,
                userName = name,
                overview = overview,
                todayRevisions = revisions,
                errorMessage = if (overviewResult is Resource.Error) overviewResult.message else null
            )
        }
    }

    fun completeRevision(revisionId: Int) {
        viewModelScope.launch {
            when (revisionRepository.completeRevision(revisionId)) {
                is Resource.Success -> {
                    // Remove from list locally
                    _uiState.value = _uiState.value.copy(
                        todayRevisions = _uiState.value.todayRevisions.filter { it.id != revisionId }
                    )
                    // Refresh overview for streak/stats update
                    val overviewRes = analyticsRepository.getOverview()
                    if (overviewRes is Resource.Success) {
                        _uiState.value = _uiState.value.copy(overview = overviewRes.data)
                    }
                }
                is Resource.Error -> {}
                is Resource.Loading -> {}
            }
        }
    }
}
