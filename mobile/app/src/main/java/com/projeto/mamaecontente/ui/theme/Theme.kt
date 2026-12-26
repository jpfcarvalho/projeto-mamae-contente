package com.projeto.mamaecontente.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = BrownPrimary,
    secondary = BrownLight,
    tertiary = InfoBlue
)

private val LightColorScheme = lightColorScheme(
    primary = BrownPrimary,
    onPrimary = White,
    primaryContainer = PrimaryContainerWarm,
    onPrimaryContainer = TextPrimary,
    secondary = BrownLight,
    onSecondary = White,
    secondaryContainer = SecondaryContainerWarm,
    onSecondaryContainer = TextPrimary,
    tertiary = InfoBlue,
    onTertiary = White,
    tertiaryContainer = InfoBlueContainer,
    onTertiaryContainer = OnInfoBlueContainer,
    background = BackgroundBeige,
    onBackground = TextPrimary,
    surface = CardBackground,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariantWarm,
    onSurfaceVariant = OnSurfaceVariantBrown,
    outline = WarmOutline,
    outlineVariant = WarmOutline,
    error = ErrorTerracotta,
    onError = White,
    errorContainer = ErrorContainerWarm,
    onErrorContainer = ErrorTerracotta
)

@Composable
fun MamaeContenteTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window

            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}