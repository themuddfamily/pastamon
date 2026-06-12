package com.pastamon.domain.model.battle

/**
 * Sealed class representing various effects a move can have.
 * A move can have multiple effects combined.
 */
sealed class MoveEffect {

    /**
     * Direct damage effect with a base power value.
     * @param power Base power of the damage calculation
     */
    data class Damage(val power: Int) : MoveEffect()

    /**
     * Modifies a stat by a number of stages.
     * @param stat The stat to modify
     * @param stages Number of stages to change (-6 to +6 range enforced in battle)
     * @param target Who the stat change applies to
     */
    data class StatChange(
        val stat: Stat,
        val stages: Int,
        val target: Target
    ) : MoveEffect()

    /**
     * Chance to inflict a status effect.
     * @param status The status effect to potentially apply
     * @param chance Probability of inflicting (0.0 to 1.0)
     */
    data class StatusInflict(
        val status: StatusEffect,
        val chance: Float
    ) : MoveEffect()

    /**
     * Heals the user by a percentage of max HP.
     * @param percentage Amount to heal (0.0 to 1.0)
     */
    data class Healing(val percentage: Float) : MoveEffect()

    /**
     * Applies a sauce coating to the target.
     * @param sauce The type of sauce to apply
     */
    data class SauceApply(val sauce: SauceType) : MoveEffect()

    /**
     * User takes recoil damage as a percentage of damage dealt.
     * @param percentage Recoil damage ratio (0.0 to 1.0)
     */
    data class Recoil(val percentage: Float) : MoveEffect()

    /**
     * Modifies the move's priority.
     * @param value Priority modifier (positive = goes first, negative = goes last)
     */
    data class Priority(val value: Int) : MoveEffect()

    /**
     * Move hits multiple times in one turn.
     * @param min Minimum number of hits
     * @param max Maximum number of hits
     */
    data class MultiHit(val min: Int, val max: Int) : MoveEffect()

    /**
     * Traps the opponent, preventing switching.
     * @param turns Number of turns trapped (2-5 typical)
     */
    data class Trapping(val turns: Int) : MoveEffect()

    /**
     * Changes the battlefield weather.
     * @param weather The weather to set
     * @param duration How many turns the weather lasts
     */
    data class WeatherChange(
        val weather: Weather,
        val duration: Int = 5
    ) : MoveEffect()

    /**
     * Changes the battlefield temperature.
     * @param amount Temperature change amount (positive = hotter, negative = colder)
     */
    data class TemperatureChange(val amount: Int) : MoveEffect()

    /**
     * Drains HP from the target and heals the user.
     * @param percentage Amount of damage dealt that heals user (0.0 to 1.0)
     */
    data class Drain(val percentage: Float) : MoveEffect()

    /**
     * Move charges on first turn, attacks on second.
     */
    data object Charging : MoveEffect()

    /**
     * Move makes user semi-invulnerable during execution.
     */
    data object SemiInvulnerable : MoveEffect()

    /**
     * Protects user from most moves this turn.
     */
    data object Protection : MoveEffect()

    /**
     * Flinches the target, preventing their move this turn.
     * @param chance Probability of flinching (0.0 to 1.0)
     */
    data class Flinch(val chance: Float) : MoveEffect()

    /**
     * Critical hit ratio modifier.
     * @param stages Number of crit stages to add
     */
    data class CriticalHitBoost(val stages: Int) : MoveEffect()

    /**
     * Forces the target to switch out.
     */
    data object ForceSwitch : MoveEffect()

    /**
     * Copies the target's ability or move.
     */
    data object Copy : MoveEffect()
}
