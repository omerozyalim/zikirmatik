package com.example.counter.inbox

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import com.example.counter.cloud.FbAuth
import com.example.counter.cloud.Fs
import com.example.counter.cloud.FsDoc
import com.example.counter.platform.Prefs
import com.example.counter.platform.currentLanguage
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.toInstant
import platform.Foundation.NSLocale
import platform.Foundation.currentLocale
import platform.Foundation.countryCode

/** Geliştiriciden gelen bir duyuru. */
data class Announcement(
    val id: String, val title: String, val body: String, val timeMillis: Long,
    /** İsteğe bağlı bağlantı: "yorum" = mağaza yorum sayfası, aksi halde adres. */
    val link: String = "", val linkLabel: String = "",
    /** İsteğe bağlı görsel adresi (https). */
    val imageUrl: String = "",
    /** Sabit (baştaki) duyuru: Firebase'de sabit = true. */
    val pinned: Boolean = false
)

/**
 * Duyurular (mesaj kutusu), iPhone sürümü. Geliştirici Firebase konsolunda "duyurular" koleksiyonuna belge ekler
 * (alanlar Android ile aynı: baslik, metin, tarih, gizli, test, diller, ulkeler, baslik_en ...).
 * İşaretli "test" duyuruları iPhone'da gösterilmez.
 */
object AnnouncementRepository {
    private const val COLLECTION = "duyurular"
    private const val PREFS = "inbox"
    private const val KEY_READ = "read_ids"
    private const val KEY_DISMISSED = "dismissed_ids"

    val items = mutableStateOf<List<Announcement>>(emptyList())
    val unread = mutableIntStateOf(0)
    val loading = mutableStateOf(false)
    val inboxOpen = mutableStateOf(false)

    private fun readIds(): Set<String> =
        (Prefs.getString(PREFS, KEY_READ) ?: "").split(",").filter { it.isNotBlank() }.toSet()

    fun isRead(id: String) = id in readIds()

    private fun dismissedIds(): Set<String> =
        (Prefs.getString(PREFS, KEY_DISMISSED) ?: "").split(",").filter { it.isNotBlank() }.toSet()

    /** Kutudaki tüm duyuruları bu telefondan kaldırır (yenileri yine gelir). */
    fun clearAll() {
        val ids = dismissedIds() + items.value.map { it.id }
        Prefs.putString(PREFS, KEY_DISMISSED, ids.joinToString(","))
        markAllRead()
        items.value = emptyList()
        unread.intValue = 0
    }

    private fun recount() {
        val dismissed = dismissedIds()
        if (dismissed.isNotEmpty() && items.value.any { it.id in dismissed }) items.value = items.value.filter { it.id !in dismissed }
        val read = readIds()
        unread.intValue = items.value.count { it.id !in read }
    }

    /** Sunucudan son duyuruları çeker. Başarısızsa eldeki liste kalır. */
    suspend fun refresh(): List<Announcement>? {
        if (FbAuth.uid == null) runCatching { FbAuth.ensureSignedIn() }
        if (FbAuth.uid == null) return null
        loading.value = true
        return try {
            val lang = normLang(currentLanguage())
            val country = NSLocale.currentLocale.countryCode?.uppercase()
            val list = Fs.list(COLLECTION).mapNotNull { d ->
                if (d.bool("gizli") == true) return@mapNotNull null
                if (d.bool("test") == true) return@mapNotNull null
                if (!matches(d.data["diller"], lang) { normLang(it) }) return@mapNotNull null
                if (!matches(d.data["ulkeler"], country) { it.uppercase() }) return@mapNotNull null
                val title = localized(d, "baslik", lang)
                val body = localized(d, "metin", lang)
                if (title.isBlank() && body.isBlank()) return@mapNotNull null
                Announcement(d.id, title, body.replace("\\n", "\n"), parseDate(d.data["tarih"]), d.string("link")?.trim().orEmpty(), localized(d, "buton", lang), localized(d, "gorsel", lang), d.bool("sabit") == true)
            }.sortedWith(compareByDescending<Announcement> { it.pinned }.thenByDescending { it.timeMillis }).take(30)
            items.value = list
            recount()
            list
        } catch (e: Exception) {
            null
        } finally {
            loading.value = false
        }
    }

    private fun matches(raw: Any?, value: String?, norm: (String) -> String): Boolean {
        val list = when (raw) {
            is List<*> -> raw.mapNotNull { (it as? String)?.trim()?.takeIf { s -> s.isNotEmpty() } }
            is String -> raw.split(',').map { it.trim() }.filter { it.isNotEmpty() }
            else -> emptyList()
        }
        if (list.isEmpty()) return true
        return value != null && list.any { norm(it) == value }
    }

    private fun normLang(code: String): String = when (code.lowercase()) { "in" -> "id"; else -> code.lowercase() }

    /** tarih: Firestore zaman damgası (ms olarak gelir) ya da "2026-11-19" / "2026-11-19 14:30" yazısı. */
    private fun parseDate(raw: Any?): Long = when (raw) {
        is String -> runCatching {
            val t = raw.trim().replace(' ', 'T')
            val zone = TimeZone.currentSystemDefault()
            if (t.length <= 10) LocalDate.parse(t).atStartOfDayIn(zone).toEpochMilliseconds()
            else LocalDateTime.parse(t.take(16)).toInstant(zone).toEpochMilliseconds()
        }.getOrDefault(0L)
        is Number -> raw.toLong()
        else -> 0L
    }

    private fun localized(d: FsDoc, field: String, lang: String): String {
        val keys = buildList {
            add("${field}_$lang")
            if (lang == "in") add("${field}_id")
            if (lang == "id") add("${field}_in")
            if (lang != "tr") add("${field}_en")
            add(field)
        }
        for (k in keys) d.string(k)?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        return ""
    }

    /** Kutu açılınca hepsi okundu sayılır (vurgu ekranda o oturum boyunca kalır). */
    fun markAllRead() {
        val ids = readIds() + items.value.map { it.id }
        val keep = ids.filter { id -> items.value.any { it.id == id } }.toSet().ifEmpty { ids }
        Prefs.putString(PREFS, KEY_READ, keep.joinToString(","))
        unread.intValue = 0
    }
}
