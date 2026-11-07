# Zikirmatik (Counter) – Proje Notları

Kotlin + Jetpack Compose Android zikirmatik uygulaması. Odak: SADECE zikir (rehber/dua ekranları yok).

## Dallar
- `rehber-yedek`: Rehber + Bugün + Zikir sekmeli eski hal (yedek, silinmeyecek).
- `sadece-zikir`: aktif geliştirme dalı. Uygulama direkt sayaçla açılır.
- GitHub (meeminoglu/Counter): kullanıcı açıkça söylemeden push yok.

## Yol haritası
1. Kişisel hedefler (yerel, sunucusuz): günlük zikir hedefi, süre (7 gün / 30 gün / özel / süresiz),
   hatırlatma bildirimi, seri ve takvim.
2. Gruplar (Firebase: giriş + Firestore + bildirim): hoca grup kurar, davet linki/kodu ile katılım,
   hoca zikri ve günlük hedefi belirler, herkesin listesine düşer ve hatırlatılır.

## Grup gizlilik kuralları (kararlaştırıldı)
- Kişi bazında SADECE "tamamladı ✓ / henüz değil ○" görünür.
- Kimin kaç tane çektiği HİÇ KİMSEYE gösterilmez (davet eden/hoca dahil).
- Grubun TOPLAM çektiği sayı görünür (ör. "Grupça toplam 3.400 salavat çekildi").
