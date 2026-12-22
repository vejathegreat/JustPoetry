package com.evolutionarysoftwares.vmathebula.justpoetry.ui.search

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.Message
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoemRow
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoetRow
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.ScreenPadding
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SectionHeader

@Composable
fun SearchRoute(
    onPoemClick: (Long) -> Unit,
    onPoetClick: (String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SearchScreen(query, uiState, viewModel::setQuery, onPoemClick, onPoetClick)
}

@Composable
fun SearchScreen(
    query: String,
    uiState: SearchUiState,
    onQueryChange: (String) -> Unit,
    onPoemClick: (Long) -> Unit,
    onPoetClick: (String) -> Unit,
) {
    Scaffold(
        topBar = {
            Column(Modifier.statusBarsPadding()) {
                SearchField(query, onQueryChange)
                if (uiState.isSearching) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        },
    ) { innerPadding ->
        LazyColumn(
            Modifier
                .fillMaxWidth()
                .padding(innerPadding)
                .imePadding(),
        ) {
            if (uiState.term.isEmpty()) {
                item {
                    Message(
                        title = stringResource(R.string.search_prompt_title),
                        body = stringResource(R.string.search_prompt_body),
                    )
                }
            }
            if (uiState.isOffline) {
                item {
                    Text(
                        stringResource(R.string.search_offline),
                        Modifier.padding(horizontal = ScreenPadding, vertical = 12.dp),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (uiState.hasNoResults) {
                item {
                    Message(
                        title = stringResource(R.string.search_empty_title),
                        body = stringResource(R.string.search_empty_body),
                    )
                }
            }
            if (uiState.poets.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.poets)) }
                items(uiState.poets, key = { it.name }) { poet ->
                    PoetRow(poet, onClick = { onPoetClick(poet.name) })
                }
            }
            if (uiState.poems.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.poems)) }
                items(uiState.poems, key = { it.id }) { poem ->
                    PoemRow(poem, onClick = { onPoemClick(poem.id) })
                }
            }
        }
    }
}

@Composable
private fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    val focusManager = LocalFocusManager.current
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        placeholder = { Text(stringResource(R.string.search_hint)) },
        leadingIcon = { Icon(painterResource(R.drawable.ic_search), contentDescription = null) },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(painterResource(R.drawable.ic_clear), stringResource(R.string.clear_search))
                }
            }
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
        singleLine = true,
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
        ),
    )
}
