package com.codtrack.app.data.repository

import com.codtrack.app.data.remote.ApiService
import com.codtrack.app.data.remote.dto.LoginRequest
import com.codtrack.app.data.remote.dto.SignUpRequest
import com.codtrack.app.data.remote.dto.TokenResponseDto
import com.codtrack.app.data.remote.dto.UserDto
import com.codtrack.app.util.Resource
import com.codtrack.app.util.TokenManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class AuthRepository(
    private val apiService: ApiService,
    private val tokenManager: TokenManager
) {
    val tokenFlow: Flow<String?> = tokenManager.tokenFlow
    val userNameFlow: Flow<String?> = tokenManager.userNameFlow

    suspend fun signUp(name: String, email: String, password: String): Resource<TokenResponseDto> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.signUp(SignUpRequest(name, email, password))
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    tokenManager.saveAuthData(
                        token = data.accessToken,
                        userId = data.user.id,
                        name = data.user.name,
                        email = data.user.email
                    )
                    Resource.Success(data)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Sign up failed")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error during sign up", e)
            }
        }
    }

    suspend fun login(email: String, password: String): Resource<TokenResponseDto> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.login(LoginRequest(email, password))
                if (response.isSuccessful && response.body() != null) {
                    val data = response.body()!!
                    tokenManager.saveAuthData(
                        token = data.accessToken,
                        userId = data.user.id,
                        name = data.user.name,
                        email = data.user.email
                    )
                    Resource.Success(data)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Invalid credentials")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error during login", e)
            }
        }
    }

    suspend fun getMe(): Resource<UserDto> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getMe()
                if (response.isSuccessful && response.body() != null) {
                    Resource.Success(response.body()!!)
                } else {
                    Resource.Error(response.errorBody()?.string() ?: "Failed to fetch profile")
                }
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Network error", e)
            }
        }
    }

    suspend fun logout() {
        tokenManager.clearAuthData()
    }
}
