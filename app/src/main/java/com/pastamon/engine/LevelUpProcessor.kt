package com.pastamon.engine

import com.pastamon.data.datasource.LearnsetDataSource
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.domain.model.pastamon.EvolutionType
import com.pastamon.domain.model.pastamon.PastamonInstance
import javax.inject.Inject

data class LevelUpResult(
    val newLevel: Int,
    val statChanges: Map<String, Int>,
    val newMovesToLearn: List<String>,
    val evolutionAvailable: Boolean,
    val evolutionSpeciesId: Int?
)

class LevelUpProcessor @Inject constructor(
    private val experienceCalculator: ExperienceCalculator
) {
    fun processExpGain(
        pastamon: PastamonInstance,
        expGained: Int
    ): Pair<PastamonInstance, List<LevelUpResult>> {
        var current = pastamon.copy(experience = pastamon.experience + expGained)
        val levelUpResults = mutableListOf<LevelUpResult>()

        var newLevel = experienceCalculator.getLevelForExp(current.experience)

        while (newLevel > current.level && current.level < 100) {
            // Get species data for base stats
            val species = PastamonDataSource.getById(current.speciesId)
            val baseStats = species?.baseStats ?: continue

            val oldStats = current.calculateEffectiveStats(baseStats)
            current = current.copy(level = current.level + 1)
            val newStats = current.calculateEffectiveStats(baseStats)

            val statChanges = mapOf(
                "hp" to (newStats.hp - oldStats.hp),
                "attack" to (newStats.attack - oldStats.attack),
                "defense" to (newStats.defense - oldStats.defense),
                "speed" to (newStats.speed - oldStats.speed),
                "specialAttack" to (newStats.specialAttack - oldStats.specialAttack),
                "specialDefense" to (newStats.specialDefense - oldStats.specialDefense)
            )

            // Check for new moves
            val newMoves = LearnsetDataSource.getLearnset(current.speciesId)
                .filter { it.second == current.level }
                .map { it.first }

            // Check for evolution
            val evolution = species.evolutionChain
            val canEvolve = evolution != null &&
                evolution.evolutionType == EvolutionType.LEVEL &&
                evolution.levelRequired != null &&
                current.level >= evolution.levelRequired

            levelUpResults.add(LevelUpResult(
                newLevel = current.level,
                statChanges = statChanges,
                newMovesToLearn = newMoves,
                evolutionAvailable = canEvolve,
                evolutionSpeciesId = if (canEvolve) evolution?.evolvesTo else null
            ))

            // Heal HP proportionally on level up
            val hpPercent = pastamon.currentHp.toFloat() / oldStats.hp
            current = current.copy(currentHp = (newStats.hp * hpPercent).toInt())

            newLevel = experienceCalculator.getLevelForExp(current.experience)
        }

        return current to levelUpResults
    }
}
