package com.pastamon.presentation.screens.battle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pastamon.data.datasource.ItemCategory
import com.pastamon.data.datasource.ItemDataSource
import com.pastamon.data.datasource.LearnsetDataSource
import com.pastamon.data.datasource.MoveDataSource
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.data.local.database.dao.InventoryDao
import com.pastamon.domain.model.battle.Move
import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.battle.SauceCoat
import com.pastamon.domain.model.battle.StatusEffect
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.domain.repository.BattleRepository
import com.pastamon.domain.repository.PastamonRepository
import com.pastamon.engine.battle.BattleEngine
import com.pastamon.engine.encounter.CatchCalculator
import com.pastamon.engine.encounter.EncounterCalculator
import com.pastamon.presentation.screens.battle.BattlePhase
import com.pastamon.presentation.screens.battle.BattleResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class BattleViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val battleEngine: BattleEngine,
    private val battleRepository: BattleRepository,
    private val pastamonRepository: PastamonRepository,
    private val encounterCalculator: EncounterCalculator,
    private val catchCalculator: CatchCalculator,
    private val inventoryDao: InventoryDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(BattleUiState())
    val uiState: StateFlow<BattleUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BattleUiEvent>()
    val events: SharedFlow<BattleUiEvent> = _events.asSharedFlow()

    private var isWildBattle = false
    private var wildPastamon: PastamonInstance? = null

    // Current battle state managed by ViewModel since BattleEngine is stateless
    private var currentBattleState: BattleEngine.BattleState? = null

    init {
        // Get battle parameters from navigation
        val enemyTrainerId = savedStateHandle.get<String>("enemy")
        val wildPastamonId = savedStateHandle.get<Int>("wild")

        viewModelScope.launch {
            if (wildPastamonId != null && wildPastamonId > 0) {
                startWildBattle(wildPastamonId)
            } else if (enemyTrainerId != null) {
                startTrainerBattle(enemyTrainerId)
            }
        }
    }

    private suspend fun startWildBattle(speciesId: Int) {
        isWildBattle = true

        // Get player party
        val party = pastamonRepository.getParty().first()

        // Generate wild Pastamon
        val level = party.firstOrNull()?.level ?: 5
        wildPastamon = encounterCalculator.generateWildPastamon(speciesId, level)

        // Convert party to BattlePastamon
        val playerTeam = party.map { instance ->
            convertToBattlePastamon(instance)
        }
        val wildTeam = listOf(convertToBattlePastamon(wildPastamon!!))

        // Initialize battle
        currentBattleState = battleEngine.initializeBattle(
            playerTeam = playerTeam,
            opponentTeam = wildTeam,
            isWildBattle = true
        )

        // Update UI state
        currentBattleState?.let { updateUiStateFromEngine(it) }

        // Show wild encounter message
        showMessage("A wild ${wildPastamon!!.displayName} appeared!")
    }

    private suspend fun startTrainerBattle(trainerId: String) {
        isWildBattle = false

        val party = pastamonRepository.getParty().first()
        val enemyTeam = battleRepository.getTrainerTeam(trainerId)

        // Convert to BattlePastamon
        val playerTeam = party.map { instance ->
            convertToBattlePastamon(instance)
        }
        val opponentTeam = enemyTeam.map { instance ->
            convertToBattlePastamon(instance)
        }

        currentBattleState = battleEngine.initializeBattle(
            playerTeam = playerTeam,
            opponentTeam = opponentTeam,
            isWildBattle = false
        )

        // Update UI state
        currentBattleState?.let { updateUiStateFromEngine(it) }
    }

    fun onMoveSelected(moveId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(currentPhase = BattlePhase.ANIMATING) }

            val state = currentBattleState ?: return@launch
            val playerPastamon = state.playerSide.activePastamon ?: return@launch
            val move = playerPastamon.moves.find { it.id == moveId } ?: return@launch

            val playerAction = BattleEngine.BattleAction.UseMove(move)
            val turnResult = battleEngine.processTurnWithAI(state, playerAction)

            currentBattleState = turnResult.newState
            processEngineEvents(turnResult.events)
            updateUiStateFromEngine(turnResult.newState)

            if (turnResult.newState.isOver) {
                handleBattleEndFromEngine(turnResult.newState.battleResult)
            } else {
                _uiState.update { it.copy(currentPhase = BattlePhase.SELECTING_ACTION) }
            }
        }
    }

    fun onSwitchPastamon(index: Int) {
        viewModelScope.launch {
            val state = currentBattleState ?: return@launch

            // Mirror the engine's switch validation: must be a different,
            // non-fainted team member (BattleEngine.executeSwitchAction).
            val target = state.playerSide.team.getOrNull(index)
            if (target == null || target.isFainted || index == state.playerSide.activePastamonIndex) {
                return@launch
            }

            _uiState.update { it.copy(showTeamSelector = false, currentPhase = BattlePhase.ANIMATING) }

            val playerAction = BattleEngine.BattleAction.SwitchPastamon(index)
            val turnResult = battleEngine.processTurnWithAI(state, playerAction)

            currentBattleState = turnResult.newState
            processEngineEvents(turnResult.events)
            updateUiStateFromEngine(turnResult.newState)

            if (turnResult.newState.isOver) {
                handleBattleEndFromEngine(turnResult.newState.battleResult)
            } else {
                _uiState.update { it.copy(currentPhase = BattlePhase.SELECTING_ACTION) }
            }
        }
    }

    fun onCatchAttempt(bowlId: String) {
        if (!isWildBattle) return

        viewModelScope.launch {
            _uiState.update { it.copy(currentPhase = BattlePhase.ANIMATING) }

            val target = wildPastamon ?: return@launch
            val state = currentBattleState ?: return@launch
            val enemyPastamon = state.opponentSide.activePastamon
            val statusEffect = enemyPastamon?.statusState?.effect
            val targetSpecies = PastamonDataSource.getById(target.speciesId) ?: return@launch

            val result = catchCalculator.attemptCatch(target, targetSpecies, bowlId, statusEffect)

            // Animate shakes
            showMessage("You threw a ${ItemDataSource.getById(bowlId)?.name}!")
            delay(500)

            repeat(result.shakeCount) {
                _events.emit(BattleUiEvent.BowlShake)
                delay(500)
            }

            if (result.success) {
                showMessage("Gotcha! ${target.displayName} was caught!")

                // Save caught Pastamon
                val caughtPastamon = target.copy(
                    caughtLocation = "Current Location", // Would get actual location
                    caughtTime = System.currentTimeMillis(),
                    originalTrainer = "Player" // Would get actual name
                )
                pastamonRepository.savePastamon(caughtPastamon)

                handleBattleEnd(BattleResult.Caught)
            } else {
                showMessage("Oh no! It broke free!")

                // Enemy gets a turn - process with catch action
                val playerAction = BattleEngine.BattleAction.Catch(bowlId)
                val turnResult = battleEngine.processTurnWithAI(state, playerAction)

                currentBattleState = turnResult.newState
                processEngineEvents(turnResult.events)
                updateUiStateFromEngine(turnResult.newState)

                if (turnResult.newState.isOver) {
                    handleBattleEndFromEngine(turnResult.newState.battleResult)
                } else {
                    _uiState.update { it.copy(currentPhase = BattlePhase.SELECTING_ACTION) }
                }
            }
        }
    }

    fun onFlee() {
        if (!isWildBattle) {
            showMessage("Can't run from a trainer battle!")
            return
        }

        viewModelScope.launch {
            val state = currentBattleState ?: return@launch

            val playerAction = BattleEngine.BattleAction.Flee
            val turnResult = battleEngine.processTurnWithAI(state, playerAction)

            currentBattleState = turnResult.newState
            processEngineEvents(turnResult.events)

            when (turnResult.newState.battleResult) {
                BattleEngine.BattleResult.Fled -> {
                    showMessage("Got away safely!")
                    handleBattleEnd(BattleResult.Fled)
                }
                null -> {
                    showMessage("Can't escape!")
                    updateUiStateFromEngine(turnResult.newState)
                    _uiState.update { it.copy(currentPhase = BattlePhase.SELECTING_ACTION) }
                }
                else -> {
                    handleBattleEndFromEngine(turnResult.newState.battleResult)
                }
            }
        }
    }

    fun onFightPressed() {
        _uiState.update { it.copy(showMoveSelector = true) }
    }

    fun onBackFromMoves() {
        _uiState.update { it.copy(showMoveSelector = false) }
    }

    fun onBagPressed() {
        viewModelScope.launch {
            // Only catching bowls are usable in battle: the engine's UseItem action
            // is not implemented yet, so healing/freshness items are excluded.
            val bowls = inventoryDao.getAllSync()
                .filter { it.quantity > 0 }
                .mapNotNull { entity ->
                    val item = ItemDataSource.getById(entity.itemId) ?: return@mapNotNull null
                    if (item.category != ItemCategory.PASTA_BOWL) return@mapNotNull null
                    BattleBagItemUi(
                        id = item.id,
                        name = item.name,
                        description = item.description,
                        quantity = entity.quantity
                    )
                }
            _uiState.update { it.copy(bagItems = bowls, showBagMenu = true) }
        }
    }

    fun onBackFromBag() {
        _uiState.update { it.copy(showBagMenu = false) }
    }

    fun onBagItemSelected(bowlId: String) {
        // Bowls can't be used against a trainer's Pastamon (UI disables them too).
        if (!isWildBattle) return

        viewModelScope.launch {
            // Consume one bowl; onCatchAttempt does not touch inventory itself.
            val removed = inventoryDao.removeQuantity(bowlId, 1)
            if (removed > 0) {
                _uiState.update { it.copy(showBagMenu = false) }
                onCatchAttempt(bowlId)
            }
        }
    }

    fun onPastamonPressed() {
        _uiState.update { it.copy(showTeamSelector = true) }
    }

    fun onBackFromTeam() {
        _uiState.update { it.copy(showTeamSelector = false) }
    }

    // Helper function to convert PastamonInstance to BattleEngine.BattlePastamon
    private fun convertToBattlePastamon(instance: PastamonInstance): BattleEngine.BattlePastamon {
        val species = PastamonDataSource.getById(instance.speciesId)
            ?: throw IllegalArgumentException("Unknown species: ${instance.speciesId}")
        val effectiveStats = instance.calculateEffectiveStats(species.baseStats)

        // Try to load moves from instance, fallback to species default moves if empty
        var moves = instance.moves.mapNotNull { moveId -> MoveDataSource.getById(moveId) }

        // If no valid moves found (e.g., from old save with invalid move IDs),
        // use the species' recommended moveset for this level
        if (moves.isEmpty()) {
            val defaultMoveIds = LearnsetDataSource.getRecommendedMoveset(instance.speciesId, instance.level)
            moves = defaultMoveIds.mapNotNull { moveId -> MoveDataSource.getById(moveId) }
        }

        // Final fallback: give at least one basic move
        if (moves.isEmpty()) {
            MoveDataSource.getById("flour_puff")?.let { moves = listOf(it) }
        }

        return BattleEngine.BattlePastamon(
            id = instance.id.toString(),
            species = species,
            level = instance.level,
            moves = moves,
            currentHp = instance.currentHp,
            maxHp = effectiveStats.hp,
            stats = effectiveStats,
            abilityId = species.ability,
            freshness = instance.freshness / 100f
        )
    }

    // Helper function to update UI state from engine state
    private fun updateUiStateFromEngine(battleState: BattleEngine.BattleState) {
        val playerPastamon = battleState.playerSide.activePastamon ?: return
        val enemyPastamon = battleState.opponentSide.activePastamon ?: return

        _uiState.update { current ->
            current.copy(
                playerPastamon = playerPastamon.toUiModel(),
                enemyPastamon = enemyPastamon.toUiModel(),
                playerTeam = battleState.playerSide.team.map { it.toUiModel() },
                playerActiveIndex = battleState.playerSide.activePastamonIndex,
                enemyTeam = battleState.opponentSide.team.map { it.toUiModel() },
                currentTemperature = battleState.temperature.temperature,
                availableMoves = playerPastamon.moves.map { move ->
                    move.toUiModel()
                },
                canCatch = battleState.isWildBattle
            )
        }
    }

    // Helper function to process engine events and show messages
    private suspend fun processEngineEvents(events: List<BattleEngine.BattleLogEntry>) {
        events.forEach { entry ->
            when (entry.type) {
                BattleEngine.LogType.SUPER_EFFECTIVE -> showMessage("It's super effective!")
                BattleEngine.LogType.NOT_EFFECTIVE -> showMessage("It's not very effective...")
                BattleEngine.LogType.FAINT -> showMessage(entry.message)
                BattleEngine.LogType.CRITICAL -> showMessage("A critical hit!")
                else -> showMessage(entry.message)
            }
            delay(1000) // Message display time
        }
    }

    // Helper function to convert engine battle result to UI battle result
    private suspend fun handleBattleEndFromEngine(result: BattleEngine.BattleResult?) {
        val domainResult = when (result) {
            BattleEngine.BattleResult.PlayerWin -> BattleResult.Victory
            BattleEngine.BattleResult.OpponentWin -> BattleResult.Defeat
            BattleEngine.BattleResult.Fled -> BattleResult.Fled
            is BattleEngine.BattleResult.Caught -> BattleResult.Caught
            BattleEngine.BattleResult.Draw, null -> BattleResult.Victory
        }
        handleBattleEnd(domainResult)
    }

    private suspend fun handleBattleEnd(result: BattleResult) {
        _uiState.update { it.copy(
            currentPhase = BattlePhase.BATTLE_END,
            result = result
        )}

        when (result) {
            BattleResult.Victory -> {
                showMessage("You won!")
                // Calculate rewards, exp, etc.
            }
            BattleResult.Defeat -> showMessage("You lost...")
            BattleResult.Fled -> { /* Already handled */ }
            BattleResult.Caught -> { /* Already handled */ }
        }

        delay(2000)
        _events.emit(BattleUiEvent.BattleComplete(result))
    }

    private fun showMessage(message: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(
                battleMessages = it.battleMessages + message,
                currentPhase = BattlePhase.SHOWING_MESSAGE
            )}
        }
    }

    // Extension function to convert BattleEngine.BattlePastamon to UI model
    private fun BattleEngine.BattlePastamon.toUiModel(): BattlePastamonUi {
        return BattlePastamonUi(
            name = species.name,
            level = level,
            currentHp = currentHp,
            maxHp = maxHp,
            hpPercent = currentHp.toFloat() / maxHp,
            types = species.types,
            statusEffect = statusState?.effect,
            sauceCoat = activeSauce?.let { sauce ->
                SauceCoat(sauce.type, sauce.turnsRemaining)
            }
        )
    }

    // Extension function to convert Move to UI model
    private fun Move.toUiModel(): MoveUi {
        return MoveUi(
            id = id,
            name = name,
            type = type,
            category = category,
            power = power,
            accuracy = accuracy,
            pp = pp,
            maxPp = pp
        )
    }
}

sealed class BattleUiEvent {
    data object BowlShake : BattleUiEvent()
    data class BattleComplete(val result: BattleResult) : BattleUiEvent()
    data class ShowAnimation(val type: String) : BattleUiEvent()
}

data class BattlePastamonUi(
    val name: String,
    val level: Int,
    val currentHp: Int,
    val maxHp: Int,
    val hpPercent: Float,
    val types: List<PastamonType>,
    val statusEffect: StatusEffect?,
    val sauceCoat: SauceCoat?
)

data class MoveUi(
    val id: String,
    val name: String,
    val type: PastamonType,
    val category: MoveCategory,
    val power: Int?,
    val accuracy: Int?,
    val pp: Int,
    val maxPp: Int
)

data class BattleBagItemUi(
    val id: String,
    val name: String,
    val description: String,
    val quantity: Int
)
