package com.pastamon.domain.model.battle

/**
 * Categories of moves in battle.
 *
 * PHYSICAL - Uses Attack stat vs Defense stat
 * SPECIAL - Uses Special Attack stat vs Special Defense stat
 * STATUS - Does not deal direct damage, applies effects instead
 */
enum class MoveCategory {
    PHYSICAL,
    SPECIAL,
    STATUS
}
