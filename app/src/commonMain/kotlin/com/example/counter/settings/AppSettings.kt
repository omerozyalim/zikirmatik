package com.example.counter.settings

import androidx.compose.runtime.mutableStateOf
import com.example.counter.platform.Prefs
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

    fun theme(): AppTheme =
        runCatching { AppTheme.valueOf(Prefs.getString(PREFS, KEY_THEME) ?: "KLASIK") }
            .getOrDefault(AppTheme.KLASIK)

    fun setTheme(theme: AppTheme) {
        Prefs.putString(PREFS, KEY_THEME, theme.name)
        ThemeState.theme.value = theme
    }

    fun setTapVibration(on: Boolean) {
        Prefs.putBoolean(PREFS, KEY_TAP_VIBRATION, on)
        tapVibration.value = on
    }

    fun setSummaryNotification(on: Boolean) {
        Prefs.putBoolean(PREFS, KEY_SUMMARY, on)
        summaryNotification.value = on
    }

    fun summaryEnabled(): Boolean = Prefs.getBoolean(PREFS, KEY_SUMMARY, false)

    /** Bildirim izni ilk açılışta bir kere sorulur. */
    fun notificationAsked(): Boolean = Prefs.getBoolean(PREFS, KEY_NOTIF_ASKED, false)
    fun setNotificationAsked() { Prefs.putBoolean(PREFS, KEY_NOTIF_ASKED, true) }

    /** Kayıtlı ayarları uygular (uygulama açılırken). */
    fun applyTheme() {
        ThemeState.theme.value = theme()
        tapVibration.value = Prefs.getBoolean(PREFS, KEY_TAP_VIBRATION, true)
        summaryNotification.value = Prefs.getBoolean(PREFS, KEY_SUMMARY, false)
    }
}
