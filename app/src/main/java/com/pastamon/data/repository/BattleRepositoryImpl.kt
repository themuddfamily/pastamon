package com.pastamon.data.repository

import android.util.Log
import com.pastamon.data.datasource.LearnsetDataSource
import com.pastamon.data.datasource.TrainerDataSource
import com.pastamon.data.local.database.dao.BattleRecordDao
import com.pastamon.data.local.database.dao.PlayerDao
import com.pastamon.data.local.database.entities.BattleRecordEntity
import com.pastamon.domain.model.battle.BattleResult
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonNature
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.model.world.TrainerPastamon
import com.pastamon.domain.model.world.WildEncounter
import com.pastamon.domain.repository.BattleRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Implementation of BattleRepository.
 * Handles battle result persistence, wild encounter generation and trainer team loading.
 */
@Singleton
class BattleRepositoryImpl @Inject constructor(
    // TODO: Inject EncounterDataSource when available
    private val trainerDataSource: TrainerDataSource,
    private val battleRecordDao: BattleRecordDao,
    private val playerDao: PlayerDao
) : BattleRepository {

    companion object {
        private const val ITEM_SEPARATOR = ","
        private const val RESULT_VICTORY = "VICTORY"
        private const val RESULT_DEFEAT = "DEFEAT"
        private const val RESULT_FLED = "FLED"
        private const val RESULT_CAUGHT = "CAUGHT"
        private const val RESULT_INTERRUPTED = "INTERRUPTED"
    }

    // Temporary data: location encounter tables
    private val encounterTables: Map<String, List<WildEncounter>> = mapOf(
        "tagliatelle_town" to listOf(
            WildEncounter(speciesId = 1, levelMin = 2, levelMax = 5, weight = 40),
            WildEncounter(speciesId = 2, levelMin = 2, levelMax = 5, weight = 30),
            WildEncounter(speciesId = 4, levelMin = 3, levelMax = 6, weight = 20),
            WildEncounter(speciesId = 7, levelMin = 3, levelMax = 5, weight = 10)
        ),
        "flour_forest" to listOf(
            WildEncounter(speciesId = 1, levelMin = 4, levelMax = 8, weight = 25),
            WildEncounter(speciesId = 3, levelMin = 5, levelMax = 9, weight = 20),
            WildEncounter(speciesId = 5, levelMin = 6, levelMax = 10, weight = 20),
            WildEncounter(speciesId = 8, levelMin = 5, levelMax = 9, weight = 15),
            WildEncounter(speciesId = 10, levelMin = 7, levelMax = 11, weight = 10),
            WildEncounter(speciesId = 12, levelMin = 8, levelMax = 12, weight = 10)
        ),
        "pomodoro_plains" to listOf(
            WildEncounter(speciesId = 6, levelMin = 10, levelMax = 15, weight = 30),
            WildEncounter(speciesId = 9, levelMin = 10, levelMax = 15, weight = 25),
            WildEncounter(speciesId = 11, levelMin = 12, levelMax = 17, weight = 20),
            WildEncounter(speciesId = 14, levelMin = 14, levelMax = 18, weight = 15),
            WildEncounter(speciesId = 16, levelMin = 15, levelMax = 20, weight = 10)
        )
    )

    override suspend fun saveBattleResult(result: BattleResult) {
        val timestamp = System.currentTimeMillis()

        val record = when (result) {
            is BattleResult.Victory -> {
                // Award prize money to the player
                adjustPlayerMoney(result.moneyEarned)
                BattleRecordEntity(
                    resultType = RESULT_VICTORY,
                    experienceGained = result.experienceGained,
                    moneyDelta = result.moneyEarned,
                    itemsReceived = result.itemsReceived.joinToString(ITEM_SEPARATOR),
                    caughtSpeciesId = null,
                    detail = null,
                    timestamp = timestamp
                )
            }
            is BattleResult.Defeat -> {
                // Deduct the money lost from blacking out
                adjustPlayerMoney(-result.moneyLost)
                BattleRecordEntity(
                    resultType = RESULT_DEFEAT,
                    experienceGained = 0,
                    moneyDelta = -result.moneyLost,
                    itemsReceived = null,
                    caughtSpeciesId = null,
                    detail = result.blackoutLocation,
                    timestamp = timestamp
                )
            }
            is BattleResult.Caught -> {
                // The caught Pastamon itself is saved via PastamonRepository;
                // here we only record the catch for battle statistics
                BattleRecordEntity(
                    resultType = RESULT_CAUGHT,
                    experienceGained = 0,
                    moneyDelta = 0,
                    itemsReceived = null,
                    caughtSpeciesId = result.caughtPastamon.speciesId,
                    detail = result.ballUsed,
                    timestamp = timestamp
                )
            }
            is BattleResult.Fled -> {
                BattleRecordEntity(
                    resultType = RESULT_FLED,
                    experienceGained = 0,
                    moneyDelta = 0,
                    itemsReceived = null,
                    caughtSpeciesId = null,
                    detail = "successful=${result.successful},attempts=${result.attempts}",
                    timestamp = timestamp
                )
            }
            is BattleResult.Interrupted -> {
                BattleRecordEntity(
                    resultType = RESULT_INTERRUPTED,
                    experienceGained = 0,
                    moneyDelta = 0,
                    itemsReceived = null,
                    caughtSpeciesId = null,
                    detail = result.reason,
                    timestamp = timestamp
                )
            }
        }

        battleRecordDao.insert(record)
    }

    /**
     * Adjusts the player's money by the given amount, never dropping below zero.
     */
    private suspend fun adjustPlayerMoney(amount: Int) {
        if (amount == 0) return
        val player = playerDao.getPlayer() ?: return
        val newMoney = (player.money + amount).coerceAtLeast(0)
        playerDao.updateMoney(player.id, newMoney)
    }

    override suspend fun getWildEncounter(locationId: String): PastamonInstance {
        val encounters = encounterTables[locationId] ?: encounterTables["tagliatelle_town"]!!

        // Weighted random selection
        val totalWeight = encounters.sumOf { it.weight }
        var randomValue = Random.nextInt(totalWeight)

        var selectedEncounter = encounters.first()
        for (encounter in encounters) {
            randomValue -= encounter.weight
            if (randomValue < 0) {
                selectedEncounter = encounter
                break
            }
        }

        // Generate level within range
        val level = Random.nextInt(selectedEncounter.levelMin, selectedEncounter.levelMax + 1)

        return PastamonInstance.createWild(
            speciesId = selectedEncounter.speciesId,
            level = level,
            location = locationId
        ).copy(
            // createWild leaves moves empty; populate from the species learnset
            // so a wild Pastamon never enters battle without usable moves
            moves = LearnsetDataSource.getRecommendedMoveset(selectedEncounter.speciesId, level)
        )
    }

    override suspend fun getTrainerTeam(trainerId: String): List<PastamonInstance> {
        val trainer = trainerDataSource.getById(trainerId) ?: run {
            Log.w("BattleRepository", "getTrainerTeam: trainer not found for id=$trainerId; returning empty team")
            return emptyList()
        }

        return trainer.team.map { trainerPastamon ->
            createTrainerPastamon(trainerPastamon, trainer.name)
        }
    }

    /**
     * Creates a PastamonInstance for a trainer's team member.
     */
    private fun createTrainerPastamon(
        trainerPastamon: TrainerPastamon,
        trainerName: String
    ): PastamonInstance {
        // Trainer Pastamon have better IVs than wild Pastamon
        val ivs = PastamonStats(
            hp = Random.nextInt(15, 32),
            attack = Random.nextInt(15, 32),
            defense = Random.nextInt(15, 32),
            speed = Random.nextInt(15, 32),
            specialAttack = Random.nextInt(15, 32),
            specialDefense = Random.nextInt(15, 32)
        )

        return PastamonInstance(
            id = 0L, // Trainer Pastamon don't need persistent IDs
            speciesId = trainerPastamon.pastamonId.toInt(),
            nickname = null,
            level = trainerPastamon.level,
            experience = PastamonInstance.experienceForLevel(trainerPastamon.level),
            currentHp = 999, // Will be calculated with base stats
            freshness = 100f, // Trainer Pastamon are always fresh
            nature = PastamonNature.random(),
            ivs = ivs,
            evs = PastamonStats.zero(),
            moves = trainerPastamon.moves ?: emptyList(),
            heldItem = trainerPastamon.heldItem,
            friendship = 70,
            caughtLocation = "Trainer Battle",
            caughtTime = System.currentTimeMillis(),
            originalTrainer = trainerName,
            isShiny = false
        )
    }
}
