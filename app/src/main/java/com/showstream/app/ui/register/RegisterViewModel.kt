package com.showstream.app.ui.register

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

data class RegisterUiState(
    val email: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    @param:StringRes val emailError: Int? = null,
    @param:StringRes val passwordError: Int? = null,
    @param:StringRes val repeatPasswordError: Int? = null,
    val isLoading: Boolean = false,
    val registerSuccess: Boolean = false
)

/** Tarea 9 (opcional): registro de usuario. */
class RegisterViewModel(private val authRepository: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    private val _messages = Channel<Int>(Channel.BUFFERED)
    val messages: Flow<Int> = _messages.receiveAsFlow()

    fun onEmailChange(value: String) =
        _uiState.update { it.copy(email = value, emailError = null) }

    fun onPasswordChange(value: String) =
        _uiState.update { it.copy(password = value, passwordError = null) }

    fun onRepeatPasswordChange(value: String) =
        _uiState.update { it.copy(repeatPassword = value, repeatPasswordError = null) }

    fun register() {
        val state = _uiState.value
        if (state.isLoading) return

        val emailError = when {
            state.email.isBlank() -> R.string.error_email_empty
            !CredentialsValidator.isValidEmail(state.email) -> R.string.error_email_invalid
            else -> null
        }
        // El servicio exige mínimo 8 caracteres, lo comprobamos antes de llamarlo
        val passwordError = when {
            state.password.isEmpty() -> R.string.error_password_empty
            !CredentialsValidator.isLongEnough(state.password) -> R.string.error_password_short
            else -> null
        }
        val repeatError = if (state.repeatPassword != state.password) R.string.error_password_mismatch else null

        if (emailError != null || passwordError != null || repeatError != null) {
            _uiState.update {
                it.copy(emailError = emailError, passwordError = passwordError, repeatPasswordError = repeatError)
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val result = authRepository.register(state.email, state.password)
            _uiState.update { it.copy(isLoading = false, registerSuccess = result == AuthResult.Success) }
            when (result) {
                AuthResult.Success -> Unit
                AuthResult.EmailAlreadyRegistered -> _messages.send(R.string.error_email_already_registered)
                AuthResult.NetworkError -> _messages.send(R.string.error_no_connection)
                else -> _messages.send(R.string.error_server)
            }
        }
    }
}
