package com.pastamon.data.datasource

import com.pastamon.domain.model.pastamon.PastamonCategory
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.model.pastamon.PastamonType

/**
 * Data source containing fusion recipes and rules.
 * Defines special fusion combinations and regular fusion mechanics.
 */
object FusionDataSource {

    /**
     * Special fusion recipe data class.
     *
     * @property parent1SpeciesId First parent species ID
     * @property parent2SpeciesId Second parent species ID
     * @property resultName Name of the special fusion form
     * @property resultTypes Types of the fusion result
     * @property resultStats Base stats for the fusion result
     * @property resultAbility Ability for the fusion result
     * @property fusionTimeHours Time required for fusion
     */
    data class SpecialFusionRecipe(
        val parent1SpeciesId: Int,
        val parent2SpeciesId: Int,
        val resultName: String,
        val resultTypes: List<PastamonType>,
        val resultStats: PastamonStats,
        val resultAbility: String,
        val fusionTimeHours: Int = 8
    ) {
        /**
         * Check if given species IDs match this recipe (order doesn't matter)
         */
        fun matches(speciesId1: Int, speciesId2: Int): Boolean {
            return (speciesId1 == parent1SpeciesId && speciesId2 == parent2SpeciesId) ||
                   (speciesId1 == parent2SpeciesId && speciesId2 == parent1SpeciesId)
        }
    }

    /**
     * All special fusion recipes in the game.
     * These create unique fusion forms that cannot be obtained otherwise.
     */
    val specialFusionRecipes: List<SpecialFusionRecipe> = listOf(
        // Spaghettitan (ID: 3) + Linguinox (ID: 13) = Spaghelinguini (Wheat/Steel/Dark)
        SpecialFusionRecipe(
            parent1SpeciesId = 3,  // Spaghettitan
            parent2SpeciesId = 13, // Linguinox
            resultName = "Spaghelinguini",
            resultTypes = listOf(PastamonType.WHEAT, PastamonType.STEEL, PastamonType.DARK),
            resultStats = PastamonStats(
                hp = 90,
                attack = 88,
                defense = 85,
                speed = 95,
                specialAttack = 90,
                specialDefense = 85
            ),
            resultAbility = "Twilight Strand",
            fusionTimeHours = 12
        ),

        // Raviolord (ID: 6) + Gnocchi (ID: 34) = Raviognochi (Wheat/Cheese/Potato/Steel)
        SpecialFusionRecipe(
            parent1SpeciesId = 6,  // Raviolord
            parent2SpeciesId = 34, // Gnocchi
            resultName = "Raviognochi",
            resultTypes = listOf(PastamonType.WHEAT, PastamonType.CHEESE, PastamonType.POTATO, PastamonType.STEEL),
            resultStats = PastamonStats(
                hp = 95,
                attack = 90,
                defense = 100,
                speed = 50,
                specialAttack = 85,
                specialDefense = 90
            ),
            resultAbility = "Stuffed Fortress",
            fusionTimeHours = 10
        ),

        // Ramenator (ID: 43) + Tortellini (ID: 25) = Ramenitto (Rice/Fire/Psychic)
        // Note: Using Ramenator since there's no "Ramenlord" - closest match
        SpecialFusionRecipe(
            parent1SpeciesId = 43, // Ramenator
            parent2SpeciesId = 25, // Tortellini (using as stand-in for Tortellord concept)
            resultName = "Ramenitto",
            resultTypes = listOf(PastamonType.RICE, PastamonType.FIRE, PastamonType.PSYCHIC),
            resultStats = PastamonStats(
                hp = 80,
                attack = 85,
                defense = 75,
                speed = 90,
                specialAttack = 95,
                specialDefense = 85
            ),
            resultAbility = "Broth Mind",
            fusionTimeHours = 10
        ),

        // Pennihilator (ID: 9) + Lasagna (ID: 48) = Pennesagna (Wheat/Fire/Cheese)
        SpecialFusionRecipe(
            parent1SpeciesId = 9,  // Pennihilator
            parent2SpeciesId = 48, // Lasagna
            resultName = "Pennesagna",
            resultTypes = listOf(PastamonType.WHEAT, PastamonType.FIRE, PastamonType.CHEESE),
            resultStats = PastamonStats(
                hp = 92,
                attack = 95,
                defense = 95,
                speed = 65,
                specialAttack = 85,
                specialDefense = 85
            ),
            resultAbility = "Layered Inferno",
            fusionTimeHours = 12
        )
    )

    /**
     * Starting species ID for special fusion forms.
     * These are assigned IDs starting at 200 to avoid conflicts with regular Pastamon.
     */
    private const val SPECIAL_FUSION_BASE_ID = 200

    /**
     * Gets a special fusion species ID by fusion form name.
     */
    fun getSpecialFusionId(fusionFormName: String): Int {
        val index = specialFusionRecipes.indexOfFirst { it.resultName == fusionFormName }
        return if (index >= 0) SPECIAL_FUSION_BASE_ID + index else -1
    }

    /**
     * Finds a special fusion recipe for the given parent species IDs.
     * @return The matching recipe or null if no special fusion exists
     */
    fun findSpecialFusion(speciesId1: Int, speciesId2: Int): SpecialFusionRecipe? {
        return specialFusionRecipes.find { it.matches(speciesId1, speciesId2) }
    }

    /**
     * Checks if two species can create a special fusion.
     */
    fun isSpecialFusion(speciesId1: Int, speciesId2: Int): Boolean {
        return findSpecialFusion(speciesId1, speciesId2) != null
    }

    // ==================== REGULAR FUSION RULES ====================

    /**
     * Type families for determining fusion compatibility.
     * Pastamon in the same type family have higher fusion success rates.
     */
    val typeFamilies: Map<String, List<PastamonType>> = mapOf(
        "Wheat Family" to listOf(PastamonType.WHEAT, PastamonType.PASTRY),
        "Protein Family" to listOf(PastamonType.MEAT, PastamonType.EGG, PastamonType.CHEESE),
        "Vegetable Family" to listOf(PastamonType.VEGETABLE, PastamonType.TOMATO, PastamonType.HERB),
        "Dairy Family" to listOf(PastamonType.CREAM, PastamonType.CHEESE),
        "Starch Family" to listOf(PastamonType.WHEAT, PastamonType.POTATO, PastamonType.RICE),
        "Fire Family" to listOf(PastamonType.FIRE, PastamonType.ELECTRIC),
        "Cold Family" to listOf(PastamonType.ICE, PastamonType.WATER),
        "Mystic Family" to listOf(PastamonType.PSYCHIC, PastamonType.LIGHT, PastamonType.DARK),
        "Physical Family" to listOf(PastamonType.STEEL, PastamonType.AIR, PastamonType.BUG)
    )

    /**
     * Checks if two types belong to the same type family.
     */
    fun areInSameTypeFamily(type1: PastamonType, type2: PastamonType): Boolean {
        return typeFamilies.values.any { family ->
            type1 in family && type2 in family
        }
    }

    /**
     * Gets all types that share a family with the given type.
     */
    fun getRelatedTypes(type: PastamonType): Set<PastamonType> {
        val related = mutableSetOf<PastamonType>()
        typeFamilies.values.forEach { family ->
            if (type in family) {
                related.addAll(family)
            }
        }
        return related
    }

    /**
     * Fusion rules based on type combinations.
     */
    data class FusionRule(
        val successChance: Float,
        val minTimeHours: Int,
        val maxTimeHours: Int,
        val requiredCatalyst: String
    ) {
        fun getRandomFusionTime(): Int = (minTimeHours..maxTimeHours).random()
    }

    /**
     * Fusion rule for same type family Pastamon.
     * 80% success, 1-4 hours, standard catalyst
     */
    val sameTypeFamilyRule = FusionRule(
        successChance = 0.8f,
        minTimeHours = 1,
        maxTimeHours = 4,
        requiredCatalyst = "Standard Fusion Flour"
    )

    /**
     * Fusion rule for different type Pastamon.
     * 50% success, 4-12 hours, premium catalyst
     */
    val differentTypesRule = FusionRule(
        successChance = 0.5f,
        minTimeHours = 4,
        maxTimeHours = 12,
        requiredCatalyst = "Premium Fusion Flour"
    )

    /**
     * Fusion rule for legendary involvement.
     * 10% success, 24 hours, special catalyst
     */
    val legendaryRule = FusionRule(
        successChance = 0.1f,
        minTimeHours = 24,
        maxTimeHours = 24,
        requiredCatalyst = "Legendary Fusion Flour"
    )

    /**
     * Determines the fusion rule to apply based on the Pastamon involved.
     */
    fun getFusionRule(
        types1: List<PastamonType>,
        types2: List<PastamonType>,
        category1: PastamonCategory,
        category2: PastamonCategory
    ): FusionRule {
        // Check for legendary/mythical involvement
        val hasLegendary = category1 == PastamonCategory.LEGENDARY ||
                          category1 == PastamonCategory.MYTHICAL ||
                          category2 == PastamonCategory.LEGENDARY ||
                          category2 == PastamonCategory.MYTHICAL

        if (hasLegendary) {
            return legendaryRule
        }

        // Check if any types are in the same family
        val shareFamily = types1.any { type1 ->
            types2.any { type2 -> areInSameTypeFamily(type1, type2) }
        }

        return if (shareFamily) sameTypeFamilyRule else differentTypesRule
    }

    /**
     * Gets possible fusion results based on the parents' types.
     * Returns species IDs of potential offspring.
     */
    fun getPossibleResults(types1: List<PastamonType>, types2: List<PastamonType>): List<Int> {
        // Combine parent types and find related types
        val combinedTypes = (types1 + types2).toSet()
        val relatedTypes = combinedTypes.flatMap { getRelatedTypes(it) }.toSet()

        // Get all Pastamon that have at least one matching type
        val allPastamon = PastamonDataSource.allPastamon
        return allPastamon
            .filter { species ->
                species.types.any { it in relatedTypes } &&
                species.category != PastamonCategory.LEGENDARY &&
                species.category != PastamonCategory.MYTHICAL
            }
            .map { it.id }
            .take(10) // Limit to 10 possible results
    }

    /**
     * Calculates averaged stats with variance for fusion result.
     *
     * @param stats1 First parent's base stats
     * @param stats2 Second parent's base stats
     * @param variancePercent The percentage variance to apply (default 10%)
     * @return New stats with averaged values and random variance
     */
    fun calculateFusionStats(
        stats1: PastamonStats,
        stats2: PastamonStats,
        variancePercent: Int = 10
    ): PastamonStats {
        fun averageWithVariance(val1: Int, val2: Int): Int {
            val average = (val1 + val2) / 2
            val variance = (average * variancePercent / 100)
            return average + (-variance..variance).random()
        }

        return PastamonStats(
            hp = averageWithVariance(stats1.hp, stats2.hp),
            attack = averageWithVariance(stats1.attack, stats2.attack),
            defense = averageWithVariance(stats1.defense, stats2.defense),
            speed = averageWithVariance(stats1.speed, stats2.speed),
            specialAttack = averageWithVariance(stats1.specialAttack, stats2.specialAttack),
            specialDefense = averageWithVariance(stats1.specialDefense, stats2.specialDefense)
        )
    }

    /**
     * Selects inherited moves from both parents.
     * Picks 2 random moves from each parent (or all if fewer available).
     *
     * @param moves1 First parent's moves
     * @param moves2 Second parent's moves
     * @return List of inherited moves (up to 4)
     */
    fun selectInheritedMoves(moves1: List<String>, moves2: List<String>): List<String> {
        val inherited = mutableListOf<String>()

        // Take up to 2 random moves from parent 1
        inherited.addAll(moves1.shuffled().take(2))

        // Take up to 2 random moves from parent 2
        inherited.addAll(moves2.shuffled().take(2))

        return inherited.distinct().take(4)
    }

    /**
     * Randomly selects an ability from one of the parents.
     */
    fun selectInheritedAbility(ability1: String, ability2: String): String {
        return if ((0..1).random() == 0) ability1 else ability2
    }

    /**
     * Incompatible species pairs that cannot be fused.
     */
    val incompatiblePairs: Set<Pair<Int, Int>> = setOf(
        // Mythical Pastamon cannot fuse with each other
        Pair(106, 107), // Nonnamia + Dolcevita
        Pair(106, 108), // Nonnamia + Ultimapasta
        Pair(107, 108)  // Dolcevita + Ultimapasta
    )

    /**
     * Checks if two species are incompatible for fusion.
     */
    fun areIncompatible(speciesId1: Int, speciesId2: Int): Boolean {
        return incompatiblePairs.any { (a, b) ->
            (speciesId1 == a && speciesId2 == b) || (speciesId1 == b && speciesId2 == a)
        }
    }
}
