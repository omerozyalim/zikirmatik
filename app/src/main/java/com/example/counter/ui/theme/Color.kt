package com.example.counter.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)

/** Açık / koyu tema seçimi. Renkler aşağıda bu duruma göre değişir; ekranlar kendiliğinden yenilenir. */
object ThemeState {
    val isDark = androidx.compose.runtime.mutableStateOf(false)
}

private fun pick(light: Long, dark: Long): Color = Color(if (ThemeState.isDark.value) dark else light)

/*
 * Klasik tema. Açık: kağıt beyazı zemin, mürekkep yazı, toprak kahvesi vurgu.
 * Koyu: koyu ceviz zemin, krem yazı, açık kahve-altın vurgu.
 * (Eski isimler korundu; kod her yerde aynı isimleri kullanır.)
 */
val DarkBackground: Color get() = pick(0xFFFBF9F5, 0xFF16120E)   // Zemin
val CardBackground: Color get() = pick(0xFFFFFFFF, 0xFF221C16)   // Kartlar
val PrimaryNeon: Color get() = pick(0xFF8C7351, 0xFFC9A97E)      // Ana vurgu
val PrimaryLight: Color get() = pick(0xFFB8A27F, 0xFF8C7351)     // İkincil vurgu
val AccentCyan: Color get() = pick(0xFF5E7B6A, 0xFF8FAF9C)       // Sakin yeşil
val DangerRed: Color get() = pick(0xFF7A5C3E, 0xFFC9A97E)        // Sıfırla/sil
val GoldYellow: Color get() = pick(0xFF9A7A3A, 0xFFD8B46A)       // Tamamlandı, seçili
val TextPrimary: Color get() = pick(0xFF1C1A17, 0xFFEEE6D8)      // Ana yazı
val TextSecondary: Color get() = pick(0xFF6E675E, 0xFFA99D8D)    // İkincil yazı

val LineColor: Color get() = pick(0xFFE6E0D6, 0xFF3A3128)        // İnce çizgi / çerçeve
val SoftFill: Color get() = pick(0xFFF3EEE6, 0xFF2B241D)         // Hafif dolgu
val OnAccent: Color get() = pick(0xFFFFFFFF, 0xFF1A140F)         // Vurgu zemini üstündeki yazı
