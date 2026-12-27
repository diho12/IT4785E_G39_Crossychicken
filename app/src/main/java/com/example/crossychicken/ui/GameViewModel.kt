package com.example.crossychicken.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.crossychicken.CrossyChickenApplication
import com.example.crossychicken.data.HighScoreRepository
import com.example.crossychicken.data.SoundSettingsRepository
import com.example.crossychicken.game.GameEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class GameViewModel(
    private val highScoreRepository: HighScoreRepository,
    private val soundSettingsRepository: SoundSettingsRepository
) : ViewModel() {

    /** Held here so a run survives the activity being recreated. */
    val engine = GameEngine()

    private val _uiState = MutableStateFlow(
        GameUiState(
            soundOn = soundSettingsRepository.enabled,
            bestScore = highScoreRepository.best
        )
    )
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun play() = show(Screen.PLAYING)

    fun pause() = show(Screen.PAUSED)

    fun resume() = show(Screen.PLAYING)

    fun goToMenu() {
        _uiState.update { it.copy(screen = Screen.START, bestScore = highScoreRepository.best) }
    }

    fun toggleSound() {
        val soundOn = !soundSettingsRepository.enabled
        soundSettingsRepository.enabled = soundOn
        _uiState.update { it.copy(soundOn = soundOn) }
    }

    private fun show(screen: Screen) {
        _uiState.update { it.copy(screen = screen) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CrossyChickenApplication).container
                GameViewModel(container.highScoreRepository, container.soundSettingsRepository)
            }
        }
    }
}
