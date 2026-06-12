package com.pastamon.data.datasource

import com.pastamon.domain.model.battle.Move
import com.pastamon.domain.model.battle.MoveCategory
import com.pastamon.domain.model.battle.MoveEffect
import com.pastamon.domain.model.battle.SauceType
import com.pastamon.domain.model.battle.Stat
import com.pastamon.domain.model.battle.StatusEffect
import com.pastamon.domain.model.battle.Target
import com.pastamon.domain.model.pastamon.PastamonType

/**
 * Data source providing all move definitions in the game.
 * Contains all Wheat, Cheese, Meat, Tomato, Cream, Herb, Fire, Ice, Electric,
 * Dark, Light, Psychic, Steel, Air, Sauce Application, and Status/Utility moves.
 */
object MoveDataSource {

    private val moves: List<Move> by lazy {
        buildList {
            addAll(wheatMoves)
            addAll(cheeseMoves)
            addAll(meatMoves)
            addAll(tomatoMoves)
            addAll(creamMoves)
            addAll(herbMoves)
            addAll(fireMoves)
            addAll(iceMoves)
            addAll(electricMoves)
            addAll(darkMoves)
            addAll(lightMoves)
            addAll(psychicMoves)
            addAll(steelMoves)
            addAll(airMoves)
            addAll(sauceApplicationMoves)
            addAll(statusUtilityMoves)
            addAll(fallbackMoves)
        }
    }

    private val movesById: Map<String, Move> by lazy {
        moves.associateBy { it.id }
    }

    /**
     * Returns all moves in the game.
     */
    fun getAllMoves(): List<Move> = moves

    /**
     * Returns a move by its unique ID, or null if not found.
     */
    fun getById(id: String): Move? = movesById[id]

    // ==================== WHEAT-TYPE MOVES ====================

    private val wheatMoves = listOf(
        Move(
            id = "flour_puff",
            name = "Flour Puff",
            type = PastamonType.WHEAT,
            category = MoveCategory.PHYSICAL,
            power = 40,
            accuracy = 100,
            pp = 35,
            description = "Releases a puff of flour at the target.",
            makesContact = true
        ),
        Move(
            id = "dough_punch",
            name = "Dough Punch",
            type = PastamonType.WHEAT,
            category = MoveCategory.PHYSICAL,
            power = 60,
            accuracy = 100,
            pp = 25,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPEED,
                    stages = -1,
                    target = Target.OPPONENT
                )
            ),
            description = "Punches the target with sticky dough. May lower the target's Speed.",
            makesContact = true
        ),
        Move(
            id = "wheat_whip",
            name = "Wheat Whip",
            type = PastamonType.WHEAT,
            category = MoveCategory.PHYSICAL,
            power = 80,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.CriticalHitBoost(stages = 1)
            ),
            description = "Strikes with a whip made of wheat stalks. High critical hit rate.",
            makesContact = true
        ),
        Move(
            id = "pasta_storm",
            name = "Pasta Storm",
            type = PastamonType.WHEAT,
            category = MoveCategory.SPECIAL,
            power = 90,
            accuracy = 85,
            pp = 10,
            description = "Whips up a storm of pasta that hits all enemies.",
            makesContact = false
        ),
        Move(
            id = "gluten_slam",
            name = "Gluten Slam",
            type = PastamonType.WHEAT,
            category = MoveCategory.PHYSICAL,
            power = 100,
            accuracy = 90,
            pp = 10,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.PARALYZED,
                    chance = 0.3f
                )
            ),
            description = "Slams the target with concentrated gluten. May cause paralysis.",
            makesContact = true
        ),
        Move(
            id = "noodle_wrap",
            name = "Noodle Wrap",
            type = PastamonType.WHEAT,
            category = MoveCategory.PHYSICAL,
            power = 70,
            accuracy = 90,
            pp = 15,
            effects = listOf(
                MoveEffect.Trapping(turns = 3)
            ),
            description = "Wraps the target in noodles, trapping them for 2-5 turns.",
            makesContact = true
        ),
        Move(
            id = "al_dente_strike",
            name = "Al Dente Strike",
            type = PastamonType.WHEAT,
            category = MoveCategory.PHYSICAL,
            power = 120,
            accuracy = 100,
            pp = 5,
            description = "A perfectly firm strike. Power doubles if user's HP is above 50%.",
            makesContact = true
        ),
        Move(
            id = "carb_load",
            name = "Carb Load",
            type = PastamonType.WHEAT,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 10,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.ATTACK,
                    stages = 2,
                    target = Target.SELF
                ),
                MoveEffect.StatChange(
                    stat = Stat.DEFENSE,
                    stages = 2,
                    target = Target.SELF
                )
            ),
            description = "Loads up on carbohydrates. Sharply raises Attack and Defense.",
            makesContact = false
        ),
        Move(
            id = "rolling_pin",
            name = "Rolling Pin",
            type = PastamonType.WHEAT,
            category = MoveCategory.PHYSICAL,
            power = 85,
            accuracy = 95,
            pp = 15,
            description = "Rolls over the target, ignoring their stat changes.",
            makesContact = true
        ),
        Move(
            id = "artisan_craft",
            name = "Artisan Craft",
            type = PastamonType.WHEAT,
            category = MoveCategory.SPECIAL,
            power = 150,
            accuracy = 90,
            pp = 5,
            effects = listOf(
                MoveEffect.Charging
            ),
            description = "A masterfully crafted attack. User must recharge next turn.",
            makesContact = false
        )
    )

    // ==================== CHEESE-TYPE MOVES ====================

    private val cheeseMoves = listOf(
        Move(
            id = "cheese_throw",
            name = "Cheese Throw",
            type = PastamonType.CHEESE,
            category = MoveCategory.PHYSICAL,
            power = 40,
            accuracy = 100,
            pp = 30,
            description = "Hurls a chunk of cheese at the target.",
            makesContact = false
        ),
        Move(
            id = "melted_splash",
            name = "Melted Splash",
            type = PastamonType.CHEESE,
            category = MoveCategory.SPECIAL,
            power = 65,
            accuracy = 95,
            pp = 20,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPEED,
                    stages = -1,
                    target = Target.OPPONENT
                )
            ),
            description = "Splashes melted cheese on the target. Lowers their Speed.",
            makesContact = false
        ),
        Move(
            id = "string_pull",
            name = "String Pull",
            type = PastamonType.CHEESE,
            category = MoveCategory.PHYSICAL,
            power = 55,
            accuracy = 100,
            pp = 25,
            effects = listOf(
                MoveEffect.Trapping(turns = 1)
            ),
            description = "Pulls the target with stretchy cheese. Prevents switching.",
            makesContact = true
        ),
        Move(
            id = "pecorino_shield",
            name = "Pecorino Shield",
            type = PastamonType.CHEESE,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 15,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.DEFENSE,
                    stages = 2,
                    target = Target.SELF
                ),
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_DEFENSE,
                    stages = 2,
                    target = Target.SELF
                )
            ),
            description = "Creates a hard cheese shield. Sharply raises Defense and Sp. Def.",
            makesContact = false
        ),
        Move(
            id = "fondue_wave",
            name = "Fondue Wave",
            type = PastamonType.CHEESE,
            category = MoveCategory.SPECIAL,
            power = 80,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BURNED,
                    chance = 0.2f
                )
            ),
            description = "Releases a wave of hot fondue. May burn the target.",
            makesContact = false
        ),
        Move(
            id = "aged_assault",
            name = "Aged Assault",
            type = PastamonType.CHEESE,
            category = MoveCategory.PHYSICAL,
            power = 100,
            accuracy = 85,
            pp = 10,
            description = "A powerful strike that grows stronger in longer battles.",
            makesContact = true
        ),
        Move(
            id = "parmigiano_crash",
            name = "Parmigiano Crash",
            type = PastamonType.CHEESE,
            category = MoveCategory.PHYSICAL,
            power = 120,
            accuracy = 80,
            pp = 5,
            effects = listOf(
                MoveEffect.CriticalHitBoost(stages = 6)
            ),
            description = "Crashes with rock-hard aged cheese. Always lands a critical hit.",
            makesContact = true
        ),
        Move(
            id = "cheese_wheel",
            name = "Cheese Wheel",
            type = PastamonType.CHEESE,
            category = MoveCategory.PHYSICAL,
            power = 90,
            accuracy = 90,
            pp = 10,
            effects = listOf(
                MoveEffect.MultiHit(min = 2, max = 3)
            ),
            description = "Rolls cheese wheels at the target 2-3 times.",
            makesContact = false
        ),
        Move(
            id = "gorgonzola_gas",
            name = "Gorgonzola Gas",
            type = PastamonType.CHEESE,
            category = MoveCategory.SPECIAL,
            power = 75,
            accuracy = 95,
            pp = 15,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.POISONED,
                    chance = 0.3f
                ),
                MoveEffect.StatusInflict(
                    status = StatusEffect.CONFUSED,
                    chance = 0.2f
                )
            ),
            description = "Releases pungent gas. May poison and confuse the target.",
            makesContact = false
        ),
        Move(
            id = "blue_cheese_bomb",
            name = "Blue Cheese Bomb",
            type = PastamonType.CHEESE,
            category = MoveCategory.SPECIAL,
            power = 130,
            accuracy = 70,
            pp = 5,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BADLY_POISONED,
                    chance = 0.5f
                )
            ),
            description = "Explodes with intense blue cheese. High chance to badly poison.",
            makesContact = false
        )
    )

    // ==================== MEAT-TYPE MOVES ====================

    private val meatMoves = listOf(
        Move(
            id = "meatball_toss",
            name = "Meatball Toss",
            type = PastamonType.MEAT,
            category = MoveCategory.PHYSICAL,
            power = 45,
            accuracy = 100,
            pp = 30,
            description = "Tosses a meatball at the target.",
            makesContact = false
        ),
        Move(
            id = "sausage_slap",
            name = "Sausage Slap",
            type = PastamonType.MEAT,
            category = MoveCategory.PHYSICAL,
            power = 65,
            accuracy = 100,
            pp = 20,
            description = "Slaps the target with a meaty sausage.",
            makesContact = true
        ),
        Move(
            id = "prosciutto_slash",
            name = "Prosciutto Slash",
            type = PastamonType.MEAT,
            category = MoveCategory.PHYSICAL,
            power = 80,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.CriticalHitBoost(stages = 1)
            ),
            description = "Slashes with thin prosciutto. High critical hit rate.",
            makesContact = true
        ),
        Move(
            id = "bacon_blast",
            name = "Bacon Blast",
            type = PastamonType.MEAT,
            category = MoveCategory.SPECIAL,
            power = 90,
            accuracy = 90,
            pp = 10,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BURNED,
                    chance = 0.2f
                )
            ),
            description = "Blasts sizzling bacon grease. May burn the target.",
            makesContact = false
        ),
        Move(
            id = "bolognese_bomb",
            name = "Bolognese Bomb",
            type = PastamonType.MEAT,
            category = MoveCategory.SPECIAL,
            power = 110,
            accuracy = 85,
            pp = 5,
            description = "Drops a massive bolognese bomb. Hits all adjacent foes.",
            makesContact = false
        ),
        Move(
            id = "protein_punch",
            name = "Protein Punch",
            type = PastamonType.MEAT,
            category = MoveCategory.PHYSICAL,
            power = 75,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.ATTACK,
                    stages = 1,
                    target = Target.SELF
                )
            ),
            description = "A protein-packed punch. Raises the user's Attack.",
            makesContact = true
        ),
        Move(
            id = "carnivore_crunch",
            name = "Carnivore Crunch",
            type = PastamonType.MEAT,
            category = MoveCategory.PHYSICAL,
            power = 100,
            accuracy = 90,
            pp = 10,
            effects = listOf(
                MoveEffect.Drain(percentage = 0.25f)
            ),
            description = "Crunches the target and absorbs nutrients. Restores HP.",
            makesContact = true
        ),
        Move(
            id = "feast_frenzy",
            name = "Feast Frenzy",
            type = PastamonType.MEAT,
            category = MoveCategory.PHYSICAL,
            power = 120,
            accuracy = 100,
            pp = 5,
            effects = listOf(
                MoveEffect.Recoil(percentage = 0.33f)
            ),
            description = "Goes into a feasting frenzy. User takes recoil damage.",
            makesContact = true
        )
    )

    // ==================== TOMATO-TYPE MOVES ====================

    private val tomatoMoves = listOf(
        Move(
            id = "tomato_toss",
            name = "Tomato Toss",
            type = PastamonType.TOMATO,
            category = MoveCategory.PHYSICAL,
            power = 40,
            accuracy = 100,
            pp = 35,
            description = "Tosses a ripe tomato at the target.",
            makesContact = false
        ),
        Move(
            id = "marinara_splash",
            name = "Marinara Splash",
            type = PastamonType.TOMATO,
            category = MoveCategory.SPECIAL,
            power = 60,
            accuracy = 100,
            pp = 25,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.MARINARA)
            ),
            description = "Splashes marinara sauce. Coats the target in sauce.",
            makesContact = false
        ),
        Move(
            id = "acidic_spray",
            name = "Acidic Spray",
            type = PastamonType.TOMATO,
            category = MoveCategory.SPECIAL,
            power = 70,
            accuracy = 100,
            pp = 20,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_DEFENSE,
                    stages = -2,
                    target = Target.OPPONENT
                )
            ),
            description = "Sprays acidic tomato juice. Harshly lowers Sp. Def.",
            makesContact = false
        ),
        Move(
            id = "sun_dried_strike",
            name = "Sun-Dried Strike",
            type = PastamonType.TOMATO,
            category = MoveCategory.PHYSICAL,
            power = 85,
            accuracy = 95,
            pp = 15,
            description = "Strikes with concentrated sun-dried tomato power.",
            makesContact = true
        ),
        Move(
            id = "pomodoro_pulse",
            name = "Pomodoro Pulse",
            type = PastamonType.TOMATO,
            category = MoveCategory.SPECIAL,
            power = 95,
            accuracy = 90,
            pp = 10,
            description = "Releases a pulse of pure tomato energy.",
            makesContact = false
        ),
        Move(
            id = "ketchup_cannon",
            name = "Ketchup Cannon",
            type = PastamonType.TOMATO,
            category = MoveCategory.SPECIAL,
            power = 110,
            accuracy = 80,
            pp = 5,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.ACCURACY,
                    stages = -1,
                    target = Target.OPPONENT
                )
            ),
            description = "Blasts ketchup at high pressure. May lower accuracy.",
            makesContact = false
        ),
        Move(
            id = "vine_whip",
            name = "Vine Whip",
            type = PastamonType.TOMATO,
            category = MoveCategory.PHYSICAL,
            power = 50,
            accuracy = 100,
            pp = 25,
            description = "Whips with tomato vines.",
            makesContact = true
        ),
        Move(
            id = "salsa_surge",
            name = "Salsa Surge",
            type = PastamonType.TOMATO,
            category = MoveCategory.SPECIAL,
            power = 75,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.Flinch(chance = 0.2f)
            ),
            description = "Surges with spicy salsa. May cause flinching.",
            makesContact = false
        )
    )

    // ==================== CREAM-TYPE MOVES ====================

    private val creamMoves = listOf(
        Move(
            id = "cream_puff",
            name = "Cream Puff",
            type = PastamonType.CREAM,
            category = MoveCategory.SPECIAL,
            power = 40,
            accuracy = 100,
            pp = 35,
            description = "Puffs cream at the target.",
            makesContact = false
        ),
        Move(
            id = "alfredo_wave",
            name = "Alfredo Wave",
            type = PastamonType.CREAM,
            category = MoveCategory.SPECIAL,
            power = 65,
            accuracy = 95,
            pp = 20,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.ALFREDO)
            ),
            description = "Releases a wave of alfredo sauce. Coats the target.",
            makesContact = false
        ),
        Move(
            id = "butter_slide",
            name = "Butter Slide",
            type = PastamonType.CREAM,
            category = MoveCategory.PHYSICAL,
            power = 70,
            accuracy = 100,
            pp = 20,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPEED,
                    stages = 1,
                    target = Target.SELF
                )
            ),
            description = "Slides on butter to strike. Raises user's Speed.",
            makesContact = true
        ),
        Move(
            id = "whipped_fury",
            name = "Whipped Fury",
            type = PastamonType.CREAM,
            category = MoveCategory.PHYSICAL,
            power = 25,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.MultiHit(min = 2, max = 5)
            ),
            description = "Whips the target repeatedly. Hits 2-5 times.",
            makesContact = true
        ),
        Move(
            id = "creamy_restoration",
            name = "Creamy Restoration",
            type = PastamonType.CREAM,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 10,
            effects = listOf(
                MoveEffect.Healing(percentage = 0.5f)
            ),
            description = "Restores HP with soothing cream. Heals half of max HP.",
            makesContact = false
        ),
        Move(
            id = "ricotta_rain",
            name = "Ricotta Rain",
            type = PastamonType.CREAM,
            category = MoveCategory.SPECIAL,
            power = 85,
            accuracy = 90,
            pp = 10,
            description = "Rains ricotta from above. Hits all adjacent foes.",
            makesContact = false
        ),
        Move(
            id = "mascarpone_mist",
            name = "Mascarpone Mist",
            type = PastamonType.CREAM,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 15,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.EVASION,
                    stages = 2,
                    target = Target.SELF
                )
            ),
            description = "Creates a concealing mist. Sharply raises evasion.",
            makesContact = false
        ),
        Move(
            id = "heavy_cream_crash",
            name = "Heavy Cream Crash",
            type = PastamonType.CREAM,
            category = MoveCategory.PHYSICAL,
            power = 120,
            accuracy = 85,
            pp = 5,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPEED,
                    stages = -1,
                    target = Target.SELF
                )
            ),
            description = "Crashes with heavy cream force. Lowers user's Speed.",
            makesContact = true
        )
    )

    // ==================== HERB-TYPE MOVES ====================

    private val herbMoves = listOf(
        Move(
            id = "basil_breeze",
            name = "Basil Breeze",
            type = PastamonType.HERB,
            category = MoveCategory.SPECIAL,
            power = 40,
            accuracy = 100,
            pp = 35,
            description = "Blows a refreshing basil-scented breeze.",
            makesContact = false
        ),
        Move(
            id = "pesto_blast",
            name = "Pesto Blast",
            type = PastamonType.HERB,
            category = MoveCategory.SPECIAL,
            power = 70,
            accuracy = 100,
            pp = 20,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.PESTO)
            ),
            description = "Blasts the target with pesto. Coats them in sauce.",
            makesContact = false
        ),
        Move(
            id = "oregano_aroma",
            name = "Oregano Aroma",
            type = PastamonType.HERB,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 20,
            effects = listOf(
                MoveEffect.Healing(percentage = 0.25f),
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_DEFENSE,
                    stages = 1,
                    target = Target.SELF
                )
            ),
            description = "Releases healing oregano aroma. Restores HP and raises Sp. Def.",
            makesContact = false
        ),
        Move(
            id = "rosemary_rush",
            name = "Rosemary Rush",
            type = PastamonType.HERB,
            category = MoveCategory.PHYSICAL,
            power = 80,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPEED,
                    stages = 1,
                    target = Target.SELF
                )
            ),
            description = "Rushes with rosemary energy. Raises user's Speed.",
            makesContact = true
        ),
        Move(
            id = "sage_strike",
            name = "Sage Strike",
            type = PastamonType.HERB,
            category = MoveCategory.PHYSICAL,
            power = 85,
            accuracy = 95,
            pp = 15,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.CONFUSED,
                    chance = 0.2f
                )
            ),
            description = "Strikes with sage wisdom. May confuse the target.",
            makesContact = true
        ),
        Move(
            id = "thyme_warp",
            name = "Thyme Warp",
            type = PastamonType.HERB,
            category = MoveCategory.SPECIAL,
            power = 90,
            accuracy = 90,
            pp = 10,
            priority = 1,
            description = "Warps thyme to strike first. Has increased priority.",
            makesContact = false
        ),
        Move(
            id = "parsley_purge",
            name = "Parsley Purge",
            type = PastamonType.HERB,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 15,
            description = "Purges all status conditions from the user and allies.",
            makesContact = false
        ),
        Move(
            id = "cilantro_cyclone",
            name = "Cilantro Cyclone",
            type = PastamonType.HERB,
            category = MoveCategory.SPECIAL,
            power = 100,
            accuracy = 85,
            pp = 10,
            description = "Creates a cyclone of cilantro. Hits all adjacent foes.",
            makesContact = false
        ),
        Move(
            id = "herbal_harmony",
            name = "Herbal Harmony",
            type = PastamonType.HERB,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 5,
            effects = listOf(
                MoveEffect.Healing(percentage = 0.66f)
            ),
            description = "Achieves herbal harmony. Restores two-thirds of max HP.",
            makesContact = false
        )
    )

    // ==================== FIRE-TYPE MOVES ====================

    private val fireMoves = listOf(
        Move(
            id = "ember_toss",
            name = "Ember Toss",
            type = PastamonType.FIRE,
            category = MoveCategory.SPECIAL,
            power = 40,
            accuracy = 100,
            pp = 35,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BURNED,
                    chance = 0.1f
                )
            ),
            description = "Tosses embers at the target. May cause a burn.",
            makesContact = false
        ),
        Move(
            id = "flame_saute",
            name = "Flame Saute",
            type = PastamonType.FIRE,
            category = MoveCategory.SPECIAL,
            power = 65,
            accuracy = 100,
            pp = 25,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BURNED,
                    chance = 0.15f
                )
            ),
            description = "Sautes the target in flames. May cause a burn.",
            makesContact = false
        ),
        Move(
            id = "oven_blast",
            name = "Oven Blast",
            type = PastamonType.FIRE,
            category = MoveCategory.SPECIAL,
            power = 90,
            accuracy = 90,
            pp = 10,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BURNED,
                    chance = 0.3f
                )
            ),
            description = "Blasts with oven-level heat. High chance to burn.",
            makesContact = false
        ),
        Move(
            id = "brick_oven_burst",
            name = "Brick Oven Burst",
            type = PastamonType.FIRE,
            category = MoveCategory.SPECIAL,
            power = 110,
            accuracy = 85,
            pp = 5,
            description = "Bursts with intense brick oven heat. Hits all adjacent foes.",
            makesContact = false
        ),
        Move(
            id = "al_forno",
            name = "Al Forno",
            type = PastamonType.FIRE,
            category = MoveCategory.SPECIAL,
            power = 120,
            accuracy = 90,
            pp = 5,
            effects = listOf(
                MoveEffect.Charging
            ),
            description = "Bakes the target with extreme heat. Charges first turn.",
            makesContact = false
        ),
        Move(
            id = "searing_sizzle",
            name = "Searing Sizzle",
            type = PastamonType.FIRE,
            category = MoveCategory.PHYSICAL,
            power = 75,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BURNED,
                    chance = 0.2f
                )
            ),
            description = "Sears the target on contact. May cause a burn.",
            makesContact = true
        ),
        Move(
            id = "will_o_wisp",
            name = "Will-O-Wisp",
            type = PastamonType.FIRE,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = 85,
            pp = 15,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BURNED,
                    chance = 1.0f
                )
            ),
            description = "Shoots sinister flames that burn the target.",
            makesContact = false
        ),
        Move(
            id = "flambee",
            name = "Flambee",
            type = PastamonType.FIRE,
            category = MoveCategory.SPECIAL,
            power = 140,
            accuracy = 90,
            pp = 5,
            effects = listOf(
                MoveEffect.Recoil(percentage = 0.25f)
            ),
            description = "A spectacular flambee attack. User takes recoil damage.",
            makesContact = false
        )
    )

    // ==================== ICE-TYPE MOVES ====================

    private val iceMoves = listOf(
        Move(
            id = "frost_bite",
            name = "Frost Bite",
            type = PastamonType.ICE,
            category = MoveCategory.PHYSICAL,
            power = 40,
            accuracy = 100,
            pp = 35,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.FROZEN,
                    chance = 0.1f
                )
            ),
            description = "Bites with icy fangs. May freeze the target.",
            makesContact = true
        ),
        Move(
            id = "gelato_glide",
            name = "Gelato Glide",
            type = PastamonType.ICE,
            category = MoveCategory.PHYSICAL,
            power = 60,
            accuracy = 100,
            pp = 25,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPEED,
                    stages = 1,
                    target = Target.SELF
                )
            ),
            description = "Glides on gelato to strike. Raises user's Speed.",
            makesContact = true
        ),
        Move(
            id = "freezer_burn",
            name = "Freezer Burn",
            type = PastamonType.ICE,
            category = MoveCategory.SPECIAL,
            power = 80,
            accuracy = 95,
            pp = 15,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.FROZEN,
                    chance = 0.2f
                )
            ),
            description = "Burns with extreme cold. May freeze the target.",
            makesContact = false
        ),
        Move(
            id = "granita_storm",
            name = "Granita Storm",
            type = PastamonType.ICE,
            category = MoveCategory.SPECIAL,
            power = 95,
            accuracy = 90,
            pp = 10,
            description = "Whips up a storm of icy granita. Hits all adjacent foes.",
            makesContact = false
        ),
        Move(
            id = "absolute_zero",
            name = "Absolute Zero",
            type = PastamonType.ICE,
            category = MoveCategory.SPECIAL,
            power = 130,
            accuracy = 70,
            pp = 5,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.FROZEN,
                    chance = 0.5f
                )
            ),
            description = "Attacks with absolute zero cold. High chance to freeze.",
            makesContact = false
        ),
        Move(
            id = "icy_glaze",
            name = "Icy Glaze",
            type = PastamonType.ICE,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = 90,
            pp = 20,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPEED,
                    stages = -2,
                    target = Target.OPPONENT
                )
            ),
            description = "Glazes the target in ice. Harshly lowers their Speed.",
            makesContact = false
        ),
        Move(
            id = "refrigerate",
            name = "Refrigerate",
            type = PastamonType.ICE,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 15,
            effects = listOf(
                MoveEffect.TemperatureChange(amount = -2)
            ),
            description = "Lowers the battlefield temperature significantly.",
            makesContact = false
        )
    )

    // ==================== ELECTRIC-TYPE MOVES ====================

    private val electricMoves = listOf(
        Move(
            id = "static_shock",
            name = "Static Shock",
            type = PastamonType.ELECTRIC,
            category = MoveCategory.SPECIAL,
            power = 40,
            accuracy = 100,
            pp = 35,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.PARALYZED,
                    chance = 0.1f
                )
            ),
            description = "Shocks with static electricity. May paralyze.",
            makesContact = false
        ),
        Move(
            id = "fork_lightning",
            name = "Fork Lightning",
            type = PastamonType.ELECTRIC,
            category = MoveCategory.SPECIAL,
            power = 65,
            accuracy = 100,
            pp = 25,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.PARALYZED,
                    chance = 0.15f
                )
            ),
            description = "Strikes with fork-shaped lightning. May paralyze.",
            makesContact = false
        ),
        Move(
            id = "power_surge",
            name = "Power Surge",
            type = PastamonType.ELECTRIC,
            category = MoveCategory.SPECIAL,
            power = 85,
            accuracy = 95,
            pp = 15,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.PARALYZED,
                    chance = 0.3f
                )
            ),
            description = "Surges with electrical power. High chance to paralyze.",
            makesContact = false
        ),
        Move(
            id = "microwave_blast",
            name = "Microwave Blast",
            type = PastamonType.ELECTRIC,
            category = MoveCategory.SPECIAL,
            power = 100,
            accuracy = 90,
            pp = 10,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BURNED,
                    chance = 0.2f
                )
            ),
            description = "Blasts with microwave radiation. May burn.",
            makesContact = false
        ),
        Move(
            id = "thunder_strike",
            name = "Thunder Strike",
            type = PastamonType.ELECTRIC,
            category = MoveCategory.SPECIAL,
            power = 120,
            accuracy = 70,
            pp = 5,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.PARALYZED,
                    chance = 0.3f
                )
            ),
            description = "Strikes with thunderous power. May paralyze.",
            makesContact = false
        ),
        Move(
            id = "voltage_rush",
            name = "Voltage Rush",
            type = PastamonType.ELECTRIC,
            category = MoveCategory.PHYSICAL,
            power = 90,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.Recoil(percentage = 0.25f)
            ),
            description = "Rushes with high voltage. User takes recoil damage.",
            makesContact = true
        ),
        Move(
            id = "thunder_wave",
            name = "Thunder Wave",
            type = PastamonType.ELECTRIC,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = 90,
            pp = 20,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.PARALYZED,
                    chance = 1.0f
                )
            ),
            description = "Launches a wave that paralyzes the target.",
            makesContact = false
        )
    )

    // ==================== DARK-TYPE MOVES ====================

    private val darkMoves = listOf(
        Move(
            id = "shadow_bite",
            name = "Shadow Bite",
            type = PastamonType.DARK,
            category = MoveCategory.PHYSICAL,
            power = 45,
            accuracy = 100,
            pp = 30,
            description = "Bites from the shadows.",
            makesContact = true
        ),
        Move(
            id = "nero_splash",
            name = "Nero Splash",
            type = PastamonType.DARK,
            category = MoveCategory.SPECIAL,
            power = 70,
            accuracy = 100,
            pp = 20,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.NERO)
            ),
            description = "Splashes squid ink on the target. Coats them in nero sauce.",
            makesContact = false
        ),
        Move(
            id = "dark_temptation",
            name = "Dark Temptation",
            type = PastamonType.DARK,
            category = MoveCategory.SPECIAL,
            power = 80,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.CONFUSED,
                    chance = 0.3f
                )
            ),
            description = "Tempts with dark power. May confuse the target.",
            makesContact = false
        ),
        Move(
            id = "midnight_munch",
            name = "Midnight Munch",
            type = PastamonType.DARK,
            category = MoveCategory.PHYSICAL,
            power = 90,
            accuracy = 90,
            pp = 10,
            effects = listOf(
                MoveEffect.Drain(percentage = 0.5f)
            ),
            description = "Munches in the dark and drains HP.",
            makesContact = true
        ),
        Move(
            id = "sinister_seasoning",
            name = "Sinister Seasoning",
            type = PastamonType.DARK,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.ATTACK,
                    stages = -2,
                    target = Target.OPPONENT
                ),
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_ATTACK,
                    stages = -2,
                    target = Target.OPPONENT
                )
            ),
            description = "Seasons with sinister spices. Harshly lowers target's offenses.",
            makesContact = false
        ),
        Move(
            id = "black_pepper_blast",
            name = "Black Pepper Blast",
            type = PastamonType.DARK,
            category = MoveCategory.SPECIAL,
            power = 110,
            accuracy = 85,
            pp = 5,
            description = "Blasts with intense black pepper. Hits all adjacent foes.",
            makesContact = false
        ),
        Move(
            id = "umbral_appetite",
            name = "Umbral Appetite",
            type = PastamonType.DARK,
            category = MoveCategory.PHYSICAL,
            power = 120,
            accuracy = 100,
            pp = 5,
            effects = listOf(
                MoveEffect.Drain(percentage = 0.33f)
            ),
            description = "Devours with shadowy hunger. Restores HP.",
            makesContact = true
        )
    )

    // ==================== LIGHT-TYPE MOVES ====================

    private val lightMoves = listOf(
        Move(
            id = "gleaming_garnish",
            name = "Gleaming Garnish",
            type = PastamonType.LIGHT,
            category = MoveCategory.SPECIAL,
            power = 45,
            accuracy = 100,
            pp = 30,
            description = "Garnishes with gleaming light.",
            makesContact = false
        ),
        Move(
            id = "luminous_lemon",
            name = "Luminous Lemon",
            type = PastamonType.LIGHT,
            category = MoveCategory.SPECIAL,
            power = 70,
            accuracy = 100,
            pp = 20,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.LIMONE)
            ),
            description = "Strikes with luminous lemon. Coats target in limone sauce.",
            makesContact = false
        ),
        Move(
            id = "radiant_recipe",
            name = "Radiant Recipe",
            type = PastamonType.LIGHT,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 15,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_ATTACK,
                    stages = 2,
                    target = Target.SELF
                ),
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_DEFENSE,
                    stages = 2,
                    target = Target.SELF
                )
            ),
            description = "Channels a radiant recipe. Sharply raises Sp. Atk and Sp. Def.",
            makesContact = false
        ),
        Move(
            id = "golden_glaze",
            name = "Golden Glaze",
            type = PastamonType.LIGHT,
            category = MoveCategory.SPECIAL,
            power = 80,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.Healing(percentage = 0.25f)
            ),
            description = "Glazes with golden light. Restores some HP.",
            makesContact = false
        ),
        Move(
            id = "brilliant_bite",
            name = "Brilliant Bite",
            type = PastamonType.LIGHT,
            category = MoveCategory.PHYSICAL,
            power = 90,
            accuracy = 95,
            pp = 10,
            effects = listOf(
                MoveEffect.CriticalHitBoost(stages = 1)
            ),
            description = "Bites with brilliant light. High critical hit rate.",
            makesContact = true
        ),
        Move(
            id = "solar_simmer",
            name = "Solar Simmer",
            type = PastamonType.LIGHT,
            category = MoveCategory.SPECIAL,
            power = 120,
            accuracy = 100,
            pp = 5,
            effects = listOf(
                MoveEffect.Charging
            ),
            description = "Simmers with solar energy. Charges first turn.",
            makesContact = false
        ),
        Move(
            id = "purifying_flame",
            name = "Purifying Flame",
            type = PastamonType.LIGHT,
            category = MoveCategory.SPECIAL,
            power = 100,
            accuracy = 90,
            pp = 10,
            description = "Burns away impurities. Removes target's stat boosts.",
            makesContact = false
        )
    )

    // ==================== PSYCHIC-TYPE MOVES ====================

    private val psychicMoves = listOf(
        Move(
            id = "mind_meld",
            name = "Mind Meld",
            type = PastamonType.PSYCHIC,
            category = MoveCategory.SPECIAL,
            power = 50,
            accuracy = 100,
            pp = 30,
            description = "Melds minds to strike.",
            makesContact = false
        ),
        Move(
            id = "recipe_recall",
            name = "Recipe Recall",
            type = PastamonType.PSYCHIC,
            category = MoveCategory.SPECIAL,
            power = 70,
            accuracy = 100,
            pp = 20,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_ATTACK,
                    stages = 1,
                    target = Target.SELF
                )
            ),
            description = "Recalls ancient recipes. Raises Sp. Atk.",
            makesContact = false
        ),
        Move(
            id = "psychic_stir",
            name = "Psychic Stir",
            type = PastamonType.PSYCHIC,
            category = MoveCategory.SPECIAL,
            power = 85,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_DEFENSE,
                    stages = -1,
                    target = Target.OPPONENT
                )
            ),
            description = "Stirs psychically. May lower target's Sp. Def.",
            makesContact = false
        ),
        Move(
            id = "culinary_confusion",
            name = "Culinary Confusion",
            type = PastamonType.PSYCHIC,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.CONFUSED,
                    chance = 1.0f
                )
            ),
            description = "Confuses the target with culinary complexity.",
            makesContact = false
        ),
        Move(
            id = "telekinetic_toss",
            name = "Telekinetic Toss",
            type = PastamonType.PSYCHIC,
            category = MoveCategory.SPECIAL,
            power = 95,
            accuracy = 90,
            pp = 10,
            description = "Tosses the target with telekinesis.",
            makesContact = false
        ),
        Move(
            id = "future_flavor",
            name = "Future Flavor",
            type = PastamonType.PSYCHIC,
            category = MoveCategory.SPECIAL,
            power = 120,
            accuracy = 100,
            pp = 5,
            description = "Attacks with flavor from the future. Hits at end of next turn.",
            makesContact = false
        ),
        Move(
            id = "calm_mind",
            name = "Calm Mind",
            type = PastamonType.PSYCHIC,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 20,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_ATTACK,
                    stages = 1,
                    target = Target.SELF
                ),
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_DEFENSE,
                    stages = 1,
                    target = Target.SELF
                )
            ),
            description = "Calms the mind. Raises Sp. Atk and Sp. Def.",
            makesContact = false
        )
    )

    // ==================== STEEL-TYPE MOVES ====================

    private val steelMoves = listOf(
        Move(
            id = "utensil_strike",
            name = "Utensil Strike",
            type = PastamonType.STEEL,
            category = MoveCategory.PHYSICAL,
            power = 50,
            accuracy = 100,
            pp = 30,
            description = "Strikes with a steel utensil.",
            makesContact = true
        ),
        Move(
            id = "fork_stab",
            name = "Fork Stab",
            type = PastamonType.STEEL,
            category = MoveCategory.PHYSICAL,
            power = 70,
            accuracy = 100,
            pp = 20,
            effects = listOf(
                MoveEffect.CriticalHitBoost(stages = 1)
            ),
            description = "Stabs with a sharp fork. High critical hit rate.",
            makesContact = true
        ),
        Move(
            id = "knife_slash",
            name = "Knife Slash",
            type = PastamonType.STEEL,
            category = MoveCategory.PHYSICAL,
            power = 85,
            accuracy = 100,
            pp = 15,
            description = "Slashes with a sharp knife.",
            makesContact = true
        ),
        Move(
            id = "pan_slam",
            name = "Pan Slam",
            type = PastamonType.STEEL,
            category = MoveCategory.PHYSICAL,
            power = 100,
            accuracy = 90,
            pp = 10,
            effects = listOf(
                MoveEffect.Flinch(chance = 0.3f)
            ),
            description = "Slams with a heavy pan. May cause flinching.",
            makesContact = true
        ),
        Move(
            id = "iron_defense",
            name = "Iron Defense",
            type = PastamonType.STEEL,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 15,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.DEFENSE,
                    stages = 2,
                    target = Target.SELF
                )
            ),
            description = "Hardens the body like iron. Sharply raises Defense.",
            makesContact = false
        ),
        Move(
            id = "steel_grater",
            name = "Steel Grater",
            type = PastamonType.STEEL,
            category = MoveCategory.PHYSICAL,
            power = 25,
            accuracy = 90,
            pp = 15,
            effects = listOf(
                MoveEffect.MultiHit(min = 2, max = 5)
            ),
            description = "Grates the target repeatedly. Hits 2-5 times.",
            makesContact = true
        ),
        Move(
            id = "colander_crush",
            name = "Colander Crush",
            type = PastamonType.STEEL,
            category = MoveCategory.PHYSICAL,
            power = 130,
            accuracy = 85,
            pp = 5,
            effects = listOf(
                MoveEffect.Recoil(percentage = 0.33f)
            ),
            description = "Crushes with a massive colander. User takes recoil damage.",
            makesContact = true
        )
    )

    // ==================== AIR-TYPE MOVES ====================

    private val airMoves = listOf(
        Move(
            id = "gentle_breeze",
            name = "Gentle Breeze",
            type = PastamonType.AIR,
            category = MoveCategory.SPECIAL,
            power = 40,
            accuracy = 100,
            pp = 35,
            description = "Blows a gentle breeze at the target.",
            makesContact = false
        ),
        Move(
            id = "aroma_draft",
            name = "Aroma Draft",
            type = PastamonType.AIR,
            category = MoveCategory.SPECIAL,
            power = 65,
            accuracy = 100,
            pp = 25,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPECIAL_ATTACK,
                    stages = -1,
                    target = Target.OPPONENT
                )
            ),
            description = "Drafts aromatic air. Lowers target's Sp. Atk.",
            makesContact = false
        ),
        Move(
            id = "kitchen_gust",
            name = "Kitchen Gust",
            type = PastamonType.AIR,
            category = MoveCategory.SPECIAL,
            power = 80,
            accuracy = 100,
            pp = 15,
            effects = listOf(
                MoveEffect.ForceSwitch
            ),
            description = "Blows a powerful gust. Forces the target to switch out.",
            makesContact = false
        ),
        Move(
            id = "steam_vent",
            name = "Steam Vent",
            type = PastamonType.AIR,
            category = MoveCategory.SPECIAL,
            power = 90,
            accuracy = 90,
            pp = 10,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BURNED,
                    chance = 0.2f
                )
            ),
            description = "Vents scalding steam. May burn the target.",
            makesContact = false
        ),
        Move(
            id = "tornado_twist",
            name = "Tornado Twist",
            type = PastamonType.AIR,
            category = MoveCategory.SPECIAL,
            power = 110,
            accuracy = 85,
            pp = 5,
            description = "Twists into a powerful tornado. Hits all adjacent foes.",
            makesContact = false
        ),
        Move(
            id = "tailwind",
            name = "Tailwind",
            type = PastamonType.AIR,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 15,
            effects = listOf(
                MoveEffect.StatChange(
                    stat = Stat.SPEED,
                    stages = 2,
                    target = Target.USER_AND_ALLIES
                )
            ),
            description = "Creates a tailwind. Boosts allies' Speed.",
            makesContact = false
        ),
        Move(
            id = "aerial_slice",
            name = "Aerial Slice",
            type = PastamonType.AIR,
            category = MoveCategory.PHYSICAL,
            power = 75,
            accuracy = 100,
            pp = 20,
            effects = listOf(
                MoveEffect.CriticalHitBoost(stages = 1)
            ),
            description = "Slices through the air. High critical hit rate.",
            makesContact = true
        )
    )

    // ==================== SAUCE APPLICATION MOVES ====================

    private val sauceApplicationMoves = listOf(
        Move(
            id = "sauce_splash",
            name = "Sauce Splash",
            type = PastamonType.TOMATO,
            category = MoveCategory.SPECIAL,
            power = 50,
            accuracy = 100,
            pp = 25,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.MARINARA)
            ),
            description = "Splashes basic marinara sauce on the target.",
            makesContact = false
        ),
        Move(
            id = "cream_coat",
            name = "Cream Coat",
            type = PastamonType.CREAM,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = 100,
            pp = 20,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.ALFREDO),
                MoveEffect.StatChange(
                    stat = Stat.DEFENSE,
                    stages = 1,
                    target = Target.SELF
                )
            ),
            description = "Coats self in alfredo cream. Raises Defense.",
            makesContact = false
        ),
        Move(
            id = "pesto_pour",
            name = "Pesto Pour",
            type = PastamonType.HERB,
            category = MoveCategory.SPECIAL,
            power = 60,
            accuracy = 95,
            pp = 20,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.PESTO)
            ),
            description = "Pours pesto on the target. Coats them in sauce.",
            makesContact = false
        ),
        Move(
            id = "vodka_splash",
            name = "Vodka Splash",
            type = PastamonType.CREAM,
            category = MoveCategory.SPECIAL,
            power = 75,
            accuracy = 90,
            pp = 15,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.VODKA),
                MoveEffect.StatusInflict(
                    status = StatusEffect.CONFUSED,
                    chance = 0.2f
                )
            ),
            description = "Splashes vodka sauce. May confuse the target.",
            makesContact = false
        ),
        Move(
            id = "bolognese_bath",
            name = "Bolognese Bath",
            type = PastamonType.MEAT,
            category = MoveCategory.SPECIAL,
            power = 80,
            accuracy = 90,
            pp = 15,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.BOLOGNESE)
            ),
            description = "Bathes the target in hearty bolognese.",
            makesContact = false
        ),
        Move(
            id = "primavera_sprinkle",
            name = "Primavera Sprinkle",
            type = PastamonType.VEGETABLE,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 15,
            effects = listOf(
                MoveEffect.SauceApply(sauce = SauceType.PRIMAVERA),
                MoveEffect.Healing(percentage = 0.125f)
            ),
            description = "Sprinkles primavera. Applies sauce and restores HP.",
            makesContact = false
        ),
        Move(
            id = "sauce_strip",
            name = "Sauce Strip",
            type = PastamonType.AIR,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = 100,
            pp = 20,
            description = "Strips sauce coating from the target.",
            makesContact = false
        )
    )

    // ==================== STATUS/UTILITY MOVES ====================

    private val statusUtilityMoves = listOf(
        Move(
            id = "protect",
            name = "Protect",
            type = PastamonType.WHEAT,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 10,
            priority = 4,
            effects = listOf(
                MoveEffect.Protection
            ),
            description = "Protects from all attacks this turn. May fail if used consecutively.",
            makesContact = false
        ),
        Move(
            id = "substitute",
            name = "Substitute",
            type = PastamonType.WHEAT,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 10,
            description = "Creates a substitute using 25% of max HP.",
            makesContact = false
        ),
        Move(
            id = "rest",
            name = "Rest",
            type = PastamonType.PSYCHIC,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 10,
            effects = listOf(
                MoveEffect.Healing(percentage = 1.0f),
                MoveEffect.StatusInflict(
                    status = StatusEffect.SOGGY,
                    chance = 1.0f
                )
            ),
            description = "Fully restores HP but falls into a deep soggy sleep.",
            makesContact = false
        ),
        Move(
            id = "refresh",
            name = "Refresh",
            type = PastamonType.CREAM,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 20,
            description = "Cures the user of burns, paralysis, and poison.",
            makesContact = false
        ),
        Move(
            id = "encore",
            name = "Encore",
            type = PastamonType.LIGHT,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = 100,
            pp = 5,
            description = "Forces the target to repeat their last move for 3 turns.",
            makesContact = false
        ),
        Move(
            id = "taunt",
            name = "Taunt",
            type = PastamonType.DARK,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = 100,
            pp = 20,
            description = "Taunts the target, preventing status moves for 3 turns.",
            makesContact = false
        ),
        Move(
            id = "destiny_bond",
            name = "Destiny Bond",
            type = PastamonType.DARK,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 5,
            description = "If user faints, the attacker faints too.",
            makesContact = false
        ),
        Move(
            id = "baton_pass",
            name = "Baton Pass",
            type = PastamonType.WHEAT,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 40,
            description = "Switches out while passing stat changes to the replacement.",
            makesContact = false
        ),
        Move(
            id = "wish",
            name = "Wish",
            type = PastamonType.LIGHT,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = null,
            pp = 10,
            description = "Makes a wish. HP is restored at the end of next turn.",
            makesContact = false
        ),
        Move(
            id = "toxic",
            name = "Toxic",
            type = PastamonType.DARK,
            category = MoveCategory.STATUS,
            power = null,
            accuracy = 90,
            pp = 10,
            effects = listOf(
                MoveEffect.StatusInflict(
                    status = StatusEffect.BADLY_POISONED,
                    chance = 1.0f
                )
            ),
            description = "Badly poisons the target. Damage increases each turn.",
            makesContact = false
        )
    )

    // ==================== FALLBACK MOVES ====================

    /**
     * Last-resort move used when a Pastamon has no other usable moves
     * (e.g. all PP depleted). Looked up by id in AITrainer.getStruggleMove.
     */
    private val fallbackMoves = listOf(
        Move(
            id = "struggle",
            name = "Struggle",
            type = PastamonType.WHEAT,
            category = MoveCategory.PHYSICAL,
            power = 50,
            accuracy = 100,
            pp = 1,
            description = "A desperate attack used when all PP is depleted.",
            makesContact = true
        )
    )
}
