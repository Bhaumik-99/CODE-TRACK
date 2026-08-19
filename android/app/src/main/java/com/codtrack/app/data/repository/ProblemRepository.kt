package com.codtrack.app.data.repository

import com.codtrack.app.data.local.dao.ProblemDao
import com.codtrack.app.data.local.entity.ProblemEntity
import com.codtrack.app.data.remote.ApiService
import com.codtrack.app.data.remote.dto.NotesUpdateRequest
import com.codtrack.app.data.remote.dto.ProblemDetailDto
import com.codtrack.app.data.remote.dto.ProblemListItemDto
import com.codtrack.app.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ProblemRepository(
    private val apiService: ApiService,
    private val problemDao: ProblemDao
) {
    // Flow of cached problems for instant UI rendering
    val cachedProblemsFlow: Flow<List<ProblemListItemDto>> = problemDao.getAllProblems().map { list ->
        list.map {
            ProblemListItemDto(
                id = it.id,
                title = it.title,
                difficulty = it.difficulty,
                topic = it.topic,
                solved = it.solved,
                bookmarked = it.bookmarked
            )
        }
    }

    suspend fun getProblems(
        topic: String? = null,
        difficulty: String? = null,
        search: String? = null,
        bookmarked: Boolean? = null
    ): Resource<List<ProblemListItemDto>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getProblems(topic, difficulty, search, bookmarked)
                if (response.isSuccessful && response.body() != null) {
                    val remoteList = response.body()!!
                    // Update local cache if fetching all or by topic
                    if (difficulty == null && search == null && bookmarked == null) {
                        val entities = remoteList.map {
                            ProblemEntity(
                                id = it.id,
                                title = it.title,
                                difficulty = it.difficulty,
                                topic = it.topic,
                                solved = it.solved,
                                bookmarked = it.bookmarked
                            )
                        }
                        problemDao.insertAll(entities)
                    }
                    Resource.Success(remoteList)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to fetch problems")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error fetching problems", e)
            }
        }
    }

    suspend fun getProblemDetail(id: Int): Resource<ProblemDetailDto> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getProblemDetail(id)
                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Problem not found")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }

    suspend fun solveProblem(id: Int): Resource<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.solveProblem(id)
                if (response.isSuccessful && response.body() != null) {
                    problemDao.updateSolvedStatus(id, true)
                    Resource.Success(response.body()!!.message)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to mark as solved")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }

    suspend fun unsolveProblem(id: Int): Resource<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.unsolveProblem(id)
                if (response.isSuccessful && response.body() != null) {
                    problemDao.updateSolvedStatus(id, false)
                    Resource.Success(response.body()!!.message)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to unmark solved")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }

    suspend fun toggleBookmark(id: Int): Resource<Boolean> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.toggleBookmark(id)
                if (response.isSuccessful && response.body() != null) {
                    val isBookmarked = response.body()!!.bookmarked
                    problemDao.updateBookmarkStatus(id, isBookmarked)
                    Resource.Success(isBookmarked)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to toggle bookmark")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }

    suspend fun updateNotes(id: Int, notes: String): Resource<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.updateNotes(id, NotesUpdateRequest(notes))
                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!.message)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to save notes")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }
}
