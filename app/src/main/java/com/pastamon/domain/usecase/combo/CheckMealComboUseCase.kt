package com.pastamon.domain.usecase.combo

import com.pastamon.domain.model.pastamon.PastamonInstance
import com.pastamon.domain.model.pastamon.PastamonSpecies
import com.pastamon.domain.model.pastamon.PastamonType
import javax.inject.Inject

/**
 * Represents a meal course for combo checking.
 */
enum class MealCourse {
    ANTIPASTO,    // Appetizer
    PRIMO,        // First course (usually pasta)
    SECONDO,      // Second course (usually meat/fish)
    CONTORNO,     // Side dish (vegetables)
    DOLCE         // Dessert
}

/**
 * Types of meal combos that can be achieved.
 */
enum class MealComboType(
    val displayName: String,
    val description: String
) {
    COMPLETE_DINNER(
        "Complete Dinner",
        "One each of Antipasto, Primo, Secondo, Contorno, and Dolce course Pastamon"
    ),
    PASTA_TRIO(
        "Pasta Trio",
        "Three different Wheat-type primary Pastamon"
    ),
    SAUCE_QUARTET(
        "Sauce Quartet",
        "Four Pastamon with Sauce-type moves or abilities"
    ),
    REGIONAL_PLATE(
        "Regional Plate",
        "All party members from the same region"
    ),
    BREAKFAST_SPECIAL(
        "Breakfast Special",
        "Three Egg-type Pastamon"
    ),
    CHEESE_BOARD(
        "Cheese Board",
        "Four Cheese-type Pastamon"
    ),
    VEGETARIAN_FEAST(
        "Vegetarian Feast",
        "Full party of Vegetable, Herb, or Wheat types (no Meat)"
    ),
    SURF_AND_TURF(
        "Surf & Turf",
        "At least one Meat-type and one Water-type"
    ),
    FIRE_AND_ICE(
        "Fire & Ice",
        "Both Fire-type and Ice-type in party"
    ),
    RAINBOW_PLATE(
        "Rainbow Plate",
        "Six different primary types in party"
    )
}

/**
 * Bonus effects from meal combos.
 */
data class MealComboBonus(
    val attackBonus: Float = 0f,
    val defenseBonus: Float = 0f,
    val speedBonus: Float = 0f,
    val expBonus: Float = 0f,
    val catchRateBonus: Float = 0f,
    val freshnessDecayReduction: Float = 0f,
    val specialEffect: String? = null
)

/**
 * Result of meal combo check.
 *
 * @property activeCombo The combo that is active (null if none)
 * @property bonus The bonus effects from the combo
 * @property comboProgress Progress toward incomplete combos
 * @property message Description of the active combo
 */
data class MealComboResult(
    val activeCombo: MealComboType?,
    val bonus: MealComboBonus,
    val comboProgress: Map<MealComboType, ComboProgress>,
    val message: String?
)

/**
 * Progress toward a specific combo.
 */
data class ComboProgress(
    val comboType: MealComboType,
    val currentCount: Int,
    val requiredCount: Int,
    val missingElements: List<String>
)

/**
 * Data about a party member for combo checking.
 */
data class PartyMemberData(
    val instance: PastamonInstance,
    val species: PastamonSpecies,
    val mealCourse: MealCourse? = null,
    val region: String = ""
)

/**
 * Use case for checking party meal combos.
 * Detects special combinations of Pastamon types and provides bonuses.
 */
class CheckMealComboUseCase @Inject constructor() {

    /**
     * Checks the party for active meal combos.
     *
     * @param party List of party members with their species data
     * @return MealComboResult with active combo and bonuses
     */
    operator fun invoke(party: List<PartyMemberData>): MealComboResult {
        if (party.isEmpty()) {
            return MealComboResult(
                activeCombo = null,
                bonus = MealComboBonus(),
                comboProgress = emptyMap(),
                message = null
            )
        }

        // Check for all possible combos and find the best one
        val activeCombo = findBestCombo(party)
        val bonus = activeCombo?.let { getComboBonus(it) } ?: MealComboBonus()
        val progress = calculateProgress(party)

        val message = activeCombo?.let {
            "${it.displayName} combo active! ${it.description}"
        }

        return MealComboResult(
            activeCombo = activeCombo,
            bonus = bonus,
            comboProgress = progress,
            message = message
        )
    }

    /**
     * Finds the best (highest value) combo active in the party.
     */
    private fun findBestCombo(party: List<PartyMemberData>): MealComboType? {
        val activeCombos = mutableListOf<MealComboType>()

        if (checkCompleteDinner(party)) activeCombos.add(MealComboType.COMPLETE_DINNER)
        if (checkPastaTrio(party)) activeCombos.add(MealComboType.PASTA_TRIO)
        if (checkSauceQuartet(party)) activeCombos.add(MealComboType.SAUCE_QUARTET)
        if (checkRegionalPlate(party)) activeCombos.add(MealComboType.REGIONAL_PLATE)
        if (checkBreakfastSpecial(party)) activeCombos.add(MealComboType.BREAKFAST_SPECIAL)
        if (checkCheeseBoard(party)) activeCombos.add(MealComboType.CHEESE_BOARD)
        if (checkVegetarianFeast(party)) activeCombos.add(MealComboType.VEGETARIAN_FEAST)
        if (checkSurfAndTurf(party)) activeCombos.add(MealComboType.SURF_AND_TURF)
        if (checkFireAndIce(party)) activeCombos.add(MealComboType.FIRE_AND_ICE)
        if (checkRainbowPlate(party)) activeCombos.add(MealComboType.RAINBOW_PLATE)

        // Return the combo with the best bonus (Complete Dinner is best)
        return activeCombos.maxByOrNull { getComboPriority(it) }
    }

    /**
     * Gets the priority/value of a combo for sorting.
     */
    private fun getComboPriority(combo: MealComboType): Int {
        return when (combo) {
            MealComboType.COMPLETE_DINNER -> 100
            MealComboType.RAINBOW_PLATE -> 90
            MealComboType.REGIONAL_PLATE -> 85
            MealComboType.SAUCE_QUARTET -> 80
            MealComboType.VEGETARIAN_FEAST -> 75
            MealComboType.CHEESE_BOARD -> 70
            MealComboType.PASTA_TRIO -> 60
            MealComboType.BREAKFAST_SPECIAL -> 50
            MealComboType.FIRE_AND_ICE -> 40
            MealComboType.SURF_AND_TURF -> 30
        }
    }

    /**
     * Gets the bonus for a specific combo.
     */
    private fun getComboBonus(combo: MealComboType): MealComboBonus {
        return when (combo) {
            MealComboType.COMPLETE_DINNER -> MealComboBonus(
                attackBonus = 0.15f,
                defenseBonus = 0.15f,
                speedBonus = 0.10f,
                expBonus = 0.25f,
                freshnessDecayReduction = 0.20f,
                specialEffect = "Party fully heals status conditions after each battle"
            )
            MealComboType.PASTA_TRIO -> MealComboBonus(
                attackBonus = 0.10f,
                expBonus = 0.15f,
                specialEffect = "Wheat-type moves gain +20% power"
            )
            MealComboType.SAUCE_QUARTET -> MealComboBonus(
                defenseBonus = 0.10f,
                freshnessDecayReduction = 0.15f,
                specialEffect = "Sauce coatings last 2 extra turns"
            )
            MealComboType.REGIONAL_PLATE -> MealComboBonus(
                attackBonus = 0.10f,
                defenseBonus = 0.10f,
                speedBonus = 0.10f,
                specialEffect = "Increased chance of finding regional items"
            )
            MealComboType.BREAKFAST_SPECIAL -> MealComboBonus(
                expBonus = 0.20f,
                specialEffect = "Double experience during morning hours"
            )
            MealComboType.CHEESE_BOARD -> MealComboBonus(
                defenseBonus = 0.20f,
                specialEffect = "Cheese-type moves have +10% accuracy"
            )
            MealComboType.VEGETARIAN_FEAST -> MealComboBonus(
                speedBonus = 0.15f,
                freshnessDecayReduction = 0.25f,
                specialEffect = "Herb-type moves restore 5% HP"
            )
            MealComboType.SURF_AND_TURF -> MealComboBonus(
                attackBonus = 0.15f,
                specialEffect = "Water and Meat type moves deal +10% damage"
            )
            MealComboType.FIRE_AND_ICE -> MealComboBonus(
                attackBonus = 0.10f,
                specialEffect = "Temperature-affecting moves are 50% more effective"
            )
            MealComboType.RAINBOW_PLATE -> MealComboBonus(
                catchRateBonus = 0.20f,
                expBonus = 0.10f,
                specialEffect = "Wild encounters have higher variety"
            )
        }
    }

    /**
     * Checks for Complete Dinner combo.
     * Requires one each of Antipasto, Primo, Secondo, Contorno, and Dolce.
     */
    private fun checkCompleteDinner(party: List<PartyMemberData>): Boolean {
        val courses = party.mapNotNull { it.mealCourse }.toSet()
        return courses.containsAll(MealCourse.entries)
    }

    /**
     * Checks for Pasta Trio combo.
     * Requires 3 different Wheat-type primary Pastamon.
     */
    private fun checkPastaTrio(party: List<PartyMemberData>): Boolean {
        val wheatTypes = party.filter { it.species.primaryType == PastamonType.WHEAT }
        val uniqueSpecies = wheatTypes.map { it.species.id }.toSet()
        return uniqueSpecies.size >= 3
    }

    /**
     * Checks for Sauce Quartet combo.
     * This would check for Sauce-type moves or abilities - simplified here.
     */
    private fun checkSauceQuartet(party: List<PartyMemberData>): Boolean {
        // In full implementation, would check for sauce-related moves/abilities
        // For now, check for 4 Pastamon with Tomato or Cream types (sauce bases)
        val sauceTypes = party.filter {
            it.species.types.contains(PastamonType.TOMATO) ||
                    it.species.types.contains(PastamonType.CREAM)
        }
        return sauceTypes.size >= 4
    }

    /**
     * Checks for Regional Plate combo.
     * All party members must be from the same region.
     */
    private fun checkRegionalPlate(party: List<PartyMemberData>): Boolean {
        if (party.size < 3) return false
        val regions = party.map { it.region }.filter { it.isNotEmpty() }
        return regions.isNotEmpty() && regions.all { it == regions.first() }
    }

    /**
     * Checks for Breakfast Special combo.
     * Requires 3 Egg-type Pastamon.
     */
    private fun checkBreakfastSpecial(party: List<PartyMemberData>): Boolean {
        val eggTypes = party.filter { it.species.types.contains(PastamonType.EGG) }
        return eggTypes.size >= 3
    }

    /**
     * Checks for Cheese Board combo.
     * Requires 4 Cheese-type Pastamon.
     */
    private fun checkCheeseBoard(party: List<PartyMemberData>): Boolean {
        val cheeseTypes = party.filter { it.species.types.contains(PastamonType.CHEESE) }
        return cheeseTypes.size >= 4
    }

    /**
     * Checks for Vegetarian Feast combo.
     * Full party of Vegetable, Herb, or Wheat types with no Meat.
     */
    private fun checkVegetarianFeast(party: List<PartyMemberData>): Boolean {
        if (party.isEmpty()) return false

        val vegetarianTypes = setOf(PastamonType.VEGETABLE, PastamonType.HERB, PastamonType.WHEAT)

        return party.all { member ->
            val hasVegetarianType = member.species.types.any { it in vegetarianTypes }
            val hasMeatType = member.species.types.contains(PastamonType.MEAT)
            hasVegetarianType && !hasMeatType
        }
    }

    /**
     * Checks for Surf & Turf combo.
     * At least one Meat-type and one Water-type.
     */
    private fun checkSurfAndTurf(party: List<PartyMemberData>): Boolean {
        val hasMeat = party.any { it.species.types.contains(PastamonType.MEAT) }
        val hasWater = party.any { it.species.types.contains(PastamonType.WATER) }
        return hasMeat && hasWater
    }

    /**
     * Checks for Fire & Ice combo.
     * Both Fire-type and Ice-type in party.
     */
    private fun checkFireAndIce(party: List<PartyMemberData>): Boolean {
        val hasFire = party.any { it.species.types.contains(PastamonType.FIRE) }
        val hasIce = party.any { it.species.types.contains(PastamonType.ICE) }
        return hasFire && hasIce
    }

    /**
     * Checks for Rainbow Plate combo.
     * Six different primary types in party.
     */
    private fun checkRainbowPlate(party: List<PartyMemberData>): Boolean {
        val primaryTypes = party.map { it.species.primaryType }.toSet()
        return primaryTypes.size >= 6
    }

    /**
     * Calculates progress toward each combo.
     */
    private fun calculateProgress(party: List<PartyMemberData>): Map<MealComboType, ComboProgress> {
        return mapOf(
            MealComboType.COMPLETE_DINNER to calculateCompleteDinnerProgress(party),
            MealComboType.PASTA_TRIO to calculatePastaTrioProgress(party),
            MealComboType.CHEESE_BOARD to calculateCheeseBoardProgress(party),
            MealComboType.RAINBOW_PLATE to calculateRainbowPlateProgress(party)
        )
    }

    private fun calculateCompleteDinnerProgress(party: List<PartyMemberData>): ComboProgress {
        val courses = party.mapNotNull { it.mealCourse }.toSet()
        val missing = MealCourse.entries.filter { it !in courses }.map { it.name }
        return ComboProgress(
            comboType = MealComboType.COMPLETE_DINNER,
            currentCount = courses.size,
            requiredCount = MealCourse.entries.size,
            missingElements = missing
        )
    }

    private fun calculatePastaTrioProgress(party: List<PartyMemberData>): ComboProgress {
        val wheatTypes = party.filter { it.species.primaryType == PastamonType.WHEAT }
        val count = wheatTypes.map { it.species.id }.toSet().size
        return ComboProgress(
            comboType = MealComboType.PASTA_TRIO,
            currentCount = count,
            requiredCount = 3,
            missingElements = if (count < 3) listOf("${3 - count} more Wheat-type Pastamon") else emptyList()
        )
    }

    private fun calculateCheeseBoardProgress(party: List<PartyMemberData>): ComboProgress {
        val cheeseTypes = party.filter { it.species.types.contains(PastamonType.CHEESE) }
        return ComboProgress(
            comboType = MealComboType.CHEESE_BOARD,
            currentCount = cheeseTypes.size,
            requiredCount = 4,
            missingElements = if (cheeseTypes.size < 4) {
                listOf("${4 - cheeseTypes.size} more Cheese-type Pastamon")
            } else emptyList()
        )
    }

    private fun calculateRainbowPlateProgress(party: List<PartyMemberData>): ComboProgress {
        val primaryTypes = party.map { it.species.primaryType }.toSet()
        return ComboProgress(
            comboType = MealComboType.RAINBOW_PLATE,
            currentCount = primaryTypes.size,
            requiredCount = 6,
            missingElements = if (primaryTypes.size < 6) {
                listOf("${6 - primaryTypes.size} more unique primary types")
            } else emptyList()
        )
    }
}
