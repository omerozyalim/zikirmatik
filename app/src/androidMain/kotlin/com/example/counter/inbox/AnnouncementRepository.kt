package com.example.counter.inbox

import kotlinx.coroutines.launch
import com.example.counter.platform.AppContext

import android.Manifest
import android.os.Build
import android.content.pm.PackageManager
import com.example.counter.R

import com.example.counter.platform.getString

import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

import com.example.counter.res.Res
import com.example.counter.res.*

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.core.app.NotificationCompat
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.counter.MainActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import java.util.concurrent.TimeUnit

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
 * Duyurular (mesaj kutusu).
 * Geliştirici Firebase konsolunda "duyurular" koleksiyonuna belge ekler:
 *   baslik (string), metin (string), tarih (timestamp ya da "2026-11-19 14:30" yazısı)
 *   isteğe bağlı dil alanları: baslik_en / metin_en, baslik_id / metin_id, ...
 *   isteğe bağlı: gizli (boolean) = true ise gösterilmez; test (boolean) = true ise sadece test sürümünde
 *   isteğe bağlı hedefleme (boşsa herkese):
 *     diller  (array) uygulama dili: ["tr"], ["id","ms"] ...
 *     ulkeler (array) SIM/şebeke ülkesi: ["TR"], ["ID"], ["GB"] ...
 *   ikisi birden doluysa ikisine de uyan görür.
 * Uygulama açılışta ve arka planda birkaç saatte bir kontrol eder; yenisi varsa
 * menüde rozet çıkar, uygulama kapalıyken de sessiz olmayan tek bir bildirim düşer.
 */
object AnnouncementRepository {
    private const val COLLECTION = "duyurular"
    private const val PREFS = "inbox"
    private const val KEY_READ = "read_ids"
    private const val KEY_NOTIFIED = "notified_ids"
    private const val KEY_DISMISSED = "dismissed_ids"
    private const val KEY_BASELINE = "baseline_done"
    private const val CHANNEL_ID = "announcements"
    private const val NOTIFICATION_ID = 7101
    private const val WORK_NAME = "announcement_check"
    const val EXTRA_OPEN_INBOX = "open_inbox"

    val items = mutableStateOf<List<Announcement>>(emptyList())
    val unread = mutableIntStateOf(0)
    val loading = mutableStateOf(false)
    /** Mesaj kutusu ekranı açık mı (menüden ya da bildirime dokununca). */
    val inboxOpen = mutableStateOf(false)

    private fun prefs() = AppContext.app.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun readIds(): Set<String> = prefs().getStringSet(KEY_READ, emptySet()) ?: emptySet()

    fun isRead(id: String) = id in readIds()

    /** Uygulama açılışında: arka plan kontrolünü planla ve listeyi yenile. */
    fun init() {
        schedule()
        loadCached()
    }

    private fun loadCached() {
        // Son başarılı listeyi hemen göster (internet olmasa da)
        val raw = prefs().getString("cache", null) ?: return
        runCatching {
            val arr = org.json.JSONArray(raw)
            items.value = (0 until arr.length()).map { i ->
                val o = arr.getJSONObject(i)
                Announcement(o.getString("id"), o.getString("t"), o.getString("b"), o.getLong("w"), o.optString("l", ""), o.optString("lb", ""), o.optString("g", ""), o.optBoolean("p", false))
            }
            recount()
        }
    }

    private fun saveCache(list: List<Announcement>) {
        val arr = org.json.JSONArray()
        list.forEach { a ->
            arr.put(org.json.JSONObject().put("id", a.id).put("t", a.title).put("b", a.body).put("w", a.timeMillis).put("l", a.link).put("lb", a.linkLabel).put("g", a.imageUrl).put("p", a.pinned))
        }
        prefs().edit().putString("cache", arr.toString()).apply()
    }

    private fun dismissedIds(): Set<String> = prefs().getStringSet(KEY_DISMISSED, emptySet()) ?: emptySet()

    /** Kutudaki tüm duyuruları bu telefondan kaldırır (yenileri yine gelir). */
    fun clearAll() {
        val ids = dismissedIds() + items.value.map { it.id }
        prefs().edit().putStringSet(KEY_DISMISSED, ids).apply()
        markAllRead()
        items.value = emptyList()
        saveCache(emptyList())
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
        if (FirebaseAuth.getInstance().currentUser == null) runCatching { com.example.counter.cloud.FbAuth.ensureSignedIn() }
        if (FirebaseAuth.getInstance().currentUser == null) return null
        loading.value = true
        return try {
            val lang = normLang(AppContext.app.resources.configuration.locales[0].language)
            val country = userCountry()
            // Duyuru sayısı az: hepsini al, tarihe göre telefonda sırala
            val snap = FirebaseFirestore.getInstance().collection(COLLECTION).get().await()
            val list = snap.documents.mapNotNull { d ->
                if (d.getBoolean("gizli") == true) return@mapNotNull null
                // test = true: sadece test sürümünde (Zikirmatik Test) görünür
                if (d.getBoolean("test") == true && !AppContext.app.packageName.endsWith(".debug")) return@mapNotNull null
                if (!matches(d.get("diller"), lang) { normLang(it) }) return@mapNotNull null
                if (!matches(d.get("ulkeler"), country) { it.uppercase() }) return@mapNotNull null
                val title = localized(d, "baslik", lang)
                val body = localized(d, "metin", lang)
                if (title.isBlank() && body.isBlank()) return@mapNotNull null
                Announcement(
                    id = d.id,
                    title = title,
                    body = body.replace("\\n", "\n"),
                    timeMillis = parseDate(d.get("tarih")),
                    link = d.getString("link")?.trim().orEmpty(),
                    linkLabel = localized(d, "buton", lang),
                    imageUrl = localized(d, "gorsel", lang),
                    pinned = d.getBoolean("sabit") == true
                )
            }.sortedWith(compareByDescending<Announcement> { it.pinned }.thenByDescending { it.timeMillis }).take(30)
            items.value = list
            saveCache(list)
            // İlk kurulumda: önceden yazılmış duyurular için bildirim gösterme (kutuda yine görünür)
            if (!prefs().getBoolean(KEY_BASELINE, false)) {
                prefs().edit()
                    .putStringSet(KEY_NOTIFIED, list.map { it.id }.toSet())
                    .putBoolean(KEY_BASELINE, true)
                    .apply()
            }
            recount()
            @OptIn(kotlinx.coroutines.DelicateCoroutinesApi::class)
            kotlinx.coroutines.GlobalScope.launch { list.forEach { if (it.imageUrl.isNotBlank()) com.example.counter.platform.loadRemoteImage(it.imageUrl) } }
            list
        } catch (e: Exception) {
            null
        } finally {
            loading.value = false
        }
    }

    /** Hedef listesi yoksa/boşsa herkese; varsa kullanıcının değeri listede olmalı. */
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

    /** Ülke: önce SIM, sonra şebeke, en son telefonun bölge ayarı (konum izni gerekmez). */
    private fun userCountry(): String? {
        val tm = AppContext.app.getSystemService(android.telephony.TelephonyManager::class.java)
        val fromTel = runCatching { tm?.simCountryIso?.takeIf { it.length == 2 } ?: tm?.networkCountryIso?.takeIf { it.length == 2 } }.getOrNull()
        val code = fromTel ?: android.content.res.Resources.getSystem().configuration.locales[0].country.takeIf { it.length == 2 }
        return code?.uppercase()
    }

    /** tarih: Firestore timestamp ya da "2026-11-19" / "2026-11-19 14:30" yazısı. */
    private fun parseDate(raw: Any?): Long = when (raw) {
        is com.google.firebase.Timestamp -> raw.toDate().time
        is String -> runCatching {
            val t = raw.trim().replace('T', ' ')
            val dt = if (t.length <= 10) java.time.LocalDate.parse(t).atStartOfDay()
            else java.time.LocalDateTime.parse(t.take(16), java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"))
            dt.atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
        }.getOrDefault(0L)
        is Number -> raw.toLong()
        else -> 0L
    }

    private fun localized(d: com.google.firebase.firestore.DocumentSnapshot, field: String, lang: String): String {
        val keys = buildList {
            add("${field}_$lang")
            if (lang == "in") add("${field}_id")
            if (lang == "id") add("${field}_in")
            if (lang != "tr") add("${field}_en")
            add(field)
        }
        for (k in keys) d.getString(k)?.trim()?.takeIf { it.isNotEmpty() }?.let { return it }
        return ""
    }

    /** Kutu açılınca hepsi okundu sayılır (vurgu ekranda o oturum boyunca kalır). */
    fun markAllRead() {
        val ids = readIds() + items.value.map { it.id }
        // Silinen duyuruların kimlikleri birikmesin
        val keep = ids.filter { id -> items.value.any { it.id == id } }.toSet().ifEmpty { ids }
        prefs().edit().putStringSet(KEY_READ, keep).putStringSet(KEY_NOTIFIED,
            (prefs().getStringSet(KEY_NOTIFIED, emptySet()) ?: emptySet()) + keep).apply()
        unread.intValue = 0
        NotificationManagerCompat.from(AppContext.app).cancel(NOTIFICATION_ID)
    }

    /** Arka plan kontrolü: okunmamış ve henüz bildirilmemiş duyuru varsa tek bildirim. */
    suspend fun checkAndNotify() {
        val list = refresh() ?: return
        val p = prefs()
        val notified = p.getStringSet(KEY_NOTIFIED, emptySet()) ?: emptySet()
        val read = readIds()
        val fresh = list.filter { it.id !in notified && it.id !in read }
        if (fresh.isEmpty()) return
        p.edit().putStringSet(KEY_NOTIFIED, notified + fresh.map { it.id }).apply()
        notify(fresh)
    }

    private suspend fun notify(fresh: List<Announcement>) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(AppContext.app, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return
        val manager = AppContext.app.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, getString(Res.string.inbox_title), NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val latest = fresh.first()
        val title = if (fresh.size == 1) latest.title.ifBlank { getString(Res.string.inbox_title) }
        else getString(Res.string.inbox_notif_many, fresh.size)
        val text = if (fresh.size == 1) latest.body else latest.title.ifBlank { latest.body }
        val open = PendingIntent.getActivity(
            AppContext.app, NOTIFICATION_ID,
            Intent(AppContext.app, MainActivity::class.java)
                .putExtra(EXTRA_OPEN_INBOX, true)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(AppContext.app, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(AppContext.app).notify(NOTIFICATION_ID, n) }
    }

    private fun schedule() {
        val req = PeriodicWorkRequestBuilder<AnnouncementWorker>(6, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
            .setInitialDelay(1, TimeUnit.HOURS)
            .build()
        runCatching {
            WorkManager.getInstance(AppContext.app).enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, req)
        }
    }
}

class AnnouncementWorker(context: Context, params: WorkerParameters) : CoroutineWorker(AppContext.app, params) {
    override suspend fun doWork(): Result {
        AnnouncementRepository.checkAndNotify()
        return Result.success()
    }
}
