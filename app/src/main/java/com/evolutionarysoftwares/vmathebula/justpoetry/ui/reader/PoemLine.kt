package com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.em

private const val EM_PER_SPACE = 0.5f
private const val HANGING_INDENT_EM = 2f
private const val MAX_INDENT_EM = 5f
private val Emphasis = Regex("_([^_]+)_")

/**
 * Typesets one line of verse from PoetryDB's plain text: leading spaces become an indent,
 * _underscores_ become italics, and a line too long for the screen continues further in,
 * so that it can't be mistaken for the poet starting a new line.
 */
fun poemLine(raw: String): AnnotatedString {
    val text = raw.trim()
    val spaces = raw.length - raw.trimStart().length
    val indent = (spaces * EM_PER_SPACE).coerceAtMost(MAX_INDENT_EM)
    val textIndent = TextIndent(firstLine = indent.em, restLine = (indent + HANGING_INDENT_EM).em)
    return buildAnnotatedString {
        withStyle(ParagraphStyle(textIndent = textIndent)) {
            var end = 0
            Emphasis.findAll(text).forEach { match ->
                append(text.substring(end, match.range.first))
                withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(match.groupValues[1]) }
                end = match.range.last + 1
            }
            append(text.substring(end))
        }
    }
}
