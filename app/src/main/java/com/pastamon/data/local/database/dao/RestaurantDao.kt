package com.pastamon.data.local.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pastamon.data.local.database.entities.RestaurantEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RestaurantDao : BaseDao<RestaurantEntity> {

    @Query("SELECT * FROM restaurant")
    fun getAll(): Flow<List<RestaurantEntity>>

    @Query("SELECT * FROM restaurant WHERE id = :id")
    suspend fun getById(id: Long): RestaurantEntity?

    @Query("SELECT * FROM restaurant WHERE id = :id")
    fun getByIdFlow(id: Long): Flow<RestaurantEntity?>

    @Query("SELECT * FROM restaurant WHERE location = :location")
    suspend fun getByLocation(location: String): RestaurantEntity?

    @Query("UPDATE restaurant SET level = :level WHERE id = :id")
    suspend fun updateLevel(id: Long, level: Int)

    @Query("UPDATE restaurant SET reputation = :reputation WHERE id = :id")
    suspend fun updateReputation(id: Long, reputation: Int)

    @Query("UPDATE restaurant SET menuJson = :menuJson WHERE id = :id")
    suspend fun updateMenu(id: Long, menuJson: String)

    @Query("UPDATE restaurant SET staffJson = :staffJson WHERE id = :id")
    suspend fun updateStaff(id: Long, staffJson: String)

    @Query("UPDATE restaurant SET lastIncomeCollection = :timestamp WHERE id = :id")
    suspend fun updateLastIncomeCollection(id: Long, timestamp: Long)
}
