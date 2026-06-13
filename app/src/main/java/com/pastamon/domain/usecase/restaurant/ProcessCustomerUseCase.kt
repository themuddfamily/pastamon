package com.pastamon.domain.usecase.restaurant

import com.pastamon.domain.model.restaurant.MenuItem
import com.pastamon.domain.model.restaurant.Restaurant
import com.pastamon.domain.model.restaurant.StaffRole
import javax.inject.Inject
import kotlin.random.Random

class ProcessCustomerUseCase @Inject constructor() {

    companion object {
        private const val BASE_SATISFACTION = 50
        private const val CHEF_SKILL_WEIGHT = 0.3
        private const val WAITER_SKILL_WEIGHT = 0.15
        private const val MENU_VARIETY_BONUS = 2
        private const val MENU_VARIETY_MAX_BONUS = 15
        private const val MASCOT_SATISFACTION_BONUS = 10
        private const val SATISFACTION_RANDOM_VARIANCE = 10

        private const val HIGH_SATISFACTION_THRESHOLD = 80
        private const val MEDIUM_SATISFACTION_THRESHOLD = 50
        private const val LOW_SATISFACTION_THRESHOLD = 30

        private const val HIGH_SATISFACTION_REP_GAIN = 2
        private const val MEDIUM_SATISFACTION_REP_GAIN = 1
        private const val LOW_SATISFACTION_REP_LOSS = -2
    }

    operator fun invoke(restaurant: Restaurant): CustomerVisitResult {
        // Select random dish from available menu
        val availableDishes = restaurant.menu.dishes.filter { it.isAvailable }

        if (availableDishes.isEmpty()) {
            return CustomerVisitResult(
                orderedDish = null,
                satisfaction = 0,
                reputationChange = -5,
                revenue = 0,
                feedback = "Customer left - no dishes available!"
            )
        }

        val orderedDish = availableDishes.random()

        // Calculate satisfaction
        val satisfaction = calculateSatisfaction(restaurant, orderedDish)

        // Update reputation based on satisfaction
        val reputationChange = calculateReputationChange(satisfaction)

        // Calculate revenue (dish price)
        val revenue = orderedDish.price

        // Generate feedback
        val feedback = generateFeedback(satisfaction, orderedDish)

        return CustomerVisitResult(
            orderedDish = orderedDish,
            satisfaction = satisfaction,
            reputationChange = reputationChange,
            revenue = revenue,
            feedback = feedback
        )
    }

    private fun calculateSatisfaction(restaurant: Restaurant, orderedDish: MenuItem): Int {
        var satisfaction = BASE_SATISFACTION

        // Chef skill contribution - check if chef has specialty for this dish
        val chefs = restaurant.staff.filter { it.role == StaffRole.CHEF }
        val chefSkill = if (chefs.isNotEmpty()) {
            // Check if any chef specializes in this dish type
            val specialistChef = chefs.find { chef ->
                chef.specialties.any { specialty ->
                    orderedDish.recipeId.contains(specialty, ignoreCase = true)
                }
            }

            if (specialistChef != null) {
                // Specialist gets 20% bonus
                specialistChef.skill * 1.2
            } else {
                chefs.map { it.skill }.average()
            }
        } else {
            30.0 // Baseline if no chef
        }
        satisfaction += (chefSkill * CHEF_SKILL_WEIGHT).toInt()

        // Waiter skill contribution
        val waiterSkill = restaurant.staff
            .filter { it.role == StaffRole.WAITER }
            .map { it.skill }
            .average()
            .takeIf { !it.isNaN() } ?: 30.0
        satisfaction += (waiterSkill * WAITER_SKILL_WEIGHT).toInt()

        // Menu variety bonus - more options generally means better experience
        val availableDishes = restaurant.menu.dishes.count { it.isAvailable }
        satisfaction += (availableDishes * MENU_VARIETY_BONUS).coerceAtMost(MENU_VARIETY_MAX_BONUS)

        // Mascot presence bonus - customers love mascots
        if (restaurant.mascot != null) {
            satisfaction += MASCOT_SATISFACTION_BONUS
        }

        // Restaurant level bonus
        satisfaction += restaurant.level

        // Random variation to simulate real-world unpredictability
        val randomVariance = Random.nextInt(
            -SATISFACTION_RANDOM_VARIANCE,
            SATISFACTION_RANDOM_VARIANCE + 1
        )
        satisfaction += randomVariance

        return satisfaction.coerceIn(0, 100)
    }

    private fun calculateReputationChange(satisfaction: Int): Int {
        return when {
            satisfaction >= HIGH_SATISFACTION_THRESHOLD -> HIGH_SATISFACTION_REP_GAIN
            satisfaction >= MEDIUM_SATISFACTION_THRESHOLD -> MEDIUM_SATISFACTION_REP_GAIN
            satisfaction < LOW_SATISFACTION_THRESHOLD -> LOW_SATISFACTION_REP_LOSS
            else -> 0
        }
    }

    private fun generateFeedback(satisfaction: Int, orderedDish: MenuItem): String {
        return when {
            satisfaction >= 90 -> "Amazing! The ${orderedDish.recipeId} was absolutely divine!"
            satisfaction >= 80 -> "Great experience! The ${orderedDish.recipeId} was delicious."
            satisfaction >= 70 -> "Good food, would come again."
            satisfaction >= 60 -> "The ${orderedDish.recipeId} was decent."
            satisfaction >= 50 -> "Average experience, nothing special."
            satisfaction >= 40 -> "The ${orderedDish.recipeId} could be better."
            satisfaction >= 30 -> "Disappointing meal, expected more."
            else -> "Terrible! The ${orderedDish.recipeId} was awful. Never coming back!"
        }
    }

    fun processMultipleCustomers(restaurant: Restaurant, customerCount: Int): BatchCustomerResult {
        if (customerCount <= 0) {
            // No customers to process; return zeroed result instead of NaN from .average() on empty.
            return BatchCustomerResult(
                customerCount = 0,
                totalRevenue = 0,
                totalReputationChange = 0,
                averageSatisfaction = 0,
                satisfiedCustomers = 0,
                dissatisfiedCustomers = 0,
                individualResults = emptyList()
            )
        }

        val results = List(customerCount) { invoke(restaurant) }

        val totalRevenue = results.sumOf { it.revenue }
        val totalReputationChange = results.sumOf { it.reputationChange }
        val averageSatisfaction = results.map { it.satisfaction }.average().toInt()

        val satisfiedCustomers = results.count { it.satisfaction >= MEDIUM_SATISFACTION_THRESHOLD }
        val dissatisfiedCustomers = results.count { it.satisfaction < LOW_SATISFACTION_THRESHOLD }

        return BatchCustomerResult(
            customerCount = customerCount,
            totalRevenue = totalRevenue,
            totalReputationChange = totalReputationChange,
            averageSatisfaction = averageSatisfaction,
            satisfiedCustomers = satisfiedCustomers,
            dissatisfiedCustomers = dissatisfiedCustomers,
            individualResults = results
        )
    }
}

data class CustomerVisitResult(
    val orderedDish: MenuItem?,
    val satisfaction: Int,
    val reputationChange: Int,
    val revenue: Int,
    val feedback: String
)

data class BatchCustomerResult(
    val customerCount: Int,
    val totalRevenue: Int,
    val totalReputationChange: Int,
    val averageSatisfaction: Int,
    val satisfiedCustomers: Int,
    val dissatisfiedCustomers: Int,
    val individualResults: List<CustomerVisitResult>
)
