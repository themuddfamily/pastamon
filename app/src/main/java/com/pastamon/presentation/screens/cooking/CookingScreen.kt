package com.pastamon.presentation.screens.cooking

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.LocalDining
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.pastamon.domain.model.cooking.Dish
import com.pastamon.domain.model.cooking.DishQuality
import com.pastamon.domain.model.cooking.Ingredient
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.SecondaryTomato

/**
 * Main Cooking Screen.
 * Displays the kitchen interface with recipe book, ingredients, cooking station, and lunch box.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CookingScreen(
    viewModel: CookingViewModel = hiltViewModel(),
    onNavigateBack: () -> Unit = {},
    onNavigateToRecipeBook: () -> Unit = {},
    onNavigateToMinigame: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    // Show minigame if active
    if (uiState.isMinigameActive) {
        CookingMinigameScreen(
            viewModel = viewModel,
            onComplete = { /* Result will be shown in dialog */ },
            onCancel = { viewModel.cancelCooking() }
        )
        return
    }

    // Show recipe book if requested
    if (uiState.showRecipeBook) {
        RecipeBookScreen(
            viewModel = viewModel,
            onNavigateBack = { viewModel.toggleRecipeBook(false) },
            onStartCooking = {
                viewModel.toggleRecipeBook(false)
                viewModel.startCooking()
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Kitchen",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryGolden.copy(alpha = 0.9f),
                    titleContentColor = Color(0xFF442B10)
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                CookingContent(
                    uiState = uiState,
                    viewModel = viewModel,
                    onOpenRecipeBook = { viewModel.toggleRecipeBook(true) },
                    onStartCooking = { viewModel.startCooking() }
                )
            }

            // Cooking Result Dialog
            if (uiState.cookingResult != null) {
                CookingResultDialog(
                    result = uiState.cookingResult!!,
                    onDismiss = { viewModel.clearCookingResult() }
                )
            }

            // Error Dialog
            if (uiState.errorMessage != null) {
                AlertDialog(
                    onDismissRequest = { viewModel.clearError() },
                    title = { Text("Error") },
                    text = { Text(uiState.errorMessage!!) },
                    confirmButton = {
                        TextButton(onClick = { viewModel.clearError() }) {
                            Text("OK")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun CookingContent(
    uiState: CookingUiState,
    viewModel: CookingViewModel,
    onOpenRecipeBook: () -> Unit,
    onStartCooking: () -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Recipe Book Button
        item {
            RecipeBookButton(
                recipesCount = uiState.discoveredRecipes.size,
                onClick = onOpenRecipeBook
            )
        }

        // Cooking Station
        item {
            CookingStationCard(
                selectedRecipe = uiState.selectedRecipe,
                hasIngredients = uiState.selectedRecipe?.let {
                    viewModel.hasIngredientsForRecipe(it)
                } ?: false,
                onStartCooking = onStartCooking,
                onSelectRecipe = onOpenRecipeBook
            )
        }

        // Ingredient Inventory
        item {
            IngredientInventorySection(
                ingredients = uiState.ingredients,
                ingredientDetails = uiState.ingredientDetails
            )
        }

        // Lunch Box
        item {
            LunchBoxSection(
                dishes = uiState.lunchBox,
                viewModel = viewModel,
                onUseDish = { dish -> viewModel.removeDishFromLunchBox(dish.recipeId) }
            )
        }
    }
}

@Composable
private fun RecipeBookButton(
    recipesCount: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = SecondaryTomato.copy(alpha = 0.9f)
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Book,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(32.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "Recipe Book",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "$recipesCount recipes discovered",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
            }
            Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.6f),
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun CookingStationCard(
    selectedRecipe: com.pastamon.domain.model.cooking.Recipe?,
    hasIngredients: Boolean,
    onStartCooking: () -> Unit,
    onSelectRecipe: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Cooking Station",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Pot/Pan Visualization
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF333333))
                    .border(4.dp, PrimaryGolden, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (selectedRecipe != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalDining,
                            contentDescription = null,
                            tint = PrimaryGolden,
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = selectedRecipe.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                    }
                } else {
                    Text(
                        text = "Select\nRecipe",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (selectedRecipe != null) {
                Text(
                    text = selectedRecipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                if (!hasIngredients) {
                    Text(
                        text = "Missing ingredients!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onSelectRecipe,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.secondary
                        )
                    ) {
                        Text("Change")
                    }

                    Button(
                        onClick = onStartCooking,
                        enabled = hasIngredients,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PrimaryGolden
                        )
                    ) {
                        Text(
                            "Start Cooking",
                            color = Color(0xFF442B10)
                        )
                    }
                }
            } else {
                Button(
                    onClick = onSelectRecipe,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryGolden
                    )
                ) {
                    Text(
                        "Select Recipe",
                        color = Color(0xFF442B10)
                    )
                }
            }
        }
    }
}

@Composable
private fun IngredientInventorySection(
    ingredients: Map<String, Int>,
    ingredientDetails: Map<String, Ingredient>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Inventory,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ingredient Inventory",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (ingredients.isEmpty()) {
                Text(
                    text = "No ingredients in inventory",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ingredients.entries.toList()) { (ingredientId, count) ->
                        IngredientChip(
                            ingredient = ingredientDetails[ingredientId],
                            ingredientId = ingredientId,
                            count = count
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IngredientChip(
    ingredient: Ingredient?,
    ingredientId: String,
    count: Int
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = ingredient?.name ?: ingredientId,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "x$count",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

@Composable
private fun LunchBoxSection(
    dishes: List<Dish>,
    viewModel: CookingViewModel,
    onUseDish: (Dish) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LunchDining,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Lunch Box",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = "${dishes.size}/10",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (dishes.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No dishes stored\nCook something delicious!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.height(200.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(dishes) { dish ->
                        DishCard(
                            dish = dish,
                            viewModel = viewModel,
                            onUse = { onUseDish(dish) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DishCard(
    dish: Dish,
    viewModel: CookingViewModel,
    onUse: () -> Unit
) {
    val qualityColor = Color(viewModel.getQualityColor(dish.quality))
    val freshness = dish.getFreshness()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onUse),
        colors = CardDefaults.cardColors(
            containerColor = qualityColor.copy(alpha = 0.15f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Text(
                text = dish.recipeId,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = dish.quality.getDescription(),
                style = MaterialTheme.typography.labelSmall,
                color = qualityColor
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Freshness bar
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Fresh:",
                    style = MaterialTheme.typography.labelSmall
                )
                Spacer(modifier = Modifier.width(4.dp))
                LinearProgressIndicator(
                    progress = { freshness },
                    modifier = Modifier
                        .weight(1f)
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = when {
                        freshness > 0.6f -> Color(0xFF4CAF50)
                        freshness > 0.3f -> Color(0xFFFFA000)
                        else -> Color(0xFFF44336)
                    },
                    trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CookingResultDialog(
    result: com.pastamon.domain.model.cooking.CookingResult,
    onDismiss: () -> Unit
) {
    val qualityColor = when (result.dish.quality) {
        DishQuality.FAILED -> Color(0xFF666666)
        DishQuality.EDIBLE -> Color(0xFF8B4513)
        DishQuality.GOOD -> Color(0xFF228B22)
        DishQuality.EXCELLENT -> Color(0xFF4169E1)
        DishQuality.MASTERPIECE -> Color(0xFFFFD700)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Cooking Complete!",
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = result.dish.quality.getDescription(),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = qualityColor
                )

                Spacer(modifier = Modifier.height(16.dp))

                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        ScoreRow("Timing Bonus", result.timingBonus, 40)
                        ScoreRow("Temperature Bonus", result.temperatureBonus, 40)
                        ScoreRow("Ingredient Bonus", result.ingredientBonus, 20)

                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Total Score",
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${result.qualityScore}/100",
                                fontWeight = FontWeight.Bold,
                                color = qualityColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                val rewards = result.getBonusRewards()
                Text(
                    text = "+${rewards.experienceGain} Cooking XP",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (rewards.currencyGain > 0) {
                    Text(
                        text = "+${rewards.currencyGain} Coins",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (rewards.unlockNewRecipe) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "New Recipe Unlocked!",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD700)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGolden
                )
            ) {
                Text(
                    "Awesome!",
                    color = Color(0xFF442B10)
                )
            }
        }
    )
}

@Composable
private fun ScoreRow(
    label: String,
    score: Int,
    maxScore: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall
        )
        Text(
            text = "$score/$maxScore",
            style = MaterialTheme.typography.bodySmall
        )
    }
}
