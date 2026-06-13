package com.pastamon.domain.usecase.fusion

import com.pastamon.data.datasource.FusionDataSource
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.domain.model.fusion.FusionPair
import com.pastamon.domain.model.fusion.FusionResult
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonNature
import com.pastamon.domain.model.pastamon.PastamonStats
import javax.inject.Inject

/**
 * Use case for calculating the result of a completed fusion.
 * Determines the resulting species, inherited moves, ability, and stats.
 */
class CalculateFusionResultUseCase @Inject constructor() {

    /**
     * Result of fusion calculation.
     */
    sealed class CalculationResult {
        /**
         * Successfully calculated fusion result
         */
        data class Success(
            val fusionResult: FusionResult,
            val newPastamon: PastamonInstance
        ) : CalculationResult()

        /**
         * Fusion failed (based on success chance roll)
         */
        data class FusionFailed(val reason: String) : CalculationResult()

        /**
         * Error during calculation
         */
        data class Error(val message: String) : CalculationResult()
    }

    /**
     * Calculates the fusion result and generates a new PastamonInstance.
     *
     * @param fusionPair The fusion pair record
     * @param parent1 The first parent's original data (may need to be retrieved from archive)
     * @param parent2 The second parent's original data
     * @param trainerName The current trainer's name
     * @return CalculationResult containing the fusion outcome
     */
    operator fun invoke(
        fusionPair: FusionPair,
        parent1: PastamonInstance,
        parent2: PastamonInstance,
        trainerName: String
    ): CalculationResult {
        // Get species data for both parents
        val species1 = PastamonDataSource.getById(parent1.speciesId)
        val species2 = PastamonDataSource.getById(parent2.speciesId)

        if (species1 == null || species2 == null) {
            return CalculationResult.Error("Parent species data not found")
        }

        // Check for special fusion first
        val specialFusion = FusionDataSource.findSpecialFusion(species1.id, species2.id)

        if (specialFusion != null) {
            // Special fusions always succeed
            return calculateSpecialFusion(
                specialFusion = specialFusion,
                parent1 = parent1,
                parent2 = parent2,
                species1Ability = species1.ability,
                species2Ability = species2.ability,
                trainerName = trainerName
            )
        }

        // Regular fusion - roll for success
        val fusionRule = FusionDataSource.getFusionRule(
            types1 = species1.types,
            types2 = species2.types,
            category1 = species1.category,
            category2 = species2.category
        )

        val roll = Math.random().toFloat()
        if (roll > fusionRule.successChance) {
            return CalculationResult.FusionFailed(
                "The fusion was unstable and failed. The catalyst was consumed, but the original Pastamon can be recovered."
            )
        }

        // Calculate regular fusion result
        return calculateRegularFusion(
            parent1 = parent1,
            parent2 = parent2,
            species1 = PastamonDataSource.getById(parent1.speciesId)!!,
            species2 = PastamonDataSource.getById(parent2.speciesId)!!,
            trainerName = trainerName
        )
    }

    /**
     * Calculates a special fusion result (guaranteed success).
     */
    private fun calculateSpecialFusion(
        specialFusion: FusionDataSource.SpecialFusionRecipe,
        parent1: PastamonInstance,
        parent2: PastamonInstance,
        species1Ability: String,
        species2Ability: String,
        trainerName: String
    ): CalculationResult.Success {
        // Select inherited moves (2 from each parent)
        val inheritedMoves = FusionDataSource.selectInheritedMoves(
            moves1 = parent1.moves,
            moves2 = parent2.moves
        )

        // For special fusions, use the special ability but inherit one from parents as backup
        val inheritedAbility = specialFusion.resultAbility

        // Use the special fusion's predefined stats
        val baseStats = specialFusion.resultStats

        val fusionResult = FusionResult.special(
            resultSpeciesId = FusionDataSource.getSpecialFusionId(specialFusion.resultName),
            fusionFormName = specialFusion.resultName,
            inheritedMoves = inheritedMoves,
            inheritedAbility = inheritedAbility,
            baseStats = baseStats
        )

        // Create the new PastamonInstance
        val newPastamon = createNewPastamon(
            fusionResult = fusionResult,
            parent1 = parent1,
            parent2 = parent2,
            trainerName = trainerName
        )

        return CalculationResult.Success(fusionResult, newPastamon)
    }

    /**
     * Calculates a regular fusion result.
     */
    private fun calculateRegularFusion(
        parent1: PastamonInstance,
        parent2: PastamonInstance,
        species1: com.pastamon.domain.model.pastamon.PastamonSpecies,
        species2: com.pastamon.domain.model.pastamon.PastamonSpecies,
        trainerName: String
    ): CalculationResult.Success {
        // Get possible result species
        val possibleResults = FusionDataSource.getPossibleResults(species1.types, species2.types)

        // Select a random result from the same type family
        val resultSpeciesId = possibleResults.random()

        // Select inherited moves (2 from each parent)
        val inheritedMoves = FusionDataSource.selectInheritedMoves(
            moves1 = parent1.moves,
            moves2 = parent2.moves
        )

        // Select ability from one of the parents
        val inheritedAbility = FusionDataSource.selectInheritedAbility(
            ability1 = species1.ability,
            ability2 = species2.ability
        )

        // Calculate averaged stats with variance
        val baseStats = FusionDataSource.calculateFusionStats(
            stats1 = species1.baseStats,
            stats2 = species2.baseStats,
            variancePercent = 10
        )

        val fusionResult = FusionResult.regular(
            resultSpeciesId = resultSpeciesId,
            inheritedMoves = inheritedMoves,
            inheritedAbility = inheritedAbility,
            baseStats = baseStats
        )

        val newPastamon = createNewPastamon(
            fusionResult = fusionResult,
            parent1 = parent1,
            parent2 = parent2,
            trainerName = trainerName
        )

        return CalculationResult.Success(fusionResult, newPastamon)
    }

    /**
     * Creates a new PastamonInstance from the fusion result.
     */
    private fun createNewPastamon(
        fusionResult: FusionResult,
        parent1: PastamonInstance,
        parent2: PastamonInstance,
        trainerName: String
    ): PastamonInstance {
        // Calculate new IVs by averaging parents' IVs with some randomness
        val newIvs = averageIvsWithVariance(parent1.ivs, parent2.ivs)

        // Starting level is the average of parents' levels, minimum 1
        val startingLevel = maxOf(1, (parent1.level + parent2.level) / 2)

        // Determine if shiny (higher chance if either parent is shiny)
        val shinyChance = when {
            parent1.isShiny && parent2.isShiny -> 1.0 / 64.0   // Very high chance
            parent1.isShiny || parent2.isShiny -> 1.0 / 512.0  // Higher chance
            else -> 1.0 / 4096.0                                // Normal chance
        }
        val isShiny = Math.random() < shinyChance

        val instance = PastamonInstance(
            id = 0L, // Will be assigned by database
            speciesId = fusionResult.resultSpeciesId,
            nickname = null, // Player can name it later
            level = startingLevel,
            experience = PastamonInstance.experienceForLevel(startingLevel),
            currentHp = 1, // Placeholder; overwritten below with calculated max HP
            freshness = 100f, // Fresh from fusion
            nature = PastamonNature.random(),
            ivs = newIvs,
            evs = PastamonStats.zero(), // Fresh Pastamon has no EVs
            moves = fusionResult.inheritedMoves,
            heldItem = null,
            friendship = 70, // Default friendship
            caughtLocation = "Fusion Chamber",
            caughtTime = System.currentTimeMillis(),
            originalTrainer = trainerName,
            isShiny = isShiny
        )
        val maxHp = instance.calculateEffectiveStats(fusionResult.baseStats).hp
        return instance.copy(currentHp = maxHp)
    }

    /**
     * Averages parent IVs with some variance for the child.
     * Each IV is averaged from parents with +/- 3 variance.
     */
    private fun averageIvsWithVariance(ivs1: PastamonStats, ivs2: PastamonStats): PastamonStats {
        fun avgWithVariance(val1: Int, val2: Int): Int {
            val avg = (val1 + val2) / 2
            val variance = (-3..3).random()
            return (avg + variance).coerceIn(0, PastamonStats.MAX_IV)
        }

        return PastamonStats(
            hp = avgWithVariance(ivs1.hp, ivs2.hp),
            attack = avgWithVariance(ivs1.attack, ivs2.attack),
            defense = avgWithVariance(ivs1.defense, ivs2.defense),
            speed = avgWithVariance(ivs1.speed, ivs2.speed),
            specialAttack = avgWithVariance(ivs1.specialAttack, ivs2.specialAttack),
            specialDefense = avgWithVariance(ivs1.specialDefense, ivs2.specialDefense)
        )
    }

    /**
     * Generates a summary of inherited traits for display.
     */
    fun generateInheritanceSummary(fusionResult: FusionResult): String {
        val builder = StringBuilder()

        builder.appendLine("=== Fusion Result ===")

        if (fusionResult.isSpecialFusion) {
            builder.appendLine("Special Fusion Form: ${fusionResult.fusionFormName}")
        } else {
            builder.appendLine("Result Species ID: ${fusionResult.resultSpeciesId}")
        }

        builder.appendLine()
        builder.appendLine("Inherited Ability: ${fusionResult.inheritedAbility}")

        builder.appendLine()
        builder.appendLine("Inherited Moves:")
        fusionResult.inheritedMoves.forEachIndexed { index, move ->
            builder.appendLine("  ${index + 1}. $move")
        }

        builder.appendLine()
        builder.appendLine("Base Stats:")
        builder.appendLine("  HP: ${fusionResult.baseStats.hp}")
        builder.appendLine("  Attack: ${fusionResult.baseStats.attack}")
        builder.appendLine("  Defense: ${fusionResult.baseStats.defense}")
        builder.appendLine("  Speed: ${fusionResult.baseStats.speed}")
        builder.appendLine("  Sp. Atk: ${fusionResult.baseStats.specialAttack}")
        builder.appendLine("  Sp. Def: ${fusionResult.baseStats.specialDefense}")
        builder.appendLine("  Total: ${fusionResult.baseStats.total}")

        return builder.toString()
    }
}
