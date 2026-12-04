package com.example.counter.tasks

/** Hatırlatma bildirimleri (Android: AlarmManager, iPhone: yerel bildirim). */
expect object Reminders {
    fun schedule(task: DhikrTask)
    fun cancel(taskId: String)
    fun rescheduleAll()
}
