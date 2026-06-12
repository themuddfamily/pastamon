package com.pastamon.domain.model.pastamon

/**
 * Represents the freshness level of a Pastamon, affecting its stats and abilities.
 * Freshness is a core mechanic representing how "fresh" or "cooked" a Pastamon is,
 * directly impacting battle performance.
 *
 * @property minPercentage The minimum freshness percentage for this level (inclusive)
 * @property maxPercentage The maximum freshness percentage for this level (inclusive)
 * @property statMultiplier The multiplier applied to all stats at this freshness level
 * @property attackSpecMultiplier The multiplier applied to ATK and SPEC_ATK (stacks with statMultiplier)
 * @property abilityEffectiveness The effectiveness multiplier for abilities (1.0 = full power)
 * @property canEvolve Whether the Pastamon can evolve at this freshness level
 * @property description Human-readable description of this freshness state
 */
enum class FreshnessLevel(
    val minPercentage: Int,
    val maxPercentage: Int,
    val statMultiplier: Float,
    val attackSpecMultiplier: Float,
    val abilityEffectiveness: Float,
    val canEvolve: Boolean,
    val description: String
) {
    /**
     * AL_DENTE (90-100%): Peak freshness
     * +15% all stats, abilities at full power
     */
    AL_DENTE(
        minPercentage = 90,
        maxPercentage = 100,
        statMultiplier = 1.15f,
        attackSpecMultiplier = 1.0f,
        abilityEffectiveness = 1.0f,
        canEvolve = true,
        description = "Perfectly cooked! All stats boosted by 15%."
    ),

    /**
     * FRESH (70-89%): Normal state
     * Normal stats, abilities normal
     */
    FRESH(
        minPercentage = 70,
        maxPercentage = 89,
        statMultiplier = 1.0f,
        attackSpecMultiplier = 1.0f,
        abilityEffectiveness = 1.0f,
        canEvolve = true,
        description = "Fresh and ready for battle!"
    ),

    /**
     * SLIGHTLY_STALE (50-69%): Beginning to decline
     * -10% ATK/SPEC, some abilities weakened
     */
    SLIGHTLY_STALE(
        minPercentage = 50,
        maxPercentage = 69,
        statMultiplier = 1.0f,
        attackSpecMultiplier = 0.9f,
        abilityEffectiveness = 0.75f,
        canEvolve = true,
        description = "Getting a bit stale. Attack power reduced by 10%."
    ),

    /**
     * STALE (25-49%): Significantly degraded
     * -25% all stats, abilities at 50% effectiveness
     */
    STALE(
        minPercentage = 25,
        maxPercentage = 49,
        statMultiplier = 0.75f,
        attackSpecMultiplier = 1.0f,
        abilityEffectiveness = 0.5f,
        canEvolve = true,
        description = "Stale and sluggish. All stats reduced by 25%."
    ),

    /**
     * EXPIRED (0-24%): Critical freshness
     * -50% all stats, abilities disabled, can't evolve
     */
    EXPIRED(
        minPercentage = 0,
        maxPercentage = 24,
        statMultiplier = 0.5f,
        attackSpecMultiplier = 1.0f,
        abilityEffectiveness = 0.0f,
        canEvolve = false,
        description = "Expired! Severely weakened and cannot evolve."
    );

    /**
     * Gets the effective multiplier for HP stat
     */
    fun getHpMultiplier(): Float = statMultiplier

    /**
     * Gets the effective multiplier for Attack stat
     */
    fun getAttackMultiplier(): Float = statMultiplier * attackSpecMultiplier

    /**
     * Gets the effective multiplier for Defense stat
     */
    fun getDefenseMultiplier(): Float = statMultiplier

    /**
     * Gets the effective multiplier for Speed stat
     */
    fun getSpeedMultiplier(): Float = statMultiplier

    /**
     * Gets the effective multiplier for Special Attack stat
     */
    fun getSpecialAttackMultiplier(): Float = statMultiplier * attackSpecMultiplier

    /**
     * Gets the effective multiplier for Special Defense stat
     */
    fun getSpecialDefenseMultiplier(): Float = statMultiplier

    /**
     * Gets stat multiplier for a specific stat type
     */
    fun getMultiplierForStat(statType: StatType): Float {
        return when (statType) {
            StatType.ATTACK -> getAttackMultiplier()
            StatType.DEFENSE -> getDefenseMultiplier()
            StatType.SPEED -> getSpeedMultiplier()
            StatType.SPECIAL_ATTACK -> getSpecialAttackMultiplier()
            StatType.SPECIAL_DEFENSE -> getSpecialDefenseMultiplier()
        }
    }

    companion object {
        /**
         * Gets the FreshnessLevel corresponding to a freshness percentage.
         *
         * @param percentage The freshness percentage (0-100)
         * @return The corresponding FreshnessLevel
         * @throws IllegalArgumentException if percentage is out of range
         */
        fun fromPercentage(percentage: Float): FreshnessLevel {
            val clampedPercentage = percentage.coerceIn(0f, 100f).toInt()
            return entries.find { level ->
                clampedPercentage in level.minPercentage..level.maxPercentage
            } ?: EXPIRED // Fallback to EXPIRED if somehow no match found
        }

        /**
         * Gets the FreshnessLevel from an integer percentage.
         *
         * @param percentage The freshness percentage (0-100)
         * @return The corresponding FreshnessLevel
         */
        fun fromPercentage(percentage: Int): FreshnessLevel {
            return fromPercentage(percentage.toFloat())
        }

        /**
         * Checks if a given freshness percentage allows evolution.
         *
         * @param percentage The freshness percentage to check
         * @return True if the Pastamon can evolve at this freshness level
         */
        fun canEvolveAt(percentage: Float): Boolean {
            return fromPercentage(percentage).canEvolve
        }
    }
}

/**
 * Data class representing all stat multipliers for a given freshness state.
 * Used for batch application of freshness effects in battle calculations.
 */
data class FreshnessStatModifiers(
    val hp: Float,
    val attack: Float,
    val defense: Float,
    val speed: Float,
    val specialAttack: Float,
    val specialDefense: Float,
    val abilityEffectiveness: Float
) {
    companion object {
        /**
         * Creates FreshnessStatModifiers from a FreshnessLevel.
         */
        fun fromLevel(level: FreshnessLevel): FreshnessStatModifiers {
            return FreshnessStatModifiers(
                hp = level.getHpMultiplier(),
                attack = level.getAttackMultiplier(),
                defense = level.getDefenseMultiplier(),
                speed = level.getSpeedMultiplier(),
                specialAttack = level.getSpecialAttackMultiplier(),
                specialDefense = level.getSpecialDefenseMultiplier(),
                abilityEffectiveness = level.abilityEffectiveness
            )
        }

        /**
         * Creates FreshnessStatModifiers from a freshness percentage.
         */
        fun fromPercentage(percentage: Float): FreshnessStatModifiers {
            return fromLevel(FreshnessLevel.fromPercentage(percentage))
        }

        /**
         * Returns neutral modifiers (all 1.0) - no freshness effects.
         */
        fun neutral(): FreshnessStatModifiers {
            return FreshnessStatModifiers(
                hp = 1.0f,
                attack = 1.0f,
                defense = 1.0f,
                speed = 1.0f,
                specialAttack = 1.0f,
                specialDefense = 1.0f,
                abilityEffectiveness = 1.0f
            )
        }
    }
}
