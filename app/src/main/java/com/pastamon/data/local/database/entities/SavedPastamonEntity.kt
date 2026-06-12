package com.pastamon.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pastamon")
data class SavedPastamonEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val speciesId: Int,
    val nickname: String?,
    val level: Int,
    val experience: Int,
    val currentHp: Int,
    val freshness: Float,
    val natureId: String,
    val ivHp: Int,
    val ivAtk: Int,
    val ivDef: Int,
    val ivSpd: Int,
    val ivSpecAtk: Int,
    val ivSpecDef: Int,
    val evHp: Int,
    val evAtk: Int,
    val evDef: Int,
    val evSpd: Int,
    val evSpecAtk: Int,
    val evSpecDef: Int,
    val move1: String?,
    val move2: String?,
    val move3: String?,
    val move4: String?,
    val heldItem: String?,
    val friendship: Int,
    val caughtLocation: String,
    val caughtTime: Long,
    val originalTrainer: String,
    val isShiny: Boolean = false,
    val statusCondition: String? = null,
    val isInParty: Boolean,
    val partyPosition: Int?,
    val lastFreshnessUpdate: Long
)
