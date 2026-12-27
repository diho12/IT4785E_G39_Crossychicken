package com.example.crossychicken.data

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch

private const val TAG = "UserPreferences"

/** Shared by the stores: coins are earned in one and spent in another. */
internal val COINS = intPreferencesKey("coins")

/** The SharedPreferences file used before DataStore; its values are moved over on first use. */
private const val LEGACY_PREFERENCES_NAME = "crossy_chicken"

val Context.userPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences",
    produceMigrations = { context ->
        listOf(SharedPreferencesMigration(context, LEGACY_PREFERENCES_NAME))
    }
)

/** Falls back to default values when the file cannot be read. */
internal val DataStore<Preferences>.safeData: Flow<Preferences>
    get() = data.catch { exception ->
        if (exception !is IOException) throw exception
        Log.e(TAG, "Error reading preferences.", exception)
        emit(emptyPreferences())
    }

/**
 * A failed save (for example a full disk) is logged instead of crashing the game.
 * Returns false if nothing was saved.
 */
internal suspend fun DataStore<Preferences>.safeEdit(
    transform: (MutablePreferences) -> Unit
): Boolean = try {
    edit { preferences -> transform(preferences) }
    true
} catch (exception: IOException) {
    Log.e(TAG, "Error saving preferences.", exception)
    false
}
