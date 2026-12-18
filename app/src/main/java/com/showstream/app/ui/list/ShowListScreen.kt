package com.showstream.app.ui.list

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.SingletonImageLoader
import coil3.compose.AsyncImage
import com.showstream.app.R
import com.showstream.app.domain.model.Show
import com.showstream.app.ui.AppViewModelProvider
import com.showstream.app.ui.TestTags
import com.showstream.app.ui.components.ErrorState
import com.showstream.app.ui.components.LoadingState
import com.showstream.app.ui.components.StatusBarIcons
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowListScreen(
    onShowClick: (Int) -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: ShowListViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val loggedOut by viewModel.loggedOut.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // En tema claro la barra superior es azul oscuro: iconos de la barra de estado en blanco.
    // En tema oscuro la barra es ámbar (clara): iconos oscuros.
    StatusBarIcons(lightIcons = !isSystemInDarkTheme())

    LaunchedEffect(loggedOut) {
        if (loggedOut) {
            // Además de Room y la sesión, vaciamos la caché de imágenes de Coil
            withContext(Dispatchers.IO) {
                SingletonImageLoader.get(context).let { loader ->
                    loader.memoryCache?.clear()
                    loader.diskCache?.clear()
                }
            }
            onLoggedOut()
        }
    }

    Scaffold(
        modifier = Modifier.testTag(TestTags.SHOW_LIST_SCREEN),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name), fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                ),
                actions = {
                    TextButton(
                        onClick = viewModel::logout,
                        modifier = Modifier.testTag(TestTags.LOGOUT_BUTTON)
                    ) {
                        // El texto del botón ya describe la acción, el icono es decorativo
                        Icon(
                            Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            stringResource(R.string.button_logout),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        val contentModifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)

        when (val state = uiState) {
            ShowListUiState.Loading -> LoadingState(
                message = stringResource(R.string.loading_shows),
                modifier = contentModifier
            )

            is ShowListUiState.Error -> ErrorState(
                message = stringResource(state.messageRes),
                onRetry = viewModel::refresh,
                modifier = contentModifier
            )

            is ShowListUiState.Success -> ShowList(
                shows = state.shows,
                isOffline = state.isOffline,
                onShowClick = onShowClick,
                modifier = contentModifier
            )
        }
    }
}

@Composable
private fun ShowList(
    shows: List<Show>,
    isOffline: Boolean,
    onShowClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier) {
        if (isOffline) {
            // Aviso no bloqueante: estamos enseñando datos de Room porque falló la red
            Text(
                text = stringResource(R.string.offline_banner),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .semantics { liveRegion = LiveRegionMode.Polite }
            )
        }
        LazyColumn(
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(items = shows, key = { it.id }) { show ->
                ShowItem(show = show, onClick = { onShowClick(show.id) })
            }
        }
    }
}

@Composable
private fun ShowItem(show: Show, onClick: () -> Unit) {
    val openDetailLabel = stringResource(R.string.action_open_detail)
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(TestTags.SHOW_ITEM)
            // onClickLabel: TalkBack dirá "Doble toque para ver detalle"
            .clickable(onClickLabel = openDetailLabel, onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = show.imageMedium,
                contentDescription = stringResource(R.string.cd_poster, show.name),
                placeholder = painterResource(R.drawable.ic_poster_placeholder),
                error = painterResource(R.drawable.ic_poster_placeholder),
                fallback = painterResource(R.drawable.ic_poster_placeholder), // si la URL es null
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(width = 64.dp, height = 90.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = show.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (show.genres.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = show.genres,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                show.rating?.let { rating ->
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.rating_value, rating.toString()),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}
