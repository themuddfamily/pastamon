package com.pastamon.domain.model.battle

/**
 * Triggers that activate an ability.
 */
enum class AbilityTrigger {
    ON_ENTER,         // When the Pastamon enters battle
    ON_EXIT,          // When the Pastamon leaves battle
    ON_HIT,           // When the Pastamon lands a hit
    ON_DAMAGED,       // When the Pastamon takes damage
    ON_STATUS,        // When a status effect would be applied
    ON_STAT_CHANGE,   // When stats would be modified
    ON_WEATHER,       // When weather changes
    ON_TEMPERATURE,   // When temperature changes
    ON_TURN_START,    // At the start of each turn
    ON_TURN_END,      // At the end of each turn
    END_OF_TURN,      // At the end of turn (alias for ON_TURN_END)
    ON_LOW_HP,        // When HP drops below a threshold
    ON_CONTACT,       // When contact is made (either direction)
    ON_FAINT,         // When the Pastamon faints
    PASSIVE,          // Always active
    ON_MOVE_USE,      // When using any move
    ON_MOVE_USED,     // After using a move (alias for ON_MOVE_USE)
    ON_SAUCE,         // When sauce is applied or removed
    ON_KO,            // When the Pastamon knocks out an opponent
    ON_STATUS_CURE,   // When a status condition is cured
    END_OF_BATTLE     // At the end of battle
}
