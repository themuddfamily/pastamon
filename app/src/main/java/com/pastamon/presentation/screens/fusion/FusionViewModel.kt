package com.pastamon.presentation.screens.fusion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.domain.model.fusion.CatalystType
import com.pastamon.domain.model.fusion.FusionCompatibility
import com.pastamon.domain.model.fusion.FusionPair
import com.pastamon.domain.model.fusion.FusionResult
import com.pastamon.domain.model.fusion.FusionStatus
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.usecase.fusion.CalculateFusionResultUseCase
import com.pastamon.domain.usecase.fusion.CheckFusionCompatibilityUseCase
import com.pastamon.domain.usecase.fusion.PerformFusionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI State for the Fusion screen.
 */
data class FusionUiState(
    val availablePastamon: List<PastamonInstance> = emptyList(),
    val selectedPastamon1: PastamonInstance? = null,
    val selectedPastamon2: PastamonInstance? = null,
    val selectedCatalyst: String? = null,
    val compatibility: FusionCompatibility? = null,
    val compatibilityReason: String = "",
    val activeFusions: List<FusionPair> = emptyList(),
    val availableCatalysts: Map<String, Int> = emptyMap(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val fusionInProgress: Boolean = false,
    val readyFusions: List<FusionPair> = emptyList(),
    val lastFusionResult: FusionResult? = null,
    val newPastamon: PastamonInstance? = null
)

/**
 * ViewModel for the Fusion system.
 * Manages fusion state, compatibility checks, and active fusions.
 */
@HiltViewModel
class FusionViewModel @Inject constructor(
    private val checkCompatibilityUseCase: CheckFusionCompatibilityUseCase,
    private val performFusionUseCase: PerformFusionUseCase,
    private val calculateFusionResultUseCase: CalculateFusionResultUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(FusionUiState())
    val uiState: StateFlow<FusionUiState> = _uiState.asStateFlow()

    // Simulated storage for fusions (in real app, would be in repository)
    private val fusionStorage = mutableListOf<FusionPair>()
    private val archivedPastamon = mutableMapOf<Long, PastamonInstance>()

    private var fusionTimerJob: Job? = null

    init {
        loadInitialData()
        startFusionTimer()
    }

    override fun onCleared() {
        fusionTimerJob?.cancel()
        super.onCleared()
    }

    /**
     * Loads initial data including available Pastamon and catalysts.
     */
    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Simulate loading available Pastamon (in real app, would come from repository)
            val mockPastamon = generateMockPastamon()

            // Simulate available catalysts
            val catalysts = mapOf(
                CatalystType.STANDARD_FUSION_FLOUR to 10,
                CatalystType.PREMIUM_FUSION_FLOUR to 5,
                CatalystType.GOLDEN_FUSION_FLOUR to 2,
                CatalystType.LEGENDARY_FUSION_FLOUR to 1
            )

            _uiState.update {
                it.copy(
                    availablePastamon = mockPastamon,
                    availableCatalysts = catalysts,
                    isLoading = false
                )
            }
        }
    }

    /**
     * Starts a timer to update fusion progress.
     */
    private fun startFusionTimer() {
        fusionTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000) // Update every second
                updateFusionStatus()
            }
        }
    }

    /**
     * Updates the status of active fusions.
     */
    private fun updateFusionStatus() {
        val updatedFusions = fusionStorage.map { fusion ->
            if (fusion.isReady() && fusion.status == FusionStatus.IN_PROGRESS) {
                fusion.copy(status = FusionStatus.READY)
            } else {
                fusion
            }
        }

        fusionStorage.clear()
        fusionStorage.addAll(updatedFusions)

        _uiState.update {
            it.copy(
                activeFusions = updatedFusions.filter { f -> f.status != FusionStatus.COLLECTED },
                readyFusions = updatedFusions.filter { f -> f.status == FusionStatus.READY }
            )
        }
    }

    /**
     * Selects the first Pastamon for fusion.
     */
    fun selectPastamon1(pastamon: PastamonInstance) {
        _uiState.update {
            it.copy(
                selectedPastamon1 = pastamon,
                compatibility = null,
                compatibilityReason = ""
            )
        }
        checkCompatibilityIfReady()
    }

    /**
     * Selects the second Pastamon for fusion.
     */
    fun selectPastamon2(pastamon: PastamonInstance) {
        _uiState.update {
            it.copy(
                selectedPastamon2 = pastamon,
                compatibility = null,
                compatibilityReason = ""
            )
        }
        checkCompatibilityIfReady()
    }

    /**
     * Clears the first selection slot.
     */
    fun clearSlot1() {
        _uiState.update {
            it.copy(
                selectedPastamon1 = null,
                compatibility = null,
                compatibilityReason = ""
            )
        }
    }

    /**
     * Clears the second selection slot.
     */
    fun clearSlot2() {
        _uiState.update {
            it.copy(
                selectedPastamon2 = null,
                compatibility = null,
                compatibilityReason = ""
            )
        }
    }

    /**
     * Selects a catalyst for the fusion.
     */
    fun selectCatalyst(catalyst: String) {
        _uiState.update { it.copy(selectedCatalyst = catalyst) }
    }

    /**
     * Checks compatibility if both Pastamon are selected.
     */
    private fun checkCompatibilityIfReady() {
        val state = _uiState.value
        val p1 = state.selectedPastamon1 ?: return
        val p2 = state.selectedPastamon2 ?: return

        viewModelScope.launch {
            val compatibility = checkCompatibilityUseCase(p1, p2)
            val reason = checkCompatibilityUseCase.getCompatibilityReason(p1.speciesId, p2.speciesId)

            _uiState.update {
                it.copy(
                    compatibility = compatibility,
                    compatibilityReason = reason,
                    selectedCatalyst = compatibility.requiredCatalyst
                )
            }
        }
    }

    /**
     * Starts the fusion process.
     */
    fun startFusion() {
        val state = _uiState.value
        val p1 = state.selectedPastamon1 ?: return
        val p2 = state.selectedPastamon2 ?: return
        val catalyst = state.selectedCatalyst ?: return
        val compatibility = state.compatibility ?: return

        if (compatibility.successChance <= 0f) {
            _uiState.update { it.copy(errorMessage = "These Pastamon cannot be fused") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(fusionInProgress = true, errorMessage = null) }

            val result = performFusionUseCase(
                pastamon1 = p1,
                pastamon2 = p2,
                catalyst = catalyst,
                availableCatalysts = state.availableCatalysts,
                onRemovePastamon = { id ->
                    // Archive the Pastamon data for fusion result calculation
                    val pastamon = state.availablePastamon.find { it.id == id }
                    if (pastamon != null) {
                        archivedPastamon[id] = pastamon
                    }
                    true
                },
                onConsumeCatalyst = { catalystName ->
                    val current = state.availableCatalysts[catalystName] ?: 0
                    _uiState.update {
                        it.copy(
                            availableCatalysts = it.availableCatalysts.toMutableMap().apply {
                                this[catalystName] = current - 1
                            }
                        )
                    }
                    true
                },
                onCreateFusionRecord = { fusionPair ->
                    fusionStorage.add(fusionPair)
                    true
                }
            )

            when (result) {
                is PerformFusionUseCase.FusionAttemptResult.Success -> {
                    // Remove fused Pastamon from available list
                    _uiState.update {
                        it.copy(
                            availablePastamon = it.availablePastamon.filter { p ->
                                p.id != p1.id && p.id != p2.id
                            },
                            selectedPastamon1 = null,
                            selectedPastamon2 = null,
                            selectedCatalyst = null,
                            compatibility = null,
                            fusionInProgress = false,
                            activeFusions = fusionStorage.toList()
                        )
                    }
                }
                is PerformFusionUseCase.FusionAttemptResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            fusionInProgress = false,
                            errorMessage = result.reason
                        )
                    }
                }
            }
        }
    }

    /**
     * Claims a ready fusion and generates the result.
     */
    fun claimFusion(fusionPair: FusionPair) {
        viewModelScope.launch {
            val parent1 = archivedPastamon[fusionPair.pastamon1Id]
            val parent2 = archivedPastamon[fusionPair.pastamon2Id]

            if (parent1 == null || parent2 == null) {
                _uiState.update { it.copy(errorMessage = "Failed to retrieve parent Pastamon data") }
                return@launch
            }

            val result = calculateFusionResultUseCase(
                fusionPair = fusionPair,
                parent1 = parent1,
                parent2 = parent2,
                trainerName = "Player" // Would come from player data in real app
            )

            when (result) {
                is CalculateFusionResultUseCase.CalculationResult.Success -> {
                    // Update fusion status to collected
                    val index = fusionStorage.indexOfFirst {
                        it.pastamon1Id == fusionPair.pastamon1Id &&
                        it.pastamon2Id == fusionPair.pastamon2Id
                    }
                    if (index >= 0) {
                        fusionStorage[index] = fusionPair.copy(status = FusionStatus.COLLECTED)
                    }

                    // Clean up archived Pastamon
                    archivedPastamon.remove(fusionPair.pastamon1Id)
                    archivedPastamon.remove(fusionPair.pastamon2Id)

                    _uiState.update {
                        it.copy(
                            lastFusionResult = result.fusionResult,
                            newPastamon = result.newPastamon,
                            activeFusions = fusionStorage.filter { f -> f.status != FusionStatus.COLLECTED },
                            readyFusions = fusionStorage.filter { f -> f.status == FusionStatus.READY }
                        )
                    }
                }
                is CalculateFusionResultUseCase.CalculationResult.FusionFailed -> {
                    // Return parents to available pool (fusion failed)
                    _uiState.update {
                        val returnedPastamon = listOfNotNull(parent1, parent2)
                        it.copy(
                            availablePastamon = it.availablePastamon + returnedPastamon,
                            errorMessage = result.reason
                        )
                    }
                }
                is CalculateFusionResultUseCase.CalculationResult.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message) }
                }
            }
        }
    }

    /**
     * Clears the last fusion result (after user has seen it).
     */
    fun clearFusionResult() {
        _uiState.update {
            it.copy(
                lastFusionResult = null,
                newPastamon = null
            )
        }
    }

    /**
     * Adds the new Pastamon to the player's party/storage.
     */
    fun addNewPastamonToParty(nickname: String?) {
        val newPastamon = _uiState.value.newPastamon ?: return

        val namedPastamon = if (nickname != null) {
            newPastamon.copy(nickname = nickname)
        } else {
            newPastamon
        }

        // Add to available Pastamon (in real app, would be saved to repository)
        _uiState.update {
            it.copy(
                availablePastamon = it.availablePastamon + namedPastamon.copy(id = System.currentTimeMillis()),
                lastFusionResult = null,
                newPastamon = null
            )
        }
    }

    /**
     * Clears error message.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    /**
     * Gets the display name for a Pastamon by ID.
     */
    fun getPastamonDisplayName(pastamonId: Long): String {
        val pastamon = _uiState.value.availablePastamon.find { it.id == pastamonId }
            ?: archivedPastamon[pastamonId]
        return pastamon?.displayName ?: "Unknown Pastamon"
    }

    /**
     * Gets species data for a Pastamon.
     */
    fun getSpeciesData(speciesId: Int): PastamonSpecies? {
        return PastamonDataSource.getById(speciesId)
    }

    /**
     * Gets the time remaining string for a fusion.
     */
    fun getFusionTimeRemaining(fusionPair: FusionPair): String {
        return performFusionUseCase.getTimeRemainingString(fusionPair)
    }

    /**
     * Generates mock Pastamon for testing.
     */
    private fun generateMockPastamon(): List<PastamonInstance> {
        return listOf(
            PastamonInstance.createStarter(speciesId = 3, trainerName = "Player").copy(id = 1L),  // Spaghettitan
            PastamonInstance.createStarter(speciesId = 13, trainerName = "Player").copy(id = 2L), // Linguinox
            PastamonInstance.createStarter(speciesId = 6, trainerName = "Player").copy(id = 3L),  // Raviolord
            PastamonInstance.createStarter(speciesId = 34, trainerName = "Player").copy(id = 4L), // Gnocchi
            PastamonInstance.createStarter(speciesId = 9, trainerName = "Player").copy(id = 5L),  // Pennihilator
            PastamonInstance.createStarter(speciesId = 48, trainerName = "Player").copy(id = 6L), // Lasagna
            PastamonInstance.createWild(speciesId = 25, level = 30, location = "Route 5").copy(id = 7L), // Tortellini
            PastamonInstance.createWild(speciesId = 43, level = 35, location = "Ocean Cave").copy(id = 8L), // Ramenator
        )
    }
}
