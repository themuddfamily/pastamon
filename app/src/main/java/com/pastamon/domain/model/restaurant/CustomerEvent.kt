package com.pastamon.domain.model.restaurant

sealed class CustomerEvent {
    data class RegularCustomer(val satisfaction: Int) : CustomerEvent()
    data class FoodCritic(val rating: Int, val bonus: Int) : CustomerEvent()
    data object TeamOvercookedSabotage : CustomerEvent()
    data class LegendaryChefVisit(val recipeReward: String) : CustomerEvent()
}
