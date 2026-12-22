package com.evolutionarysoftwares.vmathebula.justpoetry.di

import com.evolutionarysoftwares.vmathebula.justpoetry.BuildConfig
import com.evolutionarysoftwares.vmathebula.justpoetry.data.remote.PoetryDbApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.create
import java.time.Duration
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    private const val BASE_URL = "https://poetrydb.org/"

    /** Wikimedia answers 403 to HTTP libraries' default user agents. */
    private const val USER_AGENT = "PoetryReader/${BuildConfig.VERSION_NAME} (Android)"

    @Provides
    @Singleton
    fun json(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun okHttpClient(): OkHttpClient = OkHttpClient.Builder()
        .readTimeout(Duration.ofSeconds(30)) // PoetryDB regularly needs more than the default 10.
        .addInterceptor { chain ->
            chain.proceed(chain.request().newBuilder().header("User-Agent", USER_AGENT).build())
        }
        .build()

    @Provides
    @Singleton
    fun poetryDbApi(client: OkHttpClient, json: Json): PoetryDbApi = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create()
}
