package com.pastamon.presentation.screens.pastadex.components.pastamon

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.presentation.theme.Dimens

/**
 * A horizontal bar showing a stat value with colored fill.
 *
 * @param statName The name of the stat (e.g., "HP", "ATK")
 * @param value The stat value (0-255 scale)
 * @param maxValue Maximum possible value for scaling (default 255)
 * @param modifier Modifier for the stat bar
 * @param barHeight Height of the progress bar
 * @param animationDuration Duration of the fill animation in milliseconds
 * @param showPercentage Whether to show percentage instead of raw value
 * @param iv Optional Individual Value to render as a trailing column
 * @param ev Optional Effort Value to render as a trailing column
 */
@Composable
fun StatBar(
    statName: String,
    value: Int,
    modifier: Modifier = Modifier,
    maxValue: Int = 255,
    barHeight: Dp = 12.dp,
    animationDuration: Int = 800,
    showPercentage: Boolean = false,
    iv: Int? = null,
    ev: Int? = null
) {
    var targetProgress by remember { mutableFloatStateOf(0f) }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = animationDuration),
        label = "stat_progress"
    )

    LaunchedEffect(value) {
        targetProgress = (value.toFloat() / maxValue).coerceIn(0f, 1f)
    }

    val barColor = statBarColor((value.toFloat() / maxValue).coerceIn(0f, 1f))
    val backgroundColor = MaterialTheme.colorScheme.surfaceVariant
    val barCorner = Dimens.ProgressBarCorner

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Stat name
        Text(
            text = statName,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.width(48.dp),
            color = MaterialTheme.colorScheme.onSurface
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Progress bar
        Box(
            modifier = Modifier
                .weight(1f)
                .height(barHeight)
                .clip(RoundedCornerShape(barCorner))
                .background(backgroundColor)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(fraction = animatedProgress)
                    .clip(RoundedCornerShape(barCorner))
                    .background(barColor)
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Value display
        Text(
            text = if (showPercentage) {
                "${(animatedProgress * 100).toInt()}%"
            } else {
                value.toString()
            },
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.End,
            color = MaterialTheme.colorScheme.onSurface
        )

        // Optional trailing IV column
        if (iv != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = iv.toString(),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.width(28.dp),
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Optional trailing EV column
        if (ev != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = ev.toString(),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                modifier = Modifier.width(28.dp),
                textAlign = TextAlign.End,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/**
 * A complete stats display showing all six base stats with bars.
 *
 * @param stats The PastamonStats to display
 * @param modifier Modifier for the stats display
 * @param showTotal Whether to show the Base Stat Total
 * @param compact Whether to use compact layout
 */
@Composable
fun StatsDisplay(
    stats: PastamonStats,
    modifier: Modifier = Modifier,
    showTotal: Boolean = true,
    compact: Boolean = false
) {
    val verticalSpacing = if (compact) 4.dp else 8.dp
    val barHeight = if (compact) 8.dp else 12.dp

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing)
    ) {
        StatBar(
            statName = "HP",
            value = stats.hp,
            barHeight = barHeight
        )
        StatBar(
            statName = "ATK",
            value = stats.attack,
            barHeight = barHeight
        )
        StatBar(
            statName = "DEF",
            value = stats.defense,
            barHeight = barHeight
        )
        StatBar(
            statName = "SP.ATK",
            value = stats.specialAttack,
            barHeight = barHeight
        )
        StatBar(
            statName = "SP.DEF",
            value = stats.specialDefense,
            barHeight = barHeight
        )
        StatBar(
            statName = "SPD",
            value = stats.speed,
            barHeight = barHeight
        )

        if (showTotal) {
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stats.total.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

/**
 * Mini stats preview for cards - shows just the highest stats.
 *
 * @param stats The PastamonStats to display
 * @param modifier Modifier for the preview
 */
@Composable
fun MiniStatsPreview(
    stats: PastamonStats,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        MiniStatIndicator("HP", stats.hp)
        MiniStatIndicator("ATK", stats.attack)
        MiniStatIndicator("SPD", stats.speed)
    }
}

/**
 * A compact stat indicator for previews.
 */
@Composable
private fun MiniStatIndicator(
    label: String,
    value: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 8.sp
        )
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 10.sp
        )
    }
}

/**
 * Returns the threshold color for a stat bar given its fill fraction.
 * Low fractions are red, medium are yellow, high are green/cyan.
 *
 * @param fraction The fill fraction in the range 0f..1f
 * @return Color for the stat bar
 */
fun statBarColor(fraction: Float): Color {
    val pct = fraction.coerceIn(0f, 1f)

    return when {
        pct < 0.25f -> Color(0xFFE53935) // Red - Low
        pct < 0.40f -> Color(0xFFFF9800) // Orange - Below Average
        pct < 0.55f -> Color(0xFFFFEB3B) // Yellow - Average
        pct < 0.70f -> Color(0xFF8BC34A) // Light Green - Good
        pct < 0.85f -> Color(0xFF4CAF50) // Green - Very Good
        else -> Color(0xFF00BCD4) // Cyan - Excellent
    }
}

/**
 * Returns a color based on the stat value.
 * Low values are red, medium values are yellow, high values are green.
 *
 * @param value The stat value
 * @param maxValue The maximum possible value
 * @return Color for the stat bar
 */
private fun getStatColor(value: Int, maxValue: Int): Color =
    statBarColor(value.toFloat() / maxValue)

/**
 * Stat color legend for reference.
 */
object StatColorLegend {
    val LowColor = Color(0xFFE53935)
    val BelowAverageColor = Color(0xFFFF9800)
    val AverageColor = Color(0xFFFFEB3B)
    val GoodColor = Color(0xFF8BC34A)
    val VeryGoodColor = Color(0xFF4CAF50)
    val ExcellentColor = Color(0xFF00BCD4)

    val legendItems = listOf(
        "0-63" to LowColor,
        "64-102" to BelowAverageColor,
        "103-140" to AverageColor,
        "141-178" to GoodColor,
        "179-217" to VeryGoodColor,
        "218-255" to ExcellentColor
    )
}
