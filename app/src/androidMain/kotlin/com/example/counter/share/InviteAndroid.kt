package com.example.counter.share

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.counter.Invite
import com.example.counter.ShareInvite
import com.example.counter.platform.Prefs

/** Android'e özel davet işleri: zikirmatik:// linki ve Play yükleme referansı. */
object InviteAndroid {
    private const val PREFS = "share_invite"
    private const val KEY_REFERRER_DONE = "referrer_checked"

    fun fromIntent(intent: Intent?): Invite? {
        val data = intent?.data ?: return null
        if (data.scheme != "zikirmatik" || data.host != "zikir") return null
        return ShareInvite.parseQuery { data.getQueryParameter(it) }
    }

    /**
     * Uygulama linkten Play Store'a gidip yeni yüklendiyse: Play'in verdiği referrer'da
     * davet bilgisi olur. Sadece bir kez bakılır.
     */
    fun checkInstallReferrer(context: Context) {
        if (Prefs.getBoolean(PREFS, KEY_REFERRER_DONE, false)) return
        val client = com.android.installreferrer.api.InstallReferrerClient
            .newBuilder(context.applicationContext).build()
        runCatching {
            client.startConnection(object : com.android.installreferrer.api.InstallReferrerStateListener {
                override fun onInstallReferrerSetupFinished(code: Int) {
                    if (code == com.android.installreferrer.api.InstallReferrerClient.InstallReferrerResponse.OK) {
                        runCatching {
                            val ref = client.installReferrer.installReferrer.orEmpty()
                            if (ref.contains("t=")) {
                                val q = Uri.parse("x://r?$ref")
                                ShareInvite.parseQuery { q.getQueryParameter(it) }
                                    ?.let { ShareInvite.pending.value = it }
                            }
                        }
                    }
                    if (code != com.android.installreferrer.api.InstallReferrerClient.InstallReferrerResponse.SERVICE_DISCONNECTED) {
                        Prefs.putBoolean(PREFS, KEY_REFERRER_DONE, true)
                    }
                    runCatching { client.endConnection() }
                }
                override fun onInstallReferrerServiceDisconnected() {}
            })
        }.onFailure { Prefs.putBoolean(PREFS, KEY_REFERRER_DONE, true) }
    }
}
