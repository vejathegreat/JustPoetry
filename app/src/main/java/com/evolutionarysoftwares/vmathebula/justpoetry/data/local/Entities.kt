package com.evolutionarysoftwares.vmathebula.justpoetry.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "poets")
data class PoetEntity(
    @PrimaryKey val name: String,
    @ColumnInfo(name = "is_favourite") val isFavourite: Boolean = false,
)

/**
 * Titles are not unique per author (Byron has several poems called "Stanzas"), so
 * [occurrence] numbers repeated titles in the order PoetryDB returns them.
 */
@Entity(
    tableName = "poems",
    indices = [
        Index(value = ["author", "title", "occurrence"], unique = true),
        Index(value = ["african_id"], unique = true),
    ],
)
data class PoemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val author: String,
    val title: String,
    val occurrence: Int,
    @ColumnInfo(name = "line_count") val lineCount: Int,
    /** Newline-separated text, or null until the poem has been downloaded. */
    val text: String? = null,
    @ColumnInfo(name = "is_favourite") val isFavourite: Boolean = false,
    /** Set only for a poem from the bundled African Voices collection. */
    @ColumnInfo(name = "african_id") val africanId: String? = null,
    /** Where the reader stopped, or null when the poem is unopened or finished. */
    val position: Int? = null,
    @ColumnInfo(name = "read_at") val readAt: Long? = null,
)

@Entity(tableName = "daily_poems")
data class DailyPoemEntity(
    @PrimaryKey @ColumnInfo(name = "epoch_day") val epochDay: Long,
    @ColumnInfo(name = "poem_id") val poemId: Long,
)

/** Everything a list row needs, without loading what may be thousands of lines of text. */
data class PoemRow(
    val id: Long,
    val author: String,
    val title: String,
    @ColumnInfo(name = "line_count") val lineCount: Int,
    @ColumnInfo(name = "is_favourite") val isFavourite: Boolean,
    @ColumnInfo(name = "african_id") val africanId: String?,
)
