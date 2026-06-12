package com.pastamon.data.local.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.pastamon.data.local.database.entities.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {

    @Query("SELECT * FROM discovered_recipes")
    fun getAll(): Flow<List<RecipeEntity>>

    @Query("SELECT * FROM discovered_recipes WHERE id = :id")
    suspend fun getById(id: String): RecipeEntity?

    @Query("SELECT * FROM discovered_recipes WHERE id = :id")
    fun getByIdFlow(id: String): Flow<RecipeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(recipe: RecipeEntity): Long

    @Update
    suspend fun update(recipe: RecipeEntity)

    @Delete
    suspend fun delete(recipe: RecipeEntity)

    @Query("UPDATE discovered_recipes SET timesCooked = timesCooked + 1 WHERE id = :id")
    suspend fun incrementTimesCooked(id: String)

    @Query("UPDATE discovered_recipes SET bestQuality = :quality WHERE id = :id AND bestQuality < :quality")
    suspend fun updateBestQuality(id: String, quality: Int)
}
