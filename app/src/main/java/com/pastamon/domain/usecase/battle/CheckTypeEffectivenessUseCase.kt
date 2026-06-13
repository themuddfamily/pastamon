package com.pastamon.domain.usecase.battle

import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.engine.battle.TypeChart
import javax.inject.Inject

/**
 * Result of type effectiveness check.
 *
 * @property multiplier The effectiveness multiplier (0.0, 0.25, 0.5, 1.0, 2.0, or 4.0)
 * @property message The effectiveness message to display
 */
data class EffectivenessResult(
    val multiplier: Float,
    val message: String?
)

/**
 * Use case for checking type effectiveness in battle.
 * Determines how effective an attack type is against defender types.
 *
 * This use case is a thin wrapper around [TypeChart], which is the single
 * source of truth for type-matchup multipliers. This class only adds the
 * battle-message tiering on top of those multipliers; it no longer holds its
 * own (previously divergent) effectiveness table.
 */
class CheckTypeEffectivenessUseCase @Inject constructor() {

    /**
     * Checks type effectiveness of an attack against defender types.
     *
     * @param attackType The type of the attacking move
     * @param defenderTypes The types of the defending Pastamon (1-2 types)
     * @return EffectivenessResult with multiplier and message
     */
    operator fun invoke(
        attackType: PastamonType,
        defenderTypes: List<PastamonType>
    ): EffectivenessResult {
        // Numeric multipliers come exclusively from TypeChart (single source of truth).
        val multiplier = TypeChart.getEffectiveness(attackType, defenderTypes)

        val message = when {
            multiplier == 0f -> "It has no effect..."
            multiplier < 0.5f -> "It's barely effective..."
            multiplier < 1f -> "It's not very effective..."
            multiplier > 2f -> "It's devastatingly effective!"
            multiplier > 1f -> "It's super effective!"
            else -> null
        }

        return EffectivenessResult(multiplier, message)
    }
}
