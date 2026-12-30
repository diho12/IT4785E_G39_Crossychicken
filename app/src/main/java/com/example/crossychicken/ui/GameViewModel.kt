package com.example.crossychicken.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.crossychicken.CrossyChickenApplication
import com.example.crossychicken.data.ChickenSkinRepository
import com.example.crossychicken.data.CoinRepository
import com.example.crossychicken.data.GameMapRepository
import com.example.crossychicken.data.HighScoreRepository
import com.example.crossychicken.data.SoundSettingsRepository
import com.example.crossychicken.game.GameEngine
import com.example.crossychicken.game.model.ChickenSkin
import com.example.crossychicken.game.model.GameMap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class GameViewModel(
    private val highScoreRepository: HighScoreRepository,
    private val soundSettingsRepository: SoundSettingsRepository,
    private val chickenSkinRepository: ChickenSkinRepository,
    private val coinRepository: CoinRepository,
    private val gameMapRepository: GameMapRepository
) : ViewModel() {

    /** Held here so a run survives the activity being recreated. */
    val engine = GameEngine()

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            highScoreRepository.best.collect { best ->
                _uiState.update { it.copy(bestScore = best) }
            }
        }
        viewModelScope.launch {
            coinRepository.total.collect { coins -> _uiState.update { it.copy(coins = coins) } }
        }
        viewModelScope.launch {
            chickenSkinRepository.owned.collect { owned ->
                _uiState.update { it.copy(ownedSkins = owned) }
            }
        }
        viewModelScope.launch {
            // read once: from here on only toggleSound() and toggleMusic() change them
            val soundOn = soundSettingsRepository.enabled.first()
            val musicOn = soundSettingsRepository.musicEnabled.first()
            _uiState.update { it.copy(soundOn = soundOn, musicOn = musicOn) }
        }
        viewModelScope.launch {
            // read once as well: afterwards only selectSkin() and buySkin() change it
            val skin = chickenSkinRepository.selected.first()
            _uiState.update { it.copy(skin = skin) }
        }
        viewModelScope.launch {
            val map = gameMapRepository.selected.first()
            _uiState.update { it.copy(map = map) }
        }
    }

    fun play() = show(Screen.PLAYING)

    fun pause() = show(Screen.PAUSED)

    fun resume() = show(Screen.PLAYING)

    fun goToMenu() = show(Screen.START)

    fun customize() = show(Screen.CUSTOMIZE)

    fun selectSkin(skin: ChickenSkin) {
        if (skin !in _uiState.value.ownedSkins) return
        _uiState.update { it.copy(skin = skin) }
        viewModelScope.launch { chickenSkinRepository.select(skin) }
    }

    fun selectMap(map: GameMap) {
        _uiState.update { it.copy(map = map) }
        viewModelScope.launch { gameMapRepository.select(map) }
    }

    /** A chicken that was just bought is selected right away. */
    fun buySkin(skin: ChickenSkin) {
        viewModelScope.launch {
            if (chickenSkinRepository.buy(skin)) _uiState.update { it.copy(skin = skin) }
        }
    }

    fun toggleSound() {
        val soundOn = !_uiState.value.soundOn
        _uiState.update { it.copy(soundOn = soundOn) }
        viewModelScope.launch { soundSettingsRepository.setEnabled(soundOn) }
    }

    fun toggleMusic() {
        val musicOn = !_uiState.value.musicOn
        _uiState.update { it.copy(musicOn = musicOn) }
        viewModelScope.launch { soundSettingsRepository.setMusicEnabled(musicOn) }
    }

    /** Called from the game thread when a run ends. */
    fun saveScore(score: Int) {
        viewModelScope.launch { highScoreRepository.submit(score) }
    }

    /** Called from the game thread for every coin, so none is lost if the app is closed. */
    fun collectCoin() {
        viewModelScope.launch { coinRepository.add(1) }
    }

    private fun show(screen: Screen) {
        _uiState.update { it.copy(screen = screen) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val container = (this[APPLICATION_KEY] as CrossyChickenApplication).container
                GameViewModel(
                    container.highScoreRepository,
                    container.soundSettingsRepository,
                    container.chickenSkinRepository,
                    container.coinRepository,
                    container.gameMapRepository
                )
            }
        }
    }
}
