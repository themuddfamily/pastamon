package com.pastamon.data.local.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pastamon.data.local.database.entities.LunchBoxEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LunchBoxDao : BaseDao<LunchBoxEntity> {

    @Query("SELECT * FROM lunch_box ORDER BY createdTime ASC")
    fun getAll(): Flow<List<LunchBoxEntity>>

    @Query("SELECT * FROM lunch_box WHERE id = :id")
    suspend fun getById(id: Long): LunchBoxEntity?

    @Query("DELETE FROM lunch_box WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM lunch_box")
    suspend fun deleteAll()
}
