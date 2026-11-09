package com.example.counter.ui.theme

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
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryNeon,
    secondary = AccentCyan,
    tertiary = Pink80,
    background = DarkBackground,
    surface = CardBackground,
    onPrimary = TextPrimary,
    onSecondary = DarkBackground,
    onTertiary = DarkBackground,
    onBackground = TextPrimary,
    onSurface = TextPrimary
)

private fun appColorScheme(dark: Boolean) = (if (dark) darkColorScheme(
    primary = PrimaryNeon,
    secondary = AccentCyan,
    background = DarkBackground,
    surface = CardBackground,
    onPrimary = OnAccent,
    onSecondary = OnAccent,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = SoftFill,
    onSurfaceVariant = TextSecondary,
    outline = LineColor,
    outlineVariant = LineColor
) else lightColorScheme(
    primary = PrimaryNeon,
    secondary = AccentCyan,
    tertiary = Pink40,
    background = DarkBackground,
    surface = CardBackground,
    onPrimary = OnAccent,
    onSecondary = OnAccent,
    onTertiary = OnAccent,
    onBackground = TextPrimary,
    onSurface = TextPrimary,
    surfaceVariant = SoftFill,
    onSurfaceVariant = TextSecondary,
    outline = LineColor,
    outlineVariant = LineColor
))

@Composable
fun CounterTheme(
    darkTheme: Boolean = ThemeState.isDark.value, // Menüden seçilen tema
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        else -> appColorScheme(darkTheme)
    }
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
