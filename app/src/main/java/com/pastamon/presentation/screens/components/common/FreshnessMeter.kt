package com.pastamon.presentation.screens.components.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pastamon.domain.model.pastamon.FreshnessLevel
import com.pastamon.presentation.theme.Dimens
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.TertiaryBasil

/**
 * Canonical color mapping for a Pastamon's freshness level.
 * Ranges from green (peak freshness) through yellow/orange to red (expired).
 *
 * @param level The freshness level to map
 * @return The color representing this freshness level
 */
fun freshnessColor(level: FreshnessLevel): Color = when (level) {
    FreshnessLevel.AL_DENTE -> TertiaryBasil
    FreshnessLevel.FRESH -> Color(0xFF8BC34A)
    FreshnessLevel.SLIGHTLY_STALE -> PrimaryGolden
    FreshnessLevel.STALE -> Color(0xFFFF9800)
    FreshnessLevel.EXPIRED -> SecondaryTomato
}

/**
 * A small freshness indicator: an icon + level label with a colored progress bar.
 *
 * @param level The freshness level, used for the label and color
 * @param freshness The freshness percentage (0-100) used to fill the bar
 * @param modifier Modifier for the meter
 * @param compact When true, renders a tighter single-row layout without the percentage label
 */
@Composable
fun FreshnessMeter(
    level: FreshnessLevel,
    freshness: Float,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val color = freshnessColor(level)
    val iconSize = if (compact) 12.dp else 16.dp

    if (compact) {
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Freshness",
                modifier = Modifier.size(iconSize),
                tint = color
            )
            Spacer(modifier = Modifier.width(Dimens.SpaceS / 2))
            LinearProgressIndicator(
                progress = { (freshness / 100f).coerceIn(0f, 1f) },
                modifier = Modifier
                    .weight(1f)
                    .height(Dimens.ProgressBarHeight)
                    .clip(RoundedCornerShape(Dimens.ProgressBarCorner)),
                color = color,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        }
        return
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Freshness",
                    modifier = Modifier.size(iconSize),
                    tint = color
                )
                Spacer(modifier = Modifier.width(Dimens.SpaceS / 2))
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

        Spacer(modifier = Modifier.height(Dimens.SpaceS / 2))

        LinearProgressIndicator(
            progress = { (freshness / 100f).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.ProgressBarHeight)
                .clip(RoundedCornerShape(Dimens.ProgressBarCorner)),
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}
