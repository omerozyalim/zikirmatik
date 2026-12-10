package com.example.counter.cloud

import com.example.counter.platform.AppContext
import com.example.counter.tasks.DhikrTask
import com.example.counter.tasks.ReminderScheduler
import com.example.counter.tasks.showHatimFinished
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.tasks.await

actual object Fs {
    private val db by lazy { FirebaseFirestore.getInstance() }

    private fun encode(v: Any?): Any? = when (v) {
        is FsValue.ServerTimestamp -> FieldValue.serverTimestamp()
        is FsValue.Increment -> FieldValue.increment(v.amount)
        is FsValue.ArrayUnion -> FieldValue.arrayUnion(*v.items.map { encode(it) }.toTypedArray())
        is FsValue.ArrayRemove -> FieldValue.arrayRemove(*v.items.map { encode(it) }.toTypedArray())
        is FsValue.DeleteField -> FieldValue.delete()
        is Map<*, *> -> v.entries.associate { (k, x) -> k as String to encode(x) }
        is List<*> -> v.map { encode(it) }
        else -> v
    }

    @Suppress("UNCHECKED_CAST")
    private fun encodeMap(m: Map<String, Any?>): Map<String, Any?> = encode(m) as Map<String, Any?>

    private fun decode(v: Any?): Any? = when (v) {
        is Timestamp -> v.toDate().time
        is Map<*, *> -> v.entries.associate { (k, x) -> k as String to decode(x) }
        is List<*> -> v.map { decode(it) }
        else -> v
    }

    private fun DocumentSnapshot.toFs(): FsDoc {
        @Suppress("UNCHECKED_CAST")
        val data = (decode(getData()) as? Map<String, Any?>).orEmpty()
        return FsDoc(id, exists(), metadata.isFromCache, data)
    }

    actual suspend fun get(path: String): FsDoc = db.document(path).get().await().toFs()

    actual suspend fun list(path: String): List<FsDoc> = db.collection(path).get().await().documents.map { it.toFs() }

    actual suspend fun set(path: String, data: Map<String, Any?>) {
        db.document(path).set(encodeMap(data)).await()
    }

    actual suspend fun update(path: String, data: Map<String, Any?>) {
        db.document(path).update(encodeMap(data)).await()
    }

    actual suspend fun delete(path: String) {
        db.document(path).delete().await()
    }

    actual suspend fun batch(ops: List<FsOp>) {
        db.runBatch { b ->
            ops.forEach { op ->
                when (op) {
                    is FsOp.Set -> b.set(db.document(op.path), encodeMap(op.data))
                    is FsOp.Update -> b.update(db.document(op.path), encodeMap(op.data))
                    is FsOp.Delete -> b.delete(db.document(op.path))
                }
            }
        }.await()
    }

    private class Handle(private val reg: ListenerRegistration) : FsHandle {
        override fun remove() = reg.remove()
    }

    actual fun listenDoc(path: String, onChange: (FsDoc) -> Unit): FsHandle =
        Handle(db.document(path).addSnapshotListener { snap, err ->
            if (err == null && snap != null) onChange(snap.toFs())
        })

    actual fun listenCollection(path: String, onChange: (List<FsDoc>) -> Unit): FsHandle =
        Handle(db.collection(path).addSnapshotListener { snap, err ->
            if (err == null && snap != null) onChange(snap.documents.map { it.toFs() })
        })
}

actual object FbAuth {
    private val auth get() = FirebaseAuth.getInstance()
    actual val uid: String? get() = auth.currentUser?.uid
    actual val isAnonymous: Boolean get() = auth.currentUser?.isAnonymous ?: true
    actual suspend fun ensureSignedIn(): String {
        auth.currentUser?.let { return it.uid }
        return auth.signInAnonymously().await().user!!.uid
    }
    actual suspend fun deleteUser() {
        auth.currentUser?.delete()?.await()
    }
}

actual fun notifyHatimFinished(task: DhikrTask, groupName: String) {
    ReminderScheduler.showHatimFinished(AppContext.app, task, groupName)
}
