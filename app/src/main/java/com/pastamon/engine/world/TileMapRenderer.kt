package com.pastamon.engine.world

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import com.pastamon.domain.model.world.Direction
import com.pastamon.domain.model.world.NPC
import com.pastamon.domain.model.world.Position
import com.pastamon.domain.model.world.TileType
import com.pastamon.domain.model.world.Weather

/**
 * Renders tile maps using Jetpack Compose Canvas.
 * Handles camera, layers, and character sprites.
 */
class TileMapRenderer {

    // Rendering configuration
    var tileSize: Float = DEFAULT_TILE_SIZE
    var viewportWidth: Int = DEFAULT_VIEWPORT_WIDTH
    var viewportHeight: Int = DEFAULT_VIEWPORT_HEIGHT

    // Camera position (top-left corner of viewport in tile coordinates)
    private var cameraX: Float = 0f
    private var cameraY: Float = 0f

    // Camera smoothing
    private var targetCameraX: Float = 0f
    private var targetCameraY: Float = 0f
    private var cameraSmoothing: Float = CAMERA_SMOOTHING

    /**
     * Update camera to follow player
     */
    fun updateCamera(
        playerX: Int,
        playerY: Int,
        mapWidth: Int,
        mapHeight: Int,
        smoothing: Boolean = true
    ) {
        // Center camera on player
        targetCameraX = playerX - viewportWidth / 2f
        targetCameraY = playerY - viewportHeight / 2f

        // Clamp to map bounds
        targetCameraX = targetCameraX.coerceIn(0f, (mapWidth - viewportWidth).coerceAtLeast(0).toFloat())
        targetCameraY = targetCameraY.coerceIn(0f, (mapHeight - viewportHeight).coerceAtLeast(0).toFloat())

        if (smoothing) {
            cameraX += (targetCameraX - cameraX) * cameraSmoothing
            cameraY += (targetCameraY - cameraY) * cameraSmoothing
        } else {
            cameraX = targetCameraX
            cameraY = targetCameraY
        }
    }

    /**
     * Get tile color based on type (placeholder until sprites are loaded)
     */
    private fun getTileColor(type: TileType): Color {
        return when (type) {
            TileType.GROUND -> Color(0xFF8B7355)      // Brown
            TileType.WATER -> Color(0xFF4169E1)       // Blue
            TileType.WALL -> Color(0xFF696969)        // Gray
            TileType.GRASS -> Color(0xFF228B22)       // Green
            TileType.DOOR -> Color(0xFF8B4513)        // Saddle Brown
            TileType.STAIRS_UP -> Color(0xFFD2691E)   // Chocolate
            TileType.STAIRS_DOWN -> Color(0xFFA0522D) // Sienna
            TileType.BRIDGE -> Color(0xFFDEB887)      // Burlywood
            TileType.LEDGE -> Color(0xFF6B8E23)       // Olive Drab
            TileType.SAND -> Color(0xFFF4A460)        // Sandy Brown
            TileType.SNOW -> Color(0xFFFFFAFA)        // Snow White
            TileType.ICE -> Color(0xFFADD8E6)         // Light Blue
            TileType.LAVA -> Color(0xFFFF4500)        // Orange Red
            TileType.PATH -> Color(0xFFD2B48C)        // Tan
            TileType.COUNTER -> Color(0xFF8B4513)     // Brown
            TileType.SIGN -> Color(0xFFCD853F)        // Peru
            TileType.WARP -> Color(0xFF9932CC)        // Purple
            TileType.HIDDEN_ITEM -> Color(0xFF8B7355) // Same as ground (hidden!)
            TileType.CUT_TREE -> Color(0xFF006400)    // Dark Green
            TileType.ROCK_SMASH -> Color(0xFFA9A9A9)  // Dark Gray
            TileType.STRENGTH_ROCK -> Color(0xFF808080) // Gray
        }
    }

    /**
     * Draw a single tile
     */
    private fun DrawScope.drawTile(
        tile: Tile,
        screenX: Float,
        screenY: Float,
        tileSize: Float
    ) {
        val color = getTileColor(tile.type)

        // Draw base tile
        drawRect(
            color = color,
            topLeft = Offset(screenX, screenY),
            size = Size(tileSize, tileSize)
        )

        // Draw tile border (subtle)
        drawRect(
            color = Color.Black.copy(alpha = 0.1f),
            topLeft = Offset(screenX, screenY),
            size = Size(tileSize, tileSize),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
        )

        // Draw special indicators
        when (tile.type) {
            TileType.GRASS -> drawGrassOverlay(screenX, screenY, tileSize)
            TileType.WATER -> drawWaterOverlay(screenX, screenY, tileSize)
            TileType.DOOR -> drawDoorOverlay(screenX, screenY, tileSize)
            TileType.WARP -> drawWarpOverlay(screenX, screenY, tileSize)
            else -> {}
        }
    }

    /**
     * Draw grass texture overlay
     */
    private fun DrawScope.drawGrassOverlay(x: Float, y: Float, size: Float) {
        // Simple grass blades
        val bladeColor = Color(0xFF32CD32)
        for (i in 0..2) {
            val offsetX = x + size * (0.2f + i * 0.3f)
            drawLine(
                color = bladeColor,
                start = Offset(offsetX, y + size),
                end = Offset(offsetX, y + size * 0.6f),
                strokeWidth = 2f
            )
        }
    }

    /**
     * Draw water animation overlay
     */
    private fun DrawScope.drawWaterOverlay(x: Float, y: Float, size: Float) {
        // Simple wave lines
        val waveColor = Color.White.copy(alpha = 0.3f)
        drawLine(
            color = waveColor,
            start = Offset(x + size * 0.2f, y + size * 0.4f),
            end = Offset(x + size * 0.8f, y + size * 0.4f),
            strokeWidth = 2f
        )
    }

    /**
     * Draw door indicator
     */
    private fun DrawScope.drawDoorOverlay(x: Float, y: Float, size: Float) {
        // Door frame
        drawRect(
            color = Color(0xFF4A3728),
            topLeft = Offset(x + size * 0.2f, y + size * 0.1f),
            size = Size(size * 0.6f, size * 0.9f)
        )
        // Door handle
        drawCircle(
            color = Color.Yellow,
            radius = size * 0.05f,
            center = Offset(x + size * 0.7f, y + size * 0.5f)
        )
    }

    /**
     * Draw warp tile effect
     */
    private fun DrawScope.drawWarpOverlay(x: Float, y: Float, size: Float) {
        // Swirl effect
        drawCircle(
            color = Color.Magenta.copy(alpha = 0.5f),
            radius = size * 0.3f,
            center = Offset(x + size / 2, y + size / 2)
        )
    }

    /**
     * Draw player sprite (placeholder)
     */
    private fun DrawScope.drawPlayer(
        screenX: Float,
        screenY: Float,
        tileSize: Float,
        direction: Direction,
        isMoving: Boolean
    ) {
        // Body
        drawCircle(
            color = Color.Red,
            radius = tileSize * 0.35f,
            center = Offset(screenX + tileSize / 2, screenY + tileSize / 2)
        )

        // Direction indicator
        val indicatorOffset = when (direction) {
            Direction.UP -> Offset(0f, -tileSize * 0.2f)
            Direction.DOWN -> Offset(0f, tileSize * 0.2f)
            Direction.LEFT -> Offset(-tileSize * 0.2f, 0f)
            Direction.RIGHT -> Offset(tileSize * 0.2f, 0f)
        }

        drawCircle(
            color = Color.White,
            radius = tileSize * 0.1f,
            center = Offset(
                screenX + tileSize / 2 + indicatorOffset.x,
                screenY + tileSize / 2 + indicatorOffset.y
            )
        )
    }

    /**
     * Draw NPC sprite (placeholder)
     */
    private fun DrawScope.drawNPC(
        npc: NPC,
        screenX: Float,
        screenY: Float,
        tileSize: Float,
        direction: Direction
    ) {
        // Different color based on NPC type
        val bodyColor = if (npc.trainerInfo != null) Color.Blue else Color.Green

        // Body
        drawCircle(
            color = bodyColor,
            radius = tileSize * 0.35f,
            center = Offset(screenX + tileSize / 2, screenY + tileSize / 2)
        )

        // Direction indicator
        val indicatorOffset = when (direction) {
            Direction.UP -> Offset(0f, -tileSize * 0.2f)
            Direction.DOWN -> Offset(0f, tileSize * 0.2f)
            Direction.LEFT -> Offset(-tileSize * 0.2f, 0f)
            Direction.RIGHT -> Offset(tileSize * 0.2f, 0f)
        }

        drawCircle(
            color = Color.White,
            radius = tileSize * 0.1f,
            center = Offset(
                screenX + tileSize / 2 + indicatorOffset.x,
                screenY + tileSize / 2 + indicatorOffset.y
            )
        )

        // Trainer exclamation mark indicator (if trainer with line of sight)
        if (npc.trainerInfo != null && npc.lineOfSight > 0) {
            drawCircle(
                color = Color.Yellow,
                radius = tileSize * 0.08f,
                center = Offset(screenX + tileSize * 0.75f, screenY + tileSize * 0.25f)
            )
        }
    }

    /**
     * Draw weather overlay
     */
    private fun DrawScope.drawWeatherOverlay(
        weather: Weather,
        viewportWidth: Float,
        viewportHeight: Float,
        time: Long
    ) {
        when (weather) {
            Weather.RAIN, Weather.HEAVY_RAIN -> {
                // Rain drops
                val intensity = if (weather == Weather.HEAVY_RAIN) 100 else 50
                val dropColor = Color.LightGray.copy(alpha = 0.6f)
                for (i in 0 until intensity) {
                    val x = ((time / 10 + i * 37) % viewportWidth.toInt()).toFloat()
                    val y = ((time / 5 + i * 23) % viewportHeight.toInt()).toFloat()
                    drawLine(
                        color = dropColor,
                        start = Offset(x, y),
                        end = Offset(x - 2, y + 10),
                        strokeWidth = 1f
                    )
                }
            }

            Weather.SNOW, Weather.HAIL -> {
                // Snowflakes
                val flakeColor = Color.White.copy(alpha = 0.8f)
                for (i in 0 until 30) {
                    val x = ((time / 20 + i * 41) % viewportWidth.toInt()).toFloat()
                    val y = ((time / 15 + i * 29) % viewportHeight.toInt()).toFloat()
                    drawCircle(
                        color = flakeColor,
                        radius = if (weather == Weather.HAIL) 4f else 2f,
                        center = Offset(x, y)
                    )
                }
            }

            Weather.FOG -> {
                // Fog overlay
                drawRect(
                    color = Color.White.copy(alpha = 0.4f),
                    topLeft = Offset.Zero,
                    size = Size(viewportWidth, viewportHeight)
                )
            }

            Weather.SANDSTORM -> {
                // Sand particles
                val sandColor = Color(0xFFD2B48C).copy(alpha = 0.5f)
                drawRect(
                    color = sandColor,
                    topLeft = Offset.Zero,
                    size = Size(viewportWidth, viewportHeight)
                )
            }

            else -> {} // Clear, Sunny - no overlay
        }
    }

    /**
     * Draw time of day tint overlay
     */
    private fun DrawScope.drawTimeOverlay(
        skyTint: SkyTint,
        viewportWidth: Float,
        viewportHeight: Float
    ) {
        if (skyTint.alpha > 0f) {
            drawRect(
                color = Color(skyTint.red, skyTint.green, skyTint.blue, skyTint.alpha),
                topLeft = Offset.Zero,
                size = Size(viewportWidth, viewportHeight)
            )
        }
    }

    /**
     * Convert world coordinates to screen coordinates
     */
    fun worldToScreen(worldX: Int, worldY: Int): Offset {
        return Offset(
            (worldX - cameraX) * tileSize,
            (worldY - cameraY) * tileSize
        )
    }

    /**
     * Convert screen coordinates to world coordinates
     */
    fun screenToWorld(screenX: Float, screenY: Float): Position {
        return Position(
            ((screenX / tileSize) + cameraX).toInt(),
            ((screenY / tileSize) + cameraY).toInt()
        )
    }

    companion object {
        const val DEFAULT_TILE_SIZE = 48f
        const val DEFAULT_VIEWPORT_WIDTH = 15
        const val DEFAULT_VIEWPORT_HEIGHT = 10
        const val CAMERA_SMOOTHING = 0.15f
    }
}

/**
 * Composable function to render the game world
 */
@Composable
fun GameWorldCanvas(
    tileMap: TileMap,
    playerPosition: Position,
    playerDirection: Direction,
    playerMoving: Boolean,
    npcs: List<NPC>,
    npcStates: Map<String, NPCState>,
    weather: Weather,
    skyTint: SkyTint,
    modifier: Modifier = Modifier
) {
    val renderer = remember { TileMapRenderer() }
    val currentTime = remember { System.currentTimeMillis() }

    Canvas(modifier = modifier.fillMaxSize()) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        // Calculate tile size based on canvas size
        val tileSize = minOf(
            canvasWidth / renderer.viewportWidth,
            canvasHeight / renderer.viewportHeight
        )
        renderer.tileSize = tileSize

        // Update camera
        renderer.updateCamera(
            playerPosition.x,
            playerPosition.y,
            tileMap.width,
            tileMap.height
        )

        // === LAYER 1: Ground tiles ===
        for (y in 0 until tileMap.height) {
            for (x in 0 until tileMap.width) {
                val tile = tileMap.getTile(x, y) ?: continue
                val screenPos = renderer.worldToScreen(x, y)

                // Only draw if in viewport
                if (screenPos.x + tileSize >= 0 && screenPos.x < canvasWidth &&
                    screenPos.y + tileSize >= 0 && screenPos.y < canvasHeight
                ) {
                    // Draw tile (using reflection to access private method, or inline the logic)
                    val color = when (tile.type) {
                        TileType.GROUND -> Color(0xFF8B7355)
                        TileType.WATER -> Color(0xFF4169E1)
                        TileType.WALL -> Color(0xFF696969)
                        TileType.GRASS -> Color(0xFF228B22)
                        TileType.DOOR -> Color(0xFF8B4513)
                        TileType.STAIRS_UP -> Color(0xFFD2691E)
                        TileType.STAIRS_DOWN -> Color(0xFFA0522D)
                        TileType.BRIDGE -> Color(0xFFDEB887)
                        TileType.LEDGE -> Color(0xFF6B8E23)
                        TileType.SAND -> Color(0xFFF4A460)
                        TileType.SNOW -> Color(0xFFFFFAFA)
                        TileType.ICE -> Color(0xFFADD8E6)
                        TileType.LAVA -> Color(0xFFFF4500)
                        TileType.PATH -> Color(0xFFD2B48C)
                        TileType.COUNTER -> Color(0xFF8B4513)
                        TileType.SIGN -> Color(0xFFCD853F)
                        TileType.WARP -> Color(0xFF9932CC)
                        TileType.HIDDEN_ITEM -> Color(0xFF8B7355)
                        TileType.CUT_TREE -> Color(0xFF006400)
                        TileType.ROCK_SMASH -> Color(0xFFA9A9A9)
                        TileType.STRENGTH_ROCK -> Color(0xFF808080)
                    }

                    drawRect(
                        color = color,
                        topLeft = screenPos,
                        size = Size(tileSize, tileSize)
                    )

                    // Tile border
                    drawRect(
                        color = Color.Black.copy(alpha = 0.1f),
                        topLeft = screenPos,
                        size = Size(tileSize, tileSize),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
                    )
                }
            }
        }

        // === LAYER 2: NPCs ===
        for (npc in npcs) {
            val state = npcStates[npc.id]
            val npcPos = state?.currentPosition ?: npc.position
            val npcDir = state?.facingDirection ?: npc.facingDirection
            val screenPos = renderer.worldToScreen(npcPos.x, npcPos.y)

            if (screenPos.x + tileSize >= 0 && screenPos.x < canvasWidth &&
                screenPos.y + tileSize >= 0 && screenPos.y < canvasHeight
            ) {
                val bodyColor = if (npc.trainerInfo != null) Color.Blue else Color.Green

                drawCircle(
                    color = bodyColor,
                    radius = tileSize * 0.35f,
                    center = Offset(screenPos.x + tileSize / 2, screenPos.y + tileSize / 2)
                )

                // Direction indicator
                val indicatorOffset = when (npcDir) {
                    Direction.UP -> Offset(0f, -tileSize * 0.2f)
                    Direction.DOWN -> Offset(0f, tileSize * 0.2f)
                    Direction.LEFT -> Offset(-tileSize * 0.2f, 0f)
                    Direction.RIGHT -> Offset(tileSize * 0.2f, 0f)
                }

                drawCircle(
                    color = Color.White,
                    radius = tileSize * 0.1f,
                    center = Offset(
                        screenPos.x + tileSize / 2 + indicatorOffset.x,
                        screenPos.y + tileSize / 2 + indicatorOffset.y
                    )
                )
            }
        }

        // === LAYER 3: Player ===
        val playerScreenPos = renderer.worldToScreen(playerPosition.x, playerPosition.y)

        drawCircle(
            color = Color.Red,
            radius = tileSize * 0.35f,
            center = Offset(playerScreenPos.x + tileSize / 2, playerScreenPos.y + tileSize / 2)
        )

        val playerIndicatorOffset = when (playerDirection) {
            Direction.UP -> Offset(0f, -tileSize * 0.2f)
            Direction.DOWN -> Offset(0f, tileSize * 0.2f)
            Direction.LEFT -> Offset(-tileSize * 0.2f, 0f)
            Direction.RIGHT -> Offset(tileSize * 0.2f, 0f)
        }

        drawCircle(
            color = Color.White,
            radius = tileSize * 0.1f,
            center = Offset(
                playerScreenPos.x + tileSize / 2 + playerIndicatorOffset.x,
                playerScreenPos.y + tileSize / 2 + playerIndicatorOffset.y
            )
        )

        // === LAYER 4: Weather overlay ===
        if (weather != Weather.CLEAR && weather != Weather.SUNNY) {
            when (weather) {
                Weather.FOG -> {
                    drawRect(
                        color = Color.White.copy(alpha = 0.4f),
                        topLeft = Offset.Zero,
                        size = size
                    )
                }
                Weather.SANDSTORM -> {
                    drawRect(
                        color = Color(0xFFD2B48C).copy(alpha = 0.5f),
                        topLeft = Offset.Zero,
                        size = size
                    )
                }
                else -> {}
            }
        }

        // === LAYER 5: Time of day tint ===
        if (skyTint.alpha > 0f) {
            drawRect(
                color = Color(skyTint.red, skyTint.green, skyTint.blue, skyTint.alpha),
                topLeft = Offset.Zero,
                size = size
            )
        }
    }
}
