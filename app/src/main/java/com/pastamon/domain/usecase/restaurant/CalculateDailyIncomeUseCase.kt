package com.pastamon.domain.usecase.restaurant

import com.pastamon.domain.model.restaurant.FacilityType
import com.pastamon.domain.model.restaurant.Restaurant
import com.pastamon.domain.model.restaurant.StaffRole
import javax.inject.Inject

class CalculateDailyIncomeUseCase @Inject constructor() {

    companion object {
        private const val BASE_INCOME_PER_CUSTOMER = 10
        private const val REPUTATION_MULTIPLIER_MAX = 2.0
        private const val MASCOT_POPULARITY_BONUS = 0.15

        private val LOCATION_TRAFFIC = mapOf(
            "downtown" to 1.5,
            "city center" to 1.5,
            "mall" to 1.4,
            "suburban" to 1.0,
            "residential" to 0.9,
            "rural" to 0.7,
            "countryside" to 0.6
        )
    }

    operator fun invoke(restaurant: Restaurant): Int {
        val baseIncome = calculateBaseIncome(restaurant)
        val staffBonus = calculateStaffSkillBonus(restaurant)
        val reputationMultiplier = calculateReputationMultiplier(restaurant.reputation)
        val mascotBonus = calculateMascotPopularityBonus(restaurant.mascot)
        val locationMultiplier = getLocationFootTraffic(restaurant.location)

        val totalIncome = baseIncome *
            (1 + staffBonus) *
            reputationMultiplier *
            (1 + mascotBonus) *
            locationMultiplier

        return totalIncome.toInt()
    }

    private fun calculateBaseIncome(restaurant: Restaurant): Int {
        val availableDishes = restaurant.menu.dishes.filter { it.isAvailable }
        if (availableDishes.isEmpty()) return 0

        val customerCount = estimateCustomerCount(restaurant)
        val averagePrice = availableDishes.map { it.price }.average()

        return (customerCount * averagePrice).toInt()
    }

    private fun estimateCustomerCount(restaurant: Restaurant): Int {
        val diningRoom = restaurant.facilities.find { it.type == FacilityType.DINING_ROOM }
        val baseCapacity = diningRoom?.capacity ?: 20

        // Reputation affects how full the restaurant gets
        val occupancyRate = 0.3 + (restaurant.reputation / 1000.0) * 0.5

        // Level bonus
        val levelBonus = restaurant.level * 2

        return ((baseCapacity * occupancyRate) + levelBonus).toInt()
    }

    private fun calculateStaffSkillBonus(restaurant: Restaurant): Double {
        // Chef skill directly affects food quality and customer satisfaction
        val chefBonus = restaurant.staff
            .filter { it.role == StaffRole.CHEF }
            .map { it.skill }
            .average()
            .takeIf { !it.isNaN() }
            ?.let { it / 100.0 * 0.3 } ?: 0.0

        // Waiter skill affects service and tips
        val waiterBonus = restaurant.staff
            .filter { it.role == StaffRole.WAITER }
            .map { it.skill }
            .average()
            .takeIf { !it.isNaN() }
            ?.let { it / 100.0 * 0.2 } ?: 0.0

        // Manager provides overall efficiency bonus
        val managerBonus = restaurant.staff
            .filter { it.role == StaffRole.MANAGER }
            .maxOfOrNull { it.skill }
            ?.let { it / 100.0 * 0.15 } ?: 0.0

        return chefBonus + waiterBonus + managerBonus
    }

    private fun calculateReputationMultiplier(reputation: Int): Double {
        // Linear scale from 1.0 (0 reputation) to 2.0 (1000 reputation)
        return 1.0 + (reputation / 1000.0) * (REPUTATION_MULTIPLIER_MAX - 1.0)
    }

    private fun calculateMascotPopularityBonus(mascotId: Long?): Double {
        // Having a mascot Pastamon attracts more customers
        return if (mascotId != null) MASCOT_POPULARITY_BONUS else 0.0
    }

    private fun getLocationFootTraffic(location: String): Double {
        return LOCATION_TRAFFIC[location.lowercase()] ?: 1.0
    }
}
