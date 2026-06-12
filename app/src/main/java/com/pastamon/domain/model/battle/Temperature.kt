package com.pastamon.domain.model.battle

import com.pastamon.domain.model.pastamon.PastamonType

/**
 * Represents the temperature state of the battlefield.
 * Temperature affects different Pastamon types in various ways.
 *
 * @param currentTemp The current temperature value (0-100+)
 */
data class Temperature(
    val currentTemp: Int
) {
    /**
     * Temperature range classification
     */
    enum class Range {
        FROZEN,     // 0-15: Ice types thrive, Fire types struggle
        COLD,       // 16-35: Slight advantage to Ice
        ROOM_TEMP,  // 36-65: Neutral, no modifiers
        WARM,       // 66-85: Slight advantage to Fire
        HOT,        // 86-99: Fire types thrive, Ice types struggle
        BOILING     // 100+: Extreme heat, Water evaporates
    }

    /**
     * Gets the current temperature range
     */
    val range: Range
        get() = when {
            currentTemp <= FROZEN_MAX -> Range.FROZEN
            currentTemp <= COLD_MAX -> Range.COLD
            currentTemp <= ROOM_TEMP_MAX -> Range.ROOM_TEMP
            currentTemp <= WARM_MAX -> Range.WARM
            currentTemp <= HOT_MAX -> Range.HOT
            else -> Range.BOILING
        }

    /**
     * Returns the damage modifier for a given type based on current temperature
     */
    fun getDamageModifier(type: PastamonType): Float = when (type) {
        PastamonType.FIRE -> when (range) {
            Range.FROZEN -> 0.5f
            Range.COLD -> 0.75f
            Range.ROOM_TEMP -> 1.0f
            Range.WARM -> 1.25f
            Range.HOT -> 1.5f
            Range.BOILING -> 1.75f
        }
        PastamonType.ICE -> when (range) {
            Range.FROZEN -> 1.75f
            Range.COLD -> 1.5f
            Range.ROOM_TEMP -> 1.0f
            Range.WARM -> 0.75f
            Range.HOT -> 0.5f
            Range.BOILING -> 0.25f
        }
        PastamonType.WATER -> when (range) {
            Range.FROZEN -> 0.75f  // Frozen water
            Range.COLD -> 1.0f
            Range.ROOM_TEMP -> 1.0f
            Range.WARM -> 1.0f
            Range.HOT -> 0.85f
            Range.BOILING -> 0.5f  // Evaporating
        }
        PastamonType.CREAM -> when (range) {
            Range.FROZEN -> 0.8f   // Cream solidifies
            Range.COLD -> 1.1f     // Cream holds better cold
            Range.ROOM_TEMP -> 1.0f
            Range.WARM -> 0.9f
            Range.HOT -> 0.7f      // Cream breaks
            Range.BOILING -> 0.5f
        }
        PastamonType.CHEESE -> when (range) {
            Range.FROZEN -> 0.7f   // Too solid
            Range.COLD -> 0.9f
            Range.ROOM_TEMP -> 1.0f
            Range.WARM -> 1.2f     // Melty and powerful
            Range.HOT -> 1.3f      // Gooey and strong
            Range.BOILING -> 0.8f  // Burns
        }
        else -> 1.0f  // Neutral for other types
    }

    /**
     * Returns the speed modifier based on temperature for a given type
     */
    fun getSpeedModifier(type: PastamonType): Float = when (type) {
        PastamonType.ICE -> when (range) {
            Range.FROZEN -> 1.3f
            Range.COLD -> 1.15f
            Range.ROOM_TEMP -> 1.0f
            Range.WARM -> 0.9f
            Range.HOT -> 0.7f
            Range.BOILING -> 0.5f
        }
        PastamonType.FIRE -> when (range) {
            Range.FROZEN -> 0.7f
            Range.COLD -> 0.85f
            Range.ROOM_TEMP -> 1.0f
            Range.WARM -> 1.1f
            Range.HOT -> 1.2f
            Range.BOILING -> 1.3f
        }
        else -> 1.0f
    }

    /**
     * Increases temperature by the given amount
     */
    fun heat(amount: Int): Temperature = Temperature((currentTemp + amount).coerceAtMost(MAX_TEMP))

    /**
     * Decreases temperature by the given amount
     */
    fun cool(amount: Int): Temperature = Temperature((currentTemp - amount).coerceAtLeast(MIN_TEMP))

    /**
     * Moves temperature toward room temperature by the given amount
     */
    fun normalize(amount: Int = 5): Temperature {
        val target = ROOM_TEMP_DEFAULT
        return when {
            currentTemp > target -> Temperature((currentTemp - amount).coerceAtLeast(target))
            currentTemp < target -> Temperature((currentTemp + amount).coerceAtMost(target))
            else -> this
        }
    }

    companion object {
        // Temperature range boundaries
        const val MIN_TEMP = 0
        const val FROZEN_MAX = 15
        const val COLD_MAX = 35
        const val ROOM_TEMP_MAX = 65
        const val WARM_MAX = 85
        const val HOT_MAX = 99
        const val MAX_TEMP = 150

        // Default temperatures
        const val ROOM_TEMP_DEFAULT = 50
        const val FROZEN_DEFAULT = 5
        const val BOILING_DEFAULT = 100

        /**
         * Creates a Temperature at room temperature
         */
        fun roomTemp(): Temperature = Temperature(ROOM_TEMP_DEFAULT)

        /**
         * Creates a Temperature at freezing
         */
        fun frozen(): Temperature = Temperature(FROZEN_DEFAULT)

        /**
         * Creates a Temperature at boiling
         */
        fun boiling(): Temperature = Temperature(BOILING_DEFAULT)
    }
}
