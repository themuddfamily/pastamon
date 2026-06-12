package com.pastamon.data.repository

import com.google.gson.Gson
import com.pastamon.data.local.database.dao.InventoryDao
import com.pastamon.data.local.database.dao.LunchBoxDao
import com.pastamon.data.local.database.dao.RecipeDao
import com.pastamon.data.local.database.entities.LunchBoxEntity
import com.pastamon.data.local.database.entities.RecipeEntity
import com.pastamon.domain.model.battle.Stat
import com.pastamon.domain.model.cooking.Dish
import com.pastamon.domain.model.cooking.DishEffect
import com.pastamon.domain.model.cooking.DishQuality
import com.pastamon.domain.model.cooking.Ingredient
import com.pastamon.domain.model.cooking.IngredientCategory
import com.pastamon.domain.model.cooking.Rarity
import com.pastamon.domain.model.cooking.Recipe
import com.pastamon.domain.model.cooking.SpecialDishEffect
import com.pastamon.domain.repository.CookingRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of CookingRepository using Room database.
 */
@Singleton
class CookingRepositoryImpl @Inject constructor(
    private val recipeDao: RecipeDao,
    private val inventoryDao: InventoryDao,
    private val lunchBoxDao: LunchBoxDao,
    private val gson: Gson
) : CookingRepository {

    // Master recipe data (would normally come from a data source)
    private val masterRecipes: Map<String, Recipe> = mapOf(
        "spaghetti_pomodoro" to Recipe(
            id = "spaghetti_pomodoro",
            name = "Spaghetti Pomodoro",
            basePasta = "spaghetti",
            requiredIngredients = listOf("tomato_sauce", "garlic"),
            optionalIngredients = listOf("basil", "parmesan"),
            baseEffect = DishEffect(
                freshnessRestore = 0.3f,
                duration = 3
            ),
            description = "A classic Italian dish with fresh tomato sauce"
        ),
        "carbonara" to Recipe(
            id = "carbonara",
            name = "Spaghetti Carbonara",
            basePasta = "spaghetti",
            requiredIngredients = listOf("egg", "guanciale", "pecorino"),
            optionalIngredients = listOf("black_pepper"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.ATTACK to 1.3f),
                duration = 5
            ),
            description = "Creamy Roman pasta with egg and cured pork"
        ),
        "penne_arrabbiata" to Recipe(
            id = "penne_arrabbiata",
            name = "Penne Arrabbiata",
            basePasta = "penne",
            requiredIngredients = listOf("tomato_sauce", "chili"),
            optionalIngredients = listOf("garlic", "parsley"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPEED to 1.3f),
                specialEffect = SpecialDishEffect.FIRE_POWER,
                duration = 5
            ),
            description = "Spicy penne that gives you a fiery boost"
        )
    )

    // Master ingredient data
    private val masterIngredients: Map<String, Ingredient> = mapOf(
        "spaghetti" to Ingredient("spaghetti", "Spaghetti", IngredientCategory.PASTA, Rarity.COMMON, "Base pasta"),
        "penne" to Ingredient("penne", "Penne", IngredientCategory.PASTA, Rarity.COMMON, "Tube pasta"),
        "tomato_sauce" to Ingredient("tomato_sauce", "Tomato Sauce", IngredientCategory.SAUCE, Rarity.COMMON, "Healing boost"),
        "garlic" to Ingredient("garlic", "Garlic", IngredientCategory.EXTRAS, Rarity.COMMON, "Flavor enhancer"),
        "basil" to Ingredient("basil", "Fresh Basil", IngredientCategory.HERBS, Rarity.COMMON, "Freshness boost"),
        "parmesan" to Ingredient("parmesan", "Parmesan", IngredientCategory.CHEESE, Rarity.UNCOMMON, "Defense boost"),
        "egg" to Ingredient("egg", "Fresh Egg", IngredientCategory.PROTEIN, Rarity.COMMON, "Binding agent"),
        "guanciale" to Ingredient("guanciale", "Guanciale", IngredientCategory.PROTEIN, Rarity.UNCOMMON, "Rich flavor"),
        "pecorino" to Ingredient("pecorino", "Pecorino Romano", IngredientCategory.CHEESE, Rarity.UNCOMMON, "Sharp taste"),
        "chili" to Ingredient("chili", "Chili Pepper", IngredientCategory.EXTRAS, Rarity.COMMON, "Speed boost"),
        "black_pepper" to Ingredient("black_pepper", "Black Pepper", IngredientCategory.HERBS, Rarity.COMMON, "Spice")
    )

    override fun getDiscoveredRecipes(): Flow<List<Recipe>> {
        return recipeDao.getAll().map { entities ->
            entities.mapNotNull { entity ->
                masterRecipes[entity.id]
            }
        }
    }

    override suspend fun discoverRecipe(recipeId: String) {
        val existingRecipe = recipeDao.getById(recipeId)
        if (existingRecipe == null) {
            val entity = RecipeEntity(
                id = recipeId,
                discoveredTime = System.currentTimeMillis(),
                timesCooked = 0,
                bestQuality = 0
            )
            recipeDao.insert(entity)
        }
    }

    override fun getIngredients(): Flow<Map<Ingredient, Int>> {
        return inventoryDao.getAll().map { entities ->
            entities.mapNotNull { entity ->
                val ingredient = masterIngredients[entity.itemId]
                if (ingredient != null) {
                    ingredient to entity.quantity
                } else {
                    null
                }
            }.toMap()
        }
    }

    override suspend fun addIngredient(ingredientId: String, quantity: Int) {
        // addItem inserts with an auto-assigned row id; inserting an
        // InventoryEntity with id = 0 would replace any other id-0 row.
        inventoryDao.addItem(ingredientId, quantity)
    }

    override suspend fun useIngredients(ingredients: List<Pair<String, Int>>) {
        for ((ingredientId, quantity) in ingredients) {
            val result = inventoryDao.removeQuantity(ingredientId, quantity)
            if (result == 0) {
                throw IllegalStateException("Not enough $ingredientId in inventory")
            }
        }
        // Clean up any items that have 0 quantity
        inventoryDao.deleteEmptyItems()
    }

    override suspend fun saveCookedDish(dish: Dish) {
        // Update recipe statistics
        recipeDao.incrementTimesCooked(dish.recipeId)
        recipeDao.updateBestQuality(dish.recipeId, dish.quality.ordinal)

        // Add to lunch box
        lunchBoxDao.insert(dish.toEntity())
    }

    override fun getLunchBox(): Flow<List<Dish>> {
        return lunchBoxDao.getAll().map { entities ->
            entities.map { it.toDomain() }.filter { !it.isExpired() }
        }
    }

    /**
     * Maps a LunchBoxEntity to a Dish domain model.
     */
    private fun LunchBoxEntity.toDomain(): Dish {
        val effect = try {
            gson.fromJson(effectJson, SerializableDishEffect::class.java).toDomain()
        } catch (e: Exception) {
            DishEffect.none()
        }

        return Dish(
            recipeId = recipeId,
            quality = DishQuality.valueOf(quality),
            effect = effect,
            createdTime = createdTime
        )
    }

    /**
     * Maps a Dish domain model to a LunchBoxEntity.
     */
    private fun Dish.toEntity(): LunchBoxEntity {
        return LunchBoxEntity(
            id = 0, // Auto-generate
            recipeId = recipeId,
            quality = quality.name,
            effectJson = gson.toJson(effect.toSerializable()),
            createdTime = createdTime
        )
    }

    // Data classes for JSON storage
    private data class SerializableDishEffect(
        val statBoosts: Map<String, Float>,
        val freshnessRestore: Float,
        val specialEffect: String?,
        val duration: Int
    ) {
        fun toDomain(): DishEffect = DishEffect(
            statBoosts = statBoosts.mapKeys { (stat, _) -> Stat.valueOf(stat) },
            freshnessRestore = freshnessRestore,
            specialEffect = specialEffect?.let { SpecialDishEffect.valueOf(it) },
            duration = duration
        )
    }

    private fun DishEffect.toSerializable(): SerializableDishEffect = SerializableDishEffect(
        statBoosts = statBoosts.mapKeys { (stat, _) -> stat.name },
        freshnessRestore = freshnessRestore,
        specialEffect = specialEffect?.name,
        duration = duration
    )
}
