package com.codtrack.app.data.repository

import com.codtrack.app.data.remote.ApiService
import com.codtrack.app.data.remote.dto.AnalyticsOverviewDto
import com.codtrack.app.data.remote.dto.DifficultyStatsDto
import com.codtrack.app.data.remote.dto.TopicStatDto
import com.codtrack.app.data.remote.dto.WeeklyActivityDto
import com.codtrack.app.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AnalyticsRepository(
    private val apiService: ApiService
) {
    suspend fun getOverview(): Resource<AnalyticsOverviewDto> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getAnalyticsOverview()
                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to fetch analytics")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }

    suspend fun getByTopic(): Resource<List<TopicStatDto>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getAnalyticsByTopic()
                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to fetch topic stats")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }

    suspend fun getByDifficulty(): Resource<DifficultyStatsDto> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getAnalyticsByDifficulty()
                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to fetch difficulty stats")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }

    suspend fun getWeeklyActivity(): Resource<WeeklyActivityDto> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getWeeklyActivity()
                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to fetch weekly activity")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }
}
