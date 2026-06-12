package com.pastamon.domain.model.player

data class Player(
    val id: Long = 0,
    val name: String,
    val gender: Gender = Gender.NEUTRAL,
    val appearance: PlayerAppearance = PlayerAppearance(),
    val money: Int = 3000,
    val badges: List<Badge> = emptyList(),
    val currentLocation: String = "tagliatelle_town",
    val playTimeSeconds: Long = 0,
    val storyProgress: Int = 0,
    val lastSaveTime: Long = System.currentTimeMillis()
)

enum class Gender { MALE, FEMALE, NEUTRAL }

data class PlayerAppearance(
    val skinTone: Int = 0,
    val hairColor: Int = 0,
    val hairStyle: Int = 0,
    val outfit: Int = 0
)
