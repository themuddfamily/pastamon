package com.pastamon.presentation.screens.menu

import com.pastamon.core.base.BaseViewModel
import com.pastamon.data.local.preferences.GamePreferences
import com.pastamon.engine.audio.AudioEngine
import com.pastamon.engine.audio.SfxSound
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

/**
 * ViewModel for the Options screen.
 * Manages game settings like audio volume, text speed, and battle animations.
 */
@HiltViewModel
class OptionsViewModel @Inject constructor(
    private val gamePreferences: GamePreferences,
    private val audioEngine: AudioEngine
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(OptionsUiState())
    val uiState: StateFlow<OptionsUiState> = _uiState.asStateFlow()

    init {
        loadSettings()
    }

    /**
     * Loads current settings from preferences.
     */
    private fun loadSettings() {
        _uiState.value = _uiState.value.copy(
            musicVolume = gamePreferences.musicVolume,
            sfxVolume = gamePreferences.sfxVolume,
            textSpeed = TextSpeed.entries.find { it.value == gamePreferences.textSpeed } ?: TextSpeed.NORMAL,
            battleAnimations = gamePreferences.battleAnimations
        )
    }

    /**
     * Sets the music volume (0.0 to 1.0).
     */
    fun setMusicVolume(volume: Float) {
        val clampedVolume = volume.coerceIn(0f, 1f)
        gamePreferences.musicVolume = clampedVolume
        _uiState.value = _uiState.value.copy(musicVolume = clampedVolume)

        applyMusicVolume(clampedVolume)
    }

    /**
     * Sets the SFX volume (0.0 to 1.0).
     */
    fun setSfxVolume(volume: Float) {
        val clampedVolume = volume.coerceIn(0f, 1f)
        gamePreferences.sfxVolume = clampedVolume
        _uiState.value = _uiState.value.copy(sfxVolume = clampedVolume)

        applySfxVolume(clampedVolume)

        // Play a test sound effect so user can hear the new volume
        playTestSfx()
    }

    /**
     * Sets the text display speed.
     */
    fun setTextSpeed(speed: TextSpeed) {
        gamePreferences.textSpeed = speed.value
        _uiState.value = _uiState.value.copy(textSpeed = speed)
    }

    /**
     * Enables or disables battle animations.
     */
    fun setBattleAnimations(enabled: Boolean) {
        gamePreferences.battleAnimations = enabled
        _uiState.value = _uiState.value.copy(battleAnimations = enabled)
    }

    /**
     * Resets all settings to default values.
     */
    fun resetToDefaults() {
        setMusicVolume(1.0f)
        setSfxVolume(1.0f)
        setTextSpeed(TextSpeed.NORMAL)
        setBattleAnimations(true)
    }

    /**
     * Applies the music volume to the audio engine.
     * Takes effect immediately on any playing music.
     */
    private fun applyMusicVolume(volume: Float) {
        audioEngine.setMusicVolume(volume)
    }

    /**
     * Applies the SFX volume to the audio engine.
     */
    private fun applySfxVolume(volume: Float) {
        audioEngine.setSfxVolume(volume)
    }

    /**
     * Plays a test sound effect for volume preview.
     */
    private fun playTestSfx() {
        audioEngine.playSfx(SfxSound.BUTTON_CLICK)
    }

    /**
     * Gets the text display delay in milliseconds based on current speed.
     */
    fun getTextDelayMs(): Long {
        return when (_uiState.value.textSpeed) {
            TextSpeed.SLOW -> 80L
            TextSpeed.NORMAL -> 40L
            TextSpeed.FAST -> 20L
        }
    }
}

/**
 * UI state for the Options screen.
 */
data class OptionsUiState(
    val musicVolume: Float = 1.0f,
    val sfxVolume: Float = 1.0f,
    val textSpeed: TextSpeed = TextSpeed.NORMAL,
    val battleAnimations: Boolean = true
)
