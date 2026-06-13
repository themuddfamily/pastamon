package com.pastamon.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.pastamon.presentation.screens.battle.BattleScreen
import com.pastamon.presentation.screens.cooking.CookingMinigameScreen
import com.pastamon.presentation.screens.cooking.CookingScreen
import com.pastamon.presentation.screens.cooking.CookingViewModel
import com.pastamon.presentation.screens.cooking.RecipeBookScreen
import com.pastamon.presentation.screens.dialogue.DialogueDataSource
import com.pastamon.presentation.screens.dialogue.DialogueScreen
import com.pastamon.presentation.screens.fusion.FusionScreen
import com.pastamon.presentation.screens.menu.BagScreen
import com.pastamon.presentation.screens.menu.MenuScreen
import com.pastamon.presentation.screens.menu.OptionsScreen
import com.pastamon.presentation.screens.menu.PastamonDetailScreen
import com.pastamon.presentation.screens.menu.TeamScreen
import com.pastamon.presentation.screens.newgame.CharacterCreationScreen
import com.pastamon.presentation.screens.newgame.NewGameScreen
import com.pastamon.presentation.screens.newgame.StarterSelectionScreen
import com.pastamon.presentation.screens.overworld.OverworldScreen
import com.pastamon.presentation.screens.pastadex.PastadexDetailScreen
import com.pastamon.presentation.screens.pastadex.PastadexScreen
import com.pastamon.presentation.screens.restaurant.RestaurantScreen
import com.pastamon.presentation.screens.shop.ShopScreen
import com.pastamon.presentation.screens.title.TitleScreen

/**
 * Main navigation graph for the Pastamon application.
 * Sets up all screen destinations and handles argument passing.
 */
@Composable
fun PastamonNavGraph(
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Title.route
) {
    val navigationActions = remember(navController) {
        NavigationActions(navController)
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        // Main Menu Screens
        composable(Screen.Title.route) {
            TitleScreen(navController = navController)
        }

        composable(Screen.NewGame.route) {
            NewGameScreen(navController = navController)
        }

        composable(Screen.CharacterCreation.route) { backStackEntry ->
            // Share one NewGameViewModel across the whole creation flow by
            // scoping it to the new_game back stack entry; a per-destination
            // instance would lose the entered name/appearance between screens.
            val newGameEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.NewGame.route)
            }
            CharacterCreationScreen(
                navController = navController,
                viewModel = hiltViewModel(newGameEntry)
            )
        }

        composable(Screen.StarterSelection.route) { backStackEntry ->
            val newGameEntry = remember(backStackEntry) {
                navController.getBackStackEntry(Screen.NewGame.route)
            }
            StarterSelectionScreen(
                navController = navController,
                viewModel = hiltViewModel(newGameEntry)
            )
        }

        // Core Gameplay Screens
        composable(Screen.Overworld.route) {
            OverworldScreen(navController = navController)
        }

        composable(
            route = Screen.Battle.routeWithArgs,
            arguments = listOf(
                navArgument(Screen.Battle.ARG_ENEMY_TRAINER_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
                navArgument(Screen.Battle.ARG_WILD_PASTAMON_ID) {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) { backStackEntry ->
            BattleScreen(
                navController = navController
            )
        }

        // Menu Screens
        composable(Screen.Menu.route) {
            MenuScreen(
                navController = navController,
                onDismiss = { navController.popBackStack() }
            )
        }

        composable(Screen.PastamonList.route) {
            // TODO: Replace with PastamonListScreen
            PlaceholderScreen(screenName = "Pastamon List")
        }

        composable(
            route = Screen.PastamonDetail.routeWithArgs,
            arguments = listOf(
                navArgument(Screen.PastamonDetail.ARG_PASTAMON_ID) {
                    type = NavType.LongType
                }
            )
        ) { backStackEntry ->
            val pastamonId = backStackEntry.arguments?.getLong(Screen.PastamonDetail.ARG_PASTAMON_ID) ?: 0L
            PastamonDetailScreen(
                navController = navController,
                pastamonId = pastamonId
            )
        }

        composable(Screen.Bag.route) {
            BagScreen(navController = navController)
        }

        composable(Screen.Pastadex.route) {
            PastadexScreen(navController = navController)
        }

        composable(
            route = Screen.PastadexDetail.routeWithArgs,
            arguments = listOf(
                navArgument(Screen.PastadexDetail.ARG_SPECIES_ID) {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->
            val speciesId = backStackEntry.arguments?.getInt(Screen.PastadexDetail.ARG_SPECIES_ID) ?: 0
            PastadexDetailScreen(
                navController = navController,
                speciesId = speciesId
            )
        }

        composable(Screen.Team.route) {
            TeamScreen(navController = navController)
        }

        // Cooking System Screens
        composable(Screen.Cooking.route) {
            CookingScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.CookingMinigame.routeWithArgs,
            arguments = listOf(
                navArgument(Screen.CookingMinigame.ARG_RECIPE_ID) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val recipeId = backStackEntry.arguments?.getString(Screen.CookingMinigame.ARG_RECIPE_ID) ?: ""
            val viewModel: CookingViewModel = hiltViewModel()
            val uiState by viewModel.uiState.collectAsState()

            // Start the minigame for the requested recipe once recipes have loaded
            LaunchedEffect(uiState.discoveredRecipes) {
                if (!uiState.isMinigameActive && uiState.cookingResult == null &&
                    uiState.discoveredRecipes.isNotEmpty()
                ) {
                    viewModel.selectRecipe(recipeId)
                    viewModel.startCooking()
                }
            }

            // Leave the minigame once cooking has finished
            LaunchedEffect(uiState.cookingResult) {
                if (uiState.cookingResult != null) {
                    navController.popBackStack()
                }
            }

            CookingMinigameScreen(
                viewModel = viewModel,
                onComplete = { navController.popBackStack() },
                onCancel = {
                    viewModel.cancelCooking()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.RecipeBook.route) {
            val viewModel: CookingViewModel = hiltViewModel()
            RecipeBookScreen(
                viewModel = viewModel,
                onNavigateBack = { navController.popBackStack() },
                onStartCooking = {
                    viewModel.uiState.value.selectedRecipe?.let { recipe ->
                        navController.navigate(Screen.CookingMinigame.createRoute(recipe.id))
                    }
                }
            )
        }

        // Restaurant Screens
        composable(Screen.Restaurant.route) {
            RestaurantScreen()
        }

        composable(Screen.RestaurantBuild.route) {
            // TODO: Replace with RestaurantBuildScreen
            PlaceholderScreen(screenName = "Restaurant Build")
        }

        // Other Gameplay Screens
        composable(Screen.Fusion.route) {
            FusionScreen(navController = navController)
        }

        composable(
            route = Screen.Shop.routeWithArgs,
            arguments = listOf(
                navArgument(Screen.Shop.ARG_SHOP_ID) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val shopId = backStackEntry.arguments?.getString(Screen.Shop.ARG_SHOP_ID) ?: ""
            ShopScreen(
                shopId = shopId,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.Dialogue.routeWithArgs,
            arguments = listOf(
                navArgument(Screen.Dialogue.ARG_DIALOGUE_ID) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val dialogueId = backStackEntry.arguments?.getString(Screen.Dialogue.ARG_DIALOGUE_ID) ?: ""
            val dialogue = DialogueDataSource.getDialogueById(dialogueId)
            if (dialogue != null) {
                DialogueScreen(
                    dialogue = dialogue,
                    onComplete = { navController.popBackStack() }
                )
            } else {
                // Unknown dialogue ID - return to the previous screen
                LaunchedEffect(dialogueId) {
                    navController.popBackStack()
                }
            }
        }

        // Settings Screens
        composable(Screen.SaveLoad.route) {
            // TODO: Replace with SaveLoadScreen
            PlaceholderScreen(screenName = "Save/Load")
        }

        composable(Screen.Options.route) {
            OptionsScreen(navController = navController)
        }
    }
}

/**
 * Placeholder composable for screens that haven't been implemented yet.
 */
@Composable
private fun PlaceholderScreen(screenName: String) {
    androidx.compose.foundation.layout.Box(
        modifier = androidx.compose.ui.Modifier.fillMaxSize(),
        contentAlignment = androidx.compose.ui.Alignment.Center
    ) {
        androidx.compose.material3.Text(
            text = "$screenName Screen",
            style = androidx.compose.material3.MaterialTheme.typography.headlineMedium
        )
    }
}

