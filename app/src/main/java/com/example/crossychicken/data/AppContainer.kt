package com.example.crossychicken.data

import android.content.Context

/** Manual dependency injection: the app-wide dependencies, created once. */
interface AppContainer {
    val highScoreRepository: HighScoreRepository
    val soundSettingsRepository: SoundSettingsRepository
    val chickenSkinRepository: ChickenSkinRepository
}

class DefaultAppContainer(context: Context) : AppContainer {
    private val dataStore = context.userPreferencesDataStore

    override val highScoreRepository: HighScoreRepository by lazy { HighScoreStore(dataStore) }
    override val soundSettingsRepository: SoundSettingsRepository by lazy {
        SoundSettingsStore(dataStore)
    }
    override val chickenSkinRepository: ChickenSkinRepository by lazy {
        ChickenSkinStore(dataStore)
    }
}
