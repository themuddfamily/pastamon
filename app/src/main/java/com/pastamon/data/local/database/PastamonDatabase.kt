package com.pastamon.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.pastamon.data.local.database.dao.BattleRecordDao
import com.pastamon.data.local.database.dao.InventoryDao
import com.pastamon.data.local.database.dao.LunchBoxDao
import com.pastamon.data.local.database.dao.PastamonDao
import com.pastamon.data.local.database.dao.PlayerDao
import com.pastamon.data.local.database.dao.ProgressDao
import com.pastamon.data.local.database.dao.RecipeDao
import com.pastamon.data.local.database.dao.RestaurantDao
import com.pastamon.data.local.database.entities.BattleRecordEntity
import com.pastamon.data.local.database.entities.InventoryEntity
import com.pastamon.data.local.database.entities.LunchBoxEntity
import com.pastamon.data.local.database.entities.PlayerEntity
import com.pastamon.data.local.database.entities.ProgressEntity
import com.pastamon.data.local.database.entities.RecipeEntity
import com.pastamon.data.local.database.entities.RestaurantEntity
import com.pastamon.data.local.database.entities.SavedPastamonEntity

@Database(
    entities = [
        SavedPastamonEntity::class,
        PlayerEntity::class,
        InventoryEntity::class,
        RestaurantEntity::class,
        RecipeEntity::class,
        ProgressEntity::class,
        BattleRecordEntity::class,
        LunchBoxEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class PastamonDatabase : RoomDatabase() {

    abstract fun pastamonDao(): PastamonDao
    abstract fun playerDao(): PlayerDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun restaurantDao(): RestaurantDao
    abstract fun recipeDao(): RecipeDao
    abstract fun progressDao(): ProgressDao
    abstract fun battleRecordDao(): BattleRecordDao
    abstract fun lunchBoxDao(): LunchBoxDao

    companion object {
        private const val DATABASE_NAME = "pastamon_database"

        @Volatile
        private var INSTANCE: PastamonDatabase? = null

        fun getInstance(context: Context): PastamonDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): PastamonDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                PastamonDatabase::class.java,
                DATABASE_NAME
            )
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}
