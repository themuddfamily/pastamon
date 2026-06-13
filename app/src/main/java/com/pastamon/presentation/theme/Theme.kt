package com.pastamon.presentation.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Light color scheme for Pastamon theme.
 * Uses warm golden/wheat primary colors with tomato secondary and basil tertiary.
 */
private val LightColorScheme = lightColorScheme(
    primary = PrimaryGolden,
    onPrimary = OnPrimaryLight,
    primaryContainer = PrimaryWheat,
    onPrimaryContainer = OnPrimaryLight,

    secondary = SecondaryTomato,
    onSecondary = OnSecondaryLight,
    secondaryContainer = SecondaryTomatoLight,
    onSecondaryContainer = OnSecondaryLight,

    tertiary = TertiaryBasil,
    onTertiary = OnTertiaryLight,
    tertiaryContainer = TertiaryBasilLight,
    onTertiaryContainer = OnTertiaryLight,

    background = BackgroundCream,
    onBackground = OnBackgroundLight,

    surface = SurfaceTan,
    onSurface = OnSurfaceLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = OnSurfaceVariantLight,

    error = ErrorBurntOrange,
    onError = OnErrorLight,
    errorContainer = SecondaryTomatoLight,
    onErrorContainer = OnErrorLight,

    outline = OutlineLight,
    outlineVariant = OutlineVariantLight,

    inverseSurface = InverseSurfaceLight,
    inverseOnSurface = InverseOnSurfaceLight,
    inversePrimary = InversePrimaryLight,

    scrim = OnBackgroundLight
)

/**
 * Dark color scheme for Pastamon theme.
 * Maintains the pasta theme while providing comfortable dark mode viewing.
 */
private val DarkColorScheme = darkColorScheme(
    primary = PrimaryWheat,
    onPrimary = OnPrimaryDark,
    primaryContainer = PrimaryGoldenDark,
    onPrimaryContainer = OnPrimaryDark,

    secondary = SecondaryTomatoLight,
    onSecondary = OnSecondaryDark,
    secondaryContainer = SecondaryTomatoDark,
    onSecondaryContainer = OnSecondaryDark,

    tertiary = TertiaryBasilLight,
    onTertiary = OnTertiaryDark,
    tertiaryContainer = TertiaryBasilDark,
    onTertiaryContainer = OnTertiaryDark,

    background = BackgroundDark,
    onBackground = OnBackgroundDark,

    surface = BackgroundDarkSurface,
    onSurface = OnSurfaceDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = OnSurfaceVariantDark,

    error = ErrorBurntOrangeDark,
    onError = OnErrorDark,
    errorContainer = SecondaryTomatoDark,
    onErrorContainer = OnErrorDark,

    outline = OutlineDark,
    outlineVariant = OutlineVariantDark,

    inverseSurface = InverseSurfaceDark,
    inverseOnSurface = InverseOnSurfaceDark,
    inversePrimary = InversePrimaryDark,

    scrim = OnBackgroundDark
)

/**
 * Main theme composable for the Pastamon app.
 *
 * @param darkTheme Whether to use dark theme. Defaults to system setting.
 * @param dynamicColor Whether to use dynamic color on Android 12+. Defaults to false
 *                     to preserve the pasta theme identity.
 * @param content The composable content to be themed.
 */
@Composable
fun PastamonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Use dynamic colors on Android 12+ if enabled
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    // Control status bar icon contrast to match the theme. The window is drawn
    // edge-to-edge on modern Android, so we no longer set a (deprecated, no-op on
    // API 35+) status bar color and instead let content draw behind the bars.
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PastamonTypography,
        shapes = PastamonShapes,
        content = content
    )
}
