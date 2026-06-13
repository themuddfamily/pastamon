package com.pastamon.presentation.screens.components.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

/**
 * A reusable screen scaffold with a themed top app bar.
 *
 * Renders a [Scaffold] with a [TopAppBar] showing [title], an optional back
 * button (only when [onBack] is non-null), optional [actions], and the
 * supplied [content] laid out below the bar.
 *
 * @param title The title shown in the top app bar
 * @param modifier Modifier for the scaffold
 * @param onBack Optional back callback; when non-null a back IconButton is shown
 * @param containerColor Background color for both the top app bar and scaffold
 * @param actions Optional trailing actions placed at the end of the app bar
 * @param content The screen content, receiving the scaffold inner padding
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PastaScaffold(
    title: String,
    modifier: Modifier = Modifier,
    onBack: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        modifier = modifier,
        containerColor = containerColor,
        topBar = {
            TopAppBar(
                title = { Text(text = title) },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    }
                },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(containerColor = containerColor)
            )
        },
        content = content
    )
}
