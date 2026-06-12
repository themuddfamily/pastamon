package com.pastamon.domain.model.restaurant

data class Menu(
    val dishes: List<MenuItem>,
    val maxDishes: Int // based on facility level
) {
    init {
        require(dishes.size <= maxDishes) { "Menu cannot exceed $maxDishes dishes" }
    }
}
