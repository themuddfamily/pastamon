package com.pastamon.presentation.screens.pastadex.components.pastamon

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.QuestionMark
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.presentation.theme.TypeColors
import java.util.Locale

/**
 * A card displaying a Pastamon with sprite, name, types, and optional stats.
 *
 * @param name The Pastamon's name
 * @param types List of the Pastamon's types
 * @param spriteResId Resource ID for the sprite, null for placeholder
 * @param level Optional level to display (for owned instances)
 * @param stats Optional stats to display in mini preview
 * @param isCaught Whether this Pastamon is caught
 * @param isShiny Whether this is a shiny variant
 * @param modifier Modifier for the card
 * @param onClick Callback when the card is clicked
 */
@Composable
fun PastamonCard(
    name: String,
    types: List<PastamonType>,
    modifier: Modifier = Modifier,
    spriteResId: Int? = null,
    level: Int? = null,
    stats: PastamonStats? = null,
    isCaught: Boolean = false,
    isShiny: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val primaryType = types.firstOrNull()
    val backgroundColor = primaryType?.let { TypeColors.getLightColor(it) }
        ?: MaterialTheme.colorScheme.surface
    val accentColor = primaryType?.let { TypeColors.getColor(it) }
        ?: MaterialTheme.colorScheme.primary

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clickable { onClick() }
                } else Modifier
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp,
            pressedElevation = 8.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sprite area
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.3f),
                                accentColor.copy(alpha = 0.1f)
                            )
                        )
                    )
                    .border(
                        width = 2.dp,
                        color = accentColor.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                // Shiny indicator
                if (isShiny) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp)
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFFD700))
                    )
                }

                // TODO: Replace with actual sprite Image
                Text(
                    text = name.take(2).uppercase(),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Info area
            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Name and level row
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )

                    level?.let {
                        Spacer(modifier = Modifier.width(8.dp))
                        LevelBadge(level = it)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Type badges
                TypeBadgeRow(
                    types = types,
                    size = TypeBadgeSize.Small,
                    spacing = 4.dp
                )

                // Mini stats preview
                stats?.let {
                    Spacer(modifier = Modifier.height(8.dp))
                    MiniStatsPreview(stats = it)
                }
            }

            // Caught indicator
            if (isCaught) {
                Spacer(modifier = Modifier.width(8.dp))
                CaughtIndicator(size = CaughtIndicatorSize.Medium)
            }
        }
    }
}

/**
 * A compact card for grid displays in the Pastadex.
 *
 * @param speciesId The Pastadex number
 * @param name The display name (or "???" if not seen)
 * @param types List of types (empty if not seen)
 * @param isSeen Whether the Pastamon has been seen
 * @param isCaught Whether the Pastamon has been caught
 * @param modifier Modifier for the card
 * @param onClick Callback when the card is clicked
 */
@Composable
fun PastadexGridCard(
    speciesId: Int,
    name: String,
    types: List<PastamonType>,
    isSeen: Boolean,
    isCaught: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val alpha = if (isSeen) 1f else 0.5f
    val primaryType = types.firstOrNull()
    val backgroundColor = if (isSeen && primaryType != null) {
        TypeColors.getLightColor(primaryType)
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        modifier = modifier
            .size(100.dp)
            .alpha(alpha)
            .then(
                if (onClick != null && isSeen) {
                    Modifier.clickable { onClick() }
                } else Modifier
            ),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = backgroundColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSeen) 2.dp else 0.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Number
            Text(
                text = "#${String.format(Locale.US, "%03d", speciesId)}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 10.sp
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Sprite area
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSeen) {
                            MaterialTheme.colorScheme.surface
                        } else {
                            MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSeen) {
                    // TODO: Replace with actual sprite
                    Text(
                        text = name.take(2).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryType?.let { TypeColors.getColor(it) }
                            ?: MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.QuestionMark,
                        contentDescription = "Not seen",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Name
            Text(
                text = if (isSeen) name else "???",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )

            // Caught indicator
            if (isCaught) {
                Spacer(modifier = Modifier.height(2.dp))
                CaughtIndicator(size = CaughtIndicatorSize.Small)
            }
        }
    }
}

/**
 * A badge showing the Pastamon's level.
 *
 * @param level The level to display
 */
@Composable
fun LevelBadge(
    level: Int,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(4.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
            .padding(horizontal = 6.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Lv.$level",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            fontSize = 10.sp
        )
    }
}

/**
 * A list item card for Pastadex entries.
 *
 * @param speciesId The Pastadex number
 * @param name The display name (or "???" if not seen)
 * @param types List of types (empty if not seen)
 * @param isSeen Whether the Pastamon has been seen
 * @param isCaught Whether the Pastamon has been caught
 * @param modifier Modifier for the card
 * @param onClick Callback when the card is clicked
 */
@Composable
fun PastadexListItem(
    speciesId: Int,
    name: String,
    types: List<PastamonType>,
    isSeen: Boolean,
    isCaught: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null
) {
    val alpha = if (isSeen) 1f else 0.5f
    val primaryType = types.firstOrNull()

    Card(
        modifier = modifier
            .fillMaxWidth()
            .alpha(alpha)
            .then(
                if (onClick != null && isSeen) {
                    Modifier.clickable { onClick() }
                } else Modifier
            ),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (isSeen) 1.dp else 0.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Number
            Text(
                text = "#${String.format(Locale.US, "%03d", speciesId)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.width(48.dp)
            )

            // Mini sprite
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(
                        if (isSeen && primaryType != null) {
                            TypeColors.getLightColor(primaryType)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (isSeen) {
                    Text(
                        text = name.take(1).uppercase(),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = primaryType?.let { TypeColors.getColor(it) }
                            ?: MaterialTheme.colorScheme.onSurface
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.QuestionMark,
                        contentDescription = "Not seen",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Name
            Text(
                text = if (isSeen) name else "???",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )

            // Type badges
            if (isSeen && types.isNotEmpty()) {
                TypeBadgeRow(
                    types = types,
                    size = TypeBadgeSize.Small,
                    spacing = 2.dp
                )
            }

            // Caught indicator
            if (isCaught) {
                Spacer(modifier = Modifier.width(8.dp))
                CaughtIndicator(size = CaughtIndicatorSize.Small)
            }
        }
    }
}
