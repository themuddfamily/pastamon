package com.pastamon.presentation.screens.newgame

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.presentation.navigation.Screen
import com.pastamon.presentation.screens.components.common.PastaButton
import com.pastamon.presentation.screens.components.common.PastaButtonVariant
import com.pastamon.presentation.screens.components.common.PastaConfirmDialog
import com.pastamon.presentation.screens.components.common.PastaDivider
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.PrimaryGoldenDark
import com.pastamon.presentation.theme.PrimaryWheat
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.TertiaryBasil
import com.pastamon.presentation.theme.TypeCheese
import com.pastamon.presentation.theme.TypeWheat
import kotlinx.coroutines.delay

/**
 * Data class representing a starter Pastamon option.
 */
data class StarterPastamon(
    val id: Int,
    val name: String,
    val primaryType: String,
    val secondaryType: String? = null,
    val description: String,
    val statFocus: String,
    val spriteInitials: String
)

/**
 * The three starter Pastamon options.
 */
val starterOptions = listOf(
    StarterPastamon(
        id = 1,
        name = "Spaghettini",
        primaryType = "Wheat",
        description = "A nimble strand of pasta that whips around with surprising speed. Its thin form allows it to dodge attacks with ease.",
        statFocus = "Speed Focused - Balanced",
        spriteInitials = "SP"
    ),
    StarterPastamon(
        id = 2,
        name = "Raviolito",
        primaryType = "Wheat",
        secondaryType = "Cheese",
        description = "A small stuffed pasta with a creamy cheese filling. Its pillowy exterior can absorb powerful hits.",
        statFocus = "Defense Focused - Special",
        spriteInitials = "RV"
    ),
    StarterPastamon(
        id = 3,
        name = "Pennette",
        primaryType = "Wheat",
        description = "A fierce tube-shaped pasta with ridged edges. It charges at opponents with tremendous force.",
        statFocus = "Attack Focused - Offensive",
        spriteInitials = "PN"
    )
)

/**
 * Starter Selection Screen.
 * Professor Barilla presents the three starter Pastamon options.
 */
@Composable
fun StarterSelectionScreen(
    navController: NavController,
    viewModel: NewGameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var showProfessorDialogue by remember { mutableStateOf(true) }
    var showStarters by remember { mutableStateOf(false) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    var showRivalDialogue by remember { mutableStateOf(false) }
    var dialogueIndex by remember { mutableIntStateOf(0) }

    val professorDialogues = listOf(
        "\"Ah, wonderful! Now comes the most important moment of your journey!\"",
        "\"Before you is a special selection - three young Pastamon, each with unique qualities.\"",
        "\"Choose wisely, for this Pastamon will be your partner through thick and thin... or should I say, through al dente and overcooked!\""
    )

    val rivalDialogues = listOf(
        "\"Hmph! So you chose ${uiState.selectedStarter?.name ?: "that one"}...\"",
        "\"Then I'll take ${getRivalChoice(uiState.selectedStarter?.id ?: 0).name}! It's clearly the superior choice!\"",
        "\"The name's Chef Rigatoni. Remember it, because I'll be the one to become the greatest Pastamon Chef!\"",
        "\"We'll see who's better soon enough. Later, rookie!\""
    )

    // Staged reveal
    LaunchedEffect(Unit) {
        delay(500)
        showStarters = true
    }

    // Navigate to the overworld only AFTER the save has been written. Calling
    // createNewGame() and navigating inline would pop this back-stack entry,
    // destroying the ViewModel and cancelling the in-flight database writes
    // before the starter is persisted.
    LaunchedEffect(Unit) {
        viewModel.navigationEvent.collect { event ->
            if (event is NewGameNavigationEvent.NavigateToOverworld) {
                navController.navigate(Screen.Overworld.route) {
                    popUpTo(Screen.Title.route) { inclusive = true }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        BackgroundCream,
                        PrimaryWheat.copy(alpha = 0.2f),
                        BackgroundCream
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Title
            Text(
                text = "Choose Your Partner",
                style = MaterialTheme.typography.headlineMedium,
                color = PrimaryGoldenDark,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Professor Dialogue
            AnimatedVisibility(
                visible = showProfessorDialogue && !showRivalDialogue,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                DialogueBox(
                    speaker = "Professor Barilla",
                    text = professorDialogues.getOrElse(dialogueIndex) { "" },
                    onAdvance = {
                        if (dialogueIndex < professorDialogues.lastIndex) {
                            dialogueIndex++
                        } else {
                            showProfessorDialogue = false
                        }
                    }
                )
            }

            // Rival Dialogue
            AnimatedVisibility(
                visible = showRivalDialogue,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                DialogueBox(
                    speaker = "Chef Rigatoni",
                    text = rivalDialogues.getOrElse(dialogueIndex) { "" },
                    speakerColor = SecondaryTomato,
                    onAdvance = {
                        if (dialogueIndex < rivalDialogues.lastIndex) {
                            dialogueIndex++
                        } else {
                            // Persist the save; navigation happens in the
                            // navigationEvent collector once writes complete.
                            viewModel.createNewGame()
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Starter Selection Area
            AnimatedVisibility(
                visible = showStarters && !showRivalDialogue,
                enter = fadeIn(tween(500)) + slideInVertically(
                    initialOffsetY = { 100 },
                    animationSpec = tween(500, easing = FastOutSlowInEasing)
                )
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Select a Pasta Bowl",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryGoldenDark.copy(alpha = 0.7f)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Pasta Bowls Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        starterOptions.forEach { starter ->
                            PastaBowl(
                                starter = starter,
                                isSelected = uiState.selectedStarter?.id == starter.id,
                                onClick = { viewModel.setSelectedStarter(starter) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Selected Starter Details
                    AnimatedVisibility(
                        visible = uiState.selectedStarter != null,
                        enter = fadeIn(tween(300)),
                        exit = fadeOut(tween(200))
                    ) {
                        uiState.selectedStarter?.let { starter ->
                            StarterDetailsCard(starter = starter)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Confirm Button
                    AnimatedVisibility(
                        visible = uiState.selectedStarter != null,
                        enter = fadeIn() + slideInVertically(initialOffsetY = { 50 })
                    ) {
                        PastaButton(
                            text = "Choose ${uiState.selectedStarter?.name ?: ""}",
                            onClick = { showConfirmDialog = true },
                            variant = PastaButtonVariant.PRIMARY,
                            modifier = Modifier.width(250.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Back Button (only if not showing rival dialogue)
            if (!showRivalDialogue) {
                PastaButton(
                    text = "Back",
                    onClick = { navController.popBackStack() },
                    variant = PastaButtonVariant.OUTLINED
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Confirmation Dialog
    if (showConfirmDialog) {
        PastaConfirmDialog(
            title = "Confirm Selection",
            message = "Are you sure you want ${uiState.selectedStarter?.name} as your partner Pastamon?",
            confirmText = "Yes!",
            dismissText = "Let me think...",
            onConfirm = {
                showConfirmDialog = false
                showStarters = false
                showProfessorDialogue = false
                showRivalDialogue = true
                dialogueIndex = 0
            },
            onDismiss = { showConfirmDialog = false }
        )
    }
}

/**
 * Dialogue box for character speeches.
 */
@Composable
private fun DialogueBox(
    speaker: String,
    text: String,
    speakerColor: Color = PrimaryGoldenDark,
    onAdvance: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onAdvance),
        colors = CardDefaults.cardColors(
            containerColor = BackgroundCream
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = speaker,
                style = MaterialTheme.typography.titleSmall,
                color = speakerColor,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Tap to continue...",
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryGoldenDark.copy(alpha = 0.5f),
                modifier = Modifier.align(Alignment.End)
            )
        }
    }
}

/**
 * Animated pasta bowl containing a starter Pastamon.
 */
@Composable
private fun PastaBowl(
    starter: StarterPastamon,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "bowlTransition")

    // Floating animation for selected bowl
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isSelected) 8f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatOffset"
    )

    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1.1f else 1f,
        animationSpec = tween(300),
        label = "scale"
    )

    val borderColor by animateColorAsState(
        targetValue = if (isSelected) SecondaryTomato else PrimaryGolden.copy(alpha = 0.5f),
        animationSpec = tween(300),
        label = "borderColor"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .padding(bottom = floatOffset.dp)
            .scale(scale)
    ) {
        // Bowl
        Box(
            modifier = Modifier
                .size(90.dp)
                .clip(CircleShape)
                .border(3.dp, borderColor, CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            PrimaryWheat,
                            PrimaryGolden
                        )
                    )
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            // Pastamon sprite placeholder
            Text(
                text = starter.spriteInitials,
                style = MaterialTheme.typography.headlineSmall,
                color = PrimaryGoldenDark,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "?",
            style = MaterialTheme.typography.titleMedium,
            color = if (isSelected) SecondaryTomato else PrimaryGoldenDark.copy(alpha = 0.7f),
            fontWeight = FontWeight.Bold
        )
    }
}

/**
 * Card showing details of the selected starter.
 */
@Composable
private fun StarterDetailsCard(starter: StarterPastamon) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = BackgroundCream
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Starter sprite placeholder
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                PrimaryWheat,
                                PrimaryGolden.copy(alpha = 0.7f)
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = starter.spriteInitials,
                    style = MaterialTheme.typography.headlineMedium,
                    color = PrimaryGoldenDark,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Name
            Text(
                text = starter.name,
                style = MaterialTheme.typography.titleLarge,
                color = PrimaryGoldenDark,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Types
            Row(
                horizontalArrangement = Arrangement.Center
            ) {
                TypeBadge(type = starter.primaryType)
                starter.secondaryType?.let { type ->
                    Spacer(modifier = Modifier.width(8.dp))
                    TypeBadge(type = type)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Description
            Text(
                text = starter.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            PastaDivider(modifier = Modifier.padding(vertical = 12.dp))

            // Stat Focus
            Text(
                text = starter.statFocus,
                style = MaterialTheme.typography.labelMedium,
                color = TertiaryBasil,
                fontWeight = FontWeight.SemiBold,
                fontStyle = FontStyle.Italic
            )
        }
    }
}

/**
 * Type badge showing the Pastamon type.
 */
@Composable
private fun TypeBadge(type: String) {
    val backgroundColor = when (type.lowercase()) {
        "wheat" -> TypeWheat
        "cheese" -> TypeCheese
        else -> PrimaryGolden
    }

    Surface(
        color = backgroundColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = type.uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

/**
 * Get the rival's starter choice based on the player's selection.
 * Rival always chooses the type-advantageous starter.
 */
private fun getRivalChoice(playerId: Int): StarterPastamon {
    return when (playerId) {
        1 -> starterOptions[1] // Player chose Spaghettini, rival takes Raviolito
        2 -> starterOptions[2] // Player chose Raviolito, rival takes Pennette
        3 -> starterOptions[0] // Player chose Pennette, rival takes Spaghettini
        else -> starterOptions[0]
    }
}
