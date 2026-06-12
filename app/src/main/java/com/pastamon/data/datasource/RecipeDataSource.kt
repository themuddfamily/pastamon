package com.pastamon.data.datasource

import com.pastamon.domain.model.battle.Stat
import com.pastamon.domain.model.cooking.*

/**
 * Data source containing all available recipes and ingredients in the game.
 */
object RecipeDataSource {

    // ==================== INGREDIENTS ====================

    /**
     * All available ingredients organized by category.
     */
    val allIngredients: Map<String, Ingredient> = listOf(
        // === PASTA TYPES ===
        Ingredient("spaghetti", "Spaghetti", IngredientCategory.PASTA, Rarity.COMMON, "Balanced stat boost"),
        Ingredient("penne", "Penne", IngredientCategory.PASTA, Rarity.COMMON, "Attack boost affinity"),
        Ingredient("rigatoni", "Rigatoni", IngredientCategory.PASTA, Rarity.COMMON, "Defense boost affinity"),
        Ingredient("fusilli", "Fusilli", IngredientCategory.PASTA, Rarity.COMMON, "Speed boost affinity"),
        Ingredient("farfalle", "Farfalle", IngredientCategory.PASTA, Rarity.UNCOMMON, "Special attack affinity"),
        Ingredient("trofie", "Trofie", IngredientCategory.PASTA, Rarity.UNCOMMON, "Herb synergy"),
        Ingredient("orecchiette", "Orecchiette", IngredientCategory.PASTA, Rarity.UNCOMMON, "Vegetable synergy"),
        Ingredient("linguine", "Linguine", IngredientCategory.PASTA, Rarity.COMMON, "Seafood synergy"),
        Ingredient("tagliatelle", "Tagliatelle", IngredientCategory.PASTA, Rarity.UNCOMMON, "Meat synergy"),
        Ingredient("pappardelle", "Pappardelle", IngredientCategory.PASTA, Rarity.RARE, "Rich sauce synergy"),
        Ingredient("bucatini", "Bucatini", IngredientCategory.PASTA, Rarity.UNCOMMON, "Sauce absorption"),
        Ingredient("lasagna_sheets", "Lasagna Sheets", IngredientCategory.PASTA, Rarity.RARE, "Layered effects"),
        Ingredient("ravioli", "Ravioli", IngredientCategory.PASTA, Rarity.RARE, "Filling bonus"),
        Ingredient("tortellini", "Tortellini", IngredientCategory.PASTA, Rarity.RARE, "Broth synergy"),
        Ingredient("gnocchi", "Gnocchi", IngredientCategory.PASTA, Rarity.UNCOMMON, "Potato power"),
        Ingredient("paccheri", "Paccheri", IngredientCategory.PASTA, Rarity.RARE, "Maximum sauce hold"),
        Ingredient("angel_hair", "Angel Hair", IngredientCategory.PASTA, Rarity.UNCOMMON, "Quick cooking speed boost"),
        Ingredient("ziti", "Ziti", IngredientCategory.PASTA, Rarity.COMMON, "Baked dish affinity"),
        Ingredient("golden_pasta", "Golden Pasta", IngredientCategory.PASTA, Rarity.LEGENDARY, "All stat affinity"),

        // === SAUCES ===
        Ingredient("tomato", "San Marzano Tomatoes", IngredientCategory.SAUCE, Rarity.COMMON, "Fire resistance"),
        Ingredient("cream", "Heavy Cream", IngredientCategory.SAUCE, Rarity.COMMON, "HP restoration"),
        Ingredient("olive_oil", "Extra Virgin Olive Oil", IngredientCategory.SAUCE, Rarity.COMMON, "Speed boost"),
        Ingredient("butter", "Aged Butter", IngredientCategory.SAUCE, Rarity.UNCOMMON, "Smooth stat transitions"),
        Ingredient("white_wine", "White Wine", IngredientCategory.SAUCE, Rarity.UNCOMMON, "Cleansing effect"),
        Ingredient("red_wine", "Red Wine", IngredientCategory.SAUCE, Rarity.UNCOMMON, "Rich flavor boost"),
        Ingredient("pesto_base", "Fresh Pesto", IngredientCategory.SAUCE, Rarity.RARE, "Herb power amplifier"),
        Ingredient("truffle_oil", "Truffle Oil", IngredientCategory.SAUCE, Rarity.LEGENDARY, "Luxurious stat boost"),

        // === PROTEINS ===
        Ingredient("guanciale", "Guanciale", IngredientCategory.PROTEIN, Rarity.UNCOMMON, "Attack power"),
        Ingredient("pancetta", "Pancetta", IngredientCategory.PROTEIN, Rarity.COMMON, "Defense power"),
        Ingredient("prosciutto", "Prosciutto di Parma", IngredientCategory.PROTEIN, Rarity.RARE, "Speed power"),
        Ingredient("egg", "Farm Fresh Egg", IngredientCategory.PROTEIN, Rarity.COMMON, "Binding power"),
        Ingredient("shrimp", "Mediterranean Shrimp", IngredientCategory.PROTEIN, Rarity.UNCOMMON, "Water affinity"),
        Ingredient("clams", "Fresh Clams", IngredientCategory.PROTEIN, Rarity.UNCOMMON, "Sea power"),
        Ingredient("mussels", "Black Mussels", IngredientCategory.PROTEIN, Rarity.UNCOMMON, "Shell defense"),
        Ingredient("calamari", "Tender Calamari", IngredientCategory.PROTEIN, Rarity.RARE, "Ink special"),
        Ingredient("lobster", "Whole Lobster", IngredientCategory.PROTEIN, Rarity.LEGENDARY, "Premium protein"),
        Ingredient("chicken", "Free-Range Chicken", IngredientCategory.PROTEIN, Rarity.COMMON, "Reliable protein"),
        Ingredient("beef", "Wagyu Beef", IngredientCategory.PROTEIN, Rarity.RARE, "Power protein"),
        Ingredient("sausage", "Italian Sausage", IngredientCategory.PROTEIN, Rarity.COMMON, "Spiced protein"),
        Ingredient("anchovies", "Sicilian Anchovies", IngredientCategory.PROTEIN, Rarity.UNCOMMON, "Umami boost"),
        Ingredient("nduja", "'Nduja", IngredientCategory.PROTEIN, Rarity.RARE, "Spicy spread power"),

        // === CHEESES ===
        Ingredient("pecorino", "Pecorino Romano", IngredientCategory.CHEESE, Rarity.UNCOMMON, "Sharp defense"),
        Ingredient("parmigiano", "Parmigiano Reggiano", IngredientCategory.CHEESE, Rarity.RARE, "King of cheese power"),
        Ingredient("mozzarella", "Buffalo Mozzarella", IngredientCategory.CHEESE, Rarity.UNCOMMON, "Stretch defense"),
        Ingredient("ricotta", "Fresh Ricotta", IngredientCategory.CHEESE, Rarity.COMMON, "Soft recovery"),
        Ingredient("gorgonzola", "Gorgonzola Dolce", IngredientCategory.CHEESE, Rarity.RARE, "Bold flavor attack"),
        Ingredient("burrata", "Creamy Burrata", IngredientCategory.CHEESE, Rarity.RARE, "Luxurious heal"),
        Ingredient("fontina", "Fontina", IngredientCategory.CHEESE, Rarity.UNCOMMON, "Melting synergy"),
        Ingredient("taleggio", "Taleggio", IngredientCategory.CHEESE, Rarity.UNCOMMON, "Pungent power"),
        Ingredient("mascarpone", "Mascarpone", IngredientCategory.CHEESE, Rarity.UNCOMMON, "Creamy smoothness"),
        Ingredient("provolone", "Aged Provolone", IngredientCategory.CHEESE, Rarity.UNCOMMON, "Aged power"),
        Ingredient("blessed_cheese", "Blessed Cheese", IngredientCategory.CHEESE, Rarity.LEGENDARY, "Divine protection"),

        // === HERBS ===
        Ingredient("basil", "Fresh Basil", IngredientCategory.HERBS, Rarity.COMMON, "Herb attack boost"),
        Ingredient("parsley", "Italian Parsley", IngredientCategory.HERBS, Rarity.COMMON, "Fresh cleanse"),
        Ingredient("oregano", "Wild Oregano", IngredientCategory.HERBS, Rarity.COMMON, "Mediterranean power"),
        Ingredient("rosemary", "Tuscan Rosemary", IngredientCategory.HERBS, Rarity.UNCOMMON, "Aromatic defense"),
        Ingredient("sage", "Garden Sage", IngredientCategory.HERBS, Rarity.UNCOMMON, "Wisdom boost"),
        Ingredient("thyme", "Fresh Thyme", IngredientCategory.HERBS, Rarity.UNCOMMON, "Time manipulation"),
        Ingredient("mint", "Fresh Mint", IngredientCategory.HERBS, Rarity.UNCOMMON, "Cooling effect"),
        Ingredient("bay_leaf", "Bay Leaves", IngredientCategory.HERBS, Rarity.COMMON, "Slow infusion"),
        Ingredient("saffron", "Saffron Threads", IngredientCategory.HERBS, Rarity.LEGENDARY, "Golden power"),

        // === EXTRAS ===
        Ingredient("garlic", "Fresh Garlic", IngredientCategory.EXTRAS, Rarity.COMMON, "Vampire resistance"),
        Ingredient("black_pepper", "Black Pepper", IngredientCategory.EXTRAS, Rarity.COMMON, "Spice attack"),
        Ingredient("chili", "Calabrian Chili", IngredientCategory.EXTRAS, Rarity.UNCOMMON, "Fire attack"),
        Ingredient("pine_nuts", "Pine Nuts", IngredientCategory.EXTRAS, Rarity.UNCOMMON, "Nutty defense"),
        Ingredient("walnuts", "Fresh Walnuts", IngredientCategory.EXTRAS, Rarity.UNCOMMON, "Brain power"),
        Ingredient("capers", "Sicilian Capers", IngredientCategory.EXTRAS, Rarity.UNCOMMON, "Tangy surprise"),
        Ingredient("olives", "Kalamata Olives", IngredientCategory.EXTRAS, Rarity.UNCOMMON, "Mediterranean shield"),
        Ingredient("sun_dried_tomatoes", "Sun-Dried Tomatoes", IngredientCategory.EXTRAS, Rarity.UNCOMMON, "Concentrated power"),
        Ingredient("artichokes", "Roman Artichokes", IngredientCategory.EXTRAS, Rarity.RARE, "Heart defense"),
        Ingredient("mushrooms", "Porcini Mushrooms", IngredientCategory.EXTRAS, Rarity.RARE, "Earthy power"),
        Ingredient("truffles", "Black Truffles", IngredientCategory.EXTRAS, Rarity.LEGENDARY, "Ultimate umami"),
        Ingredient("zucchini", "Fresh Zucchini", IngredientCategory.EXTRAS, Rarity.COMMON, "Garden freshness"),
        Ingredient("eggplant", "Sicilian Eggplant", IngredientCategory.EXTRAS, Rarity.COMMON, "Purple power"),
        Ingredient("spinach", "Baby Spinach", IngredientCategory.EXTRAS, Rarity.COMMON, "Green strength"),
        Ingredient("lemon", "Amalfi Lemon", IngredientCategory.EXTRAS, Rarity.UNCOMMON, "Citrus zest"),
        Ingredient("breadcrumbs", "Toasted Breadcrumbs", IngredientCategory.EXTRAS, Rarity.COMMON, "Crunchy coating"),
        Ingredient("red_onion", "Tropea Onion", IngredientCategory.EXTRAS, Rarity.COMMON, "Sweet layers"),
        Ingredient("bell_pepper", "Roasted Bell Pepper", IngredientCategory.EXTRAS, Rarity.COMMON, "Colorful boost"),
        Ingredient("asparagus", "Fresh Asparagus", IngredientCategory.EXTRAS, Rarity.UNCOMMON, "Spring power"),
        Ingredient("peas", "Fresh Peas", IngredientCategory.EXTRAS, Rarity.COMMON, "Sweet green boost"),
        Ingredient("broccoli", "Broccoli Rabe", IngredientCategory.EXTRAS, Rarity.COMMON, "Bitter strength"),
        Ingredient("fennel", "Fresh Fennel", IngredientCategory.EXTRAS, Rarity.UNCOMMON, "Anise power"),
        Ingredient("nonnas_blessing", "Nonna's Blessing", IngredientCategory.EXTRAS, Rarity.LEGENDARY, "Secret family power")
    ).associateBy { it.id }

    // ==================== RECIPES ====================

    /**
     * All available recipes in the game.
     */
    val allRecipes: Map<String, Recipe> = listOf(
        // === CLASSIC RECIPES ===
        Recipe(
            id = "cacio_e_pepe",
            name = "Cacio e Pepe",
            basePasta = "spaghetti",
            requiredIngredients = listOf("pecorino", "black_pepper"),
            optionalIngredients = listOf("butter", "parmigiano"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.DEFENSE to 1.3f, Stat.SPECIAL_DEFENSE to 1.2f),
                freshnessRestore = 0.15f,
                specialEffect = SpecialDishEffect.STATUS_IMMUNITY,
                duration = 3
            ),
            description = "The holy trinity of pasta: pasta, cheese, and pepper. Simple perfection."
        ),

        Recipe(
            id = "carbonara",
            name = "Carbonara",
            basePasta = "rigatoni",
            requiredIngredients = listOf("guanciale", "egg", "pecorino"),
            optionalIngredients = listOf("parmigiano", "black_pepper"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.ATTACK to 1.4f, Stat.SPECIAL_ATTACK to 1.15f),
                freshnessRestore = 0.2f,
                specialEffect = null,
                duration = 4
            ),
            description = "Rome's most beloved pasta. The silky egg and cheese sauce coats every strand."
        ),

        Recipe(
            id = "arrabbiata",
            name = "Penne all'Arrabbiata",
            basePasta = "penne",
            requiredIngredients = listOf("tomato", "chili", "garlic"),
            optionalIngredients = listOf("parsley", "pecorino", "olive_oil"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.ATTACK to 1.5f, Stat.DEFENSE to 0.8f),
                freshnessRestore = 0.1f,
                specialEffect = SpecialDishEffect.BURN_IMMUNITY,
                duration = 4
            ),
            description = "The angry pasta! Fiery chili brings the heat to this Roman classic."
        ),

        Recipe(
            id = "pesto_genovese",
            name = "Trofie al Pesto Genovese",
            basePasta = "trofie",
            requiredIngredients = listOf("basil", "pine_nuts", "pecorino"),
            optionalIngredients = listOf("parmigiano", "garlic", "olive_oil"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPECIAL_ATTACK to 1.35f, Stat.SPEED to 1.1f),
                freshnessRestore = 0.15f,
                specialEffect = SpecialDishEffect.HERB_POWER,
                duration = 4
            ),
            description = "Liguria's green gold. Fresh basil pounded with pine nuts and cheese."
        ),

        Recipe(
            id = "aglio_e_olio",
            name = "Spaghetti Aglio e Olio",
            basePasta = "spaghetti",
            requiredIngredients = listOf("garlic", "olive_oil", "chili"),
            optionalIngredients = listOf("parsley", "breadcrumbs", "anchovies"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPEED to 1.3f, Stat.ACCURACY to 1.1f),
                freshnessRestore = 0.1f,
                specialEffect = SpecialDishEffect.PRIORITY_BOOST,
                duration = 3
            ),
            description = "Midnight pasta. Simple, fast, and incredibly satisfying."
        ),

        Recipe(
            id = "nonnas_secret",
            name = "Nonna's Secret Recipe",
            basePasta = "golden_pasta",
            requiredIngredients = listOf("nonnas_blessing", "blessed_cheese", "saffron", "truffle_oil"),
            optionalIngredients = listOf("truffles", "lobster", "parmigiano"),
            baseEffect = DishEffect(
                statBoosts = mapOf(
                    Stat.ATTACK to 1.25f,
                    Stat.DEFENSE to 1.25f,
                    Stat.SPECIAL_ATTACK to 1.25f,
                    Stat.SPECIAL_DEFENSE to 1.25f,
                    Stat.SPEED to 1.25f
                ),
                freshnessRestore = 1.0f,
                specialEffect = SpecialDishEffect.STAT_AMPLIFIER,
                duration = 10
            ),
            description = "A legendary recipe passed down through generations. Its true ingredients remain a mystery."
        ),

        // === ADDITIONAL CLASSIC RECIPES ===
        Recipe(
            id = "amatriciana",
            name = "Bucatini all'Amatriciana",
            basePasta = "bucatini",
            requiredIngredients = listOf("guanciale", "tomato", "pecorino"),
            optionalIngredients = listOf("chili", "white_wine", "black_pepper"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.ATTACK to 1.35f, Stat.DEFENSE to 1.15f),
                freshnessRestore = 0.18f,
                specialEffect = SpecialDishEffect.FIRE_POWER,
                duration = 4
            ),
            description = "From the town of Amatrice, a perfect balance of savory guanciale and tangy tomato."
        ),

        Recipe(
            id = "bolognese",
            name = "Tagliatelle al Ragu",
            basePasta = "tagliatelle",
            requiredIngredients = listOf("beef", "tomato", "red_wine"),
            optionalIngredients = listOf("pancetta", "cream", "parmigiano", "bay_leaf"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.ATTACK to 1.45f, Stat.DEFENSE to 1.2f),
                freshnessRestore = 0.25f,
                specialEffect = SpecialDishEffect.ENDURE,
                duration = 5
            ),
            description = "The king of meat sauces. Hours of slow cooking create deep, rich flavors."
        ),

        Recipe(
            id = "alfredo",
            name = "Fettuccine Alfredo",
            basePasta = "tagliatelle",
            requiredIngredients = listOf("butter", "parmigiano"),
            optionalIngredients = listOf("cream", "chicken", "parsley"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPECIAL_DEFENSE to 1.35f, Stat.DEFENSE to 1.2f),
                freshnessRestore = 0.2f,
                specialEffect = SpecialDishEffect.PHYSICAL_RESIST,
                duration = 4
            ),
            description = "Silky butter and cheese sauce that coats every ribbon of pasta."
        ),

        Recipe(
            id = "puttanesca",
            name = "Spaghetti alla Puttanesca",
            basePasta = "spaghetti",
            requiredIngredients = listOf("tomato", "anchovies", "olives", "capers"),
            optionalIngredients = listOf("garlic", "chili", "oregano"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPECIAL_ATTACK to 1.3f, Stat.ATTACK to 1.2f),
                freshnessRestore = 0.12f,
                specialEffect = SpecialDishEffect.SUPER_EFFECTIVE_BOOST,
                duration = 4
            ),
            description = "Bold, briny, and unapologetic. A sauce with serious attitude."
        ),

        Recipe(
            id = "primavera",
            name = "Pasta Primavera",
            basePasta = "farfalle",
            requiredIngredients = listOf("zucchini", "bell_pepper", "asparagus"),
            optionalIngredients = listOf("peas", "cream", "parmigiano", "basil"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPEED to 1.25f, Stat.SPECIAL_ATTACK to 1.2f),
                freshnessRestore = 0.3f,
                specialEffect = SpecialDishEffect.REGENERATION,
                duration = 4
            ),
            description = "A celebration of spring vegetables in their peak freshness."
        ),

        // === SEAFOOD RECIPES ===
        Recipe(
            id = "vongole",
            name = "Spaghetti alle Vongole",
            basePasta = "linguine",
            requiredIngredients = listOf("clams", "white_wine", "garlic"),
            optionalIngredients = listOf("parsley", "chili", "olive_oil"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPECIAL_ATTACK to 1.35f, Stat.SPEED to 1.15f),
                freshnessRestore = 0.15f,
                specialEffect = SpecialDishEffect.WEATHER_IMMUNITY,
                duration = 4
            ),
            description = "The taste of the sea. Briny clams in a light wine and garlic sauce."
        ),

        Recipe(
            id = "frutti_di_mare",
            name = "Linguine ai Frutti di Mare",
            basePasta = "linguine",
            requiredIngredients = listOf("shrimp", "clams", "mussels", "tomato"),
            optionalIngredients = listOf("calamari", "white_wine", "garlic", "parsley"),
            baseEffect = DishEffect(
                statBoosts = mapOf(
                    Stat.SPECIAL_ATTACK to 1.4f,
                    Stat.SPECIAL_DEFENSE to 1.25f
                ),
                freshnessRestore = 0.2f,
                specialEffect = SpecialDishEffect.SPECIAL_RESIST,
                duration = 5
            ),
            description = "A seafood symphony. Every bite brings treasures from the Mediterranean."
        ),

        Recipe(
            id = "scampi",
            name = "Linguine agli Scampi",
            basePasta = "linguine",
            requiredIngredients = listOf("shrimp", "butter", "white_wine", "garlic"),
            optionalIngredients = listOf("lemon", "parsley", "chili"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPEED to 1.35f, Stat.SPECIAL_ATTACK to 1.2f),
                freshnessRestore = 0.15f,
                specialEffect = SpecialDishEffect.ACCURACY_LOCK,
                duration = 4
            ),
            description = "Succulent shrimp swimming in garlic butter. Pure elegance."
        ),

        Recipe(
            id = "nero_di_seppia",
            name = "Spaghetti al Nero di Seppia",
            basePasta = "spaghetti",
            requiredIngredients = listOf("calamari", "tomato", "white_wine"),
            optionalIngredients = listOf("garlic", "parsley", "chili"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.EVASION to 1.3f, Stat.SPECIAL_ATTACK to 1.25f),
                freshnessRestore = 0.12f,
                specialEffect = SpecialDishEffect.FLINCH_IMMUNITY,
                duration = 4
            ),
            description = "Jet black pasta colored with squid ink. Mysteriously delicious."
        ),

        Recipe(
            id = "lobster_pasta",
            name = "Paccheri all'Aragosta",
            basePasta = "paccheri",
            requiredIngredients = listOf("lobster", "tomato", "white_wine"),
            optionalIngredients = listOf("garlic", "parsley", "cream", "chili"),
            baseEffect = DishEffect(
                statBoosts = mapOf(
                    Stat.ATTACK to 1.4f,
                    Stat.SPECIAL_ATTACK to 1.4f
                ),
                freshnessRestore = 0.25f,
                specialEffect = SpecialDishEffect.CRIT_BOOST,
                duration = 5
            ),
            description = "Luxurious lobster atop wide tubes of pasta. Fit for royalty."
        ),

        // === BAKED RECIPES ===
        Recipe(
            id = "lasagna",
            name = "Lasagna alla Bolognese",
            basePasta = "lasagna_sheets",
            requiredIngredients = listOf("beef", "tomato", "mozzarella", "ricotta"),
            optionalIngredients = listOf("parmigiano", "egg", "cream"),
            baseEffect = DishEffect(
                statBoosts = mapOf(
                    Stat.DEFENSE to 1.45f,
                    Stat.SPECIAL_DEFENSE to 1.35f
                ),
                freshnessRestore = 0.3f,
                specialEffect = SpecialDishEffect.PHYSICAL_RESIST,
                duration = 6
            ),
            description = "Layer upon layer of pasta, meat, and cheese. A fortress of flavor."
        ),

        Recipe(
            id = "baked_ziti",
            name = "Baked Ziti",
            basePasta = "ziti",
            requiredIngredients = listOf("tomato", "mozzarella", "ricotta"),
            optionalIngredients = listOf("sausage", "parmigiano", "basil"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.DEFENSE to 1.35f, Stat.ATTACK to 1.2f),
                freshnessRestore = 0.25f,
                specialEffect = SpecialDishEffect.CHEESE_POWER,
                duration = 5
            ),
            description = "Comfort food at its finest. Bubbly cheese over tender pasta."
        ),

        Recipe(
            id = "cannelloni",
            name = "Cannelloni Ripieni",
            basePasta = "lasagna_sheets",
            requiredIngredients = listOf("ricotta", "spinach", "cream"),
            optionalIngredients = listOf("parmigiano", "beef", "tomato"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPECIAL_DEFENSE to 1.4f, Stat.DEFENSE to 1.2f),
                freshnessRestore = 0.22f,
                specialEffect = SpecialDishEffect.HEALING_BOOST,
                duration = 5
            ),
            description = "Tender tubes filled with ricotta and spinach, bathed in cream."
        ),

        // === FILLED PASTA RECIPES ===
        Recipe(
            id = "ravioli_burro_salvia",
            name = "Ravioli Burro e Salvia",
            basePasta = "ravioli",
            requiredIngredients = listOf("ricotta", "butter", "sage"),
            optionalIngredients = listOf("parmigiano", "spinach", "lemon"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPECIAL_ATTACK to 1.3f, Stat.SPECIAL_DEFENSE to 1.25f),
                freshnessRestore = 0.2f,
                specialEffect = SpecialDishEffect.PP_SAVER,
                duration = 4
            ),
            description = "Delicate pillows of filled pasta in a simple sage butter sauce."
        ),

        Recipe(
            id = "tortellini_brodo",
            name = "Tortellini in Brodo",
            basePasta = "tortellini",
            requiredIngredients = listOf("chicken", "parmigiano"),
            optionalIngredients = listOf("parsley", "black_pepper"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.DEFENSE to 1.2f, Stat.SPECIAL_DEFENSE to 1.2f),
                freshnessRestore = 0.35f,
                specialEffect = SpecialDishEffect.REGENERATION,
                duration = 5
            ),
            description = "Bologna's pride. Little navel-shaped pasta floating in golden broth."
        ),

        // === GNOCCHI RECIPES ===
        Recipe(
            id = "gnocchi_sorrentina",
            name = "Gnocchi alla Sorrentina",
            basePasta = "gnocchi",
            requiredIngredients = listOf("tomato", "mozzarella", "basil"),
            optionalIngredients = listOf("parmigiano", "garlic", "olive_oil"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.DEFENSE to 1.3f, Stat.ATTACK to 1.15f),
                freshnessRestore = 0.2f,
                specialEffect = SpecialDishEffect.CHEESE_POWER,
                duration = 4
            ),
            description = "Pillowy potato dumplings baked with tomato and melted mozzarella."
        ),

        Recipe(
            id = "gnocchi_gorgonzola",
            name = "Gnocchi al Gorgonzola",
            basePasta = "gnocchi",
            requiredIngredients = listOf("gorgonzola", "cream", "walnuts"),
            optionalIngredients = listOf("parmigiano", "spinach", "sage"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPECIAL_ATTACK to 1.35f, Stat.SPEED to 0.9f),
                freshnessRestore = 0.18f,
                specialEffect = SpecialDishEffect.SUPER_EFFECTIVE_BOOST,
                duration = 4
            ),
            description = "Rich, pungent blue cheese sauce coating soft potato pillows."
        ),

        // === REGIONAL SPECIALTIES ===
        Recipe(
            id = "orecchiette_cime",
            name = "Orecchiette con Cime di Rapa",
            basePasta = "orecchiette",
            requiredIngredients = listOf("broccoli", "anchovies", "garlic"),
            optionalIngredients = listOf("chili", "breadcrumbs", "olive_oil"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPEED to 1.25f, Stat.SPECIAL_DEFENSE to 1.2f),
                freshnessRestore = 0.2f,
                specialEffect = SpecialDishEffect.STATUS_IMMUNITY,
                duration = 4
            ),
            description = "Puglia's beloved dish. Little ears catching bitter greens and savory anchovies."
        ),

        Recipe(
            id = "pasta_norma",
            name = "Pasta alla Norma",
            basePasta = "rigatoni",
            requiredIngredients = listOf("eggplant", "tomato", "ricotta"),
            optionalIngredients = listOf("basil", "garlic", "olive_oil"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPECIAL_ATTACK to 1.3f, Stat.ATTACK to 1.15f),
                freshnessRestore = 0.18f,
                specialEffect = SpecialDishEffect.FIRE_POWER,
                duration = 4
            ),
            description = "Sicily's masterpiece. Fried eggplant with tomato and salted ricotta."
        ),

        Recipe(
            id = "corzetti_noci",
            name = "Corzetti al Sugo di Noci",
            basePasta = "farfalle",
            requiredIngredients = listOf("walnuts", "cream", "parmigiano"),
            optionalIngredients = listOf("garlic", "olive_oil", "parsley"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPECIAL_ATTACK to 1.35f, Stat.ACCURACY to 1.15f),
                freshnessRestore = 0.15f,
                specialEffect = SpecialDishEffect.ACCURACY_LOCK,
                duration = 4
            ),
            description = "Ligurian stamped pasta with creamy walnut sauce. Ancient and refined."
        ),

        Recipe(
            id = "pappardelle_cinghiale",
            name = "Pappardelle al Cinghiale",
            basePasta = "pappardelle",
            requiredIngredients = listOf("beef", "red_wine", "tomato", "rosemary"),
            optionalIngredients = listOf("bay_leaf", "garlic", "parmigiano"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.ATTACK to 1.5f, Stat.DEFENSE to 1.2f),
                freshnessRestore = 0.22f,
                specialEffect = SpecialDishEffect.ENDURE,
                duration = 5
            ),
            description = "Wide ribbons with rich wild boar ragu. Tuscan hunter's reward."
        ),

        // === CREAM-BASED RECIPES ===
        Recipe(
            id = "vodka_pasta",
            name = "Penne alla Vodka",
            basePasta = "penne",
            requiredIngredients = listOf("tomato", "cream", "chili"),
            optionalIngredients = listOf("parmigiano", "basil", "pancetta"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.ATTACK to 1.3f, Stat.SPECIAL_ATTACK to 1.25f),
                freshnessRestore = 0.18f,
                specialEffect = SpecialDishEffect.SPEED_LOCK,
                duration = 4
            ),
            description = "Pink sauce perfection. The vodka adds a subtle kick to the creamy tomato."
        ),

        Recipe(
            id = "carbonara_di_mare",
            name = "Carbonara di Mare",
            basePasta = "spaghetti",
            requiredIngredients = listOf("shrimp", "egg", "pecorino"),
            optionalIngredients = listOf("black_pepper", "garlic", "parsley"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.ATTACK to 1.35f, Stat.SPEED to 1.2f),
                freshnessRestore = 0.2f,
                specialEffect = SpecialDishEffect.PRIORITY_BOOST,
                duration = 4
            ),
            description = "A sea-faring twist on the Roman classic. Shrimp meets creamy egg sauce."
        ),

        Recipe(
            id = "quattro_formaggi",
            name = "Pasta ai Quattro Formaggi",
            basePasta = "fusilli",
            requiredIngredients = listOf("mozzarella", "gorgonzola", "parmigiano", "fontina"),
            optionalIngredients = listOf("cream", "black_pepper", "walnuts"),
            baseEffect = DishEffect(
                statBoosts = mapOf(
                    Stat.DEFENSE to 1.35f,
                    Stat.SPECIAL_DEFENSE to 1.35f
                ),
                freshnessRestore = 0.15f,
                specialEffect = SpecialDishEffect.CHEESE_POWER,
                duration = 5
            ),
            description = "Four cheeses united in creamy harmony. A cheese lover's dream."
        ),

        // === LIGHT RECIPES ===
        Recipe(
            id = "caprese_pasta",
            name = "Pasta alla Caprese",
            basePasta = "fusilli",
            requiredIngredients = listOf("tomato", "mozzarella", "basil"),
            optionalIngredients = listOf("olive_oil", "garlic", "black_pepper"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPEED to 1.3f, Stat.EVASION to 1.15f),
                freshnessRestore = 0.25f,
                specialEffect = SpecialDishEffect.REGENERATION,
                duration = 3
            ),
            description = "Summer on a plate. Fresh tomatoes, creamy mozzarella, and fragrant basil."
        ),

        Recipe(
            id = "limone",
            name = "Spaghetti al Limone",
            basePasta = "angel_hair",
            requiredIngredients = listOf("lemon", "cream", "parmigiano"),
            optionalIngredients = listOf("basil", "black_pepper", "butter"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPEED to 1.35f, Stat.SPECIAL_ATTACK to 1.15f),
                freshnessRestore = 0.3f,
                specialEffect = SpecialDishEffect.RARE_ENCOUNTER,
                duration = 4
            ),
            description = "Bright, zesty, and refreshing. Amalfi lemons meet delicate angel hair."
        ),

        // === MUSHROOM RECIPES ===
        Recipe(
            id = "funghi_porcini",
            name = "Pappardelle ai Porcini",
            basePasta = "pappardelle",
            requiredIngredients = listOf("mushrooms", "cream", "parmigiano"),
            optionalIngredients = listOf("thyme", "garlic", "white_wine"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.SPECIAL_ATTACK to 1.4f, Stat.ATTACK to 1.15f),
                freshnessRestore = 0.2f,
                specialEffect = SpecialDishEffect.EXP_BOOST,
                duration = 5
            ),
            description = "Earthy porcini mushrooms in a rich cream sauce. Autumnal perfection."
        ),

        Recipe(
            id = "tartufo",
            name = "Tagliolini al Tartufo",
            basePasta = "angel_hair",
            requiredIngredients = listOf("truffles", "butter", "parmigiano"),
            optionalIngredients = listOf("truffle_oil", "cream", "egg"),
            baseEffect = DishEffect(
                statBoosts = mapOf(
                    Stat.SPECIAL_ATTACK to 1.45f,
                    Stat.ACCURACY to 1.2f
                ),
                freshnessRestore = 0.2f,
                specialEffect = SpecialDishEffect.INGREDIENT_FINDER,
                duration = 5
            ),
            description = "The diamond of the kitchen. Black truffles shaved over delicate pasta."
        ),

        // === SPICY RECIPES ===
        Recipe(
            id = "fra_diavolo",
            name = "Linguine Fra Diavolo",
            basePasta = "linguine",
            requiredIngredients = listOf("shrimp", "tomato", "chili", "garlic"),
            optionalIngredients = listOf("white_wine", "parsley", "olive_oil"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.ATTACK to 1.45f, Stat.SPEED to 1.2f),
                freshnessRestore = 0.12f,
                specialEffect = SpecialDishEffect.BURN_IMMUNITY,
                duration = 4
            ),
            description = "Brother Devil's pasta. Fiery, spicy, and absolutely addictive."
        ),

        Recipe(
            id = "nduja_pasta",
            name = "Paccheri alla 'Nduja",
            basePasta = "paccheri",
            requiredIngredients = listOf("nduja", "tomato", "cream"),
            optionalIngredients = listOf("garlic", "pecorino", "basil"),
            baseEffect = DishEffect(
                statBoosts = mapOf(Stat.ATTACK to 1.4f, Stat.SPECIAL_ATTACK to 1.2f),
                freshnessRestore = 0.15f,
                specialEffect = SpecialDishEffect.FIRE_POWER,
                duration = 4
            ),
            description = "Calabria's spicy spreadable salami creates an intensely flavorful sauce."
        ),

        // === SPECIALTY RECIPES ===
        Recipe(
            id = "cacio_e_pepe_deluxe",
            name = "Cacio e Pepe Royale",
            basePasta = "spaghetti",
            requiredIngredients = listOf("pecorino", "black_pepper", "truffle_oil"),
            optionalIngredients = listOf("truffles", "parmigiano", "butter"),
            baseEffect = DishEffect(
                statBoosts = mapOf(
                    Stat.DEFENSE to 1.4f,
                    Stat.SPECIAL_DEFENSE to 1.35f,
                    Stat.ACCURACY to 1.15f
                ),
                freshnessRestore = 0.25f,
                specialEffect = SpecialDishEffect.SUPER_EFFECTIVE_RESIST,
                duration = 5
            ),
            description = "The classic elevated with precious truffle. Simple luxury."
        ),

        Recipe(
            id = "saffron_risotto_pasta",
            name = "Risotto alla Milanese Pasta",
            basePasta = "fusilli",
            requiredIngredients = listOf("saffron", "butter", "parmigiano"),
            optionalIngredients = listOf("white_wine", "cream", "beef"),
            baseEffect = DishEffect(
                statBoosts = mapOf(
                    Stat.SPECIAL_ATTACK to 1.4f,
                    Stat.SPECIAL_DEFENSE to 1.3f
                ),
                freshnessRestore = 0.2f,
                specialEffect = SpecialDishEffect.PASTA_MASTERY,
                duration = 5
            ),
            description = "Milan's golden risotto reimagined as pasta. Saffron threads bring the sun."
        )
    ).associateBy { it.id }

    /**
     * Find a recipe by its ingredients.
     * Returns the recipe if all required ingredients are present.
     */
    fun findRecipeByIngredients(ingredientIds: List<String>): Recipe? {
        return allRecipes.values.find { recipe ->
            recipe.canBeMadeWith(ingredientIds)
        }
    }

    /**
     * Get all recipes that can be made with the given ingredients.
     */
    fun getAvailableRecipes(ingredientIds: List<String>): List<Recipe> {
        return allRecipes.values.filter { recipe ->
            recipe.canBeMadeWith(ingredientIds)
        }
    }

    /**
     * Get an ingredient by its ID.
     */
    fun getIngredient(id: String): Ingredient? = allIngredients[id]

    /**
     * Get a recipe by its ID.
     */
    fun getRecipe(id: String): Recipe? = allRecipes[id]

    /**
     * Get all ingredients of a specific category.
     */
    fun getIngredientsByCategory(category: IngredientCategory): List<Ingredient> {
        return allIngredients.values.filter { it.category == category }
    }

    /**
     * Get all ingredients of a specific rarity.
     */
    fun getIngredientsByRarity(rarity: Rarity): List<Ingredient> {
        return allIngredients.values.filter { it.rarity == rarity }
    }

    /**
     * Get all recipes sorted by difficulty (number of required ingredients).
     */
    fun getRecipesByDifficulty(): List<Recipe> {
        return allRecipes.values.sortedBy { it.requiredCount }
    }
}
