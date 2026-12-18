package com.showstream.app.ui.login

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.showstream.app.R
import com.showstream.app.data.repository.AuthRepository
import com.showstream.app.data.repository.AuthResult
import com.showstream.app.util.CredentialsValidator
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Todo lo que la pantalla de login necesita pintar. Los errores son ids de strings.xml. */
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    val isLoading: Boolean = false,
    val loginSuccess: Boolean = false
)

class LoginViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    // Mensajes de un solo uso para la Snackbar (no se repiten al girar la pantalla)
    private val _messages = Channel<Int>(Channel.BUFFERED)
    val messages: Flow<Int> = _messages.receiveAsFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun login() {
        val state = _uiState.value
        if (state.isLoading) return

        // 1) Validación local: errores debajo de cada campo
        val emailError = when {
            state.email.isBlank() -> R.string.error_email_empty
            !CredentialsValidator.isValidEmail(state.email) -> R.string.error_email_invalid
            else -> null
        }
        val passwordError = if (state.password.isEmpty()) R.string.error_password_empty else null

        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        // 2) Datos con formato correcto → llamamos al servicio
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = authRepository.login(state.email, state.password)
            _uiState.update { it.copy(isLoading = false, loginSuccess = result == AuthResult.Success) }

            // 3) Si falla, mensaje en Snackbar y el usuario puede volver a intentarlo
            when (result) {
                AuthResult.Success -> Unit
                AuthResult.InvalidCredentials -> _messages.send(R.string.error_invalid_credentials)
                AuthResult.NetworkError -> _messages.send(R.string.error_no_connection)
                else -> _messages.send(R.string.error_server)
            }
        }
    }
}
