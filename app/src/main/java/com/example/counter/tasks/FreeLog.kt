package com.example.counter.tasks

import android.content.Context
import androidx.compose.runtime.mutableIntStateOf
import org.json.JSONObject

/**
 * Görevsiz (serbest) çekilen zikirlerin günlük kaydı: gün -> (zikir -> adet).
 * Sadece sayaca basınca kaydedilir; zikri açıp bakmak hiçbir şey kaydetmez.
 */
object FreeLog {
    private const val PREFS = "free_log"
    private const val KEY = "days"

    /** Takvim ekranı değişiklikleri görsün diye artan sürüm numarası. */
    val version = mutableIntStateOf(0)
    private var cache: JSONObject? = null

    private fun load(context: Context): JSONObject {
        cache?.let { return it }
        val raw = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, null)
        return (raw?.let { runCatching { JSONObject(it) }.getOrNull() } ?: JSONObject()).also { cache = it }
    }

    fun add(context: Context, epochDay: Long, dhikrId: String, delta: Int) {
        val all = load(context)
        val day = all.optJSONObject(epochDay.toString()) ?: JSONObject()
        val next = (day.optInt(dhikrId, 0) + delta).coerceAtLeast(0)
        if (next == 0) day.remove(dhikrId) else day.put(dhikrId, next)
        if (day.length() == 0) all.remove(epochDay.toString()) else all.put(epochDay.toString(), day)
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY, all.toString()).apply()
        version.intValue++
    }

    fun forDay(context: Context, epochDay: Long): Map<String, Int> {
        val day = load(context).optJSONObject(epochDay.toString()) ?: return emptyMap()
        return day.keys().asSequence().associateWith { day.optInt(it, 0) }.filterValues { it > 0 }
    }

    /** Tüm serbest zikirlerin toplamı. */
    fun total(context: Context): Long = totalBetween(context, Long.MIN_VALUE, Long.MAX_VALUE)

    fun totalBetween(context: Context, fromDay: Long, toDay: Long): Long {
        val all = load(context)
        var sum = 0L
        all.keys().forEach { k ->
            val d = k.toLongOrNull() ?: return@forEach
            if (d in fromDay..toDay) {
                val day = all.optJSONObject(k) ?: return@forEach
                day.keys().forEach { sum += day.optInt(it, 0) }
            }
        }
        return sum
    }
}
