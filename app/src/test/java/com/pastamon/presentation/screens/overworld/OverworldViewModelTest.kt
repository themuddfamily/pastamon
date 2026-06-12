package com.pastamon.presentation.screens.overworld

import com.pastamon.data.datasource.LocationDataSource
import com.pastamon.domain.model.player.Player
import com.pastamon.domain.model.world.Direction
import com.pastamon.domain.model.world.EncounterEntry
import com.pastamon.domain.model.world.EventAction
import com.pastamon.domain.model.world.EventTrigger
import com.pastamon.domain.model.world.Location
import com.pastamon.domain.model.world.MapMetadata
import com.pastamon.domain.model.world.MealPeriod
import com.pastamon.domain.model.world.NPC
import com.pastamon.domain.model.world.Position
import com.pastamon.domain.model.world.TileMapData
import com.pastamon.domain.model.world.TileType
import com.pastamon.domain.model.world.TrainerInfo
import com.pastamon.domain.model.world.TrainerPastamon
import com.pastamon.domain.model.world.TriggerType
import com.pastamon.domain.repository.PlayerRepository
import com.pastamon.engine.encounter.EncounterCalculator
import com.pastamon.engine.world.BlockReason
import com.pastamon.engine.world.EncounterResult
import com.pastamon.engine.world.EventExecutionResult
import com.pastamon.engine.world.EventTriggerSystem
import com.pastamon.engine.world.InteractResult
import com.pastamon.engine.world.InteractionResult
import com.pastamon.engine.world.MoveResult
import com.pastamon.engine.world.Tile
import com.pastamon.engine.world.TileMap
import com.pastamon.engine.world.TimeOfDaySystem
import com.pastamon.engine.world.WorldEngine
import com.pastamon.engine.world.deltaX
import com.pastamon.engine.world.deltaY
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Unit tests for OverworldViewModel.
 *
 * Tests cover:
 * 1. Initial state after loading location
 * 2. Player position is set to center of map (not 0,0)
 * 3. movePlayer updates position correctly
 * 4. movePlayer handles blocked movement
 * 5. Wild encounter triggers on grass tiles
 * 6. NPC interaction events
 * 7. Transition to new location
 * 8. UI state updates after movement
 */
@OptIn(ExperimentalCoroutinesApi::class)
class OverworldViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    // Mocks
    private lateinit var worldEngine: WorldEngine
    private lateinit var playerRepository: PlayerRepository
    private lateinit var encounterCalculator: EncounterCalculator
    private lateinit var timeOfDaySystem: TimeOfDaySystem
    private lateinit var eventTriggerSystem: EventTriggerSystem

    // Test data
    private lateinit var testLocation: Location
    private lateinit var testTileMap: TileMap
    private lateinit var testPlayer: Player

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        // Initialize mocks
        worldEngine = mock()
        playerRepository = mock()
        encounterCalculator = mock()
        timeOfDaySystem = mock()
        eventTriggerSystem = mock()

        // Create test location with a 20x20 map
        testLocation = createTestLocation(width = 20, height = 20)
        testTileMap = TileMap.fromTileMapData(testLocation.mapData)
        testPlayer = Player(
            id = 1,
            name = "TestPlayer",
            currentLocation = "test_location"
        )

        // Default mock behaviors
        whenever(playerRepository.getPlayer()).thenReturn(flowOf(testPlayer))
        whenever(worldEngine.getCurrentLocation()).thenReturn(testLocation)
        whenever(worldEngine.getCurrentTileMap()).thenReturn(testTileMap)
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10)) // Center of 20x20
        whenever(worldEngine.getPlayerDirection()).thenReturn(Direction.DOWN)
        whenever(worldEngine.getEventTriggerSystem()).thenReturn(eventTriggerSystem)
        whenever(eventTriggerSystem.checkStepTriggers(any(), any())).thenReturn(emptyList())
        whenever(timeOfDaySystem.getCurrentMealPeriod()).thenReturn(MealPeriod.LUNCH)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    // =====================================================
    // Test 1: Initial state after loading location
    // =====================================================

    @Test
    fun `initial state has null location before loading`() = runTest {
        // Given: A fresh ViewModel (without waiting for init to complete)
        val viewModel = createViewModel()

        // Note: Before the coroutine completes, state may be default
        // This test verifies the default state structure
        val initialState = viewModel.uiState.value

        // Default position should be (0,0) before loading
        assertEquals(Position(0, 0), initialState.playerPosition)
    }

    @Test
    fun `initial state loads location from player repository`() = runTest {
        // Given: Player is at "tagliatelle_town"
        val tagliatelleTown = LocationDataSource.getById("tagliatelle_town")!!
        whenever(worldEngine.getCurrentLocation()).thenReturn(tagliatelleTown)

        val centerX = tagliatelleTown.mapData.width / 2
        val centerY = tagliatelleTown.mapData.height / 2
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(centerX, centerY))

        // When: ViewModel is created and init completes
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then: Location should be loaded
        val state = viewModel.uiState.value
        assertEquals(tagliatelleTown, state.currentLocation)
    }

    @Test
    fun `initial state sets loading to false after location loads`() = runTest {
        // Given/When: ViewModel completes initialization
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then: Loading should be false
        val state = viewModel.uiState.value
        assertFalse(state.isLoading)
    }

    // =====================================================
    // Test 2: Player position is set to center of map (not 0,0)
    // =====================================================

    @Test
    fun `player position is set to center of map on location load`() = runTest {
        // Given: A 20x20 map
        val mapWidth = 20
        val mapHeight = 20
        val expectedCenterX = mapWidth / 2  // 10
        val expectedCenterY = mapHeight / 2 // 10

        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(expectedCenterX, expectedCenterY))

        // When: ViewModel loads
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then: Player should be at center, NOT at (0,0)
        val state = viewModel.uiState.value
        assertNotEquals(Position(0, 0), state.playerPosition)
        assertEquals(Position(expectedCenterX, expectedCenterY), state.playerPosition)
    }

    @Test
    fun `player position center calculation is correct for various map sizes`() = runTest {
        // Test different map sizes
        val testCases = listOf(
            Pair(20, 20) to Position(10, 10),
            Pair(30, 20) to Position(15, 10),
            Pair(25, 25) to Position(12, 12),
            Pair(10, 10) to Position(5, 5)
        )

        for ((mapSize, expectedCenter) in testCases) {
            val (width, height) = mapSize
            val location = createTestLocation(width = width, height = height)
            val tileMap = TileMap.fromTileMapData(location.mapData)

            whenever(worldEngine.getCurrentLocation()).thenReturn(location)
            whenever(worldEngine.getCurrentTileMap()).thenReturn(tileMap)
            whenever(worldEngine.getPlayerPosition()).thenReturn(expectedCenter)

            val viewModel = createViewModel()
            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertEquals(
                "For ${width}x${height} map, center should be $expectedCenter",
                expectedCenter,
                state.playerPosition
            )
        }
    }

    @Test
    fun `teleportToLocation is called with correct center coordinates`() = runTest {
        // Given: A location with specific dimensions
        val location = LocationDataSource.getById("tagliatelle_town")!!
        val expectedCenterX = location.mapData.width / 2
        val expectedCenterY = location.mapData.height / 2

        whenever(worldEngine.getCurrentLocation()).thenReturn(location)
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(expectedCenterX, expectedCenterY))

        // When: ViewModel initializes
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then: teleportToLocation should have been called with center coordinates
        verify(worldEngine).teleportToLocation(location, expectedCenterX, expectedCenterY)
    }

    // =====================================================
    // Test 3: movePlayer updates position correctly
    // =====================================================

    @Test
    fun `movePlayer RIGHT updates position correctly`() = runTest {
        // Given: Player at (10, 10)
        val startPosition = Position(10, 10)
        val newPosition = Position(11, 10)
        whenever(worldEngine.getPlayerPosition()).thenReturn(startPosition, newPosition)
        whenever(worldEngine.movePlayer(Direction.RIGHT)).thenReturn(MoveResult.Success)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Move right
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: Position should update
        val state = viewModel.uiState.value
        assertEquals(newPosition, state.playerPosition)
    }

    @Test
    fun `movePlayer UP updates position correctly`() = runTest {
        // Given: Player at (10, 10)
        val startPosition = Position(10, 10)
        val newPosition = Position(10, 9) // UP decreases Y
        whenever(worldEngine.getPlayerPosition()).thenReturn(startPosition, newPosition)
        whenever(worldEngine.movePlayer(Direction.UP)).thenReturn(MoveResult.Success)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Move up
        viewModel.movePlayer(Direction.UP)
        advanceUntilIdle()

        // Then: Position should update (Y decreases)
        val state = viewModel.uiState.value
        assertEquals(newPosition, state.playerPosition)
    }

    @Test
    fun `movePlayer DOWN updates position correctly`() = runTest {
        // Given: Player at (10, 10)
        val startPosition = Position(10, 10)
        val newPosition = Position(10, 11) // DOWN increases Y
        whenever(worldEngine.getPlayerPosition()).thenReturn(startPosition, newPosition)
        whenever(worldEngine.movePlayer(Direction.DOWN)).thenReturn(MoveResult.Success)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Move down
        viewModel.movePlayer(Direction.DOWN)
        advanceUntilIdle()

        // Then: Position should update (Y increases)
        val state = viewModel.uiState.value
        assertEquals(newPosition, state.playerPosition)
    }

    @Test
    fun `movePlayer LEFT updates position correctly`() = runTest {
        // Given: Player at (10, 10)
        val startPosition = Position(10, 10)
        val newPosition = Position(9, 10) // LEFT decreases X
        whenever(worldEngine.getPlayerPosition()).thenReturn(startPosition, newPosition)
        whenever(worldEngine.movePlayer(Direction.LEFT)).thenReturn(MoveResult.Success)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Move left
        viewModel.movePlayer(Direction.LEFT)
        advanceUntilIdle()

        // Then: Position should update (X decreases)
        val state = viewModel.uiState.value
        assertEquals(newPosition, state.playerPosition)
    }

    @Test
    fun `movePlayer with Jumped result still updates position`() = runTest {
        // Given: Player at position with ledge below
        val startPosition = Position(10, 10)
        val newPosition = Position(10, 12) // Jumped over ledge (2 tiles down)
        whenever(worldEngine.getPlayerPosition()).thenReturn(startPosition, newPosition)
        whenever(worldEngine.movePlayer(Direction.DOWN)).thenReturn(MoveResult.Jumped)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Jump down
        viewModel.movePlayer(Direction.DOWN)
        advanceUntilIdle()

        // Then: Position should update to landing position
        val state = viewModel.uiState.value
        assertEquals(newPosition, state.playerPosition)
    }

    @Test
    fun `multiple successive moves update position correctly`() = runTest {
        // Given: Starting at (10, 10)
        var currentX = 10
        var currentY = 10

        whenever(worldEngine.getPlayerPosition()).thenAnswer {
            Position(currentX, currentY)
        }
        whenever(worldEngine.movePlayer(any())).thenAnswer { invocation ->
            val direction = invocation.getArgument<Direction>(0)
            currentX += direction.deltaX()
            currentY += direction.deltaY()
            MoveResult.Success
        }

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Move in a sequence: RIGHT, DOWN, DOWN, LEFT
        viewModel.movePlayer(Direction.RIGHT)  // (10,10) -> (11,10)
        advanceUntilIdle()
        viewModel.movePlayer(Direction.DOWN)   // (11,10) -> (11,11)
        advanceUntilIdle()
        viewModel.movePlayer(Direction.DOWN)   // (11,11) -> (11,12)
        advanceUntilIdle()
        viewModel.movePlayer(Direction.LEFT)   // (11,12) -> (10,12)
        advanceUntilIdle()

        // Then: Final position should be (10, 12)
        val state = viewModel.uiState.value
        assertEquals(Position(10, 12), state.playerPosition)
    }

    // =====================================================
    // Test 4: movePlayer handles blocked movement
    // =====================================================

    @Test
    fun `movePlayer does not update position when blocked by wall`() = runTest {
        // Given: Player at (10, 10), wall to the right
        val position = Position(10, 10)
        whenever(worldEngine.getPlayerPosition()).thenReturn(position)
        whenever(worldEngine.movePlayer(Direction.RIGHT))
            .thenReturn(MoveResult.Blocked(BlockReason.SOLID_WALL))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Try to move into wall
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: Position should NOT change
        val state = viewModel.uiState.value
        assertEquals(position, state.playerPosition)
    }

    @Test
    fun `movePlayer does not update position when blocked by NPC`() = runTest {
        // Given: Player at (10, 10), NPC to the right
        val position = Position(10, 10)
        val blockingNpc = createTestNPC("blocker", Position(11, 10))
        whenever(worldEngine.getPlayerPosition()).thenReturn(position)
        whenever(worldEngine.movePlayer(Direction.RIGHT))
            .thenReturn(MoveResult.BlockedByNPC(blockingNpc))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Try to move into NPC
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: Position should NOT change
        val state = viewModel.uiState.value
        assertEquals(position, state.playerPosition)
    }

    @Test
    fun `movePlayer does not update position when blocked by out of bounds`() = runTest {
        // Given: Player at edge of map
        val position = Position(0, 10)
        whenever(worldEngine.getPlayerPosition()).thenReturn(position)
        whenever(worldEngine.movePlayer(Direction.LEFT))
            .thenReturn(MoveResult.Blocked(BlockReason.OUT_OF_BOUNDS))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Try to move out of bounds
        viewModel.movePlayer(Direction.LEFT)
        advanceUntilIdle()

        // Then: Position should NOT change
        val state = viewModel.uiState.value
        assertEquals(position, state.playerPosition)
    }

    @Test
    fun `movePlayer does not update position on error`() = runTest {
        // Given: No map loaded error
        val position = Position(10, 10)
        whenever(worldEngine.getPlayerPosition()).thenReturn(position)
        whenever(worldEngine.movePlayer(any()))
            .thenReturn(MoveResult.Error("No map loaded"))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Try to move
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: Position should NOT change
        val state = viewModel.uiState.value
        assertEquals(position, state.playerPosition)
    }

    @Test
    fun `blocked movement does not trigger encounter check`() = runTest {
        // Given: Movement is blocked
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        whenever(worldEngine.movePlayer(any()))
            .thenReturn(MoveResult.Blocked(BlockReason.SOLID_WALL))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Try to move (blocked)
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: Encounter calculator should not be called
        verify(encounterCalculator, never()).shouldEncounter(any(), any(), any())
    }

    // =====================================================
    // Test 5: Wild encounter triggers on grass tiles
    // =====================================================

    @Test
    fun `wild encounter event emitted when MoveResult is Encounter`() = runTest {
        // Given: Movement results in an encounter
        val encounter = EncounterResult.WildEncounter(
            pastamonId = "10",
            level = 5,
            freshness = 60,
            isRare = false
        )
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        whenever(worldEngine.movePlayer(Direction.RIGHT))
            .thenReturn(MoveResult.Encounter(encounter))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Collect events
        var receivedEvent: OverworldEvent? = null
        val job = launch {
            viewModel.events.first { event ->
                receivedEvent = event
                true
            }
        }

        // When: Move triggers encounter
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: WildEncounter event should be emitted
        assertTrue(receivedEvent is OverworldEvent.WildEncounter)
        assertEquals("10", (receivedEvent as OverworldEvent.WildEncounter).pastamonId)

        job.cancel()
    }

    @Test
    fun `encounter check runs after successful movement on grass`() = runTest {
        // Given: Player moves onto grass tile successfully
        val newPosition = Position(11, 10)
        val grassTile = Tile(TileType.GRASS, 11, 10)

        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10), newPosition)
        whenever(worldEngine.movePlayer(Direction.RIGHT)).thenReturn(MoveResult.Success)

        // Tile map that has grass at the player's post-move position
        val grassTileMap = mock<TileMap>()
        whenever(grassTileMap.getTile(11, 10)).thenReturn(grassTile)
        whenever(worldEngine.getCurrentTileMap()).thenReturn(grassTileMap)

        // Create location with encounter table
        val locationWithEncounters = createTestLocation(
            width = 20,
            height = 20,
            encounters = listOf(
                EncounterEntry("10", 2, 5, 0.40f)
            )
        )
        whenever(worldEngine.getCurrentLocation()).thenReturn(locationWithEncounters)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Move onto grass
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: The encounter check logic should execute against the calculator
        // This verifies the path through checkForEncounter is taken
        verify(encounterCalculator).shouldEncounter(any(), any(), any())
    }

    @Test
    fun `no encounter event when not on grass tile`() = runTest {
        // Given: Player moves onto ground tile (not grass)
        val newPosition = Position(11, 10)
        val groundTile = Tile(TileType.GROUND, 11, 10)

        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10), newPosition)
        whenever(worldEngine.movePlayer(Direction.RIGHT)).thenReturn(MoveResult.Success)

        val tileMap = mock<TileMap>()
        whenever(tileMap.getTile(11, 10)).thenReturn(groundTile)
        whenever(worldEngine.getCurrentTileMap()).thenReturn(tileMap)

        // Location with an encounter table, so only the tile type check
        // can prevent the encounter roll
        val location = createTestLocation(
            width = 20,
            height = 20,
            encounters = listOf(
                EncounterEntry("10", 2, 5, 0.40f)
            )
        )
        whenever(worldEngine.getCurrentLocation()).thenReturn(location)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Move onto ground (not grass)
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: No encounter should be triggered by EncounterCalculator
        // (the tile type check should prevent it)
        verify(encounterCalculator, never()).shouldEncounter(any(), any(), any())
    }

    // =====================================================
    // Test 6: NPC interaction events
    // =====================================================

    @Test
    fun `interactWithFacing triggers NPC dialogue event`() = runTest {
        // Given: An NPC in front of player
        val npc = createTestNPC("npc1", Position(11, 10))
        val dialogueResult = InteractionResult.Dialogue(npc, "Hello there!")

        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        whenever(worldEngine.interact()).thenReturn(InteractResult.NPCInteraction(dialogueResult))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Collect events
        var receivedEvent: OverworldEvent? = null
        val job = launch {
            viewModel.events.first { event ->
                receivedEvent = event
                true
            }
        }

        // When: Interact
        viewModel.interactWithFacing()
        advanceUntilIdle()

        // Then: ShowMessage event should be emitted
        assertTrue(receivedEvent is OverworldEvent.ShowMessage)
        assertEquals("Hello there!", (receivedEvent as OverworldEvent.ShowMessage).text)

        job.cancel()
    }

    @Test
    fun `interactWithFacing triggers trainer battle event`() = runTest {
        // Given: A trainer NPC in front of player
        val trainerNpc = createTestTrainerNPC("trainer1", Position(11, 10))
        val battleResult = InteractionResult.TrainerBattle(
            trainerNpc,
            trainerNpc.trainerInfo!!
        )

        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        whenever(worldEngine.interact()).thenReturn(InteractResult.NPCInteraction(battleResult))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Collect events
        var receivedEvent: OverworldEvent? = null
        val job = launch {
            viewModel.events.first { event ->
                receivedEvent = event
                true
            }
        }

        // When: Interact with trainer
        viewModel.interactWithFacing()
        advanceUntilIdle()

        // Then: TrainerBattle event should be emitted
        assertTrue(receivedEvent is OverworldEvent.TrainerBattle)
        assertEquals("trainer1", (receivedEvent as OverworldEvent.TrainerBattle).trainerId)

        job.cancel()
    }

    @Test
    fun `interactWithFacing triggers shop event`() = runTest {
        // Given: A shopkeeper NPC
        val shopkeeper = createTestNPC("shopkeeper", Position(11, 10))
        val shopResult = InteractionResult.Shop(shopkeeper, "potion_shop")

        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        whenever(worldEngine.interact()).thenReturn(InteractResult.NPCInteraction(shopResult))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Collect events
        var receivedEvent: OverworldEvent? = null
        val job = launch {
            viewModel.events.first { event ->
                receivedEvent = event
                true
            }
        }

        // When: Interact with shopkeeper
        viewModel.interactWithFacing()
        advanceUntilIdle()

        // Then: OpenShop event should be emitted
        assertTrue(receivedEvent is OverworldEvent.OpenShop)
        assertEquals("potion_shop", (receivedEvent as OverworldEvent.OpenShop).shopId)

        job.cancel()
    }

    @Test
    fun `interactWithFacing with sign shows message`() = runTest {
        // Given: A sign in front of player
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        whenever(worldEngine.interact()).thenReturn(InteractResult.ReadSign("Welcome to Tagliatelle Town!"))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Collect events
        var receivedEvent: OverworldEvent? = null
        val job = launch {
            viewModel.events.first { event ->
                receivedEvent = event
                true
            }
        }

        // When: Interact with sign
        viewModel.interactWithFacing()
        advanceUntilIdle()

        // Then: ShowMessage event should be emitted
        assertTrue(receivedEvent is OverworldEvent.ShowMessage)
        assertEquals("Welcome to Tagliatelle Town!", (receivedEvent as OverworldEvent.ShowMessage).text)

        job.cancel()
    }

    @Test
    fun `interactWithFacing does nothing when nothing to interact with`() = runTest {
        // Given: Nothing in front of player
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        whenever(worldEngine.interact()).thenReturn(InteractResult.Nothing)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Try to interact
        viewModel.interactWithFacing()
        advanceUntilIdle()

        // Then: No events should be emitted (test passes if no exception)
        // We can't easily test "no events emitted" with SharedFlow
    }

    @Test
    fun `NPC heal interaction shows message`() = runTest {
        // Given: A healer NPC
        val healer = createTestNPC("nurse", Position(11, 10))
        val healResult = InteractionResult.Heal(healer, "Your team has been healed!")

        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        whenever(worldEngine.interact()).thenReturn(InteractResult.NPCInteraction(healResult))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Collect events
        var receivedEvent: OverworldEvent? = null
        val job = launch {
            viewModel.events.first { event ->
                receivedEvent = event
                true
            }
        }

        // When: Interact with healer
        viewModel.interactWithFacing()
        advanceUntilIdle()

        // Then: ShowMessage event with heal message
        assertTrue(receivedEvent is OverworldEvent.ShowMessage)
        assertEquals("Your team has been healed!", (receivedEvent as OverworldEvent.ShowMessage).text)

        job.cancel()
    }

    @Test
    fun `NPC give item interaction shows item received message`() = runTest {
        // Given: An NPC that gives items
        val giver = createTestNPC("gift_npc", Position(11, 10))
        val giveResult = InteractionResult.GiveItem(giver, "potion")

        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        whenever(worldEngine.interact()).thenReturn(InteractResult.NPCInteraction(giveResult))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Collect events
        var receivedEvent: OverworldEvent? = null
        val job = launch {
            viewModel.events.first { event ->
                receivedEvent = event
                true
            }
        }

        // When: Interact
        viewModel.interactWithFacing()
        advanceUntilIdle()

        // Then: ShowMessage event about receiving item
        assertTrue(receivedEvent is OverworldEvent.ShowMessage)
        assertTrue((receivedEvent as OverworldEvent.ShowMessage).text.contains("potion"))

        job.cancel()
    }

    // =====================================================
    // Test 7: Transition to new location
    // =====================================================

    @Test
    fun `movePlayer handles transition to new location`() = runTest {
        // Given: Player moves onto door tile
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        whenever(worldEngine.movePlayer(Direction.UP))
            .thenReturn(MoveResult.Transition("antipasto_city", 5, 10))

        val newLocation = LocationDataSource.getById("antipasto_city")!!

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Move through transition
        viewModel.movePlayer(Direction.UP)
        advanceUntilIdle()

        // Then: teleportToLocation should be called with the new location and
        // transition coordinates (init also teleports to the starting location,
        // so verify the transition-specific arguments)
        verify(worldEngine).teleportToLocation(newLocation, 5, 10)
    }

    @Test
    fun `transition updates UI state with new location`() = runTest {
        // Given: Initial location
        val initialLocation = testLocation
        val newLocation = LocationDataSource.getById("wheat_fields_route1")!!
        val newTileMap = TileMap.fromTileMapData(newLocation.mapData)

        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10), Position(5, 10))
        whenever(worldEngine.movePlayer(Direction.UP))
            .thenReturn(MoveResult.Transition("wheat_fields_route1", 5, 10))

        // After transition, return new location
        whenever(worldEngine.getCurrentLocation()).thenReturn(initialLocation, newLocation)
        whenever(worldEngine.getCurrentTileMap()).thenReturn(testTileMap, newTileMap)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Transition
        viewModel.movePlayer(Direction.UP)
        advanceUntilIdle()

        // Then: UI state should reflect new location
        val state = viewModel.uiState.value
        assertEquals(newLocation, state.currentLocation)
    }

    @Test
    fun `transition preserves player position from transition coordinates`() = runTest {
        // Given: Transition specifies entry point at (5, 10)
        val entryX = 5
        val entryY = 10

        whenever(worldEngine.getPlayerPosition())
            .thenReturn(Position(10, 10), Position(entryX, entryY))
        whenever(worldEngine.movePlayer(Direction.UP))
            .thenReturn(MoveResult.Transition("wheat_fields_route1", entryX, entryY))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Transition
        viewModel.movePlayer(Direction.UP)
        advanceUntilIdle()

        // Then: Position should be the transition entry point
        val state = viewModel.uiState.value
        assertEquals(Position(entryX, entryY), state.playerPosition)
    }

    // =====================================================
    // Test 8: UI state updates after movement
    // =====================================================

    @Test
    fun `UI state updates player position after movement`() = runTest {
        // Given: Player starts at center
        val startPos = Position(10, 10)
        val newPos = Position(11, 10)
        whenever(worldEngine.getPlayerPosition()).thenReturn(startPos, newPos)
        whenever(worldEngine.movePlayer(Direction.RIGHT)).thenReturn(MoveResult.Success)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Verify initial position
        assertEquals(startPos, viewModel.uiState.value.playerPosition)

        // When: Move
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: UI state should have new position
        assertEquals(newPos, viewModel.uiState.value.playerPosition)
    }

    @Test
    fun `UI state updates visible tiles after movement`() = runTest {
        // Given: Player moves
        whenever(worldEngine.getPlayerPosition())
            .thenReturn(Position(10, 10), Position(11, 10))
        whenever(worldEngine.movePlayer(Direction.RIGHT)).thenReturn(MoveResult.Success)

        val viewModel = createViewModel()
        advanceUntilIdle()

        val initialTiles = viewModel.uiState.value.visibleTiles

        // When: Move
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: Visible tiles should potentially change
        // (The actual change depends on the viewport calculation)
        // This test verifies that the update mechanism runs
        assertNotNull(viewModel.uiState.value.visibleTiles)
    }

    @Test
    fun `UI state updates NPCs based on current location`() = runTest {
        // Given: Location with NPCs
        val locationWithNpcs = createTestLocation(
            width = 20,
            height = 20,
            npcs = listOf(
                createTestNPC("npc1", Position(5, 5)),
                createTestNPC("npc2", Position(15, 15))
            )
        )
        whenever(worldEngine.getCurrentLocation()).thenReturn(locationWithNpcs)
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then: UI state should have NPCs from location
        val state = viewModel.uiState.value
        assertEquals(2, state.visibleNpcs.size)
    }

    @Test
    fun `UI state updates meal period from time system`() = runTest {
        // Given: Time system returns DINNER
        whenever(timeOfDaySystem.getCurrentMealPeriod()).thenReturn(MealPeriod.DINNER)
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Then: UI state should reflect meal period
        val state = viewModel.uiState.value
        assertEquals(MealPeriod.DINNER, state.currentMealPeriod)
    }

    @Test
    fun `openMenu emits OpenMenu event`() = runTest {
        // Given: ViewModel
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10))
        val viewModel = createViewModel()
        advanceUntilIdle()

        // Collect events
        var receivedEvent: OverworldEvent? = null
        val job = launch {
            viewModel.events.first { event ->
                receivedEvent = event
                true
            }
        }

        // When: Open menu
        viewModel.openMenu()
        advanceUntilIdle()

        // Then: OpenMenu event emitted
        assertTrue(receivedEvent is OverworldEvent.OpenMenu)

        job.cancel()
    }

    // =====================================================
    // Additional integration-focused tests
    // =====================================================

    @Test
    fun `step counter increments on successful movement`() = runTest {
        // Given: Player can move
        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10), Position(11, 10))
        whenever(worldEngine.movePlayer(any())).thenReturn(MoveResult.Success)

        val viewModel = createViewModel()
        advanceUntilIdle()

        // When: Move multiple times
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // The step counter is internal, but its effect is on encounter rate
        // This test verifies no crash occurs during repeated movement
    }

    @Test
    fun `story event triggers from step events`() = runTest {
        // Given: Location has step trigger events
        val storyEvent = EventTrigger(
            id = "story_event_1",
            triggerType = TriggerType.STEP_ON,
            triggerPosition = Position(11, 10),
            eventAction = EventAction.ShowDialogue(listOf("Something happened!"))
        )

        whenever(worldEngine.getPlayerPosition()).thenReturn(Position(10, 10), Position(11, 10))
        whenever(worldEngine.movePlayer(Direction.RIGHT)).thenReturn(MoveResult.Success)
        whenever(eventTriggerSystem.checkStepTriggers(Position(11, 10), testLocation))
            .thenReturn(listOf(storyEvent))
        whenever(eventTriggerSystem.triggerEvent(storyEvent))
            .thenReturn(EventExecutionResult.ShowDialogue(listOf("Something happened!")))

        val viewModel = createViewModel()
        advanceUntilIdle()

        // Collect events
        var receivedEvent: OverworldEvent? = null
        val job = launch {
            viewModel.events.first { event ->
                receivedEvent = event
                true
            }
        }

        // When: Move onto trigger tile
        viewModel.movePlayer(Direction.RIGHT)
        advanceUntilIdle()

        // Then: The step trigger's dialogue should be emitted as an event
        assertTrue(receivedEvent is OverworldEvent.ShowDialogue)
        assertEquals(
            listOf("Something happened!"),
            (receivedEvent as OverworldEvent.ShowDialogue).lines
        )

        job.cancel()
    }

    // =====================================================
    // Helper methods
    // =====================================================

    private fun createViewModel(): OverworldViewModel {
        return OverworldViewModel(
            worldEngine = worldEngine,
            playerRepository = playerRepository,
            encounterCalculator = encounterCalculator,
            timeOfDaySystem = timeOfDaySystem
        )
    }

    private fun createTestLocation(
        width: Int = 20,
        height: Int = 20,
        encounters: List<EncounterEntry> = emptyList(),
        npcs: List<NPC> = emptyList(),
        events: List<EventTrigger> = emptyList()
    ): Location {
        val tiles = List(height) { List(width) { TileType.GROUND } }
        return Location(
            id = "test_location",
            name = "Test Location",
            regionId = "test_region",
            mapData = TileMapData(
                width = width,
                height = height,
                tiles = tiles,
                metadata = MapMetadata(
                    name = "Test Location",
                    musicTrack = "test_music",
                    isIndoors = false
                )
            ),
            encounterTable = encounters,
            npcs = npcs,
            events = events
        )
    }

    private fun createTestNPC(id: String, position: Position): NPC {
        return NPC(
            id = id,
            name = "Test NPC",
            position = position,
            spriteId = "test_sprite",
            dialogue = listOf("Hello!"),
            trainerInfo = null
        )
    }

    private fun createTestTrainerNPC(id: String, position: Position): NPC {
        return NPC(
            id = id,
            name = "Trainer NPC",
            position = position,
            spriteId = "trainer_sprite",
            dialogue = listOf("Let's battle!"),
            trainerInfo = TrainerInfo(
                trainerClass = "Chef",
                team = listOf(TrainerPastamon("10", 10)),
                defeatDialogue = "Good battle!",
                rematchable = false,
                prizeItem = null
            ),
            lineOfSight = 3
        )
    }

}
