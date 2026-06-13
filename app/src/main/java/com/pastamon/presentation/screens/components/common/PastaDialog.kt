package com.pastamon.presentation.screens.components.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.pastamon.presentation.theme.BackgroundCream
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.PrimaryGoldenDark
import com.pastamon.presentation.theme.PrimaryWheat
import com.pastamon.presentation.theme.SecondaryTomato
import com.pastamon.presentation.theme.SurfaceTan

/**
 * A themed dialog component with pasta-inspired design.
 * Features decorative borders and Italian-style visual elements.
 *
 * @param title Optional title text for the dialog
 * @param onDismissRequest Callback when dialog should be dismissed
 * @param confirmButton Optional confirm button composable
 * @param dismissButton Optional dismiss button composable
 * @param dismissOnBackPress Whether back press dismisses the dialog
 * @param dismissOnClickOutside Whether clicking outside dismisses the dialog
 * @param content The main content of the dialog
 */
@Composable
fun PastaDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    title: String? = null,
    confirmButton: @Composable (() -> Unit)? = null,
    dismissButton: @Composable (() -> Unit)? = null,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside
        )
    ) {
        PastaDialogContent(
            modifier = modifier,
            title = title,
            confirmButton = confirmButton,
            dismissButton = dismissButton,
            content = content
        )
    }
}

/**
 * The inner content of the pasta dialog, can be used standalone
 * for custom dialog implementations.
 */
@Composable
fun PastaDialogContent(
    modifier: Modifier = Modifier,
    title: String? = null,
    confirmButton: @Composable (() -> Unit)? = null,
    dismissButton: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    // Outer decorative border with gradient
    Box(
        modifier = modifier
            .clip(MaterialTheme.shapes.large)
            .border(
                BorderStroke(
                    width = 4.dp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            PrimaryGolden,
                            PrimaryWheat,
                            PrimaryGolden
                        )
                    )
                ),
                shape = MaterialTheme.shapes.large
            )
            .background(PrimaryGoldenDark)
            .padding(4.dp)
    ) {
        // Inner content surface
        Surface(
            modifier = Modifier.clip(MaterialTheme.shapes.medium),
            color = BackgroundCream,
            shape = MaterialTheme.shapes.medium
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Title with decorative underline
                if (title != null) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGoldenDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Decorative pasta-themed divider
                    PastaDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    )
                }

                // Main content
                content()

                // Action buttons
                if (confirmButton != null || dismissButton != null) {
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        dismissButton?.invoke()

                        if (dismissButton != null && confirmButton != null) {
                            Spacer(modifier = Modifier.width(12.dp))
                        }

                        confirmButton?.invoke()
                    }
                }
            }
        }
    }
}

/**
 * A decorative divider with pasta-themed styling.
 * Features small decorative elements resembling pasta shapes.
 */
@Composable
fun PastaDivider(
    modifier: Modifier = Modifier,
    color: Color = PrimaryGolden
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left line
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            color
                        )
                    )
                )
        )

        // Center decorative element (small pasta shape)
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .width(8.dp)
                .height(8.dp)
                .clip(MaterialTheme.shapes.small)
                .background(color)
        )

        // Right line
        Box(
            modifier = Modifier
                .weight(1f)
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            color,
                            Color.Transparent
                        )
                    )
                )
        )
    }
}

/**
 * A confirmation dialog with pre-configured confirm/cancel buttons.
 *
 * @param title Dialog title
 * @param message Dialog message content
 * @param confirmText Text for the confirm button
 * @param dismissText Text for the dismiss button
 * @param onConfirm Callback when confirm is pressed
 * @param onDismiss Callback when dismiss is pressed
 */
@Composable
fun PastaConfirmDialog(
    title: String,
    message: String,
    confirmText: String = "Confirm",
    dismissText: String = "Cancel",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    PastaDialog(
        onDismissRequest = onDismiss,
        title = title,
        confirmButton = {
            PastaButton(
                text = confirmText,
                onClick = onConfirm,
                variant = PastaButtonVariant.PRIMARY
            )
        },
        dismissButton = {
            PastaButton(
                text = dismissText,
                onClick = onDismiss,
                variant = PastaButtonVariant.OUTLINED
            )
        }
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/**
 * An error dialog with a single confirm button.
 *
 * @param message Dialog message content describing the error
 * @param onDismiss Callback when the dialog is dismissed or OK is pressed
 * @param title Dialog title
 */
@Composable
fun PastaErrorDialog(
    message: String,
    onDismiss: () -> Unit,
    title: String = "Error"
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = PrimaryGoldenDark
            )
        },
        text = {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "OK")
            }
        }
    )
}
