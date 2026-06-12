package com.pastamon.presentation.components.battle

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pastamon.domain.model.pastamon.PastamonType
import kotlin.math.*
import kotlin.random.Random

/**
 * Type-based move animation that plays when a move is used.
 */
@Composable
fun MoveAnimation(
    moveType: PastamonType,
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    onAnimationEnd: () -> Unit = {}
) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            progress = 0f
            animate(
                initialValue = 0f,
                targetValue = 1f,
                animationSpec = tween(600, easing = EaseOutCubic)
            ) { value, _ ->
                progress = value
            }
            onAnimationEnd()
        }
    }

    if (isPlaying || progress > 0f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            when (moveType) {
                PastamonType.FIRE -> drawFireAttack(progress)
                PastamonType.WATER -> drawWaterAttack(progress)
                PastamonType.ICE -> drawIceAttack(progress)
                PastamonType.ELECTRIC -> drawElectricAttack(progress)
                PastamonType.WHEAT -> drawWheatAttack(progress)
                PastamonType.CHEESE -> drawCheeseAttack(progress)
                PastamonType.MEAT -> drawMeatAttack(progress)
                PastamonType.TOMATO -> drawTomatoAttack(progress)
                PastamonType.HERB -> drawHerbAttack(progress)
                PastamonType.PSYCHIC -> drawPsychicAttack(progress)
                PastamonType.DARK -> drawDarkAttack(progress)
                PastamonType.LIGHT -> drawLightAttack(progress)
                PastamonType.STEEL -> drawSteelAttack(progress)
                else -> drawGenericAttack(progress, getTypeColor(moveType))
            }
        }
    }
}

private fun DrawScope.drawFireAttack(progress: Float) {
    val numFlames = 12
    val alpha = (1f - progress).coerceIn(0f, 1f)

    for (i in 0 until numFlames) {
        val angle = (2 * PI * i / numFlames + progress * PI).toFloat()
        val distance = size.minDimension * 0.3f * progress
        val x = center.x + cos(angle) * distance
        val y = center.y + sin(angle) * distance

        val flameSize = size.minDimension * 0.15f * (1f - progress * 0.5f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFFF00).copy(alpha = alpha),
                    Color(0xFFFF6600).copy(alpha = alpha * 0.8f),
                    Color(0xFFFF0000).copy(alpha = 0f)
                ),
                center = Offset(x, y),
                radius = flameSize
            ),
            radius = flameSize,
            center = Offset(x, y)
        )
    }

    // Central explosion
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFFFFFF).copy(alpha = alpha * 0.8f),
                Color(0xFFFF6600).copy(alpha = alpha * 0.5f),
                Color.Transparent
            ),
            center = center,
            radius = size.minDimension * 0.2f * progress
        ),
        radius = size.minDimension * 0.2f * progress,
        center = center
    )
}

private fun DrawScope.drawWaterAttack(progress: Float) {
    val alpha = (1f - progress * 0.8f).coerceIn(0f, 1f)
    val numDrops = 8

    // Wave effect
    val wavePath = Path()
    wavePath.moveTo(0f, center.y)

    for (x in 0..size.width.toInt() step 20) {
        val waveY = center.y + sin((x / 30f + progress * 10).toDouble()).toFloat() * 30f * (1 - progress)
        wavePath.lineTo(x.toFloat(), waveY)
    }

    wavePath.lineTo(size.width, size.height)
    wavePath.lineTo(0f, size.height)
    wavePath.close()

    drawPath(
        path = wavePath,
        brush = Brush.verticalGradient(
            colors = listOf(
                Color(0xFF2196F3).copy(alpha = alpha * 0.6f),
                Color(0xFF1976D2).copy(alpha = alpha * 0.3f)
            )
        )
    )

    // Water droplets
    for (i in 0 until numDrops) {
        val angle = 2 * PI * i / numDrops
        val distance = size.minDimension * 0.35f * progress
        val x = center.x + (cos(angle) * distance).toFloat()
        val y = center.y + (sin(angle) * distance).toFloat() - progress * 50

        drawCircle(
            color = Color(0xFF64B5F6).copy(alpha = alpha),
            radius = 12f * (1 - progress * 0.5f),
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawIceAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    val numCrystals = 6

    // Ice crystals
    for (i in 0 until numCrystals) {
        val angle = (2 * PI * i / numCrystals).toFloat()
        val distance = size.minDimension * 0.25f * progress
        val cx = center.x + cos(angle) * distance
        val cy = center.y + sin(angle) * distance

        // Draw hexagonal crystal
        val crystalPath = Path()
        val crystalSize = size.minDimension * 0.08f * (1 - progress * 0.3f)

        for (j in 0 until 6) {
            val pointAngle = (PI / 3 * j + angle).toFloat()
            val px = cx + cos(pointAngle) * crystalSize
            val py = cy + sin(pointAngle) * crystalSize

            if (j == 0) crystalPath.moveTo(px, py)
            else crystalPath.lineTo(px, py)
        }
        crystalPath.close()

        drawPath(
            path = crystalPath,
            color = Color(0xFFE3F2FD).copy(alpha = alpha),
            style = Fill
        )
        drawPath(
            path = crystalPath,
            color = Color(0xFF81D4FA).copy(alpha = alpha),
            style = Stroke(width = 2f)
        )
    }

    // Frost particles
    repeat(20) {
        val x = Random.nextFloat() * size.width
        val y = Random.nextFloat() * size.height
        drawCircle(
            color = Color.White.copy(alpha = alpha * 0.5f),
            radius = 3f,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawElectricAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)

    // Lightning bolts
    repeat(4) { i ->
        val startX = center.x + (i - 1.5f) * 40
        val path = Path()
        path.moveTo(startX, 0f)

        var currentY = 0f
        val segmentHeight = size.height / 6

        repeat(6) { j ->
            currentY += segmentHeight
            val offsetX = (Random.nextFloat() - 0.5f) * 60 * (1 - progress)
            path.lineTo(startX + offsetX, currentY)
        }

        drawPath(
            path = path,
            color = Color(0xFFFFEB3B).copy(alpha = alpha),
            style = Stroke(width = 6f, cap = StrokeCap.Round)
        )
        drawPath(
            path = path,
            color = Color.White.copy(alpha = alpha * 0.8f),
            style = Stroke(width = 2f, cap = StrokeCap.Round)
        )
    }

    // Spark particles
    repeat(15) {
        val x = center.x + (Random.nextFloat() - 0.5f) * size.width * 0.8f
        val y = Random.nextFloat() * size.height
        drawCircle(
            color = Color(0xFFFFFF00).copy(alpha = alpha),
            radius = 4f,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawWheatAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    val numStrands = 12

    for (i in 0 until numStrands) {
        val angle = (2 * PI * i / numStrands + progress * 2).toFloat()
        val startDistance = size.minDimension * 0.1f
        val endDistance = size.minDimension * 0.4f * progress

        val startX = center.x + cos(angle) * startDistance
        val startY = center.y + sin(angle) * startDistance
        val endX = center.x + cos(angle) * endDistance
        val endY = center.y + sin(angle) * endDistance

        // Wheat strand
        drawLine(
            color = Color(0xFFF5DEB3).copy(alpha = alpha),
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 4f,
            cap = StrokeCap.Round
        )

        // Grain tip
        drawCircle(
            color = Color(0xFFDEB887).copy(alpha = alpha),
            radius = 6f,
            center = Offset(endX, endY)
        )
    }
}

private fun DrawScope.drawCheeseAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)

    // Melting cheese drips
    repeat(8) { i ->
        val startX = size.width * (0.1f + i * 0.1f)
        val dripLength = size.height * 0.5f * progress

        val path = Path()
        path.moveTo(startX, 0f)
        path.quadraticBezierTo(
            startX + 10f * sin(i.toFloat()),
            dripLength * 0.5f,
            startX,
            dripLength
        )

        drawPath(
            path = path,
            color = Color(0xFFFFD54F).copy(alpha = alpha),
            style = Stroke(width = 12f, cap = StrokeCap.Round)
        )

        // Cheese blob at end
        drawCircle(
            color = Color(0xFFFFA000).copy(alpha = alpha),
            radius = 10f,
            center = Offset(startX, dripLength)
        )
    }
}

private fun DrawScope.drawMeatAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)

    // Impact effect
    val impactSize = size.minDimension * 0.3f * progress

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFCD5C5C).copy(alpha = alpha),
                Color(0xFF8B4513).copy(alpha = alpha * 0.5f),
                Color.Transparent
            ),
            center = center,
            radius = impactSize
        ),
        radius = impactSize,
        center = center
    )

    // Slash marks
    repeat(3) { i ->
        val offsetY = (i - 1) * 30f
        val slashLength = size.width * 0.6f * progress

        drawLine(
            color = Color(0xFFBC8F8F).copy(alpha = alpha),
            start = Offset(center.x - slashLength / 2, center.y + offsetY),
            end = Offset(center.x + slashLength / 2, center.y + offsetY - 20),
            strokeWidth = 8f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawTomatoAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)

    // Splatter effect
    val splatters = 15
    repeat(splatters) { i ->
        val angle = (2 * PI * i / splatters + progress).toFloat()
        val distance = size.minDimension * 0.35f * progress * (0.5f + Random.nextFloat() * 0.5f)
        val x = center.x + cos(angle) * distance
        val y = center.y + sin(angle) * distance

        val splatSize = 8f + Random.nextFloat() * 12f

        drawCircle(
            color = Color(0xFFFF6347).copy(alpha = alpha),
            radius = splatSize,
            center = Offset(x, y)
        )
    }

    // Central tomato burst
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFDC143C).copy(alpha = alpha),
                Color(0xFFFF6347).copy(alpha = alpha * 0.5f),
                Color.Transparent
            ),
            center = center,
            radius = size.minDimension * 0.2f
        ),
        radius = size.minDimension * 0.2f * (1 + progress * 0.5f),
        center = center
    )
}

private fun DrawScope.drawHerbAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)
    val numLeaves = 10

    for (i in 0 until numLeaves) {
        val angle = (2 * PI * i / numLeaves + progress * 3).toFloat()
        val distance = size.minDimension * 0.3f * progress
        val x = center.x + cos(angle) * distance
        val y = center.y + sin(angle) * distance

        // Leaf shape
        val leafPath = Path()
        val leafSize = size.minDimension * 0.06f

        leafPath.moveTo(x, y - leafSize)
        leafPath.quadraticBezierTo(x + leafSize, y, x, y + leafSize)
        leafPath.quadraticBezierTo(x - leafSize, y, x, y - leafSize)

        rotate(angle * 180f / PI.toFloat(), Offset(x, y)) {
            drawPath(
                path = leafPath,
                color = Color(0xFF4CAF50).copy(alpha = alpha)
            )
            // Leaf vein
            drawLine(
                color = Color(0xFF2E7D32).copy(alpha = alpha),
                start = Offset(x, y - leafSize * 0.8f),
                end = Offset(x, y + leafSize * 0.8f),
                strokeWidth = 1f
            )
        }
    }

    // Pollen/spore particles
    repeat(20) {
        val x = center.x + (Random.nextFloat() - 0.5f) * size.width * progress
        val y = center.y + (Random.nextFloat() - 0.5f) * size.height * progress
        drawCircle(
            color = Color(0xFFA5D6A7).copy(alpha = alpha * 0.6f),
            radius = 3f,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawPsychicAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)

    // Concentric rings
    repeat(4) { i ->
        val ringProgress = (progress + i * 0.15f).coerceAtMost(1f)
        val radius = size.minDimension * 0.4f * ringProgress

        drawCircle(
            color = Color(0xFFCE93D8).copy(alpha = alpha * (1 - ringProgress)),
            radius = radius,
            center = center,
            style = Stroke(width = 4f)
        )
    }

    // Central glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFE1BEE7).copy(alpha = alpha),
                Color(0xFFBA68C8).copy(alpha = alpha * 0.5f),
                Color.Transparent
            ),
            center = center,
            radius = size.minDimension * 0.15f
        ),
        radius = size.minDimension * 0.15f,
        center = center
    )
}

private fun DrawScope.drawDarkAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)

    // Dark vortex
    val vortexPath = Path()
    var r = size.minDimension * 0.05f
    var angle = 0f

    vortexPath.moveTo(center.x, center.y)
    while (r < size.minDimension * 0.4f * progress) {
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        vortexPath.lineTo(x, y)
        angle += 0.4f
        r += 3f
    }

    drawPath(
        path = vortexPath,
        color = Color(0xFF424242).copy(alpha = alpha),
        style = Stroke(width = 8f, cap = StrokeCap.Round)
    )

    // Dark particles
    repeat(12) { i ->
        val particleAngle = (2 * PI * i / 12 + progress * 5).toFloat()
        val distance = size.minDimension * 0.3f * progress
        val x = center.x + cos(particleAngle) * distance
        val y = center.y + sin(particleAngle) * distance

        drawCircle(
            color = Color(0xFF212121).copy(alpha = alpha),
            radius = 8f,
            center = Offset(x, y)
        )
    }
}

private fun DrawScope.drawLightAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)

    // Light rays
    repeat(12) { i ->
        val angle = (2 * PI * i / 12).toFloat()
        val rayLength = size.minDimension * 0.45f * progress

        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = alpha),
                    Color(0xFFFFD700).copy(alpha = alpha * 0.5f),
                    Color.Transparent
                ),
                start = center,
                end = Offset(
                    center.x + cos(angle) * rayLength,
                    center.y + sin(angle) * rayLength
                )
            ),
            start = center,
            end = Offset(
                center.x + cos(angle) * rayLength,
                center.y + sin(angle) * rayLength
            ),
            strokeWidth = 6f
        )
    }

    // Central burst
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = alpha),
                Color(0xFFFFF9C4).copy(alpha = alpha * 0.5f),
                Color.Transparent
            ),
            center = center,
            radius = size.minDimension * 0.2f
        ),
        radius = size.minDimension * 0.2f * (1 + progress * 0.3f),
        center = center
    )
}

private fun DrawScope.drawSteelAttack(progress: Float) {
    val alpha = (1f - progress).coerceIn(0f, 1f)

    // Metal shards
    repeat(8) { i ->
        val angle = (2 * PI * i / 8 + progress * 2).toFloat()
        val distance = size.minDimension * 0.35f * progress
        val x = center.x + cos(angle) * distance
        val y = center.y + sin(angle) * distance

        // Shard shape
        val shardPath = Path()
        val shardSize = size.minDimension * 0.08f

        shardPath.moveTo(x, y - shardSize)
        shardPath.lineTo(x + shardSize * 0.5f, y)
        shardPath.lineTo(x, y + shardSize * 0.5f)
        shardPath.lineTo(x - shardSize * 0.5f, y)
        shardPath.close()

        rotate(angle * 180f / PI.toFloat() + progress * 180, Offset(x, y)) {
            drawPath(
                path = shardPath,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFE0E0E0).copy(alpha = alpha),
                        Color(0xFF9E9E9E).copy(alpha = alpha)
                    )
                )
            )
            drawPath(
                path = shardPath,
                color = Color(0xFF757575).copy(alpha = alpha),
                style = Stroke(width = 1f)
            )
        }
    }

    // Metallic gleam
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color.White.copy(alpha = alpha * 0.6f),
                Color.Transparent
            ),
            center = center,
            radius = size.minDimension * 0.1f
        ),
        radius = size.minDimension * 0.1f,
        center = center
    )
}

private fun DrawScope.drawGenericAttack(progress: Float, color: Color) {
    val alpha = (1f - progress).coerceIn(0f, 1f)

    // Generic impact rings
    repeat(3) { i ->
        val ringProgress = (progress + i * 0.1f).coerceAtMost(1f)
        val radius = size.minDimension * 0.35f * ringProgress

        drawCircle(
            color = color.copy(alpha = alpha * (1 - ringProgress)),
            radius = radius,
            center = center,
            style = Stroke(width = 3f)
        )
    }

    // Central glow
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = alpha),
                color.copy(alpha = alpha * 0.3f),
                Color.Transparent
            ),
            center = center,
            radius = size.minDimension * 0.15f
        ),
        radius = size.minDimension * 0.15f,
        center = center
    )
}

private fun getTypeColor(type: PastamonType): Color {
    return when (type) {
        PastamonType.WHEAT -> Color(0xFFF5DEB3)
        PastamonType.CHEESE -> Color(0xFFFFD700)
        PastamonType.MEAT -> Color(0xFFCD5C5C)
        PastamonType.TOMATO -> Color(0xFFFF6347)
        PastamonType.CREAM -> Color(0xFFFFFDD0)
        PastamonType.HERB -> Color(0xFF228B22)
        PastamonType.VEGETABLE -> Color(0xFF3CB371)
        PastamonType.EGG -> Color(0xFFFFFACD)
        PastamonType.POTATO -> Color(0xFFDEB887)
        PastamonType.FIRE -> Color(0xFFFF4500)
        PastamonType.ICE -> Color(0xFFADD8E6)
        PastamonType.ELECTRIC -> Color(0xFFFFFF00)
        PastamonType.DARK -> Color(0xFF2F2F4F)
        PastamonType.LIGHT -> Color(0xFFFFFAFA)
        PastamonType.PSYCHIC -> Color(0xFFDA70D6)
        PastamonType.STEEL -> Color(0xFFB0C4DE)
        PastamonType.AIR -> Color(0xFFE6E6FA)
        PastamonType.WATER -> Color(0xFF4169E1)
        PastamonType.RICE -> Color(0xFFFFFAF0)
        PastamonType.PASTRY -> Color(0xFFFFE4C4)
        PastamonType.BUG -> Color(0xFF9ACD32)
    }
}

/**
 * Hit flash effect when a Pastamon takes damage.
 */
@Composable
fun HitFlash(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color.White,
    onAnimationEnd: () -> Unit = {}
) {
    var alpha by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            repeat(3) {
                animate(0f, 0.8f, animationSpec = tween(50)) { value, _ -> alpha = value }
                animate(0.8f, 0f, animationSpec = tween(50)) { value, _ -> alpha = value }
            }
            onAnimationEnd()
        }
    }

    if (alpha > 0f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            drawRect(color = color.copy(alpha = alpha))
        }
    }
}

/**
 * Critical hit effect.
 */
@Composable
fun CriticalHitEffect(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    onAnimationEnd: () -> Unit = {}
) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            animate(0f, 1f, animationSpec = tween(400, easing = EaseOutBack)) { value, _ ->
                progress = value
            }
            onAnimationEnd()
        }
    }

    if (progress > 0f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            val alpha = (1f - progress).coerceIn(0f, 1f)

            // Star burst
            repeat(8) { i ->
                val angle = (2 * PI * i / 8).toFloat()
                val length = size.minDimension * 0.4f * progress

                drawLine(
                    color = Color(0xFFFFD700).copy(alpha = alpha),
                    start = center,
                    end = Offset(
                        center.x + cos(angle) * length,
                        center.y + sin(angle) * length
                    ),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }

            // "CRITICAL!" text effect (simplified as circles)
            repeat(5) { i ->
                val x = center.x - 40 + i * 20
                drawCircle(
                    color = Color(0xFFFF5722).copy(alpha = alpha),
                    radius = 8f,
                    center = Offset(x, center.y - 50)
                )
            }
        }
    }
}

/**
 * Faint animation when a Pastamon is knocked out.
 */
@Composable
fun FaintAnimation(
    isPlaying: Boolean,
    modifier: Modifier = Modifier,
    onAnimationEnd: () -> Unit = {}
) {
    var progress by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            animate(0f, 1f, animationSpec = tween(800, easing = EaseInCubic)) { value, _ ->
                progress = value
            }
            onAnimationEnd()
        }
    }

    if (progress > 0f) {
        Canvas(modifier = modifier.fillMaxSize()) {
            // Fade and fall effect
            val alpha = 1f - progress
            val yOffset = size.height * 0.3f * progress

            // Soul leaving body effect
            repeat(3) { i ->
                val soulY = center.y - 30 - i * 20 - progress * 100
                val soulAlpha = alpha * (1 - i * 0.3f)

                drawCircle(
                    color = Color.White.copy(alpha = soulAlpha.coerceAtLeast(0f)),
                    radius = 10f - i * 2,
                    center = Offset(center.x + sin(progress * 10 + i) * 20, soulY)
                )
            }
        }
    }
}

private val EaseOutCubic: Easing = Easing { fraction ->
    1 - (1 - fraction).toDouble().pow(3.0).toFloat()
}

private val EaseInCubic: Easing = Easing { fraction ->
    fraction.toDouble().pow(3.0).toFloat()
}

private val EaseOutBack: Easing = Easing { fraction ->
    val c1 = 1.70158f
    val c3 = c1 + 1
    1 + c3 * (fraction - 1).toDouble().pow(3.0).toFloat() + c1 * (fraction - 1).toDouble().pow(2.0).toFloat()
}
