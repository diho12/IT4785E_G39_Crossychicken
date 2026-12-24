package com.example.crossychicken

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.crossychicken.game.Direction
import com.example.crossychicken.game.GameView
import com.example.crossychicken.ui.theme.CrossyChickenTheme

private enum class Screen { START, PLAYING, PAUSED }

class MainActivity : ComponentActivity() {

    private lateinit var gameView: GameView
    private var screen by mutableStateOf(Screen.START)
    private var soundOn by mutableStateOf(true)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gameView = GameView(this)
        soundOn = gameView.soundEnabled

        setContent {
            CrossyChickenTheme(darkTheme = false, dynamicColor = false) {
                BackHandler(enabled = screen != Screen.START) {
                    if (screen == Screen.PLAYING) pauseGame() else resumeGame()
                }

                Box(Modifier.fillMaxSize()) {
                    AndroidView(factory = { gameView }, modifier = Modifier.fillMaxSize())

                    when (screen) {
                        Screen.START -> StartScreen(
                            best = gameView.highScore,
                            soundOn = soundOn,
                            onToggleSound = ::toggleSound,
                            onPlay = ::play
                        )

                        Screen.PLAYING -> PauseButton(onClick = ::pauseGame)

                        Screen.PAUSED -> PauseMenu(
                            soundOn = soundOn,
                            onToggleSound = ::toggleSound,
                            onResume = ::resumeGame,
                            onRestart = ::play,
                            onMainMenu = ::toMenu
                        )
                    }
                }
            }
        }
    }

    // ---------- screen transitions ----------

    private fun play() {
        gameView.startNewGame()
        screen = Screen.PLAYING
    }

    private fun pauseGame() {
        gameView.isPaused = true
        screen = Screen.PAUSED
    }

    private fun resumeGame() {
        gameView.isPaused = false
        screen = Screen.PLAYING
    }

    private fun toMenu() {
        gameView.isPaused = true
        screen = Screen.START
    }

    private fun toggleSound() {
        soundOn = !soundOn
        gameView.soundEnabled = soundOn
    }

    override fun onDestroy() {
        super.onDestroy()
        gameView.release()
    }

    // ---------- keyboard (WASD / arrows) ----------

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (screen != Screen.PLAYING) return super.onKeyDown(keyCode, event)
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
        if (screen == Screen.PLAYING) pauseGame()
        gameView.pause()
    }

    override fun onResume() {
        super.onResume()
        gameView.resume()
    }
}

// ---------- Compose UI ----------

@Composable
private fun StartScreen(
    best: Int,
    soundOn: Boolean,
    onToggleSound: () -> Unit,
    onPlay: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color(0xFF7CCB5B)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Crossy Chicken", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(8.dp))
        Text("Best: $best", fontSize = 20.sp, color = Color.White)
        Spacer(Modifier.height(32.dp))
        Button(onClick = onPlay) { Text("Play", fontSize = 22.sp) }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(onClick = onToggleSound) {
            Text(if (soundOn) "Sound: On" else "Sound: Off", color = Color.White)
        }
    }
}

@Composable
private fun PauseButton(onClick: () -> Unit) {
    Box(Modifier.fillMaxSize()) {
        OutlinedButton(
            onClick = onClick,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(8.dp)
        ) { Text("II", fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun PauseMenu(
    soundOn: Boolean,
    onToggleSound: () -> Unit,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onMainMenu: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
            .clickable(onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Paused", fontSize = 36.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onResume, modifier = Modifier.width(200.dp)) { Text("Resume") }
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRestart, modifier = Modifier.width(200.dp)) { Text("Restart") }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onToggleSound, modifier = Modifier.width(200.dp)) {
                Text(if (soundOn) "Sound: On" else "Sound: Off", color = Color.White)
            }
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onMainMenu, modifier = Modifier.width(200.dp)) {
                Text("Main Menu", color = Color.White)
            }
        }
    }
}
