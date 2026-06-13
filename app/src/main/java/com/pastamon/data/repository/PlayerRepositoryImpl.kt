package com.pastamon.data.repository

import com.pastamon.data.local.database.dao.PlayerDao
import com.pastamon.data.local.database.entities.PlayerEntity
import com.pastamon.domain.model.player.Badge
import com.pastamon.domain.model.player.Badges
import com.pastamon.domain.model.player.Player
import com.pastamon.domain.model.player.PlayerAppearance
import com.pastamon.domain.model.player.Gender
import com.pastamon.domain.repository.PlayerRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of PlayerRepository using Room database.
 */
@Singleton
class PlayerRepositoryImpl @Inject constructor(
    private val playerDao: PlayerDao
) : PlayerRepository {

    companion object {
        private const val BADGE_SEPARATOR = ","
        private const val DEFAULT_PLAYER_ID = 1L
    }

    override fun getPlayer(): Flow<Player> {
        return playerDao.getPlayerFlow()
            .filterNotNull()
            .map { it.toDomain() }
    }

    override suspend fun savePlayer(player: Player) {
        val entity = player.toEntity()
        playerDao.insert(entity)
    }

    override suspend fun updateMoney(amount: Int) {
        val player = playerDao.getPlayer() ?: return
        val newMoney = (player.money + amount).coerceAtLeast(0)
        playerDao.updateMoney(player.id, newMoney)
    }

    override suspend fun addBadge(badgeId: String) {
        val player = playerDao.getPlayer() ?: return
        val currentBadges = player.badges.split(BADGE_SEPARATOR).filter { it.isNotEmpty() }

        if (badgeId !in currentBadges) {
            val updatedBadges = (currentBadges + badgeId).joinToString(BADGE_SEPARATOR)
            playerDao.updateBadges(player.id, updatedBadges)
        }
    }

    override suspend fun updateLocation(location: String) {
        val player = playerDao.getPlayer() ?: return
        playerDao.updateLocation(player.id, location)
    }

    override suspend fun updatePlayTime(time: Long) {
        val player = playerDao.getPlayer() ?: return
        // Callers pass seconds; the column stores milliseconds (matches toDomain/toEntity).
        playerDao.updatePlayTime(player.id, time * 1000, System.currentTimeMillis())
    }

    override suspend fun updateStoryProgress(progress: Int) {
        val player = playerDao.getPlayer() ?: return
        playerDao.updateStoryProgress(player.id, progress)
    }

    /**
     * Maps a PlayerEntity to a Player domain model.
     */
    private fun PlayerEntity.toDomain(): Player {
        val badgeIds = badges.split(BADGE_SEPARATOR).filter { it.isNotEmpty() }
        val badgeList = badgeIds.mapNotNull { badgeId ->
            Badges.ALL.find { it.id == badgeId }
        }

        return Player(
            id = id,
            name = name,
            gender = Gender.valueOf(gender),
            appearance = PlayerAppearance(
                skinTone = skinTone,
                hairColor = hairColor,
                hairStyle = hairStyle,
                outfit = outfit
            ),
            money = money,
            badges = badgeList,
            currentLocation = currentLocation,
            playTimeSeconds = playTime / 1000, // Convert milliseconds to seconds
            storyProgress = storyProgress,
            lastSaveTime = lastSaveTime
        )
    }

    /**
     * Maps a Player domain model to a PlayerEntity.
     */
    private fun Player.toEntity(): PlayerEntity {
        val badgeString = badges.joinToString(BADGE_SEPARATOR) { it.id }

        return PlayerEntity(
            id = if (id == 0L) DEFAULT_PLAYER_ID else id,
            name = name,
            gender = gender.name,
            skinTone = appearance.skinTone,
            hairColor = appearance.hairColor,
            hairStyle = appearance.hairStyle,
            outfit = appearance.outfit,
            money = money,
            badges = badgeString,
            currentLocation = currentLocation,
            playTime = playTimeSeconds * 1000, // Convert seconds to milliseconds
            storyProgress = storyProgress,
            lastSaveTime = lastSaveTime
        )
    }
}
