package com.example.counter.model

/**
 * Tavsiye edilen tesbihlerin veri modeli.
 * Kullanıcı dilediğinde bu listeye kolayca yeni zikirler ekleyebilir veya adetleri değiştirebilir.
 */
data class PresetDhikr(
    val id: String,
    val title: String,         // Örn: "Rızık & Zenginlik", "Şifa & Sağlık"
    val category: String,      // Örn: "Zenginlik", "Sağlık", "Tövbe"
    val dhikrText: String,     // Ekranda büyük gösterilecek zikir cümlesi
    val meaning: String,       // Türkçe meali / anlamı
    val targetCount: Int,      // Otomatik atanacak hedef adet
    val description: String = "", // Kısa fazilet / açıklama
    val tagColorHex: Long = 0xFF6C5CE7
)

object PresetDhikrRepository {
    val presets: List<PresetDhikr> = listOf(
        PresetDhikr(
            id = "zenginlik",
            title = "Rızık & Zenginlik",
            category = "Zenginlik",
            dhikrText = "Yâ Fettâh Yâ Rezzâk",
            meaning = "Ey hayır kapılarını açan ve bolca rızık ihsan eden Allah'ım.",
            targetCount = 797,
            description = "Bereket, rızık genişliği ve helal kazanç kapılarının açılması için.",
            tagColorHex = 0xFFFFD166 // Gold
        ),
        PresetDhikr(
            id = "saglik",
            title = "Şifa & Sağlık",
            category = "Sağlık",
            dhikrText = "Yâ Şâfî Celle Celâlüh",
            meaning = "Ey her türlü derde ve hastalığa şifa bahşeden Allah'ım.",
            targetCount = 391,
            description = "Bedensel ve ruhsal şifa, hastalıklardan afiyet bulmak için.",
            tagColorHex = 0xFF00CEC9 // Camgöbeği
        ),
        PresetDhikr(
            id = "tovbe",
            title = "Tövbe & Mağfiret",
            category = "Tövbe",
            dhikrText = "Estağfirullâhe'l-Azîm ve Etûbu İleyh",
            meaning = "Yüce Allah'tan bağışlanma dilerim ve O'na tövbe ederim.",
            targetCount = 100,
            description = "Günahların affı, manevi arınma ve kalbin ferahlaması için.",
            tagColorHex = 0xFFA29BFE // Eflatun
        ),
        PresetDhikr(
            id = "huzur",
            title = "İç Huzuru & Ferahlık",
            category = "Huzur",
            dhikrText = "Lâ Havle Ve Lâ Kuvvete İllâ Billâhil Aliyyil Azîm",
            meaning = "Güç ve kuvvet ancak şanı yüce ve ulu olan Allah'a aittir.",
            targetCount = 100,
            description = "Gönül darlığı, vesvese ve sıkıntılardan kurtulmak için.",
            tagColorHex = 0xFF81ECEC // Su Yeşili
        ),
        PresetDhikr(
            id = "dilek",
            title = "Dilek & Hacet",
            category = "Dilek",
            dhikrText = "Hasbünallâhu ve Ni'mel Vekîl",
            meaning = "Allah bize yeter, O ne güzel vekildir.",
            targetCount = 450,
            description = "Hayırlı muratların gerçekleşmesi ve zorlukların aşılması için.",
            tagColorHex = 0xFFFF7675 // Mercan
        ),
        PresetDhikr(
            id = "salavat",
            title = "Salavat-ı Şerife",
            category = "Salavat",
            dhikrText = "Allâhümme Salli Alâ Seyyidinâ Muhammed",
            meaning = "Allah'ım, Efendimiz Hazreti Muhammed'e salat ve selam eyle.",
            targetCount = 100,
            description = "Peygamber Efendimiz'in (s.a.v.) şefaatine ve muhabbetine vesile olması için.",
            tagColorHex = 0xFF55EFC4 // Nane Yeşili
        ),
        PresetDhikr(
            id = "sukur",
            title = "Hamd & Şükür",
            category = "Şükür",
            dhikrText = "Elhamdülillâhi Rabbi'l-Âlemîn",
            meaning = "Hamd ve şükür, âlemlerin Rabbi olan Allah'a mahsustur.",
            targetCount = 33,
            description = "Verilen nimetlere şükretmek ve nimetin bereketlenmesi için.",
            tagColorHex = 0xFFFDCB6E // Kehribar
        )
    )
}
