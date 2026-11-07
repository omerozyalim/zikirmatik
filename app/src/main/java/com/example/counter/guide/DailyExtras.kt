package com.example.counter.guide

import java.time.LocalDate

/**
 * Bugün sekmesinin ek içerikleri: günün görevi, günün kıssası ve tarihte bugün.
 * Kıssalar Kur'an, Buhârî ve Siyer kaynaklarına dayanır; her birinin kaynağı yazılıdır.
 * Yayından önce bir hocanın kontrol etmesi gerekir.
 */

data class DailyTask(val text: String)

data class Story(
    val title: String,
    val text: String,
    val source: String
)

data class HistoryEvent(
    val month: Int,
    val day: Int,
    val year: Int,
    val text: String
)

object DailyExtrasRepository {

    val tasks: List<DailyTask> = listOf(
        DailyTask("Bugün beş kişiye selam ver."),
        DailyTask("Bugün iki kişiye gülümse."),
        DailyTask("Bir kediyi ya da bir sokak hayvanını besle."),
        DailyTask("Anne ve babanı ara, onlara dua et."),
        DailyTask("Bir sayfa Kur'an oku ve anlamını bir kere düşün."),
        DailyTask("Bir komşunun ya da akrabanın hâlini sor."),
        DailyTask("Küçük de olsa bir sadaka ver."),
        DailyTask("Yolda gördüğün zararlı bir şeyi kaldır."),
        DailyTask("Birine içinden geçen bir iltifat et."),
        DailyTask("Bir hastayı ara ya da ziyaret et."),
        DailyTask("Bugün birine bir iyilikte bulun, karşılık bekleme."),
        DailyTask("Bugün dedikodu yapmadan geçir; konuştuğun her sözü bir kez düşün."),
        DailyTask("Bir ihtiyacı olan birine yardım et."),
        DailyTask("Bugün bir kişiyi affet ya da gönlünü aldığın birine haber ver.")
    )

    val stories: List<Story> = listOf(
        Story(
            title = "Hz. Yusuf ve kardeşleri",
            text = "Hz. Yusuf'u kıskanan kardeşleri onu bir kuyuya attılar. Yıllar sonra Mısır'da hazineleri yöneten olan Yusuf, " +
                "kardeşlerini affetti ve \"Bugün size bir kınama yok; Allah sizi bağışlasın\" dedi. Kıssa, kıskançlığın yıkıcılığını " +
                "ve affın yüceliğini anlatır.",
            source = "Kur'an-ı Kerim, Yusuf suresi"
        ),
        Story(
            title = "Hz. İbrahim ve ateş",
            text = "Kavmi İbrahim'i yakmak için büyük bir ateş yaktı. İbrahim, \"Allah bana yeter, O ne güzel vekildir\" dedi. " +
                "Allah ateşe, \"Ey ateş, İbrahim'e karşı serin ve selamet ol\" buyurdu. Kıssa, Allah'a teslimiyetin ve tevekkülün " +
                "gücünü gösterir.",
            source = "Kur'an-ı Kerim, Enbiyâ suresi, 68-69"
        ),
        Story(
            title = "Hz. Süleyman ve karınca",
            text = "Hz. Süleyman ordusuyla geçerken bir karınca, \"Ey karıncalar, yuvalarınıza girin ki Süleyman ve ordusu " +
                "farkına varmadan sizi ezmesin\" dedi. Süleyman bu sözü duyunca gülümsedi ve Rabbine şükretti. Kıssa, " +
                "en küçük canlının bile hakkının gözetilmesini anlatır.",
            source = "Kur'an-ı Kerim, Neml suresi, 18-19"
        ),
        Story(
            title = "Hz. Eyyub'un sabrı",
            text = "Hz. Eyyub hastalık ve sıkıntıyla imtihan edildi. Uzun süre sabretti, sonunda Rabbine şöyle dua etti: " +
                "\"Bana zarar dokundu, Sen merhametlilerin en merhametlisisin.\" Allah onun duasını kabul etti ve şifa verdi. " +
                "Kıssa, sabrın ve duanın gücünü anlatır.",
            source = "Kur'an-ı Kerim, Enbiyâ suresi, 83-84"
        ),
        Story(
            title = "Hicret ve Sevr mağarası",
            text = "Hz. Peygamber ve Hz. Ebu Bekir Mekke'den Medine'ye hicret ederken Sevr mağarasına sığındılar. Müşrikler mağaranın " +
                "önüne kadar geldiler. Ebu Bekir endişelenince Peygamber Efendimiz \"Üzülme, Allah bizimle beraberdir\" buyurdu. " +
                "Kıssa, tevekkülü ve Allah'ın koruyuculuğunu anlatır.",
            source = "Kur'an-ı Kerim, Tevbe suresi, 40; Buhârî"
        ),
        Story(
            title = "Hz. Muhammed'in Taif yolculuğu",
            text = "Taif halkı Peygamber Efendimiz'i davetini kabul etmedi ve taşlattı. Ayakları kanlar içinde kalmıştı. " +
                "Melek, isterse Taif'i iki dağ arasında ezebileceğini söyledi. Peygamberimiz ise \"Umarım Allah, onların " +
                "nesillerinden Kendisine ibadet edecek kimseler çıkarır\" buyurdu. Kıssa, merhametin ve sabrın büyüklüğünü anlatır.",
            source = "Siyer kaynakları; Buhârî, Bed'ü'l-halk"
        ),
        Story(
            title = "Musa ve Hızır",
            text = "Hz. Musa, Allah'ın bildirdiği bir âlimle, yani Hızır ile yolculuğa çıktı. Hızır bir gemiyi deldi, bir çocuğu " +
                "öldürdü, yıkılmak üzere olan bir duvarı onardı. Musa her seferinde itiraz etti. Hızır sonunda bu işlerin hikmetini " +
                "açıkladı: Gemi bir zalimin elinden kurtarılmıştı, çocuğun ana babasına zarar gelmesin diye, duvarın altında da iki " +
                "yetimin hazinesi vardı. Kıssa, aceleci hükümden kaçınmayı ve sabrı öğretir.",
            source = "Kur'an-ı Kerim, Kehf suresi, 60-82; Buhârî"
        ),
        Story(
            title = "Hz. Yunus'un duası",
            text = "Hz. Yunus, kavmini bırakıp gitti ve bir balığın karnında kaldı. Karanlıklar içinde Rabbine şöyle dua etti: " +
                "\"Senden başka ilah yoktur. Seni tenzih ederim. Ben gerçekten zalimlerden oldum.\" Allah onu kurtardı. " +
                "Kıssa, zor anda yapılan samimi tövbenin kurtuluşa vesile olduğunu anlatır.",
            source = "Kur'an-ı Kerim, Enbiyâ suresi, 87-88"
        ),
        Story(
            title = "Ashab-ı Kehf",
            text = "Bir grup genç, inançlarını korumak için şehirden çıkıp bir mağaraya sığındı. Allah onları yüzlerce yıl uykuya daldırdı. " +
                "Uyandıklarında aradan çok zaman geçmişti. Kıssa, imanı korumak için sığınmanın ve Allah'ın koruyuculuğunun " +
                "güzelliğini anlatır.",
            source = "Kur'an-ı Kerim, Kehf suresi, 9-26"
        ),
        Story(
            title = "Hz. Zekeriyya ve Meryem",
            text = "Hz. Zekeriyya, Meryem'in yanında her zaman rızık bulduğunu görünce \"Ey Meryem, bu sana nereden geliyor?\" diye sordu. " +
                "Meryem, \"O Allah'ın katındandır, Allah dilediğine hesapsız rızık verir\" dedi. Bu olay Hz. Zekeriyya'ya da umut " +
                "verdi ve o da Rabbine dua etti. Kıssa, duanın ve Allah'a güvenin gücünü anlatır.",
            source = "Kur'an-ı Kerim, Âl-i İmrân suresi, 37-38"
        )
    )

    /** Tarihte bugün: kaynağı net olan olaylar. Bu güne kayıt yoksa kart gösterilmez. */
    val history: List<HistoryEvent> = listOf(
        HistoryEvent(3, 3, 1924, "Türkiye'de halifelik kaldırıldı."),
        HistoryEvent(4, 23, 1920, "TBMM, Ankara'da ilk kez toplandı."),
        HistoryEvent(5, 19, 1919, "Mustafa Kemal Atatürk, Samsun'a ayak bastı ve Kurtuluş Savaşı başladı."),
        HistoryEvent(5, 29, 1453, "İstanbul fethedildi."),
        HistoryEvent(7, 24, 1923, "Lozan Antlaşması imzalandı."),
        HistoryEvent(8, 30, 1922, "Başkomutan Meydan Muharebesi'nde büyük bir zafer kazanıldı."),
        HistoryEvent(10, 13, 1923, "TBMM, Ankara'yı başkent ilan etti."),
        HistoryEvent(10, 29, 1923, "Türkiye Cumhuriyeti ilan edildi."),
        HistoryEvent(11, 1, 1922, "Saltanat kaldırıldı."),
        HistoryEvent(11, 10, 1938, "Mustafa Kemal Atatürk, İstanbul'da vefat etti."),
        HistoryEvent(3, 18, 1915, "Çanakkale Deniz Zaferi kazanıldı.")
    )

    fun taskFor(date: LocalDate): DailyTask = tasks[(date.toEpochDay() % tasks.size).toInt()]

    fun storyFor(date: LocalDate): Story = stories[(date.toEpochDay() % stories.size).toInt()]

    fun historyFor(date: LocalDate): HistoryEvent? =
        history.find { it.month == date.monthValue && it.day == date.dayOfMonth }
}
