package com.pastamon.domain.repository

import com.pastamon.domain.model.player.Player
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for managing player data.
 * Handles player profile, progress, and game state.
 */
interface PlayerRepository {

    /**
     * Gets the current player's data.
     * @return Flow of the player data
     */
    fun getPlayer(): Flow<Player>

    /**
     * Saves a player to the database (creates new or updates existing).
     * @param player The player data to save
     */
    suspend fun savePlayer(player: Player)

    /**
     * Updates the player's money by a specified amount.
     * @param amount The amount to add (positive) or subtract (negative)
     */
    suspend fun updateMoney(amount: Int)

    /**
     * Adds a badge to the player's collection.
     * @param badgeId The ID of the badge to add
     */
    suspend fun addBadge(badgeId: String)

    /**
     * Updates the player's current location.
     * @param location The new location identifier
     */
    suspend fun updateLocation(location: String)

    /**
     * Updates the player's total play time.
     * @param time The total play time in milliseconds
     */
    suspend fun updatePlayTime(time: Long)

    /**
     * Updates the player's story progress.
     * @param progress The new progress value
     */
    suspend fun updateStoryProgress(progress: Int)
}
