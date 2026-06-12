package com.pastamon.domain.model.battle

/**
 * Volatile status conditions that are removed when switching out.
 * A Pastamon can have multiple volatile statuses at once.
 */
enum class VolatileStatus {
    CONFUSED,
    FLINCHED,
    INFATUATED,
    TRAPPED,
    TAUNTED,
    TORMENTED,
    CURSED,
    LEECH_SEEDED,
    PROTECTED,
    SUBSTITUTE,
    ENCORE,
    CHARGING,      // Charging up a move
    SEMI_INVULNERABLE, // During fly/dig equivalent
    FOCUS_ENERGY,
    DESTINY_BOND,
    PERISH_SONG
}
