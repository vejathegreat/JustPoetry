package com.evolutionarysoftwares.vmathebula.justpoetry.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.JustPoetryDatabase
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.MIGRATION_1_2
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.MIGRATION_2_3
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.PoetEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()

    /** Room validates the migrated schema on open, so a mismatch would fail here too. */
    @Test
    fun updatingFromVersion1KeepsFavouritesAndDropsDuplicates() = runBlocking {
        createVersion1Database()

        val database = Room.databaseBuilder(
            context,
            JustPoetryDatabase::class.java,
            JustPoetryDatabase.FILE_NAME,
        ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build()

        assertEquals(
            listOf(PoetEntity("Emily Dickinson", true), PoetEntity("John Keats", false)),
            database.poetDao().observeAll().first(),
        )
        database.close()
    }

    @Test
    fun updatingFromVersion2KeepsPoems() = runBlocking {
        createVersion1Database()
        openHelper(version = 2).use { helper ->
            helper.writableDatabase.execSQL(
                "INSERT INTO poems (author, title, occurrence, line_count, text, is_favourite) " +
                    "VALUES ('John Keats', 'Ode', 0, 1, 'line', 1)",
            )
        }

        val database = Room.databaseBuilder(
            context,
            JustPoetryDatabase::class.java,
            JustPoetryDatabase.FILE_NAME,
        ).addMigrations(MIGRATION_2_3).build()

        val poem = database.poemDao().observeFavourites().first().single()
        assertEquals("Ode", poem.title)
        assertEquals("line", database.poemDao().find(poem.id)?.text)
        database.close()
    }

    /** Opens the file as version 2 of the app would have, by running that version's upgrade. */
    private fun openHelper(version: Int) = FrameworkSQLiteOpenHelperFactory().create(
        SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(JustPoetryDatabase.FILE_NAME)
            .callback(
                object : SupportSQLiteOpenHelper.Callback(version) {
                    override fun onCreate(db: SupportSQLiteDatabase) = Unit
                    override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) =
                        MIGRATION_1_2.migrate(db)
                },
            )
            .build(),
    )

    private fun createVersion1Database() {
        val file = context.getDatabasePath(JustPoetryDatabase.FILE_NAME)
        file.parentFile?.mkdirs()
        SQLiteDatabase.openOrCreateDatabase(file, null).use { db ->
            db.execSQL(
                "CREATE TABLE poets (id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                    "poet_name TEXT, favourite INTEGER NOT NULL)",
            )
            db.execSQL(
                "INSERT INTO poets (poet_name, favourite) VALUES " +
                    "('Emily Dickinson', 0), ('John Keats', 0), ('Emily Dickinson', 1), (NULL, 0)",
            )
            db.version = 1
        }
    }
}
