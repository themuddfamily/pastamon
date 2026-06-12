package com.pastamon.presentation.components.battle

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.presentation.screens.battle.MoveUiForSelector
import com.pastamon.presentation.theme.TypeColors

/**
 * Move selection grid for battle.
 * Shows 4 moves in a 2x2 grid with type colors and PP.
 *
 * @param moves List of moves to display (max 4)
 * @param onMoveSelected Callback when a move is selected
 * @param onBackPressed Callback when back button is pressed
 * @param modifier Modifier for the composable
 */
@Composable
fun MoveSelector(
    moves: List<MoveUiForSelector>,
    onMoveSelected: (Int) -> Unit,
    onBackPressed: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Header with back button
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackPressed) {
                    Icon(
                        imageVector = Icons.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = "Select a Move",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Move grid (2x2)
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moves.getOrNull(0)?.let { move ->
                        MoveButton(
                            move = move,
                            onClick = { onMoveSelected(0) },
                            modifier = Modifier.weight(1f)
                        )
                    } ?: EmptyMoveSlot(Modifier.weight(1f))

                    moves.getOrNull(1)?.let { move ->
                        MoveButton(
                            move = move,
                            onClick = { onMoveSelected(1) },
                            modifier = Modifier.weight(1f)
                        )
                    } ?: EmptyMoveSlot(Modifier.weight(1f))
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    moves.getOrNull(2)?.let { move ->
                        MoveButton(
                            move = move,
                            onClick = { onMoveSelected(2) },
                            modifier = Modifier.weight(1f)
                        )
                    } ?: EmptyMoveSlot(Modifier.weight(1f))

                    moves.getOrNull(3)?.let { move ->
                        MoveButton(
                            move = move,
                            onClick = { onMoveSelected(3) },
                            modifier = Modifier.weight(1f)
                        )
                    } ?: EmptyMoveSlot(Modifier.weight(1f))
                }
            }
        }
    }
}

/**
 * Individual move button showing name, type, and PP.
 */
@Composable
private fun MoveButton(
    move: MoveUiForSelector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDisabled = move.isOutOfPp || move.isDisabled
    val typeColor = TypeColors.getColor(move.type)
    val alpha = if (isDisabled) 0.5f else 1f

    Box(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(typeColor.copy(alpha = 0.2f * alpha))
            .border(
                width = 2.dp,
                color = typeColor.copy(alpha = alpha),
                shape = RoundedCornerShape(12.dp)
            )
            .then(
                if (!isDisabled) {
                    Modifier.clickable(onClick = onClick)
                } else {
                    Modifier
                }
            )
            .alpha(alpha)
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier.align(Alignment.TopStart)
        ) {
            Text(
                text = move.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(2.dp))

            // Type badge
            TypeBadge(type = move.type)
        }

        // PP display
        Column(
            modifier = Modifier.align(Alignment.BottomEnd),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = "PP",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = move.ppText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (move.currentPp <= move.maxPp / 4) {
                    Color(0xFFF44336) // Red when low
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
        }

        // Power display (if applicable)
        move.power?.let { power ->
            Text(
                text = "Pwr: $power",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .align(Alignment.BottomStart)
            )
        }
    }
}

/**
 * Type badge showing the move's type.
 */
@Composable
private fun TypeBadge(
    type: PastamonType,
    modifier: Modifier = Modifier
) {
    val backgroundColor = TypeColors.getColor(type)
    val textColor = TypeColors.getOnColor(type)

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(backgroundColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = type.name,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 8.sp,
            fontWeight = FontWeight.Bold,
            color = textColor
        )
    }
}

/**
 * Empty slot for when there are fewer than 4 moves.
 */
@Composable
private fun EmptyMoveSlot(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .height(72.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                shape = RoundedCornerShape(12.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "---",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MoveSelectorPreview() {
    val sampleMoves = listOf(
        MoveUiForSelector(
            id = "tackle",
            name = "Pasta Slam",
            type = PastamonType.WHEAT,
            categoryName = "Physical",
            power = 50,
            accuracy = 100,
            currentPp = 25,
            maxPp = 30,
            description = "A basic tackling attack."
        ),
        MoveUiForSelector(
            id = "ember",
            name = "Fire Sauce",
            type = PastamonType.FIRE,
            categoryName = "Special",
            power = 65,
            accuracy = 95,
            currentPp = 8,
            maxPp = 15,
            description = "A fiery sauce attack."
        ),
        MoveUiForSelector(
            id = "growl",
            name = "Intimidate",
            type = PastamonType.MEAT,
            categoryName = "Status",
            power = null,
            accuracy = 100,
            currentPp = 2,
            maxPp = 20,
            description = "Lowers attack."
        ),
        MoveUiForSelector(
            id = "freeze",
            name = "Brain Freeze",
            type = PastamonType.ICE,
            categoryName = "Special",
            power = 70,
            accuracy = 90,
            currentPp = 0,
            maxPp = 10,
            description = "Freezing ice attack."
        )
    )

    MoveSelector(
        moves = sampleMoves,
        onMoveSelected = {},
        onBackPressed = {},
        modifier = Modifier.width(350.dp)
    )
}
