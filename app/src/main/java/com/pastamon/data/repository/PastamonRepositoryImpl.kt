package com.pastamon.data.repository

import com.pastamon.data.datasource.LearnsetDataSource
import com.pastamon.data.datasource.MoveDataSource
import com.pastamon.data.local.database.dao.PastamonDao
import com.pastamon.data.local.database.entities.SavedPastamonEntity
import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonNature
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.model.pastamon.StatusCondition
import com.pastamon.domain.repository.PastamonRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of PastamonRepository using Room database.
 */
@Singleton
class PastamonRepositoryImpl @Inject constructor(
    private val pastamonDao: PastamonDao
) : PastamonRepository {

    override fun getParty(): Flow<List<PastamonInstance>> {
        return pastamonDao.getParty().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override fun getStoredPastamon(): Flow<List<PastamonInstance>> {
        return pastamonDao.getAll().map { entities ->
            entities.filter { !it.isInParty }.map { it.toDomain() }
        }
    }

    override suspend fun getPastamonById(id: Long): PastamonInstance? {
        return pastamonDao.getById(id)?.toDomain()
    }

    override suspend fun savePastamon(pastamon: PastamonInstance): Long {
        val entity = pastamon.toEntity()
        return pastamonDao.insert(entity)
    }

    override suspend fun updatePastamon(pastamon: PastamonInstance) {
        // toEntity() defaults to storage (isInParty = false); preserve the
        // existing party membership so updates (healing, move reordering, ...)
        // don't silently remove a Pastamon from the party.
        val existing = pastamonDao.getById(pastamon.id)
        val entity = pastamon.toEntity().copy(
            isInParty = existing?.isInParty ?: false,
            partyPosition = existing?.partyPosition,
            // Preserve the freshness decay anchor; toEntity() stamps "now",
            // which would reset elapsed time and prevent freshness from ever
            // decreasing across saves.
            lastFreshnessUpdate = existing?.lastFreshnessUpdate ?: System.currentTimeMillis()
        )
        pastamonDao.update(entity)
    }

    override suspend fun deletePastamon(id: Long) {
        val entity = pastamonDao.getById(id) ?: return
        pastamonDao.delete(entity)
    }

    override suspend fun addToParty(id: Long, position: Int) {
        require(position in 0..5) { "Party position must be between 0 and 5" }

        val entity = pastamonDao.getById(id) ?: return
        val updatedEntity = entity.copy(
            isInParty = true,
            partyPosition = position
        )
        pastamonDao.update(updatedEntity)
    }

    override suspend fun removeFromParty(id: Long) {
        val entity = pastamonDao.getById(id) ?: return
        val updatedEntity = entity.copy(
            isInParty = false,
            partyPosition = null
        )
        pastamonDao.update(updatedEntity)
    }

    override suspend fun swapPartyPositions(id1: Long, id2: Long) {
        val entity1 = pastamonDao.getById(id1) ?: return
        val entity2 = pastamonDao.getById(id2) ?: return

        if (!entity1.isInParty || !entity2.isInParty) return

        val position1 = entity1.partyPosition
        val position2 = entity2.partyPosition

        pastamonDao.update(entity1.copy(partyPosition = position2))
        pastamonDao.update(entity2.copy(partyPosition = position1))
    }

    /**
     * Maps a SavedPastamonEntity to a PastamonInstance domain model.
     */
    private fun SavedPastamonEntity.toDomain(): PastamonInstance {
        // Drop move ids that don't exist in the move catalog (e.g. from an old
        // save written before an id rename). If none survive, fall back to the
        // species' learnset so a Pastamon never reaches battle with zero moves.
        val savedMoves = listOfNotNull(move1, move2, move3, move4)
            .filter { MoveDataSource.getById(it) != null }
        val moves = savedMoves.ifEmpty {
            LearnsetDataSource.getRecommendedMoveset(speciesId, level)
        }

        return PastamonInstance(
            id = id,
            speciesId = speciesId,
            nickname = nickname,
            level = level,
            experience = experience,
            currentHp = currentHp,
            freshness = freshness,
            nature = PastamonNature.valueOf(natureId),
            ivs = PastamonStats(
                hp = ivHp,
                attack = ivAtk,
                defense = ivDef,
                speed = ivSpd,
                specialAttack = ivSpecAtk,
                specialDefense = ivSpecDef
            ),
            evs = PastamonStats(
                hp = evHp,
                attack = evAtk,
                defense = evDef,
                speed = evSpd,
                specialAttack = evSpecAtk,
                specialDefense = evSpecDef
            ),
            moves = moves,
            heldItem = heldItem,
            friendship = friendship,
            caughtLocation = caughtLocation,
            caughtTime = caughtTime,
            originalTrainer = originalTrainer,
            isShiny = isShiny,
            statusCondition = statusCondition?.let { StatusCondition.valueOf(it) }
        )
    }

    /**
     * Maps a PastamonInstance domain model to a SavedPastamonEntity.
     */
    private fun PastamonInstance.toEntity(): SavedPastamonEntity {
        return SavedPastamonEntity(
            id = id,
            speciesId = speciesId,
            nickname = nickname,
            level = level,
            experience = experience,
            currentHp = currentHp,
            freshness = freshness,
            natureId = nature.name,
            ivHp = ivs.hp,
            ivAtk = ivs.attack,
            ivDef = ivs.defense,
            ivSpd = ivs.speed,
            ivSpecAtk = ivs.specialAttack,
            ivSpecDef = ivs.specialDefense,
            evHp = evs.hp,
            evAtk = evs.attack,
            evDef = evs.defense,
            evSpd = evs.speed,
            evSpecAtk = evs.specialAttack,
            evSpecDef = evs.specialDefense,
            move1 = moves.getOrNull(0),
            move2 = moves.getOrNull(1),
            move3 = moves.getOrNull(2),
            move4 = moves.getOrNull(3),
            heldItem = heldItem,
            friendship = friendship,
            caughtLocation = caughtLocation,
            caughtTime = caughtTime,
            originalTrainer = originalTrainer,
            isShiny = isShiny,
            statusCondition = statusCondition?.name,
            isInParty = false, // Default to storage
            partyPosition = null,
            lastFreshnessUpdate = System.currentTimeMillis()
        )
    }
}
