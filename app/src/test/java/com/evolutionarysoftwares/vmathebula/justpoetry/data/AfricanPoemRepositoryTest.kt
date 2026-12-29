package com.evolutionarysoftwares.vmathebula.justpoetry.data

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.AssetAfricanPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.verses
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/** Reads the collection that really ships, so a slip in the file fails the build. */
@RunWith(AndroidJUnit4::class)
class AfricanPoemRepositoryTest {

    private val repository = AssetAfricanPoemRepository(
        ApplicationProvider.getApplicationContext(),
        Json { ignoreUnknownKeys = true },
        Dispatchers.Unconfined,
    )

    @Test
    fun everyPoemHasATextAndASourceOldEnoughToUse() = runTest {
        val poems = repository.poems()
        assertEquals(20, poems.map { it.id }.distinct().size)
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
    fun poemsAreFoundById() = runTest {
        assertEquals("The Broken String", repository.poem("broken-string")?.title)
        assertNull(repository.poem("missing"))
    }
}
