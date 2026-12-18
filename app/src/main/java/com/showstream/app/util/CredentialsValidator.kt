package com.showstream.app.util

/**
 * Validación de los formularios de login y registro.
 * Usamos una expresión regular propia en lugar de android.util.Patterns
 * para poder probarla con un test unitario sin emulador.
 */
object CredentialsValidator {

    const val MIN_PASSWORD_LENGTH = 8

    private val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

    fun isValidEmail(email: String): Boolean = emailRegex.matches(email.trim())

    fun isLongEnough(password: String): Boolean = password.length >= MIN_PASSWORD_LENGTH
}
