package com.pastamon.presentation.screens.menu

import com.pastamon.core.base.BaseViewModel
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.repository.PastamonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * ViewModel for the Team (Party) screen.
 * Manages party display and reordering operations.
 */
@HiltViewModel
class TeamViewModel @Inject constructor(
    private val pastamonRepository: PastamonRepository
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(TeamUiState())
    val uiState: StateFlow<TeamUiState> = _uiState.asStateFlow()

    // Temporary list for tracking reorder changes before saving
    private var pendingOrder: List<PastamonInstance>? = null

    init {
        loadParty()
    }

    /**
     * Loads the party from the repository.
     */
    private fun loadParty() {
        safeLaunch {
            pastamonRepository.getParty().collect { party ->
                _uiState.value = _uiState.value.copy(
                    partyMembers = party,
                    isLoading = false
                )
            }
        }
    }

    /**
     * Reorders party members locally during drag operation.
     */
    fun reorderParty(fromIndex: Int, toIndex: Int) {
        val currentList = pendingOrder ?: _uiState.value.partyMembers.toMutableList()
        val mutableList = currentList.toMutableList()

        // Move the item
        val item = mutableList.removeAt(fromIndex)
        mutableList.add(toIndex, item)

        pendingOrder = mutableList
        _uiState.value = _uiState.value.copy(partyMembers = mutableList)
    }

    /**
     * Saves the new party order to the repository.
     */
    fun savePartyOrder() {
        val newOrder = pendingOrder ?: return

        safeLaunch {
            val original = pastamonRepository.getParty().first().toMutableList()
            val newIds = newOrder.map { it.id }

            for (i in newIds.indices) {
                val currentIdAtI = original.getOrNull(i)?.id ?: continue
                if (currentIdAtI != newIds[i]) {
                    pastamonRepository.swapPartyPositions(newIds[i], currentIdAtI)
                    // Reflect the swap locally so subsequent comparisons are correct
                    val targetIndex = original.indexOfFirst { it.id == newIds[i] }
                    if (targetIndex >= 0) {
                        val tmp = original[i]
                        original[i] = original[targetIndex]
                        original[targetIndex] = tmp
                    }
                }
            }

            pendingOrder = null
        }
    }

    /**
     * Removes a Pastamon from the party (moves to storage).
     * Cannot remove if it's the only healthy member.
     */
    fun removeFromParty(pastamonId: Long) {
        val party = _uiState.value.partyMembers
        val pastamon = party.find { it.id == pastamonId } ?: return

        // Check if this is the only healthy member
        val healthyCount = party.count { it.currentHp > 0 }
        if (healthyCount <= 1 && pastamon.currentHp > 0) {
            emitError("Cannot remove the only healthy Pastamon from the party!")
            return
        }

        safeLaunch {
            pastamonRepository.removeFromParty(pastamonId)
        }
    }

    /**
     * Sets a Pastamon as the party leader (moves to position 0).
     */
    fun setAsLeader(pastamonId: Long) {
        val party = _uiState.value.partyMembers
        val currentLeaderId = party.firstOrNull()?.id ?: return

        if (currentLeaderId == pastamonId) return

        safeLaunch {
            pastamonRepository.swapPartyPositions(pastamonId, currentLeaderId)
        }
    }

    /**
     * Gets a specific Pastamon by ID.
     */
    fun getPastamon(id: Long): PastamonInstance? {
        return _uiState.value.partyMembers.find { it.id == id }
    }
}

/**
 * UI state for the Team screen.
 */
data class TeamUiState(
    val partyMembers: List<PastamonInstance> = emptyList(),
    val isLoading: Boolean = true,
    val selectedPastamonId: Long? = null
)
