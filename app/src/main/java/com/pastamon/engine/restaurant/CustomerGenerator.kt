package com.pastamon.engine.restaurant

import com.pastamon.domain.model.restaurant.CustomerEvent
import com.pastamon.domain.model.restaurant.FacilityType
import com.pastamon.domain.model.restaurant.Restaurant
import com.pastamon.domain.model.restaurant.StaffRole
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

@Singleton
class CustomerGenerator @Inject constructor() {

    companion object {
        private const val BASE_CUSTOMER_COUNT = 10
        private const val REPUTATION_CUSTOMER_FACTOR = 0.05
        private const val FOOD_CRITIC_CHANCE = 0.05
        private const val SABOTAGE_CHANCE = 0.02
        private const val LEGENDARY_CHEF_CHANCE = 0.01

        private val LEGENDARY_RECIPES = listOf(
            "Dragon Flame Steak",
            "Phoenix Feather Soup",
            "Unicorn Dust Cake",
            "Kraken Ink Pasta",
            "Fairy Garden Salad"
        )
    }

    fun generateEvents(restaurant: Restaurant): List<CustomerEvent> {
        val events = mutableListOf<CustomerEvent>()

        // Generate regular customers based on time and reputation
        val customerCount = calculateCustomerCount(restaurant)
        repeat(customerCount) {
            val satisfaction = calculateCustomerSatisfaction(restaurant)
            events.add(CustomerEvent.RegularCustomer(satisfaction))
        }

        // Generate special events
        generateSpecialEvents(restaurant, events)

        return events
    }

    private fun calculateCustomerCount(restaurant: Restaurant): Int {
        val diningRoom = restaurant.facilities.find { it.type == FacilityType.DINING_ROOM }
        val capacity = diningRoom?.capacity ?: 20

        val reputationBonus = (restaurant.reputation * REPUTATION_CUSTOMER_FACTOR).toInt()
        val levelBonus = restaurant.level * 2

        val baseCount = BASE_CUSTOMER_COUNT + reputationBonus + levelBonus

        // Random variation of +/- 20%
        val variation = (baseCount * 0.2 * (Random.nextDouble() * 2 - 1)).toInt()

        if (capacity <= 0) return 0
        return (baseCount + variation).coerceIn(1, capacity)
    }

    fun calculateCustomerSatisfaction(restaurant: Restaurant): Int {
        var satisfaction = 50 // Base satisfaction

        // Staff skill contribution
        val chefSkill = restaurant.staff
            .filter { it.role == StaffRole.CHEF }
            .map { it.skill }
            .average()
            .takeIf { !it.isNaN() } ?: 30.0

        val waiterSkill = restaurant.staff
            .filter { it.role == StaffRole.WAITER }
            .map { it.skill }
            .average()
            .takeIf { !it.isNaN() } ?: 30.0

        satisfaction += (chefSkill * 0.3).toInt()
        satisfaction += (waiterSkill * 0.15).toInt()

        // Menu variety bonus
        val availableDishes = restaurant.menu.dishes.count { it.isAvailable }
        satisfaction += (availableDishes * 2).coerceAtMost(15)

        // Facility level bonus
        val kitchenLevel = restaurant.facilities
            .find { it.type == FacilityType.KITCHEN }?.level ?: 1
        satisfaction += kitchenLevel * 2

        // Mascot presence bonus
        if (restaurant.mascot != null) {
            satisfaction += 10
        }

        // Random variation
        val variation = Random.nextInt(-10, 11)
        satisfaction += variation

        return satisfaction.coerceIn(0, 100)
    }

    private fun generateSpecialEvents(restaurant: Restaurant, events: MutableList<CustomerEvent>) {
        // Food Critic
        if (Random.nextDouble() < FOOD_CRITIC_CHANCE * (1 + restaurant.reputation / 500.0)) {
            val rating = calculateCriticRating(restaurant)
            val bonus = calculateCriticBonus(rating)
            events.add(CustomerEvent.FoodCritic(rating, bonus))
        }

        // Team Overcooked Sabotage (higher chance at high reputation)
        if (Random.nextDouble() < SABOTAGE_CHANCE * (1 + restaurant.reputation / 1000.0)) {
            events.add(CustomerEvent.TeamOvercookedSabotage)
        }

        // Legendary Chef Visit (very rare)
        if (Random.nextDouble() < LEGENDARY_CHEF_CHANCE) {
            val recipe = LEGENDARY_RECIPES.random()
            events.add(CustomerEvent.LegendaryChefVisit(recipe))
        }
    }

    private fun calculateCriticRating(restaurant: Restaurant): Int {
        var rating = 5 // Base rating out of 10

        // Reputation influence
        rating += (restaurant.reputation / 200).coerceAtMost(2)

        // Chef skill influence
        val avgChefSkill = restaurant.staff
            .filter { it.role == StaffRole.CHEF }
            .map { it.skill }
            .average()
            .takeIf { !it.isNaN() } ?: 30.0
        rating += (avgChefSkill / 40).toInt()

        // Random factor
        rating += Random.nextInt(-2, 3)

        return rating.coerceIn(1, 10)
    }

    private fun calculateCriticBonus(rating: Int): Int {
        return when {
            rating >= 9 -> 100
            rating >= 7 -> 50
            rating >= 5 -> 20
            else -> 0
        }
    }

    fun generateCustomersForTimeSlot(
        restaurant: Restaurant,
        timeSlot: TimeSlot
    ): List<CustomerEvent.RegularCustomer> {
        val baseMultiplier = when (timeSlot) {
            TimeSlot.BREAKFAST -> 0.6
            TimeSlot.LUNCH -> 1.0
            TimeSlot.DINNER -> 1.2
            TimeSlot.LATE_NIGHT -> 0.3
        }

        val customerCount = (calculateCustomerCount(restaurant) * baseMultiplier).toInt()

        return List(customerCount) {
            CustomerEvent.RegularCustomer(calculateCustomerSatisfaction(restaurant))
        }
    }
}

enum class TimeSlot {
    BREAKFAST,
    LUNCH,
    DINNER,
    LATE_NIGHT
}
