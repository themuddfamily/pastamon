package com.pastamon.domain.model.pastamon

/**
 * Represents a Pastamon species definition in the Pastadex.
 * This is the "template" for all instances of this species.
 *
 * @property id The Pastadex number (unique identifier)
 * @property name The species name (e.g., "Spaghettini", "Fettuccine")
 * @property types List of types this species has (1-2 types)
 * @property baseStats The base stat values for this species
 * @property ability The name of this species' ability
 * @property abilityDescription Description of what the ability does
 * @property catchRate Catch rate from 0-255 (higher = easier to catch)
 * @property evolutionChain Evolution information, null if doesn't evolve
 * @property category The rarity category of this species
 * @property description Pastadex flavor text
 * @property height Height in meters
 * @property weight Weight in kilograms
 * @property baseExperience Base experience yield when defeated
 * @property baseFriendship Starting friendship value when caught (0-255)
 */
data class PastamonSpecies(
    val id: Int,
    val name: String,
    val types: List<PastamonType>,
    val baseStats: PastamonStats,
    val ability: String,
    val abilityDescription: String,
    val catchRate: Int,
    val evolutionChain: EvolutionInfo? = null,
    val category: PastamonCategory,
    val description: String = "",
    val height: Float = 1.0f,
    val weight: Float = 10.0f,
    val baseExperience: Int = 64,
    val baseFriendship: Int = 70
) {
    init {
        require(id > 0) { "Species ID must be positive" }
        require(name.isNotBlank()) { "Species name cannot be blank" }
        require(types.isNotEmpty() && types.size <= 2) { "Species must have 1 or 2 types" }
        require(catchRate in 0..255) { "Catch rate must be between 0 and 255" }
        require(baseFriendship in 0..255) { "Base friendship must be between 0 and 255" }
    }

    /**
     * The primary type of this species
     */
    val primaryType: PastamonType
        get() = types.first()

    /**
     * The secondary type of this species, if any
     */
    val secondaryType: PastamonType?
        get() = types.getOrNull(1)

    /**
     * Whether this species is a dual-type
     */
    val isDualType: Boolean
        get() = types.size == 2

    /**
     * Whether this species can evolve
     */
    val canEvolve: Boolean
        get() = evolutionChain != null && evolutionChain.evolutionType != EvolutionType.NONE

    /**
     * Whether this species is legendary or mythical
     */
    val isLegendaryOrMythical: Boolean
        get() = category == PastamonCategory.LEGENDARY || category == PastamonCategory.MYTHICAL

    /**
     * Base Stat Total (BST)
     */
    val baseStatTotal: Int
        get() = baseStats.total
}

/**
 * Categories of Pastamon rarity.
 */
enum class PastamonCategory {
    /** Starter Pastamon available at the beginning of the game */
    STARTER,

    /** Common Pastamon found frequently in the wild */
    COMMON,

    /** Rare Pastamon that are harder to find */
    RARE,

    /** Legendary Pastamon - one-of-a-kind powerful creatures */
    LEGENDARY,

    /** Mythical Pastamon - event-exclusive or extremely rare */
    MYTHICAL
}
