package com.pastamon.presentation.components.battle

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.pastamon.domain.model.battle.SauceType
import com.pastamon.presentation.screens.battle.SauceUi

/**
 * Indicator showing the active sauce coating on a Pastamon.
 * Shows the sauce type icon/color and turns remaining.
 * Long press shows a tooltip with sauce effects.
 *
 * @param sauce The active sauce coating (null if none)
 * @param modifier Modifier for the composable
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SauceIndicator(
    sauce: SauceUi?,
    modifier: Modifier = Modifier
) {
    var showTooltip by remember { mutableStateOf(false) }

    if (sauce == null) return

    val sauceColor = getSauceColor(sauce.type)
    val pulseFactor by animateFloatAsState(
        targetValue = if (sauce.turnsRemaining <= 2) 1.1f else 1f,
        animationSpec = tween(durationMillis = 500),
        label = "sauce_pulse"
    )

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(sauceColor.copy(alpha = 0.2f))
                .border(
                    width = 2.dp,
                    color = sauceColor,
                    shape = RoundedCornerShape(16.dp)
                )
                .combinedClickable(
                    onClick = { showTooltip = !showTooltip },
                    onLongClick = { showTooltip = true }
                )
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .scale(pulseFactor),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sauce icon (colored circle)
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(sauceColor)
                    .border(1.dp, Color.White.copy(alpha = 0.5f), CircleShape)
            ) {
                // Sauce initial
                Text(
                    text = sauce.type.name.first().toString(),
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Turns remaining
            Text(
                text = "${sauce.turnsRemaining}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (sauce.turnsRemaining <= 2) {
                    Color(0xFFF44336) // Red when almost expired
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }

        // Tooltip popup
        if (showTooltip) {
            SauceTooltip(
                sauce = sauce,
                onDismiss = { showTooltip = false }
            )
        }
    }
}

/**
 * Compact sauce indicator for tight spaces.
 */
@Composable
fun CompactSauceIndicator(
    sauce: SauceUi?,
    modifier: Modifier = Modifier
) {
    if (sauce == null) return

    val sauceColor = getSauceColor(sauce.type)

    Box(
        modifier = modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(sauceColor)
            .border(2.dp, Color.White.copy(alpha = 0.5f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "${sauce.turnsRemaining}",
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

/**
 * Tooltip popup showing sauce effect details.
 */
@Composable
private fun SauceTooltip(
    sauce: SauceUi,
    onDismiss: () -> Unit
) {
    val sauceColor = getSauceColor(sauce.type)

    Popup(
        alignment = Alignment.TopCenter,
        onDismissRequest = onDismiss,
        properties = PopupProperties(focusable = true)
    ) {
        Surface(
            modifier = Modifier.padding(8.dp),
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                horizontalAlignment = Alignment.Start
            ) {
                // Header
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(sauceColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = formatSauceName(sauce.type),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = sauceColor
                        )
                        Text(
                            text = "${sauce.turnsRemaining} turns remaining",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Spacer(modifier = Modifier.padding(vertical = 8.dp))

                // Effects
                Text(
                    text = "Effects:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Text(
                    text = sauce.effectDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Stat modifiers
                getSauceModifiers(sauce.type).forEach { modifier ->
                    Text(
                        text = modifier,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (modifier.contains("+") || modifier.contains("boost")) {
                            Color(0xFF4CAF50) // Green for positive
                        } else if (modifier.contains("-") || modifier.contains("reduced")) {
                            Color(0xFFF44336) // Red for negative
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

/**
 * Get the color for a sauce type.
 */
fun getSauceColor(type: SauceType): Color {
    return when (type) {
        SauceType.MARINARA -> Color(0xFFE53935)   // Red (tomato)
        SauceType.ALFREDO -> Color(0xFFFFF9C4)    // Cream
        SauceType.PESTO -> Color(0xFF4CAF50)      // Green
        SauceType.VODKA -> Color(0xFFFF7043)      // Orange-pink
        SauceType.BOLOGNESE -> Color(0xFF8D6E63)  // Brown
        SauceType.PRIMAVERA -> Color(0xFF8BC34A)  // Light green
        SauceType.NERO -> Color(0xFF424242)       // Dark gray (squid ink)
        SauceType.LIMONE -> Color(0xFFFFEB3B)     // Yellow
    }
}

/**
 * Format sauce name for display.
 */
private fun formatSauceName(type: SauceType): String {
    return type.name.lowercase().replaceFirstChar { it.uppercase() } + " Sauce"
}

/**
 * Get the stat modifier descriptions for a sauce type.
 */
private fun getSauceModifiers(type: SauceType): List<String> {
    return when (type) {
        SauceType.MARINARA -> listOf(
            "+ 20% Fire move damage",
            "No defensive changes"
        )
        SauceType.ALFREDO -> listOf(
            "+ 20% Defense",
            "- 10% Speed (creamy and heavy)"
        )
        SauceType.PESTO -> listOf(
            "+ 30% Speed",
            "No offensive changes"
        )
        SauceType.VODKA -> listOf(
            "+ 30% Special Attack",
            "- 10% Accuracy (slightly tipsy)"
        )
        SauceType.BOLOGNESE -> listOf(
            "+ 30% Attack",
            "- 5% Speed (heavy)"
        )
        SauceType.PRIMAVERA -> listOf(
            "Heals 1/16 HP per turn",
            "+ 10% Defense",
            "+ 10% Speed"
        )
        SauceType.NERO -> listOf(
            "+ 20% Dark move damage",
            "+ 10% Defense",
            "- 5% Accuracy (dark)"
        )
        SauceType.LIMONE -> listOf(
            "+ 20% Accuracy",
            "+ 10% Speed",
            "Sharp and precise"
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SauceIndicatorPreview() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SauceIndicator(
            sauce = SauceUi(
                type = SauceType.MARINARA,
                turnsRemaining = 4,
                effectDescription = "Boosts Fire-type moves by 20%"
            )
        )
        SauceIndicator(
            sauce = SauceUi(
                type = SauceType.PESTO,
                turnsRemaining = 2,
                effectDescription = "Boosts Speed by 30%"
            )
        )
        SauceIndicator(
            sauce = SauceUi(
                type = SauceType.ALFREDO,
                turnsRemaining = 1,
                effectDescription = "Boosts Defense by 20%"
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CompactSauceIndicatorPreview() {
    Row(
        modifier = Modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CompactSauceIndicator(
            sauce = SauceUi(
                type = SauceType.MARINARA,
                turnsRemaining = 4,
                effectDescription = ""
            )
        )
        CompactSauceIndicator(
            sauce = SauceUi(
                type = SauceType.BOLOGNESE,
                turnsRemaining = 2,
                effectDescription = ""
            )
        )
        CompactSauceIndicator(
            sauce = SauceUi(
                type = SauceType.NERO,
                turnsRemaining = 5,
                effectDescription = ""
            )
        )
    }
}
