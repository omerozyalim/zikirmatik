package com.example.counter.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.layout.onGloballyPositioned
import kotlinx.coroutines.launch
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.counter.BigCountButton
import com.example.counter.R
import com.example.counter.model.PresetDhikrRepository
import com.example.counter.settings.AppSettings
import com.example.counter.tasks.DhikrTask
import com.example.counter.tasks.FreeLog
import com.example.counter.tasks.TaskPeriod
import com.example.counter.tasks.TaskRepository
import com.example.counter.tasks.taskTitle
import com.example.counter.triggerMilestoneVibration
import com.example.counter.triggerTapVibration
import com.example.counter.ui.theme.CardBackground
import com.example.counter.ui.theme.DangerRed
import com.example.counter.ui.theme.DarkBackground
import com.example.counter.ui.theme.GoldYellow
import com.example.counter.ui.theme.LineColor
import com.example.counter.ui.theme.OnAccent
import com.example.counter.ui.theme.PrimaryNeon
import com.example.counter.ui.theme.TextPrimary
import com.example.counter.ui.theme.TextSecondary
import java.text.NumberFormat
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle

/** Bir günün genel durumu (takvim kutusunun rengi). */
private enum class DayState { DONE, PARTIAL, MISSED, TODAY, NONE }

private const val ALL_TASKS = "__all__"

private val DoneGreen = Color(0xFF3E8E5A)

/** Görevin o güne düşen dönemi bitmiş mi (geçmiş) yoksa sürüyor mu. */
private fun periodEnded(task: DhikrTask, date: LocalDate, today: LocalDate): Boolean =
    task.periodIndexOf(date) < task.periodIndexOf(today)

/** O gün için görev durumunu hesaplar (sadece günlük görevler gün rengini belirler). */
private fun dayState(tasks: List<DhikrTask>, date: LocalDate, today: LocalDate): DayState {
    if (date.isAfter(today)) return DayState.NONE
    val daily = tasks.filter { it.period == TaskPeriod.DAILY && it.coversDate(date) }
    if (daily.isEmpty()) return DayState.NONE
    val done = daily.count { it.isCompletedAt(it.periodIndexOf(date)) }
    val any = daily.any { it.countAt(it.periodIndexOf(date)) > 0 }
    return when {
        done == daily.size -> DayState.DONE
        date == today -> DayState.TODAY
        done > 0 || any -> DayState.PARTIAL
        else -> DayState.MISSED
    }
}

/**
 * Aylık takvim: her gün ✓ (tamam), ◐ (yarım), ✗ (yapılmamış).
 * [onlyTaskId] verilirse sadece o görev gösterilir.
 * Eksik geçmiş günler "Tamamla" ile sonradan bitirilebilir.
 */
@Composable
fun CalendarScreen(onlyTaskId: String? = null, onClose: () -> Unit, onStartTask: (DhikrTask) -> Unit = {}) {
    val context = LocalContext.current
    val allTasks by TaskRepository.tasks(context)
    @Suppress("UNUSED_VARIABLE") val freeVersion = FreeLog.version.intValue
    // Takvim her zaman tek görevi gösterir (farklı zikirlerin toplamı anlamsız); üstteki çiplerle görev seçilir
    val today0 = LocalDate.now()
    val chipTasks = allTasks.filter { !it.hatim }.sortedBy { !it.isActive(today0) }
    // Varsayılan "Tümü": bütün görevler birlikte (gün, o günkü tüm zikirler bitince ✓)
    var filterId by remember { mutableStateOf<String?>(ALL_TASKS) }
    val showAll = onlyTaskId == null && filterId == ALL_TASKS
    val shownId = onlyTaskId ?: filterId?.takeIf { id -> chipTasks.any { it.id == id } } ?: chipTasks.firstOrNull()?.id
    val tasks = if (showAll) allTasks.filter { !it.hatim } else allTasks.filter { !it.hatim && it.id == shownId }
    val scroll = rememberScrollState()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    var detailY by remember { mutableStateOf(0) }
    var cardY by remember { mutableStateOf(0) }
    var contentEnd by remember { mutableStateOf(0) }
    val density = androidx.compose.ui.platform.LocalDensity.current
    val today = LocalDate.now()
    val locale = LocalConfiguration.current.locales[0]
    val nf = remember { NumberFormat.getInstance() }

    var month by remember { mutableStateOf(YearMonth.from(today)) }
    var selected by remember { mutableStateOf(today) }
    var kaza by remember { mutableStateOf<Pair<String, Int>?>(null) }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = DarkBackground, modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .verticalScroll(scroll)
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onClose) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_close), tint = TextPrimary)
                    }
                    Text(
                        text = onlyTaskId?.let { id -> allTasks.find { it.id == id }?.let { taskTitle(context, it) } }
                            ?: stringResource(R.string.calendar_title),
                        fontSize = 22.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1
                    )
                }

                // İlk açılışta kısa açıklama (bir kez)
                val hintPrefs = remember { context.getSharedPreferences("calendar_ui", android.content.Context.MODE_PRIVATE) }
                var showHint by remember { mutableStateOf(!hintPrefs.getBoolean("hint_seen", false)) }
                if (showHint) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = PrimaryNeon.copy(alpha = 0.10f),
                        border = BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)
                    ) {
                        Row(Modifier.padding(start = 14.dp, top = 10.dp, bottom = 10.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(stringResource(R.string.calendar_hint), fontSize = 14.sp, color = TextPrimary, lineHeight = 19.sp, modifier = Modifier.weight(1f))
                            androidx.compose.material3.TextButton(onClick = {
                                showHint = false
                                hintPrefs.edit().putBoolean("hint_seen", true).apply()
                            }) { Text(stringResource(R.string.calendar_hint_ok), color = PrimaryNeon, fontWeight = FontWeight.SemiBold) }
                        }
                    }
                }

                // Görev çipleri (genel takvimde): Tümü / görev görev
                if (onlyTaskId == null && chipTasks.size > 1) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(top = 4.dp, bottom = 4.dp)
                    ) {
                        CalendarChip(stringResource(R.string.calendar_all), showAll) { filterId = ALL_TASKS }
                        chipTasks.forEach { t ->
                            CalendarChip(taskTitle(context, t), !showAll && shownId == t.id) { filterId = t.id }
                        }
                    }
                }

                // Özet kartları: toplam (tüm zamanlar), bu ay, seri
                val days = (1..month.lengthOfMonth()).map { month.atDay(it) }
                val states = days.associateWith { dayState(tasks, it, today) }
                // Serbest zikirler genel takvimde her zaman görünür (toplamlara katılmaz)
                val freeAll = onlyTaskId == null
                var best = 0; var run = 0
                days.forEach { d -> if (states[d] == DayState.DONE) { run++; if (run > best) best = run } else if (states[d] != DayState.NONE) run = 0 }
                if (tasks.isNotEmpty()) {
                    val total = tasks.sumOf { t -> t.progress.values.sum().toLong() }
                    val monthTotal = tasks.sumOf { t -> t.progress.entries.filter { (i, _) -> YearMonth.from(periodStart(t, i)) == month }.sumOf { it.value.toLong() } }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        StatTile(stringResource(R.string.calendar_total), nf.format(total), Modifier.weight(1f))
                        StatTile(
                            month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale).replaceFirstChar { it.titlecase(locale) },
                            nf.format(monthTotal), Modifier.weight(1f)
                        )
                        // Bu aydaki en uzun aralıksız tamamlama (günlük görevlerde)
                        if (tasks.any { it.period == TaskPeriod.DAILY }) {
                            StatTile(stringResource(R.string.calendar_streak), stringResource(R.string.calendar_days, best), Modifier.weight(1f))
                        }
                    }
                }

                // Takvim kartı: ay okları kartın içinde, takvime ait olduğu belli olsun
                Spacer(Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CardBackground,
                    border = BorderStroke(1.dp, LineColor),
                    modifier = Modifier.fillMaxWidth().onGloballyPositioned { cardY = it.positionInParent().y.toInt() }
                ) {
                Column(Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = { month = month.minusMonths(1) }) {
                        Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = TextPrimary)
                    }
                    Text(
                        text = month.month.getDisplayName(TextStyle.FULL_STANDALONE, locale)
                            .replaceFirstChar { it.titlecase(locale) } + " " + month.year,
                        fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary,
                        textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { month = month.plusMonths(1) }, enabled = month < YearMonth.from(today)) {
                        Icon(Icons.Default.ChevronRight, contentDescription = null,
                            tint = if (month < YearMonth.from(today)) TextPrimary else LineColor)
                    }
                }

                // Haftanın günleri (Pazartesi başlar)
                Row(modifier = Modifier.fillMaxWidth()) {
                    DayOfWeek.entries.forEach { dow ->
                        Text(
                            dow.getDisplayName(TextStyle.SHORT, locale), fontSize = 12.sp, color = TextSecondary,
                            textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                        )
                    }
                }
                Spacer(Modifier.height(4.dp))
                val lead = month.atDay(1).dayOfWeek.value - 1
                val cells = List(lead) { null } + days
                cells.chunked(7).forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        week.forEach { date ->
                            Box(modifier = Modifier.weight(1f).aspectRatio(1f).padding(3.dp)) {
                                if (date != null) DayCell(
                                    date = date,
                                    state = states[date] ?: DayState.NONE,
                                    selected = date == selected,
                                    hasFree = freeAll && FreeLog.forDay(context, date.toEpochDay()).isNotEmpty(),
                                    late = tasks.any { it.coversDate(date) && it.periodIndexOf(date) in it.lateDone },
                                    onClick = {
                                        selected = date
                                        // Takvim kartı (ay başlığı) ekranın üstüne gelecek kadar, yavaşça kaydır;
                                        // böylece takvim ve altında günün ayrıntısı (Tamamla) birlikte görünür
                                        scope.launch {
                                            val top = with(density) { 8.dp.toPx() }.toInt()
                                            scroll.animateScrollTo(
                                                (cardY - top).coerceAtLeast(0),
                                                animationSpec = androidx.compose.animation.core.tween(
                                                    durationMillis = 650,
                                                    easing = androidx.compose.animation.core.FastOutSlowInEasing
                                                )
                                            )
                                        }
                                    }
                                )
                            }
                        }
                        repeat(7 - week.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                // Renklerin anlamı
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    LegendItem("✓", DoneGreen, stringResource(R.string.legend_done))
                    LegendItem("◐", GoldYellow, stringResource(R.string.legend_partial))
                    LegendItem("✗", DangerRed, stringResource(R.string.legend_missed))
                    LegendItem("*", TextSecondary, stringResource(R.string.legend_late))
                }
                val doneDays = states.values.count { it == DayState.DONE }
                val missedDays = states.values.count { it == DayState.MISSED || it == DayState.PARTIAL }
                Text(
                    text = stringResource(R.string.calendar_month_summary, doneDays, missedDays),
                    fontSize = 13.sp, color = TextSecondary, textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp)
                )
                }
                }

                // Seçili günün ayrıntısı
                Spacer(Modifier.height(16.dp))
                Text(
                    modifier = Modifier.onGloballyPositioned { detailY = it.positionInParent().y.toInt() },
                    text = "${selected.dayOfMonth} " + selected.month.getDisplayName(TextStyle.FULL, locale) +
                        ", " + selected.dayOfWeek.getDisplayName(TextStyle.FULL, locale),
                    fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary
                )
                Spacer(Modifier.height(8.dp))
                val dayTasks = tasks.filter { it.coversDate(selected) && !selected.isAfter(today) }
                val free = if (freeAll) FreeLog.forDay(context, selected.toEpochDay()) else emptyMap()
                if (dayTasks.isEmpty() && free.isEmpty()) {
                    Text(stringResource(R.string.calendar_no_tasks), fontSize = 15.sp, color = TextSecondary)
                }
                dayTasks.forEach { task ->
                    val idx = task.periodIndexOf(selected)
                    val count = task.countAt(idx)
                    val done = count >= task.target
                    val ended = periodEnded(task, selected, today)
                    DayTaskRow(
                        title = taskTitle(context, task) + when (task.period) {
                            TaskPeriod.DAILY -> ""
                            TaskPeriod.WEEKLY -> " · " + stringResource(R.string.calendar_this_week)
                            TaskPeriod.MONTHLY -> " · " + stringResource(R.string.calendar_this_month)
                        },
                        countText = "${nf.format(count)} / ${nf.format(task.target)}",
                        done = done,
                        late = idx in task.lateDone,
                        missed = !done && ended,
                        remaining = if (!done && ended) task.target - count else null,
                        onComplete = { kaza = task.id to idx },
                        // Süresi devam eden (bugünkü) dönem: ana sayfadaki sayaçta devam et
                        onStart = if (!done && !ended && task.isActive(today)) ({ onStartTask(task) }) else null
                    )
                }
                if (free.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(stringResource(R.string.calendar_free), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = TextSecondary)
                    free.forEach { (id, c) ->
                        val title = PresetDhikrRepository.presets.find { it.id == id }?.let { stringResource(it.titleRes) } ?: id
                        Text("$title  ·  ${nf.format(c)}", fontSize = 15.sp, color = TextPrimary, modifier = Modifier.padding(vertical = 3.dp))
                    }
                }
                // Altta sadece gerektiği kadar boşluk: takvim kartı ekranın üstüne kaydırılabilsin,
                // "Tamamla" da Android'in alt tuşlarına yapışmasın
                Box(Modifier.fillMaxWidth().onGloballyPositioned { contentEnd = it.positionInParent().y.toInt() })
                val minBottom = with(density) { 32.dp.toPx() }
                val needPx = (scroll.viewportSize - (contentEnd - cardY)).toFloat().coerceAtLeast(minBottom)
                Spacer(Modifier.navigationBarsPadding().height(with(density) { needPx.toDp() }))
            }
        }
    }

    kaza?.let { (id, idx) -> KazaCounter(taskId = id, index = idx, onClose = { kaza = null }) }
}

/** Görevin [index]. döneminin başladığı gün. */
private fun periodStart(task: DhikrTask, index: Int): LocalDate = when (task.period) {
    TaskPeriod.DAILY -> task.startDate.plusDays(index.toLong())
    TaskPeriod.WEEKLY -> task.startDate.plusWeeks(index.toLong())
    TaskPeriod.MONTHLY -> task.startDate.plusMonths(index.toLong())
}

@Composable
private fun LegendItem(mark: String, color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(mark, fontSize = 13.sp, color = color, fontWeight = FontWeight.Bold)
        Spacer(Modifier.width(3.dp))
        Text(label, fontSize = 12.sp, color = TextSecondary)
    }
}

@Composable
private fun CalendarChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) PrimaryNeon else CardBackground,
        border = BorderStroke(1.dp, if (selected) PrimaryNeon else LineColor)
    ) {
        Text(
            text, fontSize = 14.sp, maxLines = 1,
            color = if (selected) OnAccent else TextPrimary,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardBackground,
        border = BorderStroke(1.dp, LineColor),
        modifier = modifier
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(value, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1)
            Text(label, fontSize = 12.sp, color = TextSecondary, maxLines = 1)
        }
    }
}

@Composable
private fun DayCell(date: LocalDate, state: DayState, selected: Boolean, hasFree: Boolean, late: Boolean, onClick: () -> Unit) {
    val (bg, fg, mark) = when (state) {
        DayState.DONE -> Triple(DoneGreen.copy(alpha = 0.18f), DoneGreen, "✓")
        DayState.PARTIAL -> Triple(GoldYellow.copy(alpha = 0.18f), GoldYellow, "◐")
        DayState.MISSED -> Triple(DangerRed.copy(alpha = 0.14f), DangerRed, "✗")
        DayState.TODAY -> Triple(PrimaryNeon.copy(alpha = 0.10f), PrimaryNeon, "")
        DayState.NONE -> Triple(Color.Transparent, TextSecondary, "")
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(bg, RoundedCornerShape(10.dp))
            .border(if (selected) 2.dp else 0.dp, if (selected) PrimaryNeon else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("${date.dayOfMonth}", fontSize = 13.sp, color = if (state == DayState.NONE) TextSecondary else TextPrimary)
            if (mark.isNotEmpty()) Text(mark + if (late) "*" else "", fontSize = 13.sp, color = fg, fontWeight = FontWeight.Bold)
        }
        if (hasFree) Box(
            modifier = Modifier.align(Alignment.TopEnd).padding(4.dp).size(5.dp).background(PrimaryNeon, CircleShape)
        )
    }
}

@Composable
private fun DayTaskRow(
    title: String, countText: String, done: Boolean, late: Boolean, missed: Boolean,
    remaining: Int?, onComplete: () -> Unit, onStart: (() -> Unit)? = null
) {
    val nf = remember { NumberFormat.getInstance() }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CardBackground,
        border = BorderStroke(1.dp, LineColor),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = TextPrimary)
                    Text(
                        countText + if (late) "  ·  " + stringResource(R.string.calendar_late) else "",
                        fontSize = 14.sp, color = TextSecondary
                    )
                }
                if (done || missed) Text(
                    if (done) "✓" else "✗",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold,
                    color = if (done) DoneGreen else DangerRed
                )
            }
            if (onStart != null) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text(stringResource(R.string.task_start), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            if (remaining != null && remaining > 0) {
                Spacer(Modifier.height(8.dp))
                Button(
                    onClick = onComplete,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                    modifier = Modifier.fillMaxWidth().height(46.dp)
                ) {
                    Text(stringResource(R.string.calendar_complete, nf.format(remaining)), fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

/**
 * Geçmiş bir günün eksiğini tamamlama sayacı (kaza). Sayılar o günün kaydına eklenir.
 * Ana sayfadaki sayaçla birebir aynı düzen: üst bar + hedef, görev şeridi, zikir kartı,
 * altta sayı ve geri al / +1 / sıfırla. Tek fark: sol üstte menü yerine geri oku.
 */
@Composable
private fun KazaCounter(taskId: String, index: Int, onClose: () -> Unit) {
    val context = LocalContext.current
    val tasks by TaskRepository.tasks(context)
    val task = tasks.find { it.id == taskId } ?: return
    val nf = remember { NumberFormat.getInstance() }
    val count = task.countAt(index)
    val target = task.target
    val done = count >= target
    val locale = LocalConfiguration.current.locales[0]
    val date = when (task.period) {
        TaskPeriod.DAILY -> task.startDate.plusDays(index.toLong())
        TaskPeriod.WEEKLY -> task.startDate.plusWeeks(index.toLong())
        TaskPeriod.MONTHLY -> task.startDate.plusMonths(index.toLong())
    }
    val preset = remember(task.presetId) { PresetDhikrRepository.presets.find { it.id == task.presetId } }
    val speaker = com.example.counter.audio.rememberArabicSpeaker()
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { speaker.stop() } }
    var showReset by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = DarkBackground, modifier = Modifier.fillMaxSize()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .safeDrawingPadding()
                    .padding(start = 24.dp, end = 24.dp, top = 4.dp, bottom = 16.dp)
            ) {
                // 1. Üst bar: ← + başlık solda, hedef sağda (ana sayfadaki gibi)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onClose) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_close), tint = TextPrimary)
                        }
                        Text(stringResource(R.string.title_counter), fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextPrimary)
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = CardBackground,
                        border = BorderStroke(1.dp, LineColor)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                            Icon(Icons.Default.Tune, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.size(6.dp))
                            Text(stringResource(R.string.goal_label, nf.format(target)), fontSize = 13.sp, fontWeight = FontWeight.Medium, color = TextPrimary)
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Üst alan: görev şeridi (hangi gün) + zikir kartı; uzun dualarda kendi içinde kayar
                Box(modifier = Modifier.fillMaxWidth().weight(1f)) {
                    Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = PrimaryNeon.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, PrimaryNeon.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.TaskAlt, null, tint = PrimaryNeon, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(
                                        stringResource(R.string.task_active_banner, taskTitle(context, task)),
                                        fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextPrimary, maxLines = 1
                                    )
                                    Text(
                                        stringResource(R.string.kaza_subtitle, "${date.dayOfMonth} " + date.month.getDisplayName(TextStyle.FULL, locale)),
                                        fontSize = 12.sp, color = TextSecondary, maxLines = 1
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        if (preset != null) {
                            com.example.counter.SelectedDhikrCard(
                                dhikr = preset,
                                count = count,
                                targetGoal = target,
                                isSpeaking = speaker.isSpeaking,
                                onListenClick = { text, isArabic ->
                                    val variant = com.example.counter.audio.DhikrAudio.arabicVariant(preset.id, count)
                                    val arClip = variant ?: com.example.counter.audio.DhikrAudio.arabic[preset.id]
                                    val trClip = com.example.counter.audio.DhikrAudio.meaning(locale.language, preset.id)
                                    val isLong = preset.arabic.length > 60
                                    when {
                                        speaker.isSpeaking -> speaker.stop()
                                        isArabic && arClip != null ->
                                            speaker.playClips(if (!isLong && variant == null && trClip != null) listOf(arClip, trClip) else listOf(arClip))
                                        isArabic -> speaker.speak(text)
                                        trClip != null -> speaker.playClips(listOf(trClip))
                                        else -> speaker.speakInLocale(text, locale)
                                    }
                                }
                            )
                        }
                    }
                }

                // 3 + 4. Sayaç ve butonlar: sabit yerde, kartın hemen altında
                Spacer(Modifier.height(8.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                if (done) {
                    Surface(
                        color = GoldYellow.copy(alpha = 0.18f),
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            stringResource(R.string.kaza_done),
                            color = GoldYellow, fontSize = 14.sp, fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                        )
                    }
                }
                Text(
                    nf.format(count),
                    fontSize = when { count >= 100000 -> 40.sp; count >= 10000 -> 46.sp; else -> 52.sp },
                    fontWeight = FontWeight.Light, lineHeight = 56.sp, letterSpacing = (-1).sp,
                    color = if (done) GoldYellow else TextPrimary, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    com.example.counter.SideAction(
                        icon = Icons.AutoMirrored.Filled.Undo,
                        label = stringResource(R.string.cd_undo),
                        enabled = count > 0
                    ) { if (count > 0) TaskRepository.setCountAt(context, task.id, index, count - 1) }
                    Spacer(Modifier.width(20.dp))
                    BigCountButton(
                        size = com.example.counter.COUNT_BUTTON_SIZE,
                        onClick = {
                            if (!done) {
                                val next = count + 1
                                TaskRepository.setCountAt(context, task.id, index, next)
                                if (next >= target || (task.presetId == com.example.counter.TESBIHAT_ID && (next == 33 || next == 66)))
                                    triggerMilestoneVibration(context)
                                else if (AppSettings.tapVibration.value) triggerTapVibration(context)
                            }
                        }
                    )
                    Spacer(Modifier.width(20.dp))
                    com.example.counter.SideAction(
                        icon = Icons.Default.Refresh,
                        label = stringResource(R.string.reset),
                        enabled = count > 0
                    ) { showReset = true }
                }
                if (done) {
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = onClose,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryNeon, contentColor = OnAccent),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) { Text(stringResource(R.string.kaza_back), fontSize = 17.sp) }
                }
                }
                // Sayaç ekranın altına yapışmasın: altta sabit oranda boşluk (sayaç hep aynı yerde durur)
                Spacer(Modifier.weight(0.28f))
            }
        }
    }

    // Sıfırla: o günün sayısını sıfırlar (onay sorar)
    if (showReset) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text(stringResource(R.string.reset)) },
            confirmButton = {
                androidx.compose.material3.TextButton(onClick = {
                    TaskRepository.setCountAt(context, task.id, index, 0)
                    showReset = false
                }) { Text(stringResource(R.string.reset), color = DangerRed) }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = { showReset = false }) { Text(stringResource(android.R.string.cancel)) }
            }
        )
    }
}
