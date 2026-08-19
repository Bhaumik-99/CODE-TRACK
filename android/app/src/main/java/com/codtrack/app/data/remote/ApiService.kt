package com.codtrack.app.data.remote

import com.codtrack.app.data.remote.dto.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ─── Auth ─────────────────────────────────────────

    @POST("api/auth/signup")
    suspend fun signUp(@Body request: SignUpRequest): Response<TokenResponseDto>

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<TokenResponseDto>

    @GET("api/auth/me")
    suspend fun getMe(): Response<UserDto>

    // ─── Problems ─────────────────────────────────────

    @GET("api/problems")
    suspend fun getProblems(
        @Query("topic") topic: String? = null,
        @Query("difficulty") difficulty: String? = null,
        @Query("search") search: String? = null,
        @Query("bookmarked") bookmarked: Boolean? = null
    ): Response<List<ProblemListItemDto>>

    @GET("api/problems/{id}")
    suspend fun getProblemDetail(
        @Path("id") id: Int
    ): Response<ProblemDetailDto>

    @POST("api/problems/{id}/solve")
    suspend fun solveProblem(
        @Path("id") id: Int
    ): Response<MessageResponse>

    @POST("api/problems/{id}/unsolve")
    suspend fun unsolveProblem(
        @Path("id") id: Int
    ): Response<MessageResponse>

    @POST("api/problems/{id}/bookmark")
    suspend fun toggleBookmark(
        @Path("id") id: Int
    ): Response<BookmarkResponse>

    @PUT("api/problems/{id}/notes")
    suspend fun updateNotes(
        @Path("id") id: Int,
        @Body request: NotesUpdateRequest
    ): Response<MessageResponse>

    // ─── Revisions ────────────────────────────────────

    @GET("api/revisions/today")
    suspend fun getTodayRevisions(): Response<RevisionTodayDto>

    @POST("api/revisions/{id}/complete")
    suspend fun completeRevision(
        @Path("id") id: Int
    ): Response<MessageResponse>

    // ─── Analytics ────────────────────────────────────

    @GET("api/analytics/overview")
    suspend fun getAnalyticsOverview(): Response<AnalyticsOverviewDto>

    @GET("api/analytics/by-topic")
    suspend fun getAnalyticsByTopic(): Response<List<TopicStatDto>>

    @GET("api/analytics/by-difficulty")
    suspend fun getAnalyticsByDifficulty(): Response<DifficultyStatsDto>

    @GET("api/analytics/weekly")
    suspend fun getWeeklyActivity(): Response<WeeklyActivityDto>
}
