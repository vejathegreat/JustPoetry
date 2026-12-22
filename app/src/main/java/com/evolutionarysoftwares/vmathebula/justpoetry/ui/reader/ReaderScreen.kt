package com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.Appearance
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.Settings
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poem
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.Message
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoetMedallion
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SaveButton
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
    onTextScaleChange: (Float) -> Unit,
    onAppearanceChange: (Appearance) -> Unit,
) {
    var showOptions by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val poem = uiState.poem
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
                    IconButton(onClick = { showOptions = true }) {
                        Icon(
                            painterResource(R.drawable.ic_text_size),
                            stringResource(R.string.reading_options),
                        )
                    }
                    if (poem != null) PoemActions(poem, onFavouriteChange)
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
                poem?.lines != null -> PoemText(poem, poem.lines, uiState.settings.textScale, onPoetClick)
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
}

@Composable
private fun PoemActions(poem: Poem, onFavouriteChange: (Boolean) -> Unit) {
    val context = LocalContext.current
    if (poem.lines != null) {
        IconButton(onClick = { context.share(poem, poem.lines) }) {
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
    onPoetClick: (String) -> Unit,
) {
    val style = poemTextStyle(textScale)
    LazyColumn(
        Modifier
            .widthIn(max = 640.dp)
            .fillMaxSize()
            .padding(horizontal = 24.dp),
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

@Composable
private fun ReadingOptions(
    settings: Settings,
    onTextScaleChange: (Float) -> Unit,
    onAppearanceChange: (Appearance) -> Unit,
) {
    val textSizeLabel = stringResource(R.string.text_size)
    Column(Modifier.padding(start = 24.dp, end = 24.dp, bottom = 32.dp)) {
        Text(textSizeLabel, style = MaterialTheme.typography.titleMedium)
        Slider(
            value = settings.textScale,
            onValueChange = onTextScaleChange,
            modifier = Modifier.semantics { contentDescription = textSizeLabel },
            valueRange = 0.8f..1.6f,
            steps = 7,
        )
        Text(
            stringResource(R.string.appearance),
            Modifier.padding(top = 16.dp, bottom = 8.dp),
            style = MaterialTheme.typography.titleMedium,
        )
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            Appearance.entries.forEachIndexed { index, appearance ->
                SegmentedButton(
                    selected = appearance == settings.appearance,
                    onClick = { onAppearanceChange(appearance) },
                    shape = SegmentedButtonDefaults.itemShape(index, Appearance.entries.size),
                ) {
                    Text(stringResource(appearance.label))
                }
            }
        }
    }
}

private val Appearance.label: Int
    get() = when (this) {
        Appearance.System -> R.string.appearance_system
        Appearance.Light -> R.string.appearance_light
        Appearance.Dark -> R.string.appearance_dark
    }

private fun Context.share(poem: Poem, lines: List<String>) {
    val text = buildString {
        appendLine(poem.title)
        appendLine(poem.poet.displayName)
        appendLine()
        lines.forEach(::appendLine)
    }
    val send = Intent(Intent.ACTION_SEND)
        .setType("text/plain")
        .putExtra(Intent.EXTRA_SUBJECT, poem.title)
        .putExtra(Intent.EXTRA_TEXT, text.trimEnd())
    startActivity(Intent.createChooser(send, null))
}
