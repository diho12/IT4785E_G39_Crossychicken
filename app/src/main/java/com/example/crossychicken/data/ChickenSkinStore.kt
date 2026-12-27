package com.example.crossychicken.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.crossychicken.game.model.ChickenSkin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class ChickenSkinStore(private val dataStore: DataStore<Preferences>) : ChickenSkinRepository {

    override val selected: Flow<ChickenSkin> = dataStore.safeData
        .map { preferences -> ChickenSkin.fromId(preferences[CHICKEN_SKIN]) }
        .distinctUntilChanged()

    override suspend fun select(skin: ChickenSkin) = dataStore.safeEdit { preferences ->
        preferences[CHICKEN_SKIN] = skin.id
    }

    private companion object {
        val CHICKEN_SKIN = stringPreferencesKey("chicken_skin")
    }
}
