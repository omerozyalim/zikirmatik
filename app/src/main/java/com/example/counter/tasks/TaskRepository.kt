package com.example.counter.tasks

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate
import java.util.UUID

/**
 * Görevleri telefonda (SharedPreferences, JSON) saklar. İnternet gerekmez.
 * [tasks] Compose tarafından izlenebilir; değişince ekranlar kendini yeniler.
 */
object TaskRepository {
    private const val PREFS = "tasks_prefs"
    private const val KEY_TASKS = "tasks_json"

    private val _tasks = mutableStateOf<List<DhikrTask>>(emptyList())
    private var loaded = false

    fun tasks(context: Context): State<List<DhikrTask>> {
        ensureLoaded(context)
        return _tasks
    }

    fun all(context: Context): List<DhikrTask> {
        ensureLoaded(context)
        return _tasks.value
    }

    fun get(context: Context, id: String?): DhikrTask? =
        if (id == null) null else all(context).find { it.id == id }

    fun create(
        context: Context,
        presetId: String?,
        customName: String?,
        target: Int,
        period: TaskPeriod,
        durationPeriods: Int?,
        reminderMinutes: Int?,
        groupId: String? = null,
        startEpochDay: Long = LocalDate.now().toEpochDay(),
        groupTaskId: String? = null,
        hatim: Boolean = false,
        hatimRound: Int? = null
    ): DhikrTask {
        val task = DhikrTask(
            id = UUID.randomUUID().toString(),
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
        save(context, all(context) + task)
        ReminderScheduler.schedule(context, task)
        return task
    }

    fun update(context: Context, task: DhikrTask) {
        save(context, all(context).map { if (it.id == task.id) task else it })
        ReminderScheduler.schedule(context, task)
    }

    fun findByGroup(context: Context, groupId: String): DhikrTask? = all(context).find { it.groupId == groupId }

    fun listByGroup(context: Context, groupId: String): List<DhikrTask> = all(context).filter { it.groupId == groupId }

    fun findByGroupTask(context: Context, groupId: String, groupTaskId: String?): DhikrTask? =
        all(context).find { it.groupId == groupId && it.groupTaskId == groupTaskId }

    fun delete(context: Context, id: String) {
        ReminderScheduler.cancel(context, id)
        save(context, all(context).filterNot { it.id == id })
    }

    fun endTask(context: Context, id: String) {
        val task = get(context, id) ?: return
        update(context, task.copy(endedManually = true))
    }

    /** Bu dönemde çekilen adedi doğrudan ayarlar (sayaçla senkron tutmak için). */
    fun setCurrentCount(context: Context, id: String, count: Int) {
        val task = get(context, id) ?: return
        if (!task.isActive()) return
        val index = task.periodIndex()
        val old = task.countAt(index)
        val newCount = count.coerceAtLeast(0)
        val newProgress = task.progress.toMutableMap().apply { put(index, newCount) }
        val updated = task.copy(progress = newProgress)
        save(context, all(context).map { if (it.id == id) updated else it })
        // Grup görevi: artışı grubun toplamına ekle, hedef dolduysa "tamamladı" işaretle
        if (task.groupId != null) {
            com.example.counter.group.GroupRepository.onLocalProgress(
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
    fun setCountAt(context: Context, id: String, index: Int, count: Int) {
        val task = get(context, id) ?: return
        if (task.hatim || index < 0) return
        val old = task.countAt(index)
        val newCount = count.coerceAtLeast(0)
        val newProgress = task.progress.toMutableMap().apply { put(index, newCount) }
        val isPast = index < task.periodIndex()
        val late = if (isPast && newCount >= task.target) task.lateDone + index else task.lateDone
        save(context, all(context).map { if (it.id == id) task.copy(progress = newProgress, lateDone = late) else it })
        if (task.groupId != null && newCount != old) {
            com.example.counter.group.GroupRepository.onLocalProgress(
                groupId = task.groupId, groupTaskId = task.groupTaskId, delta = newCount - old, completedPeriod = null
            )
        }
    }

    private fun ensureLoaded(context: Context) {
        if (loaded) return
        val json = context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_TASKS, null)
        _tasks.value = json?.let { runCatching { decode(it) }.getOrNull() } ?: emptyList()
        loaded = true
    }

    private fun save(context: Context, list: List<DhikrTask>) {
        _tasks.value = list
        context.applicationContext
            .getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_TASKS, encode(list))
            .apply()
    }

    private fun encode(list: List<DhikrTask>): String {
        val array = JSONArray()
        list.forEach { t ->
            val progress = JSONObject()
            t.progress.forEach { (k, v) -> progress.put(k.toString(), v) }
            array.put(
                JSONObject()
                    .put("id", t.id)
                    .put("presetId", t.presetId ?: JSONObject.NULL)
                    .put("customName", t.customName ?: JSONObject.NULL)
                    .put("target", t.target)
                    .put("period", t.period.name)
                    .put("duration", t.durationPeriods ?: JSONObject.NULL)
                    .put("start", t.startEpochDay)
                    .put("reminder", t.reminderMinutes ?: JSONObject.NULL)
                    .put("ended", t.endedManually)
                    .put("progress", progress)
                    .put("groupId", t.groupId ?: JSONObject.NULL)
                    .put("groupTaskId", t.groupTaskId ?: JSONObject.NULL)
                    .put("hatim", t.hatim)
                    .put("hatimRound", t.hatimRound ?: JSONObject.NULL)
                    .put("hatimBase", t.hatimBase)
                    .put("lateDone", JSONArray(t.lateDone.toList()))
            )
        }
        return array.toString()
    }

    private fun decode(json: String): List<DhikrTask> {
        val array = JSONArray(json)
        return (0 until array.length()).map { i ->
            val o = array.getJSONObject(i)
            val p = o.optJSONObject("progress") ?: JSONObject()
            val progress = p.keys().asSequence().associate { it.toInt() to p.getInt(it) }
            DhikrTask(
                id = o.getString("id"),
                presetId = o.optStringOrNull("presetId"),
                customName = o.optStringOrNull("customName"),
                target = o.getInt("target"),
                period = TaskPeriod.valueOf(o.getString("period")),
                durationPeriods = if (o.isNull("duration")) null else o.getInt("duration"),
                startEpochDay = o.getLong("start"),
                reminderMinutes = if (o.isNull("reminder")) null else o.getInt("reminder"),
                progress = progress,
                endedManually = o.optBoolean("ended", false),
                groupId = if (o.has("groupId")) o.optStringOrNull("groupId") else null,
                groupTaskId = if (o.has("groupTaskId")) o.optStringOrNull("groupTaskId") else null,
                hatim = o.optBoolean("hatim", false),
                hatimRound = if (!o.has("hatimRound") || o.isNull("hatimRound")) null else o.getInt("hatimRound"),
                hatimBase = o.optInt("hatimBase", 0),
                lateDone = o.optJSONArray("lateDone")?.let { a -> (0 until a.length()).map { a.getInt(it) }.toSet() } ?: emptySet()
            )
        }
    }

    private fun JSONObject.optStringOrNull(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotEmpty() }
}
