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
    val tagColorHex: Long = 0xFF8C7351,
    /** Bilinen hatim sayısı (grup hatminde toplam olarak önerilir); yerleşik bir sayı yoksa null. */
    val hatimCount: Int? = null,
    /** Kur'an ayeti: mushaf yazısıyla (Amiri Quran) ve süslü ayet sonu işaretiyle gösterilir. */
    val isQuran: Boolean = false,
    /** true: kaynaklarda yerleşik bir hatim sayısı yok; [hatimCount] sadece önerilen bir sayıdır. */
    val hatimSuggested: Boolean = false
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
            tagColorHex = 0xFF8C7351,
            hatimCount = 70000
        ),
        PresetDhikr(
            id = "ihlas",
            titleRes = R.string.dhikr_ihlas_title,
            categoryRes = R.string.cat_kuran,
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝١ اللَّهُ الصَّمَدُ ۝٢ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝٣ وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ ۝٤",
            transliterationRes = R.string.dhikr_ihlas_translit,
            meaningRes = R.string.dhikr_ihlas_meaning,
            descriptionRes = R.string.dhikr_ihlas_desc,
            targetCount = 1000,
            hatimCount = 1000,
            isQuran = true
        ),
        PresetDhikr(
            id = "ayetelkursi",
            titleRes = R.string.dhikr_ayetelkursi_title,
            categoryRes = R.string.cat_kuran,
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ ۚ لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ ۚ " +
                "لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ ۗ مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ ۚ " +
                "يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ ۖ وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ ۚ " +
                "وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ ۖ وَلَا يَئُودُهُ حِفْظُهُمَا ۚ وَهُوَ الْعَلِيُّ الْعَظِيمُ ۝٢٥٥",
            transliterationRes = R.string.dhikr_ayetelkursi_translit,
            meaningRes = R.string.dhikr_ayetelkursi_meaning,
            descriptionRes = R.string.dhikr_ayetelkursi_desc,
            targetCount = 313,
            hatimCount = 313,
            isQuran = true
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
            tagColorHex = 0xFF8C7351,
            hatimCount = 1000
        ),
        PresetDhikr(
            id = "fethiye",
            titleRes = R.string.dhikr_fethiye_title,
            categoryRes = R.string.cat_salavat,
            arabic = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ الْفَاتِحِ لِمَا أُغْلِقَ، " +
                "وَالْخَاتِمِ لِمَا سَبَقَ، نَاصِرِ الْحَقِّ بِالْحَقِّ، وَالْهَادِي إِلَى صِرَاطِكَ الْمُسْتَقِيمِ، " +
                "وَعَلَى آلِهِ حَقَّ قَدْرِهِ وَمِقْدَارِهِ الْعَظِيمِ",
            transliterationRes = R.string.dhikr_fethiye_translit,
            meaningRes = R.string.dhikr_fethiye_meaning,
            descriptionRes = R.string.dhikr_fethiye_desc,
            targetCount = 100,
            hatimCount = 1000,
            hatimSuggested = true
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
            tagColorHex = 0xFF8C7351,
            hatimCount = 1000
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
            tagColorHex = 0xFF8C7351,
            hatimCount = 4444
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
            tagColorHex = 0xFF8C7351,
            hatimCount = 797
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
            tagColorHex = 0xFF8C7351,
            hatimCount = 391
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
            tagColorHex = 0xFF8C7351,
            hatimCount = 1001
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
            tagColorHex = 0xFF8C7351,
            hatimCount = 500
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
            tagColorHex = 0xFF8C7351,
            hatimCount = 450
        ),
        PresetDhikr(
            id = "galib",
            titleRes = R.string.dhikr_galib_title,
            categoryRes = R.string.cat_kuran,
            arabic = "وَاللَّهُ غَالِبٌ عَلَىٰ أَمْرِهِ",
            transliterationRes = R.string.dhikr_galib_translit,
            meaningRes = R.string.dhikr_galib_meaning,
            descriptionRes = R.string.dhikr_galib_desc,
            targetCount = 100,
            isQuran = true,
            hatimCount = 1000,
            hatimSuggested = true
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
            tagColorHex = 0xFF8C7351,
            hatimCount = 1000,
            hatimSuggested = true
        )
    )
}
