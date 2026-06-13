package com.pastamon.presentation.screens.menu

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.domain.model.pastamon.FreshnessLevel
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.StatusCondition
import com.pastamon.presentation.navigation.Screen
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.SurfaceTan
import com.pastamon.presentation.theme.TertiaryBasil
import org.burnoutcrew.reorderable.ReorderableItem
import org.burnoutcrew.reorderable.detectReorderAfterLongPress
import org.burnoutcrew.reorderable.rememberReorderableLazyListState
import org.burnoutcrew.reorderable.reorderable

/**
 * Party management screen showing all 6 party slots.
 * Supports tapping for details and dragging to reorder.
 *
 * @param navController Navigation controller for screen transitions
 * @param viewModel The TeamViewModel instance
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeamScreen(
    navController: NavController,
    viewModel: TeamViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    val reorderableState = rememberReorderableLazyListState(
        onMove = { from, to ->
            viewModel.reorderParty(from.index, to.index)
        },
        onDragEnd = { _, _ ->
            viewModel.savePartyOrder()
        }
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Pastamon",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(BackgroundCream)
        ) {
            if (uiState.partyMembers.isEmpty()) {
                EmptyPartyMessage()
            } else {
                LazyColumn(
                    state = reorderableState.listState,
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.reorderable(reorderableState)
                ) {
                    itemsIndexed(
                        items = uiState.partyMembers,
                        key = { _, item -> item.id }
                    ) { index, pastamon ->
                        ReorderableItem(
                            reorderableState = reorderableState,
                            key = pastamon.id
                        ) { isDragging ->
                            PartySlotCard(
                                pastamon = pastamon,
                                slotNumber = index + 1,
                                isDragging = isDragging,
                                onClick = {
                                    navController.navigate(
                                        Screen.PastamonDetail.createRoute(pastamon.id)
                                    )
                                },
                                modifier = Modifier.detectReorderAfterLongPress(reorderableState)
                            )
                        }
                    }

                    // Empty slots
                    val emptySlots = 6 - uiState.partyMembers.size
                    if (emptySlots > 0) {
                        items(emptySlots) { index ->
                            EmptySlotCard(slotNumber = uiState.partyMembers.size + index + 1)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Card displaying a Pastamon in a party slot with summary stats.
 */
@Composable
private fun PartySlotCard(
    pastamon: PastamonInstance,
    slotNumber: Int,
    isDragging: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val elevation by animateDpAsState(
        targetValue = if (isDragging) 8.dp else 2.dp,
        label = "cardElevation"
    )
    val backgroundColor by animateColorAsState(
        targetValue = if (isDragging) PrimaryGolden.copy(alpha = 0.1f) else SurfaceTan,
        label = "cardBackground"
    )

    val freshnessLevel = FreshnessLevel.fromPercentage(pastamon.freshness)
    val hpPercentage = pastamon.currentHp.toFloat() / 100f // Placeholder max HP

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Slot Number & Drag Handle
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "#$slotNumber",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Icon(
                    imageVector = Icons.Default.DragHandle,
                    contentDescription = "Drag to reorder",
                    modifier = Modifier.size(20.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Pastamon Icon Placeholder
            Surface(
                modifier = Modifier.size(64.dp),
                shape = CircleShape,
                color = if (pastamon.isShiny) PrimaryGolden.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = "?",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Pastamon Info
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pastamon.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (pastamon.isShiny) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "★",
                            color = PrimaryGolden,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    text = "Lv. ${pastamon.level}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(8.dp))

                // HP Bar
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "HP",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(24.dp)
                    )
                    LinearProgressIndicator(
                        progress = { hpPercentage.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .weight(1f)
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = getHpBarColor(hpPercentage),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${pastamon.currentHp}",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Freshness Indicator
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "Freshness",
                        modifier = Modifier.size(12.dp),
                        tint = getFreshnessColor(freshnessLevel)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = freshnessLevel.name.replace("_", " "),
                        style = MaterialTheme.typography.labelSmall,
                        color = getFreshnessColor(freshnessLevel)
                    )

                    // Status Condition
                    pastamon.statusCondition?.let { status ->
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadge(status = status)
                    }
                }
            }

            // Held Item Indicator
            if (pastamon.heldItem != null) {
                Surface(
                    modifier = Modifier.size(24.dp),
                    shape = CircleShape,
                    color = PrimaryGolden.copy(alpha = 0.2f)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            text = "♦",
                            style = MaterialTheme.typography.labelSmall,
                            color = PrimaryGolden
                        )
                    }
                }
            }
        }
    }
}

/**
 * Card for an empty party slot.
 */
@Composable
private fun EmptySlotCard(slotNumber: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Empty Slot #$slotNumber",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
            }
        }
    }
}

/**
 * Badge showing a status condition.
 */
@Composable
private fun StatusBadge(status: StatusCondition) {
    val (text, color) = when (status) {
        StatusCondition.FROZEN -> "FRZ" to Color(0xFF4FC3F7)
        StatusCondition.BURNED -> "BRN" to Color(0xFFFF5722)
        StatusCondition.ASLEEP -> "SLP" to Color(0xFF9E9E9E)
        StatusCondition.POISONED -> "PSN" to Color(0xFF9C27B0)
        StatusCondition.BADLY_POISONED -> "TOX" to Color(0xFF7B1FA2)
        StatusCondition.PARALYZED -> "PAR" to Color(0xFFFFEB3B)
        StatusCondition.STALE -> "STL" to Color(0xFF795548)
    }

    Surface(
        shape = RoundedCornerShape(4.dp),
        color = color.copy(alpha = 0.2f)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Message shown when the party is empty.
 */
@Composable
private fun EmptyPartyMessage() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "No Pastamon in Party",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Catch some Pastamon to build your team!",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }
    }
}

/**
 * Returns the appropriate color for the HP bar based on percentage.
 */
private fun getHpBarColor(percentage: Float): Color {
    return when {
        percentage > 0.5f -> TertiaryBasil
        percentage > 0.25f -> PrimaryGolden
        else -> SecondaryTomato
    }
}

/**
 * Returns the appropriate color for the freshness level.
 */
private fun getFreshnessColor(level: FreshnessLevel): Color {
    return when (level) {
        FreshnessLevel.AL_DENTE -> TertiaryBasil
        FreshnessLevel.FRESH -> Color(0xFF8BC34A)
        FreshnessLevel.SLIGHTLY_STALE -> PrimaryGolden
        FreshnessLevel.STALE -> Color(0xFFFF9800)
        FreshnessLevel.EXPIRED -> SecondaryTomato
    }
}
