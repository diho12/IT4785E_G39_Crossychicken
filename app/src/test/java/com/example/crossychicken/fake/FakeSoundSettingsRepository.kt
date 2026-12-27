package com.example.crossychicken.fake

import com.example.crossychicken.data.SoundSettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSoundSettingsRepository(enabled: Boolean = true) : SoundSettingsRepository {
    override val enabled = MutableStateFlow(enabled)

    override suspend fun setEnabled(enabled: Boolean) {
        this.enabled.value = enabled
    }
}
