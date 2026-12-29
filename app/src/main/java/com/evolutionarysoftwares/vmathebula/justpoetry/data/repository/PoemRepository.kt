package com.evolutionarysoftwares.vmathebula.justpoetry.data.repository

import com.evolutionarysoftwares.vmathebula.justpoetry.data.catalog.PoetCatalog
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.DailyPoemEntity
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.PoemDao
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.PoemEntity
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.PoemRow
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoemHeaderDto
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbDataSource
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbException
import com.evolutionarysoftwares.vmathebula.justpoetry.di.IoDispatcher
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemSummary
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.Clock
import java.time.LocalDate
import javax.inject.Inject
import kotlin.random.Random

interface PoemRepository {
    fun observePoemsBy(author: String): Flow<List<PoemSummary>>
    fun observeFavourites(): Flow<List<PoemSummary>>
    fun observeBundledPoems(): Flow<List<PoemSummary>>

    /** The poem most recently left unfinished. */
    fun observeContinueReading(): Flow<PoemSummary?>
    fun observePoem(id: Long): Flow<Poem?>
    fun observePoemOfTheDay(date: LocalDate): Flow<Poem?>

    suspend fun refreshPoemsBy(author: String): Result<Unit>

    /** Fetches the text of a poem unless it is already stored. */
    suspend fun downloadPoem(id: Long): Result<Unit>
    suspend fun preparePoemOfTheDay(date: LocalDate): Result<Unit>

    /** Poems on the device whose title contains [query], or bundled poems by poet or language. */
    suspend fun searchStored(query: String): List<PoemSummary>

    /** Asks PoetryDB for more matches and stores them for [searchStored] to find. */
    suspend fun fetchMatches(query: String): Result<Unit>
    suspend fun setFavourite(id: Long, isFavourite: Boolean)

    /** Remembers where the reader stopped, or forgets it when [position] is null. */
    suspend fun setPosition(id: Long, position: Int?)
}

class OfflineFirstPoemRepository @Inject constructor(
    private val poemDao: PoemDao,
    private val catalog: PoetCatalog,
    private val remote: PoetryDbDataSource,
    private val bundledPoems: BundledPoemRepository,
    private val clock: Clock,
    @param:IoDispatcher private val io: CoroutineDispatcher,
) : PoemRepository {

    private val bundledPoemsLock = Mutex()
    private var areBundledPoemsStored = false

    /** The app and its widget may both ask for today's poem at once; they must agree on it. */
    private val dailyLock = Mutex()

    override fun observePoemsBy(author: String): Flow<List<PoemSummary>> =
        poemDao.observeByAuthor(author)
            .map { it.toSummaries() }
            .onStart { storeBundledPoems() }
            .flowOn(io)

    override fun observeFavourites(): Flow<List<PoemSummary>> =
        poemDao.observeFavourites().map { it.toSummaries() }.flowOn(io)

    override fun observeBundledPoems(): Flow<List<PoemSummary>> =
        poemDao.observeBundled()
            .map { it.toSummaries() }
            .onStart { storeBundledPoems() }
            .flowOn(io)

    override fun observeContinueReading(): Flow<PoemSummary?> =
        poemDao.observeLastUnfinished().map { listOfNotNull(it).toSummaries().firstOrNull() }.flowOn(io)

    override fun observePoem(id: Long): Flow<Poem?> =
        poemDao.observe(id).map { it?.toPoem() }.flowOn(io)

    override fun observePoemOfTheDay(date: LocalDate): Flow<Poem?> =
        poemDao.observeDaily(date.toEpochDay()).map { it?.toPoem() }.flowOn(io)

    override suspend fun refreshPoemsBy(author: String): Result<Unit> = withContext(io) {
        remoteResult {
            store(remote.titlesBy(author).map { PoemHeaderDto(author, it.title, it.lineCount) })
        }
    }

    override suspend fun downloadPoem(id: Long): Result<Unit> = withContext(io) {
        remoteResult { download(id) }
    }

    override suspend fun preparePoemOfTheDay(date: LocalDate): Result<Unit> = withContext(io) {
        val day = date.toEpochDay()
        dailyLock.withLock {
            remoteResult {
                val id = poemDao.findDailyId(day)
                    ?: pickPoem(day).also { poemDao.setDaily(DailyPoemEntity(day, it)) }
                download(id)
            }.recoverCatching { failure ->
                val stored = poemDao.findRandomDownloadedId(DAILY_LINES.last)
                    ?: pickBundledPoem(day)
                    ?: throw failure
                poemDao.setDaily(DailyPoemEntity(day, stored))
            }
        }
    }

    override suspend fun searchStored(query: String): List<PoemSummary> = withContext(io) {
        storeBundledPoems()
        val term = query.trim()
        val bundledIds = bundledPoems.poems()
            .filter { listOf(it.poet, it.language, it.region).any { text -> text.contains(term, true) } }
            .map { it.id }
        poemDao.search(term, bundledIds, SEARCH_LIMIT).toSummaries()
    }

    override suspend fun fetchMatches(query: String): Result<Unit> = withContext(io) {
        remoteResult { store(remote.search(query, SEARCH_LIMIT)) }
    }

    override suspend fun setFavourite(id: Long, isFavourite: Boolean) =
        poemDao.setFavourite(id, isFavourite)

    override suspend fun setPosition(id: Long, position: Int?) =
        poemDao.setPosition(id, position, clock.millis())

    private suspend fun storeBundledPoems() = bundledPoemsLock.withLock {
        if (areBundledPoemsStored) return@withLock
        poemDao.storeBundled(
            bundledPoems.poems().map { poem ->
                val lines = (poem.english ?: poem.original).orEmpty()
                PoemEntity(
                    author = poem.poet,
                    title = poem.title,
                    occurrence = BUNDLED_OCCURRENCE,
                    lineCount = lines.count(String::isNotBlank),
                    text = lines.joinToString("\n"),
                    bundledId = poem.id,
                )
            },
        )
        areBundledPoemsStored = true
    }

    private suspend fun download(id: Long) {
        val poem = poemDao.find(id) ?: return
        if (poem.text != null) return
        val matches = remote.poems(poem.author, poem.title)
        val match = matches.getOrNull(poem.occurrence) ?: matches.firstOrNull()
            ?: throw PoetryDbException("No text for ${poem.title}")
        poemDao.setText(id, match.lines.joinToString("\n"))
    }

    /**
     * Every third day features a poem that ships with the app. Otherwise the length varies from day to day,
     * staying short enough to read in one sitting.
     */
    private suspend fun pickPoem(epochDay: Long): Long {
        if (epochDay.mod(BUNDLED_POEM_EVERY) == 0) pickBundledPoem(epochDay)?.let { return it }
        val lineCount = DAILY_LINES.first + epochDay.mod(DAILY_LINES.count())
        val pick = remote.randomPoem(lineCount) ?: remote.randomPoem(SONNET_LINES)
            ?: throw PoetryDbException("No random poem")
        store(listOf(pick))
        return checkNotNull(poemDao.findFirstId(pick.author, pick.title))
    }

    /** Goes through the whole collection before repeating, leaving out poems that need a warning. */
    private suspend fun pickBundledPoem(epochDay: Long): Long? {
        storeBundledPoems()
        val poems = bundledPoems.poems().filter { it.contentNote == null }.shuffled(Random(0))
        if (poems.isEmpty()) return null
        return poemDao.findBundled(poems[(epochDay / BUNDLED_POEM_EVERY).mod(poems.size)].id)
    }

    private suspend fun store(headers: List<PoemHeaderDto>) {
        val seen = mutableMapOf<Pair<String, String>, Int>()
        poemDao.insertMissing(
            headers.map { header ->
                val occurrence = seen.merge(header.author to header.title, 1, Int::plus)!! - 1
                PoemEntity(
                    author = header.author,
                    title = header.title,
                    occurrence = occurrence,
                    lineCount = header.lineCount,
                )
            },
        )
    }

    private fun List<PoemRow>.toSummaries() = map {
        PoemSummary(it.id, it.title, catalog.poet(it.author), it.lineCount, it.isFavourite, it.bundledId)
    }

    private fun PoemEntity.toPoem() =
        Poem(id, title, catalog.poet(author), text?.split("\n"), isFavourite, bundledId, position)

    private companion object {
        val DAILY_LINES = 10..20
        const val SONNET_LINES = 14
        const val SEARCH_LIMIT = 60
        const val BUNDLED_POEM_EVERY = 3

        /** Keeps a bundled poem apart from one PoetryDB may list with the same poet and title. */
        const val BUNDLED_OCCURRENCE = -1
    }
}
