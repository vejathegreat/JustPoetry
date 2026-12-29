package com.evolutionarysoftwares.vmathebula.justpoetry.data.repository

import android.content.Context
import com.evolutionarysoftwares.vmathebula.justpoetry.di.IoDispatcher
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.BundledPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.ModernPoet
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
    suspend fun modernPoets(): List<ModernPoet>
}

class AssetBundledPoemRepository @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
    @param:IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : BundledPoemRepository {

    private val poems: List<BundledPoem> by lazy {
        fileNames.flatMap { (collection, fileName) ->
            read<List<BundledPoem>>(fileName).map { it.copy(collection = collection) }
        }
    }

    override suspend fun poems(): List<BundledPoem> = withContext(ioDispatcher) { poems }

    override suspend fun poem(id: String): BundledPoem? = poems().find { it.id == id }

    override suspend fun modernPoets(): List<ModernPoet> =
        withContext(ioDispatcher) { read("modern_poets.json") }

    private inline fun <reified T> read(fileName: String): T =
        json.decodeFromString(context.assets.open(fileName).bufferedReader().use { it.readText() })

    /** Modern Voices is missing because its poems are in copyright. */
    private val fileNames = mapOf(
        PoemCollection.AfricanVoices to "african_poems.json",
        PoemCollection.BlackVoices to "black_poems.json",
    )
}
