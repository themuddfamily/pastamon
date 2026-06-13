package com.pastamon.engine.battle

import com.pastamon.domain.model.battle.Ability
import com.pastamon.domain.model.battle.AbilityTrigger
import com.pastamon.domain.model.battle.Move
import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.battle.MoveEffect
import com.pastamon.domain.model.battle.Stat
import com.pastamon.domain.model.battle.StatusEffect
import com.pastamon.domain.model.battle.VolatileStatus
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonNature
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.domain.model.pastamon.StatusCondition
import com.pastamon.domain.usecase.catching.AttemptCatchUseCase
import com.pastamon.domain.usecase.catching.BowlType
import kotlin.random.Random

/**
 * Main battle engine for Pastamon battles.
 *
 * Handles:
 * - Battle initialization
 * - Turn processing (speed-based order)
 * - Move execution (using DamageCalculator)
 * - Status/sauce/temperature effects
 * - Faint conditions
 * - Switching
 * - Battle result determination
 */
class BattleEngine(
    private val random: Random = Random.Default,
    private val attemptCatchUseCase: AttemptCatchUseCase = AttemptCatchUseCase(
        com.pastamon.domain.usecase.catching.CalculateCatchRateUseCase()
    )
) {

    /**
     * Battle actions that players can take.
     */
    sealed class BattleAction {
        /**
         * Use a move against the opponent.
         */
        data class UseMove(
            val move: Move,
            val targetIndex: Int = 0
        ) : BattleAction()

        /**
         * Switch to another Pastamon.
         */
        data class SwitchPastamon(
            val newPastamonIndex: Int
        ) : BattleAction()

        /**
         * Use an item from the bag.
         */
        data class UseItem(
            val itemId: String,
            val targetPastamonIndex: Int = 0
        ) : BattleAction()

        /**
         * Attempt to flee from battle (wild battles only).
         */
        data object Flee : BattleAction()

        /**
         * Attempt to catch a wild Pastamon.
         */
        data class Catch(
            val ballId: String
        ) : BattleAction()
    }

    /**
     * Represents a Pastamon in battle with all its current state.
     */
    data class BattlePastamon(
        val id: String,
        val species: PastamonSpecies,
        val level: Int,
        val moves: List<Move>,
        val currentHp: Int,
        val maxHp: Int,
        val stats: PastamonStats,
        val abilityId: String,
        val freshness: Float = 1.0f,
        val statusState: StatusEffectProcessor.StatusState? = null,
        val volatileStatuses: Set<VolatileStatus> = emptySet(),
        val activeSauce: SauceSystem.ActiveSauce? = null,
        val statStages: Map<Stat, Int> = emptyMap(),
        val movePpRemaining: Map<String, Int> = emptyMap()
    ) {
        val isFainted: Boolean get() = currentHp <= 0
        val types: List<PastamonType> get() = species.types

        /**
         * Gets the effective stat value with stage modifiers.
         */
        fun getEffectiveStat(stat: Stat): Int {
            val baseStat = when (stat) {
                Stat.ATTACK -> stats.attack
                Stat.DEFENSE -> stats.defense
                Stat.SPECIAL_ATTACK -> stats.specialAttack
                Stat.SPECIAL_DEFENSE -> stats.specialDefense
                Stat.SPEED -> stats.speed
                Stat.ACCURACY, Stat.EVASION -> 100  // Base 100 for accuracy/evasion
            }
            val stage = statStages[stat] ?: 0
            return (baseStat * stat.getMultiplier(stage)).toInt()
        }

        /**
         * Applies damage and returns updated BattlePastamon.
         */
        fun applyDamage(damage: Int): BattlePastamon {
            return copy(currentHp = (currentHp - damage).coerceAtLeast(0))
        }

        /**
         * Heals HP and returns updated BattlePastamon.
         */
        fun heal(amount: Int): BattlePastamon {
            return copy(currentHp = (currentHp + amount).coerceAtMost(maxHp))
        }

        /**
         * Applies a stat stage change.
         */
        fun applyStatChange(stat: Stat, stages: Int): BattlePastamon {
            val currentStage = statStages[stat] ?: 0
            val newStage = (currentStage + stages).coerceIn(-6, 6)
            return copy(statStages = statStages + (stat to newStage))
        }
    }

    /**
     * Represents one side of the battle (trainer or wild).
     */
    data class BattleSide(
        val team: List<BattlePastamon>,
        val activePastamonIndex: Int = 0,
        val isPlayer: Boolean,
        val trainerName: String? = null
    ) {
        val activePastamon: BattlePastamon? get() = team.getOrNull(activePastamonIndex)
        val hasUsablePastamon: Boolean get() = team.any { !it.isFainted }

        /**
         * Updates the active Pastamon and returns new BattleSide.
         */
        fun updateActivePastamon(updater: (BattlePastamon) -> BattlePastamon): BattleSide {
            val active = activePastamon ?: return this
            val updatedTeam = team.toMutableList()
            updatedTeam[activePastamonIndex] = updater(active)
            return copy(team = updatedTeam)
        }
    }

    /**
     * Complete state of the battle.
     */
    data class BattleState(
        val playerSide: BattleSide,
        val opponentSide: BattleSide,
        val temperature: TemperatureSystem.BattlefieldTemperature = TemperatureSystem.BattlefieldTemperature(),
        val turnNumber: Int = 1,
        val battleLog: List<BattleLogEntry> = emptyList(),
        val battleResult: BattleResult? = null,
        val isWildBattle: Boolean = false
    ) {
        val isOver: Boolean get() = battleResult != null
    }

    /**
     * Entry in the battle log.
     *
     * The optional [sourceIsPlayer]/[targetIsPlayer]/[move] fields carry the
     * structured context the UI needs to drive per-move animations (which side
     * acted, which side was affected, and the move that was used). They are
     * null for purely informational entries that have no visual target.
     */
    data class BattleLogEntry(
        val turnNumber: Int,
        val message: String,
        val type: LogType = LogType.INFO,
        val sourceIsPlayer: Boolean? = null,
        val targetIsPlayer: Boolean? = null,
        val move: Move? = null
    )

    enum class LogType {
        INFO, MOVE_USED, DAMAGE, HEALING, STATUS, ABILITY, CRITICAL, SUPER_EFFECTIVE, NOT_EFFECTIVE, FAINT, SWITCH
    }

    /**
     * Result of the battle.
     */
    sealed class BattleResult {
        data object PlayerWin : BattleResult()
        data object OpponentWin : BattleResult()
        data object Draw : BattleResult()
        data object Fled : BattleResult()
        data class Caught(val pastamonId: String) : BattleResult()
    }

    /**
     * Result of processing a single turn.
     */
    data class TurnResult(
        val newState: BattleState,
        val events: List<BattleLogEntry>
    )

    /**
     * Initializes a new battle.
     */
    fun initializeBattle(
        playerTeam: List<BattlePastamon>,
        opponentTeam: List<BattlePastamon>,
        isWildBattle: Boolean = false,
        opponentTrainerName: String? = null
    ): BattleState {
        val playerSide = BattleSide(
            team = playerTeam,
            activePastamonIndex = 0,
            isPlayer = true
        )

        val opponentSide = BattleSide(
            team = opponentTeam,
            activePastamonIndex = 0,
            isPlayer = false,
            trainerName = opponentTrainerName
        )

        var state = BattleState(
            playerSide = playerSide,
            opponentSide = opponentSide,
            isWildBattle = isWildBattle
        )

        // Process ON_ENTER abilities for both sides
        state = processOnEnterAbility(state, isPlayer = true)
        state = processOnEnterAbility(state, isPlayer = false)

        return state
    }

    /**
     * Processes a full turn with both player and opponent actions.
     */
    fun processTurn(
        state: BattleState,
        playerAction: BattleAction,
        opponentAction: BattleAction
    ): TurnResult {
        if (state.isOver) {
            return TurnResult(state, emptyList())
        }

        val events = mutableListOf<BattleLogEntry>()
        var currentState = state

        // Determine turn order
        val (firstAction, secondAction, playerGoesFirst) = determineTurnOrder(
            state, playerAction, opponentAction
        )

        // Execute first action
        val firstResult = executeAction(
            currentState,
            firstAction,
            isPlayer = playerGoesFirst
        )
        currentState = firstResult.newState
        events.addAll(firstResult.events)

        // Check if battle is over after first action
        currentState = checkBattleEnd(currentState)
        if (currentState.isOver) {
            return TurnResult(currentState, events)
        }

        // Execute second action (if the Pastamon can still act)
        val secondActor = if (playerGoesFirst) {
            currentState.opponentSide.activePastamon
        } else {
            currentState.playerSide.activePastamon
        }
        val flinched = secondActor != null && VolatileStatus.FLINCHED in secondActor.volatileStatuses
        val canAct = secondActor != null && !secondActor.isFainted && !flinched

        if (canAct) {
            val secondResult = executeAction(
                currentState,
                secondAction,
                isPlayer = !playerGoesFirst
            )
            currentState = secondResult.newState
            events.addAll(secondResult.events)
        } else if (flinched) {
            events.add(BattleLogEntry(currentState.turnNumber, "${secondActor!!.species.name} flinched and couldn't move!", LogType.STATUS))
        }

        // End of turn processing
        val endOfTurnResult = processEndOfTurn(currentState)
        currentState = endOfTurnResult.newState
        events.addAll(endOfTurnResult.events)

        // Check for battle end
        currentState = checkBattleEnd(currentState)

        // Increment turn number
        currentState = currentState.copy(
            turnNumber = currentState.turnNumber + 1,
            battleLog = currentState.battleLog + events
        )

        return TurnResult(currentState, events)
    }

    /**
     * Determines the order of actions based on priority and speed.
     */
    private fun determineTurnOrder(
        state: BattleState,
        playerAction: BattleAction,
        opponentAction: BattleAction
    ): Triple<BattleAction, BattleAction, Boolean> {
        // Switching always goes first (priority +6)
        // Flee/Catch attempts go first
        val playerPriority = getActionPriority(playerAction)
        val opponentPriority = getActionPriority(opponentAction)

        if (playerPriority != opponentPriority) {
            val playerFirst = playerPriority > opponentPriority
            return Triple(
                if (playerFirst) playerAction else opponentAction,
                if (playerFirst) opponentAction else playerAction,
                playerFirst
            )
        }

        // Same priority - compare speeds
        val playerSpeed = calculateEffectiveSpeed(state.playerSide.activePastamon, state.temperature)
        val opponentSpeed = calculateEffectiveSpeed(state.opponentSide.activePastamon, state.temperature)

        val playerFirst = if (playerSpeed != opponentSpeed) {
            playerSpeed > opponentSpeed
        } else {
            // Speed tie - random
            random.nextBoolean()
        }

        return Triple(
            if (playerFirst) playerAction else opponentAction,
            if (playerFirst) opponentAction else playerAction,
            playerFirst
        )
    }

    /**
     * Gets the priority value for an action.
     */
    private fun getActionPriority(action: BattleAction): Int {
        return when (action) {
            is BattleAction.SwitchPastamon -> 6
            is BattleAction.Flee -> 6
            is BattleAction.Catch -> 6
            is BattleAction.UseItem -> 5
            is BattleAction.UseMove -> action.move.priority
        }
    }

    /**
     * Calculates effective speed including all modifiers.
     */
    private fun calculateEffectiveSpeed(
        pastamon: BattlePastamon?,
        temperature: TemperatureSystem.BattlefieldTemperature
    ): Int {
        if (pastamon == null) return 0

        var speed = pastamon.getEffectiveStat(Stat.SPEED).toFloat()

        // Status modifier (paralysis)
        speed *= StatusEffectProcessor.getSpeedMultiplier(pastamon.statusState)

        // Temperature modifier
        speed *= temperature.state.getSpeedModifier(pastamon.types)

        // Sauce modifier
        val sauceModifiers = SauceSystem.getStatModifiers(pastamon.activeSauce)
        speed *= sauceModifiers.speedMultiplier

        return speed.toInt()
    }

    /**
     * Executes a single battle action.
     */
    private fun executeAction(
        state: BattleState,
        action: BattleAction,
        isPlayer: Boolean
    ): TurnResult {
        return when (action) {
            is BattleAction.UseMove -> executeMoveAction(state, action, isPlayer)
            is BattleAction.SwitchPastamon -> executeSwitchAction(state, action, isPlayer)
            is BattleAction.UseItem -> executeItemAction(state, action, isPlayer)
            is BattleAction.Flee -> executeFleeAction(state, isPlayer)
            is BattleAction.Catch -> executeCatchAction(state, action, isPlayer)
        }
    }

    /**
     * Executes a move action.
     */
    private fun executeMoveAction(
        state: BattleState,
        action: BattleAction.UseMove,
        isPlayer: Boolean
    ): TurnResult {
        val events = mutableListOf<BattleLogEntry>()
        var currentState = state

        val attackerSide = if (isPlayer) currentState.playerSide else currentState.opponentSide
        val defenderSide = if (isPlayer) currentState.opponentSide else currentState.playerSide

        val attacker = attackerSide.activePastamon ?: return TurnResult(state, events)
        val defender = defenderSide.activePastamon ?: return TurnResult(state, events)

        val move = action.move

        // Check status effects (frozen, paralyzed, soggy)
        val turnStartResult = StatusEffectProcessor.processTurnStart(attacker.statusState, random)
        if (turnStartResult.message != null) {
            events.add(BattleLogEntry(state.turnNumber, turnStartResult.message, LogType.STATUS))
        }

        // Update attacker status state
        var updatedAttacker = attacker.copy(statusState = turnStartResult.updatedStatus)

        if (!turnStartResult.canAct) {
            currentState = updatePastamon(currentState, isPlayer, updatedAttacker)
            return TurnResult(currentState, events)
        }

        // Check confusion self-hit
        if (attacker.statusState?.effect == StatusEffect.CONFUSED) {
            val (hitsSelf, selfDamage) = StatusEffectProcessor.checkConfusionSelfHit(
                attacker.statusState,
                attacker.level,
                attacker.getEffectiveStat(Stat.ATTACK),
                attacker.getEffectiveStat(Stat.DEFENSE),
                random
            )
            if (hitsSelf) {
                events.add(BattleLogEntry(state.turnNumber, "${attacker.species.name} hit itself in confusion!", LogType.DAMAGE, targetIsPlayer = isPlayer))
                updatedAttacker = updatedAttacker.applyDamage(selfDamage)
                currentState = updatePastamon(currentState, isPlayer, updatedAttacker)
                return TurnResult(currentState, events)
            }
        }

        events.add(BattleLogEntry(
            state.turnNumber,
            "${attacker.species.name} used ${move.name}!",
            LogType.MOVE_USED,
            sourceIsPlayer = isPlayer,
            targetIsPlayer = !isPlayer,
            move = move
        ))

        // Decrement PP for the chosen move (clamped at 0).
        val currentPp = updatedAttacker.movePpRemaining[move.id] ?: move.pp
        val newPp = (currentPp - 1).coerceAtLeast(0)
        updatedAttacker = updatedAttacker.copy(
            movePpRemaining = updatedAttacker.movePpRemaining + (move.id to newPp)
        )

        // Accuracy check
        val sauceAccuracy = SauceSystem.getStatModifiers(attacker.activeSauce).accuracyMultiplier
        val hits = DamageCalculator.calculateHit(
            moveAccuracy = move.accuracy,
            attackerAccuracyStage = attacker.statStages[Stat.ACCURACY] ?: 0,
            defenderEvasionStage = defender.statStages[Stat.EVASION] ?: 0,
            sauceAccuracyModifier = sauceAccuracy,
            random = random
        )

        if (!hits) {
            events.add(BattleLogEntry(state.turnNumber, "The attack missed!", LogType.INFO))
            currentState = updatePastamon(currentState, isPlayer, updatedAttacker)
            return TurnResult(currentState, events)
        }

        var updatedDefender = defender
        var damageDealtThisHit = 0

        // Calculate damage for damaging moves
        if (move.isDamaging) {
            val attackStat = when (move.category) {
                MoveCategory.PHYSICAL -> attacker.getEffectiveStat(Stat.ATTACK)
                MoveCategory.SPECIAL -> attacker.getEffectiveStat(Stat.SPECIAL_ATTACK)
                MoveCategory.STATUS -> 0
            }
            val defenseStat = when (move.category) {
                MoveCategory.PHYSICAL -> defender.getEffectiveStat(Stat.DEFENSE)
                MoveCategory.SPECIAL -> defender.getEffectiveStat(Stat.SPECIAL_DEFENSE)
                MoveCategory.STATUS -> 0
            }

            // Check for ability modifiers
            val hasPastaPerfection = attacker.abilityId == AbilityProcessor.AbilityIds.PASTA_PERFECTION

            // Calculate damage
            val damageResult = DamageCalculator.calculateDamage(
                attackerLevel = attacker.level,
                attackerAttack = attackStat,
                attackerTypes = attacker.types,
                attackerStatus = attacker.statusState?.effect,
                attackerSauce = attacker.activeSauce?.type,
                attackerFreshness = attacker.freshness,
                attackerHasPastaPerfection = hasPastaPerfection,
                defenderDefense = defenseStat,
                defenderTypes = defender.types,
                defenderSauce = defender.activeSauce?.type,
                move = move,
                temperature = currentState.temperature.temperature,
                random = random
            )

            // Apply damage modifier from defender abilities
            var finalDamage = damageResult.damage
            val defenderAbilityResult = AbilityProcessor.processAbilityTrigger(
                AbilityProcessor.AbilityContext(
                    abilityId = defender.abilityId,
                    trigger = AbilityTrigger.ON_DAMAGED,
                    userTypes = defender.types,
                    userCurrentHp = defender.currentHp,
                    userMaxHp = defender.maxHp,
                    moveType = move.type,
                    moveCategory = move.category,
                    incomingDamage = finalDamage,
                    random = random
                )
            )
            if (defenderAbilityResult.activated) {
                finalDamage = (finalDamage * defenderAbilityResult.damageModifier).toInt()
                if (defenderAbilityResult.message != null) {
                    events.add(BattleLogEntry(state.turnNumber, defenderAbilityResult.message, LogType.ABILITY))
                }
            }

            // Apply damage
            updatedDefender = updatedDefender.applyDamage(finalDamage)
            damageDealtThisHit = finalDamage

            // Log damage events
            if (damageResult.isCritical) {
                events.add(BattleLogEntry(state.turnNumber, "A critical hit!", LogType.CRITICAL, targetIsPlayer = !isPlayer))
            }
            if (damageResult.effectivenessDescription.isNotEmpty()) {
                val logType = if (damageResult.typeEffectiveness >= 2.0f) LogType.SUPER_EFFECTIVE else LogType.NOT_EFFECTIVE
                events.add(BattleLogEntry(state.turnNumber, damageResult.effectivenessDescription, logType, targetIsPlayer = !isPlayer))
            }
            events.add(BattleLogEntry(state.turnNumber, "${defender.species.name} took $finalDamage damage!", LogType.DAMAGE, targetIsPlayer = !isPlayer))

            // Check for fire thaw
            if (StatusEffectProcessor.checkFireThaw(defender.statusState, move.type)) {
                updatedDefender = updatedDefender.copy(statusState = null)
                events.add(BattleLogEntry(state.turnNumber, "${defender.species.name} was thawed by the heat!", LogType.STATUS))
            }

            // Process contact effects
            if (move.makesContact) {
                val contactResult = SauceSystem.calculateContactEffect(
                    defender.activeSauce, attacker.maxHp, true, random
                )
                if (contactResult.message != null) {
                    events.add(BattleLogEntry(state.turnNumber, contactResult.message, LogType.STATUS))
                    if (contactResult.damage > 0) {
                        updatedAttacker = updatedAttacker.applyDamage(contactResult.damage)
                    }
                }
            }

            // Process attacker ability (ON_HIT)
            val attackerHitAbility = AbilityProcessor.processAbilityTrigger(
                AbilityProcessor.AbilityContext(
                    abilityId = attacker.abilityId,
                    trigger = AbilityTrigger.ON_HIT,
                    userTypes = attacker.types,
                    userCurrentHp = attacker.currentHp,
                    userMaxHp = attacker.maxHp,
                    moveType = move.type,
                    moveCategory = move.category,
                    defenderWillFaint = updatedDefender.isFainted,
                    random = random
                )
            )
            if (attackerHitAbility.activated) {
                if (attackerHitAbility.message != null) {
                    events.add(BattleLogEntry(state.turnNumber, attackerHitAbility.message, LogType.ABILITY))
                }
                for (sc in attackerHitAbility.statChanges) {
                    if (sc.targetIsSelf) {
                        updatedAttacker = updatedAttacker.applyStatChange(sc.stat, sc.stages)
                    } else {
                        updatedDefender = updatedDefender.applyStatChange(sc.stat, sc.stages)
                    }
                }
            }
        }

        // Process move effects
        for (effect in move.effects) {
            val effectResult = processMoveEffect(effect, updatedAttacker, updatedDefender, currentState, events, isPlayer, damageDealtThisHit)
            updatedAttacker = effectResult.first
            updatedDefender = effectResult.second
            currentState = effectResult.third
        }

        // Update temperature based on move
        val tempChange = TemperatureSystem.calculateTemperatureChange(move.type, move.power)
        if (tempChange != 0) {
            val newTemp = currentState.temperature.withTemperatureChange(tempChange)
            if (TemperatureSystem.hasSignificantTemperatureChange(
                    currentState.temperature.temperature, newTemp.temperature
                )) {
                events.add(BattleLogEntry(
                    state.turnNumber,
                    TemperatureSystem.getTemperatureMessage(newTemp.temperature),
                    LogType.INFO
                ))
            }
            currentState = currentState.copy(temperature = newTemp)
        }

        // Update both Pastamon in state
        currentState = updatePastamon(currentState, isPlayer, updatedAttacker)
        currentState = updatePastamon(currentState, !isPlayer, updatedDefender)

        // Check for fainting
        if (updatedDefender.isFainted) {
            events.add(BattleLogEntry(state.turnNumber, "${updatedDefender.species.name} fainted!", LogType.FAINT, targetIsPlayer = !isPlayer))
        }

        return TurnResult(currentState, events)
    }

    /**
     * Processes a single move effect.
     *
     * [attackerIsPlayer] identifies which side is using the move so effect
     * entries can be tagged with the affected side for the UI's animations.
     */
    private fun processMoveEffect(
        effect: MoveEffect,
        attacker: BattlePastamon,
        defender: BattlePastamon,
        state: BattleState,
        events: MutableList<BattleLogEntry>,
        attackerIsPlayer: Boolean,
        damageDealt: Int = 0
    ): Triple<BattlePastamon, BattlePastamon, BattleState> {
        var updatedAttacker = attacker
        var updatedDefender = defender
        var updatedState = state

        when (effect) {
            is MoveEffect.StatChange -> {
                val target = if (effect.target == com.pastamon.domain.model.battle.Target.SELF) {
                    updatedAttacker
                } else {
                    updatedDefender
                }
                val newTarget = target.applyStatChange(effect.stat, effect.stages)
                val targetIsSelf = effect.target == com.pastamon.domain.model.battle.Target.SELF
                val changeText = if (effect.stages > 0) "rose" else "fell"
                events.add(BattleLogEntry(
                    state.turnNumber,
                    "${target.species.name}'s ${effect.stat.name} $changeText!",
                    LogType.STATUS,
                    targetIsPlayer = if (targetIsSelf) attackerIsPlayer else !attackerIsPlayer
                ))

                if (effect.target == com.pastamon.domain.model.battle.Target.SELF) {
                    updatedAttacker = newTarget
                } else {
                    updatedDefender = newTarget
                }
            }
            is MoveEffect.StatusInflict -> {
                if (random.nextFloat() < effect.chance) {
                    if (StatusEffectProcessor.canApplyStatus(effect.status, defender.statusState, defender.types)) {
                        val newStatus = StatusEffectProcessor.createStatusState(effect.status, random)
                        updatedDefender = updatedDefender.copy(statusState = newStatus)
                        events.add(BattleLogEntry(state.turnNumber, "${defender.species.name} was ${effect.status.name.lowercase()}!", LogType.STATUS, targetIsPlayer = !attackerIsPlayer))
                    }
                }
            }
            is MoveEffect.Healing -> {
                val healAmount = (attacker.maxHp * effect.percentage).toInt()
                updatedAttacker = updatedAttacker.heal(healAmount)
                events.add(BattleLogEntry(state.turnNumber, "${attacker.species.name} restored HP!", LogType.HEALING, targetIsPlayer = attackerIsPlayer))
            }
            is MoveEffect.SauceApply -> {
                val newSauce = SauceSystem.applySauce(effect.sauce, defender.activeSauce, appliedByOpponent = true)
                updatedDefender = updatedDefender.copy(activeSauce = newSauce)
                events.add(BattleLogEntry(state.turnNumber, "${defender.species.name} was coated in ${effect.sauce.name.lowercase()} sauce!", LogType.STATUS, targetIsPlayer = !attackerIsPlayer))
            }
            is MoveEffect.Recoil -> {
                val recoilDamage = (attacker.maxHp * effect.percentage).toInt().coerceAtLeast(1)
                updatedAttacker = updatedAttacker.applyDamage(recoilDamage)
                events.add(BattleLogEntry(state.turnNumber, "${attacker.species.name} took recoil damage!", LogType.DAMAGE, targetIsPlayer = attackerIsPlayer))
            }
            is MoveEffect.Drain -> {
                // Drain heals based on the damage just dealt by this hit.
                val drainAmount = (damageDealt * effect.percentage).toInt().coerceAtLeast(1)
                updatedAttacker = updatedAttacker.heal(drainAmount)
                events.add(BattleLogEntry(state.turnNumber, "${attacker.species.name} drained energy!", LogType.HEALING, targetIsPlayer = attackerIsPlayer))
            }
            is MoveEffect.TemperatureChange -> {
                val newTemp = updatedState.temperature.withTemperatureChange(effect.amount)
                updatedState = updatedState.copy(temperature = newTemp)
                events.add(BattleLogEntry(state.turnNumber, TemperatureSystem.getTemperatureMessage(newTemp.temperature), LogType.INFO))
            }
            is MoveEffect.Flinch -> {
                if (random.nextFloat() < effect.chance) {
                    val newVolatile = updatedDefender.volatileStatuses + VolatileStatus.FLINCHED
                    updatedDefender = updatedDefender.copy(volatileStatuses = newVolatile)
                    events.add(BattleLogEntry(state.turnNumber, "${defender.species.name} flinched!", LogType.STATUS))
                }
            }
            else -> {
                // Other effects handled elsewhere or not implemented
            }
        }

        return Triple(updatedAttacker, updatedDefender, updatedState)
    }

    /**
     * Executes a switch action.
     */
    private fun executeSwitchAction(
        state: BattleState,
        action: BattleAction.SwitchPastamon,
        isPlayer: Boolean
    ): TurnResult {
        val events = mutableListOf<BattleLogEntry>()
        var currentState = state

        val side = if (isPlayer) state.playerSide else state.opponentSide
        val oldPastamon = side.activePastamon

        if (action.newPastamonIndex < 0 || action.newPastamonIndex >= side.team.size) {
            return TurnResult(state, events)
        }

        val newPastamon = side.team[action.newPastamonIndex]
        if (newPastamon.isFainted) {
            return TurnResult(state, events)
        }

        // Log the switch
        if (oldPastamon != null) {
            events.add(BattleLogEntry(state.turnNumber, "${oldPastamon.species.name} was withdrawn!", LogType.SWITCH))
            // Reset temperature faint counter so it doesn't resume when this Pastamon re-enters.
            currentState = currentState.copy(
                temperature = TemperatureSystem.resetFaintCounter(oldPastamon.id, currentState.temperature)
            )
        }
        events.add(BattleLogEntry(state.turnNumber, "${newPastamon.species.name} was sent out!", LogType.SWITCH))

        // Update the active Pastamon index
        val newSide = side.copy(activePastamonIndex = action.newPastamonIndex)
        currentState = if (isPlayer) {
            currentState.copy(playerSide = newSide)
        } else {
            currentState.copy(opponentSide = newSide)
        }

        // Process ON_ENTER ability
        currentState = processOnEnterAbility(currentState, isPlayer)

        return TurnResult(currentState, events)
    }

    /**
     * Processes ON_ENTER abilities.
     */
    private fun processOnEnterAbility(state: BattleState, isPlayer: Boolean): BattleState {
        val side = if (isPlayer) state.playerSide else state.opponentSide
        val pastamon = side.activePastamon ?: return state

        val result = AbilityProcessor.processAbilityTrigger(
            AbilityProcessor.AbilityContext(
                abilityId = pastamon.abilityId,
                trigger = AbilityTrigger.ON_ENTER,
                userTypes = pastamon.types,
                userCurrentHp = pastamon.currentHp,
                userMaxHp = pastamon.maxHp,
                userLevel = pastamon.level,
                temperature = state.temperature.temperature,
                random = random
            )
        )

        var currentState = state

        if (result.temperatureChange != 0) {
            val newTemp = currentState.temperature.withTemperatureChange(result.temperatureChange)
            currentState = currentState.copy(temperature = newTemp)
        }

        // Apply stat changes to self or opponent
        for (statChange in result.statChanges) {
            if (statChange.targetIsSelf) {
                val selfSide = if (isPlayer) currentState.playerSide else currentState.opponentSide
                val self = selfSide.activePastamon ?: continue
                val updatedSelf = self.applyStatChange(statChange.stat, statChange.stages)
                currentState = updatePastamon(currentState, isPlayer, updatedSelf)
            } else {
                val opponentSide = if (isPlayer) currentState.opponentSide else currentState.playerSide
                val opponent = opponentSide.activePastamon ?: continue
                val updatedOpponent = opponent.applyStatChange(statChange.stat, statChange.stages)
                currentState = updatePastamon(currentState, !isPlayer, updatedOpponent)
            }
        }

        return currentState
    }

    /**
     * Executes an item action.
     */
    private fun executeItemAction(
        state: BattleState,
        action: BattleAction.UseItem,
        isPlayer: Boolean
    ): TurnResult {
        val events = mutableListOf<BattleLogEntry>()
        // Item system would be implemented separately
        events.add(BattleLogEntry(state.turnNumber, "Item used!", LogType.INFO))
        return TurnResult(state, events)
    }

    /**
     * Executes a flee action.
     */
    private fun executeFleeAction(state: BattleState, isPlayer: Boolean): TurnResult {
        val events = mutableListOf<BattleLogEntry>()

        if (!state.isWildBattle) {
            events.add(BattleLogEntry(state.turnNumber, "Can't flee from a trainer battle!", LogType.INFO))
            return TurnResult(state, events)
        }

        // Calculate flee chance based on speed
        val playerSpeed = state.playerSide.activePastamon?.getEffectiveStat(Stat.SPEED) ?: 0
        val opponentSpeed = state.opponentSide.activePastamon?.getEffectiveStat(Stat.SPEED) ?: 1

        val fleeChance = (playerSpeed * 128 / opponentSpeed + 30) / 256.0f
        if (random.nextFloat() < fleeChance.coerceIn(0.1f, 1.0f)) {
            events.add(BattleLogEntry(state.turnNumber, "Got away safely!", LogType.INFO))
            return TurnResult(state.copy(battleResult = BattleResult.Fled), events)
        } else {
            events.add(BattleLogEntry(state.turnNumber, "Couldn't escape!", LogType.INFO))
            return TurnResult(state, events)
        }
    }

    /**
     * Executes a catch action.
     */
    private fun executeCatchAction(
        state: BattleState,
        action: BattleAction.Catch,
        isPlayer: Boolean
    ): TurnResult {
        val events = mutableListOf<BattleLogEntry>()

        if (!state.isWildBattle) {
            events.add(BattleLogEntry(state.turnNumber, "Can't catch a trainer's Pastamon!", LogType.INFO))
            return TurnResult(state, events)
        }

        val wildPastamon = state.opponentSide.activePastamon
        if (wildPastamon == null) {
            return TurnResult(state, events)
        }

        events.add(BattleLogEntry(state.turnNumber, "Threw a Pasta Ball!", LogType.INFO))

        // Delegate to the canonical catch use case so in-battle catching respects
        // bowl type, freshness, status and the shake mechanic. BattlePastamon is
        // adapted into the PastamonInstance/PastamonSpecies pair the use case needs.
        val result = attemptCatchUseCase(
            target = wildPastamon.toCatchInstance(),
            targetSpecies = wildPastamon.species,
            bowlType = BowlType.fromItemId(action.ballId),
            currentHp = wildPastamon.currentHp,
            turnCount = state.turnNumber,
            random = random
        )

        return if (result.success) {
            events.add(BattleLogEntry(state.turnNumber, "Gotcha! ${wildPastamon.species.name} was caught!", LogType.INFO))
            TurnResult(state.copy(battleResult = BattleResult.Caught(wildPastamon.id)), events)
        } else {
            events.add(BattleLogEntry(state.turnNumber, "Oh no! It broke free!", LogType.INFO))
            TurnResult(state, events)
        }
    }

    /**
     * Adapts a [BattlePastamon] into a [PastamonInstance] for the catch use case.
     *
     * The engine works in [StatusEffect] while the catch use case works in
     * [StatusCondition], so the status is mapped here at the boundary. Battle
     * freshness is stored 0..1 and converted back to the 0..100 instance scale.
     * IVs/EVs are neutral because the use case only reads the instance for HP
     * factor, level, status and freshness (currentHp is passed explicitly).
     */
    private fun BattlePastamon.toCatchInstance(): PastamonInstance {
        return PastamonInstance(
            id = id.toLongOrNull() ?: 0L,
            speciesId = species.id,
            level = level,
            experience = PastamonInstance.experienceForLevel(level),
            currentHp = currentHp,
            freshness = (freshness * 100f).coerceIn(0f, 100f),
            nature = PastamonNature.HARDY,
            ivs = PastamonStats(15, 15, 15, 15, 15, 15),
            evs = PastamonStats.zero(),
            moves = emptyList(),
            friendship = 70,
            caughtLocation = "Wild",
            caughtTime = 0L,
            originalTrainer = "Wild",
            statusCondition = statusState?.effect?.toStatusCondition()
        )
    }

    /**
     * Maps the battle [StatusEffect] enum onto the domain [StatusCondition] enum
     * used by the catch use case. CONFUSED is volatile and has no catch-rate
     * equivalent, so it maps to null (no bonus).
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

    /**
     * Processes end of turn effects.
     */
    private fun processEndOfTurn(state: BattleState): TurnResult {
        val events = mutableListOf<BattleLogEntry>()
        var currentState = state

        // Process for both sides
        for (isPlayer in listOf(true, false)) {
            val side = if (isPlayer) currentState.playerSide else currentState.opponentSide
            var pastamon = side.activePastamon ?: continue

            if (pastamon.isFainted) continue

            // Process status damage
            val statusResult = StatusEffectProcessor.processTurnEnd(pastamon.statusState, pastamon.maxHp)
            if (statusResult.damage > 0) {
                pastamon = pastamon.applyDamage(statusResult.damage)
                if (statusResult.message != null) {
                    events.add(BattleLogEntry(state.turnNumber, statusResult.message, LogType.STATUS))
                }
            }
            pastamon = pastamon.copy(statusState = statusResult.updatedStatus)

            // Process sauce effects
            val sauceResult = SauceSystem.processEndOfTurn(
                pastamon.activeSauce, pastamon.currentHp, pastamon.maxHp
            )
            if (sauceResult.healing > 0 && !pastamon.isFainted) {
                pastamon = pastamon.heal(sauceResult.healing)
                if (sauceResult.message != null) {
                    events.add(BattleLogEntry(state.turnNumber, sauceResult.message, LogType.HEALING))
                }
            }
            if (sauceResult.sauceExpired && sauceResult.message != null) {
                events.add(BattleLogEntry(state.turnNumber, sauceResult.message, LogType.STATUS))
            }
            pastamon = pastamon.copy(activeSauce = sauceResult.updatedSauce)

            // Process temperature effects
            val tempResult = TemperatureSystem.processEndOfTurnEffects(
                pastamon.types, pastamon.id, pastamon.maxHp, currentState.temperature
            )
            if (tempResult.damage > 0) {
                pastamon = pastamon.applyDamage(tempResult.damage)
                if (tempResult.message != null) {
                    events.add(BattleLogEntry(state.turnNumber, tempResult.message, LogType.DAMAGE))
                }
            }
            if (tempResult.shouldFaint && !pastamon.isFainted) {
                pastamon = pastamon.copy(currentHp = 0)
                if (tempResult.message != null && tempResult.damage == 0) {
                    events.add(BattleLogEntry(state.turnNumber, tempResult.message, LogType.DAMAGE))
                }
            }
            currentState = currentState.copy(temperature = tempResult.updatedTemperature)

            // Process ability end-of-turn effects (like Leftovers)
            val abilityResult = AbilityProcessor.processAbilityTrigger(
                AbilityProcessor.AbilityContext(
                    abilityId = pastamon.abilityId,
                    trigger = AbilityTrigger.ON_TURN_END,
                    userTypes = pastamon.types,
                    userCurrentHp = pastamon.currentHp,
                    userMaxHp = pastamon.maxHp,
                    random = random
                )
            )
            if (abilityResult.healing > 0 && !pastamon.isFainted) {
                pastamon = pastamon.heal(abilityResult.healing)
                if (abilityResult.message != null) {
                    events.add(BattleLogEntry(state.turnNumber, abilityResult.message, LogType.HEALING))
                }
            }

            // Update pastamon in state
            currentState = updatePastamon(currentState, isPlayer, pastamon)

            // Check for fainting from end-of-turn damage
            if (pastamon.isFainted) {
                events.add(BattleLogEntry(state.turnNumber, "${pastamon.species.name} fainted!", LogType.FAINT, targetIsPlayer = isPlayer))
            }
        }

        // Clear volatile statuses that expire (like flinch)
        for (isPlayer in listOf(true, false)) {
            val side = if (isPlayer) currentState.playerSide else currentState.opponentSide
            val pastamon = side.activePastamon ?: continue
            val clearedVolatile = pastamon.volatileStatuses - VolatileStatus.FLINCHED
            val updatedPastamon = pastamon.copy(volatileStatuses = clearedVolatile)
            currentState = updatePastamon(currentState, isPlayer, updatedPastamon)
        }

        return TurnResult(currentState, events)
    }

    /**
     * Checks if the battle should end.
     */
    private fun checkBattleEnd(state: BattleState): BattleState {
        val playerHasUsable = state.playerSide.hasUsablePastamon
        val opponentHasUsable = state.opponentSide.hasUsablePastamon

        val result = when {
            !playerHasUsable && !opponentHasUsable -> BattleResult.Draw
            !playerHasUsable -> BattleResult.OpponentWin
            !opponentHasUsable -> BattleResult.PlayerWin
            else -> null
        }

        return if (result != null) {
            state.copy(battleResult = result)
        } else {
            state
        }
    }

    /**
     * Updates a Pastamon in the battle state.
     */
    private fun updatePastamon(
        state: BattleState,
        isPlayer: Boolean,
        pastamon: BattlePastamon
    ): BattleState {
        return if (isPlayer) {
            state.copy(playerSide = state.playerSide.updateActivePastamon { pastamon })
        } else {
            state.copy(opponentSide = state.opponentSide.updateActivePastamon { pastamon })
        }
    }

    /**
     * Gets available actions for a side.
     */
    fun getAvailableActions(state: BattleState, isPlayer: Boolean): List<BattleAction> {
        val side = if (isPlayer) state.playerSide else state.opponentSide
        val pastamon = side.activePastamon ?: return emptyList()

        val actions = mutableListOf<BattleAction>()

        // Add available moves
        for (move in pastamon.moves) {
            val ppRemaining = pastamon.movePpRemaining[move.id] ?: move.pp
            if (ppRemaining > 0) {
                actions.add(BattleAction.UseMove(move))
            }
        }

        // Add switch options
        for ((index, teamMember) in side.team.withIndex()) {
            if (index != side.activePastamonIndex && !teamMember.isFainted) {
                actions.add(BattleAction.SwitchPastamon(index))
            }
        }

        // Add flee option for wild battles
        if (state.isWildBattle && isPlayer) {
            actions.add(BattleAction.Flee)
        }

        return actions
    }

    /**
     * Processes a turn with the player's action and AI-selected opponent action.
     * This is a convenience method for single-player battles against AI opponents.
     *
     * @param state Current battle state
     * @param playerAction The action the player chose
     * @param aiDifficulty AI difficulty level (1-10, default 5)
     * @return TurnResult with new state and events
     */
    fun processTurnWithAI(
        state: BattleState,
        playerAction: BattleAction,
        aiDifficulty: Int = 5
    ): TurnResult {
        val aiAction = AITrainer.selectAction(state, aiDifficulty)
        return processTurn(state, playerAction, aiAction)
    }

    /**
     * Runs an automated battle between two AI opponents.
     * Useful for testing, simulations, or background battles.
     *
     * @param state Initial battle state
     * @param playerDifficulty AI difficulty for player side (1-10)
     * @param opponentDifficulty AI difficulty for opponent side (1-10)
     * @param maxTurns Maximum number of turns before forcing a draw
     * @return Final battle state with result
     */
    fun runAutoBattle(
        state: BattleState,
        playerDifficulty: Int = 5,
        opponentDifficulty: Int = 5,
        maxTurns: Int = 100
    ): BattleState {
        var currentState = state

        repeat(maxTurns) {
            if (currentState.isOver) {
                return currentState
            }

            // Get AI actions for both sides
            // For player side, we mirror the state to treat it as opponent
            val playerSideState = BattleState(
                playerSide = currentState.opponentSide.copy(isPlayer = true),
                opponentSide = currentState.playerSide.copy(isPlayer = false),
                temperature = currentState.temperature,
                turnNumber = currentState.turnNumber,
                isWildBattle = currentState.isWildBattle
            )

            val playerAction = AITrainer.selectAction(playerSideState, playerDifficulty)
            val opponentAction = AITrainer.selectAction(currentState, opponentDifficulty)

            // Convert player action back to proper context
            val actualPlayerAction = convertMirroredAction(playerAction, currentState.playerSide)

            val result = processTurn(currentState, actualPlayerAction, opponentAction)
            currentState = result.newState
        }

        // Force draw if max turns exceeded
        return if (currentState.isOver) currentState else currentState.copy(battleResult = BattleResult.Draw)
    }

    /**
     * Converts an action from a mirrored state perspective back to the original.
     */
    private fun convertMirroredAction(
        action: BattleAction,
        playerSide: BattleSide
    ): BattleAction {
        return when (action) {
            is BattleAction.UseMove -> action
            is BattleAction.SwitchPastamon -> action
            is BattleAction.UseItem -> action
            is BattleAction.Flee -> action
            is BattleAction.Catch -> action
        }
    }

    /**
     * Gets the AI's selected action for the current opponent.
     * Useful for preview or logging purposes.
     *
     * @param state Current battle state
     * @param difficulty AI difficulty level
     * @return The action the AI would select
     */
    fun getAIAction(state: BattleState, difficulty: Int = 5): BattleAction {
        return AITrainer.selectAction(state, difficulty)
    }
}
