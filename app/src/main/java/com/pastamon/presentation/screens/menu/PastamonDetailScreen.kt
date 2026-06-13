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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.domain.model.pastamon.FreshnessLevel
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.presentation.screens.components.common.PastaButton
import com.pastamon.presentation.screens.components.common.PastaButtonVariant
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.SurfaceTan
import com.pastamon.presentation.theme.TertiaryBasil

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

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = uiState.pastamon?.displayName ?: "Pastamon Details",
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
        if (uiState.pastamon == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues),
                contentAlignment = Alignment.Center
            ) {
                Text("Loading...")
            }
            return@Scaffold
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
            Surface(
                modifier = Modifier.size(100.dp),
                shape = CircleShape,
                color = if (isShiny) PrimaryGolden.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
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
                    freshness = freshness,
                    level = freshnessLevel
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
 * Freshness meter with level indicator and progress bar.
 */
@Composable
private fun FreshnessMeter(
    freshness: Float,
    level: FreshnessLevel
) {
    val color = when (level) {
        FreshnessLevel.AL_DENTE -> TertiaryBasil
        FreshnessLevel.FRESH -> Color(0xFF8BC34A)
        FreshnessLevel.SLIGHTLY_STALE -> PrimaryGolden
        FreshnessLevel.STALE -> Color(0xFFFF9800)
        FreshnessLevel.EXPIRED -> SecondaryTomato
    }

    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Freshness",
                    modifier = Modifier.size(16.dp),
                    tint = color
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = level.name.replace("_", " "),
                    style = MaterialTheme.typography.labelMedium,
                    color = color,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Text(
                text = "${freshness.toInt()}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        LinearProgressIndicator(
            progress = { freshness / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = level.description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceTan),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Base Stats",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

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
                    name = name,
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
}

/**
 * Individual stat bar with IV/EV indicators.
 */
@Composable
private fun StatBar(
    name: String,
    value: Int,
    iv: Int,
    ev: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(60.dp)
        )

        Text(
            text = value.toString(),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.End
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Stat bar (max ~200 for visualization)
        LinearProgressIndicator(
            progress = { (value / 200f).coerceIn(0f, 1f) },
            modifier = Modifier
                .weight(1f)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp)),
            color = getStatColor(value),
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )

        Spacer(modifier = Modifier.width(8.dp))

        // IV indicator
        Text(
            text = "IV:$iv",
            style = MaterialTheme.typography.labelSmall,
            color = if (iv == 31) TertiaryBasil else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(40.dp)
        )

        // EV indicator
        Text(
            text = "EV:$ev",
            style = MaterialTheme.typography.labelSmall,
            color = if (ev > 0) PrimaryGolden else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(48.dp)
        )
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
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceTan),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Moves",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                IconButton(onClick = onSwitchMoves) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = "Switch move order"
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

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
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SurfaceTan),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Information",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Ability
            ability?.let {
                InfoRow(label = "Ability", value = it.name)
                Text(
                    text = it.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 80.dp, bottom = 8.dp)
                )
            }

            InfoRow(label = "Pastadex #", value = speciesId.toString().padStart(3, '0'))
            InfoRow(label = "Nature", value = nature)
            InfoRow(label = "OT", value = originalTrainer)
            InfoRow(label = "Met at", value = caughtLocation)
            InfoRow(label = "Friendship", value = "$friendship/255")
        }
    }
}

/**
 * Simple info row with label and value.
 */
@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(80.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )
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
 * Returns a color based on stat value.
 */
private fun getStatColor(value: Int): Color {
    return when {
        value >= 150 -> TertiaryBasil
        value >= 100 -> Color(0xFF8BC34A)
        value >= 70 -> PrimaryGolden
        value >= 50 -> Color(0xFFFF9800)
        else -> SecondaryTomato
    }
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
