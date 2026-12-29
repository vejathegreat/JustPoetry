package com.evolutionarysoftwares.vmathebula.justpoetry.ui

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoetRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemSummary
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.ui.search.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {

    private val poems = FakePoems()
    private val viewModel by lazy { SearchViewModel(SavedStateHandle(), poems, FakePoets()) }

    @Before
    fun setUp() = Dispatchers.setMain(StandardTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun typingQuicklySendsOneRequest() = runTest {
        viewModel.uiState.test {
            listOf("ke", "kea", "keat", "keats").forEach {
                viewModel.setQuery(it)
                testScheduler.advanceTimeBy(100)
            }
            advanceUntilIdle()

            assertEquals(listOf("keats"), poems.requests)
            assertEquals(listOf("John Keats"), expectMostRecentItem().poets.map { it.name })
        }
    }

    @Test
    fun storedPoemsAreStillFoundOffline() = runTest {
        poems.stored = listOf(PoemSummary(1, "Ode", Poet("John Keats"), 10, false))
        poems.isOnline = false
        viewModel.uiState.test {
            viewModel.setQuery("ode")
            advanceUntilIdle()

            val state = expectMostRecentItem()
            assertTrue(state.isOffline)
            assertFalse(state.isSearching)
            assertEquals(listOf("Ode"), state.poems.map { it.title })
        }
    }

    @Test
    fun aSingleLetterDoesNotSearch() = runTest {
        viewModel.uiState.test {
            viewModel.setQuery("o ")
            advanceUntilIdle()

            assertEquals(emptyList<String>(), poems.requests)
            assertEquals("", expectMostRecentItem().term)
        }
    }

    private class FakePoets : PoetRepository {
        override fun observePoets() = flowOf(listOf(Poet("John Keats"), Poet("Emily Dickinson")))
        override fun observePoet(name: String) = flowOf(Poet(name))
        override suspend fun refreshPoets() = Result.success(Unit)
        override suspend fun setFavourite(name: String, isFavourite: Boolean) = Unit
    }

    private class FakePoems : PoemRepository {
        val requests = mutableListOf<String>()
        var stored = emptyList<PoemSummary>()
        var isOnline = true

        override suspend fun searchStored(query: String) = stored
        override suspend fun fetchMatches(query: String): Result<Unit> {
            requests += query
            return if (isOnline) Result.success(Unit) else Result.failure(IOException())
        }

        override fun observePoemsBy(author: String): Flow<List<PoemSummary>> = flowOf(emptyList())
        override fun observeFavourites(): Flow<List<PoemSummary>> = flowOf(emptyList())
        override fun observeAfricanPoems(): Flow<List<PoemSummary>> = flowOf(emptyList())
        override fun observeContinueReading() = flowOf(null)
        override suspend fun setPosition(id: Long, position: Int?) = Unit
        override fun observePoem(id: Long) = flowOf(null)
        override fun observePoemOfTheDay(date: LocalDate) = flowOf(null)
        override suspend fun refreshPoemsBy(author: String) = Result.success(Unit)
        override suspend fun downloadPoem(id: Long) = Result.success(Unit)
        override suspend fun preparePoemOfTheDay(date: LocalDate) = Result.success(Unit)
        override suspend fun setFavourite(id: Long, isFavourite: Boolean) = Unit
    }
}
