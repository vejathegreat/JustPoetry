package com.evolutionarysoftwares.vmathebula.justpoetry.data

import com.evolutionarysoftwares.vmathebula.justpoetry.data.catalog.PoetCatalog
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbDataSource
import com.evolutionarysoftwares.vmathebula.justpoetry.di.NetworkModule
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbApi
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.AfricanPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.domain.AfricanPoem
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
    override fun poet(name: String, isFavourite: Boolean) = Poet(name, isFavourite = isFavourite)
}

class FakeAfricanPoems(var poems: List<AfricanPoem> = emptyList()) : AfricanPoemRepository {
    override suspend fun poems() = poems
    override suspend fun poem(id: String) = poems.find { it.id == id }
}

fun africanPoem(id: String, title: String = id) = AfricanPoem(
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
    source = AfricanPoem.Source("Digters", 1922, "Pienaar", "https://example.org"),
)
