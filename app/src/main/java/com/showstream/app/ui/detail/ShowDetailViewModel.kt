package com.showstream.app.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.showstream.app.data.repository.ShowRepository
import com.showstream.app.domain.model.Show
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

sealed interface ShowDetailUiState {
    data object Loading : ShowDetailUiState
    data object NotFound : ShowDetailUiState
    data class Success(val show: Show) : ShowDetailUiState
}

/**
 * Lee el id de la serie de los argumentos de navegación ("detail/{showId}")
 * y observa esa serie en Room. No llama a la API: el detalle funciona offline.
 */
class ShowDetailViewModel(
    savedStateHandle: SavedStateHandle,
    showRepository: ShowRepository
) : ViewModel() {

    private val showId: Int = checkNotNull(savedStateHandle.get<Int>("showId"))

    val uiState: StateFlow<ShowDetailUiState> = showRepository.observeShow(showId)
        .map { show ->
            if (show == null) ShowDetailUiState.NotFound else ShowDetailUiState.Success(show)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ShowDetailUiState.Loading
        )
}
