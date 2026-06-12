package com.pastamon.core.util

/**
 * Game constants for Pastamon.
 * Central location for all magic numbers and configuration values.
 */
object Constants {

    // ========== Party & Team ==========
    /** Maximum number of Pastamon in a party */
    const val MAX_PARTY_SIZE = 6

    /** Maximum number of Pastamon in PC storage box */
    const val MAX_BOX_SIZE = 30

    /** Total number of PC storage boxes */
    const val TOTAL_BOXES = 32

    // ========== Moves & Battle ==========
    /** Maximum number of moves a Pastamon can know */
    const val MAX_MOVES = 4

    /** Maximum level a Pastamon can reach */
    const val MAX_LEVEL = 100

    /** Minimum level for a Pastamon */
    const val MIN_LEVEL = 1

    /** Maximum PP for any single move */
    const val MAX_PP = 40

    /** Maximum stat value */
    const val MAX_STAT = 999

    /** Maximum EV per stat */
    const val MAX_EV_PER_STAT = 252

    /** Maximum total EVs */
    const val MAX_TOTAL_EVS = 510

    /** Maximum IV value */
    const val MAX_IV = 31

    /** Minimum IV value */
    const val MIN_IV = 0

    // ========== Freshness System ==========
    /** Maximum freshness value (100%) */
    const val MAX_FRESHNESS = 100f

    /** Minimum freshness value (0% - stale) */
    const val MIN_FRESHNESS = 0f

    /** Freshness level considered "fresh" */
    const val FRESH_THRESHOLD = 80f

    /** Freshness level considered "wilting" */
    const val WILTING_THRESHOLD = 50f

    /** Freshness level considered "stale" */
    const val STALE_THRESHOLD = 20f

    /** Freshness decay per hour of real time */
    const val FRESHNESS_DECAY_PER_HOUR = 2f

    /** Freshness restored by refrigeration per hour */
    const val FRESHNESS_RESTORE_PER_HOUR = 5f

    // ========== Shiny & Rarity ==========
    /** Base shiny encounter chance (1 in 4096) */
    const val SHINY_CHANCE = 1f / 4096f

    /** Shiny charm multiplier */
    const val SHINY_CHARM_MULTIPLIER = 3f

    /** Masuda method multiplier */
    const val MASUDA_MULTIPLIER = 6f

    // ========== Experience & Leveling ==========
    /** Experience required for level 100 (medium fast) */
    const val EXP_LEVEL_100_MEDIUM_FAST = 1_000_000

    /** Base experience gain multiplier */
    const val BASE_EXP_MULTIPLIER = 1.0f

    /** Lucky egg experience multiplier */
    const val LUCKY_EGG_MULTIPLIER = 1.5f

    /** Affection bonus experience multiplier */
    const val AFFECTION_EXP_MULTIPLIER = 1.2f

    // ========== Battle Mechanics ==========
    /** Critical hit base stage */
    const val CRIT_BASE_STAGE = 0

    /** Critical hit damage multiplier */
    const val CRIT_DAMAGE_MULTIPLIER = 1.5f

    /** STAB (Same Type Attack Bonus) multiplier */
    const val STAB_MULTIPLIER = 1.5f

    /** Super effective multiplier */
    const val SUPER_EFFECTIVE_MULTIPLIER = 2.0f

    /** Not very effective multiplier */
    const val NOT_EFFECTIVE_MULTIPLIER = 0.5f

    /** Immune multiplier */
    const val IMMUNE_MULTIPLIER = 0.0f

    /** Weather boost multiplier */
    const val WEATHER_BOOST_MULTIPLIER = 1.5f

    /** Weather nerf multiplier */
    const val WEATHER_NERF_MULTIPLIER = 0.5f

    /** Burn physical damage reduction */
    const val BURN_DAMAGE_REDUCTION = 0.5f

    /** Maximum stat stage modifier */
    const val MAX_STAT_STAGE = 6

    /** Minimum stat stage modifier */
    const val MIN_STAT_STAGE = -6

    // ========== Cooking & Recipes ==========
    /** Maximum cooking time in seconds */
    const val MAX_COOKING_TIME = 300

    /** Minimum cooking time in seconds */
    const val MIN_COOKING_TIME = 10

    /** Perfect cook bonus multiplier */
    const val PERFECT_COOK_MULTIPLIER = 1.5f

    /** Burnt food penalty multiplier */
    const val BURNT_PENALTY_MULTIPLIER = 0.25f

    /** Maximum ingredients per recipe */
    const val MAX_INGREDIENTS = 5

    /** Maximum taste value */
    const val MAX_TASTE = 100

    // ========== Restaurant System ==========
    /** Maximum customers per day */
    const val MAX_DAILY_CUSTOMERS = 50

    /** Base customer patience (seconds) */
    const val BASE_CUSTOMER_PATIENCE = 120

    /** Maximum restaurant reputation */
    const val MAX_REPUTATION = 5.0f

    /** Minimum restaurant reputation */
    const val MIN_REPUTATION = 0.0f

    /** Maximum restaurant level */
    const val MAX_RESTAURANT_LEVEL = 50

    /** Base tip percentage */
    const val BASE_TIP_PERCENTAGE = 0.15f

    // ========== Inventory ==========
    /** Maximum stack size for items */
    const val MAX_STACK_SIZE = 999

    /** Maximum items in bag */
    const val MAX_BAG_SLOTS = 100

    /** Maximum key items */
    const val MAX_KEY_ITEMS = 50

    // ========== Time & Duration ==========
    /** Milliseconds in one game hour */
    const val MILLIS_PER_GAME_HOUR = 60_000L

    /** Real seconds per game hour */
    const val SECONDS_PER_GAME_HOUR = 60

    /** Day/night cycle duration in real minutes */
    const val DAY_NIGHT_CYCLE_MINUTES = 24

    /** Auto-save interval in milliseconds */
    const val AUTO_SAVE_INTERVAL_MS = 300_000L // 5 minutes

    // ========== Animation ==========
    /** Default animation duration in milliseconds */
    const val DEFAULT_ANIMATION_DURATION = 300L

    /** Battle animation duration */
    const val BATTLE_ANIMATION_DURATION = 500L

    /** Cooking animation duration */
    const val COOKING_ANIMATION_DURATION = 1000L

    /** Text typing speed (ms per character) */
    const val TEXT_TYPING_SPEED = 30L

    // ========== Database ==========
    /** Current database version */
    const val DATABASE_VERSION = 1

    /** Database name */
    const val DATABASE_NAME = "pastamon_database"

    // ========== Network & Sync ==========
    /** Network timeout in milliseconds */
    const val NETWORK_TIMEOUT_MS = 30_000L

    /** Retry attempts for network operations */
    const val NETWORK_RETRY_ATTEMPTS = 3

    /** Sync interval in milliseconds */
    const val SYNC_INTERVAL_MS = 3_600_000L // 1 hour

    // ========== Difficulty Multipliers ==========
    object Difficulty {
        const val EASY_DAMAGE_TAKEN = 0.75f
        const val EASY_DAMAGE_DEALT = 1.25f
        const val EASY_EXP_MULTIPLIER = 1.5f

        const val NORMAL_DAMAGE_TAKEN = 1.0f
        const val NORMAL_DAMAGE_DEALT = 1.0f
        const val NORMAL_EXP_MULTIPLIER = 1.0f

        const val HARD_DAMAGE_TAKEN = 1.25f
        const val HARD_DAMAGE_DEALT = 0.9f
        const val HARD_EXP_MULTIPLIER = 0.75f

        const val EXPERT_DAMAGE_TAKEN = 1.5f
        const val EXPERT_DAMAGE_DEALT = 0.75f
        const val EXPERT_EXP_MULTIPLIER = 0.5f
    }

    // ========== Type IDs ==========
    object PastaTypes {
        const val SPAGHETTI = "spaghetti"
        const val PENNE = "penne"
        const val FUSILLI = "fusilli"
        const val RAVIOLI = "ravioli"
        const val LASAGNA = "lasagna"
        const val MACARONI = "macaroni"
        const val LINGUINE = "linguine"
        const val FETTUCCINE = "fettuccine"
        const val TORTELLINI = "tortellini"
        const val GNOCCHI = "gnocchi"
        const val ORZO = "orzo"
        const val RIGATONI = "rigatoni"
        const val FARFALLE = "farfalle"
        const val ANGEL_HAIR = "angel_hair"
        const val CARBONARA = "carbonara"
        const val ALFREDO = "alfredo"
        const val MARINARA = "marinara"
        const val BOLOGNESE = "bolognese"
    }
}
