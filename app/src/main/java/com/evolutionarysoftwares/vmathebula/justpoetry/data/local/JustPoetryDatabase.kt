package com.evolutionarysoftwares.vmathebula.justpoetry.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [PoetEntity::class, PoemEntity::class, DailyPoemEntity::class],
    version = 3,
)
abstract class JustPoetryDatabase : RoomDatabase() {
    abstract fun poetDao(): PoetDao
    abstract fun poemDao(): PoemDao

    companion object {
        /** Unchanged since 1.0 so that an update finds the existing favourites. */
        const val FILE_NAME = "justPoetry_db"
    }
}

/**
 * Upgrades from the 1.x schema, where poets had a generated id and a race on first launch
 * could insert each of them twice. Duplicates collapse, and one favourite among them wins.
 */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE poets RENAME TO poets_v1")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS poets (name TEXT NOT NULL, " +
                "is_favourite INTEGER NOT NULL, PRIMARY KEY(name))",
        )
        db.execSQL(
            "INSERT INTO poets (name, is_favourite) SELECT poet_name, MAX(favourite) " +
                "FROM poets_v1 WHERE poet_name IS NOT NULL GROUP BY poet_name",
        )
        db.execSQL("DROP TABLE poets_v1")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS poems (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "author TEXT NOT NULL, title TEXT NOT NULL, occurrence INTEGER NOT NULL, " +
                "line_count INTEGER NOT NULL, text TEXT, is_favourite INTEGER NOT NULL)",
        )
        db.execSQL(
            "CREATE UNIQUE INDEX IF NOT EXISTS index_poems_author_title_occurrence " +
                "ON poems (author, title, occurrence)",
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS daily_poems (epoch_day INTEGER NOT NULL, " +
                "poem_id INTEGER NOT NULL, PRIMARY KEY(epoch_day))",
        )
    }
}

/** Lets the bundled African poems sit beside PoetryDB's, and remembers unfinished poems. */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE poems ADD COLUMN african_id TEXT")
        db.execSQL("ALTER TABLE poems ADD COLUMN position INTEGER")
        db.execSQL("ALTER TABLE poems ADD COLUMN read_at INTEGER")
        db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS index_poems_african_id ON poems (african_id)")
    }
}
