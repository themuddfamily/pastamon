package com.pastamon.domain.model.pastamon

/**
 * All Pastamon types in the game.
 *
 * Primary types are based on pasta/food ingredients:
 * WHEAT, CHEESE, MEAT, TOMATO, CREAM, HERB, VEGETABLE, EGG, POTATO, RICE, PASTRY
 *
 * Secondary types add elemental/magical properties:
 * FIRE, ICE, ELECTRIC, DARK, LIGHT, PSYCHIC, STEEL, AIR, WATER, BUG
 */
enum class PastamonType {
    // Primary Types (Food-based)
    WHEAT,
    CHEESE,
    MEAT,
    TOMATO,
    CREAM,
    HERB,
    VEGETABLE,
    EGG,
    POTATO,
    RICE,
    PASTRY,

    // Secondary Types (Elemental/Magical)
    FIRE,
    ICE,
    ELECTRIC,
    DARK,
    LIGHT,
    PSYCHIC,
    STEEL,
    AIR,
    WATER,
    BUG;

    companion object {
        /**
         * Returns all primary (food-based) types
         */
        val primaryTypes: List<PastamonType>
            get() = listOf(WHEAT, CHEESE, MEAT, TOMATO, CREAM, HERB, VEGETABLE, EGG, POTATO, RICE, PASTRY)

        /**
         * Returns all secondary (elemental) types
         */
        val secondaryTypes: List<PastamonType>
            get() = listOf(FIRE, ICE, ELECTRIC, DARK, LIGHT, PSYCHIC, STEEL, AIR, WATER, BUG)

        /**
         * Check if a type is a primary (food-based) type
         */
        fun isPrimaryType(type: PastamonType): Boolean = type in primaryTypes

        /**
         * Check if a type is a secondary (elemental) type
         */
        fun isSecondaryType(type: PastamonType): Boolean = type in secondaryTypes
    }
}
