package com.pastamon.domain.model.player

data class Inventory(
    val items: Map<String, Int> = emptyMap(),
    val ingredients: Map<String, Int> = emptyMap(),
    val lunchBox: List<String> = emptyList(), // Dish IDs, max 10
    val keyItems: Set<String> = emptySet()
) {
    fun getItemCount(itemId: String): Int = items[itemId] ?: 0
    fun getIngredientCount(ingredientId: String): Int = ingredients[ingredientId] ?: 0
    fun hasKeyItem(keyItemId: String): Boolean = keyItemId in keyItems
}
