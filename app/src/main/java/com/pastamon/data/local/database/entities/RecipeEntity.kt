package com.pastamon.data.local.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "discovered_recipes")
data class RecipeEntity(
    @PrimaryKey
    val id: String,
    val discoveredTime: Long,
    val timesCooked: Int,
    val bestQuality: Int
)
