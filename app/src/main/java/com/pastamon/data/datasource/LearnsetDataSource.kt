package com.pastamon.data.datasource

/**
 * Data source providing learnset information for all Pastamon species.
 * Defines what moves each Pastamon learns at what level.
 */
object LearnsetDataSource {

    // Map of speciesId to list of (moveId, level)
    private val learnsets: Map<Int, List<Pair<String, Int>>> = mapOf(
        // ==================== STARTERS (001-009) ====================

        // Spaghetti Line (Wheat Starter)
        1 to listOf( // Spaghettini
            "flour_puff" to 1,
            "dough_punch" to 6,
            "carb_load" to 10,
            "wheat_whip" to 15,
            "noodle_wrap" to 20,
            "pasta_storm" to 26,
            "rolling_pin" to 32,
            "al_dente_strike" to 40
        ),
        2 to listOf( // Spaghettoni
            "flour_puff" to 1,
            "dough_punch" to 1,
            "carb_load" to 1,
            "wheat_whip" to 15,
            "noodle_wrap" to 22,
            "pasta_storm" to 28,
            "gluten_slam" to 34,
            "rolling_pin" to 40,
            "al_dente_strike" to 48
        ),
        3 to listOf( // Spaghettitan
            "flour_puff" to 1,
            "dough_punch" to 1,
            "carb_load" to 1,
            "wheat_whip" to 1,
            "utensil_strike" to 36,
            "noodle_wrap" to 42,
            "pasta_storm" to 48,
            "iron_defense" to 54,
            "gluten_slam" to 60,
            "artisan_craft" to 70,
            "colander_crush" to 80
        ),

        // Ravioli Line (Wheat/Cheese Starter)
        4 to listOf( // Raviolito
            "cheese_throw" to 1,
            "flour_puff" to 1,
            "string_pull" to 8,
            "pecorino_shield" to 12,
            "melted_splash" to 16,
            "dough_punch" to 21,
            "fondue_wave" to 27
        ),
        5 to listOf( // Raviolion
            "cheese_throw" to 1,
            "flour_puff" to 1,
            "string_pull" to 1,
            "pecorino_shield" to 1,
            "melted_splash" to 18,
            "dough_punch" to 24,
            "fondue_wave" to 30,
            "aged_assault" to 36,
            "cheese_wheel" to 44
        ),
        6 to listOf( // Raviolord
            "cheese_throw" to 1,
            "flour_puff" to 1,
            "meatball_toss" to 1,
            "string_pull" to 1,
            "fondue_wave" to 36,
            "prosciutto_slash" to 42,
            "parmigiano_crash" to 50,
            "feast_frenzy" to 60,
            "artisan_craft" to 72
        ),

        // Penne Line (Wheat/Fire Starter)
        7 to listOf( // Pennette
            "flour_puff" to 1,
            "ember_toss" to 1,
            "dough_punch" to 7,
            "flame_saute" to 12,
            "wheat_whip" to 17,
            "searing_sizzle" to 23
        ),
        8 to listOf( // Pennoni
            "flour_puff" to 1,
            "ember_toss" to 1,
            "dough_punch" to 1,
            "flame_saute" to 1,
            "wheat_whip" to 18,
            "searing_sizzle" to 24,
            "oven_blast" to 30,
            "pasta_storm" to 38
        ),
        9 to listOf( // Pennihilator
            "flour_puff" to 1,
            "ember_toss" to 1,
            "flame_saute" to 1,
            "searing_sizzle" to 1,
            "oven_blast" to 36,
            "brick_oven_burst" to 44,
            "flambee" to 54,
            "al_forno" to 66,
            "artisan_craft" to 78
        ),

        // ==================== COMMON WHEAT FAMILY (010-023) ====================

        // Fettuccine Line
        10 to listOf( // Fettuccino
            "flour_puff" to 1,
            "gentle_breeze" to 4,
            "carb_load" to 8,
            "dough_punch" to 12,
            "wheat_whip" to 16
        ),
        11 to listOf( // Fettuccine
            "flour_puff" to 1,
            "gentle_breeze" to 1,
            "carb_load" to 1,
            "cream_puff" to 18,
            "alfredo_wave" to 24,
            "noodle_wrap" to 30,
            "heavy_cream_crash" to 38,
            "pasta_storm" to 46
        ),

        // Linguine Line
        12 to listOf( // Linguini
            "flour_puff" to 1,
            "mind_meld" to 5,
            "dough_punch" to 9,
            "carb_load" to 13,
            "culinary_confusion" to 18
        ),
        13 to listOf( // Linguinox
            "flour_puff" to 1,
            "mind_meld" to 1,
            "dough_punch" to 1,
            "culinary_confusion" to 1,
            "wheat_whip" to 22,
            "psychic_stir" to 28,
            "recipe_recall" to 34,
            "telekinetic_toss" to 42,
            "future_flavor" to 52
        ),

        // Tagliatelle Line
        14 to listOf( // Tagliatini
            "flour_puff" to 1,
            "gleaming_garnish" to 4,
            "carb_load" to 8,
            "golden_glaze" to 14,
            "dough_punch" to 19
        ),
        15 to listOf( // Tagliatelle
            "flour_puff" to 1,
            "gleaming_garnish" to 1,
            "carb_load" to 1,
            "golden_glaze" to 1,
            "wheat_whip" to 24,
            "radiant_recipe" to 30,
            "brilliant_bite" to 38,
            "solar_simmer" to 48
        ),

        // Pappardelle Line
        16 to listOf( // Papparino
            "flour_puff" to 1,
            "meatball_toss" to 5,
            "dough_punch" to 9,
            "carb_load" to 14,
            "protect" to 18
        ),
        17 to listOf( // Pappardelle
            "flour_puff" to 1,
            "meatball_toss" to 1,
            "dough_punch" to 1,
            "carb_load" to 1,
            "sausage_slap" to 26,
            "protein_punch" to 32,
            "wheat_whip" to 38,
            "carnivore_crunch" to 46,
            "feast_frenzy" to 56
        ),

        // Orzo Line
        18 to listOf( // Orzino
            "flour_puff" to 1,
            "gentle_breeze" to 4,
            "dough_punch" to 8,
            "tailwind" to 12
        ),
        19 to listOf( // Orzo
            "flour_puff" to 1,
            "gentle_breeze" to 1,
            "dough_punch" to 1,
            "tailwind" to 1,
            "wheat_whip" to 18,
            "aroma_draft" to 24,
            "kitchen_gust" to 32,
            "tornado_twist" to 42
        ),

        // Capellini Line
        20 to listOf( // Capellino
            "flour_puff" to 1,
            "gentle_breeze" to 4,
            "dough_punch" to 8,
            "tailwind" to 12,
            "aerial_slice" to 16
        ),
        21 to listOf( // Capellini
            "flour_puff" to 1,
            "gentle_breeze" to 1,
            "dough_punch" to 1,
            "tailwind" to 1,
            "wheat_whip" to 20,
            "aroma_draft" to 26,
            "kitchen_gust" to 32,
            "aerial_slice" to 40,
            "tornado_twist" to 50
        ),

        // Vermicelli Line
        22 to listOf( // Vermicellito
            "flour_puff" to 1,
            "dough_punch" to 5,
            "carb_load" to 9,
            "noodle_wrap" to 14,
            "wheat_whip" to 18
        ),
        23 to listOf( // Vermicelli
            "flour_puff" to 1,
            "dough_punch" to 1,
            "carb_load" to 1,
            "noodle_wrap" to 1,
            "wheat_whip" to 22,
            "pasta_storm" to 28,
            "gluten_slam" to 36,
            "rolling_pin" to 44,
            "al_dente_strike" to 54
        ),

        // ==================== STUFFED FAMILY (024-032) ====================

        // Tortellini Line
        24 to listOf( // Tortellino
            "flour_puff" to 1,
            "meatball_toss" to 5,
            "dough_punch" to 9,
            "protein_punch" to 14,
            "carb_load" to 18
        ),
        25 to listOf( // Tortellini
            "flour_puff" to 1,
            "meatball_toss" to 1,
            "dough_punch" to 1,
            "protein_punch" to 1,
            "sausage_slap" to 22,
            "prosciutto_slash" to 28,
            "bacon_blast" to 36,
            "carnivore_crunch" to 46,
            "feast_frenzy" to 56
        ),

        // Cappelletti Line
        26 to listOf( // Cappellettino
            "cheese_throw" to 1,
            "flour_puff" to 4,
            "string_pull" to 8,
            "pecorino_shield" to 12,
            "melted_splash" to 17
        ),
        27 to listOf( // Cappelletti
            "cheese_throw" to 1,
            "flour_puff" to 1,
            "string_pull" to 1,
            "pecorino_shield" to 1,
            "melted_splash" to 24,
            "fondue_wave" to 30,
            "aged_assault" to 38,
            "cheese_wheel" to 48,
            "parmigiano_crash" to 58
        ),

        // Agnolotti Line
        28 to listOf( // Agnolottino
            "flour_puff" to 1,
            "basil_breeze" to 4,
            "dough_punch" to 8,
            "oregano_aroma" to 13,
            "vine_whip" to 18
        ),
        29 to listOf( // Agnolotti
            "flour_puff" to 1,
            "basil_breeze" to 1,
            "dough_punch" to 1,
            "oregano_aroma" to 1,
            "pesto_blast" to 26,
            "rosemary_rush" to 32,
            "sage_strike" to 40,
            "cilantro_cyclone" to 50,
            "herbal_harmony" to 60
        ),

        // Mezzelune Line
        30 to listOf( // Mezzalunino
            "flour_puff" to 1,
            "shadow_bite" to 5,
            "dough_punch" to 9,
            "dark_temptation" to 14,
            "carb_load" to 18
        ),
        31 to listOf( // Mezzelune
            "flour_puff" to 1,
            "shadow_bite" to 1,
            "dough_punch" to 1,
            "dark_temptation" to 1,
            "nero_splash" to 28,
            "midnight_munch" to 34,
            "sinister_seasoning" to 42,
            "black_pepper_blast" to 52,
            "umbral_appetite" to 64
        ),

        // Culurgiones
        32 to listOf( // Culurgiones (no evolution)
            "flour_puff" to 1,
            "dough_punch" to 1,
            "carb_load" to 8,
            "protect" to 14,
            "wheat_whip" to 20,
            "pecorino_shield" to 26,
            "noodle_wrap" to 34,
            "pasta_storm" to 42,
            "gluten_slam" to 52,
            "artisan_craft" to 64
        ),

        // ==================== POTATO FAMILY (033-037) ====================

        // Gnocchi Line
        33 to listOf( // Gnocchino
            "flour_puff" to 1,
            "dough_punch" to 5,
            "protect" to 9,
            "carb_load" to 13,
            "rolling_pin" to 16
        ),
        34 to listOf( // Gnocchi
            "flour_puff" to 1,
            "dough_punch" to 1,
            "protect" to 1,
            "carb_load" to 1,
            "rolling_pin" to 20,
            "wheat_whip" to 26,
            "noodle_wrap" to 34,
            "gluten_slam" to 44,
            "al_dente_strike" to 56
        ),

        // Gnudi Line
        35 to listOf( // Gnudino
            "cheese_throw" to 1,
            "basil_breeze" to 4,
            "string_pull" to 8,
            "pecorino_shield" to 12,
            "oregano_aroma" to 16
        ),
        36 to listOf( // Gnudi
            "cheese_throw" to 1,
            "basil_breeze" to 1,
            "string_pull" to 1,
            "pecorino_shield" to 1,
            "melted_splash" to 24,
            "pesto_blast" to 30,
            "fondue_wave" to 38,
            "sage_strike" to 48,
            "herbal_harmony" to 60
        ),

        // Malfatti
        37 to listOf( // Malfatti (no evolution)
            "cheese_throw" to 1,
            "flour_puff" to 1,
            "string_pull" to 8,
            "pecorino_shield" to 14,
            "melted_splash" to 20,
            "dough_punch" to 26,
            "fondue_wave" to 34,
            "aged_assault" to 44,
            "cheese_wheel" to 56
        ),

        // ==================== RICE/ASIAN NOODLE FAMILY (038-046) ====================

        // Risotto Line
        38 to listOf( // Risottino
            "cream_puff" to 1,
            "gentle_breeze" to 5,
            "butter_slide" to 9,
            "alfredo_wave" to 14,
            "mascarpone_mist" to 18
        ),
        39 to listOf( // Risotto
            "cream_puff" to 1,
            "gentle_breeze" to 1,
            "butter_slide" to 1,
            "alfredo_wave" to 1,
            "creamy_restoration" to 22,
            "ricotta_rain" to 28,
            "whipped_fury" to 36,
            "heavy_cream_crash" to 46,
            "mascarpone_mist" to 56
        ),

        // Arancini Line
        40 to listOf( // Arancinino
            "ember_toss" to 1,
            "flour_puff" to 4,
            "flame_saute" to 8,
            "carb_load" to 12,
            "searing_sizzle" to 17
        ),
        41 to listOf( // Arancini
            "ember_toss" to 1,
            "flour_puff" to 1,
            "flame_saute" to 1,
            "carb_load" to 1,
            "searing_sizzle" to 24,
            "oven_blast" to 30,
            "protect" to 36,
            "brick_oven_burst" to 44,
            "flambee" to 56
        ),

        // Ramen Line
        42 to listOf( // Ramenling
            "flour_puff" to 1,
            "gentle_breeze" to 4,
            "dough_punch" to 8,
            "steam_vent" to 13,
            "noodle_wrap" to 18
        ),
        43 to listOf( // Ramenator
            "flour_puff" to 1,
            "gentle_breeze" to 1,
            "dough_punch" to 1,
            "steam_vent" to 1,
            "noodle_wrap" to 26,
            "kitchen_gust" to 32,
            "pasta_storm" to 40,
            "tornado_twist" to 50,
            "al_dente_strike" to 62
        ),

        // Udon Line
        44 to listOf( // Udonling
            "flour_puff" to 1,
            "frost_bite" to 4,
            "dough_punch" to 8,
            "gelato_glide" to 13,
            "carb_load" to 18
        ),
        45 to listOf( // Udontitan
            "flour_puff" to 1,
            "frost_bite" to 1,
            "dough_punch" to 1,
            "gelato_glide" to 1,
            "freezer_burn" to 28,
            "icy_glaze" to 34,
            "granita_storm" to 42,
            "pasta_storm" to 52,
            "absolute_zero" to 64
        ),

        // Soba
        46 to listOf( // Sobaken (no evolution)
            "flour_puff" to 1,
            "basil_breeze" to 1,
            "dough_punch" to 8,
            "oregano_aroma" to 14,
            "wheat_whip" to 20,
            "pesto_blast" to 28,
            "rosemary_rush" to 36,
            "thyme_warp" to 46,
            "cilantro_cyclone" to 58
        ),

        // ==================== BAKED FAMILY (047-054) ====================

        // Lasagna Line
        47 to listOf( // Lasagnino
            "cheese_throw" to 1,
            "flour_puff" to 4,
            "string_pull" to 8,
            "pecorino_shield" to 13,
            "melted_splash" to 18,
            "protect" to 24
        ),
        48 to listOf( // Lasagna
            "cheese_throw" to 1,
            "flour_puff" to 1,
            "string_pull" to 1,
            "pecorino_shield" to 1,
            "melted_splash" to 30,
            "fondue_wave" to 36,
            "aged_assault" to 44,
            "cheese_wheel" to 54,
            "parmigiano_crash" to 66
        ),

        // Cannelloni Line
        49 to listOf( // Cannellini
            "flour_puff" to 1,
            "meatball_toss" to 5,
            "dough_punch" to 9,
            "carb_load" to 14,
            "rolling_pin" to 19,
            "protein_punch" to 24
        ),
        50 to listOf( // Cannelloni
            "flour_puff" to 1,
            "meatball_toss" to 1,
            "dough_punch" to 1,
            "carb_load" to 1,
            "rolling_pin" to 28,
            "sausage_slap" to 34,
            "prosciutto_slash" to 42,
            "bacon_blast" to 52,
            "feast_frenzy" to 64
        ),

        // Manicotti Line
        51 to listOf( // Manicottino
            "cheese_throw" to 1,
            "flour_puff" to 4,
            "string_pull" to 8,
            "cream_puff" to 12,
            "pecorino_shield" to 17,
            "melted_splash" to 22
        ),
        52 to listOf( // Manicotti
            "cheese_throw" to 1,
            "flour_puff" to 1,
            "string_pull" to 1,
            "cream_puff" to 1,
            "alfredo_wave" to 30,
            "fondue_wave" to 36,
            "ricotta_rain" to 44,
            "aged_assault" to 54,
            "parmigiano_crash" to 66
        ),

        // Pastitsio Line
        53 to listOf( // Pastitsino
            "flour_puff" to 1,
            "cream_puff" to 5,
            "dough_punch" to 9,
            "butter_slide" to 14,
            "alfredo_wave" to 20,
            "carb_load" to 26
        ),
        54 to listOf( // Pastitsio
            "flour_puff" to 1,
            "cream_puff" to 1,
            "dough_punch" to 1,
            "butter_slide" to 1,
            "alfredo_wave" to 32,
            "creamy_restoration" to 38,
            "pasta_storm" to 46,
            "ricotta_rain" to 56,
            "heavy_cream_crash" to 68
        ),

        // ==================== SPIRAL FAMILY (055-062) ====================

        // Fusilli Line
        55 to listOf( // Fusillino
            "flour_puff" to 1,
            "static_shock" to 4,
            "dough_punch" to 8,
            "carb_load" to 12,
            "fork_lightning" to 16
        ),
        56 to listOf( // Fusilli
            "flour_puff" to 1,
            "static_shock" to 1,
            "dough_punch" to 1,
            "carb_load" to 1,
            "fork_lightning" to 20,
            "wheat_whip" to 26,
            "power_surge" to 34,
            "voltage_rush" to 44,
            "thunder_strike" to 56
        ),

        // Rotini Line
        57 to listOf( // Rotinino
            "flour_puff" to 1,
            "mind_meld" to 4,
            "dough_punch" to 8,
            "carb_load" to 12,
            "recipe_recall" to 17
        ),
        58 to listOf( // Rotini
            "flour_puff" to 1,
            "mind_meld" to 1,
            "dough_punch" to 1,
            "carb_load" to 1,
            "recipe_recall" to 22,
            "psychic_stir" to 28,
            "culinary_confusion" to 36,
            "telekinetic_toss" to 46,
            "future_flavor" to 58
        ),

        // Cavatappi Line
        59 to listOf( // Cavatappino
            "flour_puff" to 1,
            "utensil_strike" to 5,
            "dough_punch" to 9,
            "carb_load" to 13,
            "fork_stab" to 18
        ),
        60 to listOf( // Cavatappi
            "flour_puff" to 1,
            "utensil_strike" to 1,
            "dough_punch" to 1,
            "carb_load" to 1,
            "fork_stab" to 24,
            "knife_slash" to 30,
            "iron_defense" to 38,
            "pan_slam" to 48,
            "colander_crush" to 60
        ),

        // Gemelli Line
        61 to listOf( // Gemellino
            "flour_puff" to 1,
            "mind_meld" to 5,
            "dough_punch" to 9,
            "calm_mind" to 14,
            "recipe_recall" to 18
        ),
        62 to listOf( // Gemelli
            "flour_puff" to 1,
            "mind_meld" to 1,
            "dough_punch" to 1,
            "calm_mind" to 1,
            "recipe_recall" to 26,
            "psychic_stir" to 32,
            "culinary_confusion" to 40,
            "telekinetic_toss" to 50,
            "future_flavor" to 62
        ),

        // ==================== RIDGED FAMILY (063-066) ====================

        // Rigatoni Line
        63 to listOf( // Rigatino
            "flour_puff" to 1,
            "utensil_strike" to 5,
            "dough_punch" to 9,
            "carb_load" to 14,
            "noodle_wrap" to 19
        ),
        64 to listOf( // Rigatoni
            "flour_puff" to 1,
            "utensil_strike" to 1,
            "dough_punch" to 1,
            "carb_load" to 1,
            "noodle_wrap" to 26,
            "fork_stab" to 32,
            "iron_defense" to 40,
            "knife_slash" to 50,
            "colander_crush" to 62
        ),

        // Paccheri Line
        65 to listOf( // Paccherino
            "flour_puff" to 1,
            "gentle_breeze" to 4,
            "dough_punch" to 8,
            "steam_vent" to 13,
            "noodle_wrap" to 18,
            "protect" to 24
        ),
        66 to listOf( // Paccheri
            "flour_puff" to 1,
            "gentle_breeze" to 1,
            "dough_punch" to 1,
            "steam_vent" to 1,
            "noodle_wrap" to 28,
            "kitchen_gust" to 34,
            "pasta_storm" to 42,
            "tornado_twist" to 52,
            "al_dente_strike" to 64
        ),

        // ==================== SHEET FAMILY (067-070) ====================

        // Lasagnette Line
        67 to listOf( // Lasagnettino
            "flour_puff" to 1,
            "gentle_breeze" to 4,
            "dough_punch" to 8,
            "aroma_draft" to 13,
            "tailwind" to 17
        ),
        68 to listOf( // Lasagnette
            "flour_puff" to 1,
            "gentle_breeze" to 1,
            "dough_punch" to 1,
            "aroma_draft" to 1,
            "tailwind" to 22,
            "kitchen_gust" to 28,
            "aerial_slice" to 36,
            "pasta_storm" to 46,
            "tornado_twist" to 58
        ),

        // Mafaldine Line
        69 to listOf( // Mafaldino
            "flour_puff" to 1,
            "gleaming_garnish" to 4,
            "dough_punch" to 8,
            "golden_glaze" to 13,
            "radiant_recipe" to 18,
            "brilliant_bite" to 24
        ),
        70 to listOf( // Mafaldine
            "flour_puff" to 1,
            "gleaming_garnish" to 1,
            "dough_punch" to 1,
            "golden_glaze" to 1,
            "radiant_recipe" to 30,
            "brilliant_bite" to 36,
            "luminous_lemon" to 44,
            "purifying_flame" to 54,
            "solar_simmer" to 66
        ),

        // ==================== SAUCE PASTAMON (071-085) ====================

        // Tomato Line
        71 to listOf( // Pomodorino
            "tomato_toss" to 1,
            "ember_toss" to 4,
            "marinara_splash" to 8,
            "vine_whip" to 12,
            "acidic_spray" to 16
        ),
        72 to listOf( // Marinara
            "tomato_toss" to 1,
            "ember_toss" to 1,
            "marinara_splash" to 1,
            "vine_whip" to 1,
            "sun_dried_strike" to 20,
            "pomodoro_pulse" to 26,
            "flame_saute" to 34,
            "salsa_surge" to 44,
            "ketchup_cannon" to 56
        ),

        // Bolognese Line
        73 to listOf( // Bolognino
            "tomato_toss" to 1,
            "meatball_toss" to 4,
            "marinara_splash" to 8,
            "sausage_slap" to 13,
            "protein_punch" to 18
        ),
        74 to listOf( // Bolognese
            "tomato_toss" to 1,
            "meatball_toss" to 1,
            "marinara_splash" to 1,
            "sausage_slap" to 1,
            "prosciutto_slash" to 26,
            "bacon_blast" to 32,
            "bolognese_bomb" to 40,
            "carnivore_crunch" to 50,
            "feast_frenzy" to 62
        ),

        // Pesto Line
        75 to listOf( // Pestino
            "basil_breeze" to 1,
            "gentle_breeze" to 4,
            "pesto_blast" to 8,
            "oregano_aroma" to 13,
            "rosemary_rush" to 18
        ),
        76 to listOf( // Pesto
            "basil_breeze" to 1,
            "gentle_breeze" to 1,
            "pesto_blast" to 1,
            "oregano_aroma" to 1,
            "rosemary_rush" to 24,
            "sage_strike" to 30,
            "thyme_warp" to 38,
            "parsley_purge" to 48,
            "cilantro_cyclone" to 60
        ),

        // Alfredo Line
        77 to listOf( // Alfredino
            "cream_puff" to 1,
            "cheese_throw" to 4,
            "alfredo_wave" to 8,
            "butter_slide" to 13,
            "mascarpone_mist" to 18,
            "creamy_restoration" to 24
        ),
        78 to listOf( // Alfredo
            "cream_puff" to 1,
            "cheese_throw" to 1,
            "alfredo_wave" to 1,
            "butter_slide" to 1,
            "mascarpone_mist" to 28,
            "whipped_fury" to 34,
            "ricotta_rain" to 42,
            "fondue_wave" to 52,
            "heavy_cream_crash" to 64
        ),

        // Carbonara Line
        79 to listOf( // Carbonino
            "cream_puff" to 1,
            "meatball_toss" to 4,
            "bacon_blast" to 8,
            "sausage_slap" to 13,
            "butter_slide" to 18,
            "protein_punch" to 24
        ),
        80 to listOf( // Carbonara
            "cream_puff" to 1,
            "meatball_toss" to 1,
            "bacon_blast" to 1,
            "sausage_slap" to 1,
            "prosciutto_slash" to 30,
            "alfredo_wave" to 36,
            "carnivore_crunch" to 44,
            "feast_frenzy" to 54,
            "heavy_cream_crash" to 66
        ),

        // Arrabiata (no evolution)
        81 to listOf( // Arrabiata
            "tomato_toss" to 1,
            "ember_toss" to 1,
            "marinara_splash" to 8,
            "flame_saute" to 14,
            "acidic_spray" to 20,
            "searing_sizzle" to 28,
            "oven_blast" to 36,
            "pomodoro_pulse" to 46,
            "brick_oven_burst" to 58,
            "flambee" to 72
        ),

        // Amatriciana (no evolution)
        82 to listOf( // Amatriciana
            "tomato_toss" to 1,
            "meatball_toss" to 1,
            "marinara_splash" to 8,
            "sausage_slap" to 14,
            "acidic_spray" to 20,
            "prosciutto_slash" to 28,
            "bacon_blast" to 36,
            "bolognese_bomb" to 46,
            "feast_frenzy" to 58
        ),

        // Caciopepe (no evolution)
        83 to listOf( // Caciopepe
            "cheese_throw" to 1,
            "shadow_bite" to 1,
            "string_pull" to 8,
            "dark_temptation" to 14,
            "pecorino_shield" to 20,
            "melted_splash" to 28,
            "nero_splash" to 36,
            "fondue_wave" to 46,
            "midnight_munch" to 58,
            "parmigiano_crash" to 72
        ),

        // Aglioolio (no evolution)
        84 to listOf( // Aglioolio
            "basil_breeze" to 1,
            "ember_toss" to 1,
            "oregano_aroma" to 8,
            "flame_saute" to 14,
            "pesto_blast" to 20,
            "searing_sizzle" to 28,
            "oven_blast" to 36,
            "thyme_warp" to 46,
            "brick_oven_burst" to 58
        ),

        // Puttanesca (no evolution)
        85 to listOf( // Puttanesca
            "tomato_toss" to 1,
            "shadow_bite" to 1,
            "marinara_splash" to 8,
            "dark_temptation" to 14,
            "acidic_spray" to 20,
            "nero_splash" to 28,
            "sinister_seasoning" to 36,
            "pomodoro_pulse" to 46,
            "midnight_munch" to 58,
            "black_pepper_blast" to 72
        ),

        // ==================== DESSERT PASTAMON (086-095) ====================

        // Cannoli Line
        86 to listOf( // Cannolino
            "cream_puff" to 1,
            "gleaming_garnish" to 4,
            "butter_slide" to 8,
            "alfredo_wave" to 13,
            "golden_glaze" to 18
        ),
        87 to listOf( // Cannoli
            "cream_puff" to 1,
            "gleaming_garnish" to 1,
            "butter_slide" to 1,
            "alfredo_wave" to 1,
            "golden_glaze" to 26,
            "creamy_restoration" to 32,
            "ricotta_rain" to 40,
            "radiant_recipe" to 50,
            "heavy_cream_crash" to 62
        ),

        // Tiramisu Line
        88 to listOf( // Tiramisino
            "cream_puff" to 1,
            "shadow_bite" to 4,
            "dark_temptation" to 8,
            "alfredo_wave" to 13,
            "mascarpone_mist" to 18,
            "nero_splash" to 24
        ),
        89 to listOf( // Tiramisu
            "cream_puff" to 1,
            "shadow_bite" to 1,
            "dark_temptation" to 1,
            "alfredo_wave" to 1,
            "mascarpone_mist" to 30,
            "midnight_munch" to 36,
            "sinister_seasoning" to 44,
            "ricotta_rain" to 54,
            "umbral_appetite" to 66
        ),

        // Panna Cotta Line
        90 to listOf( // Pannacottino
            "cream_puff" to 1,
            "gleaming_garnish" to 4,
            "alfredo_wave" to 8,
            "golden_glaze" to 13,
            "radiant_recipe" to 18
        ),
        91 to listOf( // Pannacotta
            "cream_puff" to 1,
            "gleaming_garnish" to 1,
            "alfredo_wave" to 1,
            "golden_glaze" to 1,
            "radiant_recipe" to 28,
            "creamy_restoration" to 34,
            "brilliant_bite" to 42,
            "purifying_flame" to 52,
            "solar_simmer" to 64
        ),

        // Gelato Line
        92 to listOf( // Gelatino
            "cream_puff" to 1,
            "frost_bite" to 4,
            "alfredo_wave" to 8,
            "gelato_glide" to 13,
            "freezer_burn" to 18
        ),
        93 to listOf( // Gelato
            "cream_puff" to 1,
            "frost_bite" to 1,
            "alfredo_wave" to 1,
            "gelato_glide" to 1,
            "freezer_burn" to 24,
            "icy_glaze" to 30,
            "granita_storm" to 38,
            "creamy_restoration" to 48,
            "absolute_zero" to 60
        ),

        // Sfogliatella Line
        94 to listOf( // Sfogliatellino
            "cream_puff" to 1,
            "ember_toss" to 4,
            "flame_saute" to 8,
            "butter_slide" to 13,
            "searing_sizzle" to 18,
            "protect" to 24
        ),
        95 to listOf( // Sfogliatella
            "cream_puff" to 1,
            "ember_toss" to 1,
            "flame_saute" to 1,
            "butter_slide" to 1,
            "searing_sizzle" to 32,
            "oven_blast" to 38,
            "iron_defense" to 46,
            "brick_oven_burst" to 56,
            "flambee" to 68
        ),

        // ==================== LEGENDARY PASTAMON (096-105) ====================

        // Primo Trio (Legendary Trio)
        96 to listOf( // Primavera
            "basil_breeze" to 1,
            "gleaming_garnish" to 1,
            "vine_whip" to 1,
            "oregano_aroma" to 50,
            "golden_glaze" to 55,
            "pesto_blast" to 60,
            "radiant_recipe" to 65,
            "purifying_flame" to 70,
            "cilantro_cyclone" to 80,
            "solar_simmer" to 90
        ),
        97 to listOf( // Estivora
            "tomato_toss" to 1,
            "ember_toss" to 1,
            "flame_saute" to 1,
            "marinara_splash" to 50,
            "acidic_spray" to 55,
            "searing_sizzle" to 60,
            "oven_blast" to 65,
            "pomodoro_pulse" to 70,
            "brick_oven_burst" to 80,
            "flambee" to 90
        ),
        98 to listOf( // Autunnora
            "flour_puff" to 1,
            "mind_meld" to 1,
            "dough_punch" to 1,
            "carb_load" to 50,
            "recipe_recall" to 55,
            "wheat_whip" to 60,
            "psychic_stir" to 65,
            "pasta_storm" to 70,
            "future_flavor" to 80,
            "artisan_craft" to 90
        ),

        // Secondo Duo (Legendary Duo)
        99 to listOf( // Formagius
            "cheese_throw" to 1,
            "mind_meld" to 1,
            "string_pull" to 1,
            "pecorino_shield" to 50,
            "recipe_recall" to 55,
            "fondue_wave" to 60,
            "psychic_stir" to 65,
            "aged_assault" to 70,
            "future_flavor" to 80,
            "parmigiano_crash" to 90
        ),
        100 to listOf( // Carnivorus
            "meatball_toss" to 1,
            "shadow_bite" to 1,
            "sausage_slap" to 1,
            "protein_punch" to 50,
            "dark_temptation" to 55,
            "prosciutto_slash" to 60,
            "midnight_munch" to 65,
            "bacon_blast" to 70,
            "umbral_appetite" to 80,
            "feast_frenzy" to 90
        ),

        // Regional Legends
        101 to listOf( // Napolitano
            "tomato_toss" to 1,
            "gleaming_garnish" to 1,
            "marinara_splash" to 1,
            "sun_dried_strike" to 50,
            "golden_glaze" to 55,
            "pomodoro_pulse" to 60,
            "radiant_recipe" to 65,
            "salsa_surge" to 70,
            "purifying_flame" to 80,
            "solar_simmer" to 90
        ),
        102 to listOf( // Bolognarus
            "meatball_toss" to 1,
            "utensil_strike" to 1,
            "sausage_slap" to 1,
            "protein_punch" to 50,
            "fork_stab" to 55,
            "prosciutto_slash" to 60,
            "iron_defense" to 65,
            "bolognese_bomb" to 70,
            "pan_slam" to 80,
            "colander_crush" to 90
        ),
        103 to listOf( // Sicilianus
            "flour_puff" to 1,
            "ember_toss" to 1,
            "flame_saute" to 1,
            "carb_load" to 50,
            "searing_sizzle" to 55,
            "wheat_whip" to 60,
            "oven_blast" to 65,
            "pasta_storm" to 70,
            "brick_oven_burst" to 80,
            "flambee" to 90
        ),

        // Creation Trio
        104 to listOf( // Pastagenesis
            "flour_puff" to 1,
            "gleaming_garnish" to 1,
            "carb_load" to 1,
            "wheat_whip" to 50,
            "golden_glaze" to 55,
            "pasta_storm" to 60,
            "radiant_recipe" to 65,
            "gluten_slam" to 70,
            "purifying_flame" to 80,
            "artisan_craft" to 90
        ),
        105 to listOf( // Saucethulhu
            "tomato_toss" to 1,
            "shadow_bite" to 1,
            "marinara_splash" to 1,
            "dark_temptation" to 50,
            "acidic_spray" to 55,
            "nero_splash" to 60,
            "sinister_seasoning" to 65,
            "pomodoro_pulse" to 70,
            "midnight_munch" to 80,
            "black_pepper_blast" to 90
        ),

        // ==================== MYTHICAL PASTAMON (106-108) ====================

        106 to listOf( // Nonnamia
            "flour_puff" to 1,
            "mind_meld" to 1,
            "creamy_restoration" to 1,
            "carb_load" to 50,
            "recipe_recall" to 55,
            "herbal_harmony" to 60,
            "psychic_stir" to 65,
            "pasta_storm" to 70,
            "future_flavor" to 80,
            "artisan_craft" to 90
        ),
        107 to listOf( // Dolcevita
            "cream_puff" to 1,
            "gleaming_garnish" to 1,
            "golden_glaze" to 1,
            "creamy_restoration" to 50,
            "radiant_recipe" to 55,
            "alfredo_wave" to 60,
            "brilliant_bite" to 65,
            "ricotta_rain" to 70,
            "purifying_flame" to 80,
            "solar_simmer" to 90
        ),
        108 to listOf( // Ultimapasta
            "flour_puff" to 1,
            "utensil_strike" to 1,
            "carb_load" to 1,
            "wheat_whip" to 50,
            "fork_stab" to 55,
            "pasta_storm" to 60,
            "iron_defense" to 65,
            "gluten_slam" to 70,
            "pan_slam" to 80,
            "artisan_craft" to 90
        )
    )

    /**
     * Returns the full learnset for a given species.
     * @param speciesId The Pastadex number of the species
     * @return List of pairs containing (moveId, level) sorted by level
     */
    fun getLearnset(speciesId: Int): List<Pair<String, Int>> {
        return learnsets[speciesId] ?: emptyList()
    }

    /**
     * Returns all moves a species can learn up to and including the given level.
     * @param speciesId The Pastadex number of the species
     * @param level The maximum level to consider
     * @return List of move IDs the species knows at this level
     */
    fun getMovesAtLevel(speciesId: Int, level: Int): List<String> {
        return getLearnset(speciesId)
            .filter { it.second <= level }
            .map { it.first }
    }

    /**
     * Returns the starting moves for a species (moves learned at level 5 or below, max 4).
     * Used when creating new Pastamon instances.
     * @param speciesId The Pastadex number of the species
     * @return List of up to 4 move IDs for the starting moveset
     */
    fun getStarterMoves(speciesId: Int): List<String> {
        return getMovesAtLevel(speciesId, 5).takeLast(4)
    }

    /**
     * Returns the next move the species will learn after the current level.
     * @param speciesId The Pastadex number of the species
     * @param currentLevel The current level of the Pastamon
     * @return Pair of (moveId, level) for the next move, or null if no more moves to learn
     */
    fun getNextMoveToLearn(speciesId: Int, currentLevel: Int): Pair<String, Int>? {
        return getLearnset(speciesId)
            .filter { it.second > currentLevel }
            .minByOrNull { it.second }
    }

    /**
     * Returns all moves learned at exactly the specified level.
     * @param speciesId The Pastadex number of the species
     * @param level The exact level to check
     * @return List of move IDs learned at this exact level
     */
    fun getMovesLearnedAtLevel(speciesId: Int, level: Int): List<String> {
        return getLearnset(speciesId)
            .filter { it.second == level }
            .map { it.first }
    }

    /**
     * Checks if a species can learn a specific move via leveling.
     * @param speciesId The Pastadex number of the species
     * @param moveId The ID of the move to check
     * @return true if the species can learn this move by leveling up
     */
    fun canLearnMove(speciesId: Int, moveId: String): Boolean {
        return getLearnset(speciesId).any { it.first == moveId }
    }

    /**
     * Returns the level at which a species learns a specific move.
     * @param speciesId The Pastadex number of the species
     * @param moveId The ID of the move
     * @return The level at which the move is learned, or null if it cannot be learned
     */
    fun getLevelForMove(speciesId: Int, moveId: String): Int? {
        return getLearnset(speciesId).find { it.first == moveId }?.second
    }

    /**
     * Returns the recommended moveset for a species at a given level.
     * Selects the 4 most recently learned moves.
     * @param speciesId The Pastadex number of the species
     * @param level The current level
     * @return List of up to 4 move IDs for the recommended moveset
     */
    fun getRecommendedMoveset(speciesId: Int, level: Int): List<String> {
        return getLearnset(speciesId)
            .filter { it.second <= level }
            .sortedByDescending { it.second }
            .take(4)
            .map { it.first }
    }
}
