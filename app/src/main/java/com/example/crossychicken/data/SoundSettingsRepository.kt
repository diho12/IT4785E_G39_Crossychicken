package com.example.crossychicken.data

import kotlinx.coroutines.flow.Flow

interface SoundSettingsRepository {
    /** Short sound effects. */
    val enabled: Flow<Boolean>

    val musicEnabled: Flow<Boolean>

    suspend fun setEnabled(enabled: Boolean)

    suspend fun setMusicEnabled(enabled: Boolean)
}
