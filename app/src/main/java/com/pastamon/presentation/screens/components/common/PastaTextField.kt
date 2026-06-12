package com.pastamon.presentation.screens.components.common

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.pastamon.presentation.theme.ErrorBurntOrange
import com.pastamon.presentation.theme.PrimaryGolden
import com.pastamon.presentation.theme.PrimaryGoldenDark
import com.pastamon.presentation.theme.PrimaryWheat
import com.pastamon.presentation.theme.SurfaceTan

/**
 * A styled text field component that matches the game's pasta theme.
 * Includes character limit display and error state handling.
 *
 * @param value Current text value
 * @param onValueChange Callback when text changes
 * @param modifier Modifier for the text field
 * @param label Label text displayed above the input
 * @param placeholder Placeholder text displayed when empty
 * @param maxCharacters Maximum number of characters allowed (null for no limit)
 * @param errorMessage Error message to display (null if no error)
 * @param enabled Whether the text field is enabled
 * @param singleLine Whether to restrict input to a single line
 * @param keyboardType Type of keyboard to display
 * @param imeAction IME action button type
 * @param onImeAction Callback when IME action is triggered
 */
@Composable
fun PastaTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    maxCharacters: Int? = null,
    errorMessage: String? = null,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {}
) {
    val isError = errorMessage != null
    val isOverLimit = maxCharacters != null && value.length > maxCharacters

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = { newValue ->
                // Only update if within character limit or if there's no limit
                if (maxCharacters == null || newValue.length <= maxCharacters) {
                    onValueChange(newValue)
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            label = label?.let { { Text(text = it) } },
            placeholder = placeholder?.let { { Text(text = it) } },
            isError = isError || isOverLimit,
            singleLine = singleLine,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onDone = { onImeAction() },
                onGo = { onImeAction() },
                onNext = { onImeAction() },
                onSearch = { onImeAction() },
                onSend = { onImeAction() }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PrimaryGolden,
                unfocusedBorderColor = PrimaryWheat,
                focusedLabelColor = PrimaryGoldenDark,
                unfocusedLabelColor = PrimaryGoldenDark.copy(alpha = 0.7f),
                cursorColor = PrimaryGoldenDark,
                focusedContainerColor = SurfaceTan.copy(alpha = 0.3f),
                unfocusedContainerColor = SurfaceTan.copy(alpha = 0.1f),
                errorBorderColor = ErrorBurntOrange,
                errorLabelColor = ErrorBurntOrange,
                errorCursorColor = ErrorBurntOrange
            ),
            shape = MaterialTheme.shapes.medium
        )

        // Character count and error message row
        if (maxCharacters != null || errorMessage != null) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, start = 8.dp, end = 8.dp)
            ) {
                // Error message
                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = ErrorBurntOrange
                    )
                }

                // Character count
                if (maxCharacters != null) {
                    Text(
                        text = "${value.length}/$maxCharacters",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOverLimit) ErrorBurntOrange
                               else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.End,
                        modifier = Modifier.align(Alignment.End)
                    )
                }
            }
        }
    }
}
