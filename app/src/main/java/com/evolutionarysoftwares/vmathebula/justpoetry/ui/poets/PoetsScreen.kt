package com.evolutionarysoftwares.vmathebula.justpoetry.ui.poets

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoetRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemCollection
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.asUiState
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.CollectionCard
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoetMedallion
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PoetsViewModel @Inject constructor(repository: PoetRepository) : ViewModel() {
    val poets = repository.observePoets().asUiState(emptyList())
}

@Composable
fun PoetsRoute(
    onPoetClick: (String) -> Unit,
    onCollectionClick: (PoemCollection) -> Unit,
    viewModel: PoetsViewModel = hiltViewModel(),
) {
    val poets by viewModel.poets.collectAsStateWithLifecycle()
    PoetsScreen(poets, onPoetClick, onCollectionClick)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PoetsScreen(
    poets: List<Poet>,
    onPoetClick: (String) -> Unit,
    onCollectionClick: (PoemCollection) -> Unit,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { Text(stringResource(R.string.poets)) },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 108.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(PoemCollection.entries, span = { GridItemSpan(maxLineSpan) }) { collection ->
                CollectionCard(collection, onClick = { onCollectionClick(collection) })
            }
            items(poets, key = { it.name }) { poet ->
                PoetTile(poet, onClick = { onPoetClick(poet.name) })
            }
        }
    }
}

@Composable
private fun PoetTile(poet: Poet, onClick: () -> Unit) {
    Column(
        Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box {
            PoetMedallion(poet, 96.dp)
            if (poet.isFavourite) {
                Icon(
                    painterResource(R.drawable.ic_favourite_filled),
                    contentDescription = stringResource(R.string.tab_saved),
                    modifier = Modifier.align(Alignment.BottomEnd),
                    tint = MaterialTheme.colorScheme.secondary,
                )
            }
        }
        Text(
            poet.displayName,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
