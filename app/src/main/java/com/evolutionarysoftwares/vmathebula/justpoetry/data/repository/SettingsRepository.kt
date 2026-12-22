package com.evolutionarysoftwares.vmathebula.justpoetry.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

enum class Appearance { System, Light, Dark }

data class Settings(
    val textScale: Float = 1f,
    val appearance: Appearance = Appearance.System,
)

interface SettingsRepository {
    val settings: Flow<Settings>
    suspend fun setTextScale(scale: Float)
    suspend fun setAppearance(appearance: Appearance)
}

class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<Settings> = dataStore.data.map { preferences ->
        Settings(
            textScale = preferences[TEXT_SCALE] ?: 1f,
            appearance = Appearance.entries.find { it.name == preferences[APPEARANCE] }
                ?: Appearance.System,
        )
    }

    override suspend fun setTextScale(scale: Float) {
        dataStore.edit { it[TEXT_SCALE] = scale }
    }

    override suspend fun setAppearance(appearance: Appearance) {
        dataStore.edit { it[APPEARANCE] = appearance.name }
    }

    private companion object {
        val TEXT_SCALE = floatPreferencesKey("text_scale")
        val APPEARANCE = stringPreferencesKey("appearance")
    }
}
