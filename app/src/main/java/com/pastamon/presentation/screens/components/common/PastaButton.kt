package com.pastamon.presentation.screens.components.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.PrimaryGoldenDark
import com.pastamon.presentation.theme.PrimaryWheat
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.SecondaryTomatoDark

/**
 * Pasta-themed button variants for the game UI.
 */
enum class PastaButtonVariant {
    /** Primary golden/wheat colored button for main actions */
    PRIMARY,
    /** Secondary tomato-red colored button for important actions */
    SECONDARY,
    /** Outlined button with pasta-themed border */
    OUTLINED,
    /** Text-only button for tertiary actions */
    TEXT
}

/**
 * A styled button component with pasta/Italian themed design.
 * Features click animation and multiple style variants.
 *
 * @param onClick Callback invoked when the button is clicked
 * @param modifier Modifier for the button
 * @param enabled Whether the button is enabled
 * @param variant The visual style variant of the button
 * @param content The content to display inside the button
 */
@Composable
fun PastaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: PastaButtonVariant = PastaButtonVariant.PRIMARY,
    content: @Composable RowScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = tween(durationMillis = 100),
        label = "buttonScale"
    )

    val buttonModifier = modifier
        .scale(scale)
        .heightIn(min = 48.dp)
        .widthIn(min = 120.dp)

    when (variant) {
        PastaButtonVariant.PRIMARY -> {
            Button(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled,
                colors = pastaButtonColors(),
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                interactionSource = interactionSource,
                content = content
            )
        }
        PastaButtonVariant.SECONDARY -> {
            Button(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled,
                colors = pastaSecondaryButtonColors(),
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                interactionSource = interactionSource,
                content = content
            )
        }
        PastaButtonVariant.OUTLINED -> {
            OutlinedButton(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled,
                colors = pastaOutlinedButtonColors(),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    width = 2.dp,
                    color = if (enabled) PrimaryGolden else PrimaryGolden.copy(alpha = 0.5f)
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 12.dp),
                interactionSource = interactionSource,
                content = content
            )
        }
        PastaButtonVariant.TEXT -> {
            androidx.compose.material3.TextButton(
                onClick = onClick,
                modifier = buttonModifier,
                enabled = enabled,
                colors = pastaTextButtonColors(),
                shape = MaterialTheme.shapes.medium,
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                interactionSource = interactionSource,
                content = content
            )
        }
    }
}

/**
 * Convenience overload for simple text buttons.
 *
 * @param text The text to display on the button
 * @param onClick Callback invoked when the button is clicked
 * @param modifier Modifier for the button
 * @param enabled Whether the button is enabled
 * @param variant The visual style variant of the button
 */
@Composable
fun PastaButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    variant: PastaButtonVariant = PastaButtonVariant.PRIMARY
) {
    PastaButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        variant = variant
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun pastaButtonColors(): ButtonColors {
    return ButtonDefaults.buttonColors(
        containerColor = PrimaryGolden,
        contentColor = Color(0xFF442B10),
        disabledContainerColor = PrimaryWheat.copy(alpha = 0.5f),
        disabledContentColor = Color(0xFF442B10).copy(alpha = 0.5f)
    )
}

@Composable
private fun pastaSecondaryButtonColors(): ButtonColors {
    return ButtonDefaults.buttonColors(
        containerColor = SecondaryTomato,
        contentColor = Color.White,
        disabledContainerColor = SecondaryTomatoDark.copy(alpha = 0.5f),
        disabledContentColor = Color.White.copy(alpha = 0.5f)
    )
}

@Composable
private fun pastaOutlinedButtonColors(): ButtonColors {
    return ButtonDefaults.outlinedButtonColors(
        contentColor = PrimaryGoldenDark,
        disabledContentColor = PrimaryGoldenDark.copy(alpha = 0.5f)
    )
}

@Composable
private fun pastaTextButtonColors(): ButtonColors {
    return ButtonDefaults.textButtonColors(
        contentColor = PrimaryGoldenDark,
        disabledContentColor = PrimaryGoldenDark.copy(alpha = 0.5f)
    )
}
