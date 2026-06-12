package com.pastamon.domain.repository

import com.pastamon.domain.model.battle.BattleResult
import com.pastamon.domain.model.pastamon.PastamonInstance

/**
 * Repository interface for battle-related data.
 * Handles battle results, wild encounters, and trainer data.
 */
interface BattleRepository {

    /**
     * Saves the result of a completed battle.
     * @param result The battle result to save
     */
    suspend fun saveBattleResult(result: BattleResult)

    /**
     * Generates a wild Pastamon encounter for a specific location.
     * @param locationId The ID of the location where the encounter occurs
     * @return A wild PastamonInstance appropriate for the location
     */
    suspend fun getWildEncounter(locationId: String): PastamonInstance

    /**
     * Gets the team of a specific trainer for battle.
     * @param trainerId The ID of the trainer
     * @return List of PastamonInstance that make up the trainer's team
     */
    suspend fun getTrainerTeam(trainerId: String): List<PastamonInstance>
}
