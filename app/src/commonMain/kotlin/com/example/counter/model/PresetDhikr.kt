package com.example.counter.model

import com.example.counter.res.Res
import com.example.counter.res.*

import org.jetbrains.compose.resources.StringResource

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
    val titleRes: StringResource,          // Örn: "Rızık & Zenginlik"
    val categoryRes: StringResource,       // Örn: "Rızık", "Sağlık", "Tövbe"
    val arabic: String,                    // Arapça asıl metin (sesli okuma da bu metinle yapılır)
    val transliterationRes: StringResource, // Latin harfleriyle okunuşu
    val meaningRes: StringResource,        // Anlamı / meali
    val descriptionRes: StringResource,    // Kısa fazilet / açıklama
    val targetCount: Int,                  // Otomatik atanacak hedef adet
    val tagColorHex: Long = 0xFF8C7351,
    /** Bilinen hatim sayısı (grup hatminde toplam olarak önerilir); yerleşik bir sayı yoksa null. */
    val hatimCount: Int? = null,
    /** Kur'an ayeti: mushaf yazısıyla (Amiri Quran) ve süslü ayet sonu işaretiyle gösterilir. */
    val isQuran: Boolean = false,
    /** true: kaynaklarda yerleşik bir hatim sayısı yok; [hatimCount] sadece önerilen bir sayıdır. */
    val hatimSuggested: Boolean = false,
    /** Tam sure: başında besmele gösterilir (sayıya girmez). Ayet parçalarında false. */
    val hasBesmele: Boolean = false
)

object PresetDhikrRepository {
    val presets: List<PresetDhikr> = listOf(
        PresetDhikr(
            id = "tevhid",
            titleRes = Res.string.dhikr_tevhid_title,
            categoryRes = Res.string.cat_tesbih,
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ",
            transliterationRes = Res.string.dhikr_tevhid_translit,
            meaningRes = Res.string.dhikr_tevhid_meaning,
            descriptionRes = Res.string.dhikr_tevhid_desc,
            targetCount = 100,
            tagColorHex = 0xFF8C7351,
            hatimCount = 70000
        ),
        PresetDhikr(
            id = "ihlas",
            titleRes = Res.string.dhikr_ihlas_title,
            categoryRes = Res.string.cat_kuran,
            arabic = "قُلْ هُوَ اللَّهُ أَحَدٌ ۝١ اللَّهُ الصَّمَدُ ۝٢ لَمْ يَلِدْ وَلَمْ يُولَدْ ۝٣ وَلَمْ يَكُنْ لَهُ كُفُوًا أَحَدٌ ۝٤",
            transliterationRes = Res.string.dhikr_ihlas_translit,
            meaningRes = Res.string.dhikr_ihlas_meaning,
            descriptionRes = Res.string.dhikr_ihlas_desc,
            targetCount = 1000,
            hatimCount = 1000,
            isQuran = true,
            hasBesmele = true
        ),
        PresetDhikr(
            id = "ayetelkursi",
            titleRes = Res.string.dhikr_ayetelkursi_title,
            categoryRes = Res.string.cat_kuran,
            arabic = "اللَّهُ لَا إِلَٰهَ إِلَّا هُوَ الْحَيُّ الْقَيُّومُ  ۚ  لَا تَأْخُذُهُ سِنَةٌ وَلَا نَوْمٌ  ۚ  " +
                "لَهُ مَا فِي السَّمَاوَاتِ وَمَا فِي الْأَرْضِ  ۗ  مَنْ ذَا الَّذِي يَشْفَعُ عِنْدَهُ إِلَّا بِإِذْنِهِ  ۚ  " +
                "يَعْلَمُ مَا بَيْنَ أَيْدِيهِمْ وَمَا خَلْفَهُمْ  ۖ  وَلَا يُحِيطُونَ بِشَيْءٍ مِنْ عِلْمِهِ إِلَّا بِمَا شَاءَ  ۚ  " +
                "وَسِعَ كُرْسِيُّهُ السَّمَاوَاتِ وَالْأَرْضَ  ۖ  وَلَا يَئُودُهُ حِفْظُهُمَا  ۚ  وَهُوَ الْعَلِيُّ الْعَظِيمُ ۝٢٥٥",
            transliterationRes = Res.string.dhikr_ayetelkursi_translit,
            meaningRes = Res.string.dhikr_ayetelkursi_meaning,
            descriptionRes = Res.string.dhikr_ayetelkursi_desc,
            targetCount = 313,
            hatimCount = 313,
            isQuran = true
        ),
        PresetDhikr(
            id = "nazar",
            titleRes = Res.string.dhikr_nazar_title,
            categoryRes = Res.string.cat_kuran,
            arabic = "وَإِن يَكَادُ الَّذِينَ كَفَرُوا لَيُزْلِقُونَكَ بِأَبْصَارِهِمْ لَمَّا سَمِعُوا الذِّكْرَ وَيَقُولُونَ إِنَّهُ لَمَجْنُونٌ ۝٥١ وَمَا هُوَ إِلَّا ذِكْرٌ لِّلْعَالَمِينَ ۝٥٢",
            transliterationRes = Res.string.dhikr_nazar_translit,
            meaningRes = Res.string.dhikr_nazar_meaning,
            descriptionRes = Res.string.dhikr_nazar_desc,
            targetCount = 7,
            isQuran = true
        ),
        PresetDhikr(
            id = "salavat",
            titleRes = Res.string.dhikr_salavat_title,
            categoryRes = Res.string.cat_salavat,
            arabic = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ",
            transliterationRes = Res.string.dhikr_salavat_translit,
            meaningRes = Res.string.dhikr_salavat_meaning,
            descriptionRes = Res.string.dhikr_salavat_desc,
            targetCount = 100,
            tagColorHex = 0xFF8C7351,
            hatimCount = 1000
        ),
        PresetDhikr(
            id = "fethiye",
            titleRes = Res.string.dhikr_fethiye_title,
            categoryRes = Res.string.cat_salavat,
            arabic = "اللَّهُمَّ صَلِّ وَسَلِّمْ وَبَارِكْ عَلَى سَيِّدِنَا مُحَمَّدٍ الْفَاتِحِ لِمَا أُغْلِقَ، " +
                "وَالْخَاتِمِ لِمَا سَبَقَ، نَاصِرِ الْحَقِّ بِالْحَقِّ، وَالْهَادِي إِلَى صِرَاطِكَ الْمُسْتَقِيمِ، " +
                "وَعَلَى آلِهِ حَقَّ قَدْرِهِ وَمِقْدَارِهِ الْعَظِيمِ",
            transliterationRes = Res.string.dhikr_fethiye_translit,
            meaningRes = Res.string.dhikr_fethiye_meaning,
            descriptionRes = Res.string.dhikr_fethiye_desc,
            targetCount = 100,
            hatimCount = 1000,
            hatimSuggested = true
        ),
        PresetDhikr(
            id = "munciye",
            titleRes = Res.string.dhikr_munciye_title,
            categoryRes = Res.string.cat_salavat,
            arabic = "اللَّهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ وَعَلَى آلِ سَيِّدِنَا مُحَمَّدٍ، " +
                "صَلَاةً تُنْجِينَا بِهَا مِنْ جَمِيعِ الْأَهْوَالِ وَالْآفَاتِ، " +
                "وَتَقْضِي لَنَا بِهَا جَمِيعَ الْحَاجَاتِ، " +
                "وَتُطَهِّرُنَا بِهَا مِنْ جَمِيعِ السَّيِّئَاتِ، " +
                "وَتَرْفَعُنَا بِهَا عِنْدَكَ أَعْلَى الدَّرَجَاتِ، " +
                "وَتُبَلِّغُنَا بِهَا أَقْصَى الْغَايَاتِ، " +
                "مِنْ جَمِيعِ الْخَيْرَاتِ فِي الْحَيَاةِ وَبَعْدَ الْمَمَاتِ، " +
                "إِنَّكَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliterationRes = Res.string.dhikr_munciye_translit,
            meaningRes = Res.string.dhikr_munciye_meaning,
            descriptionRes = Res.string.dhikr_munciye_desc,
            targetCount = 11,
            tagColorHex = 0xFF8C7351,
            hatimCount = 1000
        ),
        PresetDhikr(
            id = "nariye",
            titleRes = Res.string.dhikr_nariye_title,
            categoryRes = Res.string.cat_salavat,
            arabic = "اللَّهُمَّ صَلِّ صَلَاةً كَامِلَةً وَسَلِّمْ سَلَامًا تَامًّا عَلَى سَيِّدِنَا مُحَمَّدٍ " +
                "الَّذِي تَنْحَلُّ بِهِ الْعُقَدُ، وَتَنْفَرِجُ بِهِ الْكُرَبُ، وَتُقْضَى بِهِ الْحَوَائِجُ، " +
                "وَتُنَالُ بِهِ الرَّغَائِبُ وَحُسْنُ الْخَوَاتِيمِ، وَيُسْتَسْقَى الْغَمَامُ بِوَجْهِهِ الْكَرِيمِ، " +
                "وَعَلَى آلِهِ وَصَحْبِهِ فِي كُلِّ لَمْحَةٍ وَنَفَسٍ بِعَدَدِ كُلِّ مَعْلُومٍ لَكَ",
            transliterationRes = Res.string.dhikr_nariye_translit,
            meaningRes = Res.string.dhikr_nariye_meaning,
            descriptionRes = Res.string.dhikr_nariye_desc,
            targetCount = 4444,
            tagColorHex = 0xFF8C7351,
            hatimCount = 4444
        ),
        PresetDhikr(
            id = "zenginlik",
            titleRes = Res.string.dhikr_rizik_title,
            categoryRes = Res.string.cat_dua,
            arabic = "يَا فَتَّاحُ يَا رَزَّاقُ",
            transliterationRes = Res.string.dhikr_rizik_translit,
            meaningRes = Res.string.dhikr_rizik_meaning,
            descriptionRes = Res.string.dhikr_rizik_desc,
            targetCount = 797,
            tagColorHex = 0xFF8C7351,
            hatimCount = 797
        ),
        PresetDhikr(
            id = "hamid",
            titleRes = Res.string.dhikr_hamid_title,
            categoryRes = Res.string.cat_dua,
            arabic = "يَا حَمِيدَ الْفِعَالِ ذَا الْمَنِّ عَلَى جَمِيعِ خَلْقِهِ بِلُطْفِهِ",
            transliterationRes = Res.string.dhikr_hamid_translit,
            meaningRes = Res.string.dhikr_hamid_meaning,
            descriptionRes = Res.string.dhikr_hamid_desc,
            targetCount = 3
        ),
        PresetDhikr(
            id = "saglik",
            titleRes = Res.string.dhikr_saglik_title,
            categoryRes = Res.string.cat_dua,
            arabic = "يَا شَافِي جَلَّ جَلَالُهُ",
            transliterationRes = Res.string.dhikr_saglik_translit,
            meaningRes = Res.string.dhikr_saglik_meaning,
            descriptionRes = Res.string.dhikr_saglik_desc,
            targetCount = 391,
            tagColorHex = 0xFF8C7351,
            hatimCount = 391
        ),
        PresetDhikr(
            id = "tovbe",
            titleRes = Res.string.dhikr_tovbe_title,
            categoryRes = Res.string.cat_dua,
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْكَ",
            transliterationRes = Res.string.dhikr_tovbe_translit,
            meaningRes = Res.string.dhikr_tovbe_meaning,
            descriptionRes = Res.string.dhikr_tovbe_desc,
            targetCount = 100,
            tagColorHex = 0xFF8C7351,
            hatimCount = 1001
        ),
        PresetDhikr(
            id = "huzur",
            titleRes = Res.string.dhikr_huzur_title,
            categoryRes = Res.string.cat_dua,
            arabic = "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ الْعَلِيِّ الْعَظِيمِ",
            transliterationRes = Res.string.dhikr_huzur_translit,
            meaningRes = Res.string.dhikr_huzur_meaning,
            descriptionRes = Res.string.dhikr_huzur_desc,
            targetCount = 100,
            tagColorHex = 0xFF8C7351,
            hatimCount = 500
        ),
        PresetDhikr(
            id = "dilek",
            titleRes = Res.string.dhikr_dilek_title,
            categoryRes = Res.string.cat_dua,
            arabic = "حَسْبُنَا اللَّهُ وَنِعْمَ الْوَكِيلُ",
            transliterationRes = Res.string.dhikr_dilek_translit,
            meaningRes = Res.string.dhikr_dilek_meaning,
            descriptionRes = Res.string.dhikr_dilek_desc,
            targetCount = 450,
            tagColorHex = 0xFF8C7351,
            hatimCount = 450
        ),
        PresetDhikr(
            id = "galib",
            titleRes = Res.string.dhikr_galib_title,
            categoryRes = Res.string.cat_kuran,
            arabic = "وَاللَّهُ غَالِبٌ عَلَىٰ أَمْرِهِ",
            transliterationRes = Res.string.dhikr_galib_translit,
            meaningRes = Res.string.dhikr_galib_meaning,
            descriptionRes = Res.string.dhikr_galib_desc,
            targetCount = 100,
            isQuran = true,
            hatimCount = 1000,
            hatimSuggested = true
        ),
        PresetDhikr(
            id = "sukur",
            titleRes = Res.string.dhikr_sukur_title,
            categoryRes = Res.string.cat_tesbih,
            arabic = "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
            transliterationRes = Res.string.dhikr_sukur_translit,
            meaningRes = Res.string.dhikr_sukur_meaning,
            descriptionRes = Res.string.dhikr_sukur_desc,
            targetCount = 33,
            tagColorHex = 0xFF8C7351,
            hatimCount = 1000,
            hatimSuggested = true
        ),
        PresetDhikr(
            id = "tesbihat",
            titleRes = Res.string.dhikr_tesbihat_title,
            categoryRes = Res.string.cat_tesbih,
            arabic = "سُبْحَانَ اللَّهِ",
            transliterationRes = Res.string.dhikr_tesbihat_translit,
            meaningRes = Res.string.dhikr_tesbihat_meaning,
            descriptionRes = Res.string.dhikr_tesbihat_desc,
            targetCount = 99
        ),
        PresetDhikr(
            id = "subhanallah",
            titleRes = Res.string.dhikr_subhanallah_title,
            categoryRes = Res.string.cat_tesbih,
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ",
            transliterationRes = Res.string.dhikr_subhanallah_translit,
            meaningRes = Res.string.dhikr_subhanallah_meaning,
            descriptionRes = Res.string.dhikr_subhanallah_desc,
            targetCount = 100,
            hatimCount = 1000,
            hatimSuggested = true
        ),
        PresetDhikr(
            id = "tevhidtam",
            titleRes = Res.string.dhikr_tevhidtam_title,
            categoryRes = Res.string.cat_tesbih,
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliterationRes = Res.string.dhikr_tevhidtam_translit,
            meaningRes = Res.string.dhikr_tevhidtam_meaning,
            descriptionRes = Res.string.dhikr_tevhidtam_desc,
            targetCount = 100,
            hatimCount = 1000,
            hatimSuggested = true
        ),
        PresetDhikr(
            id = "yunus",
            titleRes = Res.string.dhikr_yunus_title,
            categoryRes = Res.string.cat_kuran,
            arabic = "لَا إِلَٰهَ إِلَّا أَنتَ سُبْحَانَكَ إِنِّي كُنتُ مِنَ الظَّالِمِينَ",
            transliterationRes = Res.string.dhikr_yunus_translit,
            meaningRes = Res.string.dhikr_yunus_meaning,
            descriptionRes = Res.string.dhikr_yunus_desc,
            targetCount = 100,
            isQuran = true,
            hatimCount = 1000,
            hatimSuggested = true
        ),
        PresetDhikr(
            id = "rabbena",
            titleRes = Res.string.dhikr_rabbena_title,
            categoryRes = Res.string.cat_dua,
            arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
            transliterationRes = Res.string.dhikr_rabbena_translit,
            meaningRes = Res.string.dhikr_rabbena_meaning,
            descriptionRes = Res.string.dhikr_rabbena_desc,
            targetCount = 100,
            isQuran = true
        ),
        PresetDhikr(
            id = "rabbenagfirli",
            titleRes = Res.string.dhikr_rabbenagfirli_title,
            categoryRes = Res.string.cat_dua,
            arabic = "رَبَّنَا اغْفِرْ لِي وَلِوَالِدَيَّ وَلِلْمُؤْمِنِينَ يَوْمَ يَقُومُ الْحِسَابُ",
            transliterationRes = Res.string.dhikr_rabbenagfirli_translit,
            meaningRes = Res.string.dhikr_rabbenagfirli_meaning,
            descriptionRes = Res.string.dhikr_rabbenagfirli_desc,
            targetCount = 100,
            isQuran = true
        ),
        PresetDhikr(
            id = "kureys",
            titleRes = Res.string.dhikr_kureys_title,
            categoryRes = Res.string.cat_kuran,
            arabic = "لِإِيلَافِ قُرَيْشٍ ۝١ إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ ۝٢ فَلْيَعْبُدُوا رَبَّ هَٰذَا الْبَيْتِ ۝٣ الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ ۝٤",
            transliterationRes = Res.string.dhikr_kureys_translit,
            meaningRes = Res.string.dhikr_kureys_meaning,
            descriptionRes = Res.string.dhikr_kureys_desc,
            targetCount = 11,
            isQuran = true,
            hasBesmele = true
        ),
        PresetDhikr(
            id = "istigfarbuyuk",
            titleRes = Res.string.dhikr_istigfarbuyuk_title,
            categoryRes = Res.string.cat_dua,
            arabic = "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ سُبْحَانَ اللَّهِ الْعَظِيمِ، أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ وَأَتُوبُ إِلَيْكَ",
            transliterationRes = Res.string.dhikr_istigfarbuyuk_translit,
            meaningRes = Res.string.dhikr_istigfarbuyuk_meaning,
            descriptionRes = Res.string.dhikr_istigfarbuyuk_desc,
            targetCount = 100
        ),
        PresetDhikr(
            id = "magfiret",
            titleRes = Res.string.dhikr_magfiret_title,
            categoryRes = Res.string.cat_dua,
            arabic = "اللَّهُمَّ مَغْفِرَتُكَ أَوْسَعُ مِنْ ذُنُوبِي وَرَحْمَتُكَ أَرْجَى عِنْدِي مِنْ عَمَلِي",
            transliterationRes = Res.string.dhikr_magfiret_translit,
            meaningRes = Res.string.dhikr_magfiret_meaning,
            descriptionRes = Res.string.dhikr_magfiret_desc,
            targetCount = 7
        ),
        PresetDhikr(
            id = "sabahdua",
            titleRes = Res.string.dhikr_sabahdua_title,
            categoryRes = Res.string.cat_dua,
            arabic = "يَا حَيُّ يَا قَيُّومُ يَا ذَا الْجَلَالِ وَالْإِكْرَامِ، أَسْأَلُكَ أَنْ تُحْيِيَ قَلْبِي بِنُورِ مَعْرِفَتِكَ أَبَدًا، يَا اللَّهُ يَا اللَّهُ يَا اللَّهُ يَا بَدِيعَ السَّمَاوَاتِ وَالْأَرْضِ",
            transliterationRes = Res.string.dhikr_sabahdua_translit,
            meaningRes = Res.string.dhikr_sabahdua_meaning,
            descriptionRes = Res.string.dhikr_sabahdua_desc,
            targetCount = 3
        ),
        PresetDhikr(
            id = "tahlilsabah",
            titleRes = Res.string.dhikr_tahlilsabah_title,
            categoryRes = Res.string.cat_tesbih,
            arabic = "لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ، لَهُ الْمُلْكُ وَلَهُ الْحَمْدُ يُحْيِي وَيُمِيتُ، وَهُوَ حَيٌّ لَا يَمُوتُ، بِيَدِهِ الْخَيْرُ، وَهُوَ عَلَى كُلِّ شَيْءٍ قَدِيرٌ",
            transliterationRes = Res.string.dhikr_tahlilsabah_translit,
            meaningRes = Res.string.dhikr_tahlilsabah_meaning,
            descriptionRes = Res.string.dhikr_tahlilsabah_desc,
            targetCount = 10
        ),
        PresetDhikr(
            id = "mizan",
            titleRes = Res.string.dhikr_mizan_title,
            categoryRes = Res.string.cat_tesbih,
            arabic = "سُبْحَانَ اللَّهِ مِلْءَ الْمِيزَانِ وَمُنْتَهَى الْعِلْمِ وَمَبْلَغَ الرِّضَا وَزِنَةَ الْعَرْشِ",
            transliterationRes = Res.string.dhikr_mizan_translit,
            meaningRes = Res.string.dhikr_mizan_meaning,
            descriptionRes = Res.string.dhikr_mizan_desc,
            targetCount = 3
        )
    )
}
