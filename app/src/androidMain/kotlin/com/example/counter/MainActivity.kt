package com.example.counter

import com.example.counter.settings.AppSettings

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.lifecycleScope
import com.example.counter.platform.AppContext
import com.example.counter.tasks.ReminderScheduler
import com.example.counter.ui.AppRoot
import com.example.counter.ui.theme.CounterTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    // Bildirimden açılınca hangi görevle başlanacağı
    private val openTaskRequest = mutableStateOf<String?>(null)
    // Davet linkiyle açılınca gelen grup kodu
    private val joinCodeRequest = mutableStateOf<String?>(null)

    private fun readJoinCode(intent: Intent?): String? =
        intent?.data?.takeIf { it.scheme == "zikirmatik" && it.host == "join" }
            ?.lastPathSegment?.uppercase()?.takeIf { it.length == 6 }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        AppContext.init(this)
        // Test sürümü: bir kereye mahsus sıfırdan kurulmuş gibi açılır (Play sürümünde etkisiz)
        if (com.example.counter.tasks.DebugReset.resetIfNeeded(this)) {
            // Bellekte eski veri kalmasın: uygulamayı temiz olarak yeniden başlat
            startActivity(
                Intent(this, MainActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
            android.os.Process.killProcess(android.os.Process.myPid())
            return
        }
        enableEdgeToEdge()
        ReminderScheduler.ensureChannel(this)
        com.example.counter.settings.AppSettings.applyTheme()
        com.example.counter.group.AuthRepository.init()
        // Pencere zemini seçili temanın rengi olsun (Gece temasında açılışta krem bir an görünmesin)
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(com.example.counter.ui.theme.ThemeState.theme.value.bg.toInt()))
        // Ağır işler ilk ekran çizildikten sonra: açılış (splash) kısa sürsün
        lifecycleScope.launch {
            delay(250)
            com.example.counter.group.GroupRepository.init()
            com.example.counter.inbox.AnnouncementRepository.init()
            com.example.counter.share.InviteAndroid.checkInstallReferrer(applicationContext)
            com.example.counter.inbox.AnnouncementRepository.refresh()
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                ReminderScheduler.rescheduleAll(applicationContext)
            }
        }
        if (savedInstanceState == null) {
            openTaskRequest.value = intent?.getStringExtra(ReminderScheduler.EXTRA_TASK_ID)
            joinCodeRequest.value = readJoinCode(intent)
            com.example.counter.share.InviteAndroid.fromIntent(intent)?.let { ShareInvite.pending.value = it }
            if (intent?.getBooleanExtra(com.example.counter.inbox.AnnouncementRepository.EXTRA_OPEN_INBOX, false) == true)
                com.example.counter.inbox.AnnouncementRepository.inboxOpen.value = true
        }
        setContent {
            CounterTheme {
                AppRoot(
                    openTaskRequest = openTaskRequest.value,
                    onOpenTaskHandled = { openTaskRequest.value = null },
                    joinCodeRequest = joinCodeRequest.value,
                    onJoinCodeHandled = { joinCodeRequest.value = null }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Uygulama açık: geri dönüş bildirimlerine gerek yok; cuma bildirimi kurulu olsun
        com.example.counter.tasks.GentleNotifier.cancelReturn(applicationContext)
        com.example.counter.tasks.GentleNotifier.scheduleFriday(applicationContext)
        // Yeni duyuru var mı (menüdeki rozet için)
        lifecycleScope.launch { com.example.counter.inbox.AnnouncementRepository.refresh() }
    }

    override fun onStop() {
        super.onStop()
        // Grup görevlerinde bekleyen sayıları hemen gönder
        com.example.counter.group.GroupRepository.flushAll()
        // Bildirim merkezindeki günlük özeti güncelle
        com.example.counter.tasks.SummaryNotifier.update(applicationContext)
        // 7/14/30 gün açılmazsa nazik bir hatırlatma
        com.example.counter.tasks.GentleNotifier.scheduleReturn(applicationContext)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.getStringExtra(ReminderScheduler.EXTRA_TASK_ID)?.let { openTaskRequest.value = it }
        readJoinCode(intent)?.let { joinCodeRequest.value = it }
        com.example.counter.share.InviteAndroid.fromIntent(intent)?.let { ShareInvite.pending.value = it }
        if (intent.getBooleanExtra(com.example.counter.inbox.AnnouncementRepository.EXTRA_OPEN_INBOX, false))
            com.example.counter.inbox.AnnouncementRepository.inboxOpen.value = true
    }
}
