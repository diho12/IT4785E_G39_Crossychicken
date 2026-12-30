package com.example.crossychicken.fake

import com.example.crossychicken.data.SoundSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSoundSettingsRepository(enabled: Boolean = true, musicEnabled: Boolean = true) :
    SoundSettingsRepository {
    override val enabled = MutableStateFlow(enabled)
    override val musicEnabled = MutableStateFlow(musicEnabled)

    override suspend fun setEnabled(enabled: Boolean) {
        this.enabled.value = enabled
    }

    override suspend fun setMusicEnabled(enabled: Boolean) {
        musicEnabled.value = enabled
    }
}
