package com.pastamon.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.pastamon.data.local.database.entities.PlayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlayerDao : BaseDao<PlayerEntity> {

    @Query("SELECT * FROM player WHERE id = :id")
    suspend fun getById(id: Long): PlayerEntity?

    @Query("SELECT * FROM player WHERE id = :id")
    fun getByIdFlow(id: Long): Flow<PlayerEntity?>

    @Query("SELECT * FROM player LIMIT 1")
    suspend fun getPlayer(): PlayerEntity?

    @Query("SELECT * FROM player LIMIT 1")
    fun getPlayerFlow(): Flow<PlayerEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(player: PlayerEntity): Long

    @Query("UPDATE player SET money = :money WHERE id = :id")
    suspend fun updateMoney(id: Long, money: Int)

    @Query("UPDATE player SET badges = :badges WHERE id = :id")
    suspend fun updateBadges(id: Long, badges: String)

    @Query("UPDATE player SET currentLocation = :location WHERE id = :id")
    suspend fun updateLocation(id: Long, location: String)

    @Query("UPDATE player SET playTime = :playTime, lastSaveTime = :lastSaveTime WHERE id = :id")
    suspend fun updatePlayTime(id: Long, playTime: Long, lastSaveTime: Long)

    @Query("UPDATE player SET storyProgress = :progress WHERE id = :id")
    suspend fun updateStoryProgress(id: Long, progress: Int)
}
