package com.pastamon.domain.model.battle

/**
 * Represents a sauce coating on a Pastamon during battle.
 * Sauce coatings provide various stat modifiers and can stack with other effects.
 *
 * @param type The type of sauce applied
 * @param turnsRemaining How many turns the sauce lasts (decrements each turn)
 */
data class SauceCoat(
    val type: SauceType,
    val turnsRemaining: Int
) {
    /**
     * Returns the offensive multiplier based on sauce type
     */
    fun getOffensiveMultiplier(): Float = type.getOffensiveMultiplier()

    /**
     * Returns the defensive multiplier based on sauce type (lower is better)
     */
    fun getDefensiveMultiplier(): Float = type.getDefensiveMultiplier()

    /**
     * Returns the speed multiplier based on sauce type
     */
    fun getSpeedMultiplier(): Float = type.getSpeedMultiplier()

    /**
     * Returns the accuracy multiplier based on sauce type
     */
    fun getAccuracyMultiplier(): Float = type.getAccuracyMultiplier()

    /**
     * Whether this sauce has expired
     */
    val isExpired: Boolean
        get() = turnsRemaining <= 0

    /**
     * Creates a new SauceCoat with one less turn remaining
     */
    fun tick(): SauceCoat = copy(turnsRemaining = turnsRemaining - 1)

    /**
     * Whether this sauce provides healing each turn
     */
    val providesHealing: Boolean
        get() = type.providesHealing

    /**
     * Amount of HP to heal per turn as a percentage of max HP
     */
    val healingPerTurn: Float
        get() = type.healingPerTurn

    companion object {
        /**
         * Default duration for sauce coatings
         */
        const val DEFAULT_DURATION = 5

        /**
         * Creates a new sauce coat with default duration
         */
        fun apply(type: SauceType): SauceCoat = SauceCoat(type, DEFAULT_DURATION)

        /**
         * Creates a Marinara coat (Fire boost)
         */
        fun marinara(turns: Int = DEFAULT_DURATION) = SauceCoat(SauceType.MARINARA, turns)

        /**
         * Creates an Alfredo coat (Defense boost)
         */
        fun alfredo(turns: Int = DEFAULT_DURATION) = SauceCoat(SauceType.ALFREDO, turns)

        /**
         * Creates a Pesto coat (Speed boost)
         */
        fun pesto(turns: Int = DEFAULT_DURATION) = SauceCoat(SauceType.PESTO, turns)

        /**
         * Creates a Vodka coat (Special Attack boost)
         */
        fun vodka(turns: Int = DEFAULT_DURATION) = SauceCoat(SauceType.VODKA, turns)

        /**
         * Creates a Bolognese coat (Attack boost)
         */
        fun bolognese(turns: Int = DEFAULT_DURATION) = SauceCoat(SauceType.BOLOGNESE, turns)

        /**
         * Creates a Primavera coat (Healing over time)
         */
        fun primavera(turns: Int = DEFAULT_DURATION) = SauceCoat(SauceType.PRIMAVERA, turns)

        /**
         * Creates a Nero coat (Dark boost)
         */
        fun nero(turns: Int = DEFAULT_DURATION) = SauceCoat(SauceType.NERO, turns)

        /**
         * Creates a Limone coat (Accuracy boost)
         */
        fun limone(turns: Int = DEFAULT_DURATION) = SauceCoat(SauceType.LIMONE, turns)
    }
}
