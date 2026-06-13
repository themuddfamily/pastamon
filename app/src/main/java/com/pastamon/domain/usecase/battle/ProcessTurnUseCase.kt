package com.pastamon.domain.usecase.battle

import com.pastamon.domain.model.battle.BattlePastamon
import com.pastamon.domain.model.battle.Move
import com.pastamon.domain.model.battle.MoveEffect
import com.pastamon.domain.model.battle.Stat
import com.pastamon.domain.model.battle.Temperature
import com.pastamon.domain.model.battle.VolatileStatus
import com.pastamon.domain.model.battle.Weather
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.PastamonType
import com.pastamon.domain.model.pastamon.StatusCondition
import javax.inject.Inject

/**
 * Represents an action a participant takes in a turn.
 */
sealed class TurnAction {
    data class UseMove(val move: Move) : TurnAction()
    data class SwitchPastamon(val newPastamonIndex: Int) : TurnAction()
    data object UseItem : TurnAction()
    data object Flee : TurnAction()
}

/**
 * Result of processing a full battle turn.
 *
 * @property player1Pastamon Updated state of player 1's active Pastamon
 * @property player2Pastamon Updated state of player 2's active Pastamon
 * @property temperature Updated battlefield temperature
 * @property weather Updated battlefield weather
 * @property weatherTurnsRemaining Turns of weather remaining
 * @property turnOrder List showing which player moved first
 * @property player1MoveResult Result of player 1's move (if applicable)
 * @property player2MoveResult Result of player 2's move (if applicable)
 * @property player1Fainted Whether player 1's Pastamon fainted
 * @property player2Fainted Whether player 2's Pastamon fainted
 * @property messages All battle messages from this turn
 */
data class TurnResult(
    val player1Pastamon: BattlePastamon,
    val player2Pastamon: BattlePastamon,
    val temperature: Temperature,
    val weather: Weather,
    val weatherTurnsRemaining: Int,
    val turnOrder: List<Int>,
    val player1MoveResult: MoveResult?,
    val player2MoveResult: MoveResult?,
    val player1Fainted: Boolean,
    val player2Fainted: Boolean,
    val messages: List<String>
)

/**
 * Use case for processing a full battle turn.
 * Handles move ordering, execution, and end-of-turn effects.
 */
class ProcessTurnUseCase @Inject constructor(
    private val applyMoveUseCase: ApplyMoveUseCase
) {
    /**
     * Processes a complete battle turn.
     *
     * @param player1Pastamon Player 1's active BattlePastamon
     * @param player1Species Species data for player 1's Pastamon
     * @param player1Action The action player 1 is taking
     * @param player2Pastamon Player 2's active BattlePastamon
     * @param player2Species Species data for player 2's Pastamon
     * @param player2Action The action player 2 is taking
     * @param temperature Current battlefield temperature
     * @param weather Current weather condition
     * @param weatherTurnsRemaining Turns of weather remaining
     * @return TurnResult with updated states and messages
     */
    operator fun invoke(
        player1Pastamon: BattlePastamon,
        player1Species: PastamonSpecies,
        player1Action: TurnAction,
        player2Pastamon: BattlePastamon,
        player2Species: PastamonSpecies,
        player2Action: TurnAction,
        temperature: Temperature,
        weather: Weather,
        weatherTurnsRemaining: Int
    ): TurnResult {
        val messages = mutableListOf<String>()
        var p1 = player1Pastamon
        var p2 = player2Pastamon
        var temp = temperature
        var currentWeather = weather
        var weatherTurns = weatherTurnsRemaining

        var p1MoveResult: MoveResult? = null
        var p2MoveResult: MoveResult? = null

        // Clear flinch from previous turn
        p1 = p1.removeVolatileStatus(VolatileStatus.FLINCHED)
        p2 = p2.removeVolatileStatus(VolatileStatus.FLINCHED)

        // Clear protection from previous turn
        p1 = p1.removeVolatileStatus(VolatileStatus.PROTECTED)
        p2 = p2.removeVolatileStatus(VolatileStatus.PROTECTED)

        // Determine turn order
        val turnOrder = determineTurnOrder(
            p1, player1Species, player1Action,
            p2, player2Species, player2Action,
            temp
        )

        // Execute actions in order
        for (playerNum in turnOrder) {
            if (playerNum == 1) {
                if (p1.isFainted) continue

                when (val action = player1Action) {
                    is TurnAction.UseMove -> {
                        if (!p2.isFainted) {
                            p1MoveResult = applyMoveUseCase(
                                attacker = p1,
                                attackerSpecies = player1Species,
                                defender = p2,
                                defenderSpecies = player2Species,
                                move = action.move,
                                temperature = temp
                            )
                            p1 = p1MoveResult.attacker
                            p2 = p1MoveResult.defender
                            messages.addAll(p1MoveResult.messages)

                            // Handle temperature changes from move
                            temp = applyTemperatureChanges(action.move, temp)

                            // Handle weather changes from move
                            val weatherChange = getWeatherChange(action.move)
                            if (weatherChange != null) {
                                currentWeather = weatherChange.first
                                weatherTurns = weatherChange.second
                                messages.add("${currentWeather.name.replace("_", " ")} started!")
                            }
                        }
                    }
                    is TurnAction.SwitchPastamon -> {
                        messages.add("Player 1 switched Pastamon!")
                        // Switching would be handled at battle state level
                    }
                    TurnAction.UseItem -> {
                        messages.add("Player 1 used an item!")
                    }
                    TurnAction.Flee -> {
                        messages.add("Player 1 fled!")
                    }
                }
            } else {
                if (p2.isFainted) continue

                when (val action = player2Action) {
                    is TurnAction.UseMove -> {
                        if (!p1.isFainted) {
                            p2MoveResult = applyMoveUseCase(
                                attacker = p2,
                                attackerSpecies = player2Species,
                                defender = p1,
                                defenderSpecies = player1Species,
                                move = action.move,
                                temperature = temp
                            )
                            p2 = p2MoveResult.attacker
                            p1 = p2MoveResult.defender
                            messages.addAll(p2MoveResult.messages)

                            // Handle temperature changes from move
                            temp = applyTemperatureChanges(action.move, temp)

                            // Handle weather changes from move
                            val weatherChange = getWeatherChange(action.move)
                            if (weatherChange != null) {
                                currentWeather = weatherChange.first
                                weatherTurns = weatherChange.second
                                messages.add("${currentWeather.name.replace("_", " ")} started!")
                            }
                        }
                    }
                    is TurnAction.SwitchPastamon -> {
                        messages.add("Player 2 switched Pastamon!")
                    }
                    TurnAction.UseItem -> {
                        messages.add("Player 2 used an item!")
                    }
                    TurnAction.Flee -> {
                        messages.add("Player 2 fled!")
                    }
                }
            }
        }

        // Apply end-of-turn effects
        val endOfTurnResults = applyEndOfTurnEffects(
            p1, player1Species,
            p2, player2Species,
            currentWeather, weatherTurns, temp
        )
        p1 = endOfTurnResults.player1
        p2 = endOfTurnResults.player2
        weatherTurns = endOfTurnResults.weatherTurnsRemaining
        if (endOfTurnResults.weatherEnded) {
            currentWeather = Weather.NONE
            messages.add("The weather returned to normal.")
        }
        messages.addAll(endOfTurnResults.messages)

        // Tick sauce durations
        p1 = p1.tickSauce()
        p2 = p2.tickSauce()

        // Increment turn counters
        p1 = p1.incrementTurn()
        p2 = p2.incrementTurn()

        // Normalize temperature slightly toward room temp
        temp = temp.normalize(2)

        return TurnResult(
            player1Pastamon = p1,
            player2Pastamon = p2,
            temperature = temp,
            weather = currentWeather,
            weatherTurnsRemaining = weatherTurns,
            turnOrder = turnOrder,
            player1MoveResult = p1MoveResult,
            player2MoveResult = p2MoveResult,
            player1Fainted = p1.isFainted,
            player2Fainted = p2.isFainted,
            messages = messages
        )
    }

    /**
     * Determines the turn order based on speed and priority.
     */
    private fun determineTurnOrder(
        p1: BattlePastamon,
        p1Species: PastamonSpecies,
        p1Action: TurnAction,
        p2: BattlePastamon,
        p2Species: PastamonSpecies,
        p2Action: TurnAction,
        temperature: Temperature
    ): List<Int> {
        // Switching always goes first
        val p1Switching = p1Action is TurnAction.SwitchPastamon
        val p2Switching = p2Action is TurnAction.SwitchPastamon

        if (p1Switching && !p2Switching) return listOf(1, 2)
        if (p2Switching && !p1Switching) return listOf(2, 1)
        if (p1Switching && p2Switching) {
            // Both switching, faster one goes first
            return compareSpeed(p1, p1Species, p2, p2Species, temperature)
        }

        // Check priority for moves
        val p1Priority = (p1Action as? TurnAction.UseMove)?.move?.priority ?: 0
        val p2Priority = (p2Action as? TurnAction.UseMove)?.move?.priority ?: 0

        if (p1Priority != p2Priority) {
            return if (p1Priority > p2Priority) listOf(1, 2) else listOf(2, 1)
        }

        // Same priority, compare speeds
        return compareSpeed(p1, p1Species, p2, p2Species, temperature)
    }

    /**
     * Compares speed to determine order.
     */
    private fun compareSpeed(
        p1: BattlePastamon,
        p1Species: PastamonSpecies,
        p2: BattlePastamon,
        p2Species: PastamonSpecies,
        temperature: Temperature
    ): List<Int> {
        val p1Stats = p1.instance.calculateEffectiveStats(p1Species.baseStats)
        val p2Stats = p2.instance.calculateEffectiveStats(p2Species.baseStats)

        var p1Speed = p1.getEffectiveStat(Stat.SPEED, p1Stats.speed).toFloat()
        var p2Speed = p2.getEffectiveStat(Stat.SPEED, p2Stats.speed).toFloat()

        // Apply temperature speed modifiers
        p1Species.types.forEach { type ->
            p1Speed *= temperature.getSpeedModifier(type)
        }
        p2Species.types.forEach { type ->
            p2Speed *= temperature.getSpeedModifier(type)
        }

        // Apply paralysis speed reduction
        if (p1.instance.statusCondition == StatusCondition.PARALYZED) {
            p1Speed *= 0.5f
        }
        if (p2.instance.statusCondition == StatusCondition.PARALYZED) {
            p2Speed *= 0.5f
        }

        return if (p1Speed >= p2Speed) {
            // Tie goes to player 1, or could randomize
            listOf(1, 2)
        } else {
            listOf(2, 1)
        }
    }

    /**
     * Applies temperature changes from a move.
     */
    private fun applyTemperatureChanges(move: Move, temperature: Temperature): Temperature {
        var temp = temperature

        for (effect in move.effects) {
            if (effect is MoveEffect.TemperatureChange) {
                temp = if (effect.amount > 0) {
                    temp.heat(effect.amount)
                } else {
                    temp.cool(-effect.amount)
                }
            }
        }

        return temp
    }

    /**
     * Gets weather change from a move.
     */
    private fun getWeatherChange(move: Move): Pair<Weather, Int>? {
        for (effect in move.effects) {
            if (effect is MoveEffect.WeatherChange) {
                return effect.weather to effect.duration
            }
        }
        return null
    }

    /**
     * Applies end-of-turn effects like status damage and weather.
     */
    private fun applyEndOfTurnEffects(
        p1: BattlePastamon,
        p1Species: PastamonSpecies,
        p2: BattlePastamon,
        p2Species: PastamonSpecies,
        weather: Weather,
        weatherTurnsRemaining: Int,
        temperature: Temperature
    ): EndOfTurnResult {
        val messages = mutableListOf<String>()
        var player1 = p1
        var player2 = p2
        var weatherTurns = weatherTurnsRemaining

        // Apply status damage to player 1
        val p1StatusResult = applyStatusDamage(player1, p1Species)
        player1 = p1StatusResult.first
        p1StatusResult.second?.let { messages.add(it) }

        // Apply status damage to player 2
        val p2StatusResult = applyStatusDamage(player2, p2Species)
        player2 = p2StatusResult.first
        p2StatusResult.second?.let { messages.add(it) }

        // Apply sauce healing
        player1.currentSauce?.let { sauce ->
            if (sauce.providesHealing && !player1.isFainted) {
                val maxHp = player1.instance.calculateEffectiveStats(p1Species.baseStats).hp
                val healAmount = (maxHp * sauce.healingPerTurn).toInt()
                player1 = player1.heal(healAmount, maxHp)
                messages.add("${player1.instance.displayName} restored HP from ${sauce.type.name.lowercase()}!")
            }
        }

        player2.currentSauce?.let { sauce ->
            if (sauce.providesHealing && !player2.isFainted) {
                val maxHp = player2.instance.calculateEffectiveStats(p2Species.baseStats).hp
                val healAmount = (maxHp * sauce.healingPerTurn).toInt()
                player2 = player2.heal(healAmount, maxHp)
                messages.add("${player2.instance.displayName} restored HP from ${sauce.type.name.lowercase()}!")
            }
        }

        // Apply weather effects
        if (weather != Weather.NONE) {
            val (newP1, newP2, weatherMessages) = applyWeatherDamage(
                player1, p1Species, player2, p2Species, weather
            )
            player1 = newP1
            player2 = newP2
            messages.addAll(weatherMessages)

            weatherTurns -= 1
        }

        return EndOfTurnResult(
            player1 = player1,
            player2 = player2,
            weatherTurnsRemaining = weatherTurns,
            weatherEnded = weatherTurns <= 0 && weather != Weather.NONE,
            messages = messages
        )
    }

    /**
     * Applies status condition damage.
     */
    private fun applyStatusDamage(
        pastamon: BattlePastamon,
        species: PastamonSpecies
    ): Pair<BattlePastamon, String?> {
        if (pastamon.isFainted) return pastamon to null

        val maxHp = pastamon.instance.calculateEffectiveStats(species.baseStats).hp

        return when (pastamon.instance.statusCondition) {
            StatusCondition.BURNED -> {
                val damage = maxHp / 16
                val updated = pastamon.takeDamage(damage)
                updated to "${pastamon.instance.displayName} was hurt by its burn!"
            }
            StatusCondition.POISONED -> {
                val damage = maxHp / 8
                val updated = pastamon.takeDamage(damage)
                updated to "${pastamon.instance.displayName} was hurt by poison!"
            }
            StatusCondition.BADLY_POISONED -> {
                // Badly poisoned damage increases each turn
                val turnMultiplier = (pastamon.badlyPoisonedTurns + 1).coerceAtMost(15)
                val damage = maxHp * turnMultiplier / 16
                val updated = pastamon.takeDamage(damage).copy(badlyPoisonedTurns = pastamon.badlyPoisonedTurns + 1)
                updated to "${pastamon.instance.displayName} was badly hurt by poison!"
            }
            else -> pastamon to null
        }
    }

    /**
     * Applies weather damage to both Pastamon.
     */
    private fun applyWeatherDamage(
        p1: BattlePastamon,
        p1Species: PastamonSpecies,
        p2: BattlePastamon,
        p2Species: PastamonSpecies,
        weather: Weather
    ): Triple<BattlePastamon, BattlePastamon, List<String>> {
        val messages = mutableListOf<String>()
        var player1 = p1
        var player2 = p2

        when (weather) {
            Weather.KITCHEN_FIRE -> {
                // Damages non-Fire types
                if (!p1Species.types.contains(PastamonType.FIRE) && !player1.isFainted) {
                    val maxHp = player1.instance.calculateEffectiveStats(p1Species.baseStats).hp
                    val damage = maxHp / 16
                    player1 = player1.takeDamage(damage)
                    messages.add("${player1.instance.displayName} was hurt by the kitchen fire!")
                }
                if (!p2Species.types.contains(PastamonType.FIRE) && !player2.isFainted) {
                    val maxHp = player2.instance.calculateEffectiveStats(p2Species.baseStats).hp
                    val damage = maxHp / 16
                    player2 = player2.takeDamage(damage)
                    messages.add("${player2.instance.displayName} was hurt by the kitchen fire!")
                }
            }
            Weather.FREEZER_BLAST -> {
                // Damages non-Ice types
                if (!p1Species.types.contains(PastamonType.ICE) && !player1.isFainted) {
                    val maxHp = player1.instance.calculateEffectiveStats(p1Species.baseStats).hp
                    val damage = maxHp / 16
                    player1 = player1.takeDamage(damage)
                    messages.add("${player1.instance.displayName} was hurt by the freezing blast!")
                }
                if (!p2Species.types.contains(PastamonType.ICE) && !player2.isFainted) {
                    val maxHp = player2.instance.calculateEffectiveStats(p2Species.baseStats).hp
                    val damage = maxHp / 16
                    player2 = player2.takeDamage(damage)
                    messages.add("${player2.instance.displayName} was hurt by the freezing blast!")
                }
            }
            Weather.HERB_BREEZE -> {
                // Heals Herb types
                if (p1Species.types.contains(PastamonType.HERB) && !player1.isFainted) {
                    val maxHp = player1.instance.calculateEffectiveStats(p1Species.baseStats).hp
                    val healAmount = maxHp / 16
                    player1 = player1.heal(healAmount, maxHp)
                    messages.add("${player1.instance.displayName} was healed by the herb breeze!")
                }
                if (p2Species.types.contains(PastamonType.HERB) && !player2.isFainted) {
                    val maxHp = player2.instance.calculateEffectiveStats(p2Species.baseStats).hp
                    val healAmount = maxHp / 16
                    player2 = player2.heal(healAmount, maxHp)
                    messages.add("${player2.instance.displayName} was healed by the herb breeze!")
                }
            }
            else -> {
                // Other weather types don't deal direct damage
            }
        }

        return Triple(player1, player2, messages)
    }

    /**
     * Result of end-of-turn effect application.
     */
    private data class EndOfTurnResult(
        val player1: BattlePastamon,
        val player2: BattlePastamon,
        val weatherTurnsRemaining: Int,
        val weatherEnded: Boolean,
        val messages: List<String>
    )
}
