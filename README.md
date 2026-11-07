# 📱 Sayaç (Counter) Android Uygulaması

Modern, şık ve akıcı bir Android sayaç uygulaması. **Kotlin** ve **Jetpack Compose (Material 3)** kullanılarak geliştirilmiştir.

---

## ✨ Özellikler

- 📿 **Tavsiye Edilen Tesbihler:** Zenginlik, Sağlık, Tövbe, Huzur, Dilek, Salavat ve Şükür gibi niyetlere göre hazırlanmış hazır tesbih listesi. Listedeki bir tesbih seçildiğinde:
  - Ekranın üst kısmında çekilecek zikir cümlesi, anlamı ve kategori rozeti belirir.
  - Hedef sayısı otomatik olarak o tesbihe özel predefined adet (örn: Rızık için 797, Şifa için 391, Tövbe için 100 vb.) olarak ayarlanır.
  - İlerleme çubuğu ve kalan adet anlık olarak takip edilir.
  - Zikirler ve adetler `model/PresetDhikr.kt` dosyası içerisinden kolayca güncellenebilir veya yenileri eklenebilir.
- 🔘 **Büyük Basma Tuşu (+1):** Ekranda basması son derece keyifli, neon gradyanlı ve yaylanma animasyonuna (`spring animation`) sahip büyük bir artırma butonu. (Normal basışlarda titreşim yapmaz, sessiz ve akıcıdır).
- 🎯 **Hedef Belirleme Popup'ı:** Ekranın üst kısmındaki *"Hedef"* butonuna basarak açılan popup menüden ister hazır hedefleri (33, 99, 100, 500, 1.000, 5.000 vb.) seçebilir, isterseniz dilediğiniz özel bir hedef sayıyı belirleyebilirsiniz.
- 🔄 **Küçük Sıfırlama Tuşu:** Yanlışlıkla basılmaları önlemek için tasarlanmış küçük sıfırlama butonu.
- ❓ **Onay Diyaloğu (AlertDialog):** Sıfırla butonuna basıldığında *"Sayacı sıfırlamak istediğinize emin misiniz?"* şeklinde onay soran şık bir diyalog penceresi açılır.
- 📳 **Hedefe Ulaşıldığında Titreşim:** Sayaç ayarlanan hedef sayıya ulaştığı anda telefon hafifçe titrer ve ekranda tebrik rozeti belirir.
- 🎨 **Modern Dark Tema:** Göz yormayan, premium koyu tema tasarımı ve büyük okunaklı dijital sayaç ekranı.
- 💾 **Durum Koruma:** Ekran döndürüldüğünde sayaç ve hedef değeri sıfırlanmaz (`rememberSaveable`).

---

## 🚀 Projeyi Çalıştırma

### 1. Android Studio ile Açma (Önerilen)
1. **Android Studio**'yu açın.
2. **Open** seçeneğine tıklayın ve bu klasörü (`/home/emre/Projects/Counter`) seçin.
3. Gradle senkronizasyonunun tamamlanmasını bekleyin.
4. Bir emülatör veya USB ile bağlı gerçek Android cihaz seçip **Run (Shift + F10)** butonuna basın.

### 2. Komut Satırı ile Derleme
Proje dizininde Gradle Wrapper ile APK oluşturabilirsiniz:
```bash
./gradlew assembleDebug
```
Üretilen APK konumu:
```
app/build/outputs/apk/debug/app-debug.apk
```
Cihaza doğrudan yüklemek için (adb bağlıyken):
```bash
./gradlew installDebug
```

---

## 🛠 Kullanılan Teknolojiler & İzinler

- **Dil:** Kotlin 2.0
- **Arayüz:** Jetpack Compose (Material 3)
- **Titreşim İzni:** `android.permission.VIBRATE` (Android 8.0 - 14+ uyumlu `Vibrator` / `VibratorManager`)
- **Min SDK:** 26 (Android 8.0 Oreo)
- **Target / Compile SDK:** 35 (Android 15)
