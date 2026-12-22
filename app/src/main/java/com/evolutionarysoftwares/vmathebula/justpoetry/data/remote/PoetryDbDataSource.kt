package com.evolutionarysoftwares.vmathebula.justpoetry.data.remote

import kotlinx.serialization.DeserializationStrategy
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.io.IOException
import javax.inject.Inject

/** Hides PoetryDB's query syntax and error conventions behind ordinary functions. */
class PoetryDbDataSource @Inject constructor(
    private val api: PoetryDbApi,
    private val json: Json,
) {
    suspend fun authors(): List<String> =
        api.authors().orThrow(AuthorsDto.serializer()).authors

    suspend fun titlesBy(author: String): List<TitleDto> =
        api.titlesBy("$author:abs").listOrEmpty(TitleDto.serializer())

    /** Several poems can share a title, so this returns all of them, in PoetryDB's order. */
    suspend fun poems(author: String, title: String): List<PoemDto> =
        api.poems("$author:abs;$title:abs").listOrEmpty(PoemDto.serializer())

    suspend fun search(title: String, limit: Int): List<PoemHeaderDto> {
        // These characters are operators in PoetryDB's URL syntax.
        val term = title.replace(OPERATORS, " ").trim()
        if (term.isEmpty()) return emptyList()
        return api.search("$term;$limit").listOrEmpty(PoemHeaderDto.serializer())
    }

    suspend fun randomPoem(lineCount: Int): PoemHeaderDto? =
        api.random("1;$lineCount").listOrEmpty(PoemHeaderDto.serializer()).firstOrNull()

    private fun <T> JsonElement.listOrEmpty(item: DeserializationStrategy<T>): List<T> = when {
        this is JsonArray -> map { json.decodeFromJsonElement(item, it) }
        this is JsonObject && status == "404" -> emptyList()
        else -> throw PoetryDbException(toString())
    }

    private fun <T> JsonElement.orThrow(type: DeserializationStrategy<T>): T {
        if (this is JsonObject && status != null) throw PoetryDbException(toString())
        return json.decodeFromJsonElement(type, this)
    }

    private val JsonObject.status: String? get() = get("status")?.jsonPrimitive?.content

    private companion object {
        val OPERATORS = Regex("[;:/]")
    }
}

class PoetryDbException(message: String) : IOException(message)

@Serializable
data class AuthorsDto(val authors: List<String>)

@Serializable
data class TitleDto(val title: String, @SerialName("linecount") val lineCount: Int)

@Serializable
data class PoemHeaderDto(
    val author: String,
    val title: String,
    @SerialName("linecount") val lineCount: Int,
)

@Serializable
data class PoemDto(val lines: List<String>)
