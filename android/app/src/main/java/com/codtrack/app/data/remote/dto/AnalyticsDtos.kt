package com.codtrack.app.data.remote.dto

import com.google.gson.annotations.SerializedName

data class AnalyticsOverviewDto(
    val solved: Int,
    val attempted: Int,
    val streak: Int,
    @SerializedName("total_problems") val totalProblems: Int,
    @SerializedName("revision_due") val revisionDue: Int
)

data class TopicStatDto(
    val topic: String,
    val solved: Int,
    val total: Int
)

data class DifficultyStatDto(
    val solved: Int,
    val total: Int
)

data class DifficultyStatsDto(
    val easy: DifficultyStatDto,
    val medium: DifficultyStatDto,
    val hard: DifficultyStatDto
)

data class DailyActivityDto(
    val date: String,
    val count: Int
)

data class WeeklyActivityDto(
    val activities: List<DailyActivityDto>
)
