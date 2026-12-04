package com.example.counter.settings

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import com.example.counter.ui.theme.AppTheme
import com.example.counter.ui.theme.ThemeState

/** Kullanıcı ayarları: tema, dokunuşta titreşim, bildirimde özet. */
object AppSettings {
    private const val PREFS = "app_settings"
    private const val KEY_THEME = "app_theme"
    private const val KEY_TAP_VIBRATION = "tap_vibration"
    private const val KEY_SUMMARY = "summary_notification"
    private const val KEY_NOTIF_ASKED = "notif_permission_asked"

    /** Ekranların izlediği canlı değerler (applyTheme ile yüklenir). */
    val tapVibration = mutableStateOf(true)
    val summaryNotification = mutableStateOf(false)

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun theme(context: Context): AppTheme =
        runCatching { AppTheme.valueOf(prefs(context).getString(KEY_THEME, null) ?: "KLASIK") }
            .getOrDefault(AppTheme.KLASIK)

    fun setTheme(context: Context, theme: AppTheme) {
        prefs(context).edit().putString(KEY_THEME, theme.name).apply()
        ThemeState.theme.value = theme
    }

    fun setTapVibration(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(KEY_TAP_VIBRATION, on).apply()
        tapVibration.value = on
    }

    fun setSummaryNotification(context: Context, on: Boolean) {
        prefs(context).edit().putBoolean(KEY_SUMMARY, on).apply()
        summaryNotification.value = on
    }

    fun summaryEnabled(context: Context): Boolean = prefs(context).getBoolean(KEY_SUMMARY, false)

    /** Bildirim izni ilk açılışta bir kere sorulur. */
    fun notificationAsked(context: Context): Boolean = prefs(context).getBoolean(KEY_NOTIF_ASKED, false)
    fun setNotificationAsked(context: Context) { prefs(context).edit().putBoolean(KEY_NOTIF_ASKED, true).apply() }

    /** Kayıtlı ayarları uygular (uygulama açılırken). */
    fun applyTheme(context: Context) {
        val p = prefs(context)
        ThemeState.theme.value = theme(context)
        tapVibration.value = p.getBoolean(KEY_TAP_VIBRATION, true)
        summaryNotification.value = p.getBoolean(KEY_SUMMARY, false)
    }
}
