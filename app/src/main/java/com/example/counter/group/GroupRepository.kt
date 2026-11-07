package com.example.counter.group

import android.content.Context
import com.example.counter.tasks.DhikrTask
import com.example.counter.tasks.ReminderScheduler
import com.example.counter.tasks.TaskPeriod
import com.example.counter.tasks.TaskRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

/** Bir grubun ortak ayarları (görevi hoca belirler). */
data class GroupInfo(
    val id: String,
    val name: String,
    val ownerId: String,
    val ownerName: String,
    val code: String,
    val presetId: String?,
    val customName: String?,
    val target: Int,
    val period: TaskPeriod,
    val durationPeriods: Int?,
    val startEpochDay: Long,
    val reminderMinutes: Int?,
    val totalCount: Long
) {
    /** Dönem hesabı için görev modelini kullanır (aynı başlangıç günü → herkesle aynı dönem). */
    fun asTask(): DhikrTask = DhikrTask(
        id = "group-$id", presetId = presetId, customName = customName, target = target,
        period = period, durationPeriods = durationPeriods, startEpochDay = startEpochDay,
        reminderMinutes = reminderMinutes, groupId = id
    )

    fun currentPeriod(): Int = asTask().periodIndex(LocalDate.now())
}

/** Grup üyesi: sadece isim ve "bu dönemi tamamladı mı". Kaç tane çektiği hiç tutulmaz. */
data class GroupMember(val uid: String, val name: String, val donePeriod: Int)

/**
 * Gruplar: Firebase Firestore.
 *  groups/{id}            → GroupInfo alanları + totalCount (grubun toplamı)
 *  groups/{id}/members/{uid} → name, joinedAt, donePeriod
 *  codes/{KOD}            → groupId (6 haneli davet kodu)
 */
object GroupRepository {
    private const val PREFS = "group_prefs"
    private const val KEY_NAME = "user_name"
    private const val KEY_GROUPS = "joined_groups"
    private const val CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789" // karışan harfler yok (0/O, 1/I)

    private val db by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var appContext: Context

    fun init(context: Context) {
        appContext = context.applicationContext
    }

    // ---- Kullanıcı ----
    fun userName(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_NAME, null)

    fun setUserName(context: Context, name: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_NAME, name.trim()).apply()
    }

    val uid: String? get() = auth.currentUser?.uid

    suspend fun ensureSignedIn(): String {
        auth.currentUser?.let { return it.uid }
        return auth.signInAnonymously().await().user!!.uid
    }

    // ---- Katıldığım gruplar (telefonda liste) ----
    fun joinedGroupIds(context: Context): List<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_GROUPS, "")!!.split(",").filter { it.isNotBlank() }

    private fun saveJoined(context: Context, ids: List<String>) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_GROUPS, ids.distinct().joinToString(",")).apply()
    }

    // ---- Grup kur ----
    suspend fun createGroup(
        context: Context,
        groupName: String,
        presetId: String?,
        customName: String?,
        target: Int,
        period: TaskPeriod,
        durationPeriods: Int?,
        reminderMinutes: Int?
    ): String {
        val me = ensureSignedIn()
        val myName = userName(context).orEmpty()
        val code = newUniqueCode()
        val groupRef = db.collection("groups").document()
        val start = LocalDate.now().toEpochDay()
        val data = hashMapOf<String, Any?>(
            "name" to groupName.trim(),
            "ownerId" to me,
            "ownerName" to myName,
            "code" to code,
            "presetId" to presetId,
            "customName" to customName,
            "target" to target,
            "period" to period.name,
            "durationPeriods" to durationPeriods,
            "startEpochDay" to start,
            "reminderMinutes" to reminderMinutes,
            "totalCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp()
        )
        db.runBatch { b ->
            b.set(groupRef, data)
            b.set(db.collection("codes").document(code), mapOf("groupId" to groupRef.id))
            b.set(groupRef.collection("members").document(me), memberData(myName))
        }.await()
        saveJoined(context, joinedGroupIds(context) + groupRef.id)
        TaskRepository.create(
            context, presetId, customName, target, period, durationPeriods, reminderMinutes,
            groupId = groupRef.id, startEpochDay = start
        )
        return groupRef.id
    }

    private suspend fun newUniqueCode(): String {
        repeat(10) {
            val code = (1..6).map { CODE_CHARS.random() }.joinToString("")
            if (!db.collection("codes").document(code).get().await().exists()) return code
        }
        error("Kod üretilemedi")
    }

    private fun memberData(name: String) = hashMapOf<String, Any>(
        "name" to name,
        "joinedAt" to FieldValue.serverTimestamp(),
        "donePeriod" to -1
    )

    // ---- Koda katıl ----
    sealed interface JoinResult {
        data class Joined(val groupId: String) : JoinResult
        data object NotFound : JoinResult
        data object AlreadyMember : JoinResult
    }

    suspend fun joinByCode(context: Context, rawCode: String): JoinResult {
        val me = ensureSignedIn()
        val code = rawCode.trim().uppercase()
        val codeDoc = db.collection("codes").document(code).get().await()
        val groupId = codeDoc.getString("groupId") ?: return JoinResult.NotFound
        if (groupId in joinedGroupIds(context)) return JoinResult.AlreadyMember
        val groupDoc = db.collection("groups").document(groupId).get().await()
        val info = groupDoc.toGroupInfo() ?: return JoinResult.NotFound
        db.collection("groups").document(groupId).collection("members").document(me)
            .set(memberData(userName(context).orEmpty())).await()
        saveJoined(context, joinedGroupIds(context) + groupId)
        TaskRepository.create(
            context, info.presetId, info.customName, info.target, info.period, info.durationPeriods,
            info.reminderMinutes ?: (21 * 60), groupId = groupId, startEpochDay = info.startEpochDay
        )
        return JoinResult.Joined(groupId)
    }

    // ---- Ayrıl / sil ----
    suspend fun leaveGroup(context: Context, groupId: String) {
        val me = ensureSignedIn()
        runCatching {
            db.collection("groups").document(groupId).collection("members").document(me).delete().await()
        }
        removeLocal(context, groupId)
    }

    suspend fun deleteGroup(context: Context, groupId: String) {
        ensureSignedIn()
        val groupRef = db.collection("groups").document(groupId)
        val members = groupRef.collection("members").get().await()
        db.runBatch { b ->
            members.documents.forEach { b.delete(it.reference) }
            b.delete(groupRef)
        }.await()
        removeLocal(context, groupId)
    }

    private fun removeLocal(context: Context, groupId: String) {
        saveJoined(context, joinedGroupIds(context) - groupId)
        TaskRepository.findByGroup(context, groupId)?.let { TaskRepository.delete(context, it.id) }
    }

    // ---- Canlı dinleme ----
    fun listenGroup(groupId: String, onChange: (GroupInfo?) -> Unit): ListenerRegistration =
        db.collection("groups").document(groupId).addSnapshotListener { snap, _ ->
            onChange(snap?.takeIf { it.exists() }?.toGroupInfo())
        }

    fun listenMembers(groupId: String, onChange: (List<GroupMember>) -> Unit): ListenerRegistration =
        db.collection("groups").document(groupId).collection("members").addSnapshotListener { snap, _ ->
            onChange(
                snap?.documents?.map {
                    GroupMember(it.id, it.getString("name").orEmpty(), (it.getLong("donePeriod") ?: -1L).toInt())
                }?.sortedBy { it.name.lowercase() } ?: emptyList()
            )
        }

    private fun com.google.firebase.firestore.DocumentSnapshot.toGroupInfo(): GroupInfo? = runCatching {
        GroupInfo(
            id = id,
            name = getString("name").orEmpty(),
            ownerId = getString("ownerId").orEmpty(),
            ownerName = getString("ownerName").orEmpty(),
            code = getString("code").orEmpty(),
            presetId = getString("presetId"),
            customName = getString("customName"),
            target = (getLong("target") ?: 1L).toInt(),
            period = TaskPeriod.valueOf(getString("period") ?: "DAILY"),
            durationPeriods = getLong("durationPeriods")?.toInt(),
            startEpochDay = getLong("startEpochDay") ?: LocalDate.now().toEpochDay(),
            reminderMinutes = getLong("reminderMinutes")?.toInt(),
            totalCount = getLong("totalCount") ?: 0L
        )
    }.getOrNull()

    // ---- Sayaçtan gelen ilerleme ----
    private val pendingDelta = mutableMapOf<String, Long>()
    private val flushJobs = mutableMapOf<String, Job>()
    private val sentDone = mutableSetOf<String>()

    /**
     * Grup görevinde her basışta çağrılır. Artışlar biriktirilip 3 sn sonra tek yazımla
     * grubun toplamına eklenir (her basışta sunucuya yazmamak için).
     */
    fun onLocalProgress(groupId: String, delta: Int, completedPeriod: Int?) {
        if (!::appContext.isInitialized) return
        if (delta > 0) {
            pendingDelta[groupId] = (pendingDelta[groupId] ?: 0L) + delta
            flushJobs[groupId]?.cancel()
            flushJobs[groupId] = scope.launch {
                delay(3000)
                flush(groupId)
            }
        }
        if (completedPeriod != null && sentDone.add("$groupId:$completedPeriod")) {
            scope.launch {
                runCatching {
                    val me = ensureSignedIn()
                    db.collection("groups").document(groupId).collection("members").document(me)
                        .update("donePeriod", completedPeriod).await()
                }
            }
        }
    }

    private suspend fun flush(groupId: String) {
        val amount = pendingDelta.remove(groupId) ?: return
        runCatching {
            ensureSignedIn()
            db.collection("groups").document(groupId).update("totalCount", FieldValue.increment(amount)).await()
        }.onFailure { pendingDelta[groupId] = (pendingDelta[groupId] ?: 0L) + amount }
    }

    /** Uygulama arka plana geçerken bekleyenleri hemen gönder. */
    fun flushAll() {
        pendingDelta.keys.toList().forEach { id ->
            flushJobs[id]?.cancel()
            scope.launch { flush(id) }
        }
    }

    /** Hoca grup ayarlarını değiştirdiyse telefondaki görevi güncelle. */
    fun syncLocalTask(context: Context, info: GroupInfo) {
        val local = TaskRepository.findByGroup(context, info.id) ?: return
        val updated = local.copy(
            presetId = info.presetId, customName = info.customName, target = info.target,
            durationPeriods = info.durationPeriods
        )
        if (updated != local) {
            TaskRepository.update(context, updated)
            ReminderScheduler.schedule(context, updated)
        }
    }
}
