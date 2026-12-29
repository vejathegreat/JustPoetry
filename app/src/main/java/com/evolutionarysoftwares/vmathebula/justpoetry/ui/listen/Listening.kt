package com.evolutionarysoftwares.vmathebula.justpoetry.ui.listen

import com.evolutionarysoftwares.vmathebula.justpoetry.domain.BundledPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poem
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.Reading
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader.poemLine
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.share.toPictures

/** What Listen plays: a person's [recordingUrl] if there is one, or else the device's voice. */
data class Listening(
    val verses: List<Verse>,
    val languageTag: String,
    val recordingUrl: String? = null,
) {
    data class Verse(val text: String, val lastLine: Int)

    /** Lets a book of Paradise Lost be picked up part way through. */
    fun from(line: Int) = copy(verses = verses.filter { it.lastLine >= line })
}

fun Poem.toListening() = Listening(
    verses = lines.orEmpty().toVerses(),
    languageTag = ENGLISH,
)

/** Follows the text on screen, preferring English when both show. Null for a language without a code. */
fun BundledPoem.toListening(reading: Reading): Listening? {
    val isOriginal = english == null || (original != null && reading == Reading.Original)
    val lines = if (isOriginal) original else english
    val tag = if (isOriginal) languageTag else ENGLISH
    return Listening(
        verses = lines.orEmpty().toVerses(),
        languageTag = tag ?: return null,
        recordingUrl = recording?.url.takeIf { isOriginal },
    )
}

/** Sharing already splits a poem into verses of a bearable length. */
private fun List<String>.toVerses() = toPictures().map { verse ->
    Listening.Verse(verse.lines.joinToString("\n") { poemLine(it).text }, verse.lastLine)
}

private const val ENGLISH = "en"
