package com.pastamon.domain.usecase.battle

import com.pastamon.domain.model.battle.BattlePastamon
import com.pastamon.domain.model.battle.Move
import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.battle.MoveEffect
import com.pastamon.domain.model.battle.SauceCoat
import com.pastamon.domain.model.battle.Stat
import com.pastamon.domain.model.battle.StatusEffect
import com.pastamon.domain.model.battle.Target
import com.pastamon.domain.model.battle.Temperature
import com.pastamon.domain.model.battle.VolatileStatus
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.StatusCondition
import javax.inject.Inject
import kotlin.random.Random

/**
 * Result of applying a move in battle.
 *
 * @property attacker The updated attacker state
 * @property defender The updated defender state
 * @property damageDealt Amount of damage dealt (0 for status moves)
 * @property damageResult Detailed damage calculation result (null for status moves)
 * @property statusApplied Status condition applied to defender (if any)
 * @property statChanges List of stat changes that occurred
 * @property sauceApplied Sauce coating that was applied (if any)
 * @property moveHit Whether the move hit
 * @property moveFailed Whether the move failed for other reasons
 * @property messages List of battle messages to display
 */
data class MoveResult(
    val attacker: BattlePastamon,
    val defender: BattlePastamon,
    val damageDealt: Int,
    val damageResult: DamageResult?,
    val statusApplied: StatusCondition?,
    val statChanges: List<StatChangeResult>,
    val sauceApplied: SauceCoat?,
    val moveHit: Boolean,
    val moveFailed: Boolean,
    val messages: List<String>
)

/**
 * Result of a stat change.
 */
data class StatChangeResult(
    val target: Target,
    val stat: Stat,
    val stages: Int,
    val newStage: Int
)

/**
 * Use case for applying a move in battle.
 * Handles damage calculation, stat changes, status effects, and sauce application.
 */
class ApplyMoveUseCase @Inject constructor(
    private val calculateDamageUseCase: CalculateDamageUseCase
) {
    /**
     * Applies a move from attacker to defender.
     *
     * @param attacker The attacking BattlePastamon
     * @param attackerSpecies Species data for attacker
     * @param defender The defending BattlePastamon
     * @param defenderSpecies Species data for defender
     * @param move The move being used
     * @param temperature Current battlefield temperature
     * @return MoveResult containing all effects and updated states
     */
    operator fun invoke(
        attacker: BattlePastamon,
        attackerSpecies: PastamonSpecies,
        defender: BattlePastamon,
        defenderSpecies: PastamonSpecies,
        move: Move,
        temperature: Temperature
    ): MoveResult {
        val messages = mutableListOf<String>()
        var updatedAttacker = attacker.setLastMove(move.id)
        var updatedDefender = defender
        val statChanges = mutableListOf<StatChangeResult>()
        var statusApplied: StatusCondition? = null
        var sauceApplied: SauceCoat? = null
        var damageDealt = 0
        var damageResult: DamageResult? = null

        // Check if attacker can act
        if (!canAct(attacker)) {
            return MoveResult(
                attacker = updatedAttacker,
                defender = updatedDefender,
                damageDealt = 0,
                damageResult = null,
                statusApplied = null,
                statChanges = emptyList(),
                sauceApplied = null,
                moveHit = false,
                moveFailed = true,
                messages = listOf("${getDisplayName(attacker)} can't move!")
            )
        }

        messages.add("${getDisplayName(attacker)} used ${move.name}!")

        // Check if defender is protected
        if (updatedDefender.isProtected) {
            messages.add("${getDisplayName(defender)} protected itself!")
            return MoveResult(
                attacker = updatedAttacker,
                defender = updatedDefender,
                damageDealt = 0,
                damageResult = null,
                statusApplied = null,
                statChanges = emptyList(),
                sauceApplied = null,
                moveHit = false,
                moveFailed = false,
                messages = messages
            )
        }

        // Accuracy check
        val moveHit = checkAccuracy(updatedAttacker, updatedDefender, move)
        if (!moveHit) {
            messages.add("${getDisplayName(attacker)}'s attack missed!")
            return MoveResult(
                attacker = updatedAttacker,
                defender = updatedDefender,
                damageDealt = 0,
                damageResult = null,
                statusApplied = null,
                statChanges = emptyList(),
                sauceApplied = null,
                moveHit = false,
                moveFailed = false,
                messages = messages
            )
        }

        // Process damage for damaging moves
        if (move.isDamaging) {
            damageResult = calculateDamageUseCase(
                attacker = updatedAttacker,
                attackerSpecies = attackerSpecies,
                defender = updatedDefender,
                defenderSpecies = defenderSpecies,
                move = move,
                temperature = temperature
            )
            damageDealt = damageResult.damage
            updatedDefender = updatedDefender.takeDamage(damageDealt)

            // Add effectiveness message
            damageResult.effectivenessMessage?.let { messages.add(it) }

            // Add critical hit message
            if (damageResult.isCritical) {
                messages.add("A critical hit!")
            }
        }

        // Process move effects
        for (effect in move.effects) {
            when (effect) {
                is MoveEffect.StatChange -> {
                    val (newAttacker, newDefender, change) = applyStatChange(
                        effect, updatedAttacker, updatedDefender
                    )
                    updatedAttacker = newAttacker
                    updatedDefender = newDefender
                    change?.let {
                        statChanges.add(it)
                        messages.add(getStatChangeMessage(it, updatedAttacker, updatedDefender))
                    }
                }

                is MoveEffect.StatusInflict -> {
                    if (Random.nextFloat() <= effect.chance) {
                        val newStatus = mapStatusEffect(effect.status)
                        if (updatedDefender.instance.statusCondition == null && newStatus != null) {
                            updatedDefender = updatedDefender.copy(
                                instance = updatedDefender.instance.copy(statusCondition = newStatus),
                                badlyPoisonedTurns = if (newStatus == StatusCondition.BADLY_POISONED) 0 else updatedDefender.badlyPoisonedTurns
                            )
                            statusApplied = newStatus
                            messages.add("${getDisplayName(updatedDefender)} was ${getStatusMessage(newStatus)}!")
                        }
                    }
                }

                is MoveEffect.SauceApply -> {
                    val newSauce = SauceCoat.apply(effect.sauce)
                    updatedDefender = updatedDefender.applySauce(newSauce)
                    sauceApplied = newSauce
                    messages.add("${getDisplayName(updatedDefender)} was coated in ${effect.sauce.name.lowercase()}!")
                }

                is MoveEffect.Healing -> {
                    val maxHp = updatedAttacker.instance.calculateEffectiveStats(attackerSpecies.baseStats).hp
                    val healAmount = (maxHp * effect.percentage).toInt()
                    updatedAttacker = updatedAttacker.heal(healAmount, maxHp)
                    messages.add("${getDisplayName(updatedAttacker)} restored HP!")
                }

                is MoveEffect.Recoil -> {
                    val recoilDamage = (damageDealt * effect.percentage).toInt()
                    if (recoilDamage > 0) {
                        updatedAttacker = updatedAttacker.takeDamage(recoilDamage)
                        messages.add("${getDisplayName(updatedAttacker)} was hurt by recoil!")
                    }
                }

                is MoveEffect.Drain -> {
                    val drainAmount = (damageDealt * effect.percentage).toInt()
                    val maxHp = updatedAttacker.instance.calculateEffectiveStats(attackerSpecies.baseStats).hp
                    updatedAttacker = updatedAttacker.heal(drainAmount, maxHp)
                    messages.add("${getDisplayName(updatedAttacker)} drained energy!")
                }

                is MoveEffect.Flinch -> {
                    if (Random.nextFloat() <= effect.chance) {
                        updatedDefender = updatedDefender.addVolatileStatus(VolatileStatus.FLINCHED)
                        messages.add("${getDisplayName(updatedDefender)} flinched!")
                    }
                }

                is MoveEffect.Trapping -> {
                    updatedDefender = updatedDefender.addVolatileStatus(VolatileStatus.TRAPPED)
                    messages.add("${getDisplayName(updatedDefender)} was trapped!")
                }

                is MoveEffect.Protection -> {
                    updatedAttacker = updatedAttacker.addVolatileStatus(VolatileStatus.PROTECTED)
                    messages.add("${getDisplayName(updatedAttacker)} protected itself!")
                }

                is MoveEffect.TemperatureChange -> {
                    // Temperature change is handled at battle state level
                    val changeType = if (effect.amount > 0) "heated up" else "cooled down"
                    messages.add("The battlefield $changeType!")
                }

                else -> {
                    // Handle other effects as needed
                }
            }
        }

        return MoveResult(
            attacker = updatedAttacker,
            defender = updatedDefender,
            damageDealt = damageDealt,
            damageResult = damageResult,
            statusApplied = statusApplied,
            statChanges = statChanges,
            sauceApplied = sauceApplied,
            moveHit = true,
            moveFailed = false,
            messages = messages
        )
    }

    /**
     * Checks if the attacker can act this turn.
     */
    private fun canAct(attacker: BattlePastamon): Boolean {
        if (attacker.isFainted) return false
        if (!attacker.canAct) return false

        // Check for paralysis
        if (attacker.instance.statusCondition == StatusCondition.PARALYZED) {
            if (Random.nextFloat() < PARALYSIS_CHANCE) {
                return false
            }
        }

        // Check for sleep/soggy
        if (attacker.instance.statusCondition == StatusCondition.ASLEEP) {
            return false // Would need turn counter for wake check
        }

        // Check for frozen
        if (attacker.instance.statusCondition == StatusCondition.FROZEN) {
            // 20% chance to thaw each turn
            if (Random.nextFloat() >= FREEZE_THAW_CHANCE) {
                return false
            }
        }

        return true
    }

    /**
     * Checks if the move hits based on accuracy.
     */
    private fun checkAccuracy(
        attacker: BattlePastamon,
        defender: BattlePastamon,
        move: Move
    ): Boolean {
        if (move.alwaysHits) return true

        val baseAccuracy = move.accuracy ?: return true
        val accuracyStage = attacker.getStatStage(Stat.ACCURACY)
        val evasionStage = defender.getStatStage(Stat.EVASION)

        val accuracyMultiplier = Stat.ACCURACY.getMultiplier(accuracyStage)
        val evasionMultiplier = Stat.EVASION.getMultiplier(evasionStage)

        // Apply sauce modifiers
        val sauceAccuracyMod = attacker.currentSauce?.getAccuracyMultiplier() ?: 1f

        val finalAccuracy = (baseAccuracy * accuracyMultiplier / evasionMultiplier * sauceAccuracyMod).toInt()

        return Random.nextInt(100) < finalAccuracy
    }

    /**
     * Applies a stat change effect.
     */
    private fun applyStatChange(
        effect: MoveEffect.StatChange,
        attacker: BattlePastamon,
        defender: BattlePastamon
    ): Triple<BattlePastamon, BattlePastamon, StatChangeResult?> {
        return when (effect.target) {
            Target.SELF -> {
                val newAttacker = attacker.modifyStatStage(effect.stat, effect.stages)
                val result = StatChangeResult(
                    target = Target.SELF,
                    stat = effect.stat,
                    stages = effect.stages,
                    newStage = newAttacker.getStatStage(effect.stat)
                )
                Triple(newAttacker, defender, result)
            }
            Target.OPPONENT -> {
                val newDefender = defender.modifyStatStage(effect.stat, effect.stages)
                val result = StatChangeResult(
                    target = Target.OPPONENT,
                    stat = effect.stat,
                    stages = effect.stages,
                    newStage = newDefender.getStatStage(effect.stat)
                )
                Triple(attacker, newDefender, result)
            }
            else -> Triple(attacker, defender, null)
        }
    }

    /**
     * Gets the display name for a BattlePastamon.
     */
    private fun getDisplayName(pastamon: BattlePastamon): String {
        return pastamon.instance.displayName
    }

    /**
     * Maps StatusEffect to StatusCondition.
     */
    private fun mapStatusEffect(effect: StatusEffect): StatusCondition? {
        return when (effect) {
            StatusEffect.BURNED -> StatusCondition.BURNED
            StatusEffect.FROZEN -> StatusCondition.FROZEN
            StatusEffect.PARALYZED -> StatusCondition.PARALYZED
            StatusEffect.POISONED -> StatusCondition.POISONED
            StatusEffect.BADLY_POISONED -> StatusCondition.BADLY_POISONED
            StatusEffect.SOGGY -> StatusCondition.ASLEEP
            StatusEffect.CONFUSED -> null // Confusion is volatile
        }
    }

    /**
     * Gets the message for a status condition.
     */
    private fun getStatusMessage(status: StatusCondition): String {
        return when (status) {
            StatusCondition.BURNED -> "burned"
            StatusCondition.FROZEN -> "frozen solid"
            StatusCondition.PARALYZED -> "paralyzed"
            StatusCondition.POISONED -> "poisoned"
            StatusCondition.BADLY_POISONED -> "badly poisoned"
            StatusCondition.ASLEEP -> "put to sleep"
            StatusCondition.STALE -> "made stale"
        }
    }

    /**
     * Gets the message for a stat change.
     */
    private fun getStatChangeMessage(
        change: StatChangeResult,
        attacker: BattlePastamon,
        defender: BattlePastamon
    ): String {
        val target = if (change.target == Target.SELF) attacker else defender
        val statName = change.stat.name.lowercase().replace("_", " ")
        val changeText = when {
            change.stages >= 3 -> "rose drastically"
            change.stages == 2 -> "rose sharply"
            change.stages == 1 -> "rose"
            change.stages == -1 -> "fell"
            change.stages == -2 -> "fell sharply"
            change.stages <= -3 -> "fell drastically"
            else -> "changed"
        }
        return "${getDisplayName(target)}'s $statName $changeText!"
    }

    companion object {
        private const val PARALYSIS_CHANCE = 0.25f
        private const val FREEZE_THAW_CHANCE = 0.20f
    }
}
