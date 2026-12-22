package com.evolutionarysoftwares.vmathebula.justpoetry.data.remote

import kotlinx.serialization.json.JsonElement
import retrofit2.http.GET
import retrofit2.http.Path

/**
 * https://github.com/thundercomb/poetrydb. Responses are raw [JsonElement]s because PoetryDB
 * reports errors as an object with HTTP 200 where a list is expected on success.
 */
interface PoetryDbApi {

    @GET("author")
    suspend fun authors(): JsonElement

    @GET("author/{author}/title,linecount")
    suspend fun titlesBy(@Path("author") author: String): JsonElement

    @GET("author,title/{authorAndTitle}")
    suspend fun poems(@Path("authorAndTitle") authorAndTitle: String): JsonElement

    @GET("title,poemcount/{titleAndLimit}/author,title,linecount")
    suspend fun search(@Path("titleAndLimit") titleAndLimit: String): JsonElement

    @GET("random,linecount/{countAndLines}/author,title,linecount")
    suspend fun random(@Path("countAndLines") countAndLines: String): JsonElement
}
