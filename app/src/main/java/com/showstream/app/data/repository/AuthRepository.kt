package com.showstream.app.data.repository

import com.showstream.app.data.local.SessionManager
import com.showstream.app.data.remote.AuthApi
import com.showstream.app.data.remote.dto.AuthRequest
import java.io.IOException
import kotlinx.coroutines.flow.Flow

/** Posibles resultados de login/registro, para que el ViewModel decida qué mensaje mostrar. */
sealed interface AuthResult {
    data object Success : AuthResult
    data object InvalidCredentials : AuthResult      // 400 / 401 en login
    data object EmailAlreadyRegistered : AuthResult  // 409 en registro
    data object NetworkError : AuthResult            // sin conexión / timeout
    data object ServerError : AuthResult             // cualquier otro código
}

class AuthRepository(
    private val api: AuthApi,
    private val sessionManager: SessionManager
) {

    val isLoggedIn: Flow<Boolean> = sessionManager.isLoggedIn

    suspend fun login(email: String, password: String): AuthResult {
        return try {
            val response = api.login(AuthRequest(email.trim(), password))
            val token = response.body()?.token
            when {
                response.isSuccessful && !token.isNullOrEmpty() -> {
                    sessionManager.saveSession(email.trim(), token)
                    AuthResult.Success
                }
                response.code() == 400 || response.code() == 401 -> AuthResult.InvalidCredentials
                else -> AuthResult.ServerError
            }
        } catch (e: IOException) {
            AuthResult.NetworkError
        }
    }

    suspend fun register(email: String, password: String): AuthResult {
        return try {
            val response = api.register(AuthRequest(email.trim(), password))
            when {
                response.isSuccessful -> AuthResult.Success   // 201 Created
                response.code() == 409 -> AuthResult.EmailAlreadyRegistered
                else -> AuthResult.ServerError
            }
        } catch (e: IOException) {
            AuthResult.NetworkError
        }
    }

    suspend fun logout() {
        sessionManager.clear()
    }
}
