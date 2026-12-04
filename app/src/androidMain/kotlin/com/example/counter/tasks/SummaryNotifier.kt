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
import com.example.counter.settings.AppSettings
import java.text.NumberFormat
import java.time.LocalDate
import java.time.ZoneId

/**
 * Bildirim merkezinde sessiz bir "günlük özet": aktif görevlerin bu dönemki durumu.
 * Uygulamadan çıkınca, hatırlatma çalınca ve gece yarısı güncellenir. Ses/titreşim yok.
 */
object SummaryNotifier {
    private const val CHANNEL_ID = "daily_summary"
    private const val NOTIFICATION_ID = 7001

    fun update(context: Context) {
        val manager = NotificationManagerCompat.from(context)
        val tasks = TaskRepository.all().filter { it.isActive() }
        if (!AppSettings.summaryEnabled() || tasks.isEmpty()) {
            manager.cancel(NOTIFICATION_ID)
            return
        }
        scheduleMidnightRefresh(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        ensureChannel(context)
        val nf = NumberFormat.getInstance()
        val done = tasks.count { it.isCurrentCompleted() }
        val title = str(Res.string.summary_title, done, tasks.size)
        // Bitmeyenler üstte
        val sorted = tasks.sortedBy { it.isCurrentCompleted() }
        val lines = sorted.map { t ->
            val mark = if (t.isCurrentCompleted()) "✓ " else "• "
            "$mark${notificationTaskTitle(t)}  ${nf.format(t.currentCount())}/${nf.format(t.target)}"
        }
        val style = NotificationCompat.InboxStyle().setBigContentTitle(title)
        lines.take(6).forEach { style.addLine(it) }
        if (lines.size > 6) style.setSummaryText("+${lines.size - 6}")

        val openIntent = PendingIntent.getActivity(
            context, NOTIFICATION_ID,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(lines.first())
            .setStyle(style)
            .setContentIntent(openIntent)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
        runCatching { manager.notify(NOTIFICATION_ID, notification) }
    }

    private fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(CHANNEL_ID, str(Res.string.summary_channel), NotificationManager.IMPORTANCE_LOW)
                    .apply { setShowBadge(false) }
            )
        }
    }

    /** Yeni gün başlayınca sayılar sıfırlanır; özet de gece yarısını biraz geçe yenilenir. */
    private fun scheduleMidnightRefresh(context: Context) {
        val at = LocalDate.now().plusDays(1).atTime(0, 1).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val pi = PendingIntent.getBroadcast(
            context, NOTIFICATION_ID, Intent(context, SummaryReceiver::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java)?.set(AlarmManager.RTC, at, pi)
    }
}

class SummaryReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        SummaryNotifier.update(context)
    }
}
