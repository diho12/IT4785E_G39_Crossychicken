package com.example.crossychicken.ui

import com.example.crossychicken.fake.FakeChickenSkinRepository
import com.example.crossychicken.fake.FakeCoinRepository
import com.example.crossychicken.fake.FakeGameMapRepository
import com.example.crossychicken.fake.FakeHighScoreRepository
import com.example.crossychicken.fake.FakeSoundSettingsRepository
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.GameMap
import com.example.crossychicken.rules.TestDispatcherRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class GameViewModelTest {
    @get:Rule
    val testDispatcher = TestDispatcherRule()

    private val highScores = FakeHighScoreRepository(best = SAVED_BEST)
    private val soundSettings = FakeSoundSettingsRepository(enabled = true)
    private val chickenSkins = FakeChickenSkinRepository(selected = ChickenSkin.COCOA)
    private val coins = FakeCoinRepository(total = SAVED_COINS)
    private val maps = FakeGameMapRepository(selected = GameMap.DESERT)
    private val viewModel by lazy {
        GameViewModel(highScores, soundSettings, chickenSkins, coins, maps)
    }

    @Test
    fun gameViewModel_Initialization_StartScreenWithSavedValues() = runTest {
        soundSettings.setEnabled(false)

        assertEquals(
            GameUiState(
                screen = Screen.START,
                soundOn = false,
                musicOn = true,
                bestScore = SAVED_BEST,
                coins = SAVED_COINS,
                skin = ChickenSkin.COCOA,
                ownedSkins = setOf(ChickenSkin.CLASSIC, ChickenSkin.COCOA),
                map = GameMap.DESERT
            ),
            viewModel.uiState.value
        )
    }

    @Test
    fun gameViewModel_PlayPauseResume_ScreenFollows() {
        viewModel.play()
        assertEquals(Screen.PLAYING, viewModel.uiState.value.screen)

        viewModel.pause()
        assertEquals(Screen.PAUSED, viewModel.uiState.value.screen)

        viewModel.resume()
        assertEquals(Screen.PLAYING, viewModel.uiState.value.screen)
    }

    @Test
    fun gameViewModel_NewRecordSaved_BestScoreUpdated() {
        viewModel.play()
        viewModel.saveScore(SAVED_BEST + 1)
        viewModel.goToMenu()

        assertEquals(Screen.START, viewModel.uiState.value.screen)
        assertEquals(SAVED_BEST + 1, viewModel.uiState.value.bestScore)
    }

    @Test
    fun gameViewModel_SoundToggledTwice_StateAndSettingStayInSync() {
        viewModel.toggleSound()
        assertFalse(viewModel.uiState.value.soundOn)
        assertFalse(soundSettings.enabled.value)

        viewModel.toggleSound()
        assertTrue(viewModel.uiState.value.soundOn)
        assertTrue(soundSettings.enabled.value)
    }

    @Test
    fun gameViewModel_OwnedSkinSelected_StateAndSettingUpdated() {
        viewModel.customize()
        assertEquals(Screen.CUSTOMIZE, viewModel.uiState.value.screen)

        viewModel.selectSkin(ChickenSkin.CLASSIC)

        assertEquals(ChickenSkin.CLASSIC, viewModel.uiState.value.skin)
        assertEquals(ChickenSkin.CLASSIC, chickenSkins.selected.value)
    }

    @Test
    fun gameViewModel_LockedSkinSelected_NothingChanges() {
        viewModel.selectSkin(ChickenSkin.GOLDEN)

        assertEquals(ChickenSkin.COCOA, viewModel.uiState.value.skin)
        assertEquals(ChickenSkin.COCOA, chickenSkins.selected.value)
    }

    @Test
    fun gameViewModel_SkinBought_OwnedAndSelected() {
        viewModel.buySkin(ChickenSkin.GOLDEN)

        assertEquals(ChickenSkin.GOLDEN, viewModel.uiState.value.skin)
        assertTrue(ChickenSkin.GOLDEN in viewModel.uiState.value.ownedSkins)
    }

    @Test
    fun gameViewModel_NotEnoughCoins_SkinStaysLocked() {
        chickenSkins.canAfford = false

        viewModel.buySkin(ChickenSkin.GOLDEN)

        assertEquals(ChickenSkin.COCOA, viewModel.uiState.value.skin)
        assertFalse(ChickenSkin.GOLDEN in viewModel.uiState.value.ownedSkins)
    }

    @Test
    fun gameViewModel_CoinsCollected_AddedToSavedCoins() {
        viewModel.collectCoin()
        viewModel.collectCoin()

        assertEquals(SAVED_COINS + 2, viewModel.uiState.value.coins)
        assertEquals(SAVED_COINS + 2, coins.total.value)
    }

    @Test
    fun gameViewModel_MusicTurnedOff_SavedWithoutChangingSound() {
        viewModel.toggleMusic()

        assertFalse(viewModel.uiState.value.musicOn)
        assertFalse(soundSettings.musicEnabled.value)
        assertTrue(soundSettings.enabled.value)
    }

    @Test
    fun gameViewModel_MapSelected_StateAndSettingUpdated() {
        viewModel.selectMap(GameMap.SNOW)

        assertEquals(GameMap.SNOW, viewModel.uiState.value.map)
        assertEquals(GameMap.SNOW, maps.selected.value)
    }

    private companion object {
        const val SAVED_BEST = 7
        const val SAVED_COINS = 12
    }
}
