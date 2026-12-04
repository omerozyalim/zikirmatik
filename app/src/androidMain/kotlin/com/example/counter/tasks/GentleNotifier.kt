package com.example.counter.tasks

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.counter.MainActivity
import com.example.counter.R
import com.example.counter.platform.str
import com.example.counter.res.Res
import com.example.counter.res.*
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.IsoFields
import java.time.temporal.TemporalAdjusters
import kotlin.random.Random

/**
 * Seyrek, anlamlı bildirimler (telefon kendisi kurar, sunucu gerekmez):
 *  - Cuma: her cuma 11:00–12:00 arası tek bildirim; o cuma 10:00–13:00 arası
 *    kullanıcının kendi hatırlatması varsa o hafta gönderilmez.
 *  - Geri dönüş: uygulama 7, 14 ve 30 gün açılmazsa birer kez. Uygulama açılınca sıfırlanır.
 */
object GentleNotifier {
    const val CHANNEL_ID = "gentle"
    private const val PREFS = "gentle_notifier"
    private const val ACTION_FRIDAY = "com.example.counter.FRIDAY"
    private const val ACTION_RETURN = "com.example.counter.RETURN"
    private const val EXTRA_STEP = "step"
    private const val ID_FRIDAY = 7201
    private const val ID_RETURN = 7202
    private val RETURN_DAYS = listOf(7, 14, 30)

    private val fridayTitles = listOf(Res.string.friday_t1, Res.string.friday_t2, Res.string.friday_t3, Res.string.friday_t4)
    private val fridayBodies = listOf(Res.string.friday_b1, Res.string.friday_b2, Res.string.friday_b3, Res.string.friday_b4)
    private val returnBodies = listOf(Res.string.return_7, Res.string.return_14, Res.string.return_30)

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun pending(context: Context, action: String, step: Int = 0, create: Boolean = true): PendingIntent? {
        val intent = Intent(context, GentleReceiver::class.java).setAction(action).putExtra(EXTRA_STEP, step)
        val flags = PendingIntent.FLAG_IMMUTABLE or (if (create) PendingIntent.FLAG_UPDATE_CURRENT else PendingIntent.FLAG_NO_CREATE)
        return PendingIntent.getBroadcast(context, (if (action == ACTION_FRIDAY) 9100 else 9200) + step, intent, flags)
    }

    private fun alarm(context: Context, at: Long, pi: PendingIntent) {
        context.getSystemService(AlarmManager::class.java)?.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
    }

    private fun millis(t: LocalDateTime) = t.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

    /** Bir sonraki cuma 11:00–12:00 arası (rastgele dakika) kurar. */
    fun scheduleFriday(context: Context) {
        val now = LocalDateTime.now()
        var day = LocalDate.now().with(TemporalAdjusters.nextOrSame(DayOfWeek.FRIDAY))
        if (day == now.toLocalDate() && now.hour >= 11) day = day.plusWeeks(1)
        val at = day.atTime(11, Random.nextInt(0, 60))
        alarm(context, millis(at), pending(context, ACTION_FRIDAY)!!)
    }

    /** Uygulamadan çıkınca: 7/14/30. gün bildirimlerini kurar (akşam 20:00–21:00 arası). */
    fun scheduleReturn(context: Context) {
        val today = LocalDate.now()
        val times = RETURN_DAYS.map { d -> millis(today.plusDays(d.toLong()).atTime(20, Random.nextInt(0, 60))) }
        times.forEachIndexed { i, t -> alarm(context, t, pending(context, ACTION_RETURN, i)!!) }
        prefs(context).edit().putString("return_times", times.joinToString(",")).apply()
    }

    /** Uygulama açılınca: geri dönüş bildirimleri iptal, sayım baştan. */
    fun cancelReturn(context: Context) {
        val am = context.getSystemService(AlarmManager::class.java)
        RETURN_DAYS.indices.forEach { i -> pending(context, ACTION_RETURN, i, create = false)?.let { am?.cancel(it) } }
        prefs(context).edit().remove("return_times").apply()
        NotificationManagerCompat.from(context).cancel(ID_RETURN)
    }

    /** Telefon yeniden başlayınca alarmlar silinir; geri kur. */
    fun onBoot(context: Context) {
        scheduleFriday(context)
        val saved = prefs(context).getString("return_times", null) ?: return
        val now = System.currentTimeMillis()
        saved.split(',').mapNotNull { it.toLongOrNull() }.forEachIndexed { i, t ->
            if (t > now) alarm(context, t, pending(context, ACTION_RETURN, i)!!)
        }
    }

    internal fun onFriday(context: Context) {
        scheduleFriday(context) // gelecek haftayı kur
        // Kullanıcının o cuma 10:00–13:00 arası kendi hatırlatması varsa çakışmasın
        val clash = TaskRepository.all().any { t ->
            t.isActive() && !t.isCurrentCompleted() && (t.reminderMinutes ?: -1) in 600..780
        }
        if (clash) return
        val i = (LocalDate.now().get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)) % fridayTitles.size
        show(context, ID_FRIDAY, str(fridayTitles[i]), str(fridayBodies[i]))
    }

    internal fun onReturn(context: Context, step: Int) {
        val body = str(returnBodies[step.coerceIn(0, returnBodies.lastIndex)])
        show(context, ID_RETURN, str(Res.string.app_name), body)
    }

    private fun show(context: Context, id: Int, title: String, body: String) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, str(Res.string.channel_gentle), NotificationManager.IMPORTANCE_DEFAULT)
            )
        }
        val open = PendingIntent.getActivity(
            context, id,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val n = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(open)
            .setAutoCancel(true)
            .build()
        runCatching { NotificationManagerCompat.from(context).notify(id, n) }
    }

    const val ACTION_FRIDAY_PUBLIC = ACTION_FRIDAY
    const val ACTION_RETURN_PUBLIC = ACTION_RETURN
    const val EXTRA_STEP_PUBLIC = EXTRA_STEP
}

class GentleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            GentleNotifier.ACTION_FRIDAY_PUBLIC -> GentleNotifier.onFriday(context)
            GentleNotifier.ACTION_RETURN_PUBLIC -> GentleNotifier.onReturn(context, intent.getIntExtra(GentleNotifier.EXTRA_STEP_PUBLIC, 0))
        }
    }
}
