package com.pastamon.domain.usecase.catching

import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.StatusCondition
import javax.inject.Inject
import kotlin.math.pow

/**
 * Type of bowl used for catching Pastamon.
 * Different bowls have different catch rate modifiers.
 */
enum class BowlType(
    val displayName: String,
    val catchRateMultiplier: Float,
    val description: String
) {
    /** Basic bowl, no bonus */
    CERAMIC_BOWL("Ceramic Bowl", 1.0f, "A basic ceramic bowl. Standard catch rate."),

    /** Better than basic */
    PORCELAIN_BOWL("Porcelain Bowl", 1.5f, "A fine porcelain bowl. +50% catch rate."),

    /** High quality bowl */
    CRYSTAL_BOWL("Crystal Bowl", 2.0f, "A beautiful crystal bowl. 2x catch rate."),

    /** Best standard bowl */
    GOLDEN_BOWL("Golden Bowl", 2.5f, "A luxurious golden bowl. 2.5x catch rate."),

    /** Guaranteed catch */
    MASTER_BOWL("Master Bowl", 255f, "The ultimate bowl. Guaranteed catch."),

    /** Better for low HP targets */
    SOUP_BOWL("Soup Bowl", 1.0f, "Works better when target HP is low. Up to 4x at low HP."),

    /** Better at night/dark areas */
    DARK_BOWL("Dark Bowl", 1.0f, "Works better at night or in dark areas. Up to 3.5x."),

    /** Better for fast Pastamon */
    QUICK_BOWL("Quick Bowl", 1.0f, "Works better on fast Pastamon. Up to 4x."),

    /** Better for heavy Pastamon */
    HEAVY_BOWL("Heavy Bowl", 1.0f, "Works better on heavy Pastamon. Scales with weight."),

    /** Better for already-caught species */
    REPEAT_BOWL("Repeat Bowl", 1.0f, "Works better on Pastamon you've caught before. 3.5x if caught."),

    /** Good for similar levels */
    LEVEL_BOWL("Level Bowl", 1.0f, "Works better if target level is lower than yours. Up to 4x."),

    /** Works well early in battle */
    TIMER_BOWL("Timer Bowl", 1.0f, "Effectiveness increases each turn. Up to 4x after 10 turns.");

    companion object {
        /**
         * Maps an inventory item id (see ItemDataSource) to its [BowlType].
         * Unknown ids fall back to [CERAMIC_BOWL] so a catch attempt still works.
         */
        fun fromItemId(itemId: String): BowlType = when (itemId) {
            "pasta_bowl" -> CERAMIC_BOWL
            "great_bowl" -> PORCELAIN_BOWL
            "ultra_bowl" -> CRYSTAL_BOWL
            "master_bowl" -> MASTER_BOWL
            "quick_bowl" -> QUICK_BOWL
            "timer_bowl" -> TIMER_BOWL
            "dusk_bowl" -> DARK_BOWL
            else -> CERAMIC_BOWL
        }
    }
}

/**
 * Result of catch rate calculation.
 *
 * @property catchProbability The probability of catching (0.0 to 1.0)
 * @property modifiedCatchRate The modified catch rate value used in calculation
 * @property shakeProbability The probability of each shake succeeding
 * @property bonusesApplied List of bonuses that were applied
 */
data class CatchRateResult(
    val catchProbability: Float,
    val modifiedCatchRate: Float,
    val shakeProbability: Float,
    val bonusesApplied: List<String>
)

/**
 * Use case for calculating catch rate.
 * Uses a formula inspired by Pokemon's catch rate mechanics with Pastamon-specific modifiers.
 *
 * Base Formula:
 * CatchRate = ((3 * MaxHP - 2 * CurrentHP) * BaseCatchRate * BowlMultiplier * StatusMultiplier * FreshnessMultiplier) / (3 * MaxHP)
 *
 * Shake Probability = CatchRate / 255
 * Catch Probability = ShakeProbability^4 (need 4 successful shakes)
 */
class CalculateCatchRateUseCase @Inject constructor() {

    /**
     * Calculates the catch probability for a wild Pastamon.
     *
     * @param target The wild Pastamon to catch
     * @param targetSpecies Species data for the target
     * @param bowlType The type of bowl being used
     * @param currentHp Current HP of the target
     * @param playerLevel Player's highest Pastamon level (for level-based bowls)
     * @param turnCount Number of turns in battle (for timer bowl)
     * @param isNight Whether it's currently night time
     * @param alreadyCaught Whether this species has been caught before
     * @return CatchRateResult with probability and details
     */
    operator fun invoke(
        target: PastamonInstance,
        targetSpecies: PastamonSpecies,
        bowlType: BowlType,
        currentHp: Int = target.currentHp,
        playerLevel: Int = 50,
        turnCount: Int = 1,
        isNight: Boolean = false,
        alreadyCaught: Boolean = false
    ): CatchRateResult {
        val bonuses = mutableListOf<String>()

        // Calculate max HP
        val maxHp = target.calculateEffectiveStats(targetSpecies.baseStats).hp

        // Base catch rate from species (0-255)
        val baseCatchRate = targetSpecies.catchRate

        // Calculate HP factor (higher when HP is lower)
        val hpFactor = (3f * maxHp - 2f * currentHp) / (3f * maxHp)

        // Get bowl multiplier
        val bowlMultiplier = getBowlMultiplier(
            bowlType = bowlType,
            currentHp = currentHp,
            maxHp = maxHp,
            targetSpeed = target.calculateEffectiveStats(targetSpecies.baseStats).speed,
            targetWeight = targetSpecies.weight,
            targetLevel = target.level,
            playerLevel = playerLevel,
            turnCount = turnCount,
            isNight = isNight,
            alreadyCaught = alreadyCaught
        )

        if (bowlMultiplier > 1f) {
            bonuses.add("${bowlType.displayName}: ${bowlMultiplier}x")
        }

        // Status condition multiplier
        val statusMultiplier = getStatusMultiplier(target.statusCondition)
        if (statusMultiplier > 1f) {
            bonuses.add("Status effect: ${statusMultiplier}x")
        }

        // Freshness multiplier (fresh Pastamon are harder to catch)
        val freshnessMultiplier = getFreshnessMultiplier(target.freshness)
        if (freshnessMultiplier != 1f) {
            val freshnessBonus = if (freshnessMultiplier > 1f) "easier" else "harder"
            bonuses.add("Freshness: $freshnessBonus to catch")
        }

        // Calculate modified catch rate
        var modifiedCatchRate = baseCatchRate * hpFactor * bowlMultiplier * statusMultiplier * freshnessMultiplier

        // Clamp to valid range
        modifiedCatchRate = modifiedCatchRate.coerceIn(1f, 255f)

        // Calculate shake probability (each shake needs to succeed)
        // Formula: shakeProbability = 65536 / (255 / modifiedCatchRate)^0.1875
        // Simplified: shakeProbability = modifiedCatchRate / 255
        val shakeProbability = (modifiedCatchRate / 255f).coerceIn(0f, 1f)

        // Catch probability is shake probability to the 4th power (4 shakes needed)
        // But we use a slightly different formula for better game feel
        val catchProbability = calculateCatchProbability(modifiedCatchRate)

        return CatchRateResult(
            catchProbability = catchProbability,
            modifiedCatchRate = modifiedCatchRate,
            shakeProbability = shakeProbability,
            bonusesApplied = bonuses
        )
    }

    /**
     * Gets the bowl multiplier based on bowl type and conditions.
     */
    private fun getBowlMultiplier(
        bowlType: BowlType,
        currentHp: Int,
        maxHp: Int,
        targetSpeed: Int,
        targetWeight: Float,
        targetLevel: Int,
        playerLevel: Int,
        turnCount: Int,
        isNight: Boolean,
        alreadyCaught: Boolean
    ): Float {
        return when (bowlType) {
            BowlType.CERAMIC_BOWL -> 1.0f
            BowlType.PORCELAIN_BOWL -> 1.5f
            BowlType.CRYSTAL_BOWL -> 2.0f
            BowlType.GOLDEN_BOWL -> 2.5f
            BowlType.MASTER_BOWL -> 255f

            BowlType.SOUP_BOWL -> {
                // Better at low HP, up to 4x at 1 HP
                val hpPercent = currentHp.toFloat() / maxHp
                when {
                    hpPercent <= 0.02f -> 4.0f
                    hpPercent <= 0.10f -> 3.0f
                    hpPercent <= 0.25f -> 2.0f
                    hpPercent <= 0.50f -> 1.5f
                    else -> 1.0f
                }
            }

            BowlType.DARK_BOWL -> {
                // Better at night
                if (isNight) 3.5f else 1.0f
            }

            BowlType.QUICK_BOWL -> {
                // Better for fast Pastamon
                when {
                    targetSpeed >= 150 -> 4.0f
                    targetSpeed >= 120 -> 3.0f
                    targetSpeed >= 90 -> 2.0f
                    targetSpeed >= 60 -> 1.5f
                    else -> 1.0f
                }
            }

            BowlType.HEAVY_BOWL -> {
                // Better for heavy Pastamon
                when {
                    targetWeight >= 300f -> 4.0f
                    targetWeight >= 200f -> 3.0f
                    targetWeight >= 100f -> 2.5f
                    targetWeight >= 50f -> 2.0f
                    else -> 1.0f
                }
            }

            BowlType.REPEAT_BOWL -> {
                // Better if already caught this species
                if (alreadyCaught) 3.5f else 1.0f
            }

            BowlType.LEVEL_BOWL -> {
                // Better if target level is lower than player
                val levelDiff = playerLevel - targetLevel
                when {
                    levelDiff >= 30 -> 4.0f
                    levelDiff >= 20 -> 3.0f
                    levelDiff >= 10 -> 2.0f
                    levelDiff >= 0 -> 1.5f
                    else -> 1.0f
                }
            }

            BowlType.TIMER_BOWL -> {
                // Better over time, up to 4x after 10 turns
                val multiplier = 1f + (turnCount - 1) * 0.3f
                multiplier.coerceIn(1f, 4f)
            }
        }
    }

    /**
     * Gets the status condition multiplier.
     */
    private fun getStatusMultiplier(status: StatusCondition?): Float {
        return when (status) {
            StatusCondition.ASLEEP, StatusCondition.FROZEN -> 2.5f
            StatusCondition.PARALYZED, StatusCondition.BURNED,
            StatusCondition.POISONED, StatusCondition.BADLY_POISONED -> 1.5f
            StatusCondition.STALE -> 1.25f
            null -> 1.0f
        }
    }

    /**
     * Gets the freshness multiplier.
     * Fresh Pastamon (high freshness) are harder to catch.
     * Stale Pastamon (low freshness) are easier to catch.
     */
    private fun getFreshnessMultiplier(freshness: Float): Float {
        return when {
            freshness >= 90f -> 0.8f   // Very fresh, harder to catch
            freshness >= 70f -> 0.9f   // Fresh
            freshness >= 50f -> 1.0f   // Normal
            freshness >= 30f -> 1.1f   // Getting stale
            else -> 1.2f               // Stale, easier to catch
        }
    }

    /**
     * Calculates the final catch probability from modified catch rate.
     * Uses a formula that provides good game feel.
     */
    private fun calculateCatchProbability(modifiedCatchRate: Float): Float {
        if (modifiedCatchRate >= 255f) return 1.0f

        // Formula based on Pokemon's shake check system
        // a = modifiedCatchRate
        // b = 65536 / (255/a)^0.1875
        // Each shake succeeds if random(65536) < b
        // Catch succeeds if all 4 shakes succeed

        val a = modifiedCatchRate
        val b = 65536f / (255f / a).pow(0.1875f)
        val shakeSuccessRate = b / 65536f

        // Probability of 4 successful shakes
        return shakeSuccessRate.pow(4).coerceIn(0f, 1f)
    }
}
