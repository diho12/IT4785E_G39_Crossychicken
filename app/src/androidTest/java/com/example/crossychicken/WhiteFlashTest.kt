package com.example.crossychicken

import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.crossychicken.ui.components.WhiteFlash
import com.example.crossychicken.ui.components.rememberWhiteFlash
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WhiteFlashTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun whiteFlash_TappedTwice_ScreenChangesOnceWhenWhite() {
        lateinit var flash: WhiteFlash
        var changes = 0
        composeRule.setContent {
            flash = rememberWhiteFlash()
            Box(with(flash) { Modifier.whiteFlash() }) {}
        }
        composeRule.mainClock.autoAdvance = false

        composeRule.runOnUiThread { flash.cover { changes++ } }
        composeRule.mainClock.advanceTimeBy(50)
        composeRule.runOnUiThread { flash.cover { changes++ } }
        assertEquals("still fading to white", 0, changes)

        composeRule.mainClock.advanceTimeBy(1000)
        assertEquals(1, changes)
    }
}
