package com.pastamon.engine.cooking

import com.pastamon.data.datasource.RecipeDataSource
import com.pastamon.domain.model.cooking.*
import kotlin.math.abs
import kotlin.math.pow

/**
 * Engine that handles the cooking mini-game mechanics.
 *
 * The cooking process involves:
 * 1. Selecting a recipe and ingredients
 * 2. Timing-based input (hitting the right moment)
 * 3. Temperature control (keeping in the green zone)
 * 4. Final quality calculation based on all factors
 */
class CookingEngine {

    // Current cooking session state
    private var currentRecipe: Recipe? = null
    private var currentIngredients: List<Ingredient> = emptyList()
    private var timingScore: Int = 0
    private var temperatureScore: Int = 0
    private var isSessionActive: Boolean = false

    // Timing mini-game state
    private var targetTiming: Float = 0f
    private var timingWindow: Float = TIMING_WINDOW_DEFAULT

    // Temperature mini-game state
    private var targetTemperature: Float = 0f
    private var temperatureGreenZone: ClosedFloatingPointRange<Float> = 0f..0f
    private var temperatureReadings: MutableList<Float> = mutableListOf()

    companion object {
        // Timing constants
        private const val TIMING_WINDOW_DEFAULT = 0.15f // 15% window for perfect timing
        private const val TIMING_WINDOW_HARD = 0.08f // 8% window for difficult recipes
        private const val PERFECT_TIMING_THRESHOLD = 0.05f // 5% for perfect score

        // Temperature constants
        private const val TEMP_GREEN_ZONE_SIZE = 20f // Degrees in green zone
        private const val TEMP_YELLOW_ZONE_SIZE = 15f // Degrees in yellow zone (each side)
        private const val TEMP_READINGS_REQUIRED = 5 // Number of temperature checks

        // Quality thresholds
        private const val THRESHOLD_FAILED = 20
        private const val THRESHOLD_EDIBLE = 40
        private const val THRESHOLD_GOOD = 60
        private const val THRESHOLD_EXCELLENT = 80
        // 81-100 = MASTERPIECE

        // Quality effect multipliers
        private const val MULTIPLIER_FAILED = 0.5f
        private const val MULTIPLIER_EDIBLE = 1.0f
        private const val MULTIPLIER_GOOD = 1.1f
        private const val MULTIPLIER_EXCELLENT = 1.25f
        private const val MULTIPLIER_MASTERPIECE = 1.5f

        // Score weights
        private const val TIMING_WEIGHT = 40 // Max 40 points from timing
        private const val TEMPERATURE_WEIGHT = 40 // Max 40 points from temperature
        private const val INGREDIENT_WEIGHT = 20 // Max 20 points from ingredients
    }

    /**
     * Starts a new cooking session with the given recipe and ingredients.
     *
     * @param recipe The recipe to cook
     * @param ingredients The ingredients provided by the player
     * @return true if the session started successfully, false if ingredients are invalid
     */
    fun startCooking(recipe: Recipe, ingredients: List<Ingredient>): Boolean {
        val ingredientIds = ingredients.map { it.id }

        // Verify all required ingredients are present
        if (!recipe.canBeMadeWith(ingredientIds)) {
            return false
        }

        currentRecipe = recipe
        currentIngredients = ingredients
        timingScore = 0
        temperatureScore = 0
        temperatureReadings.clear()
        isSessionActive = true

        // Set up timing challenge based on recipe difficulty
        targetTiming = (30..70).random() / 100f // Random target between 0.3 and 0.7
        timingWindow = if (recipe.requiredCount >= 4) TIMING_WINDOW_HARD else TIMING_WINDOW_DEFAULT

        // Set up temperature challenge
        targetTemperature = getIdealTemperature(recipe)
        val halfZone = TEMP_GREEN_ZONE_SIZE / 2
        temperatureGreenZone = (targetTemperature - halfZone)..(targetTemperature + halfZone)

        return true
    }

    /**
     * Processes the player's timing input.
     *
     * @param timing The player's input timing (0.0 to 1.0, where target is the ideal moment)
     * @return Score from 0-100 based on accuracy
     */
    fun processTimingInput(timing: Float): Int {
        if (!isSessionActive || currentRecipe == null) return 0

        val clampedTiming = timing.coerceIn(0f, 1f)
        val difference = abs(clampedTiming - targetTiming)

        val score = when {
            difference <= PERFECT_TIMING_THRESHOLD -> 100 // Perfect!
            difference <= timingWindow -> {
                // Linear falloff from 100 to 50 within the timing window
                val normalizedDiff = (difference - PERFECT_TIMING_THRESHOLD) / (timingWindow - PERFECT_TIMING_THRESHOLD)
                (100 - (normalizedDiff * 50)).toInt()
            }
            difference <= timingWindow * 2 -> {
                // Falloff from 50 to 20 outside timing window
                val normalizedDiff = (difference - timingWindow) / timingWindow
                (50 - (normalizedDiff * 30)).toInt()
            }
            else -> {
                // Poor timing, score 0-20 based on how far off
                val maxDiff = 0.5f - (timingWindow * 2)
                val normalizedDiff = ((difference - (timingWindow * 2)) / maxDiff).coerceIn(0f, 1f)
                (20 - (normalizedDiff * 20)).toInt()
            }
        }

        timingScore = score.coerceIn(0, 100)
        return timingScore
    }

    /**
     * Processes a temperature reading from the player.
     * Call this multiple times during cooking to track temperature control.
     *
     * @param temp The current temperature reading
     * @return Score from 0-100 based on how well the temperature is controlled
     */
    fun processTemperatureInput(temp: Float): Int {
        if (!isSessionActive || currentRecipe == null) return 0

        temperatureReadings.add(temp)

        val difference = abs(temp - targetTemperature)
        val halfGreen = TEMP_GREEN_ZONE_SIZE / 2

        val readingScore = when {
            difference <= halfGreen -> {
                // In green zone: 100 at center, 80 at edges
                val normalizedDiff = difference / halfGreen
                (100 - (normalizedDiff * 20)).toInt()
            }
            difference <= halfGreen + TEMP_YELLOW_ZONE_SIZE -> {
                // In yellow zone: 80 to 40
                val normalizedDiff = (difference - halfGreen) / TEMP_YELLOW_ZONE_SIZE
                (80 - (normalizedDiff * 40)).toInt()
            }
            else -> {
                // Red zone: 40 to 0
                val overYellow = difference - halfGreen - TEMP_YELLOW_ZONE_SIZE
                val normalizedDiff = (overYellow / TEMP_YELLOW_ZONE_SIZE).coerceIn(0f, 1f)
                (40 - (normalizedDiff * 40)).toInt()
            }
        }

        // Calculate average score from all readings
        val allScores = temperatureReadings.map { reading ->
            val diff = abs(reading - targetTemperature)
            when {
                diff <= halfGreen -> (100 - ((diff / halfGreen) * 20)).toInt()
                diff <= halfGreen + TEMP_YELLOW_ZONE_SIZE -> (80 - (((diff - halfGreen) / TEMP_YELLOW_ZONE_SIZE) * 40)).toInt()
                else -> (40 - ((((diff - halfGreen - TEMP_YELLOW_ZONE_SIZE) / TEMP_YELLOW_ZONE_SIZE).coerceIn(0f, 1f)) * 40)).toInt()
            }
        }

        temperatureScore = allScores.average().toInt().coerceIn(0, 100)
        return readingScore.coerceIn(0, 100)
    }

    /**
     * Calculates the final dish quality based on all scores.
     *
     * @param timingScoreOverride Optional override for timing score (for testing)
     * @param tempScoreOverride Optional override for temperature score (for testing)
     * @param ingredientQuality Optional override for ingredient quality (0-100)
     * @return The final DishQuality
     */
    fun calculateFinalQuality(
        timingScoreOverride: Int? = null,
        tempScoreOverride: Int? = null,
        ingredientQuality: Int? = null
    ): DishQuality {
        val finalTimingScore = timingScoreOverride ?: timingScore
        val finalTempScore = tempScoreOverride ?: temperatureScore
        val finalIngredientScore = ingredientQuality ?: calculateIngredientQuality()

        val totalScore = calculateTotalScore(finalTimingScore, finalTempScore, finalIngredientScore)

        return when {
            totalScore <= THRESHOLD_FAILED -> DishQuality.FAILED
            totalScore <= THRESHOLD_EDIBLE -> DishQuality.EDIBLE
            totalScore <= THRESHOLD_GOOD -> DishQuality.GOOD
            totalScore <= THRESHOLD_EXCELLENT -> DishQuality.EXCELLENT
            else -> DishQuality.MASTERPIECE
        }
    }

    /**
     * Completes the cooking session and returns the result.
     *
     * @return CookingResult containing the finished dish and score breakdown
     * @throws IllegalStateException if no cooking session is active
     */
    fun completeCooking(): CookingResult {
        val recipe = currentRecipe ?: throw IllegalStateException("No active cooking session")

        if (!isSessionActive) {
            throw IllegalStateException("Cooking session is not active")
        }

        val ingredientScore = calculateIngredientQuality()
        val totalScore = calculateTotalScore(timingScore, temperatureScore, ingredientScore)
        val quality = calculateFinalQuality()

        // Calculate the effect multiplier based on quality
        val effectMultiplier = getQualityMultiplier(quality)

        // Scale the base effect by quality
        val scaledEffect = recipe.baseEffect.scaledBy(effectMultiplier)

        // Apply optional ingredient bonuses
        val finalEffect = applyOptionalIngredientBonuses(scaledEffect)

        val dish = Dish(
            recipeId = recipe.id,
            quality = quality,
            effect = finalEffect,
            createdTime = System.currentTimeMillis()
        )

        val result = CookingResult(
            dish = dish,
            qualityScore = totalScore,
            timingBonus = (timingScore * TIMING_WEIGHT / 100),
            temperatureBonus = (temperatureScore * TEMPERATURE_WEIGHT / 100),
            ingredientBonus = (ingredientScore * INGREDIENT_WEIGHT / 100)
        )

        // Reset session
        resetSession()

        return result
    }

    /**
     * Gets the current timing target for the UI to display.
     */
    fun getTimingTarget(): Float = targetTiming

    /**
     * Gets the current timing window size.
     */
    fun getTimingWindow(): Float = timingWindow

    /**
     * Gets the target temperature for the current recipe.
     */
    fun getTargetTemperature(): Float = targetTemperature

    /**
     * Gets the green zone temperature range.
     */
    fun getTemperatureGreenZone(): ClosedFloatingPointRange<Float> = temperatureGreenZone

    /**
     * Gets the number of temperature readings recorded.
     */
    fun getTemperatureReadingsCount(): Int = temperatureReadings.size

    /**
     * Gets the required number of temperature readings.
     */
    fun getRequiredTemperatureReadings(): Int = TEMP_READINGS_REQUIRED

    /**
     * Checks if the cooking session is active.
     */
    fun isActive(): Boolean = isSessionActive

    /**
     * Gets the current recipe being cooked.
     */
    fun getCurrentRecipe(): Recipe? = currentRecipe

    /**
     * Cancels the current cooking session.
     */
    fun cancelCooking() {
        resetSession()
    }

    // ==================== Private Helper Methods ====================

    private fun calculateIngredientQuality(): Int {
        if (currentIngredients.isEmpty()) return 50 // Base quality

        // Calculate average rarity bonus
        val rarityScore = currentIngredients.map { ingredient ->
            when (ingredient.rarity) {
                Rarity.COMMON -> 60
                Rarity.UNCOMMON -> 75
                Rarity.RARE -> 90
                Rarity.LEGENDARY -> 100
            }
        }.average().toInt()

        // Bonus for having optional ingredients
        val recipe = currentRecipe ?: return rarityScore
        val ingredientIds = currentIngredients.map { it.id }
        val optionalCount = recipe.countOptionalIngredients(ingredientIds)
        val optionalBonus = (optionalCount * 5).coerceAtMost(15) // Max 15 bonus

        return (rarityScore + optionalBonus).coerceIn(0, 100)
    }

    private fun calculateTotalScore(timing: Int, temperature: Int, ingredients: Int): Int {
        val timingPoints = timing * TIMING_WEIGHT / 100
        val tempPoints = temperature * TEMPERATURE_WEIGHT / 100
        val ingredientPoints = ingredients * INGREDIENT_WEIGHT / 100
        return (timingPoints + tempPoints + ingredientPoints).coerceIn(0, 100)
    }

    private fun getQualityMultiplier(quality: DishQuality): Float {
        return when (quality) {
            DishQuality.FAILED -> MULTIPLIER_FAILED
            DishQuality.EDIBLE -> MULTIPLIER_EDIBLE
            DishQuality.GOOD -> MULTIPLIER_GOOD
            DishQuality.EXCELLENT -> MULTIPLIER_EXCELLENT
            DishQuality.MASTERPIECE -> MULTIPLIER_MASTERPIECE
        }
    }

    private fun getIdealTemperature(recipe: Recipe): Float {
        // Different pasta types and sauces have different ideal temperatures
        return when {
            recipe.requiredIngredients.contains("cream") -> 165f // Cream sauces need lower temp
            recipe.requiredIngredients.contains("egg") -> 155f // Egg-based need careful temp control
            recipe.requiredIngredients.any { it in listOf("shrimp", "clams", "mussels", "lobster") } -> 175f
            recipe.requiredIngredients.contains("tomato") -> 185f // Tomato sauces can handle more heat
            recipe.basePasta in listOf("lasagna_sheets", "ziti") -> 200f // Baked dishes need higher temp
            else -> 180f // Default pasta cooking temp
        }
    }

    private fun applyOptionalIngredientBonuses(baseEffect: DishEffect): DishEffect {
        val recipe = currentRecipe ?: return baseEffect
        val ingredientIds = currentIngredients.map { it.id }

        var bonusEffect = baseEffect

        // Apply small bonuses for each optional ingredient included
        recipe.optionalIngredients.forEach { optionalId ->
            if (optionalId in ingredientIds) {
                val ingredient = RecipeDataSource.getIngredient(optionalId)
                ingredient?.let {
                    // Each optional ingredient adds a small boost based on its type
                    val smallBoost = when (it.category) {
                        IngredientCategory.CHEESE -> 0.02f // 2% boost
                        IngredientCategory.HERBS -> 0.03f
                        IngredientCategory.EXTRAS -> 0.02f
                        else -> 0.01f
                    }

                    // Apply a small general boost
                    bonusEffect = bonusEffect.copy(
                        freshnessRestore = (bonusEffect.freshnessRestore + smallBoost).coerceIn(0f, 1f)
                    )
                }
            }
        }

        return bonusEffect
    }

    private fun resetSession() {
        currentRecipe = null
        currentIngredients = emptyList()
        timingScore = 0
        temperatureScore = 0
        temperatureReadings.clear()
        isSessionActive = false
        targetTiming = 0f
        targetTemperature = 0f
        temperatureGreenZone = 0f..0f
    }
}

/**
 * Extension function to create a quick cooking session for testing.
 */
fun CookingEngine.quickCook(recipeId: String, ingredientIds: List<String>): CookingResult? {
    val recipe = RecipeDataSource.getRecipe(recipeId) ?: return null
    val ingredients = ingredientIds.mapNotNull { RecipeDataSource.getIngredient(it) }

    if (!startCooking(recipe, ingredients)) return null

    // Simulate average player performance
    processTimingInput(getTimingTarget() + ((-10..10).random() / 100f))

    repeat(getRequiredTemperatureReadings()) {
        val variation = (-15..15).random()
        processTemperatureInput(getTargetTemperature() + variation)
    }

    return completeCooking()
}
