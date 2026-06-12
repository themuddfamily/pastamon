package com.pastamon.presentation.screens.menu

import com.pastamon.core.base.BaseViewModel
import com.pastamon.data.datasource.ItemCategory
import com.pastamon.data.datasource.ItemDataSource
import com.pastamon.data.datasource.ShopDataSource
import com.pastamon.data.local.database.dao.InventoryDao
import com.pastamon.data.local.database.entities.InventoryEntity
import com.pastamon.domain.repository.PastamonRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * ViewModel for the Bag (inventory) screen.
 * Manages item display, selection, and actions like use/give/toss.
 *
 * The inventory is backed by [InventoryDao] (the single persisted source of truth),
 * joined against the [ItemDataSource] catalog for names, descriptions, and categories.
 */
@HiltViewModel
class BagViewModel @Inject constructor(
    private val pastamonRepository: PastamonRepository,
    private val inventoryDao: InventoryDao
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(BagUiState())
    val uiState: StateFlow<BagUiState> = _uiState.asStateFlow()

    init {
        loadInventory()
        loadPartyMembers()
    }

    /**
     * Observes the persisted inventory and keeps the UI state in sync.
     */
    private fun loadInventory() {
        safeLaunch {
            inventoryDao.getAll().collect { entities ->
                val allItems = entities
                    .filter { it.quantity > 0 }
                    .mapNotNull { it.toBagItem() }

                _uiState.update { state ->
                    state.copy(
                        allItems = allItems,
                        currentItems = allItems.filter { it.category == state.selectedCategory },
                        selectedItem = state.selectedItem?.let { selected ->
                            allItems.find { it.id == selected.id }
                        }
                    )
                }
            }
        }
    }

    /**
     * Loads party members for the give item dialog.
     */
    private fun loadPartyMembers() {
        safeLaunch {
            pastamonRepository.getParty().collect { party ->
                _uiState.update { state ->
                    state.copy(
                        partyMembers = party.map { pastamon ->
                            PartyMemberSummary(
                                id = pastamon.id,
                                name = pastamon.displayName,
                                heldItem = pastamon.heldItem
                            )
                        }
                    )
                }
            }
        }
    }

    /**
     * Selects a category and filters items.
     */
    fun selectCategory(category: BagCategory) {
        _uiState.update { state ->
            state.copy(
                selectedCategory = category,
                currentItems = state.allItems.filter { it.category == category },
                selectedItem = null
            )
        }
    }

    /**
     * Selects an item for viewing details and actions.
     */
    fun selectItem(item: BagItem) {
        _uiState.update { state ->
            state.copy(
                selectedItem = if (state.selectedItem?.id == item.id) null else item
            )
        }
    }

    /**
     * Uses the selected item.
     * In battle context, this would apply the item's effect.
     * In field context, this opens a Pastamon selection dialog.
     */
    fun useItem() {
        val item = _uiState.value.selectedItem ?: return

        safeLaunch {
            // TODO: Implement item usage logic
            // For healing items, open party selection
            // For battle items, check if in battle context
            // For pasta bowls, apply freshness restoration

            // For now, just show a message
            emitError("Used ${item.name}!")

            // Consume one from the persisted inventory
            inventoryDao.removeQuantity(item.id, 1)
            inventoryDao.deleteEmptyItems()
        }
    }

    /**
     * Shows the give item dialog.
     */
    fun showGiveDialog() {
        if (_uiState.value.partyMembers.isEmpty()) {
            emitError("No Pastamon in party to give items to!")
            return
        }
        _uiState.update { it.copy(showGiveDialog = true) }
    }

    /**
     * Dismisses the give item dialog.
     */
    fun dismissGiveDialog() {
        _uiState.update { it.copy(showGiveDialog = false) }
    }

    /**
     * Gives the selected item to a Pastamon.
     */
    fun giveItemToPastamon(pastamonId: Long) {
        val item = _uiState.value.selectedItem ?: return

        safeLaunch {
            val pastamon = pastamonRepository.getPastamonById(pastamonId)
            if (pastamon != null) {
                // If Pastamon already has an item, swap them
                val previousItem = pastamon.heldItem

                // Update Pastamon with new held item
                pastamonRepository.updatePastamon(
                    pastamon.copy(heldItem = item.id)
                )

                // If there was a previous item, add it back to inventory
                if (previousItem != null) {
                    inventoryDao.addItem(previousItem, 1)
                }

                // Remove given item from inventory
                inventoryDao.removeQuantity(item.id, 1)
                inventoryDao.deleteEmptyItems()

                dismissGiveDialog()
                _uiState.update { it.copy(selectedItem = null) }
            }
        }
    }

    /**
     * Shows the toss item dialog.
     */
    fun showTossDialog() {
        _uiState.update { it.copy(showTossDialog = true, tossQuantity = 1) }
    }

    /**
     * Dismisses the toss item dialog.
     */
    fun dismissTossDialog() {
        _uiState.update { it.copy(showTossDialog = false, tossQuantity = 1) }
    }

    /**
     * Sets the quantity to toss.
     */
    fun setTossQuantity(quantity: Int) {
        val maxQuantity = _uiState.value.selectedItem?.quantity ?: 1
        _uiState.update { it.copy(tossQuantity = quantity.coerceIn(1, maxQuantity)) }
    }

    /**
     * Confirms and executes the toss action.
     */
    fun confirmToss() {
        val item = _uiState.value.selectedItem ?: return
        val quantity = _uiState.value.tossQuantity

        safeLaunch {
            inventoryDao.removeQuantity(item.id, quantity)
            inventoryDao.deleteEmptyItems()
            dismissTossDialog()
            _uiState.update { it.copy(selectedItem = null) }
        }
    }

    /**
     * Resolves a persisted inventory row against the item catalog.
     * Falls back to the shop catalog for shop-only ids (e.g. cooking ingredients);
     * unknown ids are hidden rather than shown with broken data.
     */
    private fun InventoryEntity.toBagItem(): BagItem? {
        ItemDataSource.getById(itemId)?.let { item ->
            return BagItem(
                id = item.id,
                name = item.name,
                description = item.description,
                quantity = quantity,
                category = item.category.toBagCategory()
            )
        }
        val shopItem = ShopDataSource.allItems[itemId] ?: return null
        return BagItem(
            id = shopItem.id,
            name = shopItem.name,
            description = shopItem.description,
            quantity = quantity,
            category = shopItem.category.toBagCategory()
        )
    }

    /**
     * Maps catalog categories onto the bag's display pockets.
     */
    private fun ItemCategory.toBagCategory(): BagCategory = when (this) {
        ItemCategory.HEALING, ItemCategory.FRESH_HERB -> BagCategory.HEALING
        ItemCategory.PASTA_BOWL -> BagCategory.PASTA_BOWLS
        ItemCategory.BATTLE, ItemCategory.HELD, ItemCategory.EVOLUTION -> BagCategory.BATTLE_ITEMS
        ItemCategory.KEY_ITEM -> BagCategory.KEY_ITEMS
        ItemCategory.INGREDIENT -> BagCategory.INGREDIENTS
    }
}

/**
 * UI state for the Bag screen.
 */
data class BagUiState(
    val selectedCategory: BagCategory = BagCategory.HEALING,
    val allItems: List<BagItem> = emptyList(),
    val currentItems: List<BagItem> = emptyList(),
    val selectedItem: BagItem? = null,
    val partyMembers: List<PartyMemberSummary> = emptyList(),
    val showGiveDialog: Boolean = false,
    val showTossDialog: Boolean = false,
    val tossQuantity: Int = 1
)
