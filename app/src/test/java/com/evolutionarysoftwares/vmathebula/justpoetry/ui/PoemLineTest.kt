package com.evolutionarysoftwares.vmathebula.justpoetry.ui

import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.em
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.reader.poemLine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PoemLineTest {

    @Test
    fun leadingSpacesBecomeAnIndent() {
        val line = poemLine("    So long lives this")

        assertEquals("So long lives this", line.text)
        assertEquals(2.em, line.paragraphStyles.single().item.textIndent?.firstLine)
    }

    @Test
    fun wrappedTextHangsBeyondTheIndent() {
        val indent = poemLine("  word").paragraphStyles.single().item.textIndent!!

        assertTrue(indent.restLine.value > indent.firstLine.value)
    }

    @Test
    fun underscoresBecomeItalics() {
        val line = poemLine("It was _his_ own")

        assertEquals("It was his own", line.text)
        val italic = line.spanStyles.single { it.item.fontStyle == FontStyle.Italic }
        assertEquals("his", line.text.substring(italic.start, italic.end))
    }

    @Test
    fun anUnpairedUnderscoreIsLeftAlone() {
        assertEquals("a _b", poemLine("a _b").text)
    }
}
