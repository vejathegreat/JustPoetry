package com.evolutionarysoftwares.vmathebula.justpoetry.data.repository

import android.content.Context
import com.evolutionarysoftwares.vmathebula.justpoetry.di.IoDispatcher
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.BundledPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.ContemporaryPoet
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.PoemCollection
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import javax.inject.Inject

/** Poems that ship with the app, so they never need a connection. */
interface BundledPoemRepository {
    suspend fun poems(): List<BundledPoem>
    suspend fun poem(id: String): BundledPoem?
    suspend fun contemporaryPoets(): List<ContemporaryPoet>
}

class AssetBundledPoemRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BundledPoemRepository {

    private val poems: List<BundledPoem> by lazy {
        PoemCollection.entries.flatMap { collection ->
            read<List<BundledPoem>>(collection.fileName).map { it.copy(collection = collection) }
        }
    }

    override suspend fun poems(): List<BundledPoem> = withContext(ioDispatcher) { poems }

    override suspend fun poem(id: String): BundledPoem? = poems().find { it.id == id }

    override suspend fun contemporaryPoets(): List<ContemporaryPoet> =
        withContext(ioDispatcher) { read("contemporary_poets.json") }

    private inline fun <reified T> read(fileName: String): T =
        json.decodeFromString(context.assets.open(fileName).bufferedReader().use { it.readText() })

    private val PoemCollection.fileName
        get() = when (this) {
            PoemCollection.AfricanVoices -> "african_poems.json"
            PoemCollection.BlackVoices -> "black_poems.json"
        }
}
