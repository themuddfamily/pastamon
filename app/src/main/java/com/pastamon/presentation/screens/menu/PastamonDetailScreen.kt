package com.pastamon.presentation.screens.menu

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.domain.model.pastamon.FreshnessLevel
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.presentation.screens.components.common.CircularIconBadge
import com.pastamon.presentation.screens.components.common.FreshnessMeter
import com.pastamon.presentation.screens.components.common.LabelValueRow
import com.pastamon.presentation.screens.components.common.LoadingBox
import com.pastamon.presentation.screens.components.common.PastaButton
import com.pastamon.presentation.screens.components.common.PastaButtonVariant
import com.pastamon.presentation.screens.components.common.PastaScaffold
import com.pastamon.presentation.screens.components.common.PastaSectionCard
import com.pastamon.presentation.screens.pastadex.components.pastamon.StatBar
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.SurfaceTan

/**
 * Tabs for the Pastamon detail screen.
 */
private enum class DetailTab(val title: String) {
    STATS("Stats"),
    MOVES("Moves"),
    INFO("Info")
}

/**
 * Full Pastamon details screen showing stats, moves, ability, and options.
 *
 * @param navController Navigation controller for screen transitions
 * @param pastamonId The ID of the Pastamon to display
 * @param viewModel The PastamonDetailViewModel instance
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastamonDetailScreen(
    navController: NavController,
    pastamonId: Long,
    viewModel: PastamonDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }

    PastaScaffold(
        title = uiState.pastamon?.displayName ?: "Pastamon Details",
        onBack = { navController.popBackStack() },
        containerColor = SurfaceTan
    ) { paddingValues ->
        if (uiState.pastamon == null) {
            LoadingBox(
                modifier = Modifier.padding(paddingValues)
            )
            return@PastaScaffold
        }

        val pastamon = uiState.pastamon!!

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(BackgroundCream)
        ) {
            // Header with Pastamon info
            PastamonHeader(
                displayName = pastamon.displayName,
                level = pastamon.level,
                isShiny = pastamon.isShiny,
                freshness = pastamon.freshness,
                heldItem = uiState.heldItemName
            )

            // Tab Row
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = SurfaceTan
            ) {
                DetailTab.entries.forEachIndexed { index, tab ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(tab.title) }
                    )
                }
            }

            // Tab Content
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (DetailTab.entries[selectedTab]) {
                    DetailTab.STATS -> {
                        item {
                            StatsSection(
                                effectiveStats = uiState.effectiveStats,
                                ivs = pastamon.ivs,
                                evs = pastamon.evs,
                                nature = pastamon.nature.displayName
                            )
                        }
                    }
                    DetailTab.MOVES -> {
                        item {
                            MovesSection(
                                moves = uiState.moves,
                                onSwitchMoves = { viewModel.showSwitchMovesDialog() }
                            )
                        }
                    }
                    DetailTab.INFO -> {
                        item {
                            InfoSection(
                                speciesId = pastamon.speciesId,
                                nature = pastamon.nature.displayName,
                                ability = uiState.abilityInfo,
                                originalTrainer = pastamon.originalTrainer,
                                caughtLocation = pastamon.caughtLocation,
                                friendship = pastamon.friendship
                            )
                        }
                    }
                }
            }

            // Action Buttons
            ActionButtonRow(
                onGiveItem = { viewModel.showGiveItemDialog() },
                onRelease = { viewModel.showReleaseDialog() },
                canRelease = uiState.canRelease
            )
        }

        // Release Confirmation Dialog
        if (uiState.showReleaseDialog) {
            ReleaseConfirmationDialog(
                pastamonName = pastamon.displayName,
                onConfirm = {
                    viewModel.confirmRelease()
                    navController.popBackStack()
                },
                onDismiss = { viewModel.dismissReleaseDialog() }
            )
        }

        // Switch Moves Dialog
        if (uiState.showSwitchMovesDialog) {
            SwitchMovesDialog(
                moves = uiState.moves,
                onReorder = { from, to -> viewModel.reorderMoves(from, to) },
                onDismiss = { viewModel.dismissSwitchMovesDialog() }
            )
        }
    }
}

/**
 * Header section with Pastamon sprite, name, level, and freshness.
 */
@Composable
private fun PastamonHeader(
    displayName: String,
    level: Int,
    isShiny: Boolean,
    freshness: Float,
    heldItem: String?
) {
    val freshnessLevel = FreshnessLevel.fromPercentage(freshness)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceTan),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sprite Placeholder
            CircularIconBadge(
                size = 100.dp,
                backgroundColor = if (isShiny) {
                    PrimaryGolden.copy(alpha = 0.3f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant
                }
            ) {
                Text(
                    text = "?",
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold
                )
                if (isShiny) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Shiny",
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                            .size(20.dp),
                        tint = PrimaryGolden
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (isShiny) {
                        Text(
                            text = " ★",
                            color = PrimaryGolden,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "Level $level",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Freshness Meter
                FreshnessMeter(
                    level = freshnessLevel,
                    freshness = freshness
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = freshnessLevel.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Held Item
                heldItem?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Holding: ",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = it,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryGolden
                        )
                    }
                }
            }
        }
    }
}

/**
 * Stats section with IV/EV visualization.
 */
@Composable
private fun StatsSection(
    effectiveStats: PastamonStats?,
    ivs: PastamonStats,
    evs: PastamonStats,
    nature: String
) {
    PastaSectionCard(
        title = "Base Stats",
        modifier = Modifier.fillMaxWidth(),
        containerColor = SurfaceTan
    ) {
        Text(
            text = "Nature: $nature",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Stat Bars
        val stats = listOf(
            "HP" to Triple(effectiveStats?.hp ?: 0, ivs.hp, evs.hp),
            "Attack" to Triple(effectiveStats?.attack ?: 0, ivs.attack, evs.attack),
            "Defense" to Triple(effectiveStats?.defense ?: 0, ivs.defense, evs.defense),
            "Sp. Atk" to Triple(effectiveStats?.specialAttack ?: 0, ivs.specialAttack, evs.specialAttack),
            "Sp. Def" to Triple(effectiveStats?.specialDefense ?: 0, ivs.specialDefense, evs.specialDefense),
            "Speed" to Triple(effectiveStats?.speed ?: 0, ivs.speed, evs.speed)
        )

        stats.forEach { (name, values) ->
            StatBar(
                statName = name,
                value = values.first,
                iv = values.second,
                ev = values.third
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Total
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Total",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${effectiveStats?.total ?: 0}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryGolden
            )
        }
    }
}

/**
 * Moves section with type, power, and PP display.
 */
@Composable
private fun MovesSection(
    moves: List<MoveInfo>,
    onSwitchMoves: () -> Unit
) {
    PastaSectionCard(
        title = "Moves",
        modifier = Modifier.fillMaxWidth(),
        containerColor = SurfaceTan,
        trailing = {
            IconButton(onClick = onSwitchMoves) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = "Switch move order"
                )
            }
        }
    ) {
        if (moves.isEmpty()) {
            Text(
                text = "No moves learned yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            moves.forEachIndexed { index, move ->
                MoveCard(move = move, index = index + 1)
                if (index < moves.lastIndex) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}

/**
 * Card for a single move.
 */
@Composable
private fun MoveCard(
    move: MoveInfo,
    index: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        color = move.typeColor.copy(alpha = 0.1f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Move Number
            Text(
                text = "$index.",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(24.dp)
            )

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = move.name,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    // Type Badge
                    Surface(
                        shape = RoundedCornerShape(4.dp),
                        color = move.typeColor
                    ) {
                        Text(
                            text = move.typeName,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row {
                    move.power?.let {
                        Text(
                            text = "Power: $it",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Text(
                        text = move.category,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // PP
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "PP",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${move.currentPp}/${move.maxPp}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/**
 * Info section with ability, OT, and other details.
 */
@Composable
private fun InfoSection(
    speciesId: Int,
    nature: String,
    ability: AbilityInfo?,
    originalTrainer: String,
    caughtLocation: String,
    friendship: Int
) {
    PastaSectionCard(
        title = "Information",
        modifier = Modifier.fillMaxWidth(),
        containerColor = SurfaceTan
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        // Ability
        ability?.let {
            LabelValueRow(label = "Ability", value = it.name)
            Text(
                text = it.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 80.dp, bottom = 8.dp)
            )
        }

        LabelValueRow(label = "Pastadex #", value = speciesId.toString().padStart(3, '0'))
        LabelValueRow(label = "Nature", value = nature)
        LabelValueRow(label = "OT", value = originalTrainer)
        LabelValueRow(label = "Met at", value = caughtLocation)
        LabelValueRow(label = "Friendship", value = "$friendship/255")
    }
}

/**
 * Action buttons at the bottom of the screen.
 */
@Composable
private fun ActionButtonRow(
    onGiveItem: () -> Unit,
    onRelease: () -> Unit,
    canRelease: Boolean
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = SurfaceTan,
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            PastaButton(
                text = "Give Item",
                onClick = onGiveItem,
                modifier = Modifier.weight(1f),
                variant = PastaButtonVariant.PRIMARY
            )
            PastaButton(
                text = "Release",
                onClick = onRelease,
                modifier = Modifier.weight(1f),
                enabled = canRelease,
                variant = PastaButtonVariant.SECONDARY
            )
        }
    }
}

/**
 * Dialog for confirming Pastamon release.
 */
@Composable
private fun ReleaseConfirmationDialog(
    pastamonName: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Release $pastamonName?") },
        text = {
            Text("Are you sure you want to release $pastamonName? This action cannot be undone.")
        },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Release", color = SecondaryTomato)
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
 * Dialog for reordering moves.
 */
@Composable
private fun SwitchMovesDialog(
    moves: List<MoveInfo>,
    onReorder: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Switch Moves") },
        text = {
            Column {
                Text("Tap two moves to swap their positions.")
                Spacer(modifier = Modifier.height(16.dp))
                moves.forEachIndexed { index, move ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${index + 1}.",
                                modifier = Modifier.width(24.dp)
                            )
                            Text(
                                text = move.name,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Done")
            }
        },
        dismissButton = {}
    )
}

/**
 * Data class for move information display.
 */
data class MoveInfo(
    val id: String,
    val name: String,
    val typeName: String,
    val typeColor: Color,
    val category: String,
    val power: Int?,
    val currentPp: Int,
    val maxPp: Int
)

/**
 * Data class for ability information display.
 */
data class AbilityInfo(
    val id: String,
    val name: String,
    val description: String
)
