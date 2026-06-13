package com.pastamon.presentation.screens.title

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pastamon.data.local.database.dao.PlayerDao
import com.pastamon.engine.save.SaveManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for the Title Screen.
 */
data class TitleUiState(
    /** Whether a save file exists */
    val saveExists: Boolean = false,
    /** Whether we're currently checking for save data */
    val isLoading: Boolean = true,
    /** The app version string */
    val versionNumber: String = "v0.1.0-alpha",
    /** Player name from save (if exists) */
    val savedPlayerName: String? = null,
    /** Last save timestamp (if exists) */
    val lastSaveTime: Long? = null
)

/**
 * Navigation events from the Title Screen.
 */
sealed class TitleNavigationEvent {
    /** Navigate to new game screen */
    data object NavigateToNewGame : TitleNavigationEvent()
    /** Navigate to continue/load game */
    data object NavigateToContinue : TitleNavigationEvent()
    /** Navigate to options screen */
    data object NavigateToOptions : TitleNavigationEvent()
}

/**
 * ViewModel for the Title Screen.
 * Handles save file detection and navigation events.
 */
@HiltViewModel
class TitleViewModel @Inject constructor(
    private val playerDao: PlayerDao,
    private val saveManager: SaveManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(TitleUiState())
    val uiState: StateFlow<TitleUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<TitleNavigationEvent>()
    val navigationEvent: SharedFlow<TitleNavigationEvent> = _navigationEvent.asSharedFlow()

    init {
        checkSaveFile()
    }

    /**
     * Check if a save file exists in the database.
     */
    private fun checkSaveFile() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            try {
                val player = playerDao.getPlayer()
                _uiState.update {
                    it.copy(
                        saveExists = player != null,
                        savedPlayerName = player?.name,
                        lastSaveTime = player?.lastSaveTime,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        saveExists = false,
                        isLoading = false
                    )
                }
            }
        }
    }

    /**
     * Called when the user wants to start a new game.
     * If a save exists, this may trigger a confirmation dialog.
     */
    fun onNewGameClicked() {
        viewModelScope.launch {
            _navigationEvent.emit(TitleNavigationEvent.NavigateToNewGame)
        }
    }

    /**
     * Called when the user wants to continue their game.
     */
    fun onContinueClicked() {
        viewModelScope.launch {
            _navigationEvent.emit(TitleNavigationEvent.NavigateToContinue)
        }
    }

    /**
     * Called when the user wants to access options.
     */
    fun onOptionsClicked() {
        viewModelScope.launch {
            _navigationEvent.emit(TitleNavigationEvent.NavigateToOptions)
        }
    }

    /**
     * Delete the current save file.
     * Used when starting a new game overwrites existing data.
     */
    fun deleteSaveFile() {
        viewModelScope.launch {
            try {
                saveManager.deleteSave()
                _uiState.update {
                    it.copy(
                        saveExists = false,
                        savedPlayerName = null,
                        lastSaveTime = null
                    )
                }
            } catch (e: Exception) {
                // Handle deletion error silently or log
            }
        }
    }

    /**
     * Refresh save file status.
     * Called when returning to the title screen.
     */
    fun refresh() {
        checkSaveFile()
    }
}
