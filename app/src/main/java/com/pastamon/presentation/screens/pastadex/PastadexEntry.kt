package com.pastamon.presentation.screens.pastadex

import com.pastamon.domain.model.pastamon.PastamonType
import java.util.Locale

/**
 * UI model representing a Pastadex entry for display in the list.
 *
 * @property speciesId The Pastadex number of this species
 * @property name The display name - species name if seen, "???" if not
 * @property types List of types this species has (empty if not seen)
 * @property isSeen Whether the player has encountered this species
 * @property isCaught Whether the player has caught this species
 * @property spriteResId Resource ID for the sprite (or silhouette if not seen)
 * @property isSilhouette Whether to display as a silhouette
 */
data class PastadexEntry(
    val speciesId: Int,
    val name: String,
    val types: List<PastamonType>,
    val isSeen: Boolean,
    val isCaught: Boolean,
    val spriteResId: Int? = null,
    val isSilhouette: Boolean = !isSeen
) {
    /**
     * Display number formatted as 3 digits (e.g., "001", "042", "108")
     */
    val formattedNumber: String
        get() = String.format(Locale.US, "%03d", speciesId)

    /**
     * The display name - shows "???" if not seen
     */
    val displayName: String
        get() = if (isSeen) name else "???"

    companion object {
        /**
         * Creates an unknown/undiscovered entry
         */
        fun unknown(speciesId: Int): PastadexEntry = PastadexEntry(
            speciesId = speciesId,
            name = "???",
            types = emptyList(),
            isSeen = false,
            isCaught = false,
            spriteResId = null,
            isSilhouette = true
        )
    }
}

/**
 * Sort order options for the Pastadex.
 */
enum class SortOrder {
    /** Sort by Pastadex number (ascending) */
    NUMBER_ASC,

    /** Sort by Pastadex number (descending) */
    NUMBER_DESC,

    /** Sort alphabetically by name (A-Z) */
    NAME_ASC,

    /** Sort alphabetically by name (Z-A) */
    NAME_DESC,

    /** Sort by primary type */
    TYPE,

    /** Sort with caught first, then seen, then unknown */
    CAUGHT_FIRST,

    /** Sort with unknown first, then seen, then caught */
    CAUGHT_LAST
}

/**
 * Filter options for the Pastadex.
 */
data class PastadexFilter(
    val searchQuery: String = "",
    val typeFilter: PastamonType? = null,
    val showOnlySeen: Boolean = false,
    val showOnlyCaught: Boolean = false,
    val showOnlyUncaught: Boolean = false
)
