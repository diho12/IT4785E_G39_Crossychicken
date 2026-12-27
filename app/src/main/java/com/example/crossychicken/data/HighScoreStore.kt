package com.example.crossychicken.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class HighScoreStore(private val dataStore: DataStore<Preferences>) : HighScoreRepository {

    override val best: Flow<Int> = dataStore.safeData
        .map { preferences -> preferences[HIGH_SCORE] ?: 0 }
        .distinctUntilChanged()

    override suspend fun submit(score: Int) {
        dataStore.safeEdit { preferences ->
            if (score > (preferences[HIGH_SCORE] ?: 0)) preferences[HIGH_SCORE] = score
        }
    }

    private companion object {
        val HIGH_SCORE = intPreferencesKey("high_score")
    }
}
