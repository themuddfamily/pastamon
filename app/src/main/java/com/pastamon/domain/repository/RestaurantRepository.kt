package com.pastamon.domain.repository

import com.pastamon.domain.model.restaurant.Menu
import com.pastamon.domain.model.restaurant.Restaurant
import com.pastamon.domain.model.restaurant.Staff
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for restaurant management.
 * Handles restaurant data, staff, menu, and income.
 */
interface RestaurantRepository {

    /**
     * Gets the player's restaurant data.
     * @return Flow of the restaurant or null if not created yet
     */
    fun getRestaurant(): Flow<Restaurant?>

    /**
     * Creates a new restaurant for the player.
     * @param restaurant The restaurant to create
     */
    suspend fun createRestaurant(restaurant: Restaurant)

    /**
     * Updates an existing restaurant.
     * @param restaurant The restaurant with updated data
     */
    suspend fun updateRestaurant(restaurant: Restaurant)

    /**
     * Collects accumulated income from the restaurant.
     * @return The amount of money collected
     */
    suspend fun collectIncome(): Int

    /**
     * Hires a new staff member for the restaurant.
     * @param staff The staff member to hire
     */
    suspend fun hireStaff(staff: Staff)

    /**
     * Updates the restaurant's menu.
     * @param menu The new menu configuration
     */
    suspend fun updateMenu(menu: Menu)
}
