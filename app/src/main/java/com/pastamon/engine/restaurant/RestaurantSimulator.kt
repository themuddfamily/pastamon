package com.pastamon.engine.restaurant

import com.pastamon.domain.model.restaurant.CustomerEvent
import com.pastamon.domain.model.restaurant.FacilityType
import com.pastamon.domain.model.restaurant.Restaurant
import com.pastamon.domain.model.restaurant.StaffRole
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class RestaurantSimulator @Inject constructor(
    private val customerGenerator: CustomerGenerator
) {
    companion object {
        private const val BASE_INCOME_PER_DISH = 10
        private const val REPUTATION_MULTIPLIER_MAX = 2.0
        private const val MASCOT_POPULARITY_BONUS = 0.15
        private const val LOCATION_TRAFFIC_MULTIPLIER = 1.5
        private const val SABOTAGE_INCOME_PENALTY = 0.5
        private const val MASCOT_EXP_PER_CUSTOMER = 5
    }

    fun calculateDailyIncome(restaurant: Restaurant): Int {
        val menuIncome = calculateMenuIncome(restaurant)
        val staffBonus = calculateStaffBonus(restaurant)
        val reputationMultiplier = calculateReputationMultiplier(restaurant.reputation)
        val mascotBonus = if (restaurant.mascot != null) MASCOT_POPULARITY_BONUS else 0.0
        val locationMultiplier = getLocationTrafficMultiplier(restaurant.location)

        val baseIncome = menuIncome * (1 + staffBonus)
        val totalIncome = baseIncome * reputationMultiplier * (1 + mascotBonus) * locationMultiplier

        return totalIncome.toInt()
    }

    private fun calculateMenuIncome(restaurant: Restaurant): Int {
        val availableDishes = restaurant.menu.dishes.filter { it.isAvailable }

        if (availableDishes.isEmpty()) {
            // No dishes available (all disabled or sold out) - earn nothing.
            // Surface this explicitly instead of hiding it behind a coerceAtLeast(1) divide.
            println("RestaurantSimulator: no available dishes for '${restaurant.name}' - income is 0")
            return 0
        }

        val customerCount = estimateCustomerCount(restaurant)

        return availableDishes.sumOf { dish ->
            val ordersForDish = customerCount / availableDishes.size
            dish.price * ordersForDish
        }
    }

    private fun estimateCustomerCount(restaurant: Restaurant): Int {
        val diningRoom = restaurant.facilities.find { it.type == FacilityType.DINING_ROOM }
        val baseCapacity = diningRoom?.capacity ?: 20
        val reputationFactor = restaurant.reputation / 1000.0

        return (baseCapacity * (0.5 + reputationFactor * 0.5)).toInt()
    }

    private fun calculateStaffBonus(restaurant: Restaurant): Double {
        val chefSkillAvg = restaurant.staff
            .filter { it.role == StaffRole.CHEF }
            .map { it.skill }
            .average()
            .takeIf { !it.isNaN() } ?: 0.0

        val waiterSkillAvg = restaurant.staff
            .filter { it.role == StaffRole.WAITER }
            .map { it.skill }
            .average()
            .takeIf { !it.isNaN() } ?: 0.0

        val managerBonus = restaurant.staff
            .filter { it.role == StaffRole.MANAGER }
            .maxOfOrNull { it.skill }?.let { it / 100.0 * 0.2 } ?: 0.0

        return (chefSkillAvg / 100.0 * 0.3) + (waiterSkillAvg / 100.0 * 0.2) + managerBonus
    }

    private fun calculateReputationMultiplier(reputation: Int): Double {
        return 1.0 + (reputation / 1000.0) * (REPUTATION_MULTIPLIER_MAX - 1.0)
    }

    private fun getLocationTrafficMultiplier(location: String): Double {
        return when (location.lowercase()) {
            "downtown", "city center" -> LOCATION_TRAFFIC_MULTIPLIER
            "suburban", "residential" -> 1.0
            "rural", "countryside" -> 0.7
            else -> 1.0
        }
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
