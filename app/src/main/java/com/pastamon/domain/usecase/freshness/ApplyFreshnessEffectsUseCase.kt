package com.pastamon.domain.usecase.freshness

import com.pastamon.domain.model.pastamon.FreshnessLevel
import com.pastamon.domain.model.pastamon.FreshnessStatModifiers
import com.pastamon.domain.model.pastamon.PastamonStats
import com.pastamon.domain.model.pastamon.StatType
import kotlin.math.roundToInt

/**
 * Input data for applying freshness effects.
 *
 * @property freshness The current freshness percentage (0-100)
 * @property baseStats The base stats before freshness modification
 */
data class FreshnessEffectsInput(
    val freshness: Float,
    val baseStats: PastamonStats
)

/**
 * Output data from freshness effects application.
 *
 * @property freshnessLevel The determined FreshnessLevel
 * @property modifiers The stat modifiers for this freshness level
 * @property modifiedStats The stats after applying freshness modifiers
 * @property canEvolve Whether the Pastamon can evolve at this freshness
 */
data class FreshnessEffectsOutput(
    val freshnessLevel: FreshnessLevel,
    val modifiers: FreshnessStatModifiers,
    val modifiedStats: PastamonStats,
    val canEvolve: Boolean
)

/**
 * Use case for applying freshness effects to Pastamon stats.
 *
 * Freshness affects stats and abilities based on the FreshnessLevel:
 * - AL_DENTE (90-100%): +15% all stats, abilities at full power
 * - FRESH (70-89%): Normal stats, abilities normal
 * - SLIGHTLY_STALE (50-69%): -10% ATK/SPEC, abilities at 75% effectiveness
 * - STALE (25-49%): -25% all stats, abilities at 50% effectiveness
 * - EXPIRED (0-24%): -50% all stats, abilities disabled, can't evolve
 */
class ApplyFreshnessEffectsUseCase {

    /**
     * Applies freshness effects and returns modified stats.
     *
     * @param input The input containing freshness percentage and base stats
     * @return The output containing modified stats and freshness information
     */
    operator fun invoke(input: FreshnessEffectsInput): FreshnessEffectsOutput {
        val freshnessLevel = FreshnessLevel.fromPercentage(input.freshness)
        val modifiers = FreshnessStatModifiers.fromLevel(freshnessLevel)
        val modifiedStats = applyModifiersToStats(input.baseStats, modifiers)

        return FreshnessEffectsOutput(
            freshnessLevel = freshnessLevel,
            modifiers = modifiers,
            modifiedStats = modifiedStats,
            canEvolve = freshnessLevel.canEvolve
        )
    }

    /**
     * Gets the freshness level for a given percentage.
     *
     * @param freshness The freshness percentage (0-100)
     * @return The corresponding FreshnessLevel
     */
    fun getFreshnessLevel(freshness: Float): FreshnessLevel {
        return FreshnessLevel.fromPercentage(freshness)
    }

    /**
     * Gets stat modifiers for a given freshness percentage.
     *
     * @param freshness The freshness percentage (0-100)
     * @return The FreshnessStatModifiers for this level
     */
    fun getStatModifiers(freshness: Float): FreshnessStatModifiers {
        return FreshnessStatModifiers.fromPercentage(freshness)
    }

    /**
     * Gets the ability effectiveness multiplier for a given freshness.
     *
     * @param freshness The freshness percentage (0-100)
     * @return The ability effectiveness multiplier (0.0 to 1.0)
     */
    fun getAbilityEffectiveness(freshness: Float): Float {
        return FreshnessLevel.fromPercentage(freshness).abilityEffectiveness
    }

    /**
     * Checks if abilities are disabled at the given freshness level.
     *
     * @param freshness The freshness percentage (0-100)
     * @return True if abilities are disabled (EXPIRED level)
     */
    fun areAbilitiesDisabled(freshness: Float): Boolean {
        return getAbilityEffectiveness(freshness) <= 0f
    }

    /**
     * Gets the multiplier for a specific stat at a given freshness level.
     *
     * @param freshness The freshness percentage (0-100)
     * @param statType The stat type to get the multiplier for
     * @return The multiplier for the specified stat
     */
    fun getStatMultiplier(freshness: Float, statType: StatType): Float {
        return FreshnessLevel.fromPercentage(freshness).getMultiplierForStat(statType)
    }

    /**
     * Gets the HP multiplier for a given freshness level.
     * HP is affected by general stat multiplier but not attack-specific penalties.
     *
     * @param freshness The freshness percentage (0-100)
     * @return The HP multiplier
     */
    fun getHpMultiplier(freshness: Float): Float {
        return FreshnessLevel.fromPercentage(freshness).getHpMultiplier()
    }

    /**
     * Checks if a Pastamon can evolve at the given freshness level.
     *
     * @param freshness The freshness percentage (0-100)
     * @return True if evolution is allowed at this freshness level
     */
    fun canEvolve(freshness: Float): Boolean {
        return FreshnessLevel.canEvolveAt(freshness)
    }

    /**
     * Applies stat modifiers to base stats.
     */
    private fun applyModifiersToStats(
        baseStats: PastamonStats,
        modifiers: FreshnessStatModifiers
    ): PastamonStats {
        return PastamonStats(
            hp = (baseStats.hp * modifiers.hp).roundToInt(),
            attack = (baseStats.attack * modifiers.attack).roundToInt(),
            defense = (baseStats.defense * modifiers.defense).roundToInt(),
            speed = (baseStats.speed * modifiers.speed).roundToInt(),
            specialAttack = (baseStats.specialAttack * modifiers.specialAttack).roundToInt(),
            specialDefense = (baseStats.specialDefense * modifiers.specialDefense).roundToInt()
        )
    }

    /**
     * Applies freshness modifiers directly to stats without creating full output object.
     * Useful for quick stat calculations in battle.
     *
     * @param baseStats The base stats to modify
     * @param freshness The freshness percentage (0-100)
     * @return The modified stats
     */
    fun applyToStats(baseStats: PastamonStats, freshness: Float): PastamonStats {
        val modifiers = getStatModifiers(freshness)
        return applyModifiersToStats(baseStats, modifiers)
    }

    /**
     * Calculates modified value for a single stat.
     *
     * @param baseStat The base stat value
     * @param freshness The freshness percentage (0-100)
     * @param statType The type of stat being modified
     * @return The modified stat value
     */
    fun applyToStat(baseStat: Int, freshness: Float, statType: StatType): Int {
        val multiplier = getStatMultiplier(freshness, statType)
        return (baseStat * multiplier).roundToInt()
    }

    /**
     * Calculates modified HP value.
     *
     * @param baseHp The base HP value
     * @param freshness The freshness percentage (0-100)
     * @return The modified HP value
     */
    fun applyToHp(baseHp: Int, freshness: Float): Int {
        val multiplier = getHpMultiplier(freshness)
        return (baseHp * multiplier).roundToInt()
    }
}
