package com.example.counter.model

import androidx.annotation.StringRes
import com.example.counter.R

/**
 * Tavsiye edilen tesbihlerin veri modeli.
 *
 * Arapça metin her dilde aynı olduğu için burada tutulur. Başlık, okunuş, anlam ve açıklama ise
 * cihaz diline göre değişir; bunlar res/values-xx/strings.xml dosyalarından gelir
 * (values = İngilizce, values-tr = Türkçe, values-in = Endonezce, values-ar = Arapça).
 * Yeni bir zikir eklerken her dil dosyasına da ilgili metinleri eklemeyi unutmayın.
 */
data class PresetDhikr(
    val id: String,
    @StringRes val titleRes: Int,          // Örn: "Rızık & Zenginlik"
    @StringRes val categoryRes: Int,       // Örn: "Rızık", "Sağlık", "Tövbe"
    val arabic: String,                    // Arapça asıl metin (sesli okuma da bu metinle yapılır)
    @StringRes val transliterationRes: Int, // Latin harfleriyle okunuşu
    @StringRes val meaningRes: Int,        // Anlamı / meali
    @StringRes val descriptionRes: Int,    // Kısa fazilet / açıklama
    val targetCount: Int,                  // Otomatik atanacak hedef adet
    val tagColorHex: Long = 0xFF8C7351
)

object PresetDhikrRepository {
    val presets: List<PresetDhikr> = listOf(
        PresetDhikr(
            id = "tevhid",
            titleRes = R.string.dhikr_tevhid_title,
            categoryRes = R.string.cat_tevhid,
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ",
            transliterationRes = R.string.dhikr_tevhid_translit,
            meaningRes = R.string.dhikr_tevhid_meaning,
            descriptionRes = R.string.dhikr_tevhid_desc,
            targetCount = 100,
            tagColorHex = 0xFF2F4A6B // Gök Mavisi
        ),
        PresetDhikr(
            id = "salavat",
            titleRes = R.string.dhikr_salavat_title,
            categoryRes = R.string.cat_salavat,
            arabic = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ",
            transliterationRes = R.string.dhikr_salavat_translit,
            meaningRes = R.string.dhikr_salavat_meaning,
            descriptionRes = R.string.dhikr_salavat_desc,
            targetCount = 100,
            tagColorHex = 0xFF3F6B4E // Nane Yeşili
        ),
        PresetDhikr(
            id = "munciye",
            titleRes = R.string.dhikr_munciye_title,
            categoryRes = R.string.cat_salavat,
            arabic = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِ سَيِّدِنَا مُحَمَّدٍ، " +
                "صَلَاةً تُنْجِينَا بِهَا مِنْ جَمِيعِ الْأَهْوَالِ وَالْآفَاتِ، " +
                "وَتَقْضِي لَنَا بِهَا جَمِيعَ الْحَاجَاتِ، " +
                "وَتُطَهِّرُنَا بِهَا مِنْ جَمِيعِ السَّيِّئَاتِ، " +
                "وَتَرْفَعُنَا بِهَا عِنْدَكَ أَعْلَى الدَّرَجَاتِ، " +
                "وَتُبَلِّغُنَا بِهَا أَقْصَى الْغَايَاتِ، " +
                "مِنْ جَمِيعِ الْخَيْرَاتِ فِي الْحَيَاةِ وَبَعْدَ الْمَمَاتِ، " +
                "إِنَّكَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliterationRes = R.string.dhikr_munciye_translit,
            meaningRes = R.string.dhikr_munciye_meaning,
            descriptionRes = R.string.dhikr_munciye_desc,
            targetCount = 11,
            tagColorHex = 0xFF3F6B4E // Nane Yeşili
        ),
        PresetDhikr(
            id = "nariye",
            titleRes = R.string.dhikr_nariye_title,
            categoryRes = R.string.cat_salavat,
            arabic = "اللَّهُمَّ صَلِّ صَلَاةً كَامِلَةً وَسَلِّمْ سَلَامًا تَامًّا عَلَى سَيِّدِنَا مُحَمَّدٍ " +
                "الَّذِي تَنْحَلُّ بِهِ الْعُقَدُ، وَتَنْفَرِجُ بِهِ الْكُرَبُ، وَتُقْضَى بِهِ الْحَوَائِجُ، " +
                "وَتُنَالُ بِهِ الرَّغَائِبُ وَحُسْنُ الْخَوَاتِيمِ، وَيُسْتَسْقَى الْغَمَامُ بِوَجْهِهِ الْكَرِيمِ، " +
                "وَعَلَى آلِهِ وَصَحْبِهِ فِي كُلِّ لَمْحَةٍ وَنَفَسٍ بِعَدَدِ كُلِّ مَعْلُومٍ لَكَ",
            transliterationRes = R.string.dhikr_nariye_translit,
            meaningRes = R.string.dhikr_nariye_meaning,
            descriptionRes = R.string.dhikr_nariye_desc,
            targetCount = 4444,
            tagColorHex = 0xFF3F6B4E // Nane Yeşili
        ),
        PresetDhikr(
            id = "zenginlik",
            titleRes = R.string.dhikr_rizik_title,
            categoryRes = R.string.cat_rizik,
            arabic = "يَا فَتَّاحُ يَا رَزَّاقُ",
            transliterationRes = R.string.dhikr_rizik_translit,
            meaningRes = R.string.dhikr_rizik_meaning,
            descriptionRes = R.string.dhikr_rizik_desc,
            targetCount = 797,
            tagColorHex = 0xFF9A7A3A // Gold
        ),
        PresetDhikr(
            id = "saglik",
            titleRes = R.string.dhikr_saglik_title,
            categoryRes = R.string.cat_saglik,
            arabic = "يَا شَافِي جَلَّ جَلَالُهُ",
            transliterationRes = R.string.dhikr_saglik_translit,
            meaningRes = R.string.dhikr_saglik_meaning,
            descriptionRes = R.string.dhikr_saglik_desc,
            targetCount = 391,
            tagColorHex = 0xFF2E6B6B // Camgöbeği
        ),
        PresetDhikr(
            id = "tovbe",
            titleRes = R.string.dhikr_tovbe_title,
            categoryRes = R.string.cat_tovbe,
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْهِ",
            transliterationRes = R.string.dhikr_tovbe_translit,
            meaningRes = R.string.dhikr_tovbe_meaning,
            descriptionRes = R.string.dhikr_tovbe_desc,
            targetCount = 100,
            tagColorHex = 0xFF6B4E7A // Eflatun
        ),
        PresetDhikr(
            id = "huzur",
            titleRes = R.string.dhikr_huzur_title,
            categoryRes = R.string.cat_huzur,
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
            transliterationRes = R.string.dhikr_huzur_translit,
            meaningRes = R.string.dhikr_huzur_meaning,
            descriptionRes = R.string.dhikr_huzur_desc,
            targetCount = 100,
            tagColorHex = 0xFF4E7A6B // Su Yeşili
        ),
        PresetDhikr(
            id = "dilek",
            titleRes = R.string.dhikr_dilek_title,
            categoryRes = R.string.cat_dilek,
            arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            transliterationRes = R.string.dhikr_dilek_translit,
            meaningRes = R.string.dhikr_dilek_meaning,
            descriptionRes = R.string.dhikr_dilek_desc,
            targetCount = 450,
            tagColorHex = 0xFF8E3B34 // Mercan
        ),
        PresetDhikr(
            id = "sukur",
            titleRes = R.string.dhikr_sukur_title,
            categoryRes = R.string.cat_sukur,
            arabic = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            transliterationRes = R.string.dhikr_sukur_translit,
            meaningRes = R.string.dhikr_sukur_meaning,
            descriptionRes = R.string.dhikr_sukur_desc,
            targetCount = 33,
            tagColorHex = 0xFF9A6B2F // Kehribar
        )
    )
}
