package com.codtrack.app.di

import android.content.Context
import com.codtrack.app.data.local.AppDatabase
import com.codtrack.app.data.remote.ApiService
import com.codtrack.app.data.remote.AuthInterceptor
import com.codtrack.app.data.repository.AnalyticsRepository
import com.codtrack.app.data.repository.AuthRepository
import com.codtrack.app.data.repository.ProblemRepository
import com.codtrack.app.data.repository.RevisionRepository
import com.codtrack.app.util.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class AppModule(private val context: Context) {

    companion object {
        // Default emulator baseUrl; can be changed for physical devices (e.g., http://192.168.x.x:8000/)
        var BASE_URL = "http://10.0.2.2:8000/"
    }

    val tokenManager: TokenManager by lazy {
        TokenManager(context)
    }

    private val authInterceptor: AuthInterceptor by lazy {
        AuthInterceptor(tokenManager)
    }

    private val loggingInterceptor: HttpLoggingInterceptor by lazy {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(loggingInterceptor)
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .build()
    }

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    val database: AppDatabase by lazy {
        AppDatabase.getDatabase(context)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepository(apiService, tokenManager)
    }

    val problemRepository: ProblemRepository by lazy {
        ProblemRepository(apiService, database.problemDao())
    }

    val revisionRepository: RevisionRepository by lazy {
        RevisionRepository(apiService)
    }

    val analyticsRepository: AnalyticsRepository by lazy {
        AnalyticsRepository(apiService)
    }
}
