package com.evolutionarysoftwares.vmathebula.justpoetry.ui

import com.evolutionarysoftwares.vmathebula.justpoetry.data.bundledPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.BundledPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.BundledPoem.Recording
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.collection.Reading
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.listen.Listening
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.listen.toListening
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ListeningTest {

    private val translated = bundledPoem("dis-al").copy(languageTag = "af")

    @Test
    fun theVoiceFollowsTheTextOnScreen() {
        assertEquals("en" to "it's the veld", translated.spoken(Reading.Both))
        assertEquals("en" to "it's the veld", translated.spoken(Reading.English))
        assertEquals("af" to "dis die veld", translated.spoken(Reading.Original))
    }

    @Test
    fun aLanguageWithoutACodeIsNotReadInTheWrongVoice() {
        assertNull(translated.copy(languageTag = null).toListening(Reading.Original))
    }

    @Test
    fun aRecordingBelongsToTheOriginalOnly() {
        val recorded = translated.copy(recording = Recording("A reader", "https://example.org/a.mp3"))

        assertEquals("https://example.org/a.mp3", recorded.toListening(Reading.Original)?.recordingUrl)
        assertNull(recorded.toListening(Reading.English)?.recordingUrl)
    }

    @Test
    fun aLongPoemIsReadFromTheVerseOnScreenWithoutItsMarkup() {
        val poem = Poem(1, "Title", Poet("Poet"), listOf("one", "", "  _two_", "three"), false)

        assertEquals(listOf("one", "two\nthree"), poem.toListening().verses.map(Listening.Verse::text))
        assertEquals(listOf("two\nthree"), poem.toListening().from(line = 3).verses.map(Listening.Verse::text))
    }

    private fun BundledPoem.spoken(reading: Reading) =
        toListening(reading)?.let { it.languageTag to it.verses.single().text }
}
