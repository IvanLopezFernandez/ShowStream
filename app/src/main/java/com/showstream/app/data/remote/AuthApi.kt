package com.showstream.app.data.remote

import com.showstream.app.data.remote.dto.AuthRequest
import com.showstream.app.data.remote.dto.AuthResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Servicio de login y registro del anexo. Devolvemos Response<> en lugar del cuerpo
 * directamente para poder leer el código HTTP (200, 201, 401, 409...) sin excepciones.
 */
interface AuthApi {

    @POST("login")
    suspend fun login(@Body body: AuthRequest): Response<AuthResponse>

    @POST("register")
    suspend fun register(@Body body: AuthRequest): Response<AuthResponse>
}
