package com.pastamon.domain.model.cooking

/**
 * Represents the result of a cooking session.
 *
 * @property dish The finished dish
 * @property qualityScore Overall quality score (0-100)
 * @property timingBonus Points earned from timing accuracy
 * @property temperatureBonus Points earned from temperature control
 * @property ingredientBonus Points earned from ingredient quality/rarity
 */
data class CookingResult(
    val dish: Dish,
    val qualityScore: Int,
    val timingBonus: Int,
    val temperatureBonus: Int,
    val ingredientBonus: Int
) {
    /**
     * Returns the breakdown of how the score was calculated.
     */
    fun getScoreBreakdown(): String {
        return buildString {
            appendLine("Cooking Result: ${dish.quality.getDescription()}")
            appendLine("---")
            appendLine("Timing Bonus: $timingBonus / 40")
            appendLine("Temperature Bonus: $temperatureBonus / 40")
            appendLine("Ingredient Bonus: $ingredientBonus / 20")
            appendLine("---")
            appendLine("Total Score: $qualityScore / 100")
        }
    }

    /**
     * Returns true if this was a successful cooking (not failed).
     */
    val isSuccess: Boolean
        get() = dish.quality != DishQuality.FAILED

    /**
     * Returns true if the player achieved a perfect score.
     */
    val isPerfect: Boolean
        get() = qualityScore >= 95

    /**
     * Returns any bonus rewards earned based on quality.
     */
    fun getBonusRewards(): CookingBonusRewards {
        return CookingBonusRewards(
            experienceGain = when (dish.quality) {
                DishQuality.FAILED -> 5
                DishQuality.EDIBLE -> 15
                DishQuality.GOOD -> 30
                DishQuality.EXCELLENT -> 50
                DishQuality.MASTERPIECE -> 100
            },
            currencyGain = when (dish.quality) {
                DishQuality.FAILED -> 0
                DishQuality.EDIBLE -> 10
                DishQuality.GOOD -> 25
                DishQuality.EXCELLENT -> 50
                DishQuality.MASTERPIECE -> 150
            },
            unlockNewRecipe = dish.quality == DishQuality.MASTERPIECE && (1..10).random() == 1
        )
    }
}

/**
 * Bonus rewards earned from cooking.
 *
 * @property experienceGain Cooking experience points earned
 * @property currencyGain Currency (coins) earned
 * @property unlockNewRecipe Whether a new recipe was discovered
 */
data class CookingBonusRewards(
    val experienceGain: Int,
    val currencyGain: Int,
    val unlockNewRecipe: Boolean
)
