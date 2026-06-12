package com.pastamon.domain.model.battle

/**
 * Types of sauce that can coat a Pastamon during battle.
 * Each sauce provides different offensive and defensive modifiers.
 */
enum class SauceType {
    MARINARA,   // Tomato-based, boosts Fire moves
    ALFREDO,    // Cream-based, boosts defense
    PESTO,      // Herb-based, boosts speed
    VODKA,      // Spicy cream, boosts Special Attack
    BOLOGNESE,  // Meat-based, boosts Attack
    PRIMAVERA,  // Vegetable-based, gradual healing
    NERO,       // Squid ink, boosts Dark moves
    LIMONE;     // Lemon, boosts accuracy

    /**
     * Returns the offensive multiplier for this sauce type
     */
    fun getOffensiveMultiplier(): Float = when (this) {
        MARINARA -> 1.2f   // Fire move boost
        ALFREDO -> 1.0f    // No offensive boost
        PESTO -> 1.0f      // No direct offensive boost
        VODKA -> 1.3f      // Special Attack boost
        BOLOGNESE -> 1.3f  // Attack boost
        PRIMAVERA -> 1.0f  // No offensive boost
        NERO -> 1.2f       // Dark move boost
        LIMONE -> 1.0f     // No direct offensive boost
    }

    /**
     * Returns the defensive multiplier for this sauce type (lower is better)
     */
    fun getDefensiveMultiplier(): Float = when (this) {
        MARINARA -> 1.0f   // No defensive boost
        ALFREDO -> 0.8f    // Defense boost
        PESTO -> 1.0f      // No defensive boost
        VODKA -> 1.0f      // No defensive boost
        BOLOGNESE -> 1.0f  // No defensive boost
        PRIMAVERA -> 0.9f  // Slight defensive boost
        NERO -> 0.9f       // Slight defensive boost
        LIMONE -> 1.0f     // No defensive boost
    }

    /**
     * Returns the speed multiplier for this sauce type
     */
    fun getSpeedMultiplier(): Float = when (this) {
        MARINARA -> 1.0f
        ALFREDO -> 0.9f    // Cream makes you slower
        PESTO -> 1.3f      // Speed boost
        VODKA -> 1.0f
        BOLOGNESE -> 0.95f // Slightly slower
        PRIMAVERA -> 1.1f  // Light and fast
        NERO -> 1.0f
        LIMONE -> 1.1f     // Slight speed boost
    }

    /**
     * Returns the accuracy multiplier for this sauce type
     */
    fun getAccuracyMultiplier(): Float = when (this) {
        MARINARA -> 1.0f
        ALFREDO -> 0.95f   // Cream can be slippery
        PESTO -> 1.0f
        VODKA -> 0.9f      // Vodka affects accuracy
        BOLOGNESE -> 1.0f
        PRIMAVERA -> 1.0f
        NERO -> 0.95f      // Dark ink obscures vision
        LIMONE -> 1.2f     // Sharp and precise
    }

    /**
     * Whether this sauce provides healing over time
     */
    val providesHealing: Boolean
        get() = this == PRIMAVERA

    /**
     * Healing percentage per turn (if applicable)
     */
    val healingPerTurn: Float
        get() = if (this == PRIMAVERA) 0.0625f else 0f
}
