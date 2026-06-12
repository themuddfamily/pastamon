package com.pastamon.engine.battle

import com.pastamon.domain.model.pastamon.PastamonType

/**
 * Manages battlefield temperature in Pastamon battles.
 *
 * Temperature affects various aspects of combat:
 * - Move effectiveness (Fire/Ice moves modified)
 * - Type-specific effects (Water slowed in cold, Ice takes damage in hot)
 * - Critical environmental effects at extreme temperatures
 *
 * Temperature Range: 0-100+
 * - FROZEN (0-15): Ice dominant
 * - COLD (16-35): Ice favored
 * - ROOM_TEMP (36-65): Neutral
 * - WARM (66-85): Fire favored
 * - HOT (86-99): Fire dominant
 * - BOILING (100+): Extreme fire, lethal for Ice types
 */
object TemperatureSystem {

    /** Default starting temperature */
    const val DEFAULT_TEMPERATURE = 50

    /** Minimum temperature */
    const val MIN_TEMPERATURE = 0

    /** Maximum temperature */
    const val MAX_TEMPERATURE = 150

    /** Temperature change from Fire moves (range) */
    const val FIRE_MOVE_TEMP_MIN = 5
    const val FIRE_MOVE_TEMP_MAX = 15

    /** Temperature change from Ice moves (range) */
    const val ICE_MOVE_TEMP_MIN = -15
    const val ICE_MOVE_TEMP_MAX = -5

    /** Turns for Ice types to faint at BOILING temperature */
    const val BOILING_FAINT_TURNS = 3

    /**
     * Temperature states with their effects.
     */
    enum class TemperatureState(
        val minTemp: Int,
        val maxTemp: Int,
        val description: String
    ) {
        FROZEN(0, 15, "Frozen solid! The battlefield is encased in ice."),
        COLD(16, 35, "Cold. A chill permeates the arena."),
        ROOM_TEMP(36, 65, "Room temperature. A comfortable cooking environment."),
        WARM(66, 85, "Warm. The heat is building up."),
        HOT(86, 99, "Hot! The arena sizzles with heat."),
        BOILING(100, MAX_TEMPERATURE, "BOILING! Steam rises from every surface!");

        /**
         * Gets the move power modifier for a specific type in this temperature state.
         */
        fun getMoveModifier(moveType: PastamonType): Float {
            return when (this) {
                FROZEN -> when (moveType) {
                    PastamonType.ICE -> 1.5f      // Ice +50%
                    PastamonType.FIRE -> 0.75f   // Fire -25%
                    else -> 1.0f
                }
                COLD -> when (moveType) {
                    PastamonType.ICE -> 1.25f    // Ice +25%
                    PastamonType.FIRE -> 0.9f   // Fire -10%
                    else -> 1.0f
                }
                ROOM_TEMP -> 1.0f                // No modifiers
                WARM -> when (moveType) {
                    PastamonType.FIRE -> 1.1f   // Fire +10%
                    PastamonType.ICE -> 0.75f   // Ice -25%
                    PastamonType.CREAM -> 0.85f // Cream moves weaker
                    else -> 1.0f
                }
                HOT -> when (moveType) {
                    PastamonType.FIRE -> 1.25f  // Fire +25%
                    PastamonType.ICE -> 0.5f    // Ice -50% (very weak)
                    PastamonType.CREAM -> 0.7f  // Cream moves even weaker
                    else -> 1.0f
                }
                BOILING -> when (moveType) {
                    PastamonType.FIRE -> 1.5f   // Fire +50%
                    PastamonType.ICE -> 0.25f   // Ice nearly useless
                    PastamonType.WATER -> 1.3f  // Water empowered (steam)
                    PastamonType.CREAM -> 0.5f  // Cream curdles
                    else -> 1.0f
                }
            }
        }

        /**
         * Gets the speed modifier for a specific type in this temperature state.
         */
        fun getSpeedModifier(pastamonTypes: List<PastamonType>): Float {
            return when (this) {
                FROZEN, COLD -> {
                    if (PastamonType.WATER in pastamonTypes) 0.75f  // Water types slowed
                    else if (PastamonType.ICE in pastamonTypes) 1.1f // Ice types faster
                    else 1.0f
                }
                HOT, BOILING -> {
                    if (PastamonType.FIRE in pastamonTypes) 1.1f    // Fire types faster
                    else if (PastamonType.ICE in pastamonTypes) 0.7f // Ice types sluggish
                    else 1.0f
                }
                else -> 1.0f
            }
        }

        /**
         * Returns true if Ice types take passive damage in this temperature.
         */
        val damagesIceTypes: Boolean
            get() = this == HOT || this == BOILING

        /**
         * Returns true if Ice types will faint over time in this temperature.
         */
        val fatalToIceTypes: Boolean
            get() = this == BOILING

        /**
         * Gets the passive damage percentage for Ice types (per turn).
         */
        fun getIceTypeDamage(): Float {
            return when (this) {
                HOT -> 0.0625f      // 1/16 max HP per turn
                BOILING -> 0.125f  // 1/8 max HP per turn
                else -> 0f
            }
        }
    }

    /**
     * Gets the current temperature state based on temperature value.
     */
    fun getTemperatureState(temperature: Int): TemperatureState {
        return when {
            temperature <= 15 -> TemperatureState.FROZEN
            temperature <= 35 -> TemperatureState.COLD
            temperature <= 65 -> TemperatureState.ROOM_TEMP
            temperature <= 85 -> TemperatureState.WARM
            temperature <= 99 -> TemperatureState.HOT
            else -> TemperatureState.BOILING
        }
    }

    /**
     * Calculates temperature change from a move.
     *
     * @param moveType Type of the move used
     * @param movePower Power of the move (higher power = more temperature change)
     * @return Temperature change amount (positive = hotter, negative = colder)
     */
    fun calculateTemperatureChange(moveType: PastamonType, movePower: Int?): Int {
        val power = movePower ?: 0

        return when (moveType) {
            PastamonType.FIRE -> {
                // Scale temperature increase based on move power
                val baseChange = FIRE_MOVE_TEMP_MIN +
                    ((power / 100.0f) * (FIRE_MOVE_TEMP_MAX - FIRE_MOVE_TEMP_MIN)).toInt()
                baseChange.coerceIn(FIRE_MOVE_TEMP_MIN, FIRE_MOVE_TEMP_MAX)
            }
            PastamonType.ICE -> {
                // Scale temperature decrease based on move power
                val baseChange = ICE_MOVE_TEMP_MAX +
                    ((power / 100.0f) * (ICE_MOVE_TEMP_MIN - ICE_MOVE_TEMP_MAX)).toInt()
                baseChange.coerceIn(ICE_MOVE_TEMP_MIN, ICE_MOVE_TEMP_MAX)
            }
            PastamonType.WATER -> {
                // Water slightly cools the arena
                -2
            }
            else -> 0
        }
    }

    /**
     * Applies a temperature change and returns the new clamped temperature.
     */
    fun applyTemperatureChange(currentTemp: Int, change: Int): Int {
        return (currentTemp + change).coerceIn(MIN_TEMPERATURE, MAX_TEMPERATURE)
    }

    /**
     * Data class to track battlefield temperature state.
     */
    data class BattlefieldTemperature(
        val temperature: Int = DEFAULT_TEMPERATURE,
        val iceTypeFaintCounters: MutableMap<String, Int> = mutableMapOf()
    ) {
        val state: TemperatureState
            get() = getTemperatureState(temperature)

        /**
         * Creates a new BattlefieldTemperature with modified temperature.
         */
        fun withTemperature(newTemp: Int): BattlefieldTemperature {
            return copy(temperature = newTemp.coerceIn(MIN_TEMPERATURE, MAX_TEMPERATURE))
        }

        /**
         * Creates a new BattlefieldTemperature with temperature change applied.
         */
        fun withTemperatureChange(change: Int): BattlefieldTemperature {
            return withTemperature(temperature + change)
        }
    }

    /**
     * Processes end-of-turn temperature effects for a Pastamon.
     *
     * @param pastamonTypes Types of the Pastamon
     * @param pastamonId Unique identifier for tracking faint counters
     * @param maxHp Maximum HP of the Pastamon
     * @param battlefieldTemp Current battlefield temperature state
     * @return TemperatureEffectResult containing damage and updated state
     */
    fun processEndOfTurnEffects(
        pastamonTypes: List<PastamonType>,
        pastamonId: String,
        maxHp: Int,
        battlefieldTemp: BattlefieldTemperature
    ): TemperatureEffectResult {
        val state = battlefieldTemp.state
        val isIceType = PastamonType.ICE in pastamonTypes

        var damage = 0
        var shouldFaint = false
        var message: String? = null
        val updatedCounters = battlefieldTemp.iceTypeFaintCounters.toMutableMap()

        if (isIceType) {
            // Apply passive heat damage
            val damagePercent = state.getIceTypeDamage()
            if (damagePercent > 0) {
                damage = (maxHp * damagePercent).toInt().coerceAtLeast(1)
                message = "The extreme heat damages the Ice-type Pastamon!"
            }

            // Track boiling faint counter
            if (state.fatalToIceTypes) {
                val currentCounter = updatedCounters[pastamonId] ?: 0
                val newCounter = currentCounter + 1
                updatedCounters[pastamonId] = newCounter

                if (newCounter >= BOILING_FAINT_TURNS) {
                    shouldFaint = true
                    message = "The Ice-type Pastamon melts away in the boiling heat!"
                } else {
                    val turnsLeft = BOILING_FAINT_TURNS - newCounter
                    message = "The Ice-type is melting! $turnsLeft turn(s) until it faints!"
                }
            }
        } else {
            // Non-Ice types don't track faint counters
            updatedCounters.remove(pastamonId)
        }

        return TemperatureEffectResult(
            damage = damage,
            shouldFaint = shouldFaint,
            message = message,
            updatedTemperature = battlefieldTemp.copy(iceTypeFaintCounters = updatedCounters)
        )
    }

    /**
     * Result of processing temperature effects.
     */
    data class TemperatureEffectResult(
        val damage: Int,
        val shouldFaint: Boolean,
        val message: String?,
        val updatedTemperature: BattlefieldTemperature
    )

    /**
     * Resets the faint counter for a Pastamon (e.g., when temperature drops or Pastamon switches).
     */
    fun resetFaintCounter(pastamonId: String, battlefieldTemp: BattlefieldTemperature): BattlefieldTemperature {
        val updatedCounters = battlefieldTemp.iceTypeFaintCounters.toMutableMap()
        updatedCounters.remove(pastamonId)
        return battlefieldTemp.copy(iceTypeFaintCounters = updatedCounters)
    }

    /**
     * Gets the appropriate message for the current temperature state.
     */
    fun getTemperatureMessage(temperature: Int): String {
        return getTemperatureState(temperature).description
    }

    /**
     * Checks if the temperature has changed enough to warrant a notification.
     */
    fun hasSignificantTemperatureChange(oldTemp: Int, newTemp: Int): Boolean {
        val oldState = getTemperatureState(oldTemp)
        val newState = getTemperatureState(newTemp)
        return oldState != newState
    }
}
