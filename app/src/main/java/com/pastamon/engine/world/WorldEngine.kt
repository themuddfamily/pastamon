package com.pastamon.engine.world

import com.pastamon.domain.model.world.Direction
import com.pastamon.domain.model.world.EncounterEntry
import com.pastamon.domain.model.world.EventTrigger
import com.pastamon.domain.model.world.Location
import com.pastamon.domain.model.world.NPC
import com.pastamon.domain.model.world.Position
import com.pastamon.domain.model.world.Region
import com.pastamon.domain.model.world.TileType
import com.pastamon.domain.model.world.Weather

/**
 * Main class managing the overworld.
 * Coordinates all world systems: maps, NPCs, encounters, events, and time.
 */
class WorldEngine {

    // Sub-systems
    private val collisionSystem = CollisionSystem()
    private val npcController = NPCController(collisionSystem)
    private val timeOfDaySystem = TimeOfDaySystem()
    private val wildEncounterSystem = WildEncounterSystem(timeOfDaySystem)
    private val eventTriggerSystem = EventTriggerSystem()
    private val tileMapRenderer = TileMapRenderer()

    // Current world state
    private var currentRegion: Region? = null
    private var currentLocation: Location? = null
    private var currentTileMap: TileMap? = null

    // Player state
    private var playerPosition = Position(0, 0)
    private var playerDirection = Direction.DOWN
    private var playerAbilities = mutableSetOf<TraversalAbility>()
    private var isPlayerMoving = false

    // Loaded regions cache
    private val loadedRegions = mutableMapOf<String, Region>()
    private val loadedLocations = mutableMapOf<String, Location>()

    // Callbacks for game events
    var onEncounter: ((EncounterResult.WildEncounter) -> Unit)? = null
    var onEventTriggered: ((EventExecutionResult) -> Unit)? = null
    var onNPCInteraction: ((InteractionResult) -> Unit)? = null
    var onAreaTransition: ((String, Position) -> Unit)? = null
    var onTrainerSpotted: ((NPC) -> Unit)? = null

    /**
     * Initialize the world engine with starting location
     */
    fun initialize(startingLocation: Location, startPosition: Position) {
        loadLocation(startingLocation)
        playerPosition = startPosition
        playerDirection = Direction.DOWN

        // Check for enter area events
        val enterEvents = eventTriggerSystem.checkEnterAreaTriggers(startingLocation)
        processEvents(enterEvents)
    }

    /**
     * Load a location into the engine
     */
    fun loadLocation(location: Location) {
        // Unload previous location
        currentLocation?.let { old ->
            val exitEvents = eventTriggerSystem.checkExitAreaTriggers(old)
            processEvents(exitEvents)
        }

        currentLocation = location
        currentTileMap = TileMap.fromTileMapData(location.mapData)
        loadedLocations[location.id] = location

        // Reset NPC states for new area
        npcController.resetStates()

        // Reset encounter tracking
        wildEncounterSystem.resetSteps()

        // Check enter area events
        val enterEvents = eventTriggerSystem.checkEnterAreaTriggers(location)
        processEvents(enterEvents)
    }

    /**
     * Load a region
     */
    fun loadRegion(region: Region) {
        currentRegion = region
        loadedRegions[region.id] = region
    }

    /**
     * Unload a location to free memory
     */
    fun unloadLocation(locationId: String) {
        loadedLocations.remove(locationId)
    }

    /**
     * Move player in a direction
     */
    fun movePlayer(direction: Direction): MoveResult {
        val tileMap = currentTileMap ?: return MoveResult.Error("No map loaded")
        val location = currentLocation ?: return MoveResult.Error("No location loaded")

        // Update facing direction regardless of movement
        playerDirection = direction

        // Calculate target position
        val targetX = playerPosition.x + direction.deltaX()
        val targetY = playerPosition.y + direction.deltaY()

        // Check movement with collision system
        val moveResult = collisionSystem.canMoveTo(
            playerPosition.x,
            playerPosition.y,
            targetX,
            targetY,
            tileMap,
            location.npcs,
            playerAbilities
        )

        return when (moveResult) {
            is MovementResult.Success -> {
                executeMove(targetX, targetY, moveResult.tile, location)
            }

            is MovementResult.Blocked -> {
                MoveResult.Blocked(moveResult.reason)
            }

            is MovementResult.BlockedByNPC -> {
                MoveResult.BlockedByNPC(moveResult.npc)
            }

            is MovementResult.Slide -> {
                // Calculate slide destination
                val slideDestination = collisionSystem.calculateSlideDestination(
                    targetX, targetY, moveResult.slideDirection, tileMap, location.npcs
                )
                executeMove(slideDestination.x, slideDestination.y, moveResult.tile, location)
            }

            is MovementResult.Jump -> {
                // Jump over ledge
                val landingY = targetY + 1
                if (tileMap.isWalkable(targetX, landingY)) {
                    playerPosition = Position(targetX, landingY)
                    MoveResult.Jumped
                } else {
                    MoveResult.Blocked(BlockReason.IMPASSABLE)
                }
            }

            is MovementResult.Transition -> {
                handleTransition(moveResult.tile, location)
            }

            is MovementResult.Warp -> {
                handleWarp(moveResult.destination)
            }
        }
    }

    /**
     * Execute a successful move
     */
    private fun executeMove(
        targetX: Int,
        targetY: Int,
        tile: Tile,
        location: Location
    ): MoveResult {
        playerPosition = Position(targetX, targetY)
        isPlayerMoving = true

        // Check for step triggers
        val stepEvents = eventTriggerSystem.checkStepTriggers(playerPosition, location)
        processEvents(stepEvents)

        // Check for wild encounters
        val encounterResult = wildEncounterSystem.checkForEncounter(tile, location)
        if (encounterResult is EncounterResult.WildEncounter) {
            onEncounter?.invoke(encounterResult)
            return MoveResult.Encounter(encounterResult)
        }

        isPlayerMoving = false
        return MoveResult.Success
    }

    /**
     * Handle area transition (doors, stairs, etc.)
     */
    private fun handleTransition(tile: Tile, location: Location): MoveResult {
        val destination = tile.warpDestination
        return if (destination != null) {
            onAreaTransition?.invoke(destination.locationId, Position(destination.x, destination.y))
            MoveResult.Transition(destination.locationId, destination.x, destination.y)
        } else {
            MoveResult.Error("Transition tile has no destination")
        }
    }

    /**
     * Handle warp tile
     */
    private fun handleWarp(destination: WarpDestination?): MoveResult {
        return if (destination != null) {
            onAreaTransition?.invoke(destination.locationId, Position(destination.x, destination.y))
            MoveResult.Transition(destination.locationId, destination.x, destination.y)
        } else {
            MoveResult.Error("Warp tile has no destination")
        }
    }

    /**
     * Player interacts with what's in front of them
     */
    fun interact(): InteractResult {
        val tileMap = currentTileMap ?: return InteractResult.Nothing
        val location = currentLocation ?: return InteractResult.Nothing

        // Check for NPC in front
        val npc = collisionSystem.getInteractableNPC(
            playerPosition.x,
            playerPosition.y,
            playerDirection,
            location.npcs
        )

        if (npc != null) {
            val result = npcController.interact(npc, playerPosition)
            onNPCInteraction?.invoke(result)
            return InteractResult.NPCInteraction(result)
        }

        // Check for interactable tile
        val tile = collisionSystem.getInteractableTile(
            playerPosition.x,
            playerPosition.y,
            playerDirection,
            tileMap
        )

        if (tile != null) {
            // Check for interact events at this position
            val targetPos = Position(
                playerPosition.x + playerDirection.deltaX(),
                playerPosition.y + playerDirection.deltaY()
            )
            val interactEvents = eventTriggerSystem.checkInteractTriggers(targetPos, location)
            if (interactEvents.isNotEmpty()) {
                processEvents(interactEvents)
                return InteractResult.EventTriggered
            }

            // Handle sign reading
            if (tile.type == TileType.SIGN) {
                return InteractResult.ReadSign("...")
            }
        }

        return InteractResult.Nothing
    }

    /**
     * Process event triggers
     */
    private fun processEvents(events: List<EventTrigger>) {
        for (event in events) {
            val result = eventTriggerSystem.triggerEvent(event)
            onEventTriggered?.invoke(result)
        }
    }

    /**
     * Update world state (called every frame)
     */
    fun update(deltaTime: Long) {
        val location = currentLocation ?: return
        val tileMap = currentTileMap ?: return

        // Update NPCs
        val npcResults = npcController.updateNPCs(
            location.npcs,
            tileMap,
            playerPosition,
            deltaTime
        )

        // Handle trainer spotted
        for (result in npcResults) {
            if (result is NPCUpdateResult.TrainerSpotted) {
                onTrainerSpotted?.invoke(result.npc)
            }
        }

        // Process queued events
        eventTriggerSystem.processQueue()
    }

    /**
     * Teleport player to a new position
     */
    fun teleportPlayer(x: Int, y: Int) {
        playerPosition = Position(x, y)
    }

    /**
     * Teleport player to a new location
     */
    fun teleportToLocation(location: Location, x: Int, y: Int) {
        loadLocation(location)
        teleportPlayer(x, y)
    }

    /**
     * Grant player a traversal ability
     */
    fun grantAbility(ability: TraversalAbility) {
        playerAbilities.add(ability)
    }

    /**
     * Check if player has an ability
     */
    fun hasAbility(ability: TraversalAbility): Boolean {
        return playerAbilities.contains(ability)
    }

    /**
     * Apply repel effect
     */
    fun useRepel(steps: Int) {
        wildEncounterSystem.applyRepel(steps)
    }

    /**
     * Get current player position
     */
    fun getPlayerPosition(): Position = playerPosition

    /**
     * Get current player direction
     */
    fun getPlayerDirection(): Direction = playerDirection

    /**
     * Get current location
     */
    fun getCurrentLocation(): Location? = currentLocation

    /**
     * Get current region
     */
    fun getCurrentRegion(): Region? = currentRegion

    /**
     * Get current tile map
     */
    fun getCurrentTileMap(): TileMap? = currentTileMap

    /**
     * Get current weather
     */
    fun getCurrentWeather(): Weather {
        return currentTileMap?.metadata?.weather ?: Weather.CLEAR
    }

    /**
     * Get time of day system
     */
    fun getTimeOfDaySystem(): TimeOfDaySystem = timeOfDaySystem

    /**
     * Get wild encounter system
     */
    fun getWildEncounterSystem(): WildEncounterSystem = wildEncounterSystem

    /**
     * Get event trigger system
     */
    fun getEventTriggerSystem(): EventTriggerSystem = eventTriggerSystem

    /**
     * Get NPC controller
     */
    fun getNPCController(): NPCController = npcController

    /**
     * Get collision system
     */
    fun getCollisionSystem(): CollisionSystem = collisionSystem

    /**
     * Get renderer
     */
    fun getRenderer(): TileMapRenderer = tileMapRenderer

    /**
     * Get all NPC states for rendering
     */
    fun getNPCStates(): Map<String, NPCState> {
        return npcController.saveState()
    }

    /**
     * Save world state
     */
    fun saveState(): WorldEngineState {
        return WorldEngineState(
            currentLocationId = currentLocation?.id,
            currentRegionId = currentRegion?.id,
            playerPosition = playerPosition,
            playerDirection = playerDirection,
            playerAbilities = playerAbilities.toSet(),
            npcStates = npcController.saveState(),
            defeatedTrainers = npcController.saveState().keys.filter {
                npcController.isTrainerDefeated(it)
            }.toSet(),
            eventState = eventTriggerSystem.saveState(),
            repelSteps = wildEncounterSystem.getRepelStepsRemaining()
        )
    }

    /**
     * Load world state
     */
    fun loadState(state: WorldEngineState, locationProvider: (String) -> Location?) {
        state.currentLocationId?.let { locationId ->
            locationProvider(locationId)?.let { location ->
                loadLocation(location)
            }
        }

        playerPosition = state.playerPosition
        playerDirection = state.playerDirection
        playerAbilities.clear()
        playerAbilities.addAll(state.playerAbilities)

        npcController.loadState(state.npcStates, state.defeatedTrainers)
        eventTriggerSystem.loadState(state.eventState)

        if (state.repelSteps > 0) {
            wildEncounterSystem.applyRepel(state.repelSteps)
        }
    }
}

/**
 * Result of a move attempt
 */
sealed class MoveResult {
    object Success : MoveResult()
    object Jumped : MoveResult()
    data class Blocked(val reason: BlockReason) : MoveResult()
    data class BlockedByNPC(val npc: NPC) : MoveResult()
    data class Encounter(val encounter: EncounterResult.WildEncounter) : MoveResult()
    data class Transition(val locationId: String, val x: Int, val y: Int) : MoveResult()
    data class Error(val message: String) : MoveResult()
}

/**
 * Result of an interact attempt
 */
sealed class InteractResult {
    object Nothing : InteractResult()
    object EventTriggered : InteractResult()
    data class NPCInteraction(val result: InteractionResult) : InteractResult()
    data class ReadSign(val text: String) : InteractResult()
    data class PickupItem(val itemId: String) : InteractResult()
}

/**
 * Saved state of the world engine
 */
data class WorldEngineState(
    val currentLocationId: String?,
    val currentRegionId: String?,
    val playerPosition: Position,
    val playerDirection: Direction,
    val playerAbilities: Set<TraversalAbility>,
    val npcStates: Map<String, NPCState>,
    val defeatedTrainers: Set<String>,
    val eventState: EventSystemState,
    val repelSteps: Int
)
