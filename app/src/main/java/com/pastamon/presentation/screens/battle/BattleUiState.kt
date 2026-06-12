package com.pastamon.presentation.screens.battle

import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.battle.SauceCoat
import com.pastamon.domain.model.battle.SauceType
import com.pastamon.domain.model.battle.StatusEffect
import com.pastamon.domain.model.pastamon.PastamonType

/**
 * UI state for the battle screen.
 */
data class BattleUiState(
    val playerPastamon: BattlePastamonUi? = null,
    val enemyPastamon: BattlePastamonUi? = null,
    val playerTeam: List<BattlePastamonUi> = emptyList(),
    val playerActiveIndex: Int = 0,
    val enemyTeam: List<BattlePastamonUi> = emptyList(),
    val currentTemperature: Int = 50,
    val availableMoves: List<MoveUi> = emptyList(),
    val battleMessages: List<String> = emptyList(),
    val currentPhase: BattlePhase = BattlePhase.SELECTING_ACTION,
    val canCatch: Boolean = false,
    val result: BattleResult? = null,
    val isWildBattle: Boolean = false,
    val showMoveSelector: Boolean = false,
    val showTeamSelector: Boolean = false,
    val showBagMenu: Boolean = false,
    val bagItems: List<BattleBagItemUi> = emptyList()
)

/**
 * Phases of a battle turn.
 */
enum class BattlePhase {
    /** Player is selecting an action (Fight, Bag, Pastamon, Run) */
    SELECTING_ACTION,

    /** Player is selecting a move from the fight menu */
    SELECTING_MOVE,

    /** Player is selecting a Pastamon to switch to */
    SELECTING_PASTAMON,

    /** Player is selecting an item from the bag */
    SELECTING_ITEM,

    /** Battle animations are playing */
    ANIMATING,

    /** Showing a battle message */
    SHOWING_MESSAGE,

    /** Battle has ended */
    BATTLE_END
}

/**
 * Result of a battle.
 */
sealed class BattleResult {
    /** Player won the battle */
    object Victory : BattleResult()

    /** Player lost the battle */
    object Defeat : BattleResult()

    /** Player successfully fled from battle */
    object Fled : BattleResult()

    /** Player caught the wild Pastamon */
    object Caught : BattleResult()
}

/**
 * UI model for displaying a sauce coating on a Pastamon.
 *
 * @param type The type of sauce applied
 * @param turnsRemaining How many turns the sauce lasts
 * @param effectDescription Human-readable description of the sauce's effect
 */
data class SauceUi(
    val type: SauceType,
    val turnsRemaining: Int,
    val effectDescription: String
) {
    companion object {
        /**
         * Creates a SauceUi from a domain SauceCoat model.
         */
        fun fromSauceCoat(sauceCoat: SauceCoat): SauceUi {
            return SauceUi(
                type = sauceCoat.type,
                turnsRemaining = sauceCoat.turnsRemaining,
                effectDescription = getEffectDescription(sauceCoat.type)
            )
        }

        /**
         * Returns a human-readable description of the sauce's effect.
         */
        private fun getEffectDescription(type: SauceType): String {
            return when (type) {
                SauceType.MARINARA -> "Boosts Fire-type moves by 20%"
                SauceType.ALFREDO -> "Boosts Defense by 20%, reduces Speed by 10%"
                SauceType.PESTO -> "Boosts Speed by 30%"
                SauceType.VODKA -> "Boosts Special Attack by 30%, reduces Accuracy by 10%"
                SauceType.BOLOGNESE -> "Boosts Attack by 30%, reduces Speed by 5%"
                SauceType.PRIMAVERA -> "Heals 1/16 HP per turn, +10% Defense and Speed"
                SauceType.NERO -> "Boosts Dark-type moves by 20%, +10% Defense, -5% Accuracy"
                SauceType.LIMONE -> "Boosts Accuracy by 20%, +10% Speed"
            }
        }
    }
}
