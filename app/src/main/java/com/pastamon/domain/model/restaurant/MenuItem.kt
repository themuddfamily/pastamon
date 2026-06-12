package com.pastamon.domain.model.restaurant

data class MenuItem(
    val recipeId: String,
    val price: Int,
    val isAvailable: Boolean
)
