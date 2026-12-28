package com.example.crossychicken.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private const val FADE_IN_MS = 120
private const val FADE_OUT_MS = 220

/** Hides a change of screen behind a quick white flash. */
@Stable
class WhiteFlash(private val scope: CoroutineScope) {
    private val alpha = Animatable(0f)

    /** Runs [change] at the moment everything is white. Taps during a flash are ignored. */
    fun cover(change: () -> Unit) {
        if (alpha.isRunning) return
        scope.launch {
            alpha.animateTo(1f, tween(FADE_IN_MS))
            change()
            alpha.animateTo(0f, tween(FADE_OUT_MS))
        }
    }

    /** Draws the flash on top; reading alpha while drawing avoids recomposing every frame. */
    fun Modifier.whiteFlash(): Modifier = drawWithContent {
        drawContent()
        if (alpha.value > 0f) drawRect(Color.White, alpha = alpha.value)
    }
}

@Composable
fun rememberWhiteFlash(): WhiteFlash {
    val scope = rememberCoroutineScope()
    return remember(scope) { WhiteFlash(scope) }
}
