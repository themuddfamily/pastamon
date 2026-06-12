package com.pastamon.domain.model.battle

/**
 * Represents the complete state of a battle at any given moment.
 * Immutable - all state changes create a new BattleState.
 *
 * @param playerTeam List of BattlePastamon on the player's side
 * @param enemyTeam List of BattlePastamon on the enemy's side
 * @param currentPlayerIndex Index of the currently active player Pastamon
 * @param currentEnemyIndex Index of the currently active enemy Pastamon
 * @param temperature Current battlefield temperature
 * @param turnCount Number of turns that have elapsed
 * @param weather Current weather condition, if any
 * @param isWildBattle Whether this is a wild battle (vs trainer battle)
 * @param weatherTurnsRemaining Turns until weather expires
 */
data class BattleState(
    val playerTeam: List<BattlePastamon>,
    val enemyTeam: List<BattlePastamon>,
    val currentPlayerIndex: Int = 0,
    val currentEnemyIndex: Int = 0,
    val temperature: Temperature = Temperature.roomTemp(),
    val turnCount: Int = 0,
    val weather: Weather? = null,
    val isWildBattle: Boolean = true,
    val weatherTurnsRemaining: Int = 0
) {
    /**
     * The currently active player Pastamon
     */
    val currentPlayerPastamon: BattlePastamon
        get() = playerTeam[currentPlayerIndex]

    /**
     * The currently active enemy Pastamon
     */
    val currentEnemyPastamon: BattlePastamon
        get() = enemyTeam[currentEnemyIndex]

    /**
     * Whether the player has any non-fainted Pastamon
     */
    val playerHasActivePastamon: Boolean
        get() = playerTeam.any { !it.isFainted }

    /**
     * Whether the enemy has any non-fainted Pastamon
     */
    val enemyHasActivePastamon: Boolean
        get() = enemyTeam.any { !it.isFainted }

    /**
     * Whether the battle has ended
     */
    val isBattleOver: Boolean
        get() = !playerHasActivePastamon || !enemyHasActivePastamon

    /**
     * Number of player Pastamon still able to battle
     */
    val playerRemainingCount: Int
        get() = playerTeam.count { !it.isFainted }

    /**
     * Number of enemy Pastamon still able to battle
     */
    val enemyRemainingCount: Int
        get() = enemyTeam.count { !it.isFainted }

    /**
     * Gets the next available player Pastamon index for switching
     */
    fun getNextAvailablePlayerIndex(): Int? {
        return playerTeam.indices.firstOrNull { index ->
            index != currentPlayerIndex && !playerTeam[index].isFainted
        }
    }

    /**
     * Gets the next available enemy Pastamon index for switching
     */
    fun getNextAvailableEnemyIndex(): Int? {
        return enemyTeam.indices.firstOrNull { index ->
            index != currentEnemyIndex && !enemyTeam[index].isFainted
        }
    }

    /**
     * Switches the player's active Pastamon
     */
    fun switchPlayerPastamon(newIndex: Int): BattleState {
        require(newIndex in playerTeam.indices) { "Invalid player index: $newIndex" }
        require(!playerTeam[newIndex].isFainted) { "Cannot switch to fainted Pastamon" }

        val updatedTeam = playerTeam.mapIndexed { index, pastamon ->
            if (index == currentPlayerIndex) pastamon.prepareForSwitchOut() else pastamon
        }

        return copy(
            playerTeam = updatedTeam,
            currentPlayerIndex = newIndex
        )
    }

    /**
     * Switches the enemy's active Pastamon
     */
    fun switchEnemyPastamon(newIndex: Int): BattleState {
        require(newIndex in enemyTeam.indices) { "Invalid enemy index: $newIndex" }
        require(!enemyTeam[newIndex].isFainted) { "Cannot switch to fainted Pastamon" }

        val updatedTeam = enemyTeam.mapIndexed { index, pastamon ->
            if (index == currentEnemyIndex) pastamon.prepareForSwitchOut() else pastamon
        }

        return copy(
            enemyTeam = updatedTeam,
            currentEnemyIndex = newIndex
        )
    }

    /**
     * Updates the current player Pastamon
     */
    fun updatePlayerPastamon(updated: BattlePastamon): BattleState {
        val updatedTeam = playerTeam.toMutableList()
        updatedTeam[currentPlayerIndex] = updated
        return copy(playerTeam = updatedTeam)
    }

    /**
     * Updates the current enemy Pastamon
     */
    fun updateEnemyPastamon(updated: BattlePastamon): BattleState {
        val updatedTeam = enemyTeam.toMutableList()
        updatedTeam[currentEnemyIndex] = updated
        return copy(enemyTeam = updatedTeam)
    }

    /**
     * Advances to the next turn
     */
    fun nextTurn(): BattleState {
        var newState = copy(turnCount = turnCount + 1)

        // Tick down weather
        if (weather != null && weatherTurnsRemaining > 0) {
            val newTurns = weatherTurnsRemaining - 1
            newState = newState.copy(
                weather = if (newTurns <= 0) null else weather,
                weatherTurnsRemaining = newTurns
            )
        }

        // Temperature normalizes slightly each turn
        newState = newState.copy(temperature = temperature.normalize())

        // Increment turn counters for active Pastamon
        newState = newState.updatePlayerPastamon(
            newState.currentPlayerPastamon.incrementTurn()
        )
        newState = newState.updateEnemyPastamon(
            newState.currentEnemyPastamon.incrementTurn()
        )

        return newState
    }

    /**
     * Sets the weather
     */
    fun setWeather(newWeather: Weather, duration: Int = newWeather.defaultDuration): BattleState {
        return copy(
            weather = newWeather,
            weatherTurnsRemaining = duration
        )
    }

    /**
     * Clears the weather
     */
    fun clearWeather(): BattleState {
        return copy(
            weather = null,
            weatherTurnsRemaining = 0
        )
    }

    /**
     * Changes the temperature
     */
    fun changeTemperature(amount: Int): BattleState {
        val newTemp = if (amount > 0) {
            temperature.heat(amount)
        } else {
            temperature.cool(-amount)
        }
        return copy(temperature = newTemp)
    }

    companion object {
        /**
         * Creates a new battle state for a wild encounter
         */
        fun createWildBattle(
            playerTeam: List<BattlePastamon>,
            wildPastamon: BattlePastamon
        ): BattleState {
            return BattleState(
                playerTeam = playerTeam,
                enemyTeam = listOf(wildPastamon),
                isWildBattle = true
            )
        }

        /**
         * Creates a new battle state for a trainer battle
         */
        fun createTrainerBattle(
            playerTeam: List<BattlePastamon>,
            trainerTeam: List<BattlePastamon>
        ): BattleState {
            return BattleState(
                playerTeam = playerTeam,
                enemyTeam = trainerTeam,
                isWildBattle = false
            )
        }
    }
}
