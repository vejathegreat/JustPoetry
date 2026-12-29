package com.evolutionarysoftwares.vmathebula.justpoetry.ui.film

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.toRoute
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.BundledPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.ModernPoet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.asUiState
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.ScreenPadding
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.navigation.FilmDestination
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

@HiltViewModel
class FilmViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    repository: BundledPoemRepository,
) : ViewModel() {
    private val youtubeId = savedStateHandle.toRoute<FilmDestination>().youtubeId

    val poet = flow { emit(repository.modernPoets().find { it.film?.youtubeId == youtubeId }) }.asUiState(null)
}

@Composable
fun FilmRoute(onBack: () -> Unit, viewModel: FilmViewModel = hiltViewModel()) {
    val poet by viewModel.poet.collectAsStateWithLifecycle()
    FilmScreen(poet, onBack)
}

/** On its side, a phone gives the whole screen to the film. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilmScreen(poet: ModernPoet?, onBack: () -> Unit) {
    val window = LocalWindowInfo.current.containerDpSize
    val isFilmOnly = window.width > window.height && window.height < CompactHeight
    Scaffold(
        containerColor = if (isFilmOnly) Color.Black else MaterialTheme.colorScheme.background,
        topBar = {
            if (!isFilmOnly) {
                TopAppBar(
                    title = {},
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                        }
                    },
                )
            }
        },
    ) { innerPadding ->
        val film = poet?.film ?: return@Scaffold
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            YouTubePlayer(
                film.youtubeId,
                Modifier
                    .background(Color.Black)
                    .then(if (isFilmOnly) Modifier.fillMaxSize() else Modifier.fillMaxWidth().aspectRatio(16f / 9f)),
            )
            if (!isFilmOnly) FilmDetails(poet, film)
        }
    }
}

@Composable
private fun FilmDetails(poet: ModernPoet, film: ModernPoet.Film) {
    val uriHandler = LocalUriHandler.current
    val muted = MaterialTheme.colorScheme.onSurfaceVariant
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
            .padding(ScreenPadding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(film.title, style = MaterialTheme.typography.headlineMedium)
        Text(poet.name, style = MaterialTheme.typography.titleMedium)
        Text(poet.description, style = MaterialTheme.typography.bodyLarge, color = muted)
        film.reader?.let {
            Text(stringResource(R.string.film_reader, it), style = MaterialTheme.typography.bodyMedium)
        }
        Text(stringResource(R.string.film_by, film.by), style = MaterialTheme.typography.bodyMedium, color = muted)
        TextButton(onClick = { uriHandler.openUri(film.watchUrl) }) { Text(stringResource(R.string.open_in_youtube)) }
        TextButton(onClick = { uriHandler.openUri(poet.url) }) { Text(poet.urlLabel) }
    }
}

private val CompactHeight = 480.dp
