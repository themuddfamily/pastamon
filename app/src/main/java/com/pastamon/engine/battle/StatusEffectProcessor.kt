package com.pastamon.engine.battle

import com.pastamon.domain.model.battle.StatusEffect
import com.pastamon.domain.model.pastamon.PastamonType
import kotlin.random.Random

/**
 * Processes status effects during Pastamon battles.
 *
 * Status effects:
 * - BURNED: Damage at end of turn, ATK reduced
 * - FROZEN: Can't move (chance to thaw)
 * - PARALYZED: 25% chance to skip turn, SPD reduced
 * - POISONED: Damage at end of turn
 * - BADLY_POISONED: Increasing damage each turn
 * - SOGGY: Asleep equivalent; cannot move, wakes after several turns
 * - CONFUSED: May hit self instead of target
 */
object StatusEffectProcessor {

    /** Burn damage as percentage of max HP per turn */
    const val BURN_DAMAGE_PERCENT = 0.0625f  // 1/16

    /** Burn attack reduction multiplier */
    const val BURN_ATTACK_MULTIPLIER = 0.5f

    /** Base poison damage as percentage of max HP per turn */
    const val POISON_DAMAGE_PERCENT = 0.125f  // 1/8

    /** Bad poison starting damage as percentage of max HP */
    const val BAD_POISON_BASE_DAMAGE_PERCENT = 0.0625f  // 1/16

    /** Chance to thaw from Frozen status each turn */
    const val THAW_CHANCE = 0.2f  // 20%

    /** Chance for paralyzed Pastamon to be fully paralyzed */
    const val PARALYSIS_SKIP_CHANCE = 0.25f  // 25%

    /** Speed reduction when paralyzed */
    const val PARALYSIS_SPEED_MULTIPLIER = 0.5f

    /** Chance to wake from Soggy status each turn (after minimum turns) */
    const val WAKE_CHANCE = 0.33f  // 33%

    /** Minimum turns for Soggy status */
    const val SOGGY_MIN_TURNS = 1

    /** Maximum turns for Soggy status */
    const val SOGGY_MAX_TURNS = 3

    /** Chance to hit self when confused */
    const val CONFUSION_SELF_HIT_CHANCE = 0.33f  // 33%

    /** Minimum turns for Confusion */
    const val CONFUSION_MIN_TURNS = 2

    /** Maximum turns for Confusion */
    const val CONFUSION_MAX_TURNS = 5

    /** Self-hit base power when confused */
    const val CONFUSION_SELF_HIT_POWER = 40

    /**
     * Tracks the state of a status effect with additional data.
     */
    data class StatusState(
        val effect: StatusEffect,
        val turnsActive: Int = 0,
        val additionalData: Int = 0  // Used for bad poison counter, soggy/confusion turn limit
    ) {
        /**
         * Creates a new StatusState with incremented turn counter.
         */
        fun tick(): StatusState = copy(turnsActive = turnsActive + 1)

        /**
         * Creates a new StatusState with incremented additional data.
         */
        fun incrementData(): StatusState = copy(additionalData = additionalData + 1)
    }

    /**
     * Result of processing a status effect at the start of a turn.
     */
    data class TurnStartResult(
        val canAct: Boolean,
        val message: String? = null,
        val statusCured: Boolean = false,
        val updatedStatus: StatusState? = null
    )

    /**
     * Result of processing a status effect at the end of a turn.
     */
    data class TurnEndResult(
        val damage: Int = 0,
        val healing: Int = 0,
        val message: String? = null,
        val statusCured: Boolean = false,
        val updatedStatus: StatusState? = null
    )

    /**
     * Creates initial status state when a status effect is applied.
     *
     * @param effect The status effect being applied
     * @param random Random instance for duration calculation
     * @return Initial StatusState for the effect
     */
    fun createStatusState(
        effect: StatusEffect,
        random: Random = Random.Default
    ): StatusState {
        val additionalData = when (effect) {
            StatusEffect.SOGGY -> random.nextInt(SOGGY_MIN_TURNS, SOGGY_MAX_TURNS + 1)
            StatusEffect.CONFUSED -> random.nextInt(CONFUSION_MIN_TURNS, CONFUSION_MAX_TURNS + 1)
            StatusEffect.BADLY_POISONED -> 1  // Starting multiplier
            else -> 0
        }

        return StatusState(
            effect = effect,
            turnsActive = 0,
            additionalData = additionalData
        )
    }

    /**
     * Checks if a status effect can be applied to a Pastamon.
     *
     * @param effect The status effect to apply
     * @param currentStatus Current status (if any)
     * @param pastamonTypes Types of the Pastamon
     * @return True if the status can be applied
     */
    fun canApplyStatus(
        effect: StatusEffect,
        currentStatus: StatusState?,
        pastamonTypes: List<PastamonType>
    ): Boolean {
        // Can't have multiple non-volatile statuses
        if (currentStatus != null && currentStatus.effect != StatusEffect.CONFUSED) {
            // Confusion is volatile and can stack with non-volatile
            if (effect != StatusEffect.CONFUSED) {
                return false
            }
        }

        // Type immunities
        return when (effect) {
            StatusEffect.BURNED -> {
                // Fire types are immune to burn
                PastamonType.FIRE !in pastamonTypes
            }
            StatusEffect.FROZEN -> {
                // Ice types are immune to freeze
                PastamonType.ICE !in pastamonTypes
            }
            StatusEffect.POISONED, StatusEffect.BADLY_POISONED -> {
                // Steel types are immune to poison
                PastamonType.STEEL !in pastamonTypes
            }
            StatusEffect.PARALYZED -> {
                // Electric types are immune to paralysis
                PastamonType.ELECTRIC !in pastamonTypes
            }
            StatusEffect.SOGGY -> {
                // Water types are immune to soggy (they're comfortable wet)
                PastamonType.WATER !in pastamonTypes
            }
            StatusEffect.CONFUSED -> true  // No type immunity to confusion
        }
    }

    /**
     * Processes status effects at the start of a turn.
     * Determines if the Pastamon can act and handles turn-based curing.
     *
     * @param status Current status state
     * @param random Random instance for chance calculations
     * @return TurnStartResult with action permission and status updates
     */
    fun processTurnStart(
        status: StatusState?,
        random: Random = Random.Default
    ): TurnStartResult {
        if (status == null) {
            return TurnStartResult(canAct = true)
        }

        return when (status.effect) {
            StatusEffect.FROZEN -> {
                // Chance to thaw
                if (random.nextFloat() < THAW_CHANCE) {
                    TurnStartResult(
                        canAct = true,
                        message = "The Pastamon thawed out!",
                        statusCured = true,
                        updatedStatus = null
                    )
                } else {
                    TurnStartResult(
                        canAct = false,
                        message = "The Pastamon is frozen solid!",
                        updatedStatus = status.tick()
                    )
                }
            }
            StatusEffect.PARALYZED -> {
                // Chance to be fully paralyzed
                if (random.nextFloat() < PARALYSIS_SKIP_CHANCE) {
                    TurnStartResult(
                        canAct = false,
                        message = "The Pastamon is paralyzed! It can't move!",
                        updatedStatus = status.tick()
                    )
                } else {
                    TurnStartResult(
                        canAct = true,
                        updatedStatus = status.tick()
                    )
                }
            }
            StatusEffect.SOGGY -> {
                // Check if we've reached the turn limit
                if (status.turnsActive >= status.additionalData) {
                    // Try to wake up
                    if (random.nextFloat() < WAKE_CHANCE || status.turnsActive >= SOGGY_MAX_TURNS) {
                        TurnStartResult(
                            canAct = true,
                            message = "The Pastamon dried off and woke up!",
                            statusCured = true,
                            updatedStatus = null
                        )
                    } else {
                        TurnStartResult(
                            canAct = false,
                            message = "The Pastamon is too soggy to move!",
                            updatedStatus = status.tick()
                        )
                    }
                } else {
                    TurnStartResult(
                        canAct = false,
                        message = "The Pastamon is too soggy to move!",
                        updatedStatus = status.tick()
                    )
                }
            }
            StatusEffect.CONFUSED -> {
                // Check if confusion ends
                if (status.turnsActive >= status.additionalData) {
                    TurnStartResult(
                        canAct = true,
                        message = "The Pastamon snapped out of confusion!",
                        statusCured = true,
                        updatedStatus = null
                    )
                } else {
                    // Confusion allows action but may cause self-hit
                    TurnStartResult(
                        canAct = true,
                        message = "The Pastamon is confused!",
                        updatedStatus = status.tick()
                    )
                }
            }
            else -> {
                // Other statuses don't prevent action at turn start
                TurnStartResult(
                    canAct = true,
                    updatedStatus = status.tick()
                )
            }
        }
    }

    /**
     * Checks if a confused Pastamon hits itself.
     *
     * @param status Current status state (should be CONFUSED)
     * @param level Level of the Pastamon (for damage calculation)
     * @param attack Attack stat of the Pastamon
     * @param defense Defense stat of the Pastamon
     * @param random Random instance
     * @return Pair of (hits self, damage dealt)
     */
    fun checkConfusionSelfHit(
        status: StatusState?,
        level: Int,
        attack: Int,
        defense: Int,
        random: Random = Random.Default
    ): Pair<Boolean, Int> {
        if (status?.effect != StatusEffect.CONFUSED) {
            return Pair(false, 0)
        }

        if (random.nextFloat() < CONFUSION_SELF_HIT_CHANCE) {
            // Calculate damage using the standard damage formula with 40 base power
            // Formula: ((2 * level / 5 + 2) * power * atk / def) / 50 + 2
            val levelFactor = (2.0f * level / 5.0f) + 2.0f
            val statRatio = attack.toFloat() / defense.coerceAtLeast(1).toFloat()
            val baseDamage = ((levelFactor * CONFUSION_SELF_HIT_POWER * statRatio) / 50.0f) + 2.0f
            val damage = baseDamage.toInt().coerceAtLeast(1)
            return Pair(true, damage)
        }

        return Pair(false, 0)
    }

    /**
     * Processes status effects at the end of a turn.
     * Handles damage over time effects.
     *
     * @param status Current status state
     * @param maxHp Maximum HP of the Pastamon
     * @return TurnEndResult with damage and status updates
     */
    fun processTurnEnd(
        status: StatusState?,
        maxHp: Int
    ): TurnEndResult {
        if (status == null) {
            return TurnEndResult()
        }

        return when (status.effect) {
            StatusEffect.BURNED -> {
                val damage = (maxHp * BURN_DAMAGE_PERCENT).toInt().coerceAtLeast(1)
                TurnEndResult(
                    damage = damage,
                    message = "The Pastamon is hurt by its burn!",
                    updatedStatus = status
                )
            }
            StatusEffect.POISONED -> {
                val damage = (maxHp * POISON_DAMAGE_PERCENT).toInt().coerceAtLeast(1)
                TurnEndResult(
                    damage = damage,
                    message = "The Pastamon is hurt by poison!",
                    updatedStatus = status
                )
            }
            StatusEffect.BADLY_POISONED -> {
                // Bad poison increases each turn
                val multiplier = status.additionalData.coerceAtMost(15)  // Cap at 15x
                val damage = (maxHp * BAD_POISON_BASE_DAMAGE_PERCENT * multiplier).toInt().coerceAtLeast(1)
                TurnEndResult(
                    damage = damage,
                    message = "The Pastamon is hurt by toxic poison!",
                    updatedStatus = status.incrementData()
                )
            }
            else -> {
                TurnEndResult(updatedStatus = status)
            }
        }
    }

    /**
     * Gets the attack multiplier for a status effect.
     * Currently only burn affects attack.
     */
    fun getAttackMultiplier(status: StatusState?): Float {
        return if (status?.effect == StatusEffect.BURNED) {
            BURN_ATTACK_MULTIPLIER
        } else {
            1.0f
        }
    }

    /**
     * Gets the speed multiplier for a status effect.
     * Currently only paralysis affects speed.
     */
    fun getSpeedMultiplier(status: StatusState?): Float {
        return if (status?.effect == StatusEffect.PARALYZED) {
            PARALYSIS_SPEED_MULTIPLIER
        } else {
            1.0f
        }
    }

    /**
     * Checks if a Fire move would thaw a frozen Pastamon.
     *
     * @param status Current status state
     * @param moveType Type of the move being used on/by the Pastamon
     * @return True if the Pastamon should thaw
     */
    fun checkFireThaw(status: StatusState?, moveType: PastamonType): Boolean {
        return status?.effect == StatusEffect.FROZEN && moveType == PastamonType.FIRE
    }

    /**
     * Cures a status effect.
     */
    fun cureStatus(): StatusState? = null

    /**
     * Gets a description of a status effect.
     */
    fun getStatusDescription(effect: StatusEffect): String {
        return when (effect) {
            StatusEffect.BURNED -> "Burns deal 1/16 max HP damage each turn and halve physical attack power."
            StatusEffect.FROZEN -> "Frozen Pastamon cannot move. They have a 20% chance to thaw each turn or when hit by Fire moves."
            StatusEffect.PARALYZED -> "Paralyzed Pastamon have their speed halved and a 25% chance to be unable to move each turn."
            StatusEffect.POISONED -> "Poisoned Pastamon take 1/8 max HP damage at the end of each turn."
            StatusEffect.BADLY_POISONED -> "Badly poisoned Pastamon take increasing damage each turn, starting at 1/16 and increasing by 1/16 each turn."
            StatusEffect.SOGGY -> "Soggy Pastamon are too waterlogged to move for 1-3 turns, similar to sleep."
            StatusEffect.CONFUSED -> "Confused Pastamon have a 33% chance to hit themselves instead of the target for 2-5 turns."
        }
    }

    /**
     * Gets the icon/indicator for a status effect.
     */
    fun getStatusIndicator(effect: StatusEffect): String {
        return when (effect) {
            StatusEffect.BURNED -> "BRN"
            StatusEffect.FROZEN -> "FRZ"
            StatusEffect.PARALYZED -> "PAR"
            StatusEffect.POISONED -> "PSN"
            StatusEffect.BADLY_POISONED -> "TOX"
            StatusEffect.SOGGY -> "SLP"
            StatusEffect.CONFUSED -> "CNF"
        }
    }
}
