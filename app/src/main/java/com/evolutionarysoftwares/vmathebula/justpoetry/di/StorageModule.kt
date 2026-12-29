package com.evolutionarysoftwares.vmathebula.justpoetry.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStoreFile
import androidx.room.Room
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.JustPoetryDatabase
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.MIGRATION_1_2
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.MIGRATION_2_3
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.PoemDao
import com.evolutionarysoftwares.vmathebula.justpoetry.data.local.PoetDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.time.Clock
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object StorageModule {

    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): JustPoetryDatabase =
        Room.databaseBuilder(context, JustPoetryDatabase::class.java, JustPoetryDatabase.FILE_NAME)
            .addMigrations(MIGRATION_1_2, MIGRATION_2_3)
            .build()

    @Provides
    fun poetDao(database: JustPoetryDatabase): PoetDao = database.poetDao()

    @Provides
    fun poemDao(database: JustPoetryDatabase): PoemDao = database.poemDao()

    @Provides
    @Singleton
    fun preferences(@ApplicationContext context: Context): DataStore<Preferences> =
        PreferenceDataStoreFactory.create { context.preferencesDataStoreFile("settings") }

    @Provides
    fun clock(): Clock = Clock.systemDefaultZone()
}
