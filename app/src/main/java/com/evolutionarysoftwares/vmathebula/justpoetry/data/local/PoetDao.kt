package com.evolutionarysoftwares.vmathebula.justpoetry.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PoetDao {

    @Query("SELECT * FROM poets ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<PoetEntity>>

    @Query("SELECT * FROM poets WHERE name = :name")
    fun observe(name: String): Flow<PoetEntity?>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMissing(poets: List<PoetEntity>)

    @Query("UPDATE poets SET is_favourite = :isFavourite WHERE name = :name")
    suspend fun setFavourite(name: String, isFavourite: Boolean)

    @Query("DELETE FROM poets WHERE is_favourite = 0 AND name NOT IN (:names)")
    suspend fun deleteUnlisted(names: List<String>)

    /** Matches the table to [names] while keeping favourites, even ones no longer listed. */
    @Transaction
    suspend fun sync(names: List<String>) {
        insertMissing(names.map { PoetEntity(it) })
        deleteUnlisted(names)
    }
}
