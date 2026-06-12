package com.pastamon.domain.usecase.time

import com.pastamon.domain.model.pastamon.PastamonType
import javax.inject.Inject

/**
 * Effects that are modified based on meal period.
 *
 * @property expMultiplier Experience gain multiplier
 * @property catchRateMultiplier Catch rate multiplier
 * @property encounterRateMultiplier Wild encounter rate multiplier
 * @property dishBuffDurationMultiplier Duration multiplier for dish buffs
 * @property freshnessDecayMultiplier Freshness decay rate multiplier (lower is better)
 * @property typeSpawnBoosts Map of types that have increased spawn rates
 * @property typeStatBoosts Map of types that get stat bonuses
 * @property specialEffect Description of any special effect
 */
data class MealTimeEffects(
    val expMultiplier: Float = 1.0f,
    val catchRateMultiplier: Float = 1.0f,
    val encounterRateMultiplier: Float = 1.0f,
    val dishBuffDurationMultiplier: Float = 1.0f,
    val freshnessDecayMultiplier: Float = 1.0f,
    val typeSpawnBoosts: Map<PastamonType, Float> = emptyMap(),
    val typeStatBoosts: Map<PastamonType, StatBoost> = emptyMap(),
    val specialEffect: String? = null
)

/**
 * Stat boost for a specific type.
 */
data class StatBoost(
    val attackBonus: Float = 0f,
    val defenseBonus: Float = 0f,
    val speedBonus: Float = 0f,
    val specialAttackBonus: Float = 0f,
    val specialDefenseBonus: Float = 0f
)

/**
 * Result of applying meal time effects.
 *
 * @property mealPeriod The current meal period
 * @property effects The effects being applied
 * @property message Descriptive message about the current effects
 */
data class MealTimeEffectsResult(
    val mealPeriod: MealPeriod,
    val effects: MealTimeEffects,
    val message: String
)

/**
 * Use case for applying bonuses based on meal period.
 * Different times of day provide different gameplay bonuses.
 */
class ApplyMealTimeEffectsUseCase @Inject constructor(
    private val getCurrentMealPeriodUseCase: GetCurrentMealPeriodUseCase
) {
    /**
     * Gets the current meal time effects.
     *
     * @return MealTimeEffectsResult with current period and effects
     */
    operator fun invoke(): MealTimeEffectsResult {
        val periodResult = getCurrentMealPeriodUseCase()
        val effects = getEffectsForPeriod(periodResult.mealPeriod)
        val message = generateMessage(periodResult.mealPeriod, effects)

        return MealTimeEffectsResult(
            mealPeriod = periodResult.mealPeriod,
            effects = effects,
            message = message
        )
    }

    /**
     * Gets the effects for a specific meal period.
     */
    fun getEffectsForPeriod(period: MealPeriod): MealTimeEffects {
        return when (period) {
            MealPeriod.BREAKFAST -> MealTimeEffects(
                expMultiplier = 1.10f,
                typeSpawnBoosts = mapOf(
                    PastamonType.EGG to 2.0f,
                    PastamonType.PASTRY to 1.5f
                ),
                typeStatBoosts = mapOf(
                    PastamonType.EGG to StatBoost(attackBonus = 0.1f, speedBonus = 0.1f)
                ),
                freshnessDecayMultiplier = 0.9f,
                specialEffect = "Egg-type Pastamon are energized and more common!"
            )

            MealPeriod.BRUNCH -> MealTimeEffects(
                expMultiplier = 1.05f,
                encounterRateMultiplier = 0.8f,
                freshnessDecayMultiplier = 0.85f,
                typeSpawnBoosts = mapOf(
                    PastamonType.CREAM to 1.3f,
                    PastamonType.PASTRY to 1.3f
                ),
                specialEffect = "A relaxed time. Wild Pastamon are calmer."
            )

            MealPeriod.LUNCH -> MealTimeEffects(
                dishBuffDurationMultiplier = 1.5f,
                typeSpawnBoosts = mapOf(
                    PastamonType.WHEAT to 1.5f,
                    PastamonType.TOMATO to 1.5f,
                    PastamonType.MEAT to 1.3f
                ),
                typeStatBoosts = mapOf(
                    PastamonType.WHEAT to StatBoost(defenseBonus = 0.1f),
                    PastamonType.TOMATO to StatBoost(specialAttackBonus = 0.1f)
                ),
                specialEffect = "Pranzo! Dish buffs last 50% longer."
            )

            MealPeriod.SIESTA -> MealTimeEffects(
                encounterRateMultiplier = 0.7f,
                freshnessDecayMultiplier = 0.7f,
                typeSpawnBoosts = mapOf(
                    PastamonType.PSYCHIC to 1.5f
                ),
                typeStatBoosts = mapOf(
                    PastamonType.PSYCHIC to StatBoost(specialDefenseBonus = 0.15f)
                ),
                specialEffect = "Wild Pastamon are resting. Freshness decays slower."
            )

            MealPeriod.APERITIVO -> MealTimeEffects(
                typeSpawnBoosts = mapOf(
                    PastamonType.CHEESE to 1.8f,
                    PastamonType.HERB to 1.8f,
                    PastamonType.VEGETABLE to 1.5f
                ),
                typeStatBoosts = mapOf(
                    PastamonType.CHEESE to StatBoost(defenseBonus = 0.15f),
                    PastamonType.HERB to StatBoost(speedBonus = 0.15f)
                ),
                encounterRateMultiplier = 1.2f,
                specialEffect = "Appetizer hour! Cheese and Herb types gather."
            )

            MealPeriod.DINNER -> MealTimeEffects(
                catchRateMultiplier = 1.20f,
                expMultiplier = 1.15f,
                typeSpawnBoosts = mapOf(
                    PastamonType.MEAT to 1.5f,
                    PastamonType.WHEAT to 1.3f,
                    PastamonType.FIRE to 1.3f
                ),
                typeStatBoosts = mapOf(
                    PastamonType.MEAT to StatBoost(attackBonus = 0.15f),
                    PastamonType.FIRE to StatBoost(attackBonus = 0.1f, specialAttackBonus = 0.1f)
                ),
                specialEffect = "Cena! Golden hour for catching. +20% catch rate!"
            )

            MealPeriod.LATE_NIGHT -> MealTimeEffects(
                typeSpawnBoosts = mapOf(
                    PastamonType.DARK to 2.0f,
                    PastamonType.FIRE to 0.5f
                ),
                typeStatBoosts = mapOf(
                    PastamonType.DARK to StatBoost(
                        attackBonus = 0.2f,
                        speedBonus = 0.1f
                    )
                ),
                encounterRateMultiplier = 1.1f,
                specialEffect = "Dark-type Pastamon emerge from the shadows."
            )

            MealPeriod.MIDNIGHT -> MealTimeEffects(
                typeSpawnBoosts = mapOf(
                    PastamonType.DARK to 2.5f,
                    PastamonType.PSYCHIC to 1.5f,
                    PastamonType.ICE to 1.3f
                ),
                typeStatBoosts = mapOf(
                    PastamonType.DARK to StatBoost(
                        attackBonus = 0.25f,
                        specialAttackBonus = 0.15f
                    ),
                    PastamonType.PSYCHIC to StatBoost(
                        specialAttackBonus = 0.2f
                    )
                ),
                encounterRateMultiplier = 0.8f,
                catchRateMultiplier = 0.9f,
                specialEffect = "Rare Pastamon may appear... but catching is harder."
            )
        }
    }

    /**
     * Generates a descriptive message for the current effects.
     */
    private fun generateMessage(period: MealPeriod, effects: MealTimeEffects): String {
        val bonuses = mutableListOf<String>()

        if (effects.expMultiplier > 1f) {
            val percent = ((effects.expMultiplier - 1f) * 100).toInt()
            bonuses.add("+$percent% EXP")
        }
        if (effects.catchRateMultiplier > 1f) {
            val percent = ((effects.catchRateMultiplier - 1f) * 100).toInt()
            bonuses.add("+$percent% Catch Rate")
        }
        if (effects.dishBuffDurationMultiplier > 1f) {
            val percent = ((effects.dishBuffDurationMultiplier - 1f) * 100).toInt()
            bonuses.add("+$percent% Dish Buff Duration")
        }

        val typeBoosts = effects.typeSpawnBoosts.entries
            .filter { it.value > 1f }
            .map { "${it.key.name} spawns" }

        val message = StringBuilder()
        message.append("${period.displayName}: ${period.description}")

        if (bonuses.isNotEmpty()) {
            message.append("\nBonuses: ${bonuses.joinToString(", ")}")
        }
        if (typeBoosts.isNotEmpty()) {
            message.append("\nIncreased: ${typeBoosts.joinToString(", ")}")
        }

        return message.toString()
    }

    /**
     * Gets the spawn rate multiplier for a specific type at the current time.
     */
    fun getTypeSpawnMultiplier(type: PastamonType): Float {
        val effects = invoke().effects
        return effects.typeSpawnBoosts[type] ?: 1.0f
    }

    /**
     * Gets the stat boost for a specific type at the current time.
     */
    fun getTypeStatBoost(type: PastamonType): StatBoost? {
        val effects = invoke().effects
        return effects.typeStatBoosts[type]
    }

    /**
     * Checks if it's currently a good time to catch a specific type.
     * Returns true if the type has a spawn boost of 1.5x or more.
     */
    fun isGoodTimeForType(type: PastamonType): Boolean {
        return getTypeSpawnMultiplier(type) >= 1.5f
    }

    /**
     * Gets all types that are currently boosted.
     */
    fun getBoostedTypes(): List<PastamonType> {
        val effects = invoke().effects
        return effects.typeSpawnBoosts
            .filter { it.value > 1f }
            .map { it.key }
    }

    /**
     * Gets the best meal periods for a specific type.
     */
    fun getBestPeriodsForType(type: PastamonType): List<MealPeriod> {
        return MealPeriod.entries.filter { period ->
            val effects = getEffectsForPeriod(period)
            (effects.typeSpawnBoosts[type] ?: 1f) >= 1.5f
        }
    }
}
