package com.evolutionarysoftwares.vmathebula.justpoetry.ui.african

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.AfricanPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.AfricanPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.asUiState
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SavedMark
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.ScreenPadding
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SectionHeader
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** A poem of the collection together with its place among all the app's poems. */
data class AfricanVoice(val id: Long, val poem: AfricanPoem, val isFavourite: Boolean)

@HiltViewModel
class AfricanVoicesViewModel @Inject constructor(
    poemRepository: PoemRepository,
    africanPoemRepository: AfricanPoemRepository,
) : ViewModel() {
    val voices = poemRepository.observeAfricanPoems().map { stored ->
        val byAfricanId = stored.associateBy { it.africanId }
        africanPoemRepository.poems().mapNotNull { poem ->
            byAfricanId[poem.id]?.let { AfricanVoice(it.id, poem, it.isFavourite) }
        }
    }.asUiState(emptyList())
}

@Composable
fun AfricanVoicesRoute(
    onBack: () -> Unit,
    onPoemClick: (Long) -> Unit,
    viewModel: AfricanVoicesViewModel = hiltViewModel(),
) {
    val voices by viewModel.voices.collectAsStateWithLifecycle()
    AfricanVoicesScreen(voices, onBack, onPoemClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AfricanVoicesScreen(
    voices: List<AfricanVoice>,
    onBack: () -> Unit,
    onPoemClick: (Long) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.african_voices)) },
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
            item {
                Text(
                    stringResource(R.string.african_voices_intro),
                    Modifier.padding(horizontal = ScreenPadding),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            voices.groupBy { it.poem.language }.forEach { (language, voicesInLanguage) ->
                item(key = "language:$language") { SectionHeader(language) }
                items(voicesInLanguage, key = { it.id }) { voice ->
                    AfricanVoiceRow(voice, onClick = { onPoemClick(voice.id) })
                }
            }
        }
    }
}

@Composable
private fun AfricanVoiceRow(voice: AfricanVoice, onClick: () -> Unit) {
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
            if (voice.isFavourite) SavedMark()
        }
        HorizontalDivider(
            Modifier.padding(horizontal = ScreenPadding),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

/** The way in to the collection from other screens. */
@Composable
fun AfricanVoicesCard(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Surface(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                stringResource(R.string.african_voices),
                style = MaterialTheme.typography.headlineSmall,
            )
            Text(
                stringResource(R.string.african_voices_summary),
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
