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
import com.example.counter.model.PresetDhikrRepository
import java.text.NumberFormat
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

/** Görevin bildirimde görünen adı. */
fun notificationTaskTitle(task: DhikrTask): String {
    val preset = PresetDhikrRepository.presets.find { it.id == task.presetId }
    return preset?.let { str(it.titleRes) } ?: task.customName.orEmpty()
}

/**
 * Hatırlatmaları kurar. Her görev için günde bir alarm: o saatte dönem hedefi
 * tamamlanmadıysa bildirim gelir. Alarm çalınca bir sonraki gün için yeniden kurulur.
 * (setAndAllowWhileIdle: tam saniyesinde değil ama birkaç dakika içinde gelir, ek izin gerekmez.)
 */
object ReminderScheduler {
    const val CHANNEL_ID = "dhikr_reminders"
    const val EXTRA_TASK_ID = "task_id"

    fun schedule(context: Context, task: DhikrTask) {
        cancel(context, task.id)
        val minutes = task.reminderMinutes ?: return
        if (!task.isActive()) return

        val now = LocalDateTime.now()
        var next = LocalDate.now().atTime(minutes / 60, minutes % 60)
        if (!next.isAfter(now)) next = next.plusDays(1)
        val triggerAt = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()

        val alarmManager = context.getSystemService(AlarmManager::class.java) ?: return
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, alarmIntent(context, task.id))
    }

    fun cancel(context: Context, taskId: String) {
        context.getSystemService(AlarmManager::class.java)?.cancel(alarmIntent(context, taskId))
    }

    fun rescheduleAll(context: Context) {
        TaskRepository.all().forEach { schedule(context, it) }
    }

    private fun alarmIntent(context: Context, taskId: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).putExtra(EXTRA_TASK_ID, taskId)
        return PendingIntent.getBroadcast(
            context,
            taskId.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        if (manager.getNotificationChannel(CHANNEL_ID) == null) {
            manager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    str(Res.string.reminder_channel),
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }
    }

    fun showReminder(context: Context, task: DhikrTask) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) return

        ensureChannel(context)
        val remaining = NumberFormat.getInstance().format(task.currentRemaining())
        val text = if (task.hatim) str(Res.string.reminder_left_hatim, remaining) else str(
            when (task.period) {
                TaskPeriod.DAILY -> Res.string.reminder_left_daily
                TaskPeriod.WEEKLY -> Res.string.reminder_left_weekly
                TaskPeriod.MONTHLY -> Res.string.reminder_left_monthly
            },
            remaining
        )
        val openIntent = PendingIntent.getActivity(
            context,
            task.id.hashCode(),
            Intent(context, MainActivity::class.java)
                .putExtra(EXTRA_TASK_ID, task.id)
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(notificationTaskTitle(task))
            .setContentText(text)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(task.id.hashCode(), notification)
    }
}

/** Grup hatmi bitince (uygulama açıkken ya da sonraki açılışta) bir kere gösterilir. */
fun ReminderScheduler.showHatimFinished(context: Context, task: DhikrTask, groupName: String) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
        PackageManager.PERMISSION_GRANTED
    ) return
    ensureChannel(context)
    val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
        .setSmallIcon(R.drawable.ic_notification)
        .setContentTitle(str(Res.string.hatim_finished_title))
        .setContentText(str(Res.string.hatim_finished_text, groupName, notificationTaskTitle(task)))
        .setAutoCancel(true)
        .build()
    NotificationManagerCompat.from(context).notify(("hatim" + task.id).hashCode(), notification)
}

/** Hatırlatma saati gelince çalışır: hedef bitmediyse bildirir, sonra yarına yeniden kurar. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val task = TaskRepository.get(intent.getStringExtra(ReminderScheduler.EXTRA_TASK_ID)) ?: return
        if (task.isActive() && !task.isCurrentCompleted()) {
            ReminderScheduler.showReminder(context, task)
        }
        ReminderScheduler.schedule(context, task)
        SummaryNotifier.update(context)
    }
}

/** Telefon yeniden başlayınca alarmlar silinir; burada hepsi tekrar kurulur. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            ReminderScheduler.rescheduleAll(context)
            SummaryNotifier.update(context)
            GentleNotifier.onBoot(context)
        }
    }
}
