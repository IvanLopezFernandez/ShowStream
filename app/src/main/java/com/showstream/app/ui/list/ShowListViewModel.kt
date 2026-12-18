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

sealed interface ShowListUiState {
    data object Loading : ShowListUiState
    data class Error(@param:StringRes val messageRes: Int) : ShowListUiState
    data class Success(val shows: List<Show>, val isOffline: Boolean) : ShowListUiState
}

class ShowListViewModel(
    private val showRepository: ShowRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val isRefreshing = MutableStateFlow(false)
    private val errorRes = MutableStateFlow<Int?>(null)

    private var refreshJob: Job? = null

    private val _loggedOut = MutableStateFlow(false)
    val loggedOut: StateFlow<Boolean> = _loggedOut.asStateFlow()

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

    fun logout() {
        viewModelScope.launch {
            // Cancela la descarga si sigue activa para no reescribir Room tras el logout
            refreshJob?.cancel()
            authRepository.logout()
            showRepository.clearAll()
            _loggedOut.value = true
        }
    }
}
