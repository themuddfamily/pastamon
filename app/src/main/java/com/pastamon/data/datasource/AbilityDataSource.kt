package com.pastamon.data.datasource

import com.pastamon.domain.model.battle.Ability
import com.pastamon.domain.model.battle.AbilityTrigger

/**
 * Data source providing all Pastamon abilities.
 * Contains starter, common, legendary, and mythical abilities.
 */
object AbilityDataSource {

    private val abilities = listOf(
        // ==================== STARTER ABILITIES ====================
        Ability(
            id = "al_dente",
            name = "Al Dente",
            description = "Takes 20% less damage when HP > 50%",
            trigger = AbilityTrigger.ON_DAMAGED
        ),
        Ability(
            id = "pasta_perfection",
            name = "Pasta Perfection",
            description = "Critical hits deal 3x damage instead of 2x",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "stuffed_shield",
            name = "Stuffed Shield",
            description = "25% chance to nullify incoming attack",
            trigger = AbilityTrigger.ON_DAMAGED
        ),
        Ability(
            id = "filling_fury",
            name = "Filling Fury",
            description = "Attack type matches filling (changes with held item)",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "tube_rush",
            name = "Tube Rush",
            description = "First attack each battle deals 1.5x damage",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "arrabiata_mode",
            name = "Arrabiata Mode",
            description = "ATK +50% when inflicted with status condition",
            trigger = AbilityTrigger.PASSIVE
        ),

        // ==================== COMMON ABILITIES ====================
        // Curly Pasta Family
        Ability(
            id = "curl_defense",
            name = "Curl Defense",
            description = "DEF +1 stage when hit by an attack",
            trigger = AbilityTrigger.ON_DAMAGED
        ),
        Ability(
            id = "pipe_pressure",
            name = "Pipe Pressure",
            description = "Water moves deal 1.5x damage",
            trigger = AbilityTrigger.PASSIVE
        ),

        // Farfalle Family
        Ability(
            id = "flutter",
            name = "Flutter",
            description = "15% chance to dodge any attack",
            trigger = AbilityTrigger.ON_DAMAGED
        ),
        Ability(
            id = "butterfly_storm",
            name = "Butterfly Storm",
            description = "Air moves hit all enemies",
            trigger = AbilityTrigger.PASSIVE
        ),

        // Long Pasta Family
        Ability(
            id = "tangle",
            name = "Tangle",
            description = "20% chance to reduce enemy SPD when attacking",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "strangulation",
            name = "Strangulation",
            description = "Trapping moves last +1 turn",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "ribbon_dance",
            name = "Ribbon Dance",
            description = "Evasion +1 after using status move",
            trigger = AbilityTrigger.ON_MOVE_USED
        ),
        Ability(
            id = "alfredo_armor",
            name = "Alfredo Armor",
            description = "Cream moves heal 25% of damage dealt",
            trigger = AbilityTrigger.ON_HIT
        ),

        // Small Pasta Family
        Ability(
            id = "tiny_swarm",
            name = "Tiny Swarm",
            description = "Attacks hit 2-5 times at 20% power each",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "pasta_plague",
            name = "Pasta Plague",
            description = "Multi-hit moves always hit 5 times",
            trigger = AbilityTrigger.PASSIVE
        ),

        // Angel Hair Family
        Ability(
            id = "angel_hair",
            name = "Angel Hair",
            description = "Always moves first in priority bracket",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "divine_strands",
            name = "Divine Strands",
            description = "Immune to Dark-type moves",
            trigger = AbilityTrigger.PASSIVE
        ),

        // Tube Pasta Family
        Ability(
            id = "hollow_core",
            name = "Hollow Core",
            description = "Unaffected by stat-lowering moves",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "sauce_channel",
            name = "Sauce Channel",
            description = "Sauce moves gain +50% power",
            trigger = AbilityTrigger.PASSIVE
        ),

        // ==================== STUFFED FAMILY ====================
        Ability(
            id = "ring_spin",
            name = "Ring Spin",
            description = "Evasion +15%",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "meat_mind",
            name = "Meat Mind",
            description = "Psychic moves have 30% flinch chance",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "hearty_fill",
            name = "Hearty Fill",
            description = "Recovers 10% HP each turn",
            trigger = AbilityTrigger.END_OF_TURN
        ),
        Ability(
            id = "feast_mode",
            name = "Feast Mode",
            description = "KO's restore 25% HP",
            trigger = AbilityTrigger.ON_KO
        ),
        Ability(
            id = "half_moon",
            name = "Half Moon",
            description = "ATK +30% at night",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "crescent_slash",
            name = "Crescent Slash",
            description = "Dark moves crit more often",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "little_hat",
            name = "Little Hat",
            description = "Immune to confusion",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "thinking_cap",
            name = "Thinking Cap",
            description = "Psychic moves ignore type resistance",
            trigger = AbilityTrigger.PASSIVE
        ),

        // ==================== POTATO FAMILY ====================
        Ability(
            id = "soft_landing",
            name = "Soft Landing",
            description = "Immune to recoil damage",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "dumpling_roll",
            name = "Dumpling Roll",
            description = "Contact moves have +20% power",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "dumpling_fortress",
            name = "Dumpling Fortress",
            description = "Team takes 20% less damage",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "german_engineering",
            name = "German Engineering",
            description = "Moves have +10% accuracy",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "precision_strike",
            name = "Precision Strike",
            description = "Moves never miss",
            trigger = AbilityTrigger.PASSIVE
        ),

        // ==================== RICE FAMILY ====================
        Ability(
            id = "spicy_broth",
            name = "Spicy Broth",
            description = "Fire moves heal allies 10%",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "boiling_point",
            name = "Boiling Point",
            description = "Fire power +20% in rain",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "perfect_broth",
            name = "Perfect Broth",
            description = "Fire and Water moves both powered up",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "slippery",
            name = "Slippery",
            description = "Cannot be trapped",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "silent_noodle",
            name = "Silent Noodle",
            description = "First move each battle has +2 priority",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "buckwheat_power",
            name = "Buckwheat Power",
            description = "Immune to Wheat weakness",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "static_noodle",
            name = "Static Noodle",
            description = "Contact damages attacker 12.5%",
            trigger = AbilityTrigger.ON_DAMAGED
        ),
        Ability(
            id = "aromatic",
            name = "Aromatic",
            description = "Boosts ally SPEC ATK by 20%",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "soul_soup",
            name = "Soul Soup",
            description = "Healing moves are 50% more effective",
            trigger = AbilityTrigger.PASSIVE
        ),

        // ==================== BAKED FAMILY ====================
        Ability(
            id = "layered_defense",
            name = "Layered Defense",
            description = "DEF +1 each turn (max +6)",
            trigger = AbilityTrigger.END_OF_TURN
        ),
        Ability(
            id = "nine_layers",
            name = "Nine Layers",
            description = "Multi-hit (3-9) based on turns in battle",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "rolled_up",
            name = "Rolled Up",
            description = "Takes 50% damage when asleep",
            trigger = AbilityTrigger.ON_DAMAGED
        ),
        Ability(
            id = "baked_rage",
            name = "Baked Rage",
            description = "ATK +100% for 3 turns after waking",
            trigger = AbilityTrigger.ON_STATUS_CURE
        ),
        Ability(
            id = "cheese_shield",
            name = "Cheese Shield",
            description = "Special attacks deal -25%",
            trigger = AbilityTrigger.ON_DAMAGED
        ),
        Ability(
            id = "mind_melt",
            name = "Mind Melt",
            description = "Lowers enemy SPEC DEF on hit",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "tube_network",
            name = "Tube Network",
            description = "Can switch out after attacking",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "reinforced_tubes",
            name = "Reinforced Tubes",
            description = "Steel moves gain STAB even without Steel type",
            trigger = AbilityTrigger.PASSIVE
        ),

        // ==================== LEGENDARY ABILITIES ====================
        Ability(
            id = "creamy_devastation",
            name = "Creamy Devastation",
            description = "Ignores all defensive buffs and abilities",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "gardens_blessing",
            name = "Garden's Blessing",
            description = "Team heals 6.25% HP each turn",
            trigger = AbilityTrigger.END_OF_TURN
        ),
        Ability(
            id = "ragu_rampage",
            name = "Ragu Rampage",
            description = "Fire moves burn for double damage",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "frozen_cream",
            name = "Frozen Cream",
            description = "All enemies SPD -50% while in battle",
            trigger = AbilityTrigger.ON_ENTER
        ),
        Ability(
            id = "basil_breath",
            name = "Basil Breath",
            description = "All attacks poison; poison deals 2x damage",
            trigger = AbilityTrigger.ON_HIT
        ),
        Ability(
            id = "omniscient_ear",
            name = "Omniscient Ear",
            description = "Sees enemy's selected move before choosing",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "void_emperor",
            name = "Void Emperor",
            description = "Nullifies enemy abilities",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "thousand_layers",
            name = "Thousand Layers",
            description = "Physical damage reduced by 50%",
            trigger = AbilityTrigger.ON_DAMAGED
        ),
        Ability(
            id = "fried_fury",
            name = "Fried Fury",
            description = "Fire moves have +50% crit rate",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "grandmas_love",
            name = "Grandma's Love",
            description = "All allies cannot faint while Nonnalina is healthy",
            trigger = AbilityTrigger.PASSIVE
        ),

        // ==================== MYTHICAL ABILITIES ====================
        Ability(
            id = "first_flour",
            name = "First Flour",
            description = "All stats +20% if only Pastamon in party",
            trigger = AbilityTrigger.PASSIVE
        ),
        Ability(
            id = "ink_cloud",
            name = "Ink Cloud",
            description = "50% chance to make all enemies miss",
            trigger = AbilityTrigger.ON_ENTER
        ),
        Ability(
            id = "truffle_hunt",
            name = "Truffle Hunt",
            description = "Finds rare items after battle",
            trigger = AbilityTrigger.END_OF_BATTLE
        )
    )

    /**
     * Returns all available abilities.
     */
    fun getAllAbilities(): List<Ability> = abilities

    /**
     * Finds an ability by its unique identifier.
     * @param id The ability ID to search for
     * @return The ability if found, null otherwise
     */
    fun getById(id: String): Ability? = abilities.find { it.id == id }

    /**
     * Finds all abilities with a specific trigger type.
     * @param trigger The trigger type to filter by
     * @return List of abilities with the specified trigger
     */
    fun getByTrigger(trigger: AbilityTrigger): List<Ability> =
        abilities.filter { it.trigger == trigger }

    /**
     * Searches abilities by name (case-insensitive partial match).
     * @param query The search query
     * @return List of abilities matching the query
     */
    fun searchByName(query: String): List<Ability> =
        abilities.filter { it.name.contains(query, ignoreCase = true) }
}
