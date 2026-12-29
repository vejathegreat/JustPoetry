package com.evolutionarysoftwares.vmathebula.justpoetry.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemCollection
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemSummary
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.CollectionCard
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.Message
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoemRow
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.PoetMedallion
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.ScreenPadding
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.component.SectionHeader
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader.poemLine
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.Gold
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.Ink
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.VerseSpacing
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.poemTextStyle
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun HomeRoute(
    onPoemClick: (Long) -> Unit,
    onPoetClick: (String) -> Unit,
    onCollectionClick: (PoemCollection) -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    LifecycleStartEffect(viewModel) {
        viewModel.refreshPoemOfTheDay()
        onStopOrDispose {}
    }
    HomeScreen(
        uiState,
        onPoemClick,
        onPoetClick,
        onCollectionClick,
        onRetry = viewModel::refreshPoemOfTheDay,
    )
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onPoemClick: (Long) -> Unit,
    onPoetClick: (String) -> Unit,
    onCollectionClick: (PoemCollection) -> Unit,
    onRetry: () -> Unit,
) {
    Scaffold { innerPadding ->
        // Padding the list itself keeps the dark card from sliding under the status bar's icons.
        LazyColumn(
            Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            item { Greeting(uiState.date) }
            uiState.continueReading?.let { poem ->
                item { ContinueReading(poem, onClick = { onPoemClick(poem.id) }) }
            }
            item { PoemOfTheDay(uiState.poemOfTheDay, onPoemClick, onRetry) }
            items(PoemCollection.entries) { collection ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CollectionCard(
                        collection,
                        onClick = { onCollectionClick(collection) },
                        Modifier
                            .padding(start = 12.dp, end = 12.dp, top = 12.dp)
                            .widthIn(max = 640.dp),
                    )
                }
            }
            if (uiState.poetsToMeet.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.poets_to_meet)) }
                item { PoetsToMeet(uiState.poetsToMeet, onPoetClick) }
            }
            if (uiState.savedPoems.isNotEmpty()) {
                item { SectionHeader(stringResource(R.string.saved_poems)) }
                items(uiState.savedPoems, key = { it.id }) { poem ->
                    PoemRow(poem, onClick = { onPoemClick(poem.id) })
                }
            }
            item {
                Text(
                    stringResource(R.string.sources),
                    Modifier.padding(horizontal = ScreenPadding, vertical = 32.dp),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun Greeting(date: LocalDate) {
    val locale = LocalConfiguration.current.locales[0]
    Column(Modifier.padding(horizontal = ScreenPadding, vertical = 16.dp)) {
        Text(
            DateTimeFormatter.ofPattern("EEEE d MMMM", locale).format(date),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            stringResource(R.string.app_name),
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.displaySmall,
        )
    }
}

@Composable
private fun ContinueReading(poem: PoemSummary, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Surface(
            onClick = onClick,
            modifier = Modifier
                .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
        ) {
            Row(
                Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PoetMedallion(poem.poet, 48.dp)
                Column {
                    Text(
                        stringResource(R.string.continue_reading),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                        poem.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun PoemOfTheDay(state: DailyPoem, onPoemClick: (Long) -> Unit, onRetry: () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Surface(
            Modifier
                .padding(horizontal = 12.dp)
                .widthIn(max = 640.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = if (state is DailyPoem.Failed) MaterialTheme.colorScheme.surfaceContainer else Ink,
            contentColor = if (state is DailyPoem.Failed) MaterialTheme.colorScheme.onSurface else Color.White,
        ) {
            when (state) {
                DailyPoem.Failed ->
                    Message(stringResource(R.string.poem_of_the_day_failed), onRetry = onRetry)
                DailyPoem.Loading ->
                    Box(Modifier.heightIn(min = 420.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Gold)
                    }
                is DailyPoem.Ready -> DailyPoemContent(state, onPoemClick)
            }
        }
    }
}

@Composable
private fun DailyPoemContent(state: DailyPoem.Ready, onPoemClick: (Long) -> Unit) {
    val (poem, opening) = state
    Column(
        Modifier
            .clickable { onPoemClick(poem.id) }
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PoetMedallion(poem.poet, 148.dp, ornate = true)
        Spacer(Modifier.height(20.dp))
        Text(
            stringResource(R.string.poem_of_the_day),
            style = MaterialTheme.typography.labelLarge,
            color = Gold,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            poem.title,
            style = MaterialTheme.typography.headlineMedium,
            textAlign = TextAlign.Center,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            // Some credits read as phrases, such as "Traditional", so "by" would jar.
            if (poem.bundledId == null) {
                stringResource(R.string.by_poet, poem.poet.displayName)
            } else {
                poem.poet.displayName
            },
            Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.75f),
        )
        Column(
            Modifier.padding(vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(VerseSpacing),
        ) {
            opening.forEach { line ->
                Text(poemLine(line), style = poemTextStyle(scale = 0.95f))
            }
        }
        Button(
            onClick = { onPoemClick(poem.id) },
            colors = ButtonDefaults.buttonColors(containerColor = Gold, contentColor = Ink),
        ) {
            Text(stringResource(R.string.read_the_poem))
        }
    }
}

@Composable
private fun PoetsToMeet(poets: List<Poet>, onPoetClick: (String) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        items(poets, key = { it.name }) { poet ->
            Column(
                Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onPoetClick(poet.name) }
                    .width(112.dp)
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                PoetMedallion(poet, 88.dp)
                Text(
                    poet.displayName,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
