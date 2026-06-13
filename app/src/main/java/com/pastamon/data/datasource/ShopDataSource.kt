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
            "escape_rope" to fromCatalog("escape_rope", stock = 20),
            "repel" to fromCatalog("repel", stock = 30),
            "super_repel" to fromCatalog("super_repel", stock = 20),
            "max_repel" to fromCatalog("max_repel", stock = 15),

            // ===================
            // KITCHEN INGREDIENTS
            // ===================
            "flour" to fromCatalog("flour", stock = 99),
            "egg" to fromCatalog("egg", stock = 99),
            "tomato" to fromCatalog("tomato", stock = 50),
            "olive_oil" to fromCatalog("olive_oil", stock = 30),
            "garlic" to fromCatalog("garlic", stock = 99),
            "basil" to fromCatalog("basil", stock = 50),
            "parmesan" to fromCatalog("parmesan", stock = 20),
            "mozzarella" to fromCatalog("mozzarella", stock = 25),
            "pecorino" to fromCatalog("pecorino", stock = 20),
            "pancetta" to fromCatalog("pancetta", stock = 20),
            "guanciale" to fromCatalog("guanciale", stock = 15),
            "prosciutto" to fromCatalog("prosciutto", stock = 15),
            "cream" to fromCatalog("cream", stock = 40),
            "white_wine" to fromCatalog("white_wine", stock = 25),
            "red_pepper" to fromCatalog("red_pepper", stock = 40),
            "black_pepper" to fromCatalog("black_pepper", stock = 50),
            "saffron" to fromCatalog("saffron", stock = 5),
            "truffle" to fromCatalog("truffle", stock = 3),
            "anchovy" to fromCatalog("anchovy", stock = 30),
            "clam" to fromCatalog("clam", stock = 20),
            "shrimp" to fromCatalog("shrimp", stock = 20),
            "calamari" to fromCatalog("calamari", stock = 20),
            "mushroom" to fromCatalog("mushroom", stock = 15),
            "artichoke" to fromCatalog("artichoke", stock = 20),
            "zucchini" to fromCatalog("zucchini", stock = 40),
            "eggplant" to fromCatalog("eggplant", stock = 35),
            "spinach" to fromCatalog("spinach", stock = 40),
            "pine_nuts" to fromCatalog("pine_nuts", stock = 20),
            "ricotta" to fromCatalog("ricotta", stock = 25),
            "gorgonzola" to fromCatalog("gorgonzola", stock = 15),

            // ===================
            // BATTLE ITEMS
            // ===================
            "x_attack" to fromCatalog("x_attack", stock = 30),
            "x_defense" to fromCatalog("x_defense", stock = 30),
            "x_speed" to fromCatalog("x_speed", stock = 30),
            "x_accuracy" to fromCatalog("x_accuracy", stock = 20),
            "x_sp_atk" to fromCatalog("x_sp_atk", stock = 30),
            "x_sp_def" to fromCatalog("x_sp_def", stock = 30),
            "dire_hit" to fromCatalog("dire_hit", stock = 20),
            "guard_spec" to fromCatalog("guard_spec", stock = 20),
            "fluffy_tail" to fromCatalog("fluffy_tail", stock = 10),

            // ===================
            // HELD ITEMS
            // ===================
            "focus_band" to fromCatalog("focus_band", stock = 5),
            "leftovers" to fromCatalog("leftovers", stock = 3),
            "quick_claw" to fromCatalog("quick_claw", stock = 5),
            "choice_band" to fromCatalog("choice_band", stock = 2),
            "choice_specs" to fromCatalog("choice_specs", stock = 2),
            "choice_scarf" to fromCatalog("choice_scarf", stock = 2),
            "life_orb" to fromCatalog("life_orb", stock = 3),

            // ===================
            // REGIONAL SPECIALTY ITEMS
            // ===================
            // Napoli Region
            "neapolitan_yeast" to fromCatalog("neapolitan_yeast", stock = 10),
            "vesuvio_salt" to fromCatalog("vesuvio_salt", stock = 15),

            // Bologna Region
            "bolognese_ragu" to fromCatalog("bolognese_ragu", stock = 10),
            "mortadella" to fromCatalog("mortadella", stock = 15),

            // Roma Region
            "cacio_cheese" to fromCatalog("cacio_cheese", stock = 12),
            "roman_artichoke" to fromCatalog("roman_artichoke", stock = 15),

            // Sicilia Region
            "pistacchio" to fromCatalog("pistacchio", stock = 8),
            "bottarga" to fromCatalog("bottarga", stock = 5),

            // Venezia Region
            "squid_ink" to fromCatalog("squid_ink", stock = 10),
            "radicchio" to fromCatalog("radicchio", stock = 20),

            // Liguria Region
            "pesto_genovese" to fromCatalog("pesto_genovese", stock = 15),
            "focaccia_herbs" to fromCatalog("focaccia_herbs", stock = 25)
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
