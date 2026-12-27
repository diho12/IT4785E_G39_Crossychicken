package com.example.crossychicken.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Draws the game with the current menu on top. State comes in, user actions go out. */
@Composable
fun CrossyChickenApp(
    uiState: GameUiState,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMainMenu: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier,
    game: @Composable () -> Unit
) {
    BackHandler(enabled = uiState.screen != Screen.START) {
        if (uiState.screen == Screen.PLAYING) onPause() else onResume()
    }

    Box(modifier.fillMaxSize()) {
        game()

        when (uiState.screen) {
            Screen.START -> StartScreen(
                best = uiState.bestScore,
                soundOn = uiState.soundOn,
                onToggleSound = onToggleSound,
                onPlay = onPlay
            )

            Screen.PLAYING -> PauseButton(onClick = onPause)

            Screen.PAUSED -> PauseMenu(
                soundOn = uiState.soundOn,
                onToggleSound = onToggleSound,
                onResume = onResume,
                onRestart = onPlay,
                onMainMenu = onMainMenu
            )
        }
    }
}
