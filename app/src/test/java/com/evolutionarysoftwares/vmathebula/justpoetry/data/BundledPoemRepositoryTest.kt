package com.evolutionarysoftwares.vmathebula.justpoetry.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.AssetBundledPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.catalog.AssetPoetCatalog
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemCollection.AfricanVoices
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemCollection.BlackVoices
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.verses
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Reads the collection that really ships, so a slip in the file fails the build. */
@RunWith(AndroidJUnit4::class)
class BundledPoemRepositoryTest {

    private val repository = AssetBundledPoemRepository(
        ApplicationProvider.getApplicationContext(),
        Json { ignoreUnknownKeys = true },
        Dispatchers.Unconfined,
    )

    @Test
    fun everyPoemHasATextAndASourceOldEnoughToUse() = runTest {
        val poems = repository.poems()
        assertEquals(mapOf(AfricanVoices to 20, BlackVoices to 15), poems.groupingBy { it.collection }.eachCount())
        assertEquals(35, poems.map { it.id }.distinct().size)
        poems.forEach {
            assertTrue(it.id, !(it.original ?: it.english).isNullOrEmpty())
            assertTrue(it.id, it.source.year < 1931)
            assertTrue(it.id, it.source.url.startsWith("https://"))
        }
    }

    @Test
    fun everyVerseHasAMatchingTranslation() = runTest {
        val translated = repository.poems().filter { it.original != null && it.english != null }
        assertEquals(12, translated.size)
        translated.forEach {
            assertEquals(it.id, it.original!!.verses().size, it.english!!.verses().size)
        }
    }

    @Test
    fun recordingsAreOfEnglishOriginalsAndSecure() = runTest {
        val recorded = repository.poems().filter { it.recording != null }
        assertEquals(10, recorded.size)
        recorded.forEach {
            assertEquals(it.id, "en", it.languageTag)
            assertTrue(it.id, it.recording!!.url.startsWith("https://"))
        }
    }

    @Test
    fun everyPoetOfBlackVoicesHasABiography() = runTest {
        val catalog = AssetPoetCatalog(ApplicationProvider.getApplicationContext(), Json { ignoreUnknownKeys = true })
        repository.poems().filter { it.collection == BlackVoices }.forEach {
            assertNotNull(it.poet, catalog.poet(it.poet).biography)
        }
    }

    @Test
    fun modernPoetsLinkSecurely() = runTest {
        repository.modernPoets().also { assertTrue(it.isNotEmpty()) }
            .forEach { assertTrue(it.name, it.url.startsWith("https://")) }
    }

    @Test
    fun everyFilmCanBeFoundByItsId() = runTest {
        val films = repository.modernPoets().mapNotNull { it.film }
        assertEquals(29, films.map { it.youtubeId }.distinct().size)
        films.forEach { assertTrue(it.title, it.youtubeId.matches(Regex("[\\w-]{11}"))) }
    }

    @Test
    fun poemsAreFoundById() = runTest {
        assertEquals("The Broken String", repository.poem("broken-string")?.title)
        assertNull(repository.poem("missing"))
    }
}
