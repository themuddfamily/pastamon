package com.pastamon.presentation.screens.battle

/**
 * One-time events that occur during battle.
 * These are consumed by the UI and should not be stored in persistent state.
 */
sealed class BattleEvent {
    /**
     * Show a message in the battle message box.
     */
    data class ShowMessage(val text: String) : BattleEvent()

    /**
     * Play a battle animation.
     */
    data class PlayAnimation(val type: AnimationType) : BattleEvent()

    /**
     * A Pastamon has fainted.
     */
    data class PastamonFainted(val isPlayer: Boolean, val pastamonName: String) : BattleEvent()

    /**
     * Player won the battle.
     */
    data class BattleWon(
        val experienceGained: Int,
        val moneyEarned: Int
    ) : BattleEvent()

    /**
     * Player lost the battle.
     */
    data class BattleLost(val moneyLost: Int) : BattleEvent()

    /**
     * Player caught a wild Pastamon.
     */
    data class PastamonCaught(val pastamonName: String) : BattleEvent()

    /**
     * Player successfully fled from battle.
     */
    object FledSuccessfully : BattleEvent()

    /**
     * Player failed to flee from battle.
     */
    object FleeAttemptFailed : BattleEvent()

    /**
     * Move was super effective.
     */
    object SuperEffective : BattleEvent()

    /**
     * Move was not very effective.
     */
    object NotVeryEffective : BattleEvent()

    /**
     * Move had no effect.
     */
    object NoEffect : BattleEvent()

    /**
     * Critical hit occurred.
     */
    object CriticalHit : BattleEvent()

    /**
     * Attack missed.
     */
    object AttackMissed : BattleEvent()

    /**
     * Sauce was applied to a Pastamon.
     */
    data class SauceApplied(val sauceName: String, val pastamonName: String) : BattleEvent()

    /**
     * Sauce has worn off.
     */
    data class SauceExpired(val sauceName: String, val pastamonName: String) : BattleEvent()

    /**
     * Temperature changed on the battlefield.
     */
    data class TemperatureChanged(val newTemp: Int, val direction: TemperatureDirection) : BattleEvent()

    /**
     * Status condition was inflicted.
     */
    data class StatusInflicted(val status: String, val pastamonName: String) : BattleEvent()

    /**
     * Status condition was cured.
     */
    data class StatusCured(val status: String, val pastamonName: String) : BattleEvent()

    /**
     * Stat stage changed.
     */
    data class StatChanged(
        val statName: String,
        val pastamonName: String,
        val stages: Int,
        val isIncrease: Boolean
    ) : BattleEvent()

    /**
     * Request to switch Pastamon (e.g., after one faints).
     */
    data class SwitchRequired(val isPlayer: Boolean) : BattleEvent()

    /**
     * Pastamon was switched in.
     */
    data class PastamonSwitchedIn(val pastamonName: String, val isPlayer: Boolean) : BattleEvent()

    /**
     * Navigate back from battle.
     */
    object NavigateBack : BattleEvent()
}

/**
 * Types of animations that can play during battle.
 */
enum class AnimationType {
    // Attack animations
    PHYSICAL_ATTACK,
    SPECIAL_ATTACK,
    STATUS_MOVE,

    // Damage/hit animations
    TAKE_DAMAGE,
    CRITICAL_HIT,
    SUPER_EFFECTIVE,

    // Status animations
    FAINT,
    HEAL,
    STAT_RAISE,
    STAT_LOWER,

    // Sauce animations
    SAUCE_APPLY,
    SAUCE_SPLASH,

    // Temperature animations
    TEMPERATURE_RISE,
    TEMPERATURE_DROP,

    // Catch animations
    POKEBALL_THROW,
    POKEBALL_SHAKE,
    CATCH_SUCCESS,
    CATCH_FAIL,

    // Other
    SWITCH_OUT,
    SWITCH_IN,
    FLEE
}

/**
 * Direction of temperature change.
 */
enum class TemperatureDirection {
    HEATING,
    COOLING
}
