package com.example.counter

import androidx.compose.ui.window.ComposeUIViewController
import com.example.counter.settings.AppSettings
import com.example.counter.tasks.Reminders
import com.example.counter.ui.AppRoot
import com.example.counter.ui.theme.CounterTheme
import platform.UIKit.UIViewController

/**
 * iPhone uygulamasının giriş noktası. Swift tarafı bu ekranı gösterir.
 * Android'deki MainActivity ile aynı işi yapar.
 */
fun MainViewController(): UIViewController {
    AppSettings.applyTheme()
    Reminders.rescheduleAll()
    return ComposeUIViewController {
        CounterTheme {
            AppRoot(
                openTaskRequest = null,
                onOpenTaskHandled = {},
                joinCodeRequest = null,
                onJoinCodeHandled = {}
            )
        }
    }
}
