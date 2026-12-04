package com.example.counter.platform

import com.example.counter.settings.AppSettings
import kotlinx.datetime.Clock

/** Şu anki zaman (milisaniye). */
fun nowMillis(): Long = Clock.System.now().toEpochMilliseconds()

/** Hedefe ulaşıldığında ya da tesbihatta aşama değişince hissedilen titreşim. */
fun triggerMilestoneVibration() = vibrate(200, strong = true)

/** Her basışta çok kısa, hafif bir tık titreşimi (ayarlardan kapatılabilir). */
fun triggerTapVibration() {
    if (AppSettings.tapVibration.value) vibrate(35, strong = false)
}
