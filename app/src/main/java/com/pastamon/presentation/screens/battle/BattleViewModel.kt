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
import com.pastamon.domain.model.pastamon.StatusCondition
import com.pastamon.domain.repository.BattleRepository
import com.pastamon.domain.repository.PastamonRepository
import com.pastamon.domain.usecase.catching.AttemptCatchUseCase
import com.pastamon.domain.usecase.catching.BowlType
import com.pastamon.engine.battle.BattleEngine
import com.pastamon.engine.encounter.EncounterCalculator
import com.pastamon.presentation.navigation.Screen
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
    private val attemptCatchUseCase: AttemptCatchUseCase,
    private val inventoryDao: InventoryDao
) : ViewModel() {

    private val _uiState = MutableStateFlow(BattleUiState())
    val uiState: StateFlow<BattleUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BattleUiEvent>()
    val events: SharedFlow<BattleUiEvent> = _events.asSharedFlow()

    private var isWildBattle = false
    private var wildPastamon: PastamonInstance? = null

    // True while a turn is being processed (engine events are auto-advancing);
    // message taps must not change phase mid-turn.
    private var isProcessingTurn = false

    // Debounce flag: blocks duplicate move taps until the turn resolves.
    private var moveJustSelected = false

    // Current battle state managed by ViewModel since BattleEngine is stateless
    private var currentBattleState: BattleEngine.BattleState? = null

    init {
        // Get battle parameters from navigation. Both args are registered as
        // nullable strings in NavGraph, so the wild species id must be parsed.
        val enemyTrainerId = savedStateHandle.get<String>(Screen.Battle.ARG_ENEMY_TRAINER_ID)
        val wildPastamonId = savedStateHandle.get<String>(Screen.Battle.ARG_WILD_PASTAMON_ID)?.toIntOrNull()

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
        // Debounce: ignore taps while a turn is already resolving.
        if (isProcessingTurn || moveJustSelected) return
        val state = currentBattleState ?: return
        val playerPastamon = state.playerSide.activePastamon ?: return
        val move = playerPastamon.moves.find { it.id == moveId } ?: return

        moveJustSelected = true
        viewModelScope.launch {
            _uiState.update { it.copy(showMoveSelector = false, currentPhase = BattlePhase.ANIMATING) }
            isProcessingTurn = true
            try {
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
            } finally {
                isProcessingTurn = false
                moveJustSelected = false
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
            isProcessingTurn = true
            try {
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
            } finally {
                isProcessingTurn = false
            }
        }
    }

    fun onCatchAttempt(bowlId: String) {
        if (!isWildBattle) return

        val target = wildPastamon ?: return
        val state = currentBattleState ?: return
        val targetSpecies = PastamonDataSource.getById(target.speciesId) ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(currentPhase = BattlePhase.ANIMATING) }
            isProcessingTurn = true
            try {
                // Sync the wild Pastamon's in-battle status onto the instance so
                // the catch use case applies the correct status bonus. The engine
                // tracks status as StatusEffect; map it to the domain StatusCondition.
                val enemyPastamon = state.opponentSide.activePastamon
                val battleStatus = enemyPastamon?.statusState?.effect?.toStatusCondition()
                val enemyCurrentHp = enemyPastamon?.currentHp ?: target.currentHp
                val catchTarget = target.copy(
                    currentHp = enemyCurrentHp,
                    statusCondition = battleStatus
                )

                val result = attemptCatchUseCase(
                    target = catchTarget,
                    targetSpecies = targetSpecies,
                    bowlType = BowlType.fromItemId(bowlId),
                    currentHp = enemyCurrentHp,
                    turnCount = state.turnNumber
                )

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
            } finally {
                isProcessingTurn = false
            }
        }
    }

    fun onFlee() {
        if (!isWildBattle) {
            showMessage("Can't run from a trainer battle!")
            return
        }

        val state = currentBattleState ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(currentPhase = BattlePhase.ANIMATING) }
            isProcessingTurn = true
            try {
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
            } finally {
                isProcessingTurn = false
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
                isWildBattle = battleState.isWildBattle,
                canCatch = battleState.isWildBattle
            )
        }
    }

    /**
     * Replays the engine's turn log, interleaving each message with the
     * matching animation so every move plays its own type-themed effect, the
     * attacker lunges, the target recoils, and faints/heals are shown. Timing
     * lives here (the engine is stateless and the screen's animations are
     * self-terminating), so each step waits long enough for its animation to
     * land before the next message appears.
     */
    private suspend fun processEngineEvents(events: List<BattleEngine.BattleLogEntry>) {
        // A critical-hit entry precedes the damage entry it belongs to; remember
        // it so the single recoil animation can be escalated rather than firing
        // a separate shake for the crit and then the damage.
        var pendingCritical = false

        for (entry in events) {
            when (entry.type) {
                BattleEngine.LogType.MOVE_USED -> {
                    showMessage(entry.message)
                    val move = entry.move
                    if (move != null) {
                        _events.emit(
                            BattleUiEvent.MoveUsed(
                                moveType = move.type,
                                category = move.category,
                                byPlayer = entry.sourceIsPlayer ?: true
                            )
                        )
                        delay(moveAnimationDelay(move.category))
                    } else {
                        delay(MESSAGE_DELAY_MS)
                    }
                }

                BattleEngine.LogType.CRITICAL -> {
                    pendingCritical = true
                    showMessage("A critical hit!")
                    delay(SHORT_DELAY_MS)
                }

                BattleEngine.LogType.SUPER_EFFECTIVE -> {
                    showMessage("It's super effective!")
                    delay(SHORT_DELAY_MS)
                }

                BattleEngine.LogType.NOT_EFFECTIVE -> {
                    showMessage("It's not very effective...")
                    delay(SHORT_DELAY_MS)
                }

                BattleEngine.LogType.DAMAGE -> {
                    entry.targetIsPlayer?.let { onPlayer ->
                        _events.emit(BattleUiEvent.Hit(onPlayer = onPlayer, critical = pendingCritical))
                    }
                    pendingCritical = false
                    showMessage(entry.message)
                    delay(HIT_DELAY_MS)
                }

                BattleEngine.LogType.FAINT -> {
                    entry.targetIsPlayer?.let { onPlayer ->
                        _events.emit(BattleUiEvent.Fainted(onPlayer = onPlayer))
                    }
                    showMessage(entry.message)
                    delay(FAINT_DELAY_MS)
                }

                BattleEngine.LogType.HEALING -> {
                    _events.emit(
                        BattleUiEvent.StatusFx(
                            onPlayer = entry.targetIsPlayer ?: true,
                            kind = StatusFxKind.HEAL
                        )
                    )
                    showMessage(entry.message)
                    delay(STATUS_DELAY_MS)
                }

                BattleEngine.LogType.STATUS -> {
                    statusFxFor(entry)?.let { _events.emit(it) }
                    showMessage(entry.message)
                    delay(STATUS_DELAY_MS)
                }

                else -> {
                    showMessage(entry.message)
                    delay(MESSAGE_DELAY_MS)
                }
            }
        }
    }

    /**
     * Maps a STATUS log entry to its status animation. Stat changes and sauce
     * coats are recognised from the message the engine produced.
     */
    private fun statusFxFor(entry: BattleEngine.BattleLogEntry): BattleUiEvent.StatusFx? {
        val onPlayer = entry.targetIsPlayer ?: return null
        val kind = when {
            entry.message.contains("rose") -> StatusFxKind.STAT_RAISE
            entry.message.contains("fell") -> StatusFxKind.STAT_LOWER
            entry.message.contains("coated") -> StatusFxKind.SAUCE
            else -> return null
        }
        return BattleUiEvent.StatusFx(onPlayer = onPlayer, kind = kind)
    }

    /** How long to hold a move's animation before showing the next message. */
    private fun moveAnimationDelay(category: MoveCategory): Long {
        return when (category) {
            MoveCategory.PHYSICAL -> 700
            MoveCategory.SPECIAL -> 750
            MoveCategory.STATUS -> 650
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
        // Synchronous update: launching a coroutine here would let the phase
        // change race with phase updates made right after the call site.
        _uiState.update { it.copy(
            battleMessages = it.battleMessages + message,
            currentPhase = BattlePhase.SHOWING_MESSAGE
        )}
    }

    /**
     * Called when the player taps the message box. Returns the battle to a
     * playable state so no message can soft-lock the UI. Ignored while a turn
     * is still auto-advancing its messages (the turn handler restores the
     * phase itself when it finishes).
     */
    fun onMessageDismissed() {
        if (isProcessingTurn) return
        _uiState.update { state ->
            if (state.currentPhase != BattlePhase.SHOWING_MESSAGE) {
                state
            } else {
                state.copy(
                    currentPhase = if (state.result != null) {
                        BattlePhase.BATTLE_END
                    } else {
                        BattlePhase.SELECTING_ACTION
                    }
                )
            }
        }
    }

    /**
     * Maps the battle [StatusEffect] enum onto the domain [StatusCondition] used
     * by the catch use case. CONFUSED is volatile with no catch-rate analogue,
     * so it contributes no bonus (null).
     */
    private fun StatusEffect.toStatusCondition(): StatusCondition? = when (this) {
        StatusEffect.FROZEN -> StatusCondition.FROZEN
        StatusEffect.BURNED -> StatusCondition.BURNED
        StatusEffect.PARALYZED -> StatusCondition.PARALYZED
        StatusEffect.POISONED -> StatusCondition.POISONED
        StatusEffect.BADLY_POISONED -> StatusCondition.BADLY_POISONED
        StatusEffect.SOGGY -> StatusCondition.ASLEEP
        StatusEffect.CONFUSED -> null
    }

    // Extension function to convert BattleEngine.BattlePastamon to UI model
    private fun BattleEngine.BattlePastamon.toUiModel(): BattlePastamonUi {
        return BattlePastamonUi(
            speciesId = species.id,
            name = species.name,
            level = level,
            currentHp = currentHp,
            maxHp = maxHp,
            hpPercent = if (maxHp > 0) currentHp.toFloat() / maxHp else 0f,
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

    private companion object {
        // Pacing for the turn replay. Tuned so each animation lands before its
        // follow-up message appears, while keeping the overall turn snappy.
        const val MESSAGE_DELAY_MS = 800L
        const val SHORT_DELAY_MS = 500L
        const val HIT_DELAY_MS = 650L
        const val FAINT_DELAY_MS = 1100L
        const val STATUS_DELAY_MS = 700L
    }
}

sealed class BattleUiEvent {
    data object BowlShake : BattleUiEvent()
    data class BattleComplete(val result: BattleResult) : BattleUiEvent()

    /**
     * A move was used. Drives the attacker's lunge/cast animation and the
     * move-type effect overlay (fire, water, ice, ...) over the target.
     */
    data class MoveUsed(
        val moveType: PastamonType,
        val category: MoveCategory,
        val byPlayer: Boolean
    ) : BattleUiEvent()

    /**
     * A Pastamon was struck. Drives the recoil shake + hit flash, escalated
     * for critical hits.
     */
    data class Hit(
        val onPlayer: Boolean,
        val critical: Boolean
    ) : BattleUiEvent()

    /**
     * A Pastamon fainted. Drives the fall-and-fade animation.
     */
    data class Fainted(val onPlayer: Boolean) : BattleUiEvent()

    /**
     * A non-damaging status effect resolved (heal, stat change, sauce coat).
     */
    data class StatusFx(
        val onPlayer: Boolean,
        val kind: StatusFxKind
    ) : BattleUiEvent()
}

/**
 * Visual flavour of a [BattleUiEvent.StatusFx].
 */
enum class StatusFxKind {
    HEAL, STAT_RAISE, STAT_LOWER, SAUCE
}

data class BattlePastamonUi(
    val speciesId: Int,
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
