package com.pastamon.domain.usecase.freshness

import kotlin.math.min

/**
 * Methods available for restoring freshness.
 *
 * @property baseRestoration The base restoration amount for this method
 * @property stopsDecay Whether this method stops freshness decay (frozen state)
 * @property description Human-readable description of the restoration method
 */
enum class FreshnessRestorationMethod(
    val baseRestoration: Float,
    val stopsDecay: Boolean,
    val description: String
) {
    /**
     * Full rest in a kitchen - completely restores freshness to 100%
     */
    KITCHEN_REST(
        baseRestoration = 100f,
        stopsDecay = false,
        description = "Rest in a kitchen to fully restore freshness"
    ),

    /**
     * Cooking a meal - restores 25-75% based on dish quality
     */
    COOK_MEAL(
        baseRestoration = 50f, // Average; actual value depends on dish quality
        stopsDecay = false,
        description = "Cook a meal to restore freshness (quality affects amount)"
    ),

    /**
     * Fresh herbs item - restores 30% freshness
     */
    FRESH_HERBS_ITEM(
        baseRestoration = 30f,
        stopsDecay = false,
        description = "Use fresh herbs to restore 30% freshness"
    ),

    /**
     * Refrigerator storage - stops decay but doesn't restore freshness
     */
    REFRIGERATOR_STORAGE(
        baseRestoration = 0f,
        stopsDecay = true,
        description = "Store in refrigerator to pause freshness decay"
    )
}

/**
 * Quality levels for cooked meals, affecting freshness restoration.
 *
 * @property multiplier Multiplier applied to base meal restoration
 * @property freshnessRestored The actual freshness percentage restored
 */
enum class DishQuality(
    val multiplier: Float,
    val freshnessRestored: Float
) {
    /** Poorly cooked - minimal restoration */
    POOR(0.5f, 25f),

    /** Average quality - standard restoration */
    AVERAGE(1.0f, 50f),

    /** Well cooked - good restoration */
    GOOD(1.25f, 62.5f),

    /** Excellent quality - great restoration */
    EXCELLENT(1.5f, 75f)
}

/**
 * Input data for freshness restoration.
 *
 * @property currentFreshness The current freshness percentage (0-100)
 * @property method The restoration method to use
 * @property dishQuality The quality of the dish (only used for COOK_MEAL method)
 */
data class FreshnessRestorationInput(
    val currentFreshness: Float,
    val method: FreshnessRestorationMethod,
    val dishQuality: DishQuality? = null
)

/**
 * Output data from freshness restoration.
 *
 * @property newFreshness The new freshness value after restoration
 * @property freshnessRestored The amount of freshness restored
 * @property isFrozen Whether freshness decay is now stopped (refrigerator storage)
 * @property methodUsed The restoration method that was used
 */
data class FreshnessRestorationOutput(
    val newFreshness: Float,
    val freshnessRestored: Float,
    val isFrozen: Boolean,
    val methodUsed: FreshnessRestorationMethod
)

/**
 * Use case for restoring Pastamon freshness through various methods.
 *
 * Available restoration methods:
 * - KITCHEN_REST: Full restore to 100%
 * - COOK_MEAL: 25-75% based on dish quality
 * - FRESH_HERBS_ITEM: +30%
 * - REFRIGERATOR_STORAGE: Stops decay (freshness frozen)
 */
class RestoreFreshnessUseCase {

    companion object {
        /** Maximum freshness value */
        const val MAX_FRESHNESS = 100f

        /** Minimum freshness value */
        const val MIN_FRESHNESS = 0f

        /** Fresh herbs restoration amount */
        const val FRESH_HERBS_RESTORATION = 30f

        /** Minimum meal restoration (poor quality) */
        const val MEAL_RESTORATION_MIN = 25f

        /** Maximum meal restoration (excellent quality) */
        const val MEAL_RESTORATION_MAX = 75f
    }

    /**
     * Restores freshness using the specified method.
     *
     * @param input The input containing current freshness and restoration method
     * @return The output containing new freshness and restoration details
     */
    operator fun invoke(input: FreshnessRestorationInput): FreshnessRestorationOutput {
        return when (input.method) {
            FreshnessRestorationMethod.KITCHEN_REST -> restoreFromKitchen(input.currentFreshness)
            FreshnessRestorationMethod.COOK_MEAL -> restoreFromMeal(input.currentFreshness, input.dishQuality)
            FreshnessRestorationMethod.FRESH_HERBS_ITEM -> restoreFromHerbs(input.currentFreshness)
            FreshnessRestorationMethod.REFRIGERATOR_STORAGE -> applyRefrigeratorStorage(input.currentFreshness)
        }
    }

    /**
     * Restores freshness from kitchen rest - full restoration to 100%.
     */
    private fun restoreFromKitchen(currentFreshness: Float): FreshnessRestorationOutput {
        val restoration = MAX_FRESHNESS - currentFreshness
        return FreshnessRestorationOutput(
            newFreshness = MAX_FRESHNESS,
            freshnessRestored = restoration,
            isFrozen = false,
            methodUsed = FreshnessRestorationMethod.KITCHEN_REST
        )
    }

    /**
     * Restores freshness from cooking a meal - 25-75% based on dish quality.
     */
    private fun restoreFromMeal(
        currentFreshness: Float,
        dishQuality: DishQuality?
    ): FreshnessRestorationOutput {
        val quality = dishQuality ?: DishQuality.AVERAGE
        val restoration = quality.freshnessRestored
        val newFreshness = min(currentFreshness + restoration, MAX_FRESHNESS)
        val actualRestoration = newFreshness - currentFreshness

        return FreshnessRestorationOutput(
            newFreshness = newFreshness,
            freshnessRestored = actualRestoration,
            isFrozen = false,
            methodUsed = FreshnessRestorationMethod.COOK_MEAL
        )
    }

    /**
     * Restores freshness from fresh herbs item - +30%.
     */
    private fun restoreFromHerbs(currentFreshness: Float): FreshnessRestorationOutput {
        val newFreshness = min(currentFreshness + FRESH_HERBS_RESTORATION, MAX_FRESHNESS)
        val actualRestoration = newFreshness - currentFreshness

        return FreshnessRestorationOutput(
            newFreshness = newFreshness,
            freshnessRestored = actualRestoration,
            isFrozen = false,
            methodUsed = FreshnessRestorationMethod.FRESH_HERBS_ITEM
        )
    }

    /**
     * Applies refrigerator storage - stops decay but doesn't restore.
     */
    private fun applyRefrigeratorStorage(currentFreshness: Float): FreshnessRestorationOutput {
        return FreshnessRestorationOutput(
            newFreshness = currentFreshness,
            freshnessRestored = 0f,
            isFrozen = true,
            methodUsed = FreshnessRestorationMethod.REFRIGERATOR_STORAGE
        )
    }

    /**
     * Convenience method to restore from kitchen rest.
     */
    fun restoreFromKitchenRest(currentFreshness: Float): Float {
        return MAX_FRESHNESS
    }

    /**
     * Convenience method to restore from a cooked meal.
     *
     * @param currentFreshness Current freshness percentage
     * @param quality Quality of the cooked dish
     * @return New freshness percentage
     */
    fun restoreFromCookedMeal(currentFreshness: Float, quality: DishQuality): Float {
        return min(currentFreshness + quality.freshnessRestored, MAX_FRESHNESS)
    }

    /**
     * Convenience method to restore from fresh herbs.
     */
    fun restoreFromFreshHerbs(currentFreshness: Float): Float {
        return min(currentFreshness + FRESH_HERBS_RESTORATION, MAX_FRESHNESS)
    }

    /**
     * Calculates how much freshness would be restored by a given meal quality.
     *
     * @param currentFreshness Current freshness percentage
     * @param quality Quality of the dish
     * @return The amount of freshness that would be restored
     */
    fun calculateMealRestoration(currentFreshness: Float, quality: DishQuality): Float {
        val potentialNew = currentFreshness + quality.freshnessRestored
        return min(potentialNew, MAX_FRESHNESS) - currentFreshness
    }

    /**
     * Checks if freshness is at maximum (no restoration needed).
     */
    fun isAtMaxFreshness(freshness: Float): Boolean {
        return freshness >= MAX_FRESHNESS
    }

    /**
     * Gets all available restoration methods.
     */
    fun getAvailableMethods(): List<FreshnessRestorationMethod> {
        return FreshnessRestorationMethod.entries
    }

    /**
     * Gets the recommended restoration method based on current freshness.
     *
     * @param currentFreshness Current freshness percentage
     * @return The recommended restoration method
     */
    fun getRecommendedMethod(currentFreshness: Float): FreshnessRestorationMethod {
        return when {
            currentFreshness <= 25f -> FreshnessRestorationMethod.KITCHEN_REST
            currentFreshness <= 50f -> FreshnessRestorationMethod.COOK_MEAL
            currentFreshness <= 70f -> FreshnessRestorationMethod.FRESH_HERBS_ITEM
            else -> FreshnessRestorationMethod.REFRIGERATOR_STORAGE
        }
    }
}
