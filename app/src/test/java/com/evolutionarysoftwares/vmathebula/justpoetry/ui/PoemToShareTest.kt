package com.evolutionarysoftwares.vmathebula.justpoetry.ui

import com.evolutionarysoftwares.vmathebula.justpoetry.ui.share.PoemToShare
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.share.toPictures
import org.junit.Assert.assertEquals
import org.junit.Test

class PoemToShareTest {

    @Test
    fun eachVerseIsOnePicture() {
        val pictures = listOf("", "a", "b", "", "", "c").toPictures()

        assertEquals(listOf(listOf("a", "b"), listOf("c")), pictures.map { it.lines })
        assertEquals(listOf(2, 5), pictures.map { it.lastLine })
    }

    @Test
    fun aSonnetStaysWholeAndLongerVersesSplitEvenly() {
        assertEquals(listOf(14), lines(14).toPictures().map { it.lines.size })
        assertEquals(listOf(8, 7), lines(15).toPictures().map { it.lines.size })
        assertEquals(lines(1000), lines(1000).toPictures().flatMap { it.lines })
    }

    @Test
    fun sharingStartsAtTheVerseOnScreen() {
        val text = listOf("a", "b", "", "c", "", "d")
        fun firstPicture(line: Int) = PoemToShare("", "", text, text.toPictures(), line).firstPicture

        assertEquals(listOf(0, 0, 1, 1, 2, 2, 0), (0..6).map(::firstPicture))
        assertEquals(0, PoemToShare("", "", emptyList(), emptyList()).firstPicture)
    }

    private fun lines(count: Int) = List(count) { "line $it" }
}
