package com.example.crossychicken.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.example.crossychicken.game.model.ChickenSkin
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class ChickenSkinStore(private val dataStore: DataStore<Preferences>) : ChickenSkinRepository {

    override val selected: Flow<ChickenSkin> = dataStore.safeData
        .map { preferences ->
            val skin = ChickenSkin.fromId(preferences[CHICKEN_SKIN])
            if (skin in preferences.ownedSkins()) skin else ChickenSkin.CLASSIC
        }
        .distinctUntilChanged()

    override val owned: Flow<Set<ChickenSkin>> = dataStore.safeData
        .map { preferences -> preferences.ownedSkins() }
        .distinctUntilChanged()

    override suspend fun select(skin: ChickenSkin) {
        dataStore.safeEdit { preferences ->
            if (skin in preferences.ownedSkins()) preferences[CHICKEN_SKIN] = skin.id
        }
    }

    override suspend fun buy(skin: ChickenSkin): Boolean {
        var bought = false
        // one transaction: the coins never go without the chicken being unlocked
        val saved = dataStore.safeEdit { preferences ->
            bought = false
            val coins = preferences[COINS] ?: 0
            if (skin in preferences.ownedSkins() || coins < skin.price) return@safeEdit
            preferences[COINS] = coins - skin.price
            preferences[OWNED_SKINS] = preferences[OWNED_SKINS].orEmpty() + skin.id
            preferences[CHICKEN_SKIN] = skin.id
            bought = true
        }
        return saved && bought
    }

    private fun Preferences.ownedSkins(): Set<ChickenSkin> {
        val bought = this[OWNED_SKINS].orEmpty()
        return ChickenSkin.entries.filter { it.price == 0 || it.id in bought }.toSet()
    }

    private companion object {
        val CHICKEN_SKIN = stringPreferencesKey("chicken_skin")
        val OWNED_SKINS = stringSetPreferencesKey("owned_skins")
    }
}
