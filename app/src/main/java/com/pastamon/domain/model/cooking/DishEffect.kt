package com.pastamon.domain.model.cooking

import com.pastamon.domain.model.battle.Stat

/**
 * Represents the effects a cooked dish provides when consumed.
 *
 * @property statBoosts Map of stats to their multipliers (e.g., ATK -> 1.3 for 30% boost)
 * @property freshnessRestore Amount of freshness restored (0.0 to 1.0 representing percentage)
 * @property specialEffect Optional special effect granted by the dish
 * @property duration How long the effect lasts (in turns for battle, minutes for overworld)
 */
data class DishEffect(
    val statBoosts: Map<Stat, Float> = emptyMap(),
    val freshnessRestore: Float = 0f,
    val specialEffect: SpecialDishEffect? = null,
    val duration: Int = 3
) {
    /**
     * Scales the effect by a quality multiplier.
     * Used to adjust effects based on cooking quality.
     */
    fun scaledBy(multiplier: Float): DishEffect = DishEffect(
        statBoosts = statBoosts.mapValues { (_, boost) ->
            // Scale the boost portion, not the base (e.g., 1.3 -> 1.0 + (0.3 * multiplier))
            val boostPortion = boost - 1.0f
            1.0f + (boostPortion * multiplier)
        },
        freshnessRestore = (freshnessRestore * multiplier).coerceIn(0f, 1f),
        specialEffect = specialEffect,
        duration = (duration * multiplier).toInt().coerceAtLeast(1)
    )

    /**
     * Combines two dish effects together.
     */
    operator fun plus(other: DishEffect): DishEffect = DishEffect(
        statBoosts = (this.statBoosts.keys + other.statBoosts.keys).associateWith { stat ->
            val thisBoost = this.statBoosts[stat] ?: 1.0f
            val otherBoost = other.statBoosts[stat] ?: 1.0f
            // Multiply the boost portions together
            val combinedBoost = ((thisBoost - 1.0f) + (otherBoost - 1.0f))
            1.0f + combinedBoost
        },
        freshnessRestore = (this.freshnessRestore + other.freshnessRestore).coerceIn(0f, 1f),
        specialEffect = other.specialEffect ?: this.specialEffect,
        duration = maxOf(this.duration, other.duration)
    )

    companion object {
        /**
         * Creates an empty effect with no bonuses.
         */
        fun none(): DishEffect = DishEffect()
    }
}

/**
 * Special effects that can be granted by certain dishes.
 */
enum class SpecialDishEffect {
    /** Immunity to burn status */
    BURN_IMMUNITY,
    /** Immunity to all status conditions */
    STATUS_IMMUNITY,
    /** First attack has increased priority */
    PRIORITY_BOOST,
    /** Guaranteed critical hit on first attack */
    CRIT_BOOST,
    /** Herb-type moves deal 20% more damage */
    HERB_POWER,
    /** Fire-type moves deal 20% more damage */
    FIRE_POWER,
    /** Cheese-type moves deal 20% more damage */
    CHEESE_POWER,
    /** Oil-based moves deal 20% more damage */
    OIL_POWER,
    /** Recover HP each turn */
    REGENERATION,
    /** Cannot be flinched */
    FLINCH_IMMUNITY,
    /** Weather effects don't apply */
    WEATHER_IMMUNITY,
    /** Accuracy cannot be lowered */
    ACCURACY_LOCK,
    /** Speed cannot be lowered */
    SPEED_LOCK,
    /** Super effective moves deal 25% more damage */
    SUPER_EFFECTIVE_BOOST,
    /** Resist super effective damage by 25% */
    SUPER_EFFECTIVE_RESIST,
    /** Double experience gain */
    EXP_BOOST,
    /** Increased ingredient drop rate */
    INGREDIENT_FINDER,
    /** Increased encounter rate with rare Pastamon */
    RARE_ENCOUNTER,
    /** Reduced damage from physical attacks */
    PHYSICAL_RESIST,
    /** Reduced damage from special attacks */
    SPECIAL_RESIST,
    /** Chance to survive a KO with 1 HP */
    ENDURE,
    /** Moves cost less PP */
    PP_SAVER,
    /** Boost effect of healing items */
    HEALING_BOOST,
    /** Pasta-type moves are super effective against one additional type */
    PASTA_MASTERY,
    /** Doubles the effect of stat-boosting moves */
    STAT_AMPLIFIER
}
