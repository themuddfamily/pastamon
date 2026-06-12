package com.pastamon.engine.world

import com.pastamon.domain.model.world.Direction
import com.pastamon.domain.model.world.NPC
import com.pastamon.domain.model.world.Position
import com.pastamon.domain.model.world.TileType

/**
 * Handles movement validation and collision detection.
 * Uses tile-based movement (not pixel-based).
 */
class CollisionSystem {

    /**
     * Check if movement from current position to target is valid
     */
    fun canMoveTo(
        fromX: Int,
        fromY: Int,
        toX: Int,
        toY: Int,
        tileMap: TileMap,
        npcs: List<NPC>,
        playerAbilities: Set<TraversalAbility> = emptySet()
    ): MovementResult {
        // Check if target is in bounds
        if (!tileMap.isInBounds(toX, toY)) {
            return MovementResult.Blocked(BlockReason.OUT_OF_BOUNDS)
        }

        val targetTile = tileMap.getTile(toX, toY)
            ?: return MovementResult.Blocked(BlockReason.OUT_OF_BOUNDS)

        // Check for NPC collision
        val npcAtTarget = npcs.find { it.position.x == toX && it.position.y == toY }
        if (npcAtTarget != null) {
            return MovementResult.BlockedByNPC(npcAtTarget)
        }

        // Check basic walkability
        if (!targetTile.isWalkable()) {
            // Check if player has ability to traverse
            val requiredAbility = targetTile.getRequiredAbility()
            if (requiredAbility != null && playerAbilities.contains(requiredAbility)) {
                return MovementResult.Success(targetTile)
            }

            return when (targetTile.type) {
                TileType.WATER -> MovementResult.Blocked(BlockReason.REQUIRES_SURF)
                TileType.CUT_TREE -> MovementResult.Blocked(BlockReason.REQUIRES_CUT)
                TileType.ROCK_SMASH -> MovementResult.Blocked(BlockReason.REQUIRES_ROCK_SMASH)
                TileType.STRENGTH_ROCK -> MovementResult.Blocked(BlockReason.REQUIRES_STRENGTH)
                TileType.WALL -> MovementResult.Blocked(BlockReason.SOLID_WALL)
                TileType.COUNTER -> MovementResult.Blocked(BlockReason.SOLID_OBJECT)
                TileType.SIGN -> MovementResult.Blocked(BlockReason.INTERACTABLE_OBJECT)
                TileType.LAVA -> MovementResult.Blocked(BlockReason.DANGEROUS)
                else -> MovementResult.Blocked(BlockReason.IMPASSABLE)
            }
        }

        // Handle special tile types
        return when (targetTile.type) {
            TileType.LEDGE -> handleLedgeMovement(fromX, fromY, toX, toY, targetTile)
            TileType.ICE -> MovementResult.Slide(targetTile, getSlideDirection(fromX, fromY, toX, toY))
            TileType.WARP -> MovementResult.Warp(targetTile, targetTile.warpDestination)
            TileType.DOOR, TileType.STAIRS_UP, TileType.STAIRS_DOWN ->
                MovementResult.Transition(targetTile)
            else -> MovementResult.Success(targetTile)
        }
    }

    /**
     * Handle ledge movement (can only jump down, not up)
     */
    private fun handleLedgeMovement(
        fromX: Int,
        fromY: Int,
        toX: Int,
        toY: Int,
        targetTile: Tile
    ): MovementResult {
        // Ledges can only be traversed going down (increasing Y)
        return if (toY > fromY) {
            MovementResult.Jump(targetTile)
        } else {
            MovementResult.Blocked(BlockReason.LEDGE_WRONG_DIRECTION)
        }
    }

    /**
     * Get direction for ice sliding
     */
    private fun getSlideDirection(fromX: Int, fromY: Int, toX: Int, toY: Int): Direction {
        return when {
            toX > fromX -> Direction.RIGHT
            toX < fromX -> Direction.LEFT
            toY > fromY -> Direction.DOWN
            else -> Direction.UP
        }
    }

    /**
     * Calculate ice slide destination
     */
    fun calculateSlideDestination(
        startX: Int,
        startY: Int,
        direction: Direction,
        tileMap: TileMap,
        npcs: List<NPC>
    ): Position {
        var currentX = startX
        var currentY = startY

        while (true) {
            val nextX = currentX + direction.deltaX()
            val nextY = currentY + direction.deltaY()

            val nextTile = tileMap.getTile(nextX, nextY) ?: break

            // Stop if hit a non-ice tile or obstacle
            if (nextTile.type != TileType.ICE || !nextTile.isWalkable()) break
            if (npcs.any { it.position.x == nextX && it.position.y == nextY }) break

            currentX = nextX
            currentY = nextY
        }

        return Position(currentX, currentY)
    }

    /**
     * Check if player can interact with tile in front of them
     */
    fun getInteractableTile(
        playerX: Int,
        playerY: Int,
        facingDirection: Direction,
        tileMap: TileMap
    ): Tile? {
        val targetX = playerX + facingDirection.deltaX()
        val targetY = playerY + facingDirection.deltaY()

        return tileMap.getTile(targetX, targetY)?.takeIf { it.isInteractable() }
    }

    /**
     * Check for NPC in front of player for interaction
     */
    fun getInteractableNPC(
        playerX: Int,
        playerY: Int,
        facingDirection: Direction,
        npcs: List<NPC>
    ): NPC? {
        val targetX = playerX + facingDirection.deltaX()
        val targetY = playerY + facingDirection.deltaY()

        return npcs.find {
            it.position.x == targetX &&
            it.position.y == targetY &&
            it.isInteractable
        }
    }

    /**
     * Check if moving a strength rock is possible
     */
    fun canPushRock(
        rockX: Int,
        rockY: Int,
        direction: Direction,
        tileMap: TileMap,
        npcs: List<NPC>
    ): Boolean {
        val destX = rockX + direction.deltaX()
        val destY = rockY + direction.deltaY()

        if (!tileMap.isInBounds(destX, destY)) return false

        val destTile = tileMap.getTile(destX, destY) ?: return false

        // Can push onto ground, water (falls in), or specific tile types
        val validDestination = destTile.type in listOf(
            TileType.GROUND,
            TileType.PATH,
            TileType.WATER  // Creates bridge
        )

        // Check no NPC blocking
        val npcBlocking = npcs.any { it.position.x == destX && it.position.y == destY }

        return validDestination && !npcBlocking
    }

    /**
     * Get all tiles within a certain range (for abilities, etc.)
     */
    fun getTilesInRange(
        centerX: Int,
        centerY: Int,
        range: Int,
        tileMap: TileMap
    ): List<Tile> {
        val tiles = mutableListOf<Tile>()
        for (dy in -range..range) {
            for (dx in -range..range) {
                if (kotlin.math.abs(dx) + kotlin.math.abs(dy) <= range) {
                    tileMap.getTile(centerX + dx, centerY + dy)?.let { tiles.add(it) }
                }
            }
        }
        return tiles
    }

    /**
     * Check line of sight between two points (for trainer battles)
     */
    fun hasLineOfSight(
        fromX: Int,
        fromY: Int,
        toX: Int,
        toY: Int,
        direction: Direction,
        maxDistance: Int,
        tileMap: TileMap,
        npcs: List<NPC>
    ): Boolean {
        // Must be in the same row/column based on direction
        when (direction) {
            Direction.UP -> if (fromX != toX || toY >= fromY) return false
            Direction.DOWN -> if (fromX != toX || toY <= fromY) return false
            Direction.LEFT -> if (fromY != toY || toX >= fromX) return false
            Direction.RIGHT -> if (fromY != toY || toX <= fromX) return false
        }

        // Check distance
        val distance = kotlin.math.abs(toX - fromX) + kotlin.math.abs(toY - fromY)
        if (distance > maxDistance) return false

        // Check for obstacles between
        var checkX = fromX
        var checkY = fromY

        repeat(distance) {
            checkX += direction.deltaX()
            checkY += direction.deltaY()

            // If we reached the target, line of sight is clear
            if (checkX == toX && checkY == toY) return true

            // Check for blocking tile
            val tile = tileMap.getTile(checkX, checkY)
            if (tile == null || !tile.isWalkable()) return false

            // Check for blocking NPC
            if (npcs.any { it.position.x == checkX && it.position.y == checkY }) return false
        }

        return true
    }
}

/**
 * Result of a movement check
 */
sealed class MovementResult {
    data class Success(val tile: Tile) : MovementResult()
    data class Blocked(val reason: BlockReason) : MovementResult()
    data class BlockedByNPC(val npc: NPC) : MovementResult()
    data class Slide(val tile: Tile, val slideDirection: Direction) : MovementResult()
    data class Jump(val tile: Tile) : MovementResult()
    data class Transition(val tile: Tile) : MovementResult()
    data class Warp(val tile: Tile, val destination: WarpDestination?) : MovementResult()
}

/**
 * Reasons why movement might be blocked
 */
enum class BlockReason {
    OUT_OF_BOUNDS,
    SOLID_WALL,
    SOLID_OBJECT,
    INTERACTABLE_OBJECT,
    REQUIRES_SURF,
    REQUIRES_CUT,
    REQUIRES_ROCK_SMASH,
    REQUIRES_STRENGTH,
    LEDGE_WRONG_DIRECTION,
    DANGEROUS,
    IMPASSABLE
}

/**
 * Extension function to get delta X/Y for directions
 */
fun Direction.deltaX(): Int = when (this) {
    Direction.LEFT -> -1
    Direction.RIGHT -> 1
    else -> 0
}

fun Direction.deltaY(): Int = when (this) {
    Direction.UP -> -1
    Direction.DOWN -> 1
    else -> 0
}
