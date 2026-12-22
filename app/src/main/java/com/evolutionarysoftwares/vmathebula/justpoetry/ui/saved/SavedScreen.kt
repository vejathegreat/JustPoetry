package com.evolutionarysoftwares.vmathebula.justpoetry.ui.saved

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoetRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemSummary
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.asUiState
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.Message
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoemRow
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoetRow
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SectionHeader
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

data class SavedUiState(
    val poems: List<PoemSummary> = emptyList(),
    val poets: List<Poet> = emptyList(),
    val isLoading: Boolean = false,
)

@HiltViewModel
class SavedViewModel @Inject constructor(
    poemRepository: PoemRepository,
    poetRepository: PoetRepository,
) : ViewModel() {
    val uiState: StateFlow<SavedUiState> = combine(
        poemRepository.observeFavourites(),
        poetRepository.observePoets(),
    ) { poems, poets ->
        SavedUiState(poems, poets.filter { it.isFavourite })
    }.asUiState(SavedUiState(isLoading = true))
}

@Composable
fun SavedRoute(
    onPoemClick: (Long) -> Unit,
    onPoetClick: (String) -> Unit,
    viewModel: SavedViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SavedScreen(uiState, onPoemClick, onPoetClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(
    uiState: SavedUiState,
    onPoemClick: (Long) -> Unit,
    onPoetClick: (String) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.tab_saved)) },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyColumn(Modifier.fillMaxSize(), contentPadding = innerPadding) {
            if (!uiState.isLoading && uiState.poems.isEmpty() && uiState.poets.isEmpty()) {
                item {
                    Message(
                        title = stringResource(R.string.saved_empty_title),
                        body = stringResource(R.string.saved_empty_body),
                    )
                }
            }
            if (uiState.poems.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.poems)) }
                items(uiState.poems, key = { it.id }) { poem ->
                    PoemRow(poem, onClick = { onPoemClick(poem.id) })
                }
            }
            if (uiState.poets.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.poets)) }
                items(uiState.poets, key = { it.name }) { poet ->
                    PoetRow(poet, onClick = { onPoetClick(poet.name) })
                }
            }
        }
    }
}
