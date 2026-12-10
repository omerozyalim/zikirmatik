package com.example.counter.group

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import com.example.counter.cloud.FbAuth
import com.example.counter.cloud.Fs
import com.example.counter.cloud.FsDoc
import com.example.counter.cloud.FsHandle
import com.example.counter.cloud.FsOp
import com.example.counter.cloud.FsValue
import com.example.counter.cloud.notifyHatimFinished
import com.example.counter.platform.Prefs
import com.example.counter.platform.today
import com.example.counter.tasks.DhikrTask
import com.example.counter.tasks.TaskPeriod
import com.example.counter.tasks.TaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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

    fun currentPeriod(): Int = if (hatim) round else asTask().periodIndex()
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
 * Gruplar: Firebase Firestore (Android ve iPhone'da aynı kod, [Fs] katmanı üzerinden).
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
    private const val ID_CHARS = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var ready = false

    /** Ekranların izlediği canlı veriler. */
    val groups = mutableStateMapOf<String, GroupInfo>()
    val groupTasks = mutableStateMapOf<String, List<GroupTask>>()
    val joinedIds = mutableStateListOf<String>()
    private val listeners = mutableMapOf<String, List<FsHandle>>()

    fun init() {
        ready = true
        joinedIds.clear(); joinedIds.addAll(joinedGroupIds())
        scope.launch {
            runCatching { ensureSignedIn() }
            joinedIds.toList().forEach { startListening(it) }
            pendingIds().forEach { watchPending(it) }
        }
    }

    // ---- Kullanıcı ----
    fun userName(): String? = Prefs.getString(PREFS, KEY_NAME)

    fun setUserName(name: String) {
        Prefs.putString(PREFS, KEY_NAME, name.trim())
        syncUserDoc()
    }

    /** Adı değiştirir; üye olunan gruplardaki görünen ad da güncellenir. */
    suspend fun renameUser(name: String) {
        setUserName(name)
        val me = FbAuth.uid ?: return
        joinedIds.toList().forEach { gid ->
            runCatching { Fs.update("groups/$gid/members/$me", mapOf("name" to name.trim())) }
        }
    }

    val uid: String? get() = FbAuth.uid

    suspend fun ensureSignedIn(): String = FbAuth.ensureSignedIn()

    private fun joinedGroupIds(): List<String> =
        (Prefs.getString(PREFS, KEY_GROUPS) ?: "").split(",").filter { it.isNotBlank() }

    private fun addJoined(id: String) {
        if (id !in joinedIds) joinedIds.add(id)
        saveJoined()
        startListening(id)
    }

    private fun saveJoined() {
        Prefs.putString(PREFS, KEY_GROUPS, joinedIds.distinct().joinToString(","))
        syncUserDoc()
    }

    // ---- Hesap (Google / Apple / e-posta) ----
    /** Hesaplı kullanıcının adı ve grup listesi sunucuda da durur; telefon değişince geri gelir. Misafirde yazılmaz. */
    /** Telefondaki kayıtlar silinirken hesaptaki liste boşaltılmasın. */
    private var syncPaused = false

    private fun syncUserDoc() {
        if (syncPaused || !ready) return
        val me = FbAuth.uid ?: return
        if (FbAuth.isAnonymous) return
        val data = mapOf(
            "name" to userName().orEmpty().take(30),
            "groups" to joinedIds.distinct().take(200)
        )
        scope.launch { runCatching { Fs.set("users/$me", data) } }
    }

    /** Hesapla giriş yapılınca: hesaptaki gruplar (hâlâ üyeyse) bu telefona gelir, liste birleştirilip kaydedilir. */
    suspend fun onAccountReady() {
        if (!ready) return
        val me = FbAuth.uid ?: return
        val doc = runCatching { Fs.get("users/$me") }.getOrNull()
        if (doc != null && doc.exists) {
            if (userName().isNullOrBlank()) doc.string("name")?.takeIf { it.isNotBlank() }?.let { setUserName(it) }
            val saved = doc.list("groups")?.filterIsInstance<String>().orEmpty()
            saved.filter { it !in joinedIds }.forEach { gid ->
                val stillMember = runCatching { Fs.get("groups/$gid/members/$me").exists }.getOrDefault(false)
                if (stillMember) addJoined(gid)
            }
        }
        syncUserDoc()
    }

    /** Hesap değişince/çıkışta: bu telefondaki grup kayıtları kaldırılır (sunucudaki üyelik durur). */
    fun clearLocalGroups() {
        if (!ready) return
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
        "startEpochDay" to today().toEpochDays().toLong(),
        "reminderMinutes" to f.reminderMinutes,
        "totalCount" to 0L,
        "createdAt" to FsValue.serverTimestamp()
    )

    private fun newId(): String = (1..20).map { ID_CHARS.random() }.joinToString("")

    // ---- Grup kur: sadece isim; zikirleri sonra yöneticiler ekler ----
    suspend fun createGroup(groupName: String): String {
        val me = ensureSignedIn()
        val myName = userName().orEmpty().take(30)
        val code = newUniqueCode()
        val groupId = newId()
        val groupPath = "groups/$groupId"
        Fs.batch(
            listOf(
                FsOp.Set(
                    groupPath, hashMapOf(
                        "name" to groupName.trim().take(40),
                        "ownerId" to me,
                        "ownerName" to myName,
                        "code" to code,
                        "totalCount" to 0L,
                        "createdAt" to FsValue.serverTimestamp()
                    )
                ),
                FsOp.Set("codes/$code", mapOf("groupId" to groupId)),
                FsOp.Set("$groupPath/members/$me", memberData(myName))
            )
        )
        addJoined(groupId)
        return groupId
    }

    /** Grubu kuran kişi gruba yeni zikir ekler; herkesin görevlerine düşer. */
    suspend fun addGroupTask(groupId: String, fields: TaskFields) {
        ensureSignedIn()
        Fs.set("groups/$groupId/tasks/${newId()}", taskData(fields))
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
        Fs.set("groups/$groupId/tasks/${newId()}", data)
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
        Fs.update(
            "groups/${task.groupId}/tasks/$taskId",
            mapOf("shares" to splitShares(remaining, order), "round" to task.round + 1)
        )
    }

    /** Yönetici payları elle değiştirir (toplam aynı kalmalı). */
    suspend fun setHatimShares(task: GroupTask, shares: Map<String, Int>) {
        ensureSignedIn()
        val taskId = task.id ?: return
        Fs.update("groups/${task.groupId}/tasks/$taskId", mapOf("shares" to shares.filterValues { it > 0 }))
    }

    /** Zikri gruptan siler; herkesin görevlerinden de kalkar. */
    suspend fun removeGroupTask(groupId: String, task: GroupTask) {
        ensureSignedIn()
        if (task.id == null) {
            // eski gruplarda zikir grup belgesinin içinde: o alanları sil
            Fs.update("groups/$groupId", legacyKeys.associateWith { FsValue.delete() })
        } else {
            Fs.delete("groups/$groupId/tasks/${task.id}")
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
        val path = if (task.id == null) "groups/$groupId" else "groups/$groupId/tasks/${task.id}"
        Fs.update(path, data)
    }

    /**
     * Hesabı ve sunucudaki tüm verileri siler: kurduğu grupları siler, üye olduklarından ayrılır,
     * sonra hesabı kapatır. Telefondaki kişisel görevler (sunucuda değil) kalır.
     */
    suspend fun deleteAccount() {
        val me = ensureSignedIn()
        joinedIds.toList().forEach { gid ->
            val ownerId = runCatching { Fs.get("groups/$gid").string("ownerId") }.getOrNull()
            runCatching { if (ownerId == me) deleteGroup(gid) else leaveGroup(gid) }
        }
        runCatching { Fs.delete("users/$me") }
        FbAuth.deleteUser()
        Prefs.clear(PREFS)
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
        Fs.batch(
            listOf(
                FsOp.Delete("groups/$groupId/members/$uid"),
                FsOp.Update(
                    "groups/$groupId", mapOf(
                        "admins" to FsValue.arrayRemove(uid),
                        "banned" to FsValue.arrayUnion(uid)
                    )
                )
            )
        )
    }

    /** Yönetici: herkes onayla mı katılsın. */
    suspend fun setApproval(groupId: String, on: Boolean) {
        ensureSignedIn()
        Fs.update("groups/$groupId", mapOf("approval" to on))
    }

    /** Katılma isteği (atılan biri ya da onaylı grup). */
    data class JoinRequest(val uid: String, val name: String)

    fun listenRequests(groupId: String, onChange: (List<JoinRequest>) -> Unit): FsHandle =
        Fs.listenCollection("groups/$groupId/requests") { docs ->
            onChange(docs.map { JoinRequest(it.id, it.string("name").orEmpty()) })
        }

    /** Yönetici isteği kabul eder: kişi üye olur, atılanlar listesinden çıkar. */
    suspend fun approveRequest(groupId: String, req: JoinRequest) {
        ensureSignedIn()
        Fs.batch(
            listOf(
                FsOp.Set("groups/$groupId/members/${req.uid}", memberData(req.name)),
                FsOp.Delete("groups/$groupId/requests/${req.uid}"),
                FsOp.Update("groups/$groupId", mapOf("banned" to FsValue.arrayRemove(req.uid)))
            )
        )
    }

    suspend fun rejectRequest(groupId: String, req: JoinRequest) {
        ensureSignedIn()
        Fs.delete("groups/$groupId/requests/${req.uid}")
    }

    // ---- Onay bekleyen katılmalar: kabul edilince grup kendiliğinden eklenir ----
    private val pendingListeners = mutableMapOf<String, FsHandle>()

    private fun pendingIds(): List<String> =
        (Prefs.getString(PREFS, KEY_PENDING) ?: "").split(",").filter { it.isNotBlank() }

    private fun savePending(ids: List<String>) {
        Prefs.putString(PREFS, KEY_PENDING, ids.distinct().joinToString(","))
    }

    private fun watchPending(groupId: String) {
        val me = FbAuth.uid ?: return
        if (pendingListeners.containsKey(groupId)) return
        pendingListeners[groupId] = Fs.listenDoc("groups/$groupId/members/$me") { snap ->
            if (snap.exists) {
                pendingListeners.remove(groupId)?.remove()
                savePending(pendingIds() - groupId)
                addJoined(groupId)
            }
        }
    }

    /** Yönetici grubun adını değiştirir (grup kapanmadan). */
    suspend fun renameGroup(groupId: String, name: String) {
        ensureSignedIn()
        Fs.update("groups/$groupId", mapOf("name" to name.trim()))
    }

    /** Kurucu ya da bir yönetici, bir üyeyi yönetici yapar ya da yöneticiliğini alır. */
    suspend fun setAdmin(groupId: String, uid: String, admin: Boolean) {
        ensureSignedIn()
        Fs.update(
            "groups/$groupId",
            mapOf("admins" to if (admin) FsValue.arrayUnion(uid) else FsValue.arrayRemove(uid))
        )
    }

    private suspend fun newUniqueCode(): String {
        repeat(10) {
            val code = (1..6).map { CODE_CHARS.random() }.joinToString("")
            if (!Fs.get("codes/$code").exists) return code
        }
        error("Kod üretilemedi")
    }

    private fun memberData(name: String) = hashMapOf<String, Any?>(
        "name" to name,
        "joinedAt" to FsValue.serverTimestamp(),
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

    suspend fun joinByCode(rawCode: String): JoinResult {
        val me = ensureSignedIn()
        val code = rawCode.trim().uppercase()
        val groupId = Fs.get("codes/$code").string("groupId") ?: return JoinResult.NotFound
        if (groupId in joinedIds) return JoinResult.AlreadyMember
        val groupSnap = Fs.get("groups/$groupId")
        if (!groupSnap.exists) return JoinResult.NotFound
        val info = groupSnap.toGroupInfo()
        val myName = userName().orEmpty().take(30)
        if (me in info.banned || info.approval) {
            // Atılmış ya da grup onaylı: yöneticiye katılma isteği gider
            Fs.set(
                "groups/$groupId/requests/$me",
                mapOf("name" to myName, "createdAt" to FsValue.serverTimestamp())
            )
            savePending(pendingIds() + groupId)
            watchPending(groupId)
            return JoinResult.Requested
        }
        Fs.set("groups/$groupId/members/$me", memberData(myName))
        addJoined(groupId)
        return JoinResult.Joined(groupId)
    }

    // ---- Ayrıl / sil ----
    suspend fun leaveGroup(groupId: String) {
        val me = ensureSignedIn()
        runCatching { Fs.delete("groups/$groupId/members/$me") }
        removeLocal(groupId)
    }

    suspend fun deleteGroup(groupId: String) {
        ensureSignedIn()
        val groupPath = "groups/$groupId"
        val tasks = Fs.list("$groupPath/tasks")
        val members = Fs.list("$groupPath/members")
        val requests = runCatching { Fs.list("$groupPath/requests") }.getOrDefault(emptyList())
        val ops = mutableListOf<FsOp>()
        tasks.forEach { ops.add(FsOp.Delete("$groupPath/tasks/${it.id}")) }
        members.forEach { ops.add(FsOp.Delete("$groupPath/members/${it.id}")) }
        requests.forEach { ops.add(FsOp.Delete("$groupPath/requests/${it.id}")) }
        ops.add(FsOp.Delete(groupPath))
        Fs.batch(ops)
        removeLocal(groupId)
    }

    private fun removeLocal(groupId: String) {
        listeners.remove(groupId)?.forEach { it.remove() }
        joinedIds.remove(groupId)
        saveJoined()
        groups.remove(groupId)
        groupTasks.remove(groupId)
        TaskRepository.listByGroup(groupId).forEach { TaskRepository.delete(it.id) }
    }

    // ---- Canlı dinleme + telefondaki görevlerle eşitleme ----
    private val subTasks = mutableMapOf<String, List<GroupTask>>()

    private fun startListening(groupId: String) {
        if (listeners.containsKey(groupId)) return
        val path = "groups/$groupId"
        val groupReg = Fs.listenDoc(path) { snap ->
            if (!snap.exists) {
                // Grup silinmiş (sunucudan gelen kesin bilgiyse)
                if (!snap.fromCache) removeLocal(groupId)
                return@listenDoc
            }
            groups[groupId] = snap.toGroupInfo()
            publish(groupId)
        }
        val tasksReg = Fs.listenCollection("$path/tasks") { docs ->
            subTasks[groupId] = docs.mapNotNull { it.toGroupTask(groupId) }.sortedBy { it.startEpochDay }
            publish(groupId)
        }
        // Kendi üyelik kaydım: gruptan çıkarıldıysam grup ve görevleri telefonumdan kalksın
        val me = FbAuth.uid
        val selfReg = if (me != null) Fs.listenDoc("$path/members/$me") { snap ->
            if (!snap.exists && !snap.fromCache) removeLocal(groupId)
        } else null
        listeners[groupId] = listOfNotNull(groupReg, tasksReg, selfReg)
    }

    private fun publish(groupId: String) {
        val info = groups[groupId] ?: return
        val list = listOfNotNull(info.legacyTask) + (subTasks[groupId] ?: emptyList())
        groupTasks[groupId] = list
        reconcile(groupId, list)
        if (ready) notifyFinishedHatims(list)
    }

    /** Gruptaki her zikir telefonda bir görev olsun; eklenen eklenir, silinen silinir, değişen güncellenir. */
    private fun reconcile(groupId: String, list: List<GroupTask>) {
        if (!ready) return
        val me = FbAuth.uid
        list.forEach { gt ->
            val local = TaskRepository.findByGroupTask(groupId, gt.id)
            if (gt.hatim) {
                reconcileHatim(gt, local, me)
                return@forEach
            }
            if (local == null) {
                TaskRepository.create(gt.presetId, gt.customName, gt.target, gt.period, gt.durationPeriods,
                    gt.reminderMinutes ?: (21 * 60), groupId = groupId,
                    startEpochDay = gt.startEpochDay, groupTaskId = gt.id
                )
            } else {
                val updated = local.copy(
                    presetId = gt.presetId, customName = gt.customName, target = gt.target,
                    durationPeriods = gt.durationPeriods, startEpochDay = gt.startEpochDay
                )
                if (updated != local) TaskRepository.update(updated)
            }
        }
        val wanted = list.map { it.id }.toSet()
        TaskRepository.listByGroup(groupId)
            .filter { it.groupTaskId !in wanted }
            .forEach { TaskRepository.delete(it.id) }
    }

    /** Hatim görevi: telefondaki hedef = bu tur başındaki okunan + benim payım. */
    private fun reconcileHatim(gt: GroupTask, local: DhikrTask?, me: String?) {
        val share = me?.let { gt.shares[it] }
        if (local == null) {
            if (share == null || share <= 0) return // pay düşmediyse (sonradan katıldı) görev yok
            TaskRepository.create(gt.presetId, gt.customName, share, TaskPeriod.DAILY, gt.durationPeriods,
                gt.reminderMinutes ?: (21 * 60), groupId = gt.groupId,
                startEpochDay = gt.startEpochDay, groupTaskId = gt.id, hatim = true, hatimRound = gt.round
            )
            return
        }
        val base = if (local.hatimRound != gt.round) local.currentCount() else local.hatimBase
        if (share == null && base == 0) {
            TaskRepository.delete(local.id)
            return
        }
        val updated = local.copy(
            presetId = gt.presetId, customName = gt.customName, target = (base + (share ?: 0)).coerceAtLeast(1),
            durationPeriods = gt.durationPeriods, startEpochDay = gt.startEpochDay,
            hatim = true, hatimRound = gt.round, hatimBase = base, period = TaskPeriod.DAILY
        )
        if (updated != local) TaskRepository.update(updated)
    }

    /** Hatim bittiğinde bir kere "Hatim tamamlandı" bildirimi. */
    private fun notifyFinishedHatims(list: List<GroupTask>) {
        list.filter { it.hatimFinished && it.id != null }.forEach { gt ->
            val key = "hatim_done_${gt.groupId}_${gt.id}"
            if (!Prefs.getBoolean(PREFS, key, false)) {
                Prefs.putBoolean(PREFS, key, true)
                notifyHatimFinished(gt.asTask(), groups[gt.groupId]?.name.orEmpty())
            }
        }
    }

    fun listenMembers(groupId: String, onChange: (List<GroupMember>) -> Unit): FsHandle =
        Fs.listenCollection("groups/$groupId/members") { docs ->
            onChange(
                docs.map { d ->
                    val doneMap = d.map("done").orEmpty()
                        .mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? Number)?.let { key to it.toInt() } } }
                        .toMap().toMutableMap()
                    // eski tek zikirli gruplar
                    val legacyDone = d.long("donePeriod")
                    if (legacyDone != null && legacyDone >= 0 && !doneMap.containsKey("main")) doneMap["main"] = legacyDone.toInt()
                    GroupMember(d.id, d.string("name").orEmpty(), doneMap, d.long("joinedAt") ?: Long.MAX_VALUE)
                }.sortedBy { it.name.lowercase() }
            )
        }

    private fun FsDoc.toGroupInfo(): GroupInfo {
        val legacy = if (has("target")) GroupTask(
            groupId = id, id = null,
            presetId = string("presetId"), customName = string("customName"),
            target = (long("target") ?: 1L).toInt(),
            period = runCatching { TaskPeriod.valueOf(string("period") ?: "DAILY") }.getOrDefault(TaskPeriod.DAILY),
            durationPeriods = long("durationPeriods")?.toInt(),
            startEpochDay = long("startEpochDay") ?: today().toEpochDays().toLong(),
            reminderMinutes = long("reminderMinutes")?.toInt(),
            totalCount = long("totalCount") ?: 0L
        ) else null
        return GroupInfo(
            id = id,
            name = string("name").orEmpty(),
            ownerId = string("ownerId").orEmpty(),
            ownerName = string("ownerName").orEmpty(),
            code = string("code").orEmpty(),
            legacyTask = legacy,
            admins = list("admins")?.filterIsInstance<String>().orEmpty(),
            banned = list("banned")?.filterIsInstance<String>().orEmpty(),
            approval = bool("approval") == true
        )
    }

    private fun FsDoc.toGroupTask(groupId: String): GroupTask? = runCatching {
        GroupTask(
            groupId = groupId, id = id,
            presetId = string("presetId"), customName = string("customName"),
            target = (long("target") ?: 1L).toInt(),
            period = TaskPeriod.valueOf(string("period") ?: "DAILY"),
            durationPeriods = long("durationPeriods")?.toInt(),
            startEpochDay = long("startEpochDay") ?: today().toEpochDays().toLong(),
            reminderMinutes = long("reminderMinutes")?.toInt(),
            totalCount = long("totalCount") ?: 0L,
            hatim = bool("hatim") == true,
            shares = map("shares").orEmpty()
                .mapNotNull { (k, v) -> (k as? String)?.let { key -> (v as? Number)?.let { key to it.toInt() } } }.toMap(),
            round = (long("round") ?: 0L).toInt()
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
        if (!ready) return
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
                    val memberPath = "groups/$groupId/members/$me"
                    if (groupTaskId == null) {
                        Fs.update(memberPath, mapOf("donePeriod" to completedPeriod, "done.main" to completedPeriod))
                    } else {
                        Fs.update(memberPath, mapOf("done.$groupTaskId" to completedPeriod))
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
        val parts = key.split("|", limit = 2)
        val groupId = parts[0]
        val taskId = parts.getOrElse(1) { "" }
        runCatching {
            ensureSignedIn()
            val path = if (taskId.isEmpty()) "groups/$groupId" else "groups/$groupId/tasks/$taskId"
            Fs.update(path, mapOf("totalCount" to FsValue.increment(amount)))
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
