package com.showstream.app.data.remote.dto

/** Cuerpo JSON que enviamos: {"email": "...", "password": "..."} */
data class AuthRequest(
    val email: String,
    val password: String
)

/**
 * Respuesta del servicio. Según el caso vienen unos campos u otros:
 * éxito login → ok, message, token | error → ok=false, error
 */
data class AuthResponse(
    val ok: Boolean?,
    val message: String?,
    val token: String?,
    val error: String?
)
