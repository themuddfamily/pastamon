package com.pastamon.domain.model.battle

/**
 * Stats that can be modified during battle.
 * Used for stat stage changes (-6 to +6).
 */
enum class Stat {
    ATTACK,
    DEFENSE,
    SPECIAL_ATTACK,
    SPECIAL_DEFENSE,
    SPEED,
    ACCURACY,
    EVASION;

    /**
     * Returns the stage multiplier for a given stage (-6 to +6).
     * For regular stats: stage 0 = 1.0x, +1 = 1.5x, +2 = 2.0x, etc.
     * For accuracy/evasion: different multipliers apply.
     */
    fun getMultiplier(stage: Int): Float {
        val clampedStage = stage.coerceIn(-6, 6)
        return when (this) {
            ACCURACY, EVASION -> {
                when (clampedStage) {
                    -6 -> 3f / 9f
                    -5 -> 3f / 8f
                    -4 -> 3f / 7f
                    -3 -> 3f / 6f
                    -2 -> 3f / 5f
                    -1 -> 3f / 4f
                    0 -> 1f
                    1 -> 4f / 3f
                    2 -> 5f / 3f
                    3 -> 6f / 3f
                    4 -> 7f / 3f
                    5 -> 8f / 3f
                    6 -> 9f / 3f
                    else -> 1f
                }
            }
            else -> {
                when (clampedStage) {
                    -6 -> 2f / 8f
                    -5 -> 2f / 7f
                    -4 -> 2f / 6f
                    -3 -> 2f / 5f
                    -2 -> 2f / 4f
                    -1 -> 2f / 3f
                    0 -> 1f
                    1 -> 3f / 2f
                    2 -> 4f / 2f
                    3 -> 5f / 2f
                    4 -> 6f / 2f
                    5 -> 7f / 2f
                    6 -> 8f / 2f
                    else -> 1f
                }
            }
        }
    }
}
