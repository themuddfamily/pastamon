package com.pastamon.domain.usecase.time

import java.util.Calendar
import javax.inject.Inject

/**
 * Represents different meal periods throughout the day.
 * Based on Italian dining traditions with some additions.
 */
enum class MealPeriod(
    val displayName: String,
    val description: String,
    val startHour: Int,
    val endHour: Int
) {
    /** Early morning (5:00 - 8:59) */
    BREAKFAST(
        "Breakfast",
        "The most important meal of the day. Egg-type Pastamon are more active.",
        5, 8
    ),

    /** Late morning (9:00 - 10:59) */
    BRUNCH(
        "Brunch",
        "A relaxed time between meals. Great for training.",
        9, 10
    ),

    /** Midday (11:00 - 13:59) */
    LUNCH(
        "Lunch",
        "Pranzo! The main meal in Italian tradition. Dish buffs last longer.",
        11, 13
    ),

    /** Early afternoon (14:00 - 16:59) */
    SIESTA(
        "Siesta",
        "A time for rest. Wild Pastamon are less aggressive.",
        14, 16
    ),

    /** Late afternoon (17:00 - 18:59) */
    APERITIVO(
        "Aperitivo",
        "Time for appetizers! Cheese and Herb types are more common.",
        17, 18
    ),

    /** Evening (19:00 - 21:59) */
    DINNER(
        "Dinner",
        "Cena! Prime time for catching. +20% catch rate.",
        19, 21
    ),

    /** Night (22:00 - 23:59) */
    LATE_NIGHT(
        "Late Night",
        "The kitchen is cooling down. Dark-type Pastamon emerge.",
        22, 23
    ),

    /** Midnight (0:00 - 4:59) */
    MIDNIGHT(
        "Midnight",
        "The witching hours. Rare Pastamon may appear.",
        0, 4
    );

    companion object {
        /**
         * Gets the meal period for a given hour (0-23).
         */
        fun fromHour(hour: Int): MealPeriod {
            val normalizedHour = hour.mod(24)
            return entries.find { period ->
                if (period.startHour <= period.endHour) {
                    normalizedHour in period.startHour..period.endHour
                } else {
                    // Handle wrap-around (e.g., 22-4)
                    normalizedHour >= period.startHour || normalizedHour <= period.endHour
                }
            } ?: MIDNIGHT
        }
    }
}

/**
 * Result of getting the current meal period.
 *
 * @property mealPeriod The current meal period
 * @property hour The current hour (0-23)
 * @property minute The current minute (0-59)
 * @property timeUntilNextPeriod Minutes until the next meal period begins
 * @property nextPeriod The next meal period
 */
data class MealPeriodResult(
    val mealPeriod: MealPeriod,
    val hour: Int,
    val minute: Int,
    val timeUntilNextPeriod: Int,
    val nextPeriod: MealPeriod
)

/**
 * Use case for getting the current meal period based on real-world time.
 */
class GetCurrentMealPeriodUseCase @Inject constructor() {

    /**
     * Gets the current meal period.
     *
     * @return MealPeriodResult with current period and time info
     */
    operator fun invoke(): MealPeriodResult {
        val calendar = Calendar.getInstance()
        return fromCalendar(calendar)
    }

    /**
     * Gets the meal period from a specific Calendar instance.
     * Useful for testing or checking specific times.
     */
    fun fromCalendar(calendar: Calendar): MealPeriodResult {
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        val minute = calendar.get(Calendar.MINUTE)

        val currentPeriod = MealPeriod.fromHour(hour)
        val nextPeriod = getNextPeriod(currentPeriod)
        val timeUntilNext = calculateTimeUntilNextPeriod(hour, minute, currentPeriod)

        return MealPeriodResult(
            mealPeriod = currentPeriod,
            hour = hour,
            minute = minute,
            timeUntilNextPeriod = timeUntilNext,
            nextPeriod = nextPeriod
        )
    }

    /**
     * Gets the meal period from a specific hour and minute.
     */
    fun fromTime(hour: Int, minute: Int = 0): MealPeriodResult {
        val currentPeriod = MealPeriod.fromHour(hour)
        val nextPeriod = getNextPeriod(currentPeriod)
        val timeUntilNext = calculateTimeUntilNextPeriod(hour, minute, currentPeriod)

        return MealPeriodResult(
            mealPeriod = currentPeriod,
            hour = hour,
            minute = minute,
            timeUntilNextPeriod = timeUntilNext,
            nextPeriod = nextPeriod
        )
    }

    /**
     * Gets the next meal period after the current one.
     */
    private fun getNextPeriod(current: MealPeriod): MealPeriod {
        val periods = MealPeriod.entries
        val currentIndex = periods.indexOf(current)
        val nextIndex = (currentIndex + 1) % periods.size
        return periods[nextIndex]
    }

    /**
     * Calculates minutes until the next meal period begins.
     */
    private fun calculateTimeUntilNextPeriod(
        currentHour: Int,
        currentMinute: Int,
        currentPeriod: MealPeriod
    ): Int {
        val nextPeriod = getNextPeriod(currentPeriod)
        var nextStartHour = nextPeriod.startHour

        // Handle day wrap-around
        if (nextStartHour <= currentHour && currentPeriod != MealPeriod.MIDNIGHT) {
            nextStartHour += 24
        }

        val hoursRemaining = nextStartHour - currentHour
        val minutesRemaining = 60 - currentMinute

        return if (currentMinute == 0) {
            hoursRemaining * 60
        } else {
            (hoursRemaining - 1) * 60 + minutesRemaining
        }
    }

    /**
     * Checks if it's currently a "golden hour" for catching (Dinner time).
     */
    fun isGoldenHour(): Boolean {
        val result = invoke()
        return result.mealPeriod == MealPeriod.DINNER
    }

    /**
     * Checks if it's currently night time (Late Night or Midnight).
     */
    fun isNightTime(): Boolean {
        val result = invoke()
        return result.mealPeriod in listOf(MealPeriod.LATE_NIGHT, MealPeriod.MIDNIGHT)
    }

    /**
     * Gets all meal periods in order of their start time.
     */
    fun getAllPeriods(): List<MealPeriod> {
        return listOf(
            MealPeriod.MIDNIGHT,
            MealPeriod.BREAKFAST,
            MealPeriod.BRUNCH,
            MealPeriod.LUNCH,
            MealPeriod.SIESTA,
            MealPeriod.APERITIVO,
            MealPeriod.DINNER,
            MealPeriod.LATE_NIGHT
        )
    }
}
