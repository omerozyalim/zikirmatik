package com.example.counter.tasks

import com.example.counter.cloud.Cloud

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import com.example.counter.platform.Prefs
import com.example.counter.platform.randomId
import com.example.counter.platform.today
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.boolean
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.long

/**
 * Görevleri telefonda (JSON) saklar. İnternet gerekmez.
 * [tasks] Compose tarafından izlenebilir; değişince ekranlar kendini yeniler.
 */
object TaskRepository {
    private const val PREFS = "tasks_prefs"
    private const val KEY_TASKS = "tasks_json"

    private val _tasks = mutableStateOf<List<DhikrTask>>(emptyList())
    private var loaded = false

    fun tasks(): State<List<DhikrTask>> {
        ensureLoaded()
        return _tasks
    }

    fun all(): List<DhikrTask> {
        ensureLoaded()
        return _tasks.value
    }

    fun get(id: String?): DhikrTask? = if (id == null) null else all().find { it.id == id }

    fun create(
        presetId: String?,
        customName: String?,
        target: Int,
        period: TaskPeriod,
        durationPeriods: Int?,
        reminderMinutes: Int?,
        groupId: String? = null,
        startEpochDay: Long = today().toEpochDays().toLong(),
        groupTaskId: String? = null,
        hatim: Boolean = false,
        hatimRound: Int? = null
    ): DhikrTask {
        val task = DhikrTask(
            id = randomId(),
            presetId = presetId,
            customName = customName,
            target = target,
            period = period,
            durationPeriods = durationPeriods,
            startEpochDay = startEpochDay,
            reminderMinutes = reminderMinutes,
            groupId = groupId,
            groupTaskId = groupTaskId,
            hatim = hatim,
            hatimRound = hatimRound
        )
        save(all() + task)
        Reminders.schedule(task)
        return task
    }

    fun update(task: DhikrTask) {
        save(all().map { if (it.id == task.id) task else it })
        Reminders.schedule(task)
    }

    fun findByGroup(groupId: String): DhikrTask? = all().find { it.groupId == groupId }

    fun listByGroup(groupId: String): List<DhikrTask> = all().filter { it.groupId == groupId }

    fun findByGroupTask(groupId: String, groupTaskId: String?): DhikrTask? =
        all().find { it.groupId == groupId && it.groupTaskId == groupTaskId }

    fun delete(id: String) {
        Reminders.cancel(id)
        save(all().filterNot { it.id == id })
    }

    fun endTask(id: String) {
        val task = get(id) ?: return
        update(task.copy(endedManually = true))
    }

    /** Bu dönemde çekilen adedi doğrudan ayarlar (sayaçla senkron tutmak için). */
    fun setCurrentCount(id: String, count: Int) {
        val task = get(id) ?: return
        if (!task.isActive()) return
        val index = task.periodIndex()
        val old = task.countAt(index)
        val newCount = count.coerceAtLeast(0)
        val newProgress = task.progress.toMutableMap().apply { put(index, newCount) }
        val updated = task.copy(progress = newProgress)
        save(all().map { if (it.id == id) updated else it })
        // Grup görevi: artışı grubun toplamına ekle, hedef dolduysa "tamamladı" işaretle
        if (task.groupId != null) {
            Cloud.onLocalProgress(
                groupId = task.groupId,
                groupTaskId = task.groupTaskId,
                delta = newCount - old,
                completedPeriod = if (updated.isCompletedAt(index)) {
                    if (task.hatim) task.hatimRound ?: 0 else index
                } else null
            )
        }
    }

    /**
     * Geçmiş bir dönemin adedini ayarlar (eksik kalan günü sonradan tamamlamak için).
     * Hedefe ulaşınca o dönem "sonradan tamamlandı" olarak işaretlenir.
     * Grup görevinde artış grubun toplamına eklenir (geçmiş dönem "tamamladı" sayılmaz).
     */
    fun setCountAt(id: String, index: Int, count: Int) {
        val task = get(id) ?: return
        if (task.hatim || index < 0) return
        val old = task.countAt(index)
        val newCount = count.coerceAtLeast(0)
        val newProgress = task.progress.toMutableMap().apply { put(index, newCount) }
        val isPast = index < task.periodIndex()
        val late = if (isPast && newCount >= task.target) task.lateDone + index else task.lateDone
        save(all().map { if (it.id == id) task.copy(progress = newProgress, lateDone = late) else it })
        if (task.groupId != null && newCount != old) {
            Cloud.onLocalProgress(
                groupId = task.groupId, groupTaskId = task.groupTaskId, delta = newCount - old, completedPeriod = null
            )
        }
    }

    private fun ensureLoaded() {
        if (loaded) return
        val json = Prefs.getString(PREFS, KEY_TASKS)
        _tasks.value = json?.let { runCatching { decode(it) }.getOrNull() } ?: emptyList()
        loaded = true
    }

    private fun save(list: List<DhikrTask>) {
        _tasks.value = list
        Prefs.putString(PREFS, KEY_TASKS, encode(list))
    }

    private fun str(v: String?) = if (v == null) JsonNull else JsonPrimitive(v)
    private fun num(v: Int?) = if (v == null) JsonNull else JsonPrimitive(v)

    private fun encode(list: List<DhikrTask>): String = JsonArray(list.map { t ->
        JsonObject(
            mapOf(
                "id" to JsonPrimitive(t.id),
                "presetId" to str(t.presetId),
                "customName" to str(t.customName),
                "target" to JsonPrimitive(t.target),
                "period" to JsonPrimitive(t.period.name),
                "duration" to num(t.durationPeriods),
                "start" to JsonPrimitive(t.startEpochDay),
                "reminder" to num(t.reminderMinutes),
                "ended" to JsonPrimitive(t.endedManually),
                "progress" to JsonObject(t.progress.entries.associate { it.key.toString() to JsonPrimitive(it.value) }),
                "groupId" to str(t.groupId),
                "groupTaskId" to str(t.groupTaskId),
                "hatim" to JsonPrimitive(t.hatim),
                "hatimRound" to num(t.hatimRound),
                "hatimBase" to JsonPrimitive(t.hatimBase),
                "lateDone" to JsonArray(t.lateDone.map { JsonPrimitive(it) })
            )
        )
    }).toString()

    private fun decode(json: String): List<DhikrTask> =
        Json.parseToJsonElement(json).jsonArray.map { element ->
            val o = element.jsonObject
            fun optString(key: String): String? =
                (o[key] as? JsonPrimitive)?.takeIf { !it.isString || it.content.isNotEmpty() }
                    ?.contentOrNullSafe()
            fun optInt(key: String): Int? = (o[key] as? JsonPrimitive)?.takeIf { it !is JsonNull }?.let {
                it.content.toIntOrNull()
            }
            DhikrTask(
                id = o.getValue("id").jsonPrimitive.content,
                presetId = optString("presetId"),
                customName = optString("customName"),
                target = o.getValue("target").jsonPrimitive.int,
                period = TaskPeriod.valueOf(o.getValue("period").jsonPrimitive.content),
                durationPeriods = optInt("duration"),
                startEpochDay = o.getValue("start").jsonPrimitive.long,
                reminderMinutes = optInt("reminder"),
                progress = (o["progress"] as? JsonObject)?.entries
                    ?.mapNotNull { (k, v) -> k.toIntOrNull()?.let { it to v.jsonPrimitive.int } }
                    ?.toMap() ?: emptyMap(),
                endedManually = (o["ended"] as? JsonPrimitive)?.booleanOrNullSafe() ?: false,
                groupId = optString("groupId"),
                groupTaskId = optString("groupTaskId"),
                hatim = (o["hatim"] as? JsonPrimitive)?.booleanOrNullSafe() ?: false,
                hatimRound = optInt("hatimRound"),
                hatimBase = optInt("hatimBase") ?: 0,
                lateDone = (o["lateDone"] as? JsonArray)?.map { it.jsonPrimitive.int }?.toSet() ?: emptySet()
            )
        }

    private fun JsonPrimitive.contentOrNullSafe(): String? =
        if (this is JsonNull) null else content.takeIf { it.isNotEmpty() && it != "null" }

    private fun JsonPrimitive.booleanOrNullSafe(): Boolean? =
        if (this is JsonNull) null else content.toBooleanStrictOrNull()
}
