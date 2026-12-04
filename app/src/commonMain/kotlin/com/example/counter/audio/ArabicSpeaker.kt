package com.example.counter.audio

import androidx.compose.runtime.Composable

/**
 * Zikirleri sesli okur: hazır kayıt varsa onu çalar, yoksa telefonun metin okuma motorunu kullanır.
 * Android ve iPhone'da ayrı karşılıkları vardır.
 */
expect class ArabicSpeaker {
    /** Şu an okuma yapılıyor mu (Dinle / Durdur ikonunu değiştirmek için). */
    var isSpeaking: Boolean
        private set

    /** Arapça metni vakıf kuralıyla okur. */
    fun speak(arabicText: String)

    /** Metni verilen dilde okur ("tr", "en", "ar"...). */
    fun speakInLanguage(text: String, language: String)

    /** Hazır kayıtları sırayla çalar (ör. önce Arapça, sonra anlam). */
    fun playClips(clipIds: List<String>)

    fun stop()
    fun shutdown()
}

@Composable
expect fun rememberArabicSpeaker(): ArabicSpeaker

/** Ayet sonu işaretleri (﴿١﴾), ayet numaraları ve vakıf işaretleri seslendirilmesin; yerine kısa durak. */
internal fun stripQuranMarks(text: String): String =
    text.replace(Regex("﴿[٠-٩0-9]*﴾"), "، ")
        .replace(Regex("۝[٠-٩0-9]*"), "، ")
        .replace(Regex("[ۖ-۝]"), "")
        .replace(Regex("\\s+"), " ")
        .trim()

/** Durak (virgül, nokta) veya metin sonundan hemen önceki hareke ve tenvinler. */
private val WAQF_REGEX = Regex("[\\u064B-\\u0650]+(?=\\s*(?:[،؛.,]|$))")

/**
 * Vakıf kuralı: Arapça okunurken durulan yerde kelimenin son harekesi/tenvini okunmaz.
 * Örn: "مُحَمَّدٍ" metin sonunda "Muhammedin" değil "Muhammed" diye okunmalı.
 * Ekranda harekeli metin aynen gösterilir; bu dönüşüm sadece sesli okuma içindir.
 */
internal fun applyWaqf(arabic: String): String = WAQF_REGEX.replace(arabic.trim(), "")
