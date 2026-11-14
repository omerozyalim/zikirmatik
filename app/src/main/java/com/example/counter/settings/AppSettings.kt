package com.example.counter.settings

import android.content.Context
import com.example.counter.ui.theme.AppTheme
import com.example.counter.ui.theme.ThemeState

/** Kullanıcının seçtiği görünüm teması (Klasik, Zümrüt, Lacivert, Bordo, Gece). */
object AppSettings {
    private const val PREFS = "app_settings"
    private const val KEY_THEME = "app_theme"

    fun theme(context: Context): AppTheme =
        runCatching {
            AppTheme.valueOf(
                context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_THEME, null) ?: "KLASIK"
            )
        }.getOrDefault(AppTheme.KLASIK)

    fun setTheme(context: Context, theme: AppTheme) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_THEME, theme.name).apply()
        ThemeState.theme.value = theme
    }

    /** Kayıtlı temayı uygular (uygulama açılırken). */
    fun applyTheme(context: Context) {
        ThemeState.theme.value = theme(context)
    }
}
