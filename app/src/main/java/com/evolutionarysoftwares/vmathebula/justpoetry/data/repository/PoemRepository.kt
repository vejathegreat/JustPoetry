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
import kotlinx.coroutines.withContext
import java.time.LocalDate
import javax.inject.Inject

interface PoemRepository {
    fun observePoemsBy(author: String): Flow<List<PoemSummary>>
    fun observeFavourites(): Flow<List<PoemSummary>>
    fun observePoem(id: Long): Flow<Poem?>
    fun observePoemOfTheDay(date: LocalDate): Flow<Poem?>

    suspend fun refreshPoemsBy(author: String): Result<Unit>

    /** Fetches the text of a poem unless it is already stored. */
    suspend fun downloadPoem(id: Long): Result<Unit>
    suspend fun preparePoemOfTheDay(date: LocalDate): Result<Unit>

    /** Poems already on the device whose title contains [query]. */
    suspend fun searchStored(query: String): List<PoemSummary>

    /** Asks PoetryDB for more matches and stores them for [searchStored] to find. */
    suspend fun fetchMatches(query: String): Result<Unit>
    suspend fun setFavourite(id: Long, isFavourite: Boolean)
}

class OfflineFirstPoemRepository @Inject constructor(
    private val poemDao: PoemDao,
    private val catalog: PoetCatalog,
    private val remote: PoetryDbDataSource,
    @param:IoDispatcher private val io: CoroutineDispatcher,
) : PoemRepository {

    override fun observePoemsBy(author: String): Flow<List<PoemSummary>> =
        poemDao.observeByAuthor(author).map { it.toSummaries() }.flowOn(io)

    override fun observeFavourites(): Flow<List<PoemSummary>> =
        poemDao.observeFavourites().map { it.toSummaries() }.flowOn(io)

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
        remoteResult {
            val id = poemDao.findDailyId(day)
                ?: pickPoem(day).also { poemDao.setDaily(DailyPoemEntity(day, it)) }
            download(id)
        }.recoverCatching { failure ->
            val stored = poemDao.findRandomDownloadedId(DAILY_LINES.last) ?: throw failure
            poemDao.setDaily(DailyPoemEntity(day, stored))
        }
    }

    override suspend fun searchStored(query: String): List<PoemSummary> = withContext(io) {
        poemDao.search(query.trim(), SEARCH_LIMIT).toSummaries()
    }

    override suspend fun fetchMatches(query: String): Result<Unit> = withContext(io) {
        remoteResult { store(remote.search(query, SEARCH_LIMIT)) }
    }

    override suspend fun setFavourite(id: Long, isFavourite: Boolean) =
        poemDao.setFavourite(id, isFavourite)

    private suspend fun download(id: Long) {
        val poem = poemDao.find(id) ?: return
        if (poem.text != null) return
        val matches = remote.poems(poem.author, poem.title)
        val match = matches.getOrNull(poem.occurrence) ?: matches.firstOrNull()
            ?: throw PoetryDbException("No text for ${poem.title}")
        poemDao.setText(id, match.lines.joinToString("\n"))
    }

    /** Varies the length from day to day, staying short enough to read in one sitting. */
    private suspend fun pickPoem(epochDay: Long): Long {
        val lineCount = DAILY_LINES.first + epochDay.mod(DAILY_LINES.count())
        val pick = remote.randomPoem(lineCount) ?: remote.randomPoem(SONNET_LINES)
            ?: throw PoetryDbException("No random poem")
        store(listOf(pick))
        return checkNotNull(poemDao.findFirstId(pick.author, pick.title))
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
        PoemSummary(it.id, it.title, catalog.poet(it.author), it.lineCount, it.isFavourite)
    }

    private fun PoemEntity.toPoem() =
        Poem(id, title, catalog.poet(author), text?.split("\n"), isFavourite)

    private companion object {
        val DAILY_LINES = 10..20
        const val SONNET_LINES = 14
        const val SEARCH_LIMIT = 60
    }
}
