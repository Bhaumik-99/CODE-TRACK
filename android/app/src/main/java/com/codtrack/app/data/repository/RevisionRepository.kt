package com.codtrack.app.data.repository

import com.codtrack.app.data.remote.ApiService
import com.codtrack.app.data.remote.dto.RevisionTodayDto
import com.codtrack.app.util.Resource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RevisionRepository(
    private val apiService: ApiService
) {
    suspend fun getTodayRevisions(): Resource<RevisionTodayDto> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getTodayRevisions()
                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to fetch today's revisions")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error fetching revisions", e)
            }
        }
    }

    suspend fun completeRevision(revisionId: Int): Resource<String> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.completeRevision(revisionId)
                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!.message)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to complete revision")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }
}
