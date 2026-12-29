package com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.evolutionarysoftwares.vmathebula.justpoetry.R
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.BundledPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.verses
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader.poemLine
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.share.PoemToShare
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.share.toPictures
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.VerseSpacing
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.theme.poemTextStyle

/** Which text to show when a poem has both. */
enum class Reading { Both, Original, English }

private val TwoColumnWidth = 600.dp

@Composable
fun BundledPoemText(
    poem: BundledPoem,
    reading: Reading,
    onReadingChange: (Reading) -> Unit,
    textScale: Float,
    listState: LazyListState,
    onPoetClick: (() -> Unit)?,
) {
    BoxWithConstraints(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        PoemContent(poem, reading, onReadingChange, textScale, listState, onPoetClick, maxWidth >= TwoColumnWidth)
    }
}

@Composable
private fun PoemContent(
    poem: BundledPoem,
    reading: Reading,
    onReadingChange: (Reading) -> Unit,
    textScale: Float,
    listState: LazyListState,
    onPoetClick: (() -> Unit)?,
    isWide: Boolean,
) {
    val hasBoth = poem.hasBoth
    val original = poem.original.takeUnless { hasBoth && reading == Reading.English }?.verses()
    val english = poem.english.takeUnless { hasBoth && reading == Reading.Original }?.verses()
    val isTwoColumn = isWide && original != null && english != null
    val englishStyle = poemTextStyle(textScale)
    val originalStyle =
        englishStyle.copy(localeList = poem.languageTag?.let { LocaleList(it) })

    LazyColumn(
        Modifier
            .widthIn(max = if (isTwoColumn) 1040.dp else 640.dp)
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        state = listState,
    ) {
        item { PoemHeader(poem, onPoetClick) }
        if (hasBoth) item { ReadingSwitch(poem.language, reading, onReadingChange) }
        itemsIndexed((original ?: english).orEmpty()) { index, verse ->
            when {
                original == null -> Verse(verse, englishStyle)
                english == null -> Verse(verse, originalStyle)
                isTwoColumn -> Row(horizontalArrangement = Arrangement.spacedBy(40.dp)) {
                    Verse(verse, originalStyle, Modifier.weight(1f))
                    Verse(english[index], englishStyle, Modifier.weight(1f))
                }
                else -> Column {
                    Verse(verse, originalStyle)
                    Verse(
                        english[index],
                        englishStyle.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                        Modifier.padding(start = 20.dp),
                    )
                }
            }
        }
        item { About(poem) }
    }
}

@Composable
private fun PoemHeader(poem: BundledPoem, onPoetClick: (() -> Unit)?) {
    Column(Modifier.padding(top = 8.dp, bottom = 24.dp)) {
        Text(
            poem.title,
            Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            poem.poet,
            Modifier
                .clickable(enabled = onPoetClick != null) { onPoetClick?.invoke() }
                .padding(top = 12.dp),
            style = MaterialTheme.typography.titleMedium,
            textDecoration = if (onPoetClick != null) TextDecoration.Underline else null,
        )
        Text(
            stringResource(R.string.poem_origin, poem.language, poem.region, poem.composed),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (poem.isExcerpt) {
            Text(
                stringResource(R.string.excerpt),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        poem.contentNote?.let {
            Text(
                it,
                Modifier.padding(top = 16.dp),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary,
            )
        }
    }
}

@Composable
private fun ReadingSwitch(language: String, reading: Reading, onReadingChange: (Reading) -> Unit) {
    SingleChoiceSegmentedButtonRow(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 28.dp),
    ) {
        Reading.entries.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == reading,
                onClick = { onReadingChange(option) },
                shape = SegmentedButtonDefaults.itemShape(index, Reading.entries.size),
                icon = {},
            ) {
                Text(
                    when (option) {
                        Reading.Both -> stringResource(R.string.reading_both)
                        Reading.Original -> language
                        Reading.English -> stringResource(R.string.reading_english)
                    },
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun Verse(lines: List<String>, style: TextStyle, modifier: Modifier = Modifier) {
    Column(
        modifier.padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(VerseSpacing),
    ) {
        lines.forEach { Text(poemLine(it), style = style) }
    }
}

@Composable
private fun About(poem: BundledPoem) {
    val uriHandler = LocalUriHandler.current
    Column(
        Modifier.padding(bottom = 48.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Text(
            stringResource(R.string.about_poem),
            Modifier
                .padding(top = 16.dp)
                .semantics { heading() },
            style = MaterialTheme.typography.titleLarge,
        )
        Text(poem.note, style = MaterialTheme.typography.bodyLarge)
        val small = MaterialTheme.typography.bodyMedium
        val muted = MaterialTheme.colorScheme.onSurfaceVariant
        poem.translator?.let {
            Text(stringResource(R.string.english_by, it), style = small, color = muted)
        }
        poem.recording?.let {
            Text(stringResource(R.string.read_aloud_by, it.reader), style = small, color = muted)
        }
        val source = with(poem.source) { listOfNotNull(title, by, year.toString(), pages) }
        Text(
            stringResource(R.string.poem_source, source.joinToString(", ")),
            style = small,
            color = muted,
        )
        Box {
            TextButton(onClick = { uriHandler.openUri(poem.source.url) }) {
                Text(stringResource(R.string.see_source))
            }
        }
    }
}

private val BundledPoem.hasBoth get() = original != null && english != null

/** Shares what is on screen: with both texts showing, the original and then the English. */
internal fun BundledPoem.toShare(reading: Reading, firstVisibleItem: Int): PoemToShare {
    val originalLines = original.takeUnless { hasBoth && reading == Reading.English }
    val englishLines = english.takeUnless { hasBoth && reading == Reading.Original }
    val lines = if (originalLines != null && englishLines != null) {
        originalLines + "" + englishLines
    } else {
        (originalLines ?: englishLines).orEmpty()
    }
    val versesPassed = firstVisibleItem - if (hasBoth) 2 else 1
    val firstLine = (originalLines ?: englishLines).orEmpty().verses()
        .take(versesPassed.coerceAtLeast(0))
        .sumOf { it.size + 1 }
    return PoemToShare(
        title = title,
        poet = poet,
        lines = lines,
        pictures = originalLines.orEmpty().toPictures() +
            englishLines.orEmpty().toPictures(credit = translator),
        firstLine = firstLine,
    )
}
