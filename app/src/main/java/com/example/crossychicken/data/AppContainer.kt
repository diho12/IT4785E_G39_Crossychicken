package com.example.crossychicken.data

import android.content.Context

/** Manual dependency injection: the app-wide dependencies, created once. */
interface AppContainer {
    val highScoreRepository: HighScoreRepository
    val soundSettingsRepository: SoundSettingsRepository
    val chickenSkinRepository: ChickenSkinRepository
    val coinRepository: CoinRepository
    val gameMapRepository: GameMapRepository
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
    override val coinRepository: CoinRepository by lazy { CoinStore(dataStore) }
    override val gameMapRepository: GameMapRepository by lazy { GameMapStore(dataStore) }
}
