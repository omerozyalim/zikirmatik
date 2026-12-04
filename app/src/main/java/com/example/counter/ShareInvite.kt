package com.example.counter

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.mutableStateOf
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.tasks.TaskPeriod

/** Paylaşılan zikir daveti: alan kişi sıfırdan başlar. */
data class Invite(val presetId: String?, val name: String?, val target: Int, val period: TaskPeriod?)

/**
 * Zikir paylaşımı:
 *  - Link: https://zikirmatik-f05b2.web.app/z?d=salavat&t=100&p=d&n=Ad
 *  - Web sayfası uygulama yüklüyse zikirmatik://zikir?... ile açar, değilse
 *    Play Store'a gönderir (referrer ile; yüklenince ilk açılışta davet yine gelir).
 */
object ShareInvite {
    private const val BASE = "https://zikirmatik-f05b2.web.app/z"
    private const val PREFS = "share_invite"
    private const val KEY_REFERRER_DONE = "referrer_checked"

    /** Ekranda gösterilecek davet (giriş ekranı geçilince açılır). */
    val pending = mutableStateOf<Invite?>(null)

    private fun periodCode(p: TaskPeriod?) = when (p) {
        TaskPeriod.DAILY -> "d"; TaskPeriod.WEEKLY -> "w"; TaskPeriod.MONTHLY -> "m"; null -> null
    }

    fun link(presetId: String?, name: String, target: Int, period: TaskPeriod?): String {
        val b = Uri.parse(BASE).buildUpon()
        if (presetId != null) b.appendQueryParameter("d", presetId)
        b.appendQueryParameter("t", target.toString())
        periodCode(period)?.let { b.appendQueryParameter("p", it) }
        b.appendQueryParameter("n", name.take(40))
        return b.build().toString()
    }

    /** zikirmatik://zikir?... ya da referrer içindeki "d=...&t=..." metnini çözer. */
    fun parseQuery(get: (String) -> String?): Invite? {
        val preset = get("d")?.takeIf { id -> PresetDhikrRepository.presets.any { it.id == id } }
        val name = get("n")?.trim()?.take(40)?.takeIf { it.isNotEmpty() }
        if (preset == null && name == null) return null
        val target = get("t")?.toIntOrNull()?.coerceIn(1, 100_000) ?: 100
        val period = when (get("p")) { "d" -> TaskPeriod.DAILY; "w" -> TaskPeriod.WEEKLY; "m" -> TaskPeriod.MONTHLY; else -> null }
        return Invite(preset, name, target, period)
    }

    fun fromIntent(intent: Intent?): Invite? {
        val data = intent?.data ?: return null
        if (data.scheme != "zikirmatik" || data.host != "zikir") return null
        return parseQuery { data.getQueryParameter(it) }
    }

    fun share(context: Context, message: String, invite: Invite) {
        val title = invite.presetId?.let { id -> PresetDhikrRepository.presets.find { it.id == id }?.let { context.getString(it.titleRes) } }
            ?: invite.name.orEmpty()
        val url = link(invite.presetId, title, invite.target, invite.period)
        val text = message + "\n\n" + context.getString(R.string.share_link_line, url)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        runCatching {
            context.startActivity(Intent.createChooser(send, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        }
    }

    /**
     * Uygulama linkten Play Store'a gidip yeni yüklendiyse: Play'in verdiği referrer'da
     * davet bilgisi olur. Sadece bir kez bakılır.
     */
    fun checkInstallReferrer(context: Context) {
        val p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (p.getBoolean(KEY_REFERRER_DONE, false)) return
        val client = com.android.installreferrer.api.InstallReferrerClient.newBuilder(context.applicationContext).build()
        runCatching {
            client.startConnection(object : com.android.installreferrer.api.InstallReferrerStateListener {
                override fun onInstallReferrerSetupFinished(code: Int) {
                    if (code == com.android.installreferrer.api.InstallReferrerClient.InstallReferrerResponse.OK) {
                        runCatching {
                            val ref = client.installReferrer.installReferrer.orEmpty()
                            if (ref.contains("t=")) {
                                val q = Uri.parse("x://r?" + ref)
                                parseQuery { q.getQueryParameter(it) }?.let { pending.value = it }
                            }
                        }
                    }
                    if (code != com.android.installreferrer.api.InstallReferrerClient.InstallReferrerResponse.SERVICE_DISCONNECTED) {
                        p.edit().putBoolean(KEY_REFERRER_DONE, true).apply()
                    }
                    runCatching { client.endConnection() }
                }
                override fun onInstallReferrerServiceDisconnected() {}
            })
        }.onFailure { p.edit().putBoolean(KEY_REFERRER_DONE, true).apply() }
    }
}
