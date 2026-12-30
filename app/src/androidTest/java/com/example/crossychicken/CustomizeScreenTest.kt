package com.example.crossychicken

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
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
import com.example.crossychicken.game.model.GameMap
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

    private var selected by mutableStateOf(ChickenSkin.CLASSIC)
    private var owned by mutableStateOf(setOf(ChickenSkin.CLASSIC, ChickenSkin.COCOA))
    private var map by mutableStateOf(GameMap.MEADOW)
    private val bought = mutableListOf<ChickenSkin>()

    private fun showScreen(coins: Int) = composeRule.setContent {
        CrossyChickenTheme {
            CustomizeScreen(
                selected = selected,
                owned = owned,
                coins = coins,
                map = map,
                onSelect = { selected = it },
                onBuy = { bought += it },
                onSelectMap = { map = it },
                onDone = {}
            )
        }
    }

    private fun tapCard(name: String) {
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(name))
        composeRule.onNodeWithText(name).performClick()
    }

    @Test
    fun customizeScreen_OwnedChickenTapped_IsSelected() {
        showScreen(coins = 0)
        composeRule.onNodeWithText("Classic").assertIsSelected()

        tapCard("Cocoa")

        assertEquals(ChickenSkin.COCOA, selected)
        composeRule.onNodeWithText("Cocoa").assertIsSelected()
        composeRule.onNodeWithText("Classic").assertIsNotSelected()
    }

    @Test
    fun customizeScreen_MapTapped_IsSelected() {
        showScreen(coins = 0)

        composeRule.onNodeWithText("Map").performClick()
        tapCard("Snow")

        assertEquals(GameMap.SNOW, map)
        composeRule.onNodeWithText("Snow").assertIsSelected()
    }

    @Test
    fun customizeScreen_AffordableChickenTapped_BoughtAfterConfirming() {
        showScreen(coins = 400)

        tapCard("Golden")
        assertEquals(emptyList<ChickenSkin>(), bought)
        composeRule.onNodeWithText("Unlock").performClick()

        assertEquals(listOf(ChickenSkin.GOLDEN), bought)
    }

    @Test
    fun customizeScreen_ExpensiveChickenTapped_ShowsMissingCoins() {
        showScreen(coins = 399)

        tapCard("Golden")

        composeRule.onNodeWithText("You need 1 more coin.").assertIsDisplayed()
        composeRule.onNodeWithText("Unlock").assertDoesNotExist()
    }
}
