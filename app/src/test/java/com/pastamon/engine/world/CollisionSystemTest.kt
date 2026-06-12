package com.pastamon.engine.world

import com.pastamon.domain.model.world.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

class CollisionSystemTest {

    private lateinit var collisionSystem: CollisionSystem

    @BeforeEach
    fun setup() {
        collisionSystem = CollisionSystem()
    }

    // Helper function to create a simple test map
    private fun createTestMap(width: Int = 10, height: Int = 10): TileMap {
        return TileMap.createEmpty(width, height, "TestMap")
    }

    // Helper function to create a test NPC
    private fun createTestNPC(
        id: String = "test_npc",
        x: Int,
        y: Int,
        isInteractable: Boolean = true
    ): NPC {
        return NPC(
            id = id,
            name = "Test NPC",
            position = Position(x, y),
            spriteId = "npc_sprite",
            dialogue = listOf("Hello!"),
            isInteractable = isInteractable
        )
    }

    @Nested
    @DisplayName("canMoveTo - Basic Movement")
    inner class BasicMovementTests {

        @Test
        @DisplayName("returns Success for walkable ground tile")
        fun canMoveToWalkableGround() {
            val map = createTestMap()
            // Default tiles are GROUND, which are walkable

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("returns Success for grass tile")
        fun canMoveToGrass() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.GRASS)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("returns Success for path tile")
        fun canMoveToPath() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.PATH)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("returns Success for sand tile")
        fun canMoveToSand() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.SAND)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("returns Success for snow tile")
        fun canMoveToSnow() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.SNOW)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("returns Success for bridge tile")
        fun canMoveToBridge() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.BRIDGE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("returns Success for hidden item tile")
        fun canMoveToHiddenItem() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.HIDDEN_ITEM)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Success)
        }
    }

    @Nested
    @DisplayName("canMoveTo - Blocked by Walls")
    inner class WallBlockedTests {

        @Test
        @DisplayName("returns Blocked with SOLID_WALL for wall tile")
        fun blockedByWall() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.WALL)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.SOLID_WALL, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns Blocked with SOLID_OBJECT for counter tile")
        fun blockedByCounter() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.COUNTER)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.SOLID_OBJECT, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns Blocked with INTERACTABLE_OBJECT for sign tile")
        fun blockedBySign() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.SIGN)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.INTERACTABLE_OBJECT, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns Blocked with DANGEROUS for lava tile")
        fun blockedByLava() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.LAVA)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.DANGEROUS, (result as MovementResult.Blocked).reason)
        }
    }

    @Nested
    @DisplayName("canMoveTo - Blocked by NPC")
    inner class NPCBlockedTests {

        @Test
        @DisplayName("returns BlockedByNPC when NPC at target position")
        fun blockedByNPC() {
            val map = createTestMap()
            val npc = createTestNPC(x = 5, y = 6)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = listOf(npc)
            )

            assertTrue(result is MovementResult.BlockedByNPC)
            assertEquals(npc, (result as MovementResult.BlockedByNPC).npc)
        }

        @Test
        @DisplayName("returns BlockedByNPC even for non-interactable NPC")
        fun blockedByNonInteractableNPC() {
            val map = createTestMap()
            val npc = createTestNPC(x = 5, y = 6, isInteractable = false)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = listOf(npc)
            )

            assertTrue(result is MovementResult.BlockedByNPC)
        }

        @Test
        @DisplayName("returns Success when NPC is not at target position")
        fun notBlockedByNPCElsewhere() {
            val map = createTestMap()
            val npc = createTestNPC(x = 3, y = 3) // NPC is elsewhere

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = listOf(npc)
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("finds correct NPC when multiple NPCs exist")
        fun findsCorrectNPCAmongMultiple() {
            val map = createTestMap()
            val npc1 = createTestNPC(id = "npc1", x = 3, y = 3)
            val npc2 = createTestNPC(id = "npc2", x = 5, y = 6)
            val npc3 = createTestNPC(id = "npc3", x = 7, y = 7)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = listOf(npc1, npc2, npc3)
            )

            assertTrue(result is MovementResult.BlockedByNPC)
            assertEquals("npc2", (result as MovementResult.BlockedByNPC).npc.id)
        }
    }

    @Nested
    @DisplayName("canMoveTo - Out of Bounds")
    inner class OutOfBoundsTests {

        @Test
        @DisplayName("returns OUT_OF_BOUNDS for negative X coordinate")
        fun outOfBoundsNegativeX() {
            val map = createTestMap()

            val result = collisionSystem.canMoveTo(
                fromX = 0, fromY = 5,
                toX = -1, toY = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.OUT_OF_BOUNDS, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns OUT_OF_BOUNDS for negative Y coordinate")
        fun outOfBoundsNegativeY() {
            val map = createTestMap()

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 0,
                toX = 5, toY = -1,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.OUT_OF_BOUNDS, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns OUT_OF_BOUNDS for X beyond map width")
        fun outOfBoundsBeyondWidth() {
            val map = createTestMap(width = 10, height = 10)

            val result = collisionSystem.canMoveTo(
                fromX = 9, fromY = 5,
                toX = 10, toY = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.OUT_OF_BOUNDS, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns OUT_OF_BOUNDS for Y beyond map height")
        fun outOfBoundsBeyondHeight() {
            val map = createTestMap(width = 10, height = 10)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 9,
                toX = 5, toY = 10,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.OUT_OF_BOUNDS, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns Success at map boundary (valid edge)")
        fun successAtMapBoundary() {
            val map = createTestMap(width = 10, height = 10)

            val result = collisionSystem.canMoveTo(
                fromX = 8, fromY = 5,
                toX = 9, toY = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("returns OUT_OF_BOUNDS for very large negative coordinates")
        fun outOfBoundsLargeNegative() {
            val map = createTestMap()

            val result = collisionSystem.canMoveTo(
                fromX = 0, fromY = 0,
                toX = -999, toY = -999,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.OUT_OF_BOUNDS, (result as MovementResult.Blocked).reason)
        }
    }

    @Nested
    @DisplayName("canMoveTo - Ledge Movement")
    inner class LedgeMovementTests {

        @Test
        @DisplayName("returns Jump when moving down onto ledge")
        fun canJumpDownLedge() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.LEDGE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6, // Moving down (increasing Y)
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Jump)
        }

        @Test
        @DisplayName("returns Blocked with LEDGE_WRONG_DIRECTION when moving up onto ledge")
        fun cannotJumpUpLedge() {
            val map = createTestMap()
            map.setTileType(5, 5, TileType.LEDGE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 6,
                toX = 5, toY = 5, // Moving up (decreasing Y)
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.LEDGE_WRONG_DIRECTION, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns Blocked when moving horizontally onto ledge (left)")
        fun cannotMoveLeftOntoLedge() {
            val map = createTestMap()
            map.setTileType(4, 5, TileType.LEDGE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 4, toY = 5, // Moving left (same Y)
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.LEDGE_WRONG_DIRECTION, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns Blocked when moving horizontally onto ledge (right)")
        fun cannotMoveRightOntoLedge() {
            val map = createTestMap()
            map.setTileType(6, 5, TileType.LEDGE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 6, toY = 5, // Moving right (same Y)
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.LEDGE_WRONG_DIRECTION, (result as MovementResult.Blocked).reason)
        }
    }

    @Nested
    @DisplayName("canMoveTo - Ice Sliding")
    inner class IceSlidingTests {

        @Test
        @DisplayName("returns Slide with DOWN direction when moving down onto ice")
        fun slideDownOnIce() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.ICE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Slide)
            assertEquals(Direction.DOWN, (result as MovementResult.Slide).slideDirection)
        }

        @Test
        @DisplayName("returns Slide with UP direction when moving up onto ice")
        fun slideUpOnIce() {
            val map = createTestMap()
            map.setTileType(5, 4, TileType.ICE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 4,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Slide)
            assertEquals(Direction.UP, (result as MovementResult.Slide).slideDirection)
        }

        @Test
        @DisplayName("returns Slide with LEFT direction when moving left onto ice")
        fun slideLeftOnIce() {
            val map = createTestMap()
            map.setTileType(4, 5, TileType.ICE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 4, toY = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Slide)
            assertEquals(Direction.LEFT, (result as MovementResult.Slide).slideDirection)
        }

        @Test
        @DisplayName("returns Slide with RIGHT direction when moving right onto ice")
        fun slideRightOnIce() {
            val map = createTestMap()
            map.setTileType(6, 5, TileType.ICE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 6, toY = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Slide)
            assertEquals(Direction.RIGHT, (result as MovementResult.Slide).slideDirection)
        }
    }

    @Nested
    @DisplayName("calculateSlideDestination")
    inner class CalculateSlideDestinationTests {

        @Test
        @DisplayName("slides until hitting non-ice tile")
        fun slideUntilNonIce() {
            val map = createTestMap()
            // Create a row of ice tiles
            map.setTileType(5, 5, TileType.ICE)
            map.setTileType(6, 5, TileType.ICE)
            map.setTileType(7, 5, TileType.ICE)
            // Position 8,5 is default GROUND

            val destination = collisionSystem.calculateSlideDestination(
                startX = 5, startY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = emptyList()
            )

            assertEquals(Position(7, 5), destination)
        }

        @Test
        @DisplayName("slides until hitting wall")
        fun slideUntilWall() {
            val map = createTestMap()
            map.setTileType(5, 5, TileType.ICE)
            map.setTileType(6, 5, TileType.ICE)
            map.setTileType(7, 5, TileType.WALL)

            val destination = collisionSystem.calculateSlideDestination(
                startX = 5, startY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = emptyList()
            )

            assertEquals(Position(6, 5), destination)
        }

        @Test
        @DisplayName("slides until hitting NPC")
        fun slideUntilNPC() {
            val map = createTestMap()
            map.setTileType(5, 5, TileType.ICE)
            map.setTileType(6, 5, TileType.ICE)
            map.setTileType(7, 5, TileType.ICE)
            val npc = createTestNPC(x = 7, y = 5)

            val destination = collisionSystem.calculateSlideDestination(
                startX = 5, startY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = listOf(npc)
            )

            assertEquals(Position(6, 5), destination)
        }

        @Test
        @DisplayName("slides until reaching map boundary")
        fun slideUntilMapEdge() {
            val map = createTestMap(width = 10, height = 10)
            // Fill entire row with ice
            for (x in 5..9) {
                map.setTileType(x, 5, TileType.ICE)
            }

            val destination = collisionSystem.calculateSlideDestination(
                startX = 5, startY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = emptyList()
            )

            // Should stop at last ice tile before edge
            assertEquals(Position(9, 5), destination)
        }

        @Test
        @DisplayName("stays at start if first tile is not ice")
        fun stayAtStartIfFirstNotIce() {
            val map = createTestMap()
            // Start position is GROUND, not ICE
            map.setTileType(6, 5, TileType.GROUND)

            val destination = collisionSystem.calculateSlideDestination(
                startX = 5, startY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = emptyList()
            )

            assertEquals(Position(5, 5), destination)
        }

        @Test
        @DisplayName("slides in UP direction correctly")
        fun slideUp() {
            val map = createTestMap()
            map.setTileType(5, 5, TileType.ICE)
            map.setTileType(5, 4, TileType.ICE)
            map.setTileType(5, 3, TileType.ICE)

            val destination = collisionSystem.calculateSlideDestination(
                startX = 5, startY = 5,
                direction = Direction.UP,
                tileMap = map,
                npcs = emptyList()
            )

            assertEquals(Position(5, 3), destination)
        }

        @Test
        @DisplayName("slides in DOWN direction correctly")
        fun slideDown() {
            val map = createTestMap()
            map.setTileType(5, 5, TileType.ICE)
            map.setTileType(5, 6, TileType.ICE)
            map.setTileType(5, 7, TileType.ICE)

            val destination = collisionSystem.calculateSlideDestination(
                startX = 5, startY = 5,
                direction = Direction.DOWN,
                tileMap = map,
                npcs = emptyList()
            )

            assertEquals(Position(5, 7), destination)
        }
    }

    @Nested
    @DisplayName("canMoveTo - Door and Transition Tiles")
    inner class TransitionTileTests {

        @Test
        @DisplayName("returns Transition for door tile")
        fun transitionOnDoor() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.DOOR)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Transition)
        }

        @Test
        @DisplayName("returns Transition for stairs up tile")
        fun transitionOnStairsUp() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.STAIRS_UP)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Transition)
        }

        @Test
        @DisplayName("returns Transition for stairs down tile")
        fun transitionOnStairsDown() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.STAIRS_DOWN)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Transition)
        }

        @Test
        @DisplayName("returns Warp for warp tile")
        fun warpOnWarpTile() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.WARP)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Warp)
        }
    }

    @Nested
    @DisplayName("getInteractableNPC")
    inner class GetInteractableNPCTests {

        @Test
        @DisplayName("finds NPC directly in front of player facing DOWN")
        fun findsNPCInFrontDown() {
            val npc = createTestNPC(x = 5, y = 6)

            val found = collisionSystem.getInteractableNPC(
                playerX = 5, playerY = 5,
                facingDirection = Direction.DOWN,
                npcs = listOf(npc)
            )

            assertEquals(npc, found)
        }

        @Test
        @DisplayName("finds NPC directly in front of player facing UP")
        fun findsNPCInFrontUp() {
            val npc = createTestNPC(x = 5, y = 4)

            val found = collisionSystem.getInteractableNPC(
                playerX = 5, playerY = 5,
                facingDirection = Direction.UP,
                npcs = listOf(npc)
            )

            assertEquals(npc, found)
        }

        @Test
        @DisplayName("finds NPC directly in front of player facing LEFT")
        fun findsNPCInFrontLeft() {
            val npc = createTestNPC(x = 4, y = 5)

            val found = collisionSystem.getInteractableNPC(
                playerX = 5, playerY = 5,
                facingDirection = Direction.LEFT,
                npcs = listOf(npc)
            )

            assertEquals(npc, found)
        }

        @Test
        @DisplayName("finds NPC directly in front of player facing RIGHT")
        fun findsNPCInFrontRight() {
            val npc = createTestNPC(x = 6, y = 5)

            val found = collisionSystem.getInteractableNPC(
                playerX = 5, playerY = 5,
                facingDirection = Direction.RIGHT,
                npcs = listOf(npc)
            )

            assertEquals(npc, found)
        }

        @Test
        @DisplayName("returns null when no NPC in front")
        fun noNPCInFront() {
            val npc = createTestNPC(x = 7, y = 7)

            val found = collisionSystem.getInteractableNPC(
                playerX = 5, playerY = 5,
                facingDirection = Direction.DOWN,
                npcs = listOf(npc)
            )

            assertNull(found)
        }

        @Test
        @DisplayName("returns null for non-interactable NPC")
        fun nonInteractableNPCNotFound() {
            val npc = createTestNPC(x = 5, y = 6, isInteractable = false)

            val found = collisionSystem.getInteractableNPC(
                playerX = 5, playerY = 5,
                facingDirection = Direction.DOWN,
                npcs = listOf(npc)
            )

            assertNull(found)
        }

        @Test
        @DisplayName("returns null when NPC is behind player")
        fun npcBehindPlayerNotFound() {
            val npc = createTestNPC(x = 5, y = 4) // NPC is above player

            val found = collisionSystem.getInteractableNPC(
                playerX = 5, playerY = 5,
                facingDirection = Direction.DOWN, // Player facing down
                npcs = listOf(npc)
            )

            assertNull(found)
        }

        @Test
        @DisplayName("returns null when empty NPC list")
        fun emptyNPCList() {
            val found = collisionSystem.getInteractableNPC(
                playerX = 5, playerY = 5,
                facingDirection = Direction.DOWN,
                npcs = emptyList()
            )

            assertNull(found)
        }
    }

    @Nested
    @DisplayName("getInteractableTile")
    inner class GetInteractableTileTests {

        @Test
        @DisplayName("finds sign tile in front of player")
        fun findsSignTile() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.SIGN)

            val tile = collisionSystem.getInteractableTile(
                playerX = 5, playerY = 5,
                facingDirection = Direction.DOWN,
                tileMap = map
            )

            assertNotNull(tile)
            assertEquals(TileType.SIGN, tile?.type)
        }

        @Test
        @DisplayName("finds counter tile in front of player")
        fun findsCounterTile() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.COUNTER)

            val tile = collisionSystem.getInteractableTile(
                playerX = 5, playerY = 5,
                facingDirection = Direction.DOWN,
                tileMap = map
            )

            assertNotNull(tile)
            assertEquals(TileType.COUNTER, tile?.type)
        }

        @Test
        @DisplayName("finds door tile in front of player")
        fun findsDoorTile() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.DOOR)

            val tile = collisionSystem.getInteractableTile(
                playerX = 5, playerY = 5,
                facingDirection = Direction.DOWN,
                tileMap = map
            )

            assertNotNull(tile)
            assertEquals(TileType.DOOR, tile?.type)
        }

        @Test
        @DisplayName("finds hidden item tile in front of player")
        fun findsHiddenItemTile() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.HIDDEN_ITEM)

            val tile = collisionSystem.getInteractableTile(
                playerX = 5, playerY = 5,
                facingDirection = Direction.DOWN,
                tileMap = map
            )

            assertNotNull(tile)
            assertEquals(TileType.HIDDEN_ITEM, tile?.type)
        }

        @Test
        @DisplayName("returns null for non-interactable tile")
        fun nonInteractableTile() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.GRASS)

            val tile = collisionSystem.getInteractableTile(
                playerX = 5, playerY = 5,
                facingDirection = Direction.DOWN,
                tileMap = map
            )

            assertNull(tile)
        }

        @Test
        @DisplayName("returns null when out of bounds")
        fun outOfBounds() {
            val map = createTestMap(width = 10, height = 10)

            val tile = collisionSystem.getInteractableTile(
                playerX = 5, playerY = 9,
                facingDirection = Direction.DOWN,
                tileMap = map
            )

            assertNull(tile)
        }

        @Test
        @DisplayName("finds tile when facing UP")
        fun findsTileUp() {
            val map = createTestMap()
            map.setTileType(5, 4, TileType.SIGN)

            val tile = collisionSystem.getInteractableTile(
                playerX = 5, playerY = 5,
                facingDirection = Direction.UP,
                tileMap = map
            )

            assertNotNull(tile)
            assertEquals(TileType.SIGN, tile?.type)
        }
    }

    @Nested
    @DisplayName("canMoveTo - Traversal Abilities")
    inner class TraversalAbilityTests {

        @Test
        @DisplayName("returns REQUIRES_SURF for water without Surf ability")
        fun waterWithoutSurf() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.WATER)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList(),
                playerAbilities = emptySet()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.REQUIRES_SURF, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns Success for water with Surf ability")
        fun waterWithSurf() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.WATER)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList(),
                playerAbilities = setOf(TraversalAbility.SURF)
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("returns REQUIRES_CUT for cut tree without Cut ability")
        fun cutTreeWithoutCut() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.CUT_TREE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList(),
                playerAbilities = emptySet()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.REQUIRES_CUT, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns Success for cut tree with Cut ability")
        fun cutTreeWithCut() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.CUT_TREE)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList(),
                playerAbilities = setOf(TraversalAbility.CUT)
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("returns REQUIRES_ROCK_SMASH for rock smash without ability")
        fun rockSmashWithoutAbility() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.ROCK_SMASH)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList(),
                playerAbilities = emptySet()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.REQUIRES_ROCK_SMASH, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns Success for rock smash with Rock Smash ability")
        fun rockSmashWithAbility() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.ROCK_SMASH)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList(),
                playerAbilities = setOf(TraversalAbility.ROCK_SMASH)
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("returns REQUIRES_STRENGTH for strength rock without ability")
        fun strengthRockWithoutAbility() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.STRENGTH_ROCK)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList(),
                playerAbilities = emptySet()
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.REQUIRES_STRENGTH, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("returns Success for strength rock with Strength ability")
        fun strengthRockWithAbility() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.STRENGTH_ROCK)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList(),
                playerAbilities = setOf(TraversalAbility.STRENGTH)
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("wrong ability does not grant access")
        fun wrongAbilityDoesNotHelp() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.WATER)

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = emptyList(),
                playerAbilities = setOf(TraversalAbility.CUT, TraversalAbility.STRENGTH)
            )

            assertTrue(result is MovementResult.Blocked)
            assertEquals(BlockReason.REQUIRES_SURF, (result as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("multiple abilities allow access to different tiles")
        fun multipleAbilities() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.WATER)
            map.setTileType(6, 5, TileType.CUT_TREE)
            val abilities = setOf(TraversalAbility.SURF, TraversalAbility.CUT)

            val waterResult = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5, toX = 5, toY = 6,
                tileMap = map, npcs = emptyList(), playerAbilities = abilities
            )

            val cutResult = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5, toX = 6, toY = 5,
                tileMap = map, npcs = emptyList(), playerAbilities = abilities
            )

            assertTrue(waterResult is MovementResult.Success)
            assertTrue(cutResult is MovementResult.Success)
        }
    }

    @Nested
    @DisplayName("canPushRock")
    inner class CanPushRockTests {

        @Test
        @DisplayName("can push rock onto ground tile")
        fun pushOntoGround() {
            val map = createTestMap()
            // Rock at 5,5, destination 6,5 is GROUND by default

            val canPush = collisionSystem.canPushRock(
                rockX = 5, rockY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(canPush)
        }

        @Test
        @DisplayName("can push rock onto path tile")
        fun pushOntoPath() {
            val map = createTestMap()
            map.setTileType(6, 5, TileType.PATH)

            val canPush = collisionSystem.canPushRock(
                rockX = 5, rockY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(canPush)
        }

        @Test
        @DisplayName("can push rock into water (creates bridge)")
        fun pushIntoWater() {
            val map = createTestMap()
            map.setTileType(6, 5, TileType.WATER)

            val canPush = collisionSystem.canPushRock(
                rockX = 5, rockY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(canPush)
        }

        @Test
        @DisplayName("cannot push rock onto wall")
        fun cannotPushOntoWall() {
            val map = createTestMap()
            map.setTileType(6, 5, TileType.WALL)

            val canPush = collisionSystem.canPushRock(
                rockX = 5, rockY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = emptyList()
            )

            assertFalse(canPush)
        }

        @Test
        @DisplayName("cannot push rock onto NPC")
        fun cannotPushOntoNPC() {
            val map = createTestMap()
            val npc = createTestNPC(x = 6, y = 5)

            val canPush = collisionSystem.canPushRock(
                rockX = 5, rockY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = listOf(npc)
            )

            assertFalse(canPush)
        }

        @Test
        @DisplayName("cannot push rock out of bounds")
        fun cannotPushOutOfBounds() {
            val map = createTestMap(width = 10, height = 10)

            val canPush = collisionSystem.canPushRock(
                rockX = 9, rockY = 5,
                direction = Direction.RIGHT,
                tileMap = map,
                npcs = emptyList()
            )

            assertFalse(canPush)
        }
    }

    @Nested
    @DisplayName("getTilesInRange")
    inner class GetTilesInRangeTests {

        @Test
        @DisplayName("returns tiles within manhattan distance")
        fun tilesWithinRange() {
            val map = createTestMap()

            val tiles = collisionSystem.getTilesInRange(
                centerX = 5, centerY = 5,
                range = 1,
                tileMap = map
            )

            // Range 1 should return 5 tiles: center + 4 adjacent
            assertEquals(5, tiles.size)
        }

        @Test
        @DisplayName("returns tiles within range 2")
        fun tilesWithinRange2() {
            val map = createTestMap()

            val tiles = collisionSystem.getTilesInRange(
                centerX = 5, centerY = 5,
                range = 2,
                tileMap = map
            )

            // Range 2: center + 4 adjacent + 8 diagonal/further = 13
            assertEquals(13, tiles.size)
        }

        @Test
        @DisplayName("excludes out of bounds tiles")
        fun excludesOutOfBounds() {
            val map = createTestMap(width = 10, height = 10)

            // At corner, some tiles would be out of bounds
            val tiles = collisionSystem.getTilesInRange(
                centerX = 0, centerY = 0,
                range = 1,
                tileMap = map
            )

            // At corner, only 3 tiles are in bounds: (0,0), (1,0), (0,1)
            assertEquals(3, tiles.size)
        }

        @Test
        @DisplayName("returns only center tile for range 0")
        fun range0OnlyCenter() {
            val map = createTestMap()

            val tiles = collisionSystem.getTilesInRange(
                centerX = 5, centerY = 5,
                range = 0,
                tileMap = map
            )

            assertEquals(1, tiles.size)
            assertEquals(5, tiles[0].x)
            assertEquals(5, tiles[0].y)
        }
    }

    @Nested
    @DisplayName("hasLineOfSight")
    inner class HasLineOfSightTests {

        @Test
        @DisplayName("has line of sight to player in front")
        fun hasLineOfSightDown() {
            val map = createTestMap()

            val hasSight = collisionSystem.hasLineOfSight(
                fromX = 5, fromY = 5,
                toX = 5, toY = 8, // Player is 3 tiles below
                direction = Direction.DOWN,
                maxDistance = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(hasSight)
        }

        @Test
        @DisplayName("has line of sight to player above")
        fun hasLineOfSightUp() {
            val map = createTestMap()

            val hasSight = collisionSystem.hasLineOfSight(
                fromX = 5, fromY = 5,
                toX = 5, toY = 2, // Player is 3 tiles above
                direction = Direction.UP,
                maxDistance = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(hasSight)
        }

        @Test
        @DisplayName("no line of sight when facing wrong direction")
        fun noLineOfSightWrongDirection() {
            val map = createTestMap()

            val hasSight = collisionSystem.hasLineOfSight(
                fromX = 5, fromY = 5,
                toX = 5, toY = 8, // Player is below
                direction = Direction.UP, // But trainer is facing up
                maxDistance = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertFalse(hasSight)
        }

        @Test
        @DisplayName("no line of sight when blocked by wall")
        fun noLineOfSightBlockedByWall() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.WALL)

            val hasSight = collisionSystem.hasLineOfSight(
                fromX = 5, fromY = 5,
                toX = 5, toY = 8,
                direction = Direction.DOWN,
                maxDistance = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertFalse(hasSight)
        }

        @Test
        @DisplayName("no line of sight when blocked by NPC")
        fun noLineOfSightBlockedByNPC() {
            val map = createTestMap()
            val blockingNpc = createTestNPC(x = 5, y = 6)

            val hasSight = collisionSystem.hasLineOfSight(
                fromX = 5, fromY = 5,
                toX = 5, toY = 8,
                direction = Direction.DOWN,
                maxDistance = 5,
                tileMap = map,
                npcs = listOf(blockingNpc)
            )

            assertFalse(hasSight)
        }

        @Test
        @DisplayName("no line of sight when target is too far")
        fun noLineOfSightTooFar() {
            val map = createTestMap()

            val hasSight = collisionSystem.hasLineOfSight(
                fromX = 5, fromY = 5,
                toX = 5, toY = 8, // 3 tiles away
                direction = Direction.DOWN,
                maxDistance = 2, // But max distance is only 2
                tileMap = map,
                npcs = emptyList()
            )

            assertFalse(hasSight)
        }

        @Test
        @DisplayName("no line of sight when not aligned horizontally for LEFT/RIGHT")
        fun noLineOfSightNotAligned() {
            val map = createTestMap()

            val hasSight = collisionSystem.hasLineOfSight(
                fromX = 5, fromY = 5,
                toX = 8, toY = 6, // Not on same row
                direction = Direction.RIGHT,
                maxDistance = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertFalse(hasSight)
        }

        @Test
        @DisplayName("has line of sight horizontally")
        fun hasLineOfSightRight() {
            val map = createTestMap()

            val hasSight = collisionSystem.hasLineOfSight(
                fromX = 5, fromY = 5,
                toX = 8, toY = 5, // Player is 3 tiles to the right
                direction = Direction.RIGHT,
                maxDistance = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(hasSight)
        }

        @Test
        @DisplayName("has line of sight to adjacent tile")
        fun hasLineOfSightAdjacent() {
            val map = createTestMap()

            val hasSight = collisionSystem.hasLineOfSight(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6, // Directly adjacent
                direction = Direction.DOWN,
                maxDistance = 5,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(hasSight)
        }
    }

    @Nested
    @DisplayName("Edge Cases and Potential Bugs")
    inner class EdgeCaseTests {

        @Test
        @DisplayName("NPC check takes priority over tile check")
        fun npcPriorityOverTile() {
            val map = createTestMap()
            map.setTileType(5, 6, TileType.WALL) // Wall at target
            val npc = createTestNPC(x = 5, y = 6) // NPC also at target

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 6,
                tileMap = map,
                npcs = listOf(npc)
            )

            // Should report NPC blocking, not wall
            assertTrue(result is MovementResult.BlockedByNPC)
        }

        @Test
        @DisplayName("movement in place (same tile) returns Success")
        fun movementInPlace() {
            val map = createTestMap()

            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 5, toY = 5, // Same position
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("diagonal movement check (implementation allows non-adjacent moves)")
        fun diagonalMovementCheck() {
            val map = createTestMap()

            // Note: The collision system doesn't enforce adjacency
            val result = collisionSystem.canMoveTo(
                fromX = 5, fromY = 5,
                toX = 6, toY = 6, // Diagonal
                tileMap = map,
                npcs = emptyList()
            )

            // This returns Success because there's no adjacency check
            // This could be a potential bug depending on game design
            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("teleport-like movement check (non-adjacent)")
        fun teleportMovementCheck() {
            val map = createTestMap()

            val result = collisionSystem.canMoveTo(
                fromX = 0, fromY = 0,
                toX = 9, toY = 9, // Far away
                tileMap = map,
                npcs = emptyList()
            )

            // System allows this - no distance/adjacency validation
            assertTrue(result is MovementResult.Success)
        }

        @Test
        @DisplayName("1x1 map edge cases")
        fun tinyMapEdgeCase() {
            val map = createTestMap(width = 1, height = 1)

            val stayResult = collisionSystem.canMoveTo(
                fromX = 0, fromY = 0,
                toX = 0, toY = 0,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(stayResult is MovementResult.Success)

            val moveResult = collisionSystem.canMoveTo(
                fromX = 0, fromY = 0,
                toX = 1, toY = 0,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(moveResult is MovementResult.Blocked)
            assertEquals(BlockReason.OUT_OF_BOUNDS, (moveResult as MovementResult.Blocked).reason)
        }

        @Test
        @DisplayName("large coordinates work correctly")
        fun largeCoordinates() {
            val map = createTestMap(width = 1000, height = 1000)

            val result = collisionSystem.canMoveTo(
                fromX = 999, fromY = 999,
                toX = 998, toY = 999,
                tileMap = map,
                npcs = emptyList()
            )

            assertTrue(result is MovementResult.Success)
        }
    }
}
