package com.example.crossychicken

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.ui.CustomizeScreen
import com.example.crossychicken.ui.theme.CrossyChickenTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CustomizeScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun customizeScreen_GoldenChickenTapped_OnlyGoldenIsSelected() {
        var selected by mutableStateOf(ChickenSkin.CLASSIC)
        composeRule.setContent {
            CrossyChickenTheme {
                CustomizeScreen(selected = selected, onSelect = { selected = it }, onDone = {})
            }
        }
        composeRule.onNodeWithText("Classic").assertIsSelected()

        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Golden"))
        composeRule.onNodeWithText("Golden").performClick().assertIsSelected()

        assertEquals(ChickenSkin.GOLDEN, selected)
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Classic"))
        composeRule.onNodeWithText("Classic").assertIsNotSelected()
    }
}
