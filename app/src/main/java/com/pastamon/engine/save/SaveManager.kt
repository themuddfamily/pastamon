package com.pastamon.engine.save

import com.pastamon.data.local.database.PastamonDatabase
import com.pastamon.data.local.preferences.GamePreferences
import com.pastamon.domain.model.player.Player
import com.pastamon.domain.model.player.Inventory
import com.pastamon.domain.model.pastamon.PastamonInstance
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SaveManager @Inject constructor(
    private val database: PastamonDatabase,
    private val preferences: GamePreferences,
    private val saveSerializer: SaveSerializer
) {
    suspend fun saveGame(
        player: Player,
        party: List<PastamonInstance>,
        storedPastamon: List<PastamonInstance>,
        inventory: Inventory
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            // Save player data
            database.playerDao().insertOrUpdate(
                saveSerializer.playerToEntity(player)
            )

            // Save party Pastamon
            party.forEachIndexed { index, pastamon ->
                // Preserve the existing freshness decay anchor; the serializer
                // stamps "now", which would reset elapsed time on every save
                // and prevent freshness from ever decreasing.
                val existing = database.pastamonDao().getById(pastamon.id)
                val entity = saveSerializer.pastamonToEntity(pastamon).copy(
                    isInParty = true,
                    partyPosition = index,
                    lastFreshnessUpdate = existing?.lastFreshnessUpdate ?: System.currentTimeMillis()
                )
                database.pastamonDao().insertOrUpdate(entity)
            }

            // Save stored Pastamon
            storedPastamon.forEach { pastamon ->
                val existing = database.pastamonDao().getById(pastamon.id)
                val entity = saveSerializer.pastamonToEntity(pastamon).copy(
                    isInParty = false,
                    partyPosition = null,
                    lastFreshnessUpdate = existing?.lastFreshnessUpdate ?: System.currentTimeMillis()
                )
                database.pastamonDao().insertOrUpdate(entity)
            }

            // Save inventory
            inventory.items.forEach { (itemId, quantity) ->
                database.inventoryDao().setItemQuantity(itemId, quantity)
            }

            // Update preferences
            preferences.hasSaveFile = true
            preferences.lastPlayedTime = System.currentTimeMillis()

            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun loadGame(): SaveData? = withContext(Dispatchers.IO) {
        try {
            if (!preferences.hasSaveFile) return@withContext null

            val playerEntity = database.playerDao().getPlayer() ?: return@withContext null
            val player = saveSerializer.entityToPlayer(playerEntity)

            val partyEntities = database.pastamonDao().getPartySync()
            val party = partyEntities.map { saveSerializer.entityToPastamon(it) }

            val storedEntities = database.pastamonDao().getStoredSync()
            val storedPastamon = storedEntities.map { saveSerializer.entityToPastamon(it) }

            val inventoryEntities = database.inventoryDao().getAllSync()
            val inventory = saveSerializer.entitiesToInventory(inventoryEntities)

            val progressEntity = database.progressDao().getProgress()
            val progress = progressEntity?.let { saveSerializer.entityToProgress(it) }

            SaveData(
                player = player,
                party = party,
                storedPastamon = storedPastamon,
                inventory = inventory,
                progress = progress
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun deleteSave(): Boolean = withContext(Dispatchers.IO) {
        try {
            // TODO(save-integrity): clearAllTables() itself is safe, but the Room DB
            // is currently configured with .fallbackToDestructiveMigration() in
            // core/di/DatabaseModule.kt (and data/local/database/PastamonDatabase.kt).
            // That means a schema-version bump wipes the user's save silently on
            // upgrade. Replace those calls with proper Room Migration(...) impls.
            database.clearAllTables()
            preferences.hasSaveFile = false
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun hasSaveFile(): Boolean = preferences.hasSaveFile
}

data class SaveData(
    val player: Player,
    val party: List<PastamonInstance>,
    val storedPastamon: List<PastamonInstance>,
    val inventory: Inventory,
    val progress: GameProgress?
)

data class GameProgress(
    val pastadexSeen: Set<Int>,
    val pastadexCaught: Set<Int>,
    val defeatedTrainers: Set<String>,
    val visitedLocations: Set<String>,
    val completedEvents: Set<String>
)
