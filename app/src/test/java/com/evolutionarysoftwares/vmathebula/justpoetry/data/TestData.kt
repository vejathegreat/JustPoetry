package com.evolutionarysoftwares.vmathebula.justpoetry.data

import com.evolutionarysoftwares.vmathebula.justpoetry.data.catalog.PoetCatalog
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbDataSource
import com.evolutionarysoftwares.vmathebula.justpoetry.di.NetworkModule
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbApi
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.BundledPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.BundledPoem
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.ContemporaryPoet
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.Poet
import mockwebserver3.MockWebServer
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create

fun remoteFor(server: MockWebServer): PoetryDbDataSource {
    val json = NetworkModule.json()
    val api = Retrofit.Builder()
        .baseUrl(server.url("/"))
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create<PoetryDbApi>()
    return PoetryDbDataSource(api, json)
}

class FakePoetCatalog(vararg poets: String) : PoetCatalog {
    override val names = poets.toList()
    override var bundledNames = emptyList<String>()
    override fun poet(name: String, isFavourite: Boolean) = Poet(name, isFavourite = isFavourite)
}

class FakeBundledPoems(var poems: List<BundledPoem> = emptyList()) : BundledPoemRepository {
    override suspend fun poems() = poems
    override suspend fun poem(id: String) = poems.find { it.id == id }
    override suspend fun contemporaryPoets() = emptyList<ContemporaryPoet>()
}

fun bundledPoem(id: String, title: String = id) = BundledPoem(
    id = id,
    title = title,
    poet = "Jan F. E. Celliers",
    language = "Afrikaans",
    region = "South Africa",
    composed = "By 1922",
    original = listOf("dis die veld"),
    english = listOf("it's the veld"),
    translator = "A translator",
    note = "A note",
    source = BundledPoem.Source("Digters", 1922, "Pienaar", "https://example.org"),
)
