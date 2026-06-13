package com.pastamon.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pastamon.data.local.database.entities.SavedPastamonEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PastamonDao {

    @Query("SELECT * FROM pastamon")
    fun getAll(): Flow<List<SavedPastamonEntity>>

    @Query("SELECT * FROM pastamon")
    suspend fun getAllSync(): List<SavedPastamonEntity>

    @Query("SELECT * FROM pastamon WHERE isInParty = 1 ORDER BY partyPosition ASC")
    fun getParty(): Flow<List<SavedPastamonEntity>>

    @Query("SELECT * FROM pastamon WHERE isInParty = 1 ORDER BY partyPosition ASC")
    suspend fun getPartySync(): List<SavedPastamonEntity>

    @Query("SELECT * FROM pastamon WHERE isInParty = 0 OR isInParty IS NULL")
    suspend fun getStoredSync(): List<SavedPastamonEntity>

    @Query("SELECT * FROM pastamon WHERE id = :id")
    suspend fun getById(id: Long): SavedPastamonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(pastamon: SavedPastamonEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(pastamon: SavedPastamonEntity): Long

    @Update
    suspend fun update(pastamon: SavedPastamonEntity)

    @Delete
    suspend fun delete(pastamon: SavedPastamonEntity)

    @Query("UPDATE pastamon SET freshness = :freshness, lastFreshnessUpdate = :lastUpdate WHERE id = :id")
    suspend fun updateFreshness(id: Long, freshness: Float, lastUpdate: Long)

    @Query("DELETE FROM pastamon")
    suspend fun deleteAll()
}
