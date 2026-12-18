package com.showstream.app.ui

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.showstream.app.ShowStreamApplication
import com.showstream.app.ui.detail.ShowDetailViewModel
import com.showstream.app.ui.list.ShowListViewModel
import com.showstream.app.ui.login.LoginViewModel
import com.showstream.app.ui.register.RegisterViewModel
import com.showstream.app.ui.splash.SplashViewModel

/**
 * Factory que sabe crear cada ViewModel pasándole sus repositorios del AppContainer.
 * Uso en una pantalla: viewModel(factory = AppViewModelProvider.Factory)
 */
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            SplashViewModel(showStreamApp().container.authRepository)
        }
        initializer {
            LoginViewModel(showStreamApp().container.authRepository)
        }
        initializer {
            RegisterViewModel(showStreamApp().container.authRepository)
        }
        initializer {
            ShowListViewModel(
                showRepository = showStreamApp().container.showRepository,
                authRepository = showStreamApp().container.authRepository
            )
        }
        initializer {
            // SavedStateHandle contiene los argumentos de navegación (showId)
            ShowDetailViewModel(
                savedStateHandle = createSavedStateHandle(),
                showRepository = showStreamApp().container.showRepository
            )
        }
    }
}

private fun CreationExtras.showStreamApp(): ShowStreamApplication =
    this[AndroidViewModelFactory.APPLICATION_KEY] as ShowStreamApplication
