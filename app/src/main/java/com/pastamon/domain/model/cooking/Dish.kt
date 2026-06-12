package com.pastamon.domain.model.cooking

/**
 * Represents a cooked dish ready to be consumed.
 *
 * @property recipeId The ID of the recipe used to make this dish
 * @property quality The quality level achieved during cooking
 * @property effect The final effect of the dish (scaled by quality)
 * @property createdTime Timestamp when the dish was created (epoch milliseconds)
 */
data class Dish(
    val recipeId: String,
    val quality: DishQuality,
    val effect: DishEffect,
    val createdTime: Long = System.currentTimeMillis()
) {
    /**
     * Checks if the dish has expired based on its quality.
     * Higher quality dishes last longer.
     * @param currentTime The current time in epoch milliseconds
     * @return true if the dish has expired
     */
    fun isExpired(currentTime: Long = System.currentTimeMillis()): Boolean {
        val shelfLifeHours = quality.getShelfLifeHours()
        val expirationTime = createdTime + (shelfLifeHours * 60 * 60 * 1000)
        return currentTime > expirationTime
    }

    /**
     * Returns the remaining freshness as a percentage (0.0 to 1.0).
     */
    fun getFreshness(currentTime: Long = System.currentTimeMillis()): Float {
        val shelfLifeMs = quality.getShelfLifeHours() * 60 * 60 * 1000
        val elapsed = currentTime - createdTime
        return ((shelfLifeMs - elapsed).toFloat() / shelfLifeMs).coerceIn(0f, 1f)
    }
}

/**
 * Quality levels for cooked dishes.
 */
enum class DishQuality {
    /** Cooking failed - may have negative effects */
    FAILED,
    /** Barely edible - minimal effects */
    EDIBLE,
    /** Decent dish - standard effects */
    GOOD,
    /** Well-made dish - enhanced effects */
    EXCELLENT,
    /** Perfect dish - maximum effects */
    MASTERPIECE;

    /**
     * Returns the effect multiplier for this quality level.
     */
    fun getEffectMultiplier(): Float = when (this) {
        FAILED -> 0.5f
        EDIBLE -> 1.0f
        GOOD -> 1.1f
        EXCELLENT -> 1.25f
        MASTERPIECE -> 1.5f
    }

    /**
     * Returns how long the dish stays fresh (in hours).
     */
    fun getShelfLifeHours(): Int = when (this) {
        FAILED -> 1
        EDIBLE -> 4
        GOOD -> 12
        EXCELLENT -> 24
        MASTERPIECE -> 72
    }

    /**
     * Returns a display description for the quality.
     */
    fun getDescription(): String = when (this) {
        FAILED -> "Something went terribly wrong..."
        EDIBLE -> "It's... edible, at least."
        GOOD -> "A decent dish!"
        EXCELLENT -> "Excellent cooking!"
        MASTERPIECE -> "A culinary masterpiece!"
    }

    companion object {
        /**
         * Determines quality based on a score from 0-100.
         */
        fun fromScore(score: Int): DishQuality = when {
            score <= 20 -> FAILED
            score <= 40 -> EDIBLE
            score <= 60 -> GOOD
            score <= 80 -> EXCELLENT
            else -> MASTERPIECE
        }
    }
}
