package com.pastamon.domain.usecase.evolution

import com.pastamon.domain.model.pastamon.EvolutionInfo
import com.pastamon.domain.model.pastamon.EvolutionType
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.TimeOfDay
import javax.inject.Inject

/**
 * Result of evolution condition check.
 *
 * @property canEvolve Whether the Pastamon can currently evolve
 * @property evolvesToSpeciesId The species ID it would evolve into (null if can't evolve)
 * @property evolutionType The type of evolution that would occur
 * @property missingRequirements List of requirements not yet met
 * @property message Descriptive message about evolution status
 */
data class EvolutionCheckResult(
    val canEvolve: Boolean,
    val evolvesToSpeciesId: Int?,
    val evolutionType: EvolutionType?,
    val missingRequirements: List<String>,
    val message: String
)

/**
 * Use case for checking if a Pastamon can evolve.
 * Checks all evolution requirements including level, item, friendship, time, and location.
 */
class CheckEvolutionConditionUseCase @Inject constructor() {

    /**
     * Checks if a Pastamon can evolve.
     *
     * @param pastamon The Pastamon instance to check
     * @param species The species data containing evolution info
     * @param currentTimeOfDay Current time of day
     * @param currentLocation Current location name
     * @param heldItem Item being held (if any)
     * @param usedItem Item being used on the Pastamon (if any)
     * @param isTrading Whether a trade is occurring
     * @return EvolutionCheckResult with evolution possibility and details
     */
    operator fun invoke(
        pastamon: PastamonInstance,
        species: PastamonSpecies,
        currentTimeOfDay: TimeOfDay = TimeOfDay.DAY,
        currentLocation: String = "",
        heldItem: String? = pastamon.heldItem,
        usedItem: String? = null,
        isTrading: Boolean = false
    ): EvolutionCheckResult {
        val evolutionInfo = species.evolutionChain

        // Check if species can evolve at all
        if (evolutionInfo == null || evolutionInfo.evolutionType == EvolutionType.NONE) {
            return EvolutionCheckResult(
                canEvolve = false,
                evolvesToSpeciesId = null,
                evolutionType = null,
                missingRequirements = emptyList(),
                message = "${species.name} cannot evolve."
            )
        }

        val missingRequirements = mutableListOf<String>()
        var canEvolve = true

        // Check requirements based on evolution type
        when (evolutionInfo.evolutionType) {
            EvolutionType.LEVEL -> {
                val requiredLevel = evolutionInfo.levelRequired!!
                if (pastamon.level < requiredLevel) {
                    canEvolve = false
                    missingRequirements.add("Level $requiredLevel required (current: ${pastamon.level})")
                }
            }

            EvolutionType.ITEM -> {
                val requiredItem = evolutionInfo.itemRequired!!
                if (usedItem != requiredItem) {
                    canEvolve = false
                    missingRequirements.add("Requires $requiredItem")
                }
            }

            EvolutionType.FRIENDSHIP -> {
                val requiredFriendship = evolutionInfo.friendshipRequired!!
                if (pastamon.friendship < requiredFriendship) {
                    canEvolve = false
                    missingRequirements.add("Friendship $requiredFriendship required (current: ${pastamon.friendship})")
                }
            }

            EvolutionType.TIME -> {
                val requiredTime = evolutionInfo.timeRequired!!
                val requiredFriendship = evolutionInfo.friendshipRequired ?: 0

                if (currentTimeOfDay != requiredTime) {
                    canEvolve = false
                    missingRequirements.add("Must be ${requiredTime.name.lowercase()}")
                }
                if (pastamon.friendship < requiredFriendship) {
                    canEvolve = false
                    missingRequirements.add("Friendship $requiredFriendship required (current: ${pastamon.friendship})")
                }
            }

            EvolutionType.LOCATION -> {
                val requiredLocation = evolutionInfo.locationRequired!!
                if (!currentLocation.equals(requiredLocation, ignoreCase = true)) {
                    canEvolve = false
                    missingRequirements.add("Must be at $requiredLocation")
                }
            }

            EvolutionType.TRADE -> {
                if (!isTrading) {
                    canEvolve = false
                    missingRequirements.add("Must be traded")
                }
                // Check for held item requirement in trade evolution
                evolutionInfo.itemRequired?.let { requiredItem ->
                    if (heldItem != requiredItem) {
                        canEvolve = false
                        missingRequirements.add("Must be holding $requiredItem while trading")
                    }
                }
            }

            EvolutionType.NONE -> {
                canEvolve = false
            }
        }

        val message = if (canEvolve) {
            "${species.name} is ready to evolve!"
        } else {
            val requirementsList = missingRequirements.joinToString(", ")
            "${species.name} cannot evolve yet. Missing: $requirementsList"
        }

        return EvolutionCheckResult(
            canEvolve = canEvolve,
            evolvesToSpeciesId = if (canEvolve) evolutionInfo.evolvesTo else null,
            evolutionType = evolutionInfo.evolutionType,
            missingRequirements = missingRequirements,
            message = message
        )
    }

    /**
     * Checks if a Pastamon can evolve after leveling up.
     * Convenience method for level-up evolution checks.
     */
    fun checkAfterLevelUp(
        pastamon: PastamonInstance,
        species: PastamonSpecies,
        currentTimeOfDay: TimeOfDay = TimeOfDay.DAY
    ): EvolutionCheckResult {
        val evolutionInfo = species.evolutionChain ?: return EvolutionCheckResult(
            canEvolve = false,
            evolvesToSpeciesId = null,
            evolutionType = null,
            missingRequirements = emptyList(),
            message = "${species.name} cannot evolve."
        )

        // Level evolution
        if (evolutionInfo.evolutionType == EvolutionType.LEVEL) {
            return invoke(pastamon, species)
        }

        // Friendship evolution (can trigger on level up if friendship is high enough)
        if (evolutionInfo.evolutionType == EvolutionType.FRIENDSHIP) {
            return invoke(pastamon, species)
        }

        // Time-based evolution (friendship + time)
        if (evolutionInfo.evolutionType == EvolutionType.TIME) {
            return invoke(pastamon, species, currentTimeOfDay)
        }

        return EvolutionCheckResult(
            canEvolve = false,
            evolvesToSpeciesId = null,
            evolutionType = evolutionInfo.evolutionType,
            missingRequirements = listOf("Does not evolve by level up"),
            message = "${species.name} does not evolve by leveling up."
        )
    }

    /**
     * Checks if a Pastamon can evolve when an item is used on it.
     */
    fun checkWithItem(
        pastamon: PastamonInstance,
        species: PastamonSpecies,
        itemName: String
    ): EvolutionCheckResult {
        return invoke(pastamon, species, usedItem = itemName)
    }

    /**
     * Checks if a Pastamon can evolve when traded.
     */
    fun checkForTrade(
        pastamon: PastamonInstance,
        species: PastamonSpecies
    ): EvolutionCheckResult {
        return invoke(pastamon, species, isTrading = true)
    }
}
