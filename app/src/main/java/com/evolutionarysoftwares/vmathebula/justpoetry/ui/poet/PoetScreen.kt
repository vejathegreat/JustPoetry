package com.evolutionarysoftwares.vmathebula.justpoetry.ui.poet

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.Message
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoemRow
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoetMedallion
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SaveButton
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.ScreenPadding
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SectionHeader

@Composable
fun PoetRoute(
    onBack: () -> Unit,
    onPoemClick: (Long) -> Unit,
    viewModel: PoetViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    PoetScreen(uiState, onBack, onPoemClick, viewModel::setFavourite, viewModel::refresh)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoetScreen(
    uiState: PoetUiState,
    onBack: () -> Unit,
    onPoemClick: (Long) -> Unit,
    onFavouriteChange: (Boolean) -> Unit,
    onRetry: () -> Unit,
) {
    val poet = uiState.poet
    Scaffold(
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                    }
                },
                actions = {
                    SaveButton(
                        isSaved = poet.isFavourite,
                        onSavedChange = onFavouriteChange,
                        label = stringResource(
                            if (poet.isFavourite) R.string.unsave_poet else R.string.save_poet,
                            poet.displayName,
                        ),
                    )
                },
            )
        },
    ) { innerPadding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = innerPadding) {
            item { PoetHeader(poet) }
            if (uiState.poems.isNotEmpty()) {
                item {
                    val count = uiState.poems.size
                    SectionHeader(pluralStringResource(R.plurals.poem_count, count, count))
                }
                items(uiState.poems, key = { it.id }) { poem ->
                    PoemRow(poem, onClick = { onPoemClick(poem.id) }, showPoet = false)
                }
            } else {
                item { NoPoems(uiState.refresh, onRetry) }
            }
        }
    }
}

@Composable
private fun NoPoems(refresh: Refresh, onRetry: () -> Unit) = when (refresh) {
    Refresh.Running -> Box(
        Modifier
            .fillMaxWidth()
            .padding(48.dp),
        contentAlignment = Alignment.Center,
    ) { CircularProgressIndicator() }
    Refresh.Failed -> Message(stringResource(R.string.poems_failed), onRetry = onRetry)
    Refresh.Done -> Message(stringResource(R.string.poems_empty))
}

@Composable
private fun PoetHeader(poet: Poet) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = ScreenPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PoetMedallion(poet, 208.dp, ornate = true)
        Text(
            poet.displayName,
            Modifier
                .padding(top = 20.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
        )
        poet.description?.let {
            Text(
                it,
                Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
        }
        poet.biography?.let { Biography(it, poet) }
    }
}

@Composable
private fun Biography(text: String, poet: Poet) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 20.dp)
            .animateContentSize(),
    ) {
        Text(
            text,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = if (expanded) Int.MAX_VALUE else 4,
            overflow = TextOverflow.Ellipsis,
        )
        if (expanded) {
            poet.portrait?.credit?.let {
                Text(
                    stringResource(R.string.portrait_credit, it),
                    Modifier.padding(top = 8.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Row {
            TextButton(onClick = { expanded = !expanded }) {
                Text(stringResource(if (expanded) R.string.show_less else R.string.show_more))
            }
            poet.wikipediaUrl?.let { url ->
                TextButton(onClick = { uriHandler.openUri(url) }) {
                    Text(stringResource(R.string.read_on_wikipedia))
                }
            }
        }
    }
}
