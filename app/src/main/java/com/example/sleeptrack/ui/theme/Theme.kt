package com.example.sleeptrack.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

private val DarkColorScheme = darkColorScheme(
    primary = PeriwinkleNight,
    onPrimary = NightBackground,
    primaryContainer = PeriwinkleContainerNight,
    onPrimaryContainer = TextPrimaryNight,
    secondary = LavenderNight,
    onSecondary = NightBackground,
    tertiary = MintNight,
    onTertiary = NightBackground,
    background = NightBackground,
    onBackground = TextPrimaryNight,
    surface = NightSurface,
    onSurface = TextPrimaryNight,
    surfaceVariant = PeriwinkleContainerNight,
    onSurfaceVariant = TextSecondaryNight,
    outline = OutlineNight
)

private val LightColorScheme = lightColorScheme(
    primary = PeriwinklePrimary,
    onPrimary = CreamBackground,
    primaryContainer = PeriwinkleContainer,
    onPrimaryContainer = TextPrimaryLight,
    secondary = LavenderAccent,
    onSecondary = TextPrimaryLight,
    tertiary = MintAccent,
    onTertiary = TextPrimaryLight,
    background = CreamBackground,
    onBackground = TextPrimaryLight,
    surface = CreamSurface,
    onSurface = TextPrimaryLight,
    surfaceVariant = PeriwinkleContainer,
    onSurfaceVariant = TextSecondaryLight,
    outline = OutlineLight
)

object MimpyTheme {
    val colors: MimpyColors
        @Composable
        @ReadOnlyComposable
        get() = LocalMimpyColors.current

    val typography: Typography
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.typography

    val shapes: Shapes
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.shapes
}

@Composable
fun SleepTrackTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val mimpyColors = if (darkTheme) DarkMimpyColors else LightMimpyColors
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    CompositionLocalProvider(
        LocalMimpyColors provides mimpyColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = Shapes,
            content = content
        )
    }
}
