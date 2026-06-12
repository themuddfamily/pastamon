package com.pastamon.domain.model.fusion

/**
 * Represents the compatibility analysis between two Pastamon for fusion.
 * Contains all the information needed to determine if a fusion can proceed.
 *
 * @property successChance Probability of fusion success (0.0 to 1.0)
 * @property possibleResults List of possible species IDs that could result from the fusion
 * @property fusionTimeHours Time required for the fusion to complete in hours
 * @property requiredCatalyst The type of Fusion Flour required for this fusion
 */
data class FusionCompatibility(
    val successChance: Float,
    val possibleResults: List<Int>,
    val fusionTimeHours: Int,
    val requiredCatalyst: String
) {
    init {
        require(successChance in 0f..1f) { "Success chance must be between 0.0 and 1.0" }
        require(fusionTimeHours > 0) { "Fusion time must be positive" }
        require(possibleResults.isNotEmpty()) { "Must have at least one possible result" }
    }

    /**
     * Success chance as a percentage (0-100)
     */
    val successPercentage: Int
        get() = (successChance * 100).toInt()

    /**
     * Whether the fusion has a high chance of success (>= 70%)
     */
    val isHighChance: Boolean
        get() = successChance >= 0.7f

    /**
     * Whether the fusion has a low chance of success (< 30%)
     */
    val isLowChance: Boolean
        get() = successChance < 0.3f

    /**
     * Formatted time display string
     */
    val timeDisplayString: String
        get() = when {
            fusionTimeHours < 1 -> "Less than 1 hour"
            fusionTimeHours == 1 -> "1 hour"
            fusionTimeHours == 24 -> "1 day"
            fusionTimeHours > 24 -> "${fusionTimeHours / 24} days, ${fusionTimeHours % 24} hours"
            else -> "$fusionTimeHours hours"
        }

    /**
     * Whether this fusion requires a special catalyst
     */
    val requiresSpecialCatalyst: Boolean
        get() = requiredCatalyst != CatalystType.STANDARD_FUSION_FLOUR

    companion object {
        /**
         * Creates a compatibility result for same-type family fusions
         */
        fun sameTypeFamily(possibleResults: List<Int>): FusionCompatibility = FusionCompatibility(
            successChance = 0.8f,
            possibleResults = possibleResults,
            fusionTimeHours = (1..4).random(),
            requiredCatalyst = CatalystType.STANDARD_FUSION_FLOUR
        )

        /**
         * Creates a compatibility result for different-type fusions
         */
        fun differentTypes(possibleResults: List<Int>): FusionCompatibility = FusionCompatibility(
            successChance = 0.5f,
            possibleResults = possibleResults,
            fusionTimeHours = (4..12).random(),
            requiredCatalyst = CatalystType.PREMIUM_FUSION_FLOUR
        )

        /**
         * Creates a compatibility result for legendary involvement
         */
        fun legendaryFusion(possibleResults: List<Int>): FusionCompatibility = FusionCompatibility(
            successChance = 0.1f,
            possibleResults = possibleResults,
            fusionTimeHours = 24,
            requiredCatalyst = CatalystType.LEGENDARY_FUSION_FLOUR
        )

        /**
         * Creates a compatibility result for special fusions
         */
        fun specialFusion(resultSpeciesId: Int, fusionTimeHours: Int): FusionCompatibility = FusionCompatibility(
            successChance = 1.0f,
            possibleResults = listOf(resultSpeciesId),
            fusionTimeHours = fusionTimeHours,
            requiredCatalyst = CatalystType.GOLDEN_FUSION_FLOUR
        )

        /**
         * Creates an incompatible result
         */
        fun incompatible(): FusionCompatibility = FusionCompatibility(
            successChance = 0f,
            possibleResults = listOf(0),
            fusionTimeHours = Int.MAX_VALUE,
            requiredCatalyst = CatalystType.NONE
        )
    }
}

/**
 * Types of Fusion Flour catalysts available in the game.
 */
object CatalystType {
    const val NONE = "None"
    const val STANDARD_FUSION_FLOUR = "Standard Fusion Flour"
    const val PREMIUM_FUSION_FLOUR = "Premium Fusion Flour"
    const val GOLDEN_FUSION_FLOUR = "Golden Fusion Flour"
    const val LEGENDARY_FUSION_FLOUR = "Legendary Fusion Flour"

    /**
     * All available catalyst types (excluding NONE)
     */
    val allCatalysts = listOf(
        STANDARD_FUSION_FLOUR,
        PREMIUM_FUSION_FLOUR,
        GOLDEN_FUSION_FLOUR,
        LEGENDARY_FUSION_FLOUR
    )
}
