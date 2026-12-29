package com.evolutionarysoftwares.vmathebula.justpoetry.di

import com.evolutionarysoftwares.vmathebula.justpoetry.data.catalog.AssetPoetCatalog
import com.evolutionarysoftwares.vmathebula.justpoetry.data.catalog.PoetCatalog
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.BundledPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.AssetBundledPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.DataStoreSettingsRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.OfflineFirstPoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.OfflineFirstPoetRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoemRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.PoetRepository
import com.evolutionarysoftwares.vmathebula.justpoetry.data.repository.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryModule {
    @Binds
    fun poetCatalog(catalog: AssetPoetCatalog): PoetCatalog

    @Binds
    @Singleton
    fun poetRepository(repository: OfflineFirstPoetRepository): PoetRepository

    @Binds
    @Singleton
    fun poemRepository(repository: OfflineFirstPoemRepository): PoemRepository

    @Binds
    @Singleton
    fun bundledPoemRepository(repository: AssetBundledPoemRepository): BundledPoemRepository

    @Binds
    @Singleton
    fun settingsRepository(repository: DataStoreSettingsRepository): SettingsRepository
}
