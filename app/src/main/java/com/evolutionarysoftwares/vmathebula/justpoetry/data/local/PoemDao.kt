package com.evolutionarysoftwares.vmathebula.justpoetry.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

private const val ROW = "id, author, title, line_count, is_favourite, bundled_id"

@Dao
interface PoemDao {

    @Query("SELECT $ROW FROM poems WHERE author = :author ORDER BY title COLLATE NOCASE, occurrence")
    fun observeByAuthor(author: String): Flow<List<PoemRow>>

    @Query("SELECT $ROW FROM poems WHERE is_favourite = 1 ORDER BY title COLLATE NOCASE, occurrence")
    fun observeFavourites(): Flow<List<PoemRow>>

    @Query("SELECT $ROW FROM poems WHERE bundled_id IS NOT NULL")
    fun observeBundled(): Flow<List<PoemRow>>

    @Query("SELECT $ROW FROM poems WHERE position IS NOT NULL ORDER BY read_at DESC LIMIT 1")
    fun observeLastUnfinished(): Flow<PoemRow?>

    @Query("SELECT * FROM poems WHERE id = :id")
    fun observe(id: Long): Flow<PoemEntity?>

    @Query("SELECT poems.* FROM poems JOIN daily_poems ON poems.id = poem_id WHERE epoch_day = :epochDay")
    fun observeDaily(epochDay: Long): Flow<PoemEntity?>

    /**
     * Matches titles, plus any [bundledIds] found by other means.
     * instr() rather than LIKE, so that % and _ in a query are matched literally.
     */
    @Query(
        "SELECT $ROW FROM poems WHERE instr(lower(title), lower(:query)) > 0 " +
            "OR bundled_id IN (:bundledIds) " +
            "ORDER BY title COLLATE NOCASE, author, occurrence LIMIT :limit",
    )
    suspend fun search(query: String, bundledIds: List<String>, limit: Int): List<PoemRow>

    @Query("SELECT * FROM poems WHERE id = :id")
    suspend fun find(id: Long): PoemEntity?

    @Query("SELECT id FROM poems WHERE author = :author AND title = :title AND occurrence = 0")
    suspend fun findFirstId(author: String, title: String): Long?

    @Query("SELECT poem_id FROM daily_poems WHERE epoch_day = :epochDay")
    suspend fun findDailyId(epochDay: Long): Long?

    @Query("SELECT id FROM poems WHERE bundled_id = :bundledId")
    suspend fun findBundled(bundledId: String): Long?

    @Query("SELECT id FROM poems WHERE text IS NOT NULL AND bundled_id IS NULL AND line_count <= :maxLines ORDER BY RANDOM() LIMIT 1")
    suspend fun findRandomDownloadedId(maxLines: Int): Long?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissing(poems: List<PoemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setDaily(daily: DailyPoemEntity)

    /** Adds new bundled poems and corrects ones stored by an earlier version of the app. */
    @Transaction
    suspend fun storeBundled(poems: List<PoemEntity>) {
        insertMissing(poems)
        poems.forEach { updateBundled(it.bundledId!!, it.author, it.title, it.lineCount, it.text!!) }
    }

    @Query(
        "UPDATE poems SET author = :author, title = :title, line_count = :lineCount, text = :text " +
            "WHERE bundled_id = :bundledId",
    )
    suspend fun updateBundled(bundledId: String, author: String, title: String, lineCount: Int, text: String)

    @Query("UPDATE poems SET position = :position, read_at = :readAt WHERE id = :id")
    suspend fun setPosition(id: Long, position: Int?, readAt: Long)

    @Query("UPDATE poems SET text = :text WHERE id = :id")
    suspend fun setText(id: Long, text: String)

    @Query("UPDATE poems SET is_favourite = :isFavourite WHERE id = :id")
    suspend fun setFavourite(id: Long, isFavourite: Boolean)
}
