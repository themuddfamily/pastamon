package com.pastamon.presentation.components.overworld

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.*
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.pastamon.domain.model.world.Direction
import kotlin.math.*

/**
 * Player sprite for overworld display.
 * Renders a simple character that changes appearance based on direction.
 */
@Composable
fun PlayerSprite(
    direction: Direction,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    isMoving: Boolean = false,
    skinTone: Int = 0,
    hairColor: Int = 0,
    outfitColor: Int = 0
) {
    val infiniteTransition = rememberInfiniteTransition(label = "player_anim")

    // Walking animation
    val walkCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "walk"
    )

    val currentFrame = if (isMoving) (walkCycle * 4).toInt() % 4 else 0

    // Color palettes
    val skinColors = listOf(
        Color(0xFFFFDBB4), // Light
        Color(0xFFE8B796), // Medium
        Color(0xFFC68642), // Tan
        Color(0xFF8D5524)  // Dark
    )

    val hairColors = listOf(
        Color(0xFF2C1810), // Black
        Color(0xFF4A3728), // Dark Brown
        Color(0xFF8B4513), // Brown
        Color(0xFFD4A76A), // Blonde
        Color(0xFFB22222), // Red
        Color(0xFF4169E1)  // Blue (fun option)
    )

    val outfitColors = listOf(
        Color(0xFF2196F3), // Blue
        Color(0xFFF44336), // Red
        Color(0xFF4CAF50), // Green
        Color(0xFFFF9800), // Orange
        Color(0xFF9C27B0), // Purple
        Color(0xFF607D8B)  // Gray
    )

    val skin = skinColors.getOrElse(skinTone % skinColors.size) { skinColors[0] }
    val hair = hairColors.getOrElse(hairColor % hairColors.size) { hairColors[0] }
    val outfit = outfitColors.getOrElse(outfitColor % outfitColors.size) { outfitColors[0] }

    Canvas(modifier = modifier.size(size)) {
        drawPlayerCharacter(
            direction = direction,
            frame = currentFrame,
            skin = skin,
            hair = hair,
            outfit = outfit
        )
    }
}

private fun DrawScope.drawPlayerCharacter(
    direction: Direction,
    frame: Int,
    skin: Color,
    hair: Color,
    outfit: Color
) {
    val w = size.width
    val h = size.height

    // Shadow
    drawOval(
        color = Color.Black.copy(alpha = 0.3f),
        topLeft = Offset(w * 0.15f, h * 0.85f),
        size = Size(w * 0.7f, h * 0.12f)
    )

    // Body/outfit
    val outfitWidth = w * 0.6f
    val outfitHeight = h * 0.4f
    val bodyX = (w - outfitWidth) / 2
    val bodyY = h * 0.45f

    // Legs (animated when walking)
    val legOffset = if (frame % 2 == 0) w * 0.05f else -w * 0.05f
    val leftLegX = w * 0.3f + (if (frame == 1 || frame == 2) legOffset else 0f)
    val rightLegX = w * 0.55f + (if (frame == 0 || frame == 3) legOffset else 0f)

    drawRoundRect(
        color = outfit.copy(red = outfit.red * 0.7f, green = outfit.green * 0.7f, blue = outfit.blue * 0.7f),
        topLeft = Offset(leftLegX, h * 0.75f),
        size = Size(w * 0.15f, h * 0.15f),
        cornerRadius = CornerRadius(w * 0.05f)
    )
    drawRoundRect(
        color = outfit.copy(red = outfit.red * 0.7f, green = outfit.green * 0.7f, blue = outfit.blue * 0.7f),
        topLeft = Offset(rightLegX, h * 0.75f),
        size = Size(w * 0.15f, h * 0.15f),
        cornerRadius = CornerRadius(w * 0.05f)
    )

    // Body
    drawRoundRect(
        color = outfit,
        topLeft = Offset(bodyX, bodyY),
        size = Size(outfitWidth, outfitHeight),
        cornerRadius = CornerRadius(w * 0.1f)
    )

    // Head
    val headSize = w * 0.5f
    val headX = (w - headSize) / 2
    val headY = h * 0.1f

    drawOval(
        color = skin,
        topLeft = Offset(headX, headY),
        size = Size(headSize, headSize * 1.1f)
    )

    // Hair based on direction
    when (direction) {
        Direction.DOWN -> {
            // Front-facing hair
            drawArc(
                color = hair,
                startAngle = 180f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headX - w * 0.02f, headY - h * 0.02f),
                size = Size(headSize + w * 0.04f, headSize * 0.7f)
            )
            // Face (eyes)
            drawCircle(color = Color.White, radius = w * 0.06f, center = Offset(w * 0.35f, h * 0.3f))
            drawCircle(color = Color.White, radius = w * 0.06f, center = Offset(w * 0.65f, h * 0.3f))
            drawCircle(color = Color.Black, radius = w * 0.03f, center = Offset(w * 0.35f, h * 0.31f))
            drawCircle(color = Color.Black, radius = w * 0.03f, center = Offset(w * 0.65f, h * 0.31f))
        }
        Direction.UP -> {
            // Back of head/hair
            drawOval(
                color = hair,
                topLeft = Offset(headX - w * 0.02f, headY - h * 0.02f),
                size = Size(headSize + w * 0.04f, headSize * 1.15f)
            )
        }
        Direction.LEFT -> {
            // Side view - left
            drawArc(
                color = hair,
                startAngle = 90f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(headX, headY - h * 0.02f),
                size = Size(headSize * 0.7f, headSize * 1.1f)
            )
            // Side eye
            drawCircle(color = Color.White, radius = w * 0.05f, center = Offset(w * 0.38f, h * 0.28f))
            drawCircle(color = Color.Black, radius = w * 0.025f, center = Offset(w * 0.36f, h * 0.29f))
        }
        Direction.RIGHT -> {
            // Side view - right
            drawArc(
                color = hair,
                startAngle = 270f,
                sweepAngle = 180f,
                useCenter = true,
                topLeft = Offset(w * 0.3f, headY - h * 0.02f),
                size = Size(headSize * 0.7f, headSize * 1.1f)
            )
            // Side eye
            drawCircle(color = Color.White, radius = w * 0.05f, center = Offset(w * 0.62f, h * 0.28f))
            drawCircle(color = Color.Black, radius = w * 0.025f, center = Offset(w * 0.64f, h * 0.29f))
        }
    }

    // Arms (simple)
    val armY = h * 0.5f
    drawRoundRect(
        color = skin,
        topLeft = Offset(w * 0.1f, armY),
        size = Size(w * 0.12f, h * 0.2f),
        cornerRadius = CornerRadius(w * 0.05f)
    )
    drawRoundRect(
        color = skin,
        topLeft = Offset(w * 0.78f, armY),
        size = Size(w * 0.12f, h * 0.2f),
        cornerRadius = CornerRadius(w * 0.05f)
    )
}

/**
 * NPC sprite for overworld display.
 */
@Composable
fun NPCSprite(
    spriteId: String,
    direction: Direction,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    isMoving: Boolean = false
) {
    // Different NPC types based on spriteId
    val (skin, hair, outfit) = remember(spriteId) {
        when {
            spriteId.contains("nonna") -> Triple(Color(0xFFE8B796), Color(0xFFD4D4D4), Color(0xFF8B4513))
            spriteId.contains("mom") -> Triple(Color(0xFFFFDBB4), Color(0xFF4A3728), Color(0xFFFF69B4))
            spriteId.contains("professor") -> Triple(Color(0xFFFFDBB4), Color(0xFF2C1810), Color(0xFFFFFFFF))
            spriteId.contains("gym") -> Triple(Color(0xFFC68642), Color(0xFF2C1810), Color(0xFFFFD700))
            spriteId.contains("trainer") -> Triple(Color(0xFFFFDBB4), Color(0xFF8B4513), Color(0xFF2196F3))
            spriteId.contains("overcooked") -> Triple(Color(0xFFE8B796), Color(0xFF2C1810), Color(0xFF424242))
            else -> Triple(Color(0xFFFFDBB4), Color(0xFF4A3728), Color(0xFF607D8B))
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "npc_anim")
    val walkCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "npc_walk"
    )

    val currentFrame = if (isMoving) (walkCycle * 4).toInt() % 4 else 0

    Canvas(modifier = modifier.size(size)) {
        drawPlayerCharacter(
            direction = direction,
            frame = currentFrame,
            skin = skin,
            hair = hair,
            outfit = outfit
        )

        // Special decorations for certain NPCs
        if (spriteId.contains("gym")) {
            // Badge/medal
            drawCircle(
                color = Color(0xFFFFD700),
                radius = size.toPx() * 0.08f,
                center = Offset(size.toPx() * 0.7f, size.toPx() * 0.55f)
            )
        }
        if (spriteId.contains("overcooked")) {
            // Team Overcooked emblem
            drawCircle(
                color = Color(0xFFFF5722),
                radius = size.toPx() * 0.06f,
                center = Offset(size.toPx() * 0.5f, size.toPx() * 0.52f)
            )
        }
    }
}

/**
 * Tile renderer for overworld map.
 */
@Composable
fun TileSprite(
    tileType: String,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp
) {
    val tileColor = remember(tileType) {
        when (tileType.uppercase()) {
            "GROUND" -> Color(0xFF8B7355)
            "GRASS" -> Color(0xFF4CAF50)
            "WATER" -> Color(0xFF2196F3)
            "WALL" -> Color(0xFF5D4037)
            "PATH" -> Color(0xFFBCAAA4)
            "SAND" -> Color(0xFFFFE082)
            "SNOW" -> Color(0xFFECEFF1)
            "ICE" -> Color(0xFF81D4FA)
            "LAVA" -> Color(0xFFFF5722)
            "DOOR" -> Color(0xFF795548)
            "SIGN" -> Color(0xFF8D6E63)
            else -> Color(0xFF9E9E9E)
        }
    }

    Canvas(modifier = modifier.size(size)) {
        // Base tile
        drawRect(color = tileColor)

        // Tile-specific decorations
        when (tileType.uppercase()) {
            "GRASS" -> {
                // Draw grass blades
                repeat(5) { i ->
                    val x = size.toPx() * (0.1f + i * 0.2f)
                    val height = size.toPx() * (0.2f + (i % 3) * 0.1f)
                    drawLine(
                        color = Color(0xFF388E3C),
                        start = Offset(x, size.toPx()),
                        end = Offset(x + size.toPx() * 0.05f, size.toPx() - height),
                        strokeWidth = 2f
                    )
                }
            }
            "WATER" -> {
                // Wave lines
                val path = Path()
                path.moveTo(0f, size.toPx() * 0.4f)
                path.quadraticBezierTo(
                    size.toPx() * 0.25f, size.toPx() * 0.3f,
                    size.toPx() * 0.5f, size.toPx() * 0.4f
                )
                path.quadraticBezierTo(
                    size.toPx() * 0.75f, size.toPx() * 0.5f,
                    size.toPx(), size.toPx() * 0.4f
                )
                drawPath(
                    path = path,
                    color = Color(0xFF1976D2),
                    style = Stroke(width = 2f)
                )
            }
            "WALL" -> {
                // Brick pattern
                drawLine(
                    color = Color(0xFF4E342E),
                    start = Offset(0f, size.toPx() * 0.33f),
                    end = Offset(size.toPx(), size.toPx() * 0.33f),
                    strokeWidth = 1f
                )
                drawLine(
                    color = Color(0xFF4E342E),
                    start = Offset(0f, size.toPx() * 0.66f),
                    end = Offset(size.toPx(), size.toPx() * 0.66f),
                    strokeWidth = 1f
                )
                drawLine(
                    color = Color(0xFF4E342E),
                    start = Offset(size.toPx() * 0.5f, 0f),
                    end = Offset(size.toPx() * 0.5f, size.toPx() * 0.33f),
                    strokeWidth = 1f
                )
            }
            "DOOR" -> {
                // Door frame
                drawRoundRect(
                    color = Color(0xFF5D4037),
                    topLeft = Offset(size.toPx() * 0.1f, size.toPx() * 0.1f),
                    size = Size(size.toPx() * 0.8f, size.toPx() * 0.85f),
                    cornerRadius = CornerRadius(size.toPx() * 0.05f)
                )
                // Handle
                drawCircle(
                    color = Color(0xFFFFD700),
                    radius = size.toPx() * 0.06f,
                    center = Offset(size.toPx() * 0.75f, size.toPx() * 0.55f)
                )
            }
        }

        // Grid line (subtle)
        drawRect(
            color = Color.Black.copy(alpha = 0.1f),
            style = Stroke(width = 1f)
        )
    }
}

/**
 * Wild Pastamon encounter grass animation.
 */
@Composable
fun AnimatedGrassTile(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    isRustling: Boolean = false
) {
    val infiniteTransition = rememberInfiniteTransition(label = "grass_rustle")

    val rustleOffset by infiniteTransition.animateFloat(
        initialValue = -2f,
        targetValue = 2f,
        animationSpec = infiniteRepeatable(
            animation = tween(200, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rustle"
    )

    Canvas(modifier = modifier.size(size)) {
        // Base grass
        drawRect(color = Color(0xFF4CAF50))

        // Animated grass blades
        val offset = if (isRustling) rustleOffset else 0f

        repeat(6) { i ->
            val x = size.toPx() * (0.08f + i * 0.15f)
            val height = size.toPx() * (0.25f + (i % 3) * 0.1f)
            val sway = if (isRustling) offset * (i % 2 * 2 - 1) else 0f

            drawLine(
                color = Color(0xFF388E3C),
                start = Offset(x, size.toPx()),
                end = Offset(x + sway, size.toPx() - height),
                strokeWidth = 3f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Exclamation mark for trainer spots player.
 */
@Composable
fun ExclamationMark(
    modifier: Modifier = Modifier,
    size: Dp = 24.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "exclamation")

    val bounce by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(300, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bounce"
    )

    Box(
        modifier = modifier
            .size(size)
            .offset(y = bounce.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Background bubble
            drawCircle(
                color = Color.White,
                radius = size.toPx() * 0.45f,
                center = center
            )
            drawCircle(
                color = Color.Black,
                radius = size.toPx() * 0.45f,
                center = center,
                style = Stroke(width = 2f)
            )

            // Exclamation mark
            drawRoundRect(
                color = Color(0xFFF44336),
                topLeft = Offset(center.x - size.toPx() * 0.08f, center.y - size.toPx() * 0.25f),
                size = Size(size.toPx() * 0.16f, size.toPx() * 0.3f),
                cornerRadius = CornerRadius(size.toPx() * 0.04f)
            )
            drawCircle(
                color = Color(0xFFF44336),
                radius = size.toPx() * 0.06f,
                center = Offset(center.x, center.y + size.toPx() * 0.2f)
            )
        }
    }
}

private val EaseInOutQuad: Easing = Easing { fraction ->
    if (fraction < 0.5f) {
        2 * fraction * fraction
    } else {
        1 - (-2 * fraction + 2).pow(2) / 2
    }
}
