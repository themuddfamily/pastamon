package com.pastamon.presentation.screens.menu

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.SavedStateHandle
import com.pastamon.core.base.BaseViewModel
import com.pastamon.data.datasource.MoveDataSource
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.repository.PastamonRepository
import com.pastamon.presentation.navigation.Screen
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.TertiaryBasil
import com.pastamon.presentation.theme.TypeCheese
import com.pastamon.presentation.theme.TypeDark
import com.pastamon.presentation.theme.TypeElectric
import com.pastamon.presentation.theme.TypeFire
import com.pastamon.presentation.theme.TypeHerb
import com.pastamon.presentation.theme.TypeIce
import com.pastamon.presentation.theme.TypeMeat
import com.pastamon.presentation.theme.TypePsychic
import com.pastamon.presentation.theme.TypeSteel
import com.pastamon.presentation.theme.TypeTomato
import com.pastamon.presentation.theme.TypeVegetable
import com.pastamon.presentation.theme.TypeWheat
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * ViewModel for the Pastamon Detail screen.
 * Manages detailed information display and actions like release, give item, etc.
 */
@HiltViewModel
class PastamonDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val pastamonRepository: PastamonRepository
) : BaseViewModel() {

    private val pastamonId: Long = checkNotNull(savedStateHandle[Screen.PastamonDetail.ARG_PASTAMON_ID])

    private val _uiState = MutableStateFlow(PastamonDetailUiState())
    val uiState: StateFlow<PastamonDetailUiState> = _uiState.asStateFlow()

    init {
        loadPastamonDetails()
    }

    /**
     * Loads detailed information about the Pastamon.
     */
    private fun loadPastamonDetails() {
        safeLaunch {
            val pastamon = pastamonRepository.getPastamonById(pastamonId)
            if (pastamon == null) {
                emitError("Pastamon not found")
                return@safeLaunch
            }

            // Load species data
            val species = PastamonDataSource.getById(pastamon.speciesId)

            // Calculate effective stats
            val effectiveStats = species?.let { pastamon.calculateEffectiveStats(it.baseStats) }

            // Load moves
            val moves = pastamon.moves.mapNotNull { moveId ->
                MoveDataSource.getById(moveId)?.let { move ->
                    MoveInfo(
                        id = move.id,
                        name = move.name,
                        typeName = move.type.name,
                        typeColor = getTypeColor(move.type.name),
                        category = move.category.name,
                        power = move.power,
                        currentPp = move.pp, // TODO: Track actual PP usage
                        maxPp = move.pp
                    )
                }
            }

            // Load ability info
            val ability = species?.let {
                AbilityInfo(
                    id = it.ability,
                    name = it.ability,
                    description = it.abilityDescription
                )
            }

            // Get held item name
            val heldItemName = pastamon.heldItem?.let { formatItemName(it) }

            // Check if can release (not the only healthy member)
            val party = pastamonRepository.getParty().first()
            val healthyCount = party.count { it.currentHp > 0 }
            val canRelease = healthyCount > 1 || pastamon.currentHp <= 0

            _uiState.value = _uiState.value.copy(
                pastamon = pastamon,
                speciesName = species?.name ?: "Unknown",
                effectiveStats = effectiveStats,
                moves = moves,
                abilityInfo = ability,
                heldItemName = heldItemName,
                canRelease = canRelease,
                isLoading = false
            )
        }
    }

    /**
     * Shows the give item dialog.
     */
    fun showGiveItemDialog() {
        _uiState.value = _uiState.value.copy(showGiveItemDialog = true)
    }

    /**
     * Dismisses the give item dialog.
     */
    fun dismissGiveItemDialog() {
        _uiState.value = _uiState.value.copy(showGiveItemDialog = false)
    }

    /**
     * Gives an item to this Pastamon.
     */
    fun giveItem(itemId: String) {
        val pastamon = _uiState.value.pastamon ?: return

        safeLaunch {
            pastamonRepository.updatePastamon(
                pastamon.copy(heldItem = itemId)
            )
            dismissGiveItemDialog()
            loadPastamonDetails() // Refresh
        }
    }

    /**
     * Takes the held item from this Pastamon.
     */
    fun takeItem() {
        val pastamon = _uiState.value.pastamon ?: return
        if (pastamon.heldItem == null) return

        safeLaunch {
            // TODO: Add item back to inventory
            pastamonRepository.updatePastamon(
                pastamon.copy(heldItem = null)
            )
            loadPastamonDetails() // Refresh
        }
    }

    /**
     * Shows the release confirmation dialog.
     */
    fun showReleaseDialog() {
        if (!_uiState.value.canRelease) {
            emitError("Cannot release the only healthy Pastamon!")
            return
        }
        _uiState.value = _uiState.value.copy(showReleaseDialog = true)
    }

    /**
     * Dismisses the release dialog.
     */
    fun dismissReleaseDialog() {
        _uiState.value = _uiState.value.copy(showReleaseDialog = false)
    }

    /**
     * Confirms and executes the release action.
     */
    fun confirmRelease() {
        safeLaunch {
            pastamonRepository.deletePastamon(pastamonId)
            dismissReleaseDialog()
        }
    }

    /**
     * Shows the switch moves dialog.
     */
    fun showSwitchMovesDialog() {
        _uiState.value = _uiState.value.copy(showSwitchMovesDialog = true)
    }

    /**
     * Dismisses the switch moves dialog.
     */
    fun dismissSwitchMovesDialog() {
        _uiState.value = _uiState.value.copy(showSwitchMovesDialog = false)
    }

    /**
     * Reorders moves by swapping positions.
     */
    fun reorderMoves(fromIndex: Int, toIndex: Int) {
        val pastamon = _uiState.value.pastamon ?: return
        val visible = _uiState.value.moves
        if (fromIndex !in visible.indices || toIndex !in visible.indices) return

        val moves = pastamon.moves.toMutableList()
        val sourceIdx = moves.indexOf(visible[fromIndex].id)
        val targetIdx = moves.indexOf(visible[toIndex].id)
        if (sourceIdx < 0 || targetIdx < 0) return

        val temp = moves[sourceIdx]
        moves[sourceIdx] = moves[targetIdx]
        moves[targetIdx] = temp

        safeLaunch {
            pastamonRepository.updatePastamon(
                pastamon.copy(moves = moves)
            )
            loadPastamonDetails() // Refresh
        }
    }

    /**
     * Returns a color for the given type name.
     */
    private fun getTypeColor(typeName: String): Color {
        return when (typeName.uppercase()) {
            "WHEAT" -> TypeWheat
            "CHEESE" -> TypeCheese
            "MEAT" -> TypeMeat
            "TOMATO" -> TypeTomato
            "CREAM" -> PrimaryGolden
            "HERB" -> TypeHerb
            "VEGETABLE" -> TypeVegetable
            "EGG" -> TypeCheese
            "POTATO" -> Color(0xFFA1887F)
            "FIRE" -> TypeFire
            "ICE" -> TypeIce
            "ELECTRIC" -> TypeElectric
            "DARK" -> TypeDark
            "LIGHT" -> Color(0xFFFFF59D)
            "PSYCHIC" -> TypePsychic
            "STEEL" -> TypeSteel
            "AIR" -> Color(0xFF81D4FA)
            "WATER" -> Color(0xFF2196F3)
            "BUG" -> Color(0xFF8BC34A)
            "RICE" -> Color(0xFFFFFDE7)
            "PASTRY" -> Color(0xFFFFE0B2)
            else -> PrimaryGolden
        }
    }

    /**
     * Formats an ability ID to a display name.
     */
    private fun formatAbilityName(abilityId: String): String {
        return abilityId.replace("_", " ")
            .split(" ")
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
    }

    /**
     * Gets a description for an ability.
     * In production, this would come from a data source.
     */
    private fun getAbilityDescription(abilityId: String): String {
        return when (abilityId) {
            "al_dente" -> "Boosts stats when freshness is at maximum."
            "sauce_shield" -> "Reduces damage from sauce-type moves."
            "quick_cook" -> "Moves first when at high HP."
            "flavor_burst" -> "May cause flinching when attacking."
            "leftovers" -> "Recovers a small amount of HP each turn."
            else -> "A special ability unique to this Pastamon."
        }
    }

    /**
     * Formats an item ID to a display name.
     */
    private fun formatItemName(itemId: String): String {
        return itemId.replace("_", " ")
            .split(" ")
            .joinToString(" ") { it.replaceFirstChar { c -> c.uppercase() } }
    }
}

/**
 * UI state for the Pastamon Detail screen.
 */
data class PastamonDetailUiState(
    val pastamon: PastamonInstance? = null,
    val speciesName: String = "",
    val effectiveStats: PastamonStats? = null,
    val moves: List<MoveInfo> = emptyList(),
    val abilityInfo: AbilityInfo? = null,
    val heldItemName: String? = null,
    val canRelease: Boolean = false,
    val isLoading: Boolean = true,
    val showGiveItemDialog: Boolean = false,
    val showReleaseDialog: Boolean = false,
    val showSwitchMovesDialog: Boolean = false
)
