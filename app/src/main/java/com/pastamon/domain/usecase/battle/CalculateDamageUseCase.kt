package com.pastamon.domain.usecase.battle

import com.pastamon.domain.model.battle.BattlePastamon
import com.pastamon.domain.model.battle.Move
import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.battle.SauceCoat
import com.pastamon.domain.model.battle.Stat
import com.pastamon.domain.model.battle.Temperature
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.PastamonType
import javax.inject.Inject
import kotlin.math.floor
import kotlin.random.Random

/**
 * Result of damage calculation containing the final damage amount and effectiveness details.
 *
 * @property damage The calculated damage amount
 * @property effectiveness The type effectiveness multiplier
 * @property isCritical Whether this was a critical hit
 * @property effectivenessMessage Message describing type effectiveness
 */
data class DamageResult(
    val damage: Int,
    val effectiveness: Float,
    val isCritical: Boolean,
    val effectivenessMessage: String?
)

/**
 * Use case for calculating battle damage.
 * Uses a formula inspired by Pokemon's damage calculation with Pastamon-specific modifiers.
 *
 * Base Formula:
 * Damage = ((2 * Level / 5 + 2) * Power * A/D) / 50 + 2) * Modifiers
 *
 * Modifiers include:
 * - STAB (Same Type Attack Bonus): 1.5x if move type matches attacker type
 * - Type effectiveness: 0.25x to 4x based on type matchups
 * - Critical hit: 1.5x damage
 * - Temperature: Varies based on move type and battlefield temperature
 * - Sauce coating: Various multipliers based on sauce type
 * - Random: 0.85 to 1.0 random variance
 */
class CalculateDamageUseCase @Inject constructor(
    private val checkTypeEffectivenessUseCase: CheckTypeEffectivenessUseCase
) {
    /**
     * Calculates damage for a move.
     *
     * @param attacker The attacking BattlePastamon
     * @param attackerSpecies The species data for the attacker
     * @param defender The defending BattlePastamon
     * @param defenderSpecies The species data for the defender
     * @param move The move being used
     * @param temperature The current battlefield temperature
     * @param attackerSauce The sauce coating on the attacker (if any)
     * @param defenderSauce The sauce coating on the defender (if any)
     * @return DamageResult containing damage amount and effectiveness details
     */
    operator fun invoke(
        attacker: BattlePastamon,
        attackerSpecies: PastamonSpecies,
        defender: BattlePastamon,
        defenderSpecies: PastamonSpecies,
        move: Move,
        temperature: Temperature,
        attackerSauce: SauceCoat? = attacker.currentSauce,
        defenderSauce: SauceCoat? = defender.currentSauce
    ): DamageResult {
        // Status moves don't deal direct damage
        if (move.category == MoveCategory.STATUS || move.power == null) {
            return DamageResult(
                damage = 0,
                effectiveness = 1f,
                isCritical = false,
                effectivenessMessage = null
            )
        }

        val level = attacker.instance.level
        val power = move.power

        // Get attack and defense stats based on move category
        val attackerStats = attacker.instance.calculateEffectiveStats(attackerSpecies.baseStats)
        val defenderStats = defender.instance.calculateEffectiveStats(defenderSpecies.baseStats)

        val (attackStat, defenseStat) = when (move.category) {
            MoveCategory.PHYSICAL -> {
                val atk = attacker.getEffectiveStat(Stat.ATTACK, attackerStats.attack)
                val def = defender.getEffectiveStat(Stat.DEFENSE, defenderStats.defense)
                atk to def
            }
            MoveCategory.SPECIAL -> {
                val spAtk = attacker.getEffectiveStat(Stat.SPECIAL_ATTACK, attackerStats.specialAttack)
                val spDef = defender.getEffectiveStat(Stat.SPECIAL_DEFENSE, defenderStats.specialDefense)
                spAtk to spDef
            }
            MoveCategory.STATUS -> 0 to 1 // Won't be used
        }

        // Base damage calculation
        val baseDamage = floor(
            (floor((2.0 * level / 5.0 + 2.0) * power * attackStat / defenseStat) / 50.0 + 2.0)
        )

        // Calculate modifiers
        var modifier = 1.0

        // STAB (Same Type Attack Bonus) - 1.5x if move type matches one of attacker's types
        val hasStab = attackerSpecies.types.contains(move.type)
        if (hasStab) {
            modifier *= STAB_MULTIPLIER
        }

        // Type effectiveness
        val effectivenessResult = checkTypeEffectivenessUseCase(move.type, defenderSpecies.types)
        modifier *= effectivenessResult.multiplier

        // Critical hit chance
        val critStage = calculateCritStage(attacker)
        val isCritical = rollCriticalHit(critStage)
        if (isCritical) {
            modifier *= CRITICAL_HIT_MULTIPLIER
        }

        // Temperature modifier
        val tempModifier = temperature.getDamageModifier(move.type)
        modifier *= tempModifier

        // Sauce modifiers for attacker
        attackerSauce?.let { sauce ->
            modifier *= when (move.category) {
                MoveCategory.PHYSICAL -> sauce.getOffensiveMultiplier()
                MoveCategory.SPECIAL -> sauce.getOffensiveMultiplier()
                MoveCategory.STATUS -> 1f
            }
        }

        // Sauce modifiers for defender (defensive bonus reduces damage)
        defenderSauce?.let { sauce ->
            modifier *= sauce.getDefensiveMultiplier()
        }

        // Random variance (0.85 to 1.0)
        val randomModifier = Random.nextDouble(RANDOM_MIN, RANDOM_MAX)
        modifier *= randomModifier

        // Burn reduces physical attack damage by 50%
        if (move.category == MoveCategory.PHYSICAL &&
            attacker.instance.statusCondition == com.pastamon.domain.model.pastamon.StatusCondition.BURNED
        ) {
            modifier *= BURN_PHYSICAL_MODIFIER
        }

        // Calculate final damage
        val finalDamage = floor(baseDamage * modifier).toInt().coerceAtLeast(1)

        return DamageResult(
            damage = finalDamage,
            effectiveness = effectivenessResult.multiplier,
            isCritical = isCritical,
            effectivenessMessage = effectivenessResult.message
        )
    }

    /**
     * Calculates the critical hit stage based on various factors.
     */
    private fun calculateCritStage(attacker: BattlePastamon): Int {
        var stage = 0

        // Focus Energy adds +2 to crit stage
        if (attacker.volatileStatus.contains(com.pastamon.domain.model.battle.VolatileStatus.FOCUS_ENERGY)) {
            stage += 2
        }

        return stage.coerceIn(0, MAX_CRIT_STAGE)
    }

    /**
     * Rolls for critical hit based on the crit stage.
     */
    private fun rollCriticalHit(critStage: Int): Boolean {
        val critChance = when (critStage) {
            0 -> 1.0 / 24.0      // ~4.17%
            1 -> 1.0 / 8.0       // 12.5%
            2 -> 1.0 / 2.0       // 50%
            else -> 1.0          // 100%
        }
        return Random.nextDouble() < critChance
    }

    companion object {
        private const val STAB_MULTIPLIER = 1.5
        private const val CRITICAL_HIT_MULTIPLIER = 1.5
        private const val RANDOM_MIN = 0.85
        private const val RANDOM_MAX = 1.0
        private const val BURN_PHYSICAL_MODIFIER = 0.5
        private const val MAX_CRIT_STAGE = 3
    }
}
