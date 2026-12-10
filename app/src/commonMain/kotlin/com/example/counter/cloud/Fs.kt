package com.example.counter.cloud

/**
 * Firestore ve hesap için platformdan bağımsız ince katman.
 * Android: Firebase Android SDK. iPhone: Swift tarafındaki köprü (FirebaseBridge) üzerinden Firebase iOS SDK.
 * Yollar "groups/ID/members/UID" biçimindedir. Zaman damgaları [FsDoc.data] içinde Long (ms) gelir.
 */
class FsDoc(val id: String, val exists: Boolean, val fromCache: Boolean, val data: Map<String, Any?>) {
    fun string(key: String): String? = data[key] as? String
    fun long(key: String): Long? = (data[key] as? Number)?.toLong()
    fun bool(key: String): Boolean? = data[key] as? Boolean
    fun list(key: String): List<*>? = data[key] as? List<*>
    fun map(key: String): Map<*, *>? = data[key] as? Map<*, *>
    fun has(key: String): Boolean = data.containsKey(key)
}

/** Yazılan verinin içinde kullanılabilen özel değerler. */
object FsValue {
    class ServerTimestamp
    class Increment(val amount: Long)
    class ArrayUnion(val items: List<Any?>)
    class ArrayRemove(val items: List<Any?>)
    class DeleteField

    fun serverTimestamp() = ServerTimestamp()
    fun increment(amount: Long) = Increment(amount)
    fun arrayUnion(vararg items: Any?) = ArrayUnion(items.toList())
    fun arrayRemove(vararg items: Any?) = ArrayRemove(items.toList())
    fun delete() = DeleteField()
}

sealed interface FsOp {
    class Set(val path: String, val data: Map<String, Any?>) : FsOp
    class Update(val path: String, val data: Map<String, Any?>) : FsOp
    class Delete(val path: String) : FsOp
}

interface FsHandle {
    fun remove()
}

expect object Fs {
    suspend fun get(path: String): FsDoc
    suspend fun list(path: String): List<FsDoc>
    suspend fun set(path: String, data: Map<String, Any?>)
    /** Anahtarlar alan yoludur: "done.abc" iç içe alanı günceller. */
    suspend fun update(path: String, data: Map<String, Any?>)
    suspend fun delete(path: String)
    suspend fun batch(ops: List<FsOp>)
    fun listenDoc(path: String, onChange: (FsDoc) -> Unit): FsHandle
    fun listenCollection(path: String, onChange: (List<FsDoc>) -> Unit): FsHandle
}

/** Giriş yapmış kullanıcı (anonim olabilir). Giriş yöntemleri platforma özeldir. */
expect object FbAuth {
    val uid: String?
    val isAnonymous: Boolean
    suspend fun ensureSignedIn(): String
    suspend fun deleteUser()
}

/** Hatim tamamlandı bildirimi (Android: bildirim; iPhone: şimdilik yok). */
expect fun notifyHatimFinished(task: com.example.counter.tasks.DhikrTask, groupName: String)
