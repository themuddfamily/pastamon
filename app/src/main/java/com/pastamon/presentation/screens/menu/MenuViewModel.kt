package com.pastamon.presentation.screens.menu

import com.pastamon.core.base.BaseViewModel
import com.pastamon.data.local.preferences.GamePreferences
import com.pastamon.domain.repository.PlayerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import java.util.Locale
import javax.inject.Inject

/**
 * ViewModel for the main menu screen.
 * Manages player data display and save/load operations.
 */
@HiltViewModel
class MenuViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val gamePreferences: GamePreferences
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        loadPlayerData()
    }

    /**
     * Loads player data from the repository.
     */
    private fun loadPlayerData() {
        safeLaunch {
            playerRepository.getPlayer().collect { player ->
                _uiState.value = _uiState.value.copy(
                    playerName = player.name,
                    money = player.money,
                    playTimeSeconds = player.playTimeSeconds,
                    formattedPlayTime = formatPlayTime(player.playTimeSeconds),
                    badgeCount = player.badges.size,
                    currentLocation = player.currentLocation
                )
            }
        }
    }

    /**
     * Saves the current game state.
     */
    fun saveGame() {
        safeLaunch {
            val player = playerRepository.getPlayer().first()
            playerRepository.savePlayer(
                player.copy(lastSaveTime = System.currentTimeMillis())
            )
            gamePreferences.hasSaveFile = true
            gamePreferences.lastPlayedTime = System.currentTimeMillis()

            _uiState.value = _uiState.value.copy(
                saveMessage = "Game saved!",
                showSaveConfirmation = true
            )
        }
    }

    /**
     * Clears the save confirmation message.
     */
    fun clearSaveMessage() {
        _uiState.value = _uiState.value.copy(
            saveMessage = null,
            showSaveConfirmation = false
        )
    }

    /**
     * Handles returning to the title screen.
     * Saves play time before exiting.
     */
    fun returnToTitle() {
        safeLaunch {
            val player = playerRepository.getPlayer().first()
            playerRepository.updatePlayTime(player.playTimeSeconds)
        }
    }

    /**
     * Formats play time from seconds to HH:MM format.
     */
    private fun formatPlayTime(seconds: Long): String {
        val hours = seconds / 3600
        val minutes = (seconds % 3600) / 60
        return String.format(Locale.US, "%d:%02d", hours, minutes)
    }
}

/**
 * UI state for the menu screen.
 */
data class MenuUiState(
    val playerName: String = "Player",
    val money: Int = 0,
    val playTimeSeconds: Long = 0,
    val formattedPlayTime: String = "0:00",
    val badgeCount: Int = 0,
    val currentLocation: String = "",
    val saveMessage: String? = null,
    val showSaveConfirmation: Boolean = false
)
