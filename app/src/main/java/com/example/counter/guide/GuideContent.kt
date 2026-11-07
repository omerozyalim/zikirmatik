package com.example.counter.guide

/**
 * Rehber içeriği (şimdilik Türkçe; Hanefî mezhebi ve Diyanet ilmihali esas alındı).
 * Bütün metinler bu dosyada: bir yanlış görülürse buradan düzeltilir.
 * Arapça metinler ve anlamlar yayından önce bir hoca tarafından kontrol edilmelidir.
 */

/** Adımda okunan dua: Arapça, okunuş ve anlam. */
data class GuideDua(
    val arabic: String,
    val transliteration: String,
    val meaning: String
)

data class GuideStep(
    val title: String,
    val text: String,
    val duas: List<GuideDua> = emptyList()
)

data class GuideTopic(
    val id: String,
    val title: String,
    val summary: String,
    val steps: List<GuideStep>
)

/** Ezber bölümündeki sure. Ayetler ayrı ayrı tutulur ki ezber modları ayet ayet çalışsın. */
data class Surah(
    val id: String,
    val name: String,
    val meaning: String,
    val verses: List<String>
)

object GuideRepository {
    /** Ezber sekmesini açan özel konu; adımı yoktur. */
    const val SURAH_TOPIC_ID = "sureler"

    private val besmele = GuideDua(
        arabic = "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
        transliteration = "Bismillâhirrahmânirrahîm",
        meaning = "Rahman ve Rahim olan Allah'ın adıyla."
    )

    private val sübhaneke = GuideDua(
        arabic = "سُبْحَانَكَ اللَّهُمَّ وَبِحَمْدِكَ وَتَبَارَكَ اسْمُكَ وَتَعَالَى جَدُّكَ وَلَا إِلَهَ غَيْرُكَ",
        transliteration = "Sübhânekallâhümme ve bihamdik, ve tebârakasmük, ve teâlâ ceddük, ve lâ ilâhe gayrük.",
        meaning = "Allah'ım, seni hamdinle tenzih ederim. Adın mübarek, şanın yücedir. Senden başka ilah yoktur."
    )

    private val tekbir = GuideDua(
        arabic = "اللَّهُ أَكْبَرُ",
        transliteration = "Allâhü ekber",
        meaning = "Allah en büyüktür."
    )

    private val rükûTesbihi = GuideDua(
        arabic = "سُبْحَانَ رَبِّيَ الْعَظِيمِ",
        transliteration = "Sübhâne Rabbiyel-azîm",
        meaning = "Büyük Rabbim'i tesbih ederim. (3 kez)"
    )

    private val semiallah = GuideDua(
        arabic = "سَمِعَ اللَّهُ لِمَنْ حَمِدَهُ، رَبَّنَا وَلَكَ الْحَمْدُ",
        transliteration = "Semiallâhü limen hamideh, Rabbenâ ve leke'l-hamd",
        meaning = "Allah, kendisine hamdedeni işitir. Rabbimiz, hamd sanadır."
    )

    private val secdeTesbihi = GuideDua(
        arabic = "سُبْحَانَ رَبِّيَ الْأَعْلَى",
        transliteration = "Sübhâne Rabbiyel-a'lâ",
        meaning = "En yüce Rabbim'i tesbih ederim. (3 kez)"
    )

    private val iki_secde_arasi = GuideDua(
        arabic = "رَبِّ اغْفِرْ لِي",
        transliteration = "Rabbiğfirlî",
        meaning = "Rabbim, beni bağışla."
    )

    private val tahiyyat = GuideDua(
        arabic = "التَّحِيَّاتُ لِلَّهِ وَالصَّلَوَاتُ وَالطَّيِّبَاتُ، السَّلَامُ عَلَيْكَ أَيُّهَا النَّبِيُّ وَرَحْمَةُ اللَّهِ وَبَرَكَاتُهُ، " +
            "السَّلَامُ عَلَيْنَا وَعَلَى عِبَادِ اللَّهِ الصَّالِحِينَ، أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ",
        transliteration = "Ettehiyyâtü lillâhi ves-salevâtü vet-tayyibât. Esselâmü aleyke eyyühen-nebiyyü ve rahmetullâhi ve berekâtüh. " +
            "Esselâmü aleynâ ve alâ ibâdillâhis-sâlihîn. Eşhedü en lâ ilâhe illallâh ve eşhedü enne Muhammeden abdühû ve resûlüh.",
        meaning = "Bütün dil, beden ve mal ibadetleri Allah'a mahsustur. Ey Peygamber, sana selam, Allah'ın rahmeti ve bereketi olsun. " +
            "Bize ve Allah'ın salih kullarına selam olsun. Allah'tan başka ilah olmadığına, Muhammed'in O'nun kulu ve elçisi olduğuna şahitlik ederim."
    )

    private val salli = GuideDua(
        arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا صَلَّيْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
        transliteration = "Allâhümme salli alâ Muhammedin ve alâ âli Muhammed, kemâ salleyte alâ İbrâhîme ve alâ âli İbrâhîm, innake hamîdun mecîd.",
        meaning = "Allah'ım, İbrahim'e ve âline salat ettiğin gibi, Muhammed'e ve âline de salat et. Şüphesiz sen övülmeye layıksın, yücesin."
    )

    private val bârik = GuideDua(
        arabic = "اللَّهُمَّ بَارِكْ عَلَى مُحَمَّدٍ وَعَلَى آلِ مُحَمَّدٍ كَمَا بَارَكْتَ عَلَى إِبْرَاهِيمَ وَعَلَى آلِ إِبْرَاهِيمَ إِنَّكَ حَمِيدٌ مَجِيدٌ",
        transliteration = "Allâhümme bârik alâ Muhammedin ve alâ âli Muhammed, kemâ bârekte alâ İbrâhîme ve alâ âli İbrâhîm, innake hamîdun mecîd.",
        meaning = "Allah'ım, İbrahim'e ve âline bereket verdiğin gibi, Muhammed'e ve âline de bereket ver. Şüphesiz sen övülmeye layıksın, yücesin."
    )

    private val rabbenâ = GuideDua(
        arabic = "رَبَّنَا آتِنَا فِي الدُّنْيَا حَسَنَةً وَفِي الْآخِرَةِ حَسَنَةً وَقِنَا عَذَابَ النَّارِ",
        transliteration = "Rabbenâ âtinâ fid-dünyâ haseneh, ve fil-âhirati haseneh, ve kınâ azâbennâr.",
        meaning = "Rabbimiz, bize dünyada da iyilik ver, ahirette de iyilik ver ve bizi ateş azabından koru."
    )

    private val orucNiyet = GuideDua(
        arabic = "نَوَيْتُ أَنْ أَصُومَ غَدًا مِنْ شَهْرِ رَمَضَانَ",
        transliteration = "Nevaytü en esûme gadan min şehri Ramazân.",
        meaning = "Yarın Ramazan ayının orucunu tutmaya niyet ettim."
    )

    private val iftarDuasi = GuideDua(
        arabic = "اللَّهُمَّ لَكَ صُمْتُ وَبِكَ آمَنْتُ وَعَلَيْكَ تَوَكَّلْتُ وَعَلَى رِزْقِكَ أَفْطَرْتُ",
        transliteration = "Allâhümme leke sumtü ve bike âmentü ve aleyke tevekkeltü ve alâ rizkıke eftartü.",
        meaning = "Allah'ım, senin rızan için oruç tuttum, sana iman ettim, sana tevekkül ettim ve senin verdiğin rızıkla orucumu açtım."
    )

    private val selam = GuideDua(
        arabic = "السَّلَامُ عَلَيْكُمْ وَرَحْمَةُ اللَّهِ",
        transliteration = "Esselâmü aleyküm ve rahmetullâh",
        meaning = "Allah'ın selamı ve rahmeti üzerinize olsun."
    )

    private val abdestSonrasi = GuideDua(
        arabic = "أَشْهَدُ أَنْ لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ لَا شَرِيكَ لَهُ وَأَشْهَدُ أَنَّ مُحَمَّدًا عَبْدُهُ وَرَسُولُهُ. " +
            "اللَّهُمَّ اجْعَلْنِي مِنَ التَّوَّابِينَ وَاجْعَلْنِي مِنَ الْمُتَطَهِّرِينَ",
        transliteration = "Eşhedü en lâ ilâhe illallâhü vahdehû lâ şerîke leh, ve eşhedü enne Muhammeden abdühû ve resûlüh. Allâhümmecalnî minet-tevvâbîne vecalnî minel-mütetahhirîn.",
        meaning = "Allah'tan başka ilah olmadığına, tek olduğuna ve ortağı bulunmadığına şahitlik ederim. Muhammed'in O'nun kulu ve elçisi olduğuna şahitlik ederim. Allah'ım, beni tövbe edenlerden ve temizlenenlerden eyle."
    )

    val topics: List<GuideTopic> = listOf(
        GuideTopic(
            id = "abdest",
            title = "Abdest nasıl alınır?",
            summary = "Adım adım, 9 adımda abdest.",
            steps = listOf(
                GuideStep(
                    title = "Niyet ve besmele",
                    text = "Kalbinden abdest almaya niyet et. Ardından \"Bismillah\" diyerek başla.",
                    duas = listOf(besmele)
                ),
                GuideStep(
                    title = "Eller",
                    text = "İki elini bileklerine kadar üç kez yıka. Parmak aralarını da yıkamayı unutma."
                ),
                GuideStep(
                    title = "Ağza su",
                    text = "Sağ elinle avuç dolusu su alıp ağzına üç kez ver ve çalkala."
                ),
                GuideStep(
                    title = "Buruna su",
                    text = "Sağ elinle burnuna üç kez su çek, sol elinle burnunu temizle."
                ),
                GuideStep(
                    title = "Yüz",
                    text = "Yüzünü üç kez yıka: saç bitimlerinden çene altına, bir kulak yumuşağından öbürüne kadar."
                ),
                GuideStep(
                    title = "Kollar",
                    text = "Önce sağ kolunu, sonra sol kolunu dirseklerle birlikte üç kez yıka."
                ),
                GuideStep(
                    title = "Baş",
                    text = "Islak ellerinle başının dörtte birini bir kez mesh et: saç diplerinden ensene doğru."
                ),
                GuideStep(
                    title = "Kulaklar",
                    text = "Şehadet parmaklarını kulaklarının içine, başparmaklarını kulak arkasına koyup bir kez mesh et."
                ),
                GuideStep(
                    title = "Ayaklar",
                    text = "Önce sağ ayağını, sonra sol ayağını topuklarla birlikte üç kez yıka. Parmak aralarını da temizle.",
                    duas = listOf(abdestSonrasi)
                )
            )
        ),
        GuideTopic(
            id = "namaz",
            title = "Namaz nasıl kılınır?",
            summary = "Sabah namazı (2 rekât) üzerinden adım adım.",
            steps = listOf(
                GuideStep(
                    title = "Hazırlık ve niyet",
                    text = "Abdestli ol, temiz bir yer seç ve kıbleye dön. Kalbinden hangi namazı kıldığını niyet et: " +
                        "bugünkü sabah namazının farzını kılmaya niyet ettim."
                ),
                GuideStep(
                    title = "İftitah tekbiri",
                    text = "Ellerini kulaklarının hizasına kaldır ve \"Allahü ekber\" de. Sonra ellerini göbek altında birleştir.",
                    duas = listOf(tekbir)
                ),
                GuideStep(
                    title = "Ayakta okuma",
                    text = "Önce Sübhâneke'yi oku. Sonra sessizce besmele çekip Fatiha'yı ve ardından kısa bir sure oku " +
                        "(örneğin İhlas).",
                    duas = listOf(sübhaneke, besmele)
                ),
                GuideStep(
                    title = "Rükû",
                    text = "\"Allahü ekber\" diyerek eğil. Ellerini dizlerine koy, sırtın düz olsun. Üç kez tesbih et.",
                    duas = listOf(rükûTesbihi)
                ),
                GuideStep(
                    title = "Doğrulma",
                    text = "Doğrulurken \"Semiallahü limen hamideh\" de, tam dik durduğunda \"Rabbenâ ve leke'l-hamd\" de.",
                    duas = listOf(semiallah)
                ),
                GuideStep(
                    title = "Birinci secde",
                    text = "\"Allahü ekber\" diyerek secdeye in. Alnın, burnun, ellerin, dizlerin ve ayak parmaklarının uçları yere değsin. Üç kez tesbih et.",
                    duas = listOf(secdeTesbihi)
                ),
                GuideStep(
                    title = "İki secde arası",
                    text = "\"Allahü ekber\" diyerek otur ve kısa bir dua et.",
                    duas = listOf(iki_secde_arasi)
                ),
                GuideStep(
                    title = "İkinci secde",
                    text = "Yine \"Allahü ekber\" diyerek ikinci secdeyi yap ve tesbihi üç kez tekrarla.",
                    duas = listOf(secdeTesbihi)
                ),
                GuideStep(
                    title = "İkinci rekât",
                    text = "Ayağa kalk, \"Allahü ekber\" de. Bu rekâtta Sübhâneke okunmaz; doğrudan Fatiha ve bir sure okunur. " +
                        "Ardından rükû ve iki secdeyi aynı şekilde yap."
                ),
                GuideStep(
                    title = "Oturuş ve tahiyyat",
                    text = "İkinci secdeden sonra otur. Parmağını şehadet hareketine getirerek Tahiyyat'ı oku. Ardından Salli ve Bârik duaları da okunur.",
                    duas = listOf(tahiyyat, salli, bârik)
                ),
                GuideStep(
                    title = "Selam",
                    text = "Önce sağa, sonra sola dönerek selam ver. Namaz bitmiştir.",
                    duas = listOf(selam)
                ),
                GuideStep(
                    title = "Namazdan sonra dua",
                    text = "İstediğin duayı yapabilirsin. Dilersen Rabbenâ duasıyla bitir.",
                    duas = listOf(rabbenâ)
                )
            )
        ),
        GuideTopic(
            id = "rekat",
            title = "Namaz vakitleri ve rekâtlar",
            summary = "Her vaktin farz, sünnet ve vitir sayıları.",
            steps = listOf(
                GuideStep(
                    title = "Günlük namazlar",
                    text = "Sabah: 2 farz\n\n" +
                        "Öğle: 4 sünnet, 4 farz, 2 sünnet\n\n" +
                        "İkindi: 4 sünnet, 4 farz\n\n" +
                        "Akşam: 3 farz, 2 sünnet\n\n" +
                        "Yatsı: 4 sünnet, 4 farz, 2 sünnet, 3 vitir"
                ),
                GuideStep(
                    title = "Farz, sünnet, vitir",
                    text = "Farz namazlar kesinlikle kılınması gereken namazlardır. Sünnetler Peygamberimizin uygulamasıdır, " +
                        "kılınması büyük sevaptır. Vitir Hanefî mezhebinde vaciptir (kılınması gerekir)."
                )
            )
        ),
        GuideTopic(
            id = "oruc",
            title = "Oruç",
            summary = "Niyet, sahur, iftar ve oruç bozan şeyler.",
            steps = listOf(
                GuideStep(
                    title = "Niyet",
                    text = "Ramazan orucu için niyet, gece (imsaktan önce) kalpten yapılır. Sözle de söylemek güzeldir.",
                    duas = listOf(orucNiyet)
                ),
                GuideStep(
                    title = "Sahur ve imsak",
                    text = "Sahurda yemek sünnettir. İmsak vaktine kadar yemek ve içmek caizdir; imsak girince oruç başlar."
                ),
                GuideStep(
                    title = "Oruç bozan şeyler",
                    text = "Bilerek yemek veya içmek, bilerek kusmak, cinsel ilişkide bulunmak orucu bozar. " +
                        "Bu durumda o günün orucunu sonra kaza etmek gerekir."
                ),
                GuideStep(
                    title = "Oruç bozmayan şeyler",
                    text = "Unutarak yemek ve içmek, istemeden ağza gelen sinek veya toz, diş fırçalarken yutulmayan tükürük " +
                        "oruca zarar vermez. Emin olamadığın durumda bir hocaya sor."
                ),
                GuideStep(
                    title = "İftar",
                    text = "Güneş batınca orucunu aç. İftarda dua etmek sünnettir.",
                    duas = listOf(iftarDuasi)
                ),
                GuideStep(
                    title = "Hastalık ve yolculuk",
                    text = "Hasta olan, yolcu, hamile veya emzikli kişiler belirli durumlarda orucu sonra tutabilir veya fidye verebilir. " +
                        "Bu durumlar için mutlaka bir hocaya danış."
                )
            )
        ),
        GuideTopic(
            id = SURAH_TOPIC_ID,
            title = "Namaz sureleri (ezber)",
            summary = "Fatiha, İhlas, Felak ve diğerleri; dinle, ezberle, kendini dene.",
            steps = emptyList()
        )
    )

    /** Surelerin Türkçe okunuşu: Arapçanın Türkçe harflerle, tek parça hâlinde. */
    val transliterations: Map<String, String> = mapOf(
        "fatiha" to "Bismillâhirrahmânirrahîm. El-hamdü lillâhi rabbil-âlemîn. Errahmânirrahîm. Mâliki yevmid-dîn. " +
            "İyyâke na'büdü ve iyyâke neste'în. İhdinas-sırâtal-müstakîm. Sırâtallezîne en'amte aleyhim, gayril-mağdûbi aleyhim ve leddâllîn.",
        "ihlas" to "Kul hüvallâhü ehad. Allâhus-samed. Lem yelid ve lem yûled. Ve lem yekün lehû küfüven ehad.",
        "felak" to "Kul eûzü birabbil-felak. Min şerri mâ halak. Ve min şerri gâsikın izâ veka. Ve min şerrin-neffâsâti fil-ukad. Ve min şerri hâsidin izâ hased.",
        "nas" to "Kul eûzü birabbin-nâs. Melikin-nâs. İlâhin-nâs. Min şerril-vesvâsil-hannâs. Ellezî yuvesvisü fî sudûrin-nâs. Minel-cinnati ven-nâs.",
        "kevser" to "İnnâ a'taynâkel-kevser. Fe salli li rabbike venhar. İnne şânieke hüvel-ebter.",
        "asr" to "Vel-asr. İnnel-insâne lefî husr. İllellezîne âmenû ve amilüs-sâlihâti ve tevâsev bil-hakkı ve tevâsev bis-sabr.",
        "fil" to "Elem tera keyfe fe'ale rabbüke biashâbil-fîl. Elem yec'al keydehüm fî tadlîl. Ve ersele aleyhim tayran ebâbîl. " +
            "Termîhim bihicâratin min siccîl. Fe ce'alehüm ke'asfin me'kûl.",
        "kureys" to "Li îlâfi Kureyş. Îlâfihim rihlet eşşitâi vessayf. Fe ya'büdû rabbe hâzel-beyt. Ellezî et'amehüm min cû'ın ve âmenehüm min havf.",
        "maun" to "Era'eytellezî yükezzibü bid-dîn. Fezâlikellezî yedu'ül-yetîm. Ve lâ yahuddu alâ taâmil-miskîn. Fe veylün lil-musallîn. " +
            "Ellezîne hüm an salâtihim sâhûn. Ellezîne hüm yurâûn. Ve yemne'ûnel-mâ'ûn."
    )

    /**
     * Surelerin ayet anlamları (Türkçe), sırasıyla her ayetin karşılığı.
     * Diyanet meali esas alınarak sadeleştirilmiştir; yayından önce kontrol edilmeli.
     */
    val verseMeanings: Map<String, List<String>> = mapOf(
        "fatiha" to listOf(
            "Rahman ve Rahim olan Allah'ın adıyla.",
            "Hamd, âlemlerin Rabbi Allah'a mahsustur.",
            "O, Rahman ve Rahim'dir.",
            "Din gününün sahibidir.",
            "Yalnız sana ibadet eder, yalnız senden yardım dileriz.",
            "Bizi doğru yola ilet.",
            "Kendilerine nimet verdiklerin yoluna; gazaba uğrayanların ve sapanların yoluna değil."
        ),
        "ihlas" to listOf(
            "De ki: O Allah, tek ve bir'dir.",
            "Allah, Samed'dir; her şey O'na muhtaçtır, O ise hiçbir şeye muhtaç değildir.",
            "Doğurmamış ve doğurulmamıştır.",
            "Hiçbir şey O'na denk değildir."
        ),
        "felak" to listOf(
            "De ki: Sabahın Rabbine sığınırım.",
            "Yarattığı şeylerin şerrinden.",
            "Karanlığı çöktüğünde gecenin şerrinden.",
            "Düğümlere üfleyen büyücülerin şerrinden.",
            "Kıskandığı zaman kıskançlığın şerrinden."
        ),
        "nas" to listOf(
            "De ki: İnsanların Rabbine sığınırım.",
            "İnsanların Melikine (hükümdarına).",
            "İnsanların İlâhına.",
            "Sinsi vesvesecinin şerrinden.",
            "O ki insanların göğüslerine vesvese verir.",
            "Cinlerden ve insanlardan olan."
        ),
        "kevser" to listOf(
            "Şüphesiz biz sana Kevser'i verdik.",
            "Rabbin için namaz kıl ve kurban kes.",
            "Sana kin besleyen, şüphesiz soyu kesik olandır."
        ),
        "asr" to listOf(
            "Asra yemin olsun ki,",
            "Gerçekten insan hüsrandadır.",
            "Ancak iman edip salih amel işleyenler, birbirlerine hakkı ve sabrı tavsiye edenler hariç."
        ),
        "fil" to listOf(
            "Rabbinin fil sahiplerine ne yaptığını görmedin mi?",
            "Onların tuzaklarını boşa çıkarmadı mı?",
            "Üzerlerine sürü sürü kuşlar gönderdi.",
            "Onlara pişmiş çamurdan taşlar atıyorlardı.",
            "Onları yenilmiş ot yaprağı gibi yaptı."
        ),
        "kureys" to listOf(
            "Kureyş'in alışkanlığı için,",
            "Kış ve yaz yolculuklarına alışmaları için.",
            "Bu evin Rabbine ibadet etsinler.",
            "O, onları açlıktan doyurdu ve korkudan emin kıldı."
        ),
        "maun" to listOf(
            "Dini yalanlayanı gördün mü?",
            "İşte o, yetimi itip kakar.",
            "Yoksulu doyurmaya teşvik etmez.",
            "Vay o namaz kılanlara!",
            "Onlar ki namazlarından gafil olanlardır.",
            "Gösteriş yapanlardır.",
            "Yardıma muhtaçlara küçük bir yardım bile esirgerler."
        )
    )

    /** Ezber sekmesindeki sureler. Namazda en çok okunanlar. */
    val surahs: List<Surah> = listOf(
        Surah(
            id = "fatiha",
            name = "Fatiha",
            meaning = "Kur'an'ın başlangıcı; hamd, dua ve yardım talebi.",
            verses = listOf(
                "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
                "الْحَمْدُ لِلَّهِ رَبِّ الْعَالَمِينَ",
                "الرَّحْمَنِ الرَّحِيمِ",
                "مَالِكِ يَوْمِ الدِّينِ",
                "إِيَّاكَ نَعْبُدُ وَإِيَّاكَ نَسْتَعِينُ",
                "اهْدِنَا الصِّرَاطَ الْمُسْتَقِيمَ",
                "صِرَاطَ الَّذِينَ أَنْعَمْتَ عَلَيْهِمْ غَيْرِ الْمَغْضُوبِ عَلَيْهِمْ وَلَا الضَّالِّينَ"
            )
        ),
        Surah(
            id = "ihlas",
            name = "İhlas",
            meaning = "Allah'ın birliği ve eşsizliği.",
            verses = listOf(
                "قُلْ هُوَ اللَّهُ أَحَدٌ",
                "اللَّهُ الصَّمَدُ",
                "لَمْ يَلِدْ وَلَمْ يُولَدْ",
                "وَلَمْ يَكُن لَّهُ كُفُوًا أَحَدٌ"
            )
        ),
        Surah(
            id = "felak",
            name = "Felak",
            meaning = "Sabahın Rabbine sığınma.",
            verses = listOf(
                "قُلْ أَعُوذُ بِرَبِّ الْفَلَقِ",
                "مِن شَرِّ مَا خَلَقَ",
                "وَمِن شَرِّ غَاسِقٍ إِذَا وَقَبَ",
                "وَمِن شَرِّ النَّفَّاثَاتِ فِي الْعُقَدِ",
                "وَمِن شَرِّ حَاسِدٍ إِذَا حَسَدَ"
            )
        ),
        Surah(
            id = "nas",
            name = "Nas",
            meaning = "İnsanların Rabbine sığınma.",
            verses = listOf(
                "قُلْ أَعُوذُ بِرَبِّ النَّاسِ",
                "مَلِكِ النَّاسِ",
                "إِلَٰهِ النَّاسِ",
                "مِن شَرِّ الْوَسْوَاسِ الْخَنَّاسِ",
                "الَّذِي يُوَسْوِسُ فِي صُدُورِ النَّاسِ",
                "مِنَ الْجِنَّةِ وَالنَّاسِ"
            )
        ),
        Surah(
            id = "kevser",
            name = "Kevser",
            meaning = "Kevser nimeti ve Rabbe şükür.",
            verses = listOf(
                "إِنَّا أَعْطَيْنَاكَ الْكَوْثَرَ",
                "فَصَلِّ لِرَبِّكَ وَانْحَرْ",
                "إِنَّ شَانِئَكَ هُوَ الْأَبْتَرُ"
            )
        ),
        Surah(
            id = "asr",
            name = "Asr",
            meaning = "Zaman; iman edip salih amel işleyenlerin kurtuluşu.",
            verses = listOf(
                "وَالْعَصْرِ",
                "إِنَّ الْإِنسَانَ لَفِي خُسْرٍ",
                "إِلَّا الَّذِينَ آمَنُوا وَعَمِلُوا الصَّالِحَاتِ وَتَوَاصَوْا بِالْحَقِّ وَتَوَاصَوْا بِالصَّبْرِ"
            )
        ),
        Surah(
            id = "fil",
            name = "Fil",
            meaning = "Ebrehe ordusunun helak edilmesi.",
            verses = listOf(
                "أَلَمْ تَرَ كَيْفَ فَعَلَ رَبُّكَ بِأَصْحَابِ الْفِيلِ",
                "أَلَمْ يَجْعَلْ كَيْدَهُمْ فِي تَضْلِيلٍ",
                "وَأَرْسَلَ عَلَيْهِمْ طَيْرًا أَبَابِيلَ",
                "تَرْمِيهِم بِحِجَارَةٍ مِّن سِجِّيلٍ",
                "فَجَعَلَهُمْ كَعَصْفٍ مَّأْكُولٍ"
            )
        ),
        Surah(
            id = "kureys",
            name = "Kureyş",
            meaning = "Kureyş'in nimetleri ve Allah'a ibadet.",
            verses = listOf(
                "لِإِيلَافِ قُرَيْشٍ",
                "إِيلَافِهِمْ رِحْلَةَ الشِّتَاءِ وَالصَّيْفِ",
                "فَلْيَعْبُدُوا رَبَّ هَذَا الْبَيْتِ",
                "الَّذِي أَطْعَمَهُم مِّن جُوعٍ وَآمَنَهُم مِّنْ خَوْفٍ"
            )
        ),
        Surah(
            id = "maun",
            name = "Mâûn",
            meaning = "Yetime, yoksula yardımın önemi; namazda ihmalin uyarısı.",
            verses = listOf(
                "أَرَأَيْتَ الَّذِي يُكَذِّبُ بِالدِّينِ",
                "فَذَلِكَ الَّذِي يَدُعُّ الْيَتِيمَ",
                "وَلَا يَحُضُّ عَلَى طَعَامِ الْمِسْكِينِ",
                "فَوَيْلٌ لِّلْمُصَلِّينَ",
                "الَّذِينَ هُمْ عَن صَلَاتِهِمْ سَاهُونَ",
                "الَّذِينَ هُمْ يُرَاءُونَ",
                "وَيَمْنَعُونَ الْمَاعُونَ"
            )
        )
    )
}
