package com.pastamon.domain.model.pastamon

/**
 * Contains information about how a Pastamon can evolve.
 *
 * @property evolvesTo The species ID of the evolved form
 * @property evolutionType The method required for evolution
 * @property levelRequired Level needed for LEVEL type evolution
 * @property itemRequired Item name needed for ITEM type evolution
 * @property timeRequired Time of day needed for TIME type evolution
 * @property friendshipRequired Friendship level needed for FRIENDSHIP type evolution (0-255)
 * @property locationRequired Location name needed for LOCATION type evolution
 */
data class EvolutionInfo(
    val evolvesTo: Int,
    val evolutionType: EvolutionType,
    val levelRequired: Int? = null,
    val itemRequired: String? = null,
    val timeRequired: TimeOfDay? = null,
    val friendshipRequired: Int? = null,
    val locationRequired: String? = null
) {
    init {
        // Validate that required fields are present based on evolution type
        when (evolutionType) {
            EvolutionType.LEVEL -> require(levelRequired != null) {
                "Level evolution requires levelRequired"
            }
            EvolutionType.ITEM -> require(itemRequired != null) {
                "Item evolution requires itemRequired"
            }
            EvolutionType.FRIENDSHIP -> require(friendshipRequired != null) {
                "Friendship evolution requires friendshipRequired"
            }
            EvolutionType.TIME -> require(timeRequired != null) {
                "Time evolution requires timeRequired"
            }
            EvolutionType.LOCATION -> require(locationRequired != null) {
                "Location evolution requires locationRequired"
            }
            EvolutionType.TRADE, EvolutionType.NONE -> { /* No additional requirements */ }
        }
    }

    companion object {
        /**
         * Creates a level-based evolution
         */
        fun levelUp(evolvesTo: Int, level: Int) = EvolutionInfo(
            evolvesTo = evolvesTo,
            evolutionType = EvolutionType.LEVEL,
            levelRequired = level
        )

        /**
         * Creates an item-based evolution
         */
        fun useItem(evolvesTo: Int, item: String) = EvolutionInfo(
            evolvesTo = evolvesTo,
            evolutionType = EvolutionType.ITEM,
            itemRequired = item
        )

        /**
         * Creates a friendship-based evolution
         */
        fun friendship(evolvesTo: Int, minFriendship: Int = 220) = EvolutionInfo(
            evolvesTo = evolvesTo,
            evolutionType = EvolutionType.FRIENDSHIP,
            friendshipRequired = minFriendship
        )

        /**
         * Creates a time-based evolution (friendship + time of day)
         */
        fun timeOfDay(evolvesTo: Int, time: TimeOfDay, minFriendship: Int = 220) = EvolutionInfo(
            evolvesTo = evolvesTo,
            evolutionType = EvolutionType.TIME,
            timeRequired = time,
            friendshipRequired = minFriendship
        )

        /**
         * Creates a location-based evolution
         */
        fun atLocation(evolvesTo: Int, location: String) = EvolutionInfo(
            evolvesTo = evolvesTo,
            evolutionType = EvolutionType.LOCATION,
            locationRequired = location
        )

        /**
         * Creates a trade-based evolution
         */
        fun trade(evolvesTo: Int, heldItem: String? = null) = EvolutionInfo(
            evolvesTo = evolvesTo,
            evolutionType = EvolutionType.TRADE,
            itemRequired = heldItem
        )
    }
}

/**
 * The different methods by which a Pastamon can evolve.
 */
enum class EvolutionType {
    /** Evolves when reaching a certain level */
    LEVEL,

    /** Evolves when exposed to a specific item */
    ITEM,

    /** Evolves when friendship reaches a certain threshold */
    FRIENDSHIP,

    /** Evolves based on time of day (usually combined with friendship) */
    TIME,

    /** Evolves at a specific location */
    LOCATION,

    /** Evolves when traded */
    TRADE,

    /** Does not evolve (final form or standalone species) */
    NONE
}

/**
 * Time of day for time-based evolutions.
 */
enum class TimeOfDay {
    DAY,
    NIGHT;

    companion object {
        /**
         * Determines the time of day based on hour (0-23)
         */
        fun fromHour(hour: Int): TimeOfDay {
            return if (hour in 6..18) DAY else NIGHT
        }
    }
}
