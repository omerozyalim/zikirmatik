package com.example.counter.tasks

import android.content.Context
import java.io.File

/**
 * SADECE test sürümünde (paket adı .debug) ve tek seferlik: uygulamayı ilk kez kurulmuş gibi
 * sıfırlar (görevler, ayarlar, sayaçlar silinir; hesaptan çıkılır). Play sürümünde hiçbir şey yapmaz.
 * Yeniden sıfırlamak için [MARKER] sürümünü değiştirmek yeterli.
 */
object DebugReset {
    private const val MARKER = "debug_reset_v1"

    /** Sıfırlama yapıldıysa true döner; o zaman uygulama temiz bellekle yeniden başlatılmalı. */
    fun resetIfNeeded(context: Context): Boolean {
        if (!context.packageName.endsWith(".debug")) return false
        val marker = File(context.filesDir, MARKER)
        if (marker.exists()) return false
        File(context.applicationInfo.dataDir, "shared_prefs").listFiles()?.forEach { f ->
            context.deleteSharedPreferences(f.name.removeSuffix(".xml"))
        }
        runCatching { com.google.firebase.auth.FirebaseAuth.getInstance().signOut() }
        marker.writeText("1")
        return true
    }
}
