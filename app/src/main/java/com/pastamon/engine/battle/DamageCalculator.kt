package com.pastamon.engine.battle

import com.pastamon.domain.model.battle.Move
import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.battle.SauceType
import com.pastamon.domain.model.battle.StatusEffect
import com.pastamon.domain.model.pastamon.PastamonType
import kotlin.math.floor
import kotlin.random.Random

/**
 * Calculates damage for Pastamon battles using the core damage formula.
 *
 * Base damage formula:
 * baseDamage = ((2 * level / 5 + 2) * power * atk / def) / 50 + 2
 *
 * Then modifiers are applied for:
 * - STAB (Same Type Attack Bonus)
 * - Type effectiveness
 * - Temperature effects
 * - Sauce effects
 * - Freshness penalty
 * - Critical hits
 * - Random variance
 */
object DamageCalculator {

    /** Base critical hit chance (6.25%) */
    const val BASE_CRIT_CHANCE = 0.0625f

    /** Critical hit damage multiplier */
    const val CRIT_MULTIPLIER = 2.0f

    /** Enhanced critical hit multiplier with Pasta Perfection ability */
    const val PASTA_PERFECTION_CRIT_MULTIPLIER = 3.0f

    /** STAB (Same Type Attack Bonus) multiplier */
    const val STAB_MULTIPLIER = 1.5f

    /** Minimum random variance */
    const val MIN_RANDOM_VARIANCE = 0.85f

    /** Maximum random variance */
    const val MAX_RANDOM_VARIANCE = 1.0f

    /**
     * Result of a damage calculation containing all relevant information.
     */
    data class DamageResult(
        val damage: Int,
        val isCritical: Boolean,
        val typeEffectiveness: Float,
        val effectivenessDescription: String,
        val wasStab: Boolean,
        val modifiers: DamageModifiers
    )

    /**
     * All modifiers applied during damage calculation.
     */
    data class DamageModifiers(
        val stabMultiplier: Float = 1.0f,
        val typeMultiplier: Float = 1.0f,
        val temperatureMultiplier: Float = 1.0f,
        val offensiveSauceMultiplier: Float = 1.0f,
        val defensiveSauceMultiplier: Float = 1.0f,
        val freshnessPenalty: Float = 1.0f,
        val criticalMultiplier: Float = 1.0f,
        val randomVariance: Float = 1.0f,
        val burnPenalty: Float = 1.0f
    ) {
        val totalMultiplier: Float
            get() = stabMultiplier * typeMultiplier * temperatureMultiplier *
                    offensiveSauceMultiplier * defensiveSauceMultiplier *
                    freshnessPenalty * criticalMultiplier * randomVariance * burnPenalty
    }

    /**
     * Calculates the damage dealt by a move.
     *
     * @param attackerLevel Level of the attacking Pastamon
     * @param attackerAttack Attack or Special Attack stat (based on move category)
     * @param attackerTypes Types of the attacking Pastamon
     * @param attackerStatus Status effect on the attacker (if any)
     * @param attackerSauce Sauce coating on the attacker (if any)
     * @param attackerFreshness Freshness percentage (0.0 to 1.0, 1.0 = fresh)
     * @param attackerHasPastaPerfection Whether attacker has Pasta Perfection ability
     * @param defenderDefense Defense or Special Defense stat (based on move category)
     * @param defenderTypes Types of the defending Pastamon
     * @param defenderSauce Sauce coating on the defender (if any)
     * @param move The move being used
     * @param temperature Current battlefield temperature
     * @param critStageBonus Additional critical hit stages from moves/abilities
     * @param random Random instance for variance calculation
     * @return DamageResult containing damage and all relevant information
     */
    fun calculateDamage(
        attackerLevel: Int,
        attackerAttack: Int,
        attackerTypes: List<PastamonType>,
        attackerStatus: StatusEffect? = null,
        attackerSauce: SauceType? = null,
        attackerFreshness: Float = 1.0f,
        attackerHasPastaPerfection: Boolean = false,
        defenderDefense: Int,
        defenderTypes: List<PastamonType>,
        defenderSauce: SauceType? = null,
        move: Move,
        temperature: Int = TemperatureSystem.DEFAULT_TEMPERATURE,
        critStageBonus: Int = 0,
        random: Random = Random.Default
    ): DamageResult {
        // Status moves don't deal damage
        if (move.category == MoveCategory.STATUS || move.power == null) {
            return DamageResult(
                damage = 0,
                isCritical = false,
                typeEffectiveness = 1.0f,
                effectivenessDescription = "",
                wasStab = false,
                modifiers = DamageModifiers()
            )
        }

        val power = move.power

        // Calculate base damage using the formula
        val baseDamage = calculateBaseDamage(attackerLevel, power, attackerAttack, defenderDefense)

        // Calculate all modifiers
        val modifiers = calculateModifiers(
            attackerTypes = attackerTypes,
            attackerStatus = attackerStatus,
            attackerSauce = attackerSauce,
            attackerFreshness = attackerFreshness,
            attackerHasPastaPerfection = attackerHasPastaPerfection,
            defenderTypes = defenderTypes,
            defenderSauce = defenderSauce,
            moveType = move.type,
            moveCategory = move.category,
            temperature = temperature,
            critStageBonus = critStageBonus,
            random = random
        )

        // Apply modifiers to base damage
        val finalDamage = floor(baseDamage * modifiers.totalMultiplier).toInt().coerceAtLeast(1)

        return DamageResult(
            damage = finalDamage,
            isCritical = modifiers.criticalMultiplier > 1.0f,
            typeEffectiveness = modifiers.typeMultiplier,
            effectivenessDescription = TypeChart.describeEffectiveness(modifiers.typeMultiplier),
            wasStab = modifiers.stabMultiplier > 1.0f,
            modifiers = modifiers
        )
    }

    /**
     * Calculates the base damage before modifiers.
     *
     * Formula: ((2 * level / 5 + 2) * power * atk / def) / 50 + 2
     */
    private fun calculateBaseDamage(level: Int, power: Int, attack: Int, defense: Int): Float {
        val levelFactor = (2.0f * level / 5.0f) + 2.0f
        val statRatio = attack.toFloat() / defense.coerceAtLeast(1).toFloat()
        return ((levelFactor * power * statRatio) / 50.0f) + 2.0f
    }

    /**
     * Calculates all damage modifiers.
     */
    private fun calculateModifiers(
        attackerTypes: List<PastamonType>,
        attackerStatus: StatusEffect?,
        attackerSauce: SauceType?,
        attackerFreshness: Float,
        attackerHasPastaPerfection: Boolean,
        defenderTypes: List<PastamonType>,
        defenderSauce: SauceType?,
        moveType: PastamonType,
        moveCategory: MoveCategory,
        temperature: Int,
        critStageBonus: Int,
        random: Random
    ): DamageModifiers {
        // STAB
        val stabMultiplier = if (moveType in attackerTypes) STAB_MULTIPLIER else 1.0f

        // Type effectiveness
        val typeMultiplier = TypeChart.getEffectiveness(moveType, defenderTypes)

        // Temperature effects
        val temperatureMultiplier = calculateTemperatureModifier(moveType, temperature)

        // Sauce effects (offensive)
        val offensiveSauceMultiplier = calculateOffensiveSauceModifier(attackerSauce, moveType, moveCategory)

        // Sauce effects (defensive)
        val defensiveSauceMultiplier = defenderSauce?.getDefensiveMultiplier() ?: 1.0f

        // Freshness penalty (lower freshness = less damage)
        val freshnessPenalty = calculateFreshnessPenalty(attackerFreshness)

        // Critical hit
        val isCritical = rollForCritical(critStageBonus, random)
        val criticalMultiplier = if (isCritical) {
            if (attackerHasPastaPerfection) PASTA_PERFECTION_CRIT_MULTIPLIER else CRIT_MULTIPLIER
        } else {
            1.0f
        }

        // Random variance (85-100%)
        val randomVariance = random.nextFloat() * (MAX_RANDOM_VARIANCE - MIN_RANDOM_VARIANCE) + MIN_RANDOM_VARIANCE

        // Burn penalty (reduces physical attack damage)
        val burnPenalty = if (attackerStatus == StatusEffect.BURNED && moveCategory == MoveCategory.PHYSICAL) {
            0.5f
        } else {
            1.0f
        }

        return DamageModifiers(
            stabMultiplier = stabMultiplier,
            typeMultiplier = typeMultiplier,
            temperatureMultiplier = temperatureMultiplier,
            offensiveSauceMultiplier = offensiveSauceMultiplier,
            defensiveSauceMultiplier = defensiveSauceMultiplier,
            freshnessPenalty = freshnessPenalty,
            criticalMultiplier = criticalMultiplier,
            randomVariance = randomVariance,
            burnPenalty = burnPenalty
        )
    }

    /**
     * Calculates temperature modifier based on move type and current temperature.
     */
    private fun calculateTemperatureModifier(moveType: PastamonType, temperature: Int): Float {
        val tempState = TemperatureSystem.getTemperatureState(temperature)
        return tempState.getMoveModifier(moveType)
    }

    /**
     * Calculates offensive sauce modifier based on sauce type, move type, and category.
     */
    private fun calculateOffensiveSauceModifier(
        sauce: SauceType?,
        moveType: PastamonType,
        moveCategory: MoveCategory
    ): Float {
        if (sauce == null) return 1.0f

        var modifier = 1.0f

        // Sauce-specific move type bonuses
        when (sauce) {
            SauceType.MARINARA -> {
                if (moveType == PastamonType.FIRE) modifier *= 1.2f
            }
            SauceType.NERO -> {
                if (moveType == PastamonType.DARK) modifier *= 1.2f
            }
            SauceType.VODKA -> {
                if (moveCategory == MoveCategory.SPECIAL) modifier *= 1.3f
            }
            SauceType.BOLOGNESE -> {
                if (moveCategory == MoveCategory.PHYSICAL) modifier *= 1.3f
            }
            else -> { /* No special move type bonus */ }
        }

        return modifier
    }

    /**
     * Calculates freshness penalty.
     * Fresh Pastamon (1.0) deal full damage, stale (0.0) deal 50% damage.
     */
    private fun calculateFreshnessPenalty(freshness: Float): Float {
        val clampedFreshness = freshness.coerceIn(0.0f, 1.0f)
        // Linear scale from 0.5 (stale) to 1.0 (fresh)
        return 0.5f + (clampedFreshness * 0.5f)
    }

    /**
     * Rolls for a critical hit based on crit stages.
     *
     * Crit stage chances:
     * Stage 0: 1/16 (6.25%)
     * Stage 1: 1/8 (12.5%)
     * Stage 2: 1/4 (25%)
     * Stage 3: 1/3 (33.3%)
     * Stage 4+: 1/2 (50%)
     */
    private fun rollForCritical(critStageBonus: Int, random: Random): Boolean {
        val critChance = when (critStageBonus.coerceIn(0, 4)) {
            0 -> 1.0f / 16.0f
            1 -> 1.0f / 8.0f
            2 -> 1.0f / 4.0f
            3 -> 1.0f / 3.0f
            else -> 1.0f / 2.0f
        }
        // nextFloat() returns uniform [0, 1); `< critChance` yields exactly the documented probability.
        return random.nextFloat() < critChance
    }

    /**
     * Calculates if a move hits based on accuracy and evasion.
     *
     * @param moveAccuracy Base move accuracy (null = always hits)
     * @param attackerAccuracyStage Attacker's accuracy stage modifier (-6 to +6)
     * @param defenderEvasionStage Defender's evasion stage modifier (-6 to +6)
     * @param sauceAccuracyModifier Accuracy modifier from sauce (if any)
     * @param random Random instance for hit calculation
     * @return True if the move hits
     */
    fun calculateHit(
        moveAccuracy: Int?,
        attackerAccuracyStage: Int = 0,
        defenderEvasionStage: Int = 0,
        sauceAccuracyModifier: Float = 1.0f,
        random: Random = Random.Default
    ): Boolean {
        // Moves with null accuracy always hit
        if (moveAccuracy == null) return true

        // Calculate accuracy/evasion stage multiplier
        val accuracyStage = attackerAccuracyStage.coerceIn(-6, 6)
        val evasionStage = defenderEvasionStage.coerceIn(-6, 6)

        val accuracyMultiplier = getAccuracyStageMultiplier(accuracyStage)
        val evasionMultiplier = getEvasionStageMultiplier(evasionStage)

        // Final hit chance
        val finalAccuracy = (moveAccuracy / 100.0f) * accuracyMultiplier * (1.0f / evasionMultiplier) * sauceAccuracyModifier

        return random.nextFloat() < finalAccuracy.coerceAtMost(1.0f)
    }

    /**
     * Gets accuracy stage multiplier.
     */
    private fun getAccuracyStageMultiplier(stage: Int): Float {
        return when (stage) {
            -6 -> 3f / 9f
            -5 -> 3f / 8f
            -4 -> 3f / 7f
            -3 -> 3f / 6f
            -2 -> 3f / 5f
            -1 -> 3f / 4f
            0 -> 1f
            1 -> 4f / 3f
            2 -> 5f / 3f
            3 -> 6f / 3f
            4 -> 7f / 3f
            5 -> 8f / 3f
            6 -> 9f / 3f
            else -> 1f
        }
    }

    /**
     * Gets evasion stage multiplier.
     */
    private fun getEvasionStageMultiplier(stage: Int): Float {
        return when (stage) {
            -6 -> 3f / 9f
            -5 -> 3f / 8f
            -4 -> 3f / 7f
            -3 -> 3f / 6f
            -2 -> 3f / 5f
            -1 -> 3f / 4f
            0 -> 1f
            1 -> 4f / 3f
            2 -> 5f / 3f
            3 -> 6f / 3f
            4 -> 7f / 3f
            5 -> 8f / 3f
            6 -> 9f / 3f
            else -> 1f
        }
    }
}
