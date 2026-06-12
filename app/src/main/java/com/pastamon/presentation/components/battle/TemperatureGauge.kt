package com.pastamon.presentation.components.battle

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pastamon.domain.model.battle.Temperature

/**
 * Vertical temperature gauge displaying the current battlefield temperature.
 * Shows color-coded zones from frozen to boiling.
 *
 * @param currentTemperature Current temperature value (0-150)
 * @param modifier Modifier for the composable
 * @param showLabel Whether to show the temperature label
 */
@Composable
fun VerticalTemperatureGauge(
    currentTemperature: Int,
    modifier: Modifier = Modifier,
    showLabel: Boolean = true
) {
    val normalizedTemp = currentTemperature.coerceIn(Temperature.MIN_TEMP, Temperature.MAX_TEMP)
    val percentage = normalizedTemp.toFloat() / Temperature.MAX_TEMP

    val animatedPercentage by animateFloatAsState(
        targetValue = percentage,
        animationSpec = tween(durationMillis = 500),
        label = "temp_animation"
    )

    val currentColor by animateColorAsState(
        targetValue = getTemperatureColor(normalizedTemp),
        animationSpec = tween(durationMillis = 300),
        label = "temp_color_animation"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (showLabel) {
            Text(
                text = "${normalizedTemp}°",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = currentColor
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        // Thermometer body
        Box(
            modifier = Modifier
                .width(24.dp)
                .height(100.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(TemperatureGaugeBackground)
                .border(
                    width = 2.dp,
                    color = TemperatureGaugeBorder,
                    shape = RoundedCornerShape(12.dp)
                )
        ) {
            // Gradient background showing all zones
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(3.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                TemperatureBoiling,
                                TemperatureHot,
                                TemperatureWarm,
                                TemperatureRoom,
                                TemperatureCold,
                                TemperatureFrozen
                            )
                        )
                    )
            )

            // Temperature indicator line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 2.dp)
                    .offset(y = (-3).dp - (94.dp * animatedPercentage))
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color.White)
                    .border(1.dp, Color.Black.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
            )
        }

        // Bulb at bottom
        Box(
            modifier = Modifier
                .size(32.dp)
                .offset(y = (-6).dp)
                .clip(CircleShape)
                .background(currentColor)
                .border(2.dp, TemperatureGaugeBorder, CircleShape)
        )
    }
}

/**
 * Horizontal temperature gauge for wider displays.
 *
 * @param currentTemperature Current temperature value (0-150)
 * @param modifier Modifier for the composable
 * @param height Height of the gauge bar
 */
@Composable
fun HorizontalTemperatureGauge(
    currentTemperature: Int,
    modifier: Modifier = Modifier,
    height: Dp = 20.dp
) {
    val normalizedTemp = currentTemperature.coerceIn(Temperature.MIN_TEMP, Temperature.MAX_TEMP)
    val percentage = normalizedTemp.toFloat() / Temperature.MAX_TEMP

    val animatedPercentage by animateFloatAsState(
        targetValue = percentage,
        animationSpec = tween(durationMillis = 500),
        label = "temp_h_animation"
    )

    val currentColor by animateColorAsState(
        targetValue = getTemperatureColor(normalizedTemp),
        animationSpec = tween(durationMillis = 300),
        label = "temp_h_color_animation"
    )

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Temp",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${normalizedTemp}°",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = currentColor
            )
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(height / 2))
                .background(TemperatureGaugeBackground)
                .border(
                    width = 1.dp,
                    color = TemperatureGaugeBorder,
                    shape = RoundedCornerShape(height / 2)
                )
        ) {
            // Gradient background
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(2.dp)
                    .clip(RoundedCornerShape(height / 2 - 2.dp))
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                TemperatureFrozen,
                                TemperatureCold,
                                TemperatureRoom,
                                TemperatureWarm,
                                TemperatureHot,
                                TemperatureBoiling
                            )
                        )
                    )
            )

            // Indicator
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
            ) {
                val indicatorX = size.width * animatedPercentage
                val indicatorWidth = 6.dp.toPx()

                // Draw indicator
                drawRoundRect(
                    color = Color.White,
                    topLeft = Offset(
                        x = (indicatorX - indicatorWidth / 2).coerceIn(4f, size.width - indicatorWidth - 4f),
                        y = 2.dp.toPx()
                    ),
                    size = Size(indicatorWidth, size.height - 4.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx())
                )

                // Draw indicator border
                drawRoundRect(
                    color = Color.Black.copy(alpha = 0.5f),
                    topLeft = Offset(
                        x = (indicatorX - indicatorWidth / 2).coerceIn(4f, size.width - indicatorWidth - 4f),
                        y = 2.dp.toPx()
                    ),
                    size = Size(indicatorWidth, size.height - 4.dp.toPx()),
                    cornerRadius = CornerRadius(3.dp.toPx()),
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
                )
            }
        }

        // Zone labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Frozen",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                color = TemperatureFrozen
            )
            Text(
                text = "Room",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                color = TemperatureRoom
            )
            Text(
                text = "Boiling",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 8.sp,
                color = TemperatureBoiling
            )
        }
    }
}

/**
 * Compact temperature display for tight spaces.
 */
@Composable
fun CompactTemperatureDisplay(
    currentTemperature: Int,
    modifier: Modifier = Modifier
) {
    val normalizedTemp = currentTemperature.coerceIn(Temperature.MIN_TEMP, Temperature.MAX_TEMP)
    val currentColor by animateColorAsState(
        targetValue = getTemperatureColor(normalizedTemp),
        animationSpec = tween(durationMillis = 300),
        label = "temp_compact_color"
    )

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(currentColor)
                .border(1.dp, Color.Black.copy(alpha = 0.3f), CircleShape)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "${normalizedTemp}°",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = currentColor
        )
    }
}

/**
 * Get the color for a temperature value.
 */
private fun getTemperatureColor(temperature: Int): Color {
    return when {
        temperature <= Temperature.FROZEN_MAX -> TemperatureFrozen
        temperature <= Temperature.COLD_MAX -> TemperatureCold
        temperature <= Temperature.ROOM_TEMP_MAX -> TemperatureRoom
        temperature <= Temperature.WARM_MAX -> TemperatureWarm
        temperature <= Temperature.HOT_MAX -> TemperatureHot
        else -> TemperatureBoiling
    }
}

/**
 * Get the temperature zone name.
 */
fun getTemperatureZoneName(temperature: Int): String {
    return when {
        temperature <= Temperature.FROZEN_MAX -> "Frozen"
        temperature <= Temperature.COLD_MAX -> "Cold"
        temperature <= Temperature.ROOM_TEMP_MAX -> "Room Temp"
        temperature <= Temperature.WARM_MAX -> "Warm"
        temperature <= Temperature.HOT_MAX -> "Hot"
        else -> "Boiling"
    }
}

// Temperature Colors
private val TemperatureFrozen = Color(0xFF1565C0)      // Deep blue
private val TemperatureCold = Color(0xFF4FC3F7)        // Light blue
private val TemperatureRoom = Color(0xFF4CAF50)        // Green
private val TemperatureWarm = Color(0xFFFFEB3B)        // Yellow
private val TemperatureHot = Color(0xFFFF9800)         // Orange
private val TemperatureBoiling = Color(0xFFF44336)     // Red

private val TemperatureGaugeBackground = Color(0xFF2D2D2D)
private val TemperatureGaugeBorder = Color(0xFF1A1A1A)

@Preview(showBackground = true)
@Composable
private fun VerticalTemperatureGaugePreview() {
    Row(
        modifier = Modifier.padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        VerticalTemperatureGauge(currentTemperature = 10)
        VerticalTemperatureGauge(currentTemperature = 50)
        VerticalTemperatureGauge(currentTemperature = 90)
        VerticalTemperatureGauge(currentTemperature = 120)
    }
}

@Preview(showBackground = true)
@Composable
private fun HorizontalTemperatureGaugePreview() {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .width(250.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HorizontalTemperatureGauge(currentTemperature = 10)
        HorizontalTemperatureGauge(currentTemperature = 50)
        HorizontalTemperatureGauge(currentTemperature = 100)
    }
}

@Preview(showBackground = true)
@Composable
private fun CompactTemperatureDisplayPreview() {
    Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        CompactTemperatureDisplay(currentTemperature = 5)
        CompactTemperatureDisplay(currentTemperature = 50)
        CompactTemperatureDisplay(currentTemperature = 110)
    }
}
