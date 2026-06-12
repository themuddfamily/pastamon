package com.pastamon.domain.usecase.freshness

import kotlin.math.max
import kotlin.math.min

/**
 * Input data for freshness decay calculation.
 *
 * @property lastFreshness The freshness value at the last update (0-100)
 * @property lastUpdateTime Timestamp of the last freshness update (milliseconds)
 * @property currentTime Current timestamp (milliseconds)
 * @property battleDamageTaken Total damage taken in battles since last update (as percentage of max HP, 0-100+)
 * @property didFaint Whether the Pastamon fainted since last update
 * @property stepsTaken Number of steps taken since last update
 */
data class FreshnessDecayInput(
    val lastFreshness: Float,
    val lastUpdateTime: Long,
    val currentTime: Long,
    val battleDamageTaken: Float = 0f,
    val didFaint: Boolean = false,
    val stepsTaken: Int = 0
)

/**
 * Output data from freshness decay calculation.
 *
 * @property newFreshness The calculated new freshness value (0-100)
 * @property totalDecay The total amount of decay applied
 * @property timeDecay Decay from time passage
 * @property battleDecay Decay from battle damage
 * @property faintDecay Decay from fainting
 * @property walkingDecay Decay from walking/steps
 */
data class FreshnessDecayOutput(
    val newFreshness: Float,
    val totalDecay: Float,
    val timeDecay: Float,
    val battleDecay: Float,
    val faintDecay: Float,
    val walkingDecay: Float
)

/**
 * Use case for calculating freshness decay based on various factors.
 *
 * Freshness decays over time and through various activities:
 * - Real-world time: -1% per hour (passive decay)
 * - Battle damage taken: -2% to -5% depending on damage severity
 * - Fainting: -15% flat penalty
 * - Walking/steps: -1% per 1000 steps (slow drain)
 *
 * The minimum freshness is 0% and maximum is 100%.
 */
class CalculateFreshnessDecayUseCase {

    companion object {
        /** Freshness decay per hour of real-world time */
        const val DECAY_PER_HOUR = 1f

        /** Minimum battle decay percentage */
        const val BATTLE_DECAY_MIN = 2f

        /** Maximum battle decay percentage */
        const val BATTLE_DECAY_MAX = 5f

        /** Flat decay penalty for fainting */
        const val FAINT_DECAY = 15f

        /** Number of steps required for 1% decay */
        const val STEPS_PER_DECAY = 1000

        /** Milliseconds per hour */
        private const val MS_PER_HOUR = 3600000L

        /** Damage threshold for minimum decay */
        private const val LOW_DAMAGE_THRESHOLD = 25f

        /** Damage threshold for maximum decay */
        private const val HIGH_DAMAGE_THRESHOLD = 75f
    }

    /**
     * Calculates the new freshness value based on all decay factors.
     *
     * @param input The input data containing all factors affecting decay
     * @return The output containing the new freshness value and breakdown of decay
     */
    operator fun invoke(input: FreshnessDecayInput): FreshnessDecayOutput {
        // Calculate time-based decay
        val elapsedHours = calculateElapsedHours(input.lastUpdateTime, input.currentTime)
        val timeDecay = calculateTimeDecay(elapsedHours)

        // Calculate battle damage decay
        val battleDecay = calculateBattleDecay(input.battleDamageTaken)

        // Calculate faint decay
        val faintDecay = if (input.didFaint) FAINT_DECAY else 0f

        // Calculate walking decay
        val walkingDecay = calculateWalkingDecay(input.stepsTaken)

        // Sum all decay factors
        val totalDecay = timeDecay + battleDecay + faintDecay + walkingDecay

        // Calculate new freshness, clamped between 0 and 100
        val newFreshness = (input.lastFreshness - totalDecay).coerceIn(0f, 100f)

        return FreshnessDecayOutput(
            newFreshness = newFreshness,
            totalDecay = totalDecay,
            timeDecay = timeDecay,
            battleDecay = battleDecay,
            faintDecay = faintDecay,
            walkingDecay = walkingDecay
        )
    }

    /**
     * Calculates elapsed hours between two timestamps.
     */
    private fun calculateElapsedHours(lastUpdateTime: Long, currentTime: Long): Float {
        val elapsedMs = max(0L, currentTime - lastUpdateTime)
        return elapsedMs.toFloat() / MS_PER_HOUR
    }

    /**
     * Calculates decay from time passage.
     * -1% per hour of real-world time.
     */
    private fun calculateTimeDecay(elapsedHours: Float): Float {
        return elapsedHours * DECAY_PER_HOUR
    }

    /**
     * Calculates decay from battle damage.
     * Scales from BATTLE_DECAY_MIN (2%) for low damage to BATTLE_DECAY_MAX (5%) for high damage.
     *
     * @param damagePercentage Damage taken as percentage of max HP (can exceed 100 for overkill)
     */
    private fun calculateBattleDecay(damagePercentage: Float): Float {
        if (damagePercentage <= 0f) return 0f

        // Scale decay based on damage severity
        val scaleFactor = when {
            damagePercentage <= LOW_DAMAGE_THRESHOLD -> 0f
            damagePercentage >= HIGH_DAMAGE_THRESHOLD -> 1f
            else -> (damagePercentage - LOW_DAMAGE_THRESHOLD) / (HIGH_DAMAGE_THRESHOLD - LOW_DAMAGE_THRESHOLD)
        }

        // Interpolate between min and max decay
        val decay = BATTLE_DECAY_MIN + (BATTLE_DECAY_MAX - BATTLE_DECAY_MIN) * scaleFactor

        // Apply decay proportional to damage (more damage = more instances of decay)
        val damageMultiplier = min(damagePercentage / 100f, 2f) // Cap at 2x for extreme damage
        return decay * max(damageMultiplier, 1f)
    }

    /**
     * Calculates decay from walking/steps.
     * -1% per 1000 steps.
     */
    private fun calculateWalkingDecay(stepsTaken: Int): Float {
        if (stepsTaken <= 0) return 0f
        return stepsTaken.toFloat() / STEPS_PER_DECAY
    }

    /**
     * Convenience method to calculate decay from only time passage.
     * Useful for quick freshness checks without full input data.
     *
     * @param lastFreshness The freshness at last update
     * @param lastUpdateTime Timestamp of last update
     * @param currentTime Current timestamp
     * @return New freshness value after time decay only
     */
    fun calculateTimeDecayOnly(
        lastFreshness: Float,
        lastUpdateTime: Long,
        currentTime: Long
    ): Float {
        val elapsedHours = calculateElapsedHours(lastUpdateTime, currentTime)
        val timeDecay = calculateTimeDecay(elapsedHours)
        return (lastFreshness - timeDecay).coerceIn(0f, 100f)
    }

    /**
     * Estimates freshness after a given number of hours.
     * Useful for UI displays showing projected freshness.
     *
     * @param currentFreshness Current freshness value
     * @param hours Number of hours to project
     * @return Projected freshness value
     */
    fun projectFreshnessAfterHours(currentFreshness: Float, hours: Float): Float {
        val decay = hours * DECAY_PER_HOUR
        return (currentFreshness - decay).coerceIn(0f, 100f)
    }
}
