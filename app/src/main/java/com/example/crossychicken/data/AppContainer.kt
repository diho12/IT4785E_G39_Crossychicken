package com.example.crossychicken.data

import android.content.Context

/** Manual dependency injection: the app-wide dependencies, created once. */
interface AppContainer {
    val highScoreRepository: HighScoreRepository
    val soundSettingsRepository: SoundSettingsRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    override val highScoreRepository: HighScoreRepository by lazy { HighScoreStore(context) }
    override val soundSettingsRepository: SoundSettingsRepository by lazy {
        SoundSettingsStore(context)
    }
}
