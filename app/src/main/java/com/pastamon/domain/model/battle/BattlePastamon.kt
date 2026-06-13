package com.pastamon.domain.model.battle

import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonStats

/**
 * Wrapper for a PastamonInstance during battle.
 * Tracks all battle-specific state that resets when switching out or after battle.
 *
 * @param instance The underlying PastamonInstance
 * @param statStages Current stat stage modifiers (-6 to +6 for each stat)
 * @param currentSauce Active sauce coating, if any
 * @param volatileStatus Set of volatile status conditions
 * @param turnsInBattle How many turns this Pastamon has been active
 * @param badlyPoisonedTurns Turns since BADLY_POISONED was applied; 0 if not badly poisoned
 * @param lastMoveUsed ID of the last move used (for Encore, etc.)
 * @param currentHp Battle-specific HP tracking (separate from instance for damage during battle)
 * @param ability The active ability (if abilities can change mid-battle)
 */
data class BattlePastamon(
    val instance: PastamonInstance,
    val statStages: Map<Stat, Int> = defaultStatStages(),
    val currentSauce: SauceCoat? = null,
    val volatileStatus: Set<VolatileStatus> = emptySet(),
    val turnsInBattle: Int = 0,
    val badlyPoisonedTurns: Int = 0,
    val lastMoveUsed: String? = null,
    val currentHp: Int = instance.currentHp,
    val abilityId: String? = null
) {
    /**
     * Whether this Pastamon has fainted
     */
    val isFainted: Boolean
        get() = currentHp <= 0

    /**
     * Whether this Pastamon can act this turn
     */
    val canAct: Boolean
        get() = !isFainted && !volatileStatus.contains(VolatileStatus.FLINCHED)

    /**
     * Whether this Pastamon is trapped and cannot switch
     */
    val isTrapped: Boolean
        get() = volatileStatus.contains(VolatileStatus.TRAPPED)

    /**
     * Whether this Pastamon is protected this turn
     */
    val isProtected: Boolean
        get() = volatileStatus.contains(VolatileStatus.PROTECTED)

    /**
     * Whether this Pastamon has a substitute active
     */
    val hasSubstitute: Boolean
        get() = volatileStatus.contains(VolatileStatus.SUBSTITUTE)

    /**
     * Gets the stat stage for a specific stat
     */
    fun getStatStage(stat: Stat): Int = statStages[stat] ?: 0

    /**
     * Gets the multiplier for a specific stat based on its stage
     */
    fun getStatMultiplier(stat: Stat): Float {
        val stage = getStatStage(stat)
        return stat.getMultiplier(stage)
    }

    /**
     * Calculates the effective stat value after stage modifiers and sauce effects.
     *
     * @param stat The stat to calculate
     * @param baseValue The base stat value (from calculated effective stats)
     * @return The modified stat value for battle calculations
     */
    fun getEffectiveStat(stat: Stat, baseValue: Int): Int {
        var multiplier = getStatMultiplier(stat)

        // Apply sauce modifiers
        currentSauce?.let { sauce ->
            multiplier *= when (stat) {
                Stat.ATTACK -> 1f
                Stat.SPECIAL_ATTACK -> 1f
                Stat.DEFENSE, Stat.SPECIAL_DEFENSE -> sauce.getDefensiveMultiplier()
                Stat.SPEED -> sauce.getSpeedMultiplier()
                Stat.ACCURACY -> sauce.getAccuracyMultiplier()
                else -> 1f
            }
        }

        return (baseValue * multiplier).toInt().coerceAtLeast(1)
    }

    /**
     * Modifies a stat stage by the given amount, clamped to -6 to +6
     */
    fun modifyStatStage(stat: Stat, amount: Int): BattlePastamon {
        val currentStage = getStatStage(stat)
        val newStage = (currentStage + amount).coerceIn(MIN_STAGE, MAX_STAGE)
        return copy(statStages = statStages + (stat to newStage))
    }

    /**
     * Adds a volatile status
     */
    fun addVolatileStatus(status: VolatileStatus): BattlePastamon {
        return copy(volatileStatus = volatileStatus + status)
    }

    /**
     * Removes a volatile status
     */
    fun removeVolatileStatus(status: VolatileStatus): BattlePastamon {
        return copy(volatileStatus = volatileStatus - status)
    }

    /**
     * Clears all volatile statuses (e.g., when switching out)
     */
    fun clearVolatileStatuses(): BattlePastamon {
        return copy(volatileStatus = emptySet())
    }

    /**
     * Resets stat stages to neutral (e.g., when switching out or by certain moves)
     */
    fun resetStatStages(): BattlePastamon {
        return copy(statStages = defaultStatStages())
    }

    /**
     * Applies sauce coating
     */
    fun applySauce(sauce: SauceCoat): BattlePastamon {
        return copy(currentSauce = sauce)
    }

    /**
     * Removes sauce coating
     */
    fun removeSauce(): BattlePastamon {
        return copy(currentSauce = null)
    }

    /**
     * Ticks down sauce duration and removes if expired
     */
    fun tickSauce(): BattlePastamon {
        val newSauce = currentSauce?.tick()
        return copy(currentSauce = if (newSauce?.isExpired == true) null else newSauce)
    }

    /**
     * Applies damage to this Pastamon
     */
    fun takeDamage(damage: Int): BattlePastamon {
        return copy(currentHp = (currentHp - damage).coerceAtLeast(0))
    }

    /**
     * Heals this Pastamon
     */
    fun heal(amount: Int, maxHp: Int): BattlePastamon {
        return copy(currentHp = (currentHp + amount).coerceAtMost(maxHp))
    }

    /**
     * Increments the turn counter
     */
    fun incrementTurn(): BattlePastamon {
        return copy(turnsInBattle = turnsInBattle + 1)
    }

    /**
     * Sets the last move used
     */
    fun setLastMove(moveId: String): BattlePastamon {
        return copy(lastMoveUsed = moveId)
    }

    /**
     * Prepares this Pastamon for switching out - resets battle state
     */
    fun prepareForSwitchOut(): BattlePastamon {
        return copy(
            statStages = defaultStatStages(),
            volatileStatus = emptySet(),
            turnsInBattle = 0,
            badlyPoisonedTurns = 0,
            lastMoveUsed = null
            // currentSauce persists through switches
        )
    }

    companion object {
        const val MIN_STAGE = -6
        const val MAX_STAGE = 6

        /**
         * Creates default stat stages (all at 0)
         */
        fun defaultStatStages(): Map<Stat, Int> = Stat.entries.associateWith { 0 }

        /**
         * Creates a BattlePastamon from a PastamonInstance
         */
        fun fromInstance(instance: PastamonInstance, abilityId: String? = null): BattlePastamon {
            return BattlePastamon(
                instance = instance,
                currentHp = instance.currentHp,
                abilityId = abilityId
            )
        }
    }
}
