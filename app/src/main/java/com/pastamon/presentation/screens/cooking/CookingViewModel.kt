package com.pastamon.presentation.screens.cooking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pastamon.domain.model.cooking.CookingResult
import com.pastamon.domain.model.cooking.Dish
import com.pastamon.domain.model.cooking.DishQuality
import com.pastamon.domain.model.cooking.Ingredient
import com.pastamon.domain.model.cooking.IngredientCategory
import com.pastamon.domain.model.cooking.Recipe
import com.pastamon.domain.repository.CookingRepository
import com.pastamon.engine.cooking.CookingEngine
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Recipe category filter options.
 */
enum class RecipeCategory {
    ALL,
    PASTA,
    SAUCE,
    MAIN,
    DESSERT
}

/**
 * UI State for the cooking screens.
 */
data class CookingUiState(
    val discoveredRecipes: List<Recipe> = emptyList(),
    val ingredients: Map<String, Int> = emptyMap(),
    val ingredientDetails: Map<String, Ingredient> = emptyMap(),
    val selectedRecipe: Recipe? = null,
    val selectedCategory: RecipeCategory = RecipeCategory.ALL,
    val isMinigameActive: Boolean = false,
    val timingScore: Int = 0,
    val temperatureScore: Int = 0,
    val currentTemperature: Float = 50f,
    val optimalTempRange: ClosedFloatingPointRange<Float> = 40f..60f,
    val targetTemperature: Float = 50f,
    val timingBarPosition: Float = 0f,
    val greenZoneStart: Float = 0.4f,
    val greenZoneEnd: Float = 0.6f,
    val cookingProgress: Float = 0f,
    val lunchBox: List<Dish> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val cookingResult: CookingResult? = null,
    val showRecipeBook: Boolean = false,
    val timingTapCount: Int = 0,
    val maxTimingTaps: Int = 5,
    val temperatureReadings: Int = 0,
    val maxTemperatureReadings: Int = 5,
    val isTimingPhase: Boolean = true,
    val lastTimingScore: Int = 0,
    val lastTemperatureScore: Int = 0
)

/**
 * ViewModel for the cooking system.
 * Manages recipe selection, ingredient inventory, cooking minigame, and lunch box.
 */
@HiltViewModel
class CookingViewModel @Inject constructor(
    private val cookingRepository: CookingRepository,
    private val cookingEngine: CookingEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(CookingUiState())
    val uiState: StateFlow<CookingUiState> = _uiState.asStateFlow()

    private var timingAnimationJob: Job? = null
    private var temperatureDecayJob: Job? = null

    init {
        loadInitialData()
    }

    /**
     * Loads recipes, ingredients, and lunch box from the repository.
     */
    private fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Load discovered recipes
            cookingRepository.getDiscoveredRecipes().collect { recipes ->
                _uiState.update { it.copy(discoveredRecipes = recipes) }
            }
        }

        viewModelScope.launch {
            // Load ingredients
            cookingRepository.getIngredients().collect { ingredientMap ->
                val ingredientIds = ingredientMap.keys.associate { it.id to ingredientMap[it]!! }
                val ingredientDetails = ingredientMap.keys.associate { it.id to it }
                _uiState.update {
                    it.copy(
                        ingredients = ingredientIds,
                        ingredientDetails = ingredientDetails,
                        isLoading = false
                    )
                }
            }
        }

        viewModelScope.launch {
            // Load lunch box
            cookingRepository.getLunchBox().collect { dishes ->
                _uiState.update { it.copy(lunchBox = dishes) }
            }
        }
    }

    // ==================== Recipe Selection ====================

    /**
     * Selects a recipe for cooking.
     */
    fun selectRecipe(recipeId: String) {
        val recipe = _uiState.value.discoveredRecipes.find { it.id == recipeId }
        _uiState.update { it.copy(selectedRecipe = recipe) }
    }

    /**
     * Clears the selected recipe.
     */
    fun clearSelectedRecipe() {
        _uiState.update { it.copy(selectedRecipe = null) }
    }

    /**
     * Filters recipes by category.
     */
    fun setRecipeCategory(category: RecipeCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    /**
     * Gets filtered recipes based on selected category.
     */
    fun getFilteredRecipes(): List<Recipe> {
        val state = _uiState.value
        return when (state.selectedCategory) {
            RecipeCategory.ALL -> state.discoveredRecipes
            RecipeCategory.PASTA -> state.discoveredRecipes.filter {
                it.basePasta.contains("spaghetti") ||
                it.basePasta.contains("penne") ||
                it.basePasta.contains("rigatoni") ||
                it.basePasta.contains("linguine") ||
                it.basePasta.contains("fettuccine")
            }
            RecipeCategory.SAUCE -> state.discoveredRecipes.filter {
                it.requiredIngredients.any { ing ->
                    ing.contains("tomato") || ing.contains("cream") || ing.contains("pesto")
                }
            }
            RecipeCategory.MAIN -> state.discoveredRecipes.filter {
                it.requiredIngredients.any { ing ->
                    ing.contains("meat") || ing.contains("chicken") || ing.contains("seafood")
                }
            }
            RecipeCategory.DESSERT -> state.discoveredRecipes.filter {
                it.name.contains("Sweet", ignoreCase = true) ||
                it.name.contains("Dessert", ignoreCase = true)
            }
        }
    }

    /**
     * Checks if the player has all required ingredients for a recipe.
     */
    fun hasIngredientsForRecipe(recipe: Recipe): Boolean {
        val ingredients = _uiState.value.ingredients
        return recipe.allRequiredIngredients.all { ingredientId ->
            (ingredients[ingredientId] ?: 0) >= 1
        }
    }

    /**
     * Shows or hides the recipe book.
     */
    fun toggleRecipeBook(show: Boolean) {
        _uiState.update { it.copy(showRecipeBook = show) }
    }

    // ==================== Cooking Minigame ====================

    /**
     * Starts the cooking minigame for the selected recipe.
     */
    fun startCooking() {
        val recipe = _uiState.value.selectedRecipe ?: return
        val ingredients = _uiState.value.ingredientDetails

        // Collect the ingredients needed
        val recipeIngredients = recipe.allRequiredIngredients.mapNotNull { ingredients[it] }

        if (!cookingEngine.startCooking(recipe, recipeIngredients)) {
            _uiState.update { it.copy(errorMessage = "Missing required ingredients!") }
            return
        }

        // Set up the minigame state
        val targetTemp = cookingEngine.getTargetTemperature()
        val greenZone = cookingEngine.getTemperatureGreenZone()
        val timingTarget = cookingEngine.getTimingTarget()
        val timingWindow = cookingEngine.getTimingWindow()

        _uiState.update {
            it.copy(
                isMinigameActive = true,
                timingScore = 0,
                temperatureScore = 0,
                currentTemperature = targetTemp,
                targetTemperature = targetTemp,
                optimalTempRange = greenZone,
                timingBarPosition = 0f,
                greenZoneStart = timingTarget - timingWindow,
                greenZoneEnd = timingTarget + timingWindow,
                cookingProgress = 0f,
                timingTapCount = 0,
                temperatureReadings = 0,
                isTimingPhase = true,
                lastTimingScore = 0,
                lastTemperatureScore = 0,
                errorMessage = null
            )
        }

        // Start the timing bar animation
        startTimingBarAnimation()
    }

    /**
     * Starts the timing bar animation that moves back and forth.
     */
    private fun startTimingBarAnimation() {
        timingAnimationJob?.cancel()
        timingAnimationJob = viewModelScope.launch {
            var position = 0f
            var direction = 1f
            val speed = 0.015f // Adjust for difficulty

            while (_uiState.value.isMinigameActive && _uiState.value.isTimingPhase) {
                position += speed * direction

                if (position >= 1f) {
                    position = 1f
                    direction = -1f
                } else if (position <= 0f) {
                    position = 0f
                    direction = 1f
                }

                _uiState.update { it.copy(timingBarPosition = position) }
                delay(16) // ~60 FPS
            }
        }
    }

    /**
     * Starts the temperature decay/drift simulation.
     */
    private fun startTemperatureSimulation() {
        temperatureDecayJob?.cancel()
        temperatureDecayJob = viewModelScope.launch {
            while (_uiState.value.isMinigameActive && !_uiState.value.isTimingPhase) {
                val state = _uiState.value
                val target = state.targetTemperature

                // Temperature naturally drifts away from optimal
                val drift = (-2f..2f).random()
                val newTemp = (state.currentTemperature + drift).coerceIn(0f, 200f)

                _uiState.update { it.copy(currentTemperature = newTemp) }

                // Record temperature reading periodically
                if (state.temperatureReadings < state.maxTemperatureReadings) {
                    delay(1500) // Check every 1.5 seconds
                    recordTemperatureReading()
                } else {
                    break
                }
            }
        }
    }

    /**
     * Records the current temperature as a reading.
     */
    private fun recordTemperatureReading() {
        val state = _uiState.value
        if (state.temperatureReadings >= state.maxTemperatureReadings) return

        val score = cookingEngine.processTemperatureInput(state.currentTemperature)

        _uiState.update {
            it.copy(
                temperatureReadings = it.temperatureReadings + 1,
                temperatureScore = score,
                lastTemperatureScore = score,
                cookingProgress = calculateProgress(
                    it.timingTapCount,
                    it.maxTimingTaps,
                    it.temperatureReadings + 1,
                    it.maxTemperatureReadings
                )
            )
        }

        // Check if cooking is complete
        if (_uiState.value.temperatureReadings >= _uiState.value.maxTemperatureReadings) {
            completeCooking()
        }
    }

    /**
     * Handles the timing tap input from the player.
     */
    fun onTimingTap() {
        val state = _uiState.value
        if (!state.isMinigameActive || !state.isTimingPhase) return
        if (state.timingTapCount >= state.maxTimingTaps) return

        // Process the timing input
        val score = cookingEngine.processTimingInput(state.timingBarPosition)

        _uiState.update {
            it.copy(
                timingTapCount = it.timingTapCount + 1,
                timingScore = score,
                lastTimingScore = score,
                cookingProgress = calculateProgress(
                    it.timingTapCount + 1,
                    it.maxTimingTaps,
                    it.temperatureReadings,
                    it.maxTemperatureReadings
                )
            )
        }

        // Check if timing phase is complete
        if (_uiState.value.timingTapCount >= _uiState.value.maxTimingTaps) {
            // Switch to temperature phase
            timingAnimationJob?.cancel()
            _uiState.update { it.copy(isTimingPhase = false) }
            startTemperatureSimulation()
        }
    }

    /**
     * Increases the temperature.
     */
    fun onTemperatureUp() {
        if (!_uiState.value.isMinigameActive || _uiState.value.isTimingPhase) return

        _uiState.update {
            it.copy(currentTemperature = (it.currentTemperature + 5f).coerceAtMost(200f))
        }
    }

    /**
     * Decreases the temperature.
     */
    fun onTemperatureDown() {
        if (!_uiState.value.isMinigameActive || _uiState.value.isTimingPhase) return

        _uiState.update {
            it.copy(currentTemperature = (it.currentTemperature - 5f).coerceAtLeast(0f))
        }
    }

    /**
     * Calculates the overall cooking progress.
     */
    private fun calculateProgress(
        timingDone: Int,
        maxTiming: Int,
        tempDone: Int,
        maxTemp: Int
    ): Float {
        val timingProgress = timingDone.toFloat() / maxTiming * 0.5f
        val tempProgress = tempDone.toFloat() / maxTemp * 0.5f
        return timingProgress + tempProgress
    }

    /**
     * Completes the cooking and calculates the final result.
     */
    private fun completeCooking() {
        viewModelScope.launch {
            try {
                val result = cookingEngine.completeCooking()

                // Use the ingredients
                val recipe = _uiState.value.selectedRecipe
                if (recipe != null) {
                    val ingredientsToUse = recipe.allRequiredIngredients.map { it to 1 }
                    cookingRepository.useIngredients(ingredientsToUse)
                }

                // Save the dish to the lunch box
                cookingRepository.saveCookedDish(result.dish)

                _uiState.update {
                    it.copy(
                        isMinigameActive = false,
                        cookingResult = result,
                        cookingProgress = 1f
                    )
                }

                // Clean up
                timingAnimationJob?.cancel()
                temperatureDecayJob?.cancel()

            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isMinigameActive = false,
                        errorMessage = "Cooking failed: ${e.message}"
                    )
                }
            }
        }
    }

    /**
     * Calculates and returns the final cooking result.
     */
    fun completeCookingManually(): CookingResult? {
        return try {
            cookingEngine.completeCooking()
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Cancels the current cooking session.
     */
    fun cancelCooking() {
        cookingEngine.cancelCooking()
        timingAnimationJob?.cancel()
        temperatureDecayJob?.cancel()

        _uiState.update {
            it.copy(
                isMinigameActive = false,
                timingScore = 0,
                temperatureScore = 0,
                cookingProgress = 0f
            )
        }
    }

    /**
     * Clears the cooking result after viewing.
     */
    fun clearCookingResult() {
        _uiState.update { it.copy(cookingResult = null) }
    }

    /**
     * Clears error message.
     */
    fun clearError() {
        _uiState.update { it.copy(errorMessage = null) }
    }

    // ==================== Lunch Box ====================

    /**
     * Removes a dish from the lunch box (consumed or discarded).
     */
    fun removeDishFromLunchBox(recipeId: String) {
        viewModelScope.launch {
            // In a real implementation, this would call the repository
            // For now, we just update the UI state
            _uiState.update {
                it.copy(lunchBox = it.lunchBox.filter { dish -> dish.recipeId != recipeId })
            }
        }
    }

    /**
     * Gets ingredient details by ID.
     */
    fun getIngredientName(ingredientId: String): String {
        return _uiState.value.ingredientDetails[ingredientId]?.name ?: ingredientId
    }

    /**
     * Gets the quality color for a dish quality level.
     */
    fun getQualityColor(quality: DishQuality): Long {
        return when (quality) {
            DishQuality.FAILED -> 0xFF666666
            DishQuality.EDIBLE -> 0xFF8B4513
            DishQuality.GOOD -> 0xFF228B22
            DishQuality.EXCELLENT -> 0xFF4169E1
            DishQuality.MASTERPIECE -> 0xFFFFD700
        }
    }

    override fun onCleared() {
        super.onCleared()
        timingAnimationJob?.cancel()
        temperatureDecayJob?.cancel()
        cookingEngine.cancelCooking()
    }

    /**
     * Extension to get random float in range.
     */
    private fun ClosedFloatingPointRange<Float>.random(): Float {
        return start + (Math.random() * (endInclusive - start)).toFloat()
    }
}
