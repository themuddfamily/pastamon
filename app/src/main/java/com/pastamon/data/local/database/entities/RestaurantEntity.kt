package com.pastamon.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "restaurant")
data class RestaurantEntity(
    @PrimaryKey
    val id: Long,
    val name: String,
    val location: String,
    val level: Int,
    val reputation: Int,
    val menuJson: String,
    val staffJson: String,
    val facilitiesJson: String,
    val mascot: Long?,
    val lastIncomeCollection: Long
)
