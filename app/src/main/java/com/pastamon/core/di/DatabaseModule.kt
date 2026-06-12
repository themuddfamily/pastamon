package com.pastamon.core.di

import android.content.Context
import androidx.room.Room
import com.pastamon.data.local.database.PastamonDatabase
import com.pastamon.data.local.database.dao.BattleRecordDao
import com.pastamon.data.local.database.dao.InventoryDao
import com.pastamon.data.local.database.dao.LunchBoxDao
import com.pastamon.data.local.database.dao.PastamonDao
import com.pastamon.data.local.database.dao.PlayerDao
import com.pastamon.data.local.database.dao.ProgressDao
import com.pastamon.data.local.database.dao.RecipeDao
import com.pastamon.data.local.database.dao.RestaurantDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "pastamon_database"

    @Provides
    @Singleton
    fun providePastamonDatabase(
        @ApplicationContext context: Context
    ): PastamonDatabase {
        return Room.databaseBuilder(
            context,
            PastamonDatabase::class.java,
            DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    @Singleton
    fun providePastamonDao(database: PastamonDatabase): PastamonDao {
        return database.pastamonDao()
    }

    @Provides
    @Singleton
    fun providePlayerDao(database: PastamonDatabase): PlayerDao {
        return database.playerDao()
    }

    @Provides
    @Singleton
    fun provideInventoryDao(database: PastamonDatabase): InventoryDao {
        return database.inventoryDao()
    }

    @Provides
    @Singleton
    fun provideRestaurantDao(database: PastamonDatabase): RestaurantDao {
        return database.restaurantDao()
    }

    @Provides
    @Singleton
    fun provideRecipeDao(database: PastamonDatabase): RecipeDao {
        return database.recipeDao()
    }

    @Provides
    @Singleton
    fun provideProgressDao(database: PastamonDatabase): ProgressDao {
        return database.progressDao()
    }

    @Provides
    @Singleton
    fun provideBattleRecordDao(database: PastamonDatabase): BattleRecordDao {
        return database.battleRecordDao()
    }

    @Provides
    @Singleton
    fun provideLunchBoxDao(database: PastamonDatabase): LunchBoxDao {
        return database.lunchBoxDao()
    }
}
