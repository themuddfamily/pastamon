package com.pastamon.domain.usecase.evolution

import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.model.pastamon.TimeOfDay
import javax.inject.Inject
import kotlin.math.floor

/**
 * Result of evolving a Pastamon.
 *
 * @property evolvedPastamon The newly evolved Pastamon instance
 * @property previousSpeciesId The species ID before evolution
 * @property newSpeciesId The species ID after evolution
 * @property statsGained The stat changes from evolution
 * @property newMovesAvailable List of new moves the evolved form can learn
 * @property message Evolution message to display
 */
data class EvolutionResult(
    val evolvedPastamon: PastamonInstance,
    val previousSpeciesId: Int,
    val newSpeciesId: Int,
    val statsGained: PastamonStats,
    val newMovesAvailable: List<String>,
    val message: String
)

/**
 * Use case for evolving a Pastamon.
 * Handles the transformation, stat recalculation, and move learning.
 */
class EvolvePastamonUseCase @Inject constructor(
    private val checkEvolutionConditionUseCase: CheckEvolutionConditionUseCase,
    private val learnMoveUseCase: LearnMoveUseCase
) {
    /**
     * Evolves a Pastamon if all conditions are met.
     *
     * @param pastamon The Pastamon instance to evolve
     * @param currentSpecies Current species data
     * @param evolvedSpecies The species it will evolve into
     * @param currentTimeOfDay Current time of day
     * @param currentLocation Current location
     * @param usedItem Item used to trigger evolution (if applicable)
     * @param isTrading Whether evolution is triggered by trading
     * @return EvolutionResult if successful, null if evolution conditions not met
     */
    operator fun invoke(
        pastamon: PastamonInstance,
        currentSpecies: PastamonSpecies,
        evolvedSpecies: PastamonSpecies,
        currentTimeOfDay: TimeOfDay = TimeOfDay.DAY,
        currentLocation: String = "",
        usedItem: String? = null,
        isTrading: Boolean = false
    ): EvolutionResult? {
        // Verify evolution is possible
        val evolutionCheck = checkEvolutionConditionUseCase(
            pastamon = pastamon,
            species = currentSpecies,
            currentTimeOfDay = currentTimeOfDay,
            currentLocation = currentLocation,
            usedItem = usedItem,
            isTrading = isTrading
        )

        if (!evolutionCheck.canEvolve) {
            return null
        }

        // Verify the evolved species ID matches
        if (evolutionCheck.evolvesToSpeciesId != evolvedSpecies.id) {
            return null
        }

        // Calculate stat changes
        val oldStats = pastamon.calculateEffectiveStats(currentSpecies.baseStats)
        val newStats = calculateEvolvedStats(pastamon, evolvedSpecies)
        val statsGained = PastamonStats(
            hp = newStats.hp - oldStats.hp,
            attack = newStats.attack - oldStats.attack,
            defense = newStats.defense - oldStats.defense,
            speed = newStats.speed - oldStats.speed,
            specialAttack = newStats.specialAttack - oldStats.specialAttack,
            specialDefense = newStats.specialDefense - oldStats.specialDefense
        )

        // Calculate new max HP
        val newMaxHp = newStats.hp
        // Heal the HP difference (evolution heals the HP gained)
        val hpDifference = newMaxHp - oldStats.hp
        val newCurrentHp = (pastamon.currentHp + hpDifference).coerceAtMost(newMaxHp)

        // Find new moves that can be learned at current level
        val newMoves = getNewMovesForEvolution(
            evolvedSpecies = evolvedSpecies,
            currentLevel = pastamon.level,
            currentMoves = pastamon.moves
        )

        // Create evolved Pastamon
        val evolvedPastamon = pastamon.copy(
            speciesId = evolvedSpecies.id,
            currentHp = newCurrentHp
        )

        return EvolutionResult(
            evolvedPastamon = evolvedPastamon,
            previousSpeciesId = currentSpecies.id,
            newSpeciesId = evolvedSpecies.id,
            statsGained = statsGained,
            newMovesAvailable = newMoves,
            message = "Congratulations! ${currentSpecies.name} evolved into ${evolvedSpecies.name}!"
        )
    }

    /**
     * Evolves and learns a specific move.
     *
     * @param pastamon The Pastamon to evolve
     * @param currentSpecies Current species
     * @param evolvedSpecies Evolved species
     * @param moveToLearn Move ID to learn upon evolution
     * @param moveSlotToReplace Index of move slot to replace (0-3), or null to add if space
     * @return Updated EvolutionResult with the move learned
     */
    fun evolveAndLearnMove(
        pastamon: PastamonInstance,
        currentSpecies: PastamonSpecies,
        evolvedSpecies: PastamonSpecies,
        moveToLearn: String,
        moveSlotToReplace: Int? = null,
        currentTimeOfDay: TimeOfDay = TimeOfDay.DAY,
        currentLocation: String = "",
        usedItem: String? = null,
        isTrading: Boolean = false
    ): EvolutionResult? {
        val evolutionResult = invoke(
            pastamon = pastamon,
            currentSpecies = currentSpecies,
            evolvedSpecies = evolvedSpecies,
            currentTimeOfDay = currentTimeOfDay,
            currentLocation = currentLocation,
            usedItem = usedItem,
            isTrading = isTrading
        ) ?: return null

        // Learn the move
        val learnResult = learnMoveUseCase(
            pastamon = evolutionResult.evolvedPastamon,
            moveId = moveToLearn,
            moveSlotToReplace = moveSlotToReplace
        )

        return evolutionResult.copy(
            evolvedPastamon = learnResult.updatedPastamon
        )
    }

    /**
     * Calculates the effective stats for the evolved form.
     */
    private fun calculateEvolvedStats(
        pastamon: PastamonInstance,
        evolvedSpecies: PastamonSpecies
    ): PastamonStats {
        return pastamon.calculateEffectiveStats(evolvedSpecies.baseStats)
    }

    /**
     * Gets the list of new moves available at current level for the evolved form.
     * This would typically look up a learnset table.
     */
    private fun getNewMovesForEvolution(
        evolvedSpecies: PastamonSpecies,
        currentLevel: Int,
        currentMoves: List<String>
    ): List<String> {
        // In a full implementation, this would look up the evolved species' learnset
        // and return moves learnable at or below current level that aren't already known
        // For now, return an empty list as move data would come from a repository
        return emptyList()
    }

    /**
     * Cancels an evolution in progress (if player chooses not to evolve).
     * Returns the original Pastamon unchanged.
     */
    fun cancelEvolution(pastamon: PastamonInstance): PastamonInstance {
        // Simply return the original Pastamon
        // In a full implementation, this might track that evolution was skipped
        return pastamon
    }

    /**
     * Checks if evolution should be prompted after a battle.
     */
    fun shouldPromptEvolution(
        pastamon: PastamonInstance,
        species: PastamonSpecies,
        currentTimeOfDay: TimeOfDay = TimeOfDay.DAY
    ): Boolean {
        val evolutionCheck = checkEvolutionConditionUseCase.checkAfterLevelUp(
            pastamon = pastamon,
            species = species,
            currentTimeOfDay = currentTimeOfDay
        )
        return evolutionCheck.canEvolve
    }
}
