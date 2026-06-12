package com.pastamon.data.datasource

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Types of shops available in the game.
 */
enum class ShopType {
    MART,           // General items
    KITCHEN,        // Cooking supplies and ingredients
    BATTLE,         // Battle items and TMs
    SPECIALTY       // Region-specific items
}

/**
 * Data source for shop-related operations.
 * A pure catalog of what each shop sells; the player's money lives in the
 * player table and purchased items are persisted through InventoryDao.
 */
@Singleton
class ShopDataSource @Inject constructor() {

    /**
     * Get shop data by shop ID.
     */
    suspend fun getShop(shopId: String): Shop {
        return shops[shopId] ?: getDefaultMart()
    }

    private fun getDefaultMart(): Shop = shops["mart_general"]!!

    companion object {

        /**
         * Builds a ShopItem from the ItemDataSource catalog so shop ids, names,
         * categories, and prices stay aligned with the rest of the game.
         */
        private fun fromCatalog(itemId: String, stock: Int = 99): ShopItem {
            val item = requireNotNull(ItemDataSource.getById(itemId)) {
                "Unknown catalog item: $itemId"
            }
            return ShopItem(
                id = item.id,
                name = item.name,
                description = item.description,
                buyPrice = item.price,
                sellPrice = item.sellPrice,
                category = item.category,
                stock = stock
            )
        }

        /**
         * All available items in the game.
         */
        val allItems: Map<String, ShopItem> = mapOf(
            // ===================
            // GENERAL MART ITEMS
            // ===================
            "pasta_bowl" to fromCatalog("pasta_bowl", stock = 99),
            "great_bowl" to fromCatalog("great_bowl", stock = 50),
            "ultra_bowl" to fromCatalog("ultra_bowl", stock = 20),
            "fresh_pasta" to fromCatalog("fresh_pasta", stock = 99),
            "super_pasta" to fromCatalog("super_pasta", stock = 50),
            "hyper_pasta" to fromCatalog("hyper_pasta", stock = 25),
            "max_pasta" to fromCatalog("max_pasta", stock = 10),
            "antidote" to fromCatalog("antidote", stock = 99),
            "burn_heal" to fromCatalog("burn_heal", stock = 50),
            "ice_heal" to fromCatalog("ice_heal", stock = 50),
            "awakening" to fromCatalog("awakening", stock = 50),
            "full_heal" to fromCatalog("full_heal", stock = 30),
            "revive" to fromCatalog("revive", stock = 15),
            "max_revive" to fromCatalog("max_revive", stock = 5),
            "escape_rope" to ShopItem(
                id = "escape_rope",
                name = "Escape Rope",
                description = "Escape from dungeons instantly.",
                buyPrice = 550,
                sellPrice = 275,
                category = ItemCategory.HEALING,
                stock = 20
            ),
            "repel" to ShopItem(
                id = "repel",
                name = "Repel",
                description = "Prevents weak wild encounters for 100 steps.",
                buyPrice = 350,
                sellPrice = 175,
                category = ItemCategory.HEALING,
                stock = 30
            ),
            "super_repel" to ShopItem(
                id = "super_repel",
                name = "Super Repel",
                description = "Prevents weak wild encounters for 200 steps.",
                buyPrice = 500,
                sellPrice = 250,
                category = ItemCategory.HEALING,
                stock = 20
            ),
            "max_repel" to ShopItem(
                id = "max_repel",
                name = "Max Repel",
                description = "Prevents weak wild encounters for 250 steps.",
                buyPrice = 700,
                sellPrice = 350,
                category = ItemCategory.HEALING,
                stock = 15
            ),

            // ===================
            // KITCHEN INGREDIENTS
            // ===================
            "flour" to ShopItem(
                id = "flour",
                name = "Semolina Flour",
                description = "High-quality flour for making fresh pasta.",
                buyPrice = 100,
                sellPrice = 50,
                category = ItemCategory.INGREDIENT,
                stock = 99
            ),
            "egg" to ShopItem(
                id = "egg",
                name = "Fresh Egg",
                description = "Farm-fresh eggs for rich pasta dough.",
                buyPrice = 80,
                sellPrice = 40,
                category = ItemCategory.INGREDIENT,
                stock = 99
            ),
            "tomato" to ShopItem(
                id = "tomato",
                name = "San Marzano Tomato",
                description = "Premium tomatoes for authentic sauce.",
                buyPrice = 150,
                sellPrice = 75,
                category = ItemCategory.INGREDIENT,
                stock = 50
            ),
            "olive_oil" to ShopItem(
                id = "olive_oil",
                name = "Extra Virgin Olive Oil",
                description = "Cold-pressed oil from Tuscan olives.",
                buyPrice = 300,
                sellPrice = 150,
                category = ItemCategory.INGREDIENT,
                stock = 30
            ),
            "garlic" to ShopItem(
                id = "garlic",
                name = "Italian Garlic",
                description = "Aromatic garlic cloves.",
                buyPrice = 50,
                sellPrice = 25,
                category = ItemCategory.INGREDIENT,
                stock = 99
            ),
            "basil" to ShopItem(
                id = "basil",
                name = "Fresh Basil",
                description = "Fragrant basil leaves from Genoa.",
                buyPrice = 120,
                sellPrice = 60,
                category = ItemCategory.INGREDIENT,
                stock = 50
            ),
            "parmesan" to ShopItem(
                id = "parmesan",
                name = "Parmigiano-Reggiano",
                description = "Aged 24-month Parmesan cheese.",
                buyPrice = 500,
                sellPrice = 250,
                category = ItemCategory.INGREDIENT,
                stock = 20
            ),
            "mozzarella" to ShopItem(
                id = "mozzarella",
                name = "Fresh Mozzarella",
                description = "Creamy buffalo mozzarella.",
                buyPrice = 350,
                sellPrice = 175,
                category = ItemCategory.INGREDIENT,
                stock = 25
            ),
            "pecorino" to ShopItem(
                id = "pecorino",
                name = "Pecorino Romano",
                description = "Sharp sheep's milk cheese.",
                buyPrice = 400,
                sellPrice = 200,
                category = ItemCategory.INGREDIENT,
                stock = 20
            ),
            "pancetta" to ShopItem(
                id = "pancetta",
                name = "Pancetta",
                description = "Italian cured pork belly.",
                buyPrice = 450,
                sellPrice = 225,
                category = ItemCategory.INGREDIENT,
                stock = 20
            ),
            "guanciale" to ShopItem(
                id = "guanciale",
                name = "Guanciale",
                description = "Premium cured pork jowl for carbonara.",
                buyPrice = 600,
                sellPrice = 300,
                category = ItemCategory.INGREDIENT,
                stock = 15
            ),
            "prosciutto" to ShopItem(
                id = "prosciutto",
                name = "Prosciutto di Parma",
                description = "Aged Italian ham.",
                buyPrice = 700,
                sellPrice = 350,
                category = ItemCategory.INGREDIENT,
                stock = 15
            ),
            "cream" to ShopItem(
                id = "cream",
                name = "Heavy Cream",
                description = "Rich cream for alfredo sauce.",
                buyPrice = 200,
                sellPrice = 100,
                category = ItemCategory.INGREDIENT,
                stock = 40
            ),
            "white_wine" to ShopItem(
                id = "white_wine",
                name = "White Wine",
                description = "Dry white wine for cooking.",
                buyPrice = 350,
                sellPrice = 175,
                category = ItemCategory.INGREDIENT,
                stock = 25
            ),
            "red_pepper" to ShopItem(
                id = "red_pepper",
                name = "Calabrian Chili",
                description = "Spicy red pepper flakes.",
                buyPrice = 180,
                sellPrice = 90,
                category = ItemCategory.INGREDIENT,
                stock = 40
            ),
            "black_pepper" to ShopItem(
                id = "black_pepper",
                name = "Black Pepper",
                description = "Freshly ground black peppercorns.",
                buyPrice = 100,
                sellPrice = 50,
                category = ItemCategory.INGREDIENT,
                stock = 50
            ),
            "saffron" to ShopItem(
                id = "saffron",
                name = "Saffron",
                description = "Precious saffron threads from L'Aquila.",
                buyPrice = 1500,
                sellPrice = 750,
                category = ItemCategory.INGREDIENT,
                stock = 5
            ),
            "truffle" to ShopItem(
                id = "truffle",
                name = "White Truffle",
                description = "Rare Alba white truffle.",
                buyPrice = 3000,
                sellPrice = 1500,
                category = ItemCategory.INGREDIENT,
                stock = 3
            ),
            "anchovy" to ShopItem(
                id = "anchovy",
                name = "Anchovies",
                description = "Salt-cured anchovies from Sicily.",
                buyPrice = 250,
                sellPrice = 125,
                category = ItemCategory.INGREDIENT,
                stock = 30
            ),
            "clam" to ShopItem(
                id = "clam",
                name = "Fresh Clams",
                description = "Vongole for pasta alle vongole.",
                buyPrice = 400,
                sellPrice = 200,
                category = ItemCategory.INGREDIENT,
                stock = 20
            ),
            "shrimp" to ShopItem(
                id = "shrimp",
                name = "Gamberi",
                description = "Large Mediterranean shrimp.",
                buyPrice = 500,
                sellPrice = 250,
                category = ItemCategory.INGREDIENT,
                stock = 20
            ),
            "calamari" to ShopItem(
                id = "calamari",
                name = "Calamari",
                description = "Fresh squid rings.",
                buyPrice = 450,
                sellPrice = 225,
                category = ItemCategory.INGREDIENT,
                stock = 20
            ),
            "mushroom" to ShopItem(
                id = "mushroom",
                name = "Porcini Mushrooms",
                description = "Earthy wild porcini mushrooms.",
                buyPrice = 600,
                sellPrice = 300,
                category = ItemCategory.INGREDIENT,
                stock = 15
            ),
            "artichoke" to ShopItem(
                id = "artichoke",
                name = "Roman Artichoke",
                description = "Tender artichoke hearts.",
                buyPrice = 350,
                sellPrice = 175,
                category = ItemCategory.INGREDIENT,
                stock = 20
            ),
            "zucchini" to ShopItem(
                id = "zucchini",
                name = "Zucchini",
                description = "Fresh Italian zucchini.",
                buyPrice = 120,
                sellPrice = 60,
                category = ItemCategory.INGREDIENT,
                stock = 40
            ),
            "eggplant" to ShopItem(
                id = "eggplant",
                name = "Eggplant",
                description = "Sicilian eggplant for pasta alla norma.",
                buyPrice = 150,
                sellPrice = 75,
                category = ItemCategory.INGREDIENT,
                stock = 35
            ),
            "spinach" to ShopItem(
                id = "spinach",
                name = "Fresh Spinach",
                description = "Tender spinach leaves.",
                buyPrice = 100,
                sellPrice = 50,
                category = ItemCategory.INGREDIENT,
                stock = 40
            ),
            "pine_nuts" to ShopItem(
                id = "pine_nuts",
                name = "Pine Nuts",
                description = "Toasted pine nuts for pesto.",
                buyPrice = 400,
                sellPrice = 200,
                category = ItemCategory.INGREDIENT,
                stock = 20
            ),
            "ricotta" to ShopItem(
                id = "ricotta",
                name = "Fresh Ricotta",
                description = "Creamy ricotta cheese.",
                buyPrice = 280,
                sellPrice = 140,
                category = ItemCategory.INGREDIENT,
                stock = 25
            ),
            "gorgonzola" to ShopItem(
                id = "gorgonzola",
                name = "Gorgonzola",
                description = "Creamy blue cheese.",
                buyPrice = 450,
                sellPrice = 225,
                category = ItemCategory.INGREDIENT,
                stock = 15
            ),

            // ===================
            // BATTLE ITEMS
            // ===================
            "x_attack" to fromCatalog("x_attack", stock = 30),
            "x_defense" to fromCatalog("x_defense", stock = 30),
            "x_speed" to fromCatalog("x_speed", stock = 30),
            "x_accuracy" to ShopItem(
                id = "x_accuracy",
                name = "X Accuracy",
                description = "Raises accuracy during battle.",
                buyPrice = 950,
                sellPrice = 475,
                category = ItemCategory.BATTLE,
                stock = 20
            ),
            "x_sp_atk" to ShopItem(
                id = "x_sp_atk",
                name = "X Sp. Atk",
                description = "Raises Special Attack during battle.",
                buyPrice = 350,
                sellPrice = 175,
                category = ItemCategory.BATTLE,
                stock = 30
            ),
            "x_sp_def" to ShopItem(
                id = "x_sp_def",
                name = "X Sp. Def",
                description = "Raises Special Defense during battle.",
                buyPrice = 350,
                sellPrice = 175,
                category = ItemCategory.BATTLE,
                stock = 30
            ),
            "dire_hit" to fromCatalog("dire_hit", stock = 20),
            "guard_spec" to fromCatalog("guard_spec", stock = 20),
            "fluffy_tail" to ShopItem(
                id = "fluffy_tail",
                name = "Fluffy Tail",
                description = "Guarantees escape from wild battles.",
                buyPrice = 1000,
                sellPrice = 500,
                category = ItemCategory.BATTLE,
                stock = 10
            ),

            // ===================
            // HELD ITEMS
            // ===================
            "focus_band" to ShopItem(
                id = "focus_band",
                name = "Focus Band",
                description = "May prevent fainting from a lethal hit.",
                buyPrice = 4000,
                sellPrice = 2000,
                category = ItemCategory.HELD,
                stock = 5
            ),
            "leftovers" to fromCatalog("leftovers", stock = 3),
            "quick_claw" to ShopItem(
                id = "quick_claw",
                name = "Quick Claw",
                description = "May allow holder to move first.",
                buyPrice = 3000,
                sellPrice = 1500,
                category = ItemCategory.HELD,
                stock = 5
            ),
            "choice_band" to ShopItem(
                id = "choice_band",
                name = "Choice Band",
                description = "Boosts Attack but locks into one move.",
                buyPrice = 8000,
                sellPrice = 4000,
                category = ItemCategory.HELD,
                stock = 2
            ),
            "choice_specs" to ShopItem(
                id = "choice_specs",
                name = "Choice Specs",
                description = "Boosts Sp. Atk but locks into one move.",
                buyPrice = 8000,
                sellPrice = 4000,
                category = ItemCategory.HELD,
                stock = 2
            ),
            "choice_scarf" to ShopItem(
                id = "choice_scarf",
                name = "Choice Scarf",
                description = "Boosts Speed but locks into one move.",
                buyPrice = 8000,
                sellPrice = 4000,
                category = ItemCategory.HELD,
                stock = 2
            ),
            "life_orb" to fromCatalog("life_orb", stock = 3),

            // ===================
            // REGIONAL SPECIALTY ITEMS
            // ===================
            // Napoli Region
            "neapolitan_yeast" to ShopItem(
                id = "neapolitan_yeast",
                name = "Neapolitan Yeast",
                description = "Special yeast for authentic pizza dough.",
                buyPrice = 800,
                sellPrice = 400,
                category = ItemCategory.INGREDIENT,
                stock = 10
            ),
            "vesuvio_salt" to ShopItem(
                id = "vesuvio_salt",
                name = "Vesuvio Salt",
                description = "Mineral-rich salt from volcanic soil.",
                buyPrice = 600,
                sellPrice = 300,
                category = ItemCategory.INGREDIENT,
                stock = 15
            ),

            // Bologna Region
            "bolognese_ragu" to ShopItem(
                id = "bolognese_ragu",
                name = "Authentic Ragu",
                description = "Traditional Bolognese meat sauce.",
                buyPrice = 900,
                sellPrice = 450,
                category = ItemCategory.INGREDIENT,
                stock = 10
            ),
            "mortadella" to ShopItem(
                id = "mortadella",
                name = "Mortadella",
                description = "Classic Bologna sausage.",
                buyPrice = 550,
                sellPrice = 275,
                category = ItemCategory.INGREDIENT,
                stock = 15
            ),

            // Roma Region
            "cacio_cheese" to ShopItem(
                id = "cacio_cheese",
                name = "Cacio e Pepe Cheese",
                description = "Aged cheese perfect for cacio e pepe.",
                buyPrice = 700,
                sellPrice = 350,
                category = ItemCategory.INGREDIENT,
                stock = 12
            ),
            "roman_artichoke" to ShopItem(
                id = "roman_artichoke",
                name = "Carciofo Romanesco",
                description = "Tender Roman-style artichoke.",
                buyPrice = 500,
                sellPrice = 250,
                category = ItemCategory.INGREDIENT,
                stock = 15
            ),

            // Sicilia Region
            "pistacchio" to ShopItem(
                id = "pistacchio",
                name = "Bronte Pistachio",
                description = "Rare green pistachios from Bronte.",
                buyPrice = 1200,
                sellPrice = 600,
                category = ItemCategory.INGREDIENT,
                stock = 8
            ),
            "bottarga" to ShopItem(
                id = "bottarga",
                name = "Bottarga",
                description = "Cured fish roe from Sardinia.",
                buyPrice = 1800,
                sellPrice = 900,
                category = ItemCategory.INGREDIENT,
                stock = 5
            ),

            // Venezia Region
            "squid_ink" to ShopItem(
                id = "squid_ink",
                name = "Squid Ink",
                description = "Fresh ink for nero di seppia.",
                buyPrice = 800,
                sellPrice = 400,
                category = ItemCategory.INGREDIENT,
                stock = 10
            ),
            "radicchio" to ShopItem(
                id = "radicchio",
                name = "Treviso Radicchio",
                description = "Bitter red chicory from Veneto.",
                buyPrice = 350,
                sellPrice = 175,
                category = ItemCategory.INGREDIENT,
                stock = 20
            ),

            // Liguria Region
            "pesto_genovese" to ShopItem(
                id = "pesto_genovese",
                name = "Pesto Genovese",
                description = "Authentic Genovese basil pesto.",
                buyPrice = 600,
                sellPrice = 300,
                category = ItemCategory.INGREDIENT,
                stock = 15
            ),
            "focaccia_herbs" to ShopItem(
                id = "focaccia_herbs",
                name = "Ligurian Herbs",
                description = "Mixed herbs for focaccia.",
                buyPrice = 280,
                sellPrice = 140,
                category = ItemCategory.INGREDIENT,
                stock = 25
            )
        )

        /**
         * Shop configurations by shop ID.
         */
        val shops: Map<String, Shop> = mapOf(
            // ===================
            // GENERAL MARTS
            // ===================
            "mart_general" to Shop(
                id = "mart_general",
                name = "Pasta Mart",
                type = ShopType.MART,
                items = listOf(
                    allItems["pasta_bowl"]!!,
                    allItems["great_bowl"]!!,
                    allItems["fresh_pasta"]!!,
                    allItems["super_pasta"]!!,
                    allItems["antidote"]!!,
                    allItems["burn_heal"]!!,
                    allItems["awakening"]!!,
                    allItems["escape_rope"]!!,
                    allItems["repel"]!!
                )
            ),
            "mart_premium" to Shop(
                id = "mart_premium",
                name = "Premium Pasta Mart",
                type = ShopType.MART,
                items = listOf(
                    allItems["pasta_bowl"]!!,
                    allItems["great_bowl"]!!,
                    allItems["ultra_bowl"]!!,
                    allItems["fresh_pasta"]!!,
                    allItems["super_pasta"]!!,
                    allItems["hyper_pasta"]!!,
                    allItems["max_pasta"]!!,
                    allItems["full_heal"]!!,
                    allItems["revive"]!!,
                    allItems["max_revive"]!!,
                    allItems["super_repel"]!!,
                    allItems["max_repel"]!!
                )
            ),

            // ===================
            // KITCHEN SHOPS
            // ===================
            "kitchen_basic" to Shop(
                id = "kitchen_basic",
                name = "Nonna's Pantry",
                type = ShopType.KITCHEN,
                items = listOf(
                    allItems["flour"]!!,
                    allItems["egg"]!!,
                    allItems["tomato"]!!,
                    allItems["olive_oil"]!!,
                    allItems["garlic"]!!,
                    allItems["basil"]!!,
                    allItems["black_pepper"]!!,
                    allItems["cream"]!!,
                    allItems["spinach"]!!,
                    allItems["zucchini"]!!
                )
            ),
            "kitchen_cheese" to Shop(
                id = "kitchen_cheese",
                name = "Formaggeria",
                type = ShopType.KITCHEN,
                items = listOf(
                    allItems["parmesan"]!!,
                    allItems["mozzarella"]!!,
                    allItems["pecorino"]!!,
                    allItems["ricotta"]!!,
                    allItems["gorgonzola"]!!
                )
            ),
            "kitchen_meat" to Shop(
                id = "kitchen_meat",
                name = "Salumeria",
                type = ShopType.KITCHEN,
                items = listOf(
                    allItems["pancetta"]!!,
                    allItems["guanciale"]!!,
                    allItems["prosciutto"]!!,
                    allItems["mortadella"]!!
                )
            ),
            "kitchen_seafood" to Shop(
                id = "kitchen_seafood",
                name = "Pescheria",
                type = ShopType.KITCHEN,
                items = listOf(
                    allItems["anchovy"]!!,
                    allItems["clam"]!!,
                    allItems["shrimp"]!!,
                    allItems["calamari"]!!,
                    allItems["bottarga"]!!,
                    allItems["squid_ink"]!!
                )
            ),
            "kitchen_premium" to Shop(
                id = "kitchen_premium",
                name = "Chef's Selection",
                type = ShopType.KITCHEN,
                items = listOf(
                    allItems["saffron"]!!,
                    allItems["truffle"]!!,
                    allItems["mushroom"]!!,
                    allItems["pine_nuts"]!!,
                    allItems["artichoke"]!!,
                    allItems["white_wine"]!!
                )
            ),

            // ===================
            // BATTLE SHOPS
            // ===================
            "battle_basic" to Shop(
                id = "battle_basic",
                name = "Battle Supply",
                type = ShopType.BATTLE,
                items = listOf(
                    allItems["x_attack"]!!,
                    allItems["x_defense"]!!,
                    allItems["x_speed"]!!,
                    allItems["dire_hit"]!!,
                    allItems["guard_spec"]!!,
                    allItems["fluffy_tail"]!!
                )
            ),
            "battle_premium" to Shop(
                id = "battle_premium",
                name = "Elite Battle Shop",
                type = ShopType.BATTLE,
                items = listOf(
                    allItems["x_attack"]!!,
                    allItems["x_defense"]!!,
                    allItems["x_speed"]!!,
                    allItems["x_accuracy"]!!,
                    allItems["x_sp_atk"]!!,
                    allItems["x_sp_def"]!!,
                    allItems["dire_hit"]!!,
                    allItems["guard_spec"]!!,
                    allItems["focus_band"]!!,
                    allItems["leftovers"]!!,
                    allItems["quick_claw"]!!,
                    allItems["life_orb"]!!
                )
            ),
            "battle_choice" to Shop(
                id = "battle_choice",
                name = "Choice Items Boutique",
                type = ShopType.BATTLE,
                items = listOf(
                    allItems["choice_band"]!!,
                    allItems["choice_specs"]!!,
                    allItems["choice_scarf"]!!,
                    allItems["life_orb"]!!,
                    allItems["leftovers"]!!
                )
            ),

            // ===================
            // REGIONAL SPECIALTY SHOPS
            // ===================
            "specialty_napoli" to Shop(
                id = "specialty_napoli",
                name = "Napoli Specialties",
                type = ShopType.SPECIALTY,
                items = listOf(
                    allItems["neapolitan_yeast"]!!,
                    allItems["vesuvio_salt"]!!,
                    allItems["tomato"]!!,
                    allItems["mozzarella"]!!,
                    allItems["basil"]!!,
                    allItems["olive_oil"]!!
                )
            ),
            "specialty_bologna" to Shop(
                id = "specialty_bologna",
                name = "Bologna Specialties",
                type = ShopType.SPECIALTY,
                items = listOf(
                    allItems["bolognese_ragu"]!!,
                    allItems["mortadella"]!!,
                    allItems["parmesan"]!!,
                    allItems["egg"]!!,
                    allItems["flour"]!!
                )
            ),
            "specialty_roma" to Shop(
                id = "specialty_roma",
                name = "Roman Delicacies",
                type = ShopType.SPECIALTY,
                items = listOf(
                    allItems["cacio_cheese"]!!,
                    allItems["roman_artichoke"]!!,
                    allItems["guanciale"]!!,
                    allItems["pecorino"]!!,
                    allItems["black_pepper"]!!
                )
            ),
            "specialty_sicilia" to Shop(
                id = "specialty_sicilia",
                name = "Sicilian Treasures",
                type = ShopType.SPECIALTY,
                items = listOf(
                    allItems["pistacchio"]!!,
                    allItems["bottarga"]!!,
                    allItems["eggplant"]!!,
                    allItems["ricotta"]!!,
                    allItems["anchovy"]!!,
                    allItems["red_pepper"]!!
                )
            ),
            "specialty_venezia" to Shop(
                id = "specialty_venezia",
                name = "Venetian Market",
                type = ShopType.SPECIALTY,
                items = listOf(
                    allItems["squid_ink"]!!,
                    allItems["radicchio"]!!,
                    allItems["clam"]!!,
                    allItems["shrimp"]!!,
                    allItems["calamari"]!!
                )
            ),
            "specialty_liguria" to Shop(
                id = "specialty_liguria",
                name = "Ligurian Coast Shop",
                type = ShopType.SPECIALTY,
                items = listOf(
                    allItems["pesto_genovese"]!!,
                    allItems["focaccia_herbs"]!!,
                    allItems["pine_nuts"]!!,
                    allItems["basil"]!!,
                    allItems["olive_oil"]!!
                )
            )
        )
    }
}

/**
 * Represents a shop with its inventory.
 */
data class Shop(
    val id: String,
    val name: String,
    val type: ShopType,
    val items: List<ShopItem>
)

/**
 * Represents an item available in a shop.
 */
data class ShopItem(
    val id: String,
    val name: String,
    val description: String,
    val buyPrice: Int,
    val sellPrice: Int,
    val category: ItemCategory,
    val stock: Int = 99
)
