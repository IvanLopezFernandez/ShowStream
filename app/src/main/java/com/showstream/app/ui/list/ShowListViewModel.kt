package com.showstream.app.ui.list

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.showstream.app.R
import com.showstream.app.data.repository.AuthRepository
import com.showstream.app.data.repository.RefreshResult
import com.showstream.app.data.repository.ShowRepository
import com.showstream.app.domain.model.Show
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Los tres estados posibles de la pantalla de lista. */
sealed interface ShowListUiState {
    data object Loading : ShowListUiState
    data class Error(@param:StringRes val messageRes: Int) : ShowListUiState
    /** isOffline = true si la descarga falló pero tenemos series guardadas en Room. */
    data class Success(val shows: List<Show>, val isOffline: Boolean) : ShowListUiState
}

class ShowListViewModel(
    private val showRepository: ShowRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val errorRes = MutableStateFlow<Int?>(null)

    // Se declara antes del init para que no se sobrescriba con null después de la primera carga
    private var refreshJob: Job? = null

    private val _loggedOut = MutableStateFlow(false)
    val loggedOut: StateFlow<Boolean> = _loggedOut.asStateFlow()

    /**
     * Estado reactivo: combinamos lo que hay en Room con si estamos cargando y si hubo error.
     *  - Hay series en Room → se muestran (aunque haya fallado la red).
     *  - No hay series y hubo error → pantalla de error con "Reintentar".
     *  - No hay series y estamos descargando → indicador de carga.
     */
    val uiState: StateFlow<ShowListUiState> = combine(
        showRepository.observeShows(),
        isRefreshing,
        errorRes
    ) { shows, refreshing, error ->
        when {
            shows.isNotEmpty() -> ShowListUiState.Success(shows, isOffline = error != null)
            error != null && !refreshing -> ShowListUiState.Error(error)
            else -> ShowListUiState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ShowListUiState.Loading
    )

    init {
        refresh()
    }

    /** Descarga las series de la API y las guarda en Room. También lo usa el botón "Reintentar". */
    fun refresh() {
        if (isRefreshing.value) return
        refreshJob = viewModelScope.launch {
            isRefreshing.value = true
            errorRes.value = null
            try {
                errorRes.value = when (showRepository.refreshShows()) {
                    RefreshResult.SUCCESS -> null
                    RefreshResult.NETWORK_ERROR -> R.string.error_loading_network
                    RefreshResult.SERVER_ERROR -> R.string.error_loading_server
                    RefreshResult.UNKNOWN_ERROR -> R.string.error_loading_unknown
                }
            } finally {
                isRefreshing.value = false
            }
        }
    }

    /** Logout: borra la sesión y TODOS los datos locales (tabla de series). */
    fun logout() {
        viewModelScope.launch {
            // Si había una descarga en marcha la cancelamos, para que no vuelva a
            // guardar series en Room después de haberlas borrado
            refreshJob?.cancel()
            authRepository.logout()
            showRepository.clearAll()
            _loggedOut.value = true
        }
    }
}
