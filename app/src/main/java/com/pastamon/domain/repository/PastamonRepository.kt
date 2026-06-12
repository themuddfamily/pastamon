package com.pastamon.domain.repository

import com.pastamon.domain.model.pastamon.PastamonInstance
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing Pastamon data.
 * Handles party management, storage, and individual Pastamon operations.
 */
interface PastamonRepository {

    /**
     * Gets all Pastamon in the player's party.
     * @return Flow of party Pastamon sorted by position
     */
    fun getParty(): Flow<List<PastamonInstance>>

    /**
     * Gets all Pastamon in storage (not in party).
     * @return Flow of stored Pastamon
     */
    fun getStoredPastamon(): Flow<List<PastamonInstance>>

    /**
     * Gets a specific Pastamon by its ID.
     * @param id The unique ID of the Pastamon
     * @return The Pastamon instance or null if not found
     */
    suspend fun getPastamonById(id: Long): PastamonInstance?

    /**
     * Saves a new Pastamon to the database.
     * @param pastamon The Pastamon to save
     * @return The ID assigned to the saved Pastamon
     */
    suspend fun savePastamon(pastamon: PastamonInstance): Long

    /**
     * Updates an existing Pastamon.
     * @param pastamon The Pastamon with updated data
     */
    suspend fun updatePastamon(pastamon: PastamonInstance)

    /**
     * Deletes a Pastamon from the database.
     * @param id The ID of the Pastamon to delete
     */
    suspend fun deletePastamon(id: Long)

    /**
     * Adds a Pastamon to the party at a specific position.
     * @param id The ID of the Pastamon to add
     * @param position The position in the party (0-5)
     */
    suspend fun addToParty(id: Long, position: Int)

    /**
     * Removes a Pastamon from the party (moves to storage).
     * @param id The ID of the Pastamon to remove
     */
    suspend fun removeFromParty(id: Long)

    /**
     * Swaps the positions of two Pastamon in the party.
     * @param id1 The ID of the first Pastamon
     * @param id2 The ID of the second Pastamon
     */
    suspend fun swapPartyPositions(id1: Long, id2: Long)
}
