package com.pastamon.presentation.screens.newgame

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.domain.model.world.Direction
import com.pastamon.presentation.components.overworld.HairStyle
import com.pastamon.presentation.components.overworld.SpriteAccessory
import com.pastamon.presentation.components.overworld.drawShadedCharacter
import com.pastamon.presentation.navigation.Screen
import com.pastamon.presentation.screens.components.common.PastaButton
import com.pastamon.presentation.screens.components.common.PastaButtonVariant
import com.pastamon.presentation.screens.components.common.PastaDivider
import com.pastamon.presentation.screens.components.common.PastaTextField
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.PrimaryGoldenDark
import com.pastamon.presentation.theme.PrimaryWheat
import com.pastamon.presentation.theme.SecondaryTomato

/**
 * Gender options for character creation.
 */
enum class Gender {
    MALE,
    FEMALE,
    NON_BINARY
}

/**
 * Skin tone options for character customization.
 */
enum class SkinTone(val color: Color, val displayName: String) {
    LIGHT(Color(0xFFFFE0BD), "Light"),
    MEDIUM_LIGHT(Color(0xFFE5BA8E), "Medium Light"),
    MEDIUM(Color(0xFFD4A574), "Medium"),
    MEDIUM_DARK(Color(0xFFA67C52), "Medium Dark"),
    DARK(Color(0xFF8D5524), "Dark")
}

/**
 * Hair color options for character customization.
 */
enum class HairColor(val color: Color, val displayName: String) {
    BLACK(Color(0xFF1A1A1A), "Black"),
    BROWN(Color(0xFF5C4033), "Brown"),
    BLONDE(Color(0xFFE8C99B), "Blonde"),
    RED(Color(0xFFB55239), "Red"),
    GRAY(Color(0xFF9E9E9E), "Gray"),
    BLUE(Color(0xFF5C6BC0), "Blue"),
    PINK(Color(0xFFF48FB1), "Pink")
}

/**
 * Character Creation Screen.
 * Allows the player to customize their character's name and appearance.
 */
@Composable
fun CharacterCreationScreen(
    navController: NavController,
    viewModel: NewGameViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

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
                text = "Create Your Chef",
                style = MaterialTheme.typography.headlineMedium,
                color = PrimaryGoldenDark,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Who will embark on this delicious adventure?",
                style = MaterialTheme.typography.bodyMedium,
                color = PrimaryGoldenDark.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )

            PastaDivider(modifier = Modifier.padding(vertical = 16.dp))

            // Character Preview
            CharacterPreview(
                gender = uiState.selectedGender,
                skinTone = uiState.selectedSkinTone,
                hairColor = uiState.selectedHairColor
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Name Input
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = BackgroundCream.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Your Name",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryGoldenDark,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    PastaTextField(
                        value = uiState.playerName,
                        onValueChange = { viewModel.setPlayerName(it) },
                        placeholder = "Enter your name...",
                        maxCharacters = 12,
                        errorMessage = if (uiState.nameError.isNotEmpty()) uiState.nameError else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Gender Selection
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = BackgroundCream.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Style (Optional)",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryGoldenDark,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        GenderOption(
                            label = "Style A",
                            isSelected = uiState.selectedGender == Gender.MALE,
                            onClick = { viewModel.setGender(Gender.MALE) }
                        )
                        GenderOption(
                            label = "Style B",
                            isSelected = uiState.selectedGender == Gender.FEMALE,
                            onClick = { viewModel.setGender(Gender.FEMALE) }
                        )
                        GenderOption(
                            label = "Style C",
                            isSelected = uiState.selectedGender == Gender.NON_BINARY,
                            onClick = { viewModel.setGender(Gender.NON_BINARY) }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Skin Tone Selection
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = BackgroundCream.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Skin Tone",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryGoldenDark,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        SkinTone.entries.forEach { tone ->
                            ColorOption(
                                color = tone.color,
                                isSelected = uiState.selectedSkinTone == tone,
                                onClick = { viewModel.setSkinTone(tone) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Hair Color Selection
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = BackgroundCream.copy(alpha = 0.9f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "Hair Color",
                        style = MaterialTheme.typography.titleMedium,
                        color = PrimaryGoldenDark,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        HairColor.entries.forEach { color ->
                            ColorOption(
                                color = color.color,
                                isSelected = uiState.selectedHairColor == color,
                                onClick = { viewModel.setHairColor(color) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Confirm Button
            PastaButton(
                text = "Confirm",
                onClick = {
                    if (viewModel.validateName()) {
                        navController.navigate(Screen.StarterSelection.route)
                    }
                },
                enabled = uiState.playerName.isNotBlank(),
                variant = PastaButtonVariant.PRIMARY,
                modifier = Modifier.width(200.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Back Button
            PastaButton(
                text = "Back",
                onClick = { navController.popBackStack() },
                variant = PastaButtonVariant.OUTLINED,
                modifier = Modifier.width(200.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

/** Chef apron worn in the creation preview ("Create Your Chef"). */
private val PreviewAccessories = listOf(SpriteAccessory.APRON)

/**
 * Preview of the player character with current customization options.
 *
 * Renders the same fully shaded character used on the overworld at large
 * scale with high detail (eyelash hints, hair strands, fabric folds), so
 * skin tone, hair color, and style choices are immediately visible.
 */
@Composable
private fun CharacterPreview(
    gender: Gender,
    skinTone: SkinTone,
    hairColor: HairColor
) {
    val animatedSkinColor by animateColorAsState(
        targetValue = skinTone.color,
        animationSpec = tween(300),
        label = "skinColor"
    )

    val animatedHairColor by animateColorAsState(
        targetValue = hairColor.color,
        animationSpec = tween(300),
        label = "hairColor"
    )

    // Each style option gets a distinct hair silhouette.
    val hairStyle = when (gender) {
        Gender.MALE -> HairStyle.SHORT
        Gender.FEMALE -> HairStyle.LONG
        Gender.NON_BINARY -> HairStyle.SPIKY
    }

    Card(
        modifier = Modifier.size(160.dp),
        colors = CardDefaults.cardColors(
            containerColor = PrimaryWheat.copy(alpha = 0.3f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = MaterialTheme.shapes.large
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.size(148.dp)) {
                // Inset the cell so tall hair styles (spikes, bun) are not
                // clipped by the Card shape above the canvas.
                val cell = size.minDimension * 0.84f
                drawShadedCharacter(
                    topLeft = Offset((size.minDimension - cell) / 2f, size.minDimension * 0.15f),
                    cellSize = cell,
                    direction = Direction.DOWN,
                    skin = animatedSkinColor,
                    hair = animatedHairColor,
                    outfit = PrimaryGolden,
                    hairStyle = hairStyle,
                    accessories = PreviewAccessories,
                    accent = Color(0xFFFFFBF2),
                    highDetail = true
                )
            }
        }
    }
}

/**
 * Gender/style selection option.
 */
@Composable
private fun GenderOption(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) SecondaryTomato else PrimaryGolden.copy(alpha = 0.5f),
        animationSpec = tween(200),
        label = "borderColor"
    )

    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) SecondaryTomato.copy(alpha = 0.1f) else Color.Transparent,
        animationSpec = tween(200),
        label = "backgroundColor"
    )

    Box(
        modifier = Modifier
            .clip(MaterialTheme.shapes.medium)
            .border(2.dp, borderColor, MaterialTheme.shapes.medium)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (isSelected) SecondaryTomato else PrimaryGoldenDark,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
        )
    }
}

/**
 * Color selection option for skin tone and hair color.
 */
@Composable
private fun ColorOption(
    color: Color,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) SecondaryTomato else Color.Transparent,
        animationSpec = tween(200),
        label = "borderColor"
    )

    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(CircleShape)
            .border(3.dp, borderColor, CircleShape)
            .padding(3.dp)
            .clip(CircleShape)
            .background(color)
            .clickable(onClick = onClick)
    )
}
