package com.showstream.app.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.showstream.app.data.repository.AuthRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Espera 2 segundos y comprueba si hay sesión guardada.
 * La lógica está en el ViewModel (y no en la pantalla) para que, si se gira el móvil,
 * no se reinicie la cuenta atrás.
 */
class SplashViewModel(private val authRepository: AuthRepository) : ViewModel() {

    /** null mientras esperamos; true/false cuando ya sabemos a dónde ir. */
    private val _isLoggedIn = MutableStateFlow<Boolean?>(null)
    val isLoggedIn: StateFlow<Boolean?> = _isLoggedIn.asStateFlow()

    init {
        viewModelScope.launch {
            delay(SPLASH_DURATION_MS)
            _isLoggedIn.value = authRepository.isLoggedIn.first()
        }
    }

    companion object {
        const val SPLASH_DURATION_MS = 2_000L
    }
}
