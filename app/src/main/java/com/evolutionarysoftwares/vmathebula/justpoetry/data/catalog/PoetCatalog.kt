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

    /** Poets PoetryDB adds after a release are unknown here and come back with a name only. */
    fun poet(name: String, isFavourite: Boolean = false): Poet
}

@Singleton
class AssetPoetCatalog @Inject constructor(
    @ApplicationContext context: Context,
    json: Json,
) : PoetCatalog {

    private val poets: Map<String, Poet> by lazy {
        val text = context.assets.open(FILE_NAME).bufferedReader().use { it.readText() }
        json.decodeFromString<List<CatalogEntry>>(text).associate { it.name to it.toPoet() }
    }

    override val names: Collection<String> get() = poets.keys

    override fun poet(name: String, isFavourite: Boolean): Poet =
        (poets[name] ?: Poet(name)).copy(isFavourite = isFavourite)

    private companion object {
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
