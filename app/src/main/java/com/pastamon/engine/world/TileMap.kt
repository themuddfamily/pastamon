package com.pastamon.engine.world

import com.pastamon.domain.model.world.MapMetadata
import com.pastamon.domain.model.world.Position
import com.pastamon.domain.model.world.TileMapData
import com.pastamon.domain.model.world.TileType
import com.pastamon.domain.model.world.Weather

/**
 * Data structure for tile-based maps.
 * Manages a 2D array of tiles with their properties.
 */
class TileMap(
    val width: Int,
    val height: Int,
    val metadata: MapMetadata
) {
    // 2D array of tiles
    private val tiles: Array<Array<Tile>> = Array(height) { y ->
        Array(width) { x ->
            Tile(TileType.GROUND, x, y)
        }
    }

    /**
     * Get tile at specific coordinates
     */
    fun getTile(x: Int, y: Int): Tile? {
        if (x < 0 || x >= width || y < 0 || y >= height) return null
        return tiles[y][x]
    }

    /**
     * Set tile at specific coordinates
     */
    fun setTile(x: Int, y: Int, tile: Tile) {
        if (x < 0 || x >= width || y < 0 || y >= height) return
        tiles[y][x] = tile
    }

    /**
     * Set tile type at specific coordinates
     */
    fun setTileType(x: Int, y: Int, type: TileType) {
        getTile(x, y)?.let { oldTile ->
            tiles[y][x] = oldTile.copy(
                type = type,
                encounterRate = getDefaultEncounterRate(type)
            )
        }
    }

    /**
     * Check if coordinates are within map bounds
     */
    fun isInBounds(x: Int, y: Int): Boolean {
        return x >= 0 && x < width && y >= 0 && y < height
    }

    /**
     * Check if a tile is walkable
     */
    fun isWalkable(x: Int, y: Int): Boolean {
        return getTile(x, y)?.isWalkable() ?: false
    }

    /**
     * Check if a tile can trigger encounters
     */
    fun canTriggerEncounter(x: Int, y: Int): Boolean {
        return getTile(x, y)?.canTriggerEncounter() ?: false
    }

    /**
     * Get encounter rate modifier for a tile
     */
    fun getEncounterRate(x: Int, y: Int): Float {
        return getTile(x, y)?.encounterRate ?: 0f
    }

    /**
     * Fill a rectangular region with a tile type
     */
    fun fillRect(startX: Int, startY: Int, endX: Int, endY: Int, type: TileType) {
        for (y in startY..endY) {
            for (x in startX..endX) {
                setTileType(x, y, type)
            }
        }
    }

    /**
     * Convert to serializable data format
     */
    fun toTileMapData(): TileMapData {
        val tileTypes = tiles.map { row ->
            row.map { it.type }
        }
        return TileMapData(width, height, tileTypes, metadata)
    }

    companion object {
        /**
         * Create TileMap from serialized data
         */
        fun fromTileMapData(data: TileMapData): TileMap {
            val map = TileMap(data.width, data.height, data.metadata)
            data.tiles.forEachIndexed { y, row ->
                row.forEachIndexed { x, type ->
                    map.setTile(x, y, Tile(type, x, y))
                }
            }
            return map
        }

        /**
         * Create an empty map with default ground tiles
         */
        fun createEmpty(width: Int, height: Int, name: String): TileMap {
            return TileMap(
                width = width,
                height = height,
                metadata = MapMetadata(
                    name = name,
                    musicTrack = "default_overworld",
                    weather = Weather.CLEAR
                )
            )
        }
    }
}

/**
 * Represents a single tile in the map
 */
data class Tile(
    val type: TileType,
    val x: Int,
    val y: Int,
    val encounterRate: Float = getDefaultEncounterRate(type),
    val eventTriggerId: String? = null,
    val warpDestination: WarpDestination? = null,
    val customProperties: Map<String, Any> = emptyMap()
) {
    /**
     * Check if this tile can be walked on
     */
    fun isWalkable(): Boolean = when (type) {
        TileType.GROUND -> true
        TileType.GRASS -> true
        TileType.PATH -> true
        TileType.DOOR -> true
        TileType.BRIDGE -> true
        TileType.SAND -> true
        TileType.SNOW -> true
        TileType.ICE -> true
        TileType.WARP -> true
        TileType.STAIRS_UP -> true
        TileType.STAIRS_DOWN -> true
        TileType.HIDDEN_ITEM -> true
        TileType.WATER -> false     // Needs Surf
        TileType.WALL -> false
        TileType.LAVA -> false
        TileType.COUNTER -> false
        TileType.SIGN -> false      // Can interact, not walk through
        TileType.LEDGE -> true      // One-way only
        TileType.CUT_TREE -> false  // Needs Cut
        TileType.ROCK_SMASH -> false // Needs Rock Smash
        TileType.STRENGTH_ROCK -> false // Needs Strength
    }

    /**
     * Check if this tile requires a special ability to traverse
     */
    fun getRequiredAbility(): TraversalAbility? = when (type) {
        TileType.WATER -> TraversalAbility.SURF
        TileType.CUT_TREE -> TraversalAbility.CUT
        TileType.ROCK_SMASH -> TraversalAbility.ROCK_SMASH
        TileType.STRENGTH_ROCK -> TraversalAbility.STRENGTH
        else -> null
    }

    /**
     * Check if this tile can trigger random encounters
     */
    fun canTriggerEncounter(): Boolean = when (type) {
        TileType.GRASS -> true
        TileType.WATER -> true      // Surf encounters
        else -> false
    }

    /**
     * Check if this tile triggers an area transition
     */
    fun isTransitionTile(): Boolean = when (type) {
        TileType.DOOR -> true
        TileType.STAIRS_UP -> true
        TileType.STAIRS_DOWN -> true
        TileType.WARP -> true
        else -> false
    }

    /**
     * Check if this tile can be interacted with
     */
    fun isInteractable(): Boolean = when (type) {
        TileType.SIGN -> true
        TileType.COUNTER -> true
        TileType.DOOR -> true
        TileType.HIDDEN_ITEM -> true
        else -> eventTriggerId != null
    }

    /**
     * Get movement cost for pathfinding
     */
    fun getMovementCost(): Int = when (type) {
        TileType.ICE -> 1       // Slides, so fast
        TileType.SAND -> 2      // Slower movement
        TileType.SNOW -> 2      // Slower movement
        TileType.GRASS -> 1
        else -> 1
    }
}

/**
 * Abilities required to traverse certain tiles
 */
enum class TraversalAbility {
    SURF,
    CUT,
    ROCK_SMASH,
    STRENGTH,
    WATERFALL,
    DIVE
}

/**
 * Destination for warp tiles
 */
data class WarpDestination(
    val locationId: String,
    val x: Int,
    val y: Int
)

/**
 * Get default encounter rate for a tile type
 */
private fun getDefaultEncounterRate(type: TileType): Float = when (type) {
    TileType.GRASS -> 0.1f      // 10% base chance per step
    TileType.WATER -> 0.05f     // 5% base chance for water
    else -> 0f
}
