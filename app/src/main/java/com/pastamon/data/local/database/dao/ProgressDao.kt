package com.pastamon.data.local.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pastamon.data.local.database.entities.ProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao : BaseDao<ProgressEntity> {

    @Query("SELECT * FROM progress WHERE id = :id")
    suspend fun getById(id: Long): ProgressEntity?

    @Query("SELECT * FROM progress WHERE id = :id")
    fun getByIdFlow(id: Long): Flow<ProgressEntity?>

    @Query("SELECT * FROM progress LIMIT 1")
    suspend fun getProgress(): ProgressEntity?

    @Query("SELECT * FROM progress LIMIT 1")
    fun getProgressFlow(): Flow<ProgressEntity?>

    @Query("UPDATE progress SET pastadexSeen = :seen WHERE id = :id")
    suspend fun updatePastadexSeen(id: Long, seen: String)

    @Query("UPDATE progress SET pastadexCaught = :caught WHERE id = :id")
    suspend fun updatePastadexCaught(id: Long, caught: String)

    @Query("UPDATE progress SET defeatedTrainers = :trainers WHERE id = :id")
    suspend fun updateDefeatedTrainers(id: Long, trainers: String)

    @Query("UPDATE progress SET visitedLocations = :locations WHERE id = :id")
    suspend fun updateVisitedLocations(id: Long, locations: String)

    @Query("UPDATE progress SET completedEvents = :events WHERE id = :id")
    suspend fun updateCompletedEvents(id: Long, events: String)
}
