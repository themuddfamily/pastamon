package com.pastamon.presentation.screens.restaurant

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pastamon.domain.model.restaurant.Facility
import com.pastamon.domain.model.restaurant.FacilityType
import com.pastamon.domain.model.restaurant.Menu
import com.pastamon.domain.model.restaurant.MenuItem
import com.pastamon.domain.model.restaurant.Restaurant
import com.pastamon.domain.model.restaurant.Staff
import com.pastamon.domain.model.restaurant.StaffRole
import com.pastamon.domain.usecase.restaurant.CalculateDailyIncomeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RestaurantViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val calculateDailyIncomeUseCase: CalculateDailyIncomeUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<RestaurantUiState>(RestaurantUiState.Loading)
    val uiState: StateFlow<RestaurantUiState> = _uiState.asStateFlow()

    private val _collectedIncome = MutableStateFlow(0)
    val collectedIncome: StateFlow<Int> = _collectedIncome.asStateFlow()

    init {
        loadRestaurant()
    }

    private fun loadRestaurant() {
        viewModelScope.launch {
            try {
                // TODO: Replace with actual repository call
                val restaurant = getMockRestaurant()
                val dailyIncome = calculateDailyIncomeUseCase(restaurant)

                _uiState.value = RestaurantUiState.Success(
                    restaurant = restaurant,
                    dailyIncome = dailyIncome,
                    mascotName = if (restaurant.mascot != null) "Flamepaw" else null
                )
            } catch (e: Exception) {
                _uiState.value = RestaurantUiState.Error(
                    message = e.message ?: "Failed to load restaurant"
                )
            }
        }
    }

    fun collectIncome() {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is RestaurantUiState.Success) {
                val income = currentState.dailyIncome
                _collectedIncome.value += income

                // Update last collection time
                val updatedRestaurant = currentState.restaurant.copy(
                    lastIncomeCollection = System.currentTimeMillis()
                )

                _uiState.value = currentState.copy(
                    restaurant = updatedRestaurant
                )

                // TODO: Save to repository and update player currency
            }
        }
    }

    fun hireStaff(staff: Staff) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is RestaurantUiState.Success) {
                val updatedStaff = currentState.restaurant.staff + staff
                val updatedRestaurant = currentState.restaurant.copy(staff = updatedStaff)
                val newDailyIncome = calculateDailyIncomeUseCase(updatedRestaurant)

                _uiState.value = currentState.copy(
                    restaurant = updatedRestaurant,
                    dailyIncome = newDailyIncome
                )

                // TODO: Save to repository
            }
        }
    }

    fun fireStaff(staffId: String) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is RestaurantUiState.Success) {
                val updatedStaff = currentState.restaurant.staff.filter { it.id != staffId }
                val updatedRestaurant = currentState.restaurant.copy(staff = updatedStaff)
                val newDailyIncome = calculateDailyIncomeUseCase(updatedRestaurant)

                _uiState.value = currentState.copy(
                    restaurant = updatedRestaurant,
                    dailyIncome = newDailyIncome
                )

                // TODO: Save to repository
            }
        }
    }

    fun addMenuItem(menuItem: MenuItem) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is RestaurantUiState.Success) {
                val currentMenu = currentState.restaurant.menu
                if (currentMenu.dishes.size < currentMenu.maxDishes) {
                    val updatedDishes = currentMenu.dishes + menuItem
                    val updatedMenu = currentMenu.copy(dishes = updatedDishes)
                    val updatedRestaurant = currentState.restaurant.copy(menu = updatedMenu)
                    val newDailyIncome = calculateDailyIncomeUseCase(updatedRestaurant)

                    _uiState.value = currentState.copy(
                        restaurant = updatedRestaurant,
                        dailyIncome = newDailyIncome
                    )

                    // TODO: Save to repository
                }
            }
        }
    }

    fun removeMenuItem(recipeId: String) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is RestaurantUiState.Success) {
                val currentMenu = currentState.restaurant.menu
                val updatedDishes = currentMenu.dishes.filter { it.recipeId != recipeId }
                val updatedMenu = currentMenu.copy(dishes = updatedDishes)
                val updatedRestaurant = currentState.restaurant.copy(menu = updatedMenu)
                val newDailyIncome = calculateDailyIncomeUseCase(updatedRestaurant)

                _uiState.value = currentState.copy(
                    restaurant = updatedRestaurant,
                    dailyIncome = newDailyIncome
                )

                // TODO: Save to repository
            }
        }
    }

    fun toggleMenuItemAvailability(recipeId: String) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is RestaurantUiState.Success) {
                val currentMenu = currentState.restaurant.menu
                val updatedDishes = currentMenu.dishes.map { dish ->
                    if (dish.recipeId == recipeId) {
                        dish.copy(isAvailable = !dish.isAvailable)
                    } else {
                        dish
                    }
                }
                val updatedMenu = currentMenu.copy(dishes = updatedDishes)
                val updatedRestaurant = currentState.restaurant.copy(menu = updatedMenu)
                val newDailyIncome = calculateDailyIncomeUseCase(updatedRestaurant)

                _uiState.value = currentState.copy(
                    restaurant = updatedRestaurant,
                    dailyIncome = newDailyIncome
                )

                // TODO: Save to repository
            }
        }
    }

    fun upgradeFacility(facilityType: FacilityType) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is RestaurantUiState.Success) {
                val updatedFacilities = currentState.restaurant.facilities.map { facility ->
                    if (facility.type == facilityType && facility.level < 10) {
                        facility.copy(
                            level = facility.level + 1,
                            capacity = facility.capacity + getCapacityIncrease(facilityType)
                        )
                    } else {
                        facility
                    }
                }

                val updatedRestaurant = currentState.restaurant.copy(facilities = updatedFacilities)
                val newDailyIncome = calculateDailyIncomeUseCase(updatedRestaurant)

                _uiState.value = currentState.copy(
                    restaurant = updatedRestaurant,
                    dailyIncome = newDailyIncome
                )

                // TODO: Save to repository and deduct upgrade cost
            }
        }
    }

    fun setMascot(pastamonId: Long?) {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is RestaurantUiState.Success) {
                val updatedRestaurant = currentState.restaurant.copy(mascot = pastamonId)
                val newDailyIncome = calculateDailyIncomeUseCase(updatedRestaurant)

                // TODO: Get actual Pastamon name from repository
                val mascotName = if (pastamonId != null) "Flamepaw" else null

                _uiState.value = currentState.copy(
                    restaurant = updatedRestaurant,
                    dailyIncome = newDailyIncome,
                    mascotName = mascotName
                )

                // TODO: Save to repository
            }
        }
    }

    private fun getCapacityIncrease(facilityType: FacilityType): Int {
        return when (facilityType) {
            FacilityType.KITCHEN -> 5
            FacilityType.DINING_ROOM -> 10
            FacilityType.STORAGE -> 20
            FacilityType.GARDEN -> 3
        }
    }

    private fun getMockRestaurant(): Restaurant {
        return Restaurant(
            id = 1L,
            name = "Pastamon Diner",
            location = "Downtown",
            level = 3,
            reputation = 450,
            facilities = listOf(
                Facility(FacilityType.KITCHEN, level = 2, capacity = 15),
                Facility(FacilityType.DINING_ROOM, level = 3, capacity = 40),
                Facility(FacilityType.STORAGE, level = 1, capacity = 50),
                Facility(FacilityType.GARDEN, level = 1, capacity = 5)
            ),
            staff = listOf(
                Staff(
                    id = "staff_1",
                    name = "Gordon",
                    role = StaffRole.CHEF,
                    skill = 75,
                    salary = 100,
                    specialties = listOf("Grilled", "Steak")
                ),
                Staff(
                    id = "staff_2",
                    name = "Maria",
                    role = StaffRole.WAITER,
                    skill = 60,
                    salary = 50,
                    specialties = listOf("Customer Service")
                )
            ),
            menu = Menu(
                dishes = listOf(
                    MenuItem("flame_burger", price = 25, isAvailable = true),
                    MenuItem("aqua_soup", price = 15, isAvailable = true),
                    MenuItem("forest_salad", price = 12, isAvailable = false)
                ),
                maxDishes = 10
            ),
            mascot = 101L,
            lastIncomeCollection = System.currentTimeMillis() - 86400000
        )
    }
}

sealed class RestaurantUiState {
    data object Loading : RestaurantUiState()

    data class Success(
        val restaurant: Restaurant,
        val dailyIncome: Int,
        val mascotName: String?
    ) : RestaurantUiState()

    data class Error(val message: String) : RestaurantUiState()
}
