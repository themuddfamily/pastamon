package com.pastamon.core.util

import java.util.Calendar

enum class MealPeriod(val displayName: String) {
    BREAKFAST("Breakfast"),      // 6:00 up to 10:00
    BRUNCH("Brunch"),            // 10:00 up to 12:00
    LUNCH("Lunch"),              // 12:00 up to 14:00
    SIESTA("Siesta"),            // 14:00 up to 16:00
    APERITIVO("Aperitivo"),      // 16:00 up to 19:00
    DINNER("Dinner"),            // 19:00 up to 22:00
    LATE_NIGHT("Late Night"),    // 22:00 up to 00:00
    MIDNIGHT("Midnight")         // 00:00 up to 06:00
}

object TimeUtils {
    fun getCurrentMealPeriod(): MealPeriod {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 6..9 -> MealPeriod.BREAKFAST
            in 10..11 -> MealPeriod.BRUNCH
            in 12..13 -> MealPeriod.LUNCH
            in 14..15 -> MealPeriod.SIESTA
            in 16..18 -> MealPeriod.APERITIVO
            in 19..21 -> MealPeriod.DINNER
            in 22..23 -> MealPeriod.LATE_NIGHT
            else -> MealPeriod.MIDNIGHT
        }
    }

    fun getExpMultiplier(period: MealPeriod): Float = when (period) {
        MealPeriod.BREAKFAST -> 1.1f
        else -> 1.0f
    }

    fun getCatchRateMultiplier(period: MealPeriod): Float = when (period) {
        MealPeriod.DINNER -> 1.2f
        else -> 1.0f
    }

    fun getRareEncounterMultiplier(period: MealPeriod): Float = when (period) {
        MealPeriod.BRUNCH -> 1.15f
        MealPeriod.MIDNIGHT -> 1.25f
        else -> 1.0f
    }
}
