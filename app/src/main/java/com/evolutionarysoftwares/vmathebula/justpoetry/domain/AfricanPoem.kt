package com.evolutionarysoftwares.vmathebula.justpoetry.domain

import kotlinx.serialization.Serializable

/**
 * A poem bundled with the app. At least one of [original] and [english] is present;
 * a poem written in English has only an [original].
 */
@Serializable
data class AfricanPoem(
    val id: String,
    val title: String,
    val poet: String,
    val language: String,
    val languageTag: String? = null,
    val region: String,
    val composed: String,
    val isExcerpt: Boolean = false,
    val original: List<String>? = null,
    val english: List<String>? = null,
    val translator: String? = null,
    val note: String,
    val contentNote: String? = null,
    val source: Source,
) {
    @Serializable
    data class Source(
        val title: String,
        val year: Int,
        val by: String,
        val url: String,
        val pages: String? = null,
    )
}

/** Splits a text at its blank lines, so that each verse can sit beside its translation. */
fun List<String>.verses(): List<List<String>> =
    fold(mutableListOf(mutableListOf<String>())) { verses, line ->
        if (line.isBlank()) verses.add(mutableListOf()) else verses.last().add(line)
        verses
    }.filter { it.isNotEmpty() }
