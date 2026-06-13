package com.pastamon.engine.battle

import com.pastamon.data.datasource.MoveDataSource
import com.pastamon.domain.model.battle.Move
import com.pastamon.domain.model.battle.MoveCategory
import kotlin.random.Random

/**
 * AI Trainer logic for determining AI actions during Pastamon battles.
 *
 * The AI difficulty level (1-10) affects:
 * - Move selection optimization
 * - Switch decision frequency
 * - Type advantage awareness
 * - Prediction of player moves
 *
 * Lower difficulty = more random choices
 * Higher difficulty = optimal strategic decisions
 */
object AITrainer {

    /**
     * Selects the best action for the AI to take during a battle turn.
     *
     * @param battleState The current state of the battle (from BattleEngine)
     * @param aiDifficulty Difficulty level from 1-10 (1 = random, 10 = optimal)
     * @return The selected BattleAction for the AI
     */
    fun selectAction(
        battleState: BattleEngine.BattleState,
        aiDifficulty: Int = 5
    ): BattleEngine.BattleAction {
        val difficulty = aiDifficulty.coerceIn(1, 10)
        val aiPastamon = battleState.opponentSide.activePastamon
            ?: return BattleEngine.BattleAction.UseMove(getStruggleMove())
        val playerPastamon = battleState.playerSide.activePastamon
            ?: return BattleEngine.BattleAction.UseMove(getStruggleMove())

        // Check if should switch
        if (shouldSwitch(battleState, aiPastamon, playerPastamon, difficulty)) {
            val switchTo = selectBestSwitch(battleState, playerPastamon, difficulty)
            if (switchTo != null) {
                return BattleEngine.BattleAction.SwitchPastamon(switchTo)
            }
        }

        // Select best move
        return selectBestMove(aiPastamon, playerPastamon, difficulty)
    }

    /**
     * Creates a struggle move for when no other moves are available.
     */
    private fun getStruggleMove(): Move {
        return MoveDataSource.getById("struggle") ?: Move(
            id = "struggle",
            name = "Struggle",
            type = com.pastamon.domain.model.pastamon.PastamonType.WHEAT,
            category = MoveCategory.PHYSICAL,
            power = 50,
            accuracy = 100,
            pp = 1,
            description = "A desperate attack used when all PP is depleted.",
            makesContact = true
        )
    }

    /**
     * Determines if the AI should switch Pastamon.
     *
     * Factors considered:
     * - Type disadvantage severity
     * - Current HP percentage
     * - Availability of better matchups
     * - AI difficulty level
     */
    private fun shouldSwitch(
        battleState: BattleEngine.BattleState,
        aiPastamon: BattleEngine.BattlePastamon,
        playerPastamon: BattleEngine.BattlePastamon,
        difficulty: Int
    ): Boolean {
        // Low difficulty AI rarely switches
        if (difficulty < 3) return false

        // Can't switch if trapped
        if (com.pastamon.domain.model.battle.VolatileStatus.TRAPPED in aiPastamon.volatileStatuses) {
            return false
        }

        // Check if there are available teammates
        val opponentSide = battleState.opponentSide
        val hasAlternatives = opponentSide.team.filterIndexed { index, bp ->
            index != opponentSide.activePastamonIndex && !bp.isFainted
        }.isNotEmpty()

        if (!hasAlternatives) return false

        // Check if badly outmatched by type
        val ourEffectiveness = calculateBestMoveEffectiveness(aiPastamon, playerPastamon)
        val theirEffectiveness = calculateBestMoveEffectiveness(playerPastamon, aiPastamon)

        // Switch if player has huge advantage and we have poor coverage
        if (theirEffectiveness >= 2f && ourEffectiveness <= 0.5f) {
            return Random.nextFloat() < (difficulty * 0.1f)
        }

        // Switch if very low HP and have healthy teammates
        val hpPercent = aiPastamon.currentHp.toFloat() / aiPastamon.maxHp.coerceAtLeast(1)
        if (hpPercent < 0.2f) {
            return Random.nextFloat() < (difficulty * 0.05f)
        }

        return false
    }

    /**
     * Selects the best Pastamon to switch to.
     *
     * @param battleState Current battle state
     * @param playerPastamon The player's active Pastamon
     * @param difficulty AI difficulty level
     * @return Index of the best switch target, or null if no good option
     */
    private fun selectBestSwitch(
        battleState: BattleEngine.BattleState,
        playerPastamon: BattleEngine.BattlePastamon,
        difficulty: Int
    ): Int? {
        val opponentSide = battleState.opponentSide
        val currentIndex = opponentSide.activePastamonIndex

        var bestIndex: Int? = null
        var bestScore = -Float.MAX_VALUE

        opponentSide.team.forEachIndexed { index, bp ->
            if (index != currentIndex && !bp.isFainted) {
                val score = evaluateSwitchScore(bp, playerPastamon, difficulty)
                if (score > bestScore) {
                    bestScore = score
                    bestIndex = index
                }
            }
        }

        return bestIndex
    }

    /**
     * Evaluates how good a Pastamon would be as a switch-in.
     *
     * @param candidate The potential switch-in
     * @param opponent The opponent's active Pastamon
     * @param difficulty AI difficulty level
     * @return Score indicating switch quality (higher = better)
     */
    private fun evaluateSwitchScore(
        candidate: BattleEngine.BattlePastamon,
        opponent: BattleEngine.BattlePastamon,
        difficulty: Int
    ): Float {
        var score = 0f

        // Type advantage consideration
        val ourEffectiveness = calculateBestMoveEffectiveness(candidate, opponent)
        val theirEffectiveness = calculateBestMoveEffectiveness(opponent, candidate)

        score += ourEffectiveness * 50f
        score -= theirEffectiveness * 30f

        // HP percentage - prefer healthier Pastamon
        score += (candidate.currentHp.toFloat() / candidate.maxHp.coerceAtLeast(1)) * 20f

        // Add randomness based on difficulty (lower difficulty = more random)
        score += Random.nextFloat() * (11 - difficulty) * 10f

        return score
    }

    /**
     * Selects the best move for the AI Pastamon to use.
     *
     * @param aiPastamon The AI's active Pastamon
     * @param playerPastamon The player's active Pastamon
     * @param difficulty AI difficulty level
     * @return The selected BattleAction.UseMove
     */
    private fun selectBestMove(
        aiPastamon: BattleEngine.BattlePastamon,
        playerPastamon: BattleEngine.BattlePastamon,
        difficulty: Int
    ): BattleEngine.BattleAction.UseMove {
        val moves = aiPastamon.moves
        if (moves.isEmpty()) {
            return BattleEngine.BattleAction.UseMove(getStruggleMove())
        }

        // Filter to moves with PP remaining
        val usableMoves = moves.filter { move ->
            val ppRemaining = aiPastamon.movePpRemaining[move.id] ?: move.pp
            ppRemaining > 0
        }

        if (usableMoves.isEmpty()) {
            return BattleEngine.BattleAction.UseMove(getStruggleMove())
        }

        // Very low difficulty: completely random move
        if (difficulty <= 2) {
            return BattleEngine.BattleAction.UseMove(usableMoves.random())
        }

        // Calculate scores for each move
        val moveScores = usableMoves.map { move ->
            move to evaluateMoveScore(move, aiPastamon, playerPastamon, difficulty)
        }

        // Higher difficulty = more likely to pick optimal move
        val selectionThreshold = difficulty * 0.1f

        val selectedMove = if (Random.nextFloat() < selectionThreshold) {
            // Pick the best move
            moveScores.maxByOrNull { it.second }?.first ?: usableMoves.first()
        } else {
            // Weighted random selection
            val totalScore = moveScores.sumOf { it.second.toDouble() }.toFloat()
            if (totalScore <= 0f) {
                usableMoves.first()
            } else {
                var random = Random.nextFloat() * totalScore
                var selected: Move? = null
                for ((move, score) in moveScores) {
                    random -= score
                    if (random <= 0) {
                        selected = move
                        break
                    }
                }
                selected ?: usableMoves.first()
            }
        }

        return BattleEngine.BattleAction.UseMove(selectedMove)
    }

    /**
     * Evaluates how effective a move would be in the current situation.
     *
     * @param move The move to evaluate
     * @param aiPastamon The AI's active Pastamon
     * @param playerPastamon The player's active Pastamon
     * @param difficulty AI difficulty level
     * @return Score indicating move effectiveness (higher = better)
     */
    private fun evaluateMoveScore(
        move: Move,
        aiPastamon: BattleEngine.BattlePastamon,
        playerPastamon: BattleEngine.BattlePastamon,
        difficulty: Int
    ): Float {
        var score = 0f

        when (move.category) {
            MoveCategory.PHYSICAL, MoveCategory.SPECIAL -> {
                // Calculate type effectiveness
                val effectiveness = TypeChart.getEffectiveness(
                    move.type,
                    playerPastamon.types
                )

                val power = move.power ?: 0
                score = power * effectiveness

                // STAB bonus (Same Type Attack Bonus)
                if (move.type in aiPastamon.types) {
                    score *= 1.5f
                }

                // Accuracy penalty
                val accuracy = move.accuracy ?: 100
                score *= (accuracy / 100f)

                // Bonus for potential KO
                if (canKnockOut(aiPastamon, playerPastamon, move)) {
                    score *= 2f
                }

                // Consider priority moves when low HP
                val hpPercent = aiPastamon.currentHp.toFloat() / aiPastamon.maxHp
                if (move.priority > 0 && hpPercent < 0.3f) {
                    score *= 1.3f
                }
            }

            MoveCategory.STATUS -> {
                // Status moves valued based on difficulty and situation
                score = 30f + (difficulty * 5f)

                // Don't use status moves if opponent is about to faint
                val opponentHpPercent = playerPastamon.currentHp.toFloat() / playerPastamon.maxHp
                if (opponentHpPercent < 0.25f) {
                    score *= 0.3f
                }

                // Value healing moves when low HP
                if (move.effects.any { it is com.pastamon.domain.model.battle.MoveEffect.Healing }) {
                    val selfHpPercent = aiPastamon.currentHp.toFloat() / aiPastamon.maxHp
                    if (selfHpPercent < 0.5f) {
                        score *= 1.5f
                    }
                }

                // Value stat-boosting moves early in battle
                val hasStatBoost = move.effects.any { effect ->
                    effect is com.pastamon.domain.model.battle.MoveEffect.StatChange &&
                    effect.target == com.pastamon.domain.model.battle.Target.SELF &&
                    effect.stages > 0
                }
                if (hasStatBoost && aiPastamon.statStages.values.sum() < 3) {
                    score *= 1.2f
                }
            }
        }

        return score.coerceAtLeast(1f)
    }

    /**
     * Calculates the best type effectiveness the attacker can achieve against the defender.
     *
     * @param attacker The attacking Pastamon
     * @param defender The defending Pastamon
     * @return Best type effectiveness multiplier
     */
    private fun calculateBestMoveEffectiveness(
        attacker: BattleEngine.BattlePastamon,
        defender: BattleEngine.BattlePastamon
    ): Float {
        var bestEffectiveness = 1f

        attacker.moves.forEach { move ->
            if (move.category != MoveCategory.STATUS) {
                val effectiveness = TypeChart.getEffectiveness(move.type, defender.types)
                if (effectiveness > bestEffectiveness) {
                    bestEffectiveness = effectiveness
                }
            }
        }

        return bestEffectiveness
    }

    /**
     * Estimates if a move can knock out the defender.
     *
     * @param attacker The attacking Pastamon
     * @param defender The defending Pastamon
     * @param move The move to evaluate
     * @return True if the move likely results in a KO
     */
    private fun canKnockOut(
        attacker: BattleEngine.BattlePastamon,
        defender: BattleEngine.BattlePastamon,
        move: Move
    ): Boolean {
        if (move.power == null || move.category == MoveCategory.STATUS) {
            return false
        }

        // Rough damage estimation using simplified formula
        val power = move.power
        val effectiveness = TypeChart.getEffectiveness(move.type, defender.types)

        // STAB check
        val stab = if (move.type in attacker.types) 1.5f else 1f

        // Get attacker's attack stat
        val attackStat = when (move.category) {
            MoveCategory.PHYSICAL -> attacker.getEffectiveStat(com.pastamon.domain.model.battle.Stat.ATTACK)
            MoveCategory.SPECIAL -> attacker.getEffectiveStat(com.pastamon.domain.model.battle.Stat.SPECIAL_ATTACK)
            else -> attacker.stats.attack
        }

        // Get defender's defense stat
        val defenseStat = when (move.category) {
            MoveCategory.PHYSICAL -> defender.getEffectiveStat(com.pastamon.domain.model.battle.Stat.DEFENSE)
            MoveCategory.SPECIAL -> defender.getEffectiveStat(com.pastamon.domain.model.battle.Stat.SPECIAL_DEFENSE)
            else -> defender.stats.defense
        }

        // Simplified damage formula
        val level = attacker.level
        val baseDamage = ((2 * level / 5 + 2) * power * attackStat / defenseStat) / 50 + 2
        val estimatedDamage = (baseDamage * effectiveness * stab * 0.925f).toInt() // 0.925 = average random modifier

        return estimatedDamage >= defender.currentHp
    }

    /**
     * Gets a random action for the AI (used for very low difficulty or fallback).
     *
     * @param battleState The current battle state
     * @return A random valid action
     */
    fun getRandomAction(battleState: BattleEngine.BattleState): BattleEngine.BattleAction {
        val aiPastamon = battleState.opponentSide.activePastamon
            ?: return BattleEngine.BattleAction.UseMove(getStruggleMove())

        val usableMoves = aiPastamon.moves.filter { move ->
            val ppRemaining = aiPastamon.movePpRemaining[move.id] ?: move.pp
            ppRemaining > 0
        }

        return if (usableMoves.isNotEmpty()) {
            BattleEngine.BattleAction.UseMove(usableMoves.random())
        } else {
            BattleEngine.BattleAction.UseMove(getStruggleMove())
        }
    }

    /**
     * Predicts the player's likely action (for higher difficulty AI).
     *
     * @param battleState The current battle state
     * @param difficulty AI difficulty level
     * @return Predicted player action type
     */
    fun predictPlayerAction(
        battleState: BattleEngine.BattleState,
        difficulty: Int
    ): PlayerActionPrediction {
        if (difficulty < 7) {
            return PlayerActionPrediction.UNKNOWN
        }

        val playerPastamon = battleState.playerSide.activePastamon
            ?: return PlayerActionPrediction.UNKNOWN
        val aiPastamon = battleState.opponentSide.activePastamon
            ?: return PlayerActionPrediction.UNKNOWN

        // Low HP might mean healing item or switch
        val playerHpPercent = playerPastamon.currentHp.toFloat() / playerPastamon.maxHp
        if (playerHpPercent < 0.25f) {
            return if (Random.nextFloat() < 0.5f) {
                PlayerActionPrediction.SWITCH_OR_HEAL
            } else {
                PlayerActionPrediction.ATTACK
            }
        }

        // Type disadvantage might mean switch
        val playerEffectiveness = calculateBestMoveEffectiveness(playerPastamon, aiPastamon)
        val aiEffectiveness = calculateBestMoveEffectiveness(aiPastamon, playerPastamon)

        if (aiEffectiveness >= 2f && playerEffectiveness <= 1f) {
            return PlayerActionPrediction.LIKELY_SWITCH
        }

        return PlayerActionPrediction.ATTACK
    }

    /**
     * Predictions about what the player might do.
     */
    enum class PlayerActionPrediction {
        ATTACK,
        LIKELY_SWITCH,
        SWITCH_OR_HEAL,
        UNKNOWN
    }
}
