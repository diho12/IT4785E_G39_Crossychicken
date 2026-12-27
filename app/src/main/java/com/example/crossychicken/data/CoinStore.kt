package com.example.crossychicken.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

class CoinStore(private val dataStore: DataStore<Preferences>) : CoinRepository {

    override val total: Flow<Int> = dataStore.safeData
        .map { preferences -> preferences[COINS] ?: 0 }
        .distinctUntilChanged()

    override suspend fun add(amount: Int) = dataStore.safeEdit { preferences ->
        preferences[COINS] = (preferences[COINS] ?: 0) + amount
    }

    private companion object {
        val COINS = intPreferencesKey("coins")
    }
}
