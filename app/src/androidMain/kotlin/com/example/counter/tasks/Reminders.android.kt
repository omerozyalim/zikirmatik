package com.example.counter.tasks

import com.example.counter.platform.AppContext

actual object Reminders {
    actual fun schedule(task: DhikrTask) = ReminderScheduler.schedule(AppContext.app, task)
    actual fun cancel(taskId: String) = ReminderScheduler.cancel(AppContext.app, taskId)
    actual fun rescheduleAll() = ReminderScheduler.rescheduleAll(AppContext.app)
}
