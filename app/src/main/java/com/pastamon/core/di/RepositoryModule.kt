package com.pastamon.core.di

import com.pastamon.data.repository.BattleRepositoryImpl
import com.pastamon.data.repository.CookingRepositoryImpl
import com.pastamon.data.repository.PastamonRepositoryImpl
import com.pastamon.data.repository.PlayerRepositoryImpl
import com.pastamon.data.repository.RestaurantRepositoryImpl
import com.pastamon.domain.repository.BattleRepository
import com.pastamon.domain.repository.CookingRepository
import com.pastamon.domain.repository.PastamonRepository
import com.pastamon.domain.repository.PlayerRepository
import com.pastamon.domain.repository.RestaurantRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindPastamonRepository(
        impl: PastamonRepositoryImpl
    ): PastamonRepository

    @Binds
    @Singleton
    abstract fun bindPlayerRepository(
        impl: PlayerRepositoryImpl
    ): PlayerRepository

    @Binds
    @Singleton
    abstract fun bindBattleRepository(
        impl: BattleRepositoryImpl
    ): BattleRepository

    @Binds
    @Singleton
    abstract fun bindCookingRepository(
        impl: CookingRepositoryImpl
    ): CookingRepository

    @Binds
    @Singleton
    abstract fun bindRestaurantRepository(
        impl: RestaurantRepositoryImpl
    ): RestaurantRepository
}
