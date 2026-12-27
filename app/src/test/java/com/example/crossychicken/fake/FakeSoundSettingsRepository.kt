package com.example.crossychicken.fake

import com.example.crossychicken.data.SoundSettingsRepository

class FakeSoundSettingsRepository(override var enabled: Boolean = true) : SoundSettingsRepository
