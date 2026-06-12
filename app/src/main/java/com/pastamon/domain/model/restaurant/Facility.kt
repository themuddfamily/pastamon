package com.pastamon.domain.model.restaurant

enum class FacilityType {
    KITCHEN,
    DINING_ROOM,
    STORAGE,
    GARDEN
}

data class Facility(
    val type: FacilityType,
    val level: Int,
    val capacity: Int
)
