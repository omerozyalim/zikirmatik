package com.example.counter

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.ComponentActivity
import androidx.annotation.StringRes
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.counter.audio.rememberArabicSpeaker
import com.example.counter.model.PresetDhikr
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.ui.RecommendedDhikrSheet
import com.example.counter.ui.ActiveTaskBanner
import com.example.counter.ui.AppRoot
import com.example.counter.ui.HomeSuggestions
import kotlinx.coroutines.delay
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material3.IconButton
import com.example.counter.tasks.ReminderScheduler
import com.example.counter.tasks.TaskRepository
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.CounterTheme
import com.example.counter.ui.theme.DangerRed
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.GoldYellow
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.SoftFill
import com.example.counter.ui.theme.OnAccent
import com.example.counter.ui.theme.PrimaryNeon
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import java.text.NumberFormat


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
        com.example.counter.settings.AppSettings.applyTheme(this)
        com.example.counter.group.AuthRepository.init(this)
        // Pencere zemini seçili temanın rengi olsun (Gece temasında açılışta krem bir an görünmesin)
        window.setBackgroundDrawable(android.graphics.drawable.ColorDrawable(com.example.counter.ui.theme.ThemeState.theme.value.bg.toInt()))
        // Ağır işler ilk ekran çizildikten sonra: açılış (splash) kısa sürsün
        lifecycleScope.launch {
            delay(250)
            com.example.counter.group.GroupRepository.init(this@MainActivity)
            com.example.counter.inbox.AnnouncementRepository.init(applicationContext)
            ShareInvite.checkInstallReferrer(applicationContext)
            com.example.counter.inbox.AnnouncementRepository.refresh(applicationContext)
            kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                ReminderScheduler.rescheduleAll(applicationContext)
            }
        }
        if (savedInstanceState == null) {
            openTaskRequest.value = intent?.getStringExtra(ReminderScheduler.EXTRA_TASK_ID)
            joinCodeRequest.value = readJoinCode(intent)
            ShareInvite.fromIntent(intent)?.let { ShareInvite.pending.value = it }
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
        lifecycleScope.launch { com.example.counter.inbox.AnnouncementRepository.refresh(applicationContext) }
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
        ShareInvite.fromIntent(intent)?.let { ShareInvite.pending.value = it }
        if (intent.getBooleanExtra(com.example.counter.inbox.AnnouncementRepository.EXTRA_OPEN_INBOX, false))
            com.example.counter.inbox.AnnouncementRepository.inboxOpen.value = true
    }
}

/**
 * Hedefe ulaşıldığında telefonun hafifçe titremesini sağlayan fonksiyon.
 * Normal basışlarda titreşim çalışmaz, sadece hedef değere ulaşıldığında tetiklenir.
 */
fun triggerMilestoneVibration(context: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
            val vibrator = vibratorManager?.defaultVibrator
            // Hafif ve hoş bir titreşim (200 milisaniye)
            val vibrationEffect = VibrationEffect.createOneShot(200, 160)
            vibrator?.vibrate(vibrationEffect)
        } else {
            @Suppress("DEPRECATION")
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val vibrationEffect = VibrationEffect.createOneShot(200, VibrationEffect.DEFAULT_AMPLITUDE)
                vibrator?.vibrate(vibrationEffect)
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(200)
            }
        }
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

/** Her basışta çok kısa, hafif bir tık titreşimi (ayarlardan kapatılabilir). */
fun triggerTapVibration(context: Context) {
    try {
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager)?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
        if (vibrator == null || !vibrator.hasVibrator()) return
        // Hazır "tık" efekti bazı telefonlarda (ör. Xiaomi) hissedilmiyor; kısa ve net bir titreşim kullan
        val amplitude = if (vibrator.hasAmplitudeControl()) 200 else VibrationEffect.DEFAULT_AMPLITUDE
        vibrator.vibrate(VibrationEffect.createOneShot(35, amplitude))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CounterScreen(
    modifier: Modifier = Modifier,
    activeTaskId: String? = null,
    onActiveTaskChange: (String?) -> Unit = {},
    onOpenMenu: () -> Unit = {}
) {
    val context = LocalContext.current

    // Sayaç değeri, hedef sayısı ve seçili tavsiye edilen tesbih.
    // rememberSaveable ekran döndürmede korur; SharedPreferences uygulama kapanınca da korur.
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    var count by rememberSaveable { mutableIntStateOf(prefs.getInt(KEY_COUNT, 0)) }
    var targetGoal by rememberSaveable { mutableIntStateOf(prefs.getInt(KEY_TARGET, 100)) }
    var selectedDhikrId by rememberSaveable { mutableStateOf(prefs.getString(KEY_DHIKR_ID, null)) }

    LaunchedEffect(count, targetGoal, selectedDhikrId) {
        prefs.edit()
            .putInt(KEY_COUNT, count)
            .putInt(KEY_TARGET, targetGoal)
            .putString(KEY_DHIKR_ID, selectedDhikrId)
            .apply()
    }

    // Görev modu: bir görev için çekiliyorsa sayaç o görevin bu dönemki adedini gösterir
    val allTasks by TaskRepository.tasks(context)
    val activeTask = allTasks.find { it.id == activeTaskId }?.takeIf { it.isActive() }
    LaunchedEffect(activeTaskId) {
        val task = TaskRepository.get(context, activeTaskId)
        if (task != null && task.isActive()) {
            selectedDhikrId = task.presetId
            targetGoal = task.target
            count = task.currentCount()
        } else if (activeTaskId != null) {
            onActiveTaskChange(null)
        } else {
            // Serbest zikre dönüldü (görevden çıkış dahil): bu zikrin kaldığı sayıdan devam
            selectedDhikrId?.let { count = prefs.getInt(freeCountKey(it), count) }
        }
    }
    // Serbest zikirde her zikrin sayısı ayrı saklanır: çıkıp başka zikir çekse, gün geçse de
    // aynı zikre dönünce kaldığı yerden devam eder (sıfırlamak için Sıfırla butonu)
    LaunchedEffect(count, selectedDhikrId, activeTaskId) {
        if (activeTaskId == null) selectedDhikrId?.let { prefs.edit().putInt(freeCountKey(it), count).apply() }
    }

    // Açılışta (ve uygulamaya geri dönünce) bekleyen görev varsa sayaç direkt onunla açılır.
    // Serbest zikir yarıdaysa ya da kişi az önce görevden çıktıysa (30 dk) dokunulmaz.
    val lifecycleOwner = androidx.compose.ui.platform.LocalLifecycleOwner.current
    val latestActiveId by androidx.compose.runtime.rememberUpdatedState(activeTaskId)
    val latestDhikrId by androidx.compose.runtime.rememberUpdatedState(selectedDhikrId)
    val latestCount by androidx.compose.runtime.rememberUpdatedState(count)
    val latestOnChange by androidx.compose.runtime.rememberUpdatedState(onActiveTaskChange)
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                val current = TaskRepository.get(context, latestActiveId)?.takeIf { it.isActive() && !it.isCurrentCompleted() }
                val recentlyExited = System.currentTimeMillis() - prefs.getLong(KEY_TASK_EXIT_AT, 0L) < 30 * 60 * 1000L
                val freeInProgress = latestActiveId == null && latestDhikrId != null && latestCount > 0
                if (current == null && !recentlyExited && !freeInProgress) {
                    TaskRepository.all(context).firstOrNull { it.isActive() && !it.isCurrentCompleted() }
                        ?.let { latestOnChange(it.id) }
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Görev hedefi dolunca: sayaç kilitlenir, "tamamlandı" gösterilir, birkaç saniye sonra
    // sıradaki bitmemiş göreve geçilir (yoksa ana sayfaya dönülür).
    var completedTaskId by remember { mutableStateOf<String?>(null) }
    val nextPendingTask = allTasks.firstOrNull {
        it.id != completedTaskId && it.isActive() && !it.isCurrentCompleted()
    }
    LaunchedEffect(completedTaskId) {
        if (completedTaskId != null) {
            delay(2800)
            // Kutlama bitince, uygunsa mağaza yorumu daveti
            ReviewPrompt.onTaskCompleted(context)
            val next = TaskRepository.all(context).firstOrNull {
                it.id != completedTaskId && it.isActive() && !it.isCurrentCompleted()
            }
            completedTaskId = null
            if (next != null) {
                onActiveTaskChange(next.id)
            } else {
                onActiveTaskChange(null)
                selectedDhikrId = null
                count = 0
            }
        }
    }

    val selectedDhikr = remember(selectedDhikrId) {
        PresetDhikrRepository.presets.find { it.id == selectedDhikrId }
    }

    // Dialog & BottomSheet görünürlük durumları
    var showResetDialog by remember { mutableStateOf(false) }
    var showGoalDialog by remember { mutableStateOf(false) }
    var showRecommendedSheet by remember { mutableStateOf(false) }

    // Seçili zikrin Arapçasını sesli okuyan yardımcı; zikir değişince okuma durur
    val speaker = rememberArabicSpeaker()
    LaunchedEffect(selectedDhikrId) { speaker.stop() }
    // Anlamlar uygulamanın o anki dilinde (Türkçe, Endonezce...) okunur
    val appLocale = LocalConfiguration.current.locales[0]

    // Cihaz diline göre binlik ayraçlı sayı formatlayıcı (Örn: 1.000 / 1,000 / ١٬٠٠٠)
    val numberFormatter = remember { NumberFormat.getInstance() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Üst Bar: ☰ + başlık solda, hedef sağda (geri al / sıfırla aşağıda, +1 butonunun yanında)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                com.example.counter.ui.MenuButton(onOpenMenu)
                Text(
                    text = stringResource(R.string.title_counter),
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            }

            // Hedef Ayarı Açılır Popup Butonu
            Surface(
                onClick = { if (activeTask == null) showGoalDialog = true },
                shape = RoundedCornerShape(10.dp),
                color = CardBackground,
                border = BorderStroke(1.dp, LineColor)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = stringResource(R.string.cd_set_goal),
                        tint = TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = stringResource(R.string.goal_label, numberFormatter.format(targetGoal)),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Üst alan (görev şeridi + zikir kartı): kalan yeri kullanır, uzun dualarda kendi içinde kayar.
        // Böylece aşağıdaki sayaç ve +1 butonu her zaman aynı boyutta ve ekranda görünür kalır.
        val topScroll = rememberScrollState()
        val scrollScope = rememberCoroutineScope()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(topScroll)
        ) {
        // Görev şeridi: hangi görev için çekildiği ve bu dönemki ilerleme
        if (activeTask != null) {
            ActiveTaskBanner(
                task = activeTask,
                onExit = {
                    prefs.edit().putLong(KEY_TASK_EXIT_AT, System.currentTimeMillis()).apply()
                    onActiveTaskChange(null)
                },
                tasks = allTasks.filter { it.isActive() },
                onSwitch = { onActiveTaskChange(it.id) }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }

        // 2. Tavsiye Edilen Tesbihler Butonu veya Seçili Tesbih Kartı (Ekranın Üstü)
        if (selectedDhikr == null) {
            // Karşılama kartı (Tesbihleri gör) + varsa bitmemiş görevler
            HomeSuggestions(
                showWelcome = activeTask == null,
                pendingTasks = if (activeTask == null)
                    allTasks.filter { it.isActive() && !it.isCurrentCompleted() }.take(2) else emptyList(),
                onStartTask = { onActiveTaskChange(it.id) },
                onOpenList = { showRecommendedSheet = true }
            )
        } else {
            SelectedDhikrCard(
                dhikr = selectedDhikr,
                count = count,
                targetGoal = targetGoal,
                isSpeaking = speaker.isSpeaking,
                onListenClick = { text, isArabic ->
                    // Hazır kayıt varsa onu çal (Arapça + uygulama dilinde anlam); yoksa ses motoru
                    val id = selectedDhikr.id
                    val variant = com.example.counter.audio.DhikrAudio.arabicVariant(id, count)
                    val arClip = variant ?: com.example.counter.audio.DhikrAudio.arabic[id]
                    val trClip = com.example.counter.audio.DhikrAudio.meaning(appLocale.language, id)
                    val isLong = selectedDhikr.arabic.length > 60
                    when {
                        speaker.isSpeaking -> speaker.stop()
                        isArabic && arClip != null ->
                            // Kısa zikirlerde Arapçanın ardından anlamı da okunur; uzunlarda anlam kendi sekmesinde
                            speaker.playClips(if (!isLong && variant == null && trClip != null) listOf(arClip, trClip) else listOf(arClip))
                        isArabic -> speaker.speak(text)
                        trClip != null -> speaker.playClips(listOf(trClip))
                        else -> speaker.speakInLocale(text, appLocale)
                    }
                },
                onChangeClick = { showRecommendedSheet = true },
                onCloseClick = {
                    if (activeTaskId != null) prefs.edit().putLong(KEY_TASK_EXIT_AT, System.currentTimeMillis()).apply()
                    selectedDhikrId = null
                    onActiveTaskChange(null)
                },
                onShareClick = {
                    val activeTask = TaskRepository.get(context, activeTaskId)?.takeIf { it.isActive() }
                    ShareInvite.share(
                        context,
                        context.getString(
                            R.string.share_dhikr,
                            context.getString(selectedDhikr.titleRes),
                            numberFormatter.format(count),
                            numberFormatter.format(targetGoal)
                        ),
                        Invite(
                            presetId = selectedDhikr.id,
                            name = null,
                            target = (activeTask?.target ?: targetGoal).coerceAtLeast(1),
                            period = activeTask?.period
                        )
                    )
                }
            )
        }

        }
            // Aşağıda devamı varsa belli olsun: alt kenarda solma + aşağı ok (dokununca kaydırır)
            if (topScroll.canScrollForward) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(
                            Brush.verticalGradient(listOf(DarkBackground.copy(alpha = 0f), DarkBackground))
                        ),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = PrimaryNeon,
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .clickable { scrollScope.launch { topScroll.animateScrollBy(400f) } }
                    )
                }
            }
        }

        // 3 + 4. Sayaç ve +1 butonu: ekranın altında sabit. Buton her zikirde aynı boyuttadır.
        Spacer(modifier = Modifier.height(8.dp))
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            run {
                // Hedefe ulaşıldığında gösterilen tebrik rozeti
                AnimatedVisibility(
                    visible = completedTaskId != null,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    Surface(
                        color = PrimaryNeon,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.task_completed_title),
                                color = OnAccent,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = nextPendingTask?.let {
                                    stringResource(R.string.task_next, com.example.counter.tasks.taskTitle(context, it))
                                } ?: stringResource(R.string.task_all_done),
                                color = OnAccent.copy(alpha = 0.9f),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                AnimatedVisibility(
                    visible = completedTaskId == null && count >= targetGoal && targetGoal > 0,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    Surface(
                        color = GoldYellow.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        val celebrationText = if (selectedDhikr != null && (activeTask != null || targetGoal == selectedDhikr.targetCount)) {
                            stringResource(R.string.dhikr_completed, stringResource(selectedDhikr.titleRes))
                        } else {
                            stringResource(R.string.goal_reached, numberFormatter.format(targetGoal))
                        }
                        Text(
                            text = celebrationText,
                            color = GoldYellow,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }

                // Sayı Ekranı
                Text(
                    text = numberFormatter.format(count),
                    fontSize = when {
                        count >= 100000 -> 40.sp
                        count >= 10000 -> 46.sp
                        else -> 52.sp
                    },
                    fontWeight = FontWeight.Light,
                    fontFamily = FontFamily.Default,
                    color = if (count == targetGoal && targetGoal > 0) GoldYellow else TextPrimary,
                    letterSpacing = (-1).sp,
                    lineHeight = 56.sp,
                    textAlign = TextAlign.Center
                )


                Spacer(modifier = Modifier.height(6.dp))

                // EKRANIN ORTASINDA: BÜYÜK RENKSİZ TUŞ (+1)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Geri al (−1): yanlışlıkla basılanı geri almak için
                    SideAction(
                        icon = Icons.AutoMirrored.Filled.Undo,
                        label = stringResource(R.string.cd_undo),
                        enabled = count > 0
                    ) {
                        val task = TaskRepository.get(context, activeTaskId)?.takeIf { it.isActive() }
                        val next = ((task?.currentCount() ?: count) - 1).coerceAtLeast(0)
                        if (task == null && count > 0) selectedDhikrId?.let {
                            com.example.counter.tasks.FreeLog.add(context, java.time.LocalDate.now().toEpochDay(), it, -1)
                        }
                        count = next
                        if (task != null) TaskRepository.setCurrentCount(context, task.id, next)
                    }
                    Spacer(modifier = Modifier.width(20.dp))
                    BigCountButton(
                        size = COUNT_BUTTON_SIZE,
                        onClick = {
                            // Görevdeyken adet her zaman kayıttan okunur: gün/hafta değişince kendiliğinden sıfırlanır
                            val task = TaskRepository.get(context, activeTaskId)?.takeIf { it.isActive() }
                            // Görev hedefi dolduysa fazlası sayılmaz
                            val locked = task != null && task.currentCount() >= task.target
                            if (!locked) {
                                val nextCount = (task?.currentCount() ?: count) + 1
                                count = nextCount
                                // Serbest zikir: takvim için günlük kayıt (görevdeyken görev kaydı tutulur)
                                if (task == null) selectedDhikrId?.let {
                                    com.example.counter.tasks.FreeLog.add(context, java.time.LocalDate.now().toEpochDay(), it, 1)
                                }
                                if (task != null && nextCount >= task.target) completedTaskId = task.id
                                if (task != null) TaskRepository.setCurrentCount(context, task.id, nextCount)

                                // Hedefte uzun titreşim; diğer basışlarda (ayar açıksa) kısa tık
                                if ((targetGoal > 0 && nextCount == targetGoal) ||
                                    (selectedDhikrId == TESBIHAT_ID && (nextCount == 33 || nextCount == 66))) {
                                    triggerMilestoneVibration(context)
                                } else if (com.example.counter.settings.AppSettings.tapVibration.value) {
                                    triggerTapVibration(context)
                                }
                            }
                        }
                    )
                    Spacer(modifier = Modifier.width(20.dp))
                    // Sıfırla (onay sorar)
                    SideAction(
                        icon = Icons.Default.Refresh,
                        label = stringResource(R.string.reset),
                        enabled = count > 0
                    ) { showResetDialog = true }
                }
            }
        }
    }

    // Tavsiye Edilen Tesbihler Menüsü (Bottom Sheet)
    if (showRecommendedSheet) {
        RecommendedDhikrSheet(
            selectedDhikrId = selectedDhikrId,
            onDhikrSelected = { dhikr ->
                showRecommendedSheet = false
                // Bu zikir için bekleyen bir görev varsa (önce grup görevi) serbest sayaca değil göreve geç:
                // aksi halde kişi grup zikrini çektiğini sanıp sayıları gruba göndermiyordu
                val pending = TaskRepository.all(context)
                    .filter { it.presetId == dhikr.id && it.isActive() && !it.isCurrentCompleted() }
                    .sortedBy { if (it.groupId != null) 0 else 1 }
                    .firstOrNull()
                if (pending != null) {
                    onActiveTaskChange(pending.id)
                } else {
                    onActiveTaskChange(null)
                    selectedDhikrId = dhikr.id
                    targetGoal = dhikr.targetCount
                    count = prefs.getInt(freeCountKey(dhikr.id), 0)
                }
            },
            onDismiss = {
                showRecommendedSheet = false
            }
        )
    }

    // Hedef Belirleme Popup / Ayar Diyaloğu
    if (showGoalDialog) {
        GoalSettingsDialog(
            currentGoal = targetGoal,
            onDismiss = { showGoalDialog = false },
            onGoalSelected = { newGoal ->
                targetGoal = newGoal
                showGoalDialog = false
            }
        )
    }

    // Sıfırlama Onay İletişim Kutusu (AlertDialog)
    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.WarningAmber,
                    contentDescription = null,
                    tint = DangerRed,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Text(
                    text = stringResource(R.string.reset_dialog_title),
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.reset_dialog_message),
                    color = TextSecondary,
                    fontSize = 15.sp
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        count = 0
                        activeTask?.let { TaskRepository.setCurrentCount(context, it.id, 0) }
                        showResetDialog = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = DangerRed)
                ) {
                    Text(
                        text = stringResource(R.string.confirm_reset),
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
                ) {
                    Text(text = stringResource(R.string.cancel))
                }
            },
            containerColor = CardBackground,
            shape = RoundedCornerShape(24.dp)
        )
    }
}

/** Uzun dualarda gösterilen metin sekmeleri. */
enum class DhikrTextTab(@StringRes val labelRes: Int) {
    TRANSLITERATION(R.string.tab_transliteration),
    ARABIC(R.string.tab_arabic),
    MEANING(R.string.tab_meaning)
}

/** +1 butonunun yanındaki küçük yuvarlak işlem (Geri al / Sıfırla): ikon + altında yazı. */
@Composable
internal fun SideAction(icon: ImageVector, label: String, enabled: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(64.dp)
    ) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            shape = CircleShape,
            color = SoftFill,
            border = BorderStroke(1.dp, LineColor),
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (enabled) TextSecondary else LineColor,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontSize = 11.sp,
            color = if (enabled) TextSecondary else LineColor,
            maxLines = 1
        )
    }
}

/** Namaz tesbihatı: 33 Sübhânallah, 33 Elhamdülillah, 33 Allahu Ekber (toplam 99). */
internal const val TESBIHAT_ID = "tesbihat"
internal const val TEVHID_FULL_ARABIC = "لَا إِلَهَ إِلَّا اللَّهُ مُحَمَّدٌ رَسُولُ اللَّهِ"
internal const val BESMELE_ARABIC = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ"
internal val TESBIHAT_ARABIC = listOf("سُبْحَانَ اللَّهِ", "الْحَمْدُ لِلَّهِ", "اللَّهُ أَكْبَرُ")
internal val TESBIHAT_TRANSLIT = listOf(R.string.tesbihat_translit_1, R.string.tesbihat_translit_2, R.string.tesbihat_translit_3)
internal val TESBIHAT_MEANING = listOf(R.string.tesbihat_meaning_1, R.string.tesbihat_meaning_2, R.string.tesbihat_meaning_3)

/** ⓘ ipucu balonu bir kere gösterildi mi. */
internal const val KEY_INFO_HINT_SHOWN = "info_hint_shown"
/** ⓘ bilgi ekranı en az bir kez açıldı mı (kırmızı nokta için). */
internal const val KEY_INFO_OPENED = "info_opened"

/** Serbest zikirde her zikrin kaldığı sayının anahtarı. */
internal fun freeCountKey(dhikrId: String) = "free_count_$dhikrId"

/** +1 butonunun sabit boyutu (her zikirde aynı). */
internal val COUNT_BUTTON_SIZE = 150.dp

/** Kur'an ayetleri için mushaf yazısı (Amiri Quran, OFL lisanslı). */
private val QuranFont = FontFamily(androidx.compose.ui.text.font.Font(R.font.amiri_quran))

private const val PREFS_NAME = "counter_prefs"
private const val KEY_LONG_DHIKR_TAB = "long_dhikr_tab"
private const val KEY_COUNT = "count"
private const val KEY_TARGET = "target"
private const val KEY_DHIKR_ID = "dhikr_id"
private const val KEY_TASK_EXIT_AT = "task_exit_at"

/**
 * Uzun dua metni: üstte sekmeler, altta seçili sekmenin metni (kaydırmasız, tamamı görünür).
 * Boş olan sekmeler (örn. Arapça dilinde okunuş/anlam) gösterilmez.
 */
@Composable
private fun LongDhikrText(
    arabic: String,
    arabicFont: FontFamily? = null,
    transliteration: String,
    meaning: String,
    tabs: List<DhikrTextTab>,
    selectedTab: DhikrTextTab,
    onTabSelected: (DhikrTextTab) -> Unit,
    tagColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(end = 10.dp)
    ) {
        if (tabs.size > 1) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                tabs.forEach { tab ->
                    val isSelected = tab == selectedTab
                    Surface(
                        onClick = { onTabSelected(tab) },
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSelected) tagColor else SoftFill
                    ) {
                        Text(
                            text = stringResource(tab.labelRes),
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) OnAccent else TextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        when (selectedTab) {
            DhikrTextTab.TRANSLITERATION -> Text(
                text = transliteration,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.SemiBold,
                color = TextPrimary
            )
            DhikrTextTab.ARABIC -> Text(
                text = arabic,
                style = TextStyle(textDirection = TextDirection.Rtl),
                fontFamily = arabicFont,
                fontSize = 25.sp,
                lineHeight = 54.sp,
                fontWeight = FontWeight.Medium,
                color = TextPrimary,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            DhikrTextTab.MEANING -> Text(
                text = meaning,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                color = TextPrimary.copy(alpha = 0.85f)
            )
        }
    }
}

/**
 * Seçili tesbih kartı: başlık + simge butonlar (Dinle / Değiştir / Kapat),
 * ortada Arapça metin, altında okunuşu ve anlamı, en altta ilerleme çubuğu.
 *
 * Dinle butonu: Anlam sekmesindeyken anlamı uygulama dilinde, diğer durumlarda Arapçayı okur.
 * [onListenClick] okunacak metni ve bunun Arapça olup olmadığını alır.
 */
@Composable
fun SelectedDhikrCard(
    dhikr: PresetDhikr,
    count: Int,
    targetGoal: Int,
    isSpeaking: Boolean,
    onListenClick: (text: String, isArabic: Boolean) -> Unit,
    onChangeClick: (() -> Unit)? = null,
    onCloseClick: (() -> Unit)? = null,
    onShareClick: (() -> Unit)? = null
) {
    val tagColor = PrimaryNeon
    val numberFormatter = remember { NumberFormat.getInstance() }
    // Namaz tesbihatı: 33'erli üç aşama (Sübhânallah → Elhamdülillah → Allahu Ekber); kart sayıya göre değişir
    val tesbihPhase = if (dhikr.id == TESBIHAT_ID) (count / 33).coerceIn(0, 2) else -1
    // Kelime-i tevhid: her 100. tekrarda (100, 200, 300...) "Muhammedün Resûlullah" da eklenir
    val tevhidLast = dhikr.id == "tevhid" && (count + 1) % 100 == 0
    val shownArabic = when {
        tesbihPhase >= 0 -> TESBIHAT_ARABIC[tesbihPhase]
        tevhidLast -> TEVHID_FULL_ARABIC
        else -> dhikr.arabic
    }
    val baseTranslit = when {
        tesbihPhase >= 0 -> stringResource(TESBIHAT_TRANSLIT[tesbihPhase])
        tevhidLast -> stringResource(R.string.tevhid_full_translit)
        else -> stringResource(dhikr.transliterationRes)
    }
    val baseMeaning = when {
        tesbihPhase >= 0 -> stringResource(TESBIHAT_MEANING[tesbihPhase])
        tevhidLast -> stringResource(R.string.tevhid_full_meaning)
        else -> stringResource(dhikr.meaningRes)
    }
    // Tam surelerde (İhlas, Kureyş) besmele ayrı bir satır olarak başta gösterilir
    val besTr = stringResource(R.string.besmele_translit)
    val besMn = stringResource(R.string.besmele_meaning)
    fun withBes(prefix: String, body: String) =
        if (dhikr.hasBesmele && prefix.isNotBlank() && body.isNotBlank()) prefix + "\n" + body else body
    val displayArabic = if (dhikr.hasBesmele) BESMELE_ARABIC + "\n" + shownArabic else shownArabic
    val transliteration = withBes(besTr, baseTranslit)
    val meaning = withBes(besMn, baseMeaning)
    // Uzun dualar (Münciye, Nâriye) sekmeli gösterilir
    val isLongDhikr = dhikr.arabic.length > 60

    // Uzun dualarda seçili sekme; uygulama kapansa da hatırlanır
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE) }
    val tabs = remember(transliteration, meaning) {
        buildList {
            add(DhikrTextTab.ARABIC)
            if (transliteration.isNotBlank()) add(DhikrTextTab.TRANSLITERATION)
            if (meaning.isNotBlank()) add(DhikrTextTab.MEANING)
        }
    }
    var selectedTab by remember(tabs) {
        val saved = DhikrTextTab.entries.find { it.name == prefs.getString(KEY_LONG_DHIKR_TAB, null) }
        mutableStateOf(saved?.takeIf { it in tabs } ?: tabs.first())
    }

    var showInfo by remember { mutableStateOf(false) }
    if (showInfo) {
        // Detaylı bilgi tüm dillerde var; bulunamazsa zikrin kısa açıklaması gösterilir
        val infoId = remember(dhikr.id) {
            context.resources.getIdentifier("dhikr_${dhikr.id}_info", "string", context.packageName)
        }
        val infoText = if (infoId != 0) stringResource(infoId)
            else stringResource(dhikr.descriptionRes)
        AlertDialog(
            onDismissRequest = { showInfo = false },
            title = { Text(stringResource(dhikr.titleRes), fontWeight = FontWeight.Bold) },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    Text(infoText, fontSize = 15.sp, lineHeight = 22.sp, color = TextPrimary)
                    Spacer(Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.goal_label, NumberFormat.getInstance().format(dhikr.targetCount)),
                        fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = tagColor
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showInfo = false }) { Text(stringResource(android.R.string.ok), color = tagColor) }
            },
            containerColor = CardBackground
        )
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CardBackground,
        border = BorderStroke(1.dp, tagColor.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 6.dp, top = 6.dp, bottom = 16.dp)
        ) {
            // Üst satır: renkli nokta + başlık, sağda yalnızca simgeler
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(tagColor)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(dhikr.titleRes),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                // ⓘ Bilgi: bu zikir ne için, ne zaman, kaç defa okunur; fazileti ve kaynağı
                // İlk kez bir zikir kartı açıldığında ⓘ'nin altında bir kere ipucu balonu gösterilir
                var showInfoHint by remember { mutableStateOf(!prefs.getBoolean(KEY_INFO_HINT_SHOWN, false)) }
                LaunchedEffect(showInfoHint) {
                    if (showInfoHint) {
                        prefs.edit().putBoolean(KEY_INFO_HINT_SHOWN, true).apply()
                        delay(8000)
                        showInfoHint = false
                    }
                }
                // Kırmızı nokta: bilgi ekranı bir kez açılana kadar ⓘ'nin üstünde durur
                var infoDot by remember { mutableStateOf(!prefs.getBoolean(KEY_INFO_OPENED, false)) }
                Box {
                    IconButton(onClick = {
                        showInfoHint = false; showInfo = true
                        if (infoDot) { infoDot = false; prefs.edit().putBoolean(KEY_INFO_OPENED, true).apply() }
                    }) {
                        Box {
                            Icon(
                                imageVector = Icons.Outlined.Info,
                                contentDescription = stringResource(R.string.cd_info),
                                tint = if (showInfoHint) PrimaryNeon else TextSecondary,
                                modifier = Modifier.size(21.dp)
                            )
                            if (infoDot) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 3.dp, y = (-3).dp)
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFE53935))
                                )
                            }
                        }
                    }
                    if (showInfoHint) {
                        val dy = with(androidx.compose.ui.platform.LocalDensity.current) { 44.dp.roundToPx() }
                        androidx.compose.ui.window.Popup(
                            alignment = Alignment.TopEnd,
                            offset = androidx.compose.ui.unit.IntOffset(0, dy),
                            onDismissRequest = { showInfoHint = false }
                        ) {
                            Surface(
                                color = PrimaryNeon,
                                contentColor = OnAccent,
                                shape = RoundedCornerShape(14.dp),
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .widthIn(max = 240.dp)
                                    .clickable {
                                        showInfoHint = false; showInfo = true
                                        if (infoDot) { infoDot = false; prefs.edit().putBoolean(KEY_INFO_OPENED, true).apply() }
                                    }
                            ) {
                                Text(
                                    text = stringResource(R.string.info_hint),
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                )
                            }
                        }
                    }
                }
                IconButton(
                    onClick = {
                        if (isLongDhikr && selectedTab == DhikrTextTab.MEANING) {
                            onListenClick(meaning, false)
                        } else {
                            onListenClick(shownArabic, true)
                        }
                    }
                ) {
                    Icon(
                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.AutoMirrored.Filled.VolumeUp,
                        contentDescription = stringResource(if (isSpeaking) R.string.cd_stop else R.string.cd_listen),
                        tint = if (isSpeaking) tagColor else TextPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (onChangeClick != null) IconButton(onClick = onChangeClick) {
                    Icon(
                        imageVector = Icons.Default.SwapHoriz,
                        contentDescription = stringResource(R.string.cd_change),
                        tint = TextSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                if (onCloseClick != null) IconButton(onClick = onCloseClick) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            if (isLongDhikr) {
                // Uzun dualar: Okunuş / Arapça / Anlam sekmelerinden yalnızca biri gösterilir
                LongDhikrText(
                    arabic = displayArabic,
                    arabicFont = if (dhikr.isQuran) QuranFont else null,
                    transliteration = transliteration,
                    meaning = meaning,
                    tabs = tabs,
                    selectedTab = selectedTab,
                    onTabSelected = { tab ->
                        selectedTab = tab
                        prefs.edit().putString(KEY_LONG_DHIKR_TAB, tab.name).apply()
                    },
                    tagColor = tagColor
                )
            } else {
                // Kısa zikirler: Arapça, okunuş ve anlam birlikte sığar
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (tesbihPhase >= 0) {
                        Text(
                            text = stringResource(R.string.tesbihat_phase, tesbihPhase + 1),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tagColor
                        )
                    }
                    Text(
                        text = displayArabic,
                        style = TextStyle(textDirection = TextDirection.Rtl),
                        fontFamily = if (dhikr.isQuran) QuranFont else null,
                        fontSize = 38.sp,
                        lineHeight = 76.sp,
                        fontWeight = FontWeight.Medium,
                        color = TextPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (transliteration.isNotBlank()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = transliteration,
                            fontSize = 15.sp,
                            lineHeight = 21.sp,
                            fontWeight = FontWeight.Normal,
                            fontStyle = FontStyle.Italic,
                            color = tagColor,
                            textAlign = TextAlign.Center
                        )
                    }

                    if (meaning.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = meaning,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // İlerleme çubuğu ve kalan adet
            val progress = (count.toFloat() / targetGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
            val remaining = (targetGoal - count).coerceAtLeast(0)

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp)
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = tagColor,
                trackColor = LineColor
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Arkadaşlara paylaş: zikir, çekilen adet ve davet
                if (onShareClick != null) TextButton(onClick = onShareClick) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = tagColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.cd_share),
                        fontSize = 12.sp,
                        color = tagColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = if (remaining > 0) {
                        stringResource(R.string.remaining, numberFormatter.format(remaining))
                    } else {
                        stringResource(R.string.completed)
                    },
                    fontSize = 12.sp,
                    color = if (remaining == 0) GoldYellow else TextSecondary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Hedef Sayı Ayarlama Popup Diyaloğu
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoalSettingsDialog(
    currentGoal: Int,
    onDismiss: () -> Unit,
    onGoalSelected: (Int) -> Unit
) {
    var customGoalText by remember { mutableStateOf(currentGoal.toString()) }
    val quickGoals = listOf(33, 99, 100, 500, 1000, 3000, 5000, 10000)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Default.Flag,
                contentDescription = null,
                tint = TextPrimary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = stringResource(R.string.goal_dialog_title),
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
        },
        text = {
            Column {
                Text(
                    text = stringResource(R.string.goal_dialog_message),
                    color = TextSecondary,
                    fontSize = 14.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = stringResource(R.string.quick_pick),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Hızlı Seçim Butonları
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickGoals.forEach { goal ->
                        val isSelected = customGoalText == goal.toString()
                        Surface(
                            onClick = {
                                customGoalText = goal.toString()
                            },
                            shape = RoundedCornerShape(8.dp),
                            color = if (isSelected) PrimaryNeon else CardBackground,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) PrimaryNeon else LineColor
                            )
                        ) {
                            Text(
                                text = NumberFormat.getInstance().format(goal),
                                color = TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Özel Sayı Girme Alanı
                OutlinedTextField(
                    value = customGoalText,
                    onValueChange = { input ->
                        if (input.all { it.isDigit() } && input.length <= 7) {
                            customGoalText = input
                        }
                    },
                    label = { Text(stringResource(R.string.goal_field_label)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PrimaryNeon,
                        unfocusedBorderColor = TextSecondary.copy(alpha = 0.4f),
                        focusedLabelColor = TextPrimary,
                        cursorColor = TextPrimary,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val parsed = customGoalText.toIntOrNull()
                    if (parsed != null && parsed > 0) {
                        onGoalSelected(parsed)
                    } else {
                        onDismiss()
                    }
                },
                colors = ButtonDefaults.textButtonColors(contentColor = TextPrimary)
            ) {
                Text(
                    text = stringResource(R.string.save),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                colors = ButtonDefaults.textButtonColors(contentColor = TextSecondary)
            ) {
                Text(text = stringResource(R.string.cancel))
            }
        },
        containerColor = CardBackground,
        shape = RoundedCornerShape(24.dp)
    )
}

/**
 * Ekranda yer alan BÜYÜK RENKSİZ / Sade ve şık artırma butonu.
 */
@Composable
fun BigCountButton(
    onClick: () -> Unit,
    size: Dp = 220.dp,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // Tuşa basıldığında yumuşak yaylanma animasyonu
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1.0f,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 450f),
        label = "ButtonScaleAnimation"
    )

    Box(
        modifier = modifier
            .scale(scale)
            .size(size)
            .clip(CircleShape)
            .background(if (isPressed) PrimaryNeon.copy(alpha = 0.85f) else PrimaryNeon)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        // İç halka ve sade ikon / metin
        Box(
            modifier = Modifier
                .size(size * 0.86f)
                .clip(CircleShape)
                .border(
                    width = 1.dp,
                    color = OnAccent.copy(alpha = 0.45f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = stringResource(R.string.cd_increment),
                    tint = OnAccent,
                    modifier = Modifier.size(size * 0.25f)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "+1",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Default,
                    color = OnAccent
                )
            }
        }
    }
}

/** Zikir ilerlemesini (tesbih adı, adet, davet) paylaşım penceresiyle gönderir. */
private fun shareDhikrProgress(context: Context, text: String) {
    try {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, null).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
