package com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.Appearance
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poem
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.BundledPoemText
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.Reading
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.toShare
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.Message
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoetMedallion
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SaveButton
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.listen.rememberPoemPlayer
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.listen.toListening
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.share.PoemToShare
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.share.ShareSheet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.share.toPictures
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.VerseSpacing
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.poemTextStyle

@Composable
fun ReaderRoute(
    onBack: () -> Unit,
    onPoetClick: (String) -> Unit,
    viewModel: ReaderViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    ReaderScreen(
        uiState = uiState,
        onBack = onBack,
        onPoetClick = onPoetClick,
        onRetry = viewModel::download,
        onFavouriteChange = viewModel::setFavourite,
        onPositionChange = viewModel::setPosition,
        onTextScaleChange = viewModel::setTextScale,
        onAppearanceChange = viewModel::setAppearance,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    uiState: ReaderUiState,
    onBack: () -> Unit,
    onPoetClick: (String) -> Unit,
    onRetry: () -> Unit,
    onFavouriteChange: (Boolean) -> Unit,
    onPositionChange: (Int?) -> Unit,
    onTextScaleChange: (Float) -> Unit,
    onAppearanceChange: (Appearance) -> Unit,
) {
    var showOptions by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    var showShare by rememberSaveable { mutableStateOf(false) }
    var reading by rememberSaveable { mutableStateOf(Reading.Both) }
    val poem = uiState.poem
    val bundledPoem = uiState.bundledPoem
    val isReady = poem?.lines != null
    // Keyed so that the saved position applies once the poem has loaded.
    val listState = key(isReady) {
        rememberLazyListState(initialFirstVisibleItemIndex = poem?.position ?: 0)
    }
    val player = rememberPoemPlayer()
    val listening = when {
        bundledPoem != null -> remember(bundledPoem, reading) { bundledPoem.toListening(reading) }
        isReady -> remember(poem.lines) { poem.toListening() }
        else -> null
    }
    if (isReady) {
        LifecycleStartEffect(listState) {
            onStopOrDispose { onPositionChange(listState.unfinishedPosition()) }
        }
    }
    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {},
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_back), stringResource(R.string.back))
                    }
                },
                actions = {
                    if (listening != null && player.canPlay(listening)) {
                        ListenButton(
                            isPlaying = player.isPlaying,
                            onPlay = {
                                val firstLine = if (bundledPoem == null) listState.firstVisibleItemIndex - 1 else 0
                                player.play(listening.from(firstLine))
                            },
                            onStop = player::stop,
                        )
                    }
                    IconButton(onClick = { showOptions = true }) {
                        Icon(
                            painterResource(R.drawable.ic_text_size),
                            stringResource(R.string.reading_options),
                        )
                    }
                    if (poem != null) PoemActions(poem, onShare = { showShare = true }, onFavouriteChange)
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            when {
                bundledPoem != null -> BundledPoemText(
                    bundledPoem,
                    reading,
                    onReadingChange = {
                        player.stop()
                        reading = it
                    },
                    uiState.settings.textScale,
                    listState,
                    onPoetClick = poem?.poet?.takeIf { it.biography != null }?.let { { onPoetClick(it.name) } },
                )
                poem?.lines != null ->
                    PoemText(poem, poem.lines, uiState.settings.textScale, listState, onPoetClick)
                uiState.hasFailed -> Message(stringResource(R.string.poem_failed), onRetry = onRetry)
                else -> CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
        }
    }
    if (showOptions) {
        ModalBottomSheet(onDismissRequest = { showOptions = false }) {
            ReadingOptions(uiState.settings, onTextScaleChange, onAppearanceChange)
        }
    }
    if (showShare && poem?.lines != null) {
        val toShare = remember(poem.id, reading) {
            bundledPoem?.toShare(reading, listState.firstVisibleItemIndex)
                ?: PoemToShare(
                    title = poem.title,
                    poet = poem.poet.displayName,
                    lines = poem.lines,
                    pictures = poem.lines.toPictures(),
                    firstLine = (listState.firstVisibleItemIndex - 1).coerceAtLeast(0),
                )
        }
        ShareSheet(toShare, onDismiss = { showShare = false })
    }
}

/** Null at the very start and once the end has been seen, when there is nothing to come back to. */
private fun LazyListState.unfinishedPosition(): Int? {
    val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: return null
    val isFinished = lastVisible >= layoutInfo.totalItemsCount - 2
    return firstVisibleItemIndex.takeIf { it > 0 && !isFinished }
}

@Composable
private fun ListenButton(isPlaying: Boolean, onPlay: () -> Unit, onStop: () -> Unit) {
    IconButton(onClick = if (isPlaying) onStop else onPlay) {
        Icon(
            painterResource(if (isPlaying) R.drawable.ic_stop else R.drawable.ic_listen),
            stringResource(if (isPlaying) R.string.stop_listening else R.string.listen),
        )
    }
}

@Composable
private fun PoemActions(poem: Poem, onShare: () -> Unit, onFavouriteChange: (Boolean) -> Unit) {
    if (poem.lines != null) {
        IconButton(onClick = onShare) {
            Icon(painterResource(R.drawable.ic_share), stringResource(R.string.share_poem))
        }
    }
    SaveButton(
        isSaved = poem.isFavourite,
        onSavedChange = onFavouriteChange,
        label = stringResource(if (poem.isFavourite) R.string.unsave_poem else R.string.save_poem),
    )
}

/** One lazy item per line, because Paradise Lost runs to over a thousand of them per book. */
@Composable
private fun PoemText(
    poem: Poem,
    lines: List<String>,
    textScale: Float,
    listState: LazyListState,
    onPoetClick: (String) -> Unit,
) {
    val style = poemTextStyle(textScale)
    LazyColumn(
        Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        state = listState,
    ) {
        item {
            Text(
                poem.title,
                Modifier
                    .padding(top = 8.dp)
                    .semantics { heading() },
                style = MaterialTheme.typography.headlineLarge,
            )
            Row(
                Modifier
                    .padding(top = 12.dp, bottom = 28.dp)
                    .clip(CircleShape)
                    .clickable { onPoetClick(poem.poet.name) }
                    .padding(end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PoetMedallion(poem.poet, 48.dp)
                Text(poem.poet.displayName, style = MaterialTheme.typography.titleMedium)
            }
        }
        items(lines) { line ->
            if (line.isBlank()) {
                Spacer(Modifier.height(20.dp * textScale))
            } else {
                Text(
                    poemLine(line),
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = VerseSpacing * textScale),
                    style = style,
                )
            }
        }
        item { Spacer(Modifier.height(64.dp)) }
    }
}
