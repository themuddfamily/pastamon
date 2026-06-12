package com.pastamon.domain.model.world

// TrainerPastamon is defined in Location.kt

data class Trainer(
    val id: String,
    val name: String,
    val trainerClass: TrainerClass,
    val team: List<TrainerPastamon>,
    val defeatQuote: String,
    val prizeMoney: Int,
    val isDefeated: Boolean = false,
    val canRematch: Boolean = false
)

enum class TrainerClass(val displayName: String, val baseMoneyMultiplier: Float) {
    YOUNGSTER("Youngster", 1.0f),
    LASS("Lass", 1.0f),
    CHEF("Chef", 1.5f),
    SOUS_CHEF("Sous Chef", 2.0f),
    HEAD_CHEF("Head Chef", 2.5f),
    FOOD_CRITIC("Food Critic", 3.0f),
    TEAM_GRUNT("Team Overcooked Grunt", 1.2f),
    TEAM_ADMIN("Team Overcooked Admin", 2.0f),
    TEAM_LEADER("Team Overcooked Leader", 3.0f),
    GYM_LEADER("Kitchen Master", 4.0f),
    ELITE_FOUR("Elite Fork", 5.0f),
    CHAMPION("Grandmaster", 6.0f)
}
