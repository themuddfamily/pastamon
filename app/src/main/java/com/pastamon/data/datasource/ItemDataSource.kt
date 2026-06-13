package com.pastamon.data.datasource

data class Item(
    val id: String,
    val name: String,
    val description: String,
    val category: ItemCategory,
    val price: Int,
    val sellPrice: Int = price / 2,
    val effect: ItemEffect? = null,
    val isKeyItem: Boolean = false
)

enum class ItemCategory {
    HEALING,        // HP/status restoration
    PASTA_BOWL,     // For catching (Pokeball equivalent)
    BATTLE,         // Battle items (X Attack, etc.)
    EVOLUTION,      // Evolution items
    HELD,           // Hold items
    INGREDIENT,     // Cooking ingredients
    KEY_ITEM,       // Story items
    FRESH_HERB      // Freshness restoration
}

sealed class ItemEffect {
    data class HealHp(val amount: Int) : ItemEffect()
    data class HealPercent(val percent: Float) : ItemEffect()
    data class HealStatus(val status: String? = null) : ItemEffect() // null = all
    data class RestorePp(val amount: Int) : ItemEffect()
    data class CatchMultiplier(val multiplier: Float) : ItemEffect()
    data class StatBoost(val stat: String, val stages: Int) : ItemEffect()
    data class RestoreFreshness(val amount: Float) : ItemEffect()
    data class Evolution(val targetSpecies: String) : ItemEffect()
    data object Revive : ItemEffect()
    data object FullRestore : ItemEffect()
}

object ItemDataSource {

    private val items = listOf(
        // Healing Items
        Item("fresh_pasta", "Fresh Pasta", "Restores 20 HP", ItemCategory.HEALING, 200, effect = ItemEffect.HealHp(20)),
        Item("super_pasta", "Super Pasta", "Restores 50 HP", ItemCategory.HEALING, 500, effect = ItemEffect.HealHp(50)),
        Item("hyper_pasta", "Hyper Pasta", "Restores 200 HP", ItemCategory.HEALING, 1200, effect = ItemEffect.HealHp(200)),
        Item("max_pasta", "Max Pasta", "Fully restores HP", ItemCategory.HEALING, 2500, effect = ItemEffect.HealPercent(1f)),
        Item("full_restore", "Full Restore", "Fully restores HP and cures status", ItemCategory.HEALING, 3000, effect = ItemEffect.FullRestore),
        Item("revive", "Revive", "Revives fainted Pastamon with half HP", ItemCategory.HEALING, 1500, effect = ItemEffect.Revive),
        Item("max_revive", "Max Revive", "Revives fainted Pastamon with full HP", ItemCategory.HEALING, 4000),

        // Status Cure
        Item("antidote", "Antidote", "Cures poison", ItemCategory.HEALING, 100, effect = ItemEffect.HealStatus("POISONED")),
        Item("burn_heal", "Burn Heal", "Cures burn", ItemCategory.HEALING, 250, effect = ItemEffect.HealStatus("BURNED")),
        Item("ice_heal", "Ice Heal", "Cures freeze", ItemCategory.HEALING, 250, effect = ItemEffect.HealStatus("FROZEN")),
        Item("awakening", "Awakening", "Wakes up soggy Pastamon", ItemCategory.HEALING, 250, effect = ItemEffect.HealStatus("SOGGY")),
        Item("paralyze_heal", "Paralyze Heal", "Cures paralysis", ItemCategory.HEALING, 200, effect = ItemEffect.HealStatus("PARALYZED")),
        Item("full_heal", "Full Heal", "Cures all status conditions", ItemCategory.HEALING, 600, effect = ItemEffect.HealStatus(null)),

        // Field / Utility Items
        Item("escape_rope", "Escape Rope", "Escape from dungeons instantly.", ItemCategory.HEALING, 550),
        Item("repel", "Repel", "Prevents weak wild encounters for 100 steps.", ItemCategory.HEALING, 350),
        Item("super_repel", "Super Repel", "Prevents weak wild encounters for 200 steps.", ItemCategory.HEALING, 500),
        Item("max_repel", "Max Repel", "Prevents weak wild encounters for 250 steps.", ItemCategory.HEALING, 700),

        // Pasta Bowls (Pokeballs)
        Item("pasta_bowl", "Pasta Bowl", "Basic catching bowl", ItemCategory.PASTA_BOWL, 200, effect = ItemEffect.CatchMultiplier(1f)),
        Item("great_bowl", "Great Bowl", "Better catching bowl", ItemCategory.PASTA_BOWL, 600, effect = ItemEffect.CatchMultiplier(1.5f)),
        Item("ultra_bowl", "Ultra Bowl", "High-quality catching bowl", ItemCategory.PASTA_BOWL, 1200, effect = ItemEffect.CatchMultiplier(2f)),
        Item("master_bowl", "Master Bowl", "Never fails to catch", ItemCategory.PASTA_BOWL, 0, sellPrice = 0, effect = ItemEffect.CatchMultiplier(255f)),
        Item("quick_bowl", "Quick Bowl", "Better on first turn", ItemCategory.PASTA_BOWL, 1000, effect = ItemEffect.CatchMultiplier(4f)),
        Item("timer_bowl", "Timer Bowl", "Better in long battles", ItemCategory.PASTA_BOWL, 1000),
        Item("net_bowl", "Net Bowl", "Better for Rice and Water types", ItemCategory.PASTA_BOWL, 1000),
        Item("dusk_bowl", "Dusk Bowl", "Better at night", ItemCategory.PASTA_BOWL, 1000),

        // Battle Items
        Item("x_attack", "X Attack", "Raises Attack in battle", ItemCategory.BATTLE, 500, effect = ItemEffect.StatBoost("ATK", 1)),
        Item("x_defense", "X Defense", "Raises Defense in battle", ItemCategory.BATTLE, 550, effect = ItemEffect.StatBoost("DEF", 1)),
        Item("x_speed", "X Speed", "Raises Speed in battle", ItemCategory.BATTLE, 350, effect = ItemEffect.StatBoost("SPD", 1)),
        Item("x_special", "X Special", "Raises Special in battle", ItemCategory.BATTLE, 350, effect = ItemEffect.StatBoost("SPEC", 1)),
        Item("x_accuracy", "X Accuracy", "Raises accuracy during battle", ItemCategory.BATTLE, 950, effect = ItemEffect.StatBoost("ACC", 1)),
        Item("x_sp_atk", "X Sp. Atk", "Raises Special Attack during battle", ItemCategory.BATTLE, 350, effect = ItemEffect.StatBoost("SPATK", 1)),
        Item("x_sp_def", "X Sp. Def", "Raises Special Defense during battle", ItemCategory.BATTLE, 350, effect = ItemEffect.StatBoost("SPDEF", 1)),
        Item("guard_spec", "Guard Spec", "Prevents stat reduction", ItemCategory.BATTLE, 700),
        Item("dire_hit", "Dire Hit", "Raises critical hit rate", ItemCategory.BATTLE, 650),
        Item("fluffy_tail", "Fluffy Tail", "Guarantees escape from wild battles", ItemCategory.BATTLE, 1000),

        // Freshness Items
        Item("fresh_herbs", "Fresh Herbs", "Restores 30% freshness", ItemCategory.FRESH_HERB, 800, effect = ItemEffect.RestoreFreshness(30f)),
        Item("premium_herbs", "Premium Herbs", "Restores 60% freshness", ItemCategory.FRESH_HERB, 1500, effect = ItemEffect.RestoreFreshness(60f)),
        Item("miracle_herbs", "Miracle Herbs", "Fully restores freshness", ItemCategory.FRESH_HERB, 3000, effect = ItemEffect.RestoreFreshness(100f)),

        // Evolution Items
        Item("fire_stone", "Fire Stone", "Evolves certain Fire types", ItemCategory.EVOLUTION, 2100),
        Item("cheese_wheel", "Cheese Wheel", "Evolves certain Cheese types", ItemCategory.EVOLUTION, 2100),
        Item("golden_flour", "Golden Flour", "Special evolution item", ItemCategory.EVOLUTION, 5000),
        Item("fusion_flour", "Fusion Flour", "Required for Pastamon fusion", ItemCategory.EVOLUTION, 3000),
        Item("legendary_flour", "Legendary Flour", "Required for legendary fusion", ItemCategory.EVOLUTION, 10000),

        // Held Items
        Item("leftovers", "Leftovers", "Restores HP each turn when held", ItemCategory.HELD, 4000),
        Item("choice_fork", "Choice Fork", "Boosts Attack but locks move", ItemCategory.HELD, 4000),
        Item("choice_spoon", "Choice Spoon", "Boosts Special but locks move", ItemCategory.HELD, 4000),
        Item("focus_sash", "Focus Sash", "Survives one-hit KO with 1 HP", ItemCategory.HELD, 4000),
        Item("life_orb", "Life Orb", "Boosts damage but costs HP", ItemCategory.HELD, 4000),
        Item("focus_band", "Focus Band", "May prevent fainting from a lethal hit.", ItemCategory.HELD, 4000),
        Item("quick_claw", "Quick Claw", "May allow holder to move first.", ItemCategory.HELD, 3000),
        Item("choice_band", "Choice Band", "Boosts Attack but locks into one move.", ItemCategory.HELD, 8000),
        Item("choice_specs", "Choice Specs", "Boosts Sp. Atk but locks into one move.", ItemCategory.HELD, 8000),
        Item("choice_scarf", "Choice Scarf", "Boosts Speed but locks into one move.", ItemCategory.HELD, 8000),

        // Ingredients (for cooking) - basic ones
        Item("dried_spaghetti", "Dried Spaghetti", "Basic pasta for cooking", ItemCategory.INGREDIENT, 50),
        Item("fresh_fettuccine", "Fresh Fettuccine", "Quality pasta for cooking", ItemCategory.INGREDIENT, 150),
        Item("san_marzano_tomatoes", "San Marzano Tomatoes", "Premium tomatoes for sauce", ItemCategory.INGREDIENT, 200),
        Item("fresh_basil", "Fresh Basil", "Aromatic herb for pesto", ItemCategory.INGREDIENT, 100),
        Item("pecorino_romano", "Pecorino Romano", "Sharp aged cheese", ItemCategory.INGREDIENT, 300),
        Item("parmigiano", "Parmigiano Reggiano", "King of cheeses", ItemCategory.INGREDIENT, 400),
        Item("guanciale", "Guanciale", "Cured pork cheek", ItemCategory.INGREDIENT, 350),
        Item("heavy_cream", "Heavy Cream", "Rich cream for sauces", ItemCategory.INGREDIENT, 150),
        Item("garlic", "Garlic", "Essential aromatic", ItemCategory.INGREDIENT, 50),
        Item("olive_oil", "Olive Oil", "Extra virgin olive oil", ItemCategory.INGREDIENT, 100),
        Item("black_pepper", "Black Pepper", "Freshly ground pepper", ItemCategory.INGREDIENT, 75),
        Item("chili_flakes", "Chili Flakes", "Adds heat to dishes", ItemCategory.INGREDIENT, 80),
        Item("pine_nuts", "Pine Nuts", "For authentic pesto", ItemCategory.INGREDIENT, 250),
        Item("egg", "Fresh Egg", "Farm fresh egg", ItemCategory.INGREDIENT, 60),

        // Ingredients (shop SKUs)
        Item("flour", "Semolina Flour", "High-quality flour for making fresh pasta.", ItemCategory.INGREDIENT, 100),
        Item("tomato", "San Marzano Tomato", "Premium tomatoes for authentic sauce.", ItemCategory.INGREDIENT, 150),
        Item("basil", "Fresh Basil", "Fragrant basil leaves from Genoa.", ItemCategory.INGREDIENT, 120),
        Item("parmesan", "Parmigiano-Reggiano", "Aged 24-month Parmesan cheese.", ItemCategory.INGREDIENT, 500),
        Item("mozzarella", "Fresh Mozzarella", "Creamy buffalo mozzarella.", ItemCategory.INGREDIENT, 350),
        Item("pecorino", "Pecorino Romano", "Sharp sheep's milk cheese.", ItemCategory.INGREDIENT, 400),
        Item("pancetta", "Pancetta", "Italian cured pork belly.", ItemCategory.INGREDIENT, 450),
        Item("prosciutto", "Prosciutto di Parma", "Aged Italian ham.", ItemCategory.INGREDIENT, 700),
        Item("cream", "Heavy Cream", "Rich cream for alfredo sauce.", ItemCategory.INGREDIENT, 200),
        Item("white_wine", "White Wine", "Dry white wine for cooking.", ItemCategory.INGREDIENT, 350),
        Item("red_pepper", "Calabrian Chili", "Spicy red pepper flakes.", ItemCategory.INGREDIENT, 180),
        Item("saffron", "Saffron", "Precious saffron threads from L'Aquila.", ItemCategory.INGREDIENT, 1500),
        Item("truffle", "White Truffle", "Rare Alba white truffle.", ItemCategory.INGREDIENT, 3000),
        Item("anchovy", "Anchovies", "Salt-cured anchovies from Sicily.", ItemCategory.INGREDIENT, 250),
        Item("clam", "Fresh Clams", "Vongole for pasta alle vongole.", ItemCategory.INGREDIENT, 400),
        Item("shrimp", "Gamberi", "Large Mediterranean shrimp.", ItemCategory.INGREDIENT, 500),
        Item("calamari", "Calamari", "Fresh squid rings.", ItemCategory.INGREDIENT, 450),
        Item("mushroom", "Porcini Mushrooms", "Earthy wild porcini mushrooms.", ItemCategory.INGREDIENT, 600),
        Item("artichoke", "Roman Artichoke", "Tender artichoke hearts.", ItemCategory.INGREDIENT, 350),
        Item("zucchini", "Zucchini", "Fresh Italian zucchini.", ItemCategory.INGREDIENT, 120),
        Item("eggplant", "Eggplant", "Sicilian eggplant for pasta alla norma.", ItemCategory.INGREDIENT, 150),
        Item("spinach", "Fresh Spinach", "Tender spinach leaves.", ItemCategory.INGREDIENT, 100),
        Item("ricotta", "Fresh Ricotta", "Creamy ricotta cheese.", ItemCategory.INGREDIENT, 280),
        Item("gorgonzola", "Gorgonzola", "Creamy blue cheese.", ItemCategory.INGREDIENT, 450),

        // Regional Specialty Ingredients
        Item("neapolitan_yeast", "Neapolitan Yeast", "Special yeast for authentic pizza dough.", ItemCategory.INGREDIENT, 800),
        Item("vesuvio_salt", "Vesuvio Salt", "Mineral-rich salt from volcanic soil.", ItemCategory.INGREDIENT, 600),
        Item("bolognese_ragu", "Authentic Ragu", "Traditional Bolognese meat sauce.", ItemCategory.INGREDIENT, 900),
        Item("mortadella", "Mortadella", "Classic Bologna sausage.", ItemCategory.INGREDIENT, 550),
        Item("cacio_cheese", "Cacio e Pepe Cheese", "Aged cheese perfect for cacio e pepe.", ItemCategory.INGREDIENT, 700),
        Item("roman_artichoke", "Carciofo Romanesco", "Tender Roman-style artichoke.", ItemCategory.INGREDIENT, 500),
        Item("pistacchio", "Bronte Pistachio", "Rare green pistachios from Bronte.", ItemCategory.INGREDIENT, 1200),
        Item("bottarga", "Bottarga", "Cured fish roe from Sardinia.", ItemCategory.INGREDIENT, 1800),
        Item("squid_ink", "Squid Ink", "Fresh ink for nero di seppia.", ItemCategory.INGREDIENT, 800),
        Item("radicchio", "Treviso Radicchio", "Bitter red chicory from Veneto.", ItemCategory.INGREDIENT, 350),
        Item("pesto_genovese", "Pesto Genovese", "Authentic Genovese basil pesto.", ItemCategory.INGREDIENT, 600),
        Item("focaccia_herbs", "Ligurian Herbs", "Mixed herbs for focaccia.", ItemCategory.INGREDIENT, 280),

        // Key Items
        Item("pastadex", "Pastadex", "Records Pastamon data", ItemCategory.KEY_ITEM, 0, isKeyItem = true),
        Item("running_shoes", "Running Shoes", "Allows running with B button", ItemCategory.KEY_ITEM, 0, isKeyItem = true),
        Item("bicycle", "Bicycle", "Travel faster", ItemCategory.KEY_ITEM, 0, isKeyItem = true),
        Item("fishing_rod", "Fishing Rod", "Catch Water Pastamon", ItemCategory.KEY_ITEM, 0, isKeyItem = true),
        Item("kitchen_pass", "Kitchen Pass", "Access to Kitchens (gyms)", ItemCategory.KEY_ITEM, 0, isKeyItem = true)
    )

    fun getAllItems(): List<Item> = items.toList()
    fun getById(id: String): Item? = items.find { it.id == id }
    fun getByCategory(category: ItemCategory): List<Item> = items.filter { it.category == category }
}
