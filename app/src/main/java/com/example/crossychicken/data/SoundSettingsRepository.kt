package com.example.crossychicken.data

import kotlinx.coroutines.flow.Flow

interface SoundSettingsRepository {
    val enabled: Flow<Boolean>

    suspend fun setEnabled(enabled: Boolean)
}
