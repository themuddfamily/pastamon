package com.pastamon.engine.encounter

import com.pastamon.core.util.MealPeriod
import com.pastamon.core.util.RandomUtils
import com.pastamon.core.util.TimeUtils
import com.pastamon.data.datasource.ItemDataSource
import com.pastamon.data.datasource.ItemEffect
import com.pastamon.domain.model.battle.StatusEffect
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.PastamonType
import javax.inject.Inject
import kotlin.math.pow
import kotlin.random.Random

class CatchCalculator @Inject constructor() {

    data class CatchAttemptResult(
        val success: Boolean,
        val shakeCount: Int, // 0-3 shakes before result
        val isCriticalCapture: Boolean
    )

    fun attemptCatch(
        target: PastamonInstance,
        targetSpecies: PastamonSpecies,
        bowlId: String,
        statusEffect: StatusEffect?
    ): CatchAttemptResult {
        val catchRate = calculateCatchRate(target, targetSpecies, bowlId, statusEffect)
        // The shake formula needs the un-normalized [1, 255] catch rate value.
        val rate255 = (catchRate * 255f).coerceIn(1f, 255f)
        val shakeChance = (65536f / (255f / rate255).pow(0.1875f)) / 65536f

        // Check for critical capture (gen 5+ mechanic)
        val criticalChance = calculateCriticalCaptureChance(catchRate)
        val isCritical = RandomUtils.rollChance(criticalChance)

        if (isCritical) {
            // Critical capture only needs 1 shake at the per-shake probability
            val success = RandomUtils.rollChance(shakeChance)
            return CatchAttemptResult(
                success = success,
                shakeCount = if (success) 1 else 0,
                isCriticalCapture = true
            )
        }

        // Normal capture - need to pass 4 shake checks
        var shakes = 0

        repeat(4) {
            if (RandomUtils.rollChance(shakeChance)) {
                shakes++
            } else {
                return CatchAttemptResult(
                    success = false,
                    shakeCount = shakes,
                    isCriticalCapture = false
                )
            }
        }

        return CatchAttemptResult(
            success = true,
            shakeCount = 3,
            isCriticalCapture = false
        )
    }

    fun calculateCatchRate(
        target: PastamonInstance,
        targetSpecies: PastamonSpecies,
        bowlId: String,
        statusEffect: StatusEffect?
    ): Float {
        val baseRate = targetSpecies.catchRate // 0-255

        // HP modifier (lower HP = easier catch)
        val maxHp = target.calculateEffectiveStats(targetSpecies.baseStats).hp
        val currentHp = target.currentHp
        val hpModifier = (3.0f * maxHp - 2.0f * currentHp) / (3.0f * maxHp)

        // Bowl modifier
        val bowlModifier = getBowlModifier(bowlId, target, targetSpecies, statusEffect)

        // Status modifier
        val statusModifier = when (statusEffect) {
            StatusEffect.FROZEN, StatusEffect.SOGGY -> 2.5f
            StatusEffect.BURNED, StatusEffect.POISONED, StatusEffect.PARALYZED -> 1.5f
            else -> 1f
        }

        // Freshness modifier (stale = easier)
        val freshnessModifier = 2f - (target.freshness / 100f)

        // Meal time modifier
        val mealTimeModifier = TimeUtils.getCatchRateMultiplier(TimeUtils.getCurrentMealPeriod())

        // Calculate final rate
        val rate = baseRate * hpModifier * bowlModifier * statusModifier *
                   freshnessModifier * mealTimeModifier

        // Convert to percentage (max ~100%)
        return (rate / 255f).coerceIn(0f, 1f)
    }

    private fun getBowlModifier(
        bowlId: String,
        target: PastamonInstance,
        targetSpecies: PastamonSpecies,
        statusEffect: StatusEffect?
    ): Float {
        val item = ItemDataSource.getById(bowlId) ?: return 1f

        return when (val effect = item.effect) {
            is ItemEffect.CatchMultiplier -> {
                // Special bowl conditions
                when (bowlId) {
                    "quick_bowl" -> 1f // TODO: 4x only on first turn once turn count is plumbed in
                    "timer_bowl" -> {
                        val turnCount = 10 // Would get from battle state
                        (1f + turnCount * 0.3f).coerceAtMost(4f)
                    }
                    "net_bowl" -> {
                        if (targetSpecies.types.any { it == PastamonType.RICE || it == PastamonType.WATER }) 3f
                        else 1f
                    }
                    "dusk_bowl" -> {
                        val period = TimeUtils.getCurrentMealPeriod()
                        if (period == MealPeriod.LATE_NIGHT || period == MealPeriod.MIDNIGHT) 3f
                        else 1f
                    }
                    else -> effect.multiplier
                }
            }
            else -> 1f
        }
    }

    private fun calculateCriticalCaptureChance(catchRate: Float): Float {
        // Based on number of Pokemon caught in Pokedex
        // Simplified: base 10% chance if catch rate is good
        return if (catchRate > 0.5f) 0.1f else 0.05f
    }
}
