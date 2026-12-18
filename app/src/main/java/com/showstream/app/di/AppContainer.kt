package com.showstream.app.di

import android.content.Context
import com.showstream.app.data.local.AppDatabase
import com.showstream.app.data.local.SessionManager
import com.showstream.app.data.remote.NetworkModule
import com.showstream.app.data.repository.AuthRepository
import com.showstream.app.data.repository.ShowRepository

/**
 * Contenedor de dependencias de toda la app.
 * Los ViewModels piden aquí los repositorios (ver AppViewModelProvider).
 */
class AppContainer(context: Context) {

    val database: AppDatabase = AppDatabase.getInstance(context)

    val sessionManager = SessionManager(context)

    val authRepository = AuthRepository(
        api = NetworkModule.authApi,
        sessionManager = sessionManager
    )

    val showRepository = ShowRepository(
        api = NetworkModule.tvMazeApi,
        dao = database.showDao()
    )
}
