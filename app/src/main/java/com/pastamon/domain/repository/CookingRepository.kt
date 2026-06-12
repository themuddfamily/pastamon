package com.pastamon.domain.repository

import com.pastamon.domain.model.cooking.Dish
import com.pastamon.domain.model.cooking.Ingredient
import com.pastamon.domain.model.cooking.Recipe
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for cooking-related data.
 * Handles recipes, ingredients, and cooked dishes.
 */
interface CookingRepository {

    /**
     * Gets all recipes the player has discovered.
     * @return Flow of discovered recipes
     */
    fun getDiscoveredRecipes(): Flow<List<Recipe>>

    /**
     * Marks a recipe as discovered.
     * @param recipeId The ID of the recipe to discover
     */
    suspend fun discoverRecipe(recipeId: String)

    /**
     * Gets the player's ingredient inventory.
     * @return Flow of map from Ingredient to quantity
     */
    fun getIngredients(): Flow<Map<Ingredient, Int>>

    /**
     * Adds an ingredient to the player's inventory.
     * @param ingredientId The ID of the ingredient to add
     * @param quantity The quantity to add
     */
    suspend fun addIngredient(ingredientId: String, quantity: Int)

    /**
     * Uses ingredients from the player's inventory.
     * @param ingredients List of pairs (ingredientId, quantity) to use
     */
    suspend fun useIngredients(ingredients: List<Pair<String, Int>>)

    /**
     * Saves a cooked dish to the player's lunch box.
     * @param dish The dish to save
     */
    suspend fun saveCookedDish(dish: Dish)

    /**
     * Gets the dishes in the player's lunch box.
     * @return Flow of dishes in the lunch box
     */
    fun getLunchBox(): Flow<List<Dish>>
}
