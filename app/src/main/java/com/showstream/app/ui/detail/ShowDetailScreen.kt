package com.showstream.app.ui.detail

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.showstream.app.R
import com.showstream.app.domain.model.Show
import com.showstream.app.ui.AppViewModelProvider
import com.showstream.app.ui.TestTags
import com.showstream.app.ui.components.LoadingState
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShowDetailScreen(
    onBack: () -> Unit,
    viewModel: ShowDetailViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.testTag(TestTags.SHOW_DETAIL_SCREEN),
        topBar = {
            TopAppBar(
                title = {
                    val title = (uiState as? ShowDetailUiState.Success)?.show?.name.orEmpty()
                    Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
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
            ShowDetailUiState.Loading -> LoadingState(
                message = stringResource(R.string.loading_show),
                modifier = contentModifier
            )
            ShowDetailUiState.NotFound -> Column(
                modifier = contentModifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(stringResource(R.string.detail_not_found))
            }
            is ShowDetailUiState.Success -> ShowDetailContent(state.show, contentModifier)
        }
    }
}

@Composable
private fun ShowDetailContent(show: Show, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val notAvailable = stringResource(R.string.not_available)

    // verticalScroll: la sinopsis puede ser larga y en pantallas pequeñas no cabe
    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = show.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(12.dp))

        // Póster a la izquierda y datos a la derecha: así en un móvil pequeño
        // se ve casi toda la ficha sin hacer scroll
        Row {
            AsyncImage(
                model = show.imageOriginal,
                contentDescription = stringResource(R.string.cd_poster, show.name),
                placeholder = painterResource(R.drawable.ic_poster_placeholder),
                error = painterResource(R.drawable.ic_poster_placeholder),
                fallback = painterResource(R.drawable.ic_poster_placeholder),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(150.dp)
                    .aspectRatio(2f / 3f)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(Modifier.width(12.dp))
            // Datos relevantes (mínimo 5). Si falta alguno, se muestra "No disponible".
            Column(Modifier.weight(1f)) {
                InfoRow(R.string.detail_genres, show.genres.ifBlank { notAvailable })
                InfoRow(R.string.detail_premiered, formatDate(show.premiered) ?: notAvailable)
                InfoRow(R.string.detail_status, statusText(show.status) ?: notAvailable)
                InfoRow(R.string.detail_rating, show.rating?.let { stringResource(R.string.rating_out_of_ten, it.toString()) } ?: notAvailable)
            }
        }
        Spacer(Modifier.height(8.dp))
        InfoRow(R.string.detail_language, show.language ?: notAvailable)
        InfoRow(R.string.detail_network, show.network ?: notAvailable)
        InfoRow(
            R.string.detail_runtime,
            show.runtime?.let { stringResource(R.string.detail_runtime_value, it) } ?: notAvailable
        )

        // El botón solo existe si la API trae officialSite
        show.officialSite?.let { url ->
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = { openInBrowser(context, url) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.button_official_site))
            }
        }

        HorizontalDivider(Modifier.padding(vertical = 12.dp))

        Text(
            text = stringResource(R.string.detail_summary),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = show.summary?.ifBlank { null } ?: notAvailable,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun InfoRow(@StringRes labelRes: Int, value: String) {
    // mergeDescendants: TalkBack lee "Estado, Finalizada" como un único elemento
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .semantics(mergeDescendants = true) {}
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

/** Intent implícito: Android elige la app que sabe abrir URLs (el navegador). */
private fun openInBrowser(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
    try {
        context.startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(context, R.string.error_no_browser, Toast.LENGTH_SHORT).show()
    }
}

/** "2013-06-24" → "24/06/2013" */
private fun formatDate(date: String?): String? {
    if (date.isNullOrBlank()) return null
    return try {
        LocalDate.parse(date).format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))
    } catch (e: Exception) {
        date
    }
}

@Composable
private fun statusText(status: String?): String? = when (status) {
    null -> null
    "Running" -> stringResource(R.string.status_running)
    "Ended" -> stringResource(R.string.status_ended)
    "To Be Determined" -> stringResource(R.string.status_tbd)
    "In Development" -> stringResource(R.string.status_in_development)
    else -> status
}
