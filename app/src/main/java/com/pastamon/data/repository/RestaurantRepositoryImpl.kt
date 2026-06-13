package com.pastamon.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.pastamon.data.local.database.dao.RestaurantDao
import com.pastamon.data.local.database.entities.RestaurantEntity
import com.pastamon.domain.model.restaurant.Facility
import com.pastamon.domain.model.restaurant.FacilityType
import com.pastamon.domain.model.restaurant.Menu
import com.pastamon.domain.model.restaurant.MenuItem
import com.pastamon.domain.model.restaurant.Restaurant
import com.pastamon.domain.model.restaurant.Staff
import com.pastamon.domain.model.restaurant.StaffRole
import com.pastamon.domain.repository.RestaurantRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of RestaurantRepository using Room database.
 */
@Singleton
class RestaurantRepositoryImpl @Inject constructor(
    private val restaurantDao: RestaurantDao,
    private val gson: Gson
) : RestaurantRepository {

    companion object {
        private const val DEFAULT_RESTAURANT_ID = 1L
        private const val INCOME_PER_HOUR_BASE = 100
        private const val INCOME_PER_REPUTATION = 1
        private const val INCOME_PER_STAFF_SKILL = 5
    }

    override fun getRestaurant(): Flow<Restaurant?> {
        return restaurantDao.getByIdFlow(DEFAULT_RESTAURANT_ID).map { entity ->
            entity?.toDomain()
        }
    }

    override suspend fun createRestaurant(restaurant: Restaurant) {
        val entity = restaurant.toEntity()
        restaurantDao.insert(entity)
    }

    override suspend fun updateRestaurant(restaurant: Restaurant) {
        val entity = restaurant.toEntity()
        restaurantDao.update(entity)
    }

    override suspend fun collectIncome(): Int {
        val entity = restaurantDao.getById(DEFAULT_RESTAURANT_ID) ?: return 0
        val restaurant = entity.toDomain()

        val currentTime = System.currentTimeMillis()
        val timeSinceLastCollection = currentTime - restaurant.lastIncomeCollection
        val hoursPassed = timeSinceLastCollection / (1000 * 60 * 60)

        if (hoursPassed < 1) return 0

        // Calculate income based on level, reputation, and staff
        val baseIncome = INCOME_PER_HOUR_BASE * restaurant.level
        val reputationBonus = (restaurant.reputation * INCOME_PER_REPUTATION) / 100
        val staffBonus = restaurant.staff.sumOf { it.skill * INCOME_PER_STAFF_SKILL } / 100

        val incomePerHour = baseIncome + reputationBonus + staffBonus
        val totalIncome = (incomePerHour * hoursPassed).toInt()

        // Update last collection time
        val newLastCollection = restaurant.lastIncomeCollection + hoursPassed * 60L * 60L * 1000L
        restaurantDao.updateLastIncomeCollection(DEFAULT_RESTAURANT_ID, newLastCollection)

        return totalIncome
    }

    override suspend fun hireStaff(staff: Staff) {
        val entity = restaurantDao.getById(DEFAULT_RESTAURANT_ID) ?: return
        val restaurant = entity.toDomain()

        val updatedStaff = restaurant.staff + staff
        val staffJson = gson.toJson(updatedStaff.map { it.toSerializable() })

        restaurantDao.updateStaff(DEFAULT_RESTAURANT_ID, staffJson)
    }

    override suspend fun updateMenu(menu: Menu) {
        val menuJson = gson.toJson(menu.toSerializable())
        restaurantDao.updateMenu(DEFAULT_RESTAURANT_ID, menuJson)
    }

    /**
     * Maps a RestaurantEntity to a Restaurant domain model.
     */
    private fun RestaurantEntity.toDomain(): Restaurant {
        val staffList = try {
            val staffListType = object : TypeToken<List<SerializableStaff>>() {}.type
            gson.fromJson<List<SerializableStaff>>(staffJson, staffListType).map { it.toDomain() }
        } catch (e: Exception) {
            emptyList()
        }

        val menu = try {
            gson.fromJson(menuJson, SerializableMenu::class.java).toDomain()
        } catch (e: Exception) {
            Menu(dishes = emptyList(), maxDishes = 5)
        }

        val facilitiesList = try {
            val facilitiesListType = object : TypeToken<List<SerializableFacility>>() {}.type
            gson.fromJson<List<SerializableFacility>>(facilitiesJson, facilitiesListType).map { it.toDomain() }
        } catch (e: Exception) {
            emptyList()
        }

        return Restaurant(
            id = id,
            name = name,
            location = location,
            level = level,
            reputation = reputation,
            facilities = facilitiesList,
            staff = staffList,
            menu = menu,
            mascot = mascot,
            lastIncomeCollection = lastIncomeCollection
        )
    }

    /**
     * Maps a Restaurant domain model to a RestaurantEntity.
     */
    private fun Restaurant.toEntity(): RestaurantEntity {
        val staffJson = gson.toJson(staff.map { it.toSerializable() })
        val menuJson = gson.toJson(menu.toSerializable())
        val facilitiesJson = gson.toJson(facilities.map { it.toSerializable() })

        return RestaurantEntity(
            id = id,
            name = name,
            location = location,
            level = level,
            reputation = reputation,
            menuJson = menuJson,
            staffJson = staffJson,
            facilitiesJson = facilitiesJson,
            mascot = mascot,
            lastIncomeCollection = lastIncomeCollection
        )
    }

    // Data classes for JSON storage
    private data class SerializableStaff(
        val id: String,
        val name: String,
        val role: String,
        val skill: Int,
        val salary: Int,
        val specialties: List<String>
    ) {
        fun toDomain(): Staff = Staff(
            id = id,
            name = name,
            role = StaffRole.valueOf(role),
            skill = skill,
            salary = salary,
            specialties = specialties
        )
    }

    private fun Staff.toSerializable(): SerializableStaff = SerializableStaff(
        id = id,
        name = name,
        role = role.name,
        skill = skill,
        salary = salary,
        specialties = specialties
    )

    private data class SerializableFacility(
        val type: String,
        val level: Int,
        val capacity: Int
    ) {
        fun toDomain(): Facility = Facility(
            type = FacilityType.valueOf(type),
            level = level,
            capacity = capacity
        )
    }

    private fun Facility.toSerializable(): SerializableFacility = SerializableFacility(
        type = type.name,
        level = level,
        capacity = capacity
    )

    private data class SerializableMenuItem(
        val recipeId: String,
        val price: Int,
        val isAvailable: Boolean
    ) {
        fun toDomain(): MenuItem = MenuItem(
            recipeId = recipeId,
            price = price,
            isAvailable = isAvailable
        )
    }

    private fun MenuItem.toSerializable(): SerializableMenuItem = SerializableMenuItem(
        recipeId = recipeId,
        price = price,
        isAvailable = isAvailable
    )

    private data class SerializableMenu(
        val dishes: List<SerializableMenuItem>,
        val maxDishes: Int
    ) {
        fun toDomain(): Menu = Menu(
            dishes = dishes.map { it.toDomain() },
            maxDishes = maxDishes
        )
    }

    private fun Menu.toSerializable(): SerializableMenu = SerializableMenu(
        dishes = dishes.map { it.toSerializable() },
        maxDishes = maxDishes
    )
}
