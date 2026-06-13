package com.pastamon.presentation.screens.title

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.presentation.navigation.Screen
import com.pastamon.presentation.screens.components.common.PastaButton
import com.pastamon.presentation.screens.components.common.PastaButtonVariant
import com.pastamon.presentation.screens.components.common.PastaConfirmDialog
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.PrimaryGoldenDark
import com.pastamon.presentation.theme.PrimaryWheat
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.TertiaryBasil
import kotlin.math.cos
import kotlin.math.sin

/**
 * Title screen composable - the main entry point of the game.
 * Displays the game logo, tagline, and main menu options.
 * Features an animated background with pasta-themed elements.
 */
@Composable
fun TitleScreen(
    navController: NavController,
    viewModel: TitleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var showOverwriteDialog by remember { mutableStateOf(false) }

    // Handle navigation events
    LaunchedEffect(viewModel) {
        viewModel.navigationEvent.collect { event ->
            when (event) {
                is TitleNavigationEvent.NavigateToNewGame -> {
                    navController.navigate(Screen.NewGame.route)
                }
                is TitleNavigationEvent.NavigateToContinue -> {
                    navController.navigate(Screen.Overworld.route)
                }
                is TitleNavigationEvent.NavigateToOptions -> {
                    navController.navigate(Screen.Options.route)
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
                        PrimaryWheat.copy(alpha = 0.3f),
                        BackgroundCream
                    )
                )
            )
    ) {
        // Animated background
        PastaAnimatedBackground(
            modifier = Modifier.fillMaxSize()
        )

        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.weight(0.5f))

            // Game Logo/Title
            GameLogo()

            Spacer(modifier = Modifier.height(48.dp))

            // Menu Buttons
            MenuButtons(
                saveExists = uiState.saveExists,
                isLoading = uiState.isLoading,
                onNewGameClick = {
                    if (uiState.saveExists) {
                        showOverwriteDialog = true
                    } else {
                        viewModel.onNewGameClicked()
                    }
                },
                onContinueClick = { viewModel.onContinueClicked() },
                onOptionsClick = { viewModel.onOptionsClicked() }
            )

            Spacer(modifier = Modifier.weight(1f))

            // Version number
            Text(
                text = uiState.versionNumber,
                style = MaterialTheme.typography.labelSmall,
                color = PrimaryGoldenDark.copy(alpha = 0.6f)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Overwrite save confirmation dialog
    if (showOverwriteDialog) {
        PastaConfirmDialog(
            title = "Start New Game?",
            message = "Starting a new game will overwrite your existing save data. Are you sure you want to continue?",
            confirmText = "New Game",
            dismissText = "Cancel",
            onConfirm = {
                showOverwriteDialog = false
                viewModel.deleteSaveFile()
                viewModel.onNewGameClicked()
            },
            onDismiss = { showOverwriteDialog = false }
        )
    }
}

/**
 * The game logo with pasta-themed styling.
 */
@Composable
private fun GameLogo() {
    val infiniteTransition = rememberInfiniteTransition(label = "logoTransition")

    // Subtle floating animation for the title
    val offsetY by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "logoFloat"
    )

    // Glow pulse animation
    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glowPulse"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(top = offsetY.dp)
    ) {
        // Main title with shadow/glow effect
        Box(contentAlignment = Alignment.Center) {
            // Glow layer
            Text(
                text = "PASTAMON",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp
                ),
                color = PrimaryGolden.copy(alpha = glowAlpha),
                modifier = Modifier.alpha(0.5f)
            )

            // Main text
            Text(
                text = "PASTAMON",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 48.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 4.sp
                ),
                color = PrimaryGoldenDark
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Tagline
        Text(
            text = "Gotta Boil 'Em All!",
            style = MaterialTheme.typography.titleLarge.copy(
                fontStyle = FontStyle.Italic
            ),
            color = SecondaryTomato,
            textAlign = TextAlign.Center
        )
    }
}

/**
 * Menu buttons for the title screen.
 */
@Composable
private fun MenuButtons(
    saveExists: Boolean,
    isLoading: Boolean,
    onNewGameClick: () -> Unit,
    onContinueClick: () -> Unit,
    onOptionsClick: () -> Unit
) {
    val buttonAlpha by animateFloatAsState(
        targetValue = if (isLoading) 0.5f else 1f,
        animationSpec = tween(300),
        label = "buttonAlpha"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.alpha(buttonAlpha)
    ) {
        PastaButton(
            text = "New Game",
            onClick = onNewGameClick,
            enabled = !isLoading,
            variant = PastaButtonVariant.PRIMARY,
            modifier = Modifier.width(200.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (saveExists) {
            PastaButton(
                text = "Continue",
                onClick = onContinueClick,
                enabled = !isLoading,
                variant = PastaButtonVariant.SECONDARY,
                modifier = Modifier.width(200.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
        }

        PastaButton(
            text = "Options",
            onClick = onOptionsClick,
            enabled = !isLoading,
            variant = PastaButtonVariant.OUTLINED,
            modifier = Modifier.width(200.dp)
        )
    }
}

/**
 * Animated background with floating pasta elements.
 */
@Composable
private fun PastaAnimatedBackground(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "backgroundTransition")

    // Animation for floating elements
    val animationProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(20000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "backgroundProgress"
    )

    // Rotation animation for some elements
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        // Draw floating pasta shapes
        drawPastaElements(
            canvasWidth = canvasWidth,
            canvasHeight = canvasHeight,
            progress = animationProgress,
            rotation = rotation
        )
    }
}

/**
 * Draw various pasta-shaped elements on the canvas.
 */
private fun DrawScope.drawPastaElements(
    canvasWidth: Float,
    canvasHeight: Float,
    progress: Float,
    rotation: Float
) {
    val elements = listOf(
        // Spaghetti strand 1
        PastaElement(0.1f, 0.2f, PastaShape.SPAGHETTI, PrimaryWheat.copy(alpha = 0.15f)),
        // Penne 1
        PastaElement(0.8f, 0.3f, PastaShape.PENNE, PrimaryGolden.copy(alpha = 0.1f)),
        // Ravioli
        PastaElement(0.2f, 0.7f, PastaShape.RAVIOLI, PrimaryWheat.copy(alpha = 0.12f)),
        // Spaghetti strand 2
        PastaElement(0.7f, 0.8f, PastaShape.SPAGHETTI, PrimaryGolden.copy(alpha = 0.1f)),
        // Penne 2
        PastaElement(0.4f, 0.4f, PastaShape.PENNE, PrimaryWheat.copy(alpha = 0.08f)),
        // Tomato
        PastaElement(0.9f, 0.6f, PastaShape.TOMATO, SecondaryTomato.copy(alpha = 0.08f)),
        // Basil
        PastaElement(0.15f, 0.5f, PastaShape.BASIL, TertiaryBasil.copy(alpha = 0.1f))
    )

    elements.forEachIndexed { index, element ->
        val yOffset = ((progress + index * 0.15f) % 1f) * canvasHeight * 0.3f
        val xPos = element.xRatio * canvasWidth
        val yPos = (element.yRatio * canvasHeight + yOffset) % canvasHeight

        when (element.shape) {
            PastaShape.SPAGHETTI -> {
                drawSpaghettiStrand(xPos, yPos, element.color, rotation + index * 45f)
            }
            PastaShape.PENNE -> {
                drawPenne(xPos, yPos, element.color, rotation + index * 30f)
            }
            PastaShape.RAVIOLI -> {
                drawRavioli(xPos, yPos, element.color)
            }
            PastaShape.TOMATO -> {
                drawTomato(xPos, yPos, element.color)
            }
            PastaShape.BASIL -> {
                drawBasilLeaf(xPos, yPos, element.color, rotation + index * 60f)
            }
        }
    }
}

private fun DrawScope.drawSpaghettiStrand(x: Float, y: Float, color: Color, rotation: Float) {
    rotate(rotation, Offset(x, y)) {
        val path = Path().apply {
            moveTo(x - 40f, y)
            cubicTo(x - 20f, y - 20f, x + 20f, y + 20f, x + 40f, y)
        }
        drawPath(path, color, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f))
    }
}

private fun DrawScope.drawPenne(x: Float, y: Float, color: Color, rotation: Float) {
    rotate(rotation, Offset(x, y)) {
        // Tube shape
        drawRoundRect(
            color = color,
            topLeft = Offset(x - 15f, y - 5f),
            size = androidx.compose.ui.geometry.Size(30f, 10f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3f, 3f)
        )
    }
}

private fun DrawScope.drawRavioli(x: Float, y: Float, color: Color) {
    // Square with rounded corners
    drawRoundRect(
        color = color,
        topLeft = Offset(x - 20f, y - 20f),
        size = androidx.compose.ui.geometry.Size(40f, 40f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
    )
}

private fun DrawScope.drawTomato(x: Float, y: Float, color: Color) {
    drawCircle(color = color, radius = 15f, center = Offset(x, y))
}

private fun DrawScope.drawBasilLeaf(x: Float, y: Float, color: Color, rotation: Float) {
    rotate(rotation, Offset(x, y)) {
        val path = Path().apply {
            moveTo(x, y - 20f)
            quadraticBezierTo(x + 15f, y, x, y + 20f)
            quadraticBezierTo(x - 15f, y, x, y - 20f)
            close()
        }
        drawPath(path, color)
    }
}

private data class PastaElement(
    val xRatio: Float,
    val yRatio: Float,
    val shape: PastaShape,
    val color: Color
)

private enum class PastaShape {
    SPAGHETTI,
    PENNE,
    RAVIOLI,
    TOMATO,
    BASIL
}
