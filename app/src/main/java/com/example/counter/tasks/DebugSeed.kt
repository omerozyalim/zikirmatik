package com.example.counter.tasks

import android.content.Context
import java.time.LocalDate

/**
 * SADECE test sürümünde (paket adı .debug) ve tek seferlik: takvimi denemek için
 * geçmişe dönük yarım kalmış bir örnek görev ekler. Play Store sürümünde hiçbir şey yapmaz.
 * Görev, Görevler ekranından silinebilir; bir daha eklenmez.
 */
object DebugSeed {
    private const val PREFS = "debug_seed"
    private const val KEY = "seeded_v2_kaza"

    fun seedIfNeeded(context: Context) {
        if (!context.packageName.endsWith(".debug")) return
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (p.getBoolean(KEY, false)) return
        p.edit().putBoolean(KEY, true).apply()

        val today = LocalDate.now()
        // Namaz tesbihatı, günlük 99, 6 gün önce başlamış
        val t = TaskRepository.create(
            context, "tesbihat", null, 99, TaskPeriod.DAILY, null, null,
            startEpochDay = today.minusDays(6).toEpochDay()
        )
        // 0: tamam, 1: yarım (40), 2: hiç, 3: tamam, 4: yarım (70), 5: yarım (10), 6 (bugün): 20
        val progress = mapOf(0 to 99, 1 to 40, 3 to 99, 4 to 70, 5 to 10, 6 to 20)
        TaskRepository.update(context, t.copy(progress = progress))
    }
}
