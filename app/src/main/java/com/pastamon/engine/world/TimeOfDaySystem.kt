package com.pastamon.engine.world

import com.pastamon.domain.model.world.MealPeriod
import com.pastamon.domain.model.pastamon.PastamonType
import java.time.LocalTime
import java.time.ZoneId
import java.util.Calendar
import java.util.Locale

/**
 * Tracks real-world time to determine meal periods and their effects.
 * Each meal period provides unique gameplay modifiers.
 */
class TimeOfDaySystem {

    /**
     * Get the current meal period based on real-world time
     */
    fun getCurrentMealPeriod(): MealPeriod {
        val hour = getCurrentHour()
        return getMealPeriodForHour(hour)
    }

    /**
     * Get meal period for a specific hour (0-23)
     */
    fun getMealPeriodForHour(hour: Int): MealPeriod {
        return when (hour) {
            in 6..9 -> MealPeriod.BREAKFAST       // 6:00 - 10:00
            in 10..11 -> MealPeriod.BRUNCH        // 10:00 - 12:00
            in 12..13 -> MealPeriod.LUNCH         // 12:00 - 14:00
            in 14..15 -> MealPeriod.SIESTA        // 14:00 - 16:00
            in 16..18 -> MealPeriod.APERITIVO     // 16:00 - 19:00
            in 19..21 -> MealPeriod.DINNER        // 19:00 - 22:00
            in 22..23 -> MealPeriod.LATE_NIGHT    // 22:00 - 00:00
            else -> MealPeriod.MIDNIGHT           // 00:00 - 06:00
        }
    }

    /**
     * Get the current hour (0-23)
     */
    private fun getCurrentHour(): Int {
        return Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    }

    /**
     * Get modifiers for the current meal period
     */
    fun getCurrentModifiers(): MealPeriodModifiers {
        return getModifiersForPeriod(getCurrentMealPeriod())
    }

    /**
     * Get modifiers for a specific meal period
     */
    fun getModifiersForPeriod(period: MealPeriod): MealPeriodModifiers {
        return when (period) {
            MealPeriod.BREAKFAST -> MealPeriodModifiers(
                expMultiplier = 1.1f,           // +10% EXP
                encounterRateMultiplier = 1.0f,
                rareEncounterMultiplier = 1.0f,
                shopPriceMultiplier = 1.0f,
                catchRateMultiplier = 1.0f,
                dishBuffDurationMultiplier = 1.0f,
                wildFreshnessModifier = 0,
                boostedTypes = listOf(PastamonType.EGG),
                description = "Rise and shine! Egg-type Pastamon are common, and battles grant +10% EXP."
            )

            MealPeriod.BRUNCH -> MealPeriodModifiers(
                expMultiplier = 1.0f,
                encounterRateMultiplier = 1.0f,
                rareEncounterMultiplier = 1.15f, // +15% rare encounters
                shopPriceMultiplier = 1.0f,
                catchRateMultiplier = 1.0f,
                dishBuffDurationMultiplier = 1.0f,
                wildFreshnessModifier = 0,
                boostedTypes = emptyList(),
                description = "Brunch time! Rare Pastamon are 15% more likely to appear."
            )

            MealPeriod.LUNCH -> MealPeriodModifiers(
                expMultiplier = 1.0f,
                encounterRateMultiplier = 1.0f,
                rareEncounterMultiplier = 1.0f,
                shopPriceMultiplier = 1.0f,
                catchRateMultiplier = 1.0f,
                dishBuffDurationMultiplier = 1.5f, // +50% buff duration
                wildFreshnessModifier = 0,
                boostedTypes = listOf(PastamonType.WHEAT),
                description = "Pranzo! Dish buffs last 50% longer. Wheat-types are energized!"
            )

            MealPeriod.SIESTA -> MealPeriodModifiers(
                expMultiplier = 1.0f,
                encounterRateMultiplier = 0.8f,  // Fewer encounters
                rareEncounterMultiplier = 1.0f,
                shopPriceMultiplier = 1.0f,
                catchRateMultiplier = 1.1f,      // Easier to catch sleepy Pastamon
                dishBuffDurationMultiplier = 1.0f,
                wildFreshnessModifier = -10,     // Wild have lower freshness
                boostedTypes = emptyList(),
                description = "Siesta time. Wild Pastamon are drowsy with lower freshness."
            )

            MealPeriod.APERITIVO -> MealPeriodModifiers(
                expMultiplier = 1.0f,
                encounterRateMultiplier = 1.0f,
                rareEncounterMultiplier = 1.0f,
                shopPriceMultiplier = 0.8f,      // -20% shop prices
                catchRateMultiplier = 1.0f,
                dishBuffDurationMultiplier = 1.0f,
                wildFreshnessModifier = 0,
                boostedTypes = emptyList(),
                description = "Aperitivo hour! Shop prices are 20% off. Time for a snack!"
            )

            MealPeriod.DINNER -> MealPeriodModifiers(
                expMultiplier = 1.0f,
                encounterRateMultiplier = 1.1f,  // More encounters
                rareEncounterMultiplier = 1.0f,
                shopPriceMultiplier = 1.0f,
                catchRateMultiplier = 1.2f,      // +20% catch rate
                dishBuffDurationMultiplier = 1.0f,
                wildFreshnessModifier = 5,       // Strongest wild Pastamon
                boostedTypes = listOf(PastamonType.MEAT, PastamonType.WATER),
                description = "Cena! Wild Pastamon are at their peak. +20% catch rate!"
            )

            MealPeriod.LATE_NIGHT -> MealPeriodModifiers(
                expMultiplier = 1.0f,
                encounterRateMultiplier = 1.0f,
                rareEncounterMultiplier = 1.0f,
                shopPriceMultiplier = 1.0f,
                catchRateMultiplier = 1.0f,
                dishBuffDurationMultiplier = 1.0f,
                wildFreshnessModifier = 0,
                boostedTypes = listOf(PastamonType.DARK),
                description = "Late night snacking! Dark-type Pastamon emerge from the shadows."
            )

            MealPeriod.MIDNIGHT -> MealPeriodModifiers(
                expMultiplier = 0.9f,            // Player is tired
                encounterRateMultiplier = 0.7f,  // Fewer encounters
                rareEncounterMultiplier = 1.5f,  // But rare spawns are more common!
                shopPriceMultiplier = 1.0f,
                catchRateMultiplier = 0.9f,      // Harder to catch when tired
                dishBuffDurationMultiplier = 0.8f,
                wildFreshnessModifier = -5,
                boostedTypes = listOf(PastamonType.DARK),
                playerTired = true,
                description = "You're getting tired... But rare Pastamon appear in the dark!"
            )
        }
    }

    /**
     * Get display text for current time of day
     */
    fun getTimeOfDayText(): String {
        val hour = getCurrentHour()
        val minute = Calendar.getInstance().get(Calendar.MINUTE)
        val period = getCurrentMealPeriod()
        return String.format(Locale.US, "%02d:%02d - %s", hour, minute, period.displayName())
    }

    /**
     * Check if it's currently a specific meal period
     */
    fun isMealPeriod(period: MealPeriod): Boolean {
        return getCurrentMealPeriod() == period
    }

    /**
     * Get time until next meal period
     */
    fun getTimeUntilNextPeriod(): Pair<MealPeriod, Int> {
        val currentHour = getCurrentHour()
        val currentMinute = Calendar.getInstance().get(Calendar.MINUTE)

        val nextPeriodHour = when (currentHour) {
            in 0..5 -> 6        // Next: Breakfast at 6
            in 6..9 -> 10       // Next: Brunch at 10
            in 10..11 -> 12     // Next: Lunch at 12
            in 12..13 -> 14     // Next: Siesta at 14
            in 14..15 -> 16     // Next: Aperitivo at 16
            in 16..18 -> 19     // Next: Dinner at 19
            in 19..21 -> 22     // Next: Late Night at 22
            in 22..23 -> 24     // Next: Midnight at 24 (0)
            else -> 6           // Fallback
        }

        val minutesUntil = if (nextPeriodHour == 24) {
            (24 - currentHour) * 60 - currentMinute
        } else {
            (nextPeriodHour - currentHour) * 60 - currentMinute
        }

        val nextPeriod = getMealPeriodForHour(nextPeriodHour % 24)
        return Pair(nextPeriod, minutesUntil)
    }

    /**
     * Get ambient light level (0.0 - 1.0) based on time
     */
    fun getAmbientLightLevel(): Float {
        val hour = getCurrentHour()
        return when (hour) {
            in 6..7 -> 0.6f     // Dawn
            in 8..17 -> 1.0f    // Day
            in 18..19 -> 0.8f   // Dusk
            in 20..21 -> 0.5f   // Evening
            in 22..23 -> 0.3f   // Night
            else -> 0.2f        // Deep night
        }
    }

    /**
     * Get sky color tint based on time of day
     */
    fun getSkyTint(): SkyTint {
        val hour = getCurrentHour()
        return when (hour) {
            in 5..6 -> SkyTint.DAWN
            in 7..16 -> SkyTint.DAY
            in 17..18 -> SkyTint.SUNSET
            in 19..20 -> SkyTint.DUSK
            else -> SkyTint.NIGHT
        }
    }
}

/**
 * Modifiers applied during a meal period
 */
data class MealPeriodModifiers(
    val expMultiplier: Float,
    val encounterRateMultiplier: Float,
    val rareEncounterMultiplier: Float,
    val shopPriceMultiplier: Float,
    val catchRateMultiplier: Float,
    val dishBuffDurationMultiplier: Float,
    val wildFreshnessModifier: Int,
    val boostedTypes: List<PastamonType>,
    val description: String,
    val playerTired: Boolean = false
)

/**
 * Sky tint for visual effects
 */
enum class SkyTint(val red: Float, val green: Float, val blue: Float, val alpha: Float) {
    DAWN(1.0f, 0.8f, 0.6f, 0.3f),
    DAY(1.0f, 1.0f, 1.0f, 0.0f),
    SUNSET(1.0f, 0.6f, 0.4f, 0.4f),
    DUSK(0.7f, 0.5f, 0.8f, 0.3f),
    NIGHT(0.3f, 0.3f, 0.5f, 0.5f)
}

/**
 * Extension function to get display name for meal periods
 */
fun MealPeriod.displayName(): String = when (this) {
    MealPeriod.BREAKFAST -> "Colazione"
    MealPeriod.BRUNCH -> "Brunch"
    MealPeriod.LUNCH -> "Pranzo"
    MealPeriod.SIESTA -> "Siesta"
    MealPeriod.APERITIVO -> "Aperitivo"
    MealPeriod.DINNER -> "Cena"
    MealPeriod.LATE_NIGHT -> "Dopocena"
    MealPeriod.MIDNIGHT -> "Mezzanotte"
}
