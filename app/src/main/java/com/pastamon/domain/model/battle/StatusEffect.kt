package com.pastamon.domain.model.battle

/**
 * Non-volatile status effects that persist until cured or battle ends.
 * A Pastamon can only have one non-volatile status at a time.
 *
 * BURNED - Takes damage each turn, physical attack reduced
 * FROZEN - Cannot move, may thaw randomly or when hit by fire
 * PARALYZED - Speed reduced, chance to be fully paralyzed each turn
 * POISONED - Takes damage each turn
 * BADLY_POISONED - Takes increasing damage each turn
 * SOGGY - Sleep equivalent; cannot move, wakes after several turns
 * CONFUSED - May hurt itself instead of attacking
 */
enum class StatusEffect {
    BURNED,
    FROZEN,
    PARALYZED,
    POISONED,
    BADLY_POISONED,
    SOGGY,
    CONFUSED;

    /**
     * Whether this status prevents the Pastamon from acting
     */
    val preventsAction: Boolean
        get() = this in listOf(FROZEN, SOGGY)

    /**
     * Whether this status deals damage over time
     */
    val dealsDamageOverTime: Boolean
        get() = this in listOf(BURNED, POISONED, BADLY_POISONED)
}
