package com.pastamon.presentation.screens.overworld

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pastamon.data.datasource.LocationDataSource
import com.pastamon.domain.model.world.Direction
import com.pastamon.domain.model.world.EncounterConditions
import com.pastamon.domain.model.world.EncounterTable
import com.pastamon.domain.model.world.Location
import com.pastamon.domain.model.world.MealPeriod
import com.pastamon.domain.model.world.NPC
import com.pastamon.domain.model.world.Position
import com.pastamon.domain.model.world.TileType
import com.pastamon.domain.model.world.WildEncounter
import com.pastamon.domain.repository.PlayerRepository
import com.pastamon.engine.encounter.EncounterCalculator
import com.pastamon.engine.world.EncounterResult
import com.pastamon.engine.world.InteractResult
import com.pastamon.engine.world.InteractionResult
import com.pastamon.engine.world.MoveResult
import com.pastamon.engine.world.Tile
import com.pastamon.engine.world.TileMap
import com.pastamon.engine.world.TimeOfDaySystem
import com.pastamon.engine.world.WorldEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@HiltViewModel
class OverworldViewModel @Inject constructor(
    private val worldEngine: WorldEngine,
    private val playerRepository: PlayerRepository,
    private val encounterCalculator: EncounterCalculator,
    private val timeOfDaySystem: TimeOfDaySystem
) : ViewModel() {

    private val _uiState = MutableStateFlow(OverworldUiState())
    val uiState: StateFlow<OverworldUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<OverworldEvent>()
    val events: SharedFlow<OverworldEvent> = _events.asSharedFlow()

    private var stepCounter = 0

    init {
        loadCurrentLocation()
        observeTimeOfDay()
    }

    fun movePlayer(direction: Direction) {
        viewModelScope.launch {
            val moveResult = worldEngine.movePlayer(direction)
            when (moveResult) {
                is MoveResult.Success, is MoveResult.Jumped -> {
                    stepCounter++
                    updatePlayerPosition()
                    refreshMealPeriod()
                    checkForEncounter()
                    checkForEvents()
                }
                is MoveResult.Encounter -> {
                    _events.emit(OverworldEvent.WildEncounter(moveResult.encounter.pastamonId))
                }
                is MoveResult.Transition -> {
                    handleTransition(moveResult.locationId, moveResult.x, moveResult.y)
                }
                is MoveResult.Blocked, is MoveResult.BlockedByNPC, is MoveResult.Error -> {
                    // Movement blocked, no action needed
                }
            }
        }
    }

    fun interactWithFacing() {
        viewModelScope.launch {
            val interactResult = worldEngine.interact()
            handleInteractResult(interactResult)
        }
    }

    fun openMenu() {
        // _events has no buffer or replay, so tryEmit would either drop the
        // event (no subscribers yet) or fail (subscribers can't be resumed
        // without suspending). Emit from a coroutine like all other events.
        viewModelScope.launch {
            _events.emit(OverworldEvent.OpenMenu)
        }
    }

    private fun loadCurrentLocation() {
        viewModelScope.launch {
            // Try to get player with timeout, fall back to default location if no player exists
            val player = withTimeoutOrNull(2000L) {
                playerRepository.getPlayer().firstOrNull()
            }

            // Get location by ID, or fall back to starting town
            val locationId = player?.currentLocation ?: "tagliatelle_town"
            val location = LocationDataSource.getById(locationId)
                ?: LocationDataSource.getById("tagliatelle_town")

            if (location != null) {
                // Position priority:
                //   1) Saved player position for this location (when Player gains
                //      positionX/positionY fields, prefer those here).
                //   2) Location's defined spawn point (Location.spawnX/spawnY).
                //   3) Map center as last-resort fallback.
                // Current domain models do not yet expose (1) or (2), so we fall
                // through to (3) for now; the structure below makes it a one-line
                // change to wire in the saved/spawn coordinates once available.
                val savedX: Int? = null // TODO: player?.positionX when added
                val savedY: Int? = null // TODO: player?.positionY when added
                val spawnX: Int? = null // TODO: location.spawnX when added
                val spawnY: Int? = null // TODO: location.spawnY when added

                val x = savedX ?: spawnX ?: (location.mapData.width / 2)
                val y = savedY ?: spawnY ?: (location.mapData.height / 2)
                worldEngine.teleportToLocation(location, x, y)
            }

            updateUiStateFromWorld()
        }
    }

    private fun updateUiStateFromWorld() {
        val location = worldEngine.getCurrentLocation()
        val tileMap = worldEngine.getCurrentTileMap()
        val playerPos = worldEngine.getPlayerPosition()
        val playerDir = worldEngine.getPlayerDirection()

        _uiState.update {
            it.copy(
                currentLocation = location,
                playerPosition = playerPos,
                playerFacing = playerDir,
                visibleTiles = getVisibleTilesFromMap(tileMap, playerPos),
                visibleNpcs = location?.npcs ?: emptyList()
            )
        }
    }

    private fun updatePlayerPosition() {
        val location = worldEngine.getCurrentLocation()
        val tileMap = worldEngine.getCurrentTileMap()
        val playerPos = worldEngine.getPlayerPosition()
        val playerDir = worldEngine.getPlayerDirection()

        _uiState.update {
            it.copy(
                playerPosition = playerPos,
                playerFacing = playerDir,
                visibleTiles = getVisibleTilesFromMap(tileMap, playerPos),
                visibleNpcs = location?.npcs ?: emptyList()
            )
        }
    }

    private fun getVisibleTilesFromMap(tileMap: TileMap?, playerPos: Position): List<List<Tile>> {
        if (tileMap == null) return emptyList()

        // Tiles within visible range of the player. Sized generously so a
        // tall phone screen (which shows ~24 tiles vertically at the current
        // zoom) is fully covered; off-screen tiles are culled at draw time.
        val visibleRange = 16
        val tiles = mutableListOf<List<Tile>>()

        for (y in (playerPos.y - visibleRange)..(playerPos.y + visibleRange)) {
            val row = mutableListOf<Tile>()
            for (x in (playerPos.x - visibleRange)..(playerPos.x + visibleRange)) {
                tileMap.getTile(x, y)?.let { row.add(it) }
            }
            if (row.isNotEmpty()) {
                tiles.add(row)
            }
        }
        return tiles
    }

    private suspend fun checkForEncounter() {
        val location = worldEngine.getCurrentLocation() ?: return
        val encounterEntries = location.encounterTable
        if (encounterEntries.isEmpty()) return

        val tileMap = worldEngine.getCurrentTileMap() ?: return
        val playerPos = worldEngine.getPlayerPosition()
        val currentTile = tileMap.getTile(playerPos.x, playerPos.y) ?: return

        if (currentTile.type != TileType.GRASS) return

        // Convert List<EncounterEntry> to EncounterTable for the calculator
        val encounterTable = EncounterTable(
            locationId = location.id,
            encounters = encounterEntries.mapNotNull { entry ->
                val speciesId = entry.pastamonId.toIntOrNull()
                if (speciesId != null && speciesId > 0) {
                    WildEncounter(
                        speciesId = speciesId,
                        levelMin = entry.minLevel,
                        levelMax = entry.maxLevel,
                        weight = (entry.encounterRate * 100).toInt().coerceAtLeast(1),
                        conditions = EncounterConditions(
                            mealPeriods = entry.mealPeriods.map { it.name }.ifEmpty { null }
                        )
                    )
                } else {
                    null
                }
            },
            encounterRate = encounterEntries.firstOrNull()?.encounterRate ?: 0.1f
        )

        if (encounterCalculator.shouldEncounter(encounterTable, stepCounter)) {
            stepCounter = 0
            val encounter = encounterCalculator.generateEncounter(
                encounterTable,
                playerLevel = 10 // Would get from party
            )
            encounter?.let {
                _events.emit(OverworldEvent.WildEncounter(it.speciesId.toString()))
            }
        }
    }

    private suspend fun checkForEvents() {
        val eventSystem = worldEngine.getEventTriggerSystem()
        val location = worldEngine.getCurrentLocation() ?: return
        val playerPos = worldEngine.getPlayerPosition()

        val stepTriggers = eventSystem.checkStepTriggers(playerPos, location)
        for (event in stepTriggers) {
            val result = eventSystem.triggerEvent(event)
            handleEventResult(result)
        }
    }

    private suspend fun handleEventResult(result: com.pastamon.engine.world.EventExecutionResult) {
        when (result) {
            is com.pastamon.engine.world.EventExecutionResult.Warp -> {
                handleTransition(result.locationId, result.x, result.y)
            }
            is com.pastamon.engine.world.EventExecutionResult.ShowDialogue -> {
                if (result.lines.isNotEmpty()) {
                    _events.emit(OverworldEvent.ShowDialogue(result.lines))
                }
            }
            is com.pastamon.engine.world.EventExecutionResult.StartBattle -> {
                _events.emit(OverworldEvent.TrainerBattle(result.trainerId))
            }
            is com.pastamon.engine.world.EventExecutionResult.GiveItem -> {
                _events.emit(OverworldEvent.ShowMessage("Received ${result.itemId}!"))
            }
            is com.pastamon.engine.world.EventExecutionResult.HealTeam -> {
                _events.emit(OverworldEvent.ShowMessage(result.message))
            }
            is com.pastamon.engine.world.EventExecutionResult.Sequence -> {
                for (subResult in result.results) {
                    handleEventResult(subResult)
                }
            }
            else -> {
                // Other event types (PlaySound, PlayMusic, etc.) handled silently
            }
        }
    }

    private suspend fun handleInteractResult(result: InteractResult) {
        when (result) {
            is InteractResult.NPCInteraction -> {
                handleNPCInteractionResult(result.result)
            }
            is InteractResult.ReadSign -> {
                _events.emit(OverworldEvent.ShowMessage(result.text))
            }
            is InteractResult.PickupItem -> {
                _events.emit(OverworldEvent.ShowMessage("You found an item!"))
            }
            is InteractResult.EventTriggered -> {
                // Event was already processed by the engine
            }
            InteractResult.Nothing -> {
                // No interaction available
            }
        }
    }

    private suspend fun handleNPCInteractionResult(result: InteractionResult) {
        // Handle based on the InteractionResult from the NPC controller
        when (result) {
            is InteractionResult.Dialogue -> {
                _events.emit(OverworldEvent.ShowMessage(result.text))
            }
            is InteractionResult.TrainerBattle -> {
                _events.emit(OverworldEvent.TrainerBattle(result.npc.id))
            }
            is InteractionResult.Shop -> {
                _events.emit(OverworldEvent.OpenShop(result.shopId))
            }
            is InteractionResult.Heal -> {
                _events.emit(OverworldEvent.ShowMessage(result.message))
            }
            is InteractionResult.GiveItem -> {
                _events.emit(OverworldEvent.ShowMessage("You received ${result.itemId}!"))
            }
            is InteractionResult.StartQuest -> {
                _events.emit(OverworldEvent.StoryEvent(result.questId))
            }
        }
    }

    private suspend fun handleTransition(locationId: String, x: Int, y: Int) {
        val newLocation = LocationDataSource.getById(locationId)
        if (newLocation != null) {
            worldEngine.teleportToLocation(newLocation, x, y)
            updateUiStateFromWorld()
        }
    }

    private fun observeTimeOfDay() {
        refreshMealPeriod()
    }

    /**
     * Refreshes the current meal period. Called at load and after each
     * successful step; the period only changes a few times per game day,
     * so polling on a timer isn't necessary.
     */
    private fun refreshMealPeriod() {
        val currentPeriod = timeOfDaySystem.getCurrentMealPeriod()
        _uiState.update { it.copy(currentMealPeriod = currentPeriod) }
    }
}

data class OverworldUiState(
    val currentLocation: Location? = null,
    val playerPosition: Position = Position(0, 0),
    val playerFacing: Direction = Direction.DOWN,
    val visibleTiles: List<List<Tile>> = emptyList(),
    val visibleNpcs: List<NPC> = emptyList(),
    val currentMealPeriod: MealPeriod = MealPeriod.LUNCH,
    val isLoading: Boolean = false
)

sealed class OverworldEvent {
    data class WildEncounter(val pastamonId: String) : OverworldEvent()
    data class TrainerBattle(val trainerId: String) : OverworldEvent()
    data class ShowMessage(val text: String) : OverworldEvent()
    data class ShowDialogue(val lines: List<String>) : OverworldEvent()
    data class OpenShop(val shopId: String) : OverworldEvent()
    data class StoryEvent(val eventId: String) : OverworldEvent()
    data object OpenMenu : OverworldEvent()
}

sealed class Interactable {
    data class NPC(val npc: com.pastamon.domain.model.world.NPC) : Interactable()
    data class Sign(val text: String) : Interactable()
    data class Door(val targetLocation: String) : Interactable()
    data class Item(val itemId: String) : Interactable()
}
