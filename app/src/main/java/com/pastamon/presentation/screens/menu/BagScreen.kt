package com.pastamon.presentation.screens.menu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.presentation.screens.components.common.PastaButton
import com.pastamon.presentation.screens.components.common.PastaButtonVariant
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.SurfaceTan
import com.pastamon.presentation.theme.TertiaryBasil

/**
 * Inventory category tabs for the bag screen.
 */
enum class BagCategory(
    val displayName: String,
    val icon: ImageVector,
    val color: Color
) {
    HEALING("Healing", Icons.Default.Healing, SecondaryTomato),
    PASTA_BOWLS("Pasta Bowls", Icons.Default.Restaurant, PrimaryGolden),
    BATTLE_ITEMS("Battle Items", Icons.Default.Shield, Color(0xFF5C6BC0)),
    KEY_ITEMS("Key Items", Icons.Default.Key, Color(0xFF78909C)),
    INGREDIENTS("Ingredients", Icons.Default.Cookie, TertiaryBasil)
}

/**
 * Inventory management screen showing items by category.
 *
 * @param navController Navigation controller for screen transitions
 * @param viewModel The BagViewModel instance
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BagScreen(
    navController: NavController,
    viewModel: BagViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Bag",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Go back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceTan
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(BackgroundCream)
        ) {
            // Category Tabs
            CategoryTabRow(
                selectedCategory = uiState.selectedCategory,
                onCategorySelected = { viewModel.selectCategory(it) }
            )

            // Item List
            Box(modifier = Modifier.weight(1f)) {
                if (uiState.currentItems.isEmpty()) {
                    EmptyBagMessage(category = uiState.selectedCategory)
                } else {
                    ItemList(
                        items = uiState.currentItems,
                        selectedItem = uiState.selectedItem,
                        onItemClick = { viewModel.selectItem(it) }
                    )
                }
            }

            // Item Action Panel
            AnimatedVisibility(
                visible = uiState.selectedItem != null,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                uiState.selectedItem?.let { item ->
                    ItemActionPanel(
                        item = item,
                        onUse = { viewModel.useItem() },
                        onGive = { viewModel.showGiveDialog() },
                        onToss = { viewModel.showTossDialog() },
                        canUse = uiState.selectedCategory != BagCategory.KEY_ITEMS,
                        canGive = uiState.selectedCategory != BagCategory.KEY_ITEMS,
                        canToss = uiState.selectedCategory != BagCategory.KEY_ITEMS
                    )
                }
            }
        }

        // Toss Confirmation Dialog
        if (uiState.showTossDialog) {
            TossConfirmationDialog(
                itemName = uiState.selectedItem?.name ?: "",
                quantity = uiState.tossQuantity,
                maxQuantity = uiState.selectedItem?.quantity ?: 1,
                onQuantityChange = { viewModel.setTossQuantity(it) },
                onConfirm = { viewModel.confirmToss() },
                onDismiss = { viewModel.dismissTossDialog() }
            )
        }

        // Give Item Dialog
        if (uiState.showGiveDialog) {
            GiveItemDialog(
                itemName = uiState.selectedItem?.name ?: "",
                partyMembers = uiState.partyMembers,
                onSelectPastamon = { viewModel.giveItemToPastamon(it) },
                onDismiss = { viewModel.dismissGiveDialog() }
            )
        }
    }
}

/**
 * Tab row for selecting item categories.
 */
@Composable
private fun CategoryTabRow(
    selectedCategory: BagCategory,
    onCategorySelected: (BagCategory) -> Unit
) {
    ScrollableTabRow(
        selectedTabIndex = BagCategory.entries.indexOf(selectedCategory),
        containerColor = SurfaceTan,
        contentColor = MaterialTheme.colorScheme.onSurface,
        edgePadding = 8.dp
    ) {
        BagCategory.entries.forEach { category ->
            Tab(
                selected = category == selectedCategory,
                onClick = { onCategorySelected(category) },
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                            tint = if (category == selectedCategory) category.color else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = category.displayName,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                selectedContentColor = category.color,
                unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Scrollable list of items.
 */
@Composable
private fun ItemList(
    items: List<BagItem>,
    selectedItem: BagItem?,
    onItemClick: (BagItem) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items, key = { it.id }) { item ->
            ItemCard(
                item = item,
                isSelected = item.id == selectedItem?.id,
                onClick = { onItemClick(item) }
            )
        }
    }
}

/**
 * Card displaying a single item with its icon, name, description, and quantity.
 */
@Composable
private fun ItemCard(
    item: BagItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) PrimaryGolden.copy(alpha = 0.2f) else SurfaceTan
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSelected) 4.dp else 1.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Item Icon
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = item.category.color.copy(alpha = 0.2f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        imageVector = item.category.icon,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = item.category.color
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Item Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = item.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // Quantity Badge
            if (item.quantity > 1 || item.category != BagCategory.KEY_ITEMS) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                    Text(
                        text = "x${item.quantity}",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

/**
 * Panel with action buttons for the selected item.
 */
@Composable
private fun ItemActionPanel(
    item: BagItem,
    onUse: () -> Unit,
    onGive: () -> Unit,
    onToss: () -> Unit,
    canUse: Boolean,
    canGive: Boolean,
    canToss: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceTan,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = item.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (canUse) {
                    PastaButton(
                        text = "Use",
                        onClick = onUse,
                        modifier = Modifier.weight(1f),
                        variant = PastaButtonVariant.PRIMARY
                    )
                }
                if (canGive) {
                    PastaButton(
                        text = "Give",
                        onClick = onGive,
                        modifier = Modifier.weight(1f),
                        variant = PastaButtonVariant.OUTLINED
                    )
                }
                if (canToss) {
                    PastaButton(
                        text = "Toss",
                        onClick = onToss,
                        modifier = Modifier.weight(1f),
                        variant = PastaButtonVariant.SECONDARY
                    )
                }
            }
        }
    }
}

/**
 * Message shown when a bag category is empty.
 */
@Composable
private fun EmptyBagMessage(category: BagCategory) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = category.icon,
                contentDescription = null,
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No ${category.displayName}",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "This pocket is empty",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * Dialog for confirming item toss action.
 */
@Composable
private fun TossConfirmationDialog(
    itemName: String,
    quantity: Int,
    maxQuantity: Int,
    onQuantityChange: (Int) -> Unit,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Toss Item") },
        text = {
            Column {
                Text("How many $itemName would you like to toss?")
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    IconButton(
                        onClick = { if (quantity > 1) onQuantityChange(quantity - 1) }
                    ) {
                        Text("-", style = MaterialTheme.typography.headlineMedium)
                    }
                    Text(
                        text = quantity.toString(),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { if (quantity < maxQuantity) onQuantityChange(quantity + 1) }
                    ) {
                        Text("+", style = MaterialTheme.typography.headlineMedium)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Toss", color = SecondaryTomato)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Dialog for giving an item to a Pastamon.
 */
@Composable
private fun GiveItemDialog(
    itemName: String,
    partyMembers: List<PartyMemberSummary>,
    onSelectPastamon: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Give $itemName") },
        text = {
            Column {
                Text("Select a Pastamon to hold this item:")
                Spacer(modifier = Modifier.height(16.dp))
                partyMembers.forEach { member ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp)
                            .clickable { onSelectPastamon(member.id) },
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f)
                            )
                            if (member.heldItem != null) {
                                Text(
                                    text = "(${member.heldItem})",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

/**
 * Data class representing an item in the bag.
 */
data class BagItem(
    val id: String,
    val name: String,
    val description: String,
    val quantity: Int,
    val category: BagCategory
)

/**
 * Summary data for a party member in the give item dialog.
 */
data class PartyMemberSummary(
    val id: Long,
    val name: String,
    val heldItem: String? = null
)
