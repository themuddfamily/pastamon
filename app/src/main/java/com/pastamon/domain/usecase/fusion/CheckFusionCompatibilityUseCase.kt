package com.pastamon.domain.usecase.fusion

import com.pastamon.data.datasource.FusionDataSource
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.domain.model.fusion.CatalystType
import com.pastamon.domain.model.fusion.FusionCompatibility
import com.pastamon.domain.model.pastamon.PastamonInstance
import javax.inject.Inject

/**
 * Use case for checking fusion compatibility between two Pastamon.
 * Analyzes the type compatibility, calculates success chance, and returns possible results.
 */
class CheckFusionCompatibilityUseCase @Inject constructor() {

    /**
     * Checks the fusion compatibility between two Pastamon instances.
     *
     * @param pastamon1 First Pastamon instance
     * @param pastamon2 Second Pastamon instance
     * @return FusionCompatibility containing success chance, possible results, and requirements
     */
    operator fun invoke(
        pastamon1: PastamonInstance,
        pastamon2: PastamonInstance
    ): FusionCompatibility {
        // Get species data for both Pastamon
        val species1 = PastamonDataSource.getById(pastamon1.speciesId)
        val species2 = PastamonDataSource.getById(pastamon2.speciesId)

        // If species not found, return incompatible
        if (species1 == null || species2 == null) {
            return FusionCompatibility.incompatible()
        }

        // Check if they're the same Pastamon instance
        if (pastamon1.id == pastamon2.id) {
            return FusionCompatibility.incompatible()
        }

        // Check for incompatible pairs
        if (FusionDataSource.areIncompatible(species1.id, species2.id)) {
            return FusionCompatibility.incompatible()
        }

        // Check for special fusion match first
        val specialFusion = FusionDataSource.findSpecialFusion(species1.id, species2.id)
        if (specialFusion != null) {
            val specialFusionId = FusionDataSource.getSpecialFusionId(specialFusion.resultName)
            return FusionCompatibility.specialFusion(
                resultSpeciesId = specialFusionId,
                fusionTimeHours = specialFusion.fusionTimeHours
            )
        }

        // Get the appropriate fusion rule
        val fusionRule = FusionDataSource.getFusionRule(
            types1 = species1.types,
            types2 = species2.types,
            category1 = species1.category,
            category2 = species2.category
        )

        // Get possible results based on parent types
        val possibleResults = FusionDataSource.getPossibleResults(species1.types, species2.types)

        // If no possible results, return incompatible
        if (possibleResults.isEmpty()) {
            return FusionCompatibility.incompatible()
        }

        return FusionCompatibility(
            successChance = fusionRule.successChance,
            possibleResults = possibleResults,
            fusionTimeHours = fusionRule.getRandomFusionTime(),
            requiredCatalyst = fusionRule.requiredCatalyst
        )
    }

    /**
     * Checks compatibility using just species IDs.
     * Useful for quick compatibility checks without full Pastamon instances.
     *
     * @param speciesId1 First Pastamon species ID
     * @param speciesId2 Second Pastamon species ID
     * @return FusionCompatibility containing success chance, possible results, and requirements
     */
    fun checkBySpeciesId(speciesId1: Int, speciesId2: Int): FusionCompatibility {
        val species1 = PastamonDataSource.getById(speciesId1)
        val species2 = PastamonDataSource.getById(speciesId2)

        if (species1 == null || species2 == null) {
            return FusionCompatibility.incompatible()
        }

        if (FusionDataSource.areIncompatible(speciesId1, speciesId2)) {
            return FusionCompatibility.incompatible()
        }

        // Check for special fusion
        val specialFusion = FusionDataSource.findSpecialFusion(speciesId1, speciesId2)
        if (specialFusion != null) {
            val specialFusionId = FusionDataSource.getSpecialFusionId(specialFusion.resultName)
            return FusionCompatibility.specialFusion(
                resultSpeciesId = specialFusionId,
                fusionTimeHours = specialFusion.fusionTimeHours
            )
        }

        val fusionRule = FusionDataSource.getFusionRule(
            types1 = species1.types,
            types2 = species2.types,
            category1 = species1.category,
            category2 = species2.category
        )

        val possibleResults = FusionDataSource.getPossibleResults(species1.types, species2.types)

        if (possibleResults.isEmpty()) {
            return FusionCompatibility.incompatible()
        }

        return FusionCompatibility(
            successChance = fusionRule.successChance,
            possibleResults = possibleResults,
            fusionTimeHours = fusionRule.getRandomFusionTime(),
            requiredCatalyst = fusionRule.requiredCatalyst
        )
    }

    /**
     * Gets a description of why two Pastamon have a particular compatibility level.
     */
    fun getCompatibilityReason(speciesId1: Int, speciesId2: Int): String {
        val species1 = PastamonDataSource.getById(speciesId1)
        val species2 = PastamonDataSource.getById(speciesId2)

        if (species1 == null || species2 == null) {
            return "One or both species not found."
        }

        if (FusionDataSource.areIncompatible(speciesId1, speciesId2)) {
            return "These Pastamon are fundamentally incompatible and cannot be fused."
        }

        if (FusionDataSource.isSpecialFusion(speciesId1, speciesId2)) {
            return "Special Fusion! These Pastamon can create a unique fusion form!"
        }

        val hasLegendary = species1.isLegendaryOrMythical || species2.isLegendaryOrMythical
        if (hasLegendary) {
            return "Legendary fusion - extremely difficult but potentially powerful results."
        }

        val shareFamily = species1.types.any { type1 ->
            species2.types.any { type2 ->
                FusionDataSource.areInSameTypeFamily(type1, type2)
            }
        }

        return if (shareFamily) {
            "Same type family - high compatibility and quick fusion time."
        } else {
            "Different type families - moderate compatibility with longer fusion time."
        }
    }
}
