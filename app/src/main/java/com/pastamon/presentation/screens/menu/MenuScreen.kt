package com.pastamon.presentation.screens.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.presentation.navigation.Screen
import com.pastamon.presentation.screens.components.common.PastaButton
import com.pastamon.presentation.screens.components.common.PastaButtonVariant
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.SurfaceTan

/**
 * Main pause menu screen with options for party, inventory, Pastadex,
 * player card, save, options, and returning to title.
 *
 * @param navController Navigation controller for screen transitions
 * @param onDismiss Callback when menu is closed
 * @param viewModel The MenuViewModel instance
 */
@Composable
fun MenuScreen(
    navController: NavController,
    onDismiss: () -> Unit,
    viewModel: MenuViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.5f))
    ) {
        // Menu Card
        Card(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(16.dp)
                .width(280.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = SurfaceTan
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Header with close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Menu",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close menu"
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Player Info Bar
                PlayerInfoBar(
                    playerName = uiState.playerName,
                    money = uiState.money,
                    playTime = uiState.formattedPlayTime
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Menu Options
                MenuOption(
                    icon = Icons.Default.Pets,
                    label = "Pastamon",
                    description = "View your party",
                    onClick = { navController.navigate(Screen.Team.route) }
                )

                MenuOption(
                    icon = Icons.Default.Backpack,
                    label = "Bag",
                    description = "Check your items",
                    onClick = { navController.navigate(Screen.Bag.route) }
                )

                MenuOption(
                    icon = Icons.Default.Book,
                    label = "Pastadex",
                    description = "Pastamon encyclopedia",
                    onClick = { navController.navigate(Screen.Pastadex.route) }
                )

                MenuOption(
                    icon = Icons.Default.Person,
                    label = "Player Card",
                    description = "View your profile",
                    onClick = { /* TODO: Navigate to player card */ }
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Save Button
                PastaButton(
                    text = "Save",
                    onClick = { viewModel.saveGame() },
                    modifier = Modifier.fillMaxWidth(),
                    variant = PastaButtonVariant.PRIMARY
                )

                // Options Button
                PastaButton(
                    text = "Options",
                    onClick = { navController.navigate(Screen.Options.route) },
                    modifier = Modifier.fillMaxWidth(),
                    variant = PastaButtonVariant.OUTLINED
                )

                // Return to Title Button
                PastaButton(
                    text = "Return to Title",
                    onClick = {
                        viewModel.returnToTitle()
                        navController.navigate(Screen.Title.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    variant = PastaButtonVariant.SECONDARY
                )
            }
        }
    }
}

/**
 * Displays player info including name, money, and play time.
 */
@Composable
private fun PlayerInfoBar(
    playerName: String,
    money: Int,
    playTime: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp)),
        color = BackgroundCream
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = playerName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$${money}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = PrimaryGolden
                )
                Text(
                    text = playTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * A single menu option row with icon, label, and description.
 */
@Composable
private fun MenuOption(
    icon: ImageVector,
    label: String,
    description: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = BackgroundCream
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = PrimaryGolden
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
