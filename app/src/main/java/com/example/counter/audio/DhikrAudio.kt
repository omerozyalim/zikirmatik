package com.example.counter.audio

import com.example.counter.R

/**
 * Hazır ses kayıtları (ElevenLabs, Opus/OGG 32 kbps mono), uygulamanın içinde; internet gerekmez.
 *  - Arapça okuma: Saber
 *  - Anlam:
 *    Türkçe: Uğur Işık
 *    İngilizce: Terry Davies
 *    Endonezce: Sabiq
 *    Rusça: Denis
 *    Urduca: Amjid
 *    Malayca: Daud M
 *    Farsça/Dari: Omid
 * Kaydı olmayan dillerde anlam telefonun ses motoruyla okunur.
 * Yeni dil eklemek: ses-kaynak/al.py ile dosyaları res/raw'a çevir, buraya bir harita ve when satırı ekle.
 */
object DhikrAudio {
    val arabic: Map<String, Int> = mapOf(
        "tevhid" to R.raw.ar_tevhid,
        "ihlas" to R.raw.ar_ihlas,
        "ayetelkursi" to R.raw.ar_ayetelkursi,
        "salavat" to R.raw.ar_salavat,
        "fethiye" to R.raw.ar_fethiye,
        "munciye" to R.raw.ar_munciye,
        "nariye" to R.raw.ar_nariye,
        "zenginlik" to R.raw.ar_zenginlik,
        "saglik" to R.raw.ar_saglik,
        "tovbe" to R.raw.ar_tovbe,
        "huzur" to R.raw.ar_huzur,
        "dilek" to R.raw.ar_dilek,
        "galib" to R.raw.ar_galib,
        "sukur" to R.raw.ar_sukur,
        "tesbihat" to R.raw.ar_tesbihat_1,
        "subhanallah" to R.raw.ar_subhanallah,
        "tevhidtam" to R.raw.ar_tevhidtam,
        "yunus" to R.raw.ar_yunus,
        "nazar" to R.raw.ar_nazar,
        "rabbena" to R.raw.ar_rabbena,
        "rabbenagfirli" to R.raw.ar_rabbenagfirli,
        "kureys" to R.raw.ar_kureys,
        "istigfarbuyuk" to R.raw.ar_istigfarbuyuk,
        "magfiret" to R.raw.ar_magfiret,
        "sabahdua" to R.raw.ar_sabahdua,
        "tahlilsabah" to R.raw.ar_tahlilsabah,
        "mizan" to R.raw.ar_mizan,
        "hamid" to R.raw.ar_hamid
    )

    private val tesbihatPhases = listOf(R.raw.ar_tesbihat_1, R.raw.ar_tesbihat_2, R.raw.ar_tesbihat_3)

    /** Sayaca göre değişen okumalar (tesbihat 33/33/33, tevhid her 100.de tam hali); diğerlerinde null. */
    fun arabicVariant(id: String, count: Int): Int? = when {
        id == "tesbihat" -> tesbihatPhases[(count / 33).coerceIn(0, 2)]
        id == "tevhid" && (count + 1) % 100 == 0 -> R.raw.ar_tevhid_full
        else -> null
    }

    private val turkish: Map<String, Int> = mapOf(
        "tevhid" to R.raw.tr_tevhid,
        "ihlas" to R.raw.tr_ihlas,
        "ayetelkursi" to R.raw.tr_ayetelkursi,
        "salavat" to R.raw.tr_salavat,
        "fethiye" to R.raw.tr_fethiye,
        "munciye" to R.raw.tr_munciye,
        "nariye" to R.raw.tr_nariye,
        "zenginlik" to R.raw.tr_zenginlik,
        "saglik" to R.raw.tr_saglik,
        "tovbe" to R.raw.tr_tovbe,
        "huzur" to R.raw.tr_huzur,
        "dilek" to R.raw.tr_dilek,
        "galib" to R.raw.tr_galib,
        "sukur" to R.raw.tr_sukur,
        "tesbihat" to R.raw.tr_tesbihat,
        "subhanallah" to R.raw.tr_subhanallah,
        "tevhidtam" to R.raw.tr_tevhidtam,
        "yunus" to R.raw.tr_yunus,
        "nazar" to R.raw.tr_nazar,
        "rabbena" to R.raw.tr_rabbena,
        "rabbenagfirli" to R.raw.tr_rabbenagfirli,
        "kureys" to R.raw.tr_kureys,
        "istigfarbuyuk" to R.raw.tr_istigfarbuyuk,
        "magfiret" to R.raw.tr_magfiret,
        "sabahdua" to R.raw.tr_sabahdua,
        "tahlilsabah" to R.raw.tr_tahlilsabah,
        "mizan" to R.raw.tr_mizan,
        "hamid" to R.raw.tr_hamid
    )

    private val english: Map<String, Int> = mapOf(
        "tevhid" to R.raw.en_tevhid,
        "ihlas" to R.raw.en_ihlas,
        "ayetelkursi" to R.raw.en_ayetelkursi,
        "salavat" to R.raw.en_salavat,
        "fethiye" to R.raw.en_fethiye,
        "munciye" to R.raw.en_munciye,
        "nariye" to R.raw.en_nariye,
        "zenginlik" to R.raw.en_zenginlik,
        "saglik" to R.raw.en_saglik,
        "tovbe" to R.raw.en_tovbe,
        "huzur" to R.raw.en_huzur,
        "dilek" to R.raw.en_dilek,
        "galib" to R.raw.en_galib,
        "sukur" to R.raw.en_sukur,
        "tesbihat" to R.raw.en_tesbihat,
        "subhanallah" to R.raw.en_subhanallah,
        "tevhidtam" to R.raw.en_tevhidtam,
        "yunus" to R.raw.en_yunus,
        "nazar" to R.raw.en_nazar,
        "rabbena" to R.raw.en_rabbena,
        "rabbenagfirli" to R.raw.en_rabbenagfirli,
        "kureys" to R.raw.en_kureys,
        "istigfarbuyuk" to R.raw.en_istigfarbuyuk,
        "magfiret" to R.raw.en_magfiret,
        "sabahdua" to R.raw.en_sabahdua,
        "tahlilsabah" to R.raw.en_tahlilsabah,
        "mizan" to R.raw.en_mizan,
        "hamid" to R.raw.en_hamid
    )

    private val indonesian: Map<String, Int> = mapOf(
        "tevhid" to R.raw.in_tevhid,
        "ihlas" to R.raw.in_ihlas,
        "ayetelkursi" to R.raw.in_ayetelkursi,
        "salavat" to R.raw.in_salavat,
        "fethiye" to R.raw.in_fethiye,
        "munciye" to R.raw.in_munciye,
        "nariye" to R.raw.in_nariye,
        "zenginlik" to R.raw.in_zenginlik,
        "saglik" to R.raw.in_saglik,
        "tovbe" to R.raw.in_tovbe,
        "huzur" to R.raw.in_huzur,
        "dilek" to R.raw.in_dilek,
        "galib" to R.raw.in_galib,
        "sukur" to R.raw.in_sukur,
        "tesbihat" to R.raw.in_tesbihat,
        "subhanallah" to R.raw.in_subhanallah,
        "tevhidtam" to R.raw.in_tevhidtam,
        "yunus" to R.raw.in_yunus,
        "nazar" to R.raw.in_nazar,
        "rabbena" to R.raw.in_rabbena,
        "rabbenagfirli" to R.raw.in_rabbenagfirli,
        "kureys" to R.raw.in_kureys,
        "istigfarbuyuk" to R.raw.in_istigfarbuyuk,
        "magfiret" to R.raw.in_magfiret,
        "sabahdua" to R.raw.in_sabahdua,
        "tahlilsabah" to R.raw.in_tahlilsabah,
        "mizan" to R.raw.in_mizan,
        "hamid" to R.raw.in_hamid
    )

    private val russian: Map<String, Int> = mapOf(
        "tevhid" to R.raw.ru_tevhid,
        "ihlas" to R.raw.ru_ihlas,
        "ayetelkursi" to R.raw.ru_ayetelkursi,
        "salavat" to R.raw.ru_salavat,
        "fethiye" to R.raw.ru_fethiye,
        "munciye" to R.raw.ru_munciye,
        "nariye" to R.raw.ru_nariye,
        "zenginlik" to R.raw.ru_zenginlik,
        "saglik" to R.raw.ru_saglik,
        "tovbe" to R.raw.ru_tovbe,
        "huzur" to R.raw.ru_huzur,
        "dilek" to R.raw.ru_dilek,
        "galib" to R.raw.ru_galib,
        "sukur" to R.raw.ru_sukur,
        "tesbihat" to R.raw.ru_tesbihat,
        "subhanallah" to R.raw.ru_subhanallah,
        "tevhidtam" to R.raw.ru_tevhidtam,
        "yunus" to R.raw.ru_yunus,
        "nazar" to R.raw.ru_nazar,
        "rabbena" to R.raw.ru_rabbena,
        "rabbenagfirli" to R.raw.ru_rabbenagfirli,
        "kureys" to R.raw.ru_kureys,
        "istigfarbuyuk" to R.raw.ru_istigfarbuyuk,
        "magfiret" to R.raw.ru_magfiret,
        "sabahdua" to R.raw.ru_sabahdua,
        "tahlilsabah" to R.raw.ru_tahlilsabah,
        "mizan" to R.raw.ru_mizan,
        "hamid" to R.raw.ru_hamid
    )

    private val urdu: Map<String, Int> = mapOf(
        "tevhid" to R.raw.ur_tevhid,
        "ihlas" to R.raw.ur_ihlas,
        "ayetelkursi" to R.raw.ur_ayetelkursi,
        "salavat" to R.raw.ur_salavat,
        "fethiye" to R.raw.ur_fethiye,
        "munciye" to R.raw.ur_munciye,
        "nariye" to R.raw.ur_nariye,
        "zenginlik" to R.raw.ur_zenginlik,
        "saglik" to R.raw.ur_saglik,
        "tovbe" to R.raw.ur_tovbe,
        "huzur" to R.raw.ur_huzur,
        "dilek" to R.raw.ur_dilek,
        "galib" to R.raw.ur_galib,
        "sukur" to R.raw.ur_sukur,
        "tesbihat" to R.raw.ur_tesbihat,
        "subhanallah" to R.raw.ur_subhanallah,
        "tevhidtam" to R.raw.ur_tevhidtam,
        "yunus" to R.raw.ur_yunus,
        "nazar" to R.raw.ur_nazar,
        "rabbena" to R.raw.ur_rabbena,
        "rabbenagfirli" to R.raw.ur_rabbenagfirli,
        "kureys" to R.raw.ur_kureys,
        "istigfarbuyuk" to R.raw.ur_istigfarbuyuk,
        "magfiret" to R.raw.ur_magfiret,
        "sabahdua" to R.raw.ur_sabahdua,
        "tahlilsabah" to R.raw.ur_tahlilsabah,
        "mizan" to R.raw.ur_mizan,
        "hamid" to R.raw.ur_hamid
    )

    private val malay: Map<String, Int> = mapOf(
        "tevhid" to R.raw.ms_tevhid,
        "ihlas" to R.raw.ms_ihlas,
        "ayetelkursi" to R.raw.ms_ayetelkursi,
        "salavat" to R.raw.ms_salavat,
        "fethiye" to R.raw.ms_fethiye,
        "munciye" to R.raw.ms_munciye,
        "nariye" to R.raw.ms_nariye,
        "zenginlik" to R.raw.ms_zenginlik,
        "saglik" to R.raw.ms_saglik,
        "tovbe" to R.raw.ms_tovbe,
        "huzur" to R.raw.ms_huzur,
        "dilek" to R.raw.ms_dilek,
        "galib" to R.raw.ms_galib,
        "sukur" to R.raw.ms_sukur,
        "tesbihat" to R.raw.ms_tesbihat,
        "subhanallah" to R.raw.ms_subhanallah,
        "tevhidtam" to R.raw.ms_tevhidtam,
        "yunus" to R.raw.ms_yunus,
        "nazar" to R.raw.ms_nazar,
        "rabbena" to R.raw.ms_rabbena,
        "rabbenagfirli" to R.raw.ms_rabbenagfirli,
        "kureys" to R.raw.ms_kureys,
        "istigfarbuyuk" to R.raw.ms_istigfarbuyuk,
        "magfiret" to R.raw.ms_magfiret,
        "sabahdua" to R.raw.ms_sabahdua,
        "tahlilsabah" to R.raw.ms_tahlilsabah,
        "mizan" to R.raw.ms_mizan,
        "hamid" to R.raw.ms_hamid
    )

    private val persian: Map<String, Int> = mapOf(
        "tevhid" to R.raw.fa_tevhid,
        "ihlas" to R.raw.fa_ihlas,
        "ayetelkursi" to R.raw.fa_ayetelkursi,
        "salavat" to R.raw.fa_salavat,
        "fethiye" to R.raw.fa_fethiye,
        "munciye" to R.raw.fa_munciye,
        "nariye" to R.raw.fa_nariye,
        "zenginlik" to R.raw.fa_zenginlik,
        "saglik" to R.raw.fa_saglik,
        "tovbe" to R.raw.fa_tovbe,
        "huzur" to R.raw.fa_huzur,
        "dilek" to R.raw.fa_dilek,
        "galib" to R.raw.fa_galib,
        "sukur" to R.raw.fa_sukur,
        "tesbihat" to R.raw.fa_tesbihat,
        "subhanallah" to R.raw.fa_subhanallah,
        "tevhidtam" to R.raw.fa_tevhidtam,
        "yunus" to R.raw.fa_yunus,
        "nazar" to R.raw.fa_nazar,
        "rabbena" to R.raw.fa_rabbena,
        "rabbenagfirli" to R.raw.fa_rabbenagfirli,
        "kureys" to R.raw.fa_kureys,
        "istigfarbuyuk" to R.raw.fa_istigfarbuyuk,
        "magfiret" to R.raw.fa_magfiret,
        "sabahdua" to R.raw.fa_sabahdua,
        "tahlilsabah" to R.raw.fa_tahlilsabah,
        "mizan" to R.raw.fa_mizan,
        "hamid" to R.raw.fa_hamid
    )

    /** Uygulama diline göre anlam kaydı (yoksa null). */
    fun meaning(language: String, id: String): Int? = when (language) {
        "tr" -> turkish[id]
        "en" -> english[id]
        "in", "id" -> indonesian[id]
        "ru" -> russian[id]
        "ur" -> urdu[id]
        "ms" -> malay[id]
        "fa" -> persian[id]
        else -> null
    }
}
