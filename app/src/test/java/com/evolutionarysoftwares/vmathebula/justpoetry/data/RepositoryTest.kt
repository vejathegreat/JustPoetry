package com.evolutionarysoftwares.vmathebula.justpoetry.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.JustPoetryDatabase
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.OfflineFirstPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.OfflineFirstPoetRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import mockwebserver3.Dispatcher
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import mockwebserver3.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset

/** Exercises the repositories against a real database and a real HTTP server. */
@RunWith(AndroidJUnit4::class)
class RepositoryTest {

    private val today = LocalDate.of(2026, 12, 22) // Not one of the days that feature a bundled poem.
    private val responses = mutableMapOf<String, String>()
    private val server = MockWebServer().apply {
        dispatcher = object : Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse =
                responses[request.url.pathSegments.first()]?.let { MockResponse(body = it) }
                    ?: MockResponse(code = 503)
        }
    }
    private lateinit var database: JustPoetryDatabase
    private lateinit var catalog: FakePoetCatalog
    private lateinit var poets: OfflineFirstPoetRepository
    private lateinit var poems: OfflineFirstPoemRepository
    private val bundledPoems = FakeBundledPoems()
    private val clock = SteppingClock()

    @Before
    fun setUp() {
        server.start()
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            JustPoetryDatabase::class.java,
        ).build()
        val catalog = FakePoetCatalog("Keats", "Byron").also { catalog = it }
        val remote = remoteFor(server)
        poets = OfflineFirstPoetRepository(database.poetDao(), catalog, remote, Dispatchers.IO)
        poems = OfflineFirstPoemRepository(
            database.poemDao(),
            catalog,
            remote,
            bundledPoems,
            clock,
            Dispatchers.IO,
        )
    }

    @After
    fun tearDown() {
        database.close()
        server.close()
    }

    @Test
    fun poetsAreListedOnAnOfflineFirstLaunch() = runBlocking {
        assertTrue(poets.refreshPoets().isFailure)

        assertEquals(listOf("Byron", "Keats"), poets.observePoets().first().map { it.name })
    }

    @Test
    fun refreshingPoetsNeverDuplicatesThemOrLosesAFavourite() = runBlocking {
        poets.refreshPoets()
        poets.setFavourite("Keats", true)
        responses["author"] = """{"authors":["Keats","Shelley"]}"""

        repeat(2) { poets.refreshPoets() }

        assertEquals(
            listOf("Keats" to true, "Shelley" to false),
            poets.observePoets().first().map { it.name to it.isFavourite },
        )
    }

    @Test
    fun poetsWhosePoemsShipWithTheAppStayListed() = runBlocking {
        catalog.bundledNames = listOf("Byron")
        responses["author"] = """{"authors":["Keats"]}"""

        poets.refreshPoets()

        assertEquals(listOf("Byron", "Keats"), poets.observePoets().first().map { it.name })
    }

    @Test
    fun aPoetsPageIncludesPoemsThatShipWithTheApp() = runBlocking {
        bundledPoems.poems = listOf(bundledPoem("dis-al", "Dis al"))

        val page = poems.observePoemsBy("Jan F. E. Celliers").first { it.isNotEmpty() }

        assertEquals("Dis al", page.single().title)
    }

    @Test
    fun poemsSharingATitleKeepTheirOwnText() = runBlocking {
        responses["author"] =
            """[{"title":"Stanzas","linecount":"1"},{"title":"Stanzas","linecount":"2"}]"""
        responses["author,title"] = """[{"lines":["first"]},{"lines":["second","poem"]}]"""
        poems.refreshPoemsBy("Byron")

        val (first, second) = poems.observePoemsBy("Byron").first()
        poems.downloadPoem(first.id)
        poems.downloadPoem(second.id)

        assertEquals(listOf("first"), poems.observePoem(first.id).first()?.lines)
        assertEquals(listOf("second", "poem"), poems.observePoem(second.id).first()?.lines)
    }

    @Test
    fun aDownloadedPoemSurvivesARefreshAndIsReadableOffline() = runBlocking {
        responses["author"] = """[{"title":"Ode","linecount":"1"}]"""
        responses["author,title"] = """[{"lines":["line"]}]"""
        poems.refreshPoemsBy("Keats")
        val id = poems.observePoemsBy("Keats").first().single().id
        poems.downloadPoem(id)
        poems.setFavourite(id, true)
        poems.refreshPoemsBy("Keats")
        responses.clear()

        assertTrue(poems.downloadPoem(id).isSuccess)
        assertEquals(listOf("line"), poems.observePoem(id).first()?.lines)
        assertEquals(id, poems.observeFavourites().first().single().id)
    }

    @Test
    fun thePoemOfTheDayStaysTheSameAllDay() = runBlocking {
        responses["random,linecount"] = """[{"author":"Keats","title":"Ode","linecount":"14"}]"""
        responses["author,title"] = """[{"lines":["line"]}]"""
        poems.preparePoemOfTheDay(today)
        responses["random,linecount"] = """[{"author":"Byron","title":"Other","linecount":"14"}]"""
        poems.preparePoemOfTheDay(today)

        assertEquals("Ode", poems.observePoemOfTheDay(today).first()?.title)
        assertNull(poems.observePoemOfTheDay(today.plusDays(1)).first())
    }

    @Test
    fun thePoemOfTheDayFallsBackToAStoredPoemOffline() = runBlocking {
        assertTrue(poems.preparePoemOfTheDay(today).isFailure)
        responses["author"] = """[{"title":"Ode","linecount":"14"}]"""
        responses["author,title"] = """[{"lines":["line"]}]"""
        poems.refreshPoemsBy("Keats")
        poems.downloadPoem(poems.observePoemsBy("Keats").first().single().id)
        responses.clear()

        assertTrue(poems.preparePoemOfTheDay(today).isSuccess)
        assertEquals("Ode", poems.observePoemOfTheDay(today).first()?.title)
    }

    @Test
    fun searchTreatsWildcardsLiterally() = runBlocking {
        responses["title,poemcount"] =
            """[{"author":"Keats","title":"To Autumn","linecount":"33"}]"""
        poems.fetchMatches("autumn")

        assertEquals(1, poems.searchStored("AUTUMN").size)
        assertEquals(0, poems.searchStored("%").size)
    }

    @Test
    fun bundledPoemsAreFoundByTitlePoetAndLanguageAndCanBeSavedOffline() = runBlocking {
        bundledPoems.poems = listOf(bundledPoem("dis-al", "Dis al"), bundledPoem("winternag", "Winternag"))

        assertEquals(listOf("dis-al"), poems.searchStored("dis").map { it.bundledId })
        assertEquals(2, poems.searchStored("celliers").size)
        assertEquals(2, poems.searchStored("afrikaans").size)
        assertEquals(0, poems.searchStored("swahili").size)

        poems.setFavourite(poems.searchStored("winternag").single().id, true)
        assertEquals("Winternag", poems.observeFavourites().first().single().title)
    }

    @Test
    fun correctingABundledPoemKeepsItSaved() = runBlocking {
        bundledPoems.poems = listOf(bundledPoem("dis-al", "Dis all"))
        val id = poems.searchStored("dis").single().id
        poems.setFavourite(id, true)

        bundledPoems.poems = listOf(bundledPoem("dis-al", "Dis al"))
        setUpAgain()

        val poem = poems.observeBundledPoems().first { it.isNotEmpty() }.single()
        assertEquals(id, poem.id)
        assertEquals("Dis al", poem.title)
        assertTrue(poem.isFavourite)
    }

    @Test
    fun everyThirdDayFeaturesABundledPoemWithoutAWarning() = runBlocking {
        responses["random,linecount"] = """[{"author":"Keats","title":"Ode","linecount":"14"}]"""
        responses["author,title"] = """[{"lines":["line"]}]"""
        bundledPoems.poems = listOf(
            bundledPoem("one"),
            bundledPoem("two"),
            bundledPoem("death").copy(contentNote = "Take care"),
        )

        val week = (0L..11L).map { offset ->
            val day = today.plusDays(offset)
            poems.preparePoemOfTheDay(day)
            poems.observePoemOfTheDay(day).first()?.bundledId
        }

        assertEquals(4, week.count { it != null })
        assertEquals(setOf("one", "two"), week.filterNotNull().toSet())
    }

    @Test
    fun anOfflineFirstLaunchStillHasAPoemOfTheDay() = runBlocking {
        bundledPoems.poems = listOf(bundledPoem("dis-al"))

        assertTrue(poems.preparePoemOfTheDay(today).isSuccess)
        assertEquals("dis-al", poems.observePoemOfTheDay(today).first()?.bundledId)
    }

    @Test
    fun theLastUnfinishedPoemIsOfferedUntilItIsFinished() = runBlocking {
        bundledPoems.poems = listOf(bundledPoem("one"), bundledPoem("two"))
        val (one, two) = poems.observeBundledPoems().first { it.isNotEmpty() }
        assertNull(poems.observeContinueReading().first())

        poems.setPosition(one.id, 5)
        poems.setPosition(two.id, 9)
        assertEquals(two.id, poems.observeContinueReading().first()?.id)
        assertEquals(9, poems.observePoem(two.id).first()?.position)

        poems.setPosition(two.id, null)
        assertEquals(one.id, poems.observeContinueReading().first()?.id)
    }

    /** A new process: nothing in memory, the same database. */
    private fun setUpAgain() {
        poems = OfflineFirstPoemRepository(
            database.poemDao(),
            FakePoetCatalog(),
            remoteFor(server),
            bundledPoems,
            clock,
            Dispatchers.IO,
        )
    }

    private class SteppingClock : Clock() {
        private var now = 0L
        override fun instant(): Instant = Instant.ofEpochMilli(++now)
        override fun getZone(): ZoneId = ZoneOffset.UTC
        override fun withZone(zone: ZoneId) = this
    }
}
