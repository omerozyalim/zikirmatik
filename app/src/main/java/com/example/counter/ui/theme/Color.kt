package com.example.counter.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

/**
 * Uygulama temaları. Her tema kendi renk setini taşır; ekranlar renkleri aşağıdaki
 * isimlerden okur, tema değişince her şey kendiliğinden yenilenir.
 */
enum class AppTheme(
    val dark: Boolean,
    val bg: Long, val card: Long, val accent: Long, val accentLight: Long, val calm: Long,
    val danger: Long, val gold: Long, val ink: Long, val muted: Long, val line: Long,
    val soft: Long, val onAccent: Long
) {
    // Kağıt beyazı zemin, mürekkep yazı, toprak kahvesi vurgu
    KLASIK(false, 0xFFFBF9F5, 0xFFFFFFFF, 0xFF8C7351, 0xFFB8A27F, 0xFF5E7B6A,
        0xFF7A5C3E, 0xFF9A7A3A, 0xFF1C1A17, 0xFF6E675E, 0xFFE6E0D6, 0xFFF3EEE6, 0xFFFFFFFF),
    // Cami yeşili, altın vurgu
    ZUMRUT(false, 0xFFF6F8F4, 0xFFFFFFFF, 0xFF1F5E4B, 0xFF6E9A88, 0xFF3F6E5E,
        0xFF174A3B, 0xFFA8853A, 0xFF16231E, 0xFF5F6E67, 0xFFDCE5DE, 0xFFEAF1EC, 0xFFFFFFFF),
    // Gece mavisi, sakin
    LACIVERT(false, 0xFFF5F7FA, 0xFFFFFFFF, 0xFF23395B, 0xFF7D8FAD, 0xFF4F6A86,
        0xFF1A2B45, 0xFFA2843F, 0xFF151B26, 0xFF5D6675, 0xFFDDE2EA, 0xFFEAEEF4, 0xFFFFFFFF),
    // Gül kurusu, sıcak
    BORDO(false, 0xFFFBF6F5, 0xFFFFFFFF, 0xFF7A2E3A, 0xFFB87C85, 0xFF8A5A60,
        0xFF5E2230, 0xFFA57C45, 0xFF241517, 0xFF73605F, 0xFFEEDFDD, 0xFFF6EBEA, 0xFFFFFFFF),
    // Koyu, altın vurgulu; göz yormayan sıcak tonlar
    GECE(true, 0xFF14171C, 0xFF1D2128, 0xFFC9A45C, 0xFF8E7744, 0xFF8FAF9C,
        0xFFC9A45C, 0xFFD8B46A, 0xFFECE6DA, 0xFF9AA0A8, 0xFF2C323B, 0xFF232830, 0xFF14171C);
}

object ThemeState {
    val theme = androidx.compose.runtime.mutableStateOf(AppTheme.KLASIK)
    val isDark: Boolean get() = theme.value.dark
}

private val t: AppTheme get() = ThemeState.theme.value

/* Eski isimler korundu; kod her yerde aynı isimleri kullanır. */
val DarkBackground: Color get() = Color(t.bg)          // Zemin
val CardBackground: Color get() = Color(t.card)        // Kartlar
val PrimaryNeon: Color get() = Color(t.accent)         // Ana vurgu
val PrimaryLight: Color get() = Color(t.accentLight)   // İkincil vurgu
val AccentCyan: Color get() = Color(t.calm)            // Sakin ikincil renk
val DangerRed: Color get() = Color(t.danger)           // Sıfırla/sil
val GoldYellow: Color get() = Color(t.gold)            // Tamamlandı, seçili
val TextPrimary: Color get() = Color(t.ink)            // Ana yazı
val TextSecondary: Color get() = Color(t.muted)        // İkincil yazı

val LineColor: Color get() = Color(t.line)             // İnce çizgi / çerçeve
val SoftFill: Color get() = Color(t.soft)              // Hafif dolgu
val OnAccent: Color get() = Color(t.onAccent)          // Vurgu zemini üstündeki yazı
