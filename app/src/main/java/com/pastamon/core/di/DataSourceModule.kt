package com.pastamon.core.di

import com.pastamon.data.datasource.AbilityDataSource
import com.pastamon.data.datasource.FusionDataSource
import com.pastamon.data.datasource.ItemDataSource
import com.pastamon.data.datasource.LearnsetDataSource
import com.pastamon.data.datasource.LocationDataSource
import com.pastamon.data.datasource.MoveDataSource
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.data.datasource.RecipeDataSource
import com.pastamon.data.datasource.ShopDataSource
import com.pastamon.data.datasource.TrainerDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Module providing data source singletons.
 * Note: These are all Kotlin objects (singletons), so we just return them directly.
 */
@Module
@InstallIn(SingletonComponent::class)
object DataSourceModule {

    @Provides
    @Singleton
    fun providePastamonDataSource(): PastamonDataSource = PastamonDataSource

    @Provides
    @Singleton
    fun provideMoveDataSource(): MoveDataSource = MoveDataSource

    @Provides
    @Singleton
    fun provideRecipeDataSource(): RecipeDataSource = RecipeDataSource

    @Provides
    @Singleton
    fun provideAbilityDataSource(): AbilityDataSource = AbilityDataSource

    @Provides
    @Singleton
    fun provideItemDataSource(): ItemDataSource = ItemDataSource

    @Provides
    @Singleton
    fun provideLocationDataSource(): LocationDataSource = LocationDataSource

    @Provides
    @Singleton
    fun provideTrainerDataSource(): TrainerDataSource = TrainerDataSource

    @Provides
    @Singleton
    fun provideFusionDataSource(): FusionDataSource = FusionDataSource

    @Provides
    @Singleton
    fun provideLearnsetDataSource(): LearnsetDataSource = LearnsetDataSource

    @Provides
    @Singleton
    fun provideShopDataSource(): ShopDataSource = ShopDataSource()
}
