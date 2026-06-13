package com.pastamon.domain.usecase.battle

import com.pastamon.domain.model.battle.BattlePastamon
import com.pastamon.domain.model.battle.Move
import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.battle.SauceCoat
import com.pastamon.domain.model.battle.Stat
import com.pastamon.domain.model.battle.Temperature
import com.pastamon.domain.model.battle.VolatileStatus
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.StatusCondition
import com.pastamon.engine.battle.DamageCalculator
import javax.inject.Inject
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
 *
 * This is now a thin adapter over [DamageCalculator], which is the single
 * source of truth for the damage formula (STAB, type effectiveness, temperature,
 * sauce-by-move-type, freshness, abilities, crit, burn, random variance).
 *
 * This adapter is responsible only for:
 * - extracting the relevant stats/types/status from the [BattlePastamon] /
 *   [PastamonSpecies] domain models,
 * - translating those into the primitive inputs [DamageCalculator] expects,
 * - mapping [DamageCalculator]'s [DamageCalculator.DamageResult] back into this
 *   use case's [DamageResult] (which callers such as [ApplyMoveUseCase] depend on).
 *
 * The previous duplicate/divergent formula that lived here has been removed.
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

        // Resolve effective attack/defense stats from the domain models, picking the
        // physical/special pair based on the move category (same selection the engine expects).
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
            MoveCategory.STATUS -> 0 to 1 // Unreachable: handled above
        }

        // Delegate the actual formula to DamageCalculator (single source of truth).
        val result = DamageCalculator.calculateDamage(
            attackerLevel = attacker.instance.level,
            attackerAttack = attackStat,
            attackerTypes = attackerSpecies.types,
            attackerStatus = mapBurnStatus(attacker.instance.statusCondition),
            attackerSauce = attackerSauce?.type,
            attackerFreshness = normalizeFreshness(attacker.instance.freshness),
            attackerHasPastaPerfection = hasPastaPerfection(attackerSpecies),
            defenderDefense = defenseStat,
            defenderTypes = defenderSpecies.types,
            defenderSauce = defenderSauce?.type,
            move = move,
            temperature = temperature.currentTemp,
            critStageBonus = calculateCritStageBonus(attacker),
            random = Random.Default
        )

        // Reuse the use-case-level effectiveness messaging (tiering) which is keyed off
        // the same TypeChart-derived multiplier DamageCalculator used.
        val message = checkTypeEffectivenessUseCase(move.type, defenderSpecies.types).message

        return DamageResult(
            damage = result.damage,
            effectiveness = result.typeEffectiveness,
            isCritical = result.isCritical,
            effectivenessMessage = message
        )
    }

    /**
     * Maps the instance's burn condition to the engine [StatusEffect] the damage
     * calculator inspects (it only cares about burn for the physical-attack penalty).
     */
    private fun mapBurnStatus(
        condition: StatusCondition?
    ): com.pastamon.domain.model.battle.StatusEffect? {
        return if (condition == StatusCondition.BURNED) {
            com.pastamon.domain.model.battle.StatusEffect.BURNED
        } else {
            null
        }
    }

    /**
     * Converts the instance freshness (0..100 percentage) into the 0.0..1.0 ratio
     * that [DamageCalculator] expects for its freshness penalty.
     */
    private fun normalizeFreshness(freshness: Float): Float {
        return (freshness / 100f).coerceIn(0f, 1f)
    }

    /**
     * Detects the Pasta Perfection ability (enhanced crit multiplier) by species ability name.
     */
    private fun hasPastaPerfection(species: PastamonSpecies): Boolean {
        return species.ability.equals("Pasta Perfection", ignoreCase = true)
    }

    /**
     * Calculates the bonus crit stage from battle state (e.g. Focus Energy adds +2),
     * matching the previous behavior of this use case.
     */
    private fun calculateCritStageBonus(attacker: BattlePastamon): Int {
        var stage = 0
        if (attacker.volatileStatus.contains(VolatileStatus.FOCUS_ENERGY)) {
            stage += 2
        }
        return stage.coerceIn(0, MAX_CRIT_STAGE)
    }

    companion object {
        private const val MAX_CRIT_STAGE = 4
    }
}
