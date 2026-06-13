package com.pastamon.engine.battle

import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.domain.model.pastamon.PastamonType.*

/**
 * Type effectiveness chart for Pastamon battles.
 *
 * Handles type matchups for both primary (food-based) and secondary (elemental) types,
 * including special cross-type interactions.
 *
 * Effectiveness values:
 * - 4.0f: Super special interaction (e.g., Fire melts Cream)
 * - 2.0f: Super effective
 * - 1.0f: Normal effectiveness (default)
 * - 0.5f: Not very effective (weak)
 * - 0.0f: No effect (immune)
 */
object TypeChart {

    /**
     * Type effectiveness multipliers stored as attacker -> defender -> multiplier
     */
    private val effectivenessChart: Map<Pair<PastamonType, PastamonType>, Float> = buildMap {
        // ==========================================
        // PRIMARY TYPES (Food-based)
        // ==========================================

        // CHEESE effectiveness
        // Super effective against: Meat, Tomato
        put(CHEESE to MEAT, 2.0f)
        put(CHEESE to TOMATO, 2.0f)
        // Weak against: Cheese, Vegetable
        put(CHEESE to CHEESE, 0.5f)
        put(CHEESE to VEGETABLE, 0.5f)

        // MEAT effectiveness
        // Super effective against: Vegetable
        put(MEAT to VEGETABLE, 2.0f)
        // Weak against: Meat, Herb
        put(MEAT to MEAT, 0.5f)
        put(MEAT to HERB, 0.5f)

        // TOMATO effectiveness
        // Super effective against: Cheese, Cream
        put(TOMATO to CHEESE, 2.0f)
        put(TOMATO to CREAM, 2.0f)
        // Weak against: Wheat, Tomato
        put(TOMATO to WHEAT, 0.5f)
        put(TOMATO to TOMATO, 0.5f)

        // CREAM effectiveness
        // Super effective against: Herb, Egg
        put(CREAM to HERB, 2.0f)
        put(CREAM to EGG, 2.0f)
        // Weak against: Tomato, Cream
        put(CREAM to TOMATO, 0.5f)
        put(CREAM to CREAM, 0.5f)

        // HERB effectiveness
        // Super effective against: Wheat, Meat
        put(HERB to WHEAT, 2.0f)
        put(HERB to MEAT, 2.0f)
        // Weak against: Herb, Vegetable
        put(HERB to HERB, 0.5f)
        put(HERB to VEGETABLE, 0.5f)

        // VEGETABLE effectiveness
        // Super effective against: Potato
        put(VEGETABLE to POTATO, 2.0f)
        // Weak against: Meat, Vegetable
        put(VEGETABLE to MEAT, 0.5f)
        put(VEGETABLE to VEGETABLE, 0.5f)

        // EGG effectiveness
        // No super effective matchups
        // Weak against: Cream, Egg
        put(EGG to CREAM, 0.5f)
        put(EGG to EGG, 0.5f)

        // POTATO effectiveness
        // No super effective matchups
        // Weak against: Vegetable, Potato
        put(POTATO to VEGETABLE, 0.5f)
        put(POTATO to POTATO, 0.5f)

        // WHEAT effectiveness (no specified matchups - neutral)
        // Wheat has no super effective or weak matchups defined

        // ==========================================
        // SECONDARY TYPES (Elemental/Magical)
        // ==========================================

        // FIRE effectiveness
        // Super effective against: Ice, Steel
        put(FIRE to ICE, 2.0f)
        put(FIRE to STEEL, 2.0f)
        // Weak against: Fire
        put(FIRE to FIRE, 0.5f)

        // ICE effectiveness
        // Super effective against: Air
        put(ICE to AIR, 2.0f)
        // Weak against: Fire, Ice, Steel
        put(ICE to FIRE, 0.5f)
        put(ICE to ICE, 0.5f)
        put(ICE to STEEL, 0.5f)

        // ELECTRIC effectiveness
        // Super effective against: Air
        put(ELECTRIC to AIR, 2.0f)
        // Weak against: Electric
        put(ELECTRIC to ELECTRIC, 0.5f)

        // DARK effectiveness
        // Super effective against: Psychic
        put(DARK to PSYCHIC, 2.0f)
        // Weak against: Dark, Light
        put(DARK to DARK, 0.5f)
        put(DARK to LIGHT, 0.5f)

        // LIGHT effectiveness
        // Super effective against: Dark
        put(LIGHT to DARK, 2.0f)
        // Weak against: Light, Psychic
        put(LIGHT to LIGHT, 0.5f)
        put(LIGHT to PSYCHIC, 0.5f)

        // PSYCHIC effectiveness
        // Super effective against: Dark (weak - 0.5x, but design says "super effective against Dark (weak)")
        // This seems contradictory; interpreting as Psychic is weak (0.5x) against Dark
        put(PSYCHIC to DARK, 0.5f)
        // Weak against: Psychic
        put(PSYCHIC to PSYCHIC, 0.5f)

        // STEEL effectiveness
        // Super effective against: Ice
        put(STEEL to ICE, 2.0f)
        // Weak against: Fire, Electric, Steel
        put(STEEL to FIRE, 0.5f)
        put(STEEL to ELECTRIC, 0.5f)
        put(STEEL to STEEL, 0.5f)

        // AIR effectiveness
        // No super effective matchups
        // Weak against: Ice, Electric, Air
        put(AIR to ICE, 0.5f)
        put(AIR to ELECTRIC, 0.5f)
        put(AIR to AIR, 0.5f)

        // ==========================================
        // SPECIAL CROSS-TYPE INTERACTIONS
        // ==========================================
        // These represent unique flavor-based interactions

        // Fire on Cream: 4x (melts)
        put(FIRE to CREAM, 4.0f)

        // Ice on Herb: 4x (freezes)
        put(ICE to HERB, 4.0f)

        // Steel on Cheese: 2x (shreds)
        put(STEEL to CHEESE, 2.0f)

        // Electric on Water: 4x (conducts) - for Rice/Water types
        put(ELECTRIC to WATER, 4.0f)

        // ==========================================
        // PRESERVED MATCHUPS (from former CheckTypeEffectivenessUseCase)
        // ==========================================
        // These were carried over when that duplicate table was deleted.

        // Immunities (0x). Set unconditionally even if a non-zero entry exists.
        // ELECTRIC -> POTATO: grounded, no charge passes through.
        put(ELECTRIC to POTATO, 0.0f)
        // PSYCHIC -> DARK: overrides the prior 0.5x entry; Dark is immune to Psychic.
        put(PSYCHIC to DARK, 0.0f)

        // RICE offensive row
        put(RICE to WATER, 2.0f)
        put(RICE to MEAT, 2.0f)
        put(RICE to BUG, 0.5f)
        put(RICE to FIRE, 0.5f)

        // PASTRY offensive row
        put(PASTRY to CREAM, 2.0f)
        put(PASTRY to EGG, 2.0f)
        put(PASTRY to WATER, 0.5f)
        put(PASTRY to FIRE, 0.5f)

        // WATER offensive row
        // Note: WATER -> FIRE here is the WATER attacker; the ELECTRIC -> WATER 4x
        // special interaction above has a different attacker and is unaffected.
        put(WATER to FIRE, 2.0f)
        put(WATER to POTATO, 2.0f)
        put(WATER to HERB, 0.5f)
        put(WATER to WATER, 0.5f)
        put(WATER to RICE, 0.5f)

        // BUG offensive row
        put(BUG to WHEAT, 2.0f)
        put(BUG to HERB, 2.0f)
        put(BUG to PSYCHIC, 2.0f)
        put(BUG to FIRE, 0.5f)
        put(BUG to AIR, 0.5f)
        put(BUG to STEEL, 0.5f)

        // WHEAT offensive row
        put(WHEAT to ICE, 2.0f)
        put(WHEAT to WATER, 0.5f)
        put(WHEAT to FIRE, 0.5f)
        put(WHEAT to BUG, 0.5f)
    }

    /**
     * Gets the base effectiveness of an attack type against a single defender type.
     *
     * @param attackType The type of the attacking move
     * @param defenderType The type of the defending Pastamon
     * @return The effectiveness multiplier (default 1.0f if no special interaction)
     */
    fun getBaseEffectiveness(attackType: PastamonType, defenderType: PastamonType): Float {
        return effectivenessChart[attackType to defenderType] ?: 1.0f
    }

    /**
     * Calculates the combined type effectiveness of an attack against a Pastamon
     * with potentially multiple types. For dual-type Pastamon, the effectiveness
     * values are multiplied together.
     *
     * Example: A Fire attack against a Cream/Ice Pastamon would be:
     * Fire vs Cream (4.0x) * Fire vs Ice (2.0x) = 8.0x total
     *
     * @param attackType The type of the attacking move
     * @param defenderTypes The list of types the defending Pastamon has
     * @return The combined effectiveness multiplier
     */
    fun getEffectiveness(attackType: PastamonType, defenderTypes: List<PastamonType>): Float {
        if (defenderTypes.isEmpty()) {
            return 1.0f
        }

        return defenderTypes.fold(1.0f) { acc, defenderType ->
            acc * getBaseEffectiveness(attackType, defenderType)
        }
    }

    /**
     * Describes the effectiveness level as a human-readable string.
     *
     * @param effectiveness The effectiveness multiplier
     * @return A description of the effectiveness level
     */
    fun describeEffectiveness(effectiveness: Float): String {
        return when {
            effectiveness >= 4.0f -> "It's devastatingly effective!"
            effectiveness >= 2.0f -> "It's super effective!"
            effectiveness == 1.0f -> ""
            effectiveness > 0.0f && effectiveness < 1.0f -> "It's not very effective..."
            effectiveness == 0.0f -> "It has no effect..."
            else -> ""
        }
    }

    /**
     * Checks if a move would be super effective (2x or higher) against the defender.
     *
     * @param attackType The type of the attacking move
     * @param defenderTypes The list of types the defending Pastamon has
     * @return True if the attack is super effective
     */
    fun isSuperEffective(attackType: PastamonType, defenderTypes: List<PastamonType>): Boolean {
        return getEffectiveness(attackType, defenderTypes) >= 2.0f
    }

    /**
     * Checks if a move would be not very effective (less than 1x) against the defender.
     *
     * @param attackType The type of the attacking move
     * @param defenderTypes The list of types the defending Pastamon has
     * @return True if the attack is not very effective
     */
    fun isNotVeryEffective(attackType: PastamonType, defenderTypes: List<PastamonType>): Boolean {
        val effectiveness = getEffectiveness(attackType, defenderTypes)
        return effectiveness > 0.0f && effectiveness < 1.0f
    }

    /**
     * Checks if a move would have no effect (0x) against the defender.
     *
     * @param attackType The type of the attacking move
     * @param defenderTypes The list of types the defending Pastamon has
     * @return True if the attack has no effect
     */
    fun hasNoEffect(attackType: PastamonType, defenderTypes: List<PastamonType>): Boolean {
        return getEffectiveness(attackType, defenderTypes) == 0.0f
    }

    /**
     * Gets all types that the given attack type is super effective against.
     *
     * @param attackType The attacking type to check
     * @return List of types that the attack is super effective against
     */
    fun getSuperEffectiveAgainst(attackType: PastamonType): List<PastamonType> {
        return PastamonType.entries.filter { defenderType ->
            getBaseEffectiveness(attackType, defenderType) >= 2.0f
        }
    }

    /**
     * Gets all types that the given attack type is weak against.
     *
     * @param attackType The attacking type to check
     * @return List of types that resist the attack
     */
    fun getWeakAgainst(attackType: PastamonType): List<PastamonType> {
        return PastamonType.entries.filter { defenderType ->
            val effectiveness = getBaseEffectiveness(attackType, defenderType)
            effectiveness > 0.0f && effectiveness < 1.0f
        }
    }

    /**
     * Gets all types that are super effective against the given defender type.
     *
     * @param defenderType The defending type to check
     * @return List of types that are super effective against the defender
     */
    fun getWeaknessesFor(defenderType: PastamonType): List<PastamonType> {
        return PastamonType.entries.filter { attackType ->
            getBaseEffectiveness(attackType, defenderType) >= 2.0f
        }
    }

    /**
     * Gets all types that are resisted by the given defender type.
     *
     * @param defenderType The defending type to check
     * @return List of types that the defender resists
     */
    fun getResistancesFor(defenderType: PastamonType): List<PastamonType> {
        return PastamonType.entries.filter { attackType ->
            val effectiveness = getBaseEffectiveness(attackType, defenderType)
            effectiveness > 0.0f && effectiveness < 1.0f
        }
    }
}
