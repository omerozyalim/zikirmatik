package com.example.counter.audio

/**
 * Hazır ses kayıtları (ElevenLabs). Uygulamanın içinde durur; internet gerekmez.
 *  - Arapça okuma: Saber
 *  - Anlam: Türkçe Uğur Işık, İngilizce Terry Davies, Endonezce Sabiq,
 *    Rusça Denis, Urduca Amjid, Malayca Daud M, Farsça/Dari Omid
 * Kaydı olmayan dillerde anlam telefonun ses motoruyla okunur.
 *
 * Kayıt adı her zaman "<dil>_<zikir>" (Android: res/raw, iPhone: paketteki m4a).
 */
object DhikrAudio {
    /** Sesi olan zikirler. */
    private val DHIKR_IDS = setOf(
        "tevhid", "ihlas", "ayetelkursi", "nazar", "salavat", "fethiye", "munciye", "nariye",
        "zenginlik", "hamid", "saglik", "tovbe", "huzur", "dilek", "galib", "sukur",
        "tesbihat", "subhanallah", "tevhidtam", "yunus", "rabbena", "rabbenagfirli", "kureys",
        "istigfarbuyuk", "magfiret", "sabahdua", "tahlilsabah", "mizan"
    )

    /** Anlam kaydı olan diller. */
    private val MEANING_LANGS = setOf("tr", "en", "in", "ru", "ur", "ms", "fa")

    /** Zikrin Arapça kaydı (tesbihatta ilk aşama). */
    fun arabic(id: String): String? = when {
        id !in DHIKR_IDS -> null
        id == "tesbihat" -> "ar_tesbihat_1"
        else -> "ar_$id"
    }

    /**
     * Sayaca göre değişen okumalar: tesbihat 33/33/33, tevhid her 100.de tam hali.
     * Diğerlerinde null döner.
     */
    fun arabicVariant(id: String, count: Int): String? = when {
        id == "tesbihat" -> "ar_tesbihat_" + ((count / 33).coerceIn(0, 2) + 1)
        id == "tevhid" && (count + 1) % 100 == 0 -> "ar_tevhid_full"
        else -> null
    }

    /** Uygulama diline göre anlam kaydı (yoksa null). */
    fun meaning(language: String, id: String): String? {
        val lang = if (language == "id") "in" else language
        return if (lang in MEANING_LANGS && id in DHIKR_IDS) "${lang}_$id" else null
    }
}
