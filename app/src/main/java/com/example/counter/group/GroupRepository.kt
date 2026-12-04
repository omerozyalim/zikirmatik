package com.example.counter.group

import android.content.Context
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import com.example.counter.tasks.DhikrTask
import com.example.counter.tasks.TaskPeriod
import com.example.counter.tasks.TaskRepository
import com.example.counter.tasks.ReminderScheduler
import com.example.counter.tasks.showHatimFinished
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.tasks.await
import java.time.LocalDate

/** Grubun içindeki bir zikir (ör. Kelime-i Tevhid, Salât-ı Münciye). */
data class GroupTask(
    val groupId: String,
    /** null = eski tek zikirli gruplardaki ana zikir (grup belgesinde durur). */
    val id: String?,
    val presetId: String?,
    val customName: String?,
    val target: Int,
    val period: TaskPeriod,
    val durationPeriods: Int?,
    val startEpochDay: Long,
    val reminderMinutes: Int?,
    val totalCount: Long,
    /** Hatim: [target] toplam sayıdır ve üyelere [shares] ile bölüştürülür. */
    val hatim: Boolean = false,
    /** uid -> bu turdaki payı. */
    val shares: Map<String, Int> = emptyMap(),
    /** Dağıtım turu; yönetici "yeniden dağıt" dedikçe artar. */
    val round: Int = 0
) {
    fun asTask(): DhikrTask = DhikrTask(
        id = "group-$groupId-${id ?: "main"}", presetId = presetId, customName = customName, target = target,
        period = period, durationPeriods = durationPeriods, startEpochDay = startEpochDay,
        reminderMinutes = reminderMinutes, groupId = groupId, groupTaskId = id, hatim = hatim, hatimRound = round
    )

    fun currentPeriod(): Int = if (hatim) round else asTask().periodIndex(LocalDate.now())
    val doneKey: String get() = id ?: "main"

    /** Hatimde okunmayı bekleyen kısım. */
    val hatimRemaining: Long get() = (target - totalCount).coerceAtLeast(0L)
    val hatimFinished: Boolean get() = hatim && totalCount >= target
}

/**
 * Hatim bölüştürme: toplam kişi sayısına bölünür, artan kısım ilk katılanlara birer birer eklenir.
 * Ör. 100 okuma / 3 kişi → 34, 33, 33. Kimseye yarım düşmez, paylar arasında en fazla 1 fark olur.
 */
fun splitShares(total: Int, uids: List<String>): Map<String, Int> {
    if (uids.isEmpty() || total <= 0) return emptyMap()
    val base = total / uids.size
    val extra = total % uids.size
    return uids.mapIndexed { i, uid -> uid to base + if (i < extra) 1 else 0 }.toMap()
}

/** Grubun kendisi: adı, kuran kişi, davet kodu. */
data class GroupInfo(
    val id: String,
    val name: String,
    val ownerId: String,
    val ownerName: String,
    val code: String,
    /** Eski gruplarda zikir grup belgesinin içindeydi. */
    val legacyTask: GroupTask?,
    /** Kurucunun yönetici yaptığı üyeler (zikir ekler, düzenler, siler). */
    val admins: List<String> = emptyList(),
    /** Gruptan atılanlar: tekrar katılmak için yönetici onayı gerekir. */
    val banned: List<String> = emptyList(),
    /** true: herkes yönetici onayıyla katılır. */
    val approval: Boolean = false
) {
    fun isAdmin(uid: String?): Boolean = uid != null && (uid == ownerId || uid in admins)
}

/** Grup üyesi: sadece isim ve hangi zikri bu dönem tamamladığı. Kaç tane çektiği hiç tutulmaz. */
data class GroupMember(val uid: String, val name: String, val done: Map<String, Int>, val joinedAt: Long = 0L) {
    fun completed(task: GroupTask): Boolean {
        if (task.hatim) {
            // Bu turda payı yoksa: daha önce payını bitirmişse tamamlamış sayılır
            if (!task.shares.containsKey(uid)) return done.containsKey(task.doneKey)
            return done[task.doneKey] == task.round
        }
        return done[task.doneKey] == task.currentPeriod()
    }

    /** Hatimde bu kişiye pay düşmüş mü (sonradan katılanlara yeniden dağıtılana dek düşmez). */
    fun hasShare(task: GroupTask): Boolean = !task.hatim || task.shares.containsKey(uid) || done.containsKey(task.doneKey)
}

/**
 * Gruplar: Firebase Firestore.
 *  groups/{id}                 → name, ownerId, ownerName, code
 *  groups/{id}/tasks/{taskId}  → zikir ayarları + totalCount (grubun o zikirdeki toplamı)
 *  groups/{id}/members/{uid}   → name, joinedAt, done {taskId: dönem}
 *  codes/{KOD}                 → groupId
 * Gruptaki her zikir, üyelerin telefonunda bir görev olarak durur (Görevlerim'de görünür).
 */
object GroupRepository {
    private const val PREFS = "group_prefs"
    private const val KEY_NAME = "user_name"
    private const val KEY_GROUPS = "joined_groups"
    private const val KEY_PENDING = "pending_groups"
    /** Sunucu kuralı tek yazımda en fazla bu kadar artışa izin verir. */
    private const val MAX_INCREMENT = 2000L
    private const val CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

    private val db by lazy { FirebaseFirestore.getInstance() }
    private val auth by lazy { FirebaseAuth.getInstance() }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var appContext: Context

    /** Ekranların izlediği canlı veriler. */
    val groups = mutableStateMapOf<String, GroupInfo>()
    val groupTasks = mutableStateMapOf<String, List<GroupTask>>()
    val joinedIds = mutableStateListOf<String>()
    private val listeners = mutableMapOf<String, List<ListenerRegistration>>()

    fun init(context: Context) {
        appContext = context.applicationContext
        joinedIds.clear(); joinedIds.addAll(joinedGroupIds(appContext))
        scope.launch {
            runCatching { ensureSignedIn() }
            joinedIds.toList().forEach { startListening(it) }
            pendingIds().forEach { watchPending(it) }
        }
    }

    // ---- Kullanıcı ----
    fun userName(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_NAME, null)

    fun setUserName(context: Context, name: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY_NAME, name.trim()).apply()
        syncUserDoc()
    }

    /** Adı değiştirir; üye olunan gruplardaki görünen ad da güncellenir. */
    suspend fun renameUser(context: Context, name: String) {
        setUserName(context, name)
        val me = auth.currentUser?.uid ?: return
        joinedIds.toList().forEach { gid ->
            runCatching {
                db.collection("groups").document(gid).collection("members").document(me)
                    .update("name", name.trim()).await()
            }
        }
    }

    val uid: String? get() = auth.currentUser?.uid

    suspend fun ensureSignedIn(): String {
        auth.currentUser?.let { return it.uid }
        return auth.signInAnonymously().await().user!!.uid
    }

    private fun joinedGroupIds(context: Context): List<String> =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_GROUPS, "")!!.split(",").filter { it.isNotBlank() }

    private fun addJoined(id: String) {
        if (id !in joinedIds) joinedIds.add(id)
        saveJoined()
        startListening(id)
    }

    private fun saveJoined() {
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_GROUPS, joinedIds.distinct().joinToString(",")).apply()
        syncUserDoc()
    }

    // ---- Hesap (Google / e-posta) ----
    /** Hesaplı kullanıcının adı ve grup listesi sunucuda da durur; telefon değişince geri gelir. Misafirde yazılmaz. */
    /** Telefondaki kayıtlar silinirken hesaptaki liste boşaltılmasın. */
    private var syncPaused = false

    private fun syncUserDoc() {
        if (syncPaused) return
        val user = auth.currentUser ?: return
        if (user.isAnonymous || !::appContext.isInitialized) return
        db.collection("users").document(user.uid).set(
            mapOf(
                "name" to userName(appContext).orEmpty().take(30),
                "groups" to joinedIds.distinct().take(200)
            )
        )
    }

    /** Hesapla giriş yapılınca: hesaptaki gruplar (hâlâ üyeyse) bu telefona gelir, liste birleştirilip kaydedilir. */
    suspend fun onAccountReady(context: Context) {
        if (!::appContext.isInitialized) appContext = context.applicationContext
        val me = auth.currentUser?.uid ?: return
        val doc = runCatching { db.collection("users").document(me).get().await() }.getOrNull()
        if (doc != null && doc.exists()) {
            if (userName(context).isNullOrBlank()) doc.getString("name")?.takeIf { it.isNotBlank() }?.let { setUserName(context, it) }
            @Suppress("UNCHECKED_CAST")
            val saved = (doc.get("groups") as? List<String>).orEmpty()
            saved.filter { it !in joinedIds }.forEach { gid ->
                val stillMember = runCatching {
                    db.collection("groups").document(gid).collection("members").document(me).get().await().exists()
                }.getOrDefault(false)
                if (stillMember) addJoined(gid)
            }
        }
        syncUserDoc()
    }

    /** Hesap değişince/çıkışta: bu telefondaki grup kayıtları kaldırılır (sunucudaki üyelik durur). */
    fun clearLocalGroups() {
        if (!::appContext.isInitialized) return
        syncPaused = true
        try {
            joinedIds.toList().forEach { removeLocal(it) }
            savePending(emptyList())
        } finally {
            syncPaused = false
        }
    }

    /** Görev ekranındaki tüm ayarlar. */
    data class TaskFields(
        val presetId: String?,
        val customName: String?,
        val target: Int,
        val period: TaskPeriod,
        val durationPeriods: Int?,
        val reminderMinutes: Int?
    )

    private fun taskData(f: TaskFields) = hashMapOf<String, Any?>(
        "presetId" to f.presetId,
        "customName" to f.customName,
        "target" to f.target,
        "period" to f.period.name,
        "durationPeriods" to f.durationPeriods,
        "startEpochDay" to LocalDate.now().toEpochDay(),
        "reminderMinutes" to f.reminderMinutes,
        "totalCount" to 0L,
        "createdAt" to FieldValue.serverTimestamp()
    )

    // ---- Grup kur: sadece isim; zikirleri sonra yöneticiler ekler ----
    suspend fun createGroup(context: Context, groupName: String): String {
        val me = ensureSignedIn()
        val myName = userName(context).orEmpty().take(30)
        val code = newUniqueCode()
        val groupRef = db.collection("groups").document()
        db.runBatch { b ->
            b.set(
                groupRef, hashMapOf(
                    "name" to groupName.trim().take(40),
                    "ownerId" to me,
                    "ownerName" to myName,
                    "code" to code,
                    "totalCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            b.set(db.collection("codes").document(code), mapOf("groupId" to groupRef.id))
            b.set(groupRef.collection("members").document(me), memberData(myName))
        }.await()
        addJoined(groupRef.id)
        return groupRef.id
    }

    /** Grubu kuran kişi gruba yeni zikir ekler; herkesin görevlerine düşer. */
    suspend fun addGroupTask(groupId: String, fields: TaskFields) {
        ensureSignedIn()
        db.collection("groups").document(groupId).collection("tasks").document().set(taskData(fields)).await()
    }

    private val legacyKeys = listOf(
        "presetId", "customName", "target", "period", "durationPeriods", "startEpochDay", "reminderMinutes"
    )

    /**
     * Hatim başlatır: toplam sayı şu anki üyelere bölüştürülür (ilk katılanlar artanı alır).
     * [days] hedef süre (gün), null = süresiz.
     */
    suspend fun startHatim(
        groupId: String, presetId: String?, customName: String?, total: Int, days: Int?,
        reminderMinutes: Int?, members: List<GroupMember>
    ) {
        ensureSignedIn()
        val order = members.sortedBy { it.joinedAt }.map { it.uid }
        val data = taskData(TaskFields(presetId, customName, total, TaskPeriod.DAILY, days, reminderMinutes))
        data["hatim"] = true
        data["round"] = 0
        data["shares"] = splitShares(total, order)
        db.collection("groups").document(groupId).collection("tasks").document().set(data).await()
    }

    /**
     * Kalan kısmı (toplam − okunan) şu an gruptaki ve payını henüz bitirmemiş üyelere yeniden böler.
     * Okunmuş olanlar korunur. Herkes bitirmişse (ör. ayrılan biri yüzünden eksik kaldıysa) herkese bölünür.
     */
    suspend fun redistributeHatim(task: GroupTask, members: List<GroupMember>) {
        ensureSignedIn()
        val taskId = task.id ?: return
        var eligible = members.filter { !it.completed(task) }
        if (eligible.isEmpty()) eligible = members
        val order = eligible.sortedBy { it.joinedAt }.map { it.uid }
        val remaining = task.hatimRemaining.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()
        db.collection("groups").document(task.groupId).collection("tasks").document(taskId)
            .update(mapOf("shares" to splitShares(remaining, order), "round" to task.round + 1)).await()
    }

    /** Yönetici payları elle değiştirir (toplam aynı kalmalı). */
    suspend fun setHatimShares(task: GroupTask, shares: Map<String, Int>) {
        ensureSignedIn()
        val taskId = task.id ?: return
        db.collection("groups").document(task.groupId).collection("tasks").document(taskId)
            .update("shares", shares.filterValues { it > 0 }).await()
    }

    /** Zikri gruptan siler; herkesin görevlerinden de kalkar. */
    suspend fun removeGroupTask(groupId: String, task: GroupTask) {
        ensureSignedIn()
        val groupRef = db.collection("groups").document(groupId)
        if (task.id == null) {
            // eski gruplarda zikir grup belgesinin içinde: o alanları sil
            groupRef.update(legacyKeys.associateWith { FieldValue.delete() }).await()
        } else {
            groupRef.collection("tasks").document(task.id).delete().await()
        }
    }

    /** Zikri düzenler (periyot değişmez, geçmiş bozulmasın). */
    suspend fun updateGroupTask(groupId: String, task: GroupTask, f: TaskFields) {
        ensureSignedIn()
        val data = hashMapOf<String, Any?>(
            "presetId" to f.presetId,
            "customName" to f.customName,
            "target" to f.target,
            "durationPeriods" to f.durationPeriods,
            "reminderMinutes" to f.reminderMinutes
        )
        val groupRef = db.collection("groups").document(groupId)
        val ref = if (task.id == null) groupRef else groupRef.collection("tasks").document(task.id)
        ref.update(data).await()
    }

    /**
     * Hesabı ve sunucudaki tüm verileri siler: kurduğu grupları siler, üye olduklarından ayrılır,
     * sonra hesabı kapatır. Telefondaki kişisel görevler (sunucuda değil) kalır.
     */
    suspend fun deleteAccount(context: Context) {
        val me = ensureSignedIn()
        joinedIds.toList().forEach { gid ->
            val ownerId = runCatching {
                db.collection("groups").document(gid).get().await().getString("ownerId")
            }.getOrNull()
            runCatching { if (ownerId == me) deleteGroup(gid) else leaveGroup(gid) }
        }
        runCatching { db.collection("users").document(me).delete().await() }
        auth.currentUser?.delete()?.await()
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
        joinedIds.clear()
        groups.clear()
        groupTasks.clear()
    }

    /**
     * Yönetici bir üyeyi gruptan çıkarır (kurucu çıkarılamaz). Kişi "atılanlar" listesine girer:
     * tekrar katılmak isterse istek gönderir, yönetici onaylarsa girer.
     */
    suspend fun removeMember(groupId: String, uid: String) {
        ensureSignedIn()
        val groupRef = db.collection("groups").document(groupId)
        db.runBatch { b ->
            b.delete(groupRef.collection("members").document(uid))
            b.update(groupRef, mapOf(
                "admins" to FieldValue.arrayRemove(uid),
                "banned" to FieldValue.arrayUnion(uid)
            ))
        }.await()
    }

    /** Yönetici: herkes onayla mı katılsın. */
    suspend fun setApproval(groupId: String, on: Boolean) {
        ensureSignedIn()
        db.collection("groups").document(groupId).update("approval", on).await()
    }

    /** Katılma isteği (atılan biri ya da onaylı grup). */
    data class JoinRequest(val uid: String, val name: String)

    fun listenRequests(groupId: String, onChange: (List<JoinRequest>) -> Unit): ListenerRegistration =
        db.collection("groups").document(groupId).collection("requests").addSnapshotListener { snap, _ ->
            onChange(snap?.documents?.map { JoinRequest(it.id, it.getString("name").orEmpty()) } ?: emptyList())
        }

    /** Yönetici isteği kabul eder: kişi üye olur, atılanlar listesinden çıkar. */
    suspend fun approveRequest(groupId: String, req: JoinRequest) {
        ensureSignedIn()
        val groupRef = db.collection("groups").document(groupId)
        db.runBatch { b ->
            b.set(groupRef.collection("members").document(req.uid), memberData(req.name))
            b.delete(groupRef.collection("requests").document(req.uid))
            b.update(groupRef, "banned", FieldValue.arrayRemove(req.uid))
        }.await()
    }

    suspend fun rejectRequest(groupId: String, req: JoinRequest) {
        ensureSignedIn()
        db.collection("groups").document(groupId).collection("requests").document(req.uid).delete().await()
    }

    // ---- Onay bekleyen katılmalar: kabul edilince grup kendiliğinden eklenir ----
    private val pendingListeners = mutableMapOf<String, ListenerRegistration>()

    private fun pendingIds(): List<String> =
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_PENDING, "")!!.split(",").filter { it.isNotBlank() }

    private fun savePending(ids: List<String>) {
        appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString(KEY_PENDING, ids.distinct().joinToString(",")).apply()
    }

    private fun watchPending(groupId: String) {
        val me = auth.currentUser?.uid ?: return
        if (pendingListeners.containsKey(groupId)) return
        pendingListeners[groupId] = db.collection("groups").document(groupId).collection("members").document(me)
            .addSnapshotListener { snap, err ->
                if (err == null && snap != null && snap.exists()) {
                    pendingListeners.remove(groupId)?.remove()
                    savePending(pendingIds() - groupId)
                    addJoined(groupId)
                }
            }
    }

    /** Yönetici grubun adını değiştirir (grup kapanmadan). */
    suspend fun renameGroup(groupId: String, name: String) {
        ensureSignedIn()
        db.collection("groups").document(groupId).update("name", name.trim()).await()
    }

    /** Kurucu ya da bir yönetici, bir üyeyi yönetici yapar ya da yöneticiliğini alır. */
    suspend fun setAdmin(groupId: String, uid: String, admin: Boolean) {
        ensureSignedIn()
        db.collection("groups").document(groupId)
            .update("admins", if (admin) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)).await()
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
        "done" to emptyMap<String, Int>()
    )

    // ---- Koda katıl ----
    sealed interface JoinResult {
        data class Joined(val groupId: String) : JoinResult
        data object NotFound : JoinResult
        data object AlreadyMember : JoinResult
        /** Yönetici onayı gerekiyor; istek gönderildi. */
        data object Requested : JoinResult
    }

    suspend fun joinByCode(context: Context, rawCode: String): JoinResult {
        val me = ensureSignedIn()
        val code = rawCode.trim().uppercase()
        val groupId = db.collection("codes").document(code).get().await().getString("groupId")
            ?: return JoinResult.NotFound
        if (groupId in joinedIds) return JoinResult.AlreadyMember
        val groupSnap = db.collection("groups").document(groupId).get().await()
        if (!groupSnap.exists()) return JoinResult.NotFound
        val info = groupSnap.toGroupInfo()
        val myName = userName(context).orEmpty().take(30)
        if (me in info.banned || info.approval) {
            // Atılmış ya da grup onaylı: yöneticiye katılma isteği gider
            db.collection("groups").document(groupId).collection("requests").document(me)
                .set(mapOf("name" to myName, "createdAt" to FieldValue.serverTimestamp())).await()
            savePending(pendingIds() + groupId)
            watchPending(groupId)
            return JoinResult.Requested
        }
        db.collection("groups").document(groupId).collection("members").document(me)
            .set(memberData(myName)).await()
        addJoined(groupId)
        return JoinResult.Joined(groupId)
    }

    // ---- Ayrıl / sil ----
    suspend fun leaveGroup(groupId: String) {
        val me = ensureSignedIn()
        runCatching {
            db.collection("groups").document(groupId).collection("members").document(me).delete().await()
        }
        removeLocal(groupId)
    }

    suspend fun deleteGroup(groupId: String) {
        ensureSignedIn()
        val groupRef = db.collection("groups").document(groupId)
        val tasks = groupRef.collection("tasks").get().await()
        val members = groupRef.collection("members").get().await()
        val requests = runCatching { groupRef.collection("requests").get().await().documents }.getOrDefault(emptyList())
        db.runBatch { b ->
            tasks.documents.forEach { b.delete(it.reference) }
            members.documents.forEach { b.delete(it.reference) }
            requests.forEach { b.delete(it.reference) }
            b.delete(groupRef)
        }.await()
        removeLocal(groupId)
    }

    private fun removeLocal(groupId: String) {
        listeners.remove(groupId)?.forEach { it.remove() }
        joinedIds.remove(groupId)
        saveJoined()
        groups.remove(groupId)
        groupTasks.remove(groupId)
        TaskRepository.listByGroup(appContext, groupId).forEach { TaskRepository.delete(appContext, it.id) }
    }

    // ---- Canlı dinleme + telefondaki görevlerle eşitleme ----
    private val subTasks = mutableMapOf<String, List<GroupTask>>()

    private fun startListening(groupId: String) {
        if (listeners.containsKey(groupId)) return
        val ref = db.collection("groups").document(groupId)
        val groupReg = ref.addSnapshotListener { snap, err ->
            if (err != null || snap == null) return@addSnapshotListener
            if (!snap.exists()) {
                // Grup silinmiş (sunucudan gelen kesin bilgiyse)
                if (!snap.metadata.isFromCache) removeLocal(groupId)
                return@addSnapshotListener
            }
            groups[groupId] = snap.toGroupInfo()
            publish(groupId)
        }
        val tasksReg = ref.collection("tasks").addSnapshotListener { snap, err ->
            if (err != null || snap == null) return@addSnapshotListener
            subTasks[groupId] = snap.documents.mapNotNull { it.toGroupTask(groupId) }
                .sortedBy { it.startEpochDay }
            publish(groupId)
        }
        // Kendi üyelik kaydım: gruptan çıkarıldıysam grup ve görevleri telefonumdan kalksın
        val me = auth.currentUser?.uid
        val selfReg = if (me != null) ref.collection("members").document(me).addSnapshotListener { snap, err ->
            if (err == null && snap != null && !snap.exists() && !snap.metadata.isFromCache) removeLocal(groupId)
        } else null
        listeners[groupId] = listOfNotNull(groupReg, tasksReg, selfReg)
    }

    private fun publish(groupId: String) {
        val info = groups[groupId] ?: return
        val list = listOfNotNull(info.legacyTask) + (subTasks[groupId] ?: emptyList())
        groupTasks[groupId] = list
        reconcile(groupId, list)
        if (::appContext.isInitialized) notifyFinishedHatims(list)
    }

    /** Gruptaki her zikir telefonda bir görev olsun; eklenen eklenir, silinen silinir, değişen güncellenir. */
    private fun reconcile(groupId: String, list: List<GroupTask>) {
        if (!::appContext.isInitialized) return
        val ctx = appContext
        val me = auth.currentUser?.uid
        list.forEach { gt ->
            val local = TaskRepository.findByGroupTask(ctx, groupId, gt.id)
            if (gt.hatim) {
                reconcileHatim(gt, local, me)
                return@forEach
            }
            if (local == null) {
                TaskRepository.create(
                    ctx, gt.presetId, gt.customName, gt.target, gt.period, gt.durationPeriods,
                    gt.reminderMinutes ?: (21 * 60), groupId = groupId,
                    startEpochDay = gt.startEpochDay, groupTaskId = gt.id
                )
            } else {
                val updated = local.copy(
                    presetId = gt.presetId, customName = gt.customName, target = gt.target,
                    durationPeriods = gt.durationPeriods, startEpochDay = gt.startEpochDay
                )
                if (updated != local) TaskRepository.update(ctx, updated)
            }
        }
        val wanted = list.map { it.id }.toSet()
        TaskRepository.listByGroup(ctx, groupId)
            .filter { it.groupTaskId !in wanted }
            .forEach { TaskRepository.delete(ctx, it.id) }
    }

    /** Hatim görevi: telefondaki hedef = bu tur başındaki okunan + benim payım. */
    private fun reconcileHatim(gt: GroupTask, local: DhikrTask?, me: String?) {
        val ctx = appContext
        val share = me?.let { gt.shares[it] }
        if (local == null) {
            if (share == null || share <= 0) return // pay düşmediyse (sonradan katıldı) görev yok
            TaskRepository.create(
                ctx, gt.presetId, gt.customName, share, TaskPeriod.DAILY, gt.durationPeriods,
                gt.reminderMinutes ?: (21 * 60), groupId = gt.groupId,
                startEpochDay = gt.startEpochDay, groupTaskId = gt.id, hatim = true, hatimRound = gt.round
            )
            return
        }
        val base = if (local.hatimRound != gt.round) local.currentCount() else local.hatimBase
        if (share == null && base == 0) {
            TaskRepository.delete(ctx, local.id)
            return
        }
        val updated = local.copy(
            presetId = gt.presetId, customName = gt.customName, target = (base + (share ?: 0)).coerceAtLeast(1),
            durationPeriods = gt.durationPeriods, startEpochDay = gt.startEpochDay,
            hatim = true, hatimRound = gt.round, hatimBase = base, period = TaskPeriod.DAILY
        )
        if (updated != local) TaskRepository.update(ctx, updated)
    }

    /** Hatim bittiğinde bir kere "Hatim tamamlandı" bildirimi. */
    private fun notifyFinishedHatims(list: List<GroupTask>) {
        val prefs = appContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        list.filter { it.hatimFinished && it.id != null }.forEach { gt ->
            val key = "hatim_done_${gt.groupId}_${gt.id}"
            if (!prefs.getBoolean(key, false)) {
                prefs.edit().putBoolean(key, true).apply()
                ReminderScheduler.showHatimFinished(appContext, gt.asTask(), groups[gt.groupId]?.name.orEmpty())
            }
        }
    }

    fun listenMembers(groupId: String, onChange: (List<GroupMember>) -> Unit): ListenerRegistration =
        db.collection("groups").document(groupId).collection("members").addSnapshotListener { snap, _ ->
            onChange(
                snap?.documents?.map { d ->
                    @Suppress("UNCHECKED_CAST")
                    val doneMap = (d.get("done") as? Map<String, Any?>).orEmpty()
                        .mapNotNull { (k, v) -> (v as? Number)?.let { k to it.toInt() } }.toMap().toMutableMap()
                    // eski tek zikirli gruplar
                    d.getLong("donePeriod")?.let { if (it >= 0) doneMap.putIfAbsent("main", it.toInt()) }
                    GroupMember(
                        d.id, d.getString("name").orEmpty(), doneMap,
                        d.getTimestamp("joinedAt")?.toDate()?.time ?: Long.MAX_VALUE
                    )
                }?.sortedBy { it.name.lowercase() } ?: emptyList()
            )
        }

    private fun DocumentSnapshot.toGroupInfo(): GroupInfo {
        val legacy = if (contains("target")) GroupTask(
            groupId = id, id = null,
            presetId = getString("presetId"), customName = getString("customName"),
            target = (getLong("target") ?: 1L).toInt(),
            period = runCatching { TaskPeriod.valueOf(getString("period") ?: "DAILY") }.getOrDefault(TaskPeriod.DAILY),
            durationPeriods = getLong("durationPeriods")?.toInt(),
            startEpochDay = getLong("startEpochDay") ?: LocalDate.now().toEpochDay(),
            reminderMinutes = getLong("reminderMinutes")?.toInt(),
            totalCount = getLong("totalCount") ?: 0L
        ) else null
        return GroupInfo(
            id = id,
            name = getString("name").orEmpty(),
            ownerId = getString("ownerId").orEmpty(),
            ownerName = getString("ownerName").orEmpty(),
            code = getString("code").orEmpty(),
            legacyTask = legacy,
            admins = (get("admins") as? List<*>)?.filterIsInstance<String>().orEmpty(),
            banned = (get("banned") as? List<*>)?.filterIsInstance<String>().orEmpty(),
            approval = getBoolean("approval") == true
        )
    }

    private fun DocumentSnapshot.toGroupTask(groupId: String): GroupTask? = runCatching {
        GroupTask(
            groupId = groupId, id = id,
            presetId = getString("presetId"), customName = getString("customName"),
            target = (getLong("target") ?: 1L).toInt(),
            period = TaskPeriod.valueOf(getString("period") ?: "DAILY"),
            durationPeriods = getLong("durationPeriods")?.toInt(),
            startEpochDay = getLong("startEpochDay") ?: LocalDate.now().toEpochDay(),
            reminderMinutes = getLong("reminderMinutes")?.toInt(),
            totalCount = getLong("totalCount") ?: 0L,
            hatim = getBoolean("hatim") == true,
            shares = (get("shares") as? Map<*, *>).orEmpty()
                .mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? Number)?.let { key to it.toInt() } } }.toMap(),
            round = (getLong("round") ?: 0L).toInt()
        )
    }.getOrNull()

    // ---- Sayaçtan gelen ilerleme ----
    private val pendingDelta = mutableMapOf<String, Long>() // "grup|zikir" -> adet
    private val flushJobs = mutableMapOf<String, Job>()
    private val sentDone = mutableSetOf<String>()

    /**
     * Grup görevinde her basışta çağrılır. Artışlar biriktirilip 3 sn sonra tek yazımla
     * o zikrin grup toplamına eklenir. Hedef dolunca "tamamladı" işaretlenir.
     */
    fun onLocalProgress(groupId: String, groupTaskId: String?, delta: Int, completedPeriod: Int?) {
        if (!::appContext.isInitialized) return
        val key = "$groupId|${groupTaskId ?: ""}"
        if (delta < 0) {
            // geri alma: henüz gönderilmemiş artıştan düş
            pendingDelta[key]?.let { pendingDelta[key] = (it + delta).coerceAtLeast(0L) }
        }
        if (delta > 0) {
            pendingDelta[key] = (pendingDelta[key] ?: 0L) + delta
            flushJobs[key]?.cancel()
            flushJobs[key] = scope.launch {
                delay(3000)
                // Yazım başladıktan sonra yeni basışlar onu iptal etmesin (iptal edilirse sayı iki kez gidebiliyordu)
                withContext(NonCancellable) { flush(key) }
            }
        }
        if (completedPeriod != null && sentDone.add("$key:$completedPeriod")) {
            scope.launch {
                runCatching {
                    val me = ensureSignedIn()
                    val memberRef = db.collection("groups").document(groupId).collection("members").document(me)
                    if (groupTaskId == null) {
                        memberRef.update("donePeriod", completedPeriod, "done.main", completedPeriod).await()
                    } else {
                        memberRef.update("done.$groupTaskId", completedPeriod).await()
                    }
                }
            }
        }
    }

    private suspend fun flush(key: String) {
        val total = pendingDelta.remove(key) ?: return
        // Kural gereği tek yazımda en fazla MAX_INCREMENT; fazlası sonraki yazıma kalır
        val amount = total.coerceAtMost(MAX_INCREMENT)
        if (total > amount) {
            pendingDelta[key] = (pendingDelta[key] ?: 0L) + (total - amount)
            scope.launch { delay(500); flush(key) }
        }
        val (groupId, taskId) = key.split("|", limit = 2)
        runCatching {
            ensureSignedIn()
            val ref = if (taskId.isEmpty()) db.collection("groups").document(groupId)
            else db.collection("groups").document(groupId).collection("tasks").document(taskId)
            ref.update("totalCount", FieldValue.increment(amount)).await()
        }.onFailure { e ->
            if (e is kotlinx.coroutines.CancellationException) throw e
            pendingDelta[key] = (pendingDelta[key] ?: 0L) + amount
        }
    }

    /** Uygulama arka plana geçerken bekleyenleri hemen gönder. */
    fun flushAll() {
        pendingDelta.keys.toList().forEach { key ->
            flushJobs[key]?.cancel()
            scope.launch { withContext(NonCancellable) { flush(key) } }
        }
    }
}
