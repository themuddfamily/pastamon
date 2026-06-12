package com.pastamon.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey
    val id: Long,
    val pastadexSeen: String,
    val pastadexCaught: String,
    val defeatedTrainers: String,
    val visitedLocations: String,
    val completedEvents: String
)
