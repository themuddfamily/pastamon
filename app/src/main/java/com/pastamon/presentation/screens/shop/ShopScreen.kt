package com.pastamon.presentation.screens.shop

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.pastamon.presentation.screens.components.common.PastaButton

@Composable
fun ShopScreen(
    shopId: String,
    onNavigateBack: () -> Unit,
    viewModel: ShopViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(shopId) {
        viewModel.loadShop(shopId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Header with shop name and player money
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = uiState.shopName,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = "${uiState.playerMoney}",
                style = MaterialTheme.typography.titleLarge
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Tab row for Buy/Sell
        SecondaryTabRow(selectedTabIndex = if (uiState.isBuyMode) 0 else 1) {
            Tab(
                selected = uiState.isBuyMode,
                onClick = { viewModel.setBuyMode(true) },
                text = { Text("Buy") }
            )
            Tab(
                selected = !uiState.isBuyMode,
                onClick = { viewModel.setBuyMode(false) },
                text = { Text("Sell") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Item list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(if (uiState.isBuyMode) uiState.shopItems else uiState.playerItems) { item ->
                ShopItemCard(
                    item = item,
                    isBuyMode = uiState.isBuyMode,
                    onQuantityChange = { quantity ->
                        viewModel.setSelectedQuantity(item.id, quantity)
                    },
                    selectedQuantity = uiState.selectedQuantities[item.id] ?: 0
                )
            }
        }

        // Transaction button
        if (uiState.totalCost > 0) {
            PastaButton(
                text = if (uiState.isBuyMode) "Buy (${uiState.totalCost})" else "Sell (${uiState.totalCost})",
                onClick = { viewModel.confirmTransaction() },
                enabled = uiState.canAfford || !uiState.isBuyMode
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        PastaButton(
            text = "Leave Shop",
            onClick = onNavigateBack
        )
    }

    // Confirmation dialog
    if (uiState.showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { viewModel.dismissDialog() },
            title = { Text(if (uiState.isBuyMode) "Confirm Purchase" else "Confirm Sale") },
            text = { Text("Total: ${uiState.totalCost}") },
            confirmButton = {
                TextButton(onClick = { viewModel.executeTransaction() }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissDialog() }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ShopItemCard(
    item: ShopItemUi,
    isBuyMode: Boolean,
    onQuantityChange: (Int) -> Unit,
    selectedQuantity: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Item icon placeholder
            Surface(
                modifier = Modifier.size(48.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = MaterialTheme.shapes.small
            ) {
                // Icon would go here
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 2
                )
                Text(
                    text = if (isBuyMode) "${item.buyPrice}" else "${item.sellPrice}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Quantity selector
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { onQuantityChange(maxOf(0, selectedQuantity - 1)) }) {
                    Text("-")
                }
                Text(
                    text = selectedQuantity.toString(),
                    modifier = Modifier.width(32.dp),
                    style = MaterialTheme.typography.titleMedium
                )
                IconButton(onClick = { onQuantityChange(selectedQuantity + 1) }) {
                    Text("+")
                }
            }
        }
    }
}
