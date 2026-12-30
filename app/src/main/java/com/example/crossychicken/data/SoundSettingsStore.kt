package com.example.crossychicken.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class SoundSettingsStore(private val dataStore: DataStore<Preferences>) : SoundSettingsRepository {

    override val enabled: Flow<Boolean> = dataStore.safeData
        .map { preferences -> preferences[SOUND_ON] ?: true }
        .distinctUntilChanged()

    override val musicEnabled: Flow<Boolean> = dataStore.safeData
        .map { preferences -> preferences[MUSIC_ON] ?: true }
        .distinctUntilChanged()

    override suspend fun setEnabled(enabled: Boolean) {
        dataStore.safeEdit { preferences -> preferences[SOUND_ON] = enabled }
    }

    override suspend fun setMusicEnabled(enabled: Boolean) {
        dataStore.safeEdit { preferences -> preferences[MUSIC_ON] = enabled }
    }

    private companion object {
        val SOUND_ON = booleanPreferencesKey("sound_on")
        val MUSIC_ON = booleanPreferencesKey("music_on")
    }
}
