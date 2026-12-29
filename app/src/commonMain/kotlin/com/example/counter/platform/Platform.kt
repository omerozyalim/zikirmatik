package com.example.counter.platform

/**
 * Telefona özel işler. Android ve iPhone tarafında ayrı ayrı karşılığı vardır (actual).
 * Ortak kod bunların dışında hiçbir platform API'si kullanmaz.
 */

/** Basit anahtar-değer deposu (Android: SharedPreferences, iPhone: NSUserDefaults). */
expect object Prefs {
    fun getString(file: String, key: String): String?
    fun putString(file: String, key: String, value: String?)
    fun getInt(file: String, key: String, def: Int): Int
    fun putInt(file: String, key: String, value: Int)
    fun getLong(file: String, key: String, def: Long): Long
    fun putLong(file: String, key: String, value: Long)
    fun getBoolean(file: String, key: String, def: Boolean): Boolean
    fun putBoolean(file: String, key: String, value: Boolean)
    fun remove(file: String, key: String)
    fun keys(file: String): Set<String>
    fun clear(file: String)
    fun files(): List<String>
}

/** iPhone mu? (Arapça yazı tipi gibi küçük görsel farklar için.) */
expect val isIosPlatform: Boolean

/** Titreşim. [milliseconds] süre, [strong] hedef/aşama titreşimi mi. */
expect fun vibrate(milliseconds: Long, strong: Boolean)

/** Metni/linki paylaş (Android: Intent, iPhone: UIActivityViewController). */
expect fun shareText(text: String)

/** Tarayıcıda ya da mağazada aç. */
expect fun openUrl(url: String)

/** Uygulamanın o anki dili ("tr", "en", ...). */
expect fun currentLanguage(): String

/** Sayıyı kullanıcının diline göre biçimler (1.000 / 1,000). */
expect fun formatNumber(value: Int): String

/** Mağaza yorum penceresi (uygunsa). */
expect fun requestStoreReview()

/** Mağaza sayfasını yorum yazılabilecek şekilde açar (ayarlardaki "Bizi değerlendir"). */
expect fun openStoreReviewPage()

/** İnternetten görsel indirir (duyurulardaki "gorsel" alanı). Sadece https. Başarısızsa null. */
expect suspend fun loadRemoteImage(url: String): androidx.compose.ui.graphics.ImageBitmap?

/** Uygulamanın sürüm adı ("1.2.0"). */
expect fun appVersionName(): String

/** Telefon modeli ve işletim sistemi (geri bildirimde gönderilir). */
expect fun deviceInfo(): String

/** Büyük sayılar için (toplamlar). */
fun formatNumber(value: Long): String =
    if (value in Int.MIN_VALUE.toLong()..Int.MAX_VALUE.toLong()) formatNumber(value.toInt())
    else value.toString()
