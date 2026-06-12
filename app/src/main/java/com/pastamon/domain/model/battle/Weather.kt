package com.pastamon.domain.model.battle

/**
 * Weather conditions that affect the battlefield.
 */
enum class Weather {
    BOILING_STEAM,    // Boosts Water and Fire, reduces accuracy
    KITCHEN_FIRE,     // Boosts Fire, hurts non-Fire types
    FREEZER_BLAST,    // Boosts Ice, hail damage to non-Ice
    HERB_BREEZE,      // Boosts Herb, gradual healing
    GREASE_RAIN,      // Reduces speed, boosts Meat type
    NONE;

    /**
     * Default duration in turns for weather effects
     */
    val defaultDuration: Int
        get() = when (this) {
            NONE -> 0
            else -> 5
        }
}
