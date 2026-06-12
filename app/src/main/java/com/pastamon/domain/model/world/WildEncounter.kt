package com.pastamon.domain.model.world

data class WildEncounter(
    val speciesId: Int,
    val levelMin: Int,
    val levelMax: Int,
    val weight: Int, // Encounter weight (higher = more common)
    val conditions: EncounterConditions = EncounterConditions()
)

data class EncounterConditions(
    val mealPeriods: List<String>? = null, // null = any time
    val weather: String? = null,
    val requiresItem: String? = null,
    val minStoryProgress: Int = 0
)

data class EncounterTable(
    val locationId: String,
    val encounters: List<WildEncounter>,
    val encounterRate: Float = 0.1f // Base chance per step in grass
)
