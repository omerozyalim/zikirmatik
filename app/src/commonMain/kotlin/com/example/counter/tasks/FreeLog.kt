package com.example.counter.tasks

import androidx.compose.runtime.mutableIntStateOf
import com.example.counter.platform.Prefs
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Görevsiz (serbest) çekilen zikirlerin günlük kaydı: gün -> (zikir -> adet).
 * Sadece sayaca basınca kaydedilir; zikri açıp bakmak hiçbir şey kaydetmez.
 */
object FreeLog {
    private const val PREFS = "free_log"
    private const val KEY = "days"

    /** Takvim ekranı değişiklikleri görsün diye artan sürüm numarası. */
    val version = mutableIntStateOf(0)
    private var cache: MutableMap<String, MutableMap<String, Int>>? = null

    private fun load(): MutableMap<String, MutableMap<String, Int>> {
        cache?.let { return it }
        val raw = Prefs.getString(PREFS, KEY)
        val parsed = linkedMapOf<String, MutableMap<String, Int>>()
        if (raw != null) runCatching {
            val root = Json.parseToJsonElement(raw).jsonObject
            root.forEach { (day, v) ->
                val inner = linkedMapOf<String, Int>()
                v.jsonObject.forEach { (id, n) -> inner[id] = n.jsonPrimitive.int }
                parsed[day] = inner
            }
        }
        cache = parsed
        return parsed
    }

    private fun persist(all: Map<String, Map<String, Int>>) {
        val root = JsonObject(all.mapValues { (_, day) ->
            JsonObject(day.mapValues { (_, n) -> JsonPrimitive(n) })
        })
        Prefs.putString(PREFS, KEY, root.toString())
    }

    fun add(epochDay: Long, dhikrId: String, delta: Int) {
        val all = load()
        val key = epochDay.toString()
        val day = all.getOrPut(key) { linkedMapOf() }
        val next = ((day[dhikrId] ?: 0) + delta).coerceAtLeast(0)
        if (next == 0) day.remove(dhikrId) else day[dhikrId] = next
        if (day.isEmpty()) all.remove(key)
        persist(all)
        version.intValue++
    }

    fun forDay(epochDay: Long): Map<String, Int> =
        load()[epochDay.toString()]?.filterValues { it > 0 } ?: emptyMap()

    /** Tüm serbest zikirlerin toplamı. */
    fun total(): Long = totalBetween(Long.MIN_VALUE, Long.MAX_VALUE)

    fun totalBetween(fromDay: Long, toDay: Long): Long {
        var sum = 0L
        load().forEach { (k, day) ->
            val d = k.toLongOrNull() ?: return@forEach
            if (d in fromDay..toDay) day.values.forEach { sum += it }
        }
        return sum
    }
}
