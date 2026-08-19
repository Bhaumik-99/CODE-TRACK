package com.codtrack.app.ui.screens.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codtrack.app.data.remote.dto.AnalyticsOverviewDto
import com.codtrack.app.data.remote.dto.DifficultyStatsDto
import com.codtrack.app.data.remote.dto.TopicStatDto
import com.codtrack.app.data.remote.dto.WeeklyActivityDto
import com.codtrack.app.data.repository.AnalyticsRepository
import com.codtrack.app.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AnalyticsUiState(
    val isLoading: Boolean = false,
    val overview: AnalyticsOverviewDto? = null,
    val topicStats: List<TopicStatDto> = emptyList(),
    val difficultyStats: DifficultyStatsDto? = null,
    val weeklyActivity: WeeklyActivityDto? = null,
    val errorMessage: String? = null
)

class AnalyticsViewModel(
    private val analyticsRepository: AnalyticsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState())
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        loadAnalytics()
    }

    fun loadAnalytics() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)

            val overviewRes = analyticsRepository.getOverview()
            val topicRes = analyticsRepository.getByTopic()
            val diffRes = analyticsRepository.getByDifficulty()
            val weeklyRes = analyticsRepository.getWeeklyActivity()

            val overview = if (overviewRes is Resource.Success) overviewRes.data else null
            val topics = if (topicRes is Resource.Success) topicRes.data else emptyList()
            val diffs = if (diffRes is Resource.Success) diffRes.data else null
            val weekly = if (weeklyRes is Resource.Success) weeklyRes.data else null

            _uiState.value = AnalyticsUiState(
                isLoading = false,
                overview = overview,
                topicStats = topics,
                difficultyStats = diffs,
                weeklyActivity = weekly,
                errorMessage = if (overviewRes is Resource.Error) overviewRes.message else null
            )
        }
    }
}
