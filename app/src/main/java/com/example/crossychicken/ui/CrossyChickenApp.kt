package com.example.crossychicken.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.GameMap
import com.example.crossychicken.ui.components.rememberWhiteFlash

/** Draws the game with the current menu on top. State comes in, user actions go out. */
@Composable
fun CrossyChickenApp(
    uiState: GameUiState,
    onPlay: () -> Unit,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onMainMenu: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onCustomize: () -> Unit,
    onSelectSkin: (ChickenSkin) -> Unit,
    onBuySkin: (ChickenSkin) -> Unit,
    onSelectMap: (GameMap) -> Unit,
    modifier: Modifier = Modifier,
    game: @Composable () -> Unit
) {
    val flash = rememberWhiteFlash()
    var showSettings by rememberSaveable { mutableStateOf(false) }

    BackHandler(enabled = uiState.screen != Screen.START) {
        when (uiState.screen) {
            Screen.PLAYING -> onPause()
            Screen.PAUSED -> onResume()
            else -> onMainMenu()
        }
    }

    Box(with(flash) { modifier.fillMaxSize().whiteFlash() }) {
        game()

        when (uiState.screen) {
            Screen.START -> StartScreen(
                best = uiState.bestScore,
                coins = uiState.coins,
                skin = uiState.skin,
                map = uiState.map,
                onPlay = { flash.cover(onPlay) },
                onCustomize = onCustomize,
                onSettings = { showSettings = true }
            )

            Screen.CUSTOMIZE -> CustomizeScreen(
                selected = uiState.skin,
                owned = uiState.ownedSkins,
                coins = uiState.coins,
                map = uiState.map,
                onSelect = onSelectSkin,
                onBuy = onBuySkin,
                onSelectMap = onSelectMap,
                onDone = onMainMenu
            )

            Screen.PLAYING -> PauseButton(onClick = onPause)

            Screen.PAUSED -> PauseMenu(
                skin = uiState.skin,
                onResume = onResume,
                onRestart = onPlay,
                onSettings = { showSettings = true },
                onMainMenu = { flash.cover(onMainMenu) }
            )
        }
    }

    if (showSettings) {
        SettingsDialog(
            musicOn = uiState.musicOn,
            soundOn = uiState.soundOn,
            onToggleMusic = onToggleMusic,
            onToggleSound = onToggleSound,
            onDismiss = { showSettings = false }
        )
    }
}
