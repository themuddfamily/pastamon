package com.pastamon.presentation.screens.newgame

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pastamon.data.local.database.dao.InventoryDao
import com.pastamon.data.local.database.dao.PastamonDao
import com.pastamon.data.local.database.dao.PlayerDao
import com.pastamon.data.local.database.entities.PlayerEntity
import com.pastamon.data.local.database.entities.SavedPastamonEntity
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonNature
import com.pastamon.domain.model.pastamon.PastamonStats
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
 * UI state for the new game flow (character creation and starter selection).
 */
data class NewGameUiState(
    // Character Creation
    val playerName: String = "",
    val nameError: String = "",
    val selectedGender: Gender = Gender.MALE,
    val selectedSkinTone: SkinTone = SkinTone.MEDIUM,
    val selectedHairColor: HairColor = HairColor.BROWN,

    // Starter Selection
    val selectedStarter: StarterPastamon? = null,

    // Process State
    val isCreating: Boolean = false,
    val creationError: String? = null,
    val isComplete: Boolean = false
)

/**
 * Navigation events from the new game flow.
 */
sealed class NewGameNavigationEvent {
    /** Navigate to character creation screen */
    data object NavigateToCharacterCreation : NewGameNavigationEvent()
    /** Navigate to starter selection screen */
    data object NavigateToStarterSelection : NewGameNavigationEvent()
    /** Navigate to the overworld after game creation */
    data object NavigateToOverworld : NewGameNavigationEvent()
    /** Trigger intro cutscene/dialogue */
    data object TriggerIntroCutscene : NewGameNavigationEvent()
}

/**
 * ViewModel for the New Game flow.
 * Handles player customization, starter selection, and new save creation.
 */
@HiltViewModel
class NewGameViewModel @Inject constructor(
    private val playerDao: PlayerDao,
    private val pastamonDao: PastamonDao,
    private val inventoryDao: InventoryDao
) : ViewModel() {

    companion object {
        /**
         * Items every new save starts with.
         * Ids must exist in ItemDataSource's catalog.
         */
        private val STARTING_INVENTORY = mapOf(
            "pasta_bowl" to 5,  // Basic catching bowls
            "fresh_pasta" to 3, // Restores 20 HP
            "antidote" to 2     // Cures poison
        )
    }

    private val _uiState = MutableStateFlow(NewGameUiState())
    val uiState: StateFlow<NewGameUiState> = _uiState.asStateFlow()

    private val _navigationEvent = MutableSharedFlow<NewGameNavigationEvent>()
    val navigationEvent: SharedFlow<NewGameNavigationEvent> = _navigationEvent.asSharedFlow()

    // Character Creation Methods

    /**
     * Set the player's name.
     */
    fun setPlayerName(name: String) {
        _uiState.update {
            it.copy(
                playerName = name,
                nameError = ""
            )
        }
    }

    /**
     * Set the player's gender/style.
     */
    fun setGender(gender: Gender) {
        _uiState.update { it.copy(selectedGender = gender) }
    }

    /**
     * Set the player's skin tone.
     */
    fun setSkinTone(skinTone: SkinTone) {
        _uiState.update { it.copy(selectedSkinTone = skinTone) }
    }

    /**
     * Set the player's hair color.
     */
    fun setHairColor(hairColor: HairColor) {
        _uiState.update { it.copy(selectedHairColor = hairColor) }
    }

    /**
     * Validate the player's name.
     * @return true if name is valid
     */
    fun validateName(): Boolean {
        val name = _uiState.value.playerName.trim()

        if (name.isEmpty()) {
            _uiState.update { it.copy(nameError = "Please enter a name") }
            return false
        }

        if (name.length < 2) {
            _uiState.update { it.copy(nameError = "Name must be at least 2 characters") }
            return false
        }

        if (name.length > 12) {
            _uiState.update { it.copy(nameError = "Name cannot exceed 12 characters") }
            return false
        }

        // Check for invalid characters (allow letters, numbers, spaces, and basic punctuation)
        val validNamePattern = Regex("^[a-zA-Z0-9 .'_-]+$")
        if (!validNamePattern.matches(name)) {
            _uiState.update { it.copy(nameError = "Name contains invalid characters") }
            return false
        }

        _uiState.update { it.copy(nameError = "", playerName = name) }
        return true
    }

    // Starter Selection Methods

    /**
     * Set the selected starter Pastamon.
     */
    fun setSelectedStarter(starter: StarterPastamon) {
        _uiState.update { it.copy(selectedStarter = starter) }
    }

    /**
     * Clear the starter selection.
     */
    fun clearStarterSelection() {
        _uiState.update { it.copy(selectedStarter = null) }
    }

    // Game Creation Methods

    /**
     * Create the new game save file.
     * Initializes the player and their starter Pastamon.
     */
    fun createNewGame() {
        viewModelScope.launch {
            _uiState.update { it.copy(isCreating = true, creationError = null) }

            try {
                val state = _uiState.value
                val starter = state.selectedStarter
                    ?: throw IllegalStateException("No starter selected")

                // Create player entity
                val playerEntity = PlayerEntity(
                    id = 1L, // Single save file
                    name = state.playerName.trim(),
                    gender = state.selectedGender.name,
                    skinTone = state.selectedSkinTone.ordinal,
                    hairColor = state.selectedHairColor.ordinal,
                    money = 3000, // Starting money
                    badges = "", // No badges yet
                    currentLocation = "tagliatelle_town", // Starting town
                    playTime = 0L,
                    storyProgress = 0,
                    lastSaveTime = System.currentTimeMillis()
                )

                // Create starter Pastamon
                val starterInstance = createStarterPastamon(
                    speciesId = starterSpeciesId(starter.id),
                    trainerName = state.playerName.trim()
                )

                val starterEntity = SavedPastamonEntity(
                    id = 0L, // Auto-generate
                    speciesId = starterInstance.speciesId,
                    nickname = null,
                    level = starterInstance.level,
                    experience = starterInstance.experience,
                    currentHp = starterInstance.currentHp,
                    freshness = starterInstance.freshness,
                    natureId = starterInstance.nature.name,
                    ivHp = starterInstance.ivs.hp,
                    ivAtk = starterInstance.ivs.attack,
                    ivDef = starterInstance.ivs.defense,
                    ivSpd = starterInstance.ivs.speed,
                    ivSpecAtk = starterInstance.ivs.specialAttack,
                    ivSpecDef = starterInstance.ivs.specialDefense,
                    evHp = 0,
                    evAtk = 0,
                    evDef = 0,
                    evSpd = 0,
                    evSpecAtk = 0,
                    evSpecDef = 0,
                    move1 = starterInstance.moves.getOrNull(0),
                    move2 = starterInstance.moves.getOrNull(1),
                    move3 = null,
                    move4 = null,
                    heldItem = null,
                    friendship = 70,
                    caughtLocation = "tagliatelle_town",
                    caughtTime = System.currentTimeMillis(),
                    originalTrainer = state.playerName.trim(),
                    isInParty = true,
                    partyPosition = 0,
                    lastFreshnessUpdate = System.currentTimeMillis()
                )

                // Clear any leftover data from a previous save so New Game
                // starts clean (the player row is replaced by id; Pastamon and
                // inventory rows would otherwise accumulate across saves).
                pastamonDao.deleteAll()
                inventoryDao.deleteAll()

                // Save to database
                playerDao.insert(playerEntity)
                pastamonDao.insert(starterEntity)

                // Seed the starting inventory
                STARTING_INVENTORY.forEach { (itemId, quantity) ->
                    inventoryDao.setItemQuantity(itemId, quantity)
                }

                _uiState.update {
                    it.copy(
                        isCreating = false,
                        isComplete = true
                    )
                }

                // Trigger navigation to overworld
                _navigationEvent.emit(NewGameNavigationEvent.NavigateToOverworld)

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isCreating = false,
                        creationError = "Failed to create save: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Creates a starter Pastamon instance with bonus IVs.
     */
    private fun createStarterPastamon(speciesId: Int, trainerName: String): PastamonInstance {
        // Generate IVs with at least 3 perfect stats
        val baseIvs = PastamonStats.randomIVs()
        val statsArray = intArrayOf(
            baseIvs.hp, baseIvs.attack, baseIvs.defense,
            baseIvs.speed, baseIvs.specialAttack, baseIvs.specialDefense
        )

        // Randomly set 3 stats to perfect (31)
        val perfectIndices = (0..5).shuffled().take(3)
        perfectIndices.forEach { statsArray[it] = 31 }

        val ivs = PastamonStats(
            hp = statsArray[0],
            attack = statsArray[1],
            defense = statsArray[2],
            speed = statsArray[3],
            specialAttack = statsArray[4],
            specialDefense = statsArray[5]
        )

        return PastamonInstance(
            id = 0L,
            speciesId = speciesId,
            nickname = null,
            level = 5,
            experience = PastamonInstance.experienceForLevel(5),
            currentHp = 20, // Will be recalculated based on species base stats
            freshness = 100f,
            nature = PastamonNature.random(),
            ivs = ivs,
            evs = PastamonStats.zero(),
            moves = getStarterMoves(speciesId),
            heldItem = null,
            friendship = 70,
            caughtLocation = "tagliatelle_town",
            caughtTime = System.currentTimeMillis(),
            originalTrainer = trainerName,
            isShiny = (1..4096).random() == 1
        )
    }

    /**
     * Maps a starter selection (StarterPastamon.id, menu slot 1-3) to its
     * Pastadex species id. Slots 2 and 3 are Raviolito (#4) and Pennette (#7);
     * dex numbers 2 and 3 are Spaghettini's evolutions.
     */
    private fun starterSpeciesId(starterId: Int): Int {
        return when (starterId) {
            1 -> 1 // Spaghettini
            2 -> 4 // Raviolito
            3 -> 7 // Pennette
            else -> 1
        }
    }

    /**
     * Get the starting moves for each starter, keyed by Pastadex species id.
     * These must match move IDs in MoveDataSource.
     */
    private fun getStarterMoves(speciesId: Int): List<String> {
        return when (speciesId) {
            1 -> listOf("flour_puff", "wheat_whip") // Spaghettini - Wheat moves
            4 -> listOf("cheese_throw", "pecorino_shield") // Raviolito - Cheese moves
            7 -> listOf("dough_punch", "ember_toss") // Pennette - Wheat/Fire moves
            else -> listOf("flour_puff", "cheese_throw")
        }
    }

    /**
     * Reset the view model state for a new character creation session.
     */
    fun reset() {
        _uiState.value = NewGameUiState()
    }
}
