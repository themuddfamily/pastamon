package com.pastamon.engine.world

import com.pastamon.domain.model.world.EncounterEntry
import com.pastamon.domain.model.world.Location
import com.pastamon.domain.model.world.MealPeriod
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.domain.model.world.Weather
import kotlin.random.Random

/**
 * Handles random wild Pastamon encounters.
 * Calculates encounter chances based on tiles, steps, and meal period modifiers.
 */
class WildEncounterSystem(
    private val timeOfDaySystem: TimeOfDaySystem
) {
    // Track steps in encounter zones
    private var stepsInGrass = 0

    // Repel effect
    private var repelStepsRemaining = 0

    // Last encounter info (to avoid repeated same encounters)
    private var lastEncounteredId: String? = null

    /**
     * Check if an encounter should occur after stepping on a tile
     */
    fun checkForEncounter(
        tile: Tile,
        location: Location
    ): EncounterResult {
        // Check if tile can trigger encounters
        if (!tile.canTriggerEncounter()) {
            stepsInGrass = 0
            return EncounterResult.NoEncounter
        }

        // Increment steps
        stepsInGrass++

        // Check repel
        if (repelStepsRemaining > 0) {
            repelStepsRemaining--
            return EncounterResult.RepelActive(repelStepsRemaining)
        }

        // Get current meal period modifiers
        val mealPeriod = timeOfDaySystem.getCurrentMealPeriod()
        val modifiers = timeOfDaySystem.getCurrentModifiers()

        // Get applicable encounters for this location and time
        val availableEncounters = getAvailableEncounters(location, mealPeriod, location.mapData.metadata.weather)
        if (availableEncounters.isEmpty()) {
            return EncounterResult.NoEncounter
        }

        // Calculate encounter chance
        val baseChance = tile.encounterRate
        val stepsBonus = (stepsInGrass * STEPS_BONUS_PER_STEP).coerceAtMost(MAX_STEPS_BONUS)
        val mealModifier = modifiers.encounterRateMultiplier
        val totalChance = (baseChance + stepsBonus) * mealModifier

        // Roll for encounter (encounter triggers when random < chance)
        if (Random.nextFloat() >= totalChance) {
            return EncounterResult.NoEncounter
        }

        // Encounter triggered! Reset steps
        stepsInGrass = 0

        // Select which Pastamon to encounter
        val encounter = selectEncounter(availableEncounters, modifiers)
        val level = selectLevel(encounter)
        val freshness = calculateFreshness(encounter, modifiers)

        // Avoid same encounter twice in a row if possible
        if (encounter.pastamonId == lastEncounteredId && availableEncounters.size > 1) {
            val alternate = availableEncounters.filter { it.pastamonId != lastEncounteredId }
            if (alternate.isNotEmpty()) {
                val altEncounter = selectEncounter(alternate, modifiers)
                val altLevel = selectLevel(altEncounter)
                lastEncounteredId = altEncounter.pastamonId
                return EncounterResult.WildEncounter(
                    pastamonId = altEncounter.pastamonId,
                    level = altLevel,
                    freshness = calculateFreshness(altEncounter, modifiers),
                    isRare = altEncounter.isRare
                )
            }
        }

        lastEncounteredId = encounter.pastamonId
        return EncounterResult.WildEncounter(
            pastamonId = encounter.pastamonId,
            level = level,
            freshness = freshness,
            isRare = encounter.isRare
        )
    }

    /**
     * Get encounters available during current meal period and weather
     */
    private fun getAvailableEncounters(
        location: Location,
        mealPeriod: MealPeriod,
        currentWeather: Weather
    ): List<EncounterEntry> {
        return location.encounterTable.filter { entry ->
            // Check meal period
            val mealValid = entry.mealPeriods.isEmpty() || entry.mealPeriods.contains(mealPeriod)

            // Check weather
            val weatherValid = entry.requiredWeather == null || entry.requiredWeather == currentWeather

            mealValid && weatherValid
        }
    }

    /**
     * Select which Pastamon to encounter based on encounter rates
     */
    private fun selectEncounter(
        encounters: List<EncounterEntry>,
        modifiers: MealPeriodModifiers
    ): EncounterEntry {
        // Build weighted list
        val weightedEncounters = encounters.map { entry ->
            var weight = entry.encounterRate

            // Apply rare modifier
            if (entry.isRare) {
                weight *= modifiers.rareEncounterMultiplier
            }

            // Boost types that are common during this meal period
            // Note: Would need Pastamon type lookup in real implementation
            entry to weight
        }

        val totalWeight = weightedEncounters.sumOf { it.second.toDouble() }
        var roll = Random.nextDouble() * totalWeight

        for ((entry, weight) in weightedEncounters) {
            roll -= weight
            if (roll <= 0) {
                return entry
            }
        }

        // FP edge case; uniform fallback avoids last-entry bias
        return encounters.random()
    }

    /**
     * Select level within the encounter's range
     */
    private fun selectLevel(encounter: EncounterEntry): Int {
        return Random.nextInt(encounter.minLevel, encounter.maxLevel + 1)
    }

    /**
     * Calculate freshness stat based on modifiers
     */
    private fun calculateFreshness(
        encounter: EncounterEntry,
        modifiers: MealPeriodModifiers
    ): Int {
        val baseFreshness = Random.nextInt(BASE_FRESHNESS_MIN, BASE_FRESHNESS_MAX + 1)
        return (baseFreshness + modifiers.wildFreshnessModifier).coerceIn(0, 100)
    }

    /**
     * Apply a repel effect
     */
    fun applyRepel(steps: Int) {
        repelStepsRemaining = steps
    }

    /**
     * Check if repel is active
     */
    fun isRepelActive(): Boolean = repelStepsRemaining > 0

    /**
     * Get remaining repel steps
     */
    fun getRepelStepsRemaining(): Int = repelStepsRemaining

    /**
     * Force an encounter (for scripted events)
     */
    fun forceEncounter(
        pastamonId: String,
        level: Int,
        freshness: Int = 50,
        isShiny: Boolean = false
    ): EncounterResult.WildEncounter {
        stepsInGrass = 0
        lastEncounteredId = pastamonId
        return EncounterResult.WildEncounter(
            pastamonId = pastamonId,
            level = level,
            freshness = freshness,
            isRare = false,
            isShiny = isShiny
        )
    }

    /**
     * Check for fishing encounter
     */
    fun checkFishingEncounter(
        location: Location,
        rodType: FishingRodType
    ): EncounterResult {
        val mealPeriod = timeOfDaySystem.getCurrentMealPeriod()
        val modifiers = timeOfDaySystem.getCurrentModifiers()

        // Filter water encounters based on rod type
        val waterEncounters = location.encounterTable.filter { entry ->
            // In real implementation, would check if Pastamon is a water type
            // and filter based on rod quality
            entry.mealPeriods.isEmpty() || entry.mealPeriods.contains(mealPeriod)
        }

        if (waterEncounters.isEmpty()) {
            return EncounterResult.NoEncounter
        }

        // Fishing always triggers encounter if something is available
        val encounter = selectEncounter(waterEncounters, modifiers)
        val level = selectLevel(encounter)

        // Rod type affects level range
        val levelBonus = when (rodType) {
            FishingRodType.OLD_ROD -> 0
            FishingRodType.GOOD_ROD -> 5
            FishingRodType.SUPER_ROD -> 15
        }

        return EncounterResult.WildEncounter(
            pastamonId = encounter.pastamonId,
            level = (level + levelBonus).coerceAtMost(100),
            freshness = calculateFreshness(encounter, modifiers),
            isRare = encounter.isRare
        )
    }

    /**
     * Get encounter rate info for current location (for UI display)
     */
    fun getEncounterInfo(
        location: Location,
        tile: Tile
    ): EncounterInfo {
        val mealPeriod = timeOfDaySystem.getCurrentMealPeriod()
        val modifiers = timeOfDaySystem.getCurrentModifiers()
        val availableEncounters = getAvailableEncounters(
            location, mealPeriod, location.mapData.metadata.weather
        )

        return EncounterInfo(
            canEncounter = tile.canTriggerEncounter() && availableEncounters.isNotEmpty(),
            baseRate = tile.encounterRate,
            currentModifier = modifiers.encounterRateMultiplier,
            stepsInZone = stepsInGrass,
            repelActive = isRepelActive(),
            availableCount = availableEncounters.size,
            hasRareEncounters = availableEncounters.any { it.isRare }
        )
    }

    /**
     * Reset encounter tracking (for area transitions)
     */
    fun resetSteps() {
        stepsInGrass = 0
    }

    companion object {
        const val STEPS_BONUS_PER_STEP = 0.01f  // +1% per step
        const val MAX_STEPS_BONUS = 0.15f       // Max +15% from steps
        const val BASE_FRESHNESS_MIN = 30
        const val BASE_FRESHNESS_MAX = 70
    }
}

/**
 * Result of an encounter check
 */
sealed class EncounterResult {
    object NoEncounter : EncounterResult()

    data class RepelActive(val stepsRemaining: Int) : EncounterResult()

    data class WildEncounter(
        val pastamonId: String,
        val level: Int,
        val freshness: Int,
        val isRare: Boolean,
        val isShiny: Boolean = false
    ) : EncounterResult()
}

/**
 * Fishing rod types
 */
enum class FishingRodType {
    OLD_ROD,
    GOOD_ROD,
    SUPER_ROD
}

/**
 * Info about encounter rates for current location
 */
data class EncounterInfo(
    val canEncounter: Boolean,
    val baseRate: Float,
    val currentModifier: Float,
    val stepsInZone: Int,
    val repelActive: Boolean,
    val availableCount: Int,
    val hasRareEncounters: Boolean
)
