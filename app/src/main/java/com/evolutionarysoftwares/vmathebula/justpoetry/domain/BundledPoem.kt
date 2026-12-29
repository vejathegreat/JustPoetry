package com.evolutionarysoftwares.vmathebula.justpoetry.domain

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

/**
 * A poem bundled with the app. At least one of [original] and [english] is present;
 * a poem written in English has only an [original].
 */
@Serializable
data class BundledPoem(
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
    val recording: Recording? = null,
    val collection: PoemCollection = PoemCollection.AfricanVoices,
) {
    @Serializable
    data class Source(
        val title: String,
        val year: Int,
        val by: String,
        val url: String,
        val pages: String? = null,
    )

    /** A person reading the [original]. */
    @Serializable
    data class Recording(val reader: String, val url: String)
}

/** Kept by name because navigation looks its class up at run time. */
@Keep
@Serializable
enum class PoemCollection { AfricanVoices, BlackVoices, ModernVoices }

/**
 * A poet still in copyright. The app holds none of their work, only the way to where it is
 * published: a [film] to watch here, or a page to open in the browser.
 */
@Serializable
data class ModernPoet(
    val name: String,
    val description: String,
    val url: String,
    val urlLabel: String,
    val isInBlackVoices: Boolean = false,
    val film: Film? = null,
) {
    /** Played by YouTube's own player, which counts the view and shows whose film it is. */
    @Serializable
    data class Film(
        val youtubeId: String,
        val title: String,
        val by: String,
        val reader: String? = null,
    ) {
        val thumbnailUrl get() = "https://i.ytimg.com/vi/$youtubeId/hqdefault.jpg"
        val watchUrl get() = "https://www.youtube.com/watch?v=$youtubeId"
    }
}

/** Splits a text at its blank lines, so that each verse can sit beside its translation. */
fun List<String>.verses(): List<List<String>> =
    fold(mutableListOf(mutableListOf<String>())) { verses, line ->
        if (line.isBlank()) verses.add(mutableListOf()) else verses.last().add(line)
        verses
    }.filter { it.isNotEmpty() }
