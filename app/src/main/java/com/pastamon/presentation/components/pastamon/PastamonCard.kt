package com.pastamon.presentation.components.pastamon

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.domain.model.pastamon.PastamonCategory
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonSpecies

/**
 * A card displaying a Pastamon with sprite, name, level, and type badges.
 * Used in party screens, PC boxes, and Pastadex.
 */
@Composable
fun PastamonCard(
    pastamon: PastamonInstance,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    isSelected: Boolean = false,
    showStats: Boolean = false,
    showFreshness: Boolean = true,
    cardStyle: PastamonCardStyle = PastamonCardStyle.STANDARD
) {
    val species = remember(pastamon.speciesId) {
        PastamonDataSource.getById(pastamon.speciesId)
    } ?: return

    val primaryType = species.types.firstOrNull()
    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) {
            primaryType?.let { getTypeColor(it).copy(alpha = 0.3f) }
                ?: MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surface
        },
        label = "bg_color"
    )

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.02f else 1f,
        label = "scale"
    )

    when (cardStyle) {
        PastamonCardStyle.STANDARD -> StandardPastamonCard(
            pastamon = pastamon,
            species = species,
            modifier = modifier.scale(scale),
            onClick = onClick,
            isSelected = isSelected,
            backgroundColor = backgroundColor,
            showStats = showStats,
            showFreshness = showFreshness
        )
        PastamonCardStyle.COMPACT -> CompactPastamonCard(
            pastamon = pastamon,
            species = species,
            modifier = modifier.scale(scale),
            onClick = onClick,
            isSelected = isSelected,
            backgroundColor = backgroundColor
        )
        PastamonCardStyle.MINI -> MiniPastamonCard(
            pastamon = pastamon,
            species = species,
            modifier = modifier.scale(scale),
            onClick = onClick,
            isSelected = isSelected
        )
        PastamonCardStyle.DETAILED -> DetailedPastamonCard(
            pastamon = pastamon,
            species = species,
            modifier = modifier.scale(scale),
            onClick = onClick,
            backgroundColor = backgroundColor
        )
    }
}

/**
 * Standard card with sprite, name, level, types, and HP bar.
 */
@Composable
private fun StandardPastamonCard(
    pastamon: PastamonInstance,
    species: PastamonSpecies,
    modifier: Modifier,
    onClick: (() -> Unit)?,
    isSelected: Boolean,
    backgroundColor: Color,
    showStats: Boolean,
    showFreshness: Boolean
) {
    val borderColor = if (isSelected) {
        species.types.firstOrNull()?.let { getTypeColor(it) }
            ?: MaterialTheme.colorScheme.primary
    } else {
        Color.Transparent
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier)
            .border(2.dp, borderColor, RoundedCornerShape(12.dp)),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 8.dp else 2.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Sprite
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                species.types.firstOrNull()?.let { getTypeColor(it).copy(alpha = 0.2f) }
                                    ?: Color.Gray.copy(alpha = 0.2f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                PastamonSprite(
                    species = species,
                    size = 64.dp,
                    isAnimated = false,
                    isShiny = pastamon.isShiny
                )

                // Shiny indicator
                if (pastamon.isShiny) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Shiny",
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.TopEnd),
                        tint = Color(0xFFFFD700)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Info
            Column(modifier = Modifier.weight(1f)) {
                // Name and level
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = pastamon.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "Lv.${pastamon.level}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Type badges
                TypeBadgeRow(
                    types = species.types,
                    size = TypeBadgeSize.SMALL,
                    showIcons = false
                )

                Spacer(modifier = Modifier.height(8.dp))

                // HP Bar
                val effectiveStats = pastamon.calculateEffectiveStats(species.baseStats)
                HPBar(
                    currentHp = pastamon.currentHp,
                    maxHp = effectiveStats.hp,
                    modifier = Modifier.fillMaxWidth()
                )

                // Freshness bar (optional)
                if (showFreshness) {
                    Spacer(modifier = Modifier.height(4.dp))
                    FreshnessBar(
                        freshness = (pastamon.freshness * 100).toInt().coerceIn(0, 100),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Stats (optional)
                if (showStats) {
                    Spacer(modifier = Modifier.height(8.dp))
                    MiniStatsRow(pastamon, species)
                }
            }
        }
    }
}

/**
 * Compact card for grid views.
 */
@Composable
private fun CompactPastamonCard(
    pastamon: PastamonInstance,
    species: PastamonSpecies,
    modifier: Modifier,
    onClick: (() -> Unit)?,
    isSelected: Boolean,
    backgroundColor: Color
) {
    Card(
        modifier = modifier
            .width(100.dp)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.Center) {
                PastamonSprite(
                    species = species,
                    size = 56.dp,
                    isAnimated = false,
                    isShiny = pastamon.isShiny
                )
                if (pastamon.isShiny) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Shiny",
                        modifier = Modifier
                            .size(12.dp)
                            .align(Alignment.TopEnd),
                        tint = Color(0xFFFFD700)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = pastamon.displayName,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = "Lv.${pastamon.level}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * Mini card for party slot displays.
 */
@Composable
private fun MiniPastamonCard(
    pastamon: PastamonInstance,
    species: PastamonSpecies,
    modifier: Modifier,
    onClick: (() -> Unit)?,
    isSelected: Boolean
) {
    val effectiveStats = pastamon.calculateEffectiveStats(species.baseStats)
    val maxHp = effectiveStats.hp
    val hpPercent = if (maxHp > 0) pastamon.currentHp.toFloat() / maxHp else 0f
    val hpColor = when {
        hpPercent > 0.5f -> Color(0xFF4CAF50)
        hpPercent > 0.25f -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }

    Box(
        modifier = modifier
            .size(52.dp)
            .clip(CircleShape)
            .background(
                if (isSelected) {
                    species.types.firstOrNull()?.let { getTypeColor(it).copy(alpha = 0.3f) }
                        ?: Color.Gray.copy(alpha = 0.3f)
                } else {
                    Color.Gray.copy(alpha = 0.1f)
                }
            )
            .border(
                width = if (isSelected) 3.dp else 2.dp,
                color = if (isSelected) hpColor else hpColor.copy(alpha = 0.5f),
                shape = CircleShape
            )
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        PastamonSprite(
            species = species,
            size = 44.dp,
            isAnimated = false,
            isShiny = pastamon.isShiny
        )

        // Fainted overlay
        if (pastamon.currentHp <= 0) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Black.copy(alpha = 0.5f))
            )
        }
    }
}

/**
 * Detailed card for Pastadex and full info views.
 */
@Composable
private fun DetailedPastamonCard(
    pastamon: PastamonInstance,
    species: PastamonSpecies,
    modifier: Modifier,
    onClick: (() -> Unit)?,
    backgroundColor: Color
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                // Large sprite
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    species.types.firstOrNull()?.let { getTypeColor(it).copy(alpha = 0.3f) }
                                        ?: Color.Gray.copy(alpha = 0.3f),
                                    Color.Transparent
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    PastamonSprite(
                        species = species,
                        size = 100.dp,
                        isAnimated = true,
                        isShiny = pastamon.isShiny
                    )

                    // Category badge
                    if (species.category != PastamonCategory.COMMON) {
                        CategoryBadge(
                            category = species.category,
                            modifier = Modifier.align(Alignment.TopStart)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(16.dp))

                // Info column
                Column(modifier = Modifier.weight(1f)) {
                    // Species name and number
                    Text(
                        text = "#${species.id.toString().padStart(3, '0')}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = pastamon.displayName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (pastamon.nickname != null) {
                        Text(
                            text = "(${species.name})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Types
                    TypeBadgeRow(
                        types = species.types,
                        size = TypeBadgeSize.MEDIUM
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Level and basic info
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        InfoChip(label = "Level", value = pastamon.level.toString())
                        InfoChip(label = "Nature", value = pastamon.nature.name.lowercase().replaceFirstChar { it.uppercase() })
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // HP and Freshness bars
            val effectiveStats = pastamon.calculateEffectiveStats(species.baseStats)
            val maxHp = effectiveStats.hp
            val freshnessInt = (pastamon.freshness * 100).toInt().coerceIn(0, 100)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LabeledBar(
                    label = "HP",
                    current = pastamon.currentHp,
                    max = maxHp,
                    color = getHPColor(pastamon.currentHp, maxHp)
                )
                LabeledBar(
                    label = "Freshness",
                    current = freshnessInt,
                    max = 100,
                    color = getFreshnessColor(freshnessInt)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Stats
            StatsGrid(pastamon, species)

            Spacer(modifier = Modifier.height(12.dp))

            // Ability
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ability: ",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = species.ability,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun HPBar(
    currentHp: Int,
    maxHp: Int,
    modifier: Modifier = Modifier
) {
    val hpPercent = if (maxHp > 0) currentHp.toFloat() / maxHp else 0f
    val hpColor = getHPColor(currentHp, maxHp)

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "HP",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$currentHp/$maxHp",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color.Gray.copy(alpha = 0.3f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(hpPercent)
                    .clip(RoundedCornerShape(4.dp))
                    .background(hpColor)
            )
        }
    }
}

@Composable
private fun FreshnessBar(
    freshness: Int,
    modifier: Modifier = Modifier
) {
    val freshnessPercent = freshness / 100f
    val freshnessColor = getFreshnessColor(freshness)

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Freshness",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${freshness}%",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(Color.Gray.copy(alpha = 0.3f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(freshnessPercent)
                    .clip(RoundedCornerShape(3.dp))
                    .background(freshnessColor)
            )
        }
    }
}

@Composable
private fun LabeledBar(
    label: String,
    current: Int,
    max: Int,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.width(70.dp)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color.Gray.copy(alpha = 0.3f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(current.toFloat() / max)
                    .clip(RoundedCornerShape(6.dp))
                    .background(color)
            )
        }
        Text(
            text = "$current/$max",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.width(60.dp),
            textAlign = androidx.compose.ui.text.style.TextAlign.End
        )
    }
}

@Composable
private fun MiniStatsRow(pastamon: PastamonInstance, species: PastamonSpecies) {
    val stats = pastamon.calculateEffectiveStats(species.baseStats)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        MiniStat("ATK", stats.attack)
        MiniStat("DEF", stats.defense)
        MiniStat("SPD", stats.speed)
    }
}

@Composable
private fun MiniStat(label: String, value: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 9.sp
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun StatsGrid(pastamon: PastamonInstance, species: PastamonSpecies) {
    val stats = pastamon.calculateEffectiveStats(species.baseStats)

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatBar("ATK", stats.attack, Color(0xFFF44336), Modifier.weight(1f))
            StatBar("DEF", stats.defense, Color(0xFF2196F3), Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatBar("SP.ATK", stats.specialAttack, Color(0xFFFF9800), Modifier.weight(1f))
            StatBar("SP.DEF", stats.specialDefense, Color(0xFF4CAF50), Modifier.weight(1f))
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatBar("SPEED", stats.speed, Color(0xFF9C27B0), Modifier.weight(1f))
            Box(modifier = Modifier.weight(1f)) // Empty space for symmetry
        }
    }
}

@Composable
private fun StatBar(
    label: String,
    value: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    val maxStat = 200 // Approximate max stat for scaling

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.sp
            )
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
                .background(color.copy(alpha = 0.3f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((value.toFloat() / maxStat).coerceAtMost(1f))
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
        }
    }
}

@Composable
private fun CategoryBadge(
    category: PastamonCategory,
    modifier: Modifier = Modifier
) {
    val (color, text) = when (category) {
        PastamonCategory.STARTER -> Color(0xFF4CAF50) to "S"
        PastamonCategory.COMMON -> Color.Gray to "C"
        PastamonCategory.RARE -> Color(0xFF2196F3) to "R"
        PastamonCategory.LEGENDARY -> Color(0xFFFFD700) to "L"
        PastamonCategory.MYTHICAL -> Color(0xFFE91E63) to "M"
    }

    Box(
        modifier = modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, Color.White, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun InfoChip(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 10.sp
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold
        )
    }
}

private fun getHPColor(current: Int, max: Int): Color {
    val percent = current.toFloat() / max
    return when {
        percent > 0.5f -> Color(0xFF4CAF50)
        percent > 0.25f -> Color(0xFFFF9800)
        else -> Color(0xFFF44336)
    }
}

private fun getFreshnessColor(freshness: Int): Color {
    return when {
        freshness >= 90 -> Color(0xFF4CAF50)  // Al Dente
        freshness >= 70 -> Color(0xFF8BC34A)  // Fresh
        freshness >= 50 -> Color(0xFFFFEB3B)  // Slightly Stale
        freshness >= 25 -> Color(0xFFFF9800)  // Stale
        else -> Color(0xFFF44336)             // Expired
    }
}

enum class PastamonCardStyle {
    STANDARD,   // Full card with HP bar
    COMPACT,    // Small card for grids
    MINI,       // Circular icon for party slots
    DETAILED    // Full info card for detail views
}
