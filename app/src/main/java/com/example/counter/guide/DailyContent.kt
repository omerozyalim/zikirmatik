package com.example.counter.guide

import java.time.LocalDate

/**
 * Bugün sekmesindeki günlük söz. Kaynakları belirtilmiş ayet, hadis ve sözler.
 * Ayet mealleri Diyanet meali esasına göre kısaltılmış ve sadeleştirilmiştir; yayından önce kontrol edilmeli.
 * Liste bir başlangıç setidir; her gün listedeki sıradaki söz gösterilir ve liste döngüsel olarak tekrar eder.
 */
data class DailyWord(
    val text: String,
    val source: String
)

object DailyRepository {
    val words: List<DailyWord> = listOf(
        DailyWord("Allah hiçbir nefse gücünün yettiğinden fazlasını yüklemez.", "Bakara, 286"),
        DailyWord("Şüphesiz zorlukla beraber bir kolaylık vardır.", "İnşirah, 6"),
        DailyWord("Biliniz ki kalpler ancak Allah'ı anmakla huzur bulur.", "Ra'd, 28"),
        DailyWord("Kim Allah'a tevekkül ederse, O ona yeter.", "Talâk, 3"),
        DailyWord("Ey iman edenler! Sabır ve namazla yardım dileyin. Şüphesiz Allah sabredenlerle beraberdir.", "Bakara, 153"),
        DailyWord("Sizin en hayırlınız, Kur'an'ı öğrenen ve öğretendir.", "Buhârî"),
        DailyWord("Ameller niyetlere göredir.", "Buhârî, Müslim"),
        DailyWord("Temizlik imanın yarısıdır.", "Müslim"),
        DailyWord("Kolaylaştırın, zorlaştırmayın; müjdeleyin, nefret ettirmeyin.", "Buhârî"),
        DailyWord("Güler yüzle yapılan bir tebessüm bile sadakadır.", "Tirmizî"),
        DailyWord("Allah, bir kulunun hayrını dilediğinde onu dinde anlayış sahibi kılar.", "Buhârî, Müslim"),
        DailyWord("Sabır, ilk darbede gösterilendir.", "Buhârî, Müslim"),
        DailyWord("Şükrederseniz elbette size nimetimi artırırım.", "İbrahim, 7"),
        DailyWord("Rabbiniz şöyle buyurdu: Bana dua edin, duanıza icabet edeyim.", "Mü'min, 60"),
        DailyWord("Sana kullarım beni sorduğunda, şüphesiz ben yakınım. Dua edenin duasına icabet ederim.", "Bakara, 186"),
        DailyWord("Sadaka malı eksiltmez.", "Müslim"),
        DailyWord("Güçlü kimse, güreşte rakibini yenen değil, öfkesi anında kendini tutabilendir.", "Buhârî, Müslim"),
        DailyWord("Komşusu açken tok yatan bizden değildir.", "Taberânî"),
        DailyWord("Dünya bir köprüdür; onun üzerinden geçin, üzerinde yerleşmeyin.", "Taberânî"),
        DailyWord("Bir ağaç dikene, o ağaçtan yenen her yemek sadakadır.", "Buhârî, Müslim"),
        DailyWord("Anne ayaklarının altındadır.", "Nesâî"),
        DailyWord("Kişinin, kendisini ilgilendirmeyen şeyi bırakması, İslam'ın güzelliğindendir.", "Tirmizî"),
        DailyWord("Allah güzeldir, güzelliği sever.", "Müslim"),
        DailyWord("Bir hayır öğreten, onu yapan gibidir.", "Müslim"),
        DailyWord("Kim Allah'ı ve ahiret gününü tasdik ederse, ya hayır söylesin ya sussun.", "Buhârî, Müslim"),
        DailyWord("Kendiniz için istediğinizi insanlar için de isteyin.", "Buhârî, Müslim"),
        DailyWord("Her zorluğun arkasında bir ders, her sıkıntının sonunda bir ferahlık vardır.", "Güzel söz"),
        DailyWord("Bugün bir adım atmak, dün hayal ettiğin yere bir adım daha yakın olmaktır.", "Güzel söz"),
        DailyWord("Kırılan kalbi onarmak, en güzel ibadetlerden biridir.", "Güzel söz"),
        DailyWord("Sabır, acıya değil; o acının içinden çıkıp yoluna devam edebilmeye verilen addır.", "Güzel söz"),
        DailyWord("Kendine karşı nazik ol. Bugün yapabildiğin kadarı yeterlidir.", "Güzel söz"),
        DailyWord("Gece ne kadar uzun olursa olsun, sabah yine gelir.", "Güzel söz")
    )

    /** Bugünün sözü: her gün bir sonraki söz, liste bitince baştan. */
    fun forDate(date: LocalDate): DailyWord {
        val index = (date.toEpochDay() % words.size).toInt()
        return words[index]
    }
}
