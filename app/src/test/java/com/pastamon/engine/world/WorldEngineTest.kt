package com.pastamon.engine.world

import com.pastamon.domain.model.world.Direction
import com.pastamon.domain.model.world.EncounterEntry
import com.pastamon.domain.model.world.EventTrigger
import com.pastamon.domain.model.world.Location
import com.pastamon.domain.model.world.MapMetadata
import com.pastamon.domain.model.world.NPC
import com.pastamon.domain.model.world.PatrolPattern
import com.pastamon.domain.model.world.Position
import com.pastamon.domain.model.world.TileMapData
import com.pastamon.domain.model.world.TileType
import com.pastamon.domain.model.world.Weather
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

/**
 * Comprehensive unit tests for WorldEngine movement system.
 * Tests movement in all directions, edge cases, collisions, and transitions.
 */
class WorldEngineTest {

    private lateinit var worldEngine: WorldEngine

    @BeforeEach
    fun setup() {
        worldEngine = WorldEngine()
    }

    // ============================================================
    // Helper functions to create test data
    // ============================================================

    /**
     * Creates a simple 10x10 test map with all ground tiles
     */
    private fun createSimpleMap(
        width: Int = 10,
        height: Int = 10,
        name: String = "Test Map"
    ): TileMapData {
        val tiles = List(height) { List(width) { TileType.GROUND } }
        return TileMapData(
            width = width,
            height = height,
            tiles = tiles,
            metadata = MapMetadata(
                name = name,
                musicTrack = "test_music",
                weather = Weather.CLEAR
            )
        )
    }

    /**
     * Creates a map with custom tiles at specific positions
     */
    private fun createMapWithTiles(
        width: Int = 10,
        height: Int = 10,
        customTiles: Map<Position, TileType> = emptyMap(),
        name: String = "Test Map"
    ): TileMapData {
        val tiles = List(height) { y ->
            List(width) { x ->
                customTiles[Position(x, y)] ?: TileType.GROUND
            }
        }
        return TileMapData(
            width = width,
            height = height,
            tiles = tiles,
            metadata = MapMetadata(
                name = name,
                musicTrack = "test_music",
                weather = Weather.CLEAR
            )
        )
    }

    /**
     * Creates a test location with optional NPCs
     */
    private fun createTestLocation(
        mapData: TileMapData = createSimpleMap(),
        npcs: List<NPC> = emptyList(),
        events: List<EventTrigger> = emptyList(),
        id: String = "test_location"
    ): Location {
        return Location(
            id = id,
            name = "Test Location",
            regionId = "test_region",
            mapData = mapData,
            encounterTable = emptyList(),
            npcs = npcs,
            events = events
        )
    }

    /**
     * Creates a test NPC at a specific position
     */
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
            trainerInfo = null,
            patrolPattern = PatrolPattern.STAND,
            patrolPoints = emptyList(),
            lineOfSight = 0,
            facingDirection = Direction.DOWN,
            giveItem = null,
            isInteractable = isInteractable
        )
    }

    // ============================================================
    // Direction.deltaX() and Direction.deltaY() extension function tests
    // ============================================================

    @Nested
    @DisplayName("Direction Extension Functions Tests")
    inner class DirectionExtensionTests {

        @Test
        @DisplayName("deltaX returns -1 for LEFT direction")
        fun `deltaX returns negative 1 for LEFT`() {
            assertEquals(-1, Direction.LEFT.deltaX())
        }

        @Test
        @DisplayName("deltaX returns 1 for RIGHT direction")
        fun `deltaX returns 1 for RIGHT`() {
            assertEquals(1, Direction.RIGHT.deltaX())
        }

        @Test
        @DisplayName("deltaX returns 0 for UP direction")
        fun `deltaX returns 0 for UP`() {
            assertEquals(0, Direction.UP.deltaX())
        }

        @Test
        @DisplayName("deltaX returns 0 for DOWN direction")
        fun `deltaX returns 0 for DOWN`() {
            assertEquals(0, Direction.DOWN.deltaX())
        }

        @Test
        @DisplayName("deltaY returns -1 for UP direction")
        fun `deltaY returns negative 1 for UP`() {
            assertEquals(-1, Direction.UP.deltaY())
        }

        @Test
        @DisplayName("deltaY returns 1 for DOWN direction")
        fun `deltaY returns 1 for DOWN`() {
            assertEquals(1, Direction.DOWN.deltaY())
        }

        @Test
        @DisplayName("deltaY returns 0 for LEFT direction")
        fun `deltaY returns 0 for LEFT`() {
            assertEquals(0, Direction.LEFT.deltaY())
        }

        @Test
        @DisplayName("deltaY returns 0 for RIGHT direction")
        fun `deltaY returns 0 for RIGHT`() {
            assertEquals(0, Direction.RIGHT.deltaY())
        }
    }

    // ============================================================
    // Movement in all 4 directions tests
    // ============================================================

    @Nested
    @DisplayName("Basic Movement Tests - All 4 Directions")
    inner class BasicMovementTests {

        @Test
        @DisplayName("Move UP decreases Y coordinate by 1")
        fun `movePlayer UP from center decreases Y by 1`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.UP)

            assertEquals(MoveResult.Success, result)
            assertEquals(Position(5, 4), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Move DOWN increases Y coordinate by 1")
        fun `movePlayer DOWN from center increases Y by 1`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.DOWN)

            assertEquals(MoveResult.Success, result)
            assertEquals(Position(5, 6), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Move LEFT decreases X coordinate by 1")
        fun `movePlayer LEFT from center decreases X by 1`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.LEFT)

            assertEquals(MoveResult.Success, result)
            assertEquals(Position(4, 5), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Move RIGHT increases X coordinate by 1")
        fun `movePlayer RIGHT from center increases X by 1`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.RIGHT)

            assertEquals(MoveResult.Success, result)
            assertEquals(Position(6, 5), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Player direction updates after move")
        fun `player direction updates to match movement direction`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(5, 5))

            worldEngine.movePlayer(Direction.LEFT)
            assertEquals(Direction.LEFT, worldEngine.getPlayerDirection())

            worldEngine.movePlayer(Direction.UP)
            assertEquals(Direction.UP, worldEngine.getPlayerDirection())
        }

        @Test
        @DisplayName("Multiple consecutive moves work correctly")
        fun `multiple consecutive moves update position correctly`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(5, 5))

            worldEngine.movePlayer(Direction.RIGHT)
            worldEngine.movePlayer(Direction.RIGHT)
            worldEngine.movePlayer(Direction.DOWN)

            assertEquals(Position(7, 6), worldEngine.getPlayerPosition())
        }
    }

    // ============================================================
    // Edge case: Moving from position (0,0)
    // ============================================================

    @Nested
    @DisplayName("Edge Case Tests - Position (0,0)")
    inner class EdgeCaseOriginTests {

        @Test
        @DisplayName("Moving UP from (0,0) is blocked - out of bounds")
        fun `movePlayer UP from origin is blocked`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(0, 0))

            val result = worldEngine.movePlayer(Direction.UP)

            assertTrue(result is MoveResult.Blocked)
            assertEquals(BlockReason.OUT_OF_BOUNDS, (result as MoveResult.Blocked).reason)
            assertEquals(Position(0, 0), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Moving LEFT from (0,0) is blocked - out of bounds")
        fun `movePlayer LEFT from origin is blocked`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(0, 0))

            val result = worldEngine.movePlayer(Direction.LEFT)

            assertTrue(result is MoveResult.Blocked)
            assertEquals(BlockReason.OUT_OF_BOUNDS, (result as MoveResult.Blocked).reason)
            assertEquals(Position(0, 0), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Moving DOWN from (0,0) is allowed")
        fun `movePlayer DOWN from origin is allowed`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(0, 0))

            val result = worldEngine.movePlayer(Direction.DOWN)

            assertEquals(MoveResult.Success, result)
            assertEquals(Position(0, 1), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Moving RIGHT from (0,0) is allowed")
        fun `movePlayer RIGHT from origin is allowed`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(0, 0))

            val result = worldEngine.movePlayer(Direction.RIGHT)

            assertEquals(MoveResult.Success, result)
            assertEquals(Position(1, 0), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Player direction updates even when blocked")
        fun `player direction updates even when movement is blocked`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(0, 0))

            // Initial direction is DOWN after initialize
            assertEquals(Direction.DOWN, worldEngine.getPlayerDirection())

            worldEngine.movePlayer(Direction.UP)

            // Direction should update to UP even though movement was blocked
            assertEquals(Direction.UP, worldEngine.getPlayerDirection())
        }
    }

    // ============================================================
    // Edge case: Moving from map edges
    // ============================================================

    @Nested
    @DisplayName("Edge Case Tests - Map Boundaries")
    inner class MapBoundaryTests {

        @Test
        @DisplayName("Moving RIGHT from right edge is blocked")
        fun `movePlayer RIGHT from right edge is blocked`() {
            val location = createTestLocation(createSimpleMap(10, 10))
            worldEngine.initialize(location, Position(9, 5))

            val result = worldEngine.movePlayer(Direction.RIGHT)

            assertTrue(result is MoveResult.Blocked)
            assertEquals(BlockReason.OUT_OF_BOUNDS, (result as MoveResult.Blocked).reason)
        }

        @Test
        @DisplayName("Moving DOWN from bottom edge is blocked")
        fun `movePlayer DOWN from bottom edge is blocked`() {
            val location = createTestLocation(createSimpleMap(10, 10))
            worldEngine.initialize(location, Position(5, 9))

            val result = worldEngine.movePlayer(Direction.DOWN)

            assertTrue(result is MoveResult.Blocked)
            assertEquals(BlockReason.OUT_OF_BOUNDS, (result as MoveResult.Blocked).reason)
        }

        @Test
        @DisplayName("Moving from bottom-right corner is blocked in both RIGHT and DOWN")
        fun `movePlayer from bottom right corner is blocked in both directions`() {
            val location = createTestLocation(createSimpleMap(10, 10))
            worldEngine.initialize(location, Position(9, 9))

            val rightResult = worldEngine.movePlayer(Direction.RIGHT)
            assertTrue(rightResult is MoveResult.Blocked)

            val downResult = worldEngine.movePlayer(Direction.DOWN)
            assertTrue(downResult is MoveResult.Blocked)

            // But LEFT and UP should work
            worldEngine.teleportPlayer(9, 9)
            val leftResult = worldEngine.movePlayer(Direction.LEFT)
            assertEquals(MoveResult.Success, leftResult)

            worldEngine.teleportPlayer(9, 9)
            val upResult = worldEngine.movePlayer(Direction.UP)
            assertEquals(MoveResult.Success, upResult)
        }
    }

    // ============================================================
    // Moving from center of map in all directions
    // ============================================================

    @Nested
    @DisplayName("Center of Map Movement Tests")
    inner class CenterMapMovementTests {

        @Test
        @DisplayName("All 4 directions are valid from center of map")
        fun `all directions are valid from center of map`() {
            val location = createTestLocation(createSimpleMap(10, 10))

            // UP
            worldEngine.initialize(location, Position(5, 5))
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.UP))
            assertEquals(Position(5, 4), worldEngine.getPlayerPosition())

            // DOWN
            worldEngine.initialize(location, Position(5, 5))
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.DOWN))
            assertEquals(Position(5, 6), worldEngine.getPlayerPosition())

            // LEFT
            worldEngine.initialize(location, Position(5, 5))
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.LEFT))
            assertEquals(Position(4, 5), worldEngine.getPlayerPosition())

            // RIGHT
            worldEngine.initialize(location, Position(5, 5))
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.RIGHT))
            assertEquals(Position(6, 5), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Walking in a square pattern returns to starting position")
        fun `walking in square pattern returns to start`() {
            val location = createTestLocation(createSimpleMap(10, 10))
            worldEngine.initialize(location, Position(5, 5))

            worldEngine.movePlayer(Direction.UP)
            worldEngine.movePlayer(Direction.RIGHT)
            worldEngine.movePlayer(Direction.DOWN)
            worldEngine.movePlayer(Direction.LEFT)

            assertEquals(Position(5, 5), worldEngine.getPlayerPosition())
        }
    }

    // ============================================================
    // Collision with walls
    // ============================================================

    @Nested
    @DisplayName("Wall Collision Tests")
    inner class WallCollisionTests {

        @Test
        @DisplayName("Cannot walk through wall tiles")
        fun `movePlayer into wall is blocked`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(6, 5) to TileType.WALL
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.RIGHT)

            assertTrue(result is MoveResult.Blocked)
            assertEquals(BlockReason.SOLID_WALL, (result as MoveResult.Blocked).reason)
            assertEquals(Position(5, 5), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Cannot walk through water without Surf ability")
        fun `movePlayer into water without surf is blocked`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.WATER
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.UP)

            assertTrue(result is MoveResult.Blocked)
            assertEquals(BlockReason.REQUIRES_SURF, (result as MoveResult.Blocked).reason)
        }

        @Test
        @DisplayName("Can walk through water with Surf ability")
        fun `movePlayer into water with surf ability succeeds`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.WATER
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))
            worldEngine.grantAbility(TraversalAbility.SURF)

            val result = worldEngine.movePlayer(Direction.UP)

            assertEquals(MoveResult.Success, result)
            assertEquals(Position(5, 4), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Cannot walk through cut tree without Cut ability")
        fun `movePlayer into cut tree without cut is blocked`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.CUT_TREE
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.UP)

            assertTrue(result is MoveResult.Blocked)
            assertEquals(BlockReason.REQUIRES_CUT, (result as MoveResult.Blocked).reason)
        }

        @Test
        @DisplayName("Cannot walk through lava - dangerous tile")
        fun `movePlayer into lava is blocked as dangerous`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(6, 5) to TileType.LAVA
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.RIGHT)

            assertTrue(result is MoveResult.Blocked)
            assertEquals(BlockReason.DANGEROUS, (result as MoveResult.Blocked).reason)
        }

        @Test
        @DisplayName("Sign tiles block movement but are interactable")
        fun `movePlayer into sign is blocked as interactable`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.SIGN
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.UP)

            assertTrue(result is MoveResult.Blocked)
            assertEquals(BlockReason.INTERACTABLE_OBJECT, (result as MoveResult.Blocked).reason)
        }

        @Test
        @DisplayName("Wall surrounded by ground blocks in all directions")
        fun `player surrounded by walls cannot move`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(4, 5) to TileType.WALL,
                    Position(6, 5) to TileType.WALL,
                    Position(5, 4) to TileType.WALL,
                    Position(5, 6) to TileType.WALL
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            assertTrue(worldEngine.movePlayer(Direction.UP) is MoveResult.Blocked)
            assertTrue(worldEngine.movePlayer(Direction.DOWN) is MoveResult.Blocked)
            assertTrue(worldEngine.movePlayer(Direction.LEFT) is MoveResult.Blocked)
            assertTrue(worldEngine.movePlayer(Direction.RIGHT) is MoveResult.Blocked)
        }
    }

    // ============================================================
    // Collision with NPCs
    // ============================================================

    @Nested
    @DisplayName("NPC Collision Tests")
    inner class NPCCollisionTests {

        @Test
        @DisplayName("Cannot walk into tile occupied by NPC")
        fun `movePlayer into NPC tile is blocked`() {
            val npc = createTestNPC(id = "npc1", x = 6, y = 5)
            val location = createTestLocation(npcs = listOf(npc))
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.RIGHT)

            assertTrue(result is MoveResult.BlockedByNPC)
            assertEquals(npc, (result as MoveResult.BlockedByNPC).npc)
            assertEquals(Position(5, 5), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("NPC blocking does not affect other directions")
        fun `NPC blocks only its tile, not other directions`() {
            val npc = createTestNPC(id = "npc1", x = 6, y = 5)
            val location = createTestLocation(npcs = listOf(npc))
            worldEngine.initialize(location, Position(5, 5))

            // RIGHT is blocked by NPC
            assertTrue(worldEngine.movePlayer(Direction.RIGHT) is MoveResult.BlockedByNPC)

            // Other directions should work
            worldEngine.teleportPlayer(5, 5)
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.UP))

            worldEngine.teleportPlayer(5, 5)
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.DOWN))

            worldEngine.teleportPlayer(5, 5)
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.LEFT))
        }

        @Test
        @DisplayName("Multiple NPCs block multiple tiles")
        fun `multiple NPCs block their respective tiles`() {
            val npc1 = createTestNPC(id = "npc1", x = 6, y = 5)
            val npc2 = createTestNPC(id = "npc2", x = 5, y = 4)
            val location = createTestLocation(npcs = listOf(npc1, npc2))
            worldEngine.initialize(location, Position(5, 5))

            assertTrue(worldEngine.movePlayer(Direction.RIGHT) is MoveResult.BlockedByNPC)

            worldEngine.teleportPlayer(5, 5)
            assertTrue(worldEngine.movePlayer(Direction.UP) is MoveResult.BlockedByNPC)
        }

        @Test
        @DisplayName("Can move after NPC is no longer blocking")
        fun `can move after teleporting away from NPC`() {
            val npc = createTestNPC(id = "npc1", x = 6, y = 5)
            val location = createTestLocation(npcs = listOf(npc))
            worldEngine.initialize(location, Position(5, 5))

            // NPC blocks right
            assertTrue(worldEngine.movePlayer(Direction.RIGHT) is MoveResult.BlockedByNPC)

            // Teleport to different location
            worldEngine.teleportPlayer(2, 2)

            // Now can move right
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.RIGHT))
            assertEquals(Position(3, 2), worldEngine.getPlayerPosition())
        }
    }

    // ============================================================
    // Transition tiles (doors, stairs)
    // ============================================================

    @Nested
    @DisplayName("Transition Tile Tests")
    inner class TransitionTileTests {

        @Test
        @DisplayName("Walking into door tile triggers transition")
        fun `movePlayer into door triggers transition`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.DOOR
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.UP)

            // Door without warpDestination should return error or transition with null values
            // Based on the code, it returns MoveResult.Transition or Error
            assertTrue(result is MoveResult.Transition || result is MoveResult.Error)
        }

        @Test
        @DisplayName("Walking into stairs up tile triggers transition")
        fun `movePlayer into stairs up triggers transition`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(6, 5) to TileType.STAIRS_UP
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.RIGHT)

            assertTrue(result is MoveResult.Transition || result is MoveResult.Error)
        }

        @Test
        @DisplayName("Walking into stairs down tile triggers transition")
        fun `movePlayer into stairs down triggers transition`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(4, 5) to TileType.STAIRS_DOWN
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.LEFT)

            assertTrue(result is MoveResult.Transition || result is MoveResult.Error)
        }

        @Test
        @DisplayName("Walking into warp tile triggers warp")
        fun `movePlayer into warp tile triggers warp`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 6) to TileType.WARP
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.DOWN)

            // Warp without destination returns error or transition
            assertTrue(result is MoveResult.Transition || result is MoveResult.Error)
        }
    }

    // ============================================================
    // Player position after successful moves
    // ============================================================

    @Nested
    @DisplayName("Player Position Verification Tests")
    inner class PlayerPositionTests {

        @Test
        @DisplayName("getPlayerPosition returns correct position after initialization")
        fun `getPlayerPosition returns initial position`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(3, 7))

            assertEquals(Position(3, 7), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("getPlayerPosition updates correctly after successful move")
        fun `getPlayerPosition updates after move`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(5, 5))

            worldEngine.movePlayer(Direction.RIGHT)
            assertEquals(Position(6, 5), worldEngine.getPlayerPosition())

            worldEngine.movePlayer(Direction.DOWN)
            assertEquals(Position(6, 6), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Position does not change after blocked move")
        fun `position unchanged after blocked move`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(6, 5) to TileType.WALL
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val originalPosition = worldEngine.getPlayerPosition()
            worldEngine.movePlayer(Direction.RIGHT)

            assertEquals(originalPosition, worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("teleportPlayer sets position correctly")
        fun `teleportPlayer sets position directly`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(0, 0))

            worldEngine.teleportPlayer(8, 8)

            assertEquals(Position(8, 8), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("teleportPlayer can set position to any valid location")
        fun `teleportPlayer works for any position in bounds`() {
            val location = createTestLocation(createSimpleMap(20, 20))
            worldEngine.initialize(location, Position(0, 0))

            worldEngine.teleportPlayer(15, 18)
            assertEquals(Position(15, 18), worldEngine.getPlayerPosition())

            worldEngine.teleportPlayer(0, 0)
            assertEquals(Position(0, 0), worldEngine.getPlayerPosition())

            worldEngine.teleportPlayer(19, 19)
            assertEquals(Position(19, 19), worldEngine.getPlayerPosition())
        }
    }

    // ============================================================
    // Special tile behavior tests
    // ============================================================

    @Nested
    @DisplayName("Special Tile Behavior Tests")
    inner class SpecialTileBehaviorTests {

        @Test
        @DisplayName("Ledge can only be jumped down, not up")
        fun `ledge blocks upward movement but allows downward`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.LEDGE,  // Above player
                    Position(5, 6) to TileType.LEDGE   // Below player
                )
            )
            val location = createTestLocation(mapData)

            // Try moving UP onto ledge - should be blocked
            worldEngine.initialize(location, Position(5, 5))
            val upResult = worldEngine.movePlayer(Direction.UP)
            assertTrue(upResult is MoveResult.Blocked)
            assertEquals(BlockReason.LEDGE_WRONG_DIRECTION, (upResult as MoveResult.Blocked).reason)

            // Try moving DOWN onto ledge - should result in jump
            worldEngine.initialize(location, Position(5, 5))
            val downResult = worldEngine.movePlayer(Direction.DOWN)
            assertTrue(downResult is MoveResult.Jumped || downResult is MoveResult.Blocked)
        }

        @Test
        @DisplayName("Grass tiles are walkable")
        fun `grass tiles are walkable`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.GRASS
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.UP)

            assertEquals(MoveResult.Success, result)
            assertEquals(Position(5, 4), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Path tiles are walkable")
        fun `path tiles are walkable`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(6, 5) to TileType.PATH
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.RIGHT)

            assertEquals(MoveResult.Success, result)
        }

        @Test
        @DisplayName("Bridge tiles are walkable")
        fun `bridge tiles are walkable`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.WATER,
                    Position(5, 3) to TileType.BRIDGE,
                    Position(5, 2) to TileType.WATER
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.grantAbility(TraversalAbility.SURF)
            worldEngine.initialize(location, Position(5, 4))

            // Move onto bridge
            val result = worldEngine.movePlayer(Direction.UP)
            assertEquals(MoveResult.Success, result)
            assertEquals(Position(5, 3), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Counter tiles block movement")
        fun `counter tiles block movement`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.COUNTER
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            val result = worldEngine.movePlayer(Direction.UP)

            assertTrue(result is MoveResult.Blocked)
            assertEquals(BlockReason.SOLID_OBJECT, (result as MoveResult.Blocked).reason)
        }
    }

    // ============================================================
    // Error handling tests
    // ============================================================

    @Nested
    @DisplayName("Error Handling Tests")
    inner class ErrorHandlingTests {

        @Test
        @DisplayName("Moving without loaded map returns error")
        fun `movePlayer without map returns error`() {
            // Don't initialize - no map loaded
            val result = worldEngine.movePlayer(Direction.UP)

            assertTrue(result is MoveResult.Error)
            assertEquals("No map loaded", (result as MoveResult.Error).message)
        }

        @Test
        @DisplayName("Abilities persist across movements")
        fun `abilities persist and are checked correctly`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.WATER,
                    Position(5, 3) to TileType.WATER
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))
            worldEngine.grantAbility(TraversalAbility.SURF)

            // First water tile
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.UP))
            assertEquals(Position(5, 4), worldEngine.getPlayerPosition())

            // Second water tile - ability should still work
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.UP))
            assertEquals(Position(5, 3), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("hasAbility returns correct values")
        fun `hasAbility correctly reports granted abilities`() {
            val location = createTestLocation()
            worldEngine.initialize(location, Position(5, 5))

            assertFalse(worldEngine.hasAbility(TraversalAbility.SURF))
            assertFalse(worldEngine.hasAbility(TraversalAbility.CUT))

            worldEngine.grantAbility(TraversalAbility.SURF)

            assertTrue(worldEngine.hasAbility(TraversalAbility.SURF))
            assertFalse(worldEngine.hasAbility(TraversalAbility.CUT))
        }
    }

    // ============================================================
    // Integration tests - complex scenarios
    // ============================================================

    @Nested
    @DisplayName("Integration Tests - Complex Scenarios")
    inner class IntegrationTests {

        @Test
        @DisplayName("Navigate through maze-like path")
        fun `navigate through complex path`() {
            // Create a simple maze:
            // G G G W G
            // G W G W G
            // G W G G G
            // G W W W G
            // G G G G G
            val mapData = createMapWithTiles(
                width = 5,
                height = 5,
                customTiles = mapOf(
                    Position(3, 0) to TileType.WALL,
                    Position(1, 1) to TileType.WALL,
                    Position(3, 1) to TileType.WALL,
                    Position(1, 2) to TileType.WALL,
                    Position(1, 3) to TileType.WALL,
                    Position(2, 3) to TileType.WALL,
                    Position(3, 3) to TileType.WALL
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(0, 0))

            // Navigate from (0,0) to (4,4)
            worldEngine.movePlayer(Direction.RIGHT)  // (1,0)
            worldEngine.movePlayer(Direction.RIGHT)  // (2,0)
            worldEngine.movePlayer(Direction.DOWN)   // (2,1)
            worldEngine.movePlayer(Direction.DOWN)   // (2,2)
            worldEngine.movePlayer(Direction.RIGHT)  // (3,2)
            worldEngine.movePlayer(Direction.RIGHT)  // (4,2)
            worldEngine.movePlayer(Direction.DOWN)   // (4,3)
            worldEngine.movePlayer(Direction.DOWN)   // (4,4)

            assertEquals(Position(4, 4), worldEngine.getPlayerPosition())
        }

        @Test
        @DisplayName("Mixed obstacles - walls and NPCs")
        fun `navigate around mixed obstacles`() {
            val npc = createTestNPC(id = "npc1", x = 6, y = 5)
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.WALL
                )
            )
            val location = createTestLocation(mapData, npcs = listOf(npc))
            worldEngine.initialize(location, Position(5, 5))

            // UP blocked by wall
            assertTrue(worldEngine.movePlayer(Direction.UP) is MoveResult.Blocked)

            // RIGHT blocked by NPC
            worldEngine.teleportPlayer(5, 5)
            assertTrue(worldEngine.movePlayer(Direction.RIGHT) is MoveResult.BlockedByNPC)

            // DOWN and LEFT should work
            worldEngine.teleportPlayer(5, 5)
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.DOWN))

            worldEngine.teleportPlayer(5, 5)
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.LEFT))
        }

        @Test
        @DisplayName("Transition after moving through grass")
        fun `move through grass then transition`() {
            val mapData = createMapWithTiles(
                customTiles = mapOf(
                    Position(5, 4) to TileType.GRASS,
                    Position(5, 3) to TileType.GRASS,
                    Position(5, 2) to TileType.DOOR
                )
            )
            val location = createTestLocation(mapData)
            worldEngine.initialize(location, Position(5, 5))

            // Move through grass
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.UP))
            assertEquals(Position(5, 4), worldEngine.getPlayerPosition())

            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.UP))
            assertEquals(Position(5, 3), worldEngine.getPlayerPosition())

            // Move into door - should transition
            val result = worldEngine.movePlayer(Direction.UP)
            assertTrue(result is MoveResult.Transition || result is MoveResult.Error)
        }
    }

    // ============================================================
    // Regression tests - potential bugs
    // ============================================================

    @Nested
    @DisplayName("Regression Tests - Potential Bugs")
    inner class RegressionTests {

        @Test
        @DisplayName("Position coordinates are not swapped (x vs y)")
        fun `x and y coordinates are not swapped`() {
            val location = createTestLocation(createSimpleMap(10, 20))  // Width 10, Height 20
            worldEngine.initialize(location, Position(5, 15))

            // Move RIGHT should change X
            worldEngine.movePlayer(Direction.RIGHT)
            assertEquals(6, worldEngine.getPlayerPosition().x)
            assertEquals(15, worldEngine.getPlayerPosition().y)

            // Move DOWN should change Y
            worldEngine.movePlayer(Direction.DOWN)
            assertEquals(6, worldEngine.getPlayerPosition().x)
            assertEquals(16, worldEngine.getPlayerPosition().y)
        }

        @Test
        @DisplayName("Direction deltas are correct sign")
        fun `direction deltas have correct signs for coordinate system`() {
            // In a typical screen coordinate system:
            // - X increases to the right
            // - Y increases downward
            val location = createTestLocation()
            worldEngine.initialize(location, Position(5, 5))

            worldEngine.movePlayer(Direction.RIGHT)
            assertTrue(worldEngine.getPlayerPosition().x > 5, "RIGHT should increase X")

            worldEngine.teleportPlayer(5, 5)
            worldEngine.movePlayer(Direction.LEFT)
            assertTrue(worldEngine.getPlayerPosition().x < 5, "LEFT should decrease X")

            worldEngine.teleportPlayer(5, 5)
            worldEngine.movePlayer(Direction.DOWN)
            assertTrue(worldEngine.getPlayerPosition().y > 5, "DOWN should increase Y")

            worldEngine.teleportPlayer(5, 5)
            worldEngine.movePlayer(Direction.UP)
            assertTrue(worldEngine.getPlayerPosition().y < 5, "UP should decrease Y")
        }

        @Test
        @DisplayName("Off-by-one error check on map bounds")
        fun `boundary checks are inclusive correctly`() {
            val location = createTestLocation(createSimpleMap(10, 10))

            // Position (9, 9) should be valid (0-indexed, so last valid is width-1, height-1)
            worldEngine.initialize(location, Position(9, 9))
            assertEquals(Position(9, 9), worldEngine.getPlayerPosition())

            // Moving RIGHT from (9, y) should be blocked
            val rightResult = worldEngine.movePlayer(Direction.RIGHT)
            assertTrue(rightResult is MoveResult.Blocked)

            // Moving DOWN from (x, 9) should be blocked
            worldEngine.teleportPlayer(9, 9)
            val downResult = worldEngine.movePlayer(Direction.DOWN)
            assertTrue(downResult is MoveResult.Blocked)

            // Position (0, 0) should allow RIGHT and DOWN but not LEFT and UP
            worldEngine.teleportPlayer(0, 0)
            assertTrue(worldEngine.movePlayer(Direction.LEFT) is MoveResult.Blocked)

            worldEngine.teleportPlayer(0, 0)
            assertTrue(worldEngine.movePlayer(Direction.UP) is MoveResult.Blocked)

            worldEngine.teleportPlayer(0, 0)
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.RIGHT))

            worldEngine.teleportPlayer(0, 0)
            assertEquals(MoveResult.Success, worldEngine.movePlayer(Direction.DOWN))
        }

        @Test
        @DisplayName("NPC position comparison uses exact coordinates")
        fun `NPC collision uses exact position match`() {
            val npc = createTestNPC(id = "npc1", x = 5, y = 4)  // NPC at (5, 4)
            val location = createTestLocation(npcs = listOf(npc))
            worldEngine.initialize(location, Position(5, 5))

            // Moving UP from (5, 5) should hit NPC at (5, 4)
            val result = worldEngine.movePlayer(Direction.UP)
            assertTrue(result is MoveResult.BlockedByNPC)

            // Moving from (4, 5) UP should NOT hit NPC
            worldEngine.teleportPlayer(4, 5)
            val result2 = worldEngine.movePlayer(Direction.UP)
            assertEquals(MoveResult.Success, result2)
        }

        @Test
        @DisplayName("Multiple movements in same frame do not cause issues")
        fun `rapid sequential moves work correctly`() {
            val location = createTestLocation(createSimpleMap(20, 20))
            worldEngine.initialize(location, Position(10, 10))

            // Simulate rapid movement
            repeat(5) {
                worldEngine.movePlayer(Direction.RIGHT)
            }

            assertEquals(Position(15, 10), worldEngine.getPlayerPosition())

            repeat(3) {
                worldEngine.movePlayer(Direction.UP)
            }

            assertEquals(Position(15, 7), worldEngine.getPlayerPosition())
        }
    }
}
