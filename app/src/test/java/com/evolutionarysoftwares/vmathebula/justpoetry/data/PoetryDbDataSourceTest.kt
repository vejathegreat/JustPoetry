package com.evolutionarysoftwares.vmathebula.justpoetry.data

import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbDataSource
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbException
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.TitleDto
import kotlinx.coroutines.test.runTest
import mockwebserver3.MockResponse
import mockwebserver3.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test

class PoetryDbDataSourceTest {

    private val server = MockWebServer()
    private lateinit var remote: PoetryDbDataSource

    @Before
    fun setUp() {
        server.start()
        remote = remoteFor(server)
    }

    @After
    fun tearDown() = server.close()

    @Test
    fun lineCountMayBeTextOrNumber() = runTest {
        respond("""[{"title":"A","linecount":"14"},{"title":"B","linecount":80}]""")

        assertEquals(listOf(TitleDto("A", 14), TitleDto("B", 80)), remote.titlesBy("Keats"))
    }

    @Test
    fun notFoundIsAnEmptyListEvenThoughTheStatusIs200() = runTest {
        respond("""{"status":404,"reason":"Not found"}""")

        assertEquals(emptyList<TitleDto>(), remote.titlesBy("Nobody"))
    }

    @Test
    fun otherErrorObjectsAreFailures() {
        respond("""{"status":"413","reason":"Too many"}""")

        assertThrows(PoetryDbException::class.java) { runTest { remote.titlesBy("Anyone") } }
    }

    @Test
    fun poemsAreRequestedByExactAuthorAndTitle() = runTest {
        respond("""[{"title":"Stanzas","lines":["one","two"]}]""")

        remote.poems("George Gordon, Lord Byron", "Why?")

        assertEquals(
            listOf("author,title", "George Gordon, Lord Byron:abs;Why?:abs"),
            server.takeRequest().url.pathSegments,
        )
    }

    @Test
    fun searchTermsCannotInjectQueryOperators() = runTest {
        respond("[]")

        remote.search("love;99:abs", limit = 5)

        assertEquals("love 99 abs;5", server.takeRequest().url.pathSegments[1])
    }

    private fun respond(body: String) = server.enqueue(MockResponse(body = body))
}
