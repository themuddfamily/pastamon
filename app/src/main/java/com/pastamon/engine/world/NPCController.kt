package com.pastamon.engine.world

import com.pastamon.domain.model.world.Direction
import com.pastamon.domain.model.world.NPC
import com.pastamon.domain.model.world.PatrolPattern
import com.pastamon.domain.model.world.Position
import kotlin.random.Random

/**
 * Manages NPC behavior including movement, line of sight, and interactions.
 */
class NPCController(
    private val collisionSystem: CollisionSystem
) {
    // Track NPC states
    private val npcStates = mutableMapOf<String, NPCState>()

    // Track which NPCs have been defeated (for trainers)
    private val defeatedTrainers = mutableSetOf<String>()

    /**
     * Initialize or get state for an NPC
     */
    fun getOrCreateState(npc: NPC): NPCState {
        return npcStates.getOrPut(npc.id) {
            NPCState(
                currentPosition = npc.position,
                facingDirection = npc.facingDirection,
                patrolIndex = 0,
                movingForward = true,
                lastMoveTime = 0L,
                isMoving = false,
                dialogueIndex = 0,
                hasGivenItem = false
            )
        }
    }

    /**
     * Update all NPCs in the current area
     */
    fun updateNPCs(
        npcs: List<NPC>,
        tileMap: TileMap,
        playerPosition: Position,
        deltaTime: Long
    ): List<NPCUpdateResult> {
        val results = mutableListOf<NPCUpdateResult>()

        for (npc in npcs) {
            val state = getOrCreateState(npc)

            // Skip if NPC is currently in an interaction
            if (state.isInteracting) continue

            // Check line of sight for trainers
            if (npc.trainerInfo != null && npc.lineOfSight > 0) {
                if (!isTrainerDefeated(npc.id)) {
                    val canSeePlayer = checkLineOfSight(
                        npc, state, playerPosition, tileMap, npcs
                    )
                    if (canSeePlayer) {
                        results.add(NPCUpdateResult.TrainerSpotted(npc, state))
                        continue
                    }
                }
            }

            // Handle patrol movement
            val moveResult = updatePatrol(npc, state, tileMap, npcs, deltaTime)
            if (moveResult != null) {
                results.add(moveResult)
            }
        }

        return results
    }

    /**
     * Check if a trainer NPC can see the player
     */
    private fun checkLineOfSight(
        npc: NPC,
        state: NPCState,
        playerPosition: Position,
        tileMap: TileMap,
        allNpcs: List<NPC>
    ): Boolean {
        return collisionSystem.hasLineOfSight(
            fromX = state.currentPosition.x,
            fromY = state.currentPosition.y,
            toX = playerPosition.x,
            toY = playerPosition.y,
            direction = state.facingDirection,
            maxDistance = npc.lineOfSight,
            tileMap = tileMap,
            npcs = allNpcs.filter { it.id != npc.id }
        )
    }

    /**
     * Update NPC patrol movement
     */
    private fun updatePatrol(
        npc: NPC,
        state: NPCState,
        tileMap: TileMap,
        allNpcs: List<NPC>,
        deltaTime: Long
    ): NPCUpdateResult? {
        // Check if enough time has passed for next move
        state.lastMoveTime += deltaTime
        if (state.lastMoveTime < NPC_MOVE_INTERVAL) return null
        state.lastMoveTime = 0L

        val newPosition = when (npc.patrolPattern) {
            PatrolPattern.STAND -> null
            PatrolPattern.WALK_HORIZONTAL -> calculateHorizontalPatrol(npc, state)
            PatrolPattern.WALK_VERTICAL -> calculateVerticalPatrol(npc, state)
            PatrolPattern.WALK_SQUARE -> calculateSquarePatrol(npc, state)
            PatrolPattern.WANDER -> calculateWanderMovement(npc, state)
            PatrolPattern.FOLLOW_PATH -> calculatePathPatrol(npc, state)
        }

        if (newPosition != null) {
            // Validate movement
            val canMove = collisionSystem.canMoveTo(
                state.currentPosition.x,
                state.currentPosition.y,
                newPosition.x,
                newPosition.y,
                tileMap,
                allNpcs.filter { it.id != npc.id }
            )

            if (canMove is MovementResult.Success) {
                state.facingDirection = getDirectionTo(state.currentPosition, newPosition)
                state.currentPosition = newPosition
                return NPCUpdateResult.Moved(npc, state.currentPosition)
            }
        }

        return null
    }

    /**
     * Calculate horizontal patrol movement
     */
    private fun calculateHorizontalPatrol(npc: NPC, state: NPCState): Position? {
        val delta = if (state.movingForward) 1 else -1
        val newX = state.currentPosition.x + delta

        // Check bounds based on origin position
        val distanceFromOrigin = newX - npc.position.x
        if (kotlin.math.abs(distanceFromOrigin) > DEFAULT_PATROL_DISTANCE) {
            state.movingForward = !state.movingForward
            state.facingDirection = if (state.movingForward) Direction.RIGHT else Direction.LEFT
            return null
        }

        state.facingDirection = if (delta > 0) Direction.RIGHT else Direction.LEFT
        return Position(newX, state.currentPosition.y)
    }

    /**
     * Calculate vertical patrol movement
     */
    private fun calculateVerticalPatrol(npc: NPC, state: NPCState): Position? {
        val delta = if (state.movingForward) 1 else -1
        val newY = state.currentPosition.y + delta

        val distanceFromOrigin = newY - npc.position.y
        if (kotlin.math.abs(distanceFromOrigin) > DEFAULT_PATROL_DISTANCE) {
            state.movingForward = !state.movingForward
            state.facingDirection = if (state.movingForward) Direction.DOWN else Direction.UP
            return null
        }

        state.facingDirection = if (delta > 0) Direction.DOWN else Direction.UP
        return Position(state.currentPosition.x, newY)
    }

    /**
     * Calculate square patrol movement
     */
    private fun calculateSquarePatrol(npc: NPC, state: NPCState): Position? {
        val directions = listOf(Direction.RIGHT, Direction.DOWN, Direction.LEFT, Direction.UP)
        val currentDir = directions[state.patrolIndex % 4]

        state.patrolSteps++
        if (state.patrolSteps >= DEFAULT_PATROL_DISTANCE) {
            state.patrolSteps = 0
            state.patrolIndex = (state.patrolIndex + 1) % 4
            state.facingDirection = directions[state.patrolIndex % 4]
        }

        state.facingDirection = currentDir
        return Position(
            state.currentPosition.x + currentDir.deltaX(),
            state.currentPosition.y + currentDir.deltaY()
        )
    }

    /**
     * Calculate random wander movement
     */
    private fun calculateWanderMovement(npc: NPC, state: NPCState): Position? {
        // Only move sometimes
        if (Random.nextFloat() > WANDER_MOVE_CHANCE) {
            // Maybe turn instead
            if (Random.nextFloat() < WANDER_TURN_CHANCE) {
                state.facingDirection = Direction.entries.random()
            }
            return null
        }

        val direction = Direction.entries.random()
        state.facingDirection = direction

        val newPos = Position(
            state.currentPosition.x + direction.deltaX(),
            state.currentPosition.y + direction.deltaY()
        )

        // Check if within wander range from origin
        val distanceFromOrigin = kotlin.math.abs(newPos.x - npc.position.x) +
                kotlin.math.abs(newPos.y - npc.position.y)
        if (distanceFromOrigin > DEFAULT_WANDER_RANGE) {
            return null
        }

        return newPos
    }

    /**
     * Calculate path-following patrol movement
     */
    private fun calculatePathPatrol(npc: NPC, state: NPCState): Position? {
        if (npc.patrolPoints.size <= 1) return null

        val targetPoint = npc.patrolPoints[state.patrolIndex]

        // If at target, move to next point
        if (state.currentPosition == targetPoint) {
            if (state.movingForward) {
                state.patrolIndex++
                if (state.patrolIndex >= npc.patrolPoints.size) {
                    state.patrolIndex = npc.patrolPoints.size - 2
                    state.movingForward = false
                }
            } else {
                state.patrolIndex--
                if (state.patrolIndex < 0) {
                    state.patrolIndex = 1
                    state.movingForward = true
                }
            }
            return null
        }

        // Move toward target
        val dx = targetPoint.x - state.currentPosition.x
        val dy = targetPoint.y - state.currentPosition.y

        return if (kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
            state.facingDirection = if (dx > 0) Direction.RIGHT else Direction.LEFT
            Position(state.currentPosition.x + dx.coerceIn(-1, 1), state.currentPosition.y)
        } else {
            state.facingDirection = if (dy > 0) Direction.DOWN else Direction.UP
            Position(state.currentPosition.x, state.currentPosition.y + dy.coerceIn(-1, 1))
        }
    }

    /**
     * Get direction from one position to another
     */
    private fun getDirectionTo(from: Position, to: Position): Direction {
        val dx = to.x - from.x
        val dy = to.y - from.y
        return when {
            dx > 0 -> Direction.RIGHT
            dx < 0 -> Direction.LEFT
            dy > 0 -> Direction.DOWN
            else -> Direction.UP
        }
    }

    /**
     * Handle player interacting with an NPC
     */
    fun interact(npc: NPC, playerPosition: Position): InteractionResult {
        val state = getOrCreateState(npc)

        // Face the player
        state.facingDirection = getDirectionTo(state.currentPosition, playerPosition)
        state.isInteracting = true

        // Check if this is a trainer battle
        if (npc.trainerInfo != null && !isTrainerDefeated(npc.id)) {
            return InteractionResult.TrainerBattle(npc, npc.trainerInfo)
        }

        // Check if NPC gives an item (one time only)
        if (npc.giveItem != null && !state.hasGivenItem) {
            state.hasGivenItem = true
            return InteractionResult.GiveItem(npc, npc.giveItem)
        }

        // Regular dialogue
        val dialogue = if (npc.dialogue.isNotEmpty()) {
            val line = npc.dialogue[state.dialogueIndex % npc.dialogue.size]
            state.dialogueIndex = (state.dialogueIndex + 1) % npc.dialogue.size
            line
        } else {
            "..."
        }

        // If defeated trainer, show defeat dialogue
        if (npc.trainerInfo != null && isTrainerDefeated(npc.id)) {
            return InteractionResult.Dialogue(npc, npc.trainerInfo.defeatDialogue)
        }

        return InteractionResult.Dialogue(npc, dialogue)
    }

    /**
     * End interaction with NPC
     */
    fun endInteraction(npc: NPC) {
        npcStates[npc.id]?.isInteracting = false
    }

    /**
     * Mark a trainer as defeated
     */
    fun defeatTrainer(trainerId: String) {
        defeatedTrainers.add(trainerId)
    }

    /**
     * Check if a trainer has been defeated
     */
    fun isTrainerDefeated(trainerId: String): Boolean {
        return defeatedTrainers.contains(trainerId)
    }

    fun getDefeatedTrainers(): Set<String> = defeatedTrainers.toSet()

    /**
     * Get current position of an NPC
     */
    fun getNPCPosition(npcId: String): Position? {
        return npcStates[npcId]?.currentPosition
    }

    /**
     * Reset all NPC states (for area reload)
     */
    fun resetStates() {
        npcStates.clear()
    }

    /**
     * Save state for serialization
     */
    fun saveState(): Map<String, NPCState> {
        return npcStates.toMap()
    }

    /**
     * Load state from save data
     */
    fun loadState(savedStates: Map<String, NPCState>, defeatedTrainerIds: Set<String>) {
        npcStates.clear()
        npcStates.putAll(savedStates)
        defeatedTrainers.clear()
        defeatedTrainers.addAll(defeatedTrainerIds)
    }

    companion object {
        const val NPC_MOVE_INTERVAL = 1000L  // 1 second between moves
        const val DEFAULT_PATROL_DISTANCE = 2
        const val DEFAULT_WANDER_RANGE = 3
        const val WANDER_MOVE_CHANCE = 0.3f
        const val WANDER_TURN_CHANCE = 0.2f
    }
}

/**
 * Mutable state for an NPC
 */
data class NPCState(
    var currentPosition: Position,
    var facingDirection: Direction,
    var patrolIndex: Int,
    var movingForward: Boolean,
    var lastMoveTime: Long,
    var isMoving: Boolean,
    var dialogueIndex: Int,
    var hasGivenItem: Boolean,
    var patrolSteps: Int = 0,
    var isInteracting: Boolean = false
)

/**
 * Result of NPC update tick
 */
sealed class NPCUpdateResult {
    data class Moved(val npc: NPC, val newPosition: Position) : NPCUpdateResult()
    data class TrainerSpotted(val npc: NPC, val state: NPCState) : NPCUpdateResult()
    data class FacingChanged(val npc: NPC, val newDirection: Direction) : NPCUpdateResult()
}

/**
 * Result of interacting with an NPC
 */
sealed class InteractionResult {
    data class Dialogue(val npc: NPC, val text: String) : InteractionResult()
    data class TrainerBattle(
        val npc: NPC,
        val trainerInfo: com.pastamon.domain.model.world.TrainerInfo
    ) : InteractionResult()
    data class GiveItem(val npc: NPC, val itemId: String) : InteractionResult()
    data class StartQuest(val npc: NPC, val questId: String) : InteractionResult()
    data class Shop(val npc: NPC, val shopId: String) : InteractionResult()
    data class Heal(val npc: NPC, val message: String) : InteractionResult()
}
