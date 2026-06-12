package com.pastamon.presentation.screens.fusion

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pastamon.domain.model.fusion.FusionResult
import com.pastamon.domain.model.pastamon.PastamonInstance
import kotlinx.coroutines.delay

/**
 * Screen displayed when a fusion is complete, showing the new Pastamon.
 * Features a dramatic reveal animation and allows the player to name their new Pastamon.
 *
 * @param fusionResult The result of the fusion
 * @param newPastamon The newly created Pastamon instance
 * @param onNamePastamon Callback when player confirms the name
 * @param onDismiss Callback when player dismisses the screen
 * @param viewModel The FusionViewModel for accessing species data
 */
@Composable
fun FusionResultScreen(
    fusionResult: FusionResult,
    newPastamon: PastamonInstance,
    onNamePastamon: (String?) -> Unit,
    onDismiss: () -> Unit,
    viewModel: FusionViewModel
) {
    var showReveal by remember { mutableStateOf(false) }
    var showDetails by remember { mutableStateOf(false) }
    var showNameInput by remember { mutableStateOf(false) }
    var nickname by remember { mutableStateOf("") }

    // Animation values
    val revealScale = remember { Animatable(0f) }
    val revealAlpha = remember { Animatable(0f) }

    // Infinite rotation for special fusion glow
    val infiniteTransition = rememberInfiniteTransition(label = "glow")
    val glowRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // Pulse animation for special fusion
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    // Start reveal animation sequence
    LaunchedEffect(Unit) {
        delay(500)
        showReveal = true
        revealScale.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
        revealAlpha.animateTo(1f, tween(600))
        delay(500)
        showDetails = true
        delay(1000)
        showNameInput = true
    }

    val species = viewModel.getSpeciesData(newPastamon.speciesId)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = if (fusionResult.isSpecialFusion) {
                        listOf(
                            Color(0xFF1A237E),
                            Color(0xFF311B92),
                            Color(0xFF4A148C)
                        )
                    } else {
                        listOf(
                            Color(0xFF263238),
                            Color(0xFF37474F),
                            Color(0xFF455A64)
                        )
                    }
                )
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Header
            AnimatedVisibility(
                visible = showReveal,
                enter = fadeIn(tween(500))
            ) {
                Text(
                    text = if (fusionResult.isSpecialFusion) "SPECIAL FUSION!" else "Fusion Complete!",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (fusionResult.isSpecialFusion) Color(0xFFFFD700) else Color.White
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Pastamon Reveal
            AnimatedVisibility(
                visible = showReveal,
                enter = scaleIn(tween(800)) + fadeIn(tween(600))
            ) {
                Box(
                    contentAlignment = Alignment.Center
                ) {
                    // Glow effect for special fusion
                    if (fusionResult.isSpecialFusion) {
                        Box(
                            modifier = Modifier
                                .size(200.dp)
                                .rotate(glowRotation)
                                .scale(pulseScale)
                                .background(
                                    Brush.sweepGradient(
                                        colors = listOf(
                                            Color(0xFFFFD700).copy(alpha = 0.3f),
                                            Color(0xFFFF6F00).copy(alpha = 0.3f),
                                            Color(0xFFFFD700).copy(alpha = 0.3f),
                                            Color(0xFFFF6F00).copy(alpha = 0.3f)
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                    }

                    // Pastamon display card
                    Card(
                        modifier = Modifier
                            .size(180.dp)
                            .scale(revealScale.value)
                            .alpha(revealAlpha.value),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (fusionResult.isSpecialFusion)
                                Color(0xFF311B92)
                            else
                                MaterialTheme.colorScheme.primaryContainer
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Shiny indicator
                            if (newPastamon.isShiny) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = "Shiny",
                                        tint = Color(0xFFFFD700),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "SHINY!",
                                        color = Color(0xFFFFD700),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            // Pastamon name
                            Text(
                                text = fusionResult.fusionFormName
                                    ?: species?.name
                                    ?: "New Pastamon",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            // Level
                            Text(
                                text = "Lv. ${newPastamon.level}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color.White.copy(alpha = 0.8f)
                            )

                            // Types
                            species?.let {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = it.types.joinToString(" / ") { t -> t.name },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Inherited Traits Summary
            AnimatedVisibility(
                visible = showDetails,
                enter = fadeIn(tween(500))
            ) {
                InheritedTraitsSummary(
                    fusionResult = fusionResult,
                    newPastamon = newPastamon
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Name Input Section
            AnimatedVisibility(
                visible = showNameInput,
                enter = fadeIn(tween(500))
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White.copy(alpha = 0.1f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Give your new Pastamon a nickname?",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color.White
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = nickname,
                            onValueChange = { nickname = it.take(20) },
                            label = { Text("Nickname (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            TextButton(
                                onClick = {
                                    onNamePastamon(null)
                                }
                            ) {
                                Text(
                                    text = "Skip",
                                    color = Color.White.copy(alpha = 0.7f)
                                )
                            }

                            Button(
                                onClick = {
                                    onNamePastamon(nickname.ifBlank { null })
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (fusionResult.isSpecialFusion)
                                        Color(0xFFFFD700)
                                    else
                                        MaterialTheme.colorScheme.primary
                                )
                            ) {
                                Text(
                                    text = "Confirm",
                                    color = if (fusionResult.isSpecialFusion) Color.Black else Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Summary card showing inherited traits from the fusion.
 */
@Composable
private fun InheritedTraitsSummary(
    fusionResult: FusionResult,
    newPastamon: PastamonInstance
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Inherited Traits",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Ability
            TraitRow(
                label = "Ability",
                value = fusionResult.inheritedAbility,
                highlight = fusionResult.isSpecialFusion
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Moves
            Text(
                text = "Moves",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.9f)
            )
            fusionResult.inheritedMoves.forEachIndexed { index, move ->
                Text(
                    text = "${index + 1}. $move",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.7f),
                    modifier = Modifier.padding(start = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Stats
            Text(
                text = "Base Stats",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(4.dp))

            StatBar("HP", fusionResult.baseStats.hp, 150)
            StatBar("Attack", fusionResult.baseStats.attack, 150)
            StatBar("Defense", fusionResult.baseStats.defense, 150)
            StatBar("Speed", fusionResult.baseStats.speed, 150)
            StatBar("Sp. Atk", fusionResult.baseStats.specialAttack, 150)
            StatBar("Sp. Def", fusionResult.baseStats.specialDefense, 150)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Total: ${fusionResult.baseStats.total}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            // Nature
            Spacer(modifier = Modifier.height(8.dp))
            TraitRow(
                label = "Nature",
                value = newPastamon.nature.name,
                highlight = false
            )
        }
    }
}

/**
 * Row displaying a single trait.
 */
@Composable
private fun TraitRow(
    label: String,
    value: String,
    highlight: Boolean
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            color = if (highlight) Color(0xFFFFD700) else Color.White
        )
    }
}

/**
 * Visual stat bar.
 */
@Composable
private fun StatBar(
    statName: String,
    value: Int,
    maxValue: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = statName,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.width(60.dp)
        )

        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.width(30.dp)
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.White.copy(alpha = 0.2f))
        ) {
            val color = when {
                value >= 100 -> Color(0xFF4CAF50)
                value >= 70 -> Color(0xFFFFEB3B)
                value >= 50 -> Color(0xFFFF9800)
                else -> Color(0xFFF44336)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = (value.toFloat() / maxValue).coerceIn(0f, 1f))
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(color)
            )
        }
    }
}
