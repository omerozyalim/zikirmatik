package com.example.counter

import androidx.compose.runtime.mutableStateOf
import com.example.counter.platform.Prefs
import com.example.counter.platform.today
import com.example.counter.tasks.TaskRepository

/**
 * Hafif yönlendirme ipuçları (ekran ekran tur yok):
 *  1) İlk açılışta "Tesbihleri gör" butonunu işaret eden ipucu (bir kez).
 *  2) 3. gün: "Her gün için hedef koy" (Görevler) · 7. gün: "Arkadaşlarınla ortak hedef kur" (Gruplar). Hepsi bir kez.
 */
object Onboarding {
    private const val P = "onboarding"
    private const val K_FIRST = "first_day"
    private const val K_PICK = "pick_seen"
    private const val K_GROUP = "group_seen"
    private const val K_TASKS = "tasks_seen"

    val pickHint = mutableStateOf(false)
    val groupHint = mutableStateOf(false)
    val tasksHint = mutableStateOf(false)

    private fun day(): Long = today().toEpochDays().toLong()

    /** Uygulama açılınca bir kez çağrılır. */
    fun start(hasUsedBefore: Boolean) {
        var first = Prefs.getLong(P, K_FIRST, 0L)
        if (first == 0L) {
            // Daha önce kullanan (güncelleyen) kişiye "ilk açılış" ipucu gösterilmez
            first = if (hasUsedBefore) day() - 30 else day()
            Prefs.putLong(P, K_FIRST, first)
            if (hasUsedBefore) Prefs.putBoolean(P, K_PICK, true)
        }
        pickHint.value = !Prefs.getBoolean(P, K_PICK, false)
        // 3. gün: Görevler ipucu (hiç görev oluşturmadıysa) · 7. gün: Gruplar ipucu
        tasksHint.value = !Prefs.getBoolean(P, K_TASKS, false) && day() - first >= 3 &&
            TaskRepository.all().isEmpty()
        groupHint.value = !Prefs.getBoolean(P, K_GROUP, false) && day() - first >= 7
    }

    fun pickDone() { Prefs.putBoolean(P, K_PICK, true); pickHint.value = false }
    fun tasksDone() { Prefs.putBoolean(P, K_TASKS, true); tasksHint.value = false }
    fun groupDone() { Prefs.putBoolean(P, K_GROUP, true); groupHint.value = false }
}
