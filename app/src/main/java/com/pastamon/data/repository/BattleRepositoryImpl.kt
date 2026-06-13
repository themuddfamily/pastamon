package com.pastamon.data.repository

import android.util.Log
import com.pastamon.core.util.RandomUtils
import com.pastamon.data.datasource.LearnsetDataSource
import com.pastamon.data.datasource.LocationDataSource
import com.pastamon.data.datasource.TrainerDataSource
import com.pastamon.data.local.database.dao.BattleRecordDao
import com.pastamon.data.local.database.entities.BattleRecordEntity
import com.pastamon.domain.model.battle.BattleResult
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonNature
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.model.world.TrainerPastamon
import com.pastamon.domain.model.world.WildEncounter
import com.pastamon.domain.repository.BattleRepository
import com.pastamon.domain.repository.PlayerRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.random.Random

/**
 * Implementation of BattleRepository.
 * Handles battle result persistence, wild encounter generation and trainer team loading.
 */
@Singleton
class BattleRepositoryImpl @Inject constructor(
    private val locationDataSource: LocationDataSource,
    private val trainerDataSource: TrainerDataSource,
    private val battleRecordDao: BattleRecordDao,
    private val playerRepository: PlayerRepository
) : BattleRepository {

    companion object {
        private const val ITEM_SEPARATOR = ","
        private const val RESULT_VICTORY = "VICTORY"
        private const val RESULT_DEFEAT = "DEFEAT"
        private const val RESULT_FLED = "FLED"
        private const val RESULT_CAUGHT = "CAUGHT"
        private const val RESULT_INTERRUPTED = "INTERRUPTED"

        // Scales EncounterEntry.encounterRate (0.0-1.0 Float) into the integer
        // WildEncounter.weight used by the weighted-random selection.
        private const val ENCOUNTER_RATE_WEIGHT_SCALE = 1000

        // Location used when the requested location has no encounter table.
        private const val DEFAULT_ENCOUNTER_LOCATION_ID = "wheat_fields_route1"

        // Trainer Pastamon roll IVs with a higher floor than wild Pastamon,
        // giving each stat a value in 15..31 (inclusive).
        private const val TRAINER_IV_FLOOR = 15
    }

    /**
     * Loads the wild-encounter table for a location from the canonical
     * LocationDataSource, adapting each [com.pastamon.domain.model.world.EncounterEntry]
     * into the [WildEncounter] shape this repository works with.
     *
     * EncounterEntry exposes an `encounterRate` as a Float (0.0-1.0); WildEncounter
     * uses an integer `weight`. Rates are scaled by [ENCOUNTER_RATE_WEIGHT_SCALE]
     * to preserve their relative proportions for the weighted-random selection,
     * with a floor of 1 so a non-zero rate always remains selectable.
     */
    private fun encountersFor(locationId: String): List<WildEncounter> {
        val entries = locationDataSource.getById(locationId)?.encounterTable.orEmpty()
        return entries.map { entry ->
            WildEncounter(
                speciesId = entry.pastamonId.toInt(),
                levelMin = entry.minLevel,
                levelMax = entry.maxLevel,
                weight = (entry.encounterRate * ENCOUNTER_RATE_WEIGHT_SCALE).toInt().coerceAtLeast(1)
            )
        }
    }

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
     * Delegates the "add amount, floor at zero" logic to [PlayerRepository.updateMoney]
     * so the rule lives in a single place; the zero-amount guard avoids a redundant
     * read/write when there is nothing to adjust.
     */
    private suspend fun adjustPlayerMoney(amount: Int) {
        if (amount == 0) return
        playerRepository.updateMoney(amount)
    }

    override suspend fun getWildEncounter(locationId: String): PastamonInstance {
        // Fall back to the starting route if the location has no encounter table
        // so callers always receive a valid wild Pastamon.
        val encounters = encountersFor(locationId)
            .ifEmpty { encountersFor(DEFAULT_ENCOUNTER_LOCATION_ID) }

        // Weighted random selection
        val selectedEncounter = RandomUtils.weightedRandom(
            encounters.map { it to it.weight }
        )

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
        // Trainer Pastamon have better IVs than wild Pastamon (floor of 15, max 31)
        val ivs = PastamonStats(
            hp = RandomUtils.rollIV(TRAINER_IV_FLOOR),
            attack = RandomUtils.rollIV(TRAINER_IV_FLOOR),
            defense = RandomUtils.rollIV(TRAINER_IV_FLOOR),
            speed = RandomUtils.rollIV(TRAINER_IV_FLOOR),
            specialAttack = RandomUtils.rollIV(TRAINER_IV_FLOOR),
            specialDefense = RandomUtils.rollIV(TRAINER_IV_FLOOR)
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
