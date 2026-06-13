package com.pastamon.presentation.screens.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import com.pastamon.presentation.screens.components.common.LabelValueRow
import com.pastamon.presentation.screens.components.common.PastaScaffold
import com.pastamon.presentation.screens.components.common.PastaSectionCard
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.SurfaceTan
import com.pastamon.presentation.theme.TertiaryBasil

/**
 * Text speed options.
 */
enum class TextSpeed(val displayName: String, val value: Int) {
    SLOW("Slow", 0),
    NORMAL("Normal", 1),
    FAST("Fast", 2)
}

/**
 * Options screen with settings for music, SFX, text speed, and animations.
 *
 * @param navController Navigation controller for screen transitions
 * @param viewModel The OptionsViewModel instance
 */
@Composable
fun OptionsScreen(
    navController: NavController,
    viewModel: OptionsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    PastaScaffold(
        title = "Options",
        onBack = { navController.popBackStack() },
        containerColor = SurfaceTan
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(BackgroundCream)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Audio Settings Section
            PastaSectionCard(
                title = "Audio",
                modifier = Modifier.fillMaxWidth(),
                containerColor = SurfaceTan
            ) {
                // Music Volume
                VolumeSlider(
                    icon = Icons.Default.MusicNote,
                    label = "Music Volume",
                    value = uiState.musicVolume,
                    onValueChange = { viewModel.setMusicVolume(it) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // SFX Volume
                VolumeSlider(
                    icon = Icons.Filled.VolumeUp,
                    label = "SFX Volume",
                    value = uiState.sfxVolume,
                    onValueChange = { viewModel.setSfxVolume(it) }
                )
            }

            // Text Settings Section
            PastaSectionCard(
                title = "Text",
                modifier = Modifier.fillMaxWidth(),
                containerColor = SurfaceTan
            ) {
                TextSpeedSelector(
                    selectedSpeed = uiState.textSpeed,
                    onSpeedSelected = { viewModel.setTextSpeed(it) }
                )
            }

            // Battle Settings Section
            PastaSectionCard(
                title = "Battle",
                modifier = Modifier.fillMaxWidth(),
                containerColor = SurfaceTan
            ) {
                ToggleSetting(
                    icon = Icons.Default.Animation,
                    label = "Battle Animations",
                    description = "Show attack animations during battle",
                    checked = uiState.battleAnimations,
                    onCheckedChange = { viewModel.setBattleAnimations(it) }
                )
            }

            // About Section
            PastaSectionCard(
                title = "About",
                modifier = Modifier.fillMaxWidth(),
                containerColor = SurfaceTan
            ) {
                Column {
                    LabelValueRow(label = "Version", value = "1.0.0")
                    LabelValueRow(label = "Build", value = "2024.01.001")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Pastamon - A pasta-themed monster catching adventure!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/**
 * Volume slider with icon and label.
 */
@Composable
private fun VolumeSlider(
    icon: ImageVector,
    label: String,
    value: Float,
    onValueChange: (Float) -> Unit
) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = PrimaryGolden
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = "${(value * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1f,
            steps = 9,
            colors = SliderDefaults.colors(
                thumbColor = PrimaryGolden,
                activeTrackColor = PrimaryGolden,
                inactiveTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

/**
 * Text speed selector with radio buttons.
 */
@Composable
private fun TextSpeedSelector(
    selectedSpeed: TextSpeed,
    onSpeedSelected: (TextSpeed) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Speed,
            contentDescription = null,
            tint = PrimaryGolden
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "Text Speed",
            style = MaterialTheme.typography.bodyLarge
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        TextSpeed.entries.forEach { speed ->
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = speed == selectedSpeed,
                    onClick = { onSpeedSelected(speed) },
                    colors = RadioButtonDefaults.colors(
                        selectedColor = PrimaryGolden,
                        unselectedColor = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
                Text(
                    text = speed.displayName,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

/**
 * Toggle setting with icon, label, description, and switch.
 */
@Composable
private fun ToggleSetting(
    icon: ImageVector,
    label: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = PrimaryGolden
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PrimaryGolden,
                checkedTrackColor = PrimaryGolden.copy(alpha = 0.5f),
                uncheckedThumbColor = MaterialTheme.colorScheme.outline,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

