package com.pastamon.data.local.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.pastamon.data.local.database.entities.BattleRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BattleRecordDao : BaseDao<BattleRecordEntity> {

    @Query("SELECT * FROM battle_records ORDER BY timestamp DESC")
    fun getAll(): Flow<List<BattleRecordEntity>>

    @Query("SELECT * FROM battle_records WHERE id = :id")
    suspend fun getById(id: Long): BattleRecordEntity?

    @Query("SELECT COUNT(*) FROM battle_records")
    suspend fun getBattleCount(): Int

    @Query("SELECT COUNT(*) FROM battle_records WHERE resultType = :resultType")
    suspend fun getCountByResultType(resultType: String): Int
}
