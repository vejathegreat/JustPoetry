package com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalUriHandler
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
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.BundledPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.ContemporaryPoet
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemCollection
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemSummary
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.asUiState
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoemRow
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SavedMark
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.ScreenPadding
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SectionHeader
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.navigation.CollectionDestination
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.Gold
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.Ink
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** A poem of a collection together with its place among all the app's poems. */
data class CollectionPoem(val summary: PoemSummary, val poem: BundledPoem)

data class CollectionUiState(
    val poems: List<CollectionPoem> = emptyList(),
    val contemporaryPoets: List<ContemporaryPoet> = emptyList(),
)

@HiltViewModel
class CollectionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    poemRepository: PoemRepository,
    bundledPoemRepository: BundledPoemRepository,
) : ViewModel() {
    val collection = savedStateHandle.toRoute<CollectionDestination>().collection

    val uiState = poemRepository.observeBundledPoems().map { stored ->
        val byBundledId = stored.associateBy { it.bundledId }
        CollectionUiState(
            poems = bundledPoemRepository.poems()
                .filter { it.collection == collection }
                .mapNotNull { poem -> byBundledId[poem.id]?.let { CollectionPoem(it, poem) } },
            contemporaryPoets = when (collection) {
                PoemCollection.AfricanVoices -> emptyList()
                PoemCollection.BlackVoices -> bundledPoemRepository.contemporaryPoets()
            },
        )
    }.asUiState(CollectionUiState())
}

@Composable
fun CollectionRoute(
    onBack: () -> Unit,
    onPoemClick: (Long) -> Unit,
    viewModel: CollectionViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    CollectionScreen(viewModel.collection, uiState, onBack, onPoemClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectionScreen(
    collection: PoemCollection,
    uiState: CollectionUiState,
    onBack: () -> Unit,
    onPoemClick: (Long) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val uriHandler = LocalUriHandler.current
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(collection.title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            item { Introduction(stringResource(collection.introduction)) }
            when (collection) {
                PoemCollection.AfricanVoices -> poemsByLanguage(uiState.poems, onPoemClick)
                PoemCollection.BlackVoices -> items(uiState.poems, key = { it.summary.id }) {
                    PoemRow(it.summary, onClick = { onPoemClick(it.summary.id) })
                }
            }
            if (uiState.contemporaryPoets.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.contemporary_poets)) }
                item { Introduction(stringResource(R.string.contemporary_poets_introduction)) }
                items(uiState.contemporaryPoets) { poet ->
                    ContemporaryPoetRow(poet, onClick = { uriHandler.openUri(poet.url) })
                }
            }
        }
    }
}

private fun LazyListScope.poemsByLanguage(poems: List<CollectionPoem>, onPoemClick: (Long) -> Unit) {
    poems.groupBy { it.poem.language }.forEach { (language, poemsInLanguage) ->
        item(key = "language:$language") { SectionHeader(language) }
        items(poemsInLanguage, key = { it.summary.id }) {
            VoiceRow(it, onClick = { onPoemClick(it.summary.id) })
        }
    }
}

@Composable
private fun Introduction(text: String) {
    Text(
        text,
        Modifier.padding(horizontal = ScreenPadding),
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun ContemporaryPoetRow(poet: ContemporaryPoet, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = ScreenPadding, vertical = 14.dp),
    ) {
        Text(poet.name, style = MaterialTheme.typography.titleMedium)
        Text(
            poet.description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            poet.link,
            Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.secondary,
        )
    }
}

@Composable
private fun VoiceRow(voice: CollectionPoem, onClick: () -> Unit) {
    val poem = voice.poem
    Column(Modifier.clickable(onClick = onClick)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(poem.title, style = MaterialTheme.typography.titleMedium)
                listOf(poem.poet, poem.region).forEach {
                    Text(
                        it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (voice.summary.isFavourite) SavedMark()
        }
        HorizontalDivider(
            Modifier.padding(horizontal = ScreenPadding),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

/** The way in to a collection from other screens. */
@Composable
fun CollectionCard(collection: PoemCollection, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val isAfricanVoices = collection == PoemCollection.AfricanVoices
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = if (isAfricanVoices) MaterialTheme.colorScheme.secondaryContainer else Ink,
        contentColor = if (isAfricanVoices) MaterialTheme.colorScheme.onSecondaryContainer else Gold,
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(stringResource(collection.title), style = MaterialTheme.typography.headlineSmall)
            Text(
                stringResource(collection.summary),
                style = MaterialTheme.typography.bodyMedium,
                color = if (isAfricanVoices) LocalContentColor.current else Color.White,
            )
        }
    }
}

private val PoemCollection.title
    get() = when (this) {
        PoemCollection.AfricanVoices -> R.string.african_voices
        PoemCollection.BlackVoices -> R.string.black_voices
    }

private val PoemCollection.summary
    get() = when (this) {
        PoemCollection.AfricanVoices -> R.string.african_voices_summary
        PoemCollection.BlackVoices -> R.string.black_voices_summary
    }

private val PoemCollection.introduction
    get() = when (this) {
        PoemCollection.AfricanVoices -> R.string.african_voices_intro
        PoemCollection.BlackVoices -> R.string.black_voices_intro
    }
