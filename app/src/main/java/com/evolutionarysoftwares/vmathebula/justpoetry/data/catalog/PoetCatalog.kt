package com.evolutionarysoftwares.vmathebula.justpoetry.data.catalog

import android.content.Context
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Portrait
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

/** Portraits and biographies bundled with the app. See tools/build_poet_catalog.py. */
interface PoetCatalog {
    val names: Collection<String>

    /** The part of [names] that PoetryDB doesn't know. Their poems ship with the app. */
    val bundledNames: Collection<String>

    /** Poets PoetryDB adds after a release are unknown here and come back with a name only. */
    fun poet(name: String, isFavourite: Boolean = false): Poet
}

@Singleton
class AssetPoetCatalog @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val json: Json,
) : PoetCatalog {

    private val bundledPoets by lazy { read(BUNDLED_FILE_NAME) }
    private val poets by lazy { read(FILE_NAME) + bundledPoets }

    override val names: Collection<String> get() = poets.keys
    override val bundledNames: Collection<String> get() = bundledPoets.keys

    override fun poet(name: String, isFavourite: Boolean): Poet =
        (poets[name] ?: Poet(name)).copy(isFavourite = isFavourite)

    private fun read(fileName: String): Map<String, Poet> {
        val text = context.assets.open(fileName).bufferedReader().use { it.readText() }
        return json.decodeFromString<List<CatalogEntry>>(text).associate { it.name to it.toPoet() }
    }

    private companion object {
        const val BUNDLED_FILE_NAME = "bundled_poets.json"
        const val FILE_NAME = "poets.json"
    }
}

@Serializable
private data class CatalogEntry(
    val name: String,
    val displayName: String? = null,
    val description: String? = null,
    val biography: String? = null,
    val wikipediaUrl: String? = null,
    val portraitUrl: String? = null,
    val portraitLicence: String? = null,
    val portraitArtist: String? = null,
) {
    fun toPoet() = Poet(
        name = name,
        displayName = displayName ?: name,
        description = description,
        biography = biography,
        wikipediaUrl = wikipediaUrl,
        portrait = portraitUrl?.let { url ->
            Portrait(url, credit = portraitArtist?.let { "$it, $portraitLicence" })
        },
    )
}
