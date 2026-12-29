package com.evolutionarysoftwares.vmathebula.justpoetry.data.repository

import com.evolutionarysoftwares.vmathebula.justpoetry.data.catalog.PoetCatalog
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.PoetDao
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.PoetEntity
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbDataSource
import com.evolutionarysoftwares.vmathebula.justpoetry.di.IoDispatcher
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject

interface PoetRepository {
    fun observePoets(): Flow<List<Poet>>
    fun observePoet(name: String): Flow<Poet>
    suspend fun refreshPoets(): Result<Unit>
    suspend fun setFavourite(name: String, isFavourite: Boolean)
}

class OfflineFirstPoetRepository @Inject constructor(
    private val poetDao: PoetDao,
    private val catalog: PoetCatalog,
    private val remote: PoetryDbDataSource,
    @param:IoDispatcher private val io: CoroutineDispatcher,
) : PoetRepository {

    override fun observePoets(): Flow<List<Poet>> =
        poetDao.observeAll()
            .map { poets -> poets.map { catalog.poet(it.name, it.isFavourite) } }
            .flowOn(io)

    override fun observePoet(name: String): Flow<Poet> =
        poetDao.observe(name)
            .map { catalog.poet(name, it?.isFavourite == true) }
            .flowOn(io)

    /** The bundled names go in first, so the list is complete even on an offline first launch. */
    override suspend fun refreshPoets(): Result<Unit> = withContext(io) {
        poetDao.insertMissing(catalog.names.map { PoetEntity(it) })
        remoteResult {
            val names = remote.authors()
            if (names.isNotEmpty()) poetDao.sync(names + catalog.bundledNames)
        }
    }

    override suspend fun setFavourite(name: String, isFavourite: Boolean) {
        poetDao.insertMissing(listOf(PoetEntity(name)))
        poetDao.setFavourite(name, isFavourite)
    }
}
