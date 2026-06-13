package com.pastamon.presentation.screens.restaurant

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.pastamon.domain.model.restaurant.MenuItem
import com.pastamon.domain.model.restaurant.Restaurant
import com.pastamon.domain.model.restaurant.Staff
import com.pastamon.domain.model.restaurant.StaffRole
import com.pastamon.presentation.screens.components.common.EmptyStateMessage
import com.pastamon.presentation.screens.components.common.ErrorBox
import com.pastamon.presentation.screens.components.common.LabelValueRow
import com.pastamon.presentation.screens.components.common.LoadingBox
import com.pastamon.presentation.screens.components.common.PastaButton
import com.pastamon.presentation.screens.components.common.PastaButtonVariant
import com.pastamon.presentation.screens.components.common.PastaSectionCard

@Composable
fun RestaurantScreen(
    viewModel: RestaurantViewModel = hiltViewModel(),
    onNavigateToStaffHiring: () -> Unit = {},
    onNavigateToMenuEditor: () -> Unit = {},
    onNavigateToUpgrades: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold { paddingValues ->
        when (val state = uiState) {
            is RestaurantUiState.Loading -> {
                LoadingBox(modifier = Modifier.padding(paddingValues))
            }
            is RestaurantUiState.Error -> {
                ErrorBox(
                    message = state.message,
                    modifier = Modifier.padding(paddingValues)
                )
            }
            is RestaurantUiState.Success -> {
                RestaurantContent(
                    restaurant = state.restaurant,
                    dailyIncome = state.dailyIncome,
                    mascotName = state.mascotName,
                    onCollectIncome = { viewModel.collectIncome() },
                    onNavigateToStaffHiring = onNavigateToStaffHiring,
                    onNavigateToMenuEditor = onNavigateToMenuEditor,
                    onNavigateToUpgrades = onNavigateToUpgrades,
                    modifier = Modifier.padding(paddingValues)
                )
            }
        }
    }
}

@Composable
private fun RestaurantContent(
    restaurant: Restaurant,
    dailyIncome: Int,
    mascotName: String?,
    onCollectIncome: () -> Unit,
    onNavigateToStaffHiring: () -> Unit,
    onNavigateToMenuEditor: () -> Unit,
    onNavigateToUpgrades: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Restaurant Header
        item {
            RestaurantHeader(
                restaurant = restaurant,
                dailyIncome = dailyIncome,
                onCollectIncome = onCollectIncome
            )
        }

        // Stats Card
        item {
            RestaurantStatsCard(restaurant = restaurant)
        }

        // Mascot Section
        item {
            MascotCard(
                mascotId = restaurant.mascot,
                mascotName = mascotName
            )
        }

        // Staff Section
        item {
            StaffSection(
                staff = restaurant.staff,
                onHireStaff = onNavigateToStaffHiring
            )
        }

        // Menu Section
        item {
            MenuSection(
                dishes = restaurant.menu.dishes,
                maxDishes = restaurant.menu.maxDishes,
                onEditMenu = onNavigateToMenuEditor
            )
        }

        // Upgrade Button
        item {
            PastaButton(
                onClick = onNavigateToUpgrades,
                modifier = Modifier.fillMaxWidth(),
                variant = PastaButtonVariant.PRIMARY
            ) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Build / Upgrade Facilities")
            }
        }
    }
}

@Composable
private fun RestaurantHeader(
    restaurant: Restaurant,
    dailyIncome: Int,
    onCollectIncome: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = restaurant.name,
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = restaurant.location,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                    )
                }
                Icon(
                    imageVector = Icons.Default.Restaurant,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Daily Income Display
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AttachMoney,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Daily Income",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Text(
                                text = "$dailyIncome coins",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    PastaButton(
                        text = "Collect",
                        onClick = onCollectIncome,
                        variant = PastaButtonVariant.PRIMARY
                    )
                }
            }
        }
    }
}

@Composable
private fun RestaurantStatsCard(restaurant: Restaurant) {
    PastaSectionCard(
        title = "Restaurant Stats",
        modifier = Modifier.fillMaxWidth()
    ) {
        // Level
        LabelValueRow(label = "Level", value = "${restaurant.level}/10")
        LinearProgressIndicator(
            progress = { restaurant.level / 10f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Reputation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.tertiary
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Reputation")
            }
            Text(
                text = "${restaurant.reputation}/1000",
                fontWeight = FontWeight.Bold
            )
        }
        LinearProgressIndicator(
            progress = { restaurant.reputation / 1000f },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )
    }
}

@Composable
private fun MascotCard(
    mascotId: Long?,
    mascotName: String?
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Pets,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = if (mascotId != null) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                }
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Mascot Pastamon",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = mascotName ?: "No mascot assigned",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (mascotId != null) {
                        MaterialTheme.colorScheme.onSurface
                    } else {
                        MaterialTheme.colorScheme.outline
                    }
                )
            }
            if (mascotId == null) {
                PastaButton(
                    text = "Assign",
                    onClick = { /* Assign mascot */ },
                    variant = PastaButtonVariant.OUTLINED
                )
            }
        }
    }
}

@Composable
private fun StaffSection(
    staff: List<Staff>,
    onHireStaff: () -> Unit
) {
    PastaSectionCard(
        title = "Staff (${staff.size})",
        modifier = Modifier.fillMaxWidth(),
        trailing = {
            PastaButton(
                text = "Hire",
                onClick = onHireStaff,
                variant = PastaButtonVariant.OUTLINED
            )
        }
    ) {
        if (staff.isEmpty()) {
            EmptyStateMessage(
                title = "No staff hired yet",
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            staff.forEach { staffMember ->
                StaffItem(staff = staffMember)
                if (staffMember != staff.last()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun StaffItem(staff: Staff) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = staff.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${staff.role.name} - Skill: ${staff.skill}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.outline
            )
        }
        Text(
            text = "${staff.salary}/day",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun MenuSection(
    dishes: List<MenuItem>,
    maxDishes: Int,
    onEditMenu: () -> Unit
) {
    PastaSectionCard(
        title = "Menu (${dishes.size}/$maxDishes)",
        modifier = Modifier.fillMaxWidth(),
        trailing = {
            PastaButton(
                text = "Edit",
                onClick = onEditMenu,
                variant = PastaButtonVariant.OUTLINED
            )
        }
    ) {
        if (dishes.isEmpty()) {
            EmptyStateMessage(
                title = "No dishes on menu",
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            dishes.take(5).forEach { dish ->
                MenuItemRow(menuItem = dish)
                if (dish != dishes.take(5).last()) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                }
            }
            if (dishes.size > 5) {
                Text(
                    text = "...and ${dishes.size - 5} more",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun MenuItemRow(menuItem: MenuItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = menuItem.recipeId,
            style = MaterialTheme.typography.bodyMedium,
            color = if (menuItem.isAvailable) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.outline
            }
        )
        Text(
            text = "${menuItem.price} coins",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium
        )
    }
}
