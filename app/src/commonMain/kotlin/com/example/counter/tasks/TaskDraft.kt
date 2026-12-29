package com.example.counter.tasks

import androidx.compose.runtime.mutableStateOf

/**
 * Serbest zikirde hedef dolunca "Görev oluştur" denince, Görevler sekmesindeki
 * "Yeni görev" paneli bu bilgilerle hazır dolu açılır (kullanıcı değiştirebilir ya da vazgeçebilir).
 */
object TaskDraft {
    data class Draft(
        val presetId: String?,
        val target: Int,
        val period: TaskPeriod = TaskPeriod.DAILY,
        val durationPeriods: Int? = 7
    )

    val pending = mutableStateOf<Draft?>(null)
}
