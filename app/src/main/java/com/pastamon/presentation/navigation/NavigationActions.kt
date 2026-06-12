package com.pastamon.presentation.navigation

import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.NavOptionsBuilder

/**
 * Navigation helper class containing all navigation actions for the Pastamon app.
 * Provides type-safe navigation methods with proper argument handling.
 */
class NavigationActions(private val navController: NavController) {

    // ===== Main Menu Navigation =====

    fun navigateToTitle(clearBackStack: Boolean = false) {
        if (clearBackStack) {
            navController.navigate(Screen.Title.route) {
                popUpTo(0) { inclusive = true }
            }
        } else {
            navController.navigate(Screen.Title.route)
        }
    }

    fun navigateToNewGame() {
        navController.navigate(Screen.NewGame.route)
    }

    fun navigateToCharacterCreation() {
        navController.navigate(Screen.CharacterCreation.route)
    }

    fun navigateToStarterSelection() {
        navController.navigate(Screen.StarterSelection.route)
    }

    // ===== Core Gameplay Navigation =====

    fun navigateToOverworld(clearBackStack: Boolean = false) {
        if (clearBackStack) {
            navController.navigate(Screen.Overworld.route) {
                popUpTo(Screen.Title.route) { inclusive = false }
            }
        } else {
            navController.navigate(Screen.Overworld.route)
        }
    }

    fun navigateToBattle(enemyTrainerId: String? = null, wildPastamonId: Int? = null) {
        val route = Screen.Battle.createRoute(enemyTrainerId, wildPastamonId)
        navController.navigate(route)
    }

    // ===== Menu Navigation =====

    fun navigateToMenu() {
        navController.navigate(Screen.Menu.route)
    }

    fun navigateToPastamonList() {
        navController.navigate(Screen.PastamonList.route)
    }

    fun navigateToPastamonDetail(pastamonId: Long) {
        navController.navigate(Screen.PastamonDetail.createRoute(pastamonId))
    }

    fun navigateToBag() {
        navController.navigate(Screen.Bag.route)
    }

    fun navigateToPastadex() {
        navController.navigate(Screen.Pastadex.route)
    }

    fun navigateToPastadexDetail(speciesId: Int) {
        navController.navigate(Screen.PastadexDetail.createRoute(speciesId))
    }

    fun navigateToTeam() {
        navController.navigate(Screen.Team.route)
    }

    // ===== Cooking System Navigation =====

    fun navigateToCooking() {
        navController.navigate(Screen.Cooking.route)
    }

    fun navigateToCookingMinigame(recipeId: String) {
        navController.navigate(Screen.CookingMinigame.createRoute(recipeId))
    }

    fun navigateToRecipeBook() {
        navController.navigate(Screen.RecipeBook.route)
    }

    // ===== Restaurant Navigation =====

    fun navigateToRestaurant() {
        navController.navigate(Screen.Restaurant.route)
    }

    fun navigateToRestaurantBuild() {
        navController.navigate(Screen.RestaurantBuild.route)
    }

    // ===== Other Gameplay Navigation =====

    fun navigateToFusion() {
        navController.navigate(Screen.Fusion.route)
    }

    fun navigateToShop(shopId: String) {
        navController.navigate(Screen.Shop.createRoute(shopId))
    }

    fun navigateToDialogue(dialogueId: String) {
        navController.navigate(Screen.Dialogue.createRoute(dialogueId))
    }

    // ===== Settings Navigation =====

    fun navigateToSaveLoad() {
        navController.navigate(Screen.SaveLoad.route)
    }

    fun navigateToOptions() {
        navController.navigate(Screen.Options.route)
    }

    // ===== Back Navigation =====

    fun navigateBack(): Boolean {
        return navController.popBackStack()
    }

    fun navigateBackToOverworld() {
        navController.popBackStack(Screen.Overworld.route, inclusive = false)
    }

    fun navigateBackToMenu() {
        navController.popBackStack(Screen.Menu.route, inclusive = false)
    }
}

// ===== NavController Extension Functions =====

/**
 * Navigate to the title screen, optionally clearing the entire back stack.
 */
fun NavController.navigateToTitle(clearBackStack: Boolean = false) {
    if (clearBackStack) {
        navigate(Screen.Title.route) {
            popUpTo(0) { inclusive = true }
        }
    } else {
        navigate(Screen.Title.route)
    }
}

/**
 * Navigate to the overworld screen.
 */
fun NavController.navigateToOverworld(clearBackStack: Boolean = false) {
    if (clearBackStack) {
        navigate(Screen.Overworld.route) {
            popUpTo(Screen.Title.route) { inclusive = false }
        }
    } else {
        navigate(Screen.Overworld.route)
    }
}

/**
 * Navigate to a battle with optional enemy trainer or wild Pastamon.
 */
fun NavController.navigateToBattle(enemyTrainerId: String? = null, wildPastamonId: Int? = null) {
    navigate(Screen.Battle.createRoute(enemyTrainerId, wildPastamonId))
}

/**
 * Navigate to Pastamon detail screen.
 */
fun NavController.navigateToPastamonDetail(pastamonId: Long) {
    navigate(Screen.PastamonDetail.createRoute(pastamonId))
}

/**
 * Navigate to Pastadex detail screen.
 */
fun NavController.navigateToPastadexDetail(speciesId: Int) {
    navigate(Screen.PastadexDetail.createRoute(speciesId))
}

/**
 * Navigate to cooking minigame with a specific recipe.
 */
fun NavController.navigateToCookingMinigame(recipeId: String) {
    navigate(Screen.CookingMinigame.createRoute(recipeId))
}

/**
 * Navigate to a shop with specific shop ID.
 */
fun NavController.navigateToShop(shopId: String) {
    navigate(Screen.Shop.createRoute(shopId))
}

/**
 * Navigate to dialogue screen with specific dialogue ID.
 */
fun NavController.navigateToDialogue(dialogueId: String) {
    navigate(Screen.Dialogue.createRoute(dialogueId))
}

/**
 * Navigate back to the overworld, popping all screens above it.
 */
fun NavController.navigateBackToOverworld() {
    popBackStack(Screen.Overworld.route, inclusive = false)
}

/**
 * Navigate with single top behavior to avoid duplicate destinations.
 */
fun NavController.navigateSingleTop(route: String) {
    navigate(route) {
        launchSingleTop = true
    }
}

/**
 * Navigate and clear the back stack up to (but not including) the specified route.
 */
fun NavController.navigateAndClearTo(route: String, popUpToRoute: String, inclusive: Boolean = false) {
    navigate(route) {
        popUpTo(popUpToRoute) {
            this.inclusive = inclusive
        }
    }
}
