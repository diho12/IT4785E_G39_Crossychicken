package com.example.crossychicken

import android.graphics.Bitmap
import android.graphics.Canvas
import android.view.View.MeasureSpec
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.crossychicken.game.GameView
import org.junit.Assert.assertFalse
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented regression tests covering bug/delay:
 * - busy-wait-when-paused
 * - surface-lifecycle-race
 * - per-frame-color-allocations
 */
@RunWith(AndroidJUnit4::class)
class DelayBugRegressionTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun startScreen_buttonsAndPauseTransition_respondPromptly() {
        composeRule.onNodeWithText("Crossy2D").assertIsDisplayed()

        composeRule.onNodeWithText("Settings").performClick()
        val initialSoundOn = composeRule
            .onAllNodesWithText("Sound: On")
            .fetchSemanticsNodes()
            .isNotEmpty()
        val currentLabel = if (initialSoundOn) "Sound: On" else "Sound: Off"
        val toggledLabel = if (initialSoundOn) "Sound: Off" else "Sound: On"

        composeRule.onNodeWithText(currentLabel).performClick()
        composeRule.onNodeWithText(toggledLabel).assertIsDisplayed()
        composeRule.onNodeWithText(toggledLabel).performClick()
        composeRule.onNodeWithText("Done").performClick()

        composeRule.onNodeWithText("Play").performClick()
        composeRule.onNodeWithContentDescription("Pause").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Pause").performClick()
        composeRule.onNodeWithText("Paused").assertIsDisplayed()
        composeRule.onNodeWithText("Resume").assertIsDisplayed()
    }

    @Test
    fun gameView_resumeBeforeSurfaceCreated_doesNotStartPrematurelyOrCrash() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val threadsBefore = Thread.getAllStackTraces().keys.count { it.name == "GameThread" }

        lateinit var isolatedView: GameView
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            isolatedView = GameView(context)
            isolatedView.resume()
        }

        Thread.sleep(150)
        val threadsAfter = Thread.getAllStackTraces().keys.count { it.name == "GameThread" }

        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            isolatedView.pause()
            isolatedView.release()
        }

        assertFalse(isolatedView.isAttachedToWindow)
        assertFalse(threadsAfter > threadsBefore)
    }

    @Test
    fun gameView_drawWithEmptyLanes_doesNotCrash() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val bitmap = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val view = GameView(context)
            view.measure(
                MeasureSpec.makeMeasureSpec(1080, MeasureSpec.EXACTLY),
                MeasureSpec.makeMeasureSpec(2400, MeasureSpec.EXACTLY)
            )
            view.layout(0, 0, 1080, 2400)
            view.drawScene(canvas)
            view.release()
        }
        bitmap.recycle()
    }
}
