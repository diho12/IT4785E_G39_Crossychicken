package com.example.crossychicken.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.crossychicken.game.model.GameMap
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class GameMapStore(private val dataStore: DataStore<Preferences>) : GameMapRepository {

    override val selected: Flow<GameMap> = dataStore.safeData
        .map { preferences -> GameMap.fromId(preferences[GAME_MAP]) }
        .distinctUntilChanged()

    override suspend fun select(map: GameMap) {
        dataStore.safeEdit { preferences -> preferences[GAME_MAP] = map.id }
    }

    private companion object {
        val GAME_MAP = stringPreferencesKey("game_map")
    }
}
