package com.pastamon.domain.model.battle

import com.pastamon.domain.model.pastamon.PastamonInstance

/**
 * Sealed class representing the possible outcomes of a battle.
 */
sealed class BattleResult {

    /**
     * Player won the battle.
     *
     * @param experienceGained Total experience points earned
     * @param moneyEarned Prize money (trainer battles only)
     * @param itemsReceived Items obtained after battle
     */
    data class Victory(
        val experienceGained: Int,
        val moneyEarned: Int = 0,
        val itemsReceived: List<String> = emptyList()
    ) : BattleResult()

    /**
     * Player lost the battle (all Pastamon fainted).
     *
     * @param moneyLost Money lost due to defeat
     * @param blackoutLocation Where the player wakes up after blacking out
     */
    data class Defeat(
        val moneyLost: Int,
        val blackoutLocation: String
    ) : BattleResult()

    /**
     * Player fled from a wild battle.
     *
     * @param successful Whether the flee attempt was successful
     * @param attempts Number of flee attempts made
     */
    data class Fled(
        val successful: Boolean,
        val attempts: Int
    ) : BattleResult()

    /**
     * Wild Pastamon was successfully caught.
     *
     * @param caughtPastamon The PastamonInstance that was caught
     * @param ballUsed ID of the ball used to catch
     * @param criticalCapture Whether it was a critical capture
     * @param shakeCount Number of shakes before capture (0-3, 3 = caught)
     */
    data class Caught(
        val caughtPastamon: PastamonInstance,
        val ballUsed: String,
        val criticalCapture: Boolean = false,
        val shakeCount: Int = 3
    ) : BattleResult()

    /**
     * Battle was interrupted or cancelled (e.g., connection lost in online battle)
     *
     * @param reason Description of why the battle ended
     */
    data class Interrupted(
        val reason: String
    ) : BattleResult()

    /**
     * Whether this result is a win condition for the player
     */
    val isPlayerWin: Boolean
        get() = this is Victory || this is Caught

    /**
     * Whether this result is a loss condition for the player
     */
    val isPlayerLoss: Boolean
        get() = this is Defeat

    /**
     * Whether this result ends the battle normally (no interruption)
     */
    val isNormalEnding: Boolean
        get() = this !is Interrupted
}
