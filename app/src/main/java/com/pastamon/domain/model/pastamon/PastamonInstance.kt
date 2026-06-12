package com.pastamon.domain.model.pastamon

import kotlin.math.floor

/**
 * Represents an individual Pastamon owned by a player.
 * Contains all instance-specific data that differs from the species definition.
 *
 * @property id Unique instance ID (database primary key)
 * @property speciesId The Pastadex number of this Pastamon's species
 * @property nickname Custom nickname, null uses species name
 * @property level Current level (1-100)
 * @property experience Current experience points
 * @property currentHp Current hit points
 * @property freshness Freshness level 0-100 (affects performance, like Pokemon's happiness in Amie)
 * @property nature The nature affecting stat growth
 * @property ivs Individual Values (genetic stats, 0-31 each)
 * @property evs Effort Values (trained stats, 0-252 each, 510 total max)
 * @property moves List of move IDs this Pastamon knows (max 4)
 * @property heldItem Item ID being held, null if none
 * @property friendship Friendship/happiness value (0-255)
 * @property caughtLocation Where this Pastamon was caught
 * @property caughtTime Timestamp when caught
 * @property originalTrainer Name of the original trainer who caught this Pastamon
 * @property isShiny Whether this is a shiny variant
 * @property statusCondition Current status condition, null if healthy
 */
data class PastamonInstance(
    val id: Long,
    val speciesId: Int,
    val nickname: String? = null,
    val level: Int,
    val experience: Int,
    val currentHp: Int,
    val freshness: Float,
    val nature: PastamonNature,
    val ivs: PastamonStats,
    val evs: PastamonStats,
    val moves: List<String>,
    val heldItem: String? = null,
    val friendship: Int,
    val caughtLocation: String,
    val caughtTime: Long,
    val originalTrainer: String,
    val isShiny: Boolean = false,
    val statusCondition: StatusCondition? = null
) {
    init {
        require(level in 1..MAX_LEVEL) { "Level must be between 1 and $MAX_LEVEL" }
        require(freshness in 0f..100f) { "Freshness must be between 0 and 100" }
        require(moves.size <= MAX_MOVES) { "Cannot have more than $MAX_MOVES moves" }
        require(friendship in 0..MAX_FRIENDSHIP) { "Friendship must be between 0 and $MAX_FRIENDSHIP" }
        require(evs.total <= PastamonStats.MAX_TOTAL_EVS) {
            "Total EVs cannot exceed ${PastamonStats.MAX_TOTAL_EVS}"
        }
    }

    /**
     * Display name - returns nickname if set, otherwise needs species name from repository
     */
    val displayName: String
        get() = nickname ?: "Pastamon #$speciesId"

    /**
     * Whether this Pastamon has fainted (0 HP)
     */
    val isFainted: Boolean
        get() = currentHp <= 0

    /**
     * Whether this Pastamon is at full health
     */
    val isFullHealth: Boolean
        get() = currentHp >= calculateMaxHp(level, 50, ivs.hp, evs.hp) // Uses placeholder base HP

    /**
     * HP percentage (0.0 to 1.0)
     */
    fun getHpPercentage(baseHp: Int): Float {
        val maxHp = calculateMaxHp(level, baseHp, ivs.hp, evs.hp)
        return if (maxHp > 0) currentHp.toFloat() / maxHp else 0f
    }

    /**
     * Whether this Pastamon can evolve at its current level
     */
    fun canEvolveByLevel(evolutionInfo: EvolutionInfo?): Boolean {
        if (evolutionInfo == null) return false
        if (evolutionInfo.evolutionType != EvolutionType.LEVEL) return false
        return level >= (evolutionInfo.levelRequired ?: Int.MAX_VALUE)
    }

    /**
     * Whether this Pastamon can evolve by friendship
     */
    fun canEvolveByFriendship(evolutionInfo: EvolutionInfo?): Boolean {
        if (evolutionInfo == null) return false
        if (evolutionInfo.evolutionType != EvolutionType.FRIENDSHIP) return false
        return friendship >= (evolutionInfo.friendshipRequired ?: Int.MAX_VALUE)
    }

    /**
     * Calculates effective stats using the Pokemon stat formula.
     * This requires the base stats from the species definition.
     *
     * @param baseStats The base stats from the PastamonSpecies
     * @return The calculated effective stats at current level
     */
    fun calculateEffectiveStats(baseStats: PastamonStats): PastamonStats {
        return PastamonStats(
            hp = calculateMaxHp(level, baseStats.hp, ivs.hp, evs.hp),
            attack = calculateOtherStat(level, baseStats.attack, ivs.attack, evs.attack, StatType.ATTACK),
            defense = calculateOtherStat(level, baseStats.defense, ivs.defense, evs.defense, StatType.DEFENSE),
            speed = calculateOtherStat(level, baseStats.speed, ivs.speed, evs.speed, StatType.SPEED),
            specialAttack = calculateOtherStat(level, baseStats.specialAttack, ivs.specialAttack, evs.specialAttack, StatType.SPECIAL_ATTACK),
            specialDefense = calculateOtherStat(level, baseStats.specialDefense, ivs.specialDefense, evs.specialDefense, StatType.SPECIAL_DEFENSE)
        )
    }

    /**
     * Calculates HP using the Pokemon formula:
     * HP = floor((2 * Base + IV + floor(EV/4)) * Level / 100) + Level + 10
     */
    private fun calculateMaxHp(level: Int, base: Int, iv: Int, ev: Int): Int {
        return floor((2.0 * base + iv + floor(ev / 4.0)) * level / 100.0).toInt() + level + 10
    }

    /**
     * Calculates other stats (Attack, Defense, Speed, Sp.Atk, Sp.Def) using the Pokemon formula:
     * Stat = floor((floor((2 * Base + IV + floor(EV/4)) * Level / 100) + 5) * Nature)
     */
    private fun calculateOtherStat(level: Int, base: Int, iv: Int, ev: Int, statType: StatType): Int {
        val baseStat = floor((2.0 * base + iv + floor(ev / 4.0)) * level / 100.0).toInt() + 5
        return floor(baseStat * nature.getStatMultiplier(statType)).toInt()
    }

    /**
     * Experience required for next level
     */
    fun experienceToNextLevel(): Int {
        if (level >= MAX_LEVEL) return 0
        return experienceForLevel(level + 1) - experience
    }

    /**
     * Whether this Pastamon is ready to level up
     */
    fun canLevelUp(): Boolean {
        if (level >= MAX_LEVEL) return false
        return experience >= experienceForLevel(level + 1)
    }

    companion object {
        const val MAX_LEVEL = 100
        const val MAX_MOVES = 4
        const val MAX_FRIENDSHIP = 255

        /**
         * Calculates experience required for a given level using medium-fast growth rate.
         * Formula: level^3
         */
        fun experienceForLevel(level: Int): Int {
            return level * level * level
        }

        /**
         * Creates a new wild Pastamon instance
         */
        fun createWild(
            speciesId: Int,
            level: Int,
            location: String
        ): PastamonInstance {
            val ivs = PastamonStats.randomIVs()
            return PastamonInstance(
                id = 0L, // Will be assigned by database
                speciesId = speciesId,
                nickname = null,
                level = level,
                experience = experienceForLevel(level),
                currentHp = 999, // Should be recalculated with actual base stats
                freshness = 70f,
                nature = PastamonNature.random(),
                ivs = ivs,
                evs = PastamonStats.zero(),
                moves = emptyList(), // Should be populated based on species learnset
                heldItem = null,
                friendship = 70,
                caughtLocation = location,
                caughtTime = System.currentTimeMillis(),
                originalTrainer = "Wild",
                isShiny = (1..4096).random() == 1 // 1/4096 shiny chance
            )
        }

        /**
         * Creates a starter Pastamon with better IVs
         */
        fun createStarter(
            speciesId: Int,
            trainerName: String
        ): PastamonInstance {
            // Starters get at least 3 perfect IVs
            val ivs = PastamonStats.randomIVs().let { baseIvs ->
                val stats = listOf(
                    baseIvs.hp, baseIvs.attack, baseIvs.defense,
                    baseIvs.speed, baseIvs.specialAttack, baseIvs.specialDefense
                ).toMutableList()

                // Randomly set 3 stats to perfect
                val indices = (0..5).shuffled().take(3)
                indices.forEach { stats[it] = 31 }

                PastamonStats(
                    hp = stats[0],
                    attack = stats[1],
                    defense = stats[2],
                    speed = stats[3],
                    specialAttack = stats[4],
                    specialDefense = stats[5]
                )
            }

            return PastamonInstance(
                id = 0L,
                speciesId = speciesId,
                nickname = null,
                level = 5,
                experience = experienceForLevel(5),
                currentHp = 999, // Should be recalculated
                freshness = 100f,
                nature = PastamonNature.random(),
                ivs = ivs,
                evs = PastamonStats.zero(),
                moves = emptyList(),
                heldItem = null,
                friendship = 70,
                caughtLocation = "Professor's Kitchen",
                caughtTime = System.currentTimeMillis(),
                originalTrainer = trainerName,
                isShiny = (1..4096).random() == 1
            )
        }
    }
}

/**
 * Status conditions that can affect a Pastamon in battle.
 */
enum class StatusCondition {
    /** Cannot move, thaws after some turns or fire moves */
    FROZEN,

    /** Takes damage each turn */
    BURNED,

    /** Cannot act, wakes after some turns */
    ASLEEP,

    /** Takes damage each turn */
    POISONED,

    /** Takes increasing damage each turn */
    BADLY_POISONED,

    /** May not be able to move */
    PARALYZED,

    /** Goes stale - reduced freshness effect */
    STALE
}
