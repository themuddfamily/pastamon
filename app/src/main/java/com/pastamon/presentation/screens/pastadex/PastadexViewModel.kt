package com.pastamon.presentation.screens.pastadex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pastamon.domain.model.pastamon.EvolutionInfo
import com.pastamon.domain.model.pastamon.PastamonCategory
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.model.pastamon.PastamonType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * UI state for the Pastadex screen.
 */
data class PastadexUiState(
    val allEntries: List<PastadexEntry> = emptyList(),
    val filteredEntries: List<PastadexEntry> = emptyList(),
    val searchQuery: String = "",
    val typeFilter: PastamonType? = null,
    val sortOrder: SortOrder = SortOrder.NUMBER_ASC,
    val seenCount: Int = 0,
    val caughtCount: Int = 0,
    val totalCount: Int = 108,
    val isLoading: Boolean = true,
    val error: String? = null,
    val filter: PastadexFilter = PastadexFilter()
)

/**
 * UI state for the Pastadex detail screen.
 */
data class PastadexDetailUiState(
    val species: PastamonSpecies? = null,
    val isSeen: Boolean = false,
    val isCaught: Boolean = false,
    val catchDate: Long? = null,
    val catchLocation: String? = null,
    val showShiny: Boolean = false,
    val hasShiny: Boolean = false,
    val evolutionChain: List<EvolutionStage> = emptyList(),
    val locations: List<String> = emptyList(),
    val isLoading: Boolean = true,
    val error: String? = null
)

/**
 * Represents a stage in an evolution chain for display.
 */
data class EvolutionStage(
    val speciesId: Int,
    val name: String,
    val spriteResId: Int? = null,
    val isSeen: Boolean = false,
    val isCaught: Boolean = false,
    val isCurrentStage: Boolean = false,
    val evolutionRequirement: String? = null
)

/**
 * ViewModel for the Pastadex screens.
 * Manages the list of all Pastamon species and their discovery status.
 */
@HiltViewModel
class PastadexViewModel @Inject constructor(
    // TODO: Inject repositories when available
    // private val pastamonRepository: PastamonRepository,
    // private val playerProgressRepository: PlayerProgressRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PastadexUiState())
    val uiState: StateFlow<PastadexUiState> = _uiState.asStateFlow()

    private val _detailUiState = MutableStateFlow(PastadexDetailUiState())
    val detailUiState: StateFlow<PastadexDetailUiState> = _detailUiState.asStateFlow()

    init {
        loadPastadexEntries()
    }

    /**
     * Loads all Pastadex entries from the repository.
     */
    private fun loadPastadexEntries() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                // TODO: Load from repository when available
                // For now, generate placeholder data
                val entries = generatePlaceholderEntries()
                val seenCount = entries.count { it.isSeen }
                val caughtCount = entries.count { it.isCaught }

                _uiState.update { state ->
                    state.copy(
                        allEntries = entries,
                        filteredEntries = applyFiltersAndSort(entries, state.filter, state.sortOrder),
                        seenCount = seenCount,
                        caughtCount = caughtCount,
                        totalCount = entries.size,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load Pastadex"
                    )
                }
            }
        }
    }

    /**
     * Updates the search query and filters the entries.
     */
    fun search(query: String) {
        _uiState.update { state ->
            val newFilter = state.filter.copy(searchQuery = query)
            state.copy(
                searchQuery = query,
                filter = newFilter,
                filteredEntries = applyFiltersAndSort(state.allEntries, newFilter, state.sortOrder)
            )
        }
    }

    /**
     * Updates the type filter.
     */
    fun filterByType(type: PastamonType?) {
        _uiState.update { state ->
            val newFilter = state.filter.copy(typeFilter = type)
            state.copy(
                typeFilter = type,
                filter = newFilter,
                filteredEntries = applyFiltersAndSort(state.allEntries, newFilter, state.sortOrder)
            )
        }
    }

    /**
     * Updates the sort order.
     */
    fun setSortOrder(order: SortOrder) {
        _uiState.update { state ->
            state.copy(
                sortOrder = order,
                filteredEntries = applyFiltersAndSort(state.allEntries, state.filter, order)
            )
        }
    }

    /**
     * Updates the caught status filter.
     */
    fun filterByCaughtStatus(showOnlyCaught: Boolean = false, showOnlyUncaught: Boolean = false) {
        _uiState.update { state ->
            val newFilter = state.filter.copy(
                showOnlyCaught = showOnlyCaught,
                showOnlyUncaught = showOnlyUncaught
            )
            state.copy(
                filter = newFilter,
                filteredEntries = applyFiltersAndSort(state.allEntries, newFilter, state.sortOrder)
            )
        }
    }

    /**
     * Clears all filters.
     */
    fun clearFilters() {
        _uiState.update { state ->
            val newFilter = PastadexFilter()
            state.copy(
                searchQuery = "",
                typeFilter = null,
                filter = newFilter,
                filteredEntries = applyFiltersAndSort(state.allEntries, newFilter, state.sortOrder)
            )
        }
    }

    /**
     * Loads details for a specific species.
     */
    fun loadDetail(speciesId: Int) {
        viewModelScope.launch {
            _detailUiState.update { it.copy(isLoading = true, error = null) }
            try {
                // TODO: Load from repository when available
                val species = getPlaceholderSpecies(speciesId)
                val evolutionChain = buildEvolutionChain(species)
                val locations = getSpawnLocations(speciesId)

                _detailUiState.update {
                    it.copy(
                        species = species,
                        isSeen = true, // TODO: Get from player progress
                        isCaught = speciesId % 3 == 0, // Placeholder
                        catchDate = if (speciesId % 3 == 0) System.currentTimeMillis() - 86400000 else null,
                        catchLocation = if (speciesId % 3 == 0) "Pasta Plains" else null,
                        showShiny = false,
                        hasShiny = speciesId % 3 == 0,
                        evolutionChain = evolutionChain,
                        locations = locations,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _detailUiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Failed to load details"
                    )
                }
            }
        }
    }

    /**
     * Toggles between normal and shiny sprite display.
     */
    fun toggleShinySprite() {
        _detailUiState.update { state ->
            if (state.hasShiny) {
                state.copy(showShiny = !state.showShiny)
            } else {
                state
            }
        }
    }

    /**
     * Applies filters and sorting to the entries list.
     */
    private fun applyFiltersAndSort(
        entries: List<PastadexEntry>,
        filter: PastadexFilter,
        sortOrder: SortOrder
    ): List<PastadexEntry> {
        var filtered = entries

        // Apply search filter
        if (filter.searchQuery.isNotBlank()) {
            filtered = filtered.filter { entry ->
                entry.isSeen && entry.name.contains(filter.searchQuery, ignoreCase = true)
            }
        }

        // Apply type filter
        filter.typeFilter?.let { type ->
            filtered = filtered.filter { entry ->
                entry.isSeen && entry.types.contains(type)
            }
        }

        // Apply caught status filter
        when {
            filter.showOnlyCaught -> filtered = filtered.filter { it.isCaught }
            filter.showOnlyUncaught -> filtered = filtered.filter { !it.isCaught && it.isSeen }
            filter.showOnlySeen -> filtered = filtered.filter { it.isSeen }
        }

        // Apply sorting
        return when (sortOrder) {
            SortOrder.NUMBER_ASC -> filtered.sortedBy { it.speciesId }
            SortOrder.NUMBER_DESC -> filtered.sortedByDescending { it.speciesId }
            SortOrder.NAME_ASC -> filtered.sortedBy { if (it.isSeen) it.name else "ZZZ" }
            SortOrder.NAME_DESC -> filtered.sortedByDescending { if (it.isSeen) it.name else "" }
            SortOrder.TYPE -> filtered.sortedBy { it.types.firstOrNull()?.name ?: "ZZZ" }
            SortOrder.CAUGHT_FIRST -> filtered.sortedWith(
                compareByDescending<PastadexEntry> { it.isCaught }
                    .thenByDescending { it.isSeen }
                    .thenBy { it.speciesId }
            )
            SortOrder.CAUGHT_LAST -> filtered.sortedWith(
                compareBy<PastadexEntry> { it.isCaught }
                    .thenBy { it.isSeen }
                    .thenBy { it.speciesId }
            )
        }
    }

    /**
     * Builds the evolution chain for display.
     */
    private fun buildEvolutionChain(species: PastamonSpecies): List<EvolutionStage> {
        // TODO: Build from actual evolution data
        // For now, return placeholder evolution chain
        val stages = mutableListOf<EvolutionStage>()

        // Find the base form (go backwards through pre-evolutions)
        val baseId = ((species.id - 1) / 3) * 3 + 1
        val midId = baseId + 1
        val finalId = baseId + 2

        if (baseId <= 108) {
            stages.add(
                EvolutionStage(
                    speciesId = baseId,
                    name = "Pastamon #$baseId",
                    isSeen = true,
                    isCurrentStage = species.id == baseId,
                    evolutionRequirement = null
                )
            )
        }

        if (midId <= 108 && midId != baseId) {
            stages.add(
                EvolutionStage(
                    speciesId = midId,
                    name = "Pastamon #$midId",
                    isSeen = midId <= species.id,
                    isCurrentStage = species.id == midId,
                    evolutionRequirement = "Level 16"
                )
            )
        }

        if (finalId <= 108 && finalId != midId) {
            stages.add(
                EvolutionStage(
                    speciesId = finalId,
                    name = "Pastamon #$finalId",
                    isSeen = finalId <= species.id,
                    isCurrentStage = species.id == finalId,
                    evolutionRequirement = "Level 36"
                )
            )
        }

        return stages
    }

    /**
     * Gets spawn locations for a species.
     */
    private fun getSpawnLocations(speciesId: Int): List<String> {
        // TODO: Get from actual spawn data
        return listOf(
            "Pasta Plains",
            "Spaghetti Forest",
            "Marinara Mountains"
        )
    }

    /**
     * Generates placeholder entries for testing.
     */
    private fun generatePlaceholderEntries(): List<PastadexEntry> {
        val pastaNames = listOf(
            "Spaghettini", "Spaghetti", "Spaghettone",
            "Fettuccini", "Fettuccine", "Fettuccione",
            "Pennette", "Penne", "Pennoni",
            "Rigatonini", "Rigatoni", "Rigatonone",
            "Raviolino", "Ravioli", "Raviolone",
            "Tortellini", "Tortelli", "Tortellone",
            "Linguini", "Linguine", "Linguinone",
            "Tagliolini", "Tagliatelle", "Pappardelle",
            "Conchigliette", "Conchiglie", "Conchiglione",
            "Farfalline", "Farfalle", "Farfallone",
            "Fusillini", "Fusilli", "Fusillone",
            "Orzo", "Risoni", "Orzotto"
        )

        val types = PastamonType.entries.toList()

        return (1..108).map { id ->
            val nameIndex = (id - 1) % pastaNames.size
            val isSeen = id <= 50 || id % 5 == 0
            val isCaught = isSeen && id % 3 == 0

            PastadexEntry(
                speciesId = id,
                name = if (isSeen) pastaNames[nameIndex] else "???",
                types = if (isSeen) listOf(
                    types[(id - 1) % types.size],
                    types[(id + 5) % types.size]
                ).distinct().take(if (id % 4 == 0) 2 else 1) else emptyList(),
                isSeen = isSeen,
                isCaught = isCaught,
                spriteResId = null, // TODO: Add actual sprite resources
                isSilhouette = !isSeen
            )
        }
    }

    /**
     * Gets placeholder species data for testing.
     */
    private fun getPlaceholderSpecies(speciesId: Int): PastamonSpecies {
        val pastaNames = listOf(
            "Spaghettini", "Spaghetti", "Spaghettone",
            "Fettuccini", "Fettuccine", "Fettuccione"
        )
        val types = PastamonType.entries.toList()
        val nameIndex = (speciesId - 1) % pastaNames.size

        return PastamonSpecies(
            id = speciesId,
            name = pastaNames[nameIndex],
            types = listOf(
                types[(speciesId - 1) % types.size],
                types[(speciesId + 5) % types.size]
            ).distinct().take(if (speciesId % 4 == 0) 2 else 1),
            baseStats = PastamonStats(
                hp = 45 + (speciesId % 50),
                attack = 50 + (speciesId % 45),
                defense = 40 + (speciesId % 40),
                speed = 55 + (speciesId % 35),
                specialAttack = 60 + (speciesId % 50),
                specialDefense = 45 + (speciesId % 45)
            ),
            ability = "Al Dente",
            abilityDescription = "This Pastamon's attacks deal extra damage when at full HP.",
            catchRate = 255 - (speciesId % 200),
            evolutionChain = if (speciesId % 3 != 0) {
                EvolutionInfo.levelUp(speciesId + 1, 16 + ((speciesId % 3) * 20))
            } else null,
            category = when {
                speciesId <= 3 -> PastamonCategory.STARTER
                speciesId > 100 -> PastamonCategory.LEGENDARY
                speciesId % 10 == 0 -> PastamonCategory.RARE
                else -> PastamonCategory.COMMON
            },
            description = "A delicious pasta creature that roams the Carb Kingdom. " +
                    "It is said that cooking it perfectly grants immense power.",
            height = 0.5f + (speciesId % 20) * 0.1f,
            weight = 5f + (speciesId % 50) * 2f,
            baseExperience = 50 + (speciesId % 150),
            baseFriendship = 70
        )
    }
}
