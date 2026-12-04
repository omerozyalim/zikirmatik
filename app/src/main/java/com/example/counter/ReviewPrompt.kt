package com.example.counter

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.mutableStateOf

/**
 * Mağaza yorumu daveti: hemen açılışta değil, kullanıcı birkaç görevi tamamlayınca.
 * 2. tamamlamada sorulur; "Daha sonra" derse 7. ve 15. tamamlamada bir daha. En fazla 3 kez.
 * "Değerlendir" derse bir daha hiç sorulmaz.
 */
object ReviewPrompt {
    private const val PREFS = "review_prompt"
    private const val KEY_COUNT = "completions"
    private const val KEY_DONE = "rated"
    private const val KEY_SHOWN = "shown_times"
    private val ASK_AT = listOf(2, 7, 15)
    const val STORE_PACKAGE = "co.appvia.zikirmatik"

    val show = mutableStateOf(false)

    private fun prefs(c: Context) = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Bir görev hedefi canlı olarak tamamlandığında çağrılır. */
    fun onTaskCompleted(context: Context) {
        val p = prefs(context)
        val count = p.getInt(KEY_COUNT, 0) + 1
        p.edit().putInt(KEY_COUNT, count).apply()
        if (p.getBoolean(KEY_DONE, false)) return
        val shown = p.getInt(KEY_SHOWN, 0)
        if (shown < ASK_AT.size && count >= ASK_AT[shown]) {
            p.edit().putInt(KEY_SHOWN, shown + 1).apply()
            show.value = true
        }
    }

    fun later() { show.value = false }

    fun rate(context: Context) {
        show.value = false
        prefs(context).edit().putBoolean(KEY_DONE, true).apply()
        val market = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$STORE_PACKAGE"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val web = Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=$STORE_PACKAGE"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(market) }.onFailure { runCatching { context.startActivity(web) } }
    }
}
