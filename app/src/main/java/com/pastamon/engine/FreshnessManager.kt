package com.pastamon.engine

import com.pastamon.domain.model.pastamon.FreshnessLevel
import com.pastamon.domain.model.pastamon.FreshnessStatModifiers
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.usecase.freshness.ApplyFreshnessEffectsUseCase
import com.pastamon.domain.usecase.freshness.CalculateFreshnessDecayUseCase
import com.pastamon.domain.usecase.freshness.DishQuality
import com.pastamon.domain.usecase.freshness.FreshnessDecayInput
import com.pastamon.domain.usecase.freshness.FreshnessRestorationInput
import com.pastamon.domain.usecase.freshness.FreshnessRestorationMethod
import com.pastamon.domain.usecase.freshness.RestoreFreshnessUseCase

/**
 * Tracks freshness state for a single Pastamon.
 *
 * @property pastamonId The ID of the Pastamon being tracked
 * @property lastFreshness The freshness value at last update
 * @property lastUpdateTime Timestamp of last update
 * @property isFrozen Whether freshness decay is currently frozen (refrigerator storage)
 * @property accumulatedDamage Accumulated battle damage since last freshness update
 * @property didFaintSinceUpdate Whether the Pastamon fainted since last update
 * @property stepsSinceUpdate Steps taken since last update
 */
data class FreshnessState(
    val pastamonId: Long,
    val lastFreshness: Float,
    val lastUpdateTime: Long,
    val isFrozen: Boolean = false,
    val accumulatedDamage: Float = 0f,
    val didFaintSinceUpdate: Boolean = false,
    val stepsSinceUpdate: Int = 0
)

/**
 * Event types for freshness restoration.
 */
sealed class FreshnessRestorationEvent {
    /** Player rested at a kitchen location */
    data object KitchenRest : FreshnessRestorationEvent()

    /** Player cooked a meal for the Pastamon */
    data class CookedMeal(val quality: DishQuality) : FreshnessRestorationEvent()

    /** Player used a Fresh Herbs item */
    data object UsedFreshHerbs : FreshnessRestorationEvent()

    /** Player stored Pastamon in refrigerator */
    data object RefrigeratorStorage : FreshnessRestorationEvent()

    /** Player removed Pastamon from refrigerator */
    data object RemovedFromRefrigerator : FreshnessRestorationEvent()
}

/**
 * Manager class for handling the Freshness system.
 *
 * Responsibilities:
 * - Track real-world time for decay calculation
 * - Update freshness for all party Pastamon periodically
 * - Handle freshness restoration events
 * - Check if Pastamon can evolve (freshness > 24%)
 * - Provide freshness modifiers for battle calculations
 */
class FreshnessManager(
    private val calculateDecayUseCase: CalculateFreshnessDecayUseCase = CalculateFreshnessDecayUseCase(),
    private val applyEffectsUseCase: ApplyFreshnessEffectsUseCase = ApplyFreshnessEffectsUseCase(),
    private val restoreFreshnessUseCase: RestoreFreshnessUseCase = RestoreFreshnessUseCase(),
    private val timeProvider: () -> Long = { System.currentTimeMillis() }
) {
    companion object {
        /** Freshness decay per hour of real-world time */
        const val DECAY_PER_HOUR = 1f

        /** Minimum battle decay percentage */
        const val BATTLE_DECAY_MIN = 2f

        /** Maximum battle decay percentage */
        const val BATTLE_DECAY_MAX = 5f

        /** Flat decay penalty for fainting */
        const val FAINT_DECAY = 15f

        /** Number of steps required for 1% decay */
        const val STEPS_PER_DECAY = 1000

        /** Minimum freshness percentage required for evolution */
        const val MIN_FRESHNESS_FOR_EVOLUTION = 25f

        /** Update interval in milliseconds (5 minutes) */
        const val UPDATE_INTERVAL_MS = 300000L
    }

    /** Map of Pastamon ID to their freshness state */
    private val freshnessStates = mutableMapOf<Long, FreshnessState>()

    /** Timestamp of last global update */
    private var lastGlobalUpdate: Long = timeProvider()

    /**
     * Initializes freshness tracking for a Pastamon.
     *
     * @param pastamon The Pastamon to start tracking
     */
    fun initializeFreshness(pastamon: PastamonInstance) {
        val currentTime = timeProvider()
        freshnessStates[pastamon.id] = FreshnessState(
            pastamonId = pastamon.id,
            lastFreshness = pastamon.freshness,
            lastUpdateTime = currentTime,
            isFrozen = false
        )
    }

    /**
     * Initializes freshness tracking for multiple Pastamon (party).
     *
     * @param party The list of Pastamon to start tracking
     */
    fun initializeParty(party: List<PastamonInstance>) {
        party.forEach { initializeFreshness(it) }
    }

    /**
     * Gets the current freshness state for a Pastamon.
     *
     * @param pastamonId The ID of the Pastamon
     * @return The freshness state, or null if not tracked
     */
    fun getFreshnessState(pastamonId: Long): FreshnessState? {
        return freshnessStates[pastamonId]
    }

    /**
     * Calculates the current freshness for a Pastamon, accounting for time decay.
     *
     * @param pastamonId The ID of the Pastamon
     * @return The current freshness percentage, or null if not tracked
     */
    fun getCurrentFreshness(pastamonId: Long): Float? {
        val state = freshnessStates[pastamonId] ?: return null

        // If frozen, return last freshness without decay
        if (state.isFrozen) return state.lastFreshness

        val currentTime = timeProvider()
        val input = FreshnessDecayInput(
            lastFreshness = state.lastFreshness,
            lastUpdateTime = state.lastUpdateTime,
            currentTime = currentTime,
            battleDamageTaken = state.accumulatedDamage,
            didFaint = state.didFaintSinceUpdate,
            stepsTaken = state.stepsSinceUpdate
        )

        return calculateDecayUseCase(input).newFreshness
    }

    /**
     * Gets the freshness level for a Pastamon.
     *
     * @param pastamonId The ID of the Pastamon
     * @return The FreshnessLevel, or null if not tracked
     */
    fun getFreshnessLevel(pastamonId: Long): FreshnessLevel? {
        val freshness = getCurrentFreshness(pastamonId) ?: return null
        return FreshnessLevel.fromPercentage(freshness)
    }

    /**
     * Updates freshness for all tracked Pastamon.
     * Should be called periodically (e.g., every 5 minutes).
     */
    fun updateAllFreshness() {
        val currentTime = timeProvider()

        freshnessStates.forEach { (id, state) ->
            if (!state.isFrozen) {
                val input = FreshnessDecayInput(
                    lastFreshness = state.lastFreshness,
                    lastUpdateTime = state.lastUpdateTime,
                    currentTime = currentTime,
                    battleDamageTaken = state.accumulatedDamage,
                    didFaint = state.didFaintSinceUpdate,
                    stepsTaken = state.stepsSinceUpdate
                )

                val output = calculateDecayUseCase(input)
                freshnessStates[id] = state.copy(
                    lastFreshness = output.newFreshness,
                    lastUpdateTime = currentTime,
                    accumulatedDamage = 0f,
                    didFaintSinceUpdate = false,
                    stepsSinceUpdate = 0
                )
            }
        }

        lastGlobalUpdate = currentTime
    }

    /**
     * Updates freshness for a specific Pastamon and returns the new value.
     *
     * @param pastamonId The ID of the Pastamon to update
     * @return The new freshness value, or null if not tracked
     */
    fun updateFreshness(pastamonId: Long): Float? {
        val state = freshnessStates[pastamonId] ?: return null

        if (state.isFrozen) return state.lastFreshness

        val currentTime = timeProvider()
        val input = FreshnessDecayInput(
            lastFreshness = state.lastFreshness,
            lastUpdateTime = state.lastUpdateTime,
            currentTime = currentTime,
            battleDamageTaken = state.accumulatedDamage,
            didFaint = state.didFaintSinceUpdate,
            stepsTaken = state.stepsSinceUpdate
        )

        val output = calculateDecayUseCase(input)
        freshnessStates[pastamonId] = state.copy(
            lastFreshness = output.newFreshness,
            lastUpdateTime = currentTime,
            accumulatedDamage = 0f,
            didFaintSinceUpdate = false,
            stepsSinceUpdate = 0
        )

        return output.newFreshness
    }

    /**
     * Records battle damage taken by a Pastamon.
     *
     * @param pastamonId The ID of the Pastamon
     * @param damagePercentage The damage taken as a percentage of max HP (0-100+)
     */
    fun recordBattleDamage(pastamonId: Long, damagePercentage: Float) {
        val state = freshnessStates[pastamonId] ?: return
        freshnessStates[pastamonId] = state.copy(
            accumulatedDamage = state.accumulatedDamage + damagePercentage
        )
    }

    /**
     * Records that a Pastamon fainted in battle.
     *
     * @param pastamonId The ID of the Pastamon
     */
    fun recordFaint(pastamonId: Long) {
        val state = freshnessStates[pastamonId] ?: return
        freshnessStates[pastamonId] = state.copy(
            didFaintSinceUpdate = true
        )
    }

    /**
     * Records steps taken (applies to all party Pastamon).
     *
     * @param steps The number of steps taken
     */
    fun recordSteps(steps: Int) {
        freshnessStates.forEach { (id, state) ->
            if (!state.isFrozen) {
                freshnessStates[id] = state.copy(
                    stepsSinceUpdate = state.stepsSinceUpdate + steps
                )
            }
        }
    }

    /**
     * Handles a freshness restoration event.
     *
     * @param pastamonId The ID of the Pastamon to restore
     * @param event The restoration event
     * @return The new freshness value, or null if not tracked
     */
    fun handleRestorationEvent(pastamonId: Long, event: FreshnessRestorationEvent): Float? {
        val state = freshnessStates[pastamonId] ?: return null

        // First update to get current freshness
        val currentFreshness = getCurrentFreshness(pastamonId) ?: return null
        val currentTime = timeProvider()

        return when (event) {
            is FreshnessRestorationEvent.KitchenRest -> {
                val input = FreshnessRestorationInput(
                    currentFreshness = currentFreshness,
                    method = FreshnessRestorationMethod.KITCHEN_REST
                )
                val output = restoreFreshnessUseCase(input)
                updateState(pastamonId, output.newFreshness, currentTime, isFrozen = false)
                output.newFreshness
            }

            is FreshnessRestorationEvent.CookedMeal -> {
                val input = FreshnessRestorationInput(
                    currentFreshness = currentFreshness,
                    method = FreshnessRestorationMethod.COOK_MEAL,
                    dishQuality = event.quality
                )
                val output = restoreFreshnessUseCase(input)
                updateState(pastamonId, output.newFreshness, currentTime, isFrozen = false)
                output.newFreshness
            }

            is FreshnessRestorationEvent.UsedFreshHerbs -> {
                val input = FreshnessRestorationInput(
                    currentFreshness = currentFreshness,
                    method = FreshnessRestorationMethod.FRESH_HERBS_ITEM
                )
                val output = restoreFreshnessUseCase(input)
                updateState(pastamonId, output.newFreshness, currentTime, isFrozen = false)
                output.newFreshness
            }

            is FreshnessRestorationEvent.RefrigeratorStorage -> {
                updateState(pastamonId, currentFreshness, currentTime, isFrozen = true)
                currentFreshness
            }

            is FreshnessRestorationEvent.RemovedFromRefrigerator -> {
                updateState(pastamonId, currentFreshness, currentTime, isFrozen = false)
                currentFreshness
            }
        }
    }

    /**
     * Restores freshness for all party members (e.g., kitchen rest).
     *
     * @param event The restoration event to apply to all
     */
    fun handlePartyRestorationEvent(event: FreshnessRestorationEvent) {
        freshnessStates.keys.toList().forEach { pastamonId ->
            handleRestorationEvent(pastamonId, event)
        }
    }

    /**
     * Checks if a Pastamon can evolve based on freshness.
     * Pastamon with freshness <= 24% (EXPIRED) cannot evolve.
     *
     * @param pastamonId The ID of the Pastamon
     * @return True if evolution is allowed, null if not tracked
     */
    fun canEvolve(pastamonId: Long): Boolean? {
        val freshness = getCurrentFreshness(pastamonId) ?: return null
        return freshness > MIN_FRESHNESS_FOR_EVOLUTION
    }

    /**
     * Gets freshness stat modifiers for battle calculations.
     *
     * @param pastamonId The ID of the Pastamon
     * @return The stat modifiers, or neutral modifiers if not tracked
     */
    fun getBattleModifiers(pastamonId: Long): FreshnessStatModifiers {
        val freshness = getCurrentFreshness(pastamonId) ?: return FreshnessStatModifiers.neutral()
        return FreshnessStatModifiers.fromPercentage(freshness)
    }

    /**
     * Gets the ability effectiveness for a Pastamon.
     *
     * @param pastamonId The ID of the Pastamon
     * @return The ability effectiveness (0.0 to 1.0), or 1.0 if not tracked
     */
    fun getAbilityEffectiveness(pastamonId: Long): Float {
        val freshness = getCurrentFreshness(pastamonId) ?: return 1.0f
        return applyEffectsUseCase.getAbilityEffectiveness(freshness)
    }

    /**
     * Checks if abilities are disabled for a Pastamon.
     *
     * @param pastamonId The ID of the Pastamon
     * @return True if abilities are disabled, false otherwise
     */
    fun areAbilitiesDisabled(pastamonId: Long): Boolean {
        val freshness = getCurrentFreshness(pastamonId) ?: return false
        return applyEffectsUseCase.areAbilitiesDisabled(freshness)
    }

    /**
     * Checks if a periodic update is needed based on time elapsed.
     *
     * @return True if UPDATE_INTERVAL_MS has elapsed since last global update
     */
    fun needsPeriodicUpdate(): Boolean {
        val currentTime = timeProvider()
        return (currentTime - lastGlobalUpdate) >= UPDATE_INTERVAL_MS
    }

    /**
     * Performs periodic update if needed.
     */
    fun performPeriodicUpdateIfNeeded() {
        if (needsPeriodicUpdate()) {
            updateAllFreshness()
        }
    }

    /**
     * Removes a Pastamon from tracking.
     *
     * @param pastamonId The ID of the Pastamon to remove
     */
    fun stopTracking(pastamonId: Long) {
        freshnessStates.remove(pastamonId)
    }

    /**
     * Clears all freshness tracking data.
     */
    fun clearAll() {
        freshnessStates.clear()
    }

    /**
     * Gets all tracked Pastamon IDs.
     *
     * @return Set of tracked Pastamon IDs
     */
    fun getTrackedPastamonIds(): Set<Long> {
        return freshnessStates.keys.toSet()
    }

    /**
     * Gets freshness data for UI display.
     *
     * @param pastamonId The ID of the Pastamon
     * @return A map of freshness data for UI, or null if not tracked
     */
    fun getFreshnessDisplayData(pastamonId: Long): Map<String, Any>? {
        val state = freshnessStates[pastamonId] ?: return null
        val currentFreshness = getCurrentFreshness(pastamonId) ?: return null
        val level = FreshnessLevel.fromPercentage(currentFreshness)

        return mapOf(
            "freshness" to currentFreshness,
            "level" to level.name,
            "description" to level.description,
            "canEvolve" to level.canEvolve,
            "isFrozen" to state.isFrozen,
            "abilityEffectiveness" to level.abilityEffectiveness
        )
    }

    /**
     * Updates internal state for a Pastamon.
     */
    private fun updateState(
        pastamonId: Long,
        newFreshness: Float,
        currentTime: Long,
        isFrozen: Boolean
    ) {
        val state = freshnessStates[pastamonId] ?: return
        freshnessStates[pastamonId] = state.copy(
            lastFreshness = newFreshness,
            lastUpdateTime = currentTime,
            isFrozen = isFrozen,
            accumulatedDamage = 0f,
            didFaintSinceUpdate = false,
            stepsSinceUpdate = 0
        )
    }
}
