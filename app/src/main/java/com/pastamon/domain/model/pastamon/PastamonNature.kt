package com.pastamon.domain.model.pastamon

/**
 * Natures affect a Pastamon's stats by increasing one stat by 10% and decreasing another by 10%.
 * Some natures are neutral and don't affect stats.
 *
 * Format: NATURE_NAME(increasedStat, decreasedStat)
 * null values indicate neutral natures
 */
enum class PastamonNature(
    val increasedStat: StatType?,
    val decreasedStat: StatType?
) {
    // Natures that increase Attack
    ADAMANT(StatType.ATTACK, StatType.SPECIAL_ATTACK),
    BRAVE(StatType.ATTACK, StatType.SPEED),
    LONELY(StatType.ATTACK, StatType.DEFENSE),
    NAUGHTY(StatType.ATTACK, StatType.SPECIAL_DEFENSE),

    // Natures that increase Defense
    BOLD(StatType.DEFENSE, StatType.ATTACK),
    IMPISH(StatType.DEFENSE, StatType.SPECIAL_ATTACK),
    LAX(StatType.DEFENSE, StatType.SPECIAL_DEFENSE),
    RELAXED(StatType.DEFENSE, StatType.SPEED),

    // Natures that increase Speed
    HASTY(StatType.SPEED, StatType.DEFENSE),
    JOLLY(StatType.SPEED, StatType.SPECIAL_ATTACK),
    NAIVE(StatType.SPEED, StatType.SPECIAL_DEFENSE),
    TIMID(StatType.SPEED, StatType.ATTACK),

    // Natures that increase Special Attack
    MILD(StatType.SPECIAL_ATTACK, StatType.DEFENSE),
    MODEST(StatType.SPECIAL_ATTACK, StatType.ATTACK),
    QUIET(StatType.SPECIAL_ATTACK, StatType.SPEED),
    RASH(StatType.SPECIAL_ATTACK, StatType.SPECIAL_DEFENSE),

    // Natures that increase Special Defense
    CALM(StatType.SPECIAL_DEFENSE, StatType.ATTACK),
    CAREFUL(StatType.SPECIAL_DEFENSE, StatType.SPECIAL_ATTACK),
    GENTLE(StatType.SPECIAL_DEFENSE, StatType.DEFENSE),
    SASSY(StatType.SPECIAL_DEFENSE, StatType.SPEED),

    // Neutral natures (no stat changes)
    BASHFUL(null, null),
    DOCILE(null, null),
    HARDY(null, null),
    QUIRKY(null, null),
    SERIOUS(null, null);

    /**
     * Human-readable display name for the nature
     */
    val displayName: String
        get() = name.lowercase().replaceFirstChar { it.uppercase() }

    /**
     * Whether this nature affects stats
     */
    val isNeutral: Boolean
        get() = increasedStat == null && decreasedStat == null

    /**
     * Gets the stat multiplier for a given stat type
     * @return 1.1 if increased, 0.9 if decreased, 1.0 otherwise
     */
    fun getStatMultiplier(statType: StatType): Float {
        return when (statType) {
            increasedStat -> 1.1f
            decreasedStat -> 0.9f
            else -> 1.0f
        }
    }

    companion object {
        /**
         * Returns a random nature
         */
        fun random(): PastamonNature = entries.random()

        /**
         * Returns all neutral natures
         */
        val neutralNatures: List<PastamonNature>
            get() = entries.filter { it.isNeutral }

        /**
         * Returns all natures that increase a specific stat
         */
        fun naturesIncreasing(stat: StatType): List<PastamonNature> =
            entries.filter { it.increasedStat == stat }

        /**
         * Returns all natures that decrease a specific stat
         */
        fun naturesDecreasing(stat: StatType): List<PastamonNature> =
            entries.filter { it.decreasedStat == stat }
    }
}

/**
 * Enum representing the stats that can be affected by nature.
 * Note: HP is not affected by nature in the Pokemon formula.
 */
enum class StatType {
    ATTACK,
    DEFENSE,
    SPEED,
    SPECIAL_ATTACK,
    SPECIAL_DEFENSE
}
