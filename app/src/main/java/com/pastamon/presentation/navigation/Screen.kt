package com.pastamon.presentation.navigation

/**
 * Sealed class defining all screens in the Pastamon application.
 * Each screen has a route string used for navigation.
 */
sealed class Screen(val route: String) {

    // Main Menu Screens
    data object Title : Screen("title")
    data object NewGame : Screen("new_game")
    data object CharacterCreation : Screen("character_creation")
    data object StarterSelection : Screen("starter_selection")

    // Core Gameplay Screens
    data object Overworld : Screen("overworld")

    data object Battle : Screen("battle") {
        const val ARG_ENEMY_TRAINER_ID = "enemyTrainerId"
        const val ARG_WILD_PASTAMON_ID = "wildPastamonId"

        fun createRoute(enemyTrainerId: String? = null, wildPastamonId: Int? = null): String {
            return buildString {
                append(route)
                val params = mutableListOf<String>()
                enemyTrainerId?.let { params.add("$ARG_ENEMY_TRAINER_ID=$it") }
                wildPastamonId?.let { params.add("$ARG_WILD_PASTAMON_ID=$it") }
                if (params.isNotEmpty()) {
                    append("?${params.joinToString("&")}")
                }
            }
        }

        val routeWithArgs = "$route?$ARG_ENEMY_TRAINER_ID={$ARG_ENEMY_TRAINER_ID}&$ARG_WILD_PASTAMON_ID={$ARG_WILD_PASTAMON_ID}"
    }

    // Menu Screens
    data object Menu : Screen("menu")
    data object PastamonList : Screen("pastamon_list")

    data object PastamonDetail : Screen("pastamon_detail") {
        const val ARG_PASTAMON_ID = "pastamonId"

        fun createRoute(pastamonId: Long): String = "$route/$pastamonId"

        val routeWithArgs = "$route/{$ARG_PASTAMON_ID}"
    }

    data object Bag : Screen("bag")
    data object Pastadex : Screen("pastadex")

    data object PastadexDetail : Screen("pastadex_detail") {
        const val ARG_SPECIES_ID = "speciesId"

        fun createRoute(speciesId: Int): String = "$route/$speciesId"

        val routeWithArgs = "$route/{$ARG_SPECIES_ID}"
    }

    data object Team : Screen("team")

    // Cooking System Screens
    data object Cooking : Screen("cooking")

    data object CookingMinigame : Screen("cooking_minigame") {
        const val ARG_RECIPE_ID = "recipeId"

        fun createRoute(recipeId: String): String = "$route/$recipeId"

        val routeWithArgs = "$route/{$ARG_RECIPE_ID}"
    }

    data object RecipeBook : Screen("recipe_book")

    // Restaurant Screens
    data object Restaurant : Screen("restaurant")
    data object RestaurantBuild : Screen("restaurant_build")

    // Other Gameplay Screens
    data object Fusion : Screen("fusion")

    data object Shop : Screen("shop") {
        const val ARG_SHOP_ID = "shopId"

        fun createRoute(shopId: String): String = "$route/$shopId"

        val routeWithArgs = "$route/{$ARG_SHOP_ID}"
    }

    data object Dialogue : Screen("dialogue") {
        const val ARG_DIALOGUE_ID = "dialogueId"

        fun createRoute(dialogueId: String): String = "$route/$dialogueId"

        val routeWithArgs = "$route/{$ARG_DIALOGUE_ID}"
    }

    // Settings Screens
    data object SaveLoad : Screen("save_load")
    data object Options : Screen("options")
}
