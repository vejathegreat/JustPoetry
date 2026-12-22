package com.evolutionarysoftwares.vmathebula.justpoetry.data

import com.evolutionarysoftwares.vmathebula.justpoetry.data.catalog.PoetCatalog
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbDataSource
import com.evolutionarysoftwares.vmathebula.justpoetry.di.NetworkModule
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbApi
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
