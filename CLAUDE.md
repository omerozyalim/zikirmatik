# Zikirmatik (Counter) – Proje Notları

Kotlin + Jetpack Compose Android zikirmatik uygulaması. Odak: SADECE zikir (rehber/dua ekranları yok).

## Dallar
- `rehber-yedek`: Rehber + Bugün + Zikir sekmeli eski hal (yedek, silinmeyecek).
- `sadece-zikir`: aktif geliştirme dalı. Uygulama direkt sayaçla açılır.
- GitHub (meeminoglu/Counter): kullanıcı açıkça söylemeden push yok.

## Yol haritası
1. Kişisel görevler (yerel, sunucusuz), kullanıcı kendisi oluşturur:
   - Zikir + hedef adet + periyot: GÜNLÜK / HAFTALIK / AYLIK
     (haftalık/aylık = o hafta/ay içinde toplam, istediği gün çeker; ör. "bu hafta 1.000 salavat").
   - Süre: belirli sayıda periyot (7 gün, 4 hafta, 3 ay, özel) ya da süresiz (kullanıcı bitirene dek).
   - Hatırlatma bildirimi (saat seçilir), seri ve takvim görünümü.
2. Gruplar (Firebase: giriş + Firestore + bildirim): hoca grup kurar, davet linki/kodu ile katılım,
   hoca zikri ve günlük hedefi belirler, herkesin listesine düşer ve hatırlatılır.

## Grup gizlilik kuralları (kararlaştırıldı)
- Kişi bazında SADECE "tamamladı ✓ / henüz değil ○" görünür.
- Kimin kaç tane çektiği HİÇ KİMSEYE gösterilmez (davet eden/hoca dahil).
- Grubun TOPLAM çektiği sayı görünür (ör. "Grupça toplam 3.400 salavat çekildi").

## Kod yerleşimi (kişisel görevler)
- `tasks/DhikrTask.kt`: model + dönem hesabı (günlük/haftalık[Pzt başlar]/aylık), seri.
- `tasks/TaskRepository.kt`: SharedPreferences + JSON kayıt.
- `tasks/ReminderScheduler.kt`: AlarmManager hatırlatma, ReminderReceiver, BootReceiver.
- `ui/TasksScreen.kt`: Görevler sekmesi, görev oluşturma/düzenleme paneli, sayaçtaki görev şeridi.
- `ui/AppRoot.kt`: alt menü (Zikir / Görevler). Görev modunda sayaç, görevin bu dönemki adedini gösterir.
