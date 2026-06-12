package com.pastamon.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player")
data class PlayerEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val gender: String = "NEUTRAL",
    val skinTone: Int = 0,
    val hairColor: Int = 0,
    val hairStyle: Int = 0,
    val outfit: Int = 0,
    val money: Int,
    val badges: String,
    val currentLocation: String,
    val playTime: Long,
    val storyProgress: Int,
    val lastSaveTime: Long
)
