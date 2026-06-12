package com.pastamon.engine.battle

import com.pastamon.domain.model.battle.SauceType
import com.pastamon.domain.model.pastamon.PastamonType
import kotlin.random.Random

/**
 * Handles sauce application, effects, and removal in Pastamon battles.
 *
 * Sauces can:
 * - Modify type effectiveness
 * - Provide offensive/defensive bonuses
 * - Apply contact effects to attackers
 * - Provide healing over time
 * - Modify speed and accuracy
 */
object SauceSystem {

    /** Default number of turns a sauce lasts */
    const val DEFAULT_SAUCE_DURATION = 5

    /** Minimum sauce duration */
    const val MIN_SAUCE_DURATION = 3

    /** Maximum sauce duration */
    const val MAX_SAUCE_DURATION = 8

    /**
     * Represents an active sauce coating on a Pastamon.
     */
    data class ActiveSauce(
        val type: SauceType,
        val turnsRemaining: Int,
        val appliedByOpponent: Boolean = false
    ) {
        /**
         * Creates a new ActiveSauce with one less turn remaining.
         */
        fun tick(): ActiveSauce? {
            return if (turnsRemaining > 1) {
                copy(turnsRemaining = turnsRemaining - 1)
            } else {
                null
            }
        }

        /**
         * Whether this sauce has expired.
         */
        val isExpired: Boolean
            get() = turnsRemaining <= 0
    }

    /**
     * Result of contact damage calculation.
     */
    data class ContactEffectResult(
        val damage: Int = 0,
        val statusEffect: ContactStatusEffect? = null,
        val message: String? = null
    )

    /**
     * Possible status effects from sauce contact.
     */
    enum class ContactStatusEffect {
        BURN,
        SLOW,
        POISON
    }

    /**
     * Extended type data when sauce is applied.
     */
    data class SauceTypeModification(
        val addedWeaknesses: List<PastamonType> = emptyList(),
        val addedResistances: List<PastamonType> = emptyList(),
        val temporaryType: PastamonType? = null
    )

    /**
     * Applies a sauce to a Pastamon.
     *
     * @param sauceType The type of sauce to apply
     * @param currentSauce The Pastamon's current sauce (if any)
     * @param duration How long the sauce lasts
     * @param appliedByOpponent Whether the opponent applied this sauce
     * @return The new ActiveSauce, or the current one if it can't be replaced
     */
    fun applySauce(
        sauceType: SauceType,
        currentSauce: ActiveSauce?,
        duration: Int = DEFAULT_SAUCE_DURATION,
        appliedByOpponent: Boolean = false
    ): ActiveSauce {
        // New sauce replaces old sauce
        return ActiveSauce(
            type = sauceType,
            turnsRemaining = duration.coerceIn(MIN_SAUCE_DURATION, MAX_SAUCE_DURATION),
            appliedByOpponent = appliedByOpponent
        )
    }

    /**
     * Gets the type modifications provided by a sauce.
     */
    fun getTypeModifications(sauceType: SauceType): SauceTypeModification {
        return when (sauceType) {
            SauceType.MARINARA -> SauceTypeModification(
                addedWeaknesses = listOf(PastamonType.WATER),  // Fire sauce weak to water
                addedResistances = listOf(PastamonType.ICE),   // Resists ice
                temporaryType = PastamonType.FIRE              // Gains Fire typing
            )
            SauceType.ALFREDO -> SauceTypeModification(
                addedWeaknesses = listOf(PastamonType.FIRE),   // Cream melts
                addedResistances = listOf(PastamonType.PSYCHIC), // Mental protection
                temporaryType = PastamonType.CREAM
            )
            SauceType.PESTO -> SauceTypeModification(
                addedWeaknesses = listOf(PastamonType.FIRE),   // Herbs burn
                addedResistances = listOf(PastamonType.BUG),   // Repels bugs
                temporaryType = PastamonType.HERB
            )
            SauceType.VODKA -> SauceTypeModification(
                addedWeaknesses = listOf(PastamonType.FIRE),   // Alcohol burns
                addedResistances = listOf(PastamonType.ICE),   // Alcohol doesn't freeze
                temporaryType = null                           // No type change
            )
            SauceType.BOLOGNESE -> SauceTypeModification(
                addedWeaknesses = listOf(PastamonType.HERB),   // Meat countered by herbs
                addedResistances = listOf(PastamonType.VEGETABLE),
                temporaryType = PastamonType.MEAT
            )
            SauceType.PRIMAVERA -> SauceTypeModification(
                addedWeaknesses = listOf(PastamonType.BUG),    // Vegetables attract bugs
                addedResistances = listOf(PastamonType.WATER), // Plants like water
                temporaryType = PastamonType.VEGETABLE
            )
            SauceType.NERO -> SauceTypeModification(
                addedWeaknesses = listOf(PastamonType.LIGHT),  // Darkness weak to light
                addedResistances = listOf(PastamonType.PSYCHIC),
                temporaryType = PastamonType.DARK
            )
            SauceType.LIMONE -> SauceTypeModification(
                addedWeaknesses = listOf(),                    // No additional weaknesses
                addedResistances = listOf(PastamonType.DARK),  // Light/citrus counters dark
                temporaryType = null
            )
        }
    }

    /**
     * Calculates the contact effect when an attacker makes contact with a sauced Pastamon.
     *
     * @param defenderSauce The sauce on the defending Pastamon
     * @param attackerMaxHp Maximum HP of the attacker (for damage calculation)
     * @param makesContact Whether the attacking move makes contact
     * @param random Random instance for effect chances
     * @return ContactEffectResult with damage and status effects
     */
    fun calculateContactEffect(
        defenderSauce: ActiveSauce?,
        attackerMaxHp: Int,
        makesContact: Boolean,
        random: Random = Random.Default
    ): ContactEffectResult {
        if (defenderSauce == null || !makesContact) {
            return ContactEffectResult()
        }

        return when (defenderSauce.type) {
            SauceType.MARINARA -> {
                // Hot tomato sauce burns attackers (30% chance)
                if (random.nextFloat() < 0.3f) {
                    ContactEffectResult(
                        damage = (attackerMaxHp * 0.0625f).toInt().coerceAtLeast(1),
                        statusEffect = ContactStatusEffect.BURN,
                        message = "The hot marinara burns the attacker!"
                    )
                } else {
                    ContactEffectResult()
                }
            }
            SauceType.ALFREDO -> {
                // Thick cream slows attackers (40% chance)
                if (random.nextFloat() < 0.4f) {
                    ContactEffectResult(
                        statusEffect = ContactStatusEffect.SLOW,
                        message = "The thick alfredo sauce slows the attacker!"
                    )
                } else {
                    ContactEffectResult()
                }
            }
            SauceType.PESTO -> {
                // Pesto is slippery, no contact effect but grants evasion boost
                ContactEffectResult()
            }
            SauceType.VODKA -> {
                // Spicy vodka sauce burns (25% chance, stronger)
                if (random.nextFloat() < 0.25f) {
                    ContactEffectResult(
                        damage = (attackerMaxHp * 0.0833f).toInt().coerceAtLeast(1),
                        statusEffect = ContactStatusEffect.BURN,
                        message = "The spicy vodka sauce sears the attacker!"
                    )
                } else {
                    ContactEffectResult()
                }
            }
            SauceType.BOLOGNESE -> {
                // Meaty sauce, minor damage on contact
                ContactEffectResult(
                    damage = (attackerMaxHp * 0.0417f).toInt().coerceAtLeast(1),
                    message = "The rich bolognese splatters back at the attacker!"
                )
            }
            SauceType.PRIMAVERA -> {
                // Healthy vegetable sauce, no harmful contact effect
                ContactEffectResult()
            }
            SauceType.NERO -> {
                // Squid ink poisons (20% chance)
                if (random.nextFloat() < 0.2f) {
                    ContactEffectResult(
                        statusEffect = ContactStatusEffect.POISON,
                        message = "The squid ink nero sauce poisons the attacker!"
                    )
                } else {
                    ContactEffectResult()
                }
            }
            SauceType.LIMONE -> {
                // Acidic lemon, minor damage (always)
                ContactEffectResult(
                    damage = (attackerMaxHp * 0.0312f).toInt().coerceAtLeast(1),
                    message = "The acidic limone stings the attacker!"
                )
            }
        }
    }

    /**
     * Processes end-of-turn sauce effects.
     *
     * @param activeSauce The active sauce on the Pastamon
     * @param currentHp Current HP of the Pastamon
     * @param maxHp Maximum HP of the Pastamon
     * @return SauceEndOfTurnResult with healing, damage, and updated sauce state
     */
    fun processEndOfTurn(
        activeSauce: ActiveSauce?,
        currentHp: Int,
        maxHp: Int
    ): SauceEndOfTurnResult {
        if (activeSauce == null) {
            return SauceEndOfTurnResult()
        }

        var healing = 0
        var damage = 0
        var message: String? = null

        // Primavera provides healing over time
        if (activeSauce.type == SauceType.PRIMAVERA) {
            val healAmount = (maxHp * activeSauce.type.healingPerTurn).toInt()
            if (currentHp < maxHp && healAmount > 0) {
                healing = healAmount.coerceAtMost(maxHp - currentHp)
                message = "The primavera sauce restores health!"
            }
        }

        // Tick down the sauce duration
        val updatedSauce = activeSauce.tick()
        val sauceExpired = updatedSauce == null

        if (sauceExpired) {
            message = "The ${activeSauce.type.name.lowercase()} sauce wore off!"
        }

        return SauceEndOfTurnResult(
            healing = healing,
            damage = damage,
            message = message,
            updatedSauce = updatedSauce,
            sauceExpired = sauceExpired
        )
    }

    /**
     * Result of end-of-turn sauce processing.
     */
    data class SauceEndOfTurnResult(
        val healing: Int = 0,
        val damage: Int = 0,
        val message: String? = null,
        val updatedSauce: ActiveSauce? = null,
        val sauceExpired: Boolean = false
    )

    /**
     * Gets the stat modifiers provided by an active sauce.
     */
    fun getStatModifiers(activeSauce: ActiveSauce?): SauceStatModifiers {
        if (activeSauce == null) {
            return SauceStatModifiers()
        }

        return SauceStatModifiers(
            attackMultiplier = if (activeSauce.type == SauceType.BOLOGNESE) 1.3f else 1.0f,
            specialAttackMultiplier = if (activeSauce.type == SauceType.VODKA) 1.3f else 1.0f,
            defenseMultiplier = activeSauce.type.getDefensiveMultiplier(),
            speedMultiplier = activeSauce.type.getSpeedMultiplier(),
            accuracyMultiplier = activeSauce.type.getAccuracyMultiplier()
        )
    }

    /**
     * Stat modifiers from sauce.
     */
    data class SauceStatModifiers(
        val attackMultiplier: Float = 1.0f,
        val specialAttackMultiplier: Float = 1.0f,
        val defenseMultiplier: Float = 1.0f,
        val speedMultiplier: Float = 1.0f,
        val accuracyMultiplier: Float = 1.0f
    )

    /**
     * Calculates effective type for damage calculation when sauce is applied.
     *
     * @param baseTypes The Pastamon's base types
     * @param activeSauce The active sauce (if any)
     * @return List of effective types including any sauce-granted type
     */
    fun getEffectiveTypes(
        baseTypes: List<PastamonType>,
        activeSauce: ActiveSauce?
    ): List<PastamonType> {
        if (activeSauce == null) return baseTypes

        val mods = getTypeModifications(activeSauce.type)
        return if (mods.temporaryType != null && mods.temporaryType !in baseTypes) {
            baseTypes + mods.temporaryType
        } else {
            baseTypes
        }
    }

    /**
     * Calculates modified type effectiveness when sauce provides resistances/weaknesses.
     *
     * @param baseEffectiveness Original type effectiveness
     * @param attackType Type of the incoming attack
     * @param activeSauce Active sauce on the defender
     * @return Modified effectiveness multiplier
     */
    fun modifyTypeEffectiveness(
        baseEffectiveness: Float,
        attackType: PastamonType,
        activeSauce: ActiveSauce?
    ): Float {
        if (activeSauce == null) return baseEffectiveness

        val mods = getTypeModifications(activeSauce.type)
        var effectiveness = baseEffectiveness

        // Additional weaknesses (2x more damage)
        if (attackType in mods.addedWeaknesses) {
            effectiveness *= 2.0f
        }

        // Additional resistances (0.5x damage)
        if (attackType in mods.addedResistances) {
            effectiveness *= 0.5f
        }

        return effectiveness
    }

    /**
     * Removes sauce from a Pastamon (e.g., from a cleansing move).
     */
    fun removeSauce(): ActiveSauce? = null

    /**
     * Gets a description of the sauce's effects.
     */
    fun getSauceDescription(sauceType: SauceType): String {
        return when (sauceType) {
            SauceType.MARINARA -> "A hot tomato sauce that boosts Fire moves and may burn attackers."
            SauceType.ALFREDO -> "A thick cream sauce that boosts defense but may slow the user."
            SauceType.PESTO -> "A fragrant herb sauce that greatly boosts speed."
            SauceType.VODKA -> "A spicy cream sauce that boosts Special Attack and may burn attackers."
            SauceType.BOLOGNESE -> "A hearty meat sauce that boosts physical Attack."
            SauceType.PRIMAVERA -> "A healthy vegetable sauce that provides gradual healing."
            SauceType.NERO -> "A dark squid ink sauce that boosts Dark moves and may poison attackers."
            SauceType.LIMONE -> "An acidic lemon sauce that boosts accuracy."
        }
    }
}
