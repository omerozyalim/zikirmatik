package com.example.counter.settings

import android.content.Context
import android.content.res.Configuration
import com.example.counter.ui.theme.ThemeState

/** Görünüm seçimi: açık, koyu ya da telefonla aynı. */
enum class ThemeMode { LIGHT, DARK, SYSTEM }

object AppSettings {
    private const val PREFS = "app_settings"
    private const val KEY_THEME = "theme_mode"

    fun themeMode(context: Context): ThemeMode =
        runCatching {
            ThemeMode.valueOf(
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_THEME, null) ?: "LIGHT"
            )
        }.getOrDefault(ThemeMode.LIGHT)

    fun setThemeMode(context: Context, mode: ThemeMode) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_THEME, mode.name).apply()
        applyTheme(context)
    }

    /** Seçime ve telefonun gece moduna göre temayı uygular. */
    fun applyTheme(context: Context) {
        val systemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES
        ThemeState.isDark.value = when (themeMode(context)) {
            ThemeMode.LIGHT -> false
            ThemeMode.DARK -> true
            ThemeMode.SYSTEM -> systemDark
        }
    }
}
