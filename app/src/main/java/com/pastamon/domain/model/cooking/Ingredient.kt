package com.pastamon.domain.model.cooking

/**
 * Represents an ingredient that can be used in cooking.
 *
 * @property id Unique identifier for the ingredient
 * @property name Display name of the ingredient
 * @property category The type of ingredient (pasta, sauce, protein, etc.)
 * @property rarity How rare this ingredient is to find
 * @property effectType Description of what kind of buff this ingredient provides
 */
data class Ingredient(
    val id: String,
    val name: String,
    val category: IngredientCategory,
    val rarity: Rarity,
    val effectType: String
)

/**
 * Categories of ingredients used in pasta cooking.
 */
enum class IngredientCategory {
    /** Base pasta type (spaghetti, penne, rigatoni, etc.) */
    PASTA,
    /** Sauce base (tomato, cream, oil-based, etc.) */
    SAUCE,
    /** Meat or fish proteins */
    PROTEIN,
    /** Cheese varieties */
    CHEESE,
    /** Fresh or dried herbs */
    HERBS,
    /** Additional ingredients (vegetables, nuts, etc.) */
    EXTRAS
}

/**
 * Rarity tiers for ingredients.
 */
enum class Rarity {
    /** Easily found, basic ingredients */
    COMMON,
    /** Requires some effort to obtain */
    UNCOMMON,
    /** Difficult to find, regional specialties */
    RARE,
    /** Extremely rare, legendary ingredients */
    LEGENDARY;

    /**
     * Returns the quality multiplier based on rarity.
     */
    fun getQualityMultiplier(): Float = when (this) {
        COMMON -> 1.0f
        UNCOMMON -> 1.15f
        RARE -> 1.3f
        LEGENDARY -> 1.5f
    }
}
