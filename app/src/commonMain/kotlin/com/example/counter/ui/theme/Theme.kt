package com.example.counter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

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

/** Durum çubuğu yazılarının rengini temaya uydurur (platforma özel). */
@Composable
expect fun ApplySystemBarStyle(darkTheme: Boolean)

@Composable
fun CounterTheme(
    darkTheme: Boolean = ThemeState.theme.value.dark, // Menüden seçilen tema
    content: @Composable () -> Unit
) {
    val colorScheme = appColorScheme(darkTheme)
    ApplySystemBarStyle(darkTheme)

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
