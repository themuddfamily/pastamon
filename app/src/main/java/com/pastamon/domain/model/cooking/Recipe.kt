package com.pastamon.domain.model.cooking

/**
 * Represents a pasta recipe that can be cooked.
 *
 * @property id Unique identifier for the recipe
 * @property name Display name of the dish
 * @property basePasta The ingredient ID of the pasta type used
 * @property requiredIngredients List of ingredient IDs that must be included
 * @property optionalIngredients List of ingredient IDs that can optionally enhance the dish
 * @property baseEffect The base effect of the dish before quality scaling
 * @property description Flavor text describing the dish
 */
data class Recipe(
    val id: String,
    val name: String,
    val basePasta: String,
    val requiredIngredients: List<String>,
    val optionalIngredients: List<String> = emptyList(),
    val baseEffect: DishEffect,
    val description: String
) {
    /**
     * Returns all ingredients needed (pasta + required).
     */
    val allRequiredIngredients: List<String>
        get() = listOf(basePasta) + requiredIngredients

    /**
     * Returns the total number of required ingredients including pasta.
     */
    val requiredCount: Int
        get() = allRequiredIngredients.size

    /**
     * Checks if the provided ingredients satisfy this recipe.
     * @param ingredientIds List of ingredient IDs provided
     * @return true if all required ingredients are present
     */
    fun canBeMadeWith(ingredientIds: List<String>): Boolean {
        // TODO: Recipe currently models required ingredients as a List<String> with no per-ingredient
        // quantity. When the model is extended with quantities (e.g., Map<String, Int> or
        // List<RequiredIngredient(id, qty)>), update this check to group `ingredientIds` by id and
        // ensure each required (id, qty) is satisfied by the count in the provided list rather than
        // mere presence.
        return allRequiredIngredients.all { it in ingredientIds }
    }

    /**
     * Counts how many optional ingredients are included.
     * @param ingredientIds List of ingredient IDs provided
     * @return count of optional ingredients present
     */
    fun countOptionalIngredients(ingredientIds: List<String>): Int {
        return optionalIngredients.count { it in ingredientIds }
    }
}
