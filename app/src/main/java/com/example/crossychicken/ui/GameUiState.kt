package com.example.crossychicken.ui

import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.GameMap

enum class Screen { START, CUSTOMIZE, PLAYING, PAUSED }

/** High-level app state only; per-frame state (cars, logs, camera) stays in GameEngine. */
data class GameUiState(
    val screen: Screen = Screen.START,
    val soundOn: Boolean = true,
    val bestScore: Int = 0,
    val coins: Int = 0,
    val skin: ChickenSkin = ChickenSkin.CLASSIC,
    val ownedSkins: Set<ChickenSkin> = setOf(ChickenSkin.CLASSIC),
    val map: GameMap = GameMap.MEADOW
)
