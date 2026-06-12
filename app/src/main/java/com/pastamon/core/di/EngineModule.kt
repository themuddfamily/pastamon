package com.pastamon.core.di

import com.pastamon.engine.FreshnessManager
import com.pastamon.engine.battle.BattleEngine
import com.pastamon.engine.cooking.CookingEngine
import com.pastamon.engine.encounter.CatchCalculator
import com.pastamon.engine.encounter.EncounterCalculator
import com.pastamon.engine.world.TimeOfDaySystem
import com.pastamon.engine.world.WorldEngine
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object EngineModule {

    @Provides
    @Singleton
    fun provideBattleEngine(): BattleEngine {
        return BattleEngine()
    }

    @Provides
    @Singleton
    fun provideFreshnessManager(): FreshnessManager {
        return FreshnessManager()
    }

    @Provides
    @Singleton
    fun provideCookingEngine(): CookingEngine {
        return CookingEngine()
    }

    @Provides
    @Singleton
    fun provideEncounterCalculator(): EncounterCalculator {
        return EncounterCalculator()
    }

    @Provides
    @Singleton
    fun provideCatchCalculator(): CatchCalculator {
        return CatchCalculator()
    }

    @Provides
    @Singleton
    fun provideWorldEngine(): WorldEngine {
        return WorldEngine()
    }

    @Provides
    @Singleton
    fun provideTimeOfDaySystem(): TimeOfDaySystem {
        return TimeOfDaySystem()
    }
}
