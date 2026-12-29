package com.evolutionarysoftwares.vmathebula.justpoetry.data.repository

import android.content.Context
import com.evolutionarysoftwares.vmathebula.justpoetry.di.IoDispatcher
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.AfricanPoem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

/** Poems that ship with the app, so they never need a connection. */
interface AfricanPoemRepository {
    suspend fun poems(): List<AfricanPoem>
    suspend fun poem(id: String): AfricanPoem?
}

class AssetAfricanPoemRepository @Inject constructor(
    @ApplicationContext context: Context,
    json: Json,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : AfricanPoemRepository {

    private val poems: List<AfricanPoem> by lazy {
        val text = context.assets.open(FILE_NAME).bufferedReader().use { it.readText() }
        json.decodeFromString(text)
    }

    override suspend fun poems(): List<AfricanPoem> = withContext(ioDispatcher) { poems }

    override suspend fun poem(id: String): AfricanPoem? = poems().find { it.id == id }

    private companion object {
        const val FILE_NAME = "african_poems.json"
    }
}
