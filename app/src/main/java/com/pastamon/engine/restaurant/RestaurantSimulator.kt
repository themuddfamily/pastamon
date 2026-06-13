package com.pastamon.engine.restaurant

import com.pastamon.domain.model.restaurant.CustomerEvent
import com.pastamon.domain.model.restaurant.Restaurant
import com.pastamon.domain.usecase.restaurant.CalculateDailyIncomeUseCase
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RestaurantSimulator @Inject constructor(
    private val customerGenerator: CustomerGenerator,
    private val calculateDailyIncome: CalculateDailyIncomeUseCase
) {
    companion object {
        private const val SABOTAGE_INCOME_PENALTY = 0.5
        private const val MASCOT_EXP_PER_CUSTOMER = 5
    }

    fun generateCustomerEvents(restaurant: Restaurant): List<CustomerEvent> {
        return customerGenerator.generateEvents(restaurant)
    }

    fun processSabotageEvent(restaurant: Restaurant, event: CustomerEvent.TeamOvercookedSabotage): Restaurant {
        val reducedReputation = (restaurant.reputation * (1 - SABOTAGE_INCOME_PENALTY * 0.2)).toInt()
            .coerceIn(0, 1000)

        return restaurant.copy(reputation = reducedReputation)
    }

    fun awardReputationPoints(restaurant: Restaurant, events: List<CustomerEvent>): Restaurant {
        var reputationChange = 0

        events.forEach { event ->
            reputationChange += when (event) {
                is CustomerEvent.RegularCustomer -> {
                    when {
                        event.satisfaction >= 80 -> 2
                        event.satisfaction >= 50 -> 1
                        event.satisfaction < 30 -> -2
                        else -> 0
                    }
                }
                is CustomerEvent.FoodCritic -> {
                    when {
                        event.rating >= 8 -> event.bonus + 10
                        event.rating >= 5 -> event.bonus
                        else -> -15
                    }
                }
                is CustomerEvent.TeamOvercookedSabotage -> -20
                is CustomerEvent.LegendaryChefVisit -> 50
            }
        }

        val newReputation = (restaurant.reputation + reputationChange).coerceIn(0, 1000)
        return restaurant.copy(reputation = newReputation)
    }

    fun calculateMascotExpGain(restaurant: Restaurant, customerCount: Int): Int {
        return if (restaurant.mascot != null) {
            customerCount * MASCOT_EXP_PER_CUSTOMER
        } else {
            0
        }
    }

    fun simulateDay(restaurant: Restaurant): DaySimulationResult {
        val events = generateCustomerEvents(restaurant)
        val income = calculateDailyIncome(restaurant)

        var updatedRestaurant = awardReputationPoints(restaurant, events)

        val sabotageEvents = events.filterIsInstance<CustomerEvent.TeamOvercookedSabotage>()
        sabotageEvents.forEach { sabotage ->
            updatedRestaurant = processSabotageEvent(updatedRestaurant, sabotage)
        }

        val customerCount = events.count { it is CustomerEvent.RegularCustomer }
        val mascotExp = calculateMascotExpGain(restaurant, customerCount)

        val adjustedIncome = if (sabotageEvents.isNotEmpty()) {
            (income * SABOTAGE_INCOME_PENALTY).toInt()
        } else {
            income
        }

        val recipeRewards = events
            .filterIsInstance<CustomerEvent.LegendaryChefVisit>()
            .map { it.recipeReward }

        return DaySimulationResult(
            income = adjustedIncome,
            events = events,
            reputationChange = updatedRestaurant.reputation - restaurant.reputation,
            mascotExpGain = mascotExp,
            recipeRewards = recipeRewards,
            updatedRestaurant = updatedRestaurant
        )
    }
}

data class DaySimulationResult(
    val income: Int,
    val events: List<CustomerEvent>,
    val reputationChange: Int,
    val mascotExpGain: Int,
    val recipeRewards: List<String>,
    val updatedRestaurant: Restaurant
)
