package com.pastamon.core.util

import kotlin.random.Random

object RandomUtils {
    fun rollChance(probability: Float): Boolean = Random.nextFloat() < probability

    fun rollDamageVariance(): Float = Random.nextFloat() * 0.15f + 0.85f // 85-100%

    fun rollCritical(critChance: Float = 0.0625f): Boolean = rollChance(critChance)

    fun rollMultiHit(min: Int, max: Int): Int = Random.nextInt(min, max + 1)

    fun rollIV(min: Int = 0): Int = Random.nextInt(min, 32) // min-31

    fun rollNature(): Int = Random.nextInt(0, 25) // 25 natures

    fun rollShiny(): Boolean = rollChance(Constants.SHINY_CHANCE)

    fun <T> weightedRandom(items: List<Pair<T, Int>>): T {
        val totalWeight = items.sumOf { it.second }
        var random = Random.nextInt(totalWeight)
        for ((item, weight) in items) {
            random -= weight
            if (random < 0) return item
        }
        return items.last().first
    }
}
