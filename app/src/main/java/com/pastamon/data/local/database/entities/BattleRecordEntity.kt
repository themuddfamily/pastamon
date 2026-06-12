package com.pastamon.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "battle_records")
data class BattleRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val resultType: String,
    val experienceGained: Int,
    val moneyDelta: Int,
    val itemsReceived: String?,
    val caughtSpeciesId: Int?,
    val detail: String?,
    val timestamp: Long
)
