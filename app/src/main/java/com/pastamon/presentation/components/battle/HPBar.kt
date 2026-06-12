package com.pastamon.presentation.components.battle

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Animated HP bar that shows current HP with color-coded status.
 *
 * @param currentHp Current HP value
 * @param maxHp Maximum HP value
 * @param modifier Modifier for the composable
 * @param height Height of the HP bar
 * @param showNumbers Whether to show HP numbers
 * @param showLabel Whether to show "HP" label
 * @param animationDuration Duration of HP change animation in milliseconds
 */
@Composable
fun HPBar(
    currentHp: Int,
    maxHp: Int,
    modifier: Modifier = Modifier,
    height: Dp = 12.dp,
    showNumbers: Boolean = true,
    showLabel: Boolean = true,
    animationDuration: Int = 500
) {
    val hpPercentage = if (maxHp > 0) currentHp.toFloat() / maxHp else 0f

    val animatedPercentage by animateFloatAsState(
        targetValue = hpPercentage.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = animationDuration),
        label = "hp_animation"
    )

    val barColor by animateColorAsState(
        targetValue = getHpColor(animatedPercentage),
        animationSpec = tween(durationMillis = animationDuration / 2),
        label = "hp_color_animation"
    )

    Column(modifier = modifier) {
        if (showNumbers) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showLabel) {
                    Text(
                        text = "HP",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "$currentHp / $maxHp",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height)
                .clip(RoundedCornerShape(height / 2))
                .background(HpBarBackgroundColor)
                .border(
                    width = 1.dp,
                    color = HpBarBorderColor,
                    shape = RoundedCornerShape(height / 2)
                )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedPercentage)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(height / 2))
                    .background(barColor)
            )
        }
    }
}

/**
 * Compact HP bar without numbers, for use in team lists etc.
 */
@Composable
fun CompactHPBar(
    hpPercentage: Float,
    modifier: Modifier = Modifier,
    height: Dp = 6.dp
) {
    val animatedPercentage by animateFloatAsState(
        targetValue = hpPercentage.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300),
        label = "compact_hp_animation"
    )

    val barColor by animateColorAsState(
        targetValue = getHpColor(animatedPercentage),
        animationSpec = tween(durationMillis = 150),
        label = "compact_hp_color_animation"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(HpBarBackgroundColor)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedPercentage)
                .fillMaxHeight()
                .clip(RoundedCornerShape(height / 2))
                .background(barColor)
        )
    }
}

/**
 * Get the color for the HP bar based on the percentage.
 * - Green: > 50%
 * - Yellow: 25-50%
 * - Red: < 25%
 */
private fun getHpColor(percentage: Float): Color {
    return when {
        percentage > 0.5f -> HpGreenColor
        percentage > 0.25f -> HpYellowColor
        else -> HpRedColor
    }
}

// HP Bar Colors
private val HpGreenColor = Color(0xFF4CAF50)
private val HpYellowColor = Color(0xFFFFC107)
private val HpRedColor = Color(0xFFF44336)
private val HpBarBackgroundColor = Color(0xFF2D2D2D)
private val HpBarBorderColor = Color(0xFF1A1A1A)

@Preview(showBackground = true)
@Composable
private fun HPBarPreviewFull() {
    HPBar(
        currentHp = 100,
        maxHp = 100,
        modifier = Modifier
            .padding(16.dp)
            .width(200.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun HPBarPreviewMedium() {
    HPBar(
        currentHp = 40,
        maxHp = 100,
        modifier = Modifier
            .padding(16.dp)
            .width(200.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun HPBarPreviewLow() {
    HPBar(
        currentHp = 15,
        maxHp = 100,
        modifier = Modifier
            .padding(16.dp)
            .width(200.dp)
    )
}

@Preview(showBackground = true)
@Composable
private fun CompactHPBarPreview() {
    Column(
        modifier = Modifier
            .padding(16.dp)
            .width(100.dp)
    ) {
        CompactHPBar(hpPercentage = 0.8f)
        Spacer(modifier = Modifier.height(4.dp))
        CompactHPBar(hpPercentage = 0.4f)
        Spacer(modifier = Modifier.height(4.dp))
        CompactHPBar(hpPercentage = 0.15f)
    }
}
