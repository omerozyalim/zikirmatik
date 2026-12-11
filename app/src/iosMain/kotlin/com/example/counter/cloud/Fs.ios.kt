package com.example.counter.cloud

import com.example.counter.tasks.DhikrTask
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Kotlin verisini JSON'a çevirir. Özel değerler: {"\$ts":1}, {"\$inc":n}, {"\$union":[..]}, {"\$remove":[..]}, {"\$del":1}. */
internal fun toJson(v: Any?): JsonElement = when (v) {
    null -> JsonNull
    is FsValue.ServerTimestamp -> buildJsonObject { put("\$ts", 1) }
    is FsValue.Increment -> buildJsonObject { put("\$inc", v.amount) }
    is FsValue.ArrayUnion -> buildJsonObject { put("\$union", JsonArray(v.items.map { toJson(it) })) }
    is FsValue.ArrayRemove -> buildJsonObject { put("\$remove", JsonArray(v.items.map { toJson(it) })) }
    is FsValue.DeleteField -> buildJsonObject { put("\$del", 1) }
    is String -> JsonPrimitive(v)
    is Boolean -> JsonPrimitive(v)
    is Int -> JsonPrimitive(v)
    is Long -> JsonPrimitive(v)
    is Double -> JsonPrimitive(v)
    is Float -> JsonPrimitive(v.toDouble())
    is Number -> JsonPrimitive(v.toDouble())
    is Map<*, *> -> JsonObject(v.entries.associate { (k, x) -> k.toString() to toJson(x) })
    is List<*> -> JsonArray(v.map { toJson(it) })
    else -> JsonPrimitive(v.toString())
}

internal fun fromJson(e: JsonElement?): Any? = when (e) {
    null, JsonNull -> null
    is JsonPrimitive -> when {
        e.isString -> e.content
        e.booleanOrNull != null -> e.booleanOrNull
        else -> e.content.toLongOrNull() ?: e.content.toDoubleOrNull()
    }
    is JsonObject -> e.entries.associate { (k, x) -> k to fromJson(x) }
    is JsonArray -> e.map { fromJson(it) }
}

private fun docFrom(o: JsonObject): FsDoc {
    @Suppress("UNCHECKED_CAST")
    val data = (fromJson(o["data"]) as? Map<String, Any?>).orEmpty()
    return FsDoc(
        id = (o["id"] as? JsonPrimitive)?.content.orEmpty(),
        exists = (o["exists"] as? JsonPrimitive)?.booleanOrNull == true,
        fromCache = (o["fromCache"] as? JsonPrimitive)?.booleanOrNull == true,
        data = data
    )
}

internal fun parseDoc(json: String): FsDoc = docFrom(Json.parseToJsonElement(json).jsonObject)
internal fun parseDocs(json: String): List<FsDoc> = Json.parseToJsonElement(json).jsonArray.map { docFrom(it.jsonObject) }

class FirebaseBridgeException(val code: String, message: String) : Exception(message)

internal fun bridgeError(raw: String): Exception {
    val code = raw.substringBefore('|')
    return FirebaseBridgeException(code, raw.substringAfter('|', raw))
}

private suspend fun callJson(block: (completion: (String?, String?) -> Unit) -> Unit): String =
    suspendCancellableCoroutine { cont ->
        block { json, err ->
            if (!cont.isActive) return@block
            if (err != null) cont.resumeWithException(bridgeError(err))
            else cont.resume(json ?: "null")
        }
    }

private suspend fun callUnit(block: (completion: (String?) -> Unit) -> Unit) =
    suspendCancellableCoroutine<Unit> { cont ->
        block { err ->
            if (!cont.isActive) return@block
            if (err != null) cont.resumeWithException(bridgeError(err)) else cont.resume(Unit)
        }
    }

actual object Fs {
    actual suspend fun get(path: String): FsDoc = parseDoc(callJson { bridge().fsGet(path, it) })

    actual suspend fun list(path: String): List<FsDoc> = parseDocs(callJson { bridge().fsList(path, it) })

    actual suspend fun set(path: String, data: Map<String, Any?>) =
        callUnit { bridge().fsSet(path, toJson(data).toString(), it) }

    actual suspend fun update(path: String, data: Map<String, Any?>) =
        callUnit { bridge().fsUpdate(path, toJson(data).toString(), it) }

    actual suspend fun delete(path: String) = callUnit { bridge().fsDelete(path, it) }

    actual suspend fun batch(ops: List<FsOp>) {
        val arr = JsonArray(ops.map { op ->
            when (op) {
                is FsOp.Set -> buildJsonObject { put("op", "set"); put("path", op.path); put("data", toJson(op.data)) }
                is FsOp.Update -> buildJsonObject { put("op", "update"); put("path", op.path); put("data", toJson(op.data)) }
                is FsOp.Delete -> buildJsonObject { put("op", "delete"); put("path", op.path) }
            }
        })
        callUnit { bridge().fsBatch(arr.toString(), it) }
    }

    private class Handle(val id: String) : FsHandle {
        private var removed = false
        override fun remove() {
            if (removed) return
            removed = true
            IosBridge.impl?.fsRemoveListener(id)
        }
    }

    actual fun listenDoc(path: String, onChange: (FsDoc) -> Unit): FsHandle =
        Handle(bridge().fsListenDoc(path) { json -> runCatching { parseDoc(json) }.getOrNull()?.let(onChange) })

    actual fun listenCollection(path: String, onChange: (List<FsDoc>) -> Unit): FsHandle =
        Handle(bridge().fsListenCollection(path) { json -> runCatching { parseDocs(json) }.getOrNull()?.let(onChange) })
}

actual object FbAuth {
    actual val uid: String? get() = IosBridge.impl?.authUid()
    actual val isAnonymous: Boolean get() = IosBridge.impl?.authIsAnonymous() ?: true
    actual suspend fun ensureSignedIn(): String {
        uid?.let { return it }
        return suspendCancellableCoroutine { cont ->
            bridge().authSignInAnonymously { id, err ->
                if (!cont.isActive) return@authSignInAnonymously
                if (id != null) cont.resume(id) else cont.resumeWithException(bridgeError(err ?: "anon"))
            }
        }
    }
    actual suspend fun deleteUser() {
        val apple = IosAuth.pendingApple
        IosAuth.pendingApple = null
        if (apple != null && apple.authCode != null) {
            callUnit { bridge().authDeleteApple(apple.idToken, apple.rawNonce, apple.authCode, it) }
        } else {
            callUnit { bridge().authDelete(it) }
        }
    }
}

actual fun notifyHatimFinished(task: DhikrTask, groupName: String) {
    // iPhone: şimdilik bildirim yok (hatim bitince grup ekranında görünür)
}
