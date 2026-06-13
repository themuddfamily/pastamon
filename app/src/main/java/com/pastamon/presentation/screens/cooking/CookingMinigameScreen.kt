package com.pastamon.presentation.screens.cooking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.SecondaryTomato
import kotlinx.coroutines.delay

/**
 * Cooking Minigame Screen.
 * Contains two mini-games:
 * 1. Timing bar - tap when indicator is in the green zone
 * 2. Temperature gauge - keep temperature in optimal range
 */
@Composable
fun CookingMinigameScreen(
    viewModel: CookingViewModel,
    onComplete: () -> Unit,
    onCancel: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Color(0xFF1A1A2E)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            // Top: Recipe Info and Cancel
            RecipeInfoHeader(
                recipeName = uiState.selectedRecipe?.name ?: "Cooking",
                onCancel = onCancel
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Meter
            CookingProgressMeter(
                progress = uiState.cookingProgress,
                timingTaps = uiState.timingTapCount,
                maxTimingTaps = uiState.maxTimingTaps,
                tempReadings = uiState.temperatureReadings,
                maxTempReadings = uiState.maxTemperatureReadings
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Middle: Pot/Pan Visualization
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                CookingPotVisualization(
                    isTimingPhase = uiState.isTimingPhase,
                    temperature = uiState.currentTemperature,
                    targetTemperature = uiState.targetTemperature,
                    optimalRange = uiState.optimalTempRange
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom: Mini-games
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
            ) {
                if (uiState.isTimingPhase) {
                    // Timing Game
                    TimingMinigame(
                        position = uiState.timingBarPosition,
                        greenZoneStart = uiState.greenZoneStart,
                        greenZoneEnd = uiState.greenZoneEnd,
                        tapsRemaining = uiState.maxTimingTaps - uiState.timingTapCount,
                        lastScore = uiState.lastTimingScore,
                        onTap = { viewModel.onTimingTap() }
                    )
                } else {
                    // Temperature Game
                    TemperatureMinigame(
                        currentTemp = uiState.currentTemperature,
                        targetTemp = uiState.targetTemperature,
                        optimalRange = uiState.optimalTempRange,
                        readingsRemaining = uiState.maxTemperatureReadings - uiState.temperatureReadings,
                        lastScore = uiState.lastTemperatureScore,
                        onTempUp = { viewModel.onTemperatureUp() },
                        onTempDown = { viewModel.onTemperatureDown() }
                    )
                }
            }
        }
    }
}

@Composable
private fun RecipeInfoHeader(
    recipeName: String,
    onCancel: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = null,
                tint = PrimaryGolden,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Cooking",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = recipeName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }

        IconButton(
            onClick = onCancel,
            modifier = Modifier
                .clip(CircleShape)
                .background(Color.Red.copy(alpha = 0.2f))
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Cancel",
                tint = Color.Red
            )
        }
    }
}

@Composable
private fun CookingProgressMeter(
    progress: Float,
    timingTaps: Int,
    maxTimingTaps: Int,
    tempReadings: Int,
    maxTempReadings: Int
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(300),
        label = "progress"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2A2A4A)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Cooking Progress",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryGolden
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Progress bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF1A1A2E))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(animatedProgress)
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(PrimaryGolden, SecondaryTomato)
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Phase indicators
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                PhaseIndicator(
                    label = "Timing",
                    current = timingTaps,
                    max = maxTimingTaps,
                    isActive = timingTaps < maxTimingTaps
                )
                PhaseIndicator(
                    label = "Temperature",
                    current = tempReadings,
                    max = maxTempReadings,
                    isActive = timingTaps >= maxTimingTaps && tempReadings < maxTempReadings
                )
            }
        }
    }
}

@Composable
private fun PhaseIndicator(
    label: String,
    current: Int,
    max: Int,
    isActive: Boolean
) {
    val color = if (isActive) PrimaryGolden else Color.White.copy(alpha = 0.5f)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color
        )
        Text(
            text = "$current/$max",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = color
        )
    }
}

@Composable
private fun CookingPotVisualization(
    isTimingPhase: Boolean,
    temperature: Float,
    targetTemperature: Float,
    optimalRange: ClosedFloatingPointRange<Float>
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pot")

    // Steam animation
    val steamOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -20f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "steam"
    )

    val steamOpacity by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "steamOpacity"
    )

    // Bubble animation
    val bubbleScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bubble"
    )

    // Determine pot color based on temperature
    val isInOptimalRange = temperature in optimalRange
    val isTooHot = temperature > optimalRange.endInclusive
    val potColor by animateColorAsState(
        targetValue = when {
            isTooHot -> Color(0xFFFF4444)
            isInOptimalRange -> Color(0xFF4CAF50)
            else -> Color(0xFF2196F3)
        },
        animationSpec = tween(300),
        label = "potColor"
    )

    Box(
        modifier = Modifier.size(200.dp),
        contentAlignment = Alignment.Center
    ) {
        // Steam particles
        if (!isTimingPhase && temperature > 100) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .offset(
                            x = (-20 + index * 20).dp,
                            y = steamOffset.dp + (index * 10).dp
                        )
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(
                            Color.White.copy(alpha = steamOpacity * (1f - index * 0.2f))
                        )
                )
            }
        }

        // Pot body
        Canvas(
            modifier = Modifier.size(160.dp)
        ) {
            val centerX = size.width / 2
            val centerY = size.height / 2
            val radius = size.minDimension / 2 - 10

            // Pot glow
            drawCircle(
                color = potColor.copy(alpha = 0.3f),
                radius = radius + 20,
                center = Offset(centerX, centerY)
            )

            // Pot body (darker)
            drawCircle(
                color = Color(0xFF333333),
                radius = radius,
                center = Offset(centerX, centerY)
            )

            // Pot rim
            drawCircle(
                color = Color(0xFF555555),
                radius = radius,
                center = Offset(centerX, centerY),
                style = Stroke(width = 12f)
            )

            // Inner "liquid"
            drawCircle(
                color = potColor.copy(alpha = 0.6f),
                radius = radius - 20,
                center = Offset(centerX, centerY)
            )

            // Bubbles
            if (!isTimingPhase && temperature > 80) {
                val bubbleCount = ((temperature - 80) / 20).toInt().coerceAtMost(5)
                repeat(bubbleCount) { i ->
                    val bubbleX = centerX + (-40 + i * 20)
                    val bubbleY = centerY + (-20 + (i % 3) * 15)
                    drawCircle(
                        color = Color.White.copy(alpha = 0.4f),
                        radius = 8f * bubbleScale,
                        center = Offset(bubbleX, bubbleY)
                    )
                }
            }
        }

        // Center icon
        Icon(
            imageVector = Icons.Default.LocalDining,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(48.dp)
        )
    }
}

@Composable
private fun TimingMinigame(
    position: Float,
    greenZoneStart: Float,
    greenZoneEnd: Float,
    tapsRemaining: Int,
    lastScore: Int,
    onTap: () -> Unit
) {
    var showScorePopup by remember { mutableStateOf(false) }
    var displayedScore by remember { mutableIntStateOf(0) }

    // Show score popup when lastScore changes
    LaunchedEffect(lastScore, tapsRemaining) {
        if (lastScore > 0) {
            displayedScore = lastScore
            showScorePopup = true
            delay(800)
            showScorePopup = false
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2A2A4A)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = null,
                    tint = PrimaryGolden
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Timing - Tap in the Green Zone!",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$tapsRemaining taps remaining",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Timing Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1A1A2E))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onTap
                    ),
                contentAlignment = Alignment.CenterStart
            ) {
                // Green Zone
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp)
                        .padding(start = (greenZoneStart * 300).dp)
                ) {
                    Box(
                        modifier = Modifier
                            .width(((greenZoneEnd - greenZoneStart) * 300).dp)
                            .height(60.dp)
                            .background(Color(0xFF4CAF50).copy(alpha = 0.4f))
                    )
                }

                // Perfect Zone (center of green)
                val perfectCenter = (greenZoneStart + greenZoneEnd) / 2
                Box(
                    modifier = Modifier
                        .padding(start = ((perfectCenter - 0.02f) * 300).dp)
                        .width(12.dp)
                        .height(60.dp)
                        .background(Color(0xFFFFD700).copy(alpha = 0.6f))
                )

                // Moving Indicator
                val indicatorPosition = position * (300.dp.value - 8)
                Box(
                    modifier = Modifier
                        .padding(start = indicatorPosition.dp)
                        .width(8.dp)
                        .height(60.dp)
                        .background(Color.White)
                        .shadow(4.dp)
                )

                // Score Popup
                Box(modifier = Modifier.align(Alignment.Center)) {
                    androidx.compose.animation.AnimatedVisibility(
                        visible = showScorePopup,
                        enter = scaleIn() + fadeIn(),
                        exit = scaleOut() + fadeOut()
                    ) {
                        val scoreColor = when {
                            displayedScore >= 90 -> Color(0xFFFFD700)
                            displayedScore >= 70 -> Color(0xFF4CAF50)
                            displayedScore >= 50 -> Color(0xFFFFA000)
                            else -> Color(0xFFF44336)
                        }
                        Text(
                            text = when {
                                displayedScore >= 90 -> "PERFECT!"
                                displayedScore >= 70 -> "Great!"
                                displayedScore >= 50 -> "Good"
                                else -> "Miss"
                            },
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = scoreColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tap instruction
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PrimaryGolden.copy(alpha = 0.2f))
                    .border(2.dp, PrimaryGolden, RoundedCornerShape(12.dp))
                    .clickable(onClick = onTap),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.TouchApp,
                        contentDescription = null,
                        tint = PrimaryGolden,
                        modifier = Modifier.size(32.dp)
                    )
                    Text(
                        text = "TAP TO STIR!",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGolden
                    )
                }
            }
        }
    }
}

@Composable
private fun TemperatureMinigame(
    currentTemp: Float,
    targetTemp: Float,
    optimalRange: ClosedFloatingPointRange<Float>,
    readingsRemaining: Int,
    lastScore: Int,
    onTempUp: () -> Unit,
    onTempDown: () -> Unit
) {
    val isInRange = currentTemp in optimalRange
    val tempColor by animateColorAsState(
        targetValue = when {
            currentTemp > optimalRange.endInclusive + 20 -> Color(0xFFFF4444)
            currentTemp > optimalRange.endInclusive -> Color(0xFFFFA000)
            currentTemp < optimalRange.start - 20 -> Color(0xFF2196F3)
            currentTemp < optimalRange.start -> Color(0xFF42A5F5)
            else -> Color(0xFF4CAF50)
        },
        animationSpec = tween(200),
        label = "tempColor"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF2A2A4A)
        ),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = SecondaryTomato
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Temperature Control",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$readingsRemaining readings remaining",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Temperature Down Button
                TemperatureButton(
                    isUp = false,
                    onClick = onTempDown
                )

                // Temperature Gauge
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    // Gauge background
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val gaugeWidth = size.width
                        val gaugeHeight = size.height

                        // Background
                        drawRoundRect(
                            color = Color(0xFF1A1A2E),
                            size = Size(gaugeWidth, gaugeHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
                        )

                        // Optimal range indicator
                        val rangeStart = optimalRange.start
                        val rangeEnd = optimalRange.endInclusive
                        val normalizedStart = ((rangeStart - 0f) / 200f).coerceIn(0f, 1f)
                        val normalizedEnd = ((rangeEnd - 0f) / 200f).coerceIn(0f, 1f)

                        val startY = gaugeHeight * (1 - normalizedEnd)
                        val endY = gaugeHeight * (1 - normalizedStart)

                        drawRect(
                            color = Color(0xFF4CAF50).copy(alpha = 0.3f),
                            topLeft = Offset(0f, startY),
                            size = Size(gaugeWidth, endY - startY)
                        )

                        // Current temperature indicator
                        val normalizedTemp = ((currentTemp - 0f) / 200f).coerceIn(0f, 1f)
                        val tempY = gaugeHeight * (1 - normalizedTemp)

                        // Temperature fill
                        drawRect(
                            color = tempColor,
                            topLeft = Offset(10f, tempY),
                            size = Size(gaugeWidth - 20f, gaugeHeight - tempY - 10f)
                        )
                    }

                    // Temperature text
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${currentTemp.toInt()}",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = tempColor
                        )
                        Text(
                            text = "degrees",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }

                // Temperature Up Button
                TemperatureButton(
                    isUp = true,
                    onClick = onTempUp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Status text
            Text(
                text = when {
                    currentTemp > optimalRange.endInclusive + 10 -> "TOO HOT! Lower the heat!"
                    currentTemp > optimalRange.endInclusive -> "Getting hot..."
                    currentTemp < optimalRange.start - 10 -> "TOO COLD! Raise the heat!"
                    currentTemp < optimalRange.start -> "Getting cold..."
                    else -> "Perfect temperature!"
                },
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = tempColor,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Target: ${optimalRange.start.toInt()} - ${optimalRange.endInclusive.toInt()} degrees",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun TemperatureButton(
    isUp: Boolean,
    onClick: () -> Unit
) {
    val buttonColor = if (isUp) SecondaryTomato else Color(0xFF2196F3)

    Button(
        onClick = onClick,
        modifier = Modifier.size(70.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = buttonColor
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Icon(
            imageVector = if (isUp) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown,
            contentDescription = if (isUp) "Increase temperature" else "Decrease temperature",
            modifier = Modifier.size(48.dp),
            tint = Color.White
        )
    }
}
