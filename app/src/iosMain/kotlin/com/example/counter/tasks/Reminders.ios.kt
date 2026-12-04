package com.example.counter.tasks

import com.example.counter.platform.str
import com.example.counter.res.Res
import com.example.counter.res.reminder_left_daily
import com.example.counter.res.reminder_left_hatim
import com.example.counter.res.reminder_left_monthly
import com.example.counter.res.reminder_left_weekly
import com.example.counter.platform.formatNumber
import platform.Foundation.NSCalendar
import platform.Foundation.NSCalendarUnitHour
import platform.Foundation.NSCalendarUnitMinute
import platform.Foundation.NSDateComponents
import platform.UserNotifications.UNCalendarNotificationTrigger
import platform.UserNotifications.UNMutableNotificationContent
import platform.UserNotifications.UNNotificationRequest
import platform.UserNotifications.UNNotificationSound
import platform.UserNotifications.UNUserNotificationCenter

/**
 * iPhone hatırlatmaları: her görev için günde bir, seçilen saatte tekrarlanan yerel bildirim.
 * (Android'de alarm kurulur; burada iOS'un kendi bildirim takvimi kullanılır.)
 */
actual object Reminders {
    private val center get() = UNUserNotificationCenter.currentNotificationCenter()

    actual fun schedule(task: DhikrTask) {
        cancel(task.id)
        val minutes = task.reminderMinutes ?: return
        if (!task.isActive()) return

        val content = UNMutableNotificationContent()
        content.setTitle(notificationTitle(task))
        content.setBody(reminderText(task))
        content.setSound(UNNotificationSound.defaultSound)

        val components = NSDateComponents()
        components.hour = (minutes / 60).toLong()
        components.minute = (minutes % 60).toLong()
        val trigger = UNCalendarNotificationTrigger.triggerWithDateMatchingComponents(components, repeats = true)

        center.addNotificationRequest(
            UNNotificationRequest.requestWithIdentifier(task.id, content, trigger),
            withCompletionHandler = null
        )
    }

    actual fun cancel(taskId: String) {
        center.removePendingNotificationRequestsWithIdentifiers(listOf(taskId))
    }

    actual fun rescheduleAll() {
        TaskRepository.all().forEach { schedule(it) }
    }

    private fun notificationTitle(task: DhikrTask): String {
        val preset = com.example.counter.model.PresetDhikrRepository.presets.find { it.id == task.presetId }
        return preset?.let { str(it.titleRes) } ?: task.customName.orEmpty()
    }

    private fun reminderText(task: DhikrTask): String {
        val remaining = formatNumber(task.currentRemaining())
        return if (task.hatim) str(Res.string.reminder_left_hatim, remaining)
        else str(
            when (task.period) {
                TaskPeriod.DAILY -> Res.string.reminder_left_daily
                TaskPeriod.WEEKLY -> Res.string.reminder_left_weekly
                TaskPeriod.MONTHLY -> Res.string.reminder_left_monthly
            },
            remaining
        )
    }
}
