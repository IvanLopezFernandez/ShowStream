package com.showstream.app.data.remote

import com.showstream.app.BuildConfig
import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Dos clientes Retrofit separados para que X-Api-Key solo se envíe al servicio de auth
object NetworkModule {

    private const val TVMAZE_BASE_URL = "https://api.tvmaze.com/"
    private const val AUTH_BASE_URL = "https://authfunction-vqjksimkta-ew.a.run.app/"
    private const val TIMEOUT_SECONDS = 15L

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
        else HttpLoggingInterceptor.Level.NONE
    }

    private val tvMazeClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .build()
    }

    private val authClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .addInterceptor(ApiKeyInterceptor(BuildConfig.AUTH_API_KEY))
            .addInterceptor(loggingInterceptor)
            .build()
    }

    val tvMazeApi: TvMazeApi by lazy {
        Retrofit.Builder()
            .baseUrl(TVMAZE_BASE_URL)
            .client(tvMazeClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TvMazeApi::class.java)
    }

    val authApi: AuthApi by lazy {
        Retrofit.Builder()
            .baseUrl(AUTH_BASE_URL)
            .client(authClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(AuthApi::class.java)
    }
}
