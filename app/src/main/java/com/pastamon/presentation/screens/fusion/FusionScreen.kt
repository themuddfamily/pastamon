package com.pastamon.presentation.screens.fusion

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.pastamon.domain.model.fusion.CatalystType
import com.pastamon.domain.model.fusion.FusionPair
import com.pastamon.domain.model.fusion.FusionStatus
import com.pastamon.domain.model.pastamon.PastamonInstance

/**
 * Main Fusion Screen composable.
 * Allows players to select two Pastamon for fusion, choose a catalyst,
 * view compatibility, and manage active fusions.
 *
 * @param navController Navigation controller for screen transitions
 * @param viewModel The FusionViewModel instance
 */
@Composable
fun FusionScreen(
    navController: NavController,
    viewModel: FusionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    // Check if we should show the result screen
    if (uiState.lastFusionResult != null && uiState.newPastamon != null) {
        FusionResultScreen(
            fusionResult = uiState.lastFusionResult!!,
            newPastamon = uiState.newPastamon!!,
            onNamePastamon = { name -> viewModel.addNewPastamonToParty(name) },
            onDismiss = { viewModel.clearFusionResult() },
            viewModel = viewModel
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header
            item {
                Text(
                    text = "Fusion Chamber",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Combine two Pastamon to create something new!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Fusion Slots Section
            item {
                FusionSlotsSection(
                    selectedPastamon1 = uiState.selectedPastamon1,
                    selectedPastamon2 = uiState.selectedPastamon2,
                    onClearSlot1 = { viewModel.clearSlot1() },
                    onClearSlot2 = { viewModel.clearSlot2() },
                    viewModel = viewModel
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Compatibility Display
            item {
                CompatibilitySection(uiState = uiState)
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Catalyst Selection
            item {
                CatalystSelectionSection(
                    selectedCatalyst = uiState.selectedCatalyst,
                    availableCatalysts = uiState.availableCatalysts,
                    requiredCatalyst = uiState.compatibility?.requiredCatalyst,
                    onSelectCatalyst = { viewModel.selectCatalyst(it) }
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Start Fusion Button
            item {
                StartFusionButton(
                    enabled = uiState.selectedPastamon1 != null &&
                             uiState.selectedPastamon2 != null &&
                             uiState.selectedCatalyst != null &&
                             uiState.compatibility?.successChance?.let { it > 0f } == true &&
                             !uiState.fusionInProgress,
                    isLoading = uiState.fusionInProgress,
                    onClick = { viewModel.startFusion() }
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Available Pastamon Section
            item {
                Text(
                    text = "Available Pastamon",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            item {
                AvailablePastamonSection(
                    availablePastamon = uiState.availablePastamon,
                    selectedPastamon1 = uiState.selectedPastamon1,
                    selectedPastamon2 = uiState.selectedPastamon2,
                    onSelectPastamon1 = { viewModel.selectPastamon1(it) },
                    onSelectPastamon2 = { viewModel.selectPastamon2(it) },
                    viewModel = viewModel
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Active Fusions Section
            if (uiState.activeFusions.isNotEmpty()) {
                item {
                    Text(
                        text = "Active Fusions",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                items(uiState.activeFusions) { fusion ->
                    ActiveFusionCard(
                        fusionPair = fusion,
                        viewModel = viewModel,
                        onClaim = { viewModel.claimFusion(it) }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }

        // Error Dialog
        if (uiState.errorMessage != null) {
            AlertDialog(
                onDismissRequest = { viewModel.clearError() },
                title = { Text("Error") },
                text = { Text(uiState.errorMessage!!) },
                confirmButton = {
                    TextButton(onClick = { viewModel.clearError() }) {
                        Text("OK")
                    }
                }
            )
        }

        // Loading Overlay
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}

/**
 * Section displaying the two fusion slots.
 */
@Composable
private fun FusionSlotsSection(
    selectedPastamon1: PastamonInstance?,
    selectedPastamon2: PastamonInstance?,
    onClearSlot1: () -> Unit,
    onClearSlot2: () -> Unit,
    viewModel: FusionViewModel
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Slot 1
        FusionSlot(
            pastamon = selectedPastamon1,
            slotNumber = 1,
            onClear = onClearSlot1,
            viewModel = viewModel
        )

        // Plus sign / Fusion indicator
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Fuse",
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // Slot 2
        FusionSlot(
            pastamon = selectedPastamon2,
            slotNumber = 2,
            onClear = onClearSlot2,
            viewModel = viewModel
        )
    }
}

/**
 * Individual fusion slot card.
 */
@Composable
private fun FusionSlot(
    pastamon: PastamonInstance?,
    slotNumber: Int,
    onClear: () -> Unit,
    viewModel: FusionViewModel
) {
    Card(
        modifier = Modifier.size(120.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (pastamon != null)
                MaterialTheme.colorScheme.secondaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        border = BorderStroke(
            width = 2.dp,
            color = if (pastamon != null)
                MaterialTheme.colorScheme.secondary
            else
                MaterialTheme.colorScheme.outline
        )
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (pastamon != null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(8.dp)
                ) {
                    val species = viewModel.getSpeciesData(pastamon.speciesId)
                    Text(
                        text = pastamon.nickname ?: species?.name ?: "Unknown",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "Lv. ${pastamon.level}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    species?.let {
                        Text(
                            text = it.types.joinToString("/") { t -> t.name },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // Clear button
                IconButton(
                    onClick = onClear,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear slot",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(16.dp)
                    )
                }
            } else {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Slot $slotNumber",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Tap to select",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Section displaying fusion compatibility information.
 */
@Composable
private fun CompatibilitySection(uiState: FusionUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Compatibility",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.compatibility != null) {
                val compatibility = uiState.compatibility!!

                // Success chance
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Success Chance:")
                    Text(
                        text = "${compatibility.successPercentage}%",
                        fontWeight = FontWeight.Bold,
                        color = when {
                            compatibility.isHighChance -> Color(0xFF4CAF50)
                            compatibility.isLowChance -> Color(0xFFF44336)
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Fusion time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Fusion Time:")
                    Text(text = compatibility.timeDisplayString)
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Required catalyst
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Required Catalyst:")
                    Text(text = compatibility.requiredCatalyst)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Compatibility reason
                if (uiState.compatibilityReason.isNotEmpty()) {
                    Text(
                        text = uiState.compatibilityReason,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Possible results count
                if (compatibility.possibleResults.isNotEmpty() && compatibility.possibleResults[0] != 0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${compatibility.possibleResults.size} possible result(s)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            } else {
                Text(
                    text = "Select two Pastamon to check compatibility",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

/**
 * Section for catalyst selection.
 */
@Composable
private fun CatalystSelectionSection(
    selectedCatalyst: String?,
    availableCatalysts: Map<String, Int>,
    requiredCatalyst: String?,
    onSelectCatalyst: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Catalyst",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = selectedCatalyst?.let { "$it (${availableCatalysts[it] ?: 0})" }
                            ?: "Select Catalyst"
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    CatalystType.allCatalysts.forEach { catalyst ->
                        val count = availableCatalysts[catalyst] ?: 0
                        val isRequired = catalyst == requiredCatalyst
                        DropdownMenuItem(
                            text = {
                                Row {
                                    Text("$catalyst ($count)")
                                    if (isRequired) {
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Required",
                                            color = MaterialTheme.colorScheme.primary,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                }
                            },
                            onClick = {
                                onSelectCatalyst(catalyst)
                                expanded = false
                            },
                            enabled = count > 0
                        )
                    }
                }
            }

            if (requiredCatalyst != null && selectedCatalyst != requiredCatalyst) {
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Warning",
                        tint = Color(0xFFFFA000),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "This fusion requires $requiredCatalyst",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFFFA000)
                    )
                }
            }
        }
    }
}

/**
 * Start fusion button.
 */
@Composable
private fun StartFusionButton(
    enabled: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary
        )
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = MaterialTheme.colorScheme.onPrimary
            )
        } else {
            Text(
                text = "Start Fusion",
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

/**
 * Section displaying available Pastamon for selection.
 */
@Composable
private fun AvailablePastamonSection(
    availablePastamon: List<PastamonInstance>,
    selectedPastamon1: PastamonInstance?,
    selectedPastamon2: PastamonInstance?,
    onSelectPastamon1: (PastamonInstance) -> Unit,
    onSelectPastamon2: (PastamonInstance) -> Unit,
    viewModel: FusionViewModel
) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(availablePastamon) { pastamon ->
            val isSelected = pastamon.id == selectedPastamon1?.id || pastamon.id == selectedPastamon2?.id
            PastamonSelectCard(
                pastamon = pastamon,
                isSelected = isSelected,
                onClick = {
                    when {
                        selectedPastamon1 == null -> onSelectPastamon1(pastamon)
                        selectedPastamon2 == null && pastamon.id != selectedPastamon1.id -> onSelectPastamon2(pastamon)
                        pastamon.id == selectedPastamon1.id -> { /* Already selected in slot 1 */ }
                        pastamon.id == selectedPastamon2?.id -> { /* Already selected in slot 2 */ }
                        else -> onSelectPastamon1(pastamon) // Replace slot 1
                    }
                },
                viewModel = viewModel
            )
        }
    }
}

/**
 * Card for selecting a Pastamon.
 */
@Composable
private fun PastamonSelectCard(
    pastamon: PastamonInstance,
    isSelected: Boolean,
    onClick: () -> Unit,
    viewModel: FusionViewModel
) {
    val species = viewModel.getSpeciesData(pastamon.speciesId)

    Card(
        modifier = Modifier
            .size(width = 100.dp, height = 120.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        ),
        border = if (isSelected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = pastamon.nickname ?: species?.name ?: "Unknown",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Lv. ${pastamon.level}",
                style = MaterialTheme.typography.labelSmall
            )
            species?.let {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = it.types.first().name,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (pastamon.isShiny) {
                Text(
                    text = "Shiny",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFFFD700)
                )
            }
        }
    }
}

/**
 * Card displaying an active fusion.
 */
@Composable
private fun ActiveFusionCard(
    fusionPair: FusionPair,
    viewModel: FusionViewModel,
    onClaim: (FusionPair) -> Unit
) {
    val isReady = fusionPair.status == FusionStatus.READY || fusionPair.isReady()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isReady)
                MaterialTheme.colorScheme.tertiaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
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
                        text = "${viewModel.getPastamonDisplayName(fusionPair.pastamon1Id)} + ${viewModel.getPastamonDisplayName(fusionPair.pastamon2Id)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Catalyst: ${fusionPair.catalyst}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isReady) {
                    Button(
                        onClick = { onClaim(fusionPair) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.tertiary
                        )
                    ) {
                        Text("Claim!")
                    }
                }
            }

            if (!isReady) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { fusionPair.progressPercent() },
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = viewModel.getFusionTimeRemaining(fusionPair),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
