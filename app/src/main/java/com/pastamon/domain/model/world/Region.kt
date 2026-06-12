package com.pastamon.domain.model.world

import com.pastamon.domain.model.pastamon.PastamonType

/**
 * Represents a climate type that affects encounters and gameplay
 */
enum class Climate {
    TEMPERATE,      // Balanced weather, standard encounters
    MEDITERRANEAN,  // Warm, sunny - pasta-based types thrive
    TROPICAL,       // Hot, humid - spicy and exotic dishes
    ALPINE,         // Cold, mountainous - hearty comfort foods
    COASTAL,        // Sea-adjacent - seafood pasta abundant
    ARID,           // Dry, desert-like - preserved and dried ingredients
    URBAN           // City environment - fusion and modern dishes
}

/**
 * Represents a large area containing multiple locations/maps.
 * Regions define the overall theme and available Pastamon types.
 *
 * @property id Unique identifier for the region
 * @property name Display name of the region
 * @property description Flavor text describing the region
 * @property maps List of map IDs that belong to this region
 * @property climate The climate type affecting encounters and events
 * @property specialtyTypes Pastamon types that are more common in this region
 */
data class Region(
    val id: String,
    val name: String,
    val description: String,
    val maps: List<String>,
    val climate: Climate,
    val specialtyTypes: List<PastamonType>
) {
    /**
     * Check if a specific map belongs to this region
     */
    fun containsMap(mapId: String): Boolean = maps.contains(mapId)

    /**
     * Get encounter rate modifier based on climate
     */
    fun getClimateEncounterModifier(): Float = when (climate) {
        Climate.TEMPERATE -> 1.0f
        Climate.MEDITERRANEAN -> 1.1f
        Climate.TROPICAL -> 1.2f
        Climate.ALPINE -> 0.9f
        Climate.COASTAL -> 1.15f
        Climate.ARID -> 0.8f
        Climate.URBAN -> 0.7f
    }
}

