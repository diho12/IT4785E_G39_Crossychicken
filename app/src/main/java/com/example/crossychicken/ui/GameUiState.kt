package com.example.crossychicken.ui

enum class Screen { START, PLAYING, PAUSED }

/** High-level app state only; per-frame state (cars, logs, camera) stays in GameEngine. */
data class GameUiState(
    val screen: Screen = Screen.START,
    val soundOn: Boolean = true,
    val bestScore: Int = 0
)
