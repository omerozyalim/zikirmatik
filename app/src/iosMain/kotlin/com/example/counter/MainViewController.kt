package com.example.counter

import androidx.compose.ui.window.ComposeUIViewController
import com.example.counter.settings.AppSettings
import com.example.counter.tasks.Reminders
import com.example.counter.ui.AppRoot
import com.example.counter.ui.theme.CounterTheme
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.writeToFile
import platform.UIKit.UIViewController
import kotlin.experimental.ExperimentalNativeApi

/**
 * iPhone uygulamasının giriş noktası. Swift tarafı bu ekranı gösterir.
 * Android'deki MainActivity ile aynı işi yapar.
 */
@OptIn(ExperimentalNativeApi::class, ExperimentalForeignApi::class)
private fun installCrashReporter() {
    // Çökerse sebebini dosyaya yazar; sonraki açılışta ekranda gösterilir (Swift tarafı).
    setUnhandledExceptionHook { e ->
        runCatching {
            val dir = NSSearchPathForDirectoriesInDomains(NSDocumentDirectory, NSUserDomainMask, true).firstOrNull() as? String
            if (dir != null) {
                @Suppress("CAST_NEVER_SUCCEEDS")
                (e.stackTraceToString().take(6000) as NSString).writeToFile("$dir/last_crash.txt", true, NSUTF8StringEncoding, null)
            }
        }
    }
}

fun MainViewController(): UIViewController {
    installCrashReporter()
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
