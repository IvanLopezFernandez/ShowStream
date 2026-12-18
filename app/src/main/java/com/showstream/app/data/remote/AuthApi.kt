package com.showstream.app.data.remote

import com.showstream.app.data.remote.dto.AuthRequest
import com.showstream.app.data.remote.dto.AuthResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("login")
    suspend fun login(@Body body: AuthRequest): Response<AuthResponse>

    @POST("register")
    suspend fun register(@Body body: AuthRequest): Response<AuthResponse>
}
