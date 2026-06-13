package com.pastamon.engine.encounter

import com.pastamon.core.util.MealPeriod
import com.pastamon.core.util.RandomUtils
import com.pastamon.core.util.TimeUtils
import com.pastamon.data.datasource.LearnsetDataSource
import com.pastamon.data.datasource.PastamonDataSource
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonNature
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.model.world.EncounterTable
import com.pastamon.domain.model.world.WildEncounter
import javax.inject.Inject
import kotlin.random.Random

class EncounterCalculator @Inject constructor() {

    fun shouldEncounter(
        encounterTable: EncounterTable,
        stepCount: Int,
        repelActive: Boolean = false
    ): Boolean {
        if (repelActive) return false

        // Base encounter rate modified by steps
        val baseRate = encounterTable.encounterRate
        val stepModifier = (stepCount % 10) * 0.02f // Increases slightly with each step

        val finalRate = (baseRate + stepModifier).coerceAtMost(0.3f)

        return RandomUtils.rollChance(finalRate)
    }

    fun generateEncounter(
        encounterTable: EncounterTable,
        playerLevel: Int
    ): PastamonInstance? {
        val mealPeriod = TimeUtils.getCurrentMealPeriod()

        // Filter encounters by conditions
        val validEncounters = encounterTable.encounters.filter { encounter ->
            checkEncounterConditions(encounter, mealPeriod.name)
        }

        if (validEncounters.isEmpty()) return null

        // Apply meal time modifiers to weights
        val weightedEncounters = validEncounters.map { encounter ->
            val weight = applyMealTimeModifier(encounter, mealPeriod)
            encounter to weight
        }

        // Select encounter
        val selectedEncounter = RandomUtils.weightedRandom(weightedEncounters)

        // Generate level
        val level = Random.nextInt(selectedEncounter.levelMin, selectedEncounter.levelMax + 1)
            .coerceIn(1, 100)

        // Create Pastamon instance
        return generateWildPastamon(selectedEncounter.speciesId, level)
    }

    private fun checkEncounterConditions(
        encounter: WildEncounter,
        currentMealPeriod: String
    ): Boolean {
        // Check meal period restriction
        encounter.conditions.mealPeriods?.let { periods ->
            if (currentMealPeriod !in periods) return false
        }

        // Other condition checks...
        return true
    }

    private fun applyMealTimeModifier(
        encounter: WildEncounter,
        mealPeriod: MealPeriod
    ): Int {
        var weight = encounter.weight

        val species = PastamonDataSource.getById(encounter.speciesId) ?: return weight

        // Egg types more common at breakfast
        if (mealPeriod == MealPeriod.BREAKFAST &&
            species.types.any { it.name == "EGG" }) {
            weight = (weight * 1.5f).toInt()
        }

        // Dark types more common at night
        if ((mealPeriod == MealPeriod.LATE_NIGHT || mealPeriod == MealPeriod.MIDNIGHT) &&
            species.types.any { it.name == "DARK" }) {
            weight = (weight * 2f).toInt()
        }

        // Rare encounters bonus at certain times
        if (mealPeriod == MealPeriod.BRUNCH || mealPeriod == MealPeriod.MIDNIGHT) {
            if (species.category.name == "RARE" || species.category.name == "LEGENDARY") {
                weight = (weight * TimeUtils.getRareEncounterMultiplier(mealPeriod)).toInt()
            }
        }

        return weight.coerceAtLeast(1)
    }

    fun generateWildPastamon(speciesId: Int, level: Int): PastamonInstance {
        val species = PastamonDataSource.getById(speciesId)
            ?: throw IllegalArgumentException("Unknown species: $speciesId")

        // Generate IVs (0-31 for each stat)
        val ivs = PastamonStats(
            hp = RandomUtils.rollIV(),
            attack = RandomUtils.rollIV(),
            defense = RandomUtils.rollIV(),
            speed = RandomUtils.rollIV(),
            specialAttack = RandomUtils.rollIV(),
            specialDefense = RandomUtils.rollIV()
        )

        // Random nature
        val nature = PastamonNature.values()[RandomUtils.rollNature()]

        // Generate moves (last 4 moves learned by this level)
        val moves = generateMovesetForLevel(speciesId, level)

        // Create instance with a placeholder HP, then set currentHp to the
        // effective max HP using the canonical stat formula owned by
        // PastamonInstance.calculateEffectiveStats (same path used everywhere else).
        val instance = PastamonInstance(
            id = 0, // Will be assigned on catch
            speciesId = speciesId,
            nickname = null,
            level = level,
            experience = PastamonInstance.experienceForLevel(level),
            currentHp = 1, // Placeholder, replaced below with effective max HP
            freshness = Random.nextFloat() * 30 + 50, // 50-80% freshness for wild
            nature = nature,
            ivs = ivs,
            evs = PastamonStats(0, 0, 0, 0, 0, 0),
            moves = moves,
            heldItem = generateHeldItem(speciesId),
            friendship = 70, // Base friendship
            caughtLocation = "", // Set on catch
            caughtTime = 0, // Set on catch
            originalTrainer = "" // Set on catch
        )
        return instance.copy(
            currentHp = instance.calculateEffectiveStats(species.baseStats).hp
        )
    }

    private fun generateMovesetForLevel(speciesId: Int, level: Int): List<String> {
        // Get moves this species can learn by level
        val learnableMoves = getLearnableMovesForSpecies(speciesId)
            .filter { it.second <= level }
            .map { it.first }

        // Take last 4 moves
        return learnableMoves.takeLast(4)
    }

    private fun getLearnableMovesForSpecies(speciesId: Int): List<Pair<String, Int>> {
        // Use LearnsetDataSource to get moves for this species
        val learnset = LearnsetDataSource.getLearnset(speciesId)
        return if (learnset.isNotEmpty()) {
            learnset
        } else {
            // Fallback for species not in learnset
            listOf("flour_puff" to 1)
        }
    }

    private fun generateHeldItem(speciesId: Int): String? {
        // 5% chance to hold an item
        if (Random.nextFloat() > 0.05f) return null

        // Return appropriate held item for species
        return null
    }
}
