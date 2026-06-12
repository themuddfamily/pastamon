package com.pastamon.domain.model.fusion

import com.pastamon.domain.model.pastamon.PastamonStats

/**
 * Represents the result of a completed fusion.
 * Contains all the inherited traits and stats for the new Pastamon.
 *
 * @property resultSpeciesId The species ID of the resulting Pastamon
 * @property inheritedMoves List of moves inherited from parents (2 from each)
 * @property inheritedAbility The ability inherited from one of the parents
 * @property baseStats Averaged base stats from parents with variance applied
 * @property isSpecialFusion Whether this is a unique special fusion form
 * @property fusionFormName Special name for unique fusion forms (null for regular fusions)
 */
data class FusionResult(
    val resultSpeciesId: Int,
    val inheritedMoves: List<String>,
    val inheritedAbility: String,
    val baseStats: PastamonStats,
    val isSpecialFusion: Boolean,
    val fusionFormName: String? = null
) {
    init {
        require(inheritedMoves.size <= 4) { "Cannot inherit more than 4 moves" }
        require(resultSpeciesId > 0) { "Result species ID must be positive" }
        if (isSpecialFusion) {
            require(fusionFormName != null) { "Special fusions must have a fusion form name" }
        }
    }

    /**
     * The display name for this fusion result
     */
    val displayName: String
        get() = fusionFormName ?: "Fused Pastamon #$resultSpeciesId"

    /**
     * Whether this fusion created a completely new form
     */
    val isNewForm: Boolean
        get() = isSpecialFusion && fusionFormName != null

    companion object {
        /**
         * Creates a regular fusion result
         */
        fun regular(
            resultSpeciesId: Int,
            inheritedMoves: List<String>,
            inheritedAbility: String,
            baseStats: PastamonStats
        ): FusionResult = FusionResult(
            resultSpeciesId = resultSpeciesId,
            inheritedMoves = inheritedMoves,
            inheritedAbility = inheritedAbility,
            baseStats = baseStats,
            isSpecialFusion = false,
            fusionFormName = null
        )

        /**
         * Creates a special fusion result with a unique form
         */
        fun special(
            resultSpeciesId: Int,
            fusionFormName: String,
            inheritedMoves: List<String>,
            inheritedAbility: String,
            baseStats: PastamonStats
        ): FusionResult = FusionResult(
            resultSpeciesId = resultSpeciesId,
            inheritedMoves = inheritedMoves,
            inheritedAbility = inheritedAbility,
            baseStats = baseStats,
            isSpecialFusion = true,
            fusionFormName = fusionFormName
        )
    }
}
