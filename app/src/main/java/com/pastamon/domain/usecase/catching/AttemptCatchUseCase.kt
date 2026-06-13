package com.pastamon.domain.usecase.catching

import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonSpecies
import javax.inject.Inject
import kotlin.random.Random

/**
 * Result of a catch attempt.
 *
 * @property success Whether the catch was successful
 * @property shakeCount Number of shakes before result (0-4)
 * @property catchRateResult The calculated catch rate details
 * @property message Message describing the result
 */
data class CatchAttemptResult(
    val success: Boolean,
    val shakeCount: Int,
    val catchRateResult: CatchRateResult,
    val message: String
)

/**
 * Use case for attempting to catch a wild Pastamon.
 * Calculates catch rate and simulates the shake mechanic.
 */
class AttemptCatchUseCase @Inject constructor(
    private val calculateCatchRateUseCase: CalculateCatchRateUseCase
) {
    /**
     * Attempts to catch a wild Pastamon.
     *
     * @param target The wild Pastamon to catch
     * @param targetSpecies Species data for the target
     * @param bowlType The type of bowl being used
     * @param currentHp Current HP of the target (defaults to target's current HP)
     * @param playerLevel Player's highest Pastamon level
     * @param turnCount Number of turns in battle
     * @param isNight Whether it's currently night time
     * @param alreadyCaught Whether this species has been caught before
     * @return CatchAttemptResult with success/failure and details
     */
    operator fun invoke(
        target: PastamonInstance,
        targetSpecies: PastamonSpecies,
        bowlType: BowlType,
        currentHp: Int = target.currentHp,
        playerLevel: Int = 50,
        turnCount: Int = 1,
        isNight: Boolean = false,
        alreadyCaught: Boolean = false,
        random: Random = Random.Default
    ): CatchAttemptResult {
        // Calculate catch rate
        val catchRateResult = calculateCatchRateUseCase(
            target = target,
            targetSpecies = targetSpecies,
            bowlType = bowlType,
            currentHp = currentHp,
            playerLevel = playerLevel,
            turnCount = turnCount,
            isNight = isNight,
            alreadyCaught = alreadyCaught
        )

        // Master Bowl always catches
        if (bowlType == BowlType.MASTER_BOWL) {
            return CatchAttemptResult(
                success = true,
                shakeCount = SHAKE_COUNT_SUCCESS,
                catchRateResult = catchRateResult,
                message = "Gotcha! ${targetSpecies.name} was caught!"
            )
        }

        // Simulate shake checks
        val shakeCount = simulateShakes(catchRateResult.shakeProbability, random)

        val success = shakeCount == SHAKE_COUNT_SUCCESS
        val message = generateMessage(success, shakeCount, targetSpecies.name)

        return CatchAttemptResult(
            success = success,
            shakeCount = shakeCount,
            catchRateResult = catchRateResult,
            message = message
        )
    }

    /**
     * Simulates the shake mechanic.
     * Each shake has a chance to succeed based on shake probability.
     * Returns the number of successful shakes (0-4).
     */
    private fun simulateShakes(shakeProbability: Float, random: Random = Random.Default): Int {
        var successfulShakes = 0

        for (i in 0 until TOTAL_SHAKES) {
            if (random.nextFloat() < shakeProbability) {
                successfulShakes++
            } else {
                // Failed a shake, break out
                break
            }
        }

        return successfulShakes
    }

    /**
     * Generates the appropriate message for the catch result.
     */
    private fun generateMessage(success: Boolean, shakeCount: Int, pastamonName: String): String {
        return if (success) {
            "Gotcha! $pastamonName was caught!"
        } else {
            when (shakeCount) {
                0 -> "Oh no! The $pastamonName broke free immediately!"
                1 -> "Aww! It appeared to be caught... $pastamonName broke free!"
                2 -> "Aargh! Almost had it! $pastamonName broke free!"
                3 -> "Gah! So close! $pastamonName broke free at the last second!"
                else -> "$pastamonName broke free!"
            }
        }
    }

    /**
     * Calculates a "critical catch" - a rare event where catch succeeds with only one shake.
     * Critical catch chance = (catch rate / 6) / 256
     */
    fun checkCriticalCatch(catchRateResult: CatchRateResult): Boolean {
        val criticalCatchChance = (catchRateResult.modifiedCatchRate / 6f) / 256f
        return Random.nextFloat() < criticalCatchChance
    }

    /**
     * Attempts a critical catch (one shake, then immediate success or failure).
     */
    fun attemptCriticalCatch(
        target: PastamonInstance,
        targetSpecies: PastamonSpecies,
        bowlType: BowlType,
        currentHp: Int = target.currentHp,
        playerLevel: Int = 50,
        turnCount: Int = 1,
        isNight: Boolean = false,
        alreadyCaught: Boolean = false
    ): CatchAttemptResult {
        val catchRateResult = calculateCatchRateUseCase(
            target = target,
            targetSpecies = targetSpecies,
            bowlType = bowlType,
            currentHp = currentHp,
            playerLevel = playerLevel,
            turnCount = turnCount,
            isNight = isNight,
            alreadyCaught = alreadyCaught
        )

        // Check if critical catch triggers
        if (!checkCriticalCatch(catchRateResult)) {
            // No critical catch, do normal attempt
            return invoke(
                target = target,
                targetSpecies = targetSpecies,
                bowlType = bowlType,
                currentHp = currentHp,
                playerLevel = playerLevel,
                turnCount = turnCount,
                isNight = isNight,
                alreadyCaught = alreadyCaught
            )
        }

        // Critical catch! One shake determines success
        val success = Random.nextFloat() < catchRateResult.shakeProbability

        return CatchAttemptResult(
            success = success,
            shakeCount = if (success) 1 else 0,
            catchRateResult = catchRateResult,
            message = if (success) {
                "A critical catch! ${targetSpecies.name} was caught!"
            } else {
                "A critical catch failed! ${targetSpecies.name} broke free!"
            }
        )
    }

    companion object {
        private const val TOTAL_SHAKES = 4
        private const val SHAKE_COUNT_SUCCESS = 4
    }
}
