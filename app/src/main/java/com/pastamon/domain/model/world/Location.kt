package com.pastamon.domain.model.world

/**
 * Represents a specific location within a region.
 * Contains all data needed to render and interact with the area.
 *
 * @property id Unique identifier for the location
 * @property name Display name of the location
 * @property regionId ID of the parent region
 * @property mapData The tile map data for this location
 * @property encounterTable List of possible wild encounters
 * @property npcs NPCs present in this location
 * @property events Event triggers in this location
 */
data class Location(
    val id: String,
    val name: String,
    val regionId: String,
    val mapData: TileMapData,
    val encounterTable: List<EncounterEntry>,
    val npcs: List<NPC>,
    val events: List<EventTrigger>
) {
    /**
     * Get all encounters available during a specific meal period
     */
    fun getEncountersForMealPeriod(mealPeriod: MealPeriod): List<EncounterEntry> {
        return encounterTable.filter { entry ->
            entry.mealPeriods.isEmpty() || entry.mealPeriods.contains(mealPeriod)
        }
    }

    /**
     * Find NPC at a specific position
     */
    fun getNpcAt(x: Int, y: Int): NPC? {
        return npcs.find { it.position.x == x && it.position.y == y }
    }

    /**
     * Get events that can trigger at a specific position
     */
    fun getEventsAt(x: Int, y: Int): List<EventTrigger> {
        return events.filter { it.triggerPosition?.x == x && it.triggerPosition?.y == y }
    }
}

/**
 * Simplified tile map data for serialization
 */
data class TileMapData(
    val width: Int,
    val height: Int,
    val tiles: List<List<TileType>>,
    val metadata: MapMetadata
)

/**
 * Types of tiles in the game world
 */
enum class TileType {
    GROUND,         // Basic walkable ground
    WATER,          // Water - not walkable without surf
    WALL,           // Solid wall - not walkable
    GRASS,          // Tall grass - encounter zone
    DOOR,           // Door - transition trigger
    STAIRS_UP,      // Stairs going up
    STAIRS_DOWN,    // Stairs going down
    BRIDGE,         // Bridge over water
    LEDGE,          // One-way jump down
    SAND,           // Beach/desert sand
    SNOW,           // Snowy ground
    ICE,            // Slippery ice
    LAVA,           // Dangerous - damages player
    PATH,           // Marked path/road
    COUNTER,        // Shop/center counter
    SIGN,           // Readable sign
    WARP,           // Teleport tile
    HIDDEN_ITEM,    // Contains hidden item
    CUT_TREE,       // Requires cut to pass
    ROCK_SMASH,     // Requires rock smash
    STRENGTH_ROCK   // Moveable with strength
}

/**
 * Metadata for a map
 */
data class MapMetadata(
    val name: String,
    val musicTrack: String,
    val weather: Weather = Weather.CLEAR,
    val isIndoors: Boolean = false,
    val allowBicycle: Boolean = true,
    val allowFly: Boolean = true,
    val allowDig: Boolean = false
)

/**
 * Weather conditions affecting the map
 */
enum class Weather {
    CLEAR,
    SUNNY,
    RAIN,
    HEAVY_RAIN,
    SNOW,
    HAIL,
    FOG,
    SANDSTORM
}

/**
 * An entry in the encounter table
 */
data class EncounterEntry(
    val pastamonId: String,
    val minLevel: Int,
    val maxLevel: Int,
    val encounterRate: Float,           // Base chance (0.0 - 1.0)
    val mealPeriods: List<MealPeriod> = emptyList(),  // Empty = all periods
    val requiredWeather: Weather? = null,
    val isRare: Boolean = false
)

/**
 * Meal periods that affect gameplay
 */
enum class MealPeriod {
    BREAKFAST,      // 6:00 - 10:00
    BRUNCH,         // 10:00 - 12:00
    LUNCH,          // 12:00 - 14:00
    SIESTA,         // 14:00 - 16:00
    APERITIVO,      // 16:00 - 19:00
    DINNER,         // 19:00 - 22:00
    LATE_NIGHT,     // 22:00 - 00:00
    MIDNIGHT        // 00:00 - 06:00
}

/**
 * NPC data class
 */
data class NPC(
    val id: String,
    val name: String,
    val position: Position,
    val spriteId: String,
    val dialogue: List<String>,
    val trainerInfo: TrainerInfo? = null,
    val patrolPattern: PatrolPattern = PatrolPattern.STAND,
    val patrolPoints: List<Position> = emptyList(),
    val lineOfSight: Int = 0,           // Tiles they can see for trainer battles
    val facingDirection: Direction = Direction.DOWN,
    val giveItem: String? = null,       // Item ID to give player
    val isInteractable: Boolean = true
)

/**
 * Position in the game world
 */
data class Position(
    val x: Int,
    val y: Int
)

/**
 * Direction the character is facing
 */
enum class Direction {
    UP, DOWN, LEFT, RIGHT
}

/**
 * NPC patrol patterns
 */
enum class PatrolPattern {
    STAND,              // Stay in place
    WALK_HORIZONTAL,    // Walk left/right
    WALK_VERTICAL,      // Walk up/down
    WALK_SQUARE,        // Walk in a square
    WANDER,             // Random movement
    FOLLOW_PATH         // Follow specific patrol points
}

/**
 * Trainer battle information
 */
data class TrainerInfo(
    val trainerClass: String,           // "Chef", "Waiter", "Food Critic", etc.
    val team: List<TrainerPastamon>,
    val defeatDialogue: String,
    val rematchable: Boolean = false,
    val prizeItem: String? = null
)

/**
 * A Pastamon in a trainer's team
 */
data class TrainerPastamon(
    val pastamonId: String,
    val level: Int,
    val heldItem: String? = null,
    val moves: List<String>? = null     // Custom moves, null = default
)

/**
 * Event trigger data
 */
data class EventTrigger(
    val id: String,
    val triggerType: TriggerType,
    val triggerPosition: Position? = null,
    val requiredProgress: String? = null,   // Story flag required
    val requiredItem: String? = null,
    val requiredPastamon: String? = null,
    val isOneTime: Boolean = true,
    val eventAction: EventAction
)

/**
 * Types of event triggers
 */
enum class TriggerType {
    STEP_ON,            // Player walks on tile
    INTERACT,           // Player presses action button
    ENTER_AREA,         // Player enters the map
    EXIT_AREA,          // Player leaves the map
    PROGRESS,           // Story progress reached
    ITEM_USE,           // Player uses specific item
    PASTAMON_PRESENT    // Player has specific Pastamon
}

/**
 * Actions that can be triggered by events
 */
sealed class EventAction {
    data class ShowDialogue(val lines: List<String>) : EventAction()
    data class GiveItem(val itemId: String, val quantity: Int = 1) : EventAction()
    data class GivePastamon(val pastamonId: String, val level: Int) : EventAction()
    data class StartBattle(val trainerId: String) : EventAction()
    data class WarpTo(val locationId: String, val x: Int, val y: Int) : EventAction()
    data class SetFlag(val flagId: String, val value: Boolean = true) : EventAction()
    data class PlaySound(val soundId: String) : EventAction()
    data class PlayMusic(val musicId: String) : EventAction()
    data class HealTeam(val message: String) : EventAction()
    data class RunScript(val scriptId: String) : EventAction()
    data class Sequence(val actions: List<EventAction>) : EventAction()
}
