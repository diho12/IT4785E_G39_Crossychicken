package com.example.crossychicken.ui

import com.example.crossychicken.data.MusicTrack
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.GameMap

enum class Screen { START, CUSTOMIZE, PLAYING, PAUSED }

/** High-level app state only; per-frame state (cars, logs, camera) stays in GameEngine. */
data class GameUiState(
    val screen: Screen = Screen.START,
    val soundOn: Boolean = true,
    /** Off until the saved setting is loaded, so the music never starts by mistake. */
    val musicOn: Boolean = false,
    val bestScore: Int = 0,
    val coins: Int = 0,
    val skin: ChickenSkin = ChickenSkin.CLASSIC,
    val ownedSkins: Set<ChickenSkin> = setOf(ChickenSkin.CLASSIC),
    val map: GameMap = GameMap.MEADOW
) {
    /** Null means silence. */
    val musicTrack: MusicTrack?
        get() = when (screen) {
            Screen.START, Screen.CUSTOMIZE -> MusicTrack.MENU
            Screen.PLAYING -> MusicTrack.GAME
            Screen.PAUSED -> null
        }.takeIf { musicOn }
}
