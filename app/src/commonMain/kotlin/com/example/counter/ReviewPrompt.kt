package com.example.counter

import androidx.compose.runtime.mutableStateOf
import com.example.counter.platform.Prefs
import com.example.counter.platform.requestStoreReview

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

    val show = mutableStateOf(false)

    /** Bir görev hedefi canlı olarak tamamlandığında çağrılır. */
    fun onTaskCompleted() {
        val count = Prefs.getInt(PREFS, KEY_COUNT, 0) + 1
        Prefs.putInt(PREFS, KEY_COUNT, count)
        if (Prefs.getBoolean(PREFS, KEY_DONE, false)) return
        val shown = Prefs.getInt(PREFS, KEY_SHOWN, 0)
        if (shown < ASK_AT.size && count >= ASK_AT[shown]) {
            Prefs.putInt(PREFS, KEY_SHOWN, shown + 1)
            show.value = true
        }
    }

    fun later() { show.value = false }

    fun rate() {
        show.value = false
        Prefs.putBoolean(PREFS, KEY_DONE, true)
        requestStoreReview()
    }
}
