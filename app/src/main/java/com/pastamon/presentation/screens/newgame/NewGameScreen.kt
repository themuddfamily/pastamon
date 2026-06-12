package com.pastamon.presentation.screens.newgame

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.pastamon.presentation.navigation.Screen
import com.pastamon.presentation.screens.components.common.PastaButton
import com.pastamon.presentation.screens.components.common.PastaButtonVariant
import com.pastamon.presentation.screens.components.common.PastaDivider
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.PrimaryGoldenDark
import com.pastamon.presentation.theme.PrimaryWheat
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.TertiaryBasil
import kotlinx.coroutines.delay

/**
 * New Game introductory screen.
 * Displays a welcome message from Professor Barilla and introduces the world.
 */
@Composable
fun NewGameScreen(
    navController: NavController
) {
    var showWelcome by remember { mutableStateOf(false) }
    var showProfessor by remember { mutableStateOf(false) }
    var showIntroText by remember { mutableStateOf(false) }
    var showButton by remember { mutableStateOf(false) }

    // Staged reveal animation
    LaunchedEffect(Unit) {
        delay(300)
        showWelcome = true
        delay(500)
        showProfessor = true
        delay(800)
        showIntroText = true
        delay(600)
        showButton = true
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
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Welcome text
            AnimatedVisibility(
                visible = showWelcome,
                enter = fadeIn(tween(500)) + slideInVertically(
                    initialOffsetY = { -50 },
                    animationSpec = tween(500, easing = FastOutSlowInEasing)
                )
            ) {
                Text(
                    text = "Welcome to the World of",
                    style = MaterialTheme.typography.headlineMedium,
                    color = PrimaryGoldenDark,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            AnimatedVisibility(
                visible = showWelcome,
                enter = fadeIn(tween(500, delayMillis = 200)) + slideInVertically(
                    initialOffsetY = { -30 },
                    animationSpec = tween(500, delayMillis = 200, easing = FastOutSlowInEasing)
                )
            ) {
                Text(
                    text = "PASTAMON",
                    style = MaterialTheme.typography.displayMedium.copy(
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = SecondaryTomato,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Professor portrait placeholder
            AnimatedVisibility(
                visible = showProfessor,
                enter = fadeIn(tween(600))
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Professor avatar placeholder
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        PrimaryWheat,
                                        PrimaryGolden
                                    )
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "PB",
                            style = MaterialTheme.typography.displaySmall,
                            color = PrimaryGoldenDark,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Professor Barilla",
                        style = MaterialTheme.typography.titleLarge,
                        color = PrimaryGoldenDark,
                        fontWeight = FontWeight.SemiBold
                    )

                    Text(
                        text = "World-renowned Pastamon Researcher",
                        style = MaterialTheme.typography.bodyMedium,
                        color = PrimaryGoldenDark.copy(alpha = 0.7f),
                        fontStyle = FontStyle.Italic
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Introduction text
            AnimatedVisibility(
                visible = showIntroText,
                enter = fadeIn(tween(800))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    PastaDivider(modifier = Modifier.padding(vertical = 16.dp))

                    DialogueText(
                        text = "\"Ah, buongiorno! Welcome, young chef!\""
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DialogueText(
                        text = "\"My name is Professor Barilla. I study the magnificent creatures known as Pastamon - living pasta beings that inhabit our world!\""
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DialogueText(
                        text = "\"This world is vast and filled with countless Pastamon species - from the humble Spaghettini to the legendary Lasagnon!\""
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    DialogueText(
                        text = "\"Your journey is about to begin. You will catch Pastamon, cook delicious dishes, battle other chefs, and perhaps even become the greatest Pastamon Chef the world has ever seen!\""
                    )

                    PastaDivider(modifier = Modifier.padding(vertical = 16.dp))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Begin journey button
            AnimatedVisibility(
                visible = showButton,
                enter = fadeIn(tween(500)) + slideInVertically(
                    initialOffsetY = { 50 },
                    animationSpec = tween(500, easing = FastOutSlowInEasing)
                )
            ) {
                PastaButton(
                    text = "Begin Your Journey",
                    onClick = { navController.navigate(Screen.CharacterCreation.route) },
                    variant = PastaButtonVariant.PRIMARY
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/**
 * Styled dialogue text for the professor's speech.
 */
@Composable
private fun DialogueText(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center,
        modifier = modifier.fillMaxWidth()
    )
}
