package com.example.crossychicken

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import com.example.crossychicken.game.Direction
import com.example.crossychicken.game.GameView

class MainActivity : ComponentActivity() {
    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        gameView = GameView(this)
        setContentView(gameView)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (event.repeatCount > 0) return true          // one cell per key press, no auto-repeat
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

    override fun onPause() { super.onPause(); gameView.pause() }
    override fun onResume() { super.onResume(); gameView.resume() }
}