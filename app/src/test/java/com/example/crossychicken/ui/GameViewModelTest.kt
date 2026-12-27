package com.example.crossychicken.ui

import com.example.crossychicken.fake.FakeHighScoreRepository
import com.example.crossychicken.fake.FakeSoundSettingsRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameViewModelTest {
    private val highScores = FakeHighScoreRepository(best = SAVED_BEST)
    private val soundSettings = FakeSoundSettingsRepository(enabled = true)
    private val viewModel = GameViewModel(highScores, soundSettings)

    @Test
    fun gameViewModel_Initialization_StartScreenWithSavedValues() {
        assertEquals(
            GameUiState(screen = Screen.START, soundOn = true, bestScore = SAVED_BEST),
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
    fun gameViewModel_BackToMenuAfterNewRecord_BestScoreRefreshed() {
        viewModel.play()
        highScores.submit(SAVED_BEST + 1)

        viewModel.goToMenu()

        assertEquals(Screen.START, viewModel.uiState.value.screen)
        assertEquals(SAVED_BEST + 1, viewModel.uiState.value.bestScore)
    }

    @Test
    fun gameViewModel_SoundToggledTwice_StateAndSettingStayInSync() {
        viewModel.toggleSound()
        assertFalse(viewModel.uiState.value.soundOn)
        assertFalse(soundSettings.enabled)

        viewModel.toggleSound()
        assertTrue(viewModel.uiState.value.soundOn)
        assertTrue(soundSettings.enabled)
    }

    private companion object {
        const val SAVED_BEST = 7
    }
}
