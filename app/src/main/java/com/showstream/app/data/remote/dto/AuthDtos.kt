package com.showstream.app.data.remote.dto

data class AuthRequest(
    val email: String,
    val password: String
)

data class AuthResponse(
    val ok: Boolean?,
    val message: String?,
    val token: String?,
    val error: String?
)
