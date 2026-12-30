package com.example.crossychicken

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.crossychicken.data.MusicPlayer
import com.example.crossychicken.game.Direction
import com.example.crossychicken.game.GameView
import com.example.crossychicken.ui.CrossyChickenApp
import com.example.crossychicken.ui.GameViewModel
import com.example.crossychicken.ui.Screen
import com.example.crossychicken.ui.theme.CrossyChickenTheme

class MainActivity : ComponentActivity() {

    private val viewModel: GameViewModel by viewModels { GameViewModel.Factory }
    private lateinit var gameView: GameView
    private lateinit var musicPlayer: MusicPlayer

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gameView = GameView(this, viewModel.engine)
        gameView.onGameOver = viewModel::saveScore
        gameView.onCoinCollected = viewModel::collectCoin
        musicPlayer = MusicPlayer(this)

        setContent {
            val uiState by viewModel.uiState.collectAsState()
            LaunchedEffect(uiState.musicTrack) { musicPlayer.track = uiState.musicTrack }
            CrossyChickenTheme {
                CrossyChickenApp(
                    uiState = uiState,
                    onPlay = ::play,
                    onPause = ::pauseGame,
                    onResume = ::resumeGame,
                    onMainMenu = ::toMenu,
                    onToggleSound = viewModel::toggleSound,
                    onToggleMusic = viewModel::toggleMusic,
                    onCustomize = viewModel::customize,
                    onSelectSkin = viewModel::selectSkin,
                    onBuySkin = viewModel::buySkin,
                    onSelectMap = viewModel::selectMap
                ) {
                    AndroidView(
                        factory = { gameView },
                        modifier = Modifier.fillMaxSize(),
                        update = { view ->
                            view.bestScore = uiState.bestScore
                            view.coins = uiState.coins
                            view.soundOn = uiState.soundOn
                            view.skin = uiState.skin
                            view.map = uiState.map
                        }
                    )
                }
            }
        }
    }

    // ---------- screen transitions ----------

    private fun play() {
        gameView.startNewGame()
        viewModel.play()
    }

    private fun pauseGame() {
        gameView.isPaused = true
        viewModel.pause()
    }

    private fun resumeGame() {
        gameView.isPaused = false
        viewModel.resume()
    }

    private fun toMenu() {
        gameView.isPaused = true
        viewModel.goToMenu()
    }

    override fun onDestroy() {
        super.onDestroy()
        gameView.release()
        musicPlayer.release()
    }

    // ---------- keyboard (WASD / arrows) ----------

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (viewModel.uiState.value.screen != Screen.PLAYING) return super.onKeyDown(keyCode, event)
        if (event.repeatCount > 0) return true
        val dir = when (keyCode) {
            KeyEvent.KEYCODE_W, KeyEvent.KEYCODE_DPAD_UP -> Direction.UP
            KeyEvent.KEYCODE_S, KeyEvent.KEYCODE_DPAD_DOWN -> Direction.DOWN
            KeyEvent.KEYCODE_A, KeyEvent.KEYCODE_DPAD_LEFT -> Direction.LEFT
            KeyEvent.KEYCODE_D, KeyEvent.KEYCODE_DPAD_RIGHT -> Direction.RIGHT
            else -> return super.onKeyDown(keyCode, event)
        }
        gameView.move(dir)
        return true
    }

    // ---------- lifecycle: leaving the app opens the pause menu ----------

    override fun onPause() {
        super.onPause()
        if (viewModel.uiState.value.screen == Screen.PLAYING) pauseGame()
        gameView.pause()
        musicPlayer.pause()
    }

    override fun onResume() {
        super.onResume()
        gameView.resume()
        musicPlayer.resume()
    }
}
