package com.pastamon.domain.usecase.battle

import com.pastamon.domain.model.pastamon.PastamonType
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
 * Type matchup system uses a rock-paper-scissors style with Pastamon's
 * food-themed and elemental types.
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
        var multiplier = 1f

        for (defenderType in defenderTypes) {
            multiplier *= getTypeMultiplier(attackType, defenderType)
        }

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

    /**
     * Gets the type multiplier for a single type matchup.
     * Returns 2.0 for super effective, 0.5 for not very effective,
     * 0.0 for immune, and 1.0 for neutral.
     */
    private fun getTypeMultiplier(attackType: PastamonType, defenderType: PastamonType): Float {
        return typeChart[attackType]?.get(defenderType) ?: 1f
    }

    companion object {
        /**
         * Type effectiveness chart.
         * Maps attacking type -> defending type -> multiplier
         *
         * Food-based type interactions:
         * - WHEAT: Strong vs ICE (warm carbs), weak vs FIRE (burns), BUG (pests)
         * - CHEESE: Strong vs WHEAT (topping), weak vs FIRE (burns), CREAM (similar)
         * - MEAT: Strong vs VEGETABLE, weak vs HERB (seasoning overpowers)
         * - TOMATO: Strong vs CHEESE (classic combo), weak vs FIRE (dries out)
         * - CREAM: Strong vs FIRE (extinguishes), weak vs ICE (solidifies)
         * - HERB: Strong vs MEAT (enhances), weak vs FIRE (wilts)
         * - VEGETABLE: Strong vs WATER, weak vs ICE (freezes), BUG (pests)
         * - EGG: Strong vs DARK (dawn breaks darkness), weak vs FIRE
         * - POTATO: Strong vs ELECTRIC (ground), weak vs WATER (soggy)
         * - RICE: Strong vs WATER (absorbs), weak vs BUG (pests)
         * - PASTRY: Strong vs CREAM (pairs well), weak vs WATER (soggy)
         *
         * Elemental type interactions follow more traditional patterns.
         */
        private val typeChart: Map<PastamonType, Map<PastamonType, Float>> = mapOf(
            // Primary Food Types
            PastamonType.WHEAT to mapOf(
                PastamonType.ICE to 2f,
                PastamonType.WATER to 0.5f,
                PastamonType.FIRE to 0.5f,
                PastamonType.BUG to 0.5f
            ),
            PastamonType.CHEESE to mapOf(
                PastamonType.WHEAT to 2f,
                PastamonType.VEGETABLE to 2f,
                PastamonType.FIRE to 0.5f,
                PastamonType.CREAM to 0.5f
            ),
            PastamonType.MEAT to mapOf(
                PastamonType.VEGETABLE to 2f,
                PastamonType.WHEAT to 2f,
                PastamonType.HERB to 0.5f,
                PastamonType.FIRE to 0.5f
            ),
            PastamonType.TOMATO to mapOf(
                PastamonType.CHEESE to 2f,
                PastamonType.WHEAT to 2f,
                PastamonType.FIRE to 0.5f,
                PastamonType.ICE to 0.5f
            ),
            PastamonType.CREAM to mapOf(
                PastamonType.FIRE to 2f,
                PastamonType.WHEAT to 2f,
                PastamonType.ICE to 0.5f,
                PastamonType.CHEESE to 0.5f
            ),
            PastamonType.HERB to mapOf(
                PastamonType.MEAT to 2f,
                PastamonType.WATER to 2f,
                PastamonType.FIRE to 0.5f,
                PastamonType.ICE to 0.5f
            ),
            PastamonType.VEGETABLE to mapOf(
                PastamonType.WATER to 2f,
                PastamonType.POTATO to 2f,
                PastamonType.ICE to 0.5f,
                PastamonType.BUG to 0.5f,
                PastamonType.FIRE to 0.5f
            ),
            PastamonType.EGG to mapOf(
                PastamonType.DARK to 2f,
                PastamonType.PSYCHIC to 2f,
                PastamonType.FIRE to 0.5f,
                PastamonType.STEEL to 0.5f
            ),
            PastamonType.POTATO to mapOf(
                PastamonType.ELECTRIC to 2f,
                PastamonType.FIRE to 2f,
                PastamonType.WATER to 0.5f,
                PastamonType.ICE to 0.5f
            ),
            PastamonType.RICE to mapOf(
                PastamonType.WATER to 2f,
                PastamonType.MEAT to 2f,
                PastamonType.BUG to 0.5f,
                PastamonType.FIRE to 0.5f
            ),
            PastamonType.PASTRY to mapOf(
                PastamonType.CREAM to 2f,
                PastamonType.EGG to 2f,
                PastamonType.WATER to 0.5f,
                PastamonType.FIRE to 0.5f
            ),

            // Secondary Elemental Types
            PastamonType.FIRE to mapOf(
                PastamonType.ICE to 2f,
                PastamonType.HERB to 2f,
                PastamonType.BUG to 2f,
                PastamonType.STEEL to 2f,
                PastamonType.WATER to 0.5f,
                PastamonType.FIRE to 0.5f,
                PastamonType.POTATO to 0.5f
            ),
            PastamonType.ICE to mapOf(
                PastamonType.VEGETABLE to 2f,
                PastamonType.HERB to 2f,
                PastamonType.AIR to 2f,
                PastamonType.FIRE to 0.5f,
                PastamonType.ICE to 0.5f,
                PastamonType.STEEL to 0.5f,
                PastamonType.WATER to 0.5f
            ),
            PastamonType.ELECTRIC to mapOf(
                PastamonType.WATER to 2f,
                PastamonType.AIR to 2f,
                PastamonType.POTATO to 0f,    // Grounded, immune
                PastamonType.ELECTRIC to 0.5f
            ),
            PastamonType.DARK to mapOf(
                PastamonType.PSYCHIC to 2f,
                PastamonType.LIGHT to 0.5f,
                PastamonType.DARK to 0.5f
            ),
            PastamonType.LIGHT to mapOf(
                PastamonType.DARK to 2f,
                PastamonType.BUG to 2f,
                PastamonType.LIGHT to 0.5f,
                PastamonType.STEEL to 0.5f
            ),
            PastamonType.PSYCHIC to mapOf(
                PastamonType.MEAT to 2f,
                PastamonType.DARK to 0f,      // Immune
                PastamonType.PSYCHIC to 0.5f,
                PastamonType.STEEL to 0.5f
            ),
            PastamonType.STEEL to mapOf(
                PastamonType.ICE to 2f,
                PastamonType.PASTRY to 2f,
                PastamonType.FIRE to 0.5f,
                PastamonType.STEEL to 0.5f,
                PastamonType.WATER to 0.5f,
                PastamonType.ELECTRIC to 0.5f
            ),
            PastamonType.AIR to mapOf(
                PastamonType.HERB to 2f,
                PastamonType.BUG to 2f,
                PastamonType.VEGETABLE to 2f,
                PastamonType.ELECTRIC to 0.5f,
                PastamonType.STEEL to 0.5f,
                PastamonType.ICE to 0.5f
            ),
            PastamonType.WATER to mapOf(
                PastamonType.FIRE to 2f,
                PastamonType.POTATO to 2f,
                PastamonType.HERB to 0.5f,
                PastamonType.WATER to 0.5f,
                PastamonType.RICE to 0.5f
            ),
            PastamonType.BUG to mapOf(
                PastamonType.WHEAT to 2f,
                PastamonType.HERB to 2f,
                PastamonType.PSYCHIC to 2f,
                PastamonType.FIRE to 0.5f,
                PastamonType.AIR to 0.5f,
                PastamonType.STEEL to 0.5f
            )
        )
    }
}
