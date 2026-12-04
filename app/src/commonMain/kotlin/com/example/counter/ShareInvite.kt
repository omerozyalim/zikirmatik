package com.example.counter

import androidx.compose.runtime.mutableStateOf
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.tasks.TaskPeriod

/** Paylaşılan zikir daveti: alan kişi sıfırdan başlar. */
data class Invite(val presetId: String?, val name: String?, val target: Int, val period: TaskPeriod?)

/**
 * Zikir paylaşımı:
 *  - Link: https://zikirmatik-f05b2.web.app/z?d=salavat&t=100&p=d&n=Ad
 *  - Web sayfası uygulama yüklüyse zikirmatik://zikir?... ile açar, değilse
 *    mağazaya gönderir (yüklenince ilk açılışta davet yine gelir).
 */
object ShareInvite {
    private const val BASE = "https://zikirmatik-f05b2.web.app/z"

    /** Ekranda gösterilecek davet (giriş ekranı geçilince açılır). */
    val pending = mutableStateOf<Invite?>(null)

    private fun periodCode(p: TaskPeriod?) = when (p) {
        TaskPeriod.DAILY -> "d"; TaskPeriod.WEEKLY -> "w"; TaskPeriod.MONTHLY -> "m"; null -> null
    }

    /** Adres satırında güvenli olmayan karakterleri yüzde biçimine çevirir. */
    private fun encode(value: String): String {
        val safe = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_.~"
        val sb = StringBuilder()
        value.encodeToByteArray().forEach { b ->
            val c = b.toInt().toChar()
            if (c in safe) sb.append(c)
            else sb.append('%').append(((b.toInt() and 0xFF) / 16).toString(16).uppercase())
                .append(((b.toInt() and 0xFF) % 16).toString(16).uppercase())
        }
        return sb.toString()
    }

    fun link(presetId: String?, name: String, target: Int, period: TaskPeriod?): String {
        val params = mutableListOf<String>()
        if (presetId != null) params += "d=" + encode(presetId)
        params += "t=$target"
        periodCode(period)?.let { params += "p=$it" }
        params += "n=" + encode(name.take(40))
        return BASE + "?" + params.joinToString("&")
    }

    /** zikirmatik://zikir?... ya da referrer içindeki "d=...&t=..." metnini çözer. */
    fun parseQuery(get: (String) -> String?): Invite? {
        val preset = get("d")?.takeIf { id -> PresetDhikrRepository.presets.any { it.id == id } }
        val name = get("n")?.trim()?.take(40)?.takeIf { it.isNotEmpty() }
        if (preset == null && name == null) return null
        val target = get("t")?.toIntOrNull()?.coerceIn(1, 100_000) ?: 100
        val period = when (get("p")) {
            "d" -> TaskPeriod.DAILY; "w" -> TaskPeriod.WEEKLY; "m" -> TaskPeriod.MONTHLY; else -> null
        }
        return Invite(preset, name, target, period)
    }

    /** "a=1&b=2" biçimindeki metni çözer. */
    fun parseQueryString(query: String): Invite? {
        val map = query.removePrefix("?").split("&").mapNotNull {
            val i = it.indexOf('='); if (i <= 0) null else it.substring(0, i) to decode(it.substring(i + 1))
        }.toMap()
        return parseQuery { map[it] }
    }

    private fun decode(value: String): String {
        val out = StringBuilder()
        var i = 0
        val bytes = mutableListOf<Byte>()
        while (i < value.length) {
            val c = value[i]
            when {
                c == '%' && i + 2 < value.length -> {
                    bytes += value.substring(i + 1, i + 3).toInt(16).toByte(); i += 3
                }
                c == '+' -> { bytes += ' '.code.toByte(); i++ }
                else -> { value[i].toString().encodeToByteArray().forEach { bytes += it }; i++ }
            }
        }
        out.append(bytes.toByteArray().decodeToString())
        return out.toString()
    }
}
