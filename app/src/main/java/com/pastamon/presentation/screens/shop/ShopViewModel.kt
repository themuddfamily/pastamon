package com.pastamon.presentation.screens.shop

import com.pastamon.core.base.BaseViewModel
import com.pastamon.data.datasource.ItemCategory
import com.pastamon.data.datasource.ItemDataSource
import com.pastamon.data.datasource.ShopDataSource
import com.pastamon.data.datasource.ShopItem
import com.pastamon.data.datasource.ShopType
import com.pastamon.data.local.database.dao.InventoryDao
import com.pastamon.data.local.database.dao.PlayerDao
import com.pastamon.data.local.database.entities.InventoryEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * ViewModel for the Shop screen, managing buy/sell transactions.
 *
 * Money is read from and written to the player table, and items are persisted
 * through [InventoryDao]; [ShopDataSource] is only the catalog of what each shop sells.
 */
@HiltViewModel
class ShopViewModel @Inject constructor(
    private val shopDataSource: ShopDataSource,
    private val inventoryDao: InventoryDao,
    private val playerDao: PlayerDao
) : BaseViewModel() {

    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    private var currentShopId: String? = null

    /**
     * Load shop data for the given shop ID.
     */
    fun loadShop(shopId: String) {
        if (currentShopId == shopId) return
        currentShopId = shopId

        safeLaunch {
            val shop = shopDataSource.getShop(shopId)
            _uiState.update { state ->
                state.copy(
                    shopName = shop.name,
                    shopItems = shop.items.map { it.toUi() },
                    shopType = shop.type,
                    isLoading = false
                )
            }
            refreshPlayerData()
        }
    }

    /**
     * Reloads the player's money and sellable inventory from the database.
     */
    private suspend fun refreshPlayerData() {
        val playerMoney = playerDao.getPlayer()?.money ?: 0
        val playerItems = inventoryDao.getAllSync()
            .filter { it.quantity > 0 }
            .mapNotNull { it.toSellableUi() }

        _uiState.update { state ->
            state.copy(
                playerMoney = playerMoney,
                playerItems = playerItems
            )
        }
    }

    /**
     * Switch between buy and sell modes.
     */
    fun setBuyMode(isBuy: Boolean) {
        _uiState.update { state ->
            state.copy(
                isBuyMode = isBuy,
                selectedQuantities = emptyMap() // Clear selections when switching modes
            )
        }
        updateTotalCost()
    }

    /**
     * Set the selected quantity for an item.
     */
    fun setSelectedQuantity(itemId: String, quantity: Int) {
        val currentState = _uiState.value
        val maxQuantity = if (currentState.isBuyMode) {
            // In buy mode, limit by player money
            val item = currentState.shopItems.find { it.id == itemId }
            if (item != null && item.buyPrice > 0) {
                (currentState.playerMoney / item.buyPrice).coerceAtMost(99)
            } else {
                99
            }
        } else {
            // In sell mode, limit by player's inventory count
            val item = currentState.playerItems.find { it.id == itemId }
            item?.quantity ?: 0
        }

        val validQuantity = quantity.coerceIn(0, maxQuantity)

        _uiState.update { state ->
            state.copy(
                selectedQuantities = state.selectedQuantities + (itemId to validQuantity)
            )
        }
        updateTotalCost()
    }

    /**
     * Update the total cost based on selected items.
     */
    private fun updateTotalCost() {
        val state = _uiState.value
        val items = if (state.isBuyMode) state.shopItems else state.playerItems

        val total = state.selectedQuantities.entries.sumOf { (itemId, quantity) ->
            val item = items.find { it.id == itemId }
            if (item != null) {
                val price = if (state.isBuyMode) item.buyPrice else item.sellPrice
                price * quantity
            } else {
                0
            }
        }

        _uiState.update { it.copy(
            totalCost = total,
            canAfford = total <= state.playerMoney
        ) }
    }

    /**
     * Show confirmation dialog before transaction.
     */
    fun confirmTransaction() {
        if (_uiState.value.totalCost > 0) {
            _uiState.update { it.copy(showConfirmDialog = true) }
        }
    }

    /**
     * Dismiss the confirmation dialog.
     */
    fun dismissDialog() {
        _uiState.update { it.copy(showConfirmDialog = false) }
    }

    /**
     * Execute the buy/sell transaction against the persisted player data.
     */
    fun executeTransaction() {
        val state = _uiState.value
        val selections = state.selectedQuantities.filterValues { it > 0 }
        if (selections.isEmpty()) {
            dismissDialog()
            return
        }

        safeLaunch {
            val player = playerDao.getPlayer()
            if (player == null) {
                emitError("No active save found")
                dismissDialog()
                return@safeLaunch
            }

            if (state.isBuyMode) {
                // Process purchase
                val totalCost = selections.entries.sumOf { (itemId, quantity) ->
                    (state.shopItems.find { it.id == itemId }?.buyPrice ?: 0) * quantity
                }
                if (totalCost > player.money) {
                    emitError("Not enough money!")
                    dismissDialog()
                    return@safeLaunch
                }

                selections.forEach { (itemId, quantity) ->
                    if (state.shopItems.any { it.id == itemId }) {
                        inventoryDao.addItem(itemId, quantity)
                    }
                }
                playerDao.updateMoney(player.id, player.money - totalCost)
            } else {
                // Process sale
                var totalEarned = 0
                selections.forEach { (itemId, quantity) ->
                    val item = state.playerItems.find { it.id == itemId } ?: return@forEach
                    val removed = inventoryDao.removeQuantity(itemId, quantity)
                    if (removed > 0) {
                        totalEarned += item.sellPrice * quantity
                    }
                }
                inventoryDao.deleteEmptyItems()
                playerDao.updateMoney(player.id, player.money + totalEarned)
            }

            _uiState.update { it.copy(
                selectedQuantities = emptyMap(),
                totalCost = 0,
                showConfirmDialog = false
            ) }
            refreshPlayerData()
        }
    }

    /**
     * Resolves a persisted inventory row to a sellable UI item.
     * Items are looked up in the ItemDataSource catalog first, then the shop
     * catalog for shop-only ids; key items and unsellable items are excluded.
     */
    private fun InventoryEntity.toSellableUi(): ShopItemUi? {
        ItemDataSource.getById(itemId)?.let { item ->
            if (item.isKeyItem || item.sellPrice <= 0) return null
            return ShopItemUi(
                id = item.id,
                name = item.name,
                description = item.description,
                buyPrice = item.price,
                sellPrice = item.sellPrice,
                quantity = quantity,
                category = item.category
            )
        }
        val shopItem = ShopDataSource.allItems[itemId] ?: return null
        if (shopItem.sellPrice <= 0) return null
        return ShopItemUi(
            id = shopItem.id,
            name = shopItem.name,
            description = shopItem.description,
            buyPrice = shopItem.buyPrice,
            sellPrice = shopItem.sellPrice,
            quantity = quantity,
            category = shopItem.category
        )
    }
}

/**
 * UI state for the shop screen.
 */
data class ShopUiState(
    val shopName: String = "",
    val shopType: ShopType = ShopType.MART,
    val shopItems: List<ShopItemUi> = emptyList(),
    val playerItems: List<ShopItemUi> = emptyList(),
    val playerMoney: Int = 0,
    val isBuyMode: Boolean = true,
    val selectedQuantities: Map<String, Int> = emptyMap(),
    val totalCost: Int = 0,
    val canAfford: Boolean = true,
    val showConfirmDialog: Boolean = false,
    val isLoading: Boolean = true
)

/**
 * UI model for a shop item.
 */
data class ShopItemUi(
    val id: String,
    val name: String,
    val description: String,
    val buyPrice: Int,
    val sellPrice: Int,
    val quantity: Int = 1, // For player items, this is inventory count
    val category: ItemCategory = ItemCategory.HEALING
)

/**
 * Extension to convert shop item data to UI model.
 */
fun ShopItem.toUi(): ShopItemUi = ShopItemUi(
    id = id,
    name = name,
    description = description,
    buyPrice = buyPrice,
    sellPrice = sellPrice,
    quantity = stock,
    category = category
)
