package com.pastamon.data.local.database.dao

import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Update

/**
 * Generic base DAO that supplies the insert/update/delete trio shared by every DAO.
 *
 * Room generates concrete implementations for each [T] supplied by the implementing
 * DAO's type argument (e.g. `interface PlayerDao : BaseDao<PlayerEntity>`), so the
 * overridden methods operate on concrete entity types as Room requires.
 */
interface BaseDao<T> {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: T): Long

    @Update
    suspend fun update(item: T)

    @Delete
    suspend fun delete(item: T)
}
