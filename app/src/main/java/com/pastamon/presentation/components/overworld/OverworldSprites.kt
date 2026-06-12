package com.pastamon.presentation.components.overworld

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
 * Renders a fully shaded, 3D-style character that changes appearance based on
 * direction (front/back/side), walk animation, and the player's customization
 * choices. The drawing itself lives in [drawShadedCharacter] (SpriteShading.kt)
 * and is shared with NPCs and the character-creation preview for a cohesive look.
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

    // Walking animation (continuous 0..1 phase; limbs swing on a sine wave).
    val walkCycle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "walk"
    )

    // Palettes aligned with the SkinTone / HairColor enums used at character
    // creation, so saved appearance ordinals map to the same colors.
    val skin = PlayerSkinColors.getOrElse(skinTone % PlayerSkinColors.size) { PlayerSkinColors[0] }
    val hair = PlayerHairColors.getOrElse(hairColor % PlayerHairColors.size) { PlayerHairColors[0] }
    val outfit = PlayerOutfitColors.getOrElse(outfitColor % PlayerOutfitColors.size) { PlayerOutfitColors[0] }

    Canvas(modifier = modifier.size(size)) {
        drawShadedCharacter(
            topLeft = Offset.Zero,
            cellSize = this.size.minDimension,
            direction = direction,
            skin = skin,
            hair = hair,
            outfit = outfit,
            walkPhase = walkCycle,
            isMoving = isMoving,
            hairStyle = HairStyle.SHORT
        )
    }
}

/** Skin colors matching SkinTone enum ordinals (Light..Dark). */
private val PlayerSkinColors = listOf(
    Color(0xFFFFE0BD), // Light
    Color(0xFFE5BA8E), // Medium Light
    Color(0xFFD4A574), // Medium
    Color(0xFFA67C52), // Medium Dark
    Color(0xFF8D5524)  // Dark
)

/** Hair colors matching HairColor enum ordinals. */
private val PlayerHairColors = listOf(
    Color(0xFF1A1A1A), // Black
    Color(0xFF5C4033), // Brown
    Color(0xFFE8C99B), // Blonde
    Color(0xFFB55239), // Red
    Color(0xFF9E9E9E), // Gray
    Color(0xFF5C6BC0), // Blue
    Color(0xFFF48FB1)  // Pink
)

private val PlayerOutfitColors = listOf(
    Color(0xFF2196F3), // Blue
    Color(0xFFF44336), // Red
    Color(0xFF4CAF50), // Green
    Color(0xFFFF9800), // Orange
    Color(0xFF9C27B0), // Purple
    Color(0xFF607D8B)  // Gray
)

/** Full visual description of an NPC sprite variant. */
private data class NpcLook(
    val skin: Color,
    val hair: Color,
    val outfit: Color,
    val hairStyle: HairStyle,
    val accessories: List<SpriteAccessory>,
    val accent: Color
)

private fun npcLookFor(spriteId: String): NpcLook = when {
    spriteId.contains("nonna") -> NpcLook(
        skin = Color(0xFFE8B796), hair = Color(0xFFD4D4D4), outfit = Color(0xFF8B4513),
        hairStyle = HairStyle.BUN, accessories = listOf(SpriteAccessory.APRON),
        accent = Color(0xFFF2E8D5)
    )
    spriteId.contains("mom") -> NpcLook(
        skin = Color(0xFFFFDBB4), hair = Color(0xFF4A3728), outfit = Color(0xFFFF69B4),
        hairStyle = HairStyle.LONG, accessories = listOf(SpriteAccessory.APRON),
        accent = Color(0xFFFFF4F7)
    )
    spriteId.contains("professor") -> NpcLook(
        skin = Color(0xFFFFDBB4), hair = Color(0xFF2C1810), outfit = Color(0xFFF2F2F2),
        hairStyle = HairStyle.SHORT, accessories = listOf(SpriteAccessory.GLASSES),
        accent = Color(0xFFE8E2D6)
    )
    spriteId.contains("gym") -> NpcLook(
        skin = Color(0xFFC68642), hair = Color(0xFF2C1810), outfit = Color(0xFFFFD700),
        hairStyle = HairStyle.SHORT,
        accessories = listOf(SpriteAccessory.CHEF_HAT, SpriteAccessory.BADGE),
        accent = Color(0xFFFAF6EC)
    )
    spriteId.contains("trainer") -> NpcLook(
        skin = Color(0xFFFFDBB4), hair = Color(0xFF8B4513), outfit = Color(0xFF2196F3),
        hairStyle = HairStyle.SPIKY, accessories = listOf(SpriteAccessory.CAP),
        accent = Color(0xFFD84338)
    )
    spriteId.contains("overcooked") -> NpcLook(
        skin = Color(0xFFE8B796), hair = Color(0xFF2C1810), outfit = Color(0xFF424242),
        hairStyle = HairStyle.SHORT,
        accessories = listOf(SpriteAccessory.BEANIE, SpriteAccessory.EMBLEM),
        accent = Color(0xFF263238)
    )
    else -> NpcLook(
        skin = Color(0xFFFFDBB4), hair = Color(0xFF4A3728), outfit = Color(0xFF607D8B),
        hairStyle = HairStyle.SHORT, accessories = emptyList(),
        accent = Color(0xFFF5EFE2)
    )
}

/**
 * NPC sprite for overworld display. Each NPC type keeps a distinct silhouette
 * and outfit: nonna (gray bun + apron), mom (long hair + pink apron),
 * professor (lab coat + glasses), gym leader (chef hat + gold + badge),
 * trainer (red cap + spiky hair), Team Overcooked (beanie + emblem).
 */
@Composable
fun NPCSprite(
    spriteId: String,
    direction: Direction,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    isMoving: Boolean = false
) {
    val look = remember(spriteId) { npcLookFor(spriteId) }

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

    Canvas(modifier = modifier.size(size)) {
        drawShadedCharacter(
            topLeft = Offset.Zero,
            cellSize = this.size.minDimension,
            direction = direction,
            skin = look.skin,
            hair = look.hair,
            outfit = look.outfit,
            walkPhase = walkCycle,
            isMoving = isMoving,
            hairStyle = look.hairStyle,
            accessories = look.accessories,
            accent = look.accent
        )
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
