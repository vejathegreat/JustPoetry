package com.evolutionarysoftwares.vmathebula.justpoetry.ui.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemSummary
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet

val ScreenPadding = 20.dp

@Composable
fun SectionHeader(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text,
        modifier = modifier
            .padding(start = ScreenPadding, end = ScreenPadding, top = 28.dp, bottom = 8.dp)
            .semantics { heading() },
        style = MaterialTheme.typography.titleLarge,
    )
}

@Composable
fun PoemRow(
    poem: PoemSummary,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    showPoet: Boolean = true,
) {
    Column(modifier.clickable(onClick = onClick)) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = ScreenPadding, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (showPoet) PoetMedallion(poem.poet, 48.dp)
            Column(Modifier.weight(1f)) {
                Text(
                    poem.title,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = if (showPoet) poem.poet.displayName else lineCount(poem.lineCount),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (poem.isFavourite) SavedMark()
        }
        HorizontalDivider(
            Modifier.padding(horizontal = ScreenPadding),
            color = MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
fun PoetRow(poet: Poet, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = ScreenPadding, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PoetMedallion(poet, 56.dp)
        Column(Modifier.weight(1f)) {
            Text(poet.displayName, style = MaterialTheme.typography.titleMedium)
            poet.description?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        if (poet.isFavourite) SavedMark()
    }
}

@Composable
internal fun SavedMark() {
    Icon(
        painterResource(R.drawable.ic_favourite_filled),
        contentDescription = stringResource(R.string.tab_saved),
        modifier = Modifier.size(16.dp),
        tint = MaterialTheme.colorScheme.secondary,
    )
}

@Composable
fun lineCount(count: Int): String = pluralStringResource(R.plurals.line_count, count, count)

/** An empty or failed state. Pass [onRetry] only when trying again could help. */
@Composable
fun Message(
    body: String,
    modifier: Modifier = Modifier,
    title: String? = null,
    onRetry: (() -> Unit)? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 40.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        title?.let { Text(it, style = MaterialTheme.typography.headlineSmall) }
        Text(
            body,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        onRetry?.let { Button(onClick = it) { Text(stringResource(R.string.try_again)) } }
    }
}
