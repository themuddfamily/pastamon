package com.pastamon.domain.model.world

import com.pastamon.domain.model.pastamon.PastamonInstance

// NPC, Position, and Direction are defined in Location.kt

enum class NPCType {
    CITIZEN,      // Regular NPC with dialogue
    TRAINER,      // Initiates battle on sight
    GYM_LEADER,   // Gym battle
    SHOP_KEEPER,  // Opens shop
    HEALER,       // Heals party (Kitchen nurse)
    QUEST_GIVER,  // Has quest
    STORY,        // Story-related NPC
    RIVAL,        // Rival character
    TEAM_GRUNT,   // Team Overcooked grunt
    TEAM_ADMIN,   // Team Overcooked admin
    TEAM_LEADER   // Chef Mushy
}

data class TrainerData(
    val team: List<Int>, // Species IDs
    val levels: List<Int>,
    val aiDifficulty: Int, // 1-10
    val defeatDialogue: String,
    val rematchTeam: List<Int>? = null,
    val rematchLevels: List<Int>? = null,
    val prize: Int
)
