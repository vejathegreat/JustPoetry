package com.evolutionarysoftwares.vmathebula.justpoetry.domain

/** [name] is PoetryDB's identifier; [displayName] is what people should read. */
data class Poet(
    val name: String,
    val displayName: String = name,
    val description: String? = null,
    val biography: String? = null,
    val wikipediaUrl: String? = null,
    val portrait: Portrait? = null,
    val isFavourite: Boolean = false,
)

/** [credit] is set only when the picture's licence requires attribution. */
data class Portrait(val url: String, val credit: String? = null)

data class PoemSummary(
    val id: Long,
    val title: String,
    val poet: Poet,
    val lineCount: Int,
    val isFavourite: Boolean,
    val africanId: String? = null,
)

/**
 * [lines] is null until the text has been downloaded. [africanId] leads to the matching
 * [AfricanPoem], and [position] is where the reader stopped last time.
 */
data class Poem(
    val id: Long,
    val title: String,
    val poet: Poet,
    val lines: List<String>?,
    val isFavourite: Boolean,
    val africanId: String? = null,
    val position: Int? = null,
)
