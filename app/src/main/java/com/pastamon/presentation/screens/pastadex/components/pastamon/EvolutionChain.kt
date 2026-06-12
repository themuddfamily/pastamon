package com.pastamon.presentation.screens.pastadex.components.pastamon

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pastamon.presentation.screens.pastadex.EvolutionStage

/**
 * Displays an evolution chain horizontally with arrows between stages.
 *
 * @param evolutionStages List of evolution stages to display
 * @param modifier Modifier for the chain
 * @param onStageClick Callback when a stage is clicked
 */
@Composable
fun EvolutionChain(
    evolutionStages: List<EvolutionStage>,
    modifier: Modifier = Modifier,
    onStageClick: ((Int) -> Unit)? = null
) {
    if (evolutionStages.isEmpty()) {
        Text(
            text = "This Pastamon does not evolve.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(16.dp)
        )
        return
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        evolutionStages.forEachIndexed { index, stage ->
            EvolutionStageCard(
                stage = stage,
                onClick = if (stage.isSeen && onStageClick != null) {
                    { onStageClick(stage.speciesId) }
                } else null
            )

            // Show arrow between stages
            if (index < evolutionStages.size - 1) {
                EvolutionArrow(
                    requirement = evolutionStages[index + 1].evolutionRequirement
                )
            }
        }
    }
}

/**
 * A card displaying a single evolution stage.
 *
 * @param stage The evolution stage data
 * @param onClick Callback when clicked, null if not clickable
 */
@Composable
fun EvolutionStageCard(
    stage: EvolutionStage,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val alpha = if (stage.isSeen) 1f else 0.5f
    val borderColor = when {
        stage.isCurrentStage -> MaterialTheme.colorScheme.primary
        stage.isCaught -> MaterialTheme.colorScheme.tertiary
        stage.isSeen -> MaterialTheme.colorScheme.outline
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val borderWidth = if (stage.isCurrentStage) 3.dp else 1.dp

    Card(
        modifier = modifier
            .width(80.dp)
            .alpha(alpha)
            .then(
                if (onClick != null) {
                    Modifier.clickable { onClick() }
                } else Modifier
            )
            .border(borderWidth, borderColor, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (stage.isCurrentStage) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (stage.isCurrentStage) 4.dp else 1.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Sprite placeholder
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        if (stage.isSeen) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (stage.isSeen) {
                    // TODO: Replace with actual sprite
                    Text(
                        text = "#${stage.speciesId}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.QuestionMark,
                        contentDescription = "Unknown",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Name
            Text(
                text = if (stage.isSeen) stage.name else "???",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (stage.isCurrentStage) FontWeight.Bold else FontWeight.Normal,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            // Caught indicator
            if (stage.isCaught) {
                Spacer(modifier = Modifier.height(2.dp))
                CaughtIndicator(size = CaughtIndicatorSize.Small)
            }
        }
    }
}

/**
 * An arrow between evolution stages showing the requirement.
 *
 * @param requirement The evolution requirement text (e.g., "Level 16", "Fire Stone")
 */
@Composable
fun EvolutionArrow(
    requirement: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Filled.ArrowForward,
            contentDescription = "Evolves to",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )

        requirement?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 8.sp,
                textAlign = TextAlign.Center,
                maxLines = 2,
                modifier = Modifier.width(56.dp)
            )
        }
    }
}

/**
 * A compact indicator showing the Pastamon has been caught.
 *
 * @param size Size variant
 */
@Composable
fun CaughtIndicator(
    modifier: Modifier = Modifier,
    size: CaughtIndicatorSize = CaughtIndicatorSize.Medium
) {
    val iconSize = when (size) {
        CaughtIndicatorSize.Small -> 12.dp
        CaughtIndicatorSize.Medium -> 16.dp
        CaughtIndicatorSize.Large -> 24.dp
    }

    Surface(
        modifier = modifier.size(iconSize),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.tertiary
    ) {
        Box(contentAlignment = Alignment.Center) {
            // Pastball icon placeholder - a simple checkmark or ball shape
            Box(
                modifier = Modifier
                    .size(iconSize * 0.6f)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onTertiary)
            )
        }
    }
}

/**
 * Size variants for the caught indicator.
 */
enum class CaughtIndicatorSize {
    Small,
    Medium,
    Large
}

/**
 * A vertical evolution chain layout for narrow screens.
 *
 * @param evolutionStages List of evolution stages to display
 * @param modifier Modifier for the chain
 * @param onStageClick Callback when a stage is clicked
 */
@Composable
fun EvolutionChainVertical(
    evolutionStages: List<EvolutionStage>,
    modifier: Modifier = Modifier,
    onStageClick: ((Int) -> Unit)? = null
) {
    if (evolutionStages.isEmpty()) {
        Text(
            text = "This Pastamon does not evolve.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = modifier.padding(16.dp)
        )
        return
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        evolutionStages.forEachIndexed { index, stage ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth()
            ) {
                EvolutionStageCard(
                    stage = stage,
                    onClick = if (stage.isSeen && onStageClick != null) {
                        { onStageClick(stage.speciesId) }
                    } else null
                )

                // Show requirement for this stage
                if (index > 0 && evolutionStages[index].evolutionRequirement != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stage.evolutionRequirement ?: "",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Downward arrow between stages
            if (index < evolutionStages.size - 1) {
                Icon(
                    imageVector = Icons.Default.ArrowForward,
                    contentDescription = "Evolves to",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(vertical = 4.dp)
                )
            }
        }
    }
}
